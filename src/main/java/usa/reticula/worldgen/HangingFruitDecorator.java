package usa.reticula.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.FloweringLeavesBlock;

/**
 * Hangs fruit under a freshly generated tree, so naturally spawned fruit trees start out already bearing: for each of
 * the tree's leaves that is {@link #leaves} (at {@link FloweringLeavesBlock#GROWN}, if it's a flowering one) with air directly below, places
 * {@link #fruit}'s state there with chance {@link #probability} - the same spot FloweringLeavesBlock.randomTick() grows a
 * hanging fruit into later. Only the wild tree features use it ({@code apple_tree_wild}, {@code apple_tree_fancy_wild}, {@code <colour>_snapnut_tree});
 * the sapling's features leave it out, so a grown sapling starts bare and budding.
 * <p>
 * JSON: {@code {"type": "reticula:hanging_fruit", "leaves": "...", "fruit": {...block state provider...}, "probability": 1.0}}.
 */
public class HangingFruitDecorator extends TreeDecorator {
	public static final MapCodec<HangingFruitDecorator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			BuiltInRegistries.BLOCK.byNameCodec().fieldOf("leaves").forGetter(d -> d.leaves),
			BlockStateProvider.CODEC.fieldOf("fruit").forGetter(d -> d.fruit),
			Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(d -> d.probability))
			.apply(i, HangingFruitDecorator::new));

	public static final TreeDecoratorType<HangingFruitDecorator> TYPE = Registry.register(BuiltInRegistries.TREE_DECORATOR_TYPE,
			Reticula.id("hanging_fruit"), new TreeDecoratorType<>(CODEC));

	private final Block leaves;
	private final Holder<BlockStateProvider> fruit;
	private final float probability;

	public HangingFruitDecorator(final Block leaves, final Holder<BlockStateProvider> fruit, final float probability) {
		this.leaves = leaves;
		this.fruit = fruit;
		this.probability = probability;
	}

	/** Loads the class so {@link #TYPE} is registered before datapacks (and their tree features) are read. */
	public static void bootstrap() {
	}

	@Override
	public void place(final TreeDecorator.Context context) {
		for (BlockPos leafPos : context.leaves()) {
			BlockPos below = leafPos.below();
			if (context.checkBlock(leafPos, s -> s.is(this.leaves)
					&& (!s.hasProperty(FloweringLeavesBlock.AGE) || s.getValue(FloweringLeavesBlock.AGE) == FloweringLeavesBlock.GROWN))
					&& context.isAir(below) && context.random().nextFloat() < this.probability) {
				context.setBlock(below, this.fruit.value().getState(context.level(), context.random(), below));
			}
		}
	}

	@Override
	protected TreeDecoratorType<?> type() {
		return TYPE;
	}
}
