package usa.reticula.blocks.custom.client;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Vanilla's foliage tint with each channel scaled, so a leaf keeps its own hue next to oak while still following the
 * biome. Done here and not in the texture because the blue these hues need is more than a texture pixel can hold.
 * The inventory icons repeat the result as a constant in {@code items/*_leaves.json}.
 */
public record ScaledFoliageTintSource(float red, float green, float blue) implements BlockTintSource {
	private static final BlockTintSource FOLIAGE = BlockTintSources.foliage();

	@Override
	public int color(final BlockState state) {
		return this.scale(FOLIAGE.color(state));
	}

	@Override
	public int colorInWorld(final BlockState state, final BlockAndTintGetter level, final BlockPos pos) {
		return this.scale(FOLIAGE.colorInWorld(state, level, pos));
	}

	private int scale(final int color) {
		return ARGB.scaleRGB(color, this.red, this.green, this.blue);
	}
}
