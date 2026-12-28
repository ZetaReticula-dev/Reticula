package usa.reticula.blocks.custom.client;

import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.PlayerModelType;

/** Which way the statue faces and which skin/model to render it with - see {@link StatueRenderer}. */
public class StatueRenderState extends BlockEntityRenderState {
	public Direction facing = Direction.NORTH;
	public RenderType renderType = PlayerSkinRenderCache.DEFAULT_PLAYER_SKIN_RENDER_TYPE;
	public PlayerModelType modelType = PlayerModelType.WIDE;
}
