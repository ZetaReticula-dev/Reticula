package usa.reticula.generator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.select.ComponentContents;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.components.ReticulaDataComponents;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.CopperCanItem;
import usa.reticula.items.custom.client.CanFluidTint;
import usa.reticula.items.custom.forging.HandleWood;

public class ReticulaItemModelProvider extends FabricModelProvider {
	public ReticulaItemModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {
	}

	@Override
	public void generateItemModels(ItemModelGenerators itemModelGenerator) {
		handledTool(itemModelGenerator, ReticulaItems.IRON_DOLABRA, "iron_dolabra");
		copperCan(itemModelGenerator);
		itemModelGenerator.generateFlatItem(ReticulaItems.BUILDER_WRENCH, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.REDSTONE_STRIKER, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FLINT_STRIKER, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ROCK, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.RED_SNAPNUT, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ORANGE_SNAPNUT, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.YELLOW_SNAPNUT, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GREEN_SNAPNUT, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BLUE_SNAPNUT, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.INDIGO_SNAPNUT, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.VIOLET_SNAPNUT, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.RED_SNAPNUT_SHELL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ORANGE_SNAPNUT_SHELL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.YELLOW_SNAPNUT_SHELL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GREEN_SNAPNUT_SHELL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BLUE_SNAPNUT_SHELL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.INDIGO_SNAPNUT_SHELL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.VIOLET_SNAPNUT_SHELL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.RED_SNARE_BALL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ORANGE_SNARE_BALL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.YELLOW_SNARE_BALL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GREEN_SNARE_BALL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BLUE_SNARE_BALL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.INDIGO_SNARE_BALL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.VIOLET_SNARE_BALL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_SUNDAY_CLOTHES, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_SET_THE_WORLD_ON_FIRE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_MEET_AGAIN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_TIME_GO_FISHING, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_NO_TIME_FOR_CAUTION, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_LIBETS_DELAY, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_AT_DOOMS_GATE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_COMPLEX, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_LAVENDER_TOWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_BURNING_MEMORY, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_LOBOTOMY, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MUSIC_DISC_HALO, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HEMP_SEEDS, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HEMP_FIBER, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HEMP_STRING, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.REEDS, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CAMPFIRE_KINDLING, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FLINT_HATCHET, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FLINT_KNIFE, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FLINT_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COW_HIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOOSHROOM_HIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOOBLOOM_HIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOOLIP_HIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.PIG_HIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HOGLIN_HIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SHEEP_HIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HORSE_HIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.DONKEY_HIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MULE_HIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.LLAMA_HIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BARK, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.itemModelOutput.accept(ReticulaItems.BARK_BASKET, ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ReticulaBlocks.BARK_BASKET)));
		itemModelGenerator.generateFlatItem(ReticulaItems.FAT, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.TALLOW, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.PACKING_TAPE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COD_FILLET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COOKED_COD_FILLET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SALMON_FILLET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COOKED_SALMON_FILLET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.LARGEMOUTH_BASS, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BLUEGILL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.RAINBOW_TROUT, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.YELLOW_PERCH, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NORTHERN_PIKE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CATFISH, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CARP, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STURGEON, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MACKEREL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.TUNA, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HERRING, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.RED_SNAPPER, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FLOUNDER, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SWORDFISH, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.PIRANHA, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ALLIGATOR_GAR, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.KOI, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.LIONFISH, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ANGLERFISH, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ARCTIC_CHAR, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.EEL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CAVEFISH, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.LARGEMOUTH_BASS_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BLUEGILL_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.RAINBOW_TROUT_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.YELLOW_PERCH_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NORTHERN_PIKE_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CATFISH_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CARP_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STURGEON_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MACKEREL_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.TUNA_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HERRING_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.RED_SNAPPER_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FLOUNDER_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SWORDFISH_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.PIRANHA_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ALLIGATOR_GAR_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.KOI_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.LIONFISH_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ANGLERFISH_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ARCTIC_CHAR_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.EEL_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CAVEFISH_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FIELD_GUIDE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FORGE_HANDBOOK, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COOK_BOOK, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ANGLERS_BESTIARY, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ENCHANTERS_CODEX, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.PICKAXE_HEAD_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.AXE_HEAD_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SHOVEL_HEAD_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HOE_HEAD_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SWORD_BLADE_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SWORD_GUARD_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SPEAR_HEAD_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.KNIFE_BLADE_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HELMET_PLATE_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CHESTPLATE_PLATE_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.LEGGINGS_PLATE_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BOOTS_PLATE_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.INGOT_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NUGGET_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BOTTLE_CLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.PICKAXE_HEAD_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.AXE_HEAD_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SHOVEL_HEAD_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HOE_HEAD_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SWORD_BLADE_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SWORD_GUARD_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SPEAR_HEAD_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.KNIFE_BLADE_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HELMET_PLATE_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CHESTPLATE_PLATE_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.LEGGINGS_PLATE_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BOOTS_PLATE_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.INGOT_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NUGGET_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BOTTLE_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HAMMER_HEAD_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.DOLABRA_HEAD_FIRECLAY_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.PICKAXE_HEAD_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.AXE_HEAD_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SHOVEL_HEAD_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HOE_HEAD_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SWORD_BLADE_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SWORD_GUARD_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SPEAR_HEAD_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.KNIFE_BLADE_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HELMET_PLATE_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CHESTPLATE_PLATE_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.LEGGINGS_PLATE_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BOOTS_PLATE_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.INGOT_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NUGGET_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BOTTLE_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HAMMER_HEAD_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.DOLABRA_HEAD_NETHERITE_SCRAP_MOLD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.VOID_BRINE_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOLTEN_COPPER_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOLTEN_GOLD_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOLTEN_IRON_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOLTEN_DEBRIS_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOLTEN_NETHERITE_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOLTEN_STEEL_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOLTEN_GLASS_BUCKET, Items.LAVA_BUCKET, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FIRECLAY_BALL, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FIRECLAY_BRICK, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CINDER_BRICK, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_PICKAXE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_AXE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_SHOVEL_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_HOE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_SWORD_BLADE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_SWORD_GUARD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_SPEAR_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_KNIFE_BLADE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_HELM, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_CHEST_PLATING, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_GREAVES, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.COPPER_SABATONS, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_PICKAXE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_AXE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_SHOVEL_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_HOE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_SWORD_BLADE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_SWORD_GUARD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_SPEAR_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_KNIFE_BLADE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_PICKAXE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_AXE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_SHOVEL_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_HOE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_SWORD_BLADE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_SWORD_GUARD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_SPEAR_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_KNIFE_BLADE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NETHERITE_PICKAXE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NETHERITE_AXE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NETHERITE_SHOVEL_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NETHERITE_HOE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NETHERITE_SWORD_BLADE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NETHERITE_SWORD_GUARD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NETHERITE_SPEAR_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NETHERITE_KNIFE_BLADE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_PICKAXE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_AXE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_SHOVEL_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_HOE_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_SWORD_BLADE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_SWORD_GUARD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_SPEAR_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_KNIFE_BLADE, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_HAMMER_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_DOLABRA_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_HELM, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_CHEST_PLATING, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_GREAVES, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.IRON_SABATONS, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_HAMMER_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_DOLABRA_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_HELM, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_CHEST_PLATING, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_GREAVES, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.GOLDEN_SABATONS, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NETHERITE_HAMMER_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NETHERITE_DOLABRA_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_HAMMER_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_DOLABRA_HEAD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_HELM, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_CHEST_PLATING, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_GREAVES, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_SABATONS, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STEEL_INGOT, ModelTemplates.FLAT_ITEM);
		handledTool(itemModelGenerator, ReticulaItems.STEEL_SWORD, "steel_sword");
		handledTool(itemModelGenerator, ReticulaItems.STEEL_SHOVEL, "steel_shovel");
		handledTool(itemModelGenerator, ReticulaItems.STEEL_PICKAXE, "steel_pickaxe");
		handledTool(itemModelGenerator, ReticulaItems.STEEL_AXE, "steel_axe");
		handledTool(itemModelGenerator, ReticulaItems.STEEL_HOE, "steel_hoe");
		handledTool(itemModelGenerator, ReticulaItems.STEEL_HAMMER, "steel_hammer");
		handledTool(itemModelGenerator, ReticulaItems.STEEL_DOLABRA, "steel_dolabra");
		handledSpear(itemModelGenerator, ReticulaItems.STEEL_SPEAR, "steel_spear");
		itemModelGenerator.generateFlatItem(ReticulaItems.CLOTH, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateTrimmableArmorSet(ReticulaItems.CLOTH_HELMET, ReticulaItems.CLOTH_CHESTPLATE, ReticulaItems.CLOTH_LEGGINGS, ReticulaItems.CLOTH_BOOTS, false, Map.of());
		itemModelGenerator.generateTrimmableArmorSet(ReticulaItems.STEEL_HELMET, ReticulaItems.STEEL_CHESTPLATE, ReticulaItems.STEEL_LEGGINGS, ReticulaItems.STEEL_BOOTS, false,
				Map.of(TrimMaterials.Palette.IRON, TrimMaterials.Palette.IRON_DARKER));
		itemModelGenerator.generateTrimmableItem(ReticulaItems.HORNED_LEATHER_HELMET, ItemModelGenerators.TRIM_PREFIX_HELMET, true, Map.of());
		itemModelGenerator.generateTrimmableItem(ReticulaItems.HORNED_CHAINMAIL_HELMET, ItemModelGenerators.TRIM_PREFIX_HELMET, false, Map.of());
		itemModelGenerator.generateTrimmableItem(ReticulaItems.HORNED_COPPER_HELMET, ItemModelGenerators.TRIM_PREFIX_HELMET, false, Map.of(TrimMaterials.Palette.COPPER, TrimMaterials.Palette.COPPER_DARKER));
		itemModelGenerator.generateTrimmableItem(ReticulaItems.HORNED_IRON_HELMET, ItemModelGenerators.TRIM_PREFIX_HELMET, false, Map.of(TrimMaterials.Palette.IRON, TrimMaterials.Palette.IRON_DARKER));
		itemModelGenerator.generateTrimmableItem(ReticulaItems.HORNED_STEEL_HELMET, ItemModelGenerators.TRIM_PREFIX_HELMET, false,
				Map.of(TrimMaterials.Palette.IRON, TrimMaterials.Palette.IRON_DARKER));
		itemModelGenerator.generateTrimmableItem(ReticulaItems.HORNED_GOLDEN_HELMET, ItemModelGenerators.TRIM_PREFIX_HELMET, false, Map.of(TrimMaterials.Palette.GOLD, TrimMaterials.Palette.GOLD_DARKER));
		itemModelGenerator.generateTrimmableItem(ReticulaItems.HORNED_DIAMOND_HELMET, ItemModelGenerators.TRIM_PREFIX_HELMET, false, Map.of(TrimMaterials.Palette.DIAMOND, TrimMaterials.Palette.DIAMOND_DARKER));
		itemModelGenerator.generateTrimmableItem(ReticulaItems.HORNED_NETHERITE_HELMET, ItemModelGenerators.TRIM_PREFIX_HELMET, false, Map.of(TrimMaterials.Palette.NETHERITE, TrimMaterials.Palette.NETHERITE_DARKER));
		itemModelGenerator.generateTrimmableItem(ReticulaItems.HORNED_TURTLE_HELMET, ItemModelGenerators.TRIM_PREFIX_HELMET, false, Map.of());
		itemModelGenerator.generateFlatItem(ReticulaItems.DANDELION_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BUTTERCUP_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.POPPY_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BLUE_ORCHID_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ALLIUM_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.AZURE_BLUET_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.RED_TULIP_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ORANGE_TULIP_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.WHITE_TULIP_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.PINK_TULIP_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.OXEYE_DAISY_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.PINK_DAISY_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CORNFLOWER_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.LILY_OF_THE_VALLEY_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.WITHER_ROSE_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.TORCHFLOWER_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CLOSED_EYEBLOSSOM_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.OPEN_EYEBLOSSOM_CROWN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CRUDE_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.WOODEN_TANKARD, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.itemModelOutput.accept(ReticulaItems.BACKPACK, ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ReticulaBlocks.BACKPACK)));
		itemModelGenerator.generateFlatItem(ReticulaItems.TOOL_BELT, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SKIN_TALISMAN, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.TROPICAL_SLIME_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOOBLOOM_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MOOLIP_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BUTTERFLY_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CRAB_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BROWN_BEAR_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.LARGEMOUTH_BASS_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BLUEGILL_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.RAINBOW_TROUT_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.YELLOW_PERCH_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.NORTHERN_PIKE_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CATFISH_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CARP_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.STURGEON_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.MACKEREL_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.TUNA_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.HERRING_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.RED_SNAPPER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FLOUNDER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SWORDFISH_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.PIRANHA_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ALLIGATOR_GAR_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.KOI_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.LIONFISH_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ANGLERFISH_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ARCTIC_CHAR_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.EEL_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CAVEFISH_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.CRAB_CLAW, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.ICEOLOGER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.SNOWMAN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.FROZEN_SNOWMAN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		itemModelGenerator.generateFlatItem(ReticulaItems.BLUE_ICE_SNOWMAN_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		handledTool(itemModelGenerator, ReticulaItems.IRON_HAMMER, "iron_hammer");
		handledTool(itemModelGenerator, ReticulaItems.GOLDEN_HAMMER, "golden_hammer");
		handledTool(itemModelGenerator, ReticulaItems.DIAMOND_HAMMER, "diamond_hammer");
		handledTool(itemModelGenerator, ReticulaItems.NETHERITE_HAMMER, "netherite_hammer");
		handledTool(itemModelGenerator, ReticulaItems.GOLDEN_DOLABRA, "golden_dolabra");
		handledTool(itemModelGenerator, ReticulaItems.DIAMOND_DOLABRA, "diamond_dolabra");
		handledTool(itemModelGenerator, ReticulaItems.NETHERITE_DOLABRA, "netherite_dolabra");
		handledTool(itemModelGenerator, ReticulaItems.COPPER_KNIFE, "copper_knife");
		handledTool(itemModelGenerator, ReticulaItems.IRON_KNIFE, "iron_knife");
		handledTool(itemModelGenerator, ReticulaItems.STEEL_KNIFE, "steel_knife");
		handledTool(itemModelGenerator, ReticulaItems.GOLDEN_KNIFE, "golden_knife");
		handledTool(itemModelGenerator, ReticulaItems.DIAMOND_KNIFE, "diamond_knife");
		handledTool(itemModelGenerator, ReticulaItems.NETHERITE_KNIFE, "netherite_knife");
	}

	@Override
	public String getName() {
		return "ReticulaItemModelProvider";
	}

	/**
	 * Lava and each of our molten metals have a whole can sprite of their own. Any other fluid (water, another mod's metal)
	 * is the empty can under a greyscale fluid layer tinted to its colour.
	 */
	private static void copperCan(final ItemModelGenerators generator) {
		final Item can = ReticulaItems.COPPER_CAN;
		final Identifier layered = ModelTemplates.TWO_LAYERED_ITEM.create(ModelLocationUtils.getModelLocation(can, "_filled"),
				TextureMapping.layered(TextureMapping.getItemTexture(can), TextureMapping.getItemTexture(can, "_fluid")), generator.modelOutput);
		final ItemModel.Unbaked tinted = ItemModelUtils.tintedModel(layered, ItemModelUtils.constantTint(-1), CanFluidTint.INSTANCE);
		final List<SelectItemModel.SwitchCase<FluidVariant>> cases = new ArrayList<>();
		cases.add(canCase(generator, FluidVariant.of(Fluids.LAVA), "_lava"));
		for (final MoltenMetal metal : MoltenMetal.all()) {
			if (metal.id().getNamespace().equals(Reticula.MOD_ID)) {
				cases.add(canCase(generator, CopperCanItem.fluidOf(metal), "_molten_" + metal.getName()));
			}
		}
		generator.itemModelOutput.accept(can, ItemModelUtils.conditional(ItemModelUtils.hasComponent(ReticulaDataComponents.CAN_FLUID),
				ItemModelUtils.select(new ComponentContents<>(ReticulaDataComponents.CAN_FLUID), tinted, cases),
				ItemModelUtils.plainModel(generator.createFlatItemModel(can, ModelTemplates.FLAT_ITEM))));
	}

	private static SelectItemModel.SwitchCase<FluidVariant> canCase(final ItemModelGenerators generator, final FluidVariant fluid, final String suffix) {
		return ItemModelUtils.when(fluid, ItemModelUtils.plainModel(generator.createFlatItemModel(ReticulaItems.COPPER_CAN, suffix, ModelTemplates.FLAT_ITEM)));
	}

	private static void handledTool(final ItemModelGenerators generator, final Item item, final String tool) {
		final ItemModel.Unbaked fallback = ItemModelUtils.plainModel(generator.createFlatItemModel(item, ModelTemplates.FLAT_HANDHELD_ITEM));
		final List<SelectItemModel.SwitchCase<HandleWood>> cases = new ArrayList<>();
		for (final HandleWood wood : HandleWood.WOODS) {
			cases.add(ItemModelUtils.when(wood, ItemModelUtils.plainModel(handledModel(generator, tool, wood, ModelTemplates.FLAT_HANDHELD_ITEM))));
		}
		generator.itemModelOutput.accept(item, ItemModelUtils.select(new ComponentContents<>(ReticulaDataComponents.HANDLE_WOOD), fallback, cases));
	}

	private static void handledSpear(final ItemModelGenerators generator, final Item item, final String tool) {
		final ItemModel.Unbaked fallback = ItemModelGenerators.createFlatModelDispatch(
				ItemModelUtils.plainModel(generator.createFlatItemModel(item, ModelTemplates.FLAT_ITEM)),
				ItemModelUtils.plainModel(ModelTemplates.SPEAR_IN_HAND.create(item,
						TextureMapping.layer0(TextureMapping.getItemTexture(item, "_in_hand")), generator.modelOutput)));
		final List<SelectItemModel.SwitchCase<HandleWood>> cases = new ArrayList<>();
		for (final HandleWood wood : HandleWood.WOODS) {
			cases.add(ItemModelUtils.when(wood, ItemModelGenerators.createFlatModelDispatch(
					ItemModelUtils.plainModel(handledModel(generator, tool, wood, ModelTemplates.FLAT_ITEM)),
					ItemModelUtils.plainModel(handledModel(generator, tool + "_in_hand", wood, ModelTemplates.SPEAR_IN_HAND)))));
		}
		generator.itemModelOutput.accept(item, ItemModelUtils.select(new ComponentContents<>(ReticulaDataComponents.HANDLE_WOOD), fallback, cases),
				new ClientItem.Properties(true, false, 1.95F));
	}

	private static Identifier handledModel(final ItemModelGenerators generator, final String tool, final HandleWood wood, final ModelTemplate template) {
		final Identifier id = Reticula.id("item/handled_tools/" + tool + "/" + wood.wood().getPath());
		return template.create(id, TextureMapping.layer0(new Material(id)), generator.modelOutput);
	}
}
