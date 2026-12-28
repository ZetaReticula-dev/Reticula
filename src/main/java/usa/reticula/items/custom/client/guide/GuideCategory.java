package usa.reticula.items.custom.client.guide;

import java.util.List;

import com.google.gson.JsonElement;

import net.minecraft.resources.Identifier;

import org.jspecify.annotations.Nullable;

/** {@code guide/<book>/categories/<name>.json}, with its entries already sorted. */
public record GuideCategory(Identifier id, String name, @Nullable String description, JsonElement icon, int sort, List<GuideEntry> entries) {
}
