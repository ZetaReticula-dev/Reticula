package usa.reticula.items.custom.client.guide;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;

/**
 * Loads every guide book from client resources ({@code assets/<namespace>/guide/<book>/...}), so resource packs can override
 * pages and F3+T reloads them. A broken file is logged and skipped, never fatal: the rest of the book still opens.
 */
public final class GuideBookLoader implements ResourceManagerReloadListener {
	private static final FileToIdConverter FILES = FileToIdConverter.json("guide");
	private static Map<Identifier, GuideBook> books = Map.of();

	public static @Nullable GuideBook get(final Identifier book) {
		return books.get(book);
	}

	@Override
	public void onResourceManagerReload(final ResourceManager manager) {
		final Map<Identifier, JsonObject> bookFiles = new HashMap<>();
		final Map<Identifier, Map<Identifier, JsonObject>> categoryFiles = new HashMap<>();
		final Map<Identifier, Map<Identifier, JsonObject>> entryFiles = new HashMap<>();
		for (final Map.Entry<Identifier, Resource> file : FILES.listMatchingResources(manager).entrySet()) {
			final Identifier id = FILES.fileToId(file.getKey());
			final String[] path = id.getPath().split("/", 3);
			final JsonObject json;
			try (final Reader reader = file.getValue().openAsReader()) {
				json = JsonParser.parseReader(reader).getAsJsonObject();
			} catch (final Exception exception) {
				Reticula.LOGGER.error("Guide book: couldn't read {}", file.getKey(), exception);
				continue;
			}
			final Identifier book = Identifier.fromNamespaceAndPath(id.getNamespace(), path[0]);
			if (path.length == 2 && path[1].equals("book")) {
				bookFiles.put(book, json);
			} else if (path.length == 3 && path[1].equals("categories")) {
				categoryFiles.computeIfAbsent(book, key -> new HashMap<>()).put(Identifier.fromNamespaceAndPath(id.getNamespace(), path[2]), json);
			} else if (path.length == 3 && path[1].equals("entries")) {
				entryFiles.computeIfAbsent(book, key -> new HashMap<>()).put(Identifier.fromNamespaceAndPath(id.getNamespace(), path[2]), json);
			} else {
				Reticula.LOGGER.warn("Guide book: {} isn't book.json, categories/*.json or entries/<category>/*.json", file.getKey());
			}
		}
		final Map<Identifier, GuideBook> loaded = new HashMap<>();
		for (final Map.Entry<Identifier, JsonObject> book : bookFiles.entrySet()) {
			try {
				loaded.put(book.getKey(), buildBook(manager, book.getKey(), book.getValue(), categoryFiles.getOrDefault(book.getKey(), Map.of()),
						entryFiles.getOrDefault(book.getKey(), Map.of())));
			} catch (final RuntimeException exception) {
				Reticula.LOGGER.error("Guide book: couldn't load {}", book.getKey(), exception);
			}
		}
		books = Map.copyOf(loaded);
		GuideStacks.clearCache();
	}

	private static GuideBook buildBook(final ResourceManager manager, final Identifier id, final JsonObject json, final Map<Identifier, JsonObject> categoryFiles,
			final Map<Identifier, JsonObject> entryFiles) {
		final Map<Identifier, List<GuideEntry>> byCategory = new HashMap<>();
		final Map<Identifier, GuideEntry> entries = new LinkedHashMap<>();
		for (final Map.Entry<Identifier, JsonObject> file : entryFiles.entrySet()) {
			try {
				final GuideEntry entry = parseEntry(manager, file.getKey(), file.getValue());
				if (!categoryFiles.containsKey(entry.category())) {
					throw new JsonParseException("no category file for " + entry.category());
				}
				entries.put(entry.id(), entry);
				byCategory.computeIfAbsent(entry.category(), key -> new ArrayList<>()).add(entry);
			} catch (final RuntimeException exception) {
				Reticula.LOGGER.error("Guide book {}: skipping entry {}: {}", id, file.getKey(), exception.getMessage());
			}
		}
		final List<GuideCategory> categories = new ArrayList<>();
		for (final Map.Entry<Identifier, JsonObject> file : categoryFiles.entrySet()) {
			final JsonObject category = file.getValue();
			final List<GuideEntry> categoryEntries = new ArrayList<>(byCategory.getOrDefault(file.getKey(), List.of()));
			categoryEntries.sort(Comparator.comparingInt(GuideEntry::sort).thenComparing(entry -> entry.id().toString()));
			categories.add(new GuideCategory(file.getKey(), string(category, "name"), optionalString(category, "description"), category.get("icon"),
					category.has("sort") ? category.get("sort").getAsInt() : 0, List.copyOf(categoryEntries)));
		}
		categories.sort(Comparator.comparingInt(GuideCategory::sort).thenComparing(category -> category.id().toString()));
		final String background = optionalString(json, "background");
		return new GuideBook(id, string(json, "title"), optionalString(json, "landing_text"), background == null ? null : Identifier.parse(background),
				List.copyOf(categories), Map.copyOf(entries));
	}

