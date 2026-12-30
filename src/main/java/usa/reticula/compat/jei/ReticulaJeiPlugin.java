package usa.reticula.compat.jei;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;

import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import usa.reticula.mixin.AbstractContainerScreenAccessor;
import usa.reticula.Reticula;
import usa.reticula.blocks.custom.FletchingTableMenu;
import usa.reticula.blocks.custom.client.ToolBenchScreen;
import usa.reticula.blocks.custom.client.FletchingTableScreen;
import usa.reticula.blocks.custom.cooking.CookingPotBlockEntity;
import usa.reticula.blocks.custom.cooking.CookingPotMenu;
import usa.reticula.blocks.custom.cooking.TeaPotBlockEntity;
import usa.reticula.blocks.custom.cooking.TeaPotMenu;
import usa.reticula.blocks.custom.cooking.client.CookingPotScreen;
import usa.reticula.blocks.custom.cooking.client.TeaPotScreen;
import usa.reticula.blocks.custom.sawmill.SawmillMenu;
import usa.reticula.blocks.custom.smelting.SmelterMenu;
import usa.reticula.blocks.custom.smelting.client.SmelterScreen;
import usa.reticula.components.ReticulaDataComponents;
import usa.reticula.items.ReticulaItems;
import usa.reticula.menus.ReticulaMenus;
import usa.reticula.recipes.ReticulaRecipes;

/**
 * Shows every custom recipe in JEI. Loaded only through the {@code jei_mod_plugin} entrypoint in {@code fabric.mod.json}, so
 * nothing else may refer to this package: the mod has to run without JEI installed. Recipes come from the set the server
 * syncs ({@link ReticulaRecipes}), which JEI waits for before it asks.
 */
@JeiPlugin
public final class ReticulaJeiPlugin implements IModPlugin {
	private static final int PLAYER_SLOTS = 36;

	@Override
	public Identifier getPluginUid() {
		return Reticula.id("jei");
	}

	/** One handle item for every wood: without this JEI treats all of them as the same item. */
	@Override
	public void registerItemSubtypes(final ISubtypeRegistration registration) {
		registration.registerFromDataComponentTypes(ReticulaItems.TOOL_HANDLE, ReticulaDataComponents.HANDLE_WOOD);
	}

	@Override
	public void registerCategories(final IRecipeCategoryRegistration registration) {
		final IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
		registration.addRecipeCategories(
				new ClayFurnaceCategory(),
				new CookingPotCategory(gui),
				new TeaPotCategory(gui),
				new CuttingBoardCategory(),
				new SawmillCategory(),
				new MeltingCategory(),
				new AlloyingCategory(),
				new MoldShapingCategory(JeiTypes.TOOL_BENCH, "tool_bench"),
				new MoldShapingCategory(JeiTypes.CAST_PRESSING, "cast_pressing"),
				new CastingTableCategory(),
				new CastingBasinCategory(),
				new AssemblyCategory(),
				new FletchingCategory(),
				new InfusingCategory());
	}

	@Override
	public void registerRecipes(final IRecipeRegistration registration) {
		final Level level = Objects.requireNonNull(Minecraft.getInstance().level, "JEI asked for recipes outside a world");
		registration.addRecipes(JeiTypes.COOKING, synced(level, ReticulaRecipes.COOKING));
		registration.addRecipes(JeiTypes.STEEPING, synced(level, ReticulaRecipes.STEEPING));
		registration.addRecipes(JeiTypes.CUTTING_BOARD, synced(level, ReticulaRecipes.CUTTING_BOARD));
		registration.addRecipes(JeiTypes.SAWMILL, synced(level, ReticulaRecipes.SAWMILL));
		registration.addRecipes(JeiTypes.MELTING, synced(level, ReticulaRecipes.MELTING));
		registration.addRecipes(JeiTypes.CASTING_TABLE, synced(level, ReticulaRecipes.CASTING_TABLE));
		registration.addRecipes(JeiTypes.CASTING_BASIN, synced(level, ReticulaRecipes.CASTING_BASIN));
		registration.addRecipes(JeiTypes.INFUSING, synced(level, ReticulaRecipes.INFUSING));
		registration.addRecipes(JeiTypes.CLAY_FURNACE, ClayFurnaceCategory.entries(synced(level, ReticulaRecipes.CLAY_SMELTING), synced(level, RecipeType.SMELTING)));
		registration.addRecipes(JeiTypes.ALLOYING, AlloyingCategory.entries());
		registration.addRecipes(JeiTypes.TOOL_BENCH, MoldShapingCategory.toolBenchEntries());
		registration.addRecipes(JeiTypes.CAST_PRESSING, MoldShapingCategory.pressingEntries());
		registration.addRecipes(JeiTypes.ASSEMBLY, AssemblyCategory.entries());
		registration.addRecipes(JeiTypes.FLETCHING, FletchingCategory.entries(level.registryAccess()));
	}

