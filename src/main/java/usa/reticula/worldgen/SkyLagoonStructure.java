package usa.reticula.worldgen;

import java.util.Optional;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import usa.reticula.Reticula;

/**
 * A floating slime island with up to two islets drifting beside it. A structure rather than a feature because it is wider
 * than the 3x3 chunks a feature may write to, and because structures can carry their own mob spawns and be located.
 */
public class SkyLagoonStructure extends Structure {
	public static final MapCodec<SkyLagoonStructure> CODEC = simpleCodec(SkyLagoonStructure::new);
	public static final StructureType<SkyLagoonStructure> TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE,
			Reticula.id("sky_lagoon"), () -> CODEC);
	public static final StructurePieceType PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE,
			Reticula.id("sky_lagoon"), (StructurePieceType.ContextlessType) SkyLagoonPiece::new);
	/** Clouds are at 192, and the deepest underside with its strands hangs 25 below the waterline. */
	private static final int LOWEST = 225;
	private static final int HIGHEST = 285;
	private static final int CLEARANCE = 80;

	public SkyLagoonStructure(final Structure.StructureSettings settings) {
		super(settings);
	}

	/** Loads the class so the structure and piece types are registered before datapacks read the structure. */
	public static void bootstrap() {
	}

	@Override
	protected Optional<Structure.GenerationStub> findGenerationPoint(final Structure.GenerationContext context) {
		final int x = context.chunkPos().getMiddleBlockX();
		final int z = context.chunkPos().getMiddleBlockZ();
		final int ground = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
				context.heightAccessor(), context.randomState());
		final int y = Math.max(LOWEST, ground + CLEARANCE) + context.random().nextInt(25);
		if (y > HIGHEST) {
			return Optional.empty();
		}
		final BlockPos center = new BlockPos(x, y, z);
		return Optional.of(new Structure.GenerationStub(center, builder -> addPieces(builder, context.random(), center)));
	}

	private static void addPieces(final StructurePiecesBuilder builder, final WorldgenRandom random, final BlockPos center) {
		final int radius = 15 + random.nextInt(7);
		builder.addPiece(new SkyLagoonPiece(center, radius, random.nextLong(), true));
		final int islets = random.nextInt(3);
		final double start = random.nextDouble() * Math.PI * 2.0;
		for (int i = 0; i < islets; i++) {
			final int size = 5 + random.nextInt(3);
			final double angle = start + i * (Math.PI * 0.6 + random.nextDouble() * 0.8);
			final double distance = radius * 1.2 + size + 5;
			builder.addPiece(new SkyLagoonPiece(center.offset((int) Math.round(Math.cos(angle) * distance), random.nextInt(15) - 9,
					(int) Math.round(Math.sin(angle) * distance)), size, random.nextLong(), false));
		}
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}
}
