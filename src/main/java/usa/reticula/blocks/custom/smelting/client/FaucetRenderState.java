package usa.reticula.blocks.custom.smelting.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.smelting.MoltenMetal;

/** See {@link FaucetRenderer}. {@code metal} is null when not pouring. */
public class FaucetRenderState extends BlockEntityRenderState {
	public Direction facing = Direction.NORTH;
	public @Nullable MoltenMetal metal;
	/** Where the falling stream ends, in pixels relative to the faucet's own floor (negative = in the block below). */
	public float streamBottom = -12.0F;
}
