package usa.reticula.blocks.custom.enchanting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;

import org.jspecify.annotations.Nullable;

import usa.reticula.recipes.ReticulaRecipes;

/**
 * What the enchanting infuser offers for an item, worked out the same way on the server and the client (like
 * {@code SawmillRecipe.optionsFor}) so a button index means the same option on both: one row per enchantment found on the
 * enchanted books in the chiseled bookshelves around the infuser, at any level up to the highest one shelved, sorted by
 * enchantment id. Costs come from the chosen level's {@link InfusingRecipe}. Also what a player has learned from enchanting
 * tablets (their infusing recipes, which the spell book reads), since both work from the same recipes.
 */
public final class InfuserOptions {
	public enum State {
		AVAILABLE,
		/** The item already has this enchantment at the highest shelved level or higher. */
		ALREADY_HAS,
		/** Clashes with an enchantment already on the item (Sharpness vs Smite, Silk Touch vs Fortune...). */
		INCOMPATIBLE
	}

	/** {@code recipes} holds one recipe per level on offer, lowest first, and is never empty. */
	public record Option(List<InfusingRecipe> recipes, int currentLevel, State state) {
		public Holder<Enchantment> enchantment() {
			return this.recipes.getFirst().enchantment();
		}

		public int highestLevel() {
			return this.recipes.getLast().level();
		}

		public @Nullable InfusingRecipe at(final int enchantmentLevel) {
			for (final InfusingRecipe recipe : this.recipes) {
				if (recipe.level() == enchantmentLevel) {
					return recipe;
				}
			}
			return null;
		}

		/** Only levels above what the item already has: infusing never lowers an enchantment. */
		public boolean canInfuse(final int enchantmentLevel) {
			return this.state == State.AVAILABLE && enchantmentLevel > this.currentLevel && this.at(enchantmentLevel) != null;
		}
	}

	/** Vanilla's table stops counting at 15 bookshelves; so does the infuser. */
	public static final int MAX_BOOKSHELVES = 15;

	/**
	 * Gear only: enchanted books come from the spell book, so the infuser can't copy them onto plain books. Elytra are named
	 * because vanilla leaves them without the enchantable component (anvil only).
	 */
	public static boolean accepts(final ItemStack stack) {
		return !stack.is(Items.BOOK) && !stack.is(Items.ENCHANTED_BOOK)
				&& (stack.has(DataComponents.ENCHANTABLE) || stack.is(Items.ELYTRA));
	}

	/** The anvil's rule (what the enchantment supports), not the vanilla table's narrower primary items. */
	public static boolean canTakeEnchantment(final ItemStack stack, final Holder<Enchantment> enchantment) {
		return accepts(stack) && enchantment.value().canEnchant(stack);
	}

	public static List<RecipeHolder<InfusingRecipe>> allRecipes(final Level level) {
		return List.copyOf(level.recipeAccess().getSynchronizedRecipes().getAllOfType(ReticulaRecipes.INFUSING));
	}

	private static List<InfusingRecipe> recipesUpTo(final Level level, final Holder<Enchantment> enchantment, final int highestLevel) {
		return allRecipes(level).stream()
				.map(RecipeHolder::value)
				.filter(recipe -> recipe.enchantment().equals(enchantment) && recipe.level() <= highestLevel)
				.sorted(Comparator.comparingInt(InfusingRecipe::level))
				.toList();
	}

	public static List<Option> optionsFor(final Level level, final ItemStack stack, final ItemEnchantments shelves) {
		if (stack.isEmpty() || !accepts(stack)) {
			return List.of();
		}
		final ItemEnchantments onItem = EnchantmentHelper.getEnchantmentsForCrafting(stack);
		final List<Option> options = new ArrayList<>();
		shelves.keySet().stream()
				.sorted(Comparator.comparing(InfuserOptions::enchantmentId))
				.forEach(enchantment -> {
					if (!canTakeEnchantment(stack, enchantment)) {
						return;
					}
					final List<InfusingRecipe> recipes = recipesUpTo(level, enchantment, shelves.getLevel(enchantment));
					if (recipes.isEmpty()) {
						return;
					}
					final int currentLevel = onItem.getLevel(enchantment);
					final Set<Holder<Enchantment>> others = new HashSet<>(onItem.keySet());
					others.remove(enchantment);
					final State state;
					if (currentLevel >= recipes.getLast().level()) {
						state = State.ALREADY_HAS;
					} else if (!EnchantmentHelper.isEnchantmentCompatible(others, enchantment)) {
						state = State.INCOMPATIBLE;
					} else {
						state = State.AVAILABLE;
					}
					options.add(new Option(recipes, currentLevel, state));
				});
		return options;
	}

