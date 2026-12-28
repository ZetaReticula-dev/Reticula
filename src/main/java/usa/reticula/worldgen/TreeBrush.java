package usa.reticula.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * Draws the alien trees' curves: tubes, balls and rings at any tilt, in coordinates relative to the tree's foot. A feature
 * may only write to the 3x3 chunks around its own, and trying to write past them logs an error, so every block is checked
 * against that square first. A tree at the middle of its chunk can reach {@link #REACH} blocks to every side.
 */
final class TreeBrush {
	static final int REACH = 23;
	private final WorldGenLevel level;
	private final BlockPos origin;
	private final int chunkX;
	private final int chunkZ;

	TreeBrush(final WorldGenLevel level, final BlockPos origin) {
		this.level = level;
		this.origin = origin;
		this.chunkX = SectionPos.blockToSectionCoord(origin.getX());
		this.chunkZ = SectionPos.blockToSectionCoord(origin.getZ());
	}

	BlockPos at(final double x, final double y, final double z) {
		return this.origin.offset((int) Math.round(x), (int) Math.round(y), (int) Math.round(z));
	}

	boolean inReach(final BlockPos pos) {
		return Math.abs(SectionPos.blockToSectionCoord(pos.getX()) - this.chunkX) <= 1
				&& Math.abs(SectionPos.blockToSectionCoord(pos.getZ()) - this.chunkZ) <= 1;
	}

	/** Sets a crown block, only into open space. */
	void crown(final BlockPos pos, final BlockState state) {
		if (this.inReach(pos)) {
			AlienTrees.place(this.level, pos, state);
		}
	}

	/** Sets a trunk block, which also pushes through crowns and the brine a tree may stand in. */
	void trunk(final BlockPos pos, final BlockState state) {
		if (this.inReach(pos)) {
			if (this.level.getBlockState(pos).is(ReticulaBlocks.VOID_BRINE)) {
				this.level.setBlock(pos, state, AlienTrees.FLAGS);
			} else {
				AlienTrees.placeTrunk(this.level, pos, state);
			}
		}
	}

	boolean isOpen(final BlockPos pos) {
		return this.inReach(pos) && (AlienTrees.isFree(this.level, pos) || this.level.getBlockState(pos).is(ReticulaBlocks.VOID_BRINE));
	}

	void drip(final BlockPos top, final int length) {
		if (this.inReach(top)) {
			AlienTrees.hangDrip(this.level, top, length);
		}
	}

	void trunkBall(final double x, final double y, final double z, final double radius, final BlockState state) {
		this.ball(x, y, z, radius, pos -> this.trunk(pos, state));
	}

	void crownBall(final double x, final double y, final double z, final double radius, final BlockState state) {
		this.ball(x, y, z, radius, pos -> this.crown(pos, state));
	}

	void ball(final double x, final double y, final double z, final double radius, final java.util.function.Consumer<BlockPos> setter) {
		if (radius < 0.8) {
			setter.accept(this.at(x, y, z));
			return;
		}
		for (int bx = Mth.ceil(x - radius); bx <= Mth.floor(x + radius); bx++) {
			for (int by = Mth.ceil(y - radius); by <= Mth.floor(y + radius); by++) {
				for (int bz = Mth.ceil(z - radius); bz <= Mth.floor(z + radius); bz++) {
					if (Mth.square(bx - x) + Mth.square(by - y) + Mth.square(bz - z) <= radius * radius) {
						setter.accept(this.origin.offset(bx, by, bz));
					}
				}
			}
		}
	}

	/** A trunk that follows {@code path} from 0 to 1, going from one radius to the other, its grain turned along the way it runs. */
	void tube(final Path path, final double startRadius, final double endRadius, final BlockState stem) {
		final double[] from = path.at(0.0);
		double length = 0.0;
		double[] last = from;
		for (int i = 1; i <= 16; i++) {
			final double[] point = path.at(i / 16.0);
			length += Math.sqrt(Mth.square(point[0] - last[0]) + Mth.square(point[1] - last[1]) + Mth.square(point[2] - last[2]));
			last = point;
		}
		final int steps = Math.max(2, Mth.ceil(length * 2.5));
		last = from;
		for (int i = 0; i <= steps; i++) {
			final double t = (double) i / steps;
			final double[] point = path.at(t);
			final double[] ahead = path.at(Math.min(1.0, t + 0.02));
			final double[] behind = path.at(Math.max(0.0, t - 0.02));
			final BlockState turned = stem.setValue(RotatedPillarBlock.AXIS, axis(ahead[0] - behind[0], ahead[1] - behind[1], ahead[2] - behind[2]));
			final double radius = Mth.lerp(t, startRadius, endRadius);
			this.trunkBall(point[0], point[1], point[2], radius, turned);
			if (radius < 0.8) {
				this.joinCorner(last, point, turned);
			}
			last = point;
		}
	}

	/** Thin strands step over corners; filling one block of the step keeps them joined. */
	private void joinCorner(final double[] last, final double[] point, final BlockState stem) {
		final BlockPos from = this.at(last[0], last[1], last[2]);
		final BlockPos to = this.at(point[0], point[1], point[2]);
		if (from.distManhattan(to) > 1) {
			this.trunk(new BlockPos(to.getX(), from.getY(), from.getZ()), stem);
			this.trunk(new BlockPos(to.getX(), from.getY(), to.getZ()), stem);
		}
	}

	private static Direction.Axis axis(final double dx, final double dy, final double dz) {
		if (Math.abs(dy) >= Math.abs(dx) && Math.abs(dy) >= Math.abs(dz)) {
			return Direction.Axis.Y;
		}
		return Math.abs(dx) >= Math.abs(dz) ? Direction.Axis.X : Direction.Axis.Z;
	}

	/** A ring lying flat when {@code lean} is 0 and standing upright at half pi, leaning toward {@code heading}. */
	void ring(final double x, final double y, final double z, final double radius, final double lean, final double heading, final double thickness, final BlockState state) {
		final int steps = Mth.ceil(radius * 2.0 * Math.PI * 2.0);
		for (int i = 0; i < steps; i++) {
			final double angle = i * 2.0 * Math.PI / steps;
			final double along = Math.cos(angle) * radius;
			final double across = Math.sin(angle) * radius;
			final double flat = along * Math.cos(lean);
			this.crownBall(x + flat * Math.cos(heading) - across * Math.sin(heading), y + along * Math.sin(lean),
					z + flat * Math.sin(heading) + across * Math.cos(heading), thickness, state);
		}
	}

	/** Carries a root down from {@code foot} until it meets the ground, or gives up after {@code most} blocks. */
	void rootDown(final BlockPos foot, final int most, final BlockState stem) {
		BlockPos pos = foot;
		for (int i = 0; i < most && this.isOpen(pos); i++) {
			this.trunk(pos, stem);
			pos = pos.below();
		}
	}

	@FunctionalInterface
	interface Path {
		/** The point {@code t} (0 to 1) of the way along, as x, y, z from the tree's foot. */
		double[] at(double t);
	}
}
