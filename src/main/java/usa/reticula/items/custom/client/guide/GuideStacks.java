package usa.reticula.items.custom.client.guide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;

/**
 * Item stacks written in guide JSON: an item id string, a full item stack object ({@code {"id", "count", "components"}}, the
 * vanilla {@link ItemStack#CODEC}), or a list of either, which the page cycles through once a second. Parsed when first drawn
 * rather than at resource load, because components need the world's registries.
 */
public final class GuideStacks {
	private static final Map<JsonElement, List<ItemStack>> CACHE = new HashMap<>();

	public static List<ItemStack> resolve(final @Nullable JsonElement json) {
		if (json == null || json.isJsonNull()) {
			return List.of();
		}
		return CACHE.computeIfAbsent(json, GuideStacks::parse);
	}

	/** The stack a cycling list shows right now. */
	public static ItemStack current(final List<ItemStack> stacks) {
		return stacks.isEmpty() ? ItemStack.EMPTY : stacks.get((int) (Util.getMillis() / 1000L % stacks.size()));
	}

	public static ItemStack first(final @Nullable JsonElement json) {
		final List<ItemStack> stacks = resolve(json);
		return stacks.isEmpty() ? ItemStack.EMPTY : stacks.getFirst();
	}

	static void clearCache() {
		CACHE.clear();
	}

	private static List<ItemStack> parse(final JsonElement json) {
		final List<ItemStack> stacks = new ArrayList<>();
		if (json.isJsonArray()) {
			for (final JsonElement element : json.getAsJsonArray()) {
				stacks.addAll(parse(element));
			}
			return List.copyOf(stacks);
		}
		if (json.isJsonPrimitive()) {
			final Identifier id = Identifier.tryParse(json.getAsString());
			if (id != null && BuiltInRegistries.ITEM.containsKey(id)) {
				return List.of(new ItemStack(BuiltInRegistries.ITEM.getValue(id)));
			}
			Reticula.LOGGER.warn("Guide book: unknown item '{}'", json.getAsString());
			return List.of();
		}
		final Minecraft minecraft = Minecraft.getInstance();
		final DynamicOps<JsonElement> ops = minecraft.level != null ? RegistryOps.create(JsonOps.INSTANCE, minecraft.level.registryAccess()) : JsonOps.INSTANCE;
		return ItemStack.CODEC.parse(ops, json)
				.resultOrPartial(error -> Reticula.LOGGER.warn("Guide book: bad item stack {}: {}", json, error))
				.map(List::of)
				.orElse(List.of());
	}

	private GuideStacks() {
	}
}
