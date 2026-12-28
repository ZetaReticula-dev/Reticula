package usa.reticula.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Shared helpers for the small surface landmarks (overgrown farm, prospector camp). They are code
 * features rather than structure templates so they can follow the ground block by block (each piece drops to its own
 * column's surface) without shipping NBT files, the way vanilla's old desert well and bonus chest features worked.
 */
final class LandmarkPlacement {
	/** How far a landmark's columns may differ in height from its centre before it gives up (keeps them off slopes). */
	static final int MAX_STEP = 2;

	private LandmarkPlacement() {
	}

	/** The first open block above the ground in this column, using the same heightmap the placed feature used. */
	static BlockPos surface(final WorldGenLevel level, final int x, final int z) {
		return new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
	}

	/** Dry, open, with a sturdy top face under it: somewhere a placed block would sit naturally. */
	static boolean canStand(final WorldGenLevel level, final BlockPos pos) {
		final BlockPos below = pos.below();
		return level.getBlockState(pos).canBeReplaced()
				&& level.getFluidState(pos).isEmpty()
				&& level.getFluidState(below).isEmpty()
				&& level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
	}

	/**
	 * Underground counterpart of {@link #surface}: the standable spot nearest {@code start}'s height in this column,
	 * searching two blocks up and down (heightmaps only see the world's top, not cave floors). Null if there is none.
	 */
	static BlockPos floor(final WorldGenLevel level, final BlockPos start) {
		for (int dy = 0; dy <= 2; dy++) {
			if (canStand(level, start.below(dy))) {
				return start.below(dy);
			}
			if (dy > 0 && canStand(level, start.above(dy))) {
				return start.above(dy);
			}
		}
		return null;
	}

	/** Every column in the square around the origin is standable and within {@link #MAX_STEP} of the origin's height. */
	static boolean flatEnough(final WorldGenLevel level, final BlockPos origin, final int radius) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				final BlockPos pos = surface(level, origin.getX() + dx, origin.getZ() + dz);
				if (Math.abs(pos.getY() - origin.getY()) > MAX_STEP || !canStand(level, pos)) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * The first spot in the origin's chunk that is {@link #flatEnough}, or null. The wider landmarks almost never fit on
	 * the one random column their placement picks (meadows roll, jungles are cluttered), so they look around. Staying in
	 * the chunk keeps every write inside the area a feature is allowed to touch.
	 */
	static BlockPos findFlat(final WorldGenLevel level, final BlockPos origin, final int radius) {
		if (flatEnough(level, origin, radius)) {
			return origin;
		}
		for (int x = 1; x < 16; x += 2) {
			for (int z = 1; z < 16; z += 2) {
				final BlockPos pos = surface(level, (origin.getX() & ~15) + x, (origin.getZ() & ~15) + z);
				if (flatEnough(level, pos, radius)) {
					return pos;
				}
			}
		}
		return null;
	}

	/** Sets a block with neighbour-free flags, as features do; connecting blocks also get a post-processing mark. */
	static void set(final WorldGenLevel level, final BlockPos pos, final BlockState state, final boolean connects) {
		level.setBlock(pos, state, 2);
		if (connects) {
			level.getChunk(pos).markPosForPostProcessing(pos);
		}
	}

	/** Same seed scheme vanilla's chest features use: the loot is rolled when the container is first opened. */
	static void loot(final WorldGenLevel level, final RandomSource random, final BlockPos pos, final ResourceKey<LootTable> table) {
		RandomizableContainer.setBlockEntityLootTable(level, random, pos, table);
	}
}