	/** Sorted by id, which keeps a wood's or a metal's recipes together. */
	private static <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> synced(final Level level, final RecipeType<T> type) {
		return level.recipeAccess().getSynchronizedRecipes().getAllOfType(type).stream()
				.sorted(Comparator.comparing((final RecipeHolder<T> holder) -> holder.id().identifier()))
				.toList();
	}

	@Override
	public void registerRecipeCatalysts(final IRecipeCatalystRegistration registration) {
		registration.addCraftingStation(JeiTypes.COOKING, ReticulaItems.COOKING_POT);
		registration.addCraftingStation(JeiTypes.STEEPING, ReticulaItems.COPPER_TEA_POT);
		registration.addCraftingStation(JeiTypes.CUTTING_BOARD, ReticulaItems.OAK_CUTTING_BOARD, ReticulaItems.SPRUCE_CUTTING_BOARD,
				ReticulaItems.BIRCH_CUTTING_BOARD, ReticulaItems.JUNGLE_CUTTING_BOARD, ReticulaItems.ACACIA_CUTTING_BOARD, ReticulaItems.CHERRY_CUTTING_BOARD,
				ReticulaItems.DARK_OAK_CUTTING_BOARD, ReticulaItems.PALE_OAK_CUTTING_BOARD, ReticulaItems.MANGROVE_CUTTING_BOARD, ReticulaItems.POPLAR_CUTTING_BOARD,
				ReticulaItems.BAMBOO_CUTTING_BOARD, ReticulaItems.CRIMSON_CUTTING_BOARD, ReticulaItems.WARPED_CUTTING_BOARD, ReticulaItems.HARDWOOD_CUTTING_BOARD,
				ReticulaItems.SOFTWOOD_CUTTING_BOARD, ReticulaItems.QUELL_CUTTING_BOARD, ReticulaItems.THREN_CUTTING_BOARD, ReticulaItems.VESH_CUTTING_BOARD, ReticulaItems.MAPLE_CUTTING_BOARD);
		registration.addCraftingStation(JeiTypes.SAWMILL, ReticulaItems.SAWMILL);
		registration.addCraftingStation(JeiTypes.MELTING, ReticulaItems.BRICK_FURNACE, ReticulaItems.MUD_BRICK_FURNACE, ReticulaItems.FIRECLAY_SMELTER,
				ReticulaItems.CINDER_SMELTER);
		registration.addCraftingStation(JeiTypes.ALLOYING, ReticulaItems.FIRECLAY_SMELTER, ReticulaItems.CINDER_SMELTER);
		registration.addCraftingStation(JeiTypes.CASTING_TABLE, ReticulaItems.CASTING_TABLE);
		registration.addCraftingStation(JeiTypes.CASTING_BASIN, ReticulaItems.CASTING_BASIN);
		registration.addCraftingStation(JeiTypes.TOOL_BENCH, ReticulaItems.TOOL_BENCH);
		registration.addCraftingStation(JeiTypes.CAST_PRESSING, ReticulaItems.CASTING_TABLE);
		registration.addCraftingStation(JeiTypes.ASSEMBLY, ReticulaItems.TOOL_BENCH);
		registration.addCraftingStation(JeiTypes.INFUSING, ReticulaItems.ENCHANTING_INFUSER);
		registration.addCraftingStation(JeiTypes.CLAY_FURNACE, ReticulaItems.CLAY_FURNACE);
		registration.addCraftingStation(JeiTypes.FLETCHING, Items.FLETCHING_TABLE, ReticulaItems.OAK_FLETCHING_TABLE, ReticulaItems.SPRUCE_FLETCHING_TABLE,
				ReticulaItems.JUNGLE_FLETCHING_TABLE, ReticulaItems.ACACIA_FLETCHING_TABLE, ReticulaItems.DARK_OAK_FLETCHING_TABLE, ReticulaItems.PALE_OAK_FLETCHING_TABLE,
				ReticulaItems.MANGROVE_FLETCHING_TABLE, ReticulaItems.BAMBOO_FLETCHING_TABLE, ReticulaItems.CHERRY_FLETCHING_TABLE, ReticulaItems.POPLAR_FLETCHING_TABLE,
				ReticulaItems.CRIMSON_FLETCHING_TABLE, ReticulaItems.WARPED_FLETCHING_TABLE, ReticulaItems.HARDWOOD_FLETCHING_TABLE, ReticulaItems.SOFTWOOD_FLETCHING_TABLE, ReticulaItems.QUELL_FLETCHING_TABLE, ReticulaItems.THREN_FLETCHING_TABLE, ReticulaItems.VESH_FLETCHING_TABLE);

		// Our versions of vanilla stations, on JEI's own pages.
		registration.addCraftingStation(RecipeTypes.CRAFTING, ReticulaItems.CRAFTING_BENCH, ReticulaItems.SPRUCE_CRAFTING_TABLE, ReticulaItems.BIRCH_CRAFTING_TABLE,
				ReticulaItems.JUNGLE_CRAFTING_TABLE, ReticulaItems.ACACIA_CRAFTING_TABLE, ReticulaItems.DARK_OAK_CRAFTING_TABLE, ReticulaItems.PALE_OAK_CRAFTING_TABLE,
				ReticulaItems.MANGROVE_CRAFTING_TABLE, ReticulaItems.BAMBOO_CRAFTING_TABLE, ReticulaItems.CHERRY_CRAFTING_TABLE, ReticulaItems.POPLAR_CRAFTING_TABLE,
				ReticulaItems.CRIMSON_CRAFTING_TABLE, ReticulaItems.WARPED_CRAFTING_TABLE, ReticulaItems.HARDWOOD_CRAFTING_TABLE, ReticulaItems.SOFTWOOD_CRAFTING_TABLE, ReticulaItems.QUELL_CRAFTING_TABLE, ReticulaItems.THREN_CRAFTING_TABLE, ReticulaItems.VESH_CRAFTING_TABLE);
		registration.addCraftingStation(RecipeTypes.SMITHING, ReticulaItems.OAK_SMITHING_TABLE, ReticulaItems.SPRUCE_SMITHING_TABLE, ReticulaItems.BIRCH_SMITHING_TABLE,
				ReticulaItems.JUNGLE_SMITHING_TABLE, ReticulaItems.ACACIA_SMITHING_TABLE, ReticulaItems.PALE_OAK_SMITHING_TABLE, ReticulaItems.MANGROVE_SMITHING_TABLE,
				ReticulaItems.BAMBOO_SMITHING_TABLE, ReticulaItems.CHERRY_SMITHING_TABLE, ReticulaItems.POPLAR_SMITHING_TABLE, ReticulaItems.CRIMSON_SMITHING_TABLE,
				ReticulaItems.WARPED_SMITHING_TABLE, ReticulaItems.HARDWOOD_SMITHING_TABLE, ReticulaItems.SOFTWOOD_SMITHING_TABLE, ReticulaItems.QUELL_SMITHING_TABLE, ReticulaItems.THREN_SMITHING_TABLE, ReticulaItems.VESH_SMITHING_TABLE);
		registration.addCraftingStation(RecipeTypes.CAMPFIRE_COOKING, ReticulaItems.CAMPFIRE_KINDLING, ReticulaItems.STOVE, ReticulaItems.SKILLET);
	}

