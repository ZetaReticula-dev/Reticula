package usa.reticula.particles.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/** A see-through puff that rises slowly, swells, and breaks up as it fades. */
public class SteamParticle extends SingleQuadParticle {
	private static final float START_ALPHA = 0.55F;
	private final SpriteSet sprites;

	private SteamParticle(final ClientLevel level, final double x, final double y, final double z, final double xSpeed, final double ySpeed, final double zSpeed, final SpriteSet sprites) {
		super(level, x, y, z, sprites.first());
		this.sprites = sprites;
		this.lifetime = 40 + this.random.nextInt(25);
		this.quadSize = 0.14F + this.random.nextFloat() * 0.06F;
		this.friction = 0.98F;
		// Steam slips past the lip and the spoon instead of catching on the block's collision box.
		this.hasPhysics = false;
		this.setParticleSpeed(xSpeed, ySpeed, zSpeed);
		this.setAlpha(START_ALPHA);
		this.setSpriteFromAge(sprites);
	}

	@Override
	public void tick() {
		super.tick();
		this.setSpriteFromAge(this.sprites);
		this.setAlpha(START_ALPHA * Math.clamp(2.0F * (1.0F - (float) this.age / this.lifetime), 0.0F, 1.0F));
	}

	@Override
	public float getQuadSize(final float partialTick) {
		return this.quadSize * (1.0F + (this.age + partialTick) / this.lifetime);
	}

	@Override
	public SingleQuadParticle.Layer getLayer() {
		return SingleQuadParticle.Layer.TRANSLUCENT;
	}

	public static class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public Provider(final SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(final SimpleParticleType type, final ClientLevel level, final double x, final double y, final double z, final double xSpeed, final double ySpeed, final double zSpeed, final RandomSource random) {
			return new SteamParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
		}
	}
}
