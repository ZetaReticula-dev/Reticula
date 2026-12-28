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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;

import usa.reticula.Reticula;

/**
 * A lost miner's rest stop on a cave floor: a lantern, a crafting table and a chest of supplies, a short run of rail
 * ending in a buffer of cobblestone, and cobwebs grown over it all. It points new players at the smelting progression
 * (raw ore, coal, a Field Guide now and then). The placed feature finds a cave floor with an environment scan; each
 * piece then looks for floor within two blocks of that height, so uneven floors just leave pieces out.
 */
public record MinersCampFeature() implements Feature {
	public static final MinersCampFeature INSTANCE = new MinersCampFeature();
	public static final MapCodec<MinersCampFeature> CODEC = MapCodec.unit(INSTANCE);
	public static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, Reticula.id("chests/miners_camp"));

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("miners_camp"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<MinersCampFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		// Sky light isn't computed yet during worldgen, so "underground" is judged against the surface heightmap.
		if (!LandmarkPlacement.canStand(level, origin) || origin.getY() > LandmarkPlacement.surface(level, origin.getX(), origin.getZ()).getY() - 8) {
			return false;
		}
		final Direction front = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		final Direction side = front.getClockWise();
		LandmarkPlacement.set(level, origin, Blocks.LANTERN.defaultBlockState(), false);
		final BlockPos chest = this.placeOnFloor(level, origin.relative(side, 2),
				Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, side.getOpposite()));
		if (chest != null) {
			LandmarkPlacement.loot(level, random, chest, LOOT);
		}
		this.placeOnFloor(level, origin.relative(side.getOpposite(), 2), Blocks.CRAFTING_TABLE.defaultBlockState());
		final RailShape shape = front.getAxis() == Direction.Axis.X ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH;
		BlockPos last = null;
		for (int i = 1; i <= 3 + random.nextInt(3); i++) {
			final BlockPos rail = this.placeOnFloor(level, origin.relative(front, i), Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, shape));
			if (rail == null) {
				break;
			}
			last = rail;
		}
		if (last != null) {
			this.placeOnFloor(level, last.relative(front), Blocks.COBBLESTONE.defaultBlockState());
		}
		for (int i = 0; i < 6; i++) {
			final BlockPos web = origin.offset(random.nextInt(5) - 2, 1 + random.nextInt(3), random.nextInt(5) - 2);
			if (level.getBlockState(web).isAir()) {
				LandmarkPlacement.set(level, web, Blocks.COBWEB.defaultBlockState(), false);
			}
		}
		return true;
	}

	private BlockPos placeOnFloor(final WorldGenLevel level, final BlockPos near, final BlockState state) {
		final BlockPos pos = LandmarkPlacement.floor(level, near);
		if (pos != null) {
			LandmarkPlacement.set(level, pos, state, false);
		}
		return pos;
	}
}
