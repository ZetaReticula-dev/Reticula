package usa.reticula.blocks.custom.lagoon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableFeaturePlacerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.lighting.LightEngine;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * The springy ground of a sky lagoon. The bounce itself is the {@code bounceRestitution} property; {@link #fallOn} is
 * copied from {@code SlimeBlock} so landing doesn't hurt. Spreading to loam and
 * dying back under cover or water follow the light and distance rules of vanilla grass ({@code SpreadingSnowyBlock}).
 */
public class LagoonTurfBlock extends BonemealableFeaturePlacerBlock {
	private static final int SPREAD_LIGHT = 9;
	private static final int SPREAD_ATTEMPTS = 4;

	public LagoonTurfBlock(final ResourceKey<Feature> bonemealFeature, final BlockBehaviour.Properties properties) {
		super(bonemealFeature, properties);
	}

	@Override
	public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
		if (!entity.isSuppressingBounce()) {
			entity.causeFallDamage(fallDistance, 0.0F, level.damageSources().fall());
		} else {
			super.fallOn(level, state, pos, entity, fallDistance);
		}
	}

	private static boolean canStayTurf(final BlockState state, final LevelReader level, final BlockPos pos) {
		final BlockState above = level.getBlockState(pos.above());
		return !above.getFluidState().isFull()
				&& LightEngine.getLightDampeningInto(state, above, Direction.UP, above.getLightDampening()) < 15;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (!canStayTurf(state, level, pos)) {
			level.setBlockAndUpdate(pos, ReticulaBlocks.LAGOON_LOAM.defaultBlockState());
			return;
		}
		if (level.getMaxLocalRawBrightness(pos.above()) < SPREAD_LIGHT) {
			return;
		}
		for (int attempt = 0; attempt < SPREAD_ATTEMPTS; attempt++) {
			final BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
			if (level.getBlockState(target).is(ReticulaBlocks.LAGOON_LOAM) && canStayTurf(state, level, target)
					&& !level.getFluidState(target.above()).is(FluidTags.WATER)) {
				level.setBlockAndUpdate(target, this.defaultBlockState());
			}
		}
	}
}
