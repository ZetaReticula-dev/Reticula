package usa.reticula.blocks.custom.smelting.client;

import java.util.EnumSet;
import java.util.Set;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.smelting.MoltenMetal;

/** See {@link CastingChannelRenderer}. {@code metal} is null when nothing is running through. */
public class CastingChannelRenderState extends BlockEntityRenderState {
	public final Set<Direction> arms = EnumSet.noneOf(Direction.class);
	public @Nullable MoltenMetal metal;
	public boolean falling;
	/** Where the falling stream ends, as in {@link FaucetRenderState#streamBottom}. */
	public float streamBottom;
}
