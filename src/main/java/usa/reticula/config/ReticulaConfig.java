package usa.reticula.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

import usa.reticula.Reticula;

/**
 * The mod's server-side settings, read once at startup from {@code config/reticula.json}. The file is written
 * with the defaults when it is missing; a broken file is logged and the defaults are used instead of crashing.
 */
public final class ReticulaConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve(Reticula.MOD_ID + ".json");

	private static Data data = new Data();

	private ReticulaConfig() {
	}

	public static void bootstrap() {
		if (Files.notExists(PATH)) {
			write();
			return;
		}
		try (Reader reader = Files.newBufferedReader(PATH)) {
			final Data read = GSON.fromJson(reader, Data.class);
			if (read != null) {
				if (read.packing_tape == null) {
					read.packing_tape = new PackingTape();
				}
				if (read.packing_tape.block_entities == null) {
					read.packing_tape.block_entities = new LinkedHashMap<>();
				}
				data = read;
			}
		} catch (final IOException | JsonParseException e) {
			Reticula.LOGGER.error("Could not read {}, using defaults", PATH, e);
		}
	}

	private static void write() {
		try {
			Files.createDirectories(PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(PATH)) {
				GSON.toJson(data, writer);
			}
		} catch (final IOException e) {
			Reticula.LOGGER.error("Could not write {}", PATH, e);
		}
	}

	/**
	 * Whether packing tape may box up this block entity type: its entry in {@code packing_tape.block_entities} if it has
	 * one, otherwise {@code packing_tape.allow_unlisted}.
	 */
	public static boolean canPack(final BlockEntityType<?> type) {
		final Identifier id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type);
		final Boolean listed = id == null ? null : data.packing_tape.block_entities.get(id.toString());
		return listed != null ? listed : data.packing_tape.allow_unlisted;
	}

	// Field names are the JSON keys, hence snake_case.
	private static final class Data {
		private PackingTape packing_tape = new PackingTape();
	}

	private static final class PackingTape {
		private boolean allow_unlisted = true;
		private Map<String, Boolean> block_entities = defaultBlockEntities();
	}

	// Spawners and vaults would let a player move a structure's loot or mobs wherever they like; the portal and moving
	// piston block entities are not real blocks a player should be able to carry.
	private static Map<String, Boolean> defaultBlockEntities() {
		final Map<String, Boolean> map = new LinkedHashMap<>();
		map.put("minecraft:mob_spawner", false);
		map.put("minecraft:trial_spawner", false);
		map.put("minecraft:vault", false);
		map.put("minecraft:end_portal", false);
		map.put("minecraft:end_gateway", false);
		map.put("minecraft:piston", false);
		map.put("reticula:table_cloth", false);
		return map;
	}
}
