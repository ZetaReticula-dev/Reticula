package usa.reticula.blocks.custom.smelting.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.smelting.SmelterTankBlockEntity;

/**
 * The lava behind a fuel tank's glass: a box of vanilla's animated {@code lava_still}, 2 px in from every wall, whose top
 * rises with the tank's fill level. The level is mapped onto the window's height (fireclay_fuel_tank.png's glass runs
 * from 3 to 13 px up the face) so an empty tank shows no lava and a full one fills the window to its top. Tanks with
 * an opaque texture (cinder) hide the box, so they need no special case.
 */
public class SmelterTankRenderer implements BlockEntityRenderer<SmelterTankBlockEntity, SmelterTankRenderState> {
	private static final float PX = 1.0F / 16.0F;
	private static final float WINDOW_BOTTOM = 3.0F;
	private static final float WINDOW_TOP = 13.0F;
	private static final SpriteId LAVA = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace("block/lava_still"));

	private final SpriteGetter sprites;

	public SmelterTankRenderer(final BlockEntityRendererProvider.Context context) {
		this.sprites = context.sprites();
	}

	@Override
	public SmelterTankRenderState createRenderState() {
		return new SmelterTankRenderState();
	}

	@Override
	public void extractRenderState(final SmelterTankBlockEntity blockEntity, final SmelterTankRenderState state, final float partialTicks,
			final Vec3 cameraPosition, final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		state.fill = Math.clamp(blockEntity.fillFraction(), 0.0F, 1.0F);
	}

	@Override
	public void submit(final SmelterTankRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		if (state.fill <= 0.0F) {
			return;
		}
		final float top = WINDOW_BOTTOM + (WINDOW_TOP - WINDOW_BOTTOM) * state.fill;
		MoltenGeometry.box(collector, poseStack, this.sprites.get(LAVA), 2 * PX, 2 * PX, 2 * PX, 14 * PX, top * PX, 14 * PX, true, 1.0F);
	}
}
