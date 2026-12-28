package usa.reticula.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

import usa.reticula.Reticula;

/**
 * The structure sets' grid spacing for landmark features: one chunk per {@code spacing} x {@code spacing} cell, never
 * closer than {@code separation} chunks to the next cell's pick. A plain rarity_filter rolls every chunk on its own, so
 * now and then it lines up several farms within a few dozen blocks. Average rarity is one per spacing squared chunks.
 */
public record SpacedPlacement(int spacing, int separation, int salt) implements PlacementFilter {
	public static final MapCodec<SpacedPlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			ExtraCodecs.POSITIVE_INT.fieldOf("spacing").forGetter(SpacedPlacement::spacing),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf("separation").forGetter(SpacedPlacement::separation),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt").forGetter(SpacedPlacement::salt)
	).apply(instance, SpacedPlacement::new));

	static {
		Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, Reticula.id("spaced"), CODEC);
	}

	/** Loads the class so the modifier type is registered before datapacks read the placed features. */
	public static void bootstrap() {
	}

	@Override
	public boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos pos) {
		final int chunkX = pos.getX() >> 4;
		final int chunkZ = pos.getZ() >> 4;
		final ChunkPos picked = new RandomSpreadStructurePlacement(this.spacing, this.separation, RandomSpreadType.LINEAR, this.salt)
				.getPotentialStructureChunk(context.level().getSeed(), chunkX, chunkZ);
		return picked.equals(new ChunkPos(chunkX, chunkZ));
	}

	@Override
	public MapCodec<SpacedPlacement> codec() {
		return CODEC;
	}
}
