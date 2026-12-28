package usa.reticula.entities.custom.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SnowGolemRenderer;
import net.minecraft.client.renderer.entity.state.SnowGolemRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.golem.SnowGolem;

import usa.reticula.Reticula;
import usa.reticula.entities.custom.Snowman;

/**
 * Vanilla's snow golem renderer and model with the skin picked by the snowman's face variant (see
 * {@link Snowman#getVariant}). The pumpkin head layer stays but never draws, since snowmen never have a pumpkin.
 */
public class SnowmanRenderer extends SnowGolemRenderer {
	private final Identifier[] textures;

	/**
	 * Variant {@code n} is read from {@code textures/entity/snowman/variant/<variantPrefix>_<n>.png}.
	 */
	public SnowmanRenderer(final EntityRendererProvider.Context context, final String variantPrefix) {
		super(context);
		this.textures = new Identifier[Snowman.VARIANT_COUNT];
		for (int variant = 0; variant < Snowman.VARIANT_COUNT; variant++) {
			this.textures[variant] = Reticula.id("textures/entity/snowman/variant/" + variantPrefix + "_" + variant + ".png");
		}
	}

	@Override
	public SnowGolemRenderState createRenderState() {
		return new SnowmanRenderState();
	}

	@Override
	public void extractRenderState(final SnowGolem entity, final SnowGolemRenderState state, final float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		if (entity instanceof final Snowman snowman && state instanceof final SnowmanRenderState snowmanState) {
			snowmanState.variant = snowman.getVariant();
		}
	}

	@Override
	public Identifier getTextureLocation(final SnowGolemRenderState state) {
		return this.textures[state instanceof final SnowmanRenderState snowmanState ? snowmanState.variant : 0];
	}

	public static class SnowmanRenderState extends SnowGolemRenderState {
		public int variant;
	}
}
