package usa.reticula.worldgen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.lagoon.JellyStrandBlock;

/**
 * One island. {@link #postProcess} runs once for every chunk the island touches, so everything here comes from the saved
 * seed and never from the world or the passed-in random: that is what makes the slices line up at chunk borders.
 */
public class SkyLagoonPiece extends StructurePiece {
	private static final double POOL_EDGE = 0.42;
	private static final double WOBBLE = 1.2;
	private static final int MAX_STRAND = 5;

	private final BlockPos center;
	private final int radius;
	private final long seed;
	private final boolean lagoon;

	public SkyLagoonPiece(final BlockPos center, final int radius, final long seed, final boolean lagoon) {
		super(SkyLagoonStructure.PIECE, 0, box(center, radius));
		this.center = center;
		this.radius = radius;
		this.seed = seed;
		this.lagoon = lagoon;
	}

	public SkyLagoonPiece(final CompoundTag tag) {
		super(SkyLagoonStructure.PIECE, tag);
		this.center = new BlockPos(tag.getIntOr("CenterX", 0), tag.getIntOr("CenterY", 0), tag.getIntOr("CenterZ", 0));
		this.radius = tag.getIntOr("Radius", 5);
		this.seed = tag.getLongOr("Seed", 0L);
		this.lagoon = tag.getBooleanOr("Lagoon", false);
	}

	private static BoundingBox box(final BlockPos center, final int radius) {
		final int side = Mth.ceil(radius * WOBBLE) + JellypalmTreeFeature.REACH;
		return new BoundingBox(center.getX() - side, center.getY() - depth(radius) - 3 - MAX_STRAND, center.getZ() - side,
				center.getX() + side, center.getY() + 4 + JellypalmTreeFeature.MAX_HEIGHT, center.getZ() + side);
	}

	private static int depth(final int radius) {
		return 3 + radius * 2 / 3;
	}

