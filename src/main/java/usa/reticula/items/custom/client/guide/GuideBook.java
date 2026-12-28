package usa.reticula.items.custom.client.guide;

import java.util.List;
import java.util.Map;

import net.minecraft.resources.Identifier;

import org.jspecify.annotations.Nullable;

/**
 * A data-driven guide book, loaded from {@code assets/<namespace>/guide/<book>/} by {@link GuideBookLoader}: {@code book.json}
 * (title, landing text), {@code categories/*.json} and {@code entries/<category>/*.json}. Entry ids are
 * {@code <namespace>:<category>/<name>}; text links use them. {@code background} is the open-book sheet (512x256, the book at 0,0,
 * same page geometry as the default {@code textures/gui/guide/book.png}); null means the default.
 */
public record GuideBook(Identifier id, String title, @Nullable String landingText, @Nullable Identifier background, List<GuideCategory> categories,
		Map<Identifier, GuideEntry> entries) {
	public @Nullable GuideCategory category(final Identifier categoryId) {
		for (final GuideCategory category : this.categories) {
			if (category.id().equals(categoryId)) {
				return category;
			}
		}
		return null;
	}
}
