package usa.reticula.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.end.EndPlantBlock;

/**
 * Shared placement rules for the alien End tree features. They are hand-built shapes vanilla's {@code minecraft:tree}
 * trunk/foliage placers can't express (floating rings, twin helices, stacked jelly bells), so like vanilla's huge fungus
 * they set blocks directly, only into air or replaceable plants, with the same update flags {@code TreeFeature} uses.
 *
 * <p>The crowns are wide and see-through, so a forest only gets dense if trees can grow up through each other's: trunks
 * push through crown blocks the way vanilla trunks replace leaves, and only another trunk nearby stops a tree.
 */
final class AlienTrees {
	static final int FLAGS = Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE;

	private AlienTrees() {
	}

	static boolean onGround(final WorldGenLevel level, final BlockPos origin) {
		return level.getBlockState(origin.below()).is(EndPlantBlock.SUPPORTS_END_VEGETATION);
	}

	static boolean isFree(final WorldGenLevel level, final BlockPos pos) {
		final BlockState state = level.getBlockState(pos);
		return state.isAir() || state.is(BlockTags.REPLACEABLE_BY_TREES) || state.is(ReticulaBlocks.WISP_BULB);
	}

	/**
	 * Where a giant's trunk meets the ground, or null if it would hang off an island or stand on a thin one. The heightmap still shows the land from
	 * before the brine pools were dug, so this looks down through a pool: a giant may stand in one.
	 */
	static BlockPos giantFoot(final WorldGenLevel level, final BlockPos origin) {
		final BlockPos foot = groundUnder(level, origin);
		if (foot == null || level.getBlockState(foot.below(16)).isAir()) {
			return null;
		}
		int firm = 0;
		for (int i = 0; i < 8; i++) {
			if (groundUnder(level, foot.offset((int) Math.round(Math.cos(i * Math.PI / 4.0) * 9.0), 4, (int) Math.round(Math.sin(i * Math.PI / 4.0) * 9.0))) != null) {
				firm++;
			}
		}
		return firm >= 6 ? foot : null;
	}

	private static BlockPos groundUnder(final WorldGenLevel level, final BlockPos from) {
		BlockPos pos = from;
		for (int i = 0; i < 14; i++) {
			final BlockState below = level.getBlockState(pos.below());
			if (!below.isAir() && !below.is(ReticulaBlocks.VOID_BRINE) && !isCrown(below)) {
				return pos;
			}
			pos = pos.below();
		}
		return null;
	}

	private static boolean isCrown(final BlockState state) {
		return state.is(ReticulaBlocks.QUELL_MEMBRANE) || state.is(ReticulaBlocks.QUELL_DRIP) || state.is(ReticulaBlocks.QUELL_DRIP_PLANT)
				|| state.is(ReticulaBlocks.THREN_LATTICE) || state.is(ReticulaBlocks.BLINKPOD);
	}

	static boolean columnFree(final WorldGenLevel level, final BlockPos origin, final int height) {
		for (int y = 0; y <= height; y++) {
			final BlockPos pos = origin.above(y);
			if (!isFree(level, pos) && !isCrown(level.getBlockState(pos))) {
				return false;
			}
		}
		return true;
	}

	/** Whether no other tree's trunk stands within {@code radius} blocks, checked just above the roots. */
	static boolean hasRoom(final WorldGenLevel level, final BlockPos origin, final int radius) {
		for (final BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, 2, -radius), origin.offset(radius, 3, radius))) {
			final BlockState state = level.getBlockState(pos);
			if (state.is(ReticulaBlocks.QUELL_STEM) || state.is(ReticulaBlocks.THREN_STALK) || state.is(ReticulaBlocks.VESH_STEM)) {
				return false;
			}
		}
		return true;
	}

	static void place(final WorldGenLevel level, final BlockPos pos, final BlockState state) {
		if (isFree(level, pos)) {
			level.setBlock(pos, state, FLAGS);
		}
	}

	/** Like {@link #place}, but also pushes through other trees' crowns. */
	static void placeTrunk(final WorldGenLevel level, final BlockPos pos, final BlockState state) {
		if (isFree(level, pos) || isCrown(level.getBlockState(pos))) {
			level.setBlock(pos, state, FLAGS);
		}
	}

	/** Hangs a quell drip strand under {@code top}: jelly strand blocks ending in a fully grown glowing bead, shortened to the open air below. */
	static void hangDrip(final WorldGenLevel level, final BlockPos top, final int length) {
		int open = 0;
		while (open < length && level.getBlockState(top.below(open)).isAir()) {
			open++;
		}
		for (int i = 0; i < open; i++) {
			final BlockState state = i == open - 1
					? ReticulaBlocks.QUELL_DRIP.defaultBlockState().setValue(BlockStateProperties.AGE_25, 25)
					: ReticulaBlocks.QUELL_DRIP_PLANT.defaultBlockState();
			level.setBlock(top.below(i), state, FLAGS);
		}
	}
}
