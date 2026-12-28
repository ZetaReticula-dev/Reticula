package usa.reticula.entities.custom.client;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;

import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import org.jspecify.annotations.Nullable;

/**
 * Vanilla only honours a {@code .png.mcmeta} {@code animation} section for atlas sprites (blocks/items/particles);
 * a standalone entity texture is uploaded once by {@link net.minecraft.client.renderer.texture.TextureProvider2d} and
 * the strip is drawn whole. This splits the strip into frames the same way {@code SpriteContents} does (frame size
 * from {@link AnimationMetadataSection#calculateFrameSize}, frames read left-to-right then top-to-bottom) and
 * re-uploads the current frame from {@link #tick()}.
 * <p>
 * A {@link TextureProvider} registered per texture id through {@code TextureManager.registerProvider}, so the
 * manager loads it on first use and re-creates it on every resource reload, same as {@code TextureProvider2d}. 26.4
 * dropped {@code TickableTexture}, so {@link #tick()} is driven from a client tick event instead of the manager.
 * Sampler setup (blur/clamp from {@code texture} metadata) is copied from {@code TextureProvider2d}.
 * <p>
 * Only {@code width}/{@code height}/{@code frametime} are supported - no explicit {@code frames} list or
 * {@code interpolate}.
 */
public class AnimatedEntityTexture implements TextureProvider<AnimatedEntityTexture.Contents, AnimatedEntityTexture.Handle> {
	private @Nullable Handle current;

	@Override
	public Contents prepareState(final ResourceManager resourceManager, final Identifier identifier) throws IOException {
		final AnimationMetadataSection animation = resourceManager.getResourceOrThrow(identifier).metadata()
				.getSection(AnimationMetadataSection.TYPE)
				.orElse(null);
		return new Contents(TextureContents.load(resourceManager, identifier), animation);
	}

	@Override
	public Contents missingState() {
		return new Contents(TextureContents.createMissing(), null);
	}

	@Override
	public Handle createTexture(final Contents state, final Identifier identifier) {
		final NativeImage image = state.texture().image();
		final FrameSize size = state.animation() != null
				? state.animation().calculateFrameSize(image.getWidth(), image.getHeight())
				: new FrameSize(image.getWidth(), image.getHeight());

		final List<NativeImage> frames = new ArrayList<>();
		for (int y = 0; y + size.height() <= image.getHeight(); y += size.height()) {
			for (int x = 0; x + size.width() <= image.getWidth(); x += size.width()) {
				final NativeImage frameImage = new NativeImage(size.width(), size.height(), false);
				image.copyRect(frameImage, x, y, 0, 0, size.width(), size.height(), false, false);
				frames.add(frameImage);
			}
		}

		final AddressMode addressMode = state.texture().clamp() ? AddressMode.CLAMP_TO_EDGE : AddressMode.REPEAT;
		final FilterMode minMag = state.texture().blur() ? FilterMode.LINEAR : FilterMode.NEAREST;
		final GpuSampler sampler = RenderSystem.getSamplerCache().getSampler(addressMode, addressMode, minMag, minMag, false);
		final GpuDevice device = RenderSystem.getDevice();
		final GpuTexture texture = device.createTexture(identifier::toString, 5, GpuFormat.RGBA8_UNORM, size.width(), size.height(), 1, 1);
		final GpuTextureView textureView = device.createTextureView(texture);

		final Handle handle = new Handle(new TextureResources(texture, textureView, sampler), frames,
				state.animation() != null ? state.animation().defaultFrameTime() : 0);
		handle.upload();
		this.current = handle;
		return handle;
	}

	@Override
	public void dumpContents(final Identifier identifier, final Path outputDirectory, final Handle texture) {
		texture.resources.dumpContents(identifier, outputDirectory);
	}

	@Override
	public void releaseTexture(final Handle texture) {
		if (this.current == texture) {
			this.current = null;
		}
		texture.close();
	}

	public void tick() {
		if (this.current != null) {
			this.current.tick();
		}
	}

	public record Contents(TextureContents texture, @Nullable AnimationMetadataSection animation) implements TextureProvider.IntermediaryResources {
		@Override
		public void close() {
			this.texture.close();
		}
	}

	public static final class Handle implements TextureHandle {
		private final TextureResources resources;
		private final List<NativeImage> frames;
		private final int frameTime;
		private int frame;
		private int frameTicks;

		private Handle(final TextureResources resources, final List<NativeImage> frames, final int frameTime) {
			this.resources = resources;
			this.frames = frames;
			this.frameTime = frameTime;
		}

		@Override
		public GpuTextureView textureView() {
			return this.resources.textureView();
		}

		@Override
		public GpuSampler sampler() {
			return this.resources.sampler();
		}

		private void tick() {
			if (this.frames.size() <= 1 || this.frameTime <= 0) {
				return;
			}

			if (++this.frameTicks >= this.frameTime) {
				this.frameTicks = 0;
				this.frame = (this.frame + 1) % this.frames.size();
				this.upload();
			}
		}

		private void upload() {
			if (!this.frames.isEmpty()) {
				this.frames.get(this.frame).writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), this.resources.texture());
			}
		}

		private void close() {
			this.frames.forEach(NativeImage::close);
			this.frames.clear();
			this.resources.close();
		}
	}
}
