package usa.reticula.generator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.BlockFamily;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.cooking.CookingPotRecipe;
import usa.reticula.blocks.custom.cooking.TeaPotRecipe;
import usa.reticula.blocks.custom.cutting.CuttingBoardRecipe;
import usa.reticula.blocks.custom.sawmill.SawmillRecipe;
import usa.reticula.blocks.custom.smelting.CastingBasinRecipe;
import usa.reticula.blocks.custom.smelting.CastingTableRecipe;
import usa.reticula.blocks.custom.smelting.MeltingRecipe;
import usa.reticula.blocks.custom.smelting.SmelterControlBlockEntity;
import usa.reticula.blocks.custom.enchanting.InfusingRecipe;
import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.components.ReticulaDataComponents;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.forging.ForgeMaterial;
import usa.reticula.items.custom.forging.ForgePartShape;
import usa.reticula.items.custom.forging.HandleWood;
import usa.reticula.items.custom.forging.UpgradeShapedRecipe;

public class ReticulaRecipeProvider extends FabricRecipeProvider {
    private static final Identifier CRAFTING_TABLE_RECIPE_ID = Identifier.withDefaultNamespace("crafting_table");
    private static final Identifier CHEST_RECIPE_ID = Identifier.withDefaultNamespace("chest");
    private static final Set<Identifier> WORKSTATION_RECIPE_IDS = Set.of(Identifier.withDefaultNamespace("cartography_table"), Identifier.withDefaultNamespace("fletching_table"), Identifier.withDefaultNamespace("smithing_table"), Identifier.withDefaultNamespace("loom"), Identifier.withDefaultNamespace("lectern"), Identifier.withDefaultNamespace("composter"), Identifier.withDefaultNamespace("barrel"));
    private static final Set<Identifier> DIAMOND_UPGRADE_RECIPE_IDS = Set.of(Identifier.withDefaultNamespace("diamond_pickaxe"), Identifier.withDefaultNamespace("diamond_axe"), Identifier.withDefaultNamespace("diamond_shovel"), Identifier.withDefaultNamespace("diamond_hoe"), Identifier.withDefaultNamespace("diamond_sword"), Identifier.withDefaultNamespace("diamond_spear"), Identifier.withDefaultNamespace("diamond_helmet"), Identifier.withDefaultNamespace("diamond_chestplate"), Identifier.withDefaultNamespace("diamond_leggings"), Identifier.withDefaultNamespace("diamond_boots"));
    private static final TagKey<Item> HARDWOOD_LOGS = TagKey.create(Registries.ITEM, Reticula.id("hardwood_logs"));
    private static final TagKey<Item> SOFTWOOD_LOGS = TagKey.create(Registries.ITEM, Reticula.id("softwood_logs"));
    private static final TagKey<Item> LEAFY_GREENS = TagKey.create(Registries.ITEM, Reticula.id("leafy_greens"));
    private static final TagKey<Item> BERRIES = TagKey.create(Registries.ITEM, Reticula.id("berries"));
    private static final TagKey<Item> HATCHETS = TagKey.create(Registries.ITEM, Reticula.id("hatchets"));
    private static final TagKey<Item> JELLYPALM_LOGS = TagKey.create(Registries.ITEM, Reticula.id("jellypalm_logs"));
    private static final TagKey<Item> QUELL_STEMS = TagKey.create(Registries.ITEM, Reticula.id("quell_stems"));
    private static final TagKey<Item> THREN_STALKS = TagKey.create(Registries.ITEM, Reticula.id("thren_stalks"));
    private static final TagKey<Item> VESH_STEMS = TagKey.create(Registries.ITEM, Reticula.id("vesh_stems"));
    private static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM, Reticula.id("knives"));
    private static final int SCRAP_MOLD_COST = MoltenMetal.INGOT;

    public ReticulaRecipeProvider(final FabricPackOutput output, final CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected Identifier getRecipeIdentifier(final Identifier identifier) {
        if (identifier.equals(CRAFTING_TABLE_RECIPE_ID) || identifier.equals(CHEST_RECIPE_ID) || WORKSTATION_RECIPE_IDS.contains(identifier) || DIAMOND_UPGRADE_RECIPE_IDS.contains(identifier)) {
            return identifier;
        }
        return super.getRecipeIdentifier(identifier);
    }

    @Override
    protected RecipeProvider createRecipeProvider(
            final HolderLookup.Provider registries, final BootstrapContext<Recipe<?>> recipeOutput, final BootstrapContext<Advancement> advancementOutput) {
        return new RecipeProvider(recipeOutput, advancementOutput) {
            private void buildEndWoodRecipes() {
                generateRecipes(new BlockFamily.Builder(ReticulaBlocks.QUELL_PLANKS)
                        .button(ReticulaBlocks.QUELL_BUTTON)
                        .fence(ReticulaBlocks.QUELL_FENCE)
                        .fenceGate(ReticulaBlocks.QUELL_FENCE_GATE)
                        .pressurePlate(ReticulaBlocks.QUELL_PRESSURE_PLATE)
                        .slab(ReticulaBlocks.QUELL_SLAB)
                        .stairs(ReticulaBlocks.QUELL_STAIRS)
                        .door(ReticulaBlocks.QUELL_DOOR)
                        .trapdoor(ReticulaBlocks.QUELL_TRAPDOOR)
                        .recipeGroupPrefix("wooden")
                        .recipeUnlockedBy("has_planks")
                        .getFamily(), FeatureFlags.VANILLA_SET);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_SHUTTER)
                        .pattern("##")
                        .define('#', ReticulaBlocks.QUELL_TRAPDOOR)
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_TRAPDOOR), has(ReticulaBlocks.QUELL_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.QUELL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', ReticulaBlocks.QUELL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_SLAB), has(ReticulaBlocks.QUELL_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.QUELL_SLAB)
                        .requires(ReticulaBlocks.QUELL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_VERTICAL_SLAB), has(ReticulaBlocks.QUELL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(ReticulaBlocks.QUELL_SLAB, ReticulaBlocks.QUELL_VERTICAL_SLAB));
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_WALL, Ingredient.of(ReticulaBlocks.QUELL_SLAB))
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_SLAB), has(ReticulaBlocks.QUELL_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.QUELL_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', ReticulaBlocks.QUELL_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', ReticulaBlocks.QUELL_PLANKS)
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_PLANKS), has(ReticulaBlocks.QUELL_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_CARTOGRAPHY_TABLE)
                        .define('#', ReticulaBlocks.QUELL_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_FLETCHING_TABLE)
                        .define('#', ReticulaBlocks.QUELL_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_SMITHING_TABLE)
                        .define('#', ReticulaBlocks.QUELL_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_LOOM)
                        .define('#', ReticulaBlocks.QUELL_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.QUELL_LECTERN)
                        .define('S', ReticulaBlocks.QUELL_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_COMPOSTER)
                        .define('#', ReticulaBlocks.QUELL_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_SLAB), has(ReticulaBlocks.QUELL_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', ReticulaBlocks.QUELL_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_PLANKS), has(ReticulaBlocks.QUELL_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_BARREL)
                        .define('P', ReticulaBlocks.QUELL_PLANKS)
                        .define('S', ReticulaBlocks.QUELL_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_PLANKS), has(ReticulaBlocks.QUELL_PLANKS))
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_SLAB), has(ReticulaBlocks.QUELL_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.QUELL_STEM_STAIRS, Ingredient.of(ReticulaBlocks.QUELL_STEM))
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_STEM), has(ReticulaBlocks.QUELL_STEM))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.QUELL_STEM_SLAB, ReticulaBlocks.QUELL_STEM);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_STEM_WALL, Ingredient.of(ReticulaBlocks.QUELL_STEM))
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_STEM), has(ReticulaBlocks.QUELL_STEM))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_QUELL_STEM_STAIRS, Ingredient.of(ReticulaBlocks.STRIPPED_QUELL_STEM))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_QUELL_STEM), has(ReticulaBlocks.STRIPPED_QUELL_STEM))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_QUELL_STEM_SLAB, ReticulaBlocks.STRIPPED_QUELL_STEM);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_QUELL_STEM_WALL, Ingredient.of(ReticulaBlocks.STRIPPED_QUELL_STEM))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_QUELL_STEM), has(ReticulaBlocks.STRIPPED_QUELL_STEM))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.QUELL_STUMP, 3)
                        .pattern("##")
                        .define('#', ReticulaBlocks.QUELL_STEM)
                        .group("stump")
                        .unlockedBy(getHasName(ReticulaBlocks.QUELL_STEM), has(ReticulaBlocks.QUELL_STEM))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_QUELL_STUMP, 3)
                        .pattern("##")
                        .define('#', ReticulaBlocks.STRIPPED_QUELL_STEM)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_QUELL_STEM), has(ReticulaBlocks.STRIPPED_QUELL_STEM))
                        .save(this.output);
                sawing(ReticulaBlocks.QUELL_STEM_STAIRS, 1, "quell_stem", Ingredient.of(ReticulaBlocks.QUELL_STEM));
                sawing(ReticulaBlocks.QUELL_STEM_SLAB, 2, "quell_stem", Ingredient.of(ReticulaBlocks.QUELL_STEM));
                sawing(ReticulaBlocks.QUELL_STEM_WALL, 1, "quell_stem", Ingredient.of(ReticulaBlocks.QUELL_STEM));
                sawing(ReticulaBlocks.STRIPPED_QUELL_STEM_STAIRS, 1, "stripped_quell_stem", Ingredient.of(ReticulaBlocks.STRIPPED_QUELL_STEM));
                sawing(ReticulaBlocks.STRIPPED_QUELL_STEM_SLAB, 2, "stripped_quell_stem", Ingredient.of(ReticulaBlocks.STRIPPED_QUELL_STEM));
                sawing(ReticulaBlocks.STRIPPED_QUELL_STEM_WALL, 1, "stripped_quell_stem", Ingredient.of(ReticulaBlocks.STRIPPED_QUELL_STEM));
                sawing(ReticulaBlocks.QUELL_PLANKS, 4, "quell_stems", this.tag(QUELL_STEMS));
                sawing(ReticulaBlocks.QUELL_SLAB, 8, "quell_stems", this.tag(QUELL_STEMS));
                sawing(ReticulaBlocks.QUELL_STAIRS, 4, "quell_stems", this.tag(QUELL_STEMS));
                sawing(ReticulaBlocks.QUELL_VERTICAL_SLAB, 8, "quell_stems", this.tag(QUELL_STEMS));
                sawing(ReticulaBlocks.QUELL_WALL, 4, "quell_stems", this.tag(QUELL_STEMS));
                sawing(ReticulaBlocks.QUELL_FENCE, 4, "quell_stems", this.tag(QUELL_STEMS));
                sawing(ReticulaBlocks.QUELL_FENCE_GATE, 1, "quell_stems", this.tag(QUELL_STEMS));
                sawing(ReticulaBlocks.QUELL_DOOR, 2, "quell_stems", this.tag(QUELL_STEMS));
                sawing(ReticulaBlocks.QUELL_TRAPDOOR, 2, "quell_stems", this.tag(QUELL_STEMS));
                sawing(ReticulaBlocks.QUELL_BUTTON, 4, "quell_stems", this.tag(QUELL_STEMS));
                sawing(ReticulaBlocks.QUELL_PRESSURE_PLATE, 2, "quell_stems", this.tag(QUELL_STEMS));
                sawing(ReticulaBlocks.QUELL_SLAB, 2, "quell_planks", Ingredient.of(ReticulaBlocks.QUELL_PLANKS));
                sawing(ReticulaBlocks.QUELL_STAIRS, 1, "quell_planks", Ingredient.of(ReticulaBlocks.QUELL_PLANKS));
                sawing(ReticulaBlocks.QUELL_VERTICAL_SLAB, 2, "quell_planks", Ingredient.of(ReticulaBlocks.QUELL_PLANKS));
                sawing(ReticulaBlocks.QUELL_WALL, 1, "quell_planks", Ingredient.of(ReticulaBlocks.QUELL_PLANKS));
                sawing(ReticulaBlocks.QUELL_FENCE, 1, "quell_planks", Ingredient.of(ReticulaBlocks.QUELL_PLANKS));
                sawing(ReticulaBlocks.QUELL_BUTTON, 1, "quell_planks", Ingredient.of(ReticulaBlocks.QUELL_PLANKS));

                generateRecipes(new BlockFamily.Builder(ReticulaBlocks.THREN_PLANKS)
                        .button(ReticulaBlocks.THREN_BUTTON)
                        .fence(ReticulaBlocks.THREN_FENCE)
                        .fenceGate(ReticulaBlocks.THREN_FENCE_GATE)
                        .pressurePlate(ReticulaBlocks.THREN_PRESSURE_PLATE)
                        .slab(ReticulaBlocks.THREN_SLAB)
                        .stairs(ReticulaBlocks.THREN_STAIRS)
                        .door(ReticulaBlocks.THREN_DOOR)
                        .trapdoor(ReticulaBlocks.THREN_TRAPDOOR)
                        .recipeGroupPrefix("wooden")
                        .recipeUnlockedBy("has_planks")
                        .getFamily(), FeatureFlags.VANILLA_SET);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_SHUTTER)
                        .pattern("##")
                        .define('#', ReticulaBlocks.THREN_TRAPDOOR)
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_TRAPDOOR), has(ReticulaBlocks.THREN_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.THREN_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', ReticulaBlocks.THREN_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_SLAB), has(ReticulaBlocks.THREN_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.THREN_SLAB)
                        .requires(ReticulaBlocks.THREN_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_VERTICAL_SLAB), has(ReticulaBlocks.THREN_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(ReticulaBlocks.THREN_SLAB, ReticulaBlocks.THREN_VERTICAL_SLAB));
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_WALL, Ingredient.of(ReticulaBlocks.THREN_SLAB))
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_SLAB), has(ReticulaBlocks.THREN_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.THREN_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', ReticulaBlocks.THREN_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', ReticulaBlocks.THREN_PLANKS)
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_PLANKS), has(ReticulaBlocks.THREN_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_CARTOGRAPHY_TABLE)
                        .define('#', ReticulaBlocks.THREN_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_FLETCHING_TABLE)
                        .define('#', ReticulaBlocks.THREN_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_SMITHING_TABLE)
                        .define('#', ReticulaBlocks.THREN_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_LOOM)
                        .define('#', ReticulaBlocks.THREN_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.THREN_LECTERN)
                        .define('S', ReticulaBlocks.THREN_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_COMPOSTER)
                        .define('#', ReticulaBlocks.THREN_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_SLAB), has(ReticulaBlocks.THREN_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', ReticulaBlocks.THREN_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_PLANKS), has(ReticulaBlocks.THREN_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_BARREL)
                        .define('P', ReticulaBlocks.THREN_PLANKS)
                        .define('S', ReticulaBlocks.THREN_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_PLANKS), has(ReticulaBlocks.THREN_PLANKS))
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_SLAB), has(ReticulaBlocks.THREN_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.THREN_STALK_STAIRS, Ingredient.of(ReticulaBlocks.THREN_STALK))
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_STALK), has(ReticulaBlocks.THREN_STALK))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.THREN_STALK_SLAB, ReticulaBlocks.THREN_STALK);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_STALK_WALL, Ingredient.of(ReticulaBlocks.THREN_STALK))
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_STALK), has(ReticulaBlocks.THREN_STALK))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_THREN_STALK_STAIRS, Ingredient.of(ReticulaBlocks.STRIPPED_THREN_STALK))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_THREN_STALK), has(ReticulaBlocks.STRIPPED_THREN_STALK))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_THREN_STALK_SLAB, ReticulaBlocks.STRIPPED_THREN_STALK);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_THREN_STALK_WALL, Ingredient.of(ReticulaBlocks.STRIPPED_THREN_STALK))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_THREN_STALK), has(ReticulaBlocks.STRIPPED_THREN_STALK))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.THREN_STUMP, 3)
                        .pattern("##")
                        .define('#', ReticulaBlocks.THREN_STALK)
                        .group("stump")
                        .unlockedBy(getHasName(ReticulaBlocks.THREN_STALK), has(ReticulaBlocks.THREN_STALK))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_THREN_STUMP, 3)
                        .pattern("##")
                        .define('#', ReticulaBlocks.STRIPPED_THREN_STALK)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_THREN_STALK), has(ReticulaBlocks.STRIPPED_THREN_STALK))
                        .save(this.output);
                sawing(ReticulaBlocks.THREN_STALK_STAIRS, 1, "thren_stalk", Ingredient.of(ReticulaBlocks.THREN_STALK));
                sawing(ReticulaBlocks.THREN_STALK_SLAB, 2, "thren_stalk", Ingredient.of(ReticulaBlocks.THREN_STALK));
                sawing(ReticulaBlocks.THREN_STALK_WALL, 1, "thren_stalk", Ingredient.of(ReticulaBlocks.THREN_STALK));
                sawing(ReticulaBlocks.STRIPPED_THREN_STALK_STAIRS, 1, "stripped_thren_stalk", Ingredient.of(ReticulaBlocks.STRIPPED_THREN_STALK));
                sawing(ReticulaBlocks.STRIPPED_THREN_STALK_SLAB, 2, "stripped_thren_stalk", Ingredient.of(ReticulaBlocks.STRIPPED_THREN_STALK));
                sawing(ReticulaBlocks.STRIPPED_THREN_STALK_WALL, 1, "stripped_thren_stalk", Ingredient.of(ReticulaBlocks.STRIPPED_THREN_STALK));
                sawing(ReticulaBlocks.THREN_PLANKS, 4, "thren_stalks", this.tag(THREN_STALKS));
                sawing(ReticulaBlocks.THREN_SLAB, 8, "thren_stalks", this.tag(THREN_STALKS));
                sawing(ReticulaBlocks.THREN_STAIRS, 4, "thren_stalks", this.tag(THREN_STALKS));
                sawing(ReticulaBlocks.THREN_VERTICAL_SLAB, 8, "thren_stalks", this.tag(THREN_STALKS));
                sawing(ReticulaBlocks.THREN_WALL, 4, "thren_stalks", this.tag(THREN_STALKS));
                sawing(ReticulaBlocks.THREN_FENCE, 4, "thren_stalks", this.tag(THREN_STALKS));
                sawing(ReticulaBlocks.THREN_FENCE_GATE, 1, "thren_stalks", this.tag(THREN_STALKS));
                sawing(ReticulaBlocks.THREN_DOOR, 2, "thren_stalks", this.tag(THREN_STALKS));
                sawing(ReticulaBlocks.THREN_TRAPDOOR, 2, "thren_stalks", this.tag(THREN_STALKS));
                sawing(ReticulaBlocks.THREN_BUTTON, 4, "thren_stalks", this.tag(THREN_STALKS));
                sawing(ReticulaBlocks.THREN_PRESSURE_PLATE, 2, "thren_stalks", this.tag(THREN_STALKS));
                sawing(ReticulaBlocks.THREN_SLAB, 2, "thren_planks", Ingredient.of(ReticulaBlocks.THREN_PLANKS));
                sawing(ReticulaBlocks.THREN_STAIRS, 1, "thren_planks", Ingredient.of(ReticulaBlocks.THREN_PLANKS));
                sawing(ReticulaBlocks.THREN_VERTICAL_SLAB, 2, "thren_planks", Ingredient.of(ReticulaBlocks.THREN_PLANKS));
                sawing(ReticulaBlocks.THREN_WALL, 1, "thren_planks", Ingredient.of(ReticulaBlocks.THREN_PLANKS));
                sawing(ReticulaBlocks.THREN_FENCE, 1, "thren_planks", Ingredient.of(ReticulaBlocks.THREN_PLANKS));
                sawing(ReticulaBlocks.THREN_BUTTON, 1, "thren_planks", Ingredient.of(ReticulaBlocks.THREN_PLANKS));

                generateRecipes(new BlockFamily.Builder(ReticulaBlocks.VESH_PLANKS)
                        .button(ReticulaBlocks.VESH_BUTTON)
                        .fence(ReticulaBlocks.VESH_FENCE)
                        .fenceGate(ReticulaBlocks.VESH_FENCE_GATE)
                        .pressurePlate(ReticulaBlocks.VESH_PRESSURE_PLATE)
                        .slab(ReticulaBlocks.VESH_SLAB)
                        .stairs(ReticulaBlocks.VESH_STAIRS)
                        .door(ReticulaBlocks.VESH_DOOR)
                        .trapdoor(ReticulaBlocks.VESH_TRAPDOOR)
                        .recipeGroupPrefix("wooden")
                        .recipeUnlockedBy("has_planks")
                        .getFamily(), FeatureFlags.VANILLA_SET);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_SHUTTER)
                        .pattern("##")
                        .define('#', ReticulaBlocks.VESH_TRAPDOOR)
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_TRAPDOOR), has(ReticulaBlocks.VESH_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.VESH_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', ReticulaBlocks.VESH_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_SLAB), has(ReticulaBlocks.VESH_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.VESH_SLAB)
                        .requires(ReticulaBlocks.VESH_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_VERTICAL_SLAB), has(ReticulaBlocks.VESH_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(ReticulaBlocks.VESH_SLAB, ReticulaBlocks.VESH_VERTICAL_SLAB));
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_WALL, Ingredient.of(ReticulaBlocks.VESH_SLAB))
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_SLAB), has(ReticulaBlocks.VESH_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.VESH_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', ReticulaBlocks.VESH_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', ReticulaBlocks.VESH_PLANKS)
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_PLANKS), has(ReticulaBlocks.VESH_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_CARTOGRAPHY_TABLE)
                        .define('#', ReticulaBlocks.VESH_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_FLETCHING_TABLE)
                        .define('#', ReticulaBlocks.VESH_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_SMITHING_TABLE)
                        .define('#', ReticulaBlocks.VESH_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_LOOM)
                        .define('#', ReticulaBlocks.VESH_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.VESH_LECTERN)
                        .define('S', ReticulaBlocks.VESH_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_COMPOSTER)
                        .define('#', ReticulaBlocks.VESH_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_SLAB), has(ReticulaBlocks.VESH_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', ReticulaBlocks.VESH_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_PLANKS), has(ReticulaBlocks.VESH_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_BARREL)
                        .define('P', ReticulaBlocks.VESH_PLANKS)
                        .define('S', ReticulaBlocks.VESH_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_PLANKS), has(ReticulaBlocks.VESH_PLANKS))
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_SLAB), has(ReticulaBlocks.VESH_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.VESH_STEM_STAIRS, Ingredient.of(ReticulaBlocks.VESH_STEM))
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_STEM), has(ReticulaBlocks.VESH_STEM))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.VESH_STEM_SLAB, ReticulaBlocks.VESH_STEM);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_STEM_WALL, Ingredient.of(ReticulaBlocks.VESH_STEM))
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_STEM), has(ReticulaBlocks.VESH_STEM))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_VESH_STEM_STAIRS, Ingredient.of(ReticulaBlocks.STRIPPED_VESH_STEM))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_VESH_STEM), has(ReticulaBlocks.STRIPPED_VESH_STEM))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_VESH_STEM_SLAB, ReticulaBlocks.STRIPPED_VESH_STEM);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_VESH_STEM_WALL, Ingredient.of(ReticulaBlocks.STRIPPED_VESH_STEM))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_VESH_STEM), has(ReticulaBlocks.STRIPPED_VESH_STEM))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.VESH_STUMP, 3)
                        .pattern("##")
                        .define('#', ReticulaBlocks.VESH_STEM)
                        .group("stump")
                        .unlockedBy(getHasName(ReticulaBlocks.VESH_STEM), has(ReticulaBlocks.VESH_STEM))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_VESH_STUMP, 3)
                        .pattern("##")
                        .define('#', ReticulaBlocks.STRIPPED_VESH_STEM)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_VESH_STEM), has(ReticulaBlocks.STRIPPED_VESH_STEM))
                        .save(this.output);
                sawing(ReticulaBlocks.VESH_STEM_STAIRS, 1, "vesh_stem", Ingredient.of(ReticulaBlocks.VESH_STEM));
                sawing(ReticulaBlocks.VESH_STEM_SLAB, 2, "vesh_stem", Ingredient.of(ReticulaBlocks.VESH_STEM));
                sawing(ReticulaBlocks.VESH_STEM_WALL, 1, "vesh_stem", Ingredient.of(ReticulaBlocks.VESH_STEM));
                sawing(ReticulaBlocks.STRIPPED_VESH_STEM_STAIRS, 1, "stripped_vesh_stem", Ingredient.of(ReticulaBlocks.STRIPPED_VESH_STEM));
                sawing(ReticulaBlocks.STRIPPED_VESH_STEM_SLAB, 2, "stripped_vesh_stem", Ingredient.of(ReticulaBlocks.STRIPPED_VESH_STEM));
                sawing(ReticulaBlocks.STRIPPED_VESH_STEM_WALL, 1, "stripped_vesh_stem", Ingredient.of(ReticulaBlocks.STRIPPED_VESH_STEM));
                sawing(ReticulaBlocks.VESH_PLANKS, 4, "vesh_stems", this.tag(VESH_STEMS));
                sawing(ReticulaBlocks.VESH_SLAB, 8, "vesh_stems", this.tag(VESH_STEMS));
                sawing(ReticulaBlocks.VESH_STAIRS, 4, "vesh_stems", this.tag(VESH_STEMS));
                sawing(ReticulaBlocks.VESH_VERTICAL_SLAB, 8, "vesh_stems", this.tag(VESH_STEMS));
                sawing(ReticulaBlocks.VESH_WALL, 4, "vesh_stems", this.tag(VESH_STEMS));
                sawing(ReticulaBlocks.VESH_FENCE, 4, "vesh_stems", this.tag(VESH_STEMS));
                sawing(ReticulaBlocks.VESH_FENCE_GATE, 1, "vesh_stems", this.tag(VESH_STEMS));
                sawing(ReticulaBlocks.VESH_DOOR, 2, "vesh_stems", this.tag(VESH_STEMS));
                sawing(ReticulaBlocks.VESH_TRAPDOOR, 2, "vesh_stems", this.tag(VESH_STEMS));
                sawing(ReticulaBlocks.VESH_BUTTON, 4, "vesh_stems", this.tag(VESH_STEMS));
                sawing(ReticulaBlocks.VESH_PRESSURE_PLATE, 2, "vesh_stems", this.tag(VESH_STEMS));
                sawing(ReticulaBlocks.VESH_SLAB, 2, "vesh_planks", Ingredient.of(ReticulaBlocks.VESH_PLANKS));
                sawing(ReticulaBlocks.VESH_STAIRS, 1, "vesh_planks", Ingredient.of(ReticulaBlocks.VESH_PLANKS));
                sawing(ReticulaBlocks.VESH_VERTICAL_SLAB, 2, "vesh_planks", Ingredient.of(ReticulaBlocks.VESH_PLANKS));
                sawing(ReticulaBlocks.VESH_WALL, 1, "vesh_planks", Ingredient.of(ReticulaBlocks.VESH_PLANKS));
                sawing(ReticulaBlocks.VESH_FENCE, 1, "vesh_planks", Ingredient.of(ReticulaBlocks.VESH_PLANKS));
                sawing(ReticulaBlocks.VESH_BUTTON, 1, "vesh_planks", Ingredient.of(ReticulaBlocks.VESH_PLANKS));
            }

            @Override
            public void buildRecipes() {
                buildEndWoodRecipes();
                oneToOneConversionRecipe(Items.DYE.yellow(), ReticulaItems.BUTTERCUP, "yellow_dye");
                oneToOneConversionRecipe(Items.DYE.pink(), ReticulaItems.PINK_DAISY, "pink_dye");
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.DANDELION_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.DANDELION)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.DANDELION), has(Items.DANDELION))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.BUTTERCUP_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', ReticulaItems.BUTTERCUP)
                        .group("flower_crown")
                        .unlockedBy(getHasName(ReticulaItems.BUTTERCUP), has(ReticulaItems.BUTTERCUP))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.POPPY_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.POPPY)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.POPPY), has(Items.POPPY))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.BLUE_ORCHID_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.BLUE_ORCHID)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.BLUE_ORCHID), has(Items.BLUE_ORCHID))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.ALLIUM_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.ALLIUM)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.ALLIUM), has(Items.ALLIUM))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.AZURE_BLUET_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.AZURE_BLUET)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.AZURE_BLUET), has(Items.AZURE_BLUET))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.RED_TULIP_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.RED_TULIP)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.RED_TULIP), has(Items.RED_TULIP))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.ORANGE_TULIP_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.ORANGE_TULIP)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.ORANGE_TULIP), has(Items.ORANGE_TULIP))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.WHITE_TULIP_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.WHITE_TULIP)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.WHITE_TULIP), has(Items.WHITE_TULIP))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.PINK_TULIP_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.PINK_TULIP)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.PINK_TULIP), has(Items.PINK_TULIP))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.OXEYE_DAISY_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.OXEYE_DAISY)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.OXEYE_DAISY), has(Items.OXEYE_DAISY))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.PINK_DAISY_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', ReticulaItems.PINK_DAISY)
                        .group("flower_crown")
                        .unlockedBy(getHasName(ReticulaItems.PINK_DAISY), has(ReticulaItems.PINK_DAISY))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.CORNFLOWER_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.CORNFLOWER)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.CORNFLOWER), has(Items.CORNFLOWER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.LILY_OF_THE_VALLEY_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.LILY_OF_THE_VALLEY)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.LILY_OF_THE_VALLEY), has(Items.LILY_OF_THE_VALLEY))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.WITHER_ROSE_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.WITHER_ROSE)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.WITHER_ROSE), has(Items.WITHER_ROSE))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.TORCHFLOWER_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.TORCHFLOWER)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.TORCHFLOWER), has(Items.TORCHFLOWER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.CLOSED_EYEBLOSSOM_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.CLOSED_EYEBLOSSOM)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.CLOSED_EYEBLOSSOM), has(Items.CLOSED_EYEBLOSSOM))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.OPEN_EYEBLOSSOM_CROWN)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Items.OPEN_EYEBLOSSOM)
                        .group("flower_crown")
                        .unlockedBy(getHasName(Items.OPEN_EYEBLOSSOM), has(Items.OPEN_EYEBLOSSOM))
                        .save(this.output);

                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.HARDWOOD_PLANKS, 4)
                        .requires(HARDWOOD_LOGS)
                        .group("planks")
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SOFTWOOD_PLANKS, 4)
                        .requires(SOFTWOOD_LOGS)
                        .group("planks")
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.JELLYPALM_PLANKS, 4)
                        .requires(JELLYPALM_LOGS)
                        .group("planks")
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .save(this.output);
                woodFromLogs(ReticulaBlocks.JELLYPALM_WOOD, ReticulaBlocks.JELLYPALM_LOG);
                woodFromLogs(ReticulaBlocks.STRIPPED_JELLYPALM_WOOD, ReticulaBlocks.STRIPPED_JELLYPALM_LOG);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.QUELL_PLANKS, 4)
                        .requires(QUELL_STEMS)
                        .group("planks")
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .save(this.output);
                woodFromLogs(ReticulaBlocks.QUELL_WOOD, ReticulaBlocks.QUELL_STEM);
                woodFromLogs(ReticulaBlocks.STRIPPED_QUELL_WOOD, ReticulaBlocks.STRIPPED_QUELL_STEM);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.THREN_PLANKS, 4)
                        .requires(THREN_STALKS)
                        .group("planks")
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .save(this.output);
                woodFromLogs(ReticulaBlocks.THREN_WOOD, ReticulaBlocks.THREN_STALK);
                woodFromLogs(ReticulaBlocks.STRIPPED_THREN_WOOD, ReticulaBlocks.STRIPPED_THREN_STALK);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.VESH_PLANKS, 4)
                        .requires(VESH_STEMS)
                        .group("planks")
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .save(this.output);
                woodFromLogs(ReticulaBlocks.VESH_WOOD, ReticulaBlocks.VESH_STEM);
                woodFromLogs(ReticulaBlocks.STRIPPED_VESH_WOOD, ReticulaBlocks.STRIPPED_VESH_STEM);
                generateRecipes(new BlockFamily.Builder(ReticulaBlocks.HARDWOOD_PLANKS)
                        .button(ReticulaBlocks.HARDWOOD_BUTTON)
                        .fence(ReticulaBlocks.HARDWOOD_FENCE)
                        .fenceGate(ReticulaBlocks.HARDWOOD_FENCE_GATE)
                        .pressurePlate(ReticulaBlocks.HARDWOOD_PRESSURE_PLATE)
                        .slab(ReticulaBlocks.HARDWOOD_SLAB)
                        .stairs(ReticulaBlocks.HARDWOOD_STAIRS)
                        .door(ReticulaBlocks.HARDWOOD_DOOR)
                        .trapdoor(ReticulaBlocks.HARDWOOD_TRAPDOOR)
                        .recipeGroupPrefix("wooden")
                        .recipeUnlockedBy("has_planks")
                        .getFamily(), FeatureFlags.VANILLA_SET);
                generateRecipes(new BlockFamily.Builder(ReticulaBlocks.SOFTWOOD_PLANKS)
                        .button(ReticulaBlocks.SOFTWOOD_BUTTON)
                        .fence(ReticulaBlocks.SOFTWOOD_FENCE)
                        .fenceGate(ReticulaBlocks.SOFTWOOD_FENCE_GATE)
                        .pressurePlate(ReticulaBlocks.SOFTWOOD_PRESSURE_PLATE)
                        .slab(ReticulaBlocks.SOFTWOOD_SLAB)
                        .stairs(ReticulaBlocks.SOFTWOOD_STAIRS)
                        .door(ReticulaBlocks.SOFTWOOD_DOOR)
                        .trapdoor(ReticulaBlocks.SOFTWOOD_TRAPDOOR)
                        .recipeGroupPrefix("wooden")
                        .recipeUnlockedBy("has_planks")
                        .getFamily(), FeatureFlags.VANILLA_SET);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_SHUTTER)
                        .pattern("##")
                        .define('#', ReticulaBlocks.HARDWOOD_TRAPDOOR)
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_TRAPDOOR), has(ReticulaBlocks.HARDWOOD_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_SHUTTER)
                        .pattern("##")
                        .define('#', ReticulaBlocks.SOFTWOOD_TRAPDOOR)
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_TRAPDOOR), has(ReticulaBlocks.SOFTWOOD_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.HARDWOOD_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', ReticulaBlocks.HARDWOOD_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_SLAB), has(ReticulaBlocks.HARDWOOD_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.HARDWOOD_SLAB)
                        .requires(ReticulaBlocks.HARDWOOD_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_VERTICAL_SLAB), has(ReticulaBlocks.HARDWOOD_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(ReticulaBlocks.HARDWOOD_SLAB, ReticulaBlocks.HARDWOOD_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SOFTWOOD_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', ReticulaBlocks.SOFTWOOD_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_SLAB), has(ReticulaBlocks.SOFTWOOD_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SOFTWOOD_SLAB)
                        .requires(ReticulaBlocks.SOFTWOOD_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_VERTICAL_SLAB), has(ReticulaBlocks.SOFTWOOD_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(ReticulaBlocks.SOFTWOOD_SLAB, ReticulaBlocks.SOFTWOOD_VERTICAL_SLAB));
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_WALL, Ingredient.of(ReticulaBlocks.HARDWOOD_SLAB))
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_SLAB), has(ReticulaBlocks.HARDWOOD_SLAB))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_WALL, Ingredient.of(ReticulaBlocks.SOFTWOOD_SLAB))
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_SLAB), has(ReticulaBlocks.SOFTWOOD_SLAB))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CRANK_RECORD_PLAYER)
                        .pattern("WIS")
                        .pattern("###")
                        .define('W', ItemTags.WOOL)
                        .define('I', Items.IRON_INGOT)
                        .define('S', Items.STICK)
                        .define('#', ItemTags.PLANKS)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.COPPER_CAN, 3)
                        .define('#', Items.COPPER_INGOT)
                        .pattern("# #")
                        .pattern(" # ")
                        .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                        .save(this.output);
                shapeless(RecipeCategory.TOOLS, ReticulaItems.WOODEN_BUCKET)
                        .requires(ReticulaItems.BARK, 3)
                        .unlockedBy(getHasName(ReticulaItems.BARK), has(ReticulaItems.BARK))
                        .save(this.output);

                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.PLACER)
                        .pattern("###")
                        .pattern("#P#")
                        .pattern("#R#")
                        .define('#', Blocks.COBBLESTONE)
                        .define('P', Blocks.PISTON)
                        .define('R', Items.REDSTONE)
                        .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                        .save(this.output);

                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.COPPER_WIRE, 3)
                        .pattern("CRC")
                        .define('C', Items.COPPER_INGOT)
                        .define('R', Items.REDSTONE)
                        .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                        .save(this.output);
                shapeless(RecipeCategory.REDSTONE, ReticulaBlocks.WAXED_COPPER_WIRE)
                        .requires(ReticulaBlocks.COPPER_WIRE)
                        .requires(Items.HONEYCOMB)
                        .group(getItemName(ReticulaBlocks.WAXED_COPPER_WIRE))
                        .unlockedBy(getHasName(ReticulaBlocks.COPPER_WIRE), has(ReticulaBlocks.COPPER_WIRE))
                        .save(this.output, getConversionRecipeName(ReticulaBlocks.WAXED_COPPER_WIRE, Items.HONEYCOMB));
                shapeless(RecipeCategory.REDSTONE, ReticulaBlocks.WAXED_EXPOSED_COPPER_WIRE)
                        .requires(ReticulaBlocks.EXPOSED_COPPER_WIRE)
                        .requires(Items.HONEYCOMB)
                        .group(getItemName(ReticulaBlocks.WAXED_EXPOSED_COPPER_WIRE))
                        .unlockedBy(getHasName(ReticulaBlocks.EXPOSED_COPPER_WIRE), has(ReticulaBlocks.EXPOSED_COPPER_WIRE))
                        .save(this.output, getConversionRecipeName(ReticulaBlocks.WAXED_EXPOSED_COPPER_WIRE, Items.HONEYCOMB));
                shapeless(RecipeCategory.REDSTONE, ReticulaBlocks.WAXED_WEATHERED_COPPER_WIRE)
                        .requires(ReticulaBlocks.WEATHERED_COPPER_WIRE)
                        .requires(Items.HONEYCOMB)
                        .group(getItemName(ReticulaBlocks.WAXED_WEATHERED_COPPER_WIRE))
                        .unlockedBy(getHasName(ReticulaBlocks.WEATHERED_COPPER_WIRE), has(ReticulaBlocks.WEATHERED_COPPER_WIRE))
                        .save(this.output, getConversionRecipeName(ReticulaBlocks.WAXED_WEATHERED_COPPER_WIRE, Items.HONEYCOMB));
                shapeless(RecipeCategory.REDSTONE, ReticulaBlocks.WAXED_OXIDIZED_COPPER_WIRE)
                        .requires(ReticulaBlocks.OXIDIZED_COPPER_WIRE)
                        .requires(Items.HONEYCOMB)
                        .group(getItemName(ReticulaBlocks.WAXED_OXIDIZED_COPPER_WIRE))
                        .unlockedBy(getHasName(ReticulaBlocks.OXIDIZED_COPPER_WIRE), has(ReticulaBlocks.OXIDIZED_COPPER_WIRE))
                        .save(this.output, getConversionRecipeName(ReticulaBlocks.WAXED_OXIDIZED_COPPER_WIRE, Items.HONEYCOMB));

                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.JACK_O_MELON)
                        .define('A', ReticulaBlocks.CARVED_MELON)
                        .define('B', Blocks.TORCH)
                        .pattern("A")
                        .pattern("B")
                        .unlockedBy(getHasName(ReticulaBlocks.CARVED_MELON), has(ReticulaBlocks.CARVED_MELON))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CHAIR)
                        .pattern("#  ")
                        .pattern("###")
                        .pattern("S S")
                        .define('#', ItemTags.PLANKS)
                        .define('S', Items.STICK)
                        .unlockedBy("has_planks", has(ItemTags.PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.TALL_CHAIR)
                        .pattern("#")
                        .pattern("C")
                        .define('#', ItemTags.PLANKS)
                        .define('C', ReticulaBlocks.CHAIR)
                        .unlockedBy(getHasName(ReticulaBlocks.CHAIR), has(ReticulaBlocks.CHAIR))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.OAK_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.OAK_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.OAK_TRAPDOOR), has(Blocks.OAK_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SPRUCE_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.SPRUCE_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.SPRUCE_TRAPDOOR), has(Blocks.SPRUCE_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BIRCH_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.BIRCH_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.BIRCH_TRAPDOOR), has(Blocks.BIRCH_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.JUNGLE_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.JUNGLE_TRAPDOOR), has(Blocks.JUNGLE_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.ACACIA_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.ACACIA_TRAPDOOR), has(Blocks.ACACIA_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.CHERRY_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.CHERRY_TRAPDOOR), has(Blocks.CHERRY_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.DARK_OAK_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.DARK_OAK_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.DARK_OAK_TRAPDOOR), has(Blocks.DARK_OAK_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.PALE_OAK_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.PALE_OAK_TRAPDOOR), has(Blocks.PALE_OAK_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.MANGROVE_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.MANGROVE_TRAPDOOR), has(Blocks.MANGROVE_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.POPLAR_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.POPLAR_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.POPLAR_TRAPDOOR), has(Blocks.POPLAR_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BAMBOO_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.BAMBOO_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.BAMBOO_TRAPDOOR), has(Blocks.BAMBOO_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.CRIMSON_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.CRIMSON_TRAPDOOR), has(Blocks.CRIMSON_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_SHUTTER)
                        .pattern("##")
                        .define('#', Blocks.WARPED_TRAPDOOR)
                        .unlockedBy(getHasName(Blocks.WARPED_TRAPDOOR), has(Blocks.WARPED_TRAPDOOR))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MAPLE_SHUTTER)
                        .pattern("##")
                        .define('#', ReticulaBlocks.MAPLE_TRAPDOOR)
                        .unlockedBy(getHasName(ReticulaBlocks.MAPLE_TRAPDOOR), has(ReticulaBlocks.MAPLE_TRAPDOOR))
                        .save(this.output);

                shaped(RecipeCategory.MISC, Blocks.CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.OAK_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.SPRUCE_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.SPRUCE_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.BIRCH_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.BIRCH_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.JUNGLE_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.JUNGLE_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.ACACIA_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.ACACIA_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.DARK_OAK_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.DARK_OAK_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.PALE_OAK_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.PALE_OAK_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.MANGROVE_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.MANGROVE_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.BAMBOO_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.BAMBOO_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.CHERRY_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.CHERRY_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.POPLAR_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.POPLAR_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.CRIMSON_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.CRIMSON_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.WARPED_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', Blocks.WARPED_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.HARDWOOD_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', ReticulaBlocks.HARDWOOD_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaBlocks.SOFTWOOD_CRAFTING_TABLE)
                        .pattern("##")
                        .pattern("##")
                        .define('#', ReticulaBlocks.SOFTWOOD_PLANKS)
                        .unlockedBy("has_hatchet", has(HATCHETS))
                        .showNotification(false)
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.OAK_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.OAK_PLANKS)
                        .unlockedBy(getHasName(Blocks.OAK_PLANKS), has(Blocks.OAK_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SPRUCE_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.SPRUCE_PLANKS)
                        .unlockedBy(getHasName(Blocks.SPRUCE_PLANKS), has(Blocks.SPRUCE_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BIRCH_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.BIRCH_PLANKS)
                        .unlockedBy(getHasName(Blocks.BIRCH_PLANKS), has(Blocks.BIRCH_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.JUNGLE_PLANKS)
                        .unlockedBy(getHasName(Blocks.JUNGLE_PLANKS), has(Blocks.JUNGLE_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.ACACIA_PLANKS)
                        .unlockedBy(getHasName(Blocks.ACACIA_PLANKS), has(Blocks.ACACIA_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.DARK_OAK_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.DARK_OAK_PLANKS)
                        .unlockedBy(getHasName(Blocks.DARK_OAK_PLANKS), has(Blocks.DARK_OAK_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.PALE_OAK_PLANKS)
                        .unlockedBy(getHasName(Blocks.PALE_OAK_PLANKS), has(Blocks.PALE_OAK_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.MANGROVE_PLANKS)
                        .unlockedBy(getHasName(Blocks.MANGROVE_PLANKS), has(Blocks.MANGROVE_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BAMBOO_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.BAMBOO_PLANKS)
                        .unlockedBy(getHasName(Blocks.BAMBOO_PLANKS), has(Blocks.BAMBOO_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.CHERRY_PLANKS)
                        .unlockedBy(getHasName(Blocks.CHERRY_PLANKS), has(Blocks.CHERRY_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.CRIMSON_PLANKS)
                        .unlockedBy(getHasName(Blocks.CRIMSON_PLANKS), has(Blocks.CRIMSON_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', Blocks.WARPED_PLANKS)
                        .unlockedBy(getHasName(Blocks.WARPED_PLANKS), has(Blocks.WARPED_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', ReticulaBlocks.HARDWOOD_PLANKS)
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_PLANKS), has(ReticulaBlocks.HARDWOOD_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_CHEST)
                        .pattern("###")
                        .pattern("# #")
                        .pattern("###")
                        .define('#', ReticulaBlocks.SOFTWOOD_PLANKS)
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_PLANKS), has(ReticulaBlocks.SOFTWOOD_PLANKS))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, Blocks.CARTOGRAPHY_TABLE)
                        .define('#', Blocks.DARK_OAK_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.OAK_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.OAK_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SPRUCE_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.SPRUCE_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BIRCH_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.BIRCH_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.JUNGLE_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.ACACIA_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.PALE_OAK_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.MANGROVE_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BAMBOO_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.BAMBOO_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.CHERRY_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.POPLAR_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.POPLAR_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.CRIMSON_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_CARTOGRAPHY_TABLE)
                        .define('#', Blocks.WARPED_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_CARTOGRAPHY_TABLE)
                        .define('#', ReticulaBlocks.HARDWOOD_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_CARTOGRAPHY_TABLE)
                        .define('#', ReticulaBlocks.SOFTWOOD_PLANKS)
                        .define('@', Items.PAPER)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_paper", has(Items.PAPER))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, Blocks.FLETCHING_TABLE)
                        .define('#', Blocks.BIRCH_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.OAK_FLETCHING_TABLE)
                        .define('#', Blocks.OAK_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SPRUCE_FLETCHING_TABLE)
                        .define('#', Blocks.SPRUCE_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_FLETCHING_TABLE)
                        .define('#', Blocks.JUNGLE_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_FLETCHING_TABLE)
                        .define('#', Blocks.ACACIA_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.DARK_OAK_FLETCHING_TABLE)
                        .define('#', Blocks.DARK_OAK_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_FLETCHING_TABLE)
                        .define('#', Blocks.PALE_OAK_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_FLETCHING_TABLE)
                        .define('#', Blocks.MANGROVE_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BAMBOO_FLETCHING_TABLE)
                        .define('#', Blocks.BAMBOO_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_FLETCHING_TABLE)
                        .define('#', Blocks.CHERRY_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.POPLAR_FLETCHING_TABLE)
                        .define('#', Blocks.POPLAR_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_FLETCHING_TABLE)
                        .define('#', Blocks.CRIMSON_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_FLETCHING_TABLE)
                        .define('#', Blocks.WARPED_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_FLETCHING_TABLE)
                        .define('#', ReticulaBlocks.HARDWOOD_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_FLETCHING_TABLE)
                        .define('#', ReticulaBlocks.SOFTWOOD_PLANKS)
                        .define('@', Items.FLINT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_flint", has(Items.FLINT))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, Blocks.SMITHING_TABLE)
                        .define('#', Blocks.DARK_OAK_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.OAK_SMITHING_TABLE)
                        .define('#', Blocks.OAK_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SPRUCE_SMITHING_TABLE)
                        .define('#', Blocks.SPRUCE_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BIRCH_SMITHING_TABLE)
                        .define('#', Blocks.BIRCH_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_SMITHING_TABLE)
                        .define('#', Blocks.JUNGLE_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_SMITHING_TABLE)
                        .define('#', Blocks.ACACIA_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_SMITHING_TABLE)
                        .define('#', Blocks.PALE_OAK_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_SMITHING_TABLE)
                        .define('#', Blocks.MANGROVE_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BAMBOO_SMITHING_TABLE)
                        .define('#', Blocks.BAMBOO_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_SMITHING_TABLE)
                        .define('#', Blocks.CHERRY_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.POPLAR_SMITHING_TABLE)
                        .define('#', Blocks.POPLAR_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_SMITHING_TABLE)
                        .define('#', Blocks.CRIMSON_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_SMITHING_TABLE)
                        .define('#', Blocks.WARPED_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_SMITHING_TABLE)
                        .define('#', ReticulaBlocks.HARDWOOD_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_SMITHING_TABLE)
                        .define('#', ReticulaBlocks.SOFTWOOD_PLANKS)
                        .define('@', Items.IRON_INGOT)
                        .pattern("@@")
                        .pattern("##")
                        .pattern("##")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, Blocks.LOOM)
                        .define('#', Blocks.OAK_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SPRUCE_LOOM)
                        .define('#', Blocks.SPRUCE_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BIRCH_LOOM)
                        .define('#', Blocks.BIRCH_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_LOOM)
                        .define('#', Blocks.JUNGLE_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_LOOM)
                        .define('#', Blocks.ACACIA_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.DARK_OAK_LOOM)
                        .define('#', Blocks.DARK_OAK_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_LOOM)
                        .define('#', Blocks.PALE_OAK_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_LOOM)
                        .define('#', Blocks.MANGROVE_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BAMBOO_LOOM)
                        .define('#', Blocks.BAMBOO_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_LOOM)
                        .define('#', Blocks.CHERRY_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.POPLAR_LOOM)
                        .define('#', Blocks.POPLAR_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_LOOM)
                        .define('#', Blocks.CRIMSON_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_LOOM)
                        .define('#', Blocks.WARPED_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_LOOM)
                        .define('#', ReticulaBlocks.HARDWOOD_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_LOOM)
                        .define('#', ReticulaBlocks.SOFTWOOD_PLANKS)
                        .define('@', Items.STRING)
                        .pattern("@@")
                        .pattern("##")
                        .unlockedBy("has_string", has(Items.STRING))
                        .save(this.output);

                shaped(RecipeCategory.REDSTONE, Blocks.LECTERN)
                        .define('S', Blocks.OAK_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.SPRUCE_LECTERN)
                        .define('S', Blocks.SPRUCE_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.BIRCH_LECTERN)
                        .define('S', Blocks.BIRCH_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.JUNGLE_LECTERN)
                        .define('S', Blocks.JUNGLE_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.ACACIA_LECTERN)
                        .define('S', Blocks.ACACIA_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.DARK_OAK_LECTERN)
                        .define('S', Blocks.DARK_OAK_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.PALE_OAK_LECTERN)
                        .define('S', Blocks.PALE_OAK_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.MANGROVE_LECTERN)
                        .define('S', Blocks.MANGROVE_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.BAMBOO_LECTERN)
                        .define('S', Blocks.BAMBOO_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.CHERRY_LECTERN)
                        .define('S', Blocks.CHERRY_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.POPLAR_LECTERN)
                        .define('S', Blocks.POPLAR_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.CRIMSON_LECTERN)
                        .define('S', Blocks.CRIMSON_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.WARPED_LECTERN)
                        .define('S', Blocks.WARPED_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.HARDWOOD_LECTERN)
                        .define('S', ReticulaBlocks.HARDWOOD_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);
                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.SOFTWOOD_LECTERN)
                        .define('S', ReticulaBlocks.SOFTWOOD_SLAB)
                        .define('B', Blocks.BOOKSHELF)
                        .pattern("SSS")
                        .pattern(" B ")
                        .pattern(" S ")
                        .unlockedBy("has_book", has(Items.BOOK))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, Blocks.COMPOSTER)
                        .define('#', ItemTags.WOODEN_SLABS)
                        .define('D', Blocks.DIRT)
                        .pattern("# #")
                        .pattern("#D#")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.DIRT), has(Blocks.DIRT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.OAK_COMPOSTER)
                        .define('#', Blocks.OAK_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.OAK_SLAB), has(Blocks.OAK_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SPRUCE_COMPOSTER)
                        .define('#', Blocks.SPRUCE_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.SPRUCE_SLAB), has(Blocks.SPRUCE_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BIRCH_COMPOSTER)
                        .define('#', Blocks.BIRCH_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.BIRCH_SLAB), has(Blocks.BIRCH_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_COMPOSTER)
                        .define('#', Blocks.JUNGLE_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.JUNGLE_SLAB), has(Blocks.JUNGLE_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_COMPOSTER)
                        .define('#', Blocks.ACACIA_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.ACACIA_SLAB), has(Blocks.ACACIA_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.DARK_OAK_COMPOSTER)
                        .define('#', Blocks.DARK_OAK_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.DARK_OAK_SLAB), has(Blocks.DARK_OAK_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_COMPOSTER)
                        .define('#', Blocks.PALE_OAK_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.PALE_OAK_SLAB), has(Blocks.PALE_OAK_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_COMPOSTER)
                        .define('#', Blocks.MANGROVE_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.MANGROVE_SLAB), has(Blocks.MANGROVE_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BAMBOO_COMPOSTER)
                        .define('#', Blocks.BAMBOO_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.BAMBOO_SLAB), has(Blocks.BAMBOO_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_COMPOSTER)
                        .define('#', Blocks.CHERRY_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.CHERRY_SLAB), has(Blocks.CHERRY_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.POPLAR_COMPOSTER)
                        .define('#', Blocks.POPLAR_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.POPLAR_SLAB), has(Blocks.POPLAR_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_COMPOSTER)
                        .define('#', Blocks.CRIMSON_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.CRIMSON_SLAB), has(Blocks.CRIMSON_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_COMPOSTER)
                        .define('#', Blocks.WARPED_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(Blocks.WARPED_SLAB), has(Blocks.WARPED_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_COMPOSTER)
                        .define('#', ReticulaBlocks.HARDWOOD_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_SLAB), has(ReticulaBlocks.HARDWOOD_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_COMPOSTER)
                        .define('#', ReticulaBlocks.SOFTWOOD_SLAB)
                        .pattern("# #")
                        .pattern("# #")
                        .pattern("###")
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_SLAB), has(ReticulaBlocks.SOFTWOOD_SLAB))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, Blocks.BARREL)
                        .define('P', Blocks.SPRUCE_PLANKS)
                        .define('S', Blocks.SPRUCE_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.SPRUCE_PLANKS), has(Blocks.SPRUCE_PLANKS))
                        .unlockedBy(getHasName(Blocks.SPRUCE_SLAB), has(Blocks.SPRUCE_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.OAK_BARREL)
                        .define('P', Blocks.OAK_PLANKS)
                        .define('S', Blocks.OAK_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.OAK_PLANKS), has(Blocks.OAK_PLANKS))
                        .unlockedBy(getHasName(Blocks.OAK_SLAB), has(Blocks.OAK_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BIRCH_BARREL)
                        .define('P', Blocks.BIRCH_PLANKS)
                        .define('S', Blocks.BIRCH_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.BIRCH_PLANKS), has(Blocks.BIRCH_PLANKS))
                        .unlockedBy(getHasName(Blocks.BIRCH_SLAB), has(Blocks.BIRCH_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_BARREL)
                        .define('P', Blocks.JUNGLE_PLANKS)
                        .define('S', Blocks.JUNGLE_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.JUNGLE_PLANKS), has(Blocks.JUNGLE_PLANKS))
                        .unlockedBy(getHasName(Blocks.JUNGLE_SLAB), has(Blocks.JUNGLE_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_BARREL)
                        .define('P', Blocks.ACACIA_PLANKS)
                        .define('S', Blocks.ACACIA_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.ACACIA_PLANKS), has(Blocks.ACACIA_PLANKS))
                        .unlockedBy(getHasName(Blocks.ACACIA_SLAB), has(Blocks.ACACIA_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.DARK_OAK_BARREL)
                        .define('P', Blocks.DARK_OAK_PLANKS)
                        .define('S', Blocks.DARK_OAK_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.DARK_OAK_PLANKS), has(Blocks.DARK_OAK_PLANKS))
                        .unlockedBy(getHasName(Blocks.DARK_OAK_SLAB), has(Blocks.DARK_OAK_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_BARREL)
                        .define('P', Blocks.PALE_OAK_PLANKS)
                        .define('S', Blocks.PALE_OAK_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.PALE_OAK_PLANKS), has(Blocks.PALE_OAK_PLANKS))
                        .unlockedBy(getHasName(Blocks.PALE_OAK_SLAB), has(Blocks.PALE_OAK_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_BARREL)
                        .define('P', Blocks.MANGROVE_PLANKS)
                        .define('S', Blocks.MANGROVE_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.MANGROVE_PLANKS), has(Blocks.MANGROVE_PLANKS))
                        .unlockedBy(getHasName(Blocks.MANGROVE_SLAB), has(Blocks.MANGROVE_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BAMBOO_BARREL)
                        .define('P', Blocks.BAMBOO_PLANKS)
                        .define('S', Blocks.BAMBOO_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.BAMBOO_PLANKS), has(Blocks.BAMBOO_PLANKS))
                        .unlockedBy(getHasName(Blocks.BAMBOO_SLAB), has(Blocks.BAMBOO_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_BARREL)
                        .define('P', Blocks.CHERRY_PLANKS)
                        .define('S', Blocks.CHERRY_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.CHERRY_PLANKS), has(Blocks.CHERRY_PLANKS))
                        .unlockedBy(getHasName(Blocks.CHERRY_SLAB), has(Blocks.CHERRY_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.POPLAR_BARREL)
                        .define('P', Blocks.POPLAR_PLANKS)
                        .define('S', Blocks.POPLAR_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.POPLAR_PLANKS), has(Blocks.POPLAR_PLANKS))
                        .unlockedBy(getHasName(Blocks.POPLAR_SLAB), has(Blocks.POPLAR_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_BARREL)
                        .define('P', Blocks.CRIMSON_PLANKS)
                        .define('S', Blocks.CRIMSON_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.CRIMSON_PLANKS), has(Blocks.CRIMSON_PLANKS))
                        .unlockedBy(getHasName(Blocks.CRIMSON_SLAB), has(Blocks.CRIMSON_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_BARREL)
                        .define('P', Blocks.WARPED_PLANKS)
                        .define('S', Blocks.WARPED_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(Blocks.WARPED_PLANKS), has(Blocks.WARPED_PLANKS))
                        .unlockedBy(getHasName(Blocks.WARPED_SLAB), has(Blocks.WARPED_SLAB))
                        .save(this.output);

                shapeless(RecipeCategory.DECORATIONS, Blocks.CHEST)
                        .requires(Ingredient.of(ReticulaItems.OAK_CHEST, ReticulaItems.SPRUCE_CHEST, ReticulaItems.BIRCH_CHEST, ReticulaItems.JUNGLE_CHEST, ReticulaItems.ACACIA_CHEST, ReticulaItems.DARK_OAK_CHEST, ReticulaItems.PALE_OAK_CHEST, ReticulaItems.MANGROVE_CHEST, ReticulaItems.BAMBOO_CHEST, ReticulaItems.CHERRY_CHEST, ReticulaItems.CRIMSON_CHEST, ReticulaItems.WARPED_CHEST, ReticulaItems.HARDWOOD_CHEST, ReticulaItems.SOFTWOOD_CHEST, ReticulaItems.QUELL_CHEST, ReticulaItems.THREN_CHEST, ReticulaItems.VESH_CHEST))
                        .unlockedBy("has_wooden_chest", has(ConventionalItemTags.WOODEN_CHESTS))
                        .save(this.output);

                shapeless(RecipeCategory.MISC, ReticulaItems.CLOTH)
                        .requires(Ingredient.of(Items.STRING, ReticulaItems.HEMP_STRING), 3)
                        .unlockedBy(getHasName(Items.STRING), has(Items.STRING))
                        .save(this.output);

                shaped(RecipeCategory.COMBAT, ReticulaItems.CLOTH_HELMET)
                        .pattern("CCC")
                        .pattern("C C")
                        .define('C', ReticulaItems.CLOTH)
                        .unlockedBy(getHasName(ReticulaItems.CLOTH), has(ReticulaItems.CLOTH))
                        .save(this.output);
                shaped(RecipeCategory.COMBAT, ReticulaItems.CLOTH_CHESTPLATE)
                        .pattern("C C")
                        .pattern("CCC")
                        .pattern("CCC")
                        .define('C', ReticulaItems.CLOTH)
                        .unlockedBy(getHasName(ReticulaItems.CLOTH), has(ReticulaItems.CLOTH))
                        .save(this.output);
                shaped(RecipeCategory.COMBAT, ReticulaItems.CLOTH_LEGGINGS)
                        .pattern("CCC")
                        .pattern("C C")
                        .pattern("C C")
                        .define('C', ReticulaItems.CLOTH)
                        .unlockedBy(getHasName(ReticulaItems.CLOTH), has(ReticulaItems.CLOTH))
                        .save(this.output);
                shaped(RecipeCategory.COMBAT, ReticulaItems.CLOTH_BOOTS)
                        .pattern("C C")
                        .pattern("C C")
                        .define('C', ReticulaItems.CLOTH)
                        .unlockedBy(getHasName(ReticulaItems.CLOTH), has(ReticulaItems.CLOTH))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.BACKPACK)
                        .pattern("LSL")
                        .pattern("LCL")
                        .pattern("LLL")
                        .define('L', Items.LEATHER)
                        .define('S', Items.STRING)
                        .define('C', ConventionalItemTags.WOODEN_CHESTS)
                        .unlockedBy(getHasName(Items.LEATHER), has(Items.LEATHER))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.FLINT_HATCHET)
                        .pattern("FH")
                        .pattern(" S")
                        .define('F', ReticulaItems.FLINT_SHARD)
                        .define('H', ReticulaItems.HEMP_STRING)
                        .define('S', Items.STICK)
                        .unlockedBy(getHasName(ReticulaItems.FLINT_SHARD), has(ReticulaItems.FLINT_SHARD))
                        .save(this.output);
                shaped(RecipeCategory.TOOLS, ReticulaItems.FLINT_SHOVEL)
                        .pattern("HS")
                        .pattern("F ")
                        .define('F', ReticulaItems.FLINT_SHARD)
                        .define('H', ReticulaItems.HEMP_STRING)
                        .define('S', Items.STICK)
                        .unlockedBy(getHasName(ReticulaItems.FLINT_SHARD), has(ReticulaItems.FLINT_SHARD))
                        .save(this.output);
                shaped(RecipeCategory.COMBAT, ReticulaItems.FLINT_KNIFE)
                        .pattern("H ")
                        .pattern("SF")
                        .define('F', ReticulaItems.FLINT_SHARD)
                        .define('H', ReticulaItems.HEMP_STRING)
                        .define('S', Items.STICK)
                        .unlockedBy(getHasName(ReticulaItems.FLINT_SHARD), has(ReticulaItems.FLINT_SHARD))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.OAK_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.OAK_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.OAK_PLANKS), has(Blocks.OAK_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SPRUCE_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.SPRUCE_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.SPRUCE_PLANKS), has(Blocks.SPRUCE_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BIRCH_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.BIRCH_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.BIRCH_PLANKS), has(Blocks.BIRCH_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.JUNGLE_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.JUNGLE_PLANKS), has(Blocks.JUNGLE_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.ACACIA_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.ACACIA_PLANKS), has(Blocks.ACACIA_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.CHERRY_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.CHERRY_PLANKS), has(Blocks.CHERRY_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.DARK_OAK_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.DARK_OAK_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.DARK_OAK_PLANKS), has(Blocks.DARK_OAK_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.PALE_OAK_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.PALE_OAK_PLANKS), has(Blocks.PALE_OAK_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.MANGROVE_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.MANGROVE_PLANKS), has(Blocks.MANGROVE_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.POPLAR_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.POPLAR_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.POPLAR_PLANKS), has(Blocks.POPLAR_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BAMBOO_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.BAMBOO_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.BAMBOO_PLANKS), has(Blocks.BAMBOO_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.CRIMSON_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.CRIMSON_PLANKS), has(Blocks.CRIMSON_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', Blocks.WARPED_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(Blocks.WARPED_PLANKS), has(Blocks.WARPED_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', ReticulaBlocks.HARDWOOD_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_PLANKS), has(ReticulaBlocks.HARDWOOD_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', ReticulaBlocks.SOFTWOOD_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_PLANKS), has(ReticulaBlocks.SOFTWOOD_PLANKS))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MAPLE_CUTTING_BOARD)
                        .pattern("SP")
                        .define('S', Items.STICK)
                        .define('P', ReticulaBlocks.MAPLE_PLANKS)
                        .group("cutting_board")
                        .unlockedBy(getHasName(ReticulaBlocks.MAPLE_PLANKS), has(ReticulaBlocks.MAPLE_PLANKS))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaItems.FAT), RecipeCategory.MISC, CookingBookCategory.MISC, ReticulaItems.TALLOW, 0.1F, 200)
                        .unlockedBy(getHasName(ReticulaItems.FAT), has(ReticulaItems.FAT))
                        .save(this.output);
                SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ReticulaItems.FAT), RecipeCategory.MISC, ReticulaItems.TALLOW, 0.1F, 600)
                        .unlockedBy(getHasName(ReticulaItems.FAT), has(ReticulaItems.FAT))
                        .save(this.output, "tallow_from_campfire_cooking");
                shaped(RecipeCategory.DECORATIONS, Blocks.CANDLE, 4)
                        .pattern("S")
                        .pattern("T")
                        .define('S', Ingredient.of(Items.STRING, ReticulaItems.HEMP_STRING))
                        .define('T', ReticulaItems.TALLOW)
                        .unlockedBy(getHasName(ReticulaItems.TALLOW), has(ReticulaItems.TALLOW))
                        .save(this.output, "candle_from_tallow");
                shapeless(RecipeCategory.TOOLS, ReticulaItems.PACKING_TAPE)
                        .requires(Ingredient.of(Items.STRING, ReticulaItems.HEMP_STRING))
                        .requires(Items.PAPER)
                        .requires(Items.SLIME_BALL)
                        .unlockedBy(getHasName(Items.SLIME_BALL), has(Items.SLIME_BALL))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaItems.COFFEE_CHERRIES), RecipeCategory.FOOD, CookingBookCategory.FOOD, ReticulaItems.ROASTED_COFFEE_BEANS, 0.1F, 200)
                        .unlockedBy(getHasName(ReticulaItems.COFFEE_CHERRIES), has(ReticulaItems.COFFEE_CHERRIES))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smoking(Ingredient.of(ReticulaItems.COFFEE_CHERRIES), RecipeCategory.FOOD, ReticulaItems.ROASTED_COFFEE_BEANS, 0.1F, 100)
                        .unlockedBy(getHasName(ReticulaItems.COFFEE_CHERRIES), has(ReticulaItems.COFFEE_CHERRIES))
                        .save(this.output, "roasted_coffee_beans_from_smoking");
                SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ReticulaItems.COFFEE_CHERRIES), RecipeCategory.FOOD, ReticulaItems.ROASTED_COFFEE_BEANS, 0.1F, 600)
                        .unlockedBy(getHasName(ReticulaItems.COFFEE_CHERRIES), has(ReticulaItems.COFFEE_CHERRIES))
                        .save(this.output, "roasted_coffee_beans_from_campfire_cooking");
                shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 3)
                        .requires(ReticulaItems.CRAB_SHELL)
                        .unlockedBy(getHasName(ReticulaItems.CRAB_SHELL), has(ReticulaItems.CRAB_SHELL))
                        .save(this.output, "bone_meal_from_crab_shell");
                shaped(RecipeCategory.COMBAT, ReticulaItems.CRAB_SHELL_HELMET)
                        .pattern("###")
                        .pattern("# #")
                        .define('#', ReticulaItems.CRAB_SHELL)
                        .unlockedBy(getHasName(ReticulaItems.CRAB_SHELL), has(ReticulaItems.CRAB_SHELL))
                        .save(this.output);
                shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 2)
                        .requires(ReticulaItems.SEASHELL)
                        .unlockedBy(getHasName(ReticulaItems.SEASHELL), has(ReticulaItems.SEASHELL))
                        .save(this.output, "bone_meal_from_seashell");
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaItems.COD_FILLET), RecipeCategory.FOOD, CookingBookCategory.FOOD, ReticulaItems.COOKED_COD_FILLET, 0.35F, 200)
                        .unlockedBy(getHasName(ReticulaItems.COD_FILLET), has(ReticulaItems.COD_FILLET))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smoking(Ingredient.of(ReticulaItems.COD_FILLET), RecipeCategory.FOOD, ReticulaItems.COOKED_COD_FILLET, 0.35F, 100)
                        .unlockedBy(getHasName(ReticulaItems.COD_FILLET), has(ReticulaItems.COD_FILLET))
                        .save(this.output, "cooked_cod_fillet_from_smoking");
                SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ReticulaItems.COD_FILLET), RecipeCategory.FOOD, ReticulaItems.COOKED_COD_FILLET, 0.35F, 600)
                        .unlockedBy(getHasName(ReticulaItems.COD_FILLET), has(ReticulaItems.COD_FILLET))
                        .save(this.output, "cooked_cod_fillet_from_campfire_cooking");
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaItems.SALMON_FILLET), RecipeCategory.FOOD, CookingBookCategory.FOOD, ReticulaItems.COOKED_SALMON_FILLET, 0.35F, 200)
                        .unlockedBy(getHasName(ReticulaItems.SALMON_FILLET), has(ReticulaItems.SALMON_FILLET))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smoking(Ingredient.of(ReticulaItems.SALMON_FILLET), RecipeCategory.FOOD, ReticulaItems.COOKED_SALMON_FILLET, 0.35F, 100)
                        .unlockedBy(getHasName(ReticulaItems.SALMON_FILLET), has(ReticulaItems.SALMON_FILLET))
                        .save(this.output, "cooked_salmon_fillet_from_smoking");
                SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ReticulaItems.SALMON_FILLET), RecipeCategory.FOOD, ReticulaItems.COOKED_SALMON_FILLET, 0.35F, 600)
                        .unlockedBy(getHasName(ReticulaItems.SALMON_FILLET), has(ReticulaItems.SALMON_FILLET))
                        .save(this.output, "cooked_salmon_fillet_from_campfire_cooking");
                cutting("red_snapnut", Ingredient.of(ReticulaItems.RED_SNAPNUT), new ItemStackTemplate(ReticulaItems.RED_SNAPNUT_SHELL, 2));
                cutting("orange_snapnut", Ingredient.of(ReticulaItems.ORANGE_SNAPNUT), new ItemStackTemplate(ReticulaItems.ORANGE_SNAPNUT_SHELL, 2));
                cutting("yellow_snapnut", Ingredient.of(ReticulaItems.YELLOW_SNAPNUT), new ItemStackTemplate(ReticulaItems.YELLOW_SNAPNUT_SHELL, 2));
                cutting("green_snapnut", Ingredient.of(ReticulaItems.GREEN_SNAPNUT), new ItemStackTemplate(ReticulaItems.GREEN_SNAPNUT_SHELL, 2));
                cutting("blue_snapnut", Ingredient.of(ReticulaItems.BLUE_SNAPNUT), new ItemStackTemplate(ReticulaItems.BLUE_SNAPNUT_SHELL, 2));
                cutting("indigo_snapnut", Ingredient.of(ReticulaItems.INDIGO_SNAPNUT), new ItemStackTemplate(ReticulaItems.INDIGO_SNAPNUT_SHELL, 2));
                cutting("violet_snapnut", Ingredient.of(ReticulaItems.VIOLET_SNAPNUT), new ItemStackTemplate(ReticulaItems.VIOLET_SNAPNUT_SHELL, 2));
                cutting("cow_hide", Ingredient.of(ReticulaItems.COW_HIDE), new ItemStackTemplate(Items.BEEF, 2), new ItemStackTemplate(Items.LEATHER), new ItemStackTemplate(ReticulaItems.FAT));
                cutting("mooshroom_hide", Ingredient.of(ReticulaItems.MOOSHROOM_HIDE), new ItemStackTemplate(Items.BEEF, 2), new ItemStackTemplate(Items.LEATHER), new ItemStackTemplate(ReticulaItems.FAT));
                cutting("moobloom_hide", Ingredient.of(ReticulaItems.MOOBLOOM_HIDE), new ItemStackTemplate(Items.BEEF, 2), new ItemStackTemplate(Items.LEATHER), new ItemStackTemplate(ReticulaItems.FAT));
                cutting("moolip_hide", Ingredient.of(ReticulaItems.MOOLIP_HIDE), new ItemStackTemplate(Items.BEEF, 2), new ItemStackTemplate(Items.LEATHER), new ItemStackTemplate(ReticulaItems.FAT));
                cutting("pig_hide", Ingredient.of(ReticulaItems.PIG_HIDE), new ItemStackTemplate(Items.PORKCHOP, 2), new ItemStackTemplate(ReticulaItems.FAT));
                cutting("hoglin_hide", Ingredient.of(ReticulaItems.HOGLIN_HIDE), new ItemStackTemplate(Items.PORKCHOP, 3), new ItemStackTemplate(Items.LEATHER), new ItemStackTemplate(ReticulaItems.FAT));
                cutting("sheep_hide", Ingredient.of(ReticulaItems.SHEEP_HIDE), new ItemStackTemplate(Items.MUTTON, 2), new ItemStackTemplate(ReticulaItems.FAT));
                cutting("horse_hide", Ingredient.of(ReticulaItems.HORSE_HIDE), new ItemStackTemplate(Items.LEATHER), new ItemStackTemplate(ReticulaItems.FAT));
                cutting("donkey_hide", Ingredient.of(ReticulaItems.DONKEY_HIDE), new ItemStackTemplate(Items.LEATHER), new ItemStackTemplate(ReticulaItems.FAT));
                cutting("mule_hide", Ingredient.of(ReticulaItems.MULE_HIDE), new ItemStackTemplate(Items.LEATHER), new ItemStackTemplate(ReticulaItems.FAT));
                cutting("llama_hide", Ingredient.of(ReticulaItems.LLAMA_HIDE), new ItemStackTemplate(Items.LEATHER), new ItemStackTemplate(ReticulaItems.FAT));
                cutting("oak_log", Ingredient.of(Blocks.OAK_LOG), new ItemStackTemplate(Blocks.STRIPPED_OAK_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("spruce_log", Ingredient.of(Blocks.SPRUCE_LOG), new ItemStackTemplate(Blocks.STRIPPED_SPRUCE_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("birch_log", Ingredient.of(Blocks.BIRCH_LOG), new ItemStackTemplate(Blocks.STRIPPED_BIRCH_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("jungle_log", Ingredient.of(Blocks.JUNGLE_LOG), new ItemStackTemplate(Blocks.STRIPPED_JUNGLE_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("acacia_log", Ingredient.of(Blocks.ACACIA_LOG), new ItemStackTemplate(Blocks.STRIPPED_ACACIA_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("cherry_log", Ingredient.of(Blocks.CHERRY_LOG), new ItemStackTemplate(Blocks.STRIPPED_CHERRY_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("dark_oak_log", Ingredient.of(Blocks.DARK_OAK_LOG), new ItemStackTemplate(Blocks.STRIPPED_DARK_OAK_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("pale_oak_log", Ingredient.of(Blocks.PALE_OAK_LOG), new ItemStackTemplate(Blocks.STRIPPED_PALE_OAK_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("mangrove_log", Ingredient.of(Blocks.MANGROVE_LOG), new ItemStackTemplate(Blocks.STRIPPED_MANGROVE_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("poplar_log", Ingredient.of(Blocks.POPLAR_LOG), new ItemStackTemplate(Blocks.STRIPPED_POPLAR_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("crimson_stem", Ingredient.of(Blocks.CRIMSON_STEM), new ItemStackTemplate(Blocks.STRIPPED_CRIMSON_STEM.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("warped_stem", Ingredient.of(Blocks.WARPED_STEM), new ItemStackTemplate(Blocks.STRIPPED_WARPED_STEM.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("hardwood_log", Ingredient.of(ReticulaBlocks.HARDWOOD_LOG), new ItemStackTemplate(ReticulaBlocks.STRIPPED_HARDWOOD_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("softwood_log", Ingredient.of(ReticulaBlocks.SOFTWOOD_LOG), new ItemStackTemplate(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("jellypalm_log", Ingredient.of(ReticulaBlocks.JELLYPALM_LOG), new ItemStackTemplate(ReticulaBlocks.STRIPPED_JELLYPALM_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                cutting("maple_log", Ingredient.of(ReticulaBlocks.MAPLE_LOG), new ItemStackTemplate(ReticulaBlocks.STRIPPED_MAPLE_LOG.asItem()), new ItemStackTemplate(ReticulaItems.BARK));
                shaped(RecipeCategory.TOOLS, ReticulaItems.BARK_BASKET)
                        .pattern("BS")
                        .pattern("BB")
                        .define('B', ReticulaItems.BARK)
                        .define('S', Ingredient.of(Items.STRING, ReticulaItems.HEMP_STRING))
                        .unlockedBy(getHasName(ReticulaItems.BARK), has(ReticulaItems.BARK))
                        .save(this.output);
                cutting("cod", Ingredient.of(Items.COD), new ItemStackTemplate(ReticulaItems.COD_FILLET), new ItemStackTemplate(Items.BONE));
                cutting("salmon", Ingredient.of(Items.SALMON), new ItemStackTemplate(ReticulaItems.SALMON_FILLET), new ItemStackTemplate(Items.BONE));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaItems.CABBAGE_CRATE)
                        .pattern("XXX")
                        .pattern("XXX")
                        .pattern("XXX")
                        .define('X', ReticulaItems.CABBAGE)
                        .unlockedBy(getHasName(ReticulaItems.CABBAGE), has(ReticulaItems.CABBAGE))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.CABBAGE, 9)
                        .requires(ReticulaItems.CABBAGE_CRATE)
                        .unlockedBy(getHasName(ReticulaItems.CABBAGE_CRATE), has(ReticulaItems.CABBAGE_CRATE))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaItems.TOMATO_CRATE)
                        .pattern("XXX")
                        .pattern("XXX")
                        .pattern("XXX")
                        .define('X', ReticulaItems.TOMATO)
                        .unlockedBy(getHasName(ReticulaItems.TOMATO), has(ReticulaItems.TOMATO))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.TOMATO, 9)
                        .requires(ReticulaItems.TOMATO_CRATE)
                        .unlockedBy(getHasName(ReticulaItems.TOMATO_CRATE), has(ReticulaItems.TOMATO_CRATE))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaItems.ONION_CRATE)
                        .pattern("XXX")
                        .pattern("XXX")
                        .pattern("XXX")
                        .define('X', ReticulaItems.ONION)
                        .unlockedBy(getHasName(ReticulaItems.ONION), has(ReticulaItems.ONION))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.ONION, 9)
                        .requires(ReticulaItems.ONION_CRATE)
                        .unlockedBy(getHasName(ReticulaItems.ONION_CRATE), has(ReticulaItems.ONION_CRATE))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaItems.CARROT_CRATE)
                        .pattern("XXX")
                        .pattern("XXX")
                        .pattern("XXX")
                        .define('X', Items.CARROT)
                        .unlockedBy(getHasName(Items.CARROT), has(Items.CARROT))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, Items.CARROT, 9)
                        .requires(ReticulaItems.CARROT_CRATE)
                        .unlockedBy(getHasName(ReticulaItems.CARROT_CRATE), has(ReticulaItems.CARROT_CRATE))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaItems.POTATO_CRATE)
                        .pattern("XXX")
                        .pattern("XXX")
                        .pattern("XXX")
                        .define('X', Items.POTATO)
                        .unlockedBy(getHasName(Items.POTATO), has(Items.POTATO))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, Items.POTATO, 9)
                        .requires(ReticulaItems.POTATO_CRATE)
                        .unlockedBy(getHasName(ReticulaItems.POTATO_CRATE), has(ReticulaItems.POTATO_CRATE))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaItems.BEETROOT_CRATE)
                        .pattern("XXX")
                        .pattern("XXX")
                        .pattern("XXX")
                        .define('X', Items.BEETROOT)
                        .unlockedBy(getHasName(Items.BEETROOT), has(Items.BEETROOT))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, Items.BEETROOT, 9)
                        .requires(ReticulaItems.BEETROOT_CRATE)
                        .unlockedBy(getHasName(ReticulaItems.BEETROOT_CRATE), has(ReticulaItems.BEETROOT_CRATE))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaItems.RICE_BAG)
                        .pattern("XXX")
                        .pattern("XXX")
                        .pattern("XXX")
                        .define('X', ReticulaItems.RICE)
                        .unlockedBy(getHasName(ReticulaItems.RICE), has(ReticulaItems.RICE))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.RICE, 9)
                        .requires(ReticulaItems.RICE_BAG)
                        .unlockedBy(getHasName(ReticulaItems.RICE_BAG), has(ReticulaItems.RICE_BAG))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaItems.SUGAR_BAG)
                        .pattern("XXX")
                        .pattern("XXX")
                        .pattern("XXX")
                        .define('X', Items.SUGAR)
                        .unlockedBy(getHasName(Items.SUGAR), has(Items.SUGAR))
                        .save(this.output);
                shapeless(RecipeCategory.MISC, Items.SUGAR, 9)
                        .requires(ReticulaItems.SUGAR_BAG)
                        .unlockedBy(getHasName(ReticulaItems.SUGAR_BAG), has(ReticulaItems.SUGAR_BAG))
                        .save(this.output, "sugar_from_sugar_bag");
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaItems.GUNPOWDER_BAG)
                        .pattern("XXX")
                        .pattern("XXX")
                        .pattern("XXX")
                        .define('X', Items.GUNPOWDER)
                        .unlockedBy(getHasName(Items.GUNPOWDER), has(Items.GUNPOWDER))
                        .save(this.output);
                shapeless(RecipeCategory.MISC, Items.GUNPOWDER, 9)
                        .requires(ReticulaItems.GUNPOWDER_BAG)
                        .unlockedBy(getHasName(ReticulaItems.GUNPOWDER_BAG), has(ReticulaItems.GUNPOWDER_BAG))
                        .save(this.output, "gunpowder_from_gunpowder_bag");
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaItems.RICE_BALE)
                        .pattern("XXX")
                        .pattern("XXX")
                        .pattern("XXX")
                        .define('X', ReticulaItems.RICE_PANICLE)
                        .unlockedBy(getHasName(ReticulaItems.RICE_PANICLE), has(ReticulaItems.RICE_PANICLE))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.RICE_PANICLE, 9)
                        .requires(ReticulaItems.RICE_BALE)
                        .unlockedBy(getHasName(ReticulaItems.RICE_BALE), has(ReticulaItems.RICE_BALE))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaItems.STRAW_BALE)
                        .pattern("XXX")
                        .pattern("XXX")
                        .pattern("XXX")
                        .define('X', ReticulaItems.STRAW)
                        .unlockedBy(getHasName(ReticulaItems.STRAW), has(ReticulaItems.STRAW))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.STRAW, 9)
                        .requires(ReticulaItems.STRAW_BALE)
                        .unlockedBy(getHasName(ReticulaItems.STRAW_BALE), has(ReticulaItems.STRAW_BALE))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.COMPOST_HEAP)
                        .requires(Items.DIRT)
                        .requires(Items.BONE_MEAL, 2)
                        .requires(ReticulaItems.STRAW, 2)
                        .unlockedBy(getHasName(Items.DIRT), has(Items.DIRT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.COOKING_POT)
                        .pattern("I I")
                        .pattern("IBI")
                        .pattern("III")
                        .define('I', Items.IRON_INGOT)
                        .define('B', Items.BOWL)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.COPPER_TEA_POT)
                        .pattern(" L ")
                        .pattern("C C")
                        .pattern("CCC")
                        .define('L', Items.LEATHER)
                        .define('C', Items.COPPER_INGOT)
                        .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.SKILLET)
                        .pattern("II ")
                        .pattern("II ")
                        .pattern("  S")
                        .define('I', Items.IRON_INGOT)
                        .define('S', Items.STICK)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.FOOD, ReticulaItems.HAM)
                        .pattern("PP")
                        .pattern("PP")
                        .define('P', Items.PORKCHOP)
                        .unlockedBy(getHasName(Items.PORKCHOP), has(Items.PORKCHOP))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.WHEAT_DOUGH)
                        .requires(Items.WHEAT, 3)
                        .requires(ReticulaItems.MILK_BOTTLE)
                        .unlockedBy(getHasName(Items.WHEAT), has(Items.WHEAT))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.BACON_SANDWICH)
                        .requires(Items.BREAD)
                        .requires(ReticulaItems.COOKED_BACON)
                        .requires(ReticulaItems.TOMATO)
                        .requires(this.tag(LEAFY_GREENS))
                        .unlockedBy(getHasName(Items.BREAD), has(Items.BREAD))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.CHICKEN_SANDWICH)
                        .requires(Items.BREAD)
                        .requires(Items.COOKED_CHICKEN)
                        .requires(ReticulaItems.TOMATO)
                        .requires(this.tag(LEAFY_GREENS))
                        .unlockedBy(getHasName(Items.BREAD), has(Items.BREAD))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.EGG_SANDWICH)
                        .requires(Items.BREAD)
                        .requires(ReticulaItems.FRIED_EGG)
                        .requires(ReticulaItems.TOMATO)
                        .unlockedBy(getHasName(Items.BREAD), has(Items.BREAD))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.HAMBURGER)
                        .requires(Items.BREAD)
                        .requires(ReticulaItems.BEEF_PATTY)
                        .requires(this.tag(LEAFY_GREENS))
                        .requires(ReticulaItems.TOMATO)
                        .requires(ReticulaItems.ONION)
                        .unlockedBy(getHasName(Items.BREAD), has(Items.BREAD))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.MUTTON_WRAP)
                        .requires(Items.BREAD)
                        .requires(ReticulaItems.COOKED_MUTTON_CHOPS)
                        .requires(ReticulaItems.ONION)
                        .requires(this.tag(LEAFY_GREENS))
                        .unlockedBy(getHasName(Items.BREAD), has(Items.BREAD))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.BARBECUE_STICK)
                        .requires(Items.STICK)
                        .requires(ReticulaItems.COOKED_MUTTON_CHOPS)
                        .requires(ReticulaItems.ONION)
                        .requires(ReticulaItems.TOMATO)
                        .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.STUFFED_POTATO)
                        .requires(Items.BAKED_POTATO)
                        .requires(ReticulaItems.BEEF_PATTY)
                        .unlockedBy(getHasName(Items.BAKED_POTATO), has(Items.BAKED_POTATO))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.CABBAGE_ROLLS)
                        .requires(this.tag(LEAFY_GREENS))
                        .requires(ReticulaItems.COOKED_RICE)
                        .requires(ReticulaItems.MINCED_BEEF)
                        .unlockedBy("has_leafy_greens", has(LEAFY_GREENS))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.KELP_ROLL)
                        .requires(Items.DRIED_KELP)
                        .requires(ReticulaItems.COOKED_RICE)
                        .requires(Items.CARROT)
                        .unlockedBy(getHasName(Items.DRIED_KELP), has(Items.DRIED_KELP))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.SALMON_ROLL)
                        .requires(ReticulaItems.SALMON_FILLET)
                        .requires(ReticulaItems.COOKED_RICE)
                        .requires(Items.DRIED_KELP)
                        .unlockedBy(getHasName(ReticulaItems.SALMON_FILLET), has(ReticulaItems.SALMON_FILLET))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.COD_ROLL)
                        .requires(ReticulaItems.COD_FILLET)
                        .requires(ReticulaItems.COOKED_RICE)
                        .requires(Items.DRIED_KELP)
                        .unlockedBy(getHasName(ReticulaItems.COD_FILLET), has(ReticulaItems.COD_FILLET))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.HONEY_COOKIE, 8)
                        .requires(Items.WHEAT, 2)
                        .requires(Items.HONEY_BOTTLE)
                        .unlockedBy(getHasName(Items.WHEAT), has(Items.WHEAT))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.SWEET_BERRY_COOKIE, 8)
                        .requires(Items.WHEAT, 2)
                        .requires(Items.SWEET_BERRIES, 2)
                        .unlockedBy(getHasName(Items.WHEAT), has(Items.WHEAT))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.MELON_POPSICLE)
                        .requires(ReticulaItems.MELON_JUICE)
                        .requires(Items.STICK)
                        .unlockedBy(getHasName(ReticulaItems.MELON_JUICE), has(ReticulaItems.MELON_JUICE))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.APPLE_PIE)
                        .requires(ReticulaItems.PIE_CRUST)
                        .requires(Items.APPLE, 3)
                        .requires(Items.SUGAR)
                        .unlockedBy(getHasName(ReticulaItems.PIE_CRUST), has(ReticulaItems.PIE_CRUST))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.CHOCOLATE_PIE)
                        .requires(ReticulaItems.PIE_CRUST)
                        .requires(Items.COCOA_BEANS, 3)
                        .requires(Items.SUGAR)
                        .requires(ReticulaItems.MILK_BOTTLE)
                        .unlockedBy(getHasName(ReticulaItems.PIE_CRUST), has(ReticulaItems.PIE_CRUST))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.SWEET_BERRY_CHEESECAKE)
                        .requires(ReticulaItems.PIE_CRUST)
                        .requires(Items.SWEET_BERRIES, 3)
                        .requires(Items.SUGAR)
                        .requires(ReticulaItems.MILK_BOTTLE)
                        .unlockedBy(getHasName(ReticulaItems.PIE_CRUST), has(ReticulaItems.PIE_CRUST))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaItems.BACON), RecipeCategory.FOOD, CookingBookCategory.FOOD, ReticulaItems.COOKED_BACON, 0.35F, 200)
                        .unlockedBy(getHasName(ReticulaItems.BACON), has(ReticulaItems.BACON))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smoking(Ingredient.of(ReticulaItems.BACON), RecipeCategory.FOOD, ReticulaItems.COOKED_BACON, 0.35F, 100)
                        .unlockedBy(getHasName(ReticulaItems.BACON), has(ReticulaItems.BACON))
                        .save(this.output, "cooked_bacon_from_smoking");
                SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ReticulaItems.BACON), RecipeCategory.FOOD, ReticulaItems.COOKED_BACON, 0.35F, 600)
                        .unlockedBy(getHasName(ReticulaItems.BACON), has(ReticulaItems.BACON))
                        .save(this.output, "cooked_bacon_from_campfire_cooking");
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaItems.CHICKEN_CUTS), RecipeCategory.FOOD, CookingBookCategory.FOOD, ReticulaItems.COOKED_CHICKEN_CUTS, 0.35F, 200)
                        .unlockedBy(getHasName(ReticulaItems.CHICKEN_CUTS), has(ReticulaItems.CHICKEN_CUTS))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smoking(Ingredient.of(ReticulaItems.CHICKEN_CUTS), RecipeCategory.FOOD, ReticulaItems.COOKED_CHICKEN_CUTS, 0.35F, 100)
                        .unlockedBy(getHasName(ReticulaItems.CHICKEN_CUTS), has(ReticulaItems.CHICKEN_CUTS))
                        .save(this.output, "cooked_chicken_cuts_from_smoking");
                SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ReticulaItems.CHICKEN_CUTS), RecipeCategory.FOOD, ReticulaItems.COOKED_CHICKEN_CUTS, 0.35F, 600)
                        .unlockedBy(getHasName(ReticulaItems.CHICKEN_CUTS), has(ReticulaItems.CHICKEN_CUTS))
                        .save(this.output, "cooked_chicken_cuts_from_campfire_cooking");
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaItems.MUTTON_CHOPS), RecipeCategory.FOOD, CookingBookCategory.FOOD, ReticulaItems.COOKED_MUTTON_CHOPS, 0.35F, 200)
                        .unlockedBy(getHasName(ReticulaItems.MUTTON_CHOPS), has(ReticulaItems.MUTTON_CHOPS))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smoking(Ingredient.of(ReticulaItems.MUTTON_CHOPS), RecipeCategory.FOOD, ReticulaItems.COOKED_MUTTON_CHOPS, 0.35F, 100)
                        .unlockedBy(getHasName(ReticulaItems.MUTTON_CHOPS), has(ReticulaItems.MUTTON_CHOPS))
                        .save(this.output, "cooked_mutton_chops_from_smoking");
                SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ReticulaItems.MUTTON_CHOPS), RecipeCategory.FOOD, ReticulaItems.COOKED_MUTTON_CHOPS, 0.35F, 600)
                        .unlockedBy(getHasName(ReticulaItems.MUTTON_CHOPS), has(ReticulaItems.MUTTON_CHOPS))
                        .save(this.output, "cooked_mutton_chops_from_campfire_cooking");
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaItems.HAM), RecipeCategory.FOOD, CookingBookCategory.FOOD, ReticulaItems.SMOKED_HAM, 0.35F, 200)
                        .unlockedBy(getHasName(ReticulaItems.HAM), has(ReticulaItems.HAM))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smoking(Ingredient.of(ReticulaItems.HAM), RecipeCategory.FOOD, ReticulaItems.SMOKED_HAM, 0.35F, 100)
                        .unlockedBy(getHasName(ReticulaItems.HAM), has(ReticulaItems.HAM))
                        .save(this.output, "smoked_ham_from_smoking");
                SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ReticulaItems.HAM), RecipeCategory.FOOD, ReticulaItems.SMOKED_HAM, 0.35F, 600)
                        .unlockedBy(getHasName(ReticulaItems.HAM), has(ReticulaItems.HAM))
                        .save(this.output, "smoked_ham_from_campfire_cooking");
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaItems.MINCED_BEEF), RecipeCategory.FOOD, CookingBookCategory.FOOD, ReticulaItems.BEEF_PATTY, 0.35F, 200)
                        .unlockedBy(getHasName(ReticulaItems.MINCED_BEEF), has(ReticulaItems.MINCED_BEEF))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smoking(Ingredient.of(ReticulaItems.MINCED_BEEF), RecipeCategory.FOOD, ReticulaItems.BEEF_PATTY, 0.35F, 100)
                        .unlockedBy(getHasName(ReticulaItems.MINCED_BEEF), has(ReticulaItems.MINCED_BEEF))
                        .save(this.output, "beef_patty_from_smoking");
                SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ReticulaItems.MINCED_BEEF), RecipeCategory.FOOD, ReticulaItems.BEEF_PATTY, 0.35F, 600)
                        .unlockedBy(getHasName(ReticulaItems.MINCED_BEEF), has(ReticulaItems.MINCED_BEEF))
                        .save(this.output, "beef_patty_from_campfire_cooking");
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaItems.CRACKED_EGG), RecipeCategory.FOOD, CookingBookCategory.FOOD, ReticulaItems.FRIED_EGG, 0.35F, 200)
                        .unlockedBy(getHasName(ReticulaItems.CRACKED_EGG), has(ReticulaItems.CRACKED_EGG))
                        .save(this.output);
                SimpleCookingRecipeBuilder.smoking(Ingredient.of(ReticulaItems.CRACKED_EGG), RecipeCategory.FOOD, ReticulaItems.FRIED_EGG, 0.35F, 100)
                        .unlockedBy(getHasName(ReticulaItems.CRACKED_EGG), has(ReticulaItems.CRACKED_EGG))
                        .save(this.output, "fried_egg_from_smoking");
                SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ReticulaItems.CRACKED_EGG), RecipeCategory.FOOD, ReticulaItems.FRIED_EGG, 0.35F, 600)
                        .unlockedBy(getHasName(ReticulaItems.CRACKED_EGG), has(ReticulaItems.CRACKED_EGG))
                        .save(this.output, "fried_egg_from_campfire_cooking");
                cutting("cabbage", Ingredient.of(ReticulaItems.CABBAGE), new ItemStackTemplate(ReticulaItems.CABBAGE_LEAF, 2));
                cutting("lettuce", Ingredient.of(ReticulaItems.LETTUCE), new ItemStackTemplate(ReticulaItems.LETTUCE_LEAF, 2));
                cutting("pumpkin", Ingredient.of(Items.PUMPKIN), new ItemStackTemplate(ReticulaItems.PUMPKIN_SLICE, 4));
                cutting("cake", Ingredient.of(Items.CAKE), new ItemStackTemplate(ReticulaItems.CAKE_SLICE, 7));
                cutting("rice_panicle", Ingredient.of(ReticulaItems.RICE_PANICLE), new ItemStackTemplate(ReticulaItems.RICE, 2), new ItemStackTemplate(ReticulaItems.STRAW));
                cutting("wheat_dough", Ingredient.of(ReticulaItems.WHEAT_DOUGH), new ItemStackTemplate(ReticulaItems.RAW_PASTA));
                cutting("porkchop", Ingredient.of(Items.PORKCHOP), new ItemStackTemplate(ReticulaItems.BACON, 2));
                cutting("chicken", Ingredient.of(Items.CHICKEN), new ItemStackTemplate(ReticulaItems.CHICKEN_CUTS, 2));
                cutting("mutton", Ingredient.of(Items.MUTTON), new ItemStackTemplate(ReticulaItems.MUTTON_CHOPS, 2));
                cutting("beef", Ingredient.of(Items.BEEF), new ItemStackTemplate(ReticulaItems.MINCED_BEEF, 2));
                cutting("kelp_roll", Ingredient.of(ReticulaItems.KELP_ROLL), new ItemStackTemplate(ReticulaItems.KELP_ROLL_SLICE, 3));
                cutting("egg", Ingredient.of(Items.EGG), new ItemStackTemplate(ReticulaItems.CRACKED_EGG));
                cutting("pumpkin_pie", Ingredient.of(Items.PUMPKIN_PIE), new ItemStackTemplate(ReticulaItems.PUMPKIN_PIE_SLICE, 4));
                cutting("apple_pie", Ingredient.of(ReticulaItems.APPLE_PIE), new ItemStackTemplate(ReticulaItems.APPLE_PIE_SLICE, 4));
                cutting("chocolate_pie", Ingredient.of(ReticulaItems.CHOCOLATE_PIE), new ItemStackTemplate(ReticulaItems.CHOCOLATE_PIE_SLICE, 4));
                cutting("sweet_berry_cheesecake", Ingredient.of(ReticulaItems.SWEET_BERRY_CHEESECAKE), new ItemStackTemplate(ReticulaItems.SWEET_BERRY_CHEESECAKE_SLICE, 7));
                pot("tomato_sauce", Items.BOWL, ReticulaItems.TOMATO_SAUCE, 1, ReticulaItems.TOMATO, ReticulaItems.TOMATO);
                pot("cooked_rice", null, ReticulaItems.COOKED_RICE, 2, ReticulaItems.RICE, ReticulaItems.RICE);
                pot("bone_broth", Items.BOWL, ReticulaItems.BONE_BROTH, 1, Items.BONE, Items.BONE, ReticulaItems.ONION);
                pot("beef_stew", Items.BOWL, ReticulaItems.BEEF_STEW, 1, Items.BEEF, Items.CARROT, Items.POTATO, ReticulaItems.ONION);
                pot("chicken_soup", Items.BOWL, ReticulaItems.CHICKEN_SOUP, 1, Items.CHICKEN, Items.CARROT, ReticulaItems.ONION, ReticulaItems.CABBAGE_LEAF);
                pot("vegetable_soup", Items.BOWL, ReticulaItems.VEGETABLE_SOUP, 1, Items.CARROT, Items.POTATO, ReticulaItems.TOMATO, ReticulaItems.CABBAGE_LEAF);
                pot("fish_stew", Items.BOWL, ReticulaItems.FISH_STEW, 1, ReticulaItems.COD_FILLET, ReticulaItems.ONION, ReticulaItems.TOMATO);
                pot("pumpkin_soup", Items.BOWL, ReticulaItems.PUMPKIN_SOUP, 1, ReticulaItems.PUMPKIN_SLICE, ReticulaItems.PUMPKIN_SLICE, ReticulaItems.ONION);
                pot("baked_cod_stew", Items.BOWL, ReticulaItems.BAKED_COD_STEW, 1, ReticulaItems.COD_FILLET, Items.POTATO, ReticulaItems.TOMATO, ReticulaItems.ONION);
                pot("noodle_soup", Items.BOWL, ReticulaItems.NOODLE_SOUP, 1, ReticulaItems.RAW_PASTA, ReticulaItems.CHICKEN_CUTS, ReticulaItems.ONION);
                pot("onion_soup", Items.BOWL, ReticulaItems.ONION_SOUP, 1, ReticulaItems.ONION, ReticulaItems.ONION, ReticulaItems.ONION);
                pot("fried_rice", Items.BOWL, ReticulaItems.FRIED_RICE, 1, ReticulaItems.COOKED_RICE, Items.CARROT, ReticulaItems.ONION, Items.EGG);
                pot("mushroom_rice", Items.BOWL, ReticulaItems.MUSHROOM_RICE, 1, ReticulaItems.COOKED_RICE, Items.BROWN_MUSHROOM, ReticulaItems.ONION);
                pot("fruit_salad", Items.BOWL, ReticulaItems.FRUIT_SALAD, 1, Items.APPLE, Items.SWEET_BERRIES, Items.MELON_SLICE);
                pot("mixed_salad", Items.BOWL, ReticulaItems.MIXED_SALAD, 1, ReticulaItems.LETTUCE_LEAF, ReticulaItems.LETTUCE_LEAF, ReticulaItems.TOMATO, Items.CARROT);
                pot("nether_salad", Items.BOWL, ReticulaItems.NETHER_SALAD, 1, Items.CRIMSON_FUNGUS, Items.WARPED_FUNGUS, Items.NETHER_WART);
                pot("apple_cider", Items.GLASS_BOTTLE, ReticulaItems.APPLE_CIDER, 1, Items.APPLE, Items.APPLE, Items.SUGAR);
                pot("hot_cocoa", Items.GLASS_BOTTLE, ReticulaItems.HOT_COCOA, 1, Items.COCOA_BEANS, Items.COCOA_BEANS, Items.SUGAR, ReticulaItems.MILK_BOTTLE);
                pot("melon_juice", Items.GLASS_BOTTLE, ReticulaItems.MELON_JUICE, 1, Items.MELON_SLICE, Items.MELON_SLICE, Items.MELON_SLICE, Items.MELON_SLICE, Items.SUGAR);
                steep("green_tea", ReticulaItems.GREEN_TEA, ReticulaItems.GREEN_TEA_LEAVES, ReticulaItems.GREEN_TEA_LEAVES);
                steep("yellow_tea", ReticulaItems.YELLOW_TEA, ReticulaItems.YELLOW_TEA_LEAVES, ReticulaItems.YELLOW_TEA_LEAVES);
                steep("black_tea", ReticulaItems.BLACK_TEA, ReticulaItems.BLACK_TEA_LEAVES, ReticulaItems.BLACK_TEA_LEAVES);
                pot("glow_berry_custard", Items.BOWL, ReticulaItems.GLOW_BERRY_CUSTARD, 1, Items.GLOW_BERRIES, Items.GLOW_BERRIES, Items.EGG, ReticulaItems.MILK_BOTTLE, Items.SUGAR);
                pot("dumplings", null, ReticulaItems.DUMPLINGS, 2, ReticulaItems.WHEAT_DOUGH, ReticulaItems.MINCED_BEEF, ReticulaItems.CABBAGE_LEAF);
                pot("pasta_with_meatballs", Items.BOWL, ReticulaItems.PASTA_WITH_MEATBALLS, 1, ReticulaItems.RAW_PASTA, ReticulaItems.MINCED_BEEF, ReticulaItems.TOMATO_SAUCE);
                pot("pasta_with_mutton_chop", Items.BOWL, ReticulaItems.PASTA_WITH_MUTTON_CHOP, 1, ReticulaItems.RAW_PASTA, ReticulaItems.COOKED_MUTTON_CHOPS, ReticulaItems.TOMATO_SAUCE);
                pot("roasted_mutton_chops", Items.BOWL, ReticulaItems.ROASTED_MUTTON_CHOPS, 1, ReticulaItems.COOKED_MUTTON_CHOPS, ReticulaItems.COOKED_MUTTON_CHOPS, ReticulaItems.ONION, Items.CARROT);
                pot("vegetable_noodles", Items.BOWL, ReticulaItems.VEGETABLE_NOODLES, 1, ReticulaItems.RAW_PASTA, Items.CARROT, ReticulaItems.ONION, Items.BROWN_MUSHROOM);
                pot("steak_and_potatoes", Items.BOWL, ReticulaItems.STEAK_AND_POTATOES, 1, Items.COOKED_BEEF, Items.BAKED_POTATO, ReticulaItems.ONION);
                pot("ratatouille", Items.BOWL, ReticulaItems.RATATOUILLE, 1, ReticulaItems.TOMATO, ReticulaItems.ONION, Items.CARROT, ReticulaItems.TOMATO_SAUCE);
                pot("squid_ink_pasta", Items.BOWL, ReticulaItems.SQUID_INK_PASTA, 1, ReticulaItems.RAW_PASTA, Items.INK_SAC, ReticulaItems.TOMATO);
                pot("grilled_salmon", Items.BOWL, ReticulaItems.GRILLED_SALMON, 1, ReticulaItems.COOKED_SALMON_FILLET, ReticulaItems.CABBAGE_LEAF, ReticulaItems.TOMATO);
                pot("bacon_and_eggs", Items.BOWL, ReticulaItems.BACON_AND_EGGS, 1, ReticulaItems.COOKED_BACON, ReticulaItems.FRIED_EGG, ReticulaItems.TOMATO);
                pot("dog_food", null, ReticulaItems.DOG_FOOD, 1, Items.ROTTEN_FLESH, Items.BONE, ReticulaItems.COOKED_RICE);
                pot("horse_feed", null, ReticulaItems.HORSE_FEED, 1, Items.WHEAT, Items.WHEAT, Items.CARROT, Items.APPLE);
                pot("roast_chicken_feast", null, ReticulaItems.ROAST_CHICKEN_FEAST, 1, Items.CHICKEN, ReticulaItems.ONION, Items.CARROT, Items.POTATO);
                pot("stuffed_pumpkin_feast", null, ReticulaItems.STUFFED_PUMPKIN_FEAST, 1, Items.PUMPKIN, ReticulaItems.COOKED_RICE, Items.CARROT, ReticulaItems.ONION);
                pot("honey_ham_feast", null, ReticulaItems.HONEY_HAM_FEAST, 1, ReticulaItems.SMOKED_HAM, Items.HONEY_BOTTLE, Items.CARROT, Items.POTATO);
                pot("shepherds_pie_feast", null, ReticulaItems.SHEPHERDS_PIE_FEAST, 1, ReticulaItems.MINCED_BEEF, Items.POTATO, Items.POTATO, Items.CARROT, ReticulaItems.ONION);
                pot("sushi_platter", null, ReticulaItems.SUSHI_PLATTER, 1, ReticulaItems.SALMON_ROLL, ReticulaItems.SALMON_ROLL, ReticulaItems.COD_ROLL, ReticulaItems.COD_ROLL);
                pot("glow_salad_feast", null, ReticulaItems.GLOW_SALAD_FEAST, 1, Items.GLOW_BERRIES, Items.GLOW_BERRIES, ReticulaItems.LETTUCE_LEAF, ReticulaItems.LETTUCE_LEAF, ReticulaItems.TOMATO);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STOVE)
                        .pattern("III")
                        .pattern("BCB")
                        .pattern("BBB")
                        .define('I', Items.IRON_INGOT)
                        .define('C', Items.CAMPFIRE)
                        .define('B', Blocks.BRICKS)
                        .unlockedBy(getHasName(Items.CAMPFIRE), has(Items.CAMPFIRE))
                        .save(this.output);
                shaped(RecipeCategory.MISC, ReticulaItems.ROPE, 3)
                        .pattern("#")
                        .pattern("#")
                        .define('#', ReticulaItems.HEMP_STRING)
                        .unlockedBy(getHasName(ReticulaItems.HEMP_STRING), has(ReticulaItems.HEMP_STRING))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.TRELLIS, 2)
                        .pattern("/ /")
                        .pattern(" S ")
                        .pattern("/ /")
                        .define('/', Items.STICK)
                        .define('S', Ingredient.of(Items.STRING, ReticulaItems.HEMP_STRING))
                        .unlockedBy(getHasName(ReticulaItems.HEMP_STRING), has(ReticulaItems.HEMP_STRING))
                        .unlockedBy(getHasName(Items.STRING), has(Items.STRING))
                        .save(this.output);
                shapeless(RecipeCategory.MISC, ReticulaItems.HEMP_STRING, 3)
                        .requires(ReticulaItems.HEMP_FIBER, 3)
                        .unlockedBy(getHasName(ReticulaItems.HEMP_FIBER), has(ReticulaItems.HEMP_FIBER))
                        .save(this.output);
                shapeless(RecipeCategory.FOOD, ReticulaItems.PIE_CRUST)
                        .requires(Items.WHEAT, 3)
                        .requires(Items.EGG)
                        .unlockedBy(getHasName(Items.EGG), has(Items.EGG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaItems.CAMPFIRE_KINDLING)
                        .pattern("SS")
                        .pattern("LL")
                        .define('L', ItemTags.LOGS)
                        .define('S', Items.STICK)
                        .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                        .save(this.output);
                shaped(RecipeCategory.TOOLS, ReticulaItems.CRUDE_HOE)
                        .pattern("SS")
                        .pattern(" S")
                        .define('S', Items.STICK)
                        .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                        .save(this.output);
                shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.COBBLESTONE)
                        .pattern("RR")
                        .pattern("RR")
                        .define('R', ReticulaItems.ROCK)
                        .unlockedBy(getHasName(ReticulaItems.ROCK), has(ReticulaItems.ROCK))
                        .save(this.output);
                shapeless(RecipeCategory.MISC, ReticulaItems.FIRECLAY_BALL, 8)
                        .requires(Items.CLAY_BALL)
                        .requires(Items.SAND)
                        .requires(Items.GRAVEL)
                        .unlockedBy(getHasName(Items.CLAY_BALL), has(Items.CLAY_BALL))
                        .save(this.output);

                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaItems.FIRECLAY_BALL), RecipeCategory.MISC, CookingBookCategory.MISC, ReticulaItems.FIRECLAY_BRICK, 0.3F, 200)
                        .unlockedBy(getHasName(ReticulaItems.FIRECLAY_BALL), has(ReticulaItems.FIRECLAY_BALL))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.FIRECLAY_BRICKS)
                        .pattern("BB")
                        .pattern("BB")
                        .define('B', ReticulaItems.FIRECLAY_BRICK)
                        .unlockedBy(getHasName(ReticulaItems.FIRECLAY_BRICK), has(ReticulaItems.FIRECLAY_BRICK))
                        .save(this.output);

                shaped(RecipeCategory.REDSTONE, ReticulaBlocks.CORE_BURNER)
                        .pattern("NSN")
                        .pattern("THT")
                        .pattern("NSN")
                        .define('N', Items.NETHERITE_BLOCK)
                        .define('S', Items.NETHER_STAR)
                        .define('T', Items.TNT)
                        .define('H', Items.HEAVY_CORE)
                        .unlockedBy(getHasName(Items.NETHER_STAR), has(Items.NETHER_STAR))
                        .save(this.output);

                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.RAW_COB, 2)
                        .requires(Items.CLAY_BALL, 2)
                        .requires(Items.MUD)
                        .requires(ReticulaItems.HEMP_FIBER)
                        .unlockedBy(getHasName(Items.CLAY_BALL), has(Items.CLAY_BALL))
                        .save(this.output);

                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ReticulaBlocks.RAW_COB), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, ReticulaBlocks.COB, 0.1F, 200)
                        .unlockedBy(getHasName(ReticulaBlocks.RAW_COB), has(ReticulaBlocks.RAW_COB))
                        .save(this.output);

                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.COB_BRICKS, 4)
                        .pattern("##")
                        .pattern("##")
                        .define('#', ReticulaBlocks.COB)
                        .unlockedBy(getHasName(ReticulaBlocks.COB), has(ReticulaBlocks.COB))
                        .save(this.output);

                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CLAY_GRAVEL)
                        .requires(Items.CLAY_BALL)
                        .requires(Items.GRAVEL)
                        .unlockedBy(getHasName(Items.CLAY_BALL), has(Items.CLAY_BALL))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.BRICK_FURNACE)
                        .pattern("BBB")
                        .pattern("BFB")
                        .pattern("BBB")
                        .define('B', Items.BRICK)
                        .define('F', ReticulaItems.CLAY_FURNACE)
                        .unlockedBy(getHasName(Items.BRICK), has(Items.BRICK))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.MUD_BRICK_FURNACE)
                        .pattern("BBB")
                        .pattern("BFB")
                        .pattern("BBB")
                        .define('B', Items.MUD_BRICKS)
                        .define('F', ReticulaItems.CLAY_FURNACE)
                        .unlockedBy(getHasName(Items.MUD_BRICKS), has(Items.MUD_BRICKS))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.BRICK_HEATER)
                        .pattern("BBB")
                        .pattern("BCB")
                        .pattern("BBB")
                        .define('B', Items.BRICK)
                        .define('C', Ingredient.of(Items.CAMPFIRE, ReticulaItems.CAMPFIRE_KINDLING))
                        .unlockedBy(getHasName(Items.BRICK), has(Items.BRICK))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.MUD_BRICK_HEATER)
                        .pattern("BBB")
                        .pattern("BCB")
                        .pattern("BBB")
                        .define('B', Items.MUD_BRICKS)
                        .define('C', Ingredient.of(Items.CAMPFIRE, ReticulaItems.CAMPFIRE_KINDLING))
                        .unlockedBy(getHasName(Items.MUD_BRICKS), has(Items.MUD_BRICKS))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.BRICK_DRAIN)
                        .pattern("B B")
                        .pattern("B B")
                        .pattern("B B")
                        .define('B', Items.BRICK)
                        .unlockedBy(getHasName(Items.BRICK), has(Items.BRICK))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.MUD_BRICK_DRAIN)
                        .pattern("B B")
                        .pattern("B B")
                        .pattern("B B")
                        .define('B', Items.MUD_BRICKS)
                        .unlockedBy(getHasName(Items.MUD_BRICKS), has(Items.MUD_BRICKS))
                        .save(this.output);

                SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.BLACKSTONE), RecipeCategory.MISC, CookingBookCategory.MISC, ReticulaItems.CINDER_BRICK, 0.3F, 200)
                        .unlockedBy(getHasName(Items.BLACKSTONE), has(Items.BLACKSTONE))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.CINDER_BRICKS)
                        .pattern("BB")
                        .pattern("BB")
                        .define('B', ReticulaItems.CINDER_BRICK)
                        .unlockedBy(getHasName(ReticulaItems.CINDER_BRICK), has(ReticulaItems.CINDER_BRICK))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.FIRECLAY_SMELTER)
                        .pattern("BIB")
                        .pattern("IFI")
                        .pattern("BIB")
                        .define('B', ReticulaItems.FIRECLAY_BRICK)
                        .define('I', Items.COPPER_INGOT)
                        .define('F', Items.BLAST_FURNACE)
                        .unlockedBy(getHasName(ReticulaItems.FIRECLAY_BRICK), has(ReticulaItems.FIRECLAY_BRICK))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.FIRECLAY_DRAIN)
                        .pattern("B B")
                        .pattern("I I")
                        .pattern("B B")
                        .define('B', ReticulaItems.FIRECLAY_BRICK)
                        .define('I', Items.COPPER_INGOT)
                        .unlockedBy(getHasName(ReticulaItems.FIRECLAY_BRICK), has(ReticulaItems.FIRECLAY_BRICK))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.FIRECLAY_FUEL_TANK)
                        .pattern("BIB")
                        .pattern("IGI")
                        .pattern("BIB")
                        .define('B', ReticulaItems.FIRECLAY_BRICK)
                        .define('I', Items.COPPER_INGOT)
                        .define('G', Items.GLASS)
                        .unlockedBy(getHasName(ReticulaItems.FIRECLAY_BRICK), has(ReticulaItems.FIRECLAY_BRICK))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.COPPER_FLUID_TANK)
                        .pattern("I")
                        .pattern("B")
                        .pattern("I")
                        .define('I', Items.COPPER_INGOT)
                        .define('B', Ingredient.of(Items.BARREL, ReticulaBlocks.OAK_BARREL, ReticulaBlocks.BIRCH_BARREL, ReticulaBlocks.JUNGLE_BARREL, ReticulaBlocks.ACACIA_BARREL,
                                ReticulaBlocks.DARK_OAK_BARREL, ReticulaBlocks.PALE_OAK_BARREL, ReticulaBlocks.MANGROVE_BARREL, ReticulaBlocks.BAMBOO_BARREL,
                                ReticulaBlocks.CHERRY_BARREL, ReticulaBlocks.POPLAR_BARREL, ReticulaBlocks.CRIMSON_BARREL, ReticulaBlocks.WARPED_BARREL))
                        .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_BARREL)
                        .define('P', ReticulaBlocks.HARDWOOD_PLANKS)
                        .define('S', ReticulaBlocks.HARDWOOD_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_PLANKS), has(ReticulaBlocks.HARDWOOD_PLANKS))
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_SLAB), has(ReticulaBlocks.HARDWOOD_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_BARREL)
                        .define('P', ReticulaBlocks.SOFTWOOD_PLANKS)
                        .define('S', ReticulaBlocks.SOFTWOOD_SLAB)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_PLANKS), has(ReticulaBlocks.SOFTWOOD_PLANKS))
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_SLAB), has(ReticulaBlocks.SOFTWOOD_SLAB))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.CASTING_TABLE)
                        .pattern("BBB")
                        .pattern("B B")
                        .pattern("B B")
                        .define('B', Items.COBBLED_DEEPSLATE)
                        .unlockedBy(getHasName(Items.COBBLED_DEEPSLATE), has(Items.COBBLED_DEEPSLATE))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.CASTING_BASIN)
                        .pattern("B B")
                        .pattern("B B")
                        .pattern("BBB")
                        .define('B', Items.COBBLED_DEEPSLATE)
                        .unlockedBy(getHasName(Items.COBBLED_DEEPSLATE), has(Items.COBBLED_DEEPSLATE))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.FAUCET)
                        .pattern("B B")
                        .pattern(" B ")
                        .define('B', Items.COBBLED_DEEPSLATE)
                        .unlockedBy(getHasName(Items.COBBLED_DEEPSLATE), has(Items.COBBLED_DEEPSLATE))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.CASTING_CHANNEL, 4)
                        .pattern("B B")
                        .pattern("BBB")
                        .define('B', Items.COBBLED_DEEPSLATE)
                        .unlockedBy(getHasName(Items.COBBLED_DEEPSLATE), has(Items.COBBLED_DEEPSLATE))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.CINDER_SMELTER)
                        .pattern("CRC")
                        .pattern("SFS")
                        .pattern("CSC")
                        .define('C', ReticulaItems.CINDER_BRICK)
                        .define('S', ReticulaItems.STEEL_INGOT)
                        .define('R', Items.BLAZE_ROD)
                        .define('F', Items.BLAST_FURNACE)
                        .unlockedBy(getHasName(ReticulaItems.CINDER_BRICK), has(ReticulaItems.CINDER_BRICK))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.CINDER_DRAIN)
                        .pattern("C C")
                        .pattern("S S")
                        .pattern("C C")
                        .define('C', ReticulaItems.CINDER_BRICK)
                        .define('S', ReticulaItems.STEEL_INGOT)
                        .unlockedBy(getHasName(ReticulaItems.CINDER_BRICK), has(ReticulaItems.CINDER_BRICK))
                        .save(this.output);

                shaped(RecipeCategory.MISC, ReticulaBlocks.CINDER_FUEL_TANK)
                        .pattern("CSC")
                        .pattern("SGS")
                        .pattern("CSC")
                        .define('C', ReticulaItems.CINDER_BRICK)
                        .define('S', ReticulaItems.STEEL_INGOT)
                        .define('G', Items.GLASS)
                        .unlockedBy(getHasName(ReticulaItems.CINDER_BRICK), has(ReticulaItems.CINDER_BRICK))
                        .save(this.output);


                shapeless(RecipeCategory.MISC, ReticulaItems.FIELD_GUIDE)
                        .requires(ReticulaItems.BARK)
                        .requires(ReticulaItems.BARK)
                        .requires(ReticulaItems.HEMP_STRING)
                        .unlockedBy(getHasName(ReticulaItems.BARK), has(ReticulaItems.BARK))
                        .save(this.output);

                shapeless(RecipeCategory.MISC, ReticulaItems.FORGE_HANDBOOK)
                        .requires(Items.BOOK)
                        .requires(Items.CLAY_BALL)
                        .unlockedBy(getHasName(Items.CLAY_BALL), has(Items.CLAY_BALL))
                        .save(this.output);

                shapeless(RecipeCategory.MISC, ReticulaItems.COOK_BOOK)
                        .requires(Items.BOOK)
                        .requires(Items.BOWL)
                        .unlockedBy(getHasName(Items.BOWL), has(Items.BOWL))
                        .save(this.output);

                shapeless(RecipeCategory.MISC, ReticulaItems.ANGLERS_BESTIARY)
                        .requires(Items.BOOK)
                        .requires(ItemTags.FISHES)
                        .unlockedBy("has_fish", has(ItemTags.FISHES))
                        .save(this.output);

                shapeless(RecipeCategory.MISC, ReticulaBlocks.TOOL_BENCH)
                        .requires(Blocks.CRAFTING_TABLE)
                        .requires(Items.CLAY_BALL)
                        .unlockedBy(getHasName(Items.CLAY_BALL), has(Items.CLAY_BALL))
                        .save(this.output);

                shapeless(RecipeCategory.MISC, ReticulaBlocks.CRAFTING_BENCH)
                        .requires(Blocks.CRAFTING_TABLE)
                        .requires(Blocks.CHEST)
                        .unlockedBy(getHasName(Blocks.CRAFTING_TABLE), has(Blocks.CRAFTING_TABLE))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.XP_TANK)
                        .pattern("OGO")
                        .pattern("GEG")
                        .pattern("OGO")
                        .define('O', Items.OBSIDIAN)
                        .define('G', Items.GLASS)
                        .define('E', Items.EMERALD)
                        .unlockedBy(getHasName(Items.EMERALD), has(Items.EMERALD))
                        .save(this.output);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.ENCHANTING_INFUSER)
                        .pattern("LBL")
                        .pattern("CEC")
                        .pattern("CCC")
                        .define('L', Items.LAPIS_BLOCK)
                        .define('B', Items.BOOK)
                        .define('C', Items.CRYING_OBSIDIAN)
                        .define('E', Items.ENCHANTING_TABLE)
                        .unlockedBy(getHasName(Items.ENCHANTING_TABLE), has(Items.ENCHANTING_TABLE))
                        .save(this.output);

                shapeless(RecipeCategory.MISC, ReticulaItems.SPELL_BOOK)
                        .requires(Items.BOOK)
                        .requires(Items.LAPIS_LAZULI)
                        .requires(Items.FEATHER)
                        .unlockedBy(getHasName(Items.LAPIS_LAZULI), has(Items.LAPIS_LAZULI))
                        .save(this.output);

                shapeless(RecipeCategory.MISC, ReticulaItems.BLANK_TABLET)
                        .requires(Items.SMOOTH_STONE)
                        .requires(Items.LAPIS_LAZULI)
                        .unlockedBy("has_enchanting_tablet", has(TagKey.create(Registries.ITEM, Reticula.id("enchanting_tablets"))))
                        .save(this.output);

                tabletCopy(ReticulaItems.TIDAL_TABLET);
                tabletCopy(ReticulaItems.MARINER_TABLET);
                tabletCopy(ReticulaItems.INFERNAL_TABLET);
                tabletCopy(ReticulaItems.PIGLIN_TABLET);
                tabletCopy(ReticulaItems.DELVER_TABLET);
                tabletCopy(ReticulaItems.DESERT_TABLET);
                tabletCopy(ReticulaItems.JUNGLE_TABLET);
                tabletCopy(ReticulaItems.RAIDER_TABLET);
                tabletCopy(ReticulaItems.MANSION_TABLET);
                tabletCopy(ReticulaItems.FROST_TABLET);
                tabletCopy(ReticulaItems.STRONGHOLD_TABLET);
                tabletCopy(ReticulaItems.SCULK_TABLET);
                tabletCopy(ReticulaItems.TRIAL_TABLET);
                tabletCopy(ReticulaItems.END_TABLET);

                shapeless(RecipeCategory.MISC, ReticulaItems.ENCHANTERS_CODEX)
                        .requires(Items.BOOK)
                        .requires(Items.LAPIS_LAZULI)
                        .requires(Items.AMETHYST_SHARD)
                        .unlockedBy(getHasName(Items.LAPIS_LAZULI), has(Items.LAPIS_LAZULI))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.FLINT_STRIKER)
                        .pattern("F ")
                        .pattern(" F")
                        .define('F', Items.FLINT)
                        .unlockedBy(getHasName(Items.FLINT), has(Items.FLINT))
                        .save(this.output);

                shapeless(RecipeCategory.TOOLS, ReticulaItems.ACORN_PIPE)
                        .requires(ReticulaItems.ACORN)
                        .requires(ReticulaItems.REEDS)
                        .unlockedBy(getHasName(ReticulaItems.ACORN), has(ReticulaItems.ACORN))
                        .save(this.output);

                shaped(RecipeCategory.REDSTONE, ReticulaItems.REDSTONE_STRIKER)
                        .pattern("RG")
                        .pattern("FR")
                        .define('R', Items.REDSTONE)
                        .define('G', Items.GOLD_INGOT)
                        .define('F', Items.FLINT)
                        .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                        .save(this.output);

                shapeless(RecipeCategory.TOOLS, ReticulaItems.LASHING_POTATO)
                        .requires(Items.POISONOUS_POTATO)
                        .requires(Items.TRIPWIRE_HOOK)
                        .requires(Items.STRING)
                        .unlockedBy(getHasName(Items.POISONOUS_POTATO), has(Items.POISONOUS_POTATO))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.GRAPPLING_HOOK)
                        .pattern(" IH")
                        .pattern(" SI")
                        .pattern("S  ")
                        .define('I', Items.IRON_INGOT)
                        .define('H', Items.TRIPWIRE_HOOK)
                        .define('S', Items.STRING)
                        .unlockedBy(getHasName(Items.TRIPWIRE_HOOK), has(Items.TRIPWIRE_HOOK))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.GLIDER)
                        .pattern("CCC")
                        .pattern("SRS")
                        .pattern("L L")
                        .define('C', ReticulaItems.CLOTH)
                        .define('S', Items.STICK)
                        .define('R', ReticulaItems.ROPE)
                        .define('L', Items.LEATHER)
                        .unlockedBy(getHasName(ReticulaItems.CLOTH), has(ReticulaItems.CLOTH))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.RED_SNARE_BALL, 4)
                        .pattern(" S ")
                        .pattern("SPS")
                        .pattern(" S ")
                        .define('S', ReticulaItems.RED_SNAPNUT_SHELL)
                        .define('P', Items.ENDER_PEARL)
                        .group("snare_ball")
                        .unlockedBy(getHasName(ReticulaItems.RED_SNAPNUT_SHELL), has(ReticulaItems.RED_SNAPNUT_SHELL))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.ORANGE_SNARE_BALL, 4)
                        .pattern(" S ")
                        .pattern("SPS")
                        .pattern(" S ")
                        .define('S', ReticulaItems.ORANGE_SNAPNUT_SHELL)
                        .define('P', Items.ENDER_PEARL)
                        .group("snare_ball")
                        .unlockedBy(getHasName(ReticulaItems.ORANGE_SNAPNUT_SHELL), has(ReticulaItems.ORANGE_SNAPNUT_SHELL))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.YELLOW_SNARE_BALL, 4)
                        .pattern(" S ")
                        .pattern("SPS")
                        .pattern(" S ")
                        .define('S', ReticulaItems.YELLOW_SNAPNUT_SHELL)
                        .define('P', Items.ENDER_PEARL)
                        .group("snare_ball")
                        .unlockedBy(getHasName(ReticulaItems.YELLOW_SNAPNUT_SHELL), has(ReticulaItems.YELLOW_SNAPNUT_SHELL))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.GREEN_SNARE_BALL, 4)
                        .pattern(" S ")
                        .pattern("SPS")
                        .pattern(" S ")
                        .define('S', ReticulaItems.GREEN_SNAPNUT_SHELL)
                        .define('P', Items.ENDER_PEARL)
                        .group("snare_ball")
                        .unlockedBy(getHasName(ReticulaItems.GREEN_SNAPNUT_SHELL), has(ReticulaItems.GREEN_SNAPNUT_SHELL))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.BLUE_SNARE_BALL, 4)
                        .pattern(" S ")
                        .pattern("SPS")
                        .pattern(" S ")
                        .define('S', ReticulaItems.BLUE_SNAPNUT_SHELL)
                        .define('P', Items.ENDER_PEARL)
                        .group("snare_ball")
                        .unlockedBy(getHasName(ReticulaItems.BLUE_SNAPNUT_SHELL), has(ReticulaItems.BLUE_SNAPNUT_SHELL))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.INDIGO_SNARE_BALL, 4)
                        .pattern(" S ")
                        .pattern("SPS")
                        .pattern(" S ")
                        .define('S', ReticulaItems.INDIGO_SNAPNUT_SHELL)
                        .define('P', Items.ENDER_PEARL)
                        .group("snare_ball")
                        .unlockedBy(getHasName(ReticulaItems.INDIGO_SNAPNUT_SHELL), has(ReticulaItems.INDIGO_SNAPNUT_SHELL))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.VIOLET_SNARE_BALL, 4)
                        .pattern(" S ")
                        .pattern("SPS")
                        .pattern(" S ")
                        .define('S', ReticulaItems.VIOLET_SNAPNUT_SHELL)
                        .define('P', Items.ENDER_PEARL)
                        .group("snare_ball")
                        .unlockedBy(getHasName(ReticulaItems.VIOLET_SNAPNUT_SHELL), has(ReticulaItems.VIOLET_SNAPNUT_SHELL))
                        .save(this.output);

                shaped(RecipeCategory.TOOLS, ReticulaItems.TOOL_BELT)
                        .pattern("LIL")
                        .pattern("C C")
                        .define('L', Items.LEATHER)
                        .define('I', Items.IRON_INGOT)
                        .define('C', ConventionalItemTags.WOODEN_CHESTS)
                        .unlockedBy(getHasName(Items.LEATHER), has(Items.LEATHER))
                        .save(this.output);

                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MAPLE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', ReticulaBlocks.MAPLE_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.MAPLE_SLAB), has(ReticulaBlocks.MAPLE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MAPLE_SLAB)
                        .requires(ReticulaBlocks.MAPLE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.MAPLE_VERTICAL_SLAB), has(ReticulaBlocks.MAPLE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(ReticulaBlocks.MAPLE_SLAB, ReticulaBlocks.MAPLE_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.OAK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.OAK_SLAB)
                        .unlockedBy(getHasName(Blocks.OAK_SLAB), has(Blocks.OAK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.OAK_SLAB)
                        .requires(ReticulaBlocks.OAK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.OAK_VERTICAL_SLAB), has(ReticulaBlocks.OAK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.OAK_SLAB, ReticulaBlocks.OAK_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SPRUCE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.SPRUCE_SLAB)
                        .unlockedBy(getHasName(Blocks.SPRUCE_SLAB), has(Blocks.SPRUCE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.SPRUCE_SLAB)
                        .requires(ReticulaBlocks.SPRUCE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.SPRUCE_VERTICAL_SLAB), has(ReticulaBlocks.SPRUCE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.SPRUCE_SLAB, ReticulaBlocks.SPRUCE_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BIRCH_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.BIRCH_SLAB)
                        .unlockedBy(getHasName(Blocks.BIRCH_SLAB), has(Blocks.BIRCH_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.BIRCH_SLAB)
                        .requires(ReticulaBlocks.BIRCH_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.BIRCH_VERTICAL_SLAB), has(ReticulaBlocks.BIRCH_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.BIRCH_SLAB, ReticulaBlocks.BIRCH_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.JUNGLE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.JUNGLE_SLAB)
                        .unlockedBy(getHasName(Blocks.JUNGLE_SLAB), has(Blocks.JUNGLE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.JUNGLE_SLAB)
                        .requires(ReticulaBlocks.JUNGLE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.JUNGLE_VERTICAL_SLAB), has(ReticulaBlocks.JUNGLE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.JUNGLE_SLAB, ReticulaBlocks.JUNGLE_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.ACACIA_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.ACACIA_SLAB)
                        .unlockedBy(getHasName(Blocks.ACACIA_SLAB), has(Blocks.ACACIA_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.ACACIA_SLAB)
                        .requires(ReticulaBlocks.ACACIA_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.ACACIA_VERTICAL_SLAB), has(ReticulaBlocks.ACACIA_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.ACACIA_SLAB, ReticulaBlocks.ACACIA_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DARK_OAK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.DARK_OAK_SLAB)
                        .unlockedBy(getHasName(Blocks.DARK_OAK_SLAB), has(Blocks.DARK_OAK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.DARK_OAK_SLAB)
                        .requires(ReticulaBlocks.DARK_OAK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.DARK_OAK_VERTICAL_SLAB), has(ReticulaBlocks.DARK_OAK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.DARK_OAK_SLAB, ReticulaBlocks.DARK_OAK_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MANGROVE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.MANGROVE_SLAB)
                        .unlockedBy(getHasName(Blocks.MANGROVE_SLAB), has(Blocks.MANGROVE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.MANGROVE_SLAB)
                        .requires(ReticulaBlocks.MANGROVE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.MANGROVE_VERTICAL_SLAB), has(ReticulaBlocks.MANGROVE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.MANGROVE_SLAB, ReticulaBlocks.MANGROVE_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CHERRY_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CHERRY_SLAB)
                        .unlockedBy(getHasName(Blocks.CHERRY_SLAB), has(Blocks.CHERRY_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CHERRY_SLAB)
                        .requires(ReticulaBlocks.CHERRY_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.CHERRY_VERTICAL_SLAB), has(ReticulaBlocks.CHERRY_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CHERRY_SLAB, ReticulaBlocks.CHERRY_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PALE_OAK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.PALE_OAK_SLAB)
                        .unlockedBy(getHasName(Blocks.PALE_OAK_SLAB), has(Blocks.PALE_OAK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.PALE_OAK_SLAB)
                        .requires(ReticulaBlocks.PALE_OAK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.PALE_OAK_VERTICAL_SLAB), has(ReticulaBlocks.PALE_OAK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.PALE_OAK_SLAB, ReticulaBlocks.PALE_OAK_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POPLAR_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.POPLAR_SLAB)
                        .unlockedBy(getHasName(Blocks.POPLAR_SLAB), has(Blocks.POPLAR_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.POPLAR_SLAB)
                        .requires(ReticulaBlocks.POPLAR_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.POPLAR_VERTICAL_SLAB), has(ReticulaBlocks.POPLAR_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.POPLAR_SLAB, ReticulaBlocks.POPLAR_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BAMBOO_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.BAMBOO_SLAB)
                        .unlockedBy(getHasName(Blocks.BAMBOO_SLAB), has(Blocks.BAMBOO_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.BAMBOO_SLAB)
                        .requires(ReticulaBlocks.BAMBOO_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.BAMBOO_VERTICAL_SLAB), has(ReticulaBlocks.BAMBOO_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.BAMBOO_SLAB, ReticulaBlocks.BAMBOO_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BAMBOO_MOSAIC_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.BAMBOO_MOSAIC_SLAB)
                        .unlockedBy(getHasName(Blocks.BAMBOO_MOSAIC_SLAB), has(Blocks.BAMBOO_MOSAIC_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.BAMBOO_MOSAIC_SLAB)
                        .requires(ReticulaBlocks.BAMBOO_MOSAIC_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.BAMBOO_MOSAIC_VERTICAL_SLAB), has(ReticulaBlocks.BAMBOO_MOSAIC_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.BAMBOO_MOSAIC_SLAB, ReticulaBlocks.BAMBOO_MOSAIC_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CRIMSON_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CRIMSON_SLAB)
                        .unlockedBy(getHasName(Blocks.CRIMSON_SLAB), has(Blocks.CRIMSON_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CRIMSON_SLAB)
                        .requires(ReticulaBlocks.CRIMSON_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.CRIMSON_VERTICAL_SLAB), has(ReticulaBlocks.CRIMSON_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CRIMSON_SLAB, ReticulaBlocks.CRIMSON_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WARPED_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WARPED_SLAB)
                        .unlockedBy(getHasName(Blocks.WARPED_SLAB), has(Blocks.WARPED_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WARPED_SLAB)
                        .requires(ReticulaBlocks.WARPED_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.WARPED_VERTICAL_SLAB), has(ReticulaBlocks.WARPED_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WARPED_SLAB, ReticulaBlocks.WARPED_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.STONE_SLAB)
                        .unlockedBy(getHasName(Blocks.STONE_SLAB), has(Blocks.STONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.STONE_SLAB)
                        .requires(ReticulaBlocks.STONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.STONE_VERTICAL_SLAB), has(ReticulaBlocks.STONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.STONE_SLAB, ReticulaBlocks.STONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STONE_VERTICAL_SLAB, Blocks.STONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.COBBLESTONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.COBBLESTONE_SLAB)
                        .unlockedBy(getHasName(Blocks.COBBLESTONE_SLAB), has(Blocks.COBBLESTONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.COBBLESTONE_SLAB)
                        .requires(ReticulaBlocks.COBBLESTONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.COBBLESTONE_VERTICAL_SLAB), has(ReticulaBlocks.COBBLESTONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.COBBLESTONE_SLAB, ReticulaBlocks.COBBLESTONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.COBBLESTONE_VERTICAL_SLAB, Blocks.COBBLESTONE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.COBBLESTONE_VERTICAL_SLAB, Blocks.STONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MOSSY_COBBLESTONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.MOSSY_COBBLESTONE_SLAB)
                        .unlockedBy(getHasName(Blocks.MOSSY_COBBLESTONE_SLAB), has(Blocks.MOSSY_COBBLESTONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.MOSSY_COBBLESTONE_SLAB)
                        .requires(ReticulaBlocks.MOSSY_COBBLESTONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.MOSSY_COBBLESTONE_VERTICAL_SLAB), has(ReticulaBlocks.MOSSY_COBBLESTONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.MOSSY_COBBLESTONE_SLAB, ReticulaBlocks.MOSSY_COBBLESTONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MOSSY_COBBLESTONE_VERTICAL_SLAB, Blocks.MOSSY_COBBLESTONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SMOOTH_STONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.SMOOTH_STONE_SLAB)
                        .unlockedBy(getHasName(Blocks.SMOOTH_STONE_SLAB), has(Blocks.SMOOTH_STONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.SMOOTH_STONE_SLAB)
                        .requires(ReticulaBlocks.SMOOTH_STONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.SMOOTH_STONE_VERTICAL_SLAB), has(ReticulaBlocks.SMOOTH_STONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.SMOOTH_STONE_SLAB, ReticulaBlocks.SMOOTH_STONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SMOOTH_STONE_VERTICAL_SLAB, Blocks.SMOOTH_STONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STONE_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.STONE_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.STONE_BRICK_SLAB), has(Blocks.STONE_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.STONE_BRICK_SLAB)
                        .requires(ReticulaBlocks.STONE_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.STONE_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.STONE_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.STONE_BRICK_SLAB, ReticulaBlocks.STONE_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STONE_BRICK_VERTICAL_SLAB, Blocks.STONE_BRICKS, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STONE_BRICK_VERTICAL_SLAB, Blocks.STONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MOSSY_STONE_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.MOSSY_STONE_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.MOSSY_STONE_BRICK_SLAB), has(Blocks.MOSSY_STONE_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.MOSSY_STONE_BRICK_SLAB)
                        .requires(ReticulaBlocks.MOSSY_STONE_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.MOSSY_STONE_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.MOSSY_STONE_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.MOSSY_STONE_BRICK_SLAB, ReticulaBlocks.MOSSY_STONE_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MOSSY_STONE_BRICK_VERTICAL_SLAB, Blocks.MOSSY_STONE_BRICKS, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.GRANITE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.GRANITE_SLAB)
                        .unlockedBy(getHasName(Blocks.GRANITE_SLAB), has(Blocks.GRANITE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.GRANITE_SLAB)
                        .requires(ReticulaBlocks.GRANITE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.GRANITE_VERTICAL_SLAB), has(ReticulaBlocks.GRANITE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.GRANITE_SLAB, ReticulaBlocks.GRANITE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.GRANITE_VERTICAL_SLAB, Blocks.GRANITE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_GRANITE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.POLISHED_GRANITE_SLAB)
                        .unlockedBy(getHasName(Blocks.POLISHED_GRANITE_SLAB), has(Blocks.POLISHED_GRANITE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_GRANITE_SLAB)
                        .requires(ReticulaBlocks.POLISHED_GRANITE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.POLISHED_GRANITE_VERTICAL_SLAB), has(ReticulaBlocks.POLISHED_GRANITE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.POLISHED_GRANITE_SLAB, ReticulaBlocks.POLISHED_GRANITE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_GRANITE_VERTICAL_SLAB, Blocks.GRANITE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_GRANITE_VERTICAL_SLAB, Blocks.POLISHED_GRANITE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DIORITE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.DIORITE_SLAB)
                        .unlockedBy(getHasName(Blocks.DIORITE_SLAB), has(Blocks.DIORITE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.DIORITE_SLAB)
                        .requires(ReticulaBlocks.DIORITE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.DIORITE_VERTICAL_SLAB), has(ReticulaBlocks.DIORITE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.DIORITE_SLAB, ReticulaBlocks.DIORITE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DIORITE_VERTICAL_SLAB, Blocks.DIORITE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_DIORITE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.POLISHED_DIORITE_SLAB)
                        .unlockedBy(getHasName(Blocks.POLISHED_DIORITE_SLAB), has(Blocks.POLISHED_DIORITE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_DIORITE_SLAB)
                        .requires(ReticulaBlocks.POLISHED_DIORITE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.POLISHED_DIORITE_VERTICAL_SLAB), has(ReticulaBlocks.POLISHED_DIORITE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.POLISHED_DIORITE_SLAB, ReticulaBlocks.POLISHED_DIORITE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_DIORITE_VERTICAL_SLAB, Blocks.DIORITE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_DIORITE_VERTICAL_SLAB, Blocks.POLISHED_DIORITE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.ANDESITE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.ANDESITE_SLAB)
                        .unlockedBy(getHasName(Blocks.ANDESITE_SLAB), has(Blocks.ANDESITE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.ANDESITE_SLAB)
                        .requires(ReticulaBlocks.ANDESITE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.ANDESITE_VERTICAL_SLAB), has(ReticulaBlocks.ANDESITE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.ANDESITE_SLAB, ReticulaBlocks.ANDESITE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.ANDESITE_VERTICAL_SLAB, Blocks.ANDESITE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_ANDESITE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.POLISHED_ANDESITE_SLAB)
                        .unlockedBy(getHasName(Blocks.POLISHED_ANDESITE_SLAB), has(Blocks.POLISHED_ANDESITE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_ANDESITE_SLAB)
                        .requires(ReticulaBlocks.POLISHED_ANDESITE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.POLISHED_ANDESITE_VERTICAL_SLAB), has(ReticulaBlocks.POLISHED_ANDESITE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.POLISHED_ANDESITE_SLAB, ReticulaBlocks.POLISHED_ANDESITE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_ANDESITE_VERTICAL_SLAB, Blocks.ANDESITE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_ANDESITE_VERTICAL_SLAB, Blocks.POLISHED_ANDESITE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.COBBLED_DEEPSLATE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.COBBLED_DEEPSLATE_SLAB)
                        .unlockedBy(getHasName(Blocks.COBBLED_DEEPSLATE_SLAB), has(Blocks.COBBLED_DEEPSLATE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.COBBLED_DEEPSLATE_SLAB)
                        .requires(ReticulaBlocks.COBBLED_DEEPSLATE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.COBBLED_DEEPSLATE_VERTICAL_SLAB), has(ReticulaBlocks.COBBLED_DEEPSLATE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.COBBLED_DEEPSLATE_SLAB, ReticulaBlocks.COBBLED_DEEPSLATE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.COBBLED_DEEPSLATE_VERTICAL_SLAB, Blocks.COBBLED_DEEPSLATE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.COBBLED_DEEPSLATE_VERTICAL_SLAB, Blocks.DEEPSLATE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_DEEPSLATE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.POLISHED_DEEPSLATE_SLAB)
                        .unlockedBy(getHasName(Blocks.POLISHED_DEEPSLATE_SLAB), has(Blocks.POLISHED_DEEPSLATE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_DEEPSLATE_SLAB)
                        .requires(ReticulaBlocks.POLISHED_DEEPSLATE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.POLISHED_DEEPSLATE_VERTICAL_SLAB), has(ReticulaBlocks.POLISHED_DEEPSLATE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.POLISHED_DEEPSLATE_SLAB, ReticulaBlocks.POLISHED_DEEPSLATE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_DEEPSLATE_VERTICAL_SLAB, Blocks.COBBLED_DEEPSLATE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_DEEPSLATE_VERTICAL_SLAB, Blocks.DEEPSLATE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_DEEPSLATE_VERTICAL_SLAB, Blocks.POLISHED_DEEPSLATE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DEEPSLATE_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.DEEPSLATE_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.DEEPSLATE_BRICK_SLAB), has(Blocks.DEEPSLATE_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.DEEPSLATE_BRICK_SLAB)
                        .requires(ReticulaBlocks.DEEPSLATE_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.DEEPSLATE_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.DEEPSLATE_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.DEEPSLATE_BRICK_SLAB, ReticulaBlocks.DEEPSLATE_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DEEPSLATE_BRICK_VERTICAL_SLAB, Blocks.COBBLED_DEEPSLATE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DEEPSLATE_BRICK_VERTICAL_SLAB, Blocks.DEEPSLATE_BRICKS, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DEEPSLATE_BRICK_VERTICAL_SLAB, Blocks.DEEPSLATE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DEEPSLATE_BRICK_VERTICAL_SLAB, Blocks.POLISHED_DEEPSLATE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.DEEPSLATE_TILE_SLAB)
                        .unlockedBy(getHasName(Blocks.DEEPSLATE_TILE_SLAB), has(Blocks.DEEPSLATE_TILE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.DEEPSLATE_TILE_SLAB)
                        .requires(ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB), has(ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.DEEPSLATE_TILE_SLAB, ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB, Blocks.COBBLED_DEEPSLATE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB, Blocks.DEEPSLATE_BRICKS, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB, Blocks.DEEPSLATE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB, Blocks.DEEPSLATE_TILES, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB, Blocks.POLISHED_DEEPSLATE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.TUFF_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.TUFF_SLAB)
                        .unlockedBy(getHasName(Blocks.TUFF_SLAB), has(Blocks.TUFF_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.TUFF_SLAB)
                        .requires(ReticulaBlocks.TUFF_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.TUFF_VERTICAL_SLAB), has(ReticulaBlocks.TUFF_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.TUFF_SLAB, ReticulaBlocks.TUFF_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.TUFF_VERTICAL_SLAB, Blocks.TUFF, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_TUFF_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.POLISHED_TUFF_SLAB)
                        .unlockedBy(getHasName(Blocks.POLISHED_TUFF_SLAB), has(Blocks.POLISHED_TUFF_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_TUFF_SLAB)
                        .requires(ReticulaBlocks.POLISHED_TUFF_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.POLISHED_TUFF_VERTICAL_SLAB), has(ReticulaBlocks.POLISHED_TUFF_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.POLISHED_TUFF_SLAB, ReticulaBlocks.POLISHED_TUFF_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_TUFF_VERTICAL_SLAB, Blocks.POLISHED_TUFF, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_TUFF_VERTICAL_SLAB, Blocks.TUFF, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.TUFF_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.TUFF_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.TUFF_BRICK_SLAB), has(Blocks.TUFF_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.TUFF_BRICK_SLAB)
                        .requires(ReticulaBlocks.TUFF_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.TUFF_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.TUFF_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.TUFF_BRICK_SLAB, ReticulaBlocks.TUFF_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.TUFF_BRICK_VERTICAL_SLAB, Blocks.POLISHED_TUFF, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.TUFF_BRICK_VERTICAL_SLAB, Blocks.TUFF_BRICKS, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.TUFF_BRICK_VERTICAL_SLAB, Blocks.TUFF, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.BRICK_SLAB), has(Blocks.BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.BRICK_SLAB)
                        .requires(ReticulaBlocks.BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.BRICK_VERTICAL_SLAB), has(ReticulaBlocks.BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.BRICK_SLAB, ReticulaBlocks.BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BRICK_VERTICAL_SLAB, Blocks.BRICKS, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MUD_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.MUD_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.MUD_BRICK_SLAB), has(Blocks.MUD_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.MUD_BRICK_SLAB)
                        .requires(ReticulaBlocks.MUD_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.MUD_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.MUD_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.MUD_BRICK_SLAB, ReticulaBlocks.MUD_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MUD_BRICK_VERTICAL_SLAB, Blocks.MUD_BRICKS, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.RESIN_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.RESIN_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.RESIN_BRICK_SLAB), has(Blocks.RESIN_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.RESIN_BRICK_SLAB)
                        .requires(ReticulaBlocks.RESIN_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.RESIN_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.RESIN_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.RESIN_BRICK_SLAB, ReticulaBlocks.RESIN_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.RESIN_BRICK_VERTICAL_SLAB, Blocks.RESIN_BRICKS, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SANDSTONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.SANDSTONE_SLAB)
                        .unlockedBy(getHasName(Blocks.SANDSTONE_SLAB), has(Blocks.SANDSTONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.SANDSTONE_SLAB)
                        .requires(ReticulaBlocks.SANDSTONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.SANDSTONE_VERTICAL_SLAB), has(ReticulaBlocks.SANDSTONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.SANDSTONE_SLAB, ReticulaBlocks.SANDSTONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SANDSTONE_VERTICAL_SLAB, Blocks.SANDSTONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SMOOTH_SANDSTONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.SMOOTH_SANDSTONE_SLAB)
                        .unlockedBy(getHasName(Blocks.SMOOTH_SANDSTONE_SLAB), has(Blocks.SMOOTH_SANDSTONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.SMOOTH_SANDSTONE_SLAB)
                        .requires(ReticulaBlocks.SMOOTH_SANDSTONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.SMOOTH_SANDSTONE_VERTICAL_SLAB), has(ReticulaBlocks.SMOOTH_SANDSTONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.SMOOTH_SANDSTONE_SLAB, ReticulaBlocks.SMOOTH_SANDSTONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SMOOTH_SANDSTONE_VERTICAL_SLAB, Blocks.SMOOTH_SANDSTONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CUT_SANDSTONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CUT_SANDSTONE_SLAB)
                        .unlockedBy(getHasName(Blocks.CUT_SANDSTONE_SLAB), has(Blocks.CUT_SANDSTONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_SANDSTONE_SLAB)
                        .requires(ReticulaBlocks.CUT_SANDSTONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.CUT_SANDSTONE_VERTICAL_SLAB), has(ReticulaBlocks.CUT_SANDSTONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CUT_SANDSTONE_SLAB, ReticulaBlocks.CUT_SANDSTONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CUT_SANDSTONE_VERTICAL_SLAB, Blocks.CUT_SANDSTONE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CUT_SANDSTONE_VERTICAL_SLAB, Blocks.SANDSTONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.RED_SANDSTONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.RED_SANDSTONE_SLAB)
                        .unlockedBy(getHasName(Blocks.RED_SANDSTONE_SLAB), has(Blocks.RED_SANDSTONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.RED_SANDSTONE_SLAB)
                        .requires(ReticulaBlocks.RED_SANDSTONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.RED_SANDSTONE_VERTICAL_SLAB), has(ReticulaBlocks.RED_SANDSTONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.RED_SANDSTONE_SLAB, ReticulaBlocks.RED_SANDSTONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.RED_SANDSTONE_VERTICAL_SLAB, Blocks.RED_SANDSTONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SMOOTH_RED_SANDSTONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.SMOOTH_RED_SANDSTONE_SLAB)
                        .unlockedBy(getHasName(Blocks.SMOOTH_RED_SANDSTONE_SLAB), has(Blocks.SMOOTH_RED_SANDSTONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.SMOOTH_RED_SANDSTONE_SLAB)
                        .requires(ReticulaBlocks.SMOOTH_RED_SANDSTONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.SMOOTH_RED_SANDSTONE_VERTICAL_SLAB), has(ReticulaBlocks.SMOOTH_RED_SANDSTONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.SMOOTH_RED_SANDSTONE_SLAB, ReticulaBlocks.SMOOTH_RED_SANDSTONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SMOOTH_RED_SANDSTONE_VERTICAL_SLAB, Blocks.SMOOTH_RED_SANDSTONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CUT_RED_SANDSTONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CUT_RED_SANDSTONE_SLAB)
                        .unlockedBy(getHasName(Blocks.CUT_RED_SANDSTONE_SLAB), has(Blocks.CUT_RED_SANDSTONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_RED_SANDSTONE_SLAB)
                        .requires(ReticulaBlocks.CUT_RED_SANDSTONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.CUT_RED_SANDSTONE_VERTICAL_SLAB), has(ReticulaBlocks.CUT_RED_SANDSTONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CUT_RED_SANDSTONE_SLAB, ReticulaBlocks.CUT_RED_SANDSTONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CUT_RED_SANDSTONE_VERTICAL_SLAB, Blocks.CUT_RED_SANDSTONE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CUT_RED_SANDSTONE_VERTICAL_SLAB, Blocks.RED_SANDSTONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CINNABAR_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CINNABAR_SLAB)
                        .unlockedBy(getHasName(Blocks.CINNABAR_SLAB), has(Blocks.CINNABAR_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CINNABAR_SLAB)
                        .requires(ReticulaBlocks.CINNABAR_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.CINNABAR_VERTICAL_SLAB), has(ReticulaBlocks.CINNABAR_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CINNABAR_SLAB, ReticulaBlocks.CINNABAR_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CINNABAR_VERTICAL_SLAB, Blocks.CINNABAR, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_CINNABAR_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.POLISHED_CINNABAR_SLAB)
                        .unlockedBy(getHasName(Blocks.POLISHED_CINNABAR_SLAB), has(Blocks.POLISHED_CINNABAR_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_CINNABAR_SLAB)
                        .requires(ReticulaBlocks.POLISHED_CINNABAR_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.POLISHED_CINNABAR_VERTICAL_SLAB), has(ReticulaBlocks.POLISHED_CINNABAR_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.POLISHED_CINNABAR_SLAB, ReticulaBlocks.POLISHED_CINNABAR_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_CINNABAR_VERTICAL_SLAB, Blocks.CINNABAR, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_CINNABAR_VERTICAL_SLAB, Blocks.POLISHED_CINNABAR, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CINNABAR_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CINNABAR_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.CINNABAR_BRICK_SLAB), has(Blocks.CINNABAR_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CINNABAR_BRICK_SLAB)
                        .requires(ReticulaBlocks.CINNABAR_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.CINNABAR_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.CINNABAR_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CINNABAR_BRICK_SLAB, ReticulaBlocks.CINNABAR_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CINNABAR_BRICK_VERTICAL_SLAB, Blocks.CINNABAR_BRICKS, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CINNABAR_BRICK_VERTICAL_SLAB, Blocks.CINNABAR, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CINNABAR_BRICK_VERTICAL_SLAB, Blocks.POLISHED_CINNABAR, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SULFUR_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.SULFUR_SLAB)
                        .unlockedBy(getHasName(Blocks.SULFUR_SLAB), has(Blocks.SULFUR_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.SULFUR_SLAB)
                        .requires(ReticulaBlocks.SULFUR_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.SULFUR_VERTICAL_SLAB), has(ReticulaBlocks.SULFUR_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.SULFUR_SLAB, ReticulaBlocks.SULFUR_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SULFUR_VERTICAL_SLAB, Blocks.SULFUR, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_SULFUR_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.POLISHED_SULFUR_SLAB)
                        .unlockedBy(getHasName(Blocks.POLISHED_SULFUR_SLAB), has(Blocks.POLISHED_SULFUR_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_SULFUR_SLAB)
                        .requires(ReticulaBlocks.POLISHED_SULFUR_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.POLISHED_SULFUR_VERTICAL_SLAB), has(ReticulaBlocks.POLISHED_SULFUR_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.POLISHED_SULFUR_SLAB, ReticulaBlocks.POLISHED_SULFUR_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_SULFUR_VERTICAL_SLAB, Blocks.POLISHED_SULFUR, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_SULFUR_VERTICAL_SLAB, Blocks.SULFUR, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SULFUR_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.SULFUR_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.SULFUR_BRICK_SLAB), has(Blocks.SULFUR_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.SULFUR_BRICK_SLAB)
                        .requires(ReticulaBlocks.SULFUR_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.SULFUR_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.SULFUR_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.SULFUR_BRICK_SLAB, ReticulaBlocks.SULFUR_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SULFUR_BRICK_VERTICAL_SLAB, Blocks.POLISHED_SULFUR, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SULFUR_BRICK_VERTICAL_SLAB, Blocks.SULFUR_BRICKS, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SULFUR_BRICK_VERTICAL_SLAB, Blocks.SULFUR, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PRISMARINE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.PRISMARINE_SLAB)
                        .unlockedBy(getHasName(Blocks.PRISMARINE_SLAB), has(Blocks.PRISMARINE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.PRISMARINE_SLAB)
                        .requires(ReticulaBlocks.PRISMARINE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.PRISMARINE_VERTICAL_SLAB), has(ReticulaBlocks.PRISMARINE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.PRISMARINE_SLAB, ReticulaBlocks.PRISMARINE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PRISMARINE_VERTICAL_SLAB, Blocks.PRISMARINE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PRISMARINE_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.PRISMARINE_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.PRISMARINE_BRICK_SLAB), has(Blocks.PRISMARINE_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.PRISMARINE_BRICK_SLAB)
                        .requires(ReticulaBlocks.PRISMARINE_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.PRISMARINE_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.PRISMARINE_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.PRISMARINE_BRICK_SLAB, ReticulaBlocks.PRISMARINE_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PRISMARINE_BRICK_VERTICAL_SLAB, Blocks.PRISMARINE_BRICKS, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DARK_PRISMARINE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.DARK_PRISMARINE_SLAB)
                        .unlockedBy(getHasName(Blocks.DARK_PRISMARINE_SLAB), has(Blocks.DARK_PRISMARINE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.DARK_PRISMARINE_SLAB)
                        .requires(ReticulaBlocks.DARK_PRISMARINE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.DARK_PRISMARINE_VERTICAL_SLAB), has(ReticulaBlocks.DARK_PRISMARINE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.DARK_PRISMARINE_SLAB, ReticulaBlocks.DARK_PRISMARINE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DARK_PRISMARINE_VERTICAL_SLAB, Blocks.DARK_PRISMARINE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.NETHER_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.NETHER_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.NETHER_BRICK_SLAB), has(Blocks.NETHER_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.NETHER_BRICK_SLAB)
                        .requires(ReticulaBlocks.NETHER_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.NETHER_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.NETHER_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.NETHER_BRICK_SLAB, ReticulaBlocks.NETHER_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.NETHER_BRICK_VERTICAL_SLAB, Blocks.NETHER_BRICKS, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.RED_NETHER_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.RED_NETHER_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.RED_NETHER_BRICK_SLAB), has(Blocks.RED_NETHER_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.RED_NETHER_BRICK_SLAB)
                        .requires(ReticulaBlocks.RED_NETHER_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.RED_NETHER_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.RED_NETHER_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.RED_NETHER_BRICK_SLAB, ReticulaBlocks.RED_NETHER_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.RED_NETHER_BRICK_VERTICAL_SLAB, Blocks.RED_NETHER_BRICKS, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BLACKSTONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.BLACKSTONE_SLAB)
                        .unlockedBy(getHasName(Blocks.BLACKSTONE_SLAB), has(Blocks.BLACKSTONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.BLACKSTONE_SLAB)
                        .requires(ReticulaBlocks.BLACKSTONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.BLACKSTONE_VERTICAL_SLAB), has(ReticulaBlocks.BLACKSTONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.BLACKSTONE_SLAB, ReticulaBlocks.BLACKSTONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BLACKSTONE_VERTICAL_SLAB, Blocks.BLACKSTONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_BLACKSTONE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.POLISHED_BLACKSTONE_SLAB)
                        .unlockedBy(getHasName(Blocks.POLISHED_BLACKSTONE_SLAB), has(Blocks.POLISHED_BLACKSTONE_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_BLACKSTONE_SLAB)
                        .requires(ReticulaBlocks.POLISHED_BLACKSTONE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.POLISHED_BLACKSTONE_VERTICAL_SLAB), has(ReticulaBlocks.POLISHED_BLACKSTONE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.POLISHED_BLACKSTONE_SLAB, ReticulaBlocks.POLISHED_BLACKSTONE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_BLACKSTONE_VERTICAL_SLAB, Blocks.BLACKSTONE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_BLACKSTONE_VERTICAL_SLAB, Blocks.POLISHED_BLACKSTONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.POLISHED_BLACKSTONE_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB), has(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB)
                        .requires(ReticulaBlocks.POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, ReticulaBlocks.POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB, Blocks.BLACKSTONE, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB, Blocks.POLISHED_BLACKSTONE_BRICKS, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB, Blocks.POLISHED_BLACKSTONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.END_STONE_BRICK_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.END_STONE_BRICK_SLAB)
                        .unlockedBy(getHasName(Blocks.END_STONE_BRICK_SLAB), has(Blocks.END_STONE_BRICK_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.END_STONE_BRICK_SLAB)
                        .requires(ReticulaBlocks.END_STONE_BRICK_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.END_STONE_BRICK_VERTICAL_SLAB), has(ReticulaBlocks.END_STONE_BRICK_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.END_STONE_BRICK_SLAB, ReticulaBlocks.END_STONE_BRICK_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.END_STONE_BRICK_VERTICAL_SLAB, Blocks.END_STONE_BRICKS, 2);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.END_STONE_BRICK_VERTICAL_SLAB, Blocks.END_STONE, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PURPUR_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.PURPUR_SLAB)
                        .unlockedBy(getHasName(Blocks.PURPUR_SLAB), has(Blocks.PURPUR_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.PURPUR_SLAB)
                        .requires(ReticulaBlocks.PURPUR_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.PURPUR_VERTICAL_SLAB), has(ReticulaBlocks.PURPUR_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.PURPUR_SLAB, ReticulaBlocks.PURPUR_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PURPUR_VERTICAL_SLAB, Blocks.PURPUR_BLOCK, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.QUARTZ_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.QUARTZ_SLAB)
                        .unlockedBy(getHasName(Blocks.QUARTZ_SLAB), has(Blocks.QUARTZ_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.QUARTZ_SLAB)
                        .requires(ReticulaBlocks.QUARTZ_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.QUARTZ_VERTICAL_SLAB), has(ReticulaBlocks.QUARTZ_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.QUARTZ_SLAB, ReticulaBlocks.QUARTZ_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.QUARTZ_VERTICAL_SLAB, Blocks.QUARTZ_BLOCK, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SMOOTH_QUARTZ_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.SMOOTH_QUARTZ_SLAB)
                        .unlockedBy(getHasName(Blocks.SMOOTH_QUARTZ_SLAB), has(Blocks.SMOOTH_QUARTZ_SLAB))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.SMOOTH_QUARTZ_SLAB)
                        .requires(ReticulaBlocks.SMOOTH_QUARTZ_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.SMOOTH_QUARTZ_VERTICAL_SLAB), has(ReticulaBlocks.SMOOTH_QUARTZ_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.SMOOTH_QUARTZ_SLAB, ReticulaBlocks.SMOOTH_QUARTZ_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SMOOTH_QUARTZ_VERTICAL_SLAB, Blocks.SMOOTH_QUARTZ, 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CUT_COPPER_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED))
                        .unlockedBy(getHasName(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED)), has(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED))
                        .requires(ReticulaBlocks.CUT_COPPER_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.CUT_COPPER_VERTICAL_SLAB), has(ReticulaBlocks.CUT_COPPER_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED), ReticulaBlocks.CUT_COPPER_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CUT_COPPER_VERTICAL_SLAB, Blocks.COPPER_BLOCK.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED), 8);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.EXPOSED_CUT_COPPER_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.EXPOSED))
                        .unlockedBy(getHasName(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.EXPOSED)), has(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.EXPOSED)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.EXPOSED))
                        .requires(ReticulaBlocks.EXPOSED_CUT_COPPER_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.EXPOSED_CUT_COPPER_VERTICAL_SLAB), has(ReticulaBlocks.EXPOSED_CUT_COPPER_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.EXPOSED), ReticulaBlocks.EXPOSED_CUT_COPPER_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.EXPOSED_CUT_COPPER_VERTICAL_SLAB, Blocks.COPPER_BLOCK.weathering().pick(WeatheringCopper.WeatherState.EXPOSED), 8);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.EXPOSED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.EXPOSED), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WEATHERED_CUT_COPPER_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.WEATHERED))
                        .unlockedBy(getHasName(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.WEATHERED)), has(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.WEATHERED)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.WEATHERED))
                        .requires(ReticulaBlocks.WEATHERED_CUT_COPPER_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.WEATHERED_CUT_COPPER_VERTICAL_SLAB), has(ReticulaBlocks.WEATHERED_CUT_COPPER_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.WEATHERED), ReticulaBlocks.WEATHERED_CUT_COPPER_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WEATHERED_CUT_COPPER_VERTICAL_SLAB, Blocks.COPPER_BLOCK.weathering().pick(WeatheringCopper.WeatherState.WEATHERED), 8);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WEATHERED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.WEATHERED), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.OXIDIZED_CUT_COPPER_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED))
                        .unlockedBy(getHasName(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED)), has(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED))
                        .requires(ReticulaBlocks.OXIDIZED_CUT_COPPER_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.OXIDIZED_CUT_COPPER_VERTICAL_SLAB), has(ReticulaBlocks.OXIDIZED_CUT_COPPER_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED), ReticulaBlocks.OXIDIZED_CUT_COPPER_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.OXIDIZED_CUT_COPPER_VERTICAL_SLAB, Blocks.COPPER_BLOCK.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED), 8);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.OXIDIZED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_CUT_COPPER_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.UNAFFECTED))
                        .unlockedBy(getHasName(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.UNAFFECTED)), has(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.UNAFFECTED)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.UNAFFECTED))
                        .requires(ReticulaBlocks.WAXED_CUT_COPPER_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.WAXED_CUT_COPPER_VERTICAL_SLAB), has(ReticulaBlocks.WAXED_CUT_COPPER_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.UNAFFECTED), ReticulaBlocks.WAXED_CUT_COPPER_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_CUT_COPPER_VERTICAL_SLAB, Blocks.COPPER_BLOCK.waxed().pick(WeatheringCopper.WeatherState.UNAFFECTED), 8);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.waxed().pick(WeatheringCopper.WeatherState.UNAFFECTED), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.EXPOSED))
                        .unlockedBy(getHasName(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.EXPOSED)), has(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.EXPOSED)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.EXPOSED))
                        .requires(ReticulaBlocks.WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB), has(ReticulaBlocks.WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.EXPOSED), ReticulaBlocks.WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB, Blocks.COPPER_BLOCK.waxed().pick(WeatheringCopper.WeatherState.EXPOSED), 8);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.waxed().pick(WeatheringCopper.WeatherState.EXPOSED), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.WEATHERED))
                        .unlockedBy(getHasName(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.WEATHERED)), has(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.WEATHERED)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.WEATHERED))
                        .requires(ReticulaBlocks.WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB), has(ReticulaBlocks.WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.WEATHERED), ReticulaBlocks.WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB, Blocks.COPPER_BLOCK.waxed().pick(WeatheringCopper.WeatherState.WEATHERED), 8);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.waxed().pick(WeatheringCopper.WeatherState.WEATHERED), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.OXIDIZED))
                        .unlockedBy(getHasName(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.OXIDIZED)), has(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.OXIDIZED)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.OXIDIZED))
                        .requires(ReticulaBlocks.WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB), has(ReticulaBlocks.WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.OXIDIZED), ReticulaBlocks.WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB, Blocks.COPPER_BLOCK.waxed().pick(WeatheringCopper.WeatherState.OXIDIZED), 8);
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.waxed().pick(WeatheringCopper.WeatherState.OXIDIZED), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WHITE_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.WHITE))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.WHITE)), has(Blocks.WOOL_SLAB.pick(DyeColor.WHITE)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.WHITE))
                        .requires(ReticulaBlocks.WHITE_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.WHITE_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.WHITE_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.WHITE), ReticulaBlocks.WHITE_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.ORANGE_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.ORANGE))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.ORANGE)), has(Blocks.WOOL_SLAB.pick(DyeColor.ORANGE)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.ORANGE))
                        .requires(ReticulaBlocks.ORANGE_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.ORANGE_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.ORANGE_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.ORANGE), ReticulaBlocks.ORANGE_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MAGENTA_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.MAGENTA))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.MAGENTA)), has(Blocks.WOOL_SLAB.pick(DyeColor.MAGENTA)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.MAGENTA))
                        .requires(ReticulaBlocks.MAGENTA_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.MAGENTA_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.MAGENTA_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.MAGENTA), ReticulaBlocks.MAGENTA_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.LIGHT_BLUE_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_BLUE))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_BLUE)), has(Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_BLUE)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_BLUE))
                        .requires(ReticulaBlocks.LIGHT_BLUE_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.LIGHT_BLUE_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.LIGHT_BLUE_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_BLUE), ReticulaBlocks.LIGHT_BLUE_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.YELLOW_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.YELLOW))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.YELLOW)), has(Blocks.WOOL_SLAB.pick(DyeColor.YELLOW)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.YELLOW))
                        .requires(ReticulaBlocks.YELLOW_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.YELLOW_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.YELLOW_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.YELLOW), ReticulaBlocks.YELLOW_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.LIME_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.LIME))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.LIME)), has(Blocks.WOOL_SLAB.pick(DyeColor.LIME)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.LIME))
                        .requires(ReticulaBlocks.LIME_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.LIME_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.LIME_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.LIME), ReticulaBlocks.LIME_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PINK_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.PINK))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.PINK)), has(Blocks.WOOL_SLAB.pick(DyeColor.PINK)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.PINK))
                        .requires(ReticulaBlocks.PINK_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.PINK_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.PINK_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.PINK), ReticulaBlocks.PINK_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.GRAY_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.GRAY))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.GRAY)), has(Blocks.WOOL_SLAB.pick(DyeColor.GRAY)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.GRAY))
                        .requires(ReticulaBlocks.GRAY_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.GRAY_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.GRAY_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.GRAY), ReticulaBlocks.GRAY_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.LIGHT_GRAY_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_GRAY))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_GRAY)), has(Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_GRAY)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_GRAY))
                        .requires(ReticulaBlocks.LIGHT_GRAY_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.LIGHT_GRAY_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.LIGHT_GRAY_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_GRAY), ReticulaBlocks.LIGHT_GRAY_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CYAN_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.CYAN))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.CYAN)), has(Blocks.WOOL_SLAB.pick(DyeColor.CYAN)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.CYAN))
                        .requires(ReticulaBlocks.CYAN_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.CYAN_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.CYAN_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.CYAN), ReticulaBlocks.CYAN_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PURPLE_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.PURPLE))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.PURPLE)), has(Blocks.WOOL_SLAB.pick(DyeColor.PURPLE)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.PURPLE))
                        .requires(ReticulaBlocks.PURPLE_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.PURPLE_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.PURPLE_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.PURPLE), ReticulaBlocks.PURPLE_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BLUE_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.BLUE))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.BLUE)), has(Blocks.WOOL_SLAB.pick(DyeColor.BLUE)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.BLUE))
                        .requires(ReticulaBlocks.BLUE_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.BLUE_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.BLUE_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.BLUE), ReticulaBlocks.BLUE_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BROWN_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.BROWN))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.BROWN)), has(Blocks.WOOL_SLAB.pick(DyeColor.BROWN)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.BROWN))
                        .requires(ReticulaBlocks.BROWN_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.BROWN_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.BROWN_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.BROWN), ReticulaBlocks.BROWN_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.GREEN_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.GREEN))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.GREEN)), has(Blocks.WOOL_SLAB.pick(DyeColor.GREEN)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.GREEN))
                        .requires(ReticulaBlocks.GREEN_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.GREEN_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.GREEN_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.GREEN), ReticulaBlocks.GREEN_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.RED_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.RED))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.RED)), has(Blocks.WOOL_SLAB.pick(DyeColor.RED)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.RED))
                        .requires(ReticulaBlocks.RED_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.RED_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.RED_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.RED), ReticulaBlocks.RED_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BLACK_WOOL_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.WOOL_SLAB.pick(DyeColor.BLACK))
                        .unlockedBy(getHasName(Blocks.WOOL_SLAB.pick(DyeColor.BLACK)), has(Blocks.WOOL_SLAB.pick(DyeColor.BLACK)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL_SLAB.pick(DyeColor.BLACK))
                        .requires(ReticulaBlocks.BLACK_WOOL_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.BLACK_WOOL_VERTICAL_SLAB), has(ReticulaBlocks.BLACK_WOOL_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.WOOL_SLAB.pick(DyeColor.BLACK), ReticulaBlocks.BLACK_WOOL_VERTICAL_SLAB));
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WHITE_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.WHITE))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.WHITE)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.WHITE)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.WHITE))
                        .requires(ReticulaBlocks.WHITE_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.WHITE_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.WHITE_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.WHITE), ReticulaBlocks.WHITE_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WHITE_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.WHITE), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.ORANGE_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.ORANGE))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.ORANGE)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.ORANGE)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.ORANGE))
                        .requires(ReticulaBlocks.ORANGE_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.ORANGE_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.ORANGE_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.ORANGE), ReticulaBlocks.ORANGE_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.ORANGE_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.ORANGE), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MAGENTA_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.MAGENTA))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.MAGENTA)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.MAGENTA)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.MAGENTA))
                        .requires(ReticulaBlocks.MAGENTA_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.MAGENTA_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.MAGENTA_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.MAGENTA), ReticulaBlocks.MAGENTA_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MAGENTA_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.MAGENTA), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.LIGHT_BLUE_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_BLUE))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_BLUE)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_BLUE)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_BLUE))
                        .requires(ReticulaBlocks.LIGHT_BLUE_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.LIGHT_BLUE_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.LIGHT_BLUE_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_BLUE), ReticulaBlocks.LIGHT_BLUE_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.LIGHT_BLUE_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.LIGHT_BLUE), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.YELLOW_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.YELLOW))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.YELLOW)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.YELLOW)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.YELLOW))
                        .requires(ReticulaBlocks.YELLOW_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.YELLOW_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.YELLOW_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.YELLOW), ReticulaBlocks.YELLOW_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.YELLOW_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.YELLOW), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.LIME_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.LIME))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.LIME)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.LIME)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.LIME))
                        .requires(ReticulaBlocks.LIME_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.LIME_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.LIME_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.LIME), ReticulaBlocks.LIME_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.LIME_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.LIME), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PINK_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.PINK))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.PINK)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.PINK)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.PINK))
                        .requires(ReticulaBlocks.PINK_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.PINK_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.PINK_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.PINK), ReticulaBlocks.PINK_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PINK_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.PINK), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.GRAY_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.GRAY))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.GRAY)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.GRAY)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.GRAY))
                        .requires(ReticulaBlocks.GRAY_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.GRAY_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.GRAY_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.GRAY), ReticulaBlocks.GRAY_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.GRAY_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.GRAY), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.LIGHT_GRAY_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_GRAY))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_GRAY)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_GRAY)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_GRAY))
                        .requires(ReticulaBlocks.LIGHT_GRAY_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.LIGHT_GRAY_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.LIGHT_GRAY_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_GRAY), ReticulaBlocks.LIGHT_GRAY_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.LIGHT_GRAY_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.LIGHT_GRAY), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CYAN_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.CYAN))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.CYAN)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.CYAN)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.CYAN))
                        .requires(ReticulaBlocks.CYAN_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.CYAN_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.CYAN_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.CYAN), ReticulaBlocks.CYAN_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CYAN_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.CYAN), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PURPLE_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.PURPLE))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.PURPLE)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.PURPLE)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.PURPLE))
                        .requires(ReticulaBlocks.PURPLE_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.PURPLE_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.PURPLE_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.PURPLE), ReticulaBlocks.PURPLE_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PURPLE_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.PURPLE), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BLUE_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.BLUE))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.BLUE)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.BLUE)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.BLUE))
                        .requires(ReticulaBlocks.BLUE_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.BLUE_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.BLUE_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.BLUE), ReticulaBlocks.BLUE_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BLUE_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.BLUE), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BROWN_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.BROWN))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.BROWN)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.BROWN)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.BROWN))
                        .requires(ReticulaBlocks.BROWN_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.BROWN_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.BROWN_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.BROWN), ReticulaBlocks.BROWN_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BROWN_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.BROWN), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.GREEN_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.GREEN))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.GREEN)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.GREEN)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.GREEN))
                        .requires(ReticulaBlocks.GREEN_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.GREEN_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.GREEN_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.GREEN), ReticulaBlocks.GREEN_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.GREEN_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.GREEN), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.RED_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.RED))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.RED)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.RED)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.RED))
                        .requires(ReticulaBlocks.RED_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.RED_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.RED_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.RED), ReticulaBlocks.RED_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.RED_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.RED), 2);
                shaped(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BLACK_CONCRETE_VERTICAL_SLAB, 3)
                        .pattern("#")
                        .pattern("#")
                        .pattern("#")
                        .define('#', Blocks.CONCRETE_SLAB.pick(DyeColor.BLACK))
                        .unlockedBy(getHasName(Blocks.CONCRETE_SLAB.pick(DyeColor.BLACK)), has(Blocks.CONCRETE_SLAB.pick(DyeColor.BLACK)))
                        .save(this.output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.CONCRETE_SLAB.pick(DyeColor.BLACK))
                        .requires(ReticulaBlocks.BLACK_CONCRETE_VERTICAL_SLAB)
                        .unlockedBy(getHasName(ReticulaBlocks.BLACK_CONCRETE_VERTICAL_SLAB), has(ReticulaBlocks.BLACK_CONCRETE_VERTICAL_SLAB))
                        .save(this.output, getConversionRecipeName(Blocks.CONCRETE_SLAB.pick(DyeColor.BLACK), ReticulaBlocks.BLACK_CONCRETE_VERTICAL_SLAB));
                stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BLACK_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.BLACK), 2);

                stairBuilder(ReticulaBlocks.OAK_LOG_STAIRS, Ingredient.of(Blocks.OAK_LOG))
                        .unlockedBy(getHasName(Blocks.OAK_LOG), has(Blocks.OAK_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.OAK_LOG_SLAB, Blocks.OAK_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.OAK_LOG_WALL, Ingredient.of(Blocks.OAK_LOG))
                        .unlockedBy(getHasName(Blocks.OAK_LOG), has(Blocks.OAK_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_OAK_LOG_STAIRS, Ingredient.of(Blocks.STRIPPED_OAK_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_OAK_LOG), has(Blocks.STRIPPED_OAK_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_OAK_LOG_SLAB, Blocks.STRIPPED_OAK_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_OAK_LOG_WALL, Ingredient.of(Blocks.STRIPPED_OAK_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_OAK_LOG), has(Blocks.STRIPPED_OAK_LOG))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.OAK_WALL, Ingredient.of(Blocks.OAK_SLAB))
                        .unlockedBy(getHasName(Blocks.OAK_SLAB), has(Blocks.OAK_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.SPRUCE_LOG_STAIRS, Ingredient.of(Blocks.SPRUCE_LOG))
                        .unlockedBy(getHasName(Blocks.SPRUCE_LOG), has(Blocks.SPRUCE_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SPRUCE_LOG_SLAB, Blocks.SPRUCE_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.SPRUCE_LOG_WALL, Ingredient.of(Blocks.SPRUCE_LOG))
                        .unlockedBy(getHasName(Blocks.SPRUCE_LOG), has(Blocks.SPRUCE_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_SPRUCE_LOG_STAIRS, Ingredient.of(Blocks.STRIPPED_SPRUCE_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_SPRUCE_LOG), has(Blocks.STRIPPED_SPRUCE_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_SPRUCE_LOG_SLAB, Blocks.STRIPPED_SPRUCE_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_SPRUCE_LOG_WALL, Ingredient.of(Blocks.STRIPPED_SPRUCE_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_SPRUCE_LOG), has(Blocks.STRIPPED_SPRUCE_LOG))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.SPRUCE_WALL, Ingredient.of(Blocks.SPRUCE_SLAB))
                        .unlockedBy(getHasName(Blocks.SPRUCE_SLAB), has(Blocks.SPRUCE_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.BIRCH_LOG_STAIRS, Ingredient.of(Blocks.BIRCH_LOG))
                        .unlockedBy(getHasName(Blocks.BIRCH_LOG), has(Blocks.BIRCH_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BIRCH_LOG_SLAB, Blocks.BIRCH_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.BIRCH_LOG_WALL, Ingredient.of(Blocks.BIRCH_LOG))
                        .unlockedBy(getHasName(Blocks.BIRCH_LOG), has(Blocks.BIRCH_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_BIRCH_LOG_STAIRS, Ingredient.of(Blocks.STRIPPED_BIRCH_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_BIRCH_LOG), has(Blocks.STRIPPED_BIRCH_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_BIRCH_LOG_SLAB, Blocks.STRIPPED_BIRCH_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_BIRCH_LOG_WALL, Ingredient.of(Blocks.STRIPPED_BIRCH_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_BIRCH_LOG), has(Blocks.STRIPPED_BIRCH_LOG))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.BIRCH_WALL, Ingredient.of(Blocks.BIRCH_SLAB))
                        .unlockedBy(getHasName(Blocks.BIRCH_SLAB), has(Blocks.BIRCH_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.JUNGLE_LOG_STAIRS, Ingredient.of(Blocks.JUNGLE_LOG))
                        .unlockedBy(getHasName(Blocks.JUNGLE_LOG), has(Blocks.JUNGLE_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.JUNGLE_LOG_SLAB, Blocks.JUNGLE_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_LOG_WALL, Ingredient.of(Blocks.JUNGLE_LOG))
                        .unlockedBy(getHasName(Blocks.JUNGLE_LOG), has(Blocks.JUNGLE_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_JUNGLE_LOG_STAIRS, Ingredient.of(Blocks.STRIPPED_JUNGLE_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_JUNGLE_LOG), has(Blocks.STRIPPED_JUNGLE_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_JUNGLE_LOG_SLAB, Blocks.STRIPPED_JUNGLE_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_JUNGLE_LOG_WALL, Ingredient.of(Blocks.STRIPPED_JUNGLE_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_JUNGLE_LOG), has(Blocks.STRIPPED_JUNGLE_LOG))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_WALL, Ingredient.of(Blocks.JUNGLE_SLAB))
                        .unlockedBy(getHasName(Blocks.JUNGLE_SLAB), has(Blocks.JUNGLE_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.ACACIA_LOG_STAIRS, Ingredient.of(Blocks.ACACIA_LOG))
                        .unlockedBy(getHasName(Blocks.ACACIA_LOG), has(Blocks.ACACIA_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.ACACIA_LOG_SLAB, Blocks.ACACIA_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_LOG_WALL, Ingredient.of(Blocks.ACACIA_LOG))
                        .unlockedBy(getHasName(Blocks.ACACIA_LOG), has(Blocks.ACACIA_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_ACACIA_LOG_STAIRS, Ingredient.of(Blocks.STRIPPED_ACACIA_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_ACACIA_LOG), has(Blocks.STRIPPED_ACACIA_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_ACACIA_LOG_SLAB, Blocks.STRIPPED_ACACIA_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_ACACIA_LOG_WALL, Ingredient.of(Blocks.STRIPPED_ACACIA_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_ACACIA_LOG), has(Blocks.STRIPPED_ACACIA_LOG))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_WALL, Ingredient.of(Blocks.ACACIA_SLAB))
                        .unlockedBy(getHasName(Blocks.ACACIA_SLAB), has(Blocks.ACACIA_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.CHERRY_LOG_STAIRS, Ingredient.of(Blocks.CHERRY_LOG))
                        .unlockedBy(getHasName(Blocks.CHERRY_LOG), has(Blocks.CHERRY_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CHERRY_LOG_SLAB, Blocks.CHERRY_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_LOG_WALL, Ingredient.of(Blocks.CHERRY_LOG))
                        .unlockedBy(getHasName(Blocks.CHERRY_LOG), has(Blocks.CHERRY_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_CHERRY_LOG_STAIRS, Ingredient.of(Blocks.STRIPPED_CHERRY_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_CHERRY_LOG), has(Blocks.STRIPPED_CHERRY_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_CHERRY_LOG_SLAB, Blocks.STRIPPED_CHERRY_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_CHERRY_LOG_WALL, Ingredient.of(Blocks.STRIPPED_CHERRY_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_CHERRY_LOG), has(Blocks.STRIPPED_CHERRY_LOG))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_WALL, Ingredient.of(Blocks.CHERRY_SLAB))
                        .unlockedBy(getHasName(Blocks.CHERRY_SLAB), has(Blocks.CHERRY_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.DARK_OAK_LOG_STAIRS, Ingredient.of(Blocks.DARK_OAK_LOG))
                        .unlockedBy(getHasName(Blocks.DARK_OAK_LOG), has(Blocks.DARK_OAK_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.DARK_OAK_LOG_SLAB, Blocks.DARK_OAK_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.DARK_OAK_LOG_WALL, Ingredient.of(Blocks.DARK_OAK_LOG))
                        .unlockedBy(getHasName(Blocks.DARK_OAK_LOG), has(Blocks.DARK_OAK_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_DARK_OAK_LOG_STAIRS, Ingredient.of(Blocks.STRIPPED_DARK_OAK_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_DARK_OAK_LOG), has(Blocks.STRIPPED_DARK_OAK_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_DARK_OAK_LOG_SLAB, Blocks.STRIPPED_DARK_OAK_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_DARK_OAK_LOG_WALL, Ingredient.of(Blocks.STRIPPED_DARK_OAK_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_DARK_OAK_LOG), has(Blocks.STRIPPED_DARK_OAK_LOG))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.DARK_OAK_WALL, Ingredient.of(Blocks.DARK_OAK_SLAB))
                        .unlockedBy(getHasName(Blocks.DARK_OAK_SLAB), has(Blocks.DARK_OAK_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.PALE_OAK_LOG_STAIRS, Ingredient.of(Blocks.PALE_OAK_LOG))
                        .unlockedBy(getHasName(Blocks.PALE_OAK_LOG), has(Blocks.PALE_OAK_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.PALE_OAK_LOG_SLAB, Blocks.PALE_OAK_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_LOG_WALL, Ingredient.of(Blocks.PALE_OAK_LOG))
                        .unlockedBy(getHasName(Blocks.PALE_OAK_LOG), has(Blocks.PALE_OAK_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_PALE_OAK_LOG_STAIRS, Ingredient.of(Blocks.STRIPPED_PALE_OAK_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_PALE_OAK_LOG), has(Blocks.STRIPPED_PALE_OAK_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_PALE_OAK_LOG_SLAB, Blocks.STRIPPED_PALE_OAK_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_PALE_OAK_LOG_WALL, Ingredient.of(Blocks.STRIPPED_PALE_OAK_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_PALE_OAK_LOG), has(Blocks.STRIPPED_PALE_OAK_LOG))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_WALL, Ingredient.of(Blocks.PALE_OAK_SLAB))
                        .unlockedBy(getHasName(Blocks.PALE_OAK_SLAB), has(Blocks.PALE_OAK_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.MANGROVE_LOG_STAIRS, Ingredient.of(Blocks.MANGROVE_LOG))
                        .unlockedBy(getHasName(Blocks.MANGROVE_LOG), has(Blocks.MANGROVE_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MANGROVE_LOG_SLAB, Blocks.MANGROVE_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_LOG_WALL, Ingredient.of(Blocks.MANGROVE_LOG))
                        .unlockedBy(getHasName(Blocks.MANGROVE_LOG), has(Blocks.MANGROVE_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_MANGROVE_LOG_STAIRS, Ingredient.of(Blocks.STRIPPED_MANGROVE_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_MANGROVE_LOG), has(Blocks.STRIPPED_MANGROVE_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_MANGROVE_LOG_SLAB, Blocks.STRIPPED_MANGROVE_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_MANGROVE_LOG_WALL, Ingredient.of(Blocks.STRIPPED_MANGROVE_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_MANGROVE_LOG), has(Blocks.STRIPPED_MANGROVE_LOG))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_WALL, Ingredient.of(Blocks.MANGROVE_SLAB))
                        .unlockedBy(getHasName(Blocks.MANGROVE_SLAB), has(Blocks.MANGROVE_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.POPLAR_LOG_STAIRS, Ingredient.of(Blocks.POPLAR_LOG))
                        .unlockedBy(getHasName(Blocks.POPLAR_LOG), has(Blocks.POPLAR_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.POPLAR_LOG_SLAB, Blocks.POPLAR_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.POPLAR_LOG_WALL, Ingredient.of(Blocks.POPLAR_LOG))
                        .unlockedBy(getHasName(Blocks.POPLAR_LOG), has(Blocks.POPLAR_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_POPLAR_LOG_STAIRS, Ingredient.of(Blocks.STRIPPED_POPLAR_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_POPLAR_LOG), has(Blocks.STRIPPED_POPLAR_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_POPLAR_LOG_SLAB, Blocks.STRIPPED_POPLAR_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_POPLAR_LOG_WALL, Ingredient.of(Blocks.STRIPPED_POPLAR_LOG))
                        .unlockedBy(getHasName(Blocks.STRIPPED_POPLAR_LOG), has(Blocks.STRIPPED_POPLAR_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.HARDWOOD_LOG_STAIRS, Ingredient.of(ReticulaBlocks.HARDWOOD_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_LOG), has(ReticulaBlocks.HARDWOOD_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.HARDWOOD_LOG_SLAB, ReticulaBlocks.HARDWOOD_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_LOG_WALL, Ingredient.of(ReticulaBlocks.HARDWOOD_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_LOG), has(ReticulaBlocks.HARDWOOD_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_HARDWOOD_LOG_STAIRS, Ingredient.of(ReticulaBlocks.STRIPPED_HARDWOOD_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_HARDWOOD_LOG), has(ReticulaBlocks.STRIPPED_HARDWOOD_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_HARDWOOD_LOG_SLAB, ReticulaBlocks.STRIPPED_HARDWOOD_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_HARDWOOD_LOG_WALL, Ingredient.of(ReticulaBlocks.STRIPPED_HARDWOOD_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_HARDWOOD_LOG), has(ReticulaBlocks.STRIPPED_HARDWOOD_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.SOFTWOOD_LOG_STAIRS, Ingredient.of(ReticulaBlocks.SOFTWOOD_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_LOG), has(ReticulaBlocks.SOFTWOOD_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.SOFTWOOD_LOG_SLAB, ReticulaBlocks.SOFTWOOD_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_LOG_WALL, Ingredient.of(ReticulaBlocks.SOFTWOOD_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_LOG), has(ReticulaBlocks.SOFTWOOD_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_STAIRS, Ingredient.of(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG), has(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_SLAB, ReticulaBlocks.STRIPPED_SOFTWOOD_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_WALL, Ingredient.of(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG), has(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.POPLAR_WALL, Ingredient.of(Blocks.POPLAR_SLAB))
                        .unlockedBy(getHasName(Blocks.POPLAR_SLAB), has(Blocks.POPLAR_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.MAPLE_LOG_STAIRS, Ingredient.of(ReticulaBlocks.MAPLE_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.MAPLE_LOG), has(ReticulaBlocks.MAPLE_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.MAPLE_LOG_SLAB, ReticulaBlocks.MAPLE_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.MAPLE_LOG_WALL, Ingredient.of(ReticulaBlocks.MAPLE_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.MAPLE_LOG), has(ReticulaBlocks.MAPLE_LOG))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_MAPLE_LOG_STAIRS, Ingredient.of(ReticulaBlocks.STRIPPED_MAPLE_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_MAPLE_LOG), has(ReticulaBlocks.STRIPPED_MAPLE_LOG))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_MAPLE_LOG_SLAB, ReticulaBlocks.STRIPPED_MAPLE_LOG);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_MAPLE_LOG_WALL, Ingredient.of(ReticulaBlocks.STRIPPED_MAPLE_LOG))
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_MAPLE_LOG), has(ReticulaBlocks.STRIPPED_MAPLE_LOG))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.MAPLE_WALL, Ingredient.of(ReticulaBlocks.MAPLE_SLAB))
                        .unlockedBy(getHasName(ReticulaBlocks.MAPLE_SLAB), has(ReticulaBlocks.MAPLE_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.BAMBOO_BLOCK_STAIRS, Ingredient.of(Blocks.BAMBOO_BLOCK))
                        .unlockedBy(getHasName(Blocks.BAMBOO_BLOCK), has(Blocks.BAMBOO_BLOCK))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.BAMBOO_BLOCK_SLAB, Blocks.BAMBOO_BLOCK);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.BAMBOO_BLOCK_WALL, Ingredient.of(Blocks.BAMBOO_BLOCK))
                        .unlockedBy(getHasName(Blocks.BAMBOO_BLOCK), has(Blocks.BAMBOO_BLOCK))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_STAIRS, Ingredient.of(Blocks.STRIPPED_BAMBOO_BLOCK))
                        .unlockedBy(getHasName(Blocks.STRIPPED_BAMBOO_BLOCK), has(Blocks.STRIPPED_BAMBOO_BLOCK))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_SLAB, Blocks.STRIPPED_BAMBOO_BLOCK);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_WALL, Ingredient.of(Blocks.STRIPPED_BAMBOO_BLOCK))
                        .unlockedBy(getHasName(Blocks.STRIPPED_BAMBOO_BLOCK), has(Blocks.STRIPPED_BAMBOO_BLOCK))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.BAMBOO_WALL, Ingredient.of(Blocks.BAMBOO_SLAB))
                        .unlockedBy(getHasName(Blocks.BAMBOO_SLAB), has(Blocks.BAMBOO_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.CRIMSON_STEM_STAIRS, Ingredient.of(Blocks.CRIMSON_STEM))
                        .unlockedBy(getHasName(Blocks.CRIMSON_STEM), has(Blocks.CRIMSON_STEM))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.CRIMSON_STEM_SLAB, Blocks.CRIMSON_STEM);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_STEM_WALL, Ingredient.of(Blocks.CRIMSON_STEM))
                        .unlockedBy(getHasName(Blocks.CRIMSON_STEM), has(Blocks.CRIMSON_STEM))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_CRIMSON_STEM_STAIRS, Ingredient.of(Blocks.STRIPPED_CRIMSON_STEM))
                        .unlockedBy(getHasName(Blocks.STRIPPED_CRIMSON_STEM), has(Blocks.STRIPPED_CRIMSON_STEM))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_CRIMSON_STEM_SLAB, Blocks.STRIPPED_CRIMSON_STEM);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_CRIMSON_STEM_WALL, Ingredient.of(Blocks.STRIPPED_CRIMSON_STEM))
                        .unlockedBy(getHasName(Blocks.STRIPPED_CRIMSON_STEM), has(Blocks.STRIPPED_CRIMSON_STEM))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_WALL, Ingredient.of(Blocks.CRIMSON_SLAB))
                        .unlockedBy(getHasName(Blocks.CRIMSON_SLAB), has(Blocks.CRIMSON_SLAB))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.WARPED_STEM_STAIRS, Ingredient.of(Blocks.WARPED_STEM))
                        .unlockedBy(getHasName(Blocks.WARPED_STEM), has(Blocks.WARPED_STEM))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.WARPED_STEM_SLAB, Blocks.WARPED_STEM);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_STEM_WALL, Ingredient.of(Blocks.WARPED_STEM))
                        .unlockedBy(getHasName(Blocks.WARPED_STEM), has(Blocks.WARPED_STEM))
                        .save(this.output);
                stairBuilder(ReticulaBlocks.STRIPPED_WARPED_STEM_STAIRS, Ingredient.of(Blocks.STRIPPED_WARPED_STEM))
                        .unlockedBy(getHasName(Blocks.STRIPPED_WARPED_STEM), has(Blocks.STRIPPED_WARPED_STEM))
                        .save(this.output);
                slab(RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STRIPPED_WARPED_STEM_SLAB, Blocks.STRIPPED_WARPED_STEM);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_WARPED_STEM_WALL, Ingredient.of(Blocks.STRIPPED_WARPED_STEM))
                        .unlockedBy(getHasName(Blocks.STRIPPED_WARPED_STEM), has(Blocks.STRIPPED_WARPED_STEM))
                        .save(this.output);
                wallBuilder(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_WALL, Ingredient.of(Blocks.WARPED_SLAB))
                        .unlockedBy(getHasName(Blocks.WARPED_SLAB), has(Blocks.WARPED_SLAB))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.OAK_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.OAK_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.OAK_LOG), has(Blocks.OAK_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_OAK_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_OAK_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_OAK_LOG), has(Blocks.STRIPPED_OAK_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SPRUCE_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.SPRUCE_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.SPRUCE_LOG), has(Blocks.SPRUCE_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_SPRUCE_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_SPRUCE_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_SPRUCE_LOG), has(Blocks.STRIPPED_SPRUCE_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.BIRCH_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.BIRCH_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.BIRCH_LOG), has(Blocks.BIRCH_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_BIRCH_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_BIRCH_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_BIRCH_LOG), has(Blocks.STRIPPED_BIRCH_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.JUNGLE_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.JUNGLE_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.JUNGLE_LOG), has(Blocks.JUNGLE_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_JUNGLE_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_JUNGLE_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_JUNGLE_LOG), has(Blocks.STRIPPED_JUNGLE_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.ACACIA_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.ACACIA_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.ACACIA_LOG), has(Blocks.ACACIA_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_ACACIA_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_ACACIA_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_ACACIA_LOG), has(Blocks.STRIPPED_ACACIA_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CHERRY_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.CHERRY_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.CHERRY_LOG), has(Blocks.CHERRY_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_CHERRY_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_CHERRY_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_CHERRY_LOG), has(Blocks.STRIPPED_CHERRY_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.DARK_OAK_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.DARK_OAK_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.DARK_OAK_LOG), has(Blocks.DARK_OAK_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_DARK_OAK_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_DARK_OAK_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_DARK_OAK_LOG), has(Blocks.STRIPPED_DARK_OAK_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.PALE_OAK_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.PALE_OAK_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.PALE_OAK_LOG), has(Blocks.PALE_OAK_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_PALE_OAK_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_PALE_OAK_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_PALE_OAK_LOG), has(Blocks.STRIPPED_PALE_OAK_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.MANGROVE_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.MANGROVE_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.MANGROVE_LOG), has(Blocks.MANGROVE_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_MANGROVE_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_MANGROVE_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_MANGROVE_LOG), has(Blocks.STRIPPED_MANGROVE_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.POPLAR_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.POPLAR_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.POPLAR_LOG), has(Blocks.POPLAR_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_POPLAR_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_POPLAR_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_POPLAR_LOG), has(Blocks.STRIPPED_POPLAR_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.CRIMSON_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.CRIMSON_STEM)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.CRIMSON_STEM), has(Blocks.CRIMSON_STEM))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_CRIMSON_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_CRIMSON_STEM)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_CRIMSON_STEM), has(Blocks.STRIPPED_CRIMSON_STEM))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.WARPED_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.WARPED_STEM)
                        .group("stump")
                        .unlockedBy(getHasName(Blocks.WARPED_STEM), has(Blocks.WARPED_STEM))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_WARPED_STUMP, 3)
                        .pattern("##")
                        .define('#', Blocks.STRIPPED_WARPED_STEM)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(Blocks.STRIPPED_WARPED_STEM), has(Blocks.STRIPPED_WARPED_STEM))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.HARDWOOD_STUMP, 3)
                        .pattern("##")
                        .define('#', ReticulaBlocks.HARDWOOD_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(ReticulaBlocks.HARDWOOD_LOG), has(ReticulaBlocks.HARDWOOD_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_HARDWOOD_STUMP, 3)
                        .pattern("##")
                        .define('#', ReticulaBlocks.STRIPPED_HARDWOOD_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_HARDWOOD_LOG), has(ReticulaBlocks.STRIPPED_HARDWOOD_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SOFTWOOD_STUMP, 3)
                        .pattern("##")
                        .define('#', ReticulaBlocks.SOFTWOOD_LOG)
                        .group("stump")
                        .unlockedBy(getHasName(ReticulaBlocks.SOFTWOOD_LOG), has(ReticulaBlocks.SOFTWOOD_LOG))
                        .save(this.output);
                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.STRIPPED_SOFTWOOD_STUMP, 3)
                        .pattern("##")
                        .define('#', ReticulaBlocks.STRIPPED_SOFTWOOD_LOG)
                        .group("stripped_stump")
                        .unlockedBy(getHasName(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG), has(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG))
                        .save(this.output);

                castingTable("copper_ingot", Ingredient.of(ReticulaItems.INGOT_CLAY_MOLD, ReticulaItems.INGOT_FIRECLAY_MOLD, ReticulaItems.INGOT_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.INGOT.castAmount(),
                        new ItemStackTemplate(Items.COPPER_INGOT));
                castingTable("copper_nugget", Ingredient.of(ReticulaItems.NUGGET_CLAY_MOLD, ReticulaItems.NUGGET_FIRECLAY_MOLD, ReticulaItems.NUGGET_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.NUGGET.castAmount(),
                        new ItemStackTemplate(Items.COPPER_NUGGET));
                castingTable("copper_pickaxe_head", Ingredient.of(ReticulaItems.PICKAXE_HEAD_CLAY_MOLD, ReticulaItems.PICKAXE_HEAD_FIRECLAY_MOLD, ReticulaItems.PICKAXE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.PICKAXE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_PICKAXE_HEAD));
                castingTable("copper_axe_head", Ingredient.of(ReticulaItems.AXE_HEAD_CLAY_MOLD, ReticulaItems.AXE_HEAD_FIRECLAY_MOLD, ReticulaItems.AXE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.AXE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_AXE_HEAD));
                castingTable("copper_shovel_head", Ingredient.of(ReticulaItems.SHOVEL_HEAD_CLAY_MOLD, ReticulaItems.SHOVEL_HEAD_FIRECLAY_MOLD, ReticulaItems.SHOVEL_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.SHOVEL_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_SHOVEL_HEAD));
                castingTable("copper_hoe_head", Ingredient.of(ReticulaItems.HOE_HEAD_CLAY_MOLD, ReticulaItems.HOE_HEAD_FIRECLAY_MOLD, ReticulaItems.HOE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.HOE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_HOE_HEAD));
                castingTable("copper_sword_blade", Ingredient.of(ReticulaItems.SWORD_BLADE_CLAY_MOLD, ReticulaItems.SWORD_BLADE_FIRECLAY_MOLD, ReticulaItems.SWORD_BLADE_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.SWORD_BLADE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_SWORD_BLADE));
                castingTable("copper_sword_guard", Ingredient.of(ReticulaItems.SWORD_GUARD_CLAY_MOLD, ReticulaItems.SWORD_GUARD_FIRECLAY_MOLD, ReticulaItems.SWORD_GUARD_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.SWORD_GUARD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_SWORD_GUARD));
                castingTable("copper_spear_head", Ingredient.of(ReticulaItems.SPEAR_HEAD_CLAY_MOLD, ReticulaItems.SPEAR_HEAD_FIRECLAY_MOLD, ReticulaItems.SPEAR_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.SPEAR_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_SPEAR_HEAD));
                castingTable("copper_knife_blade", Ingredient.of(ReticulaItems.KNIFE_BLADE_CLAY_MOLD, ReticulaItems.KNIFE_BLADE_FIRECLAY_MOLD, ReticulaItems.KNIFE_BLADE_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.KNIFE_BLADE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_KNIFE_BLADE));
                castingTable("copper_helm", Ingredient.of(ReticulaItems.HELMET_PLATE_CLAY_MOLD, ReticulaItems.HELMET_PLATE_FIRECLAY_MOLD, ReticulaItems.HELMET_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.HELMET_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_HELM));
                castingTable("copper_chest_plating", Ingredient.of(ReticulaItems.CHESTPLATE_PLATE_CLAY_MOLD, ReticulaItems.CHESTPLATE_PLATE_FIRECLAY_MOLD, ReticulaItems.CHESTPLATE_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.CHESTPLATE_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_CHEST_PLATING));
                castingTable("copper_greaves", Ingredient.of(ReticulaItems.LEGGINGS_PLATE_CLAY_MOLD, ReticulaItems.LEGGINGS_PLATE_FIRECLAY_MOLD, ReticulaItems.LEGGINGS_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.LEGGINGS_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_GREAVES));
                castingTable("copper_sabatons", Ingredient.of(ReticulaItems.BOOTS_PLATE_CLAY_MOLD, ReticulaItems.BOOTS_PLATE_FIRECLAY_MOLD, ReticulaItems.BOOTS_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.COPPER, ForgePartShape.BOOTS_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.COPPER_SABATONS));
                castingTable("gold_ingot", Ingredient.of(ReticulaItems.INGOT_CLAY_MOLD, ReticulaItems.INGOT_FIRECLAY_MOLD, ReticulaItems.INGOT_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.INGOT.castAmount(),
                        new ItemStackTemplate(Items.GOLD_INGOT));
                castingTable("gold_nugget", Ingredient.of(ReticulaItems.NUGGET_CLAY_MOLD, ReticulaItems.NUGGET_FIRECLAY_MOLD, ReticulaItems.NUGGET_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.NUGGET.castAmount(),
                        new ItemStackTemplate(Items.GOLD_NUGGET));
                castingTable("golden_pickaxe_head", Ingredient.of(ReticulaItems.PICKAXE_HEAD_CLAY_MOLD, ReticulaItems.PICKAXE_HEAD_FIRECLAY_MOLD, ReticulaItems.PICKAXE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.PICKAXE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_PICKAXE_HEAD));
                castingTable("golden_axe_head", Ingredient.of(ReticulaItems.AXE_HEAD_CLAY_MOLD, ReticulaItems.AXE_HEAD_FIRECLAY_MOLD, ReticulaItems.AXE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.AXE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_AXE_HEAD));
                castingTable("golden_shovel_head", Ingredient.of(ReticulaItems.SHOVEL_HEAD_CLAY_MOLD, ReticulaItems.SHOVEL_HEAD_FIRECLAY_MOLD, ReticulaItems.SHOVEL_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.SHOVEL_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_SHOVEL_HEAD));
                castingTable("golden_hoe_head", Ingredient.of(ReticulaItems.HOE_HEAD_CLAY_MOLD, ReticulaItems.HOE_HEAD_FIRECLAY_MOLD, ReticulaItems.HOE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.HOE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_HOE_HEAD));
                castingTable("golden_sword_blade", Ingredient.of(ReticulaItems.SWORD_BLADE_CLAY_MOLD, ReticulaItems.SWORD_BLADE_FIRECLAY_MOLD, ReticulaItems.SWORD_BLADE_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.SWORD_BLADE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_SWORD_BLADE));
                castingTable("golden_sword_guard", Ingredient.of(ReticulaItems.SWORD_GUARD_CLAY_MOLD, ReticulaItems.SWORD_GUARD_FIRECLAY_MOLD, ReticulaItems.SWORD_GUARD_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.SWORD_GUARD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_SWORD_GUARD));
                castingTable("golden_spear_head", Ingredient.of(ReticulaItems.SPEAR_HEAD_CLAY_MOLD, ReticulaItems.SPEAR_HEAD_FIRECLAY_MOLD, ReticulaItems.SPEAR_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.SPEAR_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_SPEAR_HEAD));
                castingTable("golden_knife_blade", Ingredient.of(ReticulaItems.KNIFE_BLADE_CLAY_MOLD, ReticulaItems.KNIFE_BLADE_FIRECLAY_MOLD, ReticulaItems.KNIFE_BLADE_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.KNIFE_BLADE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_KNIFE_BLADE));
                castingTable("golden_helm", Ingredient.of(ReticulaItems.HELMET_PLATE_CLAY_MOLD, ReticulaItems.HELMET_PLATE_FIRECLAY_MOLD, ReticulaItems.HELMET_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.HELMET_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_HELM));
                castingTable("golden_chest_plating", Ingredient.of(ReticulaItems.CHESTPLATE_PLATE_CLAY_MOLD, ReticulaItems.CHESTPLATE_PLATE_FIRECLAY_MOLD, ReticulaItems.CHESTPLATE_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.CHESTPLATE_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_CHEST_PLATING));
                castingTable("golden_greaves", Ingredient.of(ReticulaItems.LEGGINGS_PLATE_CLAY_MOLD, ReticulaItems.LEGGINGS_PLATE_FIRECLAY_MOLD, ReticulaItems.LEGGINGS_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.LEGGINGS_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_GREAVES));
                castingTable("golden_sabatons", Ingredient.of(ReticulaItems.BOOTS_PLATE_CLAY_MOLD, ReticulaItems.BOOTS_PLATE_FIRECLAY_MOLD, ReticulaItems.BOOTS_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.BOOTS_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_SABATONS));
                castingTable("iron_ingot", Ingredient.of(ReticulaItems.INGOT_FIRECLAY_MOLD, ReticulaItems.INGOT_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.INGOT.castAmount(),
                        new ItemStackTemplate(Items.IRON_INGOT));
                castingTable("iron_nugget", Ingredient.of(ReticulaItems.NUGGET_FIRECLAY_MOLD, ReticulaItems.NUGGET_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.NUGGET.castAmount(),
                        new ItemStackTemplate(Items.IRON_NUGGET));
                castingTable("iron_pickaxe_head", Ingredient.of(ReticulaItems.PICKAXE_HEAD_FIRECLAY_MOLD, ReticulaItems.PICKAXE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.PICKAXE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_PICKAXE_HEAD));
                castingTable("iron_axe_head", Ingredient.of(ReticulaItems.AXE_HEAD_FIRECLAY_MOLD, ReticulaItems.AXE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.AXE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_AXE_HEAD));
                castingTable("iron_shovel_head", Ingredient.of(ReticulaItems.SHOVEL_HEAD_FIRECLAY_MOLD, ReticulaItems.SHOVEL_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.SHOVEL_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_SHOVEL_HEAD));
                castingTable("iron_hoe_head", Ingredient.of(ReticulaItems.HOE_HEAD_FIRECLAY_MOLD, ReticulaItems.HOE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.HOE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_HOE_HEAD));
                castingTable("iron_sword_blade", Ingredient.of(ReticulaItems.SWORD_BLADE_FIRECLAY_MOLD, ReticulaItems.SWORD_BLADE_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.SWORD_BLADE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_SWORD_BLADE));
                castingTable("iron_sword_guard", Ingredient.of(ReticulaItems.SWORD_GUARD_FIRECLAY_MOLD, ReticulaItems.SWORD_GUARD_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.SWORD_GUARD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_SWORD_GUARD));
                castingTable("iron_spear_head", Ingredient.of(ReticulaItems.SPEAR_HEAD_FIRECLAY_MOLD, ReticulaItems.SPEAR_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.SPEAR_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_SPEAR_HEAD));
                castingTable("iron_knife_blade", Ingredient.of(ReticulaItems.KNIFE_BLADE_FIRECLAY_MOLD, ReticulaItems.KNIFE_BLADE_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.KNIFE_BLADE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_KNIFE_BLADE));
                castingTable("iron_helm", Ingredient.of(ReticulaItems.HELMET_PLATE_FIRECLAY_MOLD, ReticulaItems.HELMET_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.HELMET_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_HELM));
                castingTable("iron_chest_plating", Ingredient.of(ReticulaItems.CHESTPLATE_PLATE_FIRECLAY_MOLD, ReticulaItems.CHESTPLATE_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.CHESTPLATE_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_CHEST_PLATING));
                castingTable("iron_greaves", Ingredient.of(ReticulaItems.LEGGINGS_PLATE_FIRECLAY_MOLD, ReticulaItems.LEGGINGS_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.LEGGINGS_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_GREAVES));
                castingTable("iron_sabatons", Ingredient.of(ReticulaItems.BOOTS_PLATE_FIRECLAY_MOLD, ReticulaItems.BOOTS_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.BOOTS_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_SABATONS));
                castingTable("steel_ingot", Ingredient.of(ReticulaItems.INGOT_FIRECLAY_MOLD, ReticulaItems.INGOT_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.INGOT.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_INGOT));
                castingTable("steel_pickaxe_head", Ingredient.of(ReticulaItems.PICKAXE_HEAD_FIRECLAY_MOLD, ReticulaItems.PICKAXE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.PICKAXE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_PICKAXE_HEAD));
                castingTable("steel_axe_head", Ingredient.of(ReticulaItems.AXE_HEAD_FIRECLAY_MOLD, ReticulaItems.AXE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.AXE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_AXE_HEAD));
                castingTable("steel_shovel_head", Ingredient.of(ReticulaItems.SHOVEL_HEAD_FIRECLAY_MOLD, ReticulaItems.SHOVEL_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.SHOVEL_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_SHOVEL_HEAD));
                castingTable("steel_hoe_head", Ingredient.of(ReticulaItems.HOE_HEAD_FIRECLAY_MOLD, ReticulaItems.HOE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.HOE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_HOE_HEAD));
                castingTable("steel_sword_blade", Ingredient.of(ReticulaItems.SWORD_BLADE_FIRECLAY_MOLD, ReticulaItems.SWORD_BLADE_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.SWORD_BLADE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_SWORD_BLADE));
                castingTable("steel_sword_guard", Ingredient.of(ReticulaItems.SWORD_GUARD_FIRECLAY_MOLD, ReticulaItems.SWORD_GUARD_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.SWORD_GUARD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_SWORD_GUARD));
                castingTable("steel_spear_head", Ingredient.of(ReticulaItems.SPEAR_HEAD_FIRECLAY_MOLD, ReticulaItems.SPEAR_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.SPEAR_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_SPEAR_HEAD));
                castingTable("steel_knife_blade", Ingredient.of(ReticulaItems.KNIFE_BLADE_FIRECLAY_MOLD, ReticulaItems.KNIFE_BLADE_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.KNIFE_BLADE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_KNIFE_BLADE));
                castingTable("steel_helm", Ingredient.of(ReticulaItems.HELMET_PLATE_FIRECLAY_MOLD, ReticulaItems.HELMET_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.HELMET_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_HELM));
                castingTable("steel_chest_plating", Ingredient.of(ReticulaItems.CHESTPLATE_PLATE_FIRECLAY_MOLD, ReticulaItems.CHESTPLATE_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.CHESTPLATE_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_CHEST_PLATING));
                castingTable("steel_greaves", Ingredient.of(ReticulaItems.LEGGINGS_PLATE_FIRECLAY_MOLD, ReticulaItems.LEGGINGS_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.LEGGINGS_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_GREAVES));
                castingTable("steel_sabatons", Ingredient.of(ReticulaItems.BOOTS_PLATE_FIRECLAY_MOLD, ReticulaItems.BOOTS_PLATE_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.BOOTS_PLATE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_SABATONS));
                castingTableKeepingComponents("steel_pickaxe_from_iron", Ingredient.of(Items.IRON_PICKAXE), MoltenMetal.STEEL, 90,
                        new ItemStackTemplate(ReticulaItems.STEEL_PICKAXE));
                castingTableKeepingComponents("steel_axe_from_iron", Ingredient.of(Items.IRON_AXE), MoltenMetal.STEEL, 90,
                        new ItemStackTemplate(ReticulaItems.STEEL_AXE));
                castingTableKeepingComponents("steel_shovel_from_iron", Ingredient.of(Items.IRON_SHOVEL), MoltenMetal.STEEL, 90,
                        new ItemStackTemplate(ReticulaItems.STEEL_SHOVEL));
                castingTableKeepingComponents("steel_hoe_from_iron", Ingredient.of(Items.IRON_HOE), MoltenMetal.STEEL, 90,
                        new ItemStackTemplate(ReticulaItems.STEEL_HOE));
                castingTableKeepingComponents("steel_sword_from_iron", Ingredient.of(Items.IRON_SWORD), MoltenMetal.STEEL, 90,
                        new ItemStackTemplate(ReticulaItems.STEEL_SWORD));
                castingTableKeepingComponents("steel_spear_from_iron", Ingredient.of(Items.IRON_SPEAR), MoltenMetal.STEEL, 90,
                        new ItemStackTemplate(ReticulaItems.STEEL_SPEAR));
                castingTableKeepingComponents("steel_knife_from_iron", Ingredient.of(ReticulaItems.IRON_KNIFE), MoltenMetal.STEEL, 90,
                        new ItemStackTemplate(ReticulaItems.STEEL_KNIFE));
                castingTableKeepingComponents("steel_helmet_from_iron", Ingredient.of(Items.IRON_HELMET), MoltenMetal.STEEL, 180,
                        new ItemStackTemplate(ReticulaItems.STEEL_HELMET));
                castingTableKeepingComponents("steel_chestplate_from_iron", Ingredient.of(Items.IRON_CHESTPLATE), MoltenMetal.STEEL, 360,
                        new ItemStackTemplate(ReticulaItems.STEEL_CHESTPLATE));
                castingTableKeepingComponents("steel_leggings_from_iron", Ingredient.of(Items.IRON_LEGGINGS), MoltenMetal.STEEL, 270,
                        new ItemStackTemplate(ReticulaItems.STEEL_LEGGINGS));
                castingTableKeepingComponents("steel_boots_from_iron", Ingredient.of(Items.IRON_BOOTS), MoltenMetal.STEEL, 180,
                        new ItemStackTemplate(ReticulaItems.STEEL_BOOTS));
                castingTableKeepingComponents("steel_hammer_from_iron", Ingredient.of(ReticulaItems.IRON_HAMMER), MoltenMetal.STEEL, 180,
                        new ItemStackTemplate(ReticulaItems.STEEL_HAMMER));
                castingTableKeepingComponents("steel_dolabra_from_iron", Ingredient.of(ReticulaItems.IRON_DOLABRA), MoltenMetal.STEEL, 180,
                        new ItemStackTemplate(ReticulaItems.STEEL_DOLABRA));
                castingTable("netherite_ingot", Ingredient.of(ReticulaItems.INGOT_NETHERITE_SCRAP_MOLD), MoltenMetal.NETHERITE, ForgePartShape.INGOT.castAmount(),
                        new ItemStackTemplate(Items.NETHERITE_INGOT));
                castingTable("netherite_pickaxe_head", Ingredient.of(ReticulaItems.PICKAXE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.NETHERITE, ForgePartShape.PICKAXE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.NETHERITE_PICKAXE_HEAD));
                castingTable("netherite_axe_head", Ingredient.of(ReticulaItems.AXE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.NETHERITE, ForgePartShape.AXE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.NETHERITE_AXE_HEAD));
                castingTable("netherite_shovel_head", Ingredient.of(ReticulaItems.SHOVEL_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.NETHERITE, ForgePartShape.SHOVEL_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.NETHERITE_SHOVEL_HEAD));
                castingTable("netherite_hoe_head", Ingredient.of(ReticulaItems.HOE_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.NETHERITE, ForgePartShape.HOE_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.NETHERITE_HOE_HEAD));
                castingTable("netherite_sword_blade", Ingredient.of(ReticulaItems.SWORD_BLADE_NETHERITE_SCRAP_MOLD), MoltenMetal.NETHERITE, ForgePartShape.SWORD_BLADE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.NETHERITE_SWORD_BLADE));
                castingTable("netherite_sword_guard", Ingredient.of(ReticulaItems.SWORD_GUARD_NETHERITE_SCRAP_MOLD), MoltenMetal.NETHERITE, ForgePartShape.SWORD_GUARD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.NETHERITE_SWORD_GUARD));
                castingTable("netherite_spear_head", Ingredient.of(ReticulaItems.SPEAR_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.NETHERITE, ForgePartShape.SPEAR_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.NETHERITE_SPEAR_HEAD));
                castingTable("netherite_knife_blade", Ingredient.of(ReticulaItems.KNIFE_BLADE_NETHERITE_SCRAP_MOLD), MoltenMetal.NETHERITE, ForgePartShape.KNIFE_BLADE.castAmount(),
                        new ItemStackTemplate(ReticulaItems.NETHERITE_KNIFE_BLADE));
                castingTable("netherite_scrap", Ingredient.of(ReticulaItems.INGOT_NETHERITE_SCRAP_MOLD), MoltenMetal.DEBRIS, ForgePartShape.INGOT.castAmount(),
                        new ItemStackTemplate(Items.NETHERITE_SCRAP));
                castingTable("molten_copper_bucket", Ingredient.of(Items.BUCKET), MoltenMetal.COPPER, MoltenMetal.BUCKET,
                        new ItemStackTemplate(ReticulaItems.MOLTEN_COPPER_BUCKET), 1);
                castingTable("molten_gold_bucket", Ingredient.of(Items.BUCKET), MoltenMetal.GOLD, MoltenMetal.BUCKET,
                        new ItemStackTemplate(ReticulaItems.MOLTEN_GOLD_BUCKET), 1);
                castingTable("molten_iron_bucket", Ingredient.of(Items.BUCKET), MoltenMetal.IRON, MoltenMetal.BUCKET,
                        new ItemStackTemplate(ReticulaItems.MOLTEN_IRON_BUCKET), 1);
                castingTable("molten_debris_bucket", Ingredient.of(Items.BUCKET), MoltenMetal.DEBRIS, MoltenMetal.BUCKET,
                        new ItemStackTemplate(ReticulaItems.MOLTEN_DEBRIS_BUCKET), 1);
                castingTable("molten_netherite_bucket", Ingredient.of(Items.BUCKET), MoltenMetal.NETHERITE, MoltenMetal.BUCKET,
                        new ItemStackTemplate(ReticulaItems.MOLTEN_NETHERITE_BUCKET), 1);
                castingTable("molten_steel_bucket", Ingredient.of(Items.BUCKET), MoltenMetal.STEEL, MoltenMetal.BUCKET,
                        new ItemStackTemplate(ReticulaItems.MOLTEN_STEEL_BUCKET), 1);
                castingTable("molten_glass_bucket", Ingredient.of(Items.BUCKET), MoltenMetal.GLASS, MoltenMetal.BUCKET,
                        new ItemStackTemplate(ReticulaItems.MOLTEN_GLASS_BUCKET), 1);
                castingTable("golden_carrot", Ingredient.of(Items.CARROT), MoltenMetal.GOLD, MoltenMetal.NUGGET * 2, new ItemStackTemplate(Items.GOLDEN_CARROT));
                castingTable("glistering_melon_slice", Ingredient.of(Items.MELON_SLICE), MoltenMetal.GOLD, MoltenMetal.NUGGET * 2, new ItemStackTemplate(Items.GLISTERING_MELON_SLICE));
                castingTable("golden_apple", Ingredient.of(Items.APPLE), MoltenMetal.GOLD, MoltenMetal.INGOT * 2, new ItemStackTemplate(Items.GOLDEN_APPLE));
                bareCastingTable("glass_pane", MoltenMetal.GLASS, MoltenMetal.GLASS_PANE, new ItemStackTemplate(Items.GLASS_PANE));
                castingTable("glass_bottle", Ingredient.of(ReticulaItems.BOTTLE_CLAY_MOLD, ReticulaItems.BOTTLE_FIRECLAY_MOLD, ReticulaItems.BOTTLE_NETHERITE_SCRAP_MOLD), MoltenMetal.GLASS, ForgePartShape.BOTTLE.castAmount(),
                        new ItemStackTemplate(Items.GLASS_BOTTLE));
                castingTable("reinforced_glass", Ingredient.of(Items.IRON_BARS), MoltenMetal.GLASS, MoltenMetal.GLASS_BLOCK, new ItemStackTemplate(ReticulaItems.REINFORCED_GLASS));
                castingTable("white_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.WHITE)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.WHITE), 8));
                castingTable("orange_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.ORANGE)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.ORANGE), 8));
                castingTable("magenta_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.MAGENTA)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.MAGENTA), 8));
                castingTable("light_blue_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.LIGHT_BLUE)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.LIGHT_BLUE), 8));
                castingTable("yellow_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.YELLOW)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.YELLOW), 8));
                castingTable("lime_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.LIME)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.LIME), 8));
                castingTable("pink_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.PINK)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.PINK), 8));
                castingTable("gray_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.GRAY)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.GRAY), 8));
                castingTable("light_gray_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.LIGHT_GRAY)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.LIGHT_GRAY), 8));
                castingTable("cyan_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.CYAN)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.CYAN), 8));
                castingTable("purple_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.PURPLE)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.PURPLE), 8));
                castingTable("blue_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.BLUE)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.BLUE), 8));
                castingTable("brown_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.BROWN)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.BROWN), 8));
                castingTable("green_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.GREEN)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.GREEN), 8));
                castingTable("red_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.RED)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.RED), 8));
                castingTable("black_stained_glass_pane", Ingredient.of(Items.DYE.pick(DyeColor.BLACK)), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE * 8,
                        new ItemStackTemplate(Items.STAINED_GLASS_PANE.pick(DyeColor.BLACK), 8));
                castingBasin("glass", MoltenMetal.GLASS, MoltenMetal.GLASS_BLOCK, new ItemStackTemplate(Items.GLASS));
                castingBasin("copper_block", MoltenMetal.COPPER, MoltenMetal.BLOCK, new ItemStackTemplate(Items.COPPER_BLOCK.weathering().unaffected()));
                castingBasin("gold_block", MoltenMetal.GOLD, MoltenMetal.BLOCK, new ItemStackTemplate(Items.GOLD_BLOCK));
                castingBasin("iron_block", MoltenMetal.IRON, MoltenMetal.BLOCK, new ItemStackTemplate(Items.IRON_BLOCK));
                castingBasin("netherite_block", MoltenMetal.NETHERITE, MoltenMetal.BLOCK, new ItemStackTemplate(Items.NETHERITE_BLOCK));
                castingBasin("steel_block", MoltenMetal.STEEL, MoltenMetal.BLOCK, new ItemStackTemplate(ReticulaItems.STEEL_BLOCK));
                castingTable("pickaxe_head_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_PICKAXE_HEAD, ReticulaItems.IRON_PICKAXE_HEAD, ReticulaItems.GOLDEN_PICKAXE_HEAD, ReticulaItems.NETHERITE_PICKAXE_HEAD, ReticulaItems.STEEL_PICKAXE_HEAD), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.PICKAXE_HEAD_NETHERITE_SCRAP_MOLD));
                castingTable("axe_head_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_AXE_HEAD, ReticulaItems.IRON_AXE_HEAD, ReticulaItems.GOLDEN_AXE_HEAD, ReticulaItems.NETHERITE_AXE_HEAD, ReticulaItems.STEEL_AXE_HEAD), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.AXE_HEAD_NETHERITE_SCRAP_MOLD));
                castingTable("shovel_head_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_SHOVEL_HEAD, ReticulaItems.IRON_SHOVEL_HEAD, ReticulaItems.GOLDEN_SHOVEL_HEAD, ReticulaItems.NETHERITE_SHOVEL_HEAD, ReticulaItems.STEEL_SHOVEL_HEAD), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.SHOVEL_HEAD_NETHERITE_SCRAP_MOLD));
                castingTable("hoe_head_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_HOE_HEAD, ReticulaItems.IRON_HOE_HEAD, ReticulaItems.GOLDEN_HOE_HEAD, ReticulaItems.NETHERITE_HOE_HEAD, ReticulaItems.STEEL_HOE_HEAD), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.HOE_HEAD_NETHERITE_SCRAP_MOLD));
                castingTable("sword_blade_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_SWORD_BLADE, ReticulaItems.IRON_SWORD_BLADE, ReticulaItems.GOLDEN_SWORD_BLADE, ReticulaItems.NETHERITE_SWORD_BLADE, ReticulaItems.STEEL_SWORD_BLADE), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.SWORD_BLADE_NETHERITE_SCRAP_MOLD));
                castingTable("sword_guard_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_SWORD_GUARD, ReticulaItems.IRON_SWORD_GUARD, ReticulaItems.GOLDEN_SWORD_GUARD, ReticulaItems.NETHERITE_SWORD_GUARD, ReticulaItems.STEEL_SWORD_GUARD), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.SWORD_GUARD_NETHERITE_SCRAP_MOLD));
                castingTable("spear_head_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_SPEAR_HEAD, ReticulaItems.IRON_SPEAR_HEAD, ReticulaItems.GOLDEN_SPEAR_HEAD, ReticulaItems.NETHERITE_SPEAR_HEAD, ReticulaItems.STEEL_SPEAR_HEAD), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.SPEAR_HEAD_NETHERITE_SCRAP_MOLD));
                castingTable("knife_blade_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_KNIFE_BLADE, ReticulaItems.IRON_KNIFE_BLADE, ReticulaItems.GOLDEN_KNIFE_BLADE, ReticulaItems.NETHERITE_KNIFE_BLADE, ReticulaItems.STEEL_KNIFE_BLADE), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.KNIFE_BLADE_NETHERITE_SCRAP_MOLD));
                castingTable("helmet_plate_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_HELM, ReticulaItems.IRON_HELM, ReticulaItems.GOLDEN_HELM, ReticulaItems.STEEL_HELM), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.HELMET_PLATE_NETHERITE_SCRAP_MOLD));
                castingTable("chestplate_plate_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_CHEST_PLATING, ReticulaItems.IRON_CHEST_PLATING, ReticulaItems.GOLDEN_CHEST_PLATING, ReticulaItems.STEEL_CHEST_PLATING), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.CHESTPLATE_PLATE_NETHERITE_SCRAP_MOLD));
                castingTable("leggings_plate_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_GREAVES, ReticulaItems.IRON_GREAVES, ReticulaItems.GOLDEN_GREAVES, ReticulaItems.STEEL_GREAVES), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.LEGGINGS_PLATE_NETHERITE_SCRAP_MOLD));
                castingTable("boots_plate_netherite_scrap_mold", Ingredient.of(ReticulaItems.COPPER_SABATONS, ReticulaItems.IRON_SABATONS, ReticulaItems.GOLDEN_SABATONS, ReticulaItems.STEEL_SABATONS), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.BOOTS_PLATE_NETHERITE_SCRAP_MOLD));
                castingTable("ingot_netherite_scrap_mold", tag(ConventionalItemTags.INGOTS), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.INGOT_NETHERITE_SCRAP_MOLD));
                castingTable("nugget_netherite_scrap_mold", tag(ConventionalItemTags.NUGGETS), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.NUGGET_NETHERITE_SCRAP_MOLD));
                castingTable("bottle_netherite_scrap_mold", Ingredient.of(Items.GLASS_BOTTLE), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.BOTTLE_NETHERITE_SCRAP_MOLD));
                castingTable("iron_hammer_head", Ingredient.of(ReticulaItems.HAMMER_HEAD_FIRECLAY_MOLD, ReticulaItems.HAMMER_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.HAMMER_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_HAMMER_HEAD));
                castingTable("golden_hammer_head", Ingredient.of(ReticulaItems.HAMMER_HEAD_FIRECLAY_MOLD, ReticulaItems.HAMMER_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.HAMMER_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_HAMMER_HEAD));
                castingTable("netherite_hammer_head", Ingredient.of(ReticulaItems.HAMMER_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.NETHERITE, ForgePartShape.HAMMER_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.NETHERITE_HAMMER_HEAD));
                castingTable("steel_hammer_head", Ingredient.of(ReticulaItems.HAMMER_HEAD_FIRECLAY_MOLD, ReticulaItems.HAMMER_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.HAMMER_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_HAMMER_HEAD));
                castingTable("iron_dolabra_head", Ingredient.of(ReticulaItems.DOLABRA_HEAD_FIRECLAY_MOLD, ReticulaItems.DOLABRA_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.IRON, ForgePartShape.DOLABRA_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.IRON_DOLABRA_HEAD));
                castingTable("golden_dolabra_head", Ingredient.of(ReticulaItems.DOLABRA_HEAD_FIRECLAY_MOLD, ReticulaItems.DOLABRA_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.GOLD, ForgePartShape.DOLABRA_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.GOLDEN_DOLABRA_HEAD));
                castingTable("netherite_dolabra_head", Ingredient.of(ReticulaItems.DOLABRA_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.NETHERITE, ForgePartShape.DOLABRA_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.NETHERITE_DOLABRA_HEAD));
                castingTable("steel_dolabra_head", Ingredient.of(ReticulaItems.DOLABRA_HEAD_FIRECLAY_MOLD, ReticulaItems.DOLABRA_HEAD_NETHERITE_SCRAP_MOLD), MoltenMetal.STEEL, ForgePartShape.DOLABRA_HEAD.castAmount(),
                        new ItemStackTemplate(ReticulaItems.STEEL_DOLABRA_HEAD));
                castingTable("hammer_head_netherite_scrap_mold", Ingredient.of(ReticulaItems.IRON_HAMMER_HEAD, ReticulaItems.GOLDEN_HAMMER_HEAD, ReticulaItems.NETHERITE_HAMMER_HEAD, ReticulaItems.STEEL_HAMMER_HEAD), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.HAMMER_HEAD_NETHERITE_SCRAP_MOLD));
                castingTable("dolabra_head_netherite_scrap_mold", Ingredient.of(ReticulaItems.IRON_DOLABRA_HEAD, ReticulaItems.GOLDEN_DOLABRA_HEAD, ReticulaItems.NETHERITE_DOLABRA_HEAD, ReticulaItems.STEEL_DOLABRA_HEAD), MoltenMetal.DEBRIS, SCRAP_MOLD_COST,
                        new ItemStackTemplate(ReticulaItems.DOLABRA_HEAD_NETHERITE_SCRAP_MOLD));

                infusing(Enchantments.AQUA_AFFINITY);
                infusing(Enchantments.BANE_OF_ARTHROPODS);
                infusing(Enchantments.BLAST_PROTECTION);
                infusing(Enchantments.BREACH);
                infusing(Enchantments.CHANNELING);
                infusing(Enchantments.DENSITY);
                infusing(Enchantments.DEPTH_STRIDER);
                infusing(Enchantments.EFFICIENCY);
                infusing(Enchantments.FEATHER_FALLING);
                infusing(Enchantments.FIRE_ASPECT);
                infusing(Enchantments.FIRE_PROTECTION);
                infusing(Enchantments.FLAME);
                infusing(Enchantments.FORTUNE);
                infusing(Enchantments.FROST_WALKER);
                infusing(Enchantments.IMPALING);
                infusing(Enchantments.INFINITY);
                infusing(Enchantments.KNOCKBACK);
                infusing(Enchantments.LOOTING);
                infusing(Enchantments.LOYALTY);
                infusing(Enchantments.LUCK_OF_THE_SEA);
                infusing(Enchantments.LUNGE);
                infusing(Enchantments.LURE);
                infusing(Enchantments.MENDING);
                infusing(Enchantments.MULTISHOT);
                infusing(Enchantments.PIERCING);
                infusing(Enchantments.POWER);
                infusing(Enchantments.PROJECTILE_PROTECTION);
                infusing(Enchantments.PROTECTION);
                infusing(Enchantments.PUNCH);
                infusing(Enchantments.QUICK_CHARGE);
                infusing(Enchantments.RESPIRATION);
                infusing(Enchantments.RIPTIDE);
                infusing(Enchantments.SHARPNESS);
                infusing(Enchantments.SILK_TOUCH);
                infusing(Enchantments.SMITE);
                infusing(Enchantments.SOUL_SPEED);
                infusing(Enchantments.SWEEPING_EDGE);
                infusing(Enchantments.SWIFT_SNEAK);
                infusing(Enchantments.THORNS);
                infusing(Enchantments.UNBREAKING);
                infusing(Enchantments.WIND_BURST);

                melting("copper_can", Ingredient.of(ReticulaItems.COPPER_CAN), MoltenMetal.COPPER, MoltenMetal.INGOT, false);
                melting("copper_nugget", Ingredient.of(Items.COPPER_NUGGET), MoltenMetal.COPPER, MoltenMetal.NUGGET, false);
                melting("copper_ingot", Ingredient.of(Items.COPPER_INGOT), MoltenMetal.COPPER, MoltenMetal.INGOT, false);
                melting("copper_block", Ingredient.of(Items.COPPER_BLOCK.weathering().unaffected()), MoltenMetal.COPPER, MoltenMetal.BLOCK, false);
                melting("raw_copper", Ingredient.of(Items.RAW_COPPER), MoltenMetal.COPPER, MoltenMetal.INGOT, true);
                melting("raw_copper_block", Ingredient.of(Items.RAW_COPPER_BLOCK), MoltenMetal.COPPER, MoltenMetal.BLOCK, true);
                melting("copper_ore", Ingredient.of(Items.COPPER_ORE), MoltenMetal.COPPER, MoltenMetal.INGOT * 2, true);
                melting("deepslate_copper_ore", Ingredient.of(Items.DEEPSLATE_COPPER_ORE), MoltenMetal.COPPER, MoltenMetal.INGOT * 2, true);
                melting("gold_nugget", Ingredient.of(Items.GOLD_NUGGET), MoltenMetal.GOLD, MoltenMetal.NUGGET, false);
                melting("gold_ingot", Ingredient.of(Items.GOLD_INGOT), MoltenMetal.GOLD, MoltenMetal.INGOT, false);
                melting("gold_block", Ingredient.of(Items.GOLD_BLOCK), MoltenMetal.GOLD, MoltenMetal.BLOCK, false);
                melting("raw_gold", Ingredient.of(Items.RAW_GOLD), MoltenMetal.GOLD, MoltenMetal.INGOT, true);
                melting("raw_gold_block", Ingredient.of(Items.RAW_GOLD_BLOCK), MoltenMetal.GOLD, MoltenMetal.BLOCK, true);
                melting("gold_ore", Ingredient.of(Items.GOLD_ORE), MoltenMetal.GOLD, MoltenMetal.INGOT, true);
                melting("deepslate_gold_ore", Ingredient.of(Items.DEEPSLATE_GOLD_ORE), MoltenMetal.GOLD, MoltenMetal.INGOT, true);
                melting("nether_gold_ore", Ingredient.of(Items.NETHER_GOLD_ORE), MoltenMetal.GOLD, MoltenMetal.NUGGET * 4, true);
                melting("iron_nugget", Ingredient.of(Items.IRON_NUGGET), MoltenMetal.IRON, MoltenMetal.NUGGET, false);
                melting("iron_ingot", Ingredient.of(Items.IRON_INGOT), MoltenMetal.IRON, MoltenMetal.INGOT, false);
                melting("iron_block", Ingredient.of(Items.IRON_BLOCK), MoltenMetal.IRON, MoltenMetal.BLOCK, false);
                melting("raw_iron", Ingredient.of(Items.RAW_IRON), MoltenMetal.IRON, MoltenMetal.INGOT, true);
                melting("raw_iron_block", Ingredient.of(Items.RAW_IRON_BLOCK), MoltenMetal.IRON, MoltenMetal.BLOCK, true);
                melting("iron_ore", Ingredient.of(Items.IRON_ORE), MoltenMetal.IRON, MoltenMetal.INGOT, true);
                melting("deepslate_iron_ore", Ingredient.of(Items.DEEPSLATE_IRON_ORE), MoltenMetal.IRON, MoltenMetal.INGOT, true);
                melting("netherite_scrap", Ingredient.of(Items.NETHERITE_SCRAP), MoltenMetal.DEBRIS, MoltenMetal.INGOT, false);
                melting("ancient_debris", Ingredient.of(Items.ANCIENT_DEBRIS), MoltenMetal.DEBRIS, MoltenMetal.INGOT, false);
                melting("netherite_ingot", Ingredient.of(Items.NETHERITE_INGOT), MoltenMetal.NETHERITE, MoltenMetal.INGOT, false);
                melting("netherite_block", Ingredient.of(Items.NETHERITE_BLOCK), MoltenMetal.NETHERITE, MoltenMetal.BLOCK, false);
                melting("copper_pickaxe_head", Ingredient.of(ReticulaItems.COPPER_PICKAXE_HEAD), MoltenMetal.COPPER, ForgePartShape.PICKAXE_HEAD.castAmount(), false);
                melting("copper_axe_head", Ingredient.of(ReticulaItems.COPPER_AXE_HEAD), MoltenMetal.COPPER, ForgePartShape.AXE_HEAD.castAmount(), false);
                melting("copper_shovel_head", Ingredient.of(ReticulaItems.COPPER_SHOVEL_HEAD), MoltenMetal.COPPER, ForgePartShape.SHOVEL_HEAD.castAmount(), false);
                melting("copper_hoe_head", Ingredient.of(ReticulaItems.COPPER_HOE_HEAD), MoltenMetal.COPPER, ForgePartShape.HOE_HEAD.castAmount(), false);
                melting("copper_sword_blade", Ingredient.of(ReticulaItems.COPPER_SWORD_BLADE), MoltenMetal.COPPER, ForgePartShape.SWORD_BLADE.castAmount(), false);
                melting("copper_sword_guard", Ingredient.of(ReticulaItems.COPPER_SWORD_GUARD), MoltenMetal.COPPER, ForgePartShape.SWORD_GUARD.castAmount(), false);
                melting("copper_spear_head", Ingredient.of(ReticulaItems.COPPER_SPEAR_HEAD), MoltenMetal.COPPER, ForgePartShape.SPEAR_HEAD.castAmount(), false);
                melting("copper_knife_blade", Ingredient.of(ReticulaItems.COPPER_KNIFE_BLADE), MoltenMetal.COPPER, ForgePartShape.KNIFE_BLADE.castAmount(), false);
                melting("copper_helm", Ingredient.of(ReticulaItems.COPPER_HELM), MoltenMetal.COPPER, ForgePartShape.HELMET_PLATE.castAmount(), false);
                melting("copper_chest_plating", Ingredient.of(ReticulaItems.COPPER_CHEST_PLATING), MoltenMetal.COPPER, ForgePartShape.CHESTPLATE_PLATE.castAmount(), false);
                melting("copper_greaves", Ingredient.of(ReticulaItems.COPPER_GREAVES), MoltenMetal.COPPER, ForgePartShape.LEGGINGS_PLATE.castAmount(), false);
                melting("copper_sabatons", Ingredient.of(ReticulaItems.COPPER_SABATONS), MoltenMetal.COPPER, ForgePartShape.BOOTS_PLATE.castAmount(), false);
                melting("iron_pickaxe_head", Ingredient.of(ReticulaItems.IRON_PICKAXE_HEAD), MoltenMetal.IRON, ForgePartShape.PICKAXE_HEAD.castAmount(), false);
                melting("iron_axe_head", Ingredient.of(ReticulaItems.IRON_AXE_HEAD), MoltenMetal.IRON, ForgePartShape.AXE_HEAD.castAmount(), false);
                melting("iron_shovel_head", Ingredient.of(ReticulaItems.IRON_SHOVEL_HEAD), MoltenMetal.IRON, ForgePartShape.SHOVEL_HEAD.castAmount(), false);
                melting("iron_hoe_head", Ingredient.of(ReticulaItems.IRON_HOE_HEAD), MoltenMetal.IRON, ForgePartShape.HOE_HEAD.castAmount(), false);
                melting("iron_sword_blade", Ingredient.of(ReticulaItems.IRON_SWORD_BLADE), MoltenMetal.IRON, ForgePartShape.SWORD_BLADE.castAmount(), false);
                melting("iron_sword_guard", Ingredient.of(ReticulaItems.IRON_SWORD_GUARD), MoltenMetal.IRON, ForgePartShape.SWORD_GUARD.castAmount(), false);
                melting("iron_spear_head", Ingredient.of(ReticulaItems.IRON_SPEAR_HEAD), MoltenMetal.IRON, ForgePartShape.SPEAR_HEAD.castAmount(), false);
                melting("iron_knife_blade", Ingredient.of(ReticulaItems.IRON_KNIFE_BLADE), MoltenMetal.IRON, ForgePartShape.KNIFE_BLADE.castAmount(), false);
                melting("iron_helm", Ingredient.of(ReticulaItems.IRON_HELM), MoltenMetal.IRON, ForgePartShape.HELMET_PLATE.castAmount(), false);
                melting("iron_chest_plating", Ingredient.of(ReticulaItems.IRON_CHEST_PLATING), MoltenMetal.IRON, ForgePartShape.CHESTPLATE_PLATE.castAmount(), false);
                melting("iron_greaves", Ingredient.of(ReticulaItems.IRON_GREAVES), MoltenMetal.IRON, ForgePartShape.LEGGINGS_PLATE.castAmount(), false);
                melting("iron_sabatons", Ingredient.of(ReticulaItems.IRON_SABATONS), MoltenMetal.IRON, ForgePartShape.BOOTS_PLATE.castAmount(), false);
                melting("golden_pickaxe_head", Ingredient.of(ReticulaItems.GOLDEN_PICKAXE_HEAD), MoltenMetal.GOLD, ForgePartShape.PICKAXE_HEAD.castAmount(), false);
                melting("golden_axe_head", Ingredient.of(ReticulaItems.GOLDEN_AXE_HEAD), MoltenMetal.GOLD, ForgePartShape.AXE_HEAD.castAmount(), false);
                melting("golden_shovel_head", Ingredient.of(ReticulaItems.GOLDEN_SHOVEL_HEAD), MoltenMetal.GOLD, ForgePartShape.SHOVEL_HEAD.castAmount(), false);
                melting("golden_hoe_head", Ingredient.of(ReticulaItems.GOLDEN_HOE_HEAD), MoltenMetal.GOLD, ForgePartShape.HOE_HEAD.castAmount(), false);
                melting("golden_sword_blade", Ingredient.of(ReticulaItems.GOLDEN_SWORD_BLADE), MoltenMetal.GOLD, ForgePartShape.SWORD_BLADE.castAmount(), false);
                melting("golden_sword_guard", Ingredient.of(ReticulaItems.GOLDEN_SWORD_GUARD), MoltenMetal.GOLD, ForgePartShape.SWORD_GUARD.castAmount(), false);
                melting("golden_spear_head", Ingredient.of(ReticulaItems.GOLDEN_SPEAR_HEAD), MoltenMetal.GOLD, ForgePartShape.SPEAR_HEAD.castAmount(), false);
                melting("golden_knife_blade", Ingredient.of(ReticulaItems.GOLDEN_KNIFE_BLADE), MoltenMetal.GOLD, ForgePartShape.KNIFE_BLADE.castAmount(), false);
                melting("golden_helm", Ingredient.of(ReticulaItems.GOLDEN_HELM), MoltenMetal.GOLD, ForgePartShape.HELMET_PLATE.castAmount(), false);
                melting("golden_chest_plating", Ingredient.of(ReticulaItems.GOLDEN_CHEST_PLATING), MoltenMetal.GOLD, ForgePartShape.CHESTPLATE_PLATE.castAmount(), false);
                melting("golden_greaves", Ingredient.of(ReticulaItems.GOLDEN_GREAVES), MoltenMetal.GOLD, ForgePartShape.LEGGINGS_PLATE.castAmount(), false);
                melting("golden_sabatons", Ingredient.of(ReticulaItems.GOLDEN_SABATONS), MoltenMetal.GOLD, ForgePartShape.BOOTS_PLATE.castAmount(), false);
                melting("netherite_pickaxe_head", Ingredient.of(ReticulaItems.NETHERITE_PICKAXE_HEAD), MoltenMetal.NETHERITE, ForgePartShape.PICKAXE_HEAD.castAmount(), false);
                melting("netherite_axe_head", Ingredient.of(ReticulaItems.NETHERITE_AXE_HEAD), MoltenMetal.NETHERITE, ForgePartShape.AXE_HEAD.castAmount(), false);
                melting("netherite_shovel_head", Ingredient.of(ReticulaItems.NETHERITE_SHOVEL_HEAD), MoltenMetal.NETHERITE, ForgePartShape.SHOVEL_HEAD.castAmount(), false);
                melting("netherite_hoe_head", Ingredient.of(ReticulaItems.NETHERITE_HOE_HEAD), MoltenMetal.NETHERITE, ForgePartShape.HOE_HEAD.castAmount(), false);
                melting("netherite_sword_blade", Ingredient.of(ReticulaItems.NETHERITE_SWORD_BLADE), MoltenMetal.NETHERITE, ForgePartShape.SWORD_BLADE.castAmount(), false);
                melting("netherite_sword_guard", Ingredient.of(ReticulaItems.NETHERITE_SWORD_GUARD), MoltenMetal.NETHERITE, ForgePartShape.SWORD_GUARD.castAmount(), false);
                melting("netherite_spear_head", Ingredient.of(ReticulaItems.NETHERITE_SPEAR_HEAD), MoltenMetal.NETHERITE, ForgePartShape.SPEAR_HEAD.castAmount(), false);
                melting("netherite_knife_blade", Ingredient.of(ReticulaItems.NETHERITE_KNIFE_BLADE), MoltenMetal.NETHERITE, ForgePartShape.KNIFE_BLADE.castAmount(), false);
                melting("sand", Ingredient.of(Items.SAND, Items.RED_SAND), MoltenMetal.GLASS, MoltenMetal.GLASS_BLOCK, false);
                melting("glass", Ingredient.of(Items.GLASS), MoltenMetal.GLASS, MoltenMetal.GLASS_BLOCK, false);
                melting("glass_pane", Ingredient.of(Items.GLASS_PANE), MoltenMetal.GLASS, MoltenMetal.GLASS_PANE, false);
                melting("glass_bottle", Ingredient.of(Items.GLASS_BOTTLE), MoltenMetal.GLASS, ForgePartShape.BOTTLE.castAmount(), false);
                melting("steel_ingot", Ingredient.of(ReticulaItems.STEEL_INGOT), MoltenMetal.STEEL, MoltenMetal.INGOT, false);
                melting("steel_block", Ingredient.of(ReticulaItems.STEEL_BLOCK), MoltenMetal.STEEL, MoltenMetal.BLOCK, false);
                melting("steel_pickaxe_head", Ingredient.of(ReticulaItems.STEEL_PICKAXE_HEAD), MoltenMetal.STEEL, ForgePartShape.PICKAXE_HEAD.castAmount(), false);
                melting("steel_axe_head", Ingredient.of(ReticulaItems.STEEL_AXE_HEAD), MoltenMetal.STEEL, ForgePartShape.AXE_HEAD.castAmount(), false);
                melting("steel_shovel_head", Ingredient.of(ReticulaItems.STEEL_SHOVEL_HEAD), MoltenMetal.STEEL, ForgePartShape.SHOVEL_HEAD.castAmount(), false);
                melting("steel_hoe_head", Ingredient.of(ReticulaItems.STEEL_HOE_HEAD), MoltenMetal.STEEL, ForgePartShape.HOE_HEAD.castAmount(), false);
                melting("steel_sword_blade", Ingredient.of(ReticulaItems.STEEL_SWORD_BLADE), MoltenMetal.STEEL, ForgePartShape.SWORD_BLADE.castAmount(), false);
                melting("steel_sword_guard", Ingredient.of(ReticulaItems.STEEL_SWORD_GUARD), MoltenMetal.STEEL, ForgePartShape.SWORD_GUARD.castAmount(), false);
                melting("steel_spear_head", Ingredient.of(ReticulaItems.STEEL_SPEAR_HEAD), MoltenMetal.STEEL, ForgePartShape.SPEAR_HEAD.castAmount(), false);
                melting("steel_knife_blade", Ingredient.of(ReticulaItems.STEEL_KNIFE_BLADE), MoltenMetal.STEEL, ForgePartShape.KNIFE_BLADE.castAmount(), false);
                melting("iron_hammer_head", Ingredient.of(ReticulaItems.IRON_HAMMER_HEAD), MoltenMetal.IRON, ForgePartShape.HAMMER_HEAD.castAmount(), false);
                melting("golden_hammer_head", Ingredient.of(ReticulaItems.GOLDEN_HAMMER_HEAD), MoltenMetal.GOLD, ForgePartShape.HAMMER_HEAD.castAmount(), false);
                melting("netherite_hammer_head", Ingredient.of(ReticulaItems.NETHERITE_HAMMER_HEAD), MoltenMetal.NETHERITE, ForgePartShape.HAMMER_HEAD.castAmount(), false);
                melting("steel_hammer_head", Ingredient.of(ReticulaItems.STEEL_HAMMER_HEAD), MoltenMetal.STEEL, ForgePartShape.HAMMER_HEAD.castAmount(), false);
                melting("iron_dolabra_head", Ingredient.of(ReticulaItems.IRON_DOLABRA_HEAD), MoltenMetal.IRON, ForgePartShape.DOLABRA_HEAD.castAmount(), false);
                melting("golden_dolabra_head", Ingredient.of(ReticulaItems.GOLDEN_DOLABRA_HEAD), MoltenMetal.GOLD, ForgePartShape.DOLABRA_HEAD.castAmount(), false);
                melting("netherite_dolabra_head", Ingredient.of(ReticulaItems.NETHERITE_DOLABRA_HEAD), MoltenMetal.NETHERITE, ForgePartShape.DOLABRA_HEAD.castAmount(), false);
                melting("steel_dolabra_head", Ingredient.of(ReticulaItems.STEEL_DOLABRA_HEAD), MoltenMetal.STEEL, ForgePartShape.DOLABRA_HEAD.castAmount(), false);
                melting("steel_helm", Ingredient.of(ReticulaItems.STEEL_HELM), MoltenMetal.STEEL, ForgePartShape.HELMET_PLATE.castAmount(), false);
                melting("steel_chest_plating", Ingredient.of(ReticulaItems.STEEL_CHEST_PLATING), MoltenMetal.STEEL, ForgePartShape.CHESTPLATE_PLATE.castAmount(), false);
                melting("steel_greaves", Ingredient.of(ReticulaItems.STEEL_GREAVES), MoltenMetal.STEEL, ForgePartShape.LEGGINGS_PLATE.castAmount(), false);
                melting("steel_sabatons", Ingredient.of(ReticulaItems.STEEL_SABATONS), MoltenMetal.STEEL, ForgePartShape.BOOTS_PLATE.castAmount(), false);

                nineBlockStorageRecipes(RecipeCategory.MISC, ReticulaItems.STEEL_INGOT, RecipeCategory.BUILDING_BLOCKS, ReticulaBlocks.STEEL_BLOCK);
                shaped(RecipeCategory.DECORATIONS, Items.BELL)
                        .pattern(" S ")
                        .pattern("BBB")
                        .pattern("B B")
                        .define('S', Items.STICK)
                        .define('B', Items.GOLD_INGOT)
                        .unlockedBy(getHasName(Items.GOLD_INGOT), has(Items.GOLD_INGOT))
                        .save(this.output);
                upgrade(RecipeCategory.TOOLS, Items.DIAMOND_PICKAXE, ReticulaItems.STEEL_PICKAXE, this.tag(ItemTags.DIAMOND_TOOL_MATERIALS), "XXX", " S ");
                upgrade(RecipeCategory.TOOLS, Items.DIAMOND_AXE, ReticulaItems.STEEL_AXE, this.tag(ItemTags.DIAMOND_TOOL_MATERIALS), "XX", "XS");
                upgrade(RecipeCategory.TOOLS, Items.DIAMOND_SHOVEL, ReticulaItems.STEEL_SHOVEL, this.tag(ItemTags.DIAMOND_TOOL_MATERIALS), "X", "S");
                upgrade(RecipeCategory.TOOLS, Items.DIAMOND_HOE, ReticulaItems.STEEL_HOE, this.tag(ItemTags.DIAMOND_TOOL_MATERIALS), "XX", " S");
                upgrade(RecipeCategory.TOOLS, ReticulaItems.DIAMOND_HAMMER, ReticulaItems.STEEL_HAMMER, this.tag(ItemTags.DIAMOND_TOOL_MATERIALS), "XXX", "XXX", " S ");
                upgrade(RecipeCategory.TOOLS, ReticulaItems.DIAMOND_DOLABRA, ReticulaItems.STEEL_DOLABRA, this.tag(ItemTags.DIAMOND_TOOL_MATERIALS), "XXX", "XSX");
                upgrade(RecipeCategory.COMBAT, Items.DIAMOND_SWORD, ReticulaItems.STEEL_SWORD, this.tag(ItemTags.DIAMOND_TOOL_MATERIALS), "X", "X", "S");
                upgrade(RecipeCategory.COMBAT, Items.DIAMOND_SPEAR, ReticulaItems.STEEL_SPEAR, this.tag(ItemTags.DIAMOND_TOOL_MATERIALS), "  X", " S ");
                upgrade(RecipeCategory.COMBAT, ReticulaItems.DIAMOND_KNIFE, ReticulaItems.STEEL_KNIFE, this.tag(ItemTags.DIAMOND_TOOL_MATERIALS), "X", "S");
                upgrade(RecipeCategory.COMBAT, Items.DIAMOND_HELMET, ReticulaItems.STEEL_HELMET, Ingredient.of(Items.DIAMOND), "XXX", "XSX");
                upgrade(RecipeCategory.COMBAT, Items.DIAMOND_CHESTPLATE, ReticulaItems.STEEL_CHESTPLATE, Ingredient.of(Items.DIAMOND), "XSX", "XXX", "XXX");
                upgrade(RecipeCategory.COMBAT, Items.DIAMOND_LEGGINGS, ReticulaItems.STEEL_LEGGINGS, Ingredient.of(Items.DIAMOND), "XXX", "XSX", "X X");
                upgrade(RecipeCategory.COMBAT, Items.DIAMOND_BOOTS, ReticulaItems.STEEL_BOOTS, Ingredient.of(Items.DIAMOND), "XSX", "X X");

                netheriteUpgrade(RecipeCategory.TOOLS, ReticulaItems.DIAMOND_HAMMER, ReticulaItems.NETHERITE_HAMMER);
                netheriteUpgrade(RecipeCategory.TOOLS, ReticulaItems.DIAMOND_DOLABRA, ReticulaItems.NETHERITE_DOLABRA);
                netheriteUpgrade(RecipeCategory.COMBAT, ReticulaItems.DIAMOND_KNIFE, ReticulaItems.NETHERITE_KNIFE);

                shaped(RecipeCategory.DECORATIONS, ReticulaBlocks.SAWMILL)
                        .pattern("#I")
                        .pattern("# ")
                        .pattern("#S")
                        .define('#', ItemTags.PLANKS)
                        .define('I', Items.IRON_INGOT)
                        .define('S', ItemTags.WOODEN_SLABS)
                        .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                        .save(this.output);

                sawing(Blocks.OAK_PLANKS, 4, "oak_logs", this.tag(ItemTags.OAK_LOGS));
                sawing(Blocks.OAK_SLAB, 8, "oak_logs", this.tag(ItemTags.OAK_LOGS));
                sawing(Blocks.OAK_STAIRS, 4, "oak_logs", this.tag(ItemTags.OAK_LOGS));
                sawing(ReticulaBlocks.OAK_VERTICAL_SLAB, 8, "oak_logs", this.tag(ItemTags.OAK_LOGS));
                sawing(ReticulaBlocks.OAK_WALL, 4, "oak_logs", this.tag(ItemTags.OAK_LOGS));
                sawing(Blocks.OAK_FENCE, 4, "oak_logs", this.tag(ItemTags.OAK_LOGS));
                sawing(Blocks.OAK_FENCE_GATE, 1, "oak_logs", this.tag(ItemTags.OAK_LOGS));
                sawing(Blocks.OAK_DOOR, 2, "oak_logs", this.tag(ItemTags.OAK_LOGS));
                sawing(Blocks.OAK_TRAPDOOR, 2, "oak_logs", this.tag(ItemTags.OAK_LOGS));
                sawing(Blocks.OAK_BUTTON, 4, "oak_logs", this.tag(ItemTags.OAK_LOGS));
                sawing(Blocks.OAK_PRESSURE_PLATE, 2, "oak_logs", this.tag(ItemTags.OAK_LOGS));
                sawing(Blocks.OAK_SLAB, 2, "oak_planks", Ingredient.of(Blocks.OAK_PLANKS));
                sawing(Blocks.OAK_STAIRS, 1, "oak_planks", Ingredient.of(Blocks.OAK_PLANKS));
                sawing(ReticulaBlocks.OAK_VERTICAL_SLAB, 2, "oak_planks", Ingredient.of(Blocks.OAK_PLANKS));
                sawing(ReticulaBlocks.OAK_WALL, 1, "oak_planks", Ingredient.of(Blocks.OAK_PLANKS));
                sawing(Blocks.OAK_FENCE, 1, "oak_planks", Ingredient.of(Blocks.OAK_PLANKS));
                sawing(Blocks.OAK_BUTTON, 1, "oak_planks", Ingredient.of(Blocks.OAK_PLANKS));
                sawing(ReticulaBlocks.OAK_LOG_STAIRS, 1, "oak_log", Ingredient.of(Blocks.OAK_LOG));
                sawing(ReticulaBlocks.OAK_LOG_SLAB, 2, "oak_log", Ingredient.of(Blocks.OAK_LOG));
                sawing(ReticulaBlocks.OAK_LOG_WALL, 1, "oak_log", Ingredient.of(Blocks.OAK_LOG));
                sawing(ReticulaBlocks.STRIPPED_OAK_LOG_STAIRS, 1, "stripped_oak_log", Ingredient.of(Blocks.STRIPPED_OAK_LOG));
                sawing(ReticulaBlocks.STRIPPED_OAK_LOG_SLAB, 2, "stripped_oak_log", Ingredient.of(Blocks.STRIPPED_OAK_LOG));
                sawing(ReticulaBlocks.STRIPPED_OAK_LOG_WALL, 1, "stripped_oak_log", Ingredient.of(Blocks.STRIPPED_OAK_LOG));

                sawing(Blocks.SPRUCE_PLANKS, 4, "spruce_logs", this.tag(ItemTags.SPRUCE_LOGS));
                sawing(Blocks.SPRUCE_SLAB, 8, "spruce_logs", this.tag(ItemTags.SPRUCE_LOGS));
                sawing(Blocks.SPRUCE_STAIRS, 4, "spruce_logs", this.tag(ItemTags.SPRUCE_LOGS));
                sawing(ReticulaBlocks.SPRUCE_VERTICAL_SLAB, 8, "spruce_logs", this.tag(ItemTags.SPRUCE_LOGS));
                sawing(ReticulaBlocks.SPRUCE_WALL, 4, "spruce_logs", this.tag(ItemTags.SPRUCE_LOGS));
                sawing(Blocks.SPRUCE_FENCE, 4, "spruce_logs", this.tag(ItemTags.SPRUCE_LOGS));
                sawing(Blocks.SPRUCE_FENCE_GATE, 1, "spruce_logs", this.tag(ItemTags.SPRUCE_LOGS));
                sawing(Blocks.SPRUCE_DOOR, 2, "spruce_logs", this.tag(ItemTags.SPRUCE_LOGS));
                sawing(Blocks.SPRUCE_TRAPDOOR, 2, "spruce_logs", this.tag(ItemTags.SPRUCE_LOGS));
                sawing(Blocks.SPRUCE_BUTTON, 4, "spruce_logs", this.tag(ItemTags.SPRUCE_LOGS));
                sawing(Blocks.SPRUCE_PRESSURE_PLATE, 2, "spruce_logs", this.tag(ItemTags.SPRUCE_LOGS));
                sawing(Blocks.SPRUCE_SLAB, 2, "spruce_planks", Ingredient.of(Blocks.SPRUCE_PLANKS));
                sawing(Blocks.SPRUCE_STAIRS, 1, "spruce_planks", Ingredient.of(Blocks.SPRUCE_PLANKS));
                sawing(ReticulaBlocks.SPRUCE_VERTICAL_SLAB, 2, "spruce_planks", Ingredient.of(Blocks.SPRUCE_PLANKS));
                sawing(ReticulaBlocks.SPRUCE_WALL, 1, "spruce_planks", Ingredient.of(Blocks.SPRUCE_PLANKS));
                sawing(Blocks.SPRUCE_FENCE, 1, "spruce_planks", Ingredient.of(Blocks.SPRUCE_PLANKS));
                sawing(Blocks.SPRUCE_BUTTON, 1, "spruce_planks", Ingredient.of(Blocks.SPRUCE_PLANKS));
                sawing(ReticulaBlocks.SPRUCE_LOG_STAIRS, 1, "spruce_log", Ingredient.of(Blocks.SPRUCE_LOG));
                sawing(ReticulaBlocks.SPRUCE_LOG_SLAB, 2, "spruce_log", Ingredient.of(Blocks.SPRUCE_LOG));
                sawing(ReticulaBlocks.SPRUCE_LOG_WALL, 1, "spruce_log", Ingredient.of(Blocks.SPRUCE_LOG));
                sawing(ReticulaBlocks.STRIPPED_SPRUCE_LOG_STAIRS, 1, "stripped_spruce_log", Ingredient.of(Blocks.STRIPPED_SPRUCE_LOG));
                sawing(ReticulaBlocks.STRIPPED_SPRUCE_LOG_SLAB, 2, "stripped_spruce_log", Ingredient.of(Blocks.STRIPPED_SPRUCE_LOG));
                sawing(ReticulaBlocks.STRIPPED_SPRUCE_LOG_WALL, 1, "stripped_spruce_log", Ingredient.of(Blocks.STRIPPED_SPRUCE_LOG));

                sawing(Blocks.BIRCH_PLANKS, 4, "birch_logs", this.tag(ItemTags.BIRCH_LOGS));
                sawing(Blocks.BIRCH_SLAB, 8, "birch_logs", this.tag(ItemTags.BIRCH_LOGS));
                sawing(Blocks.BIRCH_STAIRS, 4, "birch_logs", this.tag(ItemTags.BIRCH_LOGS));
                sawing(ReticulaBlocks.BIRCH_VERTICAL_SLAB, 8, "birch_logs", this.tag(ItemTags.BIRCH_LOGS));
                sawing(ReticulaBlocks.BIRCH_WALL, 4, "birch_logs", this.tag(ItemTags.BIRCH_LOGS));
                sawing(Blocks.BIRCH_FENCE, 4, "birch_logs", this.tag(ItemTags.BIRCH_LOGS));
                sawing(Blocks.BIRCH_FENCE_GATE, 1, "birch_logs", this.tag(ItemTags.BIRCH_LOGS));
                sawing(Blocks.BIRCH_DOOR, 2, "birch_logs", this.tag(ItemTags.BIRCH_LOGS));
                sawing(Blocks.BIRCH_TRAPDOOR, 2, "birch_logs", this.tag(ItemTags.BIRCH_LOGS));
                sawing(Blocks.BIRCH_BUTTON, 4, "birch_logs", this.tag(ItemTags.BIRCH_LOGS));
                sawing(Blocks.BIRCH_PRESSURE_PLATE, 2, "birch_logs", this.tag(ItemTags.BIRCH_LOGS));
                sawing(Blocks.BIRCH_SLAB, 2, "birch_planks", Ingredient.of(Blocks.BIRCH_PLANKS));
                sawing(Blocks.BIRCH_STAIRS, 1, "birch_planks", Ingredient.of(Blocks.BIRCH_PLANKS));
                sawing(ReticulaBlocks.BIRCH_VERTICAL_SLAB, 2, "birch_planks", Ingredient.of(Blocks.BIRCH_PLANKS));
                sawing(ReticulaBlocks.BIRCH_WALL, 1, "birch_planks", Ingredient.of(Blocks.BIRCH_PLANKS));
                sawing(Blocks.BIRCH_FENCE, 1, "birch_planks", Ingredient.of(Blocks.BIRCH_PLANKS));
                sawing(Blocks.BIRCH_BUTTON, 1, "birch_planks", Ingredient.of(Blocks.BIRCH_PLANKS));
                sawing(ReticulaBlocks.BIRCH_LOG_STAIRS, 1, "birch_log", Ingredient.of(Blocks.BIRCH_LOG));
                sawing(ReticulaBlocks.BIRCH_LOG_SLAB, 2, "birch_log", Ingredient.of(Blocks.BIRCH_LOG));
                sawing(ReticulaBlocks.BIRCH_LOG_WALL, 1, "birch_log", Ingredient.of(Blocks.BIRCH_LOG));
                sawing(ReticulaBlocks.STRIPPED_BIRCH_LOG_STAIRS, 1, "stripped_birch_log", Ingredient.of(Blocks.STRIPPED_BIRCH_LOG));
                sawing(ReticulaBlocks.STRIPPED_BIRCH_LOG_SLAB, 2, "stripped_birch_log", Ingredient.of(Blocks.STRIPPED_BIRCH_LOG));
                sawing(ReticulaBlocks.STRIPPED_BIRCH_LOG_WALL, 1, "stripped_birch_log", Ingredient.of(Blocks.STRIPPED_BIRCH_LOG));

                sawing(Blocks.JUNGLE_PLANKS, 4, "jungle_logs", this.tag(ItemTags.JUNGLE_LOGS));
                sawing(Blocks.JUNGLE_SLAB, 8, "jungle_logs", this.tag(ItemTags.JUNGLE_LOGS));
                sawing(Blocks.JUNGLE_STAIRS, 4, "jungle_logs", this.tag(ItemTags.JUNGLE_LOGS));
                sawing(ReticulaBlocks.JUNGLE_VERTICAL_SLAB, 8, "jungle_logs", this.tag(ItemTags.JUNGLE_LOGS));
                sawing(ReticulaBlocks.JUNGLE_WALL, 4, "jungle_logs", this.tag(ItemTags.JUNGLE_LOGS));
                sawing(Blocks.JUNGLE_FENCE, 4, "jungle_logs", this.tag(ItemTags.JUNGLE_LOGS));
                sawing(Blocks.JUNGLE_FENCE_GATE, 1, "jungle_logs", this.tag(ItemTags.JUNGLE_LOGS));
                sawing(Blocks.JUNGLE_DOOR, 2, "jungle_logs", this.tag(ItemTags.JUNGLE_LOGS));
                sawing(Blocks.JUNGLE_TRAPDOOR, 2, "jungle_logs", this.tag(ItemTags.JUNGLE_LOGS));
                sawing(Blocks.JUNGLE_BUTTON, 4, "jungle_logs", this.tag(ItemTags.JUNGLE_LOGS));
                sawing(Blocks.JUNGLE_PRESSURE_PLATE, 2, "jungle_logs", this.tag(ItemTags.JUNGLE_LOGS));
                sawing(Blocks.JUNGLE_SLAB, 2, "jungle_planks", Ingredient.of(Blocks.JUNGLE_PLANKS));
                sawing(Blocks.JUNGLE_STAIRS, 1, "jungle_planks", Ingredient.of(Blocks.JUNGLE_PLANKS));
                sawing(ReticulaBlocks.JUNGLE_VERTICAL_SLAB, 2, "jungle_planks", Ingredient.of(Blocks.JUNGLE_PLANKS));
                sawing(ReticulaBlocks.JUNGLE_WALL, 1, "jungle_planks", Ingredient.of(Blocks.JUNGLE_PLANKS));
                sawing(Blocks.JUNGLE_FENCE, 1, "jungle_planks", Ingredient.of(Blocks.JUNGLE_PLANKS));
                sawing(Blocks.JUNGLE_BUTTON, 1, "jungle_planks", Ingredient.of(Blocks.JUNGLE_PLANKS));
                sawing(ReticulaBlocks.JUNGLE_LOG_STAIRS, 1, "jungle_log", Ingredient.of(Blocks.JUNGLE_LOG));
                sawing(ReticulaBlocks.JUNGLE_LOG_SLAB, 2, "jungle_log", Ingredient.of(Blocks.JUNGLE_LOG));
                sawing(ReticulaBlocks.JUNGLE_LOG_WALL, 1, "jungle_log", Ingredient.of(Blocks.JUNGLE_LOG));
                sawing(ReticulaBlocks.STRIPPED_JUNGLE_LOG_STAIRS, 1, "stripped_jungle_log", Ingredient.of(Blocks.STRIPPED_JUNGLE_LOG));
                sawing(ReticulaBlocks.STRIPPED_JUNGLE_LOG_SLAB, 2, "stripped_jungle_log", Ingredient.of(Blocks.STRIPPED_JUNGLE_LOG));
                sawing(ReticulaBlocks.STRIPPED_JUNGLE_LOG_WALL, 1, "stripped_jungle_log", Ingredient.of(Blocks.STRIPPED_JUNGLE_LOG));

                sawing(Blocks.ACACIA_PLANKS, 4, "acacia_logs", this.tag(ItemTags.ACACIA_LOGS));
                sawing(Blocks.ACACIA_SLAB, 8, "acacia_logs", this.tag(ItemTags.ACACIA_LOGS));
                sawing(Blocks.ACACIA_STAIRS, 4, "acacia_logs", this.tag(ItemTags.ACACIA_LOGS));
                sawing(ReticulaBlocks.ACACIA_VERTICAL_SLAB, 8, "acacia_logs", this.tag(ItemTags.ACACIA_LOGS));
                sawing(ReticulaBlocks.ACACIA_WALL, 4, "acacia_logs", this.tag(ItemTags.ACACIA_LOGS));
                sawing(Blocks.ACACIA_FENCE, 4, "acacia_logs", this.tag(ItemTags.ACACIA_LOGS));
                sawing(Blocks.ACACIA_FENCE_GATE, 1, "acacia_logs", this.tag(ItemTags.ACACIA_LOGS));
                sawing(Blocks.ACACIA_DOOR, 2, "acacia_logs", this.tag(ItemTags.ACACIA_LOGS));
                sawing(Blocks.ACACIA_TRAPDOOR, 2, "acacia_logs", this.tag(ItemTags.ACACIA_LOGS));
                sawing(Blocks.ACACIA_BUTTON, 4, "acacia_logs", this.tag(ItemTags.ACACIA_LOGS));
                sawing(Blocks.ACACIA_PRESSURE_PLATE, 2, "acacia_logs", this.tag(ItemTags.ACACIA_LOGS));
                sawing(Blocks.ACACIA_SLAB, 2, "acacia_planks", Ingredient.of(Blocks.ACACIA_PLANKS));
                sawing(Blocks.ACACIA_STAIRS, 1, "acacia_planks", Ingredient.of(Blocks.ACACIA_PLANKS));
                sawing(ReticulaBlocks.ACACIA_VERTICAL_SLAB, 2, "acacia_planks", Ingredient.of(Blocks.ACACIA_PLANKS));
                sawing(ReticulaBlocks.ACACIA_WALL, 1, "acacia_planks", Ingredient.of(Blocks.ACACIA_PLANKS));
                sawing(Blocks.ACACIA_FENCE, 1, "acacia_planks", Ingredient.of(Blocks.ACACIA_PLANKS));
                sawing(Blocks.ACACIA_BUTTON, 1, "acacia_planks", Ingredient.of(Blocks.ACACIA_PLANKS));
                sawing(ReticulaBlocks.ACACIA_LOG_STAIRS, 1, "acacia_log", Ingredient.of(Blocks.ACACIA_LOG));
                sawing(ReticulaBlocks.ACACIA_LOG_SLAB, 2, "acacia_log", Ingredient.of(Blocks.ACACIA_LOG));
                sawing(ReticulaBlocks.ACACIA_LOG_WALL, 1, "acacia_log", Ingredient.of(Blocks.ACACIA_LOG));
                sawing(ReticulaBlocks.STRIPPED_ACACIA_LOG_STAIRS, 1, "stripped_acacia_log", Ingredient.of(Blocks.STRIPPED_ACACIA_LOG));
                sawing(ReticulaBlocks.STRIPPED_ACACIA_LOG_SLAB, 2, "stripped_acacia_log", Ingredient.of(Blocks.STRIPPED_ACACIA_LOG));
                sawing(ReticulaBlocks.STRIPPED_ACACIA_LOG_WALL, 1, "stripped_acacia_log", Ingredient.of(Blocks.STRIPPED_ACACIA_LOG));

                sawing(Blocks.DARK_OAK_PLANKS, 4, "dark_oak_logs", this.tag(ItemTags.DARK_OAK_LOGS));
                sawing(Blocks.DARK_OAK_SLAB, 8, "dark_oak_logs", this.tag(ItemTags.DARK_OAK_LOGS));
                sawing(Blocks.DARK_OAK_STAIRS, 4, "dark_oak_logs", this.tag(ItemTags.DARK_OAK_LOGS));
                sawing(ReticulaBlocks.DARK_OAK_VERTICAL_SLAB, 8, "dark_oak_logs", this.tag(ItemTags.DARK_OAK_LOGS));
                sawing(ReticulaBlocks.DARK_OAK_WALL, 4, "dark_oak_logs", this.tag(ItemTags.DARK_OAK_LOGS));
                sawing(Blocks.DARK_OAK_FENCE, 4, "dark_oak_logs", this.tag(ItemTags.DARK_OAK_LOGS));
                sawing(Blocks.DARK_OAK_FENCE_GATE, 1, "dark_oak_logs", this.tag(ItemTags.DARK_OAK_LOGS));
                sawing(Blocks.DARK_OAK_DOOR, 2, "dark_oak_logs", this.tag(ItemTags.DARK_OAK_LOGS));
                sawing(Blocks.DARK_OAK_TRAPDOOR, 2, "dark_oak_logs", this.tag(ItemTags.DARK_OAK_LOGS));
                sawing(Blocks.DARK_OAK_BUTTON, 4, "dark_oak_logs", this.tag(ItemTags.DARK_OAK_LOGS));
                sawing(Blocks.DARK_OAK_PRESSURE_PLATE, 2, "dark_oak_logs", this.tag(ItemTags.DARK_OAK_LOGS));
                sawing(Blocks.DARK_OAK_SLAB, 2, "dark_oak_planks", Ingredient.of(Blocks.DARK_OAK_PLANKS));
                sawing(Blocks.DARK_OAK_STAIRS, 1, "dark_oak_planks", Ingredient.of(Blocks.DARK_OAK_PLANKS));
                sawing(ReticulaBlocks.DARK_OAK_VERTICAL_SLAB, 2, "dark_oak_planks", Ingredient.of(Blocks.DARK_OAK_PLANKS));
                sawing(ReticulaBlocks.DARK_OAK_WALL, 1, "dark_oak_planks", Ingredient.of(Blocks.DARK_OAK_PLANKS));
                sawing(Blocks.DARK_OAK_FENCE, 1, "dark_oak_planks", Ingredient.of(Blocks.DARK_OAK_PLANKS));
                sawing(Blocks.DARK_OAK_BUTTON, 1, "dark_oak_planks", Ingredient.of(Blocks.DARK_OAK_PLANKS));
                sawing(ReticulaBlocks.DARK_OAK_LOG_STAIRS, 1, "dark_oak_log", Ingredient.of(Blocks.DARK_OAK_LOG));
                sawing(ReticulaBlocks.DARK_OAK_LOG_SLAB, 2, "dark_oak_log", Ingredient.of(Blocks.DARK_OAK_LOG));
                sawing(ReticulaBlocks.DARK_OAK_LOG_WALL, 1, "dark_oak_log", Ingredient.of(Blocks.DARK_OAK_LOG));
                sawing(ReticulaBlocks.STRIPPED_DARK_OAK_LOG_STAIRS, 1, "stripped_dark_oak_log", Ingredient.of(Blocks.STRIPPED_DARK_OAK_LOG));
                sawing(ReticulaBlocks.STRIPPED_DARK_OAK_LOG_SLAB, 2, "stripped_dark_oak_log", Ingredient.of(Blocks.STRIPPED_DARK_OAK_LOG));
                sawing(ReticulaBlocks.STRIPPED_DARK_OAK_LOG_WALL, 1, "stripped_dark_oak_log", Ingredient.of(Blocks.STRIPPED_DARK_OAK_LOG));

                sawing(Blocks.MANGROVE_PLANKS, 4, "mangrove_logs", this.tag(ItemTags.MANGROVE_LOGS));
                sawing(Blocks.MANGROVE_SLAB, 8, "mangrove_logs", this.tag(ItemTags.MANGROVE_LOGS));
                sawing(Blocks.MANGROVE_STAIRS, 4, "mangrove_logs", this.tag(ItemTags.MANGROVE_LOGS));
                sawing(ReticulaBlocks.MANGROVE_VERTICAL_SLAB, 8, "mangrove_logs", this.tag(ItemTags.MANGROVE_LOGS));
                sawing(ReticulaBlocks.MANGROVE_WALL, 4, "mangrove_logs", this.tag(ItemTags.MANGROVE_LOGS));
                sawing(Blocks.MANGROVE_FENCE, 4, "mangrove_logs", this.tag(ItemTags.MANGROVE_LOGS));
                sawing(Blocks.MANGROVE_FENCE_GATE, 1, "mangrove_logs", this.tag(ItemTags.MANGROVE_LOGS));
                sawing(Blocks.MANGROVE_DOOR, 2, "mangrove_logs", this.tag(ItemTags.MANGROVE_LOGS));
                sawing(Blocks.MANGROVE_TRAPDOOR, 2, "mangrove_logs", this.tag(ItemTags.MANGROVE_LOGS));
                sawing(Blocks.MANGROVE_BUTTON, 4, "mangrove_logs", this.tag(ItemTags.MANGROVE_LOGS));
                sawing(Blocks.MANGROVE_PRESSURE_PLATE, 2, "mangrove_logs", this.tag(ItemTags.MANGROVE_LOGS));
                sawing(Blocks.MANGROVE_SLAB, 2, "mangrove_planks", Ingredient.of(Blocks.MANGROVE_PLANKS));
                sawing(Blocks.MANGROVE_STAIRS, 1, "mangrove_planks", Ingredient.of(Blocks.MANGROVE_PLANKS));
                sawing(ReticulaBlocks.MANGROVE_VERTICAL_SLAB, 2, "mangrove_planks", Ingredient.of(Blocks.MANGROVE_PLANKS));
                sawing(ReticulaBlocks.MANGROVE_WALL, 1, "mangrove_planks", Ingredient.of(Blocks.MANGROVE_PLANKS));
                sawing(Blocks.MANGROVE_FENCE, 1, "mangrove_planks", Ingredient.of(Blocks.MANGROVE_PLANKS));
                sawing(Blocks.MANGROVE_BUTTON, 1, "mangrove_planks", Ingredient.of(Blocks.MANGROVE_PLANKS));
                sawing(ReticulaBlocks.MANGROVE_LOG_STAIRS, 1, "mangrove_log", Ingredient.of(Blocks.MANGROVE_LOG));
                sawing(ReticulaBlocks.MANGROVE_LOG_SLAB, 2, "mangrove_log", Ingredient.of(Blocks.MANGROVE_LOG));
                sawing(ReticulaBlocks.MANGROVE_LOG_WALL, 1, "mangrove_log", Ingredient.of(Blocks.MANGROVE_LOG));
                sawing(ReticulaBlocks.STRIPPED_MANGROVE_LOG_STAIRS, 1, "stripped_mangrove_log", Ingredient.of(Blocks.STRIPPED_MANGROVE_LOG));
                sawing(ReticulaBlocks.STRIPPED_MANGROVE_LOG_SLAB, 2, "stripped_mangrove_log", Ingredient.of(Blocks.STRIPPED_MANGROVE_LOG));
                sawing(ReticulaBlocks.STRIPPED_MANGROVE_LOG_WALL, 1, "stripped_mangrove_log", Ingredient.of(Blocks.STRIPPED_MANGROVE_LOG));

                sawing(Blocks.CHERRY_PLANKS, 4, "cherry_logs", this.tag(ItemTags.CHERRY_LOGS));
                sawing(Blocks.CHERRY_SLAB, 8, "cherry_logs", this.tag(ItemTags.CHERRY_LOGS));
                sawing(Blocks.CHERRY_STAIRS, 4, "cherry_logs", this.tag(ItemTags.CHERRY_LOGS));
                sawing(ReticulaBlocks.CHERRY_VERTICAL_SLAB, 8, "cherry_logs", this.tag(ItemTags.CHERRY_LOGS));
                sawing(ReticulaBlocks.CHERRY_WALL, 4, "cherry_logs", this.tag(ItemTags.CHERRY_LOGS));
                sawing(Blocks.CHERRY_FENCE, 4, "cherry_logs", this.tag(ItemTags.CHERRY_LOGS));
                sawing(Blocks.CHERRY_FENCE_GATE, 1, "cherry_logs", this.tag(ItemTags.CHERRY_LOGS));
                sawing(Blocks.CHERRY_DOOR, 2, "cherry_logs", this.tag(ItemTags.CHERRY_LOGS));
                sawing(Blocks.CHERRY_TRAPDOOR, 2, "cherry_logs", this.tag(ItemTags.CHERRY_LOGS));
                sawing(Blocks.CHERRY_BUTTON, 4, "cherry_logs", this.tag(ItemTags.CHERRY_LOGS));
                sawing(Blocks.CHERRY_PRESSURE_PLATE, 2, "cherry_logs", this.tag(ItemTags.CHERRY_LOGS));
                sawing(Blocks.CHERRY_SLAB, 2, "cherry_planks", Ingredient.of(Blocks.CHERRY_PLANKS));
                sawing(Blocks.CHERRY_STAIRS, 1, "cherry_planks", Ingredient.of(Blocks.CHERRY_PLANKS));
                sawing(ReticulaBlocks.CHERRY_VERTICAL_SLAB, 2, "cherry_planks", Ingredient.of(Blocks.CHERRY_PLANKS));
                sawing(ReticulaBlocks.CHERRY_WALL, 1, "cherry_planks", Ingredient.of(Blocks.CHERRY_PLANKS));
                sawing(Blocks.CHERRY_FENCE, 1, "cherry_planks", Ingredient.of(Blocks.CHERRY_PLANKS));
                sawing(Blocks.CHERRY_BUTTON, 1, "cherry_planks", Ingredient.of(Blocks.CHERRY_PLANKS));
                sawing(ReticulaBlocks.CHERRY_LOG_STAIRS, 1, "cherry_log", Ingredient.of(Blocks.CHERRY_LOG));
                sawing(ReticulaBlocks.CHERRY_LOG_SLAB, 2, "cherry_log", Ingredient.of(Blocks.CHERRY_LOG));
                sawing(ReticulaBlocks.CHERRY_LOG_WALL, 1, "cherry_log", Ingredient.of(Blocks.CHERRY_LOG));
                sawing(ReticulaBlocks.STRIPPED_CHERRY_LOG_STAIRS, 1, "stripped_cherry_log", Ingredient.of(Blocks.STRIPPED_CHERRY_LOG));
                sawing(ReticulaBlocks.STRIPPED_CHERRY_LOG_SLAB, 2, "stripped_cherry_log", Ingredient.of(Blocks.STRIPPED_CHERRY_LOG));
                sawing(ReticulaBlocks.STRIPPED_CHERRY_LOG_WALL, 1, "stripped_cherry_log", Ingredient.of(Blocks.STRIPPED_CHERRY_LOG));

                sawing(Blocks.PALE_OAK_PLANKS, 4, "pale_oak_logs", this.tag(ItemTags.PALE_OAK_LOGS));
                sawing(Blocks.PALE_OAK_SLAB, 8, "pale_oak_logs", this.tag(ItemTags.PALE_OAK_LOGS));
                sawing(Blocks.PALE_OAK_STAIRS, 4, "pale_oak_logs", this.tag(ItemTags.PALE_OAK_LOGS));
                sawing(ReticulaBlocks.PALE_OAK_VERTICAL_SLAB, 8, "pale_oak_logs", this.tag(ItemTags.PALE_OAK_LOGS));
                sawing(ReticulaBlocks.PALE_OAK_WALL, 4, "pale_oak_logs", this.tag(ItemTags.PALE_OAK_LOGS));
                sawing(Blocks.PALE_OAK_FENCE, 4, "pale_oak_logs", this.tag(ItemTags.PALE_OAK_LOGS));
                sawing(Blocks.PALE_OAK_FENCE_GATE, 1, "pale_oak_logs", this.tag(ItemTags.PALE_OAK_LOGS));
                sawing(Blocks.PALE_OAK_DOOR, 2, "pale_oak_logs", this.tag(ItemTags.PALE_OAK_LOGS));
                sawing(Blocks.PALE_OAK_TRAPDOOR, 2, "pale_oak_logs", this.tag(ItemTags.PALE_OAK_LOGS));
                sawing(Blocks.PALE_OAK_BUTTON, 4, "pale_oak_logs", this.tag(ItemTags.PALE_OAK_LOGS));
                sawing(Blocks.PALE_OAK_PRESSURE_PLATE, 2, "pale_oak_logs", this.tag(ItemTags.PALE_OAK_LOGS));
                sawing(Blocks.PALE_OAK_SLAB, 2, "pale_oak_planks", Ingredient.of(Blocks.PALE_OAK_PLANKS));
                sawing(Blocks.PALE_OAK_STAIRS, 1, "pale_oak_planks", Ingredient.of(Blocks.PALE_OAK_PLANKS));
                sawing(ReticulaBlocks.PALE_OAK_VERTICAL_SLAB, 2, "pale_oak_planks", Ingredient.of(Blocks.PALE_OAK_PLANKS));
                sawing(ReticulaBlocks.PALE_OAK_WALL, 1, "pale_oak_planks", Ingredient.of(Blocks.PALE_OAK_PLANKS));
                sawing(Blocks.PALE_OAK_FENCE, 1, "pale_oak_planks", Ingredient.of(Blocks.PALE_OAK_PLANKS));
                sawing(Blocks.PALE_OAK_BUTTON, 1, "pale_oak_planks", Ingredient.of(Blocks.PALE_OAK_PLANKS));
                sawing(ReticulaBlocks.PALE_OAK_LOG_STAIRS, 1, "pale_oak_log", Ingredient.of(Blocks.PALE_OAK_LOG));
                sawing(ReticulaBlocks.PALE_OAK_LOG_SLAB, 2, "pale_oak_log", Ingredient.of(Blocks.PALE_OAK_LOG));
                sawing(ReticulaBlocks.PALE_OAK_LOG_WALL, 1, "pale_oak_log", Ingredient.of(Blocks.PALE_OAK_LOG));
                sawing(ReticulaBlocks.STRIPPED_PALE_OAK_LOG_STAIRS, 1, "stripped_pale_oak_log", Ingredient.of(Blocks.STRIPPED_PALE_OAK_LOG));
                sawing(ReticulaBlocks.STRIPPED_PALE_OAK_LOG_SLAB, 2, "stripped_pale_oak_log", Ingredient.of(Blocks.STRIPPED_PALE_OAK_LOG));
                sawing(ReticulaBlocks.STRIPPED_PALE_OAK_LOG_WALL, 1, "stripped_pale_oak_log", Ingredient.of(Blocks.STRIPPED_PALE_OAK_LOG));

                sawing(Blocks.POPLAR_PLANKS, 4, "poplar_logs", this.tag(ItemTags.POPLAR_LOGS));
                sawing(Blocks.POPLAR_SLAB, 8, "poplar_logs", this.tag(ItemTags.POPLAR_LOGS));
                sawing(Blocks.POPLAR_STAIRS, 4, "poplar_logs", this.tag(ItemTags.POPLAR_LOGS));
                sawing(ReticulaBlocks.POPLAR_VERTICAL_SLAB, 8, "poplar_logs", this.tag(ItemTags.POPLAR_LOGS));
                sawing(ReticulaBlocks.POPLAR_WALL, 4, "poplar_logs", this.tag(ItemTags.POPLAR_LOGS));
                sawing(Blocks.POPLAR_FENCE, 4, "poplar_logs", this.tag(ItemTags.POPLAR_LOGS));
                sawing(Blocks.POPLAR_FENCE_GATE, 1, "poplar_logs", this.tag(ItemTags.POPLAR_LOGS));
                sawing(Blocks.POPLAR_DOOR, 2, "poplar_logs", this.tag(ItemTags.POPLAR_LOGS));
                sawing(Blocks.POPLAR_TRAPDOOR, 2, "poplar_logs", this.tag(ItemTags.POPLAR_LOGS));
                sawing(Blocks.POPLAR_BUTTON, 4, "poplar_logs", this.tag(ItemTags.POPLAR_LOGS));
                sawing(Blocks.POPLAR_PRESSURE_PLATE, 2, "poplar_logs", this.tag(ItemTags.POPLAR_LOGS));
                sawing(Blocks.POPLAR_SLAB, 2, "poplar_planks", Ingredient.of(Blocks.POPLAR_PLANKS));
                sawing(Blocks.POPLAR_STAIRS, 1, "poplar_planks", Ingredient.of(Blocks.POPLAR_PLANKS));
                sawing(ReticulaBlocks.POPLAR_VERTICAL_SLAB, 2, "poplar_planks", Ingredient.of(Blocks.POPLAR_PLANKS));
                sawing(ReticulaBlocks.POPLAR_WALL, 1, "poplar_planks", Ingredient.of(Blocks.POPLAR_PLANKS));
                sawing(Blocks.POPLAR_FENCE, 1, "poplar_planks", Ingredient.of(Blocks.POPLAR_PLANKS));
                sawing(Blocks.POPLAR_BUTTON, 1, "poplar_planks", Ingredient.of(Blocks.POPLAR_PLANKS));
                sawing(ReticulaBlocks.POPLAR_LOG_STAIRS, 1, "poplar_log", Ingredient.of(Blocks.POPLAR_LOG));
                sawing(ReticulaBlocks.POPLAR_LOG_SLAB, 2, "poplar_log", Ingredient.of(Blocks.POPLAR_LOG));
                sawing(ReticulaBlocks.POPLAR_LOG_WALL, 1, "poplar_log", Ingredient.of(Blocks.POPLAR_LOG));
                sawing(ReticulaBlocks.STRIPPED_POPLAR_LOG_STAIRS, 1, "stripped_poplar_log", Ingredient.of(Blocks.STRIPPED_POPLAR_LOG));
                sawing(ReticulaBlocks.STRIPPED_POPLAR_LOG_SLAB, 2, "stripped_poplar_log", Ingredient.of(Blocks.STRIPPED_POPLAR_LOG));
                sawing(ReticulaBlocks.STRIPPED_POPLAR_LOG_WALL, 1, "stripped_poplar_log", Ingredient.of(Blocks.STRIPPED_POPLAR_LOG));
                sawing(ReticulaBlocks.HARDWOOD_LOG_STAIRS, 1, "hardwood_log", Ingredient.of(ReticulaBlocks.HARDWOOD_LOG));
                sawing(ReticulaBlocks.HARDWOOD_LOG_SLAB, 2, "hardwood_log", Ingredient.of(ReticulaBlocks.HARDWOOD_LOG));
                sawing(ReticulaBlocks.HARDWOOD_LOG_WALL, 1, "hardwood_log", Ingredient.of(ReticulaBlocks.HARDWOOD_LOG));
                sawing(ReticulaBlocks.STRIPPED_HARDWOOD_LOG_STAIRS, 1, "stripped_hardwood_log", Ingredient.of(ReticulaBlocks.STRIPPED_HARDWOOD_LOG));
                sawing(ReticulaBlocks.STRIPPED_HARDWOOD_LOG_SLAB, 2, "stripped_hardwood_log", Ingredient.of(ReticulaBlocks.STRIPPED_HARDWOOD_LOG));
                sawing(ReticulaBlocks.STRIPPED_HARDWOOD_LOG_WALL, 1, "stripped_hardwood_log", Ingredient.of(ReticulaBlocks.STRIPPED_HARDWOOD_LOG));
                sawing(ReticulaBlocks.SOFTWOOD_LOG_STAIRS, 1, "softwood_log", Ingredient.of(ReticulaBlocks.SOFTWOOD_LOG));
                sawing(ReticulaBlocks.SOFTWOOD_LOG_SLAB, 2, "softwood_log", Ingredient.of(ReticulaBlocks.SOFTWOOD_LOG));
                sawing(ReticulaBlocks.SOFTWOOD_LOG_WALL, 1, "softwood_log", Ingredient.of(ReticulaBlocks.SOFTWOOD_LOG));
                sawing(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_STAIRS, 1, "stripped_softwood_log", Ingredient.of(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG));
                sawing(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_SLAB, 2, "stripped_softwood_log", Ingredient.of(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG));
                sawing(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_WALL, 1, "stripped_softwood_log", Ingredient.of(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG));

                sawing(Blocks.CRIMSON_PLANKS, 4, "crimson_stems", this.tag(ItemTags.CRIMSON_STEMS));
                sawing(Blocks.CRIMSON_SLAB, 8, "crimson_stems", this.tag(ItemTags.CRIMSON_STEMS));
                sawing(Blocks.CRIMSON_STAIRS, 4, "crimson_stems", this.tag(ItemTags.CRIMSON_STEMS));
                sawing(ReticulaBlocks.CRIMSON_VERTICAL_SLAB, 8, "crimson_stems", this.tag(ItemTags.CRIMSON_STEMS));
                sawing(ReticulaBlocks.CRIMSON_WALL, 4, "crimson_stems", this.tag(ItemTags.CRIMSON_STEMS));
                sawing(Blocks.CRIMSON_FENCE, 4, "crimson_stems", this.tag(ItemTags.CRIMSON_STEMS));
                sawing(Blocks.CRIMSON_FENCE_GATE, 1, "crimson_stems", this.tag(ItemTags.CRIMSON_STEMS));
                sawing(Blocks.CRIMSON_DOOR, 2, "crimson_stems", this.tag(ItemTags.CRIMSON_STEMS));
                sawing(Blocks.CRIMSON_TRAPDOOR, 2, "crimson_stems", this.tag(ItemTags.CRIMSON_STEMS));
                sawing(Blocks.CRIMSON_BUTTON, 4, "crimson_stems", this.tag(ItemTags.CRIMSON_STEMS));
                sawing(Blocks.CRIMSON_PRESSURE_PLATE, 2, "crimson_stems", this.tag(ItemTags.CRIMSON_STEMS));
                sawing(Blocks.CRIMSON_SLAB, 2, "crimson_planks", Ingredient.of(Blocks.CRIMSON_PLANKS));
                sawing(Blocks.CRIMSON_STAIRS, 1, "crimson_planks", Ingredient.of(Blocks.CRIMSON_PLANKS));
                sawing(ReticulaBlocks.CRIMSON_VERTICAL_SLAB, 2, "crimson_planks", Ingredient.of(Blocks.CRIMSON_PLANKS));
                sawing(ReticulaBlocks.CRIMSON_WALL, 1, "crimson_planks", Ingredient.of(Blocks.CRIMSON_PLANKS));
                sawing(Blocks.CRIMSON_FENCE, 1, "crimson_planks", Ingredient.of(Blocks.CRIMSON_PLANKS));
                sawing(Blocks.CRIMSON_BUTTON, 1, "crimson_planks", Ingredient.of(Blocks.CRIMSON_PLANKS));
                sawing(ReticulaBlocks.CRIMSON_STEM_STAIRS, 1, "crimson_stem", Ingredient.of(Blocks.CRIMSON_STEM));
                sawing(ReticulaBlocks.CRIMSON_STEM_SLAB, 2, "crimson_stem", Ingredient.of(Blocks.CRIMSON_STEM));
                sawing(ReticulaBlocks.CRIMSON_STEM_WALL, 1, "crimson_stem", Ingredient.of(Blocks.CRIMSON_STEM));
                sawing(ReticulaBlocks.STRIPPED_CRIMSON_STEM_STAIRS, 1, "stripped_crimson_stem", Ingredient.of(Blocks.STRIPPED_CRIMSON_STEM));
                sawing(ReticulaBlocks.STRIPPED_CRIMSON_STEM_SLAB, 2, "stripped_crimson_stem", Ingredient.of(Blocks.STRIPPED_CRIMSON_STEM));
                sawing(ReticulaBlocks.STRIPPED_CRIMSON_STEM_WALL, 1, "stripped_crimson_stem", Ingredient.of(Blocks.STRIPPED_CRIMSON_STEM));

                sawing(Blocks.WARPED_PLANKS, 4, "warped_stems", this.tag(ItemTags.WARPED_STEMS));
                sawing(Blocks.WARPED_SLAB, 8, "warped_stems", this.tag(ItemTags.WARPED_STEMS));
                sawing(Blocks.WARPED_STAIRS, 4, "warped_stems", this.tag(ItemTags.WARPED_STEMS));
                sawing(ReticulaBlocks.WARPED_VERTICAL_SLAB, 8, "warped_stems", this.tag(ItemTags.WARPED_STEMS));
                sawing(ReticulaBlocks.WARPED_WALL, 4, "warped_stems", this.tag(ItemTags.WARPED_STEMS));
                sawing(Blocks.WARPED_FENCE, 4, "warped_stems", this.tag(ItemTags.WARPED_STEMS));
                sawing(Blocks.WARPED_FENCE_GATE, 1, "warped_stems", this.tag(ItemTags.WARPED_STEMS));
                sawing(Blocks.WARPED_DOOR, 2, "warped_stems", this.tag(ItemTags.WARPED_STEMS));
                sawing(Blocks.WARPED_TRAPDOOR, 2, "warped_stems", this.tag(ItemTags.WARPED_STEMS));
                sawing(Blocks.WARPED_BUTTON, 4, "warped_stems", this.tag(ItemTags.WARPED_STEMS));
                sawing(Blocks.WARPED_PRESSURE_PLATE, 2, "warped_stems", this.tag(ItemTags.WARPED_STEMS));
                sawing(Blocks.WARPED_SLAB, 2, "warped_planks", Ingredient.of(Blocks.WARPED_PLANKS));
                sawing(Blocks.WARPED_STAIRS, 1, "warped_planks", Ingredient.of(Blocks.WARPED_PLANKS));
                sawing(ReticulaBlocks.WARPED_VERTICAL_SLAB, 2, "warped_planks", Ingredient.of(Blocks.WARPED_PLANKS));
                sawing(ReticulaBlocks.WARPED_WALL, 1, "warped_planks", Ingredient.of(Blocks.WARPED_PLANKS));
                sawing(Blocks.WARPED_FENCE, 1, "warped_planks", Ingredient.of(Blocks.WARPED_PLANKS));
                sawing(Blocks.WARPED_BUTTON, 1, "warped_planks", Ingredient.of(Blocks.WARPED_PLANKS));
                sawing(ReticulaBlocks.WARPED_STEM_STAIRS, 1, "warped_stem", Ingredient.of(Blocks.WARPED_STEM));
                sawing(ReticulaBlocks.WARPED_STEM_SLAB, 2, "warped_stem", Ingredient.of(Blocks.WARPED_STEM));
                sawing(ReticulaBlocks.WARPED_STEM_WALL, 1, "warped_stem", Ingredient.of(Blocks.WARPED_STEM));
                sawing(ReticulaBlocks.STRIPPED_WARPED_STEM_STAIRS, 1, "stripped_warped_stem", Ingredient.of(Blocks.STRIPPED_WARPED_STEM));
                sawing(ReticulaBlocks.STRIPPED_WARPED_STEM_SLAB, 2, "stripped_warped_stem", Ingredient.of(Blocks.STRIPPED_WARPED_STEM));
                sawing(ReticulaBlocks.STRIPPED_WARPED_STEM_WALL, 1, "stripped_warped_stem", Ingredient.of(Blocks.STRIPPED_WARPED_STEM));

                sawing(Blocks.BAMBOO_PLANKS, 2, "bamboo_blocks", this.tag(ItemTags.BAMBOO_BLOCKS));
                sawing(Blocks.BAMBOO_SLAB, 4, "bamboo_blocks", this.tag(ItemTags.BAMBOO_BLOCKS));
                sawing(Blocks.BAMBOO_STAIRS, 2, "bamboo_blocks", this.tag(ItemTags.BAMBOO_BLOCKS));
                sawing(ReticulaBlocks.BAMBOO_VERTICAL_SLAB, 4, "bamboo_blocks", this.tag(ItemTags.BAMBOO_BLOCKS));
                sawing(ReticulaBlocks.BAMBOO_WALL, 2, "bamboo_blocks", this.tag(ItemTags.BAMBOO_BLOCKS));
                sawing(Blocks.BAMBOO_FENCE, 2, "bamboo_blocks", this.tag(ItemTags.BAMBOO_BLOCKS));
                sawing(Blocks.BAMBOO_FENCE_GATE, 1, "bamboo_blocks", this.tag(ItemTags.BAMBOO_BLOCKS));
                sawing(Blocks.BAMBOO_DOOR, 1, "bamboo_blocks", this.tag(ItemTags.BAMBOO_BLOCKS));
                sawing(Blocks.BAMBOO_TRAPDOOR, 1, "bamboo_blocks", this.tag(ItemTags.BAMBOO_BLOCKS));
                sawing(Blocks.BAMBOO_BUTTON, 2, "bamboo_blocks", this.tag(ItemTags.BAMBOO_BLOCKS));
                sawing(Blocks.BAMBOO_PRESSURE_PLATE, 1, "bamboo_blocks", this.tag(ItemTags.BAMBOO_BLOCKS));
                sawing(Blocks.BAMBOO_SLAB, 2, "bamboo_planks", Ingredient.of(Blocks.BAMBOO_PLANKS));
                sawing(Blocks.BAMBOO_STAIRS, 1, "bamboo_planks", Ingredient.of(Blocks.BAMBOO_PLANKS));
                sawing(ReticulaBlocks.BAMBOO_VERTICAL_SLAB, 2, "bamboo_planks", Ingredient.of(Blocks.BAMBOO_PLANKS));
                sawing(ReticulaBlocks.BAMBOO_WALL, 1, "bamboo_planks", Ingredient.of(Blocks.BAMBOO_PLANKS));
                sawing(Blocks.BAMBOO_FENCE, 1, "bamboo_planks", Ingredient.of(Blocks.BAMBOO_PLANKS));
                sawing(Blocks.BAMBOO_BUTTON, 1, "bamboo_planks", Ingredient.of(Blocks.BAMBOO_PLANKS));
                sawing(Blocks.BAMBOO_MOSAIC, 1, "bamboo_planks", Ingredient.of(Blocks.BAMBOO_PLANKS));
                sawing(Blocks.BAMBOO_MOSAIC_SLAB, 2, "bamboo_mosaic", Ingredient.of(Blocks.BAMBOO_MOSAIC));
                sawing(Blocks.BAMBOO_MOSAIC_STAIRS, 1, "bamboo_mosaic", Ingredient.of(Blocks.BAMBOO_MOSAIC));
                sawing(ReticulaBlocks.BAMBOO_MOSAIC_VERTICAL_SLAB, 2, "bamboo_mosaic", Ingredient.of(Blocks.BAMBOO_MOSAIC));
                sawing(ReticulaBlocks.BAMBOO_BLOCK_STAIRS, 1, "bamboo_block", Ingredient.of(Blocks.BAMBOO_BLOCK));
                sawing(ReticulaBlocks.BAMBOO_BLOCK_SLAB, 2, "bamboo_block", Ingredient.of(Blocks.BAMBOO_BLOCK));
                sawing(ReticulaBlocks.BAMBOO_BLOCK_WALL, 1, "bamboo_block", Ingredient.of(Blocks.BAMBOO_BLOCK));
                sawing(ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_STAIRS, 1, "stripped_bamboo_block", Ingredient.of(Blocks.STRIPPED_BAMBOO_BLOCK));
                sawing(ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_SLAB, 2, "stripped_bamboo_block", Ingredient.of(Blocks.STRIPPED_BAMBOO_BLOCK));
                sawing(ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_WALL, 1, "stripped_bamboo_block", Ingredient.of(Blocks.STRIPPED_BAMBOO_BLOCK));

                sawing(ReticulaBlocks.HARDWOOD_PLANKS, 4, "hardwood_logs", this.tag(HARDWOOD_LOGS));
                sawing(ReticulaBlocks.HARDWOOD_SLAB, 8, "hardwood_logs", this.tag(HARDWOOD_LOGS));
                sawing(ReticulaBlocks.HARDWOOD_STAIRS, 4, "hardwood_logs", this.tag(HARDWOOD_LOGS));
                sawing(ReticulaBlocks.HARDWOOD_VERTICAL_SLAB, 8, "hardwood_logs", this.tag(HARDWOOD_LOGS));
                sawing(ReticulaBlocks.HARDWOOD_WALL, 4, "hardwood_logs", this.tag(HARDWOOD_LOGS));
                sawing(ReticulaBlocks.HARDWOOD_FENCE, 4, "hardwood_logs", this.tag(HARDWOOD_LOGS));
                sawing(ReticulaBlocks.HARDWOOD_FENCE_GATE, 1, "hardwood_logs", this.tag(HARDWOOD_LOGS));
                sawing(ReticulaBlocks.HARDWOOD_DOOR, 2, "hardwood_logs", this.tag(HARDWOOD_LOGS));
                sawing(ReticulaBlocks.HARDWOOD_TRAPDOOR, 2, "hardwood_logs", this.tag(HARDWOOD_LOGS));
                sawing(ReticulaBlocks.HARDWOOD_BUTTON, 4, "hardwood_logs", this.tag(HARDWOOD_LOGS));
                sawing(ReticulaBlocks.HARDWOOD_PRESSURE_PLATE, 2, "hardwood_logs", this.tag(HARDWOOD_LOGS));
                sawing(ReticulaBlocks.HARDWOOD_SLAB, 2, "hardwood_planks", Ingredient.of(ReticulaBlocks.HARDWOOD_PLANKS));
                sawing(ReticulaBlocks.HARDWOOD_STAIRS, 1, "hardwood_planks", Ingredient.of(ReticulaBlocks.HARDWOOD_PLANKS));
                sawing(ReticulaBlocks.HARDWOOD_VERTICAL_SLAB, 2, "hardwood_planks", Ingredient.of(ReticulaBlocks.HARDWOOD_PLANKS));
                sawing(ReticulaBlocks.HARDWOOD_WALL, 1, "hardwood_planks", Ingredient.of(ReticulaBlocks.HARDWOOD_PLANKS));
                sawing(ReticulaBlocks.HARDWOOD_FENCE, 1, "hardwood_planks", Ingredient.of(ReticulaBlocks.HARDWOOD_PLANKS));
                sawing(ReticulaBlocks.HARDWOOD_BUTTON, 1, "hardwood_planks", Ingredient.of(ReticulaBlocks.HARDWOOD_PLANKS));

                sawing(ReticulaBlocks.SOFTWOOD_PLANKS, 4, "softwood_logs", this.tag(SOFTWOOD_LOGS));
                sawing(ReticulaBlocks.SOFTWOOD_SLAB, 8, "softwood_logs", this.tag(SOFTWOOD_LOGS));
                sawing(ReticulaBlocks.SOFTWOOD_STAIRS, 4, "softwood_logs", this.tag(SOFTWOOD_LOGS));
                sawing(ReticulaBlocks.SOFTWOOD_VERTICAL_SLAB, 8, "softwood_logs", this.tag(SOFTWOOD_LOGS));
                sawing(ReticulaBlocks.SOFTWOOD_WALL, 4, "softwood_logs", this.tag(SOFTWOOD_LOGS));
                sawing(ReticulaBlocks.SOFTWOOD_FENCE, 4, "softwood_logs", this.tag(SOFTWOOD_LOGS));
                sawing(ReticulaBlocks.SOFTWOOD_FENCE_GATE, 1, "softwood_logs", this.tag(SOFTWOOD_LOGS));
                sawing(ReticulaBlocks.SOFTWOOD_DOOR, 2, "softwood_logs", this.tag(SOFTWOOD_LOGS));
                sawing(ReticulaBlocks.SOFTWOOD_TRAPDOOR, 2, "softwood_logs", this.tag(SOFTWOOD_LOGS));
                sawing(ReticulaBlocks.SOFTWOOD_BUTTON, 4, "softwood_logs", this.tag(SOFTWOOD_LOGS));
                sawing(ReticulaBlocks.SOFTWOOD_PRESSURE_PLATE, 2, "softwood_logs", this.tag(SOFTWOOD_LOGS));
                sawing(ReticulaBlocks.SOFTWOOD_SLAB, 2, "softwood_planks", Ingredient.of(ReticulaBlocks.SOFTWOOD_PLANKS));
                sawing(ReticulaBlocks.SOFTWOOD_STAIRS, 1, "softwood_planks", Ingredient.of(ReticulaBlocks.SOFTWOOD_PLANKS));
                sawing(ReticulaBlocks.SOFTWOOD_VERTICAL_SLAB, 2, "softwood_planks", Ingredient.of(ReticulaBlocks.SOFTWOOD_PLANKS));
                sawing(ReticulaBlocks.SOFTWOOD_WALL, 1, "softwood_planks", Ingredient.of(ReticulaBlocks.SOFTWOOD_PLANKS));
                sawing(ReticulaBlocks.SOFTWOOD_FENCE, 1, "softwood_planks", Ingredient.of(ReticulaBlocks.SOFTWOOD_PLANKS));
                sawing(ReticulaBlocks.SOFTWOOD_BUTTON, 1, "softwood_planks", Ingredient.of(ReticulaBlocks.SOFTWOOD_PLANKS));

                sawing(ReticulaBlocks.JELLYPALM_PLANKS, 4, "jellypalm_logs", Ingredient.of(ReticulaBlocks.JELLYPALM_LOG, ReticulaBlocks.STRIPPED_JELLYPALM_LOG, ReticulaBlocks.JELLYPALM_WOOD, ReticulaBlocks.STRIPPED_JELLYPALM_WOOD));

                sawing(ReticulaBlocks.MAPLE_PLANKS, 4, "maple_logs", Ingredient.of(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG, ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD));
                sawing(ReticulaBlocks.MAPLE_SLAB, 8, "maple_logs", Ingredient.of(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG, ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD));
                sawing(ReticulaBlocks.MAPLE_STAIRS, 4, "maple_logs", Ingredient.of(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG, ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD));
                sawing(ReticulaBlocks.MAPLE_VERTICAL_SLAB, 8, "maple_logs", Ingredient.of(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG, ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD));
                sawing(ReticulaBlocks.MAPLE_WALL, 4, "maple_logs", Ingredient.of(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG, ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD));
                sawing(ReticulaBlocks.MAPLE_FENCE, 4, "maple_logs", Ingredient.of(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG, ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD));
                sawing(ReticulaBlocks.MAPLE_FENCE_GATE, 1, "maple_logs", Ingredient.of(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG, ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD));
                sawing(ReticulaBlocks.MAPLE_DOOR, 2, "maple_logs", Ingredient.of(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG, ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD));
                sawing(ReticulaBlocks.MAPLE_TRAPDOOR, 2, "maple_logs", Ingredient.of(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG, ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD));
                sawing(ReticulaBlocks.MAPLE_BUTTON, 4, "maple_logs", Ingredient.of(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG, ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD));
                sawing(ReticulaBlocks.MAPLE_PRESSURE_PLATE, 2, "maple_logs", Ingredient.of(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG, ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD));
                sawing(ReticulaBlocks.MAPLE_SLAB, 2, "maple_planks", Ingredient.of(ReticulaBlocks.MAPLE_PLANKS));
                sawing(ReticulaBlocks.MAPLE_STAIRS, 1, "maple_planks", Ingredient.of(ReticulaBlocks.MAPLE_PLANKS));
                sawing(ReticulaBlocks.MAPLE_VERTICAL_SLAB, 2, "maple_planks", Ingredient.of(ReticulaBlocks.MAPLE_PLANKS));
                sawing(ReticulaBlocks.MAPLE_WALL, 1, "maple_planks", Ingredient.of(ReticulaBlocks.MAPLE_PLANKS));
                sawing(ReticulaBlocks.MAPLE_FENCE, 1, "maple_planks", Ingredient.of(ReticulaBlocks.MAPLE_PLANKS));
                sawing(ReticulaBlocks.MAPLE_BUTTON, 1, "maple_planks", Ingredient.of(ReticulaBlocks.MAPLE_PLANKS));
                sawing(ReticulaBlocks.MAPLE_LOG_STAIRS, 1, "maple_log", Ingredient.of(ReticulaBlocks.MAPLE_LOG));
                sawing(ReticulaBlocks.MAPLE_LOG_SLAB, 2, "maple_log", Ingredient.of(ReticulaBlocks.MAPLE_LOG));
                sawing(ReticulaBlocks.MAPLE_LOG_WALL, 1, "maple_log", Ingredient.of(ReticulaBlocks.MAPLE_LOG));
                sawing(ReticulaBlocks.STRIPPED_MAPLE_LOG_STAIRS, 1, "stripped_maple_log", Ingredient.of(ReticulaBlocks.STRIPPED_MAPLE_LOG));
                sawing(ReticulaBlocks.STRIPPED_MAPLE_LOG_SLAB, 2, "stripped_maple_log", Ingredient.of(ReticulaBlocks.STRIPPED_MAPLE_LOG));
                sawing(ReticulaBlocks.STRIPPED_MAPLE_LOG_WALL, 1, "stripped_maple_log", Ingredient.of(ReticulaBlocks.STRIPPED_MAPLE_LOG));
                sawingHandle(Blocks.OAK_PLANKS, HandleWood.vanilla("oak"));
                sawingHandle(Blocks.SPRUCE_PLANKS, HandleWood.vanilla("spruce"));
                sawingHandle(Blocks.BIRCH_PLANKS, HandleWood.vanilla("birch"));
                sawingHandle(Blocks.JUNGLE_PLANKS, HandleWood.vanilla("jungle"));
                sawingHandle(Blocks.ACACIA_PLANKS, HandleWood.vanilla("acacia"));
                sawingHandle(Blocks.DARK_OAK_PLANKS, HandleWood.vanilla("dark_oak"));
                sawingHandle(Blocks.CHERRY_PLANKS, HandleWood.vanilla("cherry"));
                sawingHandle(Blocks.PALE_OAK_PLANKS, HandleWood.vanilla("pale_oak"));
                sawingHandle(Blocks.MANGROVE_PLANKS, HandleWood.vanilla("mangrove"));
                sawingHandle(Blocks.POPLAR_PLANKS, HandleWood.vanilla("poplar"));
                sawingHandle(ReticulaBlocks.HARDWOOD_PLANKS, HandleWood.reticula("hardwood"));
                sawingHandle(ReticulaBlocks.SOFTWOOD_PLANKS, HandleWood.reticula("softwood"));
                sawingHandle(ReticulaBlocks.MAPLE_PLANKS, HandleWood.reticula("maple"));
                sawingHandle(Blocks.BAMBOO_PLANKS, HandleWood.vanilla("bamboo"));
                sawingHandle(Blocks.CRIMSON_PLANKS, HandleWood.vanilla("crimson"));
                sawingHandle(Blocks.WARPED_PLANKS, HandleWood.vanilla("warped"));
            }

            private void infusing(final ResourceKey<Enchantment> key) {
                final Holder<Enchantment> enchantment = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
                final int maxLevel = enchantment.value().getMaxLevel();
                for (int level = 1; level <= maxLevel; level++) {
                    this.output.accept(ResourceKey.create(Registries.RECIPE, Reticula.id("infusing/" + key.identifier().getPath() + "_" + level)),
                            new InfusingRecipe(enchantment, level, InfusingRecipe.defaultLapis(level), InfusingRecipe.defaultExperience(level, maxLevel),
                                    InfusingRecipe.defaultExperienceBottles(level, maxLevel), InfusingRecipe.defaultBookshelves(level, maxLevel)), null);
                }
            }

            private void sawing(final ItemLike result, final int count, final String from, final Ingredient ingredient) {
                this.output.accept(ResourceKey.create(Registries.RECIPE, Reticula.id("sawmill/" + getItemName(result) + "_from_" + from)),
                        new SawmillRecipe(new Recipe.CommonInfo(true), ingredient, new ItemStackTemplate(result.asItem(), count)), null);
            }

            private void sawingHandle(final ItemLike planks, final HandleWood wood) {
                this.output.accept(ResourceKey.create(Registries.RECIPE, Reticula.id("sawmill/" + wood.wood().getPath() + "_tool_handle_from_" + getItemName(planks))),
                        new SawmillRecipe(new Recipe.CommonInfo(true), Ingredient.of(planks),
                                new ItemStackTemplate(ReticulaItems.TOOL_HANDLE.builtInRegistryHolder(), 2, DataComponentPatch.builder().set(ReticulaDataComponents.HANDLE_WOOD, wood).build())), null);
            }

            private void tabletCopy(final Item tablet) {
                shaped(RecipeCategory.MISC, tablet, 2)
                        .define('L', Items.LAPIS_LAZULI)
                        .define('T', tablet)
                        .define('B', ReticulaItems.BLANK_TABLET)
                        .pattern("LLL")
                        .pattern("LTL")
                        .pattern("LBL")
                        .unlockedBy(getHasName(tablet), has(tablet))
                        .save(this.output);
            }

            private void upgrade(final RecipeCategory category, final Item result, final Item source, final Ingredient material, final String... rows) {
                final ResourceKey<Recipe<?>> id = ResourceKey.create(Registries.RECIPE, BuiltInRegistries.ITEM.getKey(result));
                final RecipeUnlockAdvancementBuilder advancement = new RecipeUnlockAdvancementBuilder();
                advancement.unlockedBy(getHasName(source), has(source));
                this.output.accept(id, new UpgradeShapedRecipe(new Recipe.CommonInfo(true),
                        new CraftingRecipe.CraftingBookInfo(category == RecipeCategory.TOOLS || category == RecipeCategory.COMBAT ? CraftingBookCategory.EQUIPMENT : CraftingBookCategory.MISC, ""),
                        ShapedRecipePattern.of(Map.of('X', material, 'S', Ingredient.of(source)), rows), Ingredient.of(source), new ItemStackTemplate(result)),
                        advancement.build(this.output, id, category));
            }

            /** The vanilla netherite upgrade: template, diamond tool and netherite ingot at a smithing table. */
            private void netheriteUpgrade(final RecipeCategory category, final Item base, final Item result) {
                SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(base),
                                this.tag(ItemTags.NETHERITE_TOOL_MATERIALS), category, result)
                        .unlocks(getHasName(base), has(base))
                        .save(this.output, Reticula.id(getItemName(result) + "_smithing").toString());
            }

            private void castingTable(final String name, final Ingredient cast, final MoltenMetal metal, final int amount, final ItemStackTemplate result) {
                castingTable(name, cast, metal, amount, result, CastingTableRecipe.defaultCoolingTime(metal, amount));
            }

            private void castingTable(final String name, final Ingredient cast, final MoltenMetal metal, final int amount, final ItemStackTemplate result,
                    final int coolingTime) {
                this.output.accept(ResourceKey.create(Registries.RECIPE, Reticula.id("casting_table/" + name)),
                        new CastingTableRecipe(Optional.of(cast), metal, amount, result, coolingTime, false), null);
            }

            private void bareCastingTable(final String name, final MoltenMetal metal, final int amount, final ItemStackTemplate result) {
                this.output.accept(ResourceKey.create(Registries.RECIPE, Reticula.id("casting_table/" + name)),
                        new CastingTableRecipe(Optional.empty(), metal, amount, result, CastingTableRecipe.defaultCoolingTime(metal, amount), false), null);
            }

            private void castingTableKeepingComponents(final String name, final Ingredient cast, final MoltenMetal metal, final int amount, final ItemStackTemplate result) {
                this.output.accept(ResourceKey.create(Registries.RECIPE, Reticula.id("casting_table/" + name)),
                        new CastingTableRecipe(Optional.of(cast), metal, amount, result, CastingTableRecipe.defaultCoolingTime(metal, amount), true), null);
            }

            private void castingBasin(final String name, final MoltenMetal metal, final int amount, final ItemStackTemplate result) {
                this.output.accept(ResourceKey.create(Registries.RECIPE, Reticula.id("casting_basin/" + name)),
                        new CastingBasinRecipe(metal, amount, result, CastingTableRecipe.defaultCoolingTime(metal, amount)), null);
            }

            private void cutting(final String name, final Ingredient ingredient, final ItemStackTemplate... results) {
                this.output.accept(ResourceKey.create(Registries.RECIPE, Reticula.id("cutting_board/" + name)),
                        new CuttingBoardRecipe(ingredient, this.tag(KNIVES), List.of(results)), null);
            }

            private void pot(final String name, final Item container, final Item result, final int count, final Item... ingredients) {
                final List<Ingredient> list = new ArrayList<>();
                for (final Item ingredient : ingredients) {
                    final boolean leaf = ingredient == ReticulaItems.CABBAGE_LEAF || ingredient == ReticulaItems.LETTUCE_LEAF;
                    final boolean berry = ingredient == Items.SWEET_BERRIES;
                    list.add(leaf ? this.tag(LEAFY_GREENS) : berry ? this.tag(BERRIES) : Ingredient.of(ingredient));
                }
                this.output.accept(ResourceKey.create(Registries.RECIPE, Reticula.id("cooking/" + name)),
                        new CookingPotRecipe(list, container == null ? Optional.empty() : Optional.of(Ingredient.of(container)),
                                new ItemStackTemplate(result, count), CookingPotRecipe.DEFAULT_COOKING_TIME, 1.0F), null);
            }

            private void steep(final String name, final Item result, final Item... ingredients) {
                this.output.accept(ResourceKey.create(Registries.RECIPE, Reticula.id("steeping/" + name)),
                        new TeaPotRecipe(Stream.of(ingredients).map(Ingredient::of).toList(), new ItemStackTemplate(result, 1), TeaPotRecipe.DEFAULT_COOKING_TIME, 1.0F), null);
            }

            private void melting(final String name, final Ingredient ingredient, final MoltenMetal metal, final int amount, final boolean ore) {
                this.output.accept(ResourceKey.create(Registries.RECIPE, Reticula.id("melting/" + name)), new MeltingRecipe(ingredient, metal, amount, ore, MeltingRecipe.defaultTime(metal, amount)), null);
            }
        };
    }

    @Override
    public String getName() {
        return "ReticulaRecipeProvider";
    }
}