	private static GuideEntry parseEntry(final ResourceManager manager, final Identifier fileId, final JsonObject json) {
		final String path = fileId.getPath();
		final int slash = path.indexOf('/');
		if (slash < 0) {
			throw new JsonParseException("entries live in entries/<category>/<name>.json");
		}
		final Identifier category = Identifier.fromNamespaceAndPath(fileId.getNamespace(), path.substring(0, slash));
		final List<GuidePage> pages = new ArrayList<>();
		final JsonArray pageArray = json.getAsJsonArray("pages");
		for (int i = 0; i < pageArray.size(); i++) {
			try {
				pages.add(parsePage(manager, pageArray.get(i).getAsJsonObject()));
			} catch (final RuntimeException exception) {
				throw new JsonParseException("page " + (i + 1) + ": " + exception.getMessage(), exception);
			}
		}
		if (pages.isEmpty()) {
			throw new JsonParseException("an entry needs at least one page");
		}
		return new GuideEntry(fileId, category, string(json, "name"), json.get("icon"), json.has("sort") ? json.get("sort").getAsInt() : 0, List.copyOf(pages));
	}

	private static GuidePage parsePage(final ResourceManager manager, final JsonObject json) {
		final String title = optionalString(json, "title");
		final String text = optionalString(json, "text");
		return switch (string(json, "type")) {
			case "text" -> new GuidePage.Text(title, text);
			case "recipe" -> {
				final List<Identifier> recipes = new ArrayList<>();
				if (json.has("recipe")) {
					recipes.add(Identifier.parse(json.get("recipe").getAsString()));
				}
				if (json.has("recipes")) {
					for (final JsonElement recipe : json.getAsJsonArray("recipes")) {
						recipes.add(Identifier.parse(recipe.getAsString()));
					}
				}
				if (recipes.isEmpty()) {
					throw new JsonParseException("a recipe page needs \"recipe\" or \"recipes\"");
				}
				yield new GuidePage.Recipe(title, text, List.copyOf(recipes));
			}
			case "multiblock" -> new GuidePage.Multiblock(title, text, GuideMultiblock.parse(json));
			case "spotlight" -> new GuidePage.Spotlight(title, text, required(json, "item"));
			case "process" -> {
				final List<GuidePage.ProcessRow> rows = new ArrayList<>();
				for (final JsonElement element : json.getAsJsonArray("rows")) {
					final JsonObject row = element.getAsJsonObject();
					rows.add(new GuidePage.ProcessRow(required(row, "from"), required(row, "at"), required(row, "to")));
				}
				yield new GuidePage.Process(title, text, List.copyOf(rows));
			}
			case "bench" -> {
				final List<GuidePage.BenchRow> rows = new ArrayList<>();
				for (final JsonElement element : json.getAsJsonArray("rows")) {
					final JsonObject row = element.getAsJsonObject();
					rows.add(new GuidePage.BenchRow(required(row, "pattern"), row.get("material"), required(row, "result")));
				}
				yield new GuidePage.Bench(title, text, List.copyOf(rows));
			}
			case "image" -> {
				final Identifier texture = Identifier.parse(string(json, "texture"));
				final int[] size = pngSize(manager, texture);
				yield new GuidePage.Image(title, text, texture, json.has("width") ? json.get("width").getAsInt() : 0,
						json.has("height") ? json.get("height").getAsInt() : 0, size[0], size[1]);
			}
			default -> throw new JsonParseException("unknown page type '" + string(json, "type") + "'");
		};
	}

	/** Width and height from the PNG's IHDR chunk (bytes 16-23), without decoding the image. */
	private static int[] pngSize(final ResourceManager manager, final Identifier texture) {
		final Resource resource = manager.getResource(texture).orElseThrow(() -> new JsonParseException("no texture " + texture));
		try (final DataInputStream in = new DataInputStream(resource.open())) {
			in.skipNBytes(16);
			return new int[] {in.readInt(), in.readInt()};
		} catch (final IOException exception) {
			throw new JsonParseException("couldn't read " + texture + ": " + exception.getMessage());
		}
	}

	private static JsonElement required(final JsonObject json, final String key) {
		final JsonElement element = json.get(key);
		if (element == null) {
			throw new JsonParseException("missing \"" + key + "\"");
		}
		return element;
	}

	private static String string(final JsonObject json, final String key) {
		return required(json, key).getAsString();
	}

	private static @Nullable String optionalString(final JsonObject json, final String key) {
		return json.has(key) ? json.get(key).getAsString() : null;
	}
}
