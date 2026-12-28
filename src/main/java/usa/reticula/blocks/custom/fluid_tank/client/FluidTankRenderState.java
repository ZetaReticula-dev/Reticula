package usa.reticula.blocks.custom.fluid_tank.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import org.jspecify.annotations.Nullable;

/** See {@link FluidTankRenderer}. A null {@code sprite} means there's no fluid to draw. */
public class FluidTankRenderState extends BlockEntityRenderState {
	public @Nullable TextureAtlasSprite sprite;
	public int color;
	public int light;
	public int width;
	public int height;
	public float level;
}
