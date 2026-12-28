package usa.reticula.blocks.custom.smelting.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

/** See {@link SmelterTankRenderer}. {@code fill} is the tank's lava over its capacity, 0-1. */
public class SmelterTankRenderState extends BlockEntityRenderState {
	public float fill;
}
