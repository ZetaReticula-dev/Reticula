package usa.reticula.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/**
 * How far inside one of our End biomes a column is: 0 outside it and on its border, 1 from about 24 blocks in. The
 * End's noise settings multiply each biome's terrain changes by it, so vanilla's biomes and the dragon's island keep
 * vanilla's terrain and there are no cliffs along the borders. Shaped like vanilla's {@code EndIslandFunction}.
 */
public record EndCellWeightFunction(int cell) implements DensityFunction {
	public static final MapCodec<EndCellWeightFunction> CODEC = Codec.intRange(0, 2).fieldOf("cell")
			.xmap(EndCellWeightFunction::new, EndCellWeightFunction::cell);

	@Override
	public DensitySampler compileSampler(final DensityFunction.CompileContext context) {
		return new Sampler(this.cell);
	}

	@Override
	public Interval range() {
		return Interval.of(0.0F, 1.0F);
	}

	@Override
	public @DensityFunction.Axes int domainAxes() {
		return DensityFunction.AXIS_X | DensityFunction.AXIS_Z;
	}

	@Override
	public MapCodec<EndCellWeightFunction> codec() {
		return CODEC;
	}

	@Override
	public DensityFunction rewriteChildren(final DfRewriteRule rule) {
		return this;
	}

	private record Sampler(int cell) implements DensitySampler {
		@Override
		public void sampleVolume(final SamplerContext context, final DensityBuffer outputBuffer, final DensityVolume volume) {
			for (int x = 0; x < volume.sizeX(); x++) {
				for (int z = 0; z < volume.sizeZ(); z++) {
					final float value = this.sampleValue(context, volume.blockX(x), 0, volume.blockZ(z));
					outputBuffer.setRange(volume.indexUnchecked(x, 0, z), volume.sizeY(), value);
				}
			}
		}

		@Override
		public float sampleValue(final SamplerContext context, final int blockX, final int blockY, final int blockZ) {
			return EndBiomeCells.weight(blockX, blockZ, this.cell);
		}
	}
}
