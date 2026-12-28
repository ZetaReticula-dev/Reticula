package usa.reticula.worldgen;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;

/**
 * A field someone gave up on years ago: a 7x7 ring of oak fence with gaps where posts fell, churned dirt inside gone
 * back to a mix of every wild crop, a collapsed scarecrow (fence post, hay bale, carved pumpkin) and a chest of
 * leftover seeds and tools. It is the plains' pointer toward the farming content: one visit shows a new player several
 * wild crops side by side. Needs a nearly flat 7x7 patch of dry ground or it places nothing.
 */
public record OvergrownFarmFeature() implements Feature {
	public static final OvergrownFarmFeature INSTANCE = new OvergrownFarmFeature();
	public static final MapCodec<OvergrownFarmFeature> CODEC = MapCodec.unit(INSTANCE);
	public static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, Reticula.id("chests/overgrown_farm"));
	private static final int RADIUS = 3;

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("overgrown_farm"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<OvergrownFarmFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		if (!LandmarkPlacement.flatEnough(level, origin, RADIUS)) {
			return false;
		}
		final Block[] crops = {ReticulaBlocks.WILD_ONIONS, ReticulaBlocks.WILD_CARROTS, ReticulaBlocks.WILD_POTATOES, ReticulaBlocks.WILD_CABBAGES,
				ReticulaBlocks.WILD_BEETROOTS, ReticulaBlocks.WILD_WHEAT};
		final int scarecrowX = random.nextBoolean() ? -2 : 2;
		final int scarecrowZ = random.nextBoolean() ? -2 : 2;
		BlockPos scarecrow = null;
		BlockPos chest = null;
		for (int dx = -RADIUS; dx <= RADIUS; dx++) {
			for (int dz = -RADIUS; dz <= RADIUS; dz++) {
				final BlockPos pos = LandmarkPlacement.surface(level, origin.getX() + dx, origin.getZ() + dz);
				final boolean edge = Math.abs(dx) == RADIUS || Math.abs(dz) == RADIUS;
				if (edge) {
					if (random.nextFloat() < 0.75F) {
						LandmarkPlacement.set(level, pos, Blocks.OAK_FENCE.defaultBlockState(), true);
					}
					continue;
				}
				LandmarkPlacement.set(level, pos.below(), random.nextFloat() < 0.4F ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.DIRT.defaultBlockState(), false);
				if (dx == scarecrowX && dz == scarecrowZ) {
					scarecrow = pos;
				} else if (dx == -scarecrowX && dz == -scarecrowZ) {
					chest = pos;
				} else if (random.nextFloat() < 0.55F) {
					final BlockState crop = crops[random.nextInt(crops.length)].defaultBlockState();
					if (crop.canSurvive(level, pos)) {
						LandmarkPlacement.set(level, pos, crop, false);
					}
				}
			}
		}
		// After the crops, so a toppled scarecrow lands on top of the field instead of being planted over.
		if (scarecrow != null) {
			this.placeScarecrow(level, random, scarecrow, scarecrowX > 0 ? Direction.WEST : Direction.EAST);
		}
		if (chest != null) {
			LandmarkPlacement.set(level, chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random)), false);
			LandmarkPlacement.loot(level, random, chest, LOOT);
		}
		return true;
	}

	/** Upright most of the time; a third have toppled, leaving the post with the hay and pumpkin fallen beside it. */
	private void placeScarecrow(final WorldGenLevel level, final RandomSource random, final BlockPos pos, final Direction fall) {
		final BlockState head = Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random));
		LandmarkPlacement.set(level, pos, Blocks.OAK_FENCE.defaultBlockState(), true);
		if (random.nextFloat() < 0.66F) {
			LandmarkPlacement.set(level, pos.above(), Blocks.HAY_BLOCK.defaultBlockState(), false);
			LandmarkPlacement.set(level, pos.above(2), head, false);
		} else {
			// Toward the field's centre, so the fallen pieces land inside the fence on ground this feature levelled.
			this.placeIfOpen(level, pos.relative(fall), Blocks.HAY_BLOCK.defaultBlockState());
			this.placeIfOpen(level, pos.relative(fall, 2), head);
		}
	}

	private void placeIfOpen(final WorldGenLevel level, final BlockPos pos, final BlockState state) {
		if (LandmarkPlacement.canStand(level, pos)) {
			LandmarkPlacement.set(level, pos, state, false);
		}
	}
}
