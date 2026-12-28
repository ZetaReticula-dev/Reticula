package usa.reticula.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

import usa.reticula.Reticula;

/**
 * Swaps some of a tree's outer leaves for another leaf block: each leaf with air on at least one side is replaced by
 * {@link #provider}'s state with chance {@link #probability}; leaves buried inside the canopy are never touched. The
 * apple trees use it for their flowering leaves, so blossoms and fruit show on the outside of the crown (where
 * vanilla's weighted foliage_provider would also bury half of them inside), while the outside stays a mix rather than
 * a solid shell of flowering leaves.
 * <p>
 * Runs as a decorator rather than a foliage_provider because a provider picks each state before the canopy exists, so
 * it can't know which leaves end up on the outside. List it before {@code reticula:hanging_fruit} so the
 * fruit sees the swapped leaves. TreeFeature's distance pass skips every position a
 * decorator wrote to, so each leaf is written back here with its own distance to the trunk; left at the default 7 it
 * would decay.
 * <p>
 * JSON: {@code {"type": "reticula:outer_leaves", "provider": {...block state provider...}, "probability": 0.4}}.
 */
public class OuterLeavesDecorator extends TreeDecorator {
	public static final MapCodec<OuterLeavesDecorator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			BlockStateProvider.CODEC.fieldOf("provider").forGetter(d -> d.provider),
			Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(d -> d.probability))
			.apply(i, OuterLeavesDecorator::new));

	public static final TreeDecoratorType<OuterLeavesDecorator> TYPE = Registry.register(BuiltInRegistries.TREE_DECORATOR_TYPE,
			Reticula.id("outer_leaves"), new TreeDecoratorType<>(CODEC));

	private final Holder<BlockStateProvider> provider;
	private final float probability;

	public OuterLeavesDecorator(final Holder<BlockStateProvider> provider, final float probability) {
		this.provider = provider;
		this.probability = probability;
	}

	/** Loads the class so {@link #TYPE} is registered before datapacks (and their tree features) are read. */
	public static void bootstrap() {
	}

	@Override
	public void place(final TreeDecorator.Context context) {
		for (final BlockPos leafPos : context.leaves()) {
			final boolean swap = isOuter(context, leafPos) && context.random().nextFloat() < this.probability;
			final BlockState state = swap ? this.provider.value().getState(context.level(), context.random(), leafPos)
					: context.level().getBlockState(leafPos);
			context.setBlock(leafPos, state.setValue(LeavesBlock.DISTANCE, distanceToTrunk(context, leafPos)));
		}
	}

	/** Steps to the nearest log, which in a canopy without holes is what vanilla's flood fill would find. */
	private static int distanceToTrunk(final TreeDecorator.Context context, final BlockPos pos) {
		int distance = LeavesBlock.DECAY_DISTANCE;
		for (final BlockPos log : context.logs()) {
			distance = Math.min(distance, pos.distManhattan(log));
		}
		return Math.max(distance, 1);
	}

	private static boolean isOuter(final TreeDecorator.Context context, final BlockPos pos) {
		for (final Direction direction : Direction.values()) {
			if (context.isAir(pos.relative(direction))) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected TreeDecoratorType<?> type() {
		return TYPE;
	}
}
