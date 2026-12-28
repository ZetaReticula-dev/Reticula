package usa.reticula.blocks.custom.client;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import net.fabricmc.fabric.api.client.sound.v1.FabricSoundInstance;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.CrankRecordPlayerBlock;
import usa.reticula.blocks.custom.CrankRecordPlayerBlockEntity;

/**
 * The song coming out of one record player. Positioned, sourced and attenuated exactly like vanilla's {@code
 * SimpleSoundInstance.forJukeboxSong} (RECORDS, volume 4, linear), but tickable so it can follow the block's {@link
 * CrankRecordPlayerBlock#PLAYING} state into its {@link CrankRecordPlayerAudioStream}, and stop itself once the
 * block, disc or playthrough it was started for is gone.
 */
public class CrankRecordPlayerSoundInstance extends AbstractTickableSoundInstance implements FabricSoundInstance {
	private final CrankRecordPlayerBlockEntity blockEntity;
	private final int playthrough;
	private final long startTicks;
	private volatile @Nullable CrankRecordPlayerAudioStream stream;

	public CrankRecordPlayerSoundInstance(final SoundEvent song, final CrankRecordPlayerBlockEntity blockEntity) {
		super(song, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
		this.blockEntity = blockEntity;
		this.playthrough = blockEntity.getPlaythrough();
		this.startTicks = blockEntity.getTicksPlayed();
		this.volume = 4.0F;
		this.attenuation = SoundInstance.Attenuation.LINEAR;
		this.x = blockEntity.getBlockPos().getX() + 0.5;
		this.y = blockEntity.getBlockPos().getY() + 0.5;
		this.z = blockEntity.getBlockPos().getZ() + 0.5;
	}

	public boolean belongsTo(final CrankRecordPlayerBlockEntity blockEntity) {
		return this.blockEntity == blockEntity && this.playthrough == blockEntity.getPlaythrough();
	}

	@Override
	public void tick() {
		if (this.blockEntity.isRemoved() || this.playthrough != this.blockEntity.getPlaythrough() || this.blockEntity.getTheItem().isEmpty()) {
			this.stop();
			return;
		}

		CrankRecordPlayerAudioStream currentStream = this.stream;
		if (currentStream != null) {
			currentStream.setPlaying(this.blockEntity.getBlockState().getValue(CrankRecordPlayerBlock.PLAYING));
		}
	}

	/** Keeps the song's place even with the Jukebox/Note Blocks volume at 0, instead of being skipped and retried. */
	@Override
	public boolean canStartSilent() {
		return true;
	}

	@Override
	public CompletableFuture<AudioStream> getAudioStream(final SoundBufferLibrary library, final Identifier id, final boolean repeatInstantly) {
		return library.getStream(id, false).thenApply(inner -> {
			try {
				CrankRecordPlayerAudioStream wrapped = CrankRecordPlayerAudioStream.startingAt(inner, this.startTicks);
				wrapped.setPlaying(this.blockEntity.getBlockState().getValue(CrankRecordPlayerBlock.PLAYING));
				this.stream = wrapped;
				return wrapped;
			} catch (final Exception e) {
				throw new CompletionException(e);
			}
		});
	}
}
