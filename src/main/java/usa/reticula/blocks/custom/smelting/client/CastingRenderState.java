package usa.reticula.blocks.custom.smelting.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.smelting.MoltenMetal;

/** See {@link CastingRenderer}. {@code metal} is null when nothing is poured. */
public class CastingRenderState extends BlockEntityRenderState {
	public final ItemStackRenderState onTable = new ItemStackRenderState();
	public final ItemStackRenderState output = new ItemStackRenderState();
	public final ItemStackRenderState pressed = new ItemStackRenderState();
	/** What a cooling pour will become, faded in under the metal. */
	public final ItemStackRenderState pending = new ItemStackRenderState();
	public boolean castFillsHole;
	public boolean metalHidden;
	public boolean basin;
	public @Nullable MoltenMetal metal;
	public float fill;
	/** 0 when the pour fills to 1 when about to set. */
	public float cooled;
	/** See {@link CastingRenderer#submit}: the pour's opacity and the fading-in result's tint (ARGB). */
	public float metalOpacity = 1.0F;
	public int pendingColor;
	public int pendingLight;
	/** See-through pixels of the item on the table, or null to fill the whole hole. */
	public boolean @Nullable [] holes;
	/** Texel offsets that put a part over its shape's hole; {0, 0} for anything else. */
	public int[] onTableShift = TableItemHoles.NO_SHIFT;
	public int[] outputShift = TableItemHoles.NO_SHIFT;
	public int[] pressedShift = TableItemHoles.NO_SHIFT;
	public int[] pendingShift = TableItemHoles.NO_SHIFT;
	/** Parts, ingots and nuggets are drawn at a cast's scale, so they are exactly the size of their hole. */
	public boolean onTableFullSize;
	public boolean outputFullSize;
	public boolean pendingFullSize;
}