	@Override
	public void registerRecipeTransferHandlers(final IRecipeTransferRegistration registration) {
		registration.addRecipeTransferHandler(CookingPotMenu.class, ReticulaMenus.COOKING_POT, JeiTypes.COOKING,
				0, CookingPotBlockEntity.INPUT_SLOTS + 1, CookingPotBlockEntity.SLOT_COUNT, PLAYER_SLOTS);
		registration.addRecipeTransferHandler(TeaPotMenu.class, ReticulaMenus.COPPER_TEA_POT, JeiTypes.STEEPING,
				0, TeaPotBlockEntity.INPUT_SLOTS + 1, TeaPotBlockEntity.SLOT_COUNT, PLAYER_SLOTS);
		registration.addRecipeTransferHandler(SawmillMenu.class, ReticulaMenus.SAWMILL, JeiTypes.SAWMILL,
				SawmillMenu.INPUT_SLOT, 1, SawmillMenu.RESULT_SLOT + 1, PLAYER_SLOTS);
		registration.addRecipeTransferHandler(new MoldTransferInfo(registration.getTransferHelper()));
		registration.addRecipeTransferHandler(FletchingTableMenu.class, ReticulaMenus.FLETCHING_TABLE, JeiTypes.FLETCHING,
				FletchingTableMenu.HEAD_SLOT, 3, FletchingTableMenu.RESULT_SLOT + 1, PLAYER_SLOTS);
		registration.addRecipeTransferHandler(new AssemblyTransferInfo(registration.getTransferHelper()));
	}

