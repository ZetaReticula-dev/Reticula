package usa.reticula.items.custom.client.guide;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

import org.jspecify.annotations.Nullable;

/**
 * Guide text markup, written in lang files (so it can be translated): {@code **bold**}, {@code __highlighted term__},
 * {@code [link text](category/entry)} (an entry id; the namespace defaults to the book's), one paragraph per line, and lines
 * starting {@code "- "} as bullets, and paragraphs starting {@code "!tip "}, {@code "!warning "} or {@code "!remember "} as boxed
 * callouts (the For Dummies margin icons). Wrapped here rather than by {@code Font.split} so each line knows where its links are.
 */
public final class GuideText {
	public static final int LINE_HEIGHT = 10;
	public static final int PARAGRAPH_GAP = 4;
	public static final int BULLET_INDENT = 8;
	/** How far a callout's text sits in from each side of its box. */
	public static final int CALLOUT_PAD = 4;
	public static final int HIGHLIGHT_COLOR = 0xFF8A3A0F;
	public static final int LINK_COLOR = 0xFF2B4C86;
	private static final String LINK_PREFIX = "reticula_guide:";

	public enum Callout {
		TIP(0xFF9A4A12, 0x30E08A3A),
		WARNING(0xFFA02020, 0x30D04030),
		REMEMBER(0xFF2B4C86, 0x283A64B0);

		public final int color;
		public final int background;

		Callout(final int color, final int background) {
			this.color = color;
			this.background = background;
		}

		String key() {
			return "guide.reticula.callout." + this.name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * One wrapped line, drawn {@code indent} pixels in; a bullet line draws its dot in that indent. {@code links} are x ranges
	 * relative to where the text starts. A callout line also knows whether it is its box's first or last line, to pad the box.
	 */
	public record Line(FormattedCharSequence text, int indent, boolean bullet, List<Link> links, @Nullable Callout callout, boolean first, boolean last) {
	}

	public record Link(int x0, int x1, Identifier entry) {
	}

	/** A layout block: a line, or (when {@code line} is null) a gap of {@code gap} pixels between paragraphs. */
	public record Piece(@Nullable Line line, int gap) {
	}

	/** Looks up {@code keyOrText} as a lang key (or keeps it as literal text) and lays it out into lines and paragraph gaps. */
	public static List<Piece> layout(final Font font, final String keyOrText, final int width, final String defaultNamespace) {
		final String raw = Language.getInstance().getOrDefault(keyOrText);
		final List<Piece> pieces = new ArrayList<>();
		for (final String paragraph : raw.split("\n")) {
			if (paragraph.isBlank()) {
				continue;
			}
			if (!pieces.isEmpty()) {
				pieces.add(new Piece(null, PARAGRAPH_GAP));
			}
			Callout callout = null;
			String body = paragraph;
			for (final Callout kind : Callout.values()) {
				final String prefix = "!" + kind.name().toLowerCase(Locale.ROOT) + " ";
				if (paragraph.startsWith(prefix)) {
					callout = kind;
					body = paragraph.substring(prefix.length());
				}
			}
			final boolean bullet = callout == null && body.startsWith("- ");
			final MutableComponent text = parse(bullet ? body.substring(2) : body, defaultNamespace);
			final MutableComponent shown = callout == null ? text
					: Component.empty().append(Component.literal(Language.getInstance().getOrDefault(callout.key()) + " ")
							.withStyle(Style.EMPTY.withBold(true).withColor(callout.color))).append(text);
			final int indent = bullet ? BULLET_INDENT : callout != null ? CALLOUT_PAD : 0;
			final List<FormattedText> lines = font.getSplitter().splitLines(shown, width - indent - (callout != null ? CALLOUT_PAD : 0), Style.EMPTY);
			boolean first = true;
			for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
				final FormattedText wrapped = lines.get(lineIndex);
				final List<Link> links = new ArrayList<>();
				final int[] x = {0};
				wrapped.visitUnbounded((FormattedText.StyledContentConsumer<Void>) (style, string) -> {
					final int w = font.width(FormattedText.of(string, style));
					final String insertion = style.getInsertion();
					if (insertion != null && insertion.startsWith(LINK_PREFIX)) {
						links.add(new Link(x[0], x[0] + w, Identifier.parse(insertion.substring(LINK_PREFIX.length()))));
					}
					x[0] += w;
					return Optional.empty();
				}, Style.EMPTY);
				pieces.add(new Piece(new Line(Language.getInstance().getVisualOrder(wrapped), indent, bullet && first, List.copyOf(links), callout, first,
						lineIndex == lines.size() - 1), 0));
				first = false;
			}
		}
		return pieces;
	}

	private static MutableComponent parse(final String text, final String defaultNamespace) {
		final MutableComponent result = Component.empty();
		final StringBuilder run = new StringBuilder();
		boolean bold = false;
		boolean highlight = false;
		int i = 0;
		while (i < text.length()) {
			if (text.startsWith("**", i)) {
				flush(result, run, style(bold, highlight));
				bold = !bold;
				i += 2;
			} else if (text.startsWith("__", i)) {
				flush(result, run, style(bold, highlight));
				highlight = !highlight;
				i += 2;
			} else if (text.charAt(i) == '[') {
				final int labelEnd = text.indexOf("](", i);
				final int targetEnd = labelEnd < 0 ? -1 : text.indexOf(')', labelEnd);
				if (targetEnd < 0) {
					run.append('[');
					i++;
					continue;
				}
				flush(result, run, style(bold, highlight));
				final String target = text.substring(labelEnd + 2, targetEnd);
				final Identifier entry = target.contains(":") ? Identifier.parse(target) : Identifier.fromNamespaceAndPath(defaultNamespace, target);
				result.append(Component.literal(text.substring(i + 1, labelEnd))
						.withStyle(style(bold, false).withColor(LINK_COLOR).withUnderlined(true).withInsertion(LINK_PREFIX + entry)));
				i = targetEnd + 1;
			} else {
				run.append(text.charAt(i));
				i++;
			}
		}
		flush(result, run, style(bold, highlight));
		return result;
	}

	private static Style style(final boolean bold, final boolean highlight) {
		Style style = Style.EMPTY;
		if (bold) {
			style = style.withBold(true);
		}
		if (highlight) {
			style = style.withColor(HIGHLIGHT_COLOR);
		}
		return style;
	}

	private static void flush(final MutableComponent result, final StringBuilder run, final Style style) {
		if (!run.isEmpty()) {
			result.append(Component.literal(run.toString()).withStyle(style));
			run.setLength(0);
		}
	}

	private GuideText() {
	}
}
