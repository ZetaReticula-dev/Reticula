package usa.reticula.blocks.custom.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableFeaturePlacerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.lighting.LightEngine;

/**
 * The living ground of the alien End biomes: a skin grown over end stone. Bone meal is vanilla's
 * {@link BonemealableFeaturePlacerBlock} (the moss block's), sprouting this biome's undergrowth from its feature key.
 * The die-back is copied from {@code NyliumBlock}: covered by something opaque, it turns back into end stone.
 */
public class EndSodBlock extends BonemealableFeaturePlacerBlock {
	public EndSodBlock(final ResourceKey<Feature> bonemealFeature, final BlockBehaviour.Properties properties) {
		super(bonemealFeature, properties);
	}

	private static boolean canStaySod(final BlockState state, final LevelReader level, final BlockPos pos) {
		final BlockState aboveState = level.getBlockState(pos.above());
		return LightEngine.getLightDampeningInto(state, aboveState, Direction.UP, aboveState.getLightDampening()) < 15;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (!canStaySod(state, level, pos)) {
			level.setBlockAndUpdate(pos, Blocks.END_STONE.defaultBlockState());
		}
	}
}