	@Override
	public void registerGuiHandlers(final IGuiHandlerRegistration registration) {
		registration.addRecipeClickArea(CookingPotScreen.class, 90, 27, 24, 16, JeiTypes.COOKING);
		registration.addRecipeClickArea(TeaPotScreen.class, 90, 27, 24, 16, JeiTypes.STEEPING);
		registration.addRecipeClickArea(FletchingTableScreen.class, 72, 35, 32, 14, JeiTypes.FLETCHING);
		registration.addGenericGuiContainerHandler(AbstractContainerScreen.class, new ToolBeltArea());
		// Keeps JEI's own buttons off the bench's tabs, which stand above its window.
		registration.addGuiContainerHandler(ToolBenchScreen.class, new IGuiContainerHandler<ToolBenchScreen>() {
			@Override
			public List<Rect2i> getGuiExtraAreas(final ToolBenchScreen screen) {
				final AbstractContainerScreenAccessor window = (AbstractContainerScreenAccessor) screen;
				return List.of(new Rect2i(window.reticula$leftPos(), window.reticula$topPos() - ToolBenchScreen.TAB_RISE,
						ToolBenchScreen.TAB_SPACING + ToolBenchScreen.TAB_WIDTH, ToolBenchScreen.TAB_RISE));
			}
		});
		// One screen class for every smelter, but the flame moves. The tank itself is taken: clicking a metal there reorders it.
		registration.addGuiContainerHandler(SmelterScreen.class, new IGuiContainerHandler<SmelterScreen>() {
			@Override
			public Collection<IGuiClickableArea> getGuiClickableAreas(final SmelterScreen screen, final double mouseX, final double mouseY) {
				return List.of(screen.getMenu().tier().usesFuelTanks()
						? IGuiClickableArea.createBasic(SmelterMenu.BUCKET_X, 22, 16, 14, JeiTypes.MELTING, JeiTypes.ALLOYING)
						: IGuiClickableArea.createBasic(SmelterMenu.FURNACE_FUEL_X, 36, 16, 14, JeiTypes.MELTING));
			}
		});
	}
}
