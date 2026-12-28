package usa.reticula.items.custom.client.guide;

import java.util.List;

import com.google.gson.JsonElement;

import net.minecraft.resources.Identifier;

import org.jspecify.annotations.Nullable;

/**
 * One page of a {@link GuideEntry}, as written in the entry's JSON {@code pages} list. Every page may carry a {@code title} and a
 * {@code text} (lang keys, or literal text); the page's illustration sits between them, and text that doesn't fit flows onto
 * continuation pages. Item stacks stay as raw JSON until drawn - see {@link GuideStacks}.
 */
public sealed interface GuidePage {
	@Nullable String title();

	@Nullable String text();

	/** {@code "type": "text"}: just the title and text. */
	record Text(@Nullable String title, @Nullable String text) implements GuidePage {
	}

	/**
	 * {@code "type": "recipe"}: {@code "recipe": id} or {@code "recipes": [ids]}. Crafting (shaped/shapeless), smelting, infusing and casting
	 * table/basin recipes, read from the recipes the server synced, so the page always matches the data pack.
	 */
	record Recipe(@Nullable String title, @Nullable String text, List<Identifier> recipes) implements GuidePage {
	}

	/** {@code "type": "multiblock"}: a still 3D picture of a structure, drawn from the real block models - see {@link GuideMultiblock}. */
	record Multiblock(@Nullable String title, @Nullable String text, GuideMultiblock multiblock) implements GuidePage {
	}

	/** {@code "type": "spotlight"}: one item drawn large. {@code item} may be a list, which cycles. */
	record Spotlight(@Nullable String title, @Nullable String text, JsonElement item) implements GuidePage {
	}

	/** {@code "type": "bench"}: tool bench crafts, {@code "rows": [{"pattern", "material", "result"}]}; the bench has no recipe type to read. */
	record Bench(@Nullable String title, @Nullable String text, List<BenchRow> rows) implements GuidePage {
	}

	/** {@code "type": "process"}: what a machine turns into what, {@code "rows": [{"from", "at", "to"}]}, for work that has no crafting recipe. */
	record Process(@Nullable String title, @Nullable String text, List<ProcessRow> rows) implements GuidePage {
	}

	record ProcessRow(JsonElement from, JsonElement at, JsonElement to) {
	}

	record BenchRow(JsonElement pattern, @Nullable JsonElement material, JsonElement result) {
	}

	/**
	 * {@code "type": "image"}: any PNG, by its full texture path ({@code "reticula:textures/gui/guide/bloomery.png"}). By
	 * default it fits the page width, so a big render or screenshot comes out sharp; {@code width}/{@code height} (GUI pixels) override
	 * that, 0 when not given. {@code fileWidth}/{@code fileHeight} are the PNG's own size, read when the book loads.
	 */
	record Image(@Nullable String title, @Nullable String text, Identifier texture, int width, int height, int fileWidth, int fileHeight)
			implements GuidePage {
	}
}