	/**
	 * Every enchantment on the enchanted books in the chiseled bookshelves around {@code pos}, at the highest level found. The
	 * shelves count where vanilla's bookshelves do ({@link EnchantingTableBlock#BOOKSHELF_OFFSETS}, air between), so one library
	 * ring serves both. Server only: chiseled bookshelves don't sync their books to clients, hence the infuser's opening data.
	 */
	public static ItemEnchantments shelfEnchantments(final Level level, final BlockPos pos) {
		final ItemEnchantments.Mutable found = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
		for (final BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
			if (!isChiseledShelf(level, pos, offset) || !(level.getBlockEntity(pos.offset(offset)) instanceof final ChiseledBookShelfBlockEntity shelf)) {
				continue;
			}
			for (int slot = 0; slot < ChiseledBookShelfBlockEntity.MAX_BOOKS_IN_STORAGE; slot++) {
				final ItemEnchantments book = shelf.getItem(slot).getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
				for (final var entry : book.entrySet()) {
					found.upgrade(entry.getKey(), entry.getIntValue());
				}
			}
		}
		return found.toImmutable();
	}

	/** Vanilla's bookshelf count, with a chiseled bookshelf counting as one bookshelf wherever a bookshelf would. */
	public static int countBookshelves(final Level level, final BlockPos pos) {
		int count = 0;
		for (final BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
			if (EnchantingTableBlock.isValidBookShelf(level, pos, offset) || isChiseledShelf(level, pos, offset)) {
				count++;
			}
		}
		return Math.min(count, MAX_BOOKSHELVES);
	}

	private static boolean isChiseledShelf(final Level level, final BlockPos pos, final BlockPos offset) {
		return level.getBlockState(pos.offset(offset)).is(Blocks.CHISELED_BOOKSHELF)
				&& level.getBlockState(pos.offset(offset.getX() / 2, offset.getY(), offset.getZ() / 2)).is(BlockTags.ENCHANTMENT_POWER_TRANSMITTER);
	}

	/** Each enchantment the player has learned from tablets, at the highest level learned. */
	public static ItemEnchantments learnedLevels(final ServerPlayer player) {
		final ItemEnchantments.Mutable learned = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
		for (final RecipeHolder<InfusingRecipe> holder : allRecipes(player.level())) {
			if (player.getRecipeBook().contains(holder.id())) {
				learned.upgrade(holder.value().enchantment(), holder.value().level());
			}
		}
		return learned.toImmutable();
	}

	/**
	 * The infusing recipes a tablet teaches that the player doesn't know yet: every level up to the tablet's, for each
	 * enchantment on it. Curses have no recipes, so they teach nothing.
	 */
	public static List<RecipeHolder<?>> unknownRecipesIn(final ServerPlayer player, final ItemEnchantments taught) {
		final List<RecipeHolder<?>> unknown = new ArrayList<>();
		for (final RecipeHolder<InfusingRecipe> holder : allRecipes(player.level())) {
			final InfusingRecipe recipe = holder.value();
			if (recipe.enchantment().is(EnchantmentTags.CURSE)) {
				continue;
			}
			if (recipe.level() <= taught.getLevel(recipe.enchantment()) && !player.getRecipeBook().contains(holder.id())) {
				unknown.add(holder);
			}
		}
		return unknown;
	}

	public static String enchantmentId(final Holder<Enchantment> enchantment) {
		return enchantment.unwrapKey().map(key -> key.identifier().toString()).orElse("");
	}

	private InfuserOptions() {
	}
}
