package usa.reticula.blocks.custom.smelting.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.Nullable;

import usa.reticula.items.custom.forging.ForgePartShape;

/**
 * Which of a flat item's 16x16 pixels are see-through, so poured metal can fill exactly the hole of a cast (or the gaps
 * around a part a metal cast is poured over), and where a part must sit to lie exactly in its shape's hole. Read once per item model from {@code textures/item/<model>.png}, which is
 * where every cast, part, ingot and nugget keeps its single layer, or from {@code textures/block} for flat items drawn
 * from their block (iron bars); anything else gets null and the whole hole fills.
 * Cached for the session, so a texture edited while the game runs shows its old hole until restart.
 */
final class TableItemHoles {
	static final int[] NO_SHIFT = {0, 0};
	private static final Map<Identifier, Optional<boolean[]>> CACHE = new HashMap<>();

	/** Row-major, row 0 = the texture's top; true = see-through. */
	static boolean @Nullable [] of(final ItemStack stack) {
		final Identifier model = stack.get(DataComponents.ITEM_MODEL);
		if (model == null) {
			return null;
		}
		return CACHE.computeIfAbsent(model, TableItemHoles::read).orElse(null);
	}

	/**
	 * How many texels to move a part so it lies over its shape's hole (the sand cast's hole: copper and iron casts copy
	 * it): centres the part's opaque bounds on the hole's see-through bounds. Parts are drawn from vanilla's tools, so
	 * their pixels already match the hole and only sit elsewhere on the canvas. {0, 0} when either texture is unknown.
	 */
	static int[] shift(final ItemStack part, final ForgePartShape shape) {
		final boolean[] partHoles = of(part);
		// The iron-cast-only heads have no sand cast; their iron cast has the same hole.
		final boolean[] castHoles = of(new ItemStack(shape.ironCastOnly() ? shape.ironCast() : shape.sandCast()));
		if (partHoles == null || castHoles == null) {
			return NO_SHIFT;
		}
		final int[] solid = bounds(partHoles, false);
		final int[] hole = bounds(castHoles, true);
		if (solid == null || hole == null) {
			return NO_SHIFT;
		}
		return new int[] {Math.round((hole[0] + hole[2] - solid[0] - solid[2]) / 2.0F), Math.round((hole[1] + hole[3] - solid[1] - solid[3]) / 2.0F)};
	}

	/** {minX, minY, maxX, maxY} of the pixels whose see-through flag equals {@code seeThrough}, or null if none. */
	private static int @Nullable [] bounds(final boolean[] holes, final boolean seeThrough) {
		int minX = 16;
		int minY = 16;
		int maxX = -1;
		int maxY = -1;
		for (int y = 0; y < 16; y++) {
			for (int x = 0; x < 16; x++) {
				if (holes[y * 16 + x] == seeThrough) {
					minX = Math.min(minX, x);
					minY = Math.min(minY, y);
					maxX = Math.max(maxX, x);
					maxY = Math.max(maxY, y);
				}
			}
		}
		return maxX < 0 ? null : new int[] {minX, minY, maxX, maxY};
	}

	private static Optional<boolean[]> read(final Identifier model) {
		final ResourceManager resources = Minecraft.getInstance().getResourceManager();
		final Optional<Resource> resource = resources.getResource(model.withPath(path -> "textures/item/" + path + ".png"))
				.or(() -> resources.getResource(model.withPath(path -> "textures/block/" + path + ".png")));
		if (resource.isEmpty()) {
			return Optional.empty();
		}
		try (InputStream stream = resource.get().open(); NativeImage image = NativeImage.read(stream)) {
			// Higher-resolution packs: sample one pixel per 16th of the (first, square) frame.
			final int scale = Math.max(1, image.getWidth() / 16);
			final boolean[] holes = new boolean[256];
			for (int y = 0; y < 16; y++) {
				for (int x = 0; x < 16; x++) {
					holes[y * 16 + x] = image.getPixel(x * scale, y * scale) >>> 24 == 0;
				}
			}
			return Optional.of(holes);
		} catch (final IOException e) {
			return Optional.empty();
		}
	}

	private TableItemHoles() {
	}
}
