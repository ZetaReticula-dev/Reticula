package usa.reticula.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

import usa.reticula.Reticula;

/**
 * Keeps small trees {@code radius} blocks away from where a {@link SpacedPlacement} with the same spacing, separation and
 * salt puts a giant, so every giant stands in its own clearing. It works the spot out from the seed instead of looking for
 * the trunk, because the giant's chunk may not have been decorated yet.
 */
public record ClearOfGiantsPlacement(int spacing, int separation, int salt, int radius) implements PlacementFilter {
	public static final MapCodec<ClearOfGiantsPlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			ExtraCodecs.POSITIVE_INT.fieldOf("spacing").forGetter(ClearOfGiantsPlacement::spacing),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf("separation").forGetter(ClearOfGiantsPlacement::separation),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt").forGetter(ClearOfGiantsPlacement::salt),
			Codec.intRange(1, 64).fieldOf("radius").forGetter(ClearOfGiantsPlacement::radius)
	).apply(instance, ClearOfGiantsPlacement::new));

	static {
		Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, Reticula.id("clear_of_giants"), CODEC);
	}

	/** Loads the class so the modifier type is registered before datapacks read the placed features. */
	public static void bootstrap() {
	}

	@Override
	public boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos pos) {
		final RandomSpreadStructurePlacement grid = new RandomSpreadStructurePlacement(this.spacing, this.separation, RandomSpreadType.LINEAR, this.salt);
		final int chunkX = SectionPos.blockToSectionCoord(pos.getX());
		final int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
		for (int cellX = -1; cellX <= 1; cellX++) {
			for (int cellZ = -1; cellZ <= 1; cellZ++) {
				final ChunkPos giant = grid.getPotentialStructureChunk(context.level().getSeed(), chunkX + cellX * this.spacing, chunkZ + cellZ * this.spacing);
				if (Mth.square(giant.getMiddleBlockX() - pos.getX()) + Mth.square(giant.getMiddleBlockZ() - pos.getZ()) < this.radius * this.radius) {
					return false;
				}
			}
		}
		return true;
	}

	@Override
	public MapCodec<ClearOfGiantsPlacement> codec() {
		return CODEC;
	}
}
