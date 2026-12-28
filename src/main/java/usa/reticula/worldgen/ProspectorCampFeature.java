package usa.reticula.worldgen;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;

import usa.reticula.Reticula;

/**
 * A badlands prospector's camp: a cold campfire, a half-full water cauldron they panned in, a lantern on a post, a
 * dark oak log seat, a short run of rail heading off toward the hills and a barrel of raw ore and nuggets. It hints at
 * the smelting progression the way the overgrown farm hints at farming. Needs a nearly flat 5x5 patch of dry ground.
 */
public record ProspectorCampFeature() implements Feature {
	public static final ProspectorCampFeature INSTANCE = new ProspectorCampFeature();
	public static final MapCodec<ProspectorCampFeature> CODEC = MapCodec.unit(INSTANCE);
	public static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, Reticula.id("chests/prospector_camp"));

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("prospector_camp"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<ProspectorCampFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		if (!LandmarkPlacement.flatEnough(level, origin, 2)) {
			return false;
		}
		LandmarkPlacement.set(level, origin, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false), false);
		final Direction front = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		final Direction side = front.getClockWise();

		this.placeOnGround(level, origin.relative(front.getOpposite(), 2), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()
				.setValue(RotatedPillarBlock.AXIS, side.getAxis()));
		this.placeOnGround(level, origin.relative(side, 2), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 2));
		final BlockPos barrel = this.placeOnGround(level, origin.relative(side.getOpposite(), 2),
				Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, side));
		if (barrel != null) {
			LandmarkPlacement.loot(level, random, barrel, LOOT);
		}
		final BlockPos post = this.placeOnGround(level, origin.relative(side, 2).relative(front.getOpposite(), 2), Blocks.DARK_OAK_FENCE.defaultBlockState());
		if (post != null) {
			LandmarkPlacement.set(level, post.above(), Blocks.LANTERN.defaultBlockState(), false);
		}

		// Rails leave from the front of the camp; each piece drops to its own column, and a gap ends the run early.
		final RailShape shape = front.getAxis() == Direction.Axis.X ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH;
		final int length = 2 + random.nextInt(3);
		for (int i = 2; i < 2 + length; i++) {
			if (this.placeOnGround(level, origin.relative(front, i), Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, shape)) == null) {
				break;
			}
		}
		return true;
	}

	/** Drops to the column's surface and places there if the spot is open dry ground; returns where, or null. */
	private BlockPos placeOnGround(final WorldGenLevel level, final BlockPos column, final BlockState state) {
		final BlockPos pos = LandmarkPlacement.surface(level, column.getX(), column.getZ());
		if (!LandmarkPlacement.canStand(level, pos)) {
			return null;
		}
		LandmarkPlacement.set(level, pos, state, false);
		return pos;
	}
}
