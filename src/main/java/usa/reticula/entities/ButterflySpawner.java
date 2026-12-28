package usa.reticula.entities;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import usa.reticula.Reticula;
import usa.reticula.entities.custom.Butterfly;

/**
 * Keeps butterflies around players on fair days, the way vanilla's {@code CatSpawner} and {@code PhantomSpawner} run
 * beside the natural spawner. The natural spawner can't do it: it starts 24 blocks out, picks a random height in the
 * whole column, and its ambient cap of 15 is shared with every bat in the caves below. Spots next to flowers win.
 */
public final class ButterflySpawner {
	public static final TagKey<Biome> SPAWNS_BUTTERFLIES = TagKey.create(Registries.BIOME, Reticula.id("spawns_butterflies"));

	private static final int INTERVAL = 300;
	private static final int MAX_NEARBY = 3;
	private static final int COUNT_RADIUS = 64;
	private static final int MIN_DISTANCE = 14;
	private static final int MAX_DISTANCE = 36;
	private static final int TRIES = 12;

	private ButterflySpawner() {
	}

	public static void bootstrap() {
		ServerTickEvents.END_LEVEL_TICK.register(ButterflySpawner::tick);
	}

	private static void tick(final ServerLevel level) {
		if (level.getGameTime() % INTERVAL != 0 || !level.isBrightOutside() || level.isRaining()
				|| !level.getGameRules().get(GameRules.SPAWN_MOBS)) {
			return;
		}
		for (final ServerPlayer player : level.players()) {
			if (player.isSpectator()) {
				continue;
			}
			final AABB nearby = player.getBoundingBox().inflate(COUNT_RADIUS);
			final int room = MAX_NEARBY - level.getEntitiesOfClass(Butterfly.class, nearby).size();
			if (room <= 0) {
				continue;
			}
			final BlockPos spot = findSpot(level, player.blockPosition());
			if (spot != null) {
				spawnGroup(level, spot, Math.min(room, 1 + level.getRandom().nextInt(2)));
			}
		}
	}

	/** The first valid spot with a flower beside it, or else the last valid one found. */
	private static @Nullable BlockPos findSpot(final ServerLevel level, final BlockPos center) {
		final RandomSource random = level.getRandom();
		BlockPos fallback = null;
		for (int i = 0; i < TRIES; i++) {
			final float angle = random.nextFloat() * Mth.TWO_PI;
			final int distance = Mth.nextInt(random, MIN_DISTANCE, MAX_DISTANCE);
			final BlockPos column = center.offset(Mth.floor(Mth.cos(angle) * distance), 0, Mth.floor(Mth.sin(angle) * distance));
			if (!level.isPositionEntityTicking(column)) {
				continue;
			}
			final BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
			if (Math.abs(pos.getY() - center.getY()) > COUNT_RADIUS / 2 || !canSpawnAt(level, pos)) {
				continue;
			}
			if (hasFlower(level, pos)) {
				return pos;
			}
			fallback = pos;
		}
		return fallback;
	}

	private static boolean canSpawnAt(final ServerLevel level, final BlockPos pos) {
		return level.getBiome(pos).is(SPAWNS_BUTTERFLIES)
				&& SpawnPlacements.isSpawnPositionOk(ReticulaEntities.BUTTERFLY, level, pos)
				&& SpawnPlacements.checkSpawnRules(ReticulaEntities.BUTTERFLY, level, EntitySpawnReason.NATURAL, pos, level.getRandom())
				&& level.noCollision(ReticulaEntities.BUTTERFLY.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5));
	}

	private static boolean hasFlower(final ServerLevel level, final BlockPos pos) {
		for (final BlockPos near : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
			if (level.getBlockState(near).is(BlockTags.FLOWERS)) {
				return true;
			}
		}
		return false;
	}

	private static void spawnGroup(final ServerLevel level, final BlockPos center, final int count) {
		final RandomSource random = level.getRandom();
		for (int i = 0; i < count; i++) {
			final BlockPos pos = i == 0 ? center
					: level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, center.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2));
			if (!canSpawnAt(level, pos)) {
				continue;
			}
			final Butterfly butterfly = ReticulaEntities.BUTTERFLY.create(level, EntitySpawnReason.NATURAL);
			if (butterfly != null) {
				butterfly.snapTo(pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
				butterfly.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
				level.addFreshEntityWithPassengers(butterfly);
			}
		}
	}
}
