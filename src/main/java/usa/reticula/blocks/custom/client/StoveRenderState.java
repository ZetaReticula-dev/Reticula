package usa.reticula.blocks.custom.client;

import java.util.Collections;
import java.util.List;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;

/** Which way the stove faces and the items currently cooking on top of it - see {@link StoveRenderer}. */
public class StoveRenderState extends BlockEntityRenderState {
	public List<ItemStackRenderState> items = Collections.emptyList();
	public Direction facing = Direction.NORTH;
}
