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
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;

/**
 * The mod's signature landmark: a jungle coffee plantation gone wild. Three rows of wild coffee on churned podzol with
 * coarse-dirt paths between them, jungle fence posts at the corners, a drying rack (trapdoors laid on fence posts), a
 * cold campfire the beans were roasted over and a barrel of cherries and roasted beans. It is where a player learns
 * coffee exists. Needs a nearly flat 7x9 patch of dry ground; jungles rarely have one, so it is rare by nature too.
 */
public record CoffeePlantationFeature() implements Feature {
	public static final CoffeePlantationFeature INSTANCE = new CoffeePlantationFeature();
	public static final MapCodec<CoffeePlantationFeature> CODEC = MapCodec.unit(INSTANCE);
	public static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, Reticula.id("chests/coffee_plantation"));
	private static final int HALF_WIDTH = 3;
	private static final int HALF_LENGTH = 4;

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("coffee_plantation"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<CoffeePlantationFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos chunkOrigin) {
		final BlockPos origin = LandmarkPlacement.findFlat(level, chunkOrigin, HALF_LENGTH);
		if (origin == null) {
			return false;
		}
		final BlockState coffee = ReticulaBlocks.WILD_COFFEE.defaultBlockState();
		for (int dx = -HALF_WIDTH; dx <= HALF_WIDTH; dx++) {
			for (int dz = -HALF_LENGTH; dz <= HALF_LENGTH; dz++) {
				final BlockPos pos = LandmarkPlacement.surface(level, origin.getX() + dx, origin.getZ() + dz);
				final boolean row = dx % 2 == 0 && Math.abs(dz) < HALF_LENGTH;
				LandmarkPlacement.set(level, pos.below(), row ? Blocks.PODZOL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState(), false);
				if (Math.abs(dx) == HALF_WIDTH && Math.abs(dz) == HALF_LENGTH) {
					LandmarkPlacement.set(level, pos, Blocks.JUNGLE_FENCE.defaultBlockState(), true);
				} else if (row && random.nextFloat() < 0.8F && coffee.canSurvive(level, pos)) {
					LandmarkPlacement.set(level, pos, coffee, false);
				} else if (!row) {
					LandmarkPlacement.set(level, pos, Blocks.AIR.defaultBlockState(), false);
				}
			}
		}

		// Work area off one short end: drying rack, roasting fire, barrel.
		final Direction end = random.nextBoolean() ? Direction.NORTH : Direction.SOUTH;
		final BlockPos work = origin.relative(end, HALF_LENGTH + 2);
		final BlockState rackTop = Blocks.JUNGLE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.HALF, Half.TOP);
		for (int i = -1; i <= 0; i++) {
			final BlockPos column = work.relative(Direction.EAST, i * 2 - 1);
			final BlockPos post = LandmarkPlacement.surface(level, column.getX(), column.getZ());
			if (LandmarkPlacement.canStand(level, post)) {
				LandmarkPlacement.set(level, post, Blocks.JUNGLE_FENCE.defaultBlockState(), true);
				LandmarkPlacement.set(level, post.above(), rackTop, false);
				LandmarkPlacement.set(level, post.above().relative(Direction.EAST), rackTop, false);
			}
		}
		final BlockPos fire = LandmarkPlacement.surface(level, work.getX() + 2, work.getZ());
		if (LandmarkPlacement.canStand(level, fire)) {
			LandmarkPlacement.set(level, fire, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false), false);
		}
		final BlockPos barrel = LandmarkPlacement.surface(level, work.getX() - 4, work.getZ());
		if (LandmarkPlacement.canStand(level, barrel)) {
			LandmarkPlacement.set(level, barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), false);
			LandmarkPlacement.loot(level, random, barrel, LOOT);
		}
		return true;
	}
}
