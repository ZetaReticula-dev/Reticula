package usa.reticula.recipes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.gamerules.ReticulaGameRules;

/**
 * Optionally makes {@link RecipeLocks} server-wide: once any player has unlocked a locked recipe, every player gets it, including
 * players who join later. Recipe locks live in each player's recipe book, so without this a friend joining a world with
 * a finished base would have to redo the whole early game. Checked every {@link #INTERVAL} ticks rather than on an
 * event, since Fabric has no recipe-unlock event and vanilla grants these from advancements. The shared set is kept in
 * vanilla's command storage (under {@link #STORAGE}), so it survives restarts with no saved-data type of our own.
 * Off unless {@link ReticulaGameRules#SHARED_RECIPE_UNLOCKS} is turned on.
 */
public final class SharedRecipeUnlocks {
	private static final Identifier STORAGE = Reticula.id("shared_recipe_unlocks");
	private static final String KEY = "unlocked";
	private static final int INTERVAL = 40;

	/** Every lockable crafting recipe, found once per data (re)load. */
	private static @Nullable List<ResourceKey<Recipe<?>>> lockedRecipes;

	public static void bootstrap() {
		ServerTickEvents.END_SERVER_TICK.register(SharedRecipeUnlocks::tick);
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> lockedRecipes = null);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> lockedRecipes = null);
	}

	private static void tick(final MinecraftServer server) {
		if (server.getTickCount() % INTERVAL != 0 || !server.overworld().getGameRules().get(ReticulaGameRules.SHARED_RECIPE_UNLOCKS)) {
			return;
		}
		final List<ServerPlayer> players = server.getPlayerList().getPlayers();
		if (players.isEmpty()) {
			return;
		}

		final CompoundTag storage = server.getCommandStorage().get(STORAGE);
		final Set<ResourceKey<Recipe<?>>> shared = new HashSet<>(storage.read(KEY, Recipe.KEY_CODEC.listOf()).orElse(List.of()));
		final int before = shared.size();
		for (final ServerPlayer player : players) {
			for (final ResourceKey<Recipe<?>> recipe : lockedRecipes(server)) {
				if (player.getRecipeBook().contains(recipe)) {
					shared.add(recipe);
				}
			}
		}
		if (shared.size() != before) {
			storage.store(KEY, Recipe.KEY_CODEC.listOf(), new ArrayList<>(shared));
			server.getCommandStorage().set(STORAGE, storage);
		}

		for (final ServerPlayer player : players) {
			final List<RecipeHolder<?>> missing = shared.stream()
					.filter(recipe -> !player.getRecipeBook().contains(recipe))
					.map(recipe -> server.getRecipeManager().byKey(recipe))
					.flatMap(Optional::stream)
					.toList();
			if (!missing.isEmpty()) {
				player.awardRecipes(missing);
			}
		}
	}

	private static List<ResourceKey<Recipe<?>>> lockedRecipes(final MinecraftServer server) {
		if (lockedRecipes == null) {
			final List<ResourceKey<Recipe<?>>> found = new ArrayList<>();
			for (final RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
				if (holder.value() instanceof final CraftingRecipe recipe && !recipe.isSpecial() && resultIsLocked(recipe)) {
					found.add(holder.id());
				}
			}
			lockedRecipes = List.copyOf(found);
		}
		return lockedRecipes;
	}

	/** Reads the result off the recipe's display, since a crafting recipe has no result without an input to assemble. */
	private static boolean resultIsLocked(final CraftingRecipe recipe) {
		for (final RecipeDisplay display : recipe.display()) {
			final Holder<Item> item = switch (display.result()) {
				case final SlotDisplay.ItemStackSlotDisplay stack -> stack.stack().item();
				case final SlotDisplay.ItemSlotDisplay single -> single.item();
				default -> null;
			};
			if (item != null && item.is(RecipeLocks.LOCKED_RESULTS)) {
				return true;
			}
		}
		return false;
	}

	private SharedRecipeUnlocks() {
	}
}
