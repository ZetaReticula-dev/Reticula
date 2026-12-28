package usa.reticula.blocks.custom.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;

/** The disc on the record player's platter, and how far the disc and crank have turned - see {@link CrankRecordPlayerRenderer}. */
public class CrankRecordPlayerRenderState extends BlockEntityRenderState {
	public final ItemStackRenderState disc = new ItemStackRenderState();
	public float discAngle;
	public float crankAngle;
	public Direction facing = Direction.NORTH;
}
