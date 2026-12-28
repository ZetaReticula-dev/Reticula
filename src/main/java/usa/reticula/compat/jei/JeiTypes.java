package usa.reticula.compat.jei;

import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.cooking.CookingPotRecipe;
import usa.reticula.blocks.custom.cooking.TeaPotRecipe;
import usa.reticula.blocks.custom.cutting.CuttingBoardRecipe;
import usa.reticula.blocks.custom.enchanting.InfusingRecipe;
import usa.reticula.blocks.custom.sawmill.SawmillRecipe;
import usa.reticula.blocks.custom.smelting.CastingBasinRecipe;
import usa.reticula.blocks.custom.smelting.CastingTableRecipe;
import usa.reticula.blocks.custom.smelting.MeltingRecipe;
import usa.reticula.recipes.ReticulaRecipes;

/**
 * JEI's handle for each of our recipe pages. The holder types are real data pack recipes; the rest are stations whose rules
 * are hardcoded in their menu or block entity, so the recipes are worked out from those rules when JEI loads.
 */
final class JeiTypes {
	static final IRecipeHolderType<CookingPotRecipe> COOKING = IRecipeType.create(ReticulaRecipes.COOKING);
	static final IRecipeHolderType<TeaPotRecipe> STEEPING = IRecipeType.create(ReticulaRecipes.STEEPING);
	static final IRecipeHolderType<CuttingBoardRecipe> CUTTING_BOARD = IRecipeType.create(ReticulaRecipes.CUTTING_BOARD);
	static final IRecipeHolderType<SawmillRecipe> SAWMILL = IRecipeType.create(ReticulaRecipes.SAWMILL);
	static final IRecipeHolderType<MeltingRecipe> MELTING = IRecipeType.create(ReticulaRecipes.MELTING);
	static final IRecipeHolderType<CastingTableRecipe> CASTING_TABLE = IRecipeType.create(ReticulaRecipes.CASTING_TABLE);
	static final IRecipeHolderType<CastingBasinRecipe> CASTING_BASIN = IRecipeType.create(ReticulaRecipes.CASTING_BASIN);
	static final IRecipeHolderType<InfusingRecipe> INFUSING = IRecipeType.create(ReticulaRecipes.INFUSING);

	static final IRecipeType<ClayFurnaceCategory.Entry> CLAY_FURNACE = IRecipeType.create(Reticula.id("clay_furnace"), ClayFurnaceCategory.Entry.class);
	static final IRecipeType<AlloyingCategory.Entry> ALLOYING = IRecipeType.create(Reticula.id("alloying"), AlloyingCategory.Entry.class);
	static final IRecipeType<CastShapingCategory.Entry> TOOL_BENCH = IRecipeType.create(Reticula.id("tool_bench"), CastShapingCategory.Entry.class);
	static final IRecipeType<CastShapingCategory.Entry> CAST_PRESSING = IRecipeType.create(Reticula.id("cast_pressing"), CastShapingCategory.Entry.class);
	static final IRecipeType<AssemblyCategory.Entry> ASSEMBLY = IRecipeType.create(Reticula.id("assembly"), AssemblyCategory.Entry.class);
	static final IRecipeType<FletchingCategory.Entry> FLETCHING = IRecipeType.create(Reticula.id("fletching"), FletchingCategory.Entry.class);

	private JeiTypes() {
	}
}
