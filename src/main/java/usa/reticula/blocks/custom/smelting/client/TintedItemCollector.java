package usa.reticula.blocks.custom.smelting.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;

import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/**
 * Passes everything through to {@code delegate} except items, which it draws itself, see-through and tinted by
 * {@code color} (ARGB, multiplied into each quad's own tint), so a cooling cast's result can fade in glowing hot. This is
 * how Tinkers' Construct does it ({@code CastingItemRenderTypeBuffer} wraps the buffer an item renders into); since
 * 26.x items are submitted as quads rather than drawn into a buffer, the wrap moves up to the collector. Each quad keeps
 * its texture atlas but switches to {@code RenderTypes.itemTranslucent} so the alpha takes effect. Fabric mesh quads
 * (none of our results use them) are dropped by {@code FabricOrderedSubmitNodeCollector}'s default {@code submitItem}.
 */
final class TintedItemCollector implements SubmitNodeCollector {
	/**
	 * Submits in a later order than the default 0, so the item is drawn after anything around it (the pour). A
	 * see-through item drawn first would still write depth and hide whatever is behind it; drawn last it blends over it.
	 */
	private static final int DRAW_ORDER = 1;

	private final SubmitNodeCollector delegate;
	private final int color;

	TintedItemCollector(final SubmitNodeCollector delegate, final int color) {
		this.delegate = delegate;
		this.color = color;
	}

	@Override
	public void submitItem(final PoseStack poseStack, final ItemDisplayContext displayContext, final int lightCoords, final int overlayCoords,
			final int outlineColor, final int[] tintLayers, final ItemQuads quads, final ItemStackRenderState.FoilType foilType) {
		if (outlineColor != 0) {
			return;
		}
		for (final BakedQuad quad : quads.all()) {
			final BakedQuad.MaterialInfo material = quad.materialInfo();
			final int layerTint = material.isTinted() && material.tintIndex() < tintLayers.length ? tintLayers[material.tintIndex()] : -1;
			final QuadInstance instance = new QuadInstance();
			instance.setColor(ARGB.multiply(layerTint, this.color));
			instance.setLightCoords(lightCoords);
			instance.setOverlayCoords(overlayCoords);
			this.delegate.order(DRAW_ORDER).submitCustomGeometry(poseStack, RenderTypes.itemTranslucent(material.sprite().atlasLocation()),
					(pose, buffer) -> buffer.putBakedQuad(pose, quad, instance));
		}
	}

	@Override
	public OrderedSubmitNodeCollector order(final int order) {
		return this.delegate.order(order);
	}

	@Override
	public void submitShadow(final PoseStack poseStack, final float radius, final List<EntityRenderState.ShadowPiece> pieces) {
		this.delegate.submitShadow(poseStack, radius, pieces);
	}

	@Override
	public void submitNameTag(final PoseStack poseStack, final @Nullable Vec3 nameTagAttachment, final int offset, final Component name,
			final boolean seeThrough, final int lightCoords, final CameraRenderState camera) {
		this.delegate.submitNameTag(poseStack, nameTagAttachment, offset, name, seeThrough, lightCoords, camera);
	}

	@Override
	public void submitText(final PoseStack poseStack, final float x, final float y, final FormattedCharSequence string, final boolean dropShadow,
			final Font.DisplayMode displayMode, final int lightCoords, final int color, final int backgroundColor, final int outlineColor) {
		this.delegate.submitText(poseStack, x, y, string, dropShadow, displayMode, lightCoords, color, backgroundColor, outlineColor);
	}

	@Override
	public void submitTextBackground(final PoseStack poseStack, final float x0, final float y0, final float x1, final float y1, final int color,
			final Font.DisplayMode displayMode, final int lightCoords) {
		this.delegate.submitTextBackground(poseStack, x0, y0, x1, y1, color, displayMode, lightCoords);
	}

	@Override
	public void submitFlame(final PoseStack poseStack, final EntityRenderState renderState, final Quaternionf rotation) {
		this.delegate.submitFlame(poseStack, renderState, rotation);
	}

	@Override
	public void submitLeash(final PoseStack poseStack, final EntityRenderState.LeashState leashState) {
		this.delegate.submitLeash(poseStack, leashState);
	}

	@Override
	public <S> void submitModel(final Model<? super S> model, final S state, final PoseStack poseStack, final RenderType renderType, final int lightCoords,
			final int overlayCoords, final int tintedColor, final @Nullable UvMapping uvMapping, final int outlineColor) {
		this.delegate.submitModel(model, state, poseStack, renderType, lightCoords, overlayCoords, tintedColor, uvMapping, outlineColor);
	}

	@Override
	public <S> void submitCrumblingOverlay(final Model<? super S> model, final S state, final PoseStack poseStack, final RenderType renderType,
			final int lightCoords, final int overlayCoords, final int tintedColor, final ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
		this.delegate.submitCrumblingOverlay(model, state, poseStack, renderType, lightCoords, overlayCoords, tintedColor, crumblingOverlay);
	}

	@Override
	public void submitMovingBlock(final PoseStack poseStack, final MovingBlockRenderState movingBlockRenderState, final int outlineColor) {
		this.delegate.submitMovingBlock(poseStack, movingBlockRenderState, outlineColor);
	}

	@Override
	public void submitBlockModel(final PoseStack poseStack, final RenderType renderType, final List<BlockStateModelPart> parts, final int[] tintLayers,
			final int lightCoords, final int overlayCoords, final int outlineColor) {
		this.delegate.submitBlockModel(poseStack, renderType, parts, tintLayers, lightCoords, overlayCoords, outlineColor);
	}

	@Override
	public void submitBreakingBlockModel(final PoseStack poseStack, final List<BlockStateModelPart> parts, final int progress,
			final boolean isBlockTranslucent) {
		this.delegate.submitBreakingBlockModel(poseStack, parts, progress, isBlockTranslucent);
	}

	@Override
	public void submitShapeOutline(final PoseStack poseStack, final VoxelShape shape, final RenderType renderType, final int color, final float width,
			final boolean afterTerrain) {
		this.delegate.submitShapeOutline(poseStack, shape, renderType, color, width, afterTerrain);
	}

	@Override
	public void submitCustomGeometry(final PoseStack poseStack, final RenderType renderType, final SubmitNodeCollector.CustomGeometryRenderer renderer) {
		this.delegate.submitCustomGeometry(poseStack, renderType, renderer);
	}

	@Override
	public void submitQuadParticleGroup(final QuadParticleRenderState particles) {
		this.delegate.submitQuadParticleGroup(particles);
	}

	@Override
	public void submitGizmoPrimitives(final DrawableGizmoPrimitives.Group group, final CameraRenderState camera, final boolean onTop) {
		this.delegate.submitGizmoPrimitives(group, camera, onTop);
	}
}
