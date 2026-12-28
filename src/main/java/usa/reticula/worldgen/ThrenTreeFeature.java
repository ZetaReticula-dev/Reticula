package usa.reticula.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;

/**
 * The thren of the Halo Expanse, in three shapes, each breaking the same rule: nothing holds it together. A bare stalk with
 * two narrow halos around it, a stalk whose top half floats inside a halo standing on its edge, and a stump with a
 * column of splinters hanging in the air over it.
 */
public record ThrenTreeFeature() implements Feature {
	public static final ThrenTreeFeature INSTANCE = new ThrenTreeFeature();
	public static final MapCodec<ThrenTreeFeature> CODEC = MapCodec.unit(INSTANCE);

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("thren_tree"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<ThrenTreeFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		final int shape = random.nextInt(10);
		final int height = shape < 4 ? 11 + random.nextInt(8) : 5 + random.nextInt(3);
		if (!AlienTrees.onGround(level, origin) || !AlienTrees.hasRoom(level, origin, 3) || !AlienTrees.columnFree(level, origin, height + 5)) {
			return false;
		}
		final TreeBrush brush = new TreeBrush(level, origin);
		final BlockState stalk = ReticulaBlocks.THREN_STALK.defaultBlockState();
		final BlockState wood = ReticulaBlocks.THREN_WOOD.defaultBlockState();
		final BlockState lattice = ReticulaBlocks.THREN_LATTICE.defaultBlockState();
		final double heading = random.nextDouble() * Math.PI * 2.0;
		column(brush, 0, height, stalk);
		for (final Direction side : Direction.Plane.HORIZONTAL) {
			if (random.nextInt(3) > 0) {
				brush.rootDown(origin.relative(side), 4, wood);
			}
		}
		if (shape < 4) {
			brush.ring(0.0, height * 0.62, 0.0, 2.0, 0.0, 0.0, 0.5, lattice);
			brush.ring(0.0, height + 2.0, 0.0, 3.2, 0.45, heading, 0.5, lattice);
			brush.crown(brush.at(0.0, height + 2.0, 0.0), lattice);
		} else if (shape < 7) {
			brush.ring(0.0, height + 3.0, 0.0, 4.2, Math.PI / 2.0, heading, 0.5, lattice);
			brush.crown(brush.at(0.0, height + 3.0, 0.0), lattice);
			column(brush, height + 5, height + 9 + random.nextInt(4), stalk);
		} else {
			int y = height + 2;
			for (int length = 4; length > 0; length--) {
				final int lean = length % 2;
				for (int i = 0; i < length; i++) {
					brush.crown(brush.at(Math.cos(heading) * lean, y + i, Math.sin(heading) * lean), wood);
				}
				y += length + 1;
			}
			brush.crown(brush.at(0.0, y, 0.0), lattice);
		}
		return true;
	}

	private static void column(final TreeBrush brush, final int from, final int to, final BlockState stalk) {
		for (int y = from; y <= to; y++) {
			brush.trunk(brush.at(0.0, y, 0.0), stalk);
		}
	}
}
