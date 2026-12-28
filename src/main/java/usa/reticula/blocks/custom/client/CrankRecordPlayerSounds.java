package usa.reticula.blocks.custom.client;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.world.item.JukeboxSong;

import usa.reticula.blocks.custom.CrankRecordPlayerBlock;
import usa.reticula.blocks.custom.CrankRecordPlayerBlockEntity;

/**
 * Starts each loaded record player's song on the client - the job vanilla's {@code LevelEventHandler.playJukeboxSong}
 * does for jukeboxes off level event 1010. There's no event here because the song has to be (re)started at the
 * synced position whenever the client has none playing: on the first crank, after the song was dropped (chunk
 * reload, rejoin, sound engine reload), or for a new playthrough. Pausing/resuming is handled by the running sound
 * itself (see {@link CrankRecordPlayerSoundInstance}), not by restarting it.
 */
public final class CrankRecordPlayerSounds {
	/** Don't (re)start a song this close to its end - it would only play a blip, or nothing, before finishing. */
	private static final int MIN_TICKS_LEFT_TO_START = 10;

	private static final Map<CrankRecordPlayerBlockEntity, CrankRecordPlayerSoundInstance> PLAYING = new HashMap<>();
	/** Per record player, the last playthrough "Now Playing" was shown for, so resuming doesn't re-announce. */
	private static final Map<CrankRecordPlayerBlockEntity, Integer> ANNOUNCED = new HashMap<>();

	private CrankRecordPlayerSounds() {
	}

	public static void bootstrap() {
		ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> {
			if (blockEntity instanceof CrankRecordPlayerBlockEntity recordPlayer) {
				PLAYING.putIfAbsent(recordPlayer, null);
			}
		});
		ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((blockEntity, level) -> {
			if (blockEntity instanceof CrankRecordPlayerBlockEntity recordPlayer) {
				stop(recordPlayer);
				PLAYING.remove(recordPlayer);
				ANNOUNCED.remove(recordPlayer);
			}
		});
		ClientTickEvents.END_CLIENT_TICK.register(CrankRecordPlayerSounds::tick);
	}

	private static void tick(final Minecraft minecraft) {
		if (minecraft.level == null) {
			PLAYING.values().forEach(instance -> {
				if (instance != null) {
					minecraft.getSoundManager().stop(instance);
				}
			});
			PLAYING.clear();
			ANNOUNCED.clear();
			return;
		}

		PLAYING.replaceAll((recordPlayer, instance) -> {
			if (recordPlayer.isRemoved()) {
				if (instance != null) {
					minecraft.getSoundManager().stop(instance);
				}

				return null;
			}

			if (instance != null && instance.belongsTo(recordPlayer) && minecraft.getSoundManager().isActive(instance)) {
				return instance;
			}

			if (instance != null) {
				minecraft.getSoundManager().stop(instance);
			}

			if (!recordPlayer.getBlockState().getValue(CrankRecordPlayerBlock.PLAYING)) {
				return null;
			}

			Optional<Holder<JukeboxSong>> song = JukeboxSong.fromStack(recordPlayer.getTheItem());
			if (song.isEmpty() || recordPlayer.getTicksPlayed() > song.get().value().lengthInTicks() - MIN_TICKS_LEFT_TO_START) {
				return null;
			}

			CrankRecordPlayerSoundInstance started = new CrankRecordPlayerSoundInstance(song.get().value().soundEvent().value(), recordPlayer);
			minecraft.getSoundManager().play(started);
			Integer announced = ANNOUNCED.get(recordPlayer);
			if (announced == null || announced != recordPlayer.getPlaythrough()) {
				ANNOUNCED.put(recordPlayer, recordPlayer.getPlaythrough());
				minecraft.gui.hud.setNowPlaying(song.get().value().description());
			}

			return started;
		});
		PLAYING.keySet().removeIf(CrankRecordPlayerBlockEntity::isRemoved);
	}

	private static void stop(final CrankRecordPlayerBlockEntity recordPlayer) {
		CrankRecordPlayerSoundInstance instance = PLAYING.get(recordPlayer);
		if (instance != null) {
			Minecraft.getInstance().getSoundManager().stop(instance);
		}
	}
}
