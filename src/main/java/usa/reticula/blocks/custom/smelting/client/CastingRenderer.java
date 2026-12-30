package usa.reticula.blocks.custom.smelting.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.core.component.DataComponents;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.smelting.CastingBlockEntity;
import usa.reticula.blocks.custom.smelting.Molds;
import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.items.custom.forging.MoldItem;
import usa.reticula.items.custom.forging.ForgePartShape;

/**
 * Table: whatever lies in the top's 2-pixel-deep hole (mold, clay, bucket or part) is drawn flat and exactly
 * one pixel thick, resting on the hole's floor. Molds span the hole; parts, ingots and nuggets are drawn at the same scale
 * and moved so they lie exactly over their shape's hole ({@link TableItemHoles#shift}); anything else is smaller. A part pressed into
 * clay sits in it, flush with the clay (the clay is drawn already imprinted underneath); a finished result sits
 * the same way in a mold that survived the pour, level with its top.
 * Poured metal fills only the see-through pixels of what's in the hole, one pixel deep ({@link #submitPour}); a bucket
 * hides it. While a full pour cools, the result fades in
 * just above its surface, and over the last quarter the pour fades out, as in Tinkers' Construct. The molten textures already glow
 * their metal's real red-hot colour, so the cross-fade alone reads as the glow cooling to the metal's own colours. Basin: the metal rises from the basin floor to one pixel under its rim,
 * and the finished block fills that same space (the whole 12x12 hollow, squashed to 11 px tall).
 */
public class CastingRenderer implements BlockEntityRenderer<CastingBlockEntity, CastingRenderState> {
	private static final float PX = 1.0F / 16.0F;
	private static final float HOLE_FLOOR = 14 * PX;
	private static final float HOLE_WIDTH = 14 * PX;
	private static final float ITEM_WIDTH = 0.75F;
	/** Fraction of the cooling time before the pour starts fading and the result stops being lit full bright (Tinkers' value). */
	private static final float COOL_PHASE = 0.75F;
	/**
	 * Lifts a cooling result just above the pour's surface: under it, the opaque metal would hide it for most of the
	 * cooling time. Above, it fades in over the metal, which shows through it until it is solid. A finished result in a
	 * surviving mold keeps the same hairline lift, because gold and copper nuggets and netherite scrap don't have quite
	 * their hole's outline and would z-fight with the mold where they overlap it.
	 */
	private static final float OVER_POUR = 0.002F;
	private static final float BASIN_FLOOR = 4 * PX;
	private static final float BASIN_WIDTH = 12 * PX;
	/** Where a full basin's metal, and so the cooled block, stops: one pixel under the rim. */
	private static final float BASIN_SOLID_TOP = 15 * PX;
	/** Keeps the block's faces just off the basin's inner walls and floor so they never z-fight. */
	private static final float BASIN_INSET = 0.002F;

	private final ItemModelResolver itemModelResolver;
	private final SpriteGetter sprites;

	public CastingRenderer(final BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
		this.sprites = context.sprites();
	}

	@Override
	public CastingRenderState createRenderState() {
		return new CastingRenderState();
	}

