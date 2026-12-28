package usa.reticula.blocks.custom.cooking;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import usa.reticula.Reticula;

public final class HeatSources {
	public static final TagKey<Block> HEAT_SOURCES = TagKey.create(Registries.BLOCK, Reticula.id("heat_sources"));

	/** Whether the block at {@code pos} is a heat source that is actually burning (a campfire or stove that's out gives nothing). */
	public static boolean isHot(final BlockGetter level, final BlockPos pos) {
		final BlockState state = level.getBlockState(pos);
		return state.is(HEAT_SOURCES) && (!state.hasProperty(BlockStateProperties.LIT) || state.getValue(BlockStateProperties.LIT));
	}

	private HeatSources() {
	}
}
