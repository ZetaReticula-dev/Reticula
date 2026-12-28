package usa.reticula.blocks.custom.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

/** See {@link CuttingBoardRenderer}. */
public class CuttingBoardRenderState extends BlockEntityRenderState {
	public final ItemStackRenderState item = new ItemStackRenderState();
	public float yRot;
	public boolean block;
}
