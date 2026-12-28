package usa.reticula.blocks.custom.client;

import java.io.IOException;
import java.nio.ByteBuffer;

import javax.sound.sampled.AudioFormat;

import net.minecraft.client.sounds.AudioStream;

import org.lwjgl.BufferUtils;

/**
 * Wraps a music disc's normal {@code JOrbisAudioStream} so it can pause mid-song: while {@link #setPlaying paused} it
 * hands the sound engine silence instead of advancing the disc, so the song picks up from the exact sample it stopped
 * on. Vanilla's {@code Channel} has no seek or per-sound pause, which is why this is done at the stream level (through
 * Fabric's {@code FabricSoundInstance.getAudioStream} hook, so no mixin of our own).
 *
 * <p>{@code Channel} asks for ~1 second per buffer and keeps 4 queued, which would mean up to 4 seconds of song still
 * playing after the crank stops. Returning shorter chunks than asked for is fine for OpenAL and cuts that lag to
 * {@code 4 * CHUNK_SECONDS}.
 */
public class CrankRecordPlayerAudioStream implements AudioStream {
	private static final float CHUNK_SECONDS = 0.15F;

	private final AudioStream inner;
	private final int chunkBytes;
	private volatile boolean playing = true;
	private ByteBuffer leftover;

	private CrankRecordPlayerAudioStream(final AudioStream inner, final ByteBuffer leftover) {
		this.inner = inner;
		this.leftover = leftover;
		AudioFormat format = inner.getFormat();
		int frameBytes = format.getFrameSize();
		int framesPerChunk = Math.max(1, (int) (format.getSampleRate() * CHUNK_SECONDS));
		this.chunkBytes = framesPerChunk * frameBytes;
	}

	/**
	 * Wraps {@code inner}, first decoding and throwing away everything before {@code startTicks} - how the song resumes
	 * at the right spot after the sound was dropped (chunk unload, rejoining the world). Runs on the stream-loading pool,
	 * not the sound thread.
	 */
	public static CrankRecordPlayerAudioStream startingAt(final AudioStream inner, final long startTicks) throws IOException {
		AudioFormat format = inner.getFormat();
		int frameBytes = format.getFrameSize();
		long bytesToSkip = (long) (startTicks / 20.0 * format.getSampleRate()) * frameBytes;
		ByteBuffer leftover = null;
		while (bytesToSkip > 0) {
			ByteBuffer decoded = inner.read((int) Math.min(bytesToSkip, 1 << 18));
			if (!decoded.hasRemaining()) {
				break;
			}

			if (decoded.remaining() > bytesToSkip) {
				decoded.position(decoded.position() + (int) bytesToSkip);
				leftover = decoded;
				bytesToSkip = 0;
			} else {
				bytesToSkip -= decoded.remaining();
			}
		}

		return new CrankRecordPlayerAudioStream(inner, leftover);
	}

	public void setPlaying(final boolean playing) {
		this.playing = playing;
	}

	@Override
	public AudioFormat getFormat() {
		return this.inner.getFormat();
	}

	@Override
	public ByteBuffer read(final int expectedSize) throws IOException {
		if (!this.playing) {
			// BufferUtils buffers are direct and zero-filled, and zero is silence in 16-bit signed PCM.
			return BufferUtils.createByteBuffer(this.chunkBytes);
		}

		if (this.leftover != null && this.leftover.hasRemaining()) {
			ByteBuffer out = BufferUtils.createByteBuffer(Math.min(this.leftover.remaining(), this.chunkBytes));
			ByteBuffer slice = this.leftover.slice(this.leftover.position(), out.capacity());
			out.put(slice).flip();
			this.leftover.position(this.leftover.position() + out.limit());
			return out;
		}

		return this.inner.read(this.chunkBytes);
	}

	@Override
	public void close() throws IOException {
		this.inner.close();
	}
}
