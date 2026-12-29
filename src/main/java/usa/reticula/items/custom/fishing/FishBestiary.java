package usa.reticula.items.custom.fishing;

import java.util.List;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.StatType;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;

/**
 * What the Angler's Bestiary knows: the fish it lists, and how many of each a player has reeled in. The counts are a
 * vanilla statistic per fish, like "times mined" per block, so they belong to the player and not to the book: vanilla saves
 * them, keeps them through death, and sends them to the client when a screen asks. A lost book can simply be crafted again.
 */
public final class FishBestiary {
	public static final StatType<Item> FISH_CAUGHT = Registry.register(BuiltInRegistries.STAT_TYPE, Reticula.id("fish_caught"),
			new StatType<>(BuiltInRegistries.ITEM, Component.translatable("stat_type.reticula.fish_caught")));

	/** The picture behind a fish; each is a sprite in {@code gui/sprites/bestiary/}. */
	public enum Water {
		RIVER("river"), SWAMP("swamp"), OCEAN("ocean"), CAVE("cave");

		private final String sprite;

		Water(final String sprite) {
			this.sprite = sprite;
		}

		public String sprite() {
			return this.sprite;
		}
	}

	public record Entry(Item fish, Water water) {
	}

	/** In the book's order. A new fish needs a line here and its two {@code bestiary.reticula.<fish>} lang keys. */
	public static final List<Entry> ENTRIES = List.of(
			new Entry(Items.COD, Water.OCEAN),
			new Entry(Items.SALMON, Water.RIVER),
			new Entry(Items.TROPICAL_FISH, Water.OCEAN),
			new Entry(Items.PUFFERFISH, Water.OCEAN),
			new Entry(ReticulaItems.BLUEGILL, Water.RIVER),
			new Entry(ReticulaItems.YELLOW_PERCH, Water.RIVER),
			new Entry(ReticulaItems.LARGEMOUTH_BASS, Water.RIVER),
			new Entry(ReticulaItems.RAINBOW_TROUT, Water.RIVER),
			new Entry(ReticulaItems.CARP, Water.RIVER),
			new Entry(ReticulaItems.KOI, Water.RIVER),
			new Entry(ReticulaItems.CATFISH, Water.SWAMP),
			new Entry(ReticulaItems.EEL, Water.SWAMP),
			new Entry(ReticulaItems.NORTHERN_PIKE, Water.RIVER),
			new Entry(ReticulaItems.PIRANHA, Water.SWAMP),
			new Entry(ReticulaItems.ALLIGATOR_GAR, Water.SWAMP),
			new Entry(ReticulaItems.STURGEON, Water.RIVER),
			new Entry(ReticulaItems.HERRING, Water.OCEAN),
			new Entry(ReticulaItems.MACKEREL, Water.OCEAN),
			new Entry(ReticulaItems.FLOUNDER, Water.OCEAN),
			new Entry(ReticulaItems.ARCTIC_CHAR, Water.OCEAN),
			new Entry(ReticulaItems.RED_SNAPPER, Water.OCEAN),
			new Entry(ReticulaItems.LIONFISH, Water.OCEAN),
			new Entry(ReticulaItems.TUNA, Water.OCEAN),
			new Entry(ReticulaItems.SWORDFISH, Water.OCEAN),
			new Entry(ReticulaItems.ANGLERFISH, Water.CAVE),
			new Entry(ReticulaItems.CAVEFISH, Water.CAVE));

	public static void bootstrap() {
	}

	/** The living fish's name, which has the same id as its item: vanilla calls the items "Raw Cod" and "Raw Salmon". */
	public static Component name(final Item fish) {
		return Component.translatable(BuiltInRegistries.ITEM.getKey(fish).toLanguageKey("entity"));
	}

	public static int caught(final StatsCounter stats, final Item fish) {
		return stats.getValue(FISH_CAUGHT, fish);
	}

	public static int speciesCaught(final StatsCounter stats) {
		int species = 0;
		for (final Entry entry : ENTRIES) {
			if (caught(stats, entry.fish()) > 0) {
				species++;
			}
		}
		return species;
	}

	/** Writes down what a player just reeled in, and tells them when it's a fish they never had before. */
	static void record(final ServerPlayer player, final List<ItemStack> items) {
		for (final ItemStack stack : items) {
			if (stack.isEmpty() || !isListed(stack.getItem())) {
				continue;
			}
			final boolean first = caught(player.getStats(), stack.getItem()) == 0;
			player.awardStat(FISH_CAUGHT.get(stack.getItem()), stack.getCount());
			if (first) {
				player.sendOverlayMessage(Component.translatable("bestiary.reticula.new_fish", name(stack.getItem()),
						speciesCaught(player.getStats()), ENTRIES.size()));
				player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
			}
		}
	}

	private static boolean isListed(final Item item) {
		for (final Entry entry : ENTRIES) {
			if (entry.fish() == item) {
				return true;
			}
		}
		return false;
	}

	private FishBestiary() {
	}
}