	@Override
	protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
		tag.putInt("CenterX", this.center.getX());
		tag.putInt("CenterY", this.center.getY());
		tag.putInt("CenterZ", this.center.getZ());
		tag.putInt("Radius", this.radius);
		tag.putLong("Seed", this.seed);
		tag.putBoolean("Lagoon", this.lagoon);
	}

	@Override
	public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator,
			final RandomSource random, final BoundingBox chunkBox, final ChunkPos chunkPos, final BlockPos referencePos) {
		final Outline outline = new Outline(RandomSource.create(this.seed));
		final int side = Mth.ceil(this.radius * WOBBLE);
		for (int dx = -side; dx <= side; dx++) {
			for (int dz = -side; dz <= side; dz++) {
				final double distance = outline.distance(dx, dz);
				if (distance < 1.0) {
					this.placeColumn(level, chunkBox, dx, dz, distance);
				}
			}
		}
		for (final BlockPos root : this.treeRoots(outline)) {
			final RandomSource treeRandom = RandomSource.create(this.seed ^ root.asLong());
			for (final Map.Entry<BlockPos, BlockState> entry : JellypalmTreeFeature.shape(treeRandom, root).entrySet()) {
				if (chunkBox.isInside(entry.getKey()) && this.isOpen(level, entry.getKey())) {
					level.setBlock(entry.getKey(), entry.getValue(), Block.UPDATE_CLIENTS);
				}
			}
		}
	}

	private void placeColumn(final WorldGenLevel level, final BoundingBox chunkBox, final int dx, final int dz, final double distance) {
		final int x = this.center.getX() + dx;
		final int z = this.center.getZ() + dz;
		if (!chunkBox.isInside(x, chunkBox.minY(), z)) {
			return;
		}
		final RandomSource random = RandomSource.create(this.seed + dx * 341873128712L + dz * 132897987541L);
		final boolean pool = this.isPool(distance);
		final int top = this.topOf(dx, dz, distance);
		final int bottom = Math.min(top - 1, -(int) Math.round(depth(this.radius) * Math.pow(1.0 - distance, 0.7)) - random.nextInt(3));
		for (int y = bottom; y <= top; y++) {
			final BlockState state;
			if (y == top) {
				state = (pool ? ReticulaBlocks.LAGOON_LOAM : ReticulaBlocks.LAGOON_TURF).defaultBlockState();
			} else if (y > top - 4 || random.nextInt(4) == 0) {
				state = ReticulaBlocks.LAGOON_LOAM.defaultBlockState();
			} else {
				state = ReticulaBlocks.LAGOON_JELLY.defaultBlockState();
			}
			this.set(level, chunkBox, x, y, z, state);
		}
		for (int y = top + 1; pool && y <= 0; y++) {
			this.set(level, chunkBox, x, y, z, Blocks.WATER.defaultBlockState());
		}
		if (!pool && random.nextInt(6) == 0) {
			this.set(level, chunkBox, x, top + 1, z, ReticulaBlocks.REEF_TUFT.defaultBlockState());
		}
		if (random.nextInt(9) == 0) {
			final int length = 2 + random.nextInt(MAX_STRAND - 1);
			for (int i = 1; i <= length; i++) {
				this.set(level, chunkBox, x, bottom - i, z,
						ReticulaBlocks.JELLY_STRAND.defaultBlockState().setValue(JellyStrandBlock.TIP, i == length));
			}
		}
	}

	private boolean isPool(final double distance) {
		return this.lagoon && distance < POOL_EDGE;
	}

	/** Height of the ground above the waterline. Land never dips below 0, so the pool can't spill. */
	private int topOf(final int dx, final int dz, final double distance) {
		if (this.isPool(distance)) {
			return -1 - (int) Math.round((POOL_EDGE - distance) / POOL_EDGE * 3.0);
		}
		final double phase = (this.seed & 1023L) / 163.0;
		final double hills = Math.sin(dx * 0.31 + phase) + Math.cos(dz * 0.27 - phase);
		final double rise = this.lagoon ? Math.min(1.0, (distance - POOL_EDGE) * 6.0) : 1.0;
		return (int) Math.round(Math.max(0.0, (hills + 1.0) * rise * Math.min(1.0, (1.0 - distance) * 4.0)));
	}

	private List<BlockPos> treeRoots(final Outline outline) {
		final RandomSource random = RandomSource.create(this.seed ^ 0x6A656C6C79L);
		final int wanted = this.lagoon ? 4 + random.nextInt(4) : 1;
		final int spacing = this.lagoon ? 6 : 1;
		final List<BlockPos> roots = new ArrayList<>();
		for (int attempt = 0; attempt < 60 && roots.size() < wanted; attempt++) {
			final int dx = random.nextInt(this.radius * 2 + 1) - this.radius;
			final int dz = random.nextInt(this.radius * 2 + 1) - this.radius;
			final double distance = outline.distance(dx, dz);
			if (distance > 0.85 || this.lagoon && distance < POOL_EDGE + 0.08) {
				continue;
			}
			final BlockPos root = this.center.offset(dx, this.topOf(dx, dz, distance) + 1, dz);
			if (roots.stream().noneMatch(other -> Math.hypot(other.getX() - root.getX(), other.getZ() - root.getZ()) < spacing)) {
				roots.add(root);
			}
		}
		return roots;
	}

	private boolean isOpen(final WorldGenLevel level, final BlockPos pos) {
		final BlockState state = level.getBlockState(pos);
		return state.isAir() || state.is(ReticulaBlocks.REEF_TUFT) || state.is(ReticulaBlocks.JELLYPALM_FRONDS);
	}

	private void set(final WorldGenLevel level, final BoundingBox chunkBox, final int x, final int y, final int z, final BlockState state) {
		final BlockPos pos = new BlockPos(x, this.center.getY() + y, z);
		if (chunkBox.isInside(pos)) {
			level.setBlock(pos, state, Block.UPDATE_CLIENTS);
		}
	}

	/** A circle pushed in and out by three slow waves, so no two islands share a coastline. */
	private final class Outline {
		private final double[] phases = new double[3];

		private Outline(final RandomSource random) {
			for (int i = 0; i < this.phases.length; i++) {
				this.phases[i] = random.nextDouble() * Math.PI * 2.0;
			}
		}

		/** 0 in the middle, 1 on the coast. */
		private double distance(final int dx, final int dz) {
			final double angle = Math.atan2(dz, dx);
			final double coast = 1.0 + 0.1 * Math.sin(angle * 2.0 + this.phases[0]) + 0.06 * Math.sin(angle * 3.0 + this.phases[1])
					+ 0.04 * Math.sin(angle * 5.0 + this.phases[2]);
			return Math.hypot(dx, dz) / (SkyLagoonPiece.this.radius * coast);
		}
	}
}