	@Override
	public void extractRenderState(final CastingBlockEntity blockEntity, final CastingRenderState state, final float partialTicks, final Vec3 cameraPosition,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		final int seed = (int) blockEntity.getBlockPos().asLong();
		// Items laid flat skip FIXED: its 180 degree spin (made for item frames) would show them turned and mirrored. With no
		// display transform, tipping an item back puts its texture's top edge north, so from the south it reads exactly as
		// in the inventory. A basin's block stands upright, which is what FIXED is for.
		final ItemDisplayContext outputContext = blockEntity.isBasin() ? ItemDisplayContext.FIXED : ItemDisplayContext.NONE;
		// While a part is pressed in, the clay under it already shows its hole, so the part sits flush in the clay. Clay with
		// nothing pressed in yet is drawn as a slab of clay rather than a ball.
		final ForgePartShape pressedShape = Molds.pressShape(blockEntity.pressed());
		final ItemStack onTable = !Molds.isClay(blockEntity.onTable()) ? blockEntity.onTable() : pressedShape != null ? Molds.imprint(pressedShape) : claySlab();
		this.itemModelResolver.updateForTopItem(state.onTable, onTable, ItemDisplayContext.NONE, blockEntity.getLevel(), null, seed);
		this.itemModelResolver.updateForTopItem(state.output, blockEntity.output(), outputContext, blockEntity.getLevel(), null, seed + 1);
		this.itemModelResolver.updateForTopItem(state.pressed, blockEntity.pressed(), ItemDisplayContext.NONE, blockEntity.getLevel(), null, seed + 2);
		this.itemModelResolver.updateForTopItem(state.pending, blockEntity.pending(), outputContext, blockEntity.getLevel(), null, seed + 3);
		state.moldFillsHole = blockEntity.onTable().getItem() instanceof MoldItem || Molds.isClay(blockEntity.onTable());
		state.metalHidden = blockEntity.onTable().is(Items.BUCKET);
		state.basin = blockEntity.isBasin();
		state.metal = blockEntity.metal();
		state.fill = blockEntity.fillFraction();
		state.cooled = blockEntity.cooledFraction(partialTicks);
		// Tinkers' Construct's CastingBlockEntityRenderer: the result fades in over the whole cooling time and the pour
		// fades away over the last quarter. Tinkers' also tints the result #B06020 orange while hot; ours is left untinted
		// because the molten textures already glow red-hot, and the orange dipped darker than both the glow and the metal.
		final float heat = state.cooled <= COOL_PHASE ? 1.0F : (1.0F - state.cooled) / (1.0F - COOL_PHASE);
		state.metalOpacity = heat;
		state.pendingColor = ARGB.color(Math.round(255 * state.cooled), 0xFF, 0xFF, 0xFF);
		// Hot metal glows: the result is lit full bright like the pour while hot, and takes the world's light as it cools,
		// so it never turns muddy in shade or at night (Tinkers' uses world light, which only shows in the daytime).
		state.pendingLight = glowLight(state.lightCoords, heat);
		state.pendingShift = shiftOf(blockEntity.pending());
		state.pendingFullSize = Molds.shapeOf(blockEntity.pending()) != null || blockEntity.pending().getItem() instanceof MoldItem || isCube(state.pending);
		state.onTableShift = shiftOf(blockEntity.onTable());
		state.outputShift = shiftOf(blockEntity.output());
		state.pressedShift = pressedShape == null ? TableItemHoles.NO_SHIFT : TableItemHoles.shift(blockEntity.pressed(), pressedShape);
		state.onTableFullSize = state.moldFillsHole || Molds.shapeOf(blockEntity.onTable()) != null;
		state.outputFullSize = Molds.shapeOf(blockEntity.output()) != null || blockEntity.output().getItem() instanceof MoldItem || isCube(state.output);
		state.holes = state.metal == null || state.basin || state.metalHidden ? null
				: shifted(TableItemHoles.of(blockEntity.onTable()), state.onTableShift);
	}

	/** Clay wearing the flat, full-size {@code blank_clay_mold} item model (there is no such item). */
	private static ItemStack claySlab() {
		final ItemStack slab = new ItemStack(Items.CLAY_BALL);
		slab.set(DataComponents.ITEM_MODEL, Reticula.id("blank_clay_mold"));
		return slab;
	}

	/** Whether this is drawn as a full block rather than a flat item. */
	private static boolean isCube(final ItemStackRenderState item) {
		return !item.isEmpty() && item.usesBlockLight();
	}

	private static int glowLight(final int world, final float heat) {
		return LightCoordsUtil.pack(Math.round(Mth.lerp(heat, LightCoordsUtil.block(world), 15)),
				Math.round(Mth.lerp(heat, LightCoordsUtil.sky(world), 15)));
	}

