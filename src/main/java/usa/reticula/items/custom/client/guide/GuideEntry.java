package usa.reticula.items.custom.client.guide;

import java.util.List;

import com.google.gson.JsonElement;

import net.minecraft.resources.Identifier;

/** {@code guide/<book>/entries/<category>/<name>.json}: one topic, listed in its category and opened by links. */
public record GuideEntry(Identifier id, Identifier category, String name, JsonElement icon, int sort, List<GuidePage> pages) {
}
