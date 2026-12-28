package usa.reticula.worldgen;

import java.util.List;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.termites.TermiteBlueprint;
import usa.reticula.blocks.custom.termites.TermiteMoundBlock;

/** A grown termite colony: the nest replaces the ground block and its whole {@link TermiteBlueprint} stands on it. */
public record TermiteMoundFeature() implements Feature {
	public static final TermiteMoundFeature INSTANCE = new TermiteMoundFeature();
	public static final MapCodec<TermiteMoundFeature> CODEC = MapCodec.unit(INSTANCE);

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("termite_mound"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<TermiteMoundFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		if (!isGround(level.getBlockState(origin.below())) || !level.getBlockState(origin).canBeReplaced()
				|| !level.getFluidState(origin).isEmpty()) {
			return false;
		}
		final BlockPos nest = origin.below();
		LandmarkPlacement.set(level, nest, ReticulaBlocks.TERMITE_NEST.defaultBlockState(), false);
		List<BlockPos> next = TermiteBlueprint.missing(level, nest);
		while (!next.isEmpty()) {
			for (final BlockPos pos : next) {
				LandmarkPlacement.set(level, pos, TermiteMoundBlock.on(ReticulaBlocks.TERMITE_MOUND.defaultBlockState()
						.setValue(TermiteMoundBlock.LIVE, true), level.getBlockState(pos.below())), false);
			}
			next = TermiteBlueprint.missing(level, nest);
		}
		return true;
	}

	private static boolean isGround(final BlockState state) {
		return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT);
	}
}