	private static int[] shiftOf(final ItemStack stack) {
		final ForgePartShape shape = Molds.shapeOf(stack);
		return shape == null ? TableItemHoles.NO_SHIFT : TableItemHoles.shift(stack, shape);
	}

	/** The see-through mask as it lies on the table once moved by {@code shift}; pixels moved in from outside are open. */
	private static boolean @Nullable [] shifted(final boolean @Nullable [] holes, final int[] shift) {
		if (holes == null || shift == TableItemHoles.NO_SHIFT) {
			return holes;
		}
		final boolean[] out = new boolean[256];
		for (int y = 0; y < 16; y++) {
			for (int x = 0; x < 16; x++) {
				final int sx = x - shift[0];
				final int sy = y - shift[1];
				out[y * 16 + x] = sx < 0 || sy < 0 || sx > 15 || sy > 15 || holes[sy * 16 + sx];
			}
		}
		return out;
	}

	@Override
	public void submit(final CastingRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		final MoltenMetal metal = state.metal;
		if (state.basin) {
			if (metal != null && state.metalOpacity > 0.0F) {
				MoltenGeometry.box(collector, poseStack, this.sprites, metal, 2 * PX, BASIN_FLOOR, 2 * PX, 14 * PX,
						BASIN_FLOOR + (BASIN_SOLID_TOP - BASIN_FLOOR) * state.fill, 14 * PX, false, state.metalOpacity);
			}
			if (!state.output.isEmpty()) {
				submitBasinBlock(state.output, poseStack, collector, state.lightCoords, 0.0F);
			} else if (state.cooled > 0.0F && !state.pending.isEmpty()) {
				submitBasinBlock(state.pending, poseStack, new TintedItemCollector(collector, state.pendingColor), state.pendingLight,
						BASIN_INSET + OVER_POUR);
			}
			return;
		}

		// A mold that survives the pour stays in the hole and the result sits in it, level with its top.
		if (!state.onTable.isEmpty()) {
			submitFlat(state.onTable, state.onTableFullSize ? HOLE_WIDTH : ITEM_WIDTH, state.onTableShift, HOLE_FLOOR, poseStack, collector,
					state.lightCoords);
		}
		if (!state.output.isEmpty()) {
			submitFlat(state.output, state.outputFullSize ? HOLE_WIDTH : ITEM_WIDTH, state.outputShift,
					state.onTable.isEmpty() ? HOLE_FLOOR : HOLE_FLOOR + OVER_POUR, poseStack, collector, state.lightCoords);
		}
		if (!state.pressed.isEmpty()) {
			submitFlat(state.pressed, HOLE_WIDTH, state.pressedShift, HOLE_FLOOR, poseStack, collector, state.lightCoords);
		}
		if (state.cooled > 0.0F && !state.pending.isEmpty() && state.output.isEmpty()) {
			// In the pour's own pixel, where the metal is and where the result will finally lie.
			submitFlat(state.pending, state.pendingFullSize ? HOLE_WIDTH : ITEM_WIDTH, state.pendingShift, HOLE_FLOOR + OVER_POUR, poseStack,
					new TintedItemCollector(collector, state.pendingColor), state.pendingLight);
		}
		if (metal != null && !state.metalHidden && state.metalOpacity > 0.0F) {
			this.submitPour(state, metal, poseStack, collector);
		}
	}

	/**
	 * Fills the basin's 12x12 hollow from its floor up to where the metal stopped, one pixel under the rim, plus
	 * {@code raise} on top. The FIXED block model is half a block across, centred on the origin, hence the doubling.
	 */
	private static void submitBasinBlock(final ItemStackRenderState item, final PoseStack poseStack, final SubmitNodeCollector collector, final int light,
			final float raise) {
		final float width = BASIN_WIDTH - 2 * BASIN_INSET;
		final float height = BASIN_SOLID_TOP - BASIN_FLOOR - BASIN_INSET + raise;
		poseStack.pushPose();
		poseStack.translate(0.5F, BASIN_FLOOR + height / 2.0F, 0.5F);
		poseStack.scale(width * 2.0F, height * 2.0F, width * 2.0F);
		item.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}

