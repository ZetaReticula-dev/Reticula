package usa.reticula.blocks.custom.smelting;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * A validated smelter: a box of {@code interiorMin..interiorMax} holding nothing but air and the control block's own
 * {@link SmelterMoltenMetalBlock} (the metal itself is only drawn there - see {@link SmelterControlBlockEntity}), a full floor of tier casing under it, and every wall position
 * around each interior layer filled with tier casing, smelter windows, the tier's drains/fuel tanks, or this control
 * block. A bloomery also needs its {@link SmelterHeaterBlock} directly under the control block, which may stand in
 * for a wall block there. Corners are not checked. The control block sits in a wall and faces out, so the interior search starts from
 * the block behind it, walks each horizontal direction to the walls, then walks down to the floor and back up layer
 * by layer until a layer is no longer enclosed.
 */
public record SmelterStructure(BlockPos interiorMin, BlockPos interiorMax, List<BlockPos> tanks, List<BlockPos> drains) {
	public int interiorVolume() {
		return (this.interiorMax.getX() - this.interiorMin.getX() + 1)
				* (this.interiorMax.getY() - this.interiorMin.getY() + 1)
				* (this.interiorMax.getZ() - this.interiorMin.getZ() + 1);
	}

	/** One block's worth of molten metal per interior block. */
	public int capacity() {
		return this.interiorVolume() * MoltenMetal.BLOCK;
	}

	public static @Nullable SmelterStructure scan(final Level level, final BlockPos controlBlock, final Direction facing, final SmelterTier tier) {
		final BlockPos start = controlBlock.relative(facing.getOpposite());
		final Block heater = tier.heater();
		if (heater != null && !level.getBlockState(controlBlock.below()).is(heater)) {
			return null;
		}
		if (!isInterior(level.getBlockState(start))) {
			return null;
		}

		final int maxWidth = tier.maxInteriorWidth();
		final int west = reach(level, start, Direction.WEST, maxWidth);
		final int east = reach(level, start, Direction.EAST, maxWidth);
		final int north = reach(level, start, Direction.NORTH, maxWidth);
		final int south = reach(level, start, Direction.SOUTH, maxWidth);
		if (west < 0 || east < 0 || north < 0 || south < 0 || west + east + 1 > maxWidth || north + south + 1 > maxWidth) {
			return null;
		}
		final int minX = start.getX() - west;
		final int maxX = start.getX() + east;
		final int minZ = start.getZ() - north;
		final int maxZ = start.getZ() + south;

		int bottom = start.getY();
		while (isEmptyLayer(level, minX, maxX, minZ, maxZ, bottom - 1)) {
			bottom--;
			if (start.getY() - bottom >= tier.maxInteriorHeight()) {
				return null;
			}
		}
		if (!isFloor(level, minX, maxX, minZ, maxZ, bottom - 1, tier)) {
			return null;
		}

		final List<BlockPos> tanks = new ArrayList<>();
		final List<BlockPos> drains = new ArrayList<>();
		int top = bottom - 1;
		for (int y = bottom; y < bottom + tier.maxInteriorHeight(); y++) {
			if (!isEmptyLayer(level, minX, maxX, minZ, maxZ, y) || !isWallRing(level, minX, maxX, minZ, maxZ, y, tier, controlBlock, tanks, drains)) {
				break;
			}
			top = y;
		}
		if (top < controlBlock.getY()) {
			return null;
		}
		// Tanks and drains above the last valid layer were collected before that layer failed: drop them.
		final int finalTop = top;
		tanks.removeIf(pos -> pos.getY() > finalTop);
		drains.removeIf(pos -> pos.getY() > finalTop);
		return new SmelterStructure(new BlockPos(minX, bottom, minZ), new BlockPos(maxX, top, maxZ), List.copyOf(tanks), List.copyOf(drains));
	}

	/** How many open blocks lie past {@code start} in {@code direction} before a wall, or -1 if wider than the tier allows. */
	private static int reach(final Level level, final BlockPos start, final Direction direction, final int maxWidth) {
		final BlockPos.MutableBlockPos pos = start.mutable();
		for (int i = 0; i < maxWidth; i++) {
			pos.move(direction);
			if (!isInterior(level.getBlockState(pos))) {
				return i;
			}
		}
		return -1;
	}

	/** Open space: air, or the control block's own {@link SmelterMoltenMetalBlock} left from an earlier scan. */
	private static boolean isInterior(final BlockState state) {
		return state.isAir() || state.is(ReticulaBlocks.SMELTER_MOLTEN_METAL);
	}

	private static boolean isEmptyLayer(final Level level, final int minX, final int maxX, final int minZ, final int maxZ, final int y) {
		final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				if (!isInterior(level.getBlockState(pos.set(x, y, z)))) {
					return false;
				}
			}
		}
		return true;
	}

	private static boolean isFloor(final Level level, final int minX, final int maxX, final int minZ, final int maxZ, final int y, final SmelterTier tier) {
		final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				if (!level.getBlockState(pos.set(x, y, z)).is(tier.casings())) {
					return false;
				}
			}
		}
		return true;
	}

	private static boolean isWallRing(final Level level, final int minX, final int maxX, final int minZ, final int maxZ, final int y, final SmelterTier tier,
			final BlockPos controlBlock, final List<BlockPos> tanks, final List<BlockPos> drains) {
		for (int x = minX; x <= maxX; x++) {
			if (!isWall(level, new BlockPos(x, y, minZ - 1), tier, controlBlock, tanks, drains)
					|| !isWall(level, new BlockPos(x, y, maxZ + 1), tier, controlBlock, tanks, drains)) {
				return false;
			}
		}
		for (int z = minZ; z <= maxZ; z++) {
			if (!isWall(level, new BlockPos(minX - 1, y, z), tier, controlBlock, tanks, drains)
					|| !isWall(level, new BlockPos(maxX + 1, y, z), tier, controlBlock, tanks, drains)) {
				return false;
			}
		}
		return true;
	}

	private static boolean isWall(final Level level, final BlockPos pos, final SmelterTier tier, final BlockPos controlBlock, final List<BlockPos> tanks,
			final List<BlockPos> drains) {
		if (pos.equals(controlBlock)) {
			return true;
		}
		final BlockState state = level.getBlockState(pos);
		final Block heater = tier.heater();
		if (heater != null && pos.equals(controlBlock.below()) && state.is(heater)) {
			return true;
		}
		final Block tank = tier.tank();
		if (tank != null && state.is(tank)) {
			tanks.add(pos);
			return true;
		}
		if (state.is(tier.drain())) {
			drains.add(pos);
			return true;
		}
		return state.is(tier.casings()) || state.is(SmelterTier.WINDOWS);
	}
}
