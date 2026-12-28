package usa.reticula.recipes;

import usa.reticula.blocks.custom.blast_furnace.ElectricBlastingRecipe;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.ClaySmeltingRecipe;
import usa.reticula.blocks.custom.cooking.CookingPotRecipe;
import usa.reticula.blocks.custom.cooking.TeaPotRecipe;
import usa.reticula.blocks.custom.cutting.CuttingBoardRecipe;
import usa.reticula.blocks.custom.enchanting.InfusingRecipe;
import usa.reticula.blocks.custom.sawmill.SawmillRecipe;
import usa.reticula.blocks.custom.smelting.CastingBasinRecipe;
import usa.reticula.blocks.custom.smelting.CastingTableRecipe;
import usa.reticula.blocks.custom.smelting.MeltingRecipe;
import usa.reticula.items.custom.forging.UpgradeShapedRecipe;

public final class ReticulaRecipes {
	public static final RecipeType<CastingTableRecipe> CASTING_TABLE = registerType("casting_table");
	public static final RecipeType<CastingBasinRecipe> CASTING_BASIN = registerType("casting_basin");
	public static final RecipeType<MeltingRecipe> MELTING = registerType("melting");
	public static final RecipeType<CuttingBoardRecipe> CUTTING_BOARD = registerType("cutting_board");
	public static final RecipeType<CookingPotRecipe> COOKING = registerType("cooking");
	public static final RecipeType<TeaPotRecipe> STEEPING = registerType("steeping");
	public static final RecipeType<SawmillRecipe> SAWMILL = registerType("sawmill");
	public static final RecipeType<InfusingRecipe> INFUSING = registerType("infusing");
	public static final RecipeType<ClaySmeltingRecipe> CLAY_SMELTING = registerType("clay_smelting");
	public static final RecipeType<ElectricBlastingRecipe> ELECTRIC_BLASTING = registerType("electric_blasting");

	static {
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reticula.id("infusing"), InfusingRecipe.SERIALIZER);
		// The enchanting infuser builds its option list on the client too (InfuserOptions), and the guide book shows the costs.
		RecipeSynchronization.synchronizeRecipeSerializer(InfusingRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reticula.id("casting_table"), CastingTableRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reticula.id("casting_basin"), CastingBasinRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reticula.id("melting"), MeltingRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reticula.id("cutting_board"), CuttingBoardRecipe.SERIALIZER);
		// The cook book draws cutting board recipes on the client.
		RecipeSynchronization.synchronizeRecipeSerializer(CuttingBoardRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reticula.id("cooking"), CookingPotRecipe.SERIALIZER);
		RecipeSynchronization.synchronizeRecipeSerializer(CookingPotRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reticula.id("steeping"), TeaPotRecipe.SERIALIZER);
		RecipeSynchronization.synchronizeRecipeSerializer(TeaPotRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reticula.id("sawmill"), SawmillRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reticula.id("crafting_shaped_upgrade"), UpgradeShapedRecipe.SERIALIZER);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reticula.id("clay_smelting"), ClaySmeltingRecipe.SERIALIZER);
		// Only for recipe viewers: the clay furnace itself looks these up on the server.
		RecipeSynchronization.synchronizeRecipeSerializer(ClaySmeltingRecipe.SERIALIZER);
		// The sawmill builds its option list on the client too (SawmillRecipe.optionsFor); vanilla only sends the stonecutter's.
		RecipeSynchronization.synchronizeRecipeSerializer(SawmillRecipe.SERIALIZER);
		// Smelter slots check what's meltable on the client too, where recipes don't normally exist.
		RecipeSynchronization.synchronizeRecipeSerializer(MeltingRecipe.SERIALIZER);
		// Guide book recipe pages read these on the client (GuideRecipes), so the book always shows the data pack's real recipes.
		RecipeSynchronization.synchronizeRecipeSerializer(CastingTableRecipe.SERIALIZER);
		RecipeSynchronization.synchronizeRecipeSerializer(CastingBasinRecipe.SERIALIZER);
		RecipeSynchronization.synchronizeRecipeSerializer(ShapedRecipe.SERIALIZER);
		RecipeSynchronization.synchronizeRecipeSerializer(ShapelessRecipe.SERIALIZER);
		RecipeSynchronization.synchronizeRecipeSerializer(SmeltingRecipe.SERIALIZER);
		// Recipe viewers (JEI) read recipes on the client, and a custom serializer isn't sent unless synced; the diamond upgrades were invisible there.
		RecipeSynchronization.synchronizeRecipeSerializer(UpgradeShapedRecipe.SERIALIZER);
	}

	private static <T extends Recipe<?>> RecipeType<T> registerType(final String name) {
		return Registry.register(BuiltInRegistries.RECIPE_TYPE, Reticula.id(name), new RecipeType<T>() {
			@Override
			public String toString() {
				return Reticula.id(name).toString();
			}
		});
	}

	public static void bootstrap() {
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Reticula.id("electric_blasting"), ElectricBlastingRecipe.SERIALIZER);
		// The furnace looks recipes up through the synchronized set, and recipe viewers need them on the client.
		RecipeSynchronization.synchronizeRecipeSerializer(ElectricBlastingRecipe.SERIALIZER);
	}

	private ReticulaRecipes() {
	}
}