	/**
	 * The pour rises one pixel, from the hole's floor to the top of what lies in it, and only where that item is
	 * see-through: the shape's hole in a mold, or around a part a netherite scrap mold is being poured over (plus the strip of hole
	 * the smaller part leaves bare). Pixels map the way {@link #submitFlat} lays the item down: texture row 0 north,
	 * column 0 west. One box per run of see-through pixels in a row.
	 */
	private void submitPour(final CastingRenderState state, final MoltenMetal metal, final PoseStack poseStack, final SubmitNodeCollector collector) {
		final float top = HOLE_FLOOR + Math.max(0.05F, state.fill) * PX;
		final boolean[] holes = state.holes;
		if (holes == null) {
			// Over an item whose outline is unknown, a full pour ends level with its top, so it takes half the result's hairline lift.
			final float cover = state.onTable.isEmpty() ? top : top + OVER_POUR / 2.0F;
			MoltenGeometry.box(collector, poseStack, this.sprites, metal, PX, HOLE_FLOOR, PX, 15 * PX, cover, 15 * PX, false, state.metalOpacity);
			return;
		}
		final float width = state.onTableFullSize ? HOLE_WIDTH : ITEM_WIDTH;
		final float origin = 0.5F - width / 2.0F;
		final float texel = width / 16.0F;
		for (int row = 0; row < 16; row++) {
			int run = -1;
			for (int column = 0; column <= 16; column++) {
				final boolean open = column < 16 && holes[row * 16 + column];
				if (open && run < 0) {
					run = column;
				} else if (!open && run >= 0) {
					MoltenGeometry.box(collector, poseStack, this.sprites, metal, origin + run * texel, HOLE_FLOOR, origin + row * texel,
							origin + column * texel, top, origin + (row + 1) * texel, false, state.metalOpacity);
					run = -1;
				}
			}
		}
		final float inner = origin + width;
		if (origin > PX) {
			MoltenGeometry.box(collector, poseStack, this.sprites, metal, PX, HOLE_FLOOR, PX, 15 * PX, top, origin, false, state.metalOpacity);
			MoltenGeometry.box(collector, poseStack, this.sprites, metal, PX, HOLE_FLOOR, inner, 15 * PX, top, 15 * PX, false, state.metalOpacity);
			MoltenGeometry.box(collector, poseStack, this.sprites, metal, PX, HOLE_FLOOR, origin, origin, top, inner, false, state.metalOpacity);
			MoltenGeometry.box(collector, poseStack, this.sprites, metal, inner, HOLE_FLOOR, origin, 15 * PX, top, inner, false, state.metalOpacity);
		}
	}

	/**
	 * Lays an item flat with its bottom at {@code bottom}, texture top edge north, moved {@code shift} texels (of this
	 * width) east/south. An item model is a 1/16-deep extrusion centred on its origin, so after tipping it over the vertical
	 * scale stays 1 (one pixel thick) and it is raised by half a pixel. A block (reinforced glass) is squashed to that thickness.
	 */
	private static void submitFlat(final ItemStackRenderState item, final float width, final int[] shift, final float bottom,
			final PoseStack poseStack, final SubmitNodeCollector collector, final int light) {
		final float texel = width / 16.0F;
		poseStack.pushPose();
		poseStack.translate(0.5F + shift[0] * texel, bottom + PX / 2.0F, 0.5F + shift[1] * texel);
		poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(-90.0F)));
		poseStack.scale(width, width, isCube(item) ? PX : 1.0F);
		item.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}
}
