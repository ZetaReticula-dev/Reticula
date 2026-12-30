package usa.reticula.items;

import usa.reticula.blocks.custom.power_armor.PowerArmor;
import usa.reticula.blocks.custom.power_armor.PowerSuit;
import net.minecraft.world.item.ItemStack;
import usa.reticula.blocks.custom.belt.BeltItem;
import usa.reticula.items.custom.CopperCanItem;
import usa.reticula.items.custom.PartItem;
import java.util.List;
import java.util.function.Function;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.EmptyItemFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.FullItemFluidStorage;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.equipment.ArmorMaterials;
import usa.reticula.effects.ReticulaMobEffects;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DebugStickState;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.food.Foods;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.waypoints.Waypoint;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.CampfireKindlingBlock;
import usa.reticula.blocks.custom.MelonCarvingEvents;
import usa.reticula.blocks.custom.xp_tank.StoredExperience;
import usa.reticula.components.ReticulaDataComponents;
import usa.reticula.entities.ReticulaEntities;
import usa.reticula.fluids.ReticulaFluids;
import usa.reticula.items.custom.AcornPipeItem;
import usa.reticula.items.custom.BackpackItem;
import usa.reticula.items.custom.BarkBasketItem;
import usa.reticula.items.custom.PackagedBlockItem;
import usa.reticula.items.custom.PackingTapeItem;
import usa.reticula.items.custom.BuilderWrenchItem;
import usa.reticula.items.custom.FluidTankItem;
import usa.reticula.items.custom.DolabraItem;
import usa.reticula.items.custom.FlintShovelItem;
import usa.reticula.items.custom.FlintStrikerItem;
import usa.reticula.items.custom.forging.MoldItem;
import usa.reticula.items.custom.forging.ForgeMaterial;
import usa.reticula.items.custom.forging.ForgePartItem;
import usa.reticula.items.custom.forging.ForgePartShape;
import usa.reticula.items.custom.forging.HandleWood;
import usa.reticula.items.custom.forging.ToolHandleItem;
import usa.reticula.items.custom.HalberdItem;
import usa.reticula.items.custom.GliderItem;
import usa.reticula.items.custom.GrapplingHookItem;
import usa.reticula.items.custom.GuideBookItem;
import usa.reticula.items.custom.enchanting.EnchantingTabletItem;
import usa.reticula.items.custom.enchanting.SpellBookItem;
import usa.reticula.items.custom.ender.ThemedEye;
import usa.reticula.items.custom.ender.ThemedEyeItem;
import usa.reticula.items.custom.LashingPotatoItem;
import usa.reticula.items.custom.RottenTomatoItem;
import usa.reticula.items.custom.SnareBallItem;
import usa.reticula.items.custom.MoltenMetalBucketItem;
import usa.reticula.items.custom.WoodenBucketItem;
import usa.reticula.items.custom.FlowerCrownItem;
import usa.reticula.items.custom.HammerItem;
import usa.reticula.items.custom.PlayerMaskItem;
import usa.reticula.items.custom.RedstoneStrikerItem;
import usa.reticula.items.custom.SkinTalismanItem;
import usa.reticula.items.custom.StatueItem;
import usa.reticula.items.custom.ToolBeltItem;
import usa.reticula.items.custom.fishing.AnglersBestiaryItem;

public final class ReticulaItems {
	public static final Item GLOW_SQUID_BUCKET;
	public static final Item WOODEN_BUCKET;
	public static final Item WOODEN_WATER_BUCKET;
	public static final Item COPPER_CAN;
	public static final Item BUILDER_WRENCH;
	public static final Item REDSTONE_STRIKER;
	public static final Item FLINT_STRIKER;
	public static final Item ROCK;
	public static final Item FLINT_SHARD;
	public static final Item HEMP_SEEDS;
	public static final Item WILD_HEMP;
	public static final Item REEDS;
	public static final Item HEMP_FIBER;
	public static final Item HEMP_STRING;
	public static final Item ROPE;
	public static final Item TRELLIS;
	public static final Item TOOL_HANDLE;
	public static final Item FLINT_HATCHET;
	public static final Item FLINT_KNIFE;
	public static final Item FLINT_SHOVEL;
	public static final Item COW_HIDE;
	public static final Item MOOSHROOM_HIDE;
	public static final Item MOOBLOOM_HIDE;
	public static final Item MOOLIP_HIDE;
	public static final Item PIG_HIDE;
	public static final Item HOGLIN_HIDE;
	public static final Item SHEEP_HIDE;
	public static final Item HORSE_HIDE;
	public static final Item DONKEY_HIDE;
	public static final Item MULE_HIDE;
	public static final Item LLAMA_HIDE;
	public static final Item BARK;
	public static final Item BARK_BASKET;
	public static final Item PACKING_TAPE;
	public static final Item PACKAGED_BLOCK;
	public static final Item TABLE_CLOTH;
	public static final Item FAT;
	public static final Item TALLOW;
	public static final Item COD_FILLET;
	public static final Item COOKED_COD_FILLET;
	public static final Item SALMON_FILLET;
	public static final Item COOKED_SALMON_FILLET;
	public static final Item LARGEMOUTH_BASS;
	public static final Item BLUEGILL;
	public static final Item RAINBOW_TROUT;
	public static final Item YELLOW_PERCH;
	public static final Item NORTHERN_PIKE;
	public static final Item CATFISH;
	public static final Item CARP;
	public static final Item STURGEON;
	public static final Item MACKEREL;
	public static final Item TUNA;
	public static final Item HERRING;
	public static final Item RED_SNAPPER;
	public static final Item FLOUNDER;
	public static final Item SWORDFISH;
	public static final Item PIRANHA;
	public static final Item ALLIGATOR_GAR;
	public static final Item KOI;
	public static final Item LIONFISH;
	public static final Item ANGLERFISH;
	public static final Item ARCTIC_CHAR;
	public static final Item EEL;
	public static final Item CAVEFISH;
	public static final Item LARGEMOUTH_BASS_BUCKET;
	public static final Item BLUEGILL_BUCKET;
	public static final Item RAINBOW_TROUT_BUCKET;
	public static final Item YELLOW_PERCH_BUCKET;
	public static final Item NORTHERN_PIKE_BUCKET;
	public static final Item CATFISH_BUCKET;
	public static final Item CARP_BUCKET;
	public static final Item STURGEON_BUCKET;
	public static final Item MACKEREL_BUCKET;
	public static final Item TUNA_BUCKET;
	public static final Item HERRING_BUCKET;
	public static final Item RED_SNAPPER_BUCKET;
	public static final Item FLOUNDER_BUCKET;
	public static final Item SWORDFISH_BUCKET;
	public static final Item PIRANHA_BUCKET;
	public static final Item ALLIGATOR_GAR_BUCKET;
	public static final Item KOI_BUCKET;
	public static final Item LIONFISH_BUCKET;
	public static final Item ANGLERFISH_BUCKET;
	public static final Item ARCTIC_CHAR_BUCKET;
	public static final Item EEL_BUCKET;
	public static final Item CAVEFISH_BUCKET;
	public static final Item FIELD_GUIDE;
	public static final Item FORGE_HANDBOOK;
	public static final Item ENGINEERS_HANDBOOK;
	public static final Item COOK_BOOK;
	public static final Item ANGLERS_BESTIARY;
	public static final Item ENCHANTERS_CODEX;
	public static final Item SPELL_BOOK;
	public static final Item TIDAL_TABLET;
	public static final Item MARINER_TABLET;
	public static final Item INFERNAL_TABLET;
	public static final Item PIGLIN_TABLET;
	public static final Item DELVER_TABLET;
	public static final Item DESERT_TABLET;
	public static final Item JUNGLE_TABLET;
	public static final Item RAIDER_TABLET;
	public static final Item MANSION_TABLET;
	public static final Item FROST_TABLET;
	public static final Item STRONGHOLD_TABLET;
	public static final Item SCULK_TABLET;
	public static final Item TRIAL_TABLET;
	public static final Item END_TABLET;
	public static final Item DESERT_EYE;
	public static final Item JUNGLE_EYE;
	public static final Item FROST_EYE;
	public static final Item MARINER_EYE;
	public static final Item TIDAL_EYE;
	public static final Item DELVER_EYE;
	public static final Item RAIDER_EYE;
	public static final Item MANSION_EYE;
	public static final Item INFERNAL_EYE;
	public static final Item PIGLIN_EYE;
	public static final Item SCULK_EYE;
	public static final Item TRIAL_EYE;
	public static final Item BLANK_TABLET;
	public static final Item PICKAXE_HEAD_CLAY_MOLD;
	public static final Item AXE_HEAD_CLAY_MOLD;
	public static final Item SHOVEL_HEAD_CLAY_MOLD;
	public static final Item HOE_HEAD_CLAY_MOLD;
	public static final Item SWORD_BLADE_CLAY_MOLD;
	public static final Item SWORD_GUARD_CLAY_MOLD;
	public static final Item SPEAR_HEAD_CLAY_MOLD;
	public static final Item KNIFE_BLADE_CLAY_MOLD;
	public static final Item HELMET_PLATE_CLAY_MOLD;
	public static final Item CHESTPLATE_PLATE_CLAY_MOLD;
	public static final Item LEGGINGS_PLATE_CLAY_MOLD;
	public static final Item BOOTS_PLATE_CLAY_MOLD;
	public static final Item INGOT_CLAY_MOLD;
	public static final Item NUGGET_CLAY_MOLD;
	public static final Item BOTTLE_CLAY_MOLD;
	public static final Item PICKAXE_HEAD_FIRECLAY_MOLD;
	public static final Item AXE_HEAD_FIRECLAY_MOLD;
	public static final Item SHOVEL_HEAD_FIRECLAY_MOLD;
	public static final Item HOE_HEAD_FIRECLAY_MOLD;
	public static final Item SWORD_BLADE_FIRECLAY_MOLD;
	public static final Item SWORD_GUARD_FIRECLAY_MOLD;
	public static final Item SPEAR_HEAD_FIRECLAY_MOLD;
	public static final Item KNIFE_BLADE_FIRECLAY_MOLD;
	public static final Item HELMET_PLATE_FIRECLAY_MOLD;
	public static final Item CHESTPLATE_PLATE_FIRECLAY_MOLD;
	public static final Item LEGGINGS_PLATE_FIRECLAY_MOLD;
	public static final Item BOOTS_PLATE_FIRECLAY_MOLD;
	public static final Item INGOT_FIRECLAY_MOLD;
	public static final Item NUGGET_FIRECLAY_MOLD;
	public static final Item BOTTLE_FIRECLAY_MOLD;
	public static final Item HAMMER_HEAD_FIRECLAY_MOLD;
	public static final Item DOLABRA_HEAD_FIRECLAY_MOLD;
	public static final Item PICKAXE_HEAD_NETHERITE_SCRAP_MOLD;
	public static final Item AXE_HEAD_NETHERITE_SCRAP_MOLD;
	public static final Item SHOVEL_HEAD_NETHERITE_SCRAP_MOLD;
	public static final Item HOE_HEAD_NETHERITE_SCRAP_MOLD;
	public static final Item SWORD_BLADE_NETHERITE_SCRAP_MOLD;
	public static final Item SWORD_GUARD_NETHERITE_SCRAP_MOLD;
	public static final Item SPEAR_HEAD_NETHERITE_SCRAP_MOLD;
	public static final Item KNIFE_BLADE_NETHERITE_SCRAP_MOLD;
	public static final Item HELMET_PLATE_NETHERITE_SCRAP_MOLD;
	public static final Item CHESTPLATE_PLATE_NETHERITE_SCRAP_MOLD;
	public static final Item LEGGINGS_PLATE_NETHERITE_SCRAP_MOLD;
	public static final Item BOOTS_PLATE_NETHERITE_SCRAP_MOLD;
	public static final Item INGOT_NETHERITE_SCRAP_MOLD;
	public static final Item NUGGET_NETHERITE_SCRAP_MOLD;
	public static final Item BOTTLE_NETHERITE_SCRAP_MOLD;
	public static final Item HAMMER_HEAD_NETHERITE_SCRAP_MOLD;
	public static final Item DOLABRA_HEAD_NETHERITE_SCRAP_MOLD;
	public static final Item FIRECLAY_BALL;
	public static final Item FIRECLAY_BRICK;
	public static final Item CINDER_BRICK;
	public static final Item COPPER_PICKAXE_HEAD;
	public static final Item COPPER_AXE_HEAD;
	public static final Item COPPER_SHOVEL_HEAD;
	public static final Item COPPER_HOE_HEAD;
	public static final Item COPPER_SWORD_BLADE;
	public static final Item COPPER_SWORD_GUARD;
	public static final Item COPPER_SPEAR_HEAD;
	public static final Item COPPER_KNIFE_BLADE;
	public static final Item IRON_PICKAXE_HEAD;
	public static final Item IRON_AXE_HEAD;
	public static final Item IRON_SHOVEL_HEAD;
	public static final Item IRON_HOE_HEAD;
	public static final Item IRON_SWORD_BLADE;
	public static final Item IRON_SWORD_GUARD;
	public static final Item IRON_SPEAR_HEAD;
	public static final Item IRON_KNIFE_BLADE;
	public static final Item GOLDEN_PICKAXE_HEAD;
	public static final Item GOLDEN_AXE_HEAD;
	public static final Item GOLDEN_SHOVEL_HEAD;
	public static final Item GOLDEN_HOE_HEAD;
	public static final Item GOLDEN_SWORD_BLADE;
	public static final Item GOLDEN_SWORD_GUARD;
	public static final Item GOLDEN_SPEAR_HEAD;
	public static final Item GOLDEN_KNIFE_BLADE;
	public static final Item NETHERITE_PICKAXE_HEAD;
	public static final Item NETHERITE_AXE_HEAD;
	public static final Item NETHERITE_SHOVEL_HEAD;
	public static final Item NETHERITE_HOE_HEAD;
	public static final Item NETHERITE_SWORD_BLADE;
	public static final Item NETHERITE_SWORD_GUARD;
	public static final Item NETHERITE_SPEAR_HEAD;
	public static final Item NETHERITE_KNIFE_BLADE;
	public static final Item STEEL_PICKAXE_HEAD;
	public static final Item STEEL_AXE_HEAD;
	public static final Item STEEL_SHOVEL_HEAD;
	public static final Item STEEL_HOE_HEAD;
	public static final Item STEEL_SWORD_BLADE;
	public static final Item STEEL_SWORD_GUARD;
	public static final Item STEEL_SPEAR_HEAD;
	public static final Item STEEL_KNIFE_BLADE;
	public static final Item COPPER_HELM;
	public static final Item COPPER_CHEST_PLATING;
	public static final Item COPPER_GREAVES;
	public static final Item COPPER_SABATONS;
	public static final Item IRON_HELM;
	public static final Item IRON_CHEST_PLATING;
	public static final Item IRON_GREAVES;
	public static final Item IRON_SABATONS;
	public static final Item GOLDEN_HELM;
	public static final Item GOLDEN_CHEST_PLATING;
	public static final Item GOLDEN_GREAVES;
	public static final Item GOLDEN_SABATONS;
	public static final Item STEEL_HELM;
	public static final Item STEEL_CHEST_PLATING;
	public static final Item STEEL_GREAVES;
	public static final Item STEEL_SABATONS;
	public static final Item IRON_HAMMER_HEAD;
	public static final Item GOLDEN_HAMMER_HEAD;
	public static final Item NETHERITE_HAMMER_HEAD;
	public static final Item IRON_DOLABRA_HEAD;
	public static final Item GOLDEN_DOLABRA_HEAD;
	public static final Item NETHERITE_DOLABRA_HEAD;
	public static final Item STEEL_HAMMER_HEAD;
	public static final Item STEEL_DOLABRA_HEAD;
	public static final Item CRUDE_HOE;
	public static final Item LASHING_POTATO;
	public static final Item RED_SNARE_BALL;
	public static final Item ORANGE_SNARE_BALL;
	public static final Item YELLOW_SNARE_BALL;
	public static final Item GREEN_SNARE_BALL;
	public static final Item BLUE_SNARE_BALL;
	public static final Item INDIGO_SNARE_BALL;
	public static final Item VIOLET_SNARE_BALL;
	public static final Item GRAPPLING_HOOK;
	public static final Item GLIDER;
	public static final Item MUSIC_DISC_SUNDAY_CLOTHES;
	public static final Item MUSIC_DISC_SET_THE_WORLD_ON_FIRE;
	public static final Item MUSIC_DISC_MEET_AGAIN;
	public static final Item MUSIC_DISC_TIME_GO_FISHING;
	public static final Item MUSIC_DISC_NO_TIME_FOR_CAUTION;
	public static final Item MUSIC_DISC_LIBETS_DELAY;
	public static final Item MUSIC_DISC_AT_DOOMS_GATE;
	public static final Item MUSIC_DISC_COMPLEX;
	public static final Item MUSIC_DISC_LAVENDER_TOWN;
	public static final Item MUSIC_DISC_BURNING_MEMORY;
	public static final Item MUSIC_DISC_LOBOTOMY;
	public static final Item MUSIC_DISC_HALO;
	public static final Item TROPICAL_SLIME_SPAWN_EGG;
	public static final Item MOOBLOOM_SPAWN_EGG;
	public static final Item MOOLIP_SPAWN_EGG;
	public static final Item BUTTERFLY_SPAWN_EGG;
	public static final Item CRAB_SPAWN_EGG;
	public static final Item BROWN_BEAR_SPAWN_EGG;
	public static final Item LARGEMOUTH_BASS_SPAWN_EGG;
	public static final Item BLUEGILL_SPAWN_EGG;
	public static final Item RAINBOW_TROUT_SPAWN_EGG;
	public static final Item YELLOW_PERCH_SPAWN_EGG;
	public static final Item NORTHERN_PIKE_SPAWN_EGG;
	public static final Item CATFISH_SPAWN_EGG;
	public static final Item CARP_SPAWN_EGG;
	public static final Item STURGEON_SPAWN_EGG;
	public static final Item MACKEREL_SPAWN_EGG;
	public static final Item TUNA_SPAWN_EGG;
	public static final Item HERRING_SPAWN_EGG;
	public static final Item RED_SNAPPER_SPAWN_EGG;
	public static final Item FLOUNDER_SPAWN_EGG;
	public static final Item SWORDFISH_SPAWN_EGG;
	public static final Item PIRANHA_SPAWN_EGG;
	public static final Item ALLIGATOR_GAR_SPAWN_EGG;
	public static final Item KOI_SPAWN_EGG;
	public static final Item LIONFISH_SPAWN_EGG;
	public static final Item ANGLERFISH_SPAWN_EGG;
	public static final Item ARCTIC_CHAR_SPAWN_EGG;
	public static final Item EEL_SPAWN_EGG;
	public static final Item CAVEFISH_SPAWN_EGG;
	public static final Item ICEOLOGER_SPAWN_EGG;
	public static final Item SNOWMAN_SPAWN_EGG;
	public static final Item FROZEN_SNOWMAN_SPAWN_EGG;
	public static final Item BLUE_ICE_SNOWMAN_SPAWN_EGG;
	public static final Item IRON_HAMMER;
	public static final Item GOLDEN_HAMMER;
	public static final Item DIAMOND_HAMMER;
	public static final Item NETHERITE_HAMMER;
	public static final Item IRON_DOLABRA;
	public static final Item GOLDEN_DOLABRA;
	public static final Item DIAMOND_DOLABRA;
	public static final Item NETHERITE_DOLABRA;
	public static final Item IRON_HALBERD;
	public static final Item GOLDEN_HALBERD;
	public static final Item DIAMOND_HALBERD;
	public static final Item NETHERITE_HALBERD;
	public static final Item STEEL_INGOT;
	public static final Item BATTERY;
	public static final Item POWER_CABLE;
	public static final Item HEAVY_CABLE;
	public static final Item BREAKER;
	public static final Item POWER_SWITCH;
	public static final Item METER;
	public static final Item SHAFT;
	public static final Item SMALL_GEAR;
	public static final Item LARGE_GEAR;
	public static final Item GEARBOX;
	public static final Item CLUTCH;
	public static final Item FLYWHEEL;
	public static final Item HAND_CRANK;
	public static final Item WATER_WHEEL;
	public static final Item WINDMILL;
	public static final Item SAIL;
	public static final Item DYNAMO;
	public static final Item MOTOR;
	public static final Item PIPE;
	public static final Item VALVE;
	public static final Item PUMP;
	public static final Item EXTRACTOR;
	public static final Item SPLITTER;
	public static final Item CRUSHER;
	public static final Item WASHER;
	public static final Item PRESS;
	public static final Item LATHE;
	public static final Item WIRE_MILL;
	public static final Item WINDER;
	public static final Item ASSEMBLER;
	public static final Item STEEL_ELECTRIC_BLAST_FURNACE;
	public static final Item STEEL_FURNACE_CASING;
	public static final Item STEEL_INPUT_HATCH;
	public static final Item STEEL_OUTPUT_HATCH;
	public static final Item STEEL_ENERGY_HATCH;
	public static final Item CUPRONICKEL_HEATING_COIL;
	public static final Item STEEL_CASING;
	public static final Item RIBBED_CASING;
	public static final Item LID_CASING;
	public static final Item MACHINE_CONTROLS;
	public static final Item ITEM_HATCH;
	public static final Item PIPE_HATCH;
	public static final Item POWER_HATCH;
	public static final Item SHAFT_BEARING;
	public static final Item GUIDE_RAIL;
	public static final Item HAMMER_WEIGHT;
	public static final Item HAMMER_ANVIL;
	public static final Item WINDING_DRUM;
	public static final Item WIRE_SPOOL;
	public static final Item WIRE_FEEDER;
	public static final Item FURNACE_TAP;
	public static final Item FURNACE_DOOR;
	public static final Item SCRAP_HATCH;
	public static final Item ROD_PORT;
	public static final Item GRAPHITE_ROD;
	public static final Item ROD_CLAMP;
	public static final Item COPPER_BAR;
	public static final Item COPPER_POWER_ARMOR;
	public static final Item BELT;
	public static final Item CRUSHED_IRON;
	public static final Item CRUSHED_COPPER;
	public static final Item CRUSHED_GOLD;
	public static final Item CRUSHED_TIN;
	public static final Item CRUSHED_ZINC;
	public static final Item CRUSHED_NICKEL;
	public static final Item CLEAN_IRON;
	public static final Item CLEAN_COPPER;
	public static final Item CLEAN_GOLD;
	public static final Item CLEAN_TIN;
	public static final Item CLEAN_ZINC;
	public static final Item CLEAN_NICKEL;
	public static final Item STEEL_FRAME;
	public static final Item BRONZE_GEAR;
	public static final Item STEEL_FRAME_IRON_MOLD;
	public static final Item GEAR_IRON_MOLD;
	public static final Item IRON_ROD;
	public static final Item STEEL_ROD;
	public static final Item SCREW;
	public static final Item STEEL_NUGGET;
	public static final Item IRON_PLATE;
	public static final Item COPPER_PLATE;
	public static final Item STEEL_PLATE;
	public static final Item FINE_COPPER_WIRE;
	public static final Item COPPER_COIL;
	public static final Item MAGNET;
	public static final Item SILICON;
	public static final Item GLASS_TUBE;
	public static final Item TUBE_CIRCUIT;
	public static final Item RAW_TIN;
	public static final Item RAW_ZINC;
	public static final Item RAW_NICKEL;
	public static final Item TIN_INGOT;
	public static final Item ZINC_INGOT;
	public static final Item NICKEL_INGOT;
	public static final Item BRONZE_INGOT;
	public static final Item BRASS_INGOT;
	public static final Item CUPRONICKEL_INGOT;
	public static final Item TIN_ORE;
	public static final Item DEEPSLATE_TIN_ORE;
	public static final Item ZINC_ORE;
	public static final Item DEEPSLATE_ZINC_ORE;
	public static final Item NICKEL_ORE;
	public static final Item DEEPSLATE_NICKEL_ORE;
	public static final Item TIN_BLOCK;
	public static final Item ZINC_BLOCK;
	public static final Item NICKEL_BLOCK;
	public static final Item CUPRONICKEL_BLOCK;
	public static final Item BRONZE_BLOCK;
	public static final Item BRASS_BLOCK;
	public static final Item BRASS_LANTERN;
	public static final Item CUT_BRASS;
	public static final Item CUT_BRASS_STAIRS;
	public static final Item CUT_BRASS_SLAB;
	public static final Item CUT_BRASS_VERTICAL_SLAB;
	public static final Item MOLTEN_TIN_BUCKET;
	public static final Item MOLTEN_ZINC_BUCKET;
	public static final Item MOLTEN_NICKEL_BUCKET;
	public static final Item MOLTEN_BRONZE_BUCKET;
	public static final Item MOLTEN_BRASS_BUCKET;
	public static final Item MOLTEN_CUPRONICKEL_BUCKET;
	public static final Item STEEL_BLOCK;
	public static final Item REINFORCED_GLASS;
	public static final Item STEEL_SWORD;
	public static final Item STEEL_SHOVEL;
	public static final Item STEEL_PICKAXE;
	public static final Item STEEL_AXE;
	public static final Item STEEL_HOE;
	public static final Item STEEL_SPEAR;
	public static final Item STEEL_HAMMER;
	public static final Item STEEL_DOLABRA;
	public static final Item COPPER_KNIFE;
	public static final Item IRON_KNIFE;
	public static final Item STEEL_KNIFE;
	public static final Item GOLDEN_KNIFE;
	public static final Item DIAMOND_KNIFE;
	public static final Item NETHERITE_KNIFE;
	public static final Item CLOTH;
	public static final Item CLOTH_HELMET;
	public static final Item CLOTH_CHESTPLATE;
	public static final Item CLOTH_LEGGINGS;
	public static final Item CLOTH_BOOTS;
	public static final Item HORNED_LEATHER_HELMET;
	public static final Item HORNED_CHAINMAIL_HELMET;
	public static final Item HORNED_COPPER_HELMET;
	public static final Item HORNED_IRON_HELMET;
	public static final Item HORNED_STEEL_HELMET;
	public static final Item HORNED_GOLDEN_HELMET;
	public static final Item HORNED_DIAMOND_HELMET;
	public static final Item HORNED_NETHERITE_HELMET;
	public static final Item HORNED_TURTLE_HELMET;
	public static final Item DANDELION_CROWN;
	public static final Item BUTTERCUP_CROWN;
	public static final Item POPPY_CROWN;
	public static final Item BLUE_ORCHID_CROWN;
	public static final Item ALLIUM_CROWN;
	public static final Item AZURE_BLUET_CROWN;
	public static final Item RED_TULIP_CROWN;
	public static final Item ORANGE_TULIP_CROWN;
	public static final Item WHITE_TULIP_CROWN;
	public static final Item PINK_TULIP_CROWN;
	public static final Item OXEYE_DAISY_CROWN;
	public static final Item PINK_DAISY_CROWN;
	public static final Item CORNFLOWER_CROWN;
	public static final Item LILY_OF_THE_VALLEY_CROWN;
	public static final Item WITHER_ROSE_CROWN;
	public static final Item TORCHFLOWER_CROWN;
	public static final Item CLOSED_EYEBLOSSOM_CROWN;
	public static final Item OPEN_EYEBLOSSOM_CROWN;
	public static final Item STEEL_HELMET;
	public static final Item STEEL_CHESTPLATE;
	public static final Item STEEL_LEGGINGS;
	public static final Item STEEL_BOOTS;
	public static final Item PLAYER_MASK;
	public static final Item SKIN_TALISMAN;
	public static final Item HAPPY_GHAST_BALLOON;
	public static final Item SPRUCE_CRAFTING_TABLE;
	public static final Item BIRCH_CRAFTING_TABLE;
	public static final Item JUNGLE_CRAFTING_TABLE;
	public static final Item ACACIA_CRAFTING_TABLE;
	public static final Item DARK_OAK_CRAFTING_TABLE;
	public static final Item PALE_OAK_CRAFTING_TABLE;
	public static final Item MANGROVE_CRAFTING_TABLE;
	public static final Item BAMBOO_CRAFTING_TABLE;
	public static final Item CHERRY_CRAFTING_TABLE;
	public static final Item POPLAR_CRAFTING_TABLE;
	public static final Item CRIMSON_CRAFTING_TABLE;
	public static final Item WARPED_CRAFTING_TABLE;
	public static final Item HARDWOOD_CRAFTING_TABLE;
	public static final Item SOFTWOOD_CRAFTING_TABLE;
	public static final Item QUELL_CRAFTING_TABLE;
	public static final Item THREN_CRAFTING_TABLE;
	public static final Item VESH_CRAFTING_TABLE;
	public static final Item OAK_CHEST;
	public static final Item SPRUCE_CHEST;
	public static final Item BIRCH_CHEST;
	public static final Item JUNGLE_CHEST;
	public static final Item ACACIA_CHEST;
	public static final Item DARK_OAK_CHEST;
	public static final Item PALE_OAK_CHEST;
	public static final Item MANGROVE_CHEST;
	public static final Item BAMBOO_CHEST;
	public static final Item CHERRY_CHEST;
	public static final Item CRIMSON_CHEST;
	public static final Item WARPED_CHEST;
	public static final Item HARDWOOD_CHEST;
	public static final Item SOFTWOOD_CHEST;
	public static final Item QUELL_CHEST;
	public static final Item THREN_CHEST;
	public static final Item VESH_CHEST;
	public static final Item OAK_CARTOGRAPHY_TABLE;
	public static final Item SPRUCE_CARTOGRAPHY_TABLE;
	public static final Item BIRCH_CARTOGRAPHY_TABLE;
	public static final Item JUNGLE_CARTOGRAPHY_TABLE;
	public static final Item ACACIA_CARTOGRAPHY_TABLE;
	public static final Item PALE_OAK_CARTOGRAPHY_TABLE;
	public static final Item MANGROVE_CARTOGRAPHY_TABLE;
	public static final Item BAMBOO_CARTOGRAPHY_TABLE;
	public static final Item CHERRY_CARTOGRAPHY_TABLE;
	public static final Item POPLAR_CARTOGRAPHY_TABLE;
	public static final Item CRIMSON_CARTOGRAPHY_TABLE;
	public static final Item WARPED_CARTOGRAPHY_TABLE;
	public static final Item HARDWOOD_CARTOGRAPHY_TABLE;
	public static final Item SOFTWOOD_CARTOGRAPHY_TABLE;
	public static final Item QUELL_CARTOGRAPHY_TABLE;
	public static final Item THREN_CARTOGRAPHY_TABLE;
	public static final Item VESH_CARTOGRAPHY_TABLE;
	public static final Item OAK_FLETCHING_TABLE;
	public static final Item SPRUCE_FLETCHING_TABLE;
	public static final Item JUNGLE_FLETCHING_TABLE;
	public static final Item ACACIA_FLETCHING_TABLE;
	public static final Item DARK_OAK_FLETCHING_TABLE;
	public static final Item PALE_OAK_FLETCHING_TABLE;
	public static final Item MANGROVE_FLETCHING_TABLE;
	public static final Item BAMBOO_FLETCHING_TABLE;
	public static final Item CHERRY_FLETCHING_TABLE;
	public static final Item POPLAR_FLETCHING_TABLE;
	public static final Item CRIMSON_FLETCHING_TABLE;
	public static final Item WARPED_FLETCHING_TABLE;
	public static final Item HARDWOOD_FLETCHING_TABLE;
	public static final Item SOFTWOOD_FLETCHING_TABLE;
	public static final Item QUELL_FLETCHING_TABLE;
	public static final Item THREN_FLETCHING_TABLE;
	public static final Item VESH_FLETCHING_TABLE;
	public static final Item OAK_SMITHING_TABLE;
	public static final Item SPRUCE_SMITHING_TABLE;
	public static final Item BIRCH_SMITHING_TABLE;
	public static final Item JUNGLE_SMITHING_TABLE;
	public static final Item ACACIA_SMITHING_TABLE;
	public static final Item PALE_OAK_SMITHING_TABLE;
	public static final Item MANGROVE_SMITHING_TABLE;
	public static final Item BAMBOO_SMITHING_TABLE;
	public static final Item CHERRY_SMITHING_TABLE;
	public static final Item POPLAR_SMITHING_TABLE;
	public static final Item CRIMSON_SMITHING_TABLE;
	public static final Item WARPED_SMITHING_TABLE;
	public static final Item HARDWOOD_SMITHING_TABLE;
	public static final Item SOFTWOOD_SMITHING_TABLE;
	public static final Item QUELL_SMITHING_TABLE;
	public static final Item THREN_SMITHING_TABLE;
	public static final Item VESH_SMITHING_TABLE;
	public static final Item SPRUCE_LOOM;
	public static final Item BIRCH_LOOM;
	public static final Item JUNGLE_LOOM;
	public static final Item ACACIA_LOOM;
	public static final Item DARK_OAK_LOOM;
	public static final Item PALE_OAK_LOOM;
	public static final Item MANGROVE_LOOM;
	public static final Item BAMBOO_LOOM;
	public static final Item CHERRY_LOOM;
	public static final Item POPLAR_LOOM;
	public static final Item CRIMSON_LOOM;
	public static final Item WARPED_LOOM;
	public static final Item HARDWOOD_LOOM;
	public static final Item SOFTWOOD_LOOM;
	public static final Item QUELL_LOOM;
	public static final Item THREN_LOOM;
	public static final Item VESH_LOOM;
	public static final Item SPRUCE_LECTERN;
	public static final Item BIRCH_LECTERN;
	public static final Item JUNGLE_LECTERN;
	public static final Item ACACIA_LECTERN;
	public static final Item DARK_OAK_LECTERN;
	public static final Item PALE_OAK_LECTERN;
	public static final Item MANGROVE_LECTERN;
	public static final Item BAMBOO_LECTERN;
	public static final Item CHERRY_LECTERN;
	public static final Item POPLAR_LECTERN;
	public static final Item CRIMSON_LECTERN;
	public static final Item WARPED_LECTERN;
	public static final Item HARDWOOD_LECTERN;
	public static final Item SOFTWOOD_LECTERN;
	public static final Item QUELL_LECTERN;
	public static final Item THREN_LECTERN;
	public static final Item VESH_LECTERN;
	public static final Item OAK_COMPOSTER;
	public static final Item SPRUCE_COMPOSTER;
	public static final Item BIRCH_COMPOSTER;
	public static final Item JUNGLE_COMPOSTER;
	public static final Item ACACIA_COMPOSTER;
	public static final Item DARK_OAK_COMPOSTER;
	public static final Item PALE_OAK_COMPOSTER;
	public static final Item MANGROVE_COMPOSTER;
	public static final Item BAMBOO_COMPOSTER;
	public static final Item CHERRY_COMPOSTER;
	public static final Item POPLAR_COMPOSTER;
	public static final Item CRIMSON_COMPOSTER;
	public static final Item WARPED_COMPOSTER;
	public static final Item HARDWOOD_COMPOSTER;
	public static final Item SOFTWOOD_COMPOSTER;
	public static final Item QUELL_COMPOSTER;
	public static final Item THREN_COMPOSTER;
	public static final Item VESH_COMPOSTER;
	public static final Item OAK_BARREL;
	public static final Item BIRCH_BARREL;
	public static final Item JUNGLE_BARREL;
	public static final Item ACACIA_BARREL;
	public static final Item DARK_OAK_BARREL;
	public static final Item PALE_OAK_BARREL;
	public static final Item MANGROVE_BARREL;
	public static final Item BAMBOO_BARREL;
	public static final Item CHERRY_BARREL;
	public static final Item POPLAR_BARREL;
	public static final Item CRIMSON_BARREL;
	public static final Item WARPED_BARREL;
	public static final Item HARDWOOD_BARREL;
	public static final Item SOFTWOOD_BARREL;
	public static final Item QUELL_BARREL;
	public static final Item THREN_BARREL;
	public static final Item VESH_BARREL;
	public static final Item TOMATO_SEEDS;
	public static final Item TOMATO;
	public static final Item CABBAGE_SEEDS;
	public static final Item CABBAGE;
	public static final Item CABBAGE_LEAF;
	public static final Item LETTUCE_SEEDS;
	public static final Item LETTUCE;
	public static final Item LETTUCE_LEAF;
	public static final Item ONION;
	public static final Item RICE;
	public static final Item RICE_PANICLE;
	public static final Item ROTTEN_TOMATO;
	public static final Item PUMPKIN_SLICE;
	public static final Item STRAW;
	public static final Item WHEAT_DOUGH;
	public static final Item RAW_PASTA;
	public static final Item MINCED_BEEF;
	public static final Item BEEF_PATTY;
	public static final Item BACON;
	public static final Item CHICKEN_CUTS;
	public static final Item MUTTON_CHOPS;
	public static final Item HAM;
	public static final Item MILK_BOTTLE;
	public static final Item CRACKED_EGG;
	public static final Item COOKED_BACON;
	public static final Item COOKED_CHICKEN_CUTS;
	public static final Item COOKED_MUTTON_CHOPS;
	public static final Item SMOKED_HAM;
	public static final Item COOKED_RICE;
	public static final Item FRIED_EGG;
	public static final Item APPLE_CIDER;
	public static final Item HOT_COCOA;
	public static final Item MELON_JUICE;
	public static final Item GREEN_TEA;
	public static final Item YELLOW_TEA;
	public static final Item BLACK_TEA;
	public static final Item TOMATO_SAUCE;
	public static final Item APPLE_PIE_SLICE;
	public static final Item CHOCOLATE_PIE_SLICE;
	public static final Item SWEET_BERRY_CHEESECAKE_SLICE;
	public static final Item PUMPKIN_PIE_SLICE;
	public static final Item CAKE_SLICE;
	public static final Item HONEY_COOKIE;
	public static final Item SWEET_BERRY_COOKIE;
	public static final Item MELON_POPSICLE;
	public static final Item GLOW_BERRY_CUSTARD;
	public static final Item BARBECUE_STICK;
	public static final Item BACON_SANDWICH;
	public static final Item CHICKEN_SANDWICH;
	public static final Item EGG_SANDWICH;
	public static final Item HAMBURGER;
	public static final Item MUTTON_WRAP;
	public static final Item DUMPLINGS;
	public static final Item STUFFED_POTATO;
	public static final Item CABBAGE_ROLLS;
	public static final Item KELP_ROLL;
	public static final Item KELP_ROLL_SLICE;
	public static final Item SALMON_ROLL;
	public static final Item COD_ROLL;
	public static final Item BONE_BROTH;
	public static final Item BEEF_STEW;
	public static final Item CHICKEN_SOUP;
	public static final Item VEGETABLE_SOUP;
	public static final Item FISH_STEW;
	public static final Item PUMPKIN_SOUP;
	public static final Item BAKED_COD_STEW;
	public static final Item NOODLE_SOUP;
	public static final Item ONION_SOUP;
	public static final Item FRIED_RICE;
	public static final Item MUSHROOM_RICE;
	public static final Item FRUIT_SALAD;
	public static final Item MIXED_SALAD;
	public static final Item NETHER_SALAD;
	public static final Item BACON_AND_EGGS;
	public static final Item PASTA_WITH_MEATBALLS;
	public static final Item PASTA_WITH_MUTTON_CHOP;
	public static final Item ROASTED_MUTTON_CHOPS;
	public static final Item VEGETABLE_NOODLES;
	public static final Item STEAK_AND_POTATOES;
	public static final Item RATATOUILLE;
	public static final Item SQUID_INK_PASTA;
	public static final Item GRILLED_SALMON;
	public static final Item DOG_FOOD;
	public static final Item HORSE_FEED;
	public static final Item ROAST_CHICKEN;
	public static final Item STUFFED_PUMPKIN;
	public static final Item HONEY_GLAZED_HAM;
	public static final Item SHEPHERDS_PIE;
	public static final Item GLOW_SALAD;
	public static final Item WILD_CABBAGES;
	public static final Item WILD_LETTUCE;
	public static final Item WILD_ONIONS;
	public static final Item WILD_WHEAT;
	public static final Item WILD_COFFEE;
	public static final Item WILD_TEA_BUSH;
	public static final Item TEA_SEEDS;
	public static final Item GREEN_TEA_LEAVES;
	public static final Item YELLOW_TEA_LEAVES;
	public static final Item BLACK_TEA_LEAVES;
	public static final Item WILD_PEPPERS;
	public static final Item WILD_BLUEBERRIES;
	public static final Item WILD_STRAWBERRIES;
	public static final Item WILD_RASPBERRIES;
	public static final Item WILD_BLACKBERRIES;
	public static final Item COFFEE_CHERRIES;
	public static final Item ROASTED_COFFEE_BEANS;
	public static final Item CHILI_PEPPER;
	public static final Item BLUEBERRIES;
	public static final Item STRAWBERRY;
	public static final Item RASPBERRIES;
	public static final Item BLACKBERRIES;
	public static final Item SEASHELL;
	public static final Item CRAB_CLAW;
	public static final Item CRAB_EGGS;
	public static final Item CRAB_SHELL;
	public static final Item CRAB_SHELL_HELMET;
	public static final Item CRAB_BUCKET;
	public static final Item PINECONE;
	public static final Item TERMITES;
	public static final Item TERMITE_FUNGUS;
	public static final Item TERMITE_MOUND;
	public static final Item TERMITE_NEST;
	public static final Item WILD_TOMATOES;
	public static final Item WILD_CARROTS;
	public static final Item WILD_POTATOES;
	public static final Item WILD_BEETROOTS;
	public static final Item WILD_RICE;
	public static final Item SANDY_SHRUB;
	public static final Item LOAM;
	public static final Item COMPOST_HEAP;
	public static final Item RED_MUSHROOM_COLONY;
	public static final Item BROWN_MUSHROOM_COLONY;
	public static final Item CABBAGE_CRATE;
	public static final Item TOMATO_CRATE;
	public static final Item ONION_CRATE;
	public static final Item CARROT_CRATE;
	public static final Item POTATO_CRATE;
	public static final Item BEETROOT_CRATE;
	public static final Item RICE_BAG;
	public static final Item SUGAR_BAG;
	public static final Item GUNPOWDER_BAG;
	public static final Item RICE_BALE;
	public static final Item STRAW_BALE;
	public static final Item APPLE_PIE;
	public static final Item CHOCOLATE_PIE;
	public static final Item SWEET_BERRY_CHEESECAKE;
	public static final Item ROAST_CHICKEN_FEAST;
	public static final Item STUFFED_PUMPKIN_FEAST;
	public static final Item HONEY_HAM_FEAST;
	public static final Item SHEPHERDS_PIE_FEAST;
	public static final Item SUSHI_PLATTER;
	public static final Item GLOW_SALAD_FEAST;
	public static final Item COOKING_POT;
	public static final Item COPPER_TEA_POT;
	public static final Item SKILLET;
	public static final Item STATUE;
	public static final Item CARVED_MELON;
	public static final Item JACK_O_MELON;
	public static final Item SNOWMAN_HEAD;
	public static final Item OAK_SHUTTER;
	public static final Item SPRUCE_SHUTTER;
	public static final Item BIRCH_SHUTTER;
	public static final Item JUNGLE_SHUTTER;
	public static final Item ACACIA_SHUTTER;
	public static final Item CHERRY_SHUTTER;
	public static final Item DARK_OAK_SHUTTER;
	public static final Item PALE_OAK_SHUTTER;
	public static final Item MANGROVE_SHUTTER;
	public static final Item POPLAR_SHUTTER;
	public static final Item BAMBOO_SHUTTER;
	public static final Item CRIMSON_SHUTTER;
	public static final Item WARPED_SHUTTER;
	public static final Item HARDWOOD_LOG;
	public static final Item SOFTWOOD_LOG;
	public static final Item STRIPPED_HARDWOOD_LOG;
	public static final Item STRIPPED_SOFTWOOD_LOG;
	public static final Item HARDWOOD_PLANKS;
	public static final Item SOFTWOOD_PLANKS;
	public static final Item HARDWOOD_DOOR;
	public static final Item HARDWOOD_TRAPDOOR;
	public static final Item HARDWOOD_SHUTTER;
	public static final Item HARDWOOD_STAIRS;
	public static final Item HARDWOOD_SLAB;
	public static final Item HARDWOOD_VERTICAL_SLAB;
	public static final Item HARDWOOD_FENCE;
	public static final Item HARDWOOD_FENCE_GATE;
	public static final Item HARDWOOD_BUTTON;
	public static final Item HARDWOOD_PRESSURE_PLATE;
	public static final Item HARDWOOD_WALL;
	public static final Item SOFTWOOD_DOOR;
	public static final Item QUELL_DOOR;
	public static final Item THREN_DOOR;
	public static final Item VESH_DOOR;
	public static final Item SOFTWOOD_TRAPDOOR;
	public static final Item QUELL_TRAPDOOR;
	public static final Item THREN_TRAPDOOR;
	public static final Item VESH_TRAPDOOR;
	public static final Item SOFTWOOD_SHUTTER;
	public static final Item QUELL_SHUTTER;
	public static final Item THREN_SHUTTER;
	public static final Item VESH_SHUTTER;
	public static final Item SOFTWOOD_STAIRS;
	public static final Item QUELL_STAIRS;
	public static final Item THREN_STAIRS;
	public static final Item VESH_STAIRS;
	public static final Item SOFTWOOD_SLAB;
	public static final Item QUELL_SLAB;
	public static final Item THREN_SLAB;
	public static final Item VESH_SLAB;
	public static final Item SOFTWOOD_VERTICAL_SLAB;
	public static final Item QUELL_VERTICAL_SLAB;
	public static final Item THREN_VERTICAL_SLAB;
	public static final Item VESH_VERTICAL_SLAB;
	public static final Item SOFTWOOD_FENCE;
	public static final Item QUELL_FENCE;
	public static final Item THREN_FENCE;
	public static final Item VESH_FENCE;
	public static final Item SOFTWOOD_FENCE_GATE;
	public static final Item QUELL_FENCE_GATE;
	public static final Item THREN_FENCE_GATE;
	public static final Item VESH_FENCE_GATE;
	public static final Item SOFTWOOD_BUTTON;
	public static final Item QUELL_BUTTON;
	public static final Item THREN_BUTTON;
	public static final Item VESH_BUTTON;
	public static final Item SOFTWOOD_PRESSURE_PLATE;
	public static final Item QUELL_PRESSURE_PLATE;
	public static final Item THREN_PRESSURE_PLATE;
	public static final Item VESH_PRESSURE_PLATE;
	public static final Item SOFTWOOD_WALL;
	public static final Item QUELL_WALL;
	public static final Item THREN_WALL;
	public static final Item VESH_WALL;
	public static final Item FLOWERING_APPLE_LEAVES;
	public static final Item APPLE_LEAVES;
	public static final Item APPLE_SAPLING;
	public static final Item SNAPNUT_LEAVES;
	public static final Item SNAPNUT_SAPLING;
	public static final Item RED_SNAPNUT;
	public static final Item ORANGE_SNAPNUT;
	public static final Item YELLOW_SNAPNUT;
	public static final Item GREEN_SNAPNUT;
	public static final Item BLUE_SNAPNUT;
	public static final Item INDIGO_SNAPNUT;
	public static final Item VIOLET_SNAPNUT;
	public static final Item RED_SNAPNUT_SHELL;
	public static final Item ORANGE_SNAPNUT_SHELL;
	public static final Item YELLOW_SNAPNUT_SHELL;
	public static final Item GREEN_SNAPNUT_SHELL;
	public static final Item BLUE_SNAPNUT_SHELL;
	public static final Item INDIGO_SNAPNUT_SHELL;
	public static final Item VIOLET_SNAPNUT_SHELL;
	public static final Item BUTTERCUP;
	public static final Item PINK_DAISY;
	public static final Item ACORN;
	public static final Item ACORN_PIPE;
	public static final Item PIE_CRUST;
	public static final Item MAPLE_PLANKS;
	public static final Item MAPLE_LOG;
	public static final Item STRIPPED_MAPLE_LOG;
	public static final Item MAPLE_WOOD;
	public static final Item STRIPPED_MAPLE_WOOD;
	public static final Item LAGOON_TURF;
	public static final Item LAGOON_LOAM;
	public static final Item LAGOON_JELLY;
	public static final Item JELLYPALM_LOG;
	public static final Item JELLYPALM_WOOD;
	public static final Item STRIPPED_JELLYPALM_LOG;
	public static final Item STRIPPED_JELLYPALM_WOOD;
	public static final Item JELLYPALM_PLANKS;
	public static final Item JELLYPALM_FRONDS;
	public static final Item JELLYPALM_SPROUT;
	public static final Item REEF_TUFT;
	public static final Item JELLY_STRAND;
	public static final Item QUELLSKIN;
	public static final Item QUELL_STEM;
	public static final Item QUELL_WOOD;
	public static final Item STRIPPED_QUELL_STEM;
	public static final Item STRIPPED_QUELL_WOOD;
	public static final Item QUELL_PLANKS;
	public static final Item QUELL_MEMBRANE;
	public static final Item QUELL_BLADDER;
	public static final Item QUELL_DRIP;
	public static final Item QUELL_BUD;
	public static final Item SEEPCUP;
	public static final Item THREN_SOD;
	public static final Item THREN_STALK;
	public static final Item THREN_WOOD;
	public static final Item STRIPPED_THREN_STALK;
	public static final Item STRIPPED_THREN_WOOD;
	public static final Item THREN_PLANKS;
	public static final Item THREN_LATTICE;
	public static final Item THREN_SEED;
	public static final Item WISP_BULB;
	public static final Item FILAMENT_TUFT;
	public static final Item VESH_CRUST;
	public static final Item VESH_STEM;
	public static final Item VESH_WOOD;
	public static final Item STRIPPED_VESH_STEM;
	public static final Item STRIPPED_VESH_WOOD;
	public static final Item VESH_PLANKS;
	public static final Item BLINKPOD;
	public static final Item VESH_TENDRIL;
	public static final Item COIL_SPROUT;
	public static final Item MAPLE_DOOR;
	public static final Item MAPLE_TRAPDOOR;
	public static final Item MAPLE_SHUTTER;
	public static final Item MAPLE_STAIRS;
	public static final Item MAPLE_SLAB;
	public static final Item MAPLE_VERTICAL_SLAB;
	public static final Item MAPLE_FENCE;
	public static final Item MAPLE_FENCE_GATE;
	public static final Item MAPLE_BUTTON;
	public static final Item MAPLE_PRESSURE_PLATE;
	public static final Item STOVE;
	public static final Item OAK_CUTTING_BOARD;
	public static final Item SPRUCE_CUTTING_BOARD;
	public static final Item BIRCH_CUTTING_BOARD;
	public static final Item JUNGLE_CUTTING_BOARD;
	public static final Item ACACIA_CUTTING_BOARD;
	public static final Item CHERRY_CUTTING_BOARD;
	public static final Item DARK_OAK_CUTTING_BOARD;
	public static final Item PALE_OAK_CUTTING_BOARD;
	public static final Item MANGROVE_CUTTING_BOARD;
	public static final Item POPLAR_CUTTING_BOARD;
	public static final Item BAMBOO_CUTTING_BOARD;
	public static final Item CRIMSON_CUTTING_BOARD;
	public static final Item WARPED_CUTTING_BOARD;
	public static final Item HARDWOOD_CUTTING_BOARD;
	public static final Item SOFTWOOD_CUTTING_BOARD;
	public static final Item QUELL_CUTTING_BOARD;
	public static final Item THREN_CUTTING_BOARD;
	public static final Item VESH_CUTTING_BOARD;
	public static final Item MAPLE_CUTTING_BOARD;
	public static final Item RAW_COB;
	public static final Item COB;
	public static final Item COB_BRICKS;
	public static final Item CLAY_GRAVEL;
	public static final Item CLAY_FURNACE;
	public static final Item CORE_BURNER;
	public static final Item TOOL_BENCH;
	public static final Item CRAFTING_BENCH;
	public static final Item SAWMILL;
	public static final Item ENCHANTING_INFUSER;
	public static final Item BRICK_FURNACE;
	public static final Item BRICK_DRAIN;
	public static final Item BRICK_HEATER;
	public static final Item MUD_BRICK_FURNACE;
	public static final Item MUD_BRICK_DRAIN;
	public static final Item MUD_BRICK_HEATER;
	public static final Item FIRECLAY_BRICKS;
	public static final Item FIRECLAY_SMELTER;
	public static final Item FIRECLAY_DRAIN;
	public static final Item FIRECLAY_FUEL_TANK;
	public static final Item CINDER_BRICKS;
	public static final Item CINDER_SMELTER;
	public static final Item CINDER_DRAIN;
	public static final Item CINDER_FUEL_TANK;
	public static final Item COPPER_FLUID_TANK;
	public static final Item XP_TANK;
	public static final Item XP_BOTTLE;
	public static final Item CASTING_TABLE;
	public static final Item CASTING_BASIN;
	public static final Item FAUCET;
	public static final Item CASTING_CHANNEL;
	public static final Item VOID_BRINE_BUCKET;
	public static final Item MOLTEN_COPPER_BUCKET;
	public static final Item MOLTEN_GOLD_BUCKET;
	public static final Item MOLTEN_IRON_BUCKET;
	public static final Item MOLTEN_DEBRIS_BUCKET;
	public static final Item MOLTEN_NETHERITE_BUCKET;
	public static final Item MOLTEN_STEEL_BUCKET;
	public static final Item MOLTEN_GLASS_BUCKET;
	public static final Item CAMPFIRE_KINDLING;
	public static final Item CRANK_RECORD_PLAYER;
	public static final Item PLACER;
	public static final Item COPPER_WIRE;
	public static final Item EXPOSED_COPPER_WIRE;
	public static final Item WEATHERED_COPPER_WIRE;
	public static final Item OXIDIZED_COPPER_WIRE;
	public static final Item WAXED_COPPER_WIRE;
	public static final Item WAXED_EXPOSED_COPPER_WIRE;
	public static final Item WAXED_WEATHERED_COPPER_WIRE;
	public static final Item WAXED_OXIDIZED_COPPER_WIRE;
	public static final Item CHAIR;
	public static final Item TALL_CHAIR;
	public static final Item WOODEN_TANKARD;
	public static final Item BACKPACK;
	public static final Item TOOL_BELT;
	public static final Item OAK_VERTICAL_SLAB;
	public static final Item SPRUCE_VERTICAL_SLAB;
	public static final Item BIRCH_VERTICAL_SLAB;
	public static final Item JUNGLE_VERTICAL_SLAB;
	public static final Item ACACIA_VERTICAL_SLAB;
	public static final Item DARK_OAK_VERTICAL_SLAB;
	public static final Item MANGROVE_VERTICAL_SLAB;
	public static final Item CHERRY_VERTICAL_SLAB;
	public static final Item PALE_OAK_VERTICAL_SLAB;
	public static final Item POPLAR_VERTICAL_SLAB;
	public static final Item BAMBOO_VERTICAL_SLAB;
	public static final Item BAMBOO_MOSAIC_VERTICAL_SLAB;
	public static final Item CRIMSON_VERTICAL_SLAB;
	public static final Item WARPED_VERTICAL_SLAB;
	public static final Item STONE_VERTICAL_SLAB;
	public static final Item COBBLESTONE_VERTICAL_SLAB;
	public static final Item MOSSY_COBBLESTONE_VERTICAL_SLAB;
	public static final Item SMOOTH_STONE_VERTICAL_SLAB;
	public static final Item STONE_BRICK_VERTICAL_SLAB;
	public static final Item MOSSY_STONE_BRICK_VERTICAL_SLAB;
	public static final Item GRANITE_VERTICAL_SLAB;
	public static final Item POLISHED_GRANITE_VERTICAL_SLAB;
	public static final Item DIORITE_VERTICAL_SLAB;
	public static final Item POLISHED_DIORITE_VERTICAL_SLAB;
	public static final Item ANDESITE_VERTICAL_SLAB;
	public static final Item POLISHED_ANDESITE_VERTICAL_SLAB;
	public static final Item COBBLED_DEEPSLATE_VERTICAL_SLAB;
	public static final Item POLISHED_DEEPSLATE_VERTICAL_SLAB;
	public static final Item DEEPSLATE_BRICK_VERTICAL_SLAB;
	public static final Item DEEPSLATE_TILE_VERTICAL_SLAB;
	public static final Item TUFF_VERTICAL_SLAB;
	public static final Item POLISHED_TUFF_VERTICAL_SLAB;
	public static final Item TUFF_BRICK_VERTICAL_SLAB;
	public static final Item BRICK_VERTICAL_SLAB;
	public static final Item MUD_BRICK_VERTICAL_SLAB;
	public static final Item RESIN_BRICK_VERTICAL_SLAB;
	public static final Item SANDSTONE_VERTICAL_SLAB;
	public static final Item SMOOTH_SANDSTONE_VERTICAL_SLAB;
	public static final Item CUT_SANDSTONE_VERTICAL_SLAB;
	public static final Item RED_SANDSTONE_VERTICAL_SLAB;
	public static final Item SMOOTH_RED_SANDSTONE_VERTICAL_SLAB;
	public static final Item CUT_RED_SANDSTONE_VERTICAL_SLAB;
	public static final Item CINNABAR_VERTICAL_SLAB;
	public static final Item POLISHED_CINNABAR_VERTICAL_SLAB;
	public static final Item CINNABAR_BRICK_VERTICAL_SLAB;
	public static final Item SULFUR_VERTICAL_SLAB;
	public static final Item POLISHED_SULFUR_VERTICAL_SLAB;
	public static final Item SULFUR_BRICK_VERTICAL_SLAB;
	public static final Item PRISMARINE_VERTICAL_SLAB;
	public static final Item PRISMARINE_BRICK_VERTICAL_SLAB;
	public static final Item DARK_PRISMARINE_VERTICAL_SLAB;
	public static final Item NETHER_BRICK_VERTICAL_SLAB;
	public static final Item RED_NETHER_BRICK_VERTICAL_SLAB;
	public static final Item BLACKSTONE_VERTICAL_SLAB;
	public static final Item POLISHED_BLACKSTONE_VERTICAL_SLAB;
	public static final Item POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB;
	public static final Item END_STONE_BRICK_VERTICAL_SLAB;
	public static final Item PURPUR_VERTICAL_SLAB;
	public static final Item QUARTZ_VERTICAL_SLAB;
	public static final Item SMOOTH_QUARTZ_VERTICAL_SLAB;
	public static final Item CUT_COPPER_VERTICAL_SLAB;
	public static final Item EXPOSED_CUT_COPPER_VERTICAL_SLAB;
	public static final Item WEATHERED_CUT_COPPER_VERTICAL_SLAB;
	public static final Item OXIDIZED_CUT_COPPER_VERTICAL_SLAB;
	public static final Item WAXED_CUT_COPPER_VERTICAL_SLAB;
	public static final Item WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB;
	public static final Item WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB;
	public static final Item WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB;
	public static final Item WHITE_WOOL_VERTICAL_SLAB;
	public static final Item ORANGE_WOOL_VERTICAL_SLAB;
	public static final Item MAGENTA_WOOL_VERTICAL_SLAB;
	public static final Item LIGHT_BLUE_WOOL_VERTICAL_SLAB;
	public static final Item YELLOW_WOOL_VERTICAL_SLAB;
	public static final Item LIME_WOOL_VERTICAL_SLAB;
	public static final Item PINK_WOOL_VERTICAL_SLAB;
	public static final Item GRAY_WOOL_VERTICAL_SLAB;
	public static final Item LIGHT_GRAY_WOOL_VERTICAL_SLAB;
	public static final Item CYAN_WOOL_VERTICAL_SLAB;
	public static final Item PURPLE_WOOL_VERTICAL_SLAB;
	public static final Item BLUE_WOOL_VERTICAL_SLAB;
	public static final Item BROWN_WOOL_VERTICAL_SLAB;
	public static final Item GREEN_WOOL_VERTICAL_SLAB;
	public static final Item RED_WOOL_VERTICAL_SLAB;
	public static final Item BLACK_WOOL_VERTICAL_SLAB;
	public static final Item WHITE_CONCRETE_VERTICAL_SLAB;
	public static final Item ORANGE_CONCRETE_VERTICAL_SLAB;
	public static final Item MAGENTA_CONCRETE_VERTICAL_SLAB;
	public static final Item LIGHT_BLUE_CONCRETE_VERTICAL_SLAB;
	public static final Item YELLOW_CONCRETE_VERTICAL_SLAB;
	public static final Item LIME_CONCRETE_VERTICAL_SLAB;
	public static final Item PINK_CONCRETE_VERTICAL_SLAB;
	public static final Item GRAY_CONCRETE_VERTICAL_SLAB;
	public static final Item LIGHT_GRAY_CONCRETE_VERTICAL_SLAB;
	public static final Item CYAN_CONCRETE_VERTICAL_SLAB;
	public static final Item PURPLE_CONCRETE_VERTICAL_SLAB;
	public static final Item BLUE_CONCRETE_VERTICAL_SLAB;
	public static final Item BROWN_CONCRETE_VERTICAL_SLAB;
	public static final Item GREEN_CONCRETE_VERTICAL_SLAB;
	public static final Item RED_CONCRETE_VERTICAL_SLAB;
	public static final Item BLACK_CONCRETE_VERTICAL_SLAB;
	public static final Item OAK_LOG_STAIRS;
	public static final Item OAK_LOG_SLAB;
	public static final Item OAK_LOG_WALL;
	public static final Item STRIPPED_OAK_LOG_STAIRS;
	public static final Item STRIPPED_OAK_LOG_SLAB;
	public static final Item STRIPPED_OAK_LOG_WALL;
	public static final Item OAK_WALL;
	public static final Item SPRUCE_LOG_STAIRS;
	public static final Item SPRUCE_LOG_SLAB;
	public static final Item SPRUCE_LOG_WALL;
	public static final Item STRIPPED_SPRUCE_LOG_STAIRS;
	public static final Item STRIPPED_SPRUCE_LOG_SLAB;
	public static final Item STRIPPED_SPRUCE_LOG_WALL;
	public static final Item SPRUCE_WALL;
	public static final Item BIRCH_LOG_STAIRS;
	public static final Item BIRCH_LOG_SLAB;
	public static final Item BIRCH_LOG_WALL;
	public static final Item STRIPPED_BIRCH_LOG_STAIRS;
	public static final Item STRIPPED_BIRCH_LOG_SLAB;
	public static final Item STRIPPED_BIRCH_LOG_WALL;
	public static final Item BIRCH_WALL;
	public static final Item JUNGLE_LOG_STAIRS;
	public static final Item JUNGLE_LOG_SLAB;
	public static final Item JUNGLE_LOG_WALL;
	public static final Item STRIPPED_JUNGLE_LOG_STAIRS;
	public static final Item STRIPPED_JUNGLE_LOG_SLAB;
	public static final Item STRIPPED_JUNGLE_LOG_WALL;
	public static final Item JUNGLE_WALL;
	public static final Item ACACIA_LOG_STAIRS;
	public static final Item ACACIA_LOG_SLAB;
	public static final Item ACACIA_LOG_WALL;
	public static final Item STRIPPED_ACACIA_LOG_STAIRS;
	public static final Item STRIPPED_ACACIA_LOG_SLAB;
	public static final Item STRIPPED_ACACIA_LOG_WALL;
	public static final Item ACACIA_WALL;
	public static final Item CHERRY_LOG_STAIRS;
	public static final Item CHERRY_LOG_SLAB;
	public static final Item CHERRY_LOG_WALL;
	public static final Item STRIPPED_CHERRY_LOG_STAIRS;
	public static final Item STRIPPED_CHERRY_LOG_SLAB;
	public static final Item STRIPPED_CHERRY_LOG_WALL;
	public static final Item CHERRY_WALL;
	public static final Item DARK_OAK_LOG_STAIRS;
	public static final Item DARK_OAK_LOG_SLAB;
	public static final Item DARK_OAK_LOG_WALL;
	public static final Item STRIPPED_DARK_OAK_LOG_STAIRS;
	public static final Item STRIPPED_DARK_OAK_LOG_SLAB;
	public static final Item STRIPPED_DARK_OAK_LOG_WALL;
	public static final Item DARK_OAK_WALL;
	public static final Item PALE_OAK_LOG_STAIRS;
	public static final Item PALE_OAK_LOG_SLAB;
	public static final Item PALE_OAK_LOG_WALL;
	public static final Item STRIPPED_PALE_OAK_LOG_STAIRS;
	public static final Item STRIPPED_PALE_OAK_LOG_SLAB;
	public static final Item STRIPPED_PALE_OAK_LOG_WALL;
	public static final Item PALE_OAK_WALL;
	public static final Item MANGROVE_LOG_STAIRS;
	public static final Item MANGROVE_LOG_SLAB;
	public static final Item MANGROVE_LOG_WALL;
	public static final Item STRIPPED_MANGROVE_LOG_STAIRS;
	public static final Item STRIPPED_MANGROVE_LOG_SLAB;
	public static final Item STRIPPED_MANGROVE_LOG_WALL;
	public static final Item MANGROVE_WALL;
	public static final Item POPLAR_LOG_STAIRS;
	public static final Item POPLAR_LOG_SLAB;
	public static final Item POPLAR_LOG_WALL;
	public static final Item STRIPPED_POPLAR_LOG_STAIRS;
	public static final Item STRIPPED_POPLAR_LOG_SLAB;
	public static final Item STRIPPED_POPLAR_LOG_WALL;
	public static final Item HARDWOOD_LOG_STAIRS;
	public static final Item HARDWOOD_LOG_SLAB;
	public static final Item HARDWOOD_LOG_WALL;
	public static final Item STRIPPED_HARDWOOD_LOG_STAIRS;
	public static final Item STRIPPED_HARDWOOD_LOG_SLAB;
	public static final Item STRIPPED_HARDWOOD_LOG_WALL;
	public static final Item SOFTWOOD_LOG_STAIRS;
	public static final Item QUELL_STEM_STAIRS;
	public static final Item THREN_STALK_STAIRS;
	public static final Item VESH_STEM_STAIRS;
	public static final Item SOFTWOOD_LOG_SLAB;
	public static final Item QUELL_STEM_SLAB;
	public static final Item THREN_STALK_SLAB;
	public static final Item VESH_STEM_SLAB;
	public static final Item SOFTWOOD_LOG_WALL;
	public static final Item QUELL_STEM_WALL;
	public static final Item THREN_STALK_WALL;
	public static final Item VESH_STEM_WALL;
	public static final Item STRIPPED_SOFTWOOD_LOG_STAIRS;
	public static final Item STRIPPED_QUELL_STEM_STAIRS;
	public static final Item STRIPPED_THREN_STALK_STAIRS;
	public static final Item STRIPPED_VESH_STEM_STAIRS;
	public static final Item STRIPPED_SOFTWOOD_LOG_SLAB;
	public static final Item STRIPPED_QUELL_STEM_SLAB;
	public static final Item STRIPPED_THREN_STALK_SLAB;
	public static final Item STRIPPED_VESH_STEM_SLAB;
	public static final Item STRIPPED_SOFTWOOD_LOG_WALL;
	public static final Item STRIPPED_QUELL_STEM_WALL;
	public static final Item STRIPPED_THREN_STALK_WALL;
	public static final Item STRIPPED_VESH_STEM_WALL;
	public static final Item POPLAR_WALL;
	public static final Item MAPLE_LOG_STAIRS;
	public static final Item MAPLE_LOG_SLAB;
	public static final Item MAPLE_LOG_WALL;
	public static final Item STRIPPED_MAPLE_LOG_STAIRS;
	public static final Item STRIPPED_MAPLE_LOG_SLAB;
	public static final Item STRIPPED_MAPLE_LOG_WALL;
	public static final Item MAPLE_WALL;
	public static final Item BAMBOO_BLOCK_STAIRS;
	public static final Item BAMBOO_BLOCK_SLAB;
	public static final Item BAMBOO_BLOCK_WALL;
	public static final Item STRIPPED_BAMBOO_BLOCK_STAIRS;
	public static final Item STRIPPED_BAMBOO_BLOCK_SLAB;
	public static final Item STRIPPED_BAMBOO_BLOCK_WALL;
	public static final Item BAMBOO_WALL;
	public static final Item CRIMSON_STEM_STAIRS;
	public static final Item CRIMSON_STEM_SLAB;
	public static final Item CRIMSON_STEM_WALL;
	public static final Item STRIPPED_CRIMSON_STEM_STAIRS;
	public static final Item STRIPPED_CRIMSON_STEM_SLAB;
	public static final Item STRIPPED_CRIMSON_STEM_WALL;
	public static final Item CRIMSON_WALL;
	public static final Item WARPED_STEM_STAIRS;
	public static final Item WARPED_STEM_SLAB;
	public static final Item WARPED_STEM_WALL;
	public static final Item STRIPPED_WARPED_STEM_STAIRS;
	public static final Item STRIPPED_WARPED_STEM_SLAB;
	public static final Item STRIPPED_WARPED_STEM_WALL;
	public static final Item WARPED_WALL;
	public static final Item OAK_STUMP;
	public static final Item STRIPPED_OAK_STUMP;
	public static final Item SPRUCE_STUMP;
	public static final Item STRIPPED_SPRUCE_STUMP;
	public static final Item BIRCH_STUMP;
	public static final Item STRIPPED_BIRCH_STUMP;
	public static final Item JUNGLE_STUMP;
	public static final Item STRIPPED_JUNGLE_STUMP;
	public static final Item ACACIA_STUMP;
	public static final Item STRIPPED_ACACIA_STUMP;
	public static final Item CHERRY_STUMP;
	public static final Item STRIPPED_CHERRY_STUMP;
	public static final Item DARK_OAK_STUMP;
	public static final Item STRIPPED_DARK_OAK_STUMP;
	public static final Item PALE_OAK_STUMP;
	public static final Item STRIPPED_PALE_OAK_STUMP;
	public static final Item MANGROVE_STUMP;
	public static final Item STRIPPED_MANGROVE_STUMP;
	public static final Item POPLAR_STUMP;
	public static final Item STRIPPED_POPLAR_STUMP;
	public static final Item CRIMSON_STUMP;
	public static final Item STRIPPED_CRIMSON_STUMP;
	public static final Item WARPED_STUMP;
	public static final Item STRIPPED_WARPED_STUMP;
	public static final Item HARDWOOD_STUMP;
	public static final Item STRIPPED_HARDWOOD_STUMP;
	public static final Item SOFTWOOD_STUMP;
	public static final Item QUELL_STUMP;
	public static final Item THREN_STUMP;
	public static final Item VESH_STUMP;
	public static final Item STRIPPED_SOFTWOOD_STUMP;
	public static final Item STRIPPED_QUELL_STUMP;
	public static final Item STRIPPED_THREN_STUMP;
	public static final Item STRIPPED_VESH_STUMP;

	private static final ToolMaterial FLINT_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 40, 3.0F, 0.0F, 5, TagKey.create(Registries.ITEM, Reticula.id("flint_tool_materials")));
	private static final ToolMaterial CRUDE_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 16, 2.0F, 0.0F, 5, ItemTags.WOODEN_TOOL_MATERIALS);
	private static final ResourceKey<JukeboxSong> SUNDAY_CLOTHES_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("sunday_clothes"));
	private static final ResourceKey<JukeboxSong> SET_THE_WORLD_ON_FIRE_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("set_the_world_on_fire"));
	private static final ResourceKey<JukeboxSong> MEET_AGAIN_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("meet_again"));
	private static final ResourceKey<JukeboxSong> TIME_GO_FISHING_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("time_go_fishing"));
	private static final ResourceKey<JukeboxSong> NO_TIME_FOR_CAUTION_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("no_time_for_caution"));
	private static final ResourceKey<JukeboxSong> LIBETS_DELAY_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("libets_delay"));
	private static final ResourceKey<JukeboxSong> AT_DOOMS_GATE_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("at_dooms_gate"));
	private static final ResourceKey<JukeboxSong> COMPLEX_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("complex"));
	private static final ResourceKey<JukeboxSong> LAVENDER_TOWN_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("lavender_town"));
	private static final ResourceKey<JukeboxSong> BURNING_MEMORY_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("burning_memory"));
	private static final ResourceKey<JukeboxSong> LOBOTOMY_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("lobotomy"));
	private static final ResourceKey<JukeboxSong> HALO_SONG = ResourceKey.create(Registries.JUKEBOX_SONG, Reticula.id("halo"));

	static {
		GLOW_SQUID_BUCKET = registerItem("glow_squid_bucket",
				p -> new MobBucketItem(EntityTypes.GLOW_SQUID, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY));

		WOODEN_BUCKET = registerItem("wooden_bucket", p -> new WoodenBucketItem(false, p), new Item.Properties().stacksTo(16));
		WOODEN_WATER_BUCKET = registerItem("wooden_water_bucket", p -> new WoodenBucketItem(true, p),
				new Item.Properties().craftRemainder(WOODEN_BUCKET).stacksTo(1));

		COPPER_CAN = registerItem("copper_can", CopperCanItem::new, new Item.Properties().stacksTo(16));

		BUILDER_WRENCH = registerItem("builder_wrench", BuilderWrenchItem::new, new Item.Properties()
				.stacksTo(1)
				.component(DataComponents.DEBUG_STICK_STATE, DebugStickState.EMPTY));

		REDSTONE_STRIKER = registerItem("redstone_striker", RedstoneStrikerItem::new, new Item.Properties().durability(32));

		FLINT_STRIKER = registerItem("flint_striker", FlintStrikerItem::new, new Item.Properties().durability(32).dispensed(DispenseBehaviorIds.FLINT_AND_STEEL));

		ROCK = registerItem("rock", Item::new, new Item.Properties());
		FLINT_SHARD = registerItem("flint_shard", Item::new, new Item.Properties());

		HEMP_SEEDS = registerItem("hemp_seeds", p -> new BlockItem(ReticulaBlocks.HEMP_CROP, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));

		WILD_HEMP = registerItem("wild_hemp", p -> new BlockItem(ReticulaBlocks.WILD_HEMP, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));

		REEDS = registerItem("reeds", p -> new BlockItem(ReticulaBlocks.REEDS, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW_MEDIUM));

		HEMP_FIBER = registerItem("hemp_fiber", Item::new, new Item.Properties());

		HEMP_STRING = registerItem("hemp_string", Item::new, new Item.Properties());
		ROPE = registerBlockItem("rope", ReticulaBlocks.ROPE);
		TRELLIS = registerItem("trellis", p -> new BlockItem(ReticulaBlocks.TRELLIS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		TOOL_HANDLE = registerItem("tool_handle", ToolHandleItem::new, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS));

		FLINT_HATCHET = registerItem("flint_hatchet", Item::new, new Item.Properties().axe(FLINT_MATERIAL, 4.0F, -3.2F));
		FLINT_KNIFE = registerItem("flint_knife", Item::new, new Item.Properties().sword(FLINT_MATERIAL, 1.5F, -2.0F));
		FLINT_SHOVEL = registerItem("flint_shovel", FlintShovelItem::new, new Item.Properties().shovel(FLINT_MATERIAL, 1.5F, -3.0F));
		COW_HIDE = registerItem("cow_hide", Item::new, new Item.Properties());
		MOOSHROOM_HIDE = registerItem("mooshroom_hide", Item::new, new Item.Properties());
		MOOBLOOM_HIDE = registerItem("moobloom_hide", Item::new, new Item.Properties());
		MOOLIP_HIDE = registerItem("moolip_hide", Item::new, new Item.Properties());
		PIG_HIDE = registerItem("pig_hide", Item::new, new Item.Properties());
		HOGLIN_HIDE = registerItem("hoglin_hide", Item::new, new Item.Properties());
		SHEEP_HIDE = registerItem("sheep_hide", Item::new, new Item.Properties());
		HORSE_HIDE = registerItem("horse_hide", Item::new, new Item.Properties());
		DONKEY_HIDE = registerItem("donkey_hide", Item::new, new Item.Properties());
		MULE_HIDE = registerItem("mule_hide", Item::new, new Item.Properties());
		LLAMA_HIDE = registerItem("llama_hide", Item::new, new Item.Properties());
		BARK = registerItem("bark", Item::new, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		BARK_BASKET = registerItem("bark_basket", p -> new BarkBasketItem(ReticulaBlocks.BARK_BASKET, p),
			new Item.Properties().useBlockDescriptionPrefix().stacksTo(1).component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY));
		TABLE_CLOTH = registerBlockItem("table_cloth", ReticulaBlocks.TABLE_CLOTH);
		PACKING_TAPE = registerItem("packing_tape", PackingTapeItem::new, new Item.Properties().durability(8));
		PACKAGED_BLOCK = registerItem("packaged_block", p -> new PackagedBlockItem(ReticulaBlocks.PACKAGED_BLOCK, p),
			new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		FAT = registerItem("fat", Item::new, new Item.Properties());
		TALLOW = registerItem("tallow", Item::new, new Item.Properties());
		COD_FILLET = registerItem("cod_fillet", Item::new, new Item.Properties().food(Foods.COD));
		COOKED_COD_FILLET = registerItem("cooked_cod_fillet", Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.7F).build()));
		SALMON_FILLET = registerItem("salmon_fillet", Item::new, new Item.Properties().food(Foods.SALMON));
		COOKED_SALMON_FILLET = registerItem("cooked_salmon_fillet", Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.9F).build()));
		LARGEMOUTH_BASS = registerItem("largemouth_bass", Item::new, new Item.Properties().food(Foods.COD));
		BLUEGILL = registerItem("bluegill", Item::new, new Item.Properties().food(Foods.COD));
		RAINBOW_TROUT = registerItem("rainbow_trout", Item::new, new Item.Properties().food(Foods.COD));
		YELLOW_PERCH = registerItem("yellow_perch", Item::new, new Item.Properties().food(Foods.COD));
		NORTHERN_PIKE = registerItem("northern_pike", Item::new, new Item.Properties().food(Foods.COD));
		CATFISH = registerItem("catfish", Item::new, new Item.Properties().food(Foods.COD));
		CARP = registerItem("carp", Item::new, new Item.Properties().food(Foods.COD));
		STURGEON = registerItem("sturgeon", Item::new, new Item.Properties().food(Foods.COD));
		MACKEREL = registerItem("mackerel", Item::new, new Item.Properties().food(Foods.COD));
		TUNA = registerItem("tuna", Item::new, new Item.Properties().food(Foods.COD));
		HERRING = registerItem("herring", Item::new, new Item.Properties().food(Foods.COD));
		RED_SNAPPER = registerItem("red_snapper", Item::new, new Item.Properties().food(Foods.COD));
		FLOUNDER = registerItem("flounder", Item::new, new Item.Properties().food(Foods.COD));
		SWORDFISH = registerItem("swordfish", Item::new, new Item.Properties().food(Foods.COD));
		PIRANHA = registerItem("piranha", Item::new, new Item.Properties().food(Foods.COD));
		ALLIGATOR_GAR = registerItem("alligator_gar", Item::new, new Item.Properties().food(Foods.COD));
		KOI = registerItem("koi", Item::new, new Item.Properties().food(Foods.COD));
		LIONFISH = registerItem("lionfish", Item::new, new Item.Properties().food(Foods.COD));
		ANGLERFISH = registerItem("anglerfish", Item::new, new Item.Properties().food(Foods.COD));
		ARCTIC_CHAR = registerItem("arctic_char", Item::new, new Item.Properties().food(Foods.COD));
		EEL = registerItem("eel", Item::new, new Item.Properties().food(Foods.COD));
		CAVEFISH = registerItem("cavefish", Item::new, new Item.Properties().food(Foods.COD));
		LARGEMOUTH_BASS_BUCKET = registerItem("largemouth_bass_bucket",
				p -> new MobBucketItem(ReticulaEntities.LARGEMOUTH_BASS, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		BLUEGILL_BUCKET = registerItem("bluegill_bucket",
				p -> new MobBucketItem(ReticulaEntities.BLUEGILL, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		RAINBOW_TROUT_BUCKET = registerItem("rainbow_trout_bucket",
				p -> new MobBucketItem(ReticulaEntities.RAINBOW_TROUT, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		YELLOW_PERCH_BUCKET = registerItem("yellow_perch_bucket",
				p -> new MobBucketItem(ReticulaEntities.YELLOW_PERCH, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		NORTHERN_PIKE_BUCKET = registerItem("northern_pike_bucket",
				p -> new MobBucketItem(ReticulaEntities.NORTHERN_PIKE, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		CATFISH_BUCKET = registerItem("catfish_bucket",
				p -> new MobBucketItem(ReticulaEntities.CATFISH, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		CARP_BUCKET = registerItem("carp_bucket",
				p -> new MobBucketItem(ReticulaEntities.CARP, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		STURGEON_BUCKET = registerItem("sturgeon_bucket",
				p -> new MobBucketItem(ReticulaEntities.STURGEON, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MACKEREL_BUCKET = registerItem("mackerel_bucket",
				p -> new MobBucketItem(ReticulaEntities.MACKEREL, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		TUNA_BUCKET = registerItem("tuna_bucket",
				p -> new MobBucketItem(ReticulaEntities.TUNA, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		HERRING_BUCKET = registerItem("herring_bucket",
				p -> new MobBucketItem(ReticulaEntities.HERRING, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		RED_SNAPPER_BUCKET = registerItem("red_snapper_bucket",
				p -> new MobBucketItem(ReticulaEntities.RED_SNAPPER, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		FLOUNDER_BUCKET = registerItem("flounder_bucket",
				p -> new MobBucketItem(ReticulaEntities.FLOUNDER, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		SWORDFISH_BUCKET = registerItem("swordfish_bucket",
				p -> new MobBucketItem(ReticulaEntities.SWORDFISH, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		PIRANHA_BUCKET = registerItem("piranha_bucket",
				p -> new MobBucketItem(ReticulaEntities.PIRANHA, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		ALLIGATOR_GAR_BUCKET = registerItem("alligator_gar_bucket",
				p -> new MobBucketItem(ReticulaEntities.ALLIGATOR_GAR, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		KOI_BUCKET = registerItem("koi_bucket",
				p -> new MobBucketItem(ReticulaEntities.KOI, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		LIONFISH_BUCKET = registerItem("lionfish_bucket",
				p -> new MobBucketItem(ReticulaEntities.LIONFISH, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		ANGLERFISH_BUCKET = registerItem("anglerfish_bucket",
				p -> new MobBucketItem(ReticulaEntities.ANGLERFISH, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		ARCTIC_CHAR_BUCKET = registerItem("arctic_char_bucket",
				p -> new MobBucketItem(ReticulaEntities.ARCTIC_CHAR, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		EEL_BUCKET = registerItem("eel_bucket",
				p -> new MobBucketItem(ReticulaEntities.EEL, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		CAVEFISH_BUCKET = registerItem("cavefish_bucket",
				p -> new MobBucketItem(ReticulaEntities.CAVEFISH, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.component(DataComponents.FOOD, Foods.COD).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		FIELD_GUIDE = registerItem("field_guide", GuideBookItem::new, new Item.Properties().stacksTo(1));
		FORGE_HANDBOOK = registerItem("forge_handbook", GuideBookItem::new, new Item.Properties().stacksTo(1));
		ENGINEERS_HANDBOOK = registerItem("engineers_handbook", GuideBookItem::new, new Item.Properties().stacksTo(1));
		ENCHANTERS_CODEX = registerItem("enchanters_codex", GuideBookItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		COOK_BOOK = registerItem("cook_book", GuideBookItem::new, new Item.Properties().stacksTo(1));
		ANGLERS_BESTIARY = registerItem("anglers_bestiary", AnglersBestiaryItem::new, new Item.Properties().stacksTo(1));
		SPELL_BOOK = registerItem("spell_book", SpellBookItem::new, new Item.Properties().stacksTo(16));
		TIDAL_TABLET = registerItem("tidal_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.RESPIRATION, Enchantments.AQUA_AFFINITY, Enchantments.DEPTH_STRIDER, Enchantments.IMPALING, Enchantments.RIPTIDE, Enchantments.LOYALTY, Enchantments.CHANNELING)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		MARINER_TABLET = registerItem("mariner_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.LUCK_OF_THE_SEA, Enchantments.LURE)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		INFERNAL_TABLET = registerItem("infernal_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.FIRE_ASPECT, Enchantments.FLAME, Enchantments.FIRE_PROTECTION)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		PIGLIN_TABLET = registerItem("piglin_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.SOUL_SPEED, Enchantments.BLAST_PROTECTION)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		DELVER_TABLET = registerItem("delver_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.EFFICIENCY, Enchantments.FORTUNE, Enchantments.SILK_TOUCH, Enchantments.UNBREAKING)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		DESERT_TABLET = registerItem("desert_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS, Enchantments.PROJECTILE_PROTECTION)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		JUNGLE_TABLET = registerItem("jungle_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.THORNS, Enchantments.POWER, Enchantments.PUNCH)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		RAIDER_TABLET = registerItem("raider_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.MULTISHOT, Enchantments.QUICK_CHARGE, Enchantments.PIERCING)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		MANSION_TABLET = registerItem("mansion_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.LOOTING, Enchantments.SHARPNESS, Enchantments.KNOCKBACK, Enchantments.SWEEPING_EDGE)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		FROST_TABLET = registerItem("frost_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.FROST_WALKER)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		STRONGHOLD_TABLET = registerItem("stronghold_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.PROTECTION, Enchantments.INFINITY, Enchantments.FEATHER_FALLING)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		SCULK_TABLET = registerItem("sculk_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.SWIFT_SNEAK)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		TRIAL_TABLET = registerItem("trial_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.DENSITY, Enchantments.BREACH, Enchantments.WIND_BURST, Enchantments.LUNGE)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		END_TABLET = registerItem("end_tablet", properties -> new EnchantingTabletItem(properties, List.of(Enchantments.MENDING)),
				new Item.Properties().stacksTo(16).rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		DESERT_EYE = registerItem("desert_eye", p -> new ThemedEyeItem(ThemedEye.DESERT, p), new Item.Properties());
		JUNGLE_EYE = registerItem("jungle_eye", p -> new ThemedEyeItem(ThemedEye.JUNGLE, p), new Item.Properties());
		FROST_EYE = registerItem("frost_eye", p -> new ThemedEyeItem(ThemedEye.FROST, p), new Item.Properties());
		MARINER_EYE = registerItem("mariner_eye", p -> new ThemedEyeItem(ThemedEye.MARINER, p), new Item.Properties());
		TIDAL_EYE = registerItem("tidal_eye", p -> new ThemedEyeItem(ThemedEye.TIDAL, p), new Item.Properties());
		DELVER_EYE = registerItem("delver_eye", p -> new ThemedEyeItem(ThemedEye.DELVER, p), new Item.Properties());
		RAIDER_EYE = registerItem("raider_eye", p -> new ThemedEyeItem(ThemedEye.RAIDER, p), new Item.Properties());
		MANSION_EYE = registerItem("mansion_eye", p -> new ThemedEyeItem(ThemedEye.MANSION, p), new Item.Properties());
		INFERNAL_EYE = registerItem("infernal_eye", p -> new ThemedEyeItem(ThemedEye.INFERNAL, p), new Item.Properties());
		PIGLIN_EYE = registerItem("piglin_eye", p -> new ThemedEyeItem(ThemedEye.PIGLIN, p), new Item.Properties());
		SCULK_EYE = registerItem("sculk_eye", p -> new ThemedEyeItem(ThemedEye.SCULK, p), new Item.Properties());
		TRIAL_EYE = registerItem("trial_eye", p -> new ThemedEyeItem(ThemedEye.TRIAL, p), new Item.Properties());
		BLANK_TABLET = registerItem("blank_tablet", Item::new, new Item.Properties());
		PICKAXE_HEAD_CLAY_MOLD = registerItem("pickaxe_head_clay_mold", p -> new MoldItem(ForgePartShape.PICKAXE_HEAD, p), new Item.Properties());
		AXE_HEAD_CLAY_MOLD = registerItem("axe_head_clay_mold", p -> new MoldItem(ForgePartShape.AXE_HEAD, p), new Item.Properties());
		SHOVEL_HEAD_CLAY_MOLD = registerItem("shovel_head_clay_mold", p -> new MoldItem(ForgePartShape.SHOVEL_HEAD, p), new Item.Properties());
		HOE_HEAD_CLAY_MOLD = registerItem("hoe_head_clay_mold", p -> new MoldItem(ForgePartShape.HOE_HEAD, p), new Item.Properties());
		SWORD_BLADE_CLAY_MOLD = registerItem("sword_blade_clay_mold", p -> new MoldItem(ForgePartShape.SWORD_BLADE, p), new Item.Properties());
		SWORD_GUARD_CLAY_MOLD = registerItem("sword_guard_clay_mold", p -> new MoldItem(ForgePartShape.SWORD_GUARD, p), new Item.Properties());
		SPEAR_HEAD_CLAY_MOLD = registerItem("spear_head_clay_mold", p -> new MoldItem(ForgePartShape.SPEAR_HEAD, p), new Item.Properties());
		KNIFE_BLADE_CLAY_MOLD = registerItem("knife_blade_clay_mold", p -> new MoldItem(ForgePartShape.KNIFE_BLADE, p), new Item.Properties());
		HELMET_PLATE_CLAY_MOLD = registerItem("helmet_plate_clay_mold", p -> new MoldItem(ForgePartShape.HELMET_PLATE, p), new Item.Properties());
		CHESTPLATE_PLATE_CLAY_MOLD = registerItem("chestplate_plate_clay_mold", p -> new MoldItem(ForgePartShape.CHESTPLATE_PLATE, p), new Item.Properties());
		LEGGINGS_PLATE_CLAY_MOLD = registerItem("leggings_plate_clay_mold", p -> new MoldItem(ForgePartShape.LEGGINGS_PLATE, p), new Item.Properties());
		BOOTS_PLATE_CLAY_MOLD = registerItem("boots_plate_clay_mold", p -> new MoldItem(ForgePartShape.BOOTS_PLATE, p), new Item.Properties());
		INGOT_CLAY_MOLD = registerItem("ingot_clay_mold", p -> new MoldItem(ForgePartShape.INGOT, p), new Item.Properties());
		NUGGET_CLAY_MOLD = registerItem("nugget_clay_mold", p -> new MoldItem(ForgePartShape.NUGGET, p), new Item.Properties());
		BOTTLE_CLAY_MOLD = registerItem("bottle_clay_mold", p -> new MoldItem(ForgePartShape.BOTTLE, p), new Item.Properties());
		// Molds were called casts until 2026-12-29, and came in sand and iron before clay, fireclay and netherite scrap. Old
		// worlds load the old ids as these and save the new ones. An alias isn't followed twice, so each goes straight to today's id.
		for (final ForgePartShape shape : ForgePartShape.values()) {
			if (!shape.noClayMold()) {
				addMoldAlias(shape.serializedName() + "_sand_cast", shape.serializedName() + "_clay_mold");
				addMoldAlias(shape.serializedName() + "_clay_cast", shape.serializedName() + "_clay_mold");
			}
			addMoldAlias(shape.serializedName() + "_fireclay_cast", shape.serializedName() + "_fireclay_mold");
			addMoldAlias(shape.serializedName() + "_iron_cast", shape.serializedName() + "_fireclay_mold");
			addMoldAlias(shape.serializedName() + "_netherite_scrap_cast", shape.serializedName() + "_netherite_scrap_mold");
		}
		addMoldAlias("gear_iron_cast", "gear_iron_mold");
		addMoldAlias("steel_frame_iron_cast", "steel_frame_iron_mold");
		BuiltInRegistries.ITEM.addAlias(Reticula.id("blank_sand_cast"), BuiltInRegistries.ITEM.getKey(Items.CLAY_BALL));
		PICKAXE_HEAD_FIRECLAY_MOLD = registerItem("pickaxe_head_fireclay_mold", p -> new MoldItem(ForgePartShape.PICKAXE_HEAD, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		AXE_HEAD_FIRECLAY_MOLD = registerItem("axe_head_fireclay_mold", p -> new MoldItem(ForgePartShape.AXE_HEAD, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		SHOVEL_HEAD_FIRECLAY_MOLD = registerItem("shovel_head_fireclay_mold", p -> new MoldItem(ForgePartShape.SHOVEL_HEAD, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		HOE_HEAD_FIRECLAY_MOLD = registerItem("hoe_head_fireclay_mold", p -> new MoldItem(ForgePartShape.HOE_HEAD, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		SWORD_BLADE_FIRECLAY_MOLD = registerItem("sword_blade_fireclay_mold", p -> new MoldItem(ForgePartShape.SWORD_BLADE, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		SWORD_GUARD_FIRECLAY_MOLD = registerItem("sword_guard_fireclay_mold", p -> new MoldItem(ForgePartShape.SWORD_GUARD, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		SPEAR_HEAD_FIRECLAY_MOLD = registerItem("spear_head_fireclay_mold", p -> new MoldItem(ForgePartShape.SPEAR_HEAD, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		KNIFE_BLADE_FIRECLAY_MOLD = registerItem("knife_blade_fireclay_mold", p -> new MoldItem(ForgePartShape.KNIFE_BLADE, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		HELMET_PLATE_FIRECLAY_MOLD = registerItem("helmet_plate_fireclay_mold", p -> new MoldItem(ForgePartShape.HELMET_PLATE, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		CHESTPLATE_PLATE_FIRECLAY_MOLD = registerItem("chestplate_plate_fireclay_mold", p -> new MoldItem(ForgePartShape.CHESTPLATE_PLATE, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		LEGGINGS_PLATE_FIRECLAY_MOLD = registerItem("leggings_plate_fireclay_mold", p -> new MoldItem(ForgePartShape.LEGGINGS_PLATE, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		BOOTS_PLATE_FIRECLAY_MOLD = registerItem("boots_plate_fireclay_mold", p -> new MoldItem(ForgePartShape.BOOTS_PLATE, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		INGOT_FIRECLAY_MOLD = registerItem("ingot_fireclay_mold", p -> new MoldItem(ForgePartShape.INGOT, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		NUGGET_FIRECLAY_MOLD = registerItem("nugget_fireclay_mold", p -> new MoldItem(ForgePartShape.NUGGET, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		BOTTLE_FIRECLAY_MOLD = registerItem("bottle_fireclay_mold", p -> new MoldItem(ForgePartShape.BOTTLE, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		HAMMER_HEAD_FIRECLAY_MOLD = registerItem("hammer_head_fireclay_mold", p -> new MoldItem(ForgePartShape.HAMMER_HEAD, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		DOLABRA_HEAD_FIRECLAY_MOLD = registerItem("dolabra_head_fireclay_mold", p -> new MoldItem(ForgePartShape.DOLABRA_HEAD, p), new Item.Properties().durability(MoldItem.FIRECLAY_USES));
		PICKAXE_HEAD_NETHERITE_SCRAP_MOLD = registerItem("pickaxe_head_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.PICKAXE_HEAD, p), new Item.Properties().fireResistant());
		AXE_HEAD_NETHERITE_SCRAP_MOLD = registerItem("axe_head_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.AXE_HEAD, p), new Item.Properties().fireResistant());
		SHOVEL_HEAD_NETHERITE_SCRAP_MOLD = registerItem("shovel_head_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.SHOVEL_HEAD, p), new Item.Properties().fireResistant());
		HOE_HEAD_NETHERITE_SCRAP_MOLD = registerItem("hoe_head_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.HOE_HEAD, p), new Item.Properties().fireResistant());
		SWORD_BLADE_NETHERITE_SCRAP_MOLD = registerItem("sword_blade_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.SWORD_BLADE, p), new Item.Properties().fireResistant());
		SWORD_GUARD_NETHERITE_SCRAP_MOLD = registerItem("sword_guard_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.SWORD_GUARD, p), new Item.Properties().fireResistant());
		SPEAR_HEAD_NETHERITE_SCRAP_MOLD = registerItem("spear_head_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.SPEAR_HEAD, p), new Item.Properties().fireResistant());
		KNIFE_BLADE_NETHERITE_SCRAP_MOLD = registerItem("knife_blade_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.KNIFE_BLADE, p), new Item.Properties().fireResistant());
		HELMET_PLATE_NETHERITE_SCRAP_MOLD = registerItem("helmet_plate_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.HELMET_PLATE, p), new Item.Properties().fireResistant());
		CHESTPLATE_PLATE_NETHERITE_SCRAP_MOLD = registerItem("chestplate_plate_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.CHESTPLATE_PLATE, p), new Item.Properties().fireResistant());
		LEGGINGS_PLATE_NETHERITE_SCRAP_MOLD = registerItem("leggings_plate_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.LEGGINGS_PLATE, p), new Item.Properties().fireResistant());
		BOOTS_PLATE_NETHERITE_SCRAP_MOLD = registerItem("boots_plate_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.BOOTS_PLATE, p), new Item.Properties().fireResistant());
		INGOT_NETHERITE_SCRAP_MOLD = registerItem("ingot_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.INGOT, p), new Item.Properties().fireResistant());
		NUGGET_NETHERITE_SCRAP_MOLD = registerItem("nugget_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.NUGGET, p), new Item.Properties().fireResistant());
		BOTTLE_NETHERITE_SCRAP_MOLD = registerItem("bottle_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.BOTTLE, p), new Item.Properties().fireResistant());
		HAMMER_HEAD_NETHERITE_SCRAP_MOLD = registerItem("hammer_head_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.HAMMER_HEAD, p), new Item.Properties().fireResistant());
		DOLABRA_HEAD_NETHERITE_SCRAP_MOLD = registerItem("dolabra_head_netherite_scrap_mold", p -> new MoldItem(ForgePartShape.DOLABRA_HEAD, p), new Item.Properties().fireResistant());
		FIRECLAY_BALL = registerItem("fireclay_ball", Item::new, new Item.Properties());
		FIRECLAY_BRICK = registerItem("fireclay_brick", Item::new, new Item.Properties());
		CINDER_BRICK = registerItem("cinder_brick", Item::new, new Item.Properties());
		COPPER_PICKAXE_HEAD = registerItem("copper_pickaxe_head", p -> new ForgePartItem(ForgePartShape.PICKAXE_HEAD, p), new Item.Properties());
		COPPER_AXE_HEAD = registerItem("copper_axe_head", p -> new ForgePartItem(ForgePartShape.AXE_HEAD, p), new Item.Properties());
		COPPER_SHOVEL_HEAD = registerItem("copper_shovel_head", p -> new ForgePartItem(ForgePartShape.SHOVEL_HEAD, p), new Item.Properties());
		COPPER_HOE_HEAD = registerItem("copper_hoe_head", p -> new ForgePartItem(ForgePartShape.HOE_HEAD, p), new Item.Properties());
		COPPER_SWORD_BLADE = registerItem("copper_sword_blade", p -> new ForgePartItem(ForgePartShape.SWORD_BLADE, p), new Item.Properties());
		COPPER_SWORD_GUARD = registerItem("copper_sword_guard", p -> new ForgePartItem(ForgePartShape.SWORD_GUARD, p), new Item.Properties());
		COPPER_SPEAR_HEAD = registerItem("copper_spear_head", p -> new ForgePartItem(ForgePartShape.SPEAR_HEAD, p), new Item.Properties());
		COPPER_KNIFE_BLADE = registerItem("copper_knife_blade", p -> new ForgePartItem(ForgePartShape.KNIFE_BLADE, p), new Item.Properties());
		IRON_PICKAXE_HEAD = registerItem("iron_pickaxe_head", p -> new ForgePartItem(ForgePartShape.PICKAXE_HEAD, p), new Item.Properties());
		IRON_AXE_HEAD = registerItem("iron_axe_head", p -> new ForgePartItem(ForgePartShape.AXE_HEAD, p), new Item.Properties());
		IRON_SHOVEL_HEAD = registerItem("iron_shovel_head", p -> new ForgePartItem(ForgePartShape.SHOVEL_HEAD, p), new Item.Properties());
		IRON_HOE_HEAD = registerItem("iron_hoe_head", p -> new ForgePartItem(ForgePartShape.HOE_HEAD, p), new Item.Properties());
		IRON_SWORD_BLADE = registerItem("iron_sword_blade", p -> new ForgePartItem(ForgePartShape.SWORD_BLADE, p), new Item.Properties());
		IRON_SWORD_GUARD = registerItem("iron_sword_guard", p -> new ForgePartItem(ForgePartShape.SWORD_GUARD, p), new Item.Properties());
		IRON_SPEAR_HEAD = registerItem("iron_spear_head", p -> new ForgePartItem(ForgePartShape.SPEAR_HEAD, p), new Item.Properties());
		IRON_KNIFE_BLADE = registerItem("iron_knife_blade", p -> new ForgePartItem(ForgePartShape.KNIFE_BLADE, p), new Item.Properties());
		GOLDEN_PICKAXE_HEAD = registerItem("golden_pickaxe_head", p -> new ForgePartItem(ForgePartShape.PICKAXE_HEAD, p), new Item.Properties());
		GOLDEN_AXE_HEAD = registerItem("golden_axe_head", p -> new ForgePartItem(ForgePartShape.AXE_HEAD, p), new Item.Properties());
		GOLDEN_SHOVEL_HEAD = registerItem("golden_shovel_head", p -> new ForgePartItem(ForgePartShape.SHOVEL_HEAD, p), new Item.Properties());
		GOLDEN_HOE_HEAD = registerItem("golden_hoe_head", p -> new ForgePartItem(ForgePartShape.HOE_HEAD, p), new Item.Properties());
		GOLDEN_SWORD_BLADE = registerItem("golden_sword_blade", p -> new ForgePartItem(ForgePartShape.SWORD_BLADE, p), new Item.Properties());
		GOLDEN_SWORD_GUARD = registerItem("golden_sword_guard", p -> new ForgePartItem(ForgePartShape.SWORD_GUARD, p), new Item.Properties());
		GOLDEN_SPEAR_HEAD = registerItem("golden_spear_head", p -> new ForgePartItem(ForgePartShape.SPEAR_HEAD, p), new Item.Properties());
		GOLDEN_KNIFE_BLADE = registerItem("golden_knife_blade", p -> new ForgePartItem(ForgePartShape.KNIFE_BLADE, p), new Item.Properties());
		NETHERITE_PICKAXE_HEAD = registerItem("netherite_pickaxe_head", p -> new ForgePartItem(ForgePartShape.PICKAXE_HEAD, p), new Item.Properties());
		NETHERITE_AXE_HEAD = registerItem("netherite_axe_head", p -> new ForgePartItem(ForgePartShape.AXE_HEAD, p), new Item.Properties());
		NETHERITE_SHOVEL_HEAD = registerItem("netherite_shovel_head", p -> new ForgePartItem(ForgePartShape.SHOVEL_HEAD, p), new Item.Properties());
		NETHERITE_HOE_HEAD = registerItem("netherite_hoe_head", p -> new ForgePartItem(ForgePartShape.HOE_HEAD, p), new Item.Properties());
		NETHERITE_SWORD_BLADE = registerItem("netherite_sword_blade", p -> new ForgePartItem(ForgePartShape.SWORD_BLADE, p), new Item.Properties());
		NETHERITE_SWORD_GUARD = registerItem("netherite_sword_guard", p -> new ForgePartItem(ForgePartShape.SWORD_GUARD, p), new Item.Properties());
		NETHERITE_SPEAR_HEAD = registerItem("netherite_spear_head", p -> new ForgePartItem(ForgePartShape.SPEAR_HEAD, p), new Item.Properties());
		NETHERITE_KNIFE_BLADE = registerItem("netherite_knife_blade", p -> new ForgePartItem(ForgePartShape.KNIFE_BLADE, p), new Item.Properties());
		STEEL_PICKAXE_HEAD = registerItem("steel_pickaxe_head", p -> new ForgePartItem(ForgePartShape.PICKAXE_HEAD, p), new Item.Properties());
		STEEL_AXE_HEAD = registerItem("steel_axe_head", p -> new ForgePartItem(ForgePartShape.AXE_HEAD, p), new Item.Properties());
		STEEL_SHOVEL_HEAD = registerItem("steel_shovel_head", p -> new ForgePartItem(ForgePartShape.SHOVEL_HEAD, p), new Item.Properties());
		STEEL_HOE_HEAD = registerItem("steel_hoe_head", p -> new ForgePartItem(ForgePartShape.HOE_HEAD, p), new Item.Properties());
		STEEL_SWORD_BLADE = registerItem("steel_sword_blade", p -> new ForgePartItem(ForgePartShape.SWORD_BLADE, p), new Item.Properties());
		STEEL_SWORD_GUARD = registerItem("steel_sword_guard", p -> new ForgePartItem(ForgePartShape.SWORD_GUARD, p), new Item.Properties());
		STEEL_SPEAR_HEAD = registerItem("steel_spear_head", p -> new ForgePartItem(ForgePartShape.SPEAR_HEAD, p), new Item.Properties());
		STEEL_KNIFE_BLADE = registerItem("steel_knife_blade", p -> new ForgePartItem(ForgePartShape.KNIFE_BLADE, p), new Item.Properties());
		COPPER_HELM = registerItem("copper_helm", p -> new ForgePartItem(ForgePartShape.HELMET_PLATE, p), new Item.Properties());
		COPPER_CHEST_PLATING = registerItem("copper_chest_plating", p -> new ForgePartItem(ForgePartShape.CHESTPLATE_PLATE, p), new Item.Properties());
		COPPER_GREAVES = registerItem("copper_greaves", p -> new ForgePartItem(ForgePartShape.LEGGINGS_PLATE, p), new Item.Properties());
		COPPER_SABATONS = registerItem("copper_sabatons", p -> new ForgePartItem(ForgePartShape.BOOTS_PLATE, p), new Item.Properties());
		IRON_HELM = registerItem("iron_helm", p -> new ForgePartItem(ForgePartShape.HELMET_PLATE, p), new Item.Properties());
		IRON_CHEST_PLATING = registerItem("iron_chest_plating", p -> new ForgePartItem(ForgePartShape.CHESTPLATE_PLATE, p), new Item.Properties());
		IRON_GREAVES = registerItem("iron_greaves", p -> new ForgePartItem(ForgePartShape.LEGGINGS_PLATE, p), new Item.Properties());
		IRON_SABATONS = registerItem("iron_sabatons", p -> new ForgePartItem(ForgePartShape.BOOTS_PLATE, p), new Item.Properties());
		GOLDEN_HELM = registerItem("golden_helm", p -> new ForgePartItem(ForgePartShape.HELMET_PLATE, p), new Item.Properties());
		GOLDEN_CHEST_PLATING = registerItem("golden_chest_plating", p -> new ForgePartItem(ForgePartShape.CHESTPLATE_PLATE, p), new Item.Properties());
		GOLDEN_GREAVES = registerItem("golden_greaves", p -> new ForgePartItem(ForgePartShape.LEGGINGS_PLATE, p), new Item.Properties());
		GOLDEN_SABATONS = registerItem("golden_sabatons", p -> new ForgePartItem(ForgePartShape.BOOTS_PLATE, p), new Item.Properties());
		STEEL_HELM = registerItem("steel_helm", p -> new ForgePartItem(ForgePartShape.HELMET_PLATE, p), new Item.Properties());
		STEEL_CHEST_PLATING = registerItem("steel_chest_plating", p -> new ForgePartItem(ForgePartShape.CHESTPLATE_PLATE, p), new Item.Properties());
		STEEL_GREAVES = registerItem("steel_greaves", p -> new ForgePartItem(ForgePartShape.LEGGINGS_PLATE, p), new Item.Properties());
		STEEL_SABATONS = registerItem("steel_sabatons", p -> new ForgePartItem(ForgePartShape.BOOTS_PLATE, p), new Item.Properties());
		IRON_HAMMER_HEAD = registerItem("iron_hammer_head", p -> new ForgePartItem(ForgePartShape.HAMMER_HEAD, p), new Item.Properties());
		GOLDEN_HAMMER_HEAD = registerItem("golden_hammer_head", p -> new ForgePartItem(ForgePartShape.HAMMER_HEAD, p), new Item.Properties());
		NETHERITE_HAMMER_HEAD = registerItem("netherite_hammer_head", p -> new ForgePartItem(ForgePartShape.HAMMER_HEAD, p), new Item.Properties());
		IRON_DOLABRA_HEAD = registerItem("iron_dolabra_head", p -> new ForgePartItem(ForgePartShape.DOLABRA_HEAD, p), new Item.Properties());
		GOLDEN_DOLABRA_HEAD = registerItem("golden_dolabra_head", p -> new ForgePartItem(ForgePartShape.DOLABRA_HEAD, p), new Item.Properties());
		NETHERITE_DOLABRA_HEAD = registerItem("netherite_dolabra_head", p -> new ForgePartItem(ForgePartShape.DOLABRA_HEAD, p), new Item.Properties());
		STEEL_HAMMER_HEAD = registerItem("steel_hammer_head", p -> new ForgePartItem(ForgePartShape.HAMMER_HEAD, p), new Item.Properties());
		STEEL_DOLABRA_HEAD = registerItem("steel_dolabra_head", p -> new ForgePartItem(ForgePartShape.DOLABRA_HEAD, p), new Item.Properties());

		CRUDE_HOE = registerItem("crude_hoe", Item::new, new Item.Properties().hoe(CRUDE_MATERIAL, 0.0F, -3.0F).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE));

		LASHING_POTATO = registerItem("lashing_potato", LashingPotatoItem::new, new Item.Properties().durability(100));

		GRAPPLING_HOOK = registerItem("grappling_hook", GrapplingHookItem::new, new Item.Properties()
				.durability(64)
				.component(DataComponents.USE_EFFECTS, new UseEffects(true, true, 1.0F)));

		GLIDER = registerItem("glider", GliderItem::new, new Item.Properties()
				.stacksTo(1)
				.component(DataComponents.USE_EFFECTS, new UseEffects(true, true, 1.0F)));

		RED_SNARE_BALL = registerItem("red_snare_ball", SnareBallItem::new, new Item.Properties().stacksTo(16).dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE));
		ORANGE_SNARE_BALL = registerItem("orange_snare_ball", SnareBallItem::new, new Item.Properties().stacksTo(16).dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE));
		YELLOW_SNARE_BALL = registerItem("yellow_snare_ball", SnareBallItem::new, new Item.Properties().stacksTo(16).dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE));
		GREEN_SNARE_BALL = registerItem("green_snare_ball", SnareBallItem::new, new Item.Properties().stacksTo(16).dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE));
		BLUE_SNARE_BALL = registerItem("blue_snare_ball", SnareBallItem::new, new Item.Properties().stacksTo(16).dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE));
		INDIGO_SNARE_BALL = registerItem("indigo_snare_ball", SnareBallItem::new, new Item.Properties().stacksTo(16).dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE));
		VIOLET_SNARE_BALL = registerItem("violet_snare_ball", SnareBallItem::new, new Item.Properties().stacksTo(16).dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE));
		BuiltInRegistries.ITEM.addAlias(Reticula.id("snare_ball"), Reticula.id("red_snare_ball"));

		MUSIC_DISC_SUNDAY_CLOTHES = registerItem("music_disc_sunday_clothes", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(SUNDAY_CLOTHES_SONG));

		MUSIC_DISC_SET_THE_WORLD_ON_FIRE = registerItem("music_disc_set_the_world_on_fire", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(SET_THE_WORLD_ON_FIRE_SONG));

		MUSIC_DISC_MEET_AGAIN = registerItem("music_disc_meet_again", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(MEET_AGAIN_SONG));

		MUSIC_DISC_TIME_GO_FISHING = registerItem("music_disc_time_go_fishing", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(TIME_GO_FISHING_SONG));

		MUSIC_DISC_NO_TIME_FOR_CAUTION = registerItem("music_disc_no_time_for_caution", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(NO_TIME_FOR_CAUTION_SONG));

		MUSIC_DISC_LIBETS_DELAY = registerItem("music_disc_libets_delay", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(LIBETS_DELAY_SONG));

		MUSIC_DISC_AT_DOOMS_GATE = registerItem("music_disc_at_dooms_gate", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(AT_DOOMS_GATE_SONG));

		MUSIC_DISC_COMPLEX = registerItem("music_disc_complex", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(COMPLEX_SONG));

		MUSIC_DISC_LAVENDER_TOWN = registerItem("music_disc_lavender_town", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(LAVENDER_TOWN_SONG));

		MUSIC_DISC_BURNING_MEMORY = registerItem("music_disc_burning_memory", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(BURNING_MEMORY_SONG));

		MUSIC_DISC_LOBOTOMY = registerItem("music_disc_lobotomy", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(LOBOTOMY_SONG));

		MUSIC_DISC_HALO = registerItem("music_disc_halo", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(HALO_SONG));

		IRON_HAMMER = registerItem("iron_hammer", HammerItem::new, new ReticulaItemProperties().hammer(ToolMaterial.IRON, 1.0F, -2.8F));
		GOLDEN_HAMMER = registerItem("golden_hammer", HammerItem::new, new ReticulaItemProperties().hammer(ToolMaterial.GOLD, 1.0F, -2.8F));
		DIAMOND_HAMMER = registerItem("diamond_hammer", HammerItem::new, new ReticulaItemProperties().hammer(ToolMaterial.DIAMOND, 1.0F, -2.8F));
		NETHERITE_HAMMER = registerItem("netherite_hammer", HammerItem::new,
				new ReticulaItemProperties().hammer(ToolMaterial.NETHERITE, 1.0F, -2.8F).fireResistant());

		IRON_DOLABRA = registerItem("iron_dolabra", DolabraItem::new, new ReticulaItemProperties().dolabra(ToolMaterial.IRON, 3.0F, -3.0F));
		GOLDEN_DOLABRA = registerItem("golden_dolabra", DolabraItem::new, new ReticulaItemProperties().dolabra(ToolMaterial.GOLD, 3.0F, -3.0F));
		DIAMOND_DOLABRA = registerItem("diamond_dolabra", DolabraItem::new, new ReticulaItemProperties().dolabra(ToolMaterial.DIAMOND, 3.0F, -3.0F));
		NETHERITE_DOLABRA = registerItem("netherite_dolabra", DolabraItem::new,
				new ReticulaItemProperties().dolabra(ToolMaterial.NETHERITE, 3.0F, -3.0F).fireResistant());

		IRON_HALBERD = registerItem("iron_halberd", HalberdItem::new, new ReticulaItemProperties().halberd(ToolMaterial.IRON, 4.5F, -3.1F));
		GOLDEN_HALBERD = registerItem("golden_halberd", HalberdItem::new, new ReticulaItemProperties().halberd(ToolMaterial.GOLD, 4.5F, -3.0F));
		DIAMOND_HALBERD = registerItem("diamond_halberd", HalberdItem::new, new ReticulaItemProperties().halberd(ToolMaterial.DIAMOND, 4.5F, -3.0F));
		NETHERITE_HALBERD = registerItem("netherite_halberd", HalberdItem::new,
				new ReticulaItemProperties().halberd(ToolMaterial.NETHERITE, 4.5F, -3.0F).fireResistant());

		STEEL_INGOT = registerItem("steel_ingot", Item::new, new Item.Properties());
		STEEL_BLOCK = registerBlockItem("steel_block", ReticulaBlocks.STEEL_BLOCK);
		RAW_TIN = registerItem("raw_tin", Item::new, new Item.Properties());
		RAW_ZINC = registerItem("raw_zinc", Item::new, new Item.Properties());
		RAW_NICKEL = registerItem("raw_nickel", Item::new, new Item.Properties());
		TIN_INGOT = registerItem("tin_ingot", Item::new, new Item.Properties());
		ZINC_INGOT = registerItem("zinc_ingot", Item::new, new Item.Properties());
		NICKEL_INGOT = registerItem("nickel_ingot", Item::new, new Item.Properties());
		BRONZE_INGOT = registerItem("bronze_ingot", Item::new, new Item.Properties());
		BRASS_INGOT = registerItem("brass_ingot", Item::new, new Item.Properties());
		CUPRONICKEL_INGOT = registerItem("cupronickel_ingot", Item::new, new Item.Properties());
		TIN_ORE = registerBlockItem("tin_ore", ReticulaBlocks.TIN_ORE);
		DEEPSLATE_TIN_ORE = registerBlockItem("deepslate_tin_ore", ReticulaBlocks.DEEPSLATE_TIN_ORE);
		ZINC_ORE = registerBlockItem("zinc_ore", ReticulaBlocks.ZINC_ORE);
		DEEPSLATE_ZINC_ORE = registerBlockItem("deepslate_zinc_ore", ReticulaBlocks.DEEPSLATE_ZINC_ORE);
		NICKEL_ORE = registerBlockItem("nickel_ore", ReticulaBlocks.NICKEL_ORE);
		DEEPSLATE_NICKEL_ORE = registerBlockItem("deepslate_nickel_ore", ReticulaBlocks.DEEPSLATE_NICKEL_ORE);
		TIN_BLOCK = registerBlockItem("tin_block", ReticulaBlocks.TIN_BLOCK);
		ZINC_BLOCK = registerBlockItem("zinc_block", ReticulaBlocks.ZINC_BLOCK);
		NICKEL_BLOCK = registerBlockItem("nickel_block", ReticulaBlocks.NICKEL_BLOCK);
		CUPRONICKEL_BLOCK = registerBlockItem("cupronickel_block", ReticulaBlocks.CUPRONICKEL_BLOCK);
		BRONZE_BLOCK = registerBlockItem("bronze_block", ReticulaBlocks.BRONZE_BLOCK);
		BRASS_BLOCK = registerBlockItem("brass_block", ReticulaBlocks.BRASS_BLOCK);
		BRASS_LANTERN = registerBlockItem("brass_lantern", ReticulaBlocks.BRASS_LANTERN);
		CUT_BRASS = registerBlockItem("cut_brass", ReticulaBlocks.CUT_BRASS);
		CUT_BRASS_STAIRS = registerBlockItem("cut_brass_stairs", ReticulaBlocks.CUT_BRASS_STAIRS);
		CUT_BRASS_SLAB = registerBlockItem("cut_brass_slab", ReticulaBlocks.CUT_BRASS_SLAB);
		CUT_BRASS_VERTICAL_SLAB = registerBlockItem("cut_brass_vertical_slab", ReticulaBlocks.CUT_BRASS_VERTICAL_SLAB);
		MOLTEN_TIN_BUCKET = registerItem("molten_tin_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_TIN, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_ZINC_BUCKET = registerItem("molten_zinc_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_ZINC, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_NICKEL_BUCKET = registerItem("molten_nickel_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_NICKEL, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_BRONZE_BUCKET = registerItem("molten_bronze_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_BRONZE, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_BRASS_BUCKET = registerItem("molten_brass_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_BRASS, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_CUPRONICKEL_BUCKET = registerItem("molten_cupronickel_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_CUPRONICKEL, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		BATTERY = registerPartItem("battery", ReticulaBlocks.BATTERY);
		POWER_CABLE = registerPartItem("power_cable", ReticulaBlocks.POWER_CABLE);
		HEAVY_CABLE = registerPartItem("heavy_cable", ReticulaBlocks.HEAVY_CABLE);
		BREAKER = registerPartItem("breaker", ReticulaBlocks.BREAKER);
		POWER_SWITCH = registerPartItem("power_switch", ReticulaBlocks.POWER_SWITCH);
		METER = registerPartItem("meter", ReticulaBlocks.METER);
		SHAFT = registerPartItem("shaft", ReticulaBlocks.SHAFT);
		SMALL_GEAR = registerPartItem("small_gear", ReticulaBlocks.SMALL_GEAR);
		LARGE_GEAR = registerPartItem("large_gear", ReticulaBlocks.LARGE_GEAR);
		GEARBOX = registerPartItem("gearbox", ReticulaBlocks.GEARBOX);
		CLUTCH = registerPartItem("clutch", ReticulaBlocks.CLUTCH);
		FLYWHEEL = registerPartItem("flywheel", ReticulaBlocks.FLYWHEEL);
		HAND_CRANK = registerPartItem("hand_crank", ReticulaBlocks.HAND_CRANK);
		WATER_WHEEL = registerPartItem("water_wheel", ReticulaBlocks.WATER_WHEEL);
		WINDMILL = registerPartItem("windmill", ReticulaBlocks.WINDMILL);
		SAIL = registerPartItem("sail", ReticulaBlocks.SAIL);
		DYNAMO = registerPartItem("dynamo", ReticulaBlocks.DYNAMO);
		MOTOR = registerPartItem("motor", ReticulaBlocks.MOTOR);
		PIPE = registerPartItem("pipe", ReticulaBlocks.PIPE);
		VALVE = registerPartItem("valve", ReticulaBlocks.VALVE);
		PUMP = registerPartItem("pump", ReticulaBlocks.PUMP);
		EXTRACTOR = registerPartItem("extractor", ReticulaBlocks.EXTRACTOR);
		SPLITTER = registerPartItem("splitter", ReticulaBlocks.SPLITTER);
		CRUSHER = registerPartItem("crusher", ReticulaBlocks.CRUSHER);
		WASHER = registerPartItem("washer", ReticulaBlocks.WASHER);
		PRESS = registerPartItem("press", ReticulaBlocks.PRESS);
		LATHE = registerPartItem("lathe", ReticulaBlocks.LATHE);
		WIRE_MILL = registerPartItem("wire_mill", ReticulaBlocks.WIRE_MILL);
		WINDER = registerPartItem("winder", ReticulaBlocks.WINDER);
		ASSEMBLER = registerPartItem("assembler", ReticulaBlocks.ASSEMBLER);
		STEEL_ELECTRIC_BLAST_FURNACE = registerPartItem("steel_electric_blast_furnace", ReticulaBlocks.STEEL_ELECTRIC_BLAST_FURNACE);
		STEEL_FURNACE_CASING = registerPartItem("steel_furnace_casing", ReticulaBlocks.STEEL_FURNACE_CASING);
		STEEL_INPUT_HATCH = registerPartItem("steel_input_hatch", ReticulaBlocks.STEEL_INPUT_HATCH);
		STEEL_OUTPUT_HATCH = registerPartItem("steel_output_hatch", ReticulaBlocks.STEEL_OUTPUT_HATCH);
		STEEL_ENERGY_HATCH = registerPartItem("steel_energy_hatch", ReticulaBlocks.STEEL_ENERGY_HATCH);
		CUPRONICKEL_HEATING_COIL = registerPartItem("cupronickel_heating_coil", ReticulaBlocks.CUPRONICKEL_HEATING_COIL);
		STEEL_CASING = registerPartItem("steel_casing", ReticulaBlocks.STEEL_CASING);
		RIBBED_CASING = registerPartItem("ribbed_casing", ReticulaBlocks.RIBBED_CASING);
		LID_CASING = registerPartItem("lid_casing", ReticulaBlocks.LID_CASING);
		BuiltInRegistries.ITEM.addAlias(Reticula.id("fire_bricks"), Reticula.id("fireclay_bricks"));
		MACHINE_CONTROLS = registerPartItem("machine_controls", ReticulaBlocks.MACHINE_CONTROLS);
		ITEM_HATCH = registerPartItem("item_hatch", ReticulaBlocks.ITEM_HATCH);
		PIPE_HATCH = registerPartItem("pipe_hatch", ReticulaBlocks.PIPE_HATCH);
		POWER_HATCH = registerPartItem("power_hatch", ReticulaBlocks.POWER_HATCH);
		SHAFT_BEARING = registerPartItem("shaft_bearing", ReticulaBlocks.SHAFT_BEARING);
		GUIDE_RAIL = registerPartItem("guide_rail", ReticulaBlocks.GUIDE_RAIL);
		HAMMER_WEIGHT = registerPartItem("hammer_weight", ReticulaBlocks.HAMMER_WEIGHT);
		HAMMER_ANVIL = registerPartItem("hammer_anvil", ReticulaBlocks.HAMMER_ANVIL);
		WINDING_DRUM = registerPartItem("winding_drum", ReticulaBlocks.WINDING_DRUM);
		WIRE_SPOOL = registerPartItem("wire_spool", ReticulaBlocks.WIRE_SPOOL);
		WIRE_FEEDER = registerPartItem("wire_feeder", ReticulaBlocks.WIRE_FEEDER);
		FURNACE_TAP = registerPartItem("furnace_tap", ReticulaBlocks.FURNACE_TAP);
		FURNACE_DOOR = registerPartItem("furnace_door", ReticulaBlocks.FURNACE_DOOR);
		SCRAP_HATCH = registerPartItem("scrap_hatch", ReticulaBlocks.SCRAP_HATCH);
		ROD_PORT = registerPartItem("rod_port", ReticulaBlocks.ROD_PORT);
		GRAPHITE_ROD = registerPartItem("graphite_rod", ReticulaBlocks.GRAPHITE_ROD);
		ROD_CLAMP = registerPartItem("rod_clamp", ReticulaBlocks.ROD_CLAMP);
		COPPER_BAR = registerPartItem("copper_bar", ReticulaBlocks.COPPER_BAR);
		COPPER_POWER_ARMOR = registerItem("copper_power_armor", p -> new PartItem(ReticulaBlocks.COPPER_POWER_ARMOR, p),
				PowerArmor.itemProperties(new Item.Properties().useBlockDescriptionPrefix(), PowerSuit.COPPER));
		BELT = registerItem("belt", p -> new BeltItem(ReticulaBlocks.BELT, p), new Item.Properties().useBlockDescriptionPrefix());
		CRUSHED_IRON = registerItem("crushed_iron", Item::new, new Item.Properties());
		CRUSHED_COPPER = registerItem("crushed_copper", Item::new, new Item.Properties());
		CRUSHED_GOLD = registerItem("crushed_gold", Item::new, new Item.Properties());
		CRUSHED_TIN = registerItem("crushed_tin", Item::new, new Item.Properties());
		CRUSHED_ZINC = registerItem("crushed_zinc", Item::new, new Item.Properties());
		CRUSHED_NICKEL = registerItem("crushed_nickel", Item::new, new Item.Properties());
		CLEAN_IRON = registerItem("clean_iron", Item::new, new Item.Properties());
		CLEAN_COPPER = registerItem("clean_copper", Item::new, new Item.Properties());
		CLEAN_GOLD = registerItem("clean_gold", Item::new, new Item.Properties());
		CLEAN_TIN = registerItem("clean_tin", Item::new, new Item.Properties());
		CLEAN_ZINC = registerItem("clean_zinc", Item::new, new Item.Properties());
		CLEAN_NICKEL = registerItem("clean_nickel", Item::new, new Item.Properties());
		STEEL_FRAME = registerItem("steel_frame", Item::new, new Item.Properties());
		BRONZE_GEAR = registerItem("bronze_gear", Item::new, new Item.Properties());
		STEEL_FRAME_IRON_MOLD = registerItem("steel_frame_iron_mold", Item::new, new Item.Properties());
		GEAR_IRON_MOLD = registerItem("gear_iron_mold", Item::new, new Item.Properties());
		IRON_ROD = registerItem("iron_rod", Item::new, new Item.Properties());
		STEEL_ROD = registerItem("steel_rod", Item::new, new Item.Properties());
		SCREW = registerItem("screw", Item::new, new Item.Properties());
		STEEL_NUGGET = registerItem("steel_nugget", Item::new, new Item.Properties());
		IRON_PLATE = registerItem("iron_plate", Item::new, new Item.Properties());
		COPPER_PLATE = registerItem("copper_plate", Item::new, new Item.Properties());
		STEEL_PLATE = registerItem("steel_plate", Item::new, new Item.Properties());
		FINE_COPPER_WIRE = registerItem("fine_copper_wire", Item::new, new Item.Properties());
		COPPER_COIL = registerItem("copper_coil", Item::new, new Item.Properties());
		MAGNET = registerItem("magnet", Item::new, new Item.Properties());
		SILICON = registerItem("silicon", Item::new, new Item.Properties());
		GLASS_TUBE = registerItem("glass_tube", Item::new, new Item.Properties());
		TUBE_CIRCUIT = registerItem("tube_circuit", Item::new, new Item.Properties());
		REINFORCED_GLASS = registerBlockItem("reinforced_glass", ReticulaBlocks.REINFORCED_GLASS);
		STEEL_SWORD = registerItem("steel_sword", Item::new, new Item.Properties().sword(ForgeMaterial.STEEL.toolMaterial(), 3.0F, -2.4F));
		STEEL_SHOVEL = registerItem("steel_shovel", Item::new, new Item.Properties().shovel(ForgeMaterial.STEEL.toolMaterial(), 1.5F, -3.0F));
		STEEL_PICKAXE = registerItem("steel_pickaxe", Item::new, new Item.Properties().pickaxe(ForgeMaterial.STEEL.toolMaterial(), 1.0F, -2.8F));
		STEEL_AXE = registerItem("steel_axe", Item::new, new Item.Properties().axe(ForgeMaterial.STEEL.toolMaterial(), 5.5F, -3.05F));
		STEEL_HOE = registerItem("steel_hoe", Item::new, new Item.Properties().hoe(ForgeMaterial.STEEL.toolMaterial(), -2.5F, -0.5F));
		STEEL_SPEAR = registerItem("steel_spear", Item::new,
				new Item.Properties().spear(ForgeMaterial.STEEL.toolMaterial(), 1.0F, 1.01F, 0.55F, 2.75F, 10.5F, 6.6F, 5.1F, 10.6F, 4.6F));
		STEEL_HAMMER = registerItem("steel_hammer", HammerItem::new, new ReticulaItemProperties().hammer(ForgeMaterial.STEEL.toolMaterial(), 1.0F, -2.8F));
		STEEL_DOLABRA = registerItem("steel_dolabra", DolabraItem::new, new ReticulaItemProperties().dolabra(ForgeMaterial.STEEL.toolMaterial(), 3.0F, -3.0F));
		COPPER_KNIFE = registerItem("copper_knife", Item::new, new Item.Properties().sword(ToolMaterial.COPPER, 1.5F, -2.0F));
		IRON_KNIFE = registerItem("iron_knife", Item::new, new Item.Properties().sword(ToolMaterial.IRON, 1.5F, -2.0F));
		STEEL_KNIFE = registerItem("steel_knife", Item::new, new Item.Properties().sword(ForgeMaterial.STEEL.toolMaterial(), 1.5F, -2.0F));
		GOLDEN_KNIFE = registerItem("golden_knife", Item::new, new Item.Properties().sword(ToolMaterial.GOLD, 1.5F, -2.0F));
		DIAMOND_KNIFE = registerItem("diamond_knife", Item::new, new Item.Properties().sword(ToolMaterial.DIAMOND, 1.5F, -2.0F));
		NETHERITE_KNIFE = registerItem("netherite_knife", Item::new, new Item.Properties().sword(ToolMaterial.NETHERITE, 1.5F, -2.0F).fireResistant());
		CLOTH = registerItem("cloth", Item::new, new Item.Properties());
		CLOTH_HELMET = registerItem("cloth_helmet", Item::new, new Item.Properties().humanoidArmor(ReticulaArmorMaterials.CLOTH, ArmorType.HELMET));
		CLOTH_CHESTPLATE = registerItem("cloth_chestplate", Item::new, new Item.Properties().humanoidArmor(ReticulaArmorMaterials.CLOTH, ArmorType.CHESTPLATE));
		CLOTH_LEGGINGS = registerItem("cloth_leggings", Item::new, new Item.Properties().humanoidArmor(ReticulaArmorMaterials.CLOTH, ArmorType.LEGGINGS));
		CLOTH_BOOTS = registerItem("cloth_boots", Item::new, new Item.Properties().humanoidArmor(ReticulaArmorMaterials.CLOTH, ArmorType.BOOTS));
		HORNED_LEATHER_HELMET = registerItem("horned_leather_helmet", Item::new, new Item.Properties().humanoidArmor(ArmorMaterials.LEATHER, ArmorType.HELMET));
		HORNED_CHAINMAIL_HELMET = registerItem("horned_chainmail_helmet", Item::new, new Item.Properties().humanoidArmor(ArmorMaterials.CHAINMAIL, ArmorType.HELMET).rarity(Rarity.UNCOMMON));
		HORNED_COPPER_HELMET = registerItem("horned_copper_helmet", Item::new, new Item.Properties().humanoidArmor(ArmorMaterials.COPPER, ArmorType.HELMET));
		HORNED_IRON_HELMET = registerItem("horned_iron_helmet", Item::new, new Item.Properties().humanoidArmor(ArmorMaterials.IRON, ArmorType.HELMET));
		HORNED_STEEL_HELMET = registerItem("horned_steel_helmet", Item::new, new Item.Properties().humanoidArmor(ReticulaArmorMaterials.STEEL, ArmorType.HELMET));
		HORNED_GOLDEN_HELMET = registerItem("horned_golden_helmet", Item::new, new Item.Properties().humanoidArmor(ArmorMaterials.GOLD, ArmorType.HELMET));
		HORNED_DIAMOND_HELMET = registerItem("horned_diamond_helmet", Item::new, new Item.Properties().humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.HELMET));
		HORNED_NETHERITE_HELMET = registerItem("horned_netherite_helmet", Item::new, new Item.Properties().humanoidArmor(ArmorMaterials.NETHERITE, ArmorType.HELMET).fireResistant());
		HORNED_TURTLE_HELMET = registerItem("horned_turtle_helmet", Item::new, new Item.Properties().humanoidArmor(ArmorMaterials.TURTLE_SCUTE, ArmorType.HELMET));
		DANDELION_CROWN = registerItem("dandelion_crown", p -> new FlowerCrownItem(Blocks.DANDELION, p), new ReticulaItemProperties().flowerCrown());
		BUTTERCUP_CROWN = registerItem("buttercup_crown", p -> new FlowerCrownItem(ReticulaBlocks.BUTTERCUP, p), new ReticulaItemProperties().flowerCrown());
		POPPY_CROWN = registerItem("poppy_crown", p -> new FlowerCrownItem(Blocks.POPPY, p), new ReticulaItemProperties().flowerCrown());
		BLUE_ORCHID_CROWN = registerItem("blue_orchid_crown", p -> new FlowerCrownItem(Blocks.BLUE_ORCHID, p), new ReticulaItemProperties().flowerCrown());
		ALLIUM_CROWN = registerItem("allium_crown", p -> new FlowerCrownItem(Blocks.ALLIUM, p), new ReticulaItemProperties().flowerCrown());
		AZURE_BLUET_CROWN = registerItem("azure_bluet_crown", p -> new FlowerCrownItem(Blocks.AZURE_BLUET, p), new ReticulaItemProperties().flowerCrown());
		RED_TULIP_CROWN = registerItem("red_tulip_crown", p -> new FlowerCrownItem(Blocks.RED_TULIP, p), new ReticulaItemProperties().flowerCrown());
		ORANGE_TULIP_CROWN = registerItem("orange_tulip_crown", p -> new FlowerCrownItem(Blocks.ORANGE_TULIP, p), new ReticulaItemProperties().flowerCrown());
		WHITE_TULIP_CROWN = registerItem("white_tulip_crown", p -> new FlowerCrownItem(Blocks.WHITE_TULIP, p), new ReticulaItemProperties().flowerCrown());
		PINK_TULIP_CROWN = registerItem("pink_tulip_crown", p -> new FlowerCrownItem(Blocks.PINK_TULIP, p), new ReticulaItemProperties().flowerCrown());
		OXEYE_DAISY_CROWN = registerItem("oxeye_daisy_crown", p -> new FlowerCrownItem(Blocks.OXEYE_DAISY, p), new ReticulaItemProperties().flowerCrown());
		PINK_DAISY_CROWN = registerItem("pink_daisy_crown", p -> new FlowerCrownItem(ReticulaBlocks.PINK_DAISY, p), new ReticulaItemProperties().flowerCrown());
		CORNFLOWER_CROWN = registerItem("cornflower_crown", p -> new FlowerCrownItem(Blocks.CORNFLOWER, p), new ReticulaItemProperties().flowerCrown());
		LILY_OF_THE_VALLEY_CROWN = registerItem("lily_of_the_valley_crown", p -> new FlowerCrownItem(Blocks.LILY_OF_THE_VALLEY, p), new ReticulaItemProperties().flowerCrown());
		WITHER_ROSE_CROWN = registerItem("wither_rose_crown", p -> new FlowerCrownItem(Blocks.WITHER_ROSE, p), new ReticulaItemProperties().flowerCrown());
		TORCHFLOWER_CROWN = registerItem("torchflower_crown", p -> new FlowerCrownItem(Blocks.TORCHFLOWER, p), new ReticulaItemProperties().flowerCrown());
		CLOSED_EYEBLOSSOM_CROWN = registerItem("closed_eyeblossom_crown", p -> new FlowerCrownItem(Blocks.CLOSED_EYEBLOSSOM, p), new ReticulaItemProperties().flowerCrown());
		OPEN_EYEBLOSSOM_CROWN = registerItem("open_eyeblossom_crown", p -> new FlowerCrownItem(Blocks.OPEN_EYEBLOSSOM, p), new ReticulaItemProperties().flowerCrown());
		STEEL_HELMET = registerItem("steel_helmet", Item::new, new Item.Properties().humanoidArmor(ReticulaArmorMaterials.STEEL, ArmorType.HELMET));
		STEEL_CHESTPLATE = registerItem("steel_chestplate", Item::new, new Item.Properties().humanoidArmor(ReticulaArmorMaterials.STEEL, ArmorType.CHESTPLATE));
		STEEL_LEGGINGS = registerItem("steel_leggings", Item::new, new Item.Properties().humanoidArmor(ReticulaArmorMaterials.STEEL, ArmorType.LEGGINGS));
		STEEL_BOOTS = registerItem("steel_boots", Item::new, new Item.Properties().humanoidArmor(ReticulaArmorMaterials.STEEL, ArmorType.BOOTS));

		PLAYER_MASK = registerItem("player_mask", p -> new PlayerMaskItem(Blocks.PLAYER_HEAD, Waypoint.addHideAttribute(p)),
				new Item.Properties().rarity(Rarity.UNCOMMON).equippable(EquipmentSlot.HEAD));
		SKIN_TALISMAN = registerItem("skin_talisman", SkinTalismanItem::new,
				new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1));
		HAPPY_GHAST_BALLOON = registerItem("happy_ghast_balloon", Item::new,
				new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1));

		WOODEN_TANKARD = registerItem("wooden_tankard", Item::new, new Item.Properties());

		BACKPACK = registerItem("backpack", p -> new BackpackItem(ReticulaBlocks.BACKPACK, p), new Item.Properties()
				.stacksTo(1)
				.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));

		TOOL_BELT = registerItem("tool_belt", ToolBeltItem::new, new Item.Properties()
				.stacksTo(1)
				.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
				.component(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.CONTAINER, true)));

		TROPICAL_SLIME_SPAWN_EGG = registerItem("tropical_slime_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.TROPICAL_SLIME).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		MOOBLOOM_SPAWN_EGG = registerItem("moobloom_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.MOOBLOOM).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		MOOLIP_SPAWN_EGG = registerItem("moolip_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.MOOLIP).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		BUTTERFLY_SPAWN_EGG = registerItem("butterfly_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.BUTTERFLY).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		CRAB_SPAWN_EGG = registerItem("crab_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.CRAB).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		BROWN_BEAR_SPAWN_EGG = registerItem("brown_bear_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.BROWN_BEAR).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		LARGEMOUTH_BASS_SPAWN_EGG = registerItem("largemouth_bass_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.LARGEMOUTH_BASS).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		BLUEGILL_SPAWN_EGG = registerItem("bluegill_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.BLUEGILL).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		RAINBOW_TROUT_SPAWN_EGG = registerItem("rainbow_trout_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.RAINBOW_TROUT).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		YELLOW_PERCH_SPAWN_EGG = registerItem("yellow_perch_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.YELLOW_PERCH).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		NORTHERN_PIKE_SPAWN_EGG = registerItem("northern_pike_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.NORTHERN_PIKE).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		CATFISH_SPAWN_EGG = registerItem("catfish_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.CATFISH).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		CARP_SPAWN_EGG = registerItem("carp_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.CARP).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		STURGEON_SPAWN_EGG = registerItem("sturgeon_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.STURGEON).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		MACKEREL_SPAWN_EGG = registerItem("mackerel_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.MACKEREL).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		TUNA_SPAWN_EGG = registerItem("tuna_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.TUNA).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		HERRING_SPAWN_EGG = registerItem("herring_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.HERRING).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		RED_SNAPPER_SPAWN_EGG = registerItem("red_snapper_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.RED_SNAPPER).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		FLOUNDER_SPAWN_EGG = registerItem("flounder_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.FLOUNDER).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		SWORDFISH_SPAWN_EGG = registerItem("swordfish_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.SWORDFISH).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		PIRANHA_SPAWN_EGG = registerItem("piranha_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.PIRANHA).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		ALLIGATOR_GAR_SPAWN_EGG = registerItem("alligator_gar_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.ALLIGATOR_GAR).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		KOI_SPAWN_EGG = registerItem("koi_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.KOI).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		LIONFISH_SPAWN_EGG = registerItem("lionfish_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.LIONFISH).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		ANGLERFISH_SPAWN_EGG = registerItem("anglerfish_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.ANGLERFISH).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		ARCTIC_CHAR_SPAWN_EGG = registerItem("arctic_char_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.ARCTIC_CHAR).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		EEL_SPAWN_EGG = registerItem("eel_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.EEL).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		CAVEFISH_SPAWN_EGG = registerItem("cavefish_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.CAVEFISH).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		ICEOLOGER_SPAWN_EGG = registerItem("iceologer_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.ICEOLOGER).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		SNOWMAN_SPAWN_EGG = registerItem("snowman_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.SNOWMAN).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		FROZEN_SNOWMAN_SPAWN_EGG = registerItem("frozen_snowman_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.FROZEN_SNOWMAN).dispensed(DispenseBehaviorIds.SPAWN_EGG));
		BLUE_ICE_SNOWMAN_SPAWN_EGG = registerItem("blue_ice_snowman_spawn_egg", SpawnEggItem::new,
				new Item.Properties().spawns(ReticulaEntities.BLUE_ICE_SNOWMAN).dispensed(DispenseBehaviorIds.SPAWN_EGG));

		SPRUCE_CRAFTING_TABLE = registerItem("spruce_crafting_table", p -> new BlockItem(ReticulaBlocks.SPRUCE_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_CRAFTING_TABLE = registerItem("birch_crafting_table", p -> new BlockItem(ReticulaBlocks.BIRCH_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_CRAFTING_TABLE = registerItem("jungle_crafting_table", p -> new BlockItem(ReticulaBlocks.JUNGLE_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_CRAFTING_TABLE = registerItem("acacia_crafting_table", p -> new BlockItem(ReticulaBlocks.ACACIA_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		DARK_OAK_CRAFTING_TABLE = registerItem("dark_oak_crafting_table", p -> new BlockItem(ReticulaBlocks.DARK_OAK_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_CRAFTING_TABLE = registerItem("pale_oak_crafting_table", p -> new BlockItem(ReticulaBlocks.PALE_OAK_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_CRAFTING_TABLE = registerItem("mangrove_crafting_table", p -> new BlockItem(ReticulaBlocks.MANGROVE_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_CRAFTING_TABLE = registerItem("bamboo_crafting_table", p -> new BlockItem(ReticulaBlocks.BAMBOO_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_CRAFTING_TABLE = registerItem("cherry_crafting_table", p -> new BlockItem(ReticulaBlocks.CHERRY_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_CRAFTING_TABLE = registerItem("poplar_crafting_table", p -> new BlockItem(ReticulaBlocks.POPLAR_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CRIMSON_CRAFTING_TABLE = registerBlockItem("crimson_crafting_table", ReticulaBlocks.CRIMSON_CRAFTING_TABLE);
		WARPED_CRAFTING_TABLE = registerBlockItem("warped_crafting_table", ReticulaBlocks.WARPED_CRAFTING_TABLE);
		HARDWOOD_CRAFTING_TABLE = registerItem("hardwood_crafting_table", p -> new BlockItem(ReticulaBlocks.HARDWOOD_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_CRAFTING_TABLE = registerItem("softwood_crafting_table", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_CRAFTING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		OAK_CHEST = registerItem("oak_chest", p -> new BlockItem(ReticulaBlocks.OAK_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SPRUCE_CHEST = registerItem("spruce_chest", p -> new BlockItem(ReticulaBlocks.SPRUCE_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_CHEST = registerItem("birch_chest", p -> new BlockItem(ReticulaBlocks.BIRCH_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_CHEST = registerItem("jungle_chest", p -> new BlockItem(ReticulaBlocks.JUNGLE_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_CHEST = registerItem("acacia_chest", p -> new BlockItem(ReticulaBlocks.ACACIA_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		DARK_OAK_CHEST = registerItem("dark_oak_chest", p -> new BlockItem(ReticulaBlocks.DARK_OAK_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_CHEST = registerItem("pale_oak_chest", p -> new BlockItem(ReticulaBlocks.PALE_OAK_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_CHEST = registerItem("mangrove_chest", p -> new BlockItem(ReticulaBlocks.MANGROVE_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_CHEST = registerItem("bamboo_chest", p -> new BlockItem(ReticulaBlocks.BAMBOO_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_CHEST = registerItem("cherry_chest", p -> new BlockItem(ReticulaBlocks.CHERRY_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CRIMSON_CHEST = registerBlockItem("crimson_chest", ReticulaBlocks.CRIMSON_CHEST);
		WARPED_CHEST = registerBlockItem("warped_chest", ReticulaBlocks.WARPED_CHEST);
		HARDWOOD_CHEST = registerItem("hardwood_chest", p -> new BlockItem(ReticulaBlocks.HARDWOOD_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_CHEST = registerItem("softwood_chest", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_CHEST, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		OAK_CARTOGRAPHY_TABLE = registerItem("oak_cartography_table", p -> new BlockItem(ReticulaBlocks.OAK_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SPRUCE_CARTOGRAPHY_TABLE = registerItem("spruce_cartography_table", p -> new BlockItem(ReticulaBlocks.SPRUCE_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_CARTOGRAPHY_TABLE = registerItem("birch_cartography_table", p -> new BlockItem(ReticulaBlocks.BIRCH_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_CARTOGRAPHY_TABLE = registerItem("jungle_cartography_table", p -> new BlockItem(ReticulaBlocks.JUNGLE_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_CARTOGRAPHY_TABLE = registerItem("acacia_cartography_table", p -> new BlockItem(ReticulaBlocks.ACACIA_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_CARTOGRAPHY_TABLE = registerItem("pale_oak_cartography_table", p -> new BlockItem(ReticulaBlocks.PALE_OAK_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_CARTOGRAPHY_TABLE = registerItem("mangrove_cartography_table", p -> new BlockItem(ReticulaBlocks.MANGROVE_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_CARTOGRAPHY_TABLE = registerItem("bamboo_cartography_table", p -> new BlockItem(ReticulaBlocks.BAMBOO_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_CARTOGRAPHY_TABLE = registerItem("cherry_cartography_table", p -> new BlockItem(ReticulaBlocks.CHERRY_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_CARTOGRAPHY_TABLE = registerItem("poplar_cartography_table", p -> new BlockItem(ReticulaBlocks.POPLAR_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_CARTOGRAPHY_TABLE = registerItem("hardwood_cartography_table", p -> new BlockItem(ReticulaBlocks.HARDWOOD_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_CARTOGRAPHY_TABLE = registerItem("softwood_cartography_table", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_CARTOGRAPHY_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CRIMSON_CARTOGRAPHY_TABLE = registerBlockItem("crimson_cartography_table", ReticulaBlocks.CRIMSON_CARTOGRAPHY_TABLE);
		WARPED_CARTOGRAPHY_TABLE = registerBlockItem("warped_cartography_table", ReticulaBlocks.WARPED_CARTOGRAPHY_TABLE);
		OAK_FLETCHING_TABLE = registerItem("oak_fletching_table", p -> new BlockItem(ReticulaBlocks.OAK_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SPRUCE_FLETCHING_TABLE = registerItem("spruce_fletching_table", p -> new BlockItem(ReticulaBlocks.SPRUCE_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_FLETCHING_TABLE = registerItem("jungle_fletching_table", p -> new BlockItem(ReticulaBlocks.JUNGLE_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_FLETCHING_TABLE = registerItem("acacia_fletching_table", p -> new BlockItem(ReticulaBlocks.ACACIA_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		DARK_OAK_FLETCHING_TABLE = registerItem("dark_oak_fletching_table", p -> new BlockItem(ReticulaBlocks.DARK_OAK_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_FLETCHING_TABLE = registerItem("pale_oak_fletching_table", p -> new BlockItem(ReticulaBlocks.PALE_OAK_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_FLETCHING_TABLE = registerItem("mangrove_fletching_table", p -> new BlockItem(ReticulaBlocks.MANGROVE_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_FLETCHING_TABLE = registerItem("bamboo_fletching_table", p -> new BlockItem(ReticulaBlocks.BAMBOO_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_FLETCHING_TABLE = registerItem("cherry_fletching_table", p -> new BlockItem(ReticulaBlocks.CHERRY_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_FLETCHING_TABLE = registerItem("poplar_fletching_table", p -> new BlockItem(ReticulaBlocks.POPLAR_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_FLETCHING_TABLE = registerItem("hardwood_fletching_table", p -> new BlockItem(ReticulaBlocks.HARDWOOD_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_FLETCHING_TABLE = registerItem("softwood_fletching_table", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_FLETCHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CRIMSON_FLETCHING_TABLE = registerBlockItem("crimson_fletching_table", ReticulaBlocks.CRIMSON_FLETCHING_TABLE);
		WARPED_FLETCHING_TABLE = registerBlockItem("warped_fletching_table", ReticulaBlocks.WARPED_FLETCHING_TABLE);
		OAK_SMITHING_TABLE = registerItem("oak_smithing_table", p -> new BlockItem(ReticulaBlocks.OAK_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SPRUCE_SMITHING_TABLE = registerItem("spruce_smithing_table", p -> new BlockItem(ReticulaBlocks.SPRUCE_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_SMITHING_TABLE = registerItem("birch_smithing_table", p -> new BlockItem(ReticulaBlocks.BIRCH_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_SMITHING_TABLE = registerItem("jungle_smithing_table", p -> new BlockItem(ReticulaBlocks.JUNGLE_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_SMITHING_TABLE = registerItem("acacia_smithing_table", p -> new BlockItem(ReticulaBlocks.ACACIA_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_SMITHING_TABLE = registerItem("pale_oak_smithing_table", p -> new BlockItem(ReticulaBlocks.PALE_OAK_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_SMITHING_TABLE = registerItem("mangrove_smithing_table", p -> new BlockItem(ReticulaBlocks.MANGROVE_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_SMITHING_TABLE = registerItem("bamboo_smithing_table", p -> new BlockItem(ReticulaBlocks.BAMBOO_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_SMITHING_TABLE = registerItem("cherry_smithing_table", p -> new BlockItem(ReticulaBlocks.CHERRY_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_SMITHING_TABLE = registerItem("poplar_smithing_table", p -> new BlockItem(ReticulaBlocks.POPLAR_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_SMITHING_TABLE = registerItem("hardwood_smithing_table", p -> new BlockItem(ReticulaBlocks.HARDWOOD_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_SMITHING_TABLE = registerItem("softwood_smithing_table", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_SMITHING_TABLE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CRIMSON_SMITHING_TABLE = registerBlockItem("crimson_smithing_table", ReticulaBlocks.CRIMSON_SMITHING_TABLE);
		WARPED_SMITHING_TABLE = registerBlockItem("warped_smithing_table", ReticulaBlocks.WARPED_SMITHING_TABLE);
		SPRUCE_LOOM = registerItem("spruce_loom", p -> new BlockItem(ReticulaBlocks.SPRUCE_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_LOOM = registerItem("birch_loom", p -> new BlockItem(ReticulaBlocks.BIRCH_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_LOOM = registerItem("jungle_loom", p -> new BlockItem(ReticulaBlocks.JUNGLE_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_LOOM = registerItem("acacia_loom", p -> new BlockItem(ReticulaBlocks.ACACIA_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		DARK_OAK_LOOM = registerItem("dark_oak_loom", p -> new BlockItem(ReticulaBlocks.DARK_OAK_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_LOOM = registerItem("pale_oak_loom", p -> new BlockItem(ReticulaBlocks.PALE_OAK_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_LOOM = registerItem("mangrove_loom", p -> new BlockItem(ReticulaBlocks.MANGROVE_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_LOOM = registerItem("bamboo_loom", p -> new BlockItem(ReticulaBlocks.BAMBOO_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_LOOM = registerItem("cherry_loom", p -> new BlockItem(ReticulaBlocks.CHERRY_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_LOOM = registerItem("poplar_loom", p -> new BlockItem(ReticulaBlocks.POPLAR_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_LOOM = registerItem("hardwood_loom", p -> new BlockItem(ReticulaBlocks.HARDWOOD_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_LOOM = registerItem("softwood_loom", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_LOOM, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CRIMSON_LOOM = registerBlockItem("crimson_loom", ReticulaBlocks.CRIMSON_LOOM);
		WARPED_LOOM = registerBlockItem("warped_loom", ReticulaBlocks.WARPED_LOOM);
		SPRUCE_LECTERN = registerItem("spruce_lectern", p -> new BlockItem(ReticulaBlocks.SPRUCE_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_LECTERN = registerItem("birch_lectern", p -> new BlockItem(ReticulaBlocks.BIRCH_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_LECTERN = registerItem("jungle_lectern", p -> new BlockItem(ReticulaBlocks.JUNGLE_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_LECTERN = registerItem("acacia_lectern", p -> new BlockItem(ReticulaBlocks.ACACIA_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		DARK_OAK_LECTERN = registerItem("dark_oak_lectern", p -> new BlockItem(ReticulaBlocks.DARK_OAK_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_LECTERN = registerItem("pale_oak_lectern", p -> new BlockItem(ReticulaBlocks.PALE_OAK_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_LECTERN = registerItem("mangrove_lectern", p -> new BlockItem(ReticulaBlocks.MANGROVE_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_LECTERN = registerItem("bamboo_lectern", p -> new BlockItem(ReticulaBlocks.BAMBOO_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_LECTERN = registerItem("cherry_lectern", p -> new BlockItem(ReticulaBlocks.CHERRY_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_LECTERN = registerItem("poplar_lectern", p -> new BlockItem(ReticulaBlocks.POPLAR_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_LECTERN = registerItem("hardwood_lectern", p -> new BlockItem(ReticulaBlocks.HARDWOOD_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_LECTERN = registerItem("softwood_lectern", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_LECTERN, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CRIMSON_LECTERN = registerBlockItem("crimson_lectern", ReticulaBlocks.CRIMSON_LECTERN);
		WARPED_LECTERN = registerBlockItem("warped_lectern", ReticulaBlocks.WARPED_LECTERN);
		OAK_COMPOSTER = registerItem("oak_composter", p -> new BlockItem(ReticulaBlocks.OAK_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SPRUCE_COMPOSTER = registerItem("spruce_composter", p -> new BlockItem(ReticulaBlocks.SPRUCE_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_COMPOSTER = registerItem("birch_composter", p -> new BlockItem(ReticulaBlocks.BIRCH_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_COMPOSTER = registerItem("jungle_composter", p -> new BlockItem(ReticulaBlocks.JUNGLE_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_COMPOSTER = registerItem("acacia_composter", p -> new BlockItem(ReticulaBlocks.ACACIA_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		DARK_OAK_COMPOSTER = registerItem("dark_oak_composter", p -> new BlockItem(ReticulaBlocks.DARK_OAK_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_COMPOSTER = registerItem("pale_oak_composter", p -> new BlockItem(ReticulaBlocks.PALE_OAK_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_COMPOSTER = registerItem("mangrove_composter", p -> new BlockItem(ReticulaBlocks.MANGROVE_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_COMPOSTER = registerItem("bamboo_composter", p -> new BlockItem(ReticulaBlocks.BAMBOO_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_COMPOSTER = registerItem("cherry_composter", p -> new BlockItem(ReticulaBlocks.CHERRY_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_COMPOSTER = registerItem("poplar_composter", p -> new BlockItem(ReticulaBlocks.POPLAR_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_COMPOSTER = registerItem("hardwood_composter", p -> new BlockItem(ReticulaBlocks.HARDWOOD_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_COMPOSTER = registerItem("softwood_composter", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_COMPOSTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CRIMSON_COMPOSTER = registerBlockItem("crimson_composter", ReticulaBlocks.CRIMSON_COMPOSTER);
		WARPED_COMPOSTER = registerBlockItem("warped_composter", ReticulaBlocks.WARPED_COMPOSTER);
		OAK_BARREL = registerItem("oak_barrel", p -> new BlockItem(ReticulaBlocks.OAK_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_BARREL = registerItem("birch_barrel", p -> new BlockItem(ReticulaBlocks.BIRCH_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_BARREL = registerItem("jungle_barrel", p -> new BlockItem(ReticulaBlocks.JUNGLE_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_BARREL = registerItem("acacia_barrel", p -> new BlockItem(ReticulaBlocks.ACACIA_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		DARK_OAK_BARREL = registerItem("dark_oak_barrel", p -> new BlockItem(ReticulaBlocks.DARK_OAK_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_BARREL = registerItem("pale_oak_barrel", p -> new BlockItem(ReticulaBlocks.PALE_OAK_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_BARREL = registerItem("mangrove_barrel", p -> new BlockItem(ReticulaBlocks.MANGROVE_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_BARREL = registerItem("bamboo_barrel", p -> new BlockItem(ReticulaBlocks.BAMBOO_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_BARREL = registerItem("cherry_barrel", p -> new BlockItem(ReticulaBlocks.CHERRY_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_BARREL = registerItem("poplar_barrel", p -> new BlockItem(ReticulaBlocks.POPLAR_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CRIMSON_BARREL = registerItem("crimson_barrel", p -> new BlockItem(ReticulaBlocks.CRIMSON_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
		WARPED_BARREL = registerItem("warped_barrel", p -> new BlockItem(ReticulaBlocks.WARPED_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
		HARDWOOD_BARREL = registerItem("hardwood_barrel", p -> new BlockItem(ReticulaBlocks.HARDWOOD_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_BARREL = registerItem("softwood_barrel", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY).cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		TOMATO_SEEDS = registerItem("tomato_seeds", p -> new BlockItem(ReticulaBlocks.TOMATO_CROP, p), new Item.Properties());
		TOMATO = registerItem("tomato", Item::new, new Item.Properties().food(Foods.CARROT));
		CABBAGE_SEEDS = registerItem("cabbage_seeds", p -> new BlockItem(ReticulaBlocks.CABBAGE_CROP, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		CABBAGE = registerItem("cabbage", Item::new, new ReticulaItemProperties().meal(3, 0.3F).compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
		CABBAGE_LEAF = registerItem("cabbage_leaf", Item::new, new ReticulaItemProperties().meal(1, 0.3F).compostable(ContextIntProviders.COMPOSTABLE_LOW));
		LETTUCE_SEEDS = registerItem("lettuce_seeds", p -> new BlockItem(ReticulaBlocks.LETTUCE_CROP, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		LETTUCE = registerItem("lettuce", Item::new, new ReticulaItemProperties().meal(3, 0.3F).compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
		LETTUCE_LEAF = registerItem("lettuce_leaf", Item::new, new ReticulaItemProperties().meal(1, 0.3F).compostable(ContextIntProviders.COMPOSTABLE_LOW));
		ONION = registerItem("onion", p -> new BlockItem(ReticulaBlocks.ONION_CROP, p), new ReticulaItemProperties().meal(2, 0.3F).compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
		RICE = registerItem("rice", p -> new BlockItem(ReticulaBlocks.RICE_CROP, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		RICE_PANICLE = registerItem("rice_panicle", Item::new, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		ROTTEN_TOMATO = registerItem("rotten_tomato", RottenTomatoItem::new, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM).dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE));
		PUMPKIN_SLICE = registerItem("pumpkin_slice", Item::new, new ReticulaItemProperties().meal(2, 0.3F).compostable(ContextIntProviders.COMPOSTABLE_LOW));
		STRAW = registerItem("straw", Item::new, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WHEAT_DOUGH = registerItem("wheat_dough", Item::new, new ReticulaItemProperties().meal(2, 0.2F));
		RAW_PASTA = registerItem("raw_pasta", Item::new, new ReticulaItemProperties().meal(2, 0.2F));
		MINCED_BEEF = registerItem("minced_beef", Item::new, new ReticulaItemProperties().meal(2, 0.3F));
		BEEF_PATTY = registerItem("beef_patty", Item::new, new ReticulaItemProperties().meal(4, 0.8F));
		BACON = registerItem("bacon", Item::new, new ReticulaItemProperties().meal(2, 0.3F));
		CHICKEN_CUTS = registerItem("chicken_cuts", Item::new, new ReticulaItemProperties().meal(1, 0.3F));
		MUTTON_CHOPS = registerItem("mutton_chops", Item::new, new ReticulaItemProperties().meal(1, 0.3F));
		HAM = registerItem("ham", Item::new, new ReticulaItemProperties().meal(4, 0.3F));
		MILK_BOTTLE = registerItem("milk_bottle", Item::new, new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE)
				.component(DataComponents.CONSUMABLE, Consumables.defaultDrink().onConsume(new ClearAllStatusEffectsConsumeEffect()).build()));
		CRACKED_EGG = registerItem("cracked_egg", Item::new, new ReticulaItemProperties().meal(1, 0.2F));
		COOKED_BACON = registerItem("cooked_bacon", Item::new, new ReticulaItemProperties().meal(4, 0.8F));
		COOKED_CHICKEN_CUTS = registerItem("cooked_chicken_cuts", Item::new, new ReticulaItemProperties().meal(3, 0.8F));
		COOKED_MUTTON_CHOPS = registerItem("cooked_mutton_chops", Item::new, new ReticulaItemProperties().meal(4, 0.8F));
		SMOKED_HAM = registerItem("smoked_ham", Item::new, new ReticulaItemProperties().meal(9, 0.8F));
		COOKED_RICE = registerItem("cooked_rice", Item::new, new ReticulaItemProperties().meal(5, 0.5F));
		FRIED_EGG = registerItem("fried_egg", Item::new, new ReticulaItemProperties().meal(4, 0.5F));
		APPLE_CIDER = registerItem("apple_cider", Item::new, new ReticulaItemProperties().drink(2, 0.3F, new MobEffectInstance(MobEffects.ABSORPTION, 1200)).stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE));
		HOT_COCOA = registerItem("hot_cocoa", Item::new, new ReticulaItemProperties().drink(3, 0.3F, new MobEffectInstance(ReticulaMobEffects.COZY, 3000)).stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE));
		GREEN_TEA = registerItem("green_tea", Item::new, new ReticulaItemProperties().drink(2, 0.3F, new MobEffectInstance(MobEffects.HASTE, 1800)).stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE));
		YELLOW_TEA = registerItem("yellow_tea", Item::new, new ReticulaItemProperties().drink(2, 0.3F, new MobEffectInstance(ReticulaMobEffects.COZY, 3000)).stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE));
		BLACK_TEA = registerItem("black_tea", Item::new, new ReticulaItemProperties().drink(2, 0.3F, new MobEffectInstance(MobEffects.SPEED, 1800)).stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE));
		MELON_JUICE = registerItem("melon_juice", Item::new, new ReticulaItemProperties().drink(2, 0.3F, new MobEffectInstance(MobEffects.SPEED, 1200)).stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE));
		TOMATO_SAUCE = registerItem("tomato_sauce", Item::new, new ReticulaItemProperties().meal(3, 0.4F).stacksTo(16).usingConvertsTo(Items.BOWL));
		APPLE_PIE_SLICE = registerItem("apple_pie_slice", Item::new, new ReticulaItemProperties().meal(3, 0.3F));
		CHOCOLATE_PIE_SLICE = registerItem("chocolate_pie_slice", Item::new, new ReticulaItemProperties().meal(3, 0.3F));
		SWEET_BERRY_CHEESECAKE_SLICE = registerItem("sweet_berry_cheesecake_slice", Item::new, new ReticulaItemProperties().meal(3, 0.3F));
		PUMPKIN_PIE_SLICE = registerItem("pumpkin_pie_slice", Item::new, new ReticulaItemProperties().meal(3, 0.3F));
		CAKE_SLICE = registerItem("cake_slice", Item::new, new ReticulaItemProperties().meal(2, 0.2F));
		HONEY_COOKIE = registerItem("honey_cookie", Item::new, new ReticulaItemProperties().meal(2, 0.2F));
		SWEET_BERRY_COOKIE = registerItem("sweet_berry_cookie", Item::new, new ReticulaItemProperties().meal(2, 0.2F));
		MELON_POPSICLE = registerItem("melon_popsicle", Item::new, new ReticulaItemProperties().meal(3, 0.3F, new MobEffectInstance(MobEffects.SPEED, 600)));
		GLOW_BERRY_CUSTARD = registerItem("glow_berry_custard", Item::new, new ReticulaItemProperties().meal(7, 0.5F, new MobEffectInstance(MobEffects.NIGHT_VISION, 1200)).stacksTo(16).usingConvertsTo(Items.BOWL));
		BARBECUE_STICK = registerItem("barbecue_stick", Item::new, new ReticulaItemProperties().meal(8, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 1800)));
		BACON_SANDWICH = registerItem("bacon_sandwich", Item::new, new ReticulaItemProperties().meal(10, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3000)));
		CHICKEN_SANDWICH = registerItem("chicken_sandwich", Item::new, new ReticulaItemProperties().meal(10, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3000)));
		EGG_SANDWICH = registerItem("egg_sandwich", Item::new, new ReticulaItemProperties().meal(8, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 2400)));
		HAMBURGER = registerItem("hamburger", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3000)));
		MUTTON_WRAP = registerItem("mutton_wrap", Item::new, new ReticulaItemProperties().meal(10, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3000)));
		DUMPLINGS = registerItem("dumplings", Item::new, new ReticulaItemProperties().meal(7, 0.7F, new MobEffectInstance(ReticulaMobEffects.COZY, 1800)));
		STUFFED_POTATO = registerItem("stuffed_potato", Item::new, new ReticulaItemProperties().meal(8, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 2400)));
		CABBAGE_ROLLS = registerItem("cabbage_rolls", Item::new, new ReticulaItemProperties().meal(5, 0.6F));
		KELP_ROLL = registerItem("kelp_roll", Item::new, new ReticulaItemProperties().meal(6, 0.6F));
		KELP_ROLL_SLICE = registerItem("kelp_roll_slice", Item::new, new ReticulaItemProperties().meal(2, 0.4F));
		SALMON_ROLL = registerItem("salmon_roll", Item::new, new ReticulaItemProperties().meal(7, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 1800)));
		COD_ROLL = registerItem("cod_roll", Item::new, new ReticulaItemProperties().meal(7, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 1800)));
		BONE_BROTH = registerItem("bone_broth", Item::new, new ReticulaItemProperties().meal(6, 0.7F, new MobEffectInstance(ReticulaMobEffects.COZY, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		BEEF_STEW = registerItem("beef_stew", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.COZY, 4800)).stacksTo(16).usingConvertsTo(Items.BOWL));
		CHICKEN_SOUP = registerItem("chicken_soup", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.COZY, 4800)).stacksTo(16).usingConvertsTo(Items.BOWL));
		VEGETABLE_SOUP = registerItem("vegetable_soup", Item::new, new ReticulaItemProperties().meal(10, 0.8F, new MobEffectInstance(ReticulaMobEffects.COZY, 4800)).stacksTo(16).usingConvertsTo(Items.BOWL));
		FISH_STEW = registerItem("fish_stew", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.COZY, 4800)).stacksTo(16).usingConvertsTo(Items.BOWL));
		PUMPKIN_SOUP = registerItem("pumpkin_soup", Item::new, new ReticulaItemProperties().meal(10, 0.8F, new MobEffectInstance(ReticulaMobEffects.COZY, 4800)).stacksTo(16).usingConvertsTo(Items.BOWL));
		BAKED_COD_STEW = registerItem("baked_cod_stew", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.COZY, 4800)).stacksTo(16).usingConvertsTo(Items.BOWL));
		NOODLE_SOUP = registerItem("noodle_soup", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.COZY, 4800)).stacksTo(16).usingConvertsTo(Items.BOWL));
		ONION_SOUP = registerItem("onion_soup", Item::new, new ReticulaItemProperties().meal(10, 0.8F, new MobEffectInstance(ReticulaMobEffects.COZY, 4800)).stacksTo(16).usingConvertsTo(Items.BOWL));
		FRIED_RICE = registerItem("fried_rice", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		MUSHROOM_RICE = registerItem("mushroom_rice", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		FRUIT_SALAD = registerItem("fruit_salad", Item::new, new ReticulaItemProperties().meal(6, 0.6F, new MobEffectInstance(MobEffects.REGENERATION, 100)).stacksTo(16).usingConvertsTo(Items.BOWL));
		MIXED_SALAD = registerItem("mixed_salad", Item::new, new ReticulaItemProperties().meal(6, 0.6F, new MobEffectInstance(MobEffects.REGENERATION, 100)).stacksTo(16).usingConvertsTo(Items.BOWL));
		NETHER_SALAD = registerItem("nether_salad", Item::new, new ReticulaItemProperties().meal(5, 0.5F, new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		BACON_AND_EGGS = registerItem("bacon_and_eggs", Item::new, new ReticulaItemProperties().meal(10, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		PASTA_WITH_MEATBALLS = registerItem("pasta_with_meatballs", Item::new, new ReticulaItemProperties().meal(14, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		PASTA_WITH_MUTTON_CHOP = registerItem("pasta_with_mutton_chop", Item::new, new ReticulaItemProperties().meal(14, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		ROASTED_MUTTON_CHOPS = registerItem("roasted_mutton_chops", Item::new, new ReticulaItemProperties().meal(14, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		VEGETABLE_NOODLES = registerItem("vegetable_noodles", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		STEAK_AND_POTATOES = registerItem("steak_and_potatoes", Item::new, new ReticulaItemProperties().meal(14, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		RATATOUILLE = registerItem("ratatouille", Item::new, new ReticulaItemProperties().meal(10, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		SQUID_INK_PASTA = registerItem("squid_ink_pasta", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		GRILLED_SALMON = registerItem("grilled_salmon", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 3600)).stacksTo(16).usingConvertsTo(Items.BOWL));
		DOG_FOOD = registerItem("dog_food", Item::new, new Item.Properties());
		HORSE_FEED = registerItem("horse_feed", Item::new, new Item.Properties());
		ROAST_CHICKEN = registerItem("roast_chicken", Item::new, new ReticulaItemProperties().meal(14, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 6000), new MobEffectInstance(ReticulaMobEffects.COZY, 3000)).stacksTo(16).usingConvertsTo(Items.BOWL));
		STUFFED_PUMPKIN = registerItem("stuffed_pumpkin", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(MobEffects.RESISTANCE, 3600), new MobEffectInstance(ReticulaMobEffects.COZY, 3000)).stacksTo(16).usingConvertsTo(Items.BOWL));
		HONEY_GLAZED_HAM = registerItem("honey_glazed_ham", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 6000), new MobEffectInstance(MobEffects.ABSORPTION, 2400)).stacksTo(16).usingConvertsTo(Items.BOWL));
		SHEPHERDS_PIE = registerItem("shepherds_pie", Item::new, new ReticulaItemProperties().meal(12, 0.8F, new MobEffectInstance(ReticulaMobEffects.WELL_FED, 6000), new MobEffectInstance(ReticulaMobEffects.COZY, 3000)).stacksTo(16).usingConvertsTo(Items.BOWL));
		GLOW_SALAD = registerItem("glow_salad", Item::new, new ReticulaItemProperties().meal(8, 0.7F, new MobEffectInstance(MobEffects.NIGHT_VISION, 3600), new MobEffectInstance(MobEffects.REGENERATION, 100)).stacksTo(16).usingConvertsTo(Items.BOWL));
		WILD_CABBAGES = registerItem("wild_cabbages", p -> new BlockItem(ReticulaBlocks.WILD_CABBAGES, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_LETTUCE = registerItem("wild_lettuce", p -> new BlockItem(ReticulaBlocks.WILD_LETTUCE, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_ONIONS = registerItem("wild_onions", p -> new BlockItem(ReticulaBlocks.WILD_ONIONS, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_WHEAT = registerItem("wild_wheat", p -> new BlockItem(ReticulaBlocks.WILD_WHEAT, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_COFFEE = registerItem("wild_coffee", p -> new BlockItem(ReticulaBlocks.WILD_COFFEE, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_PEPPERS = registerItem("wild_peppers", p -> new BlockItem(ReticulaBlocks.WILD_PEPPERS, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_BLUEBERRIES = registerItem("wild_blueberries", p -> new BlockItem(ReticulaBlocks.WILD_BLUEBERRIES, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_STRAWBERRIES = registerItem("wild_strawberries", p -> new BlockItem(ReticulaBlocks.WILD_STRAWBERRIES, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_RASPBERRIES = registerItem("wild_raspberries", p -> new BlockItem(ReticulaBlocks.WILD_RASPBERRIES, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_BLACKBERRIES = registerItem("wild_blackberries", p -> new BlockItem(ReticulaBlocks.WILD_BLACKBERRIES, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		COFFEE_CHERRIES = registerItem("coffee_cherries", Item::new, new ReticulaItemProperties().meal(1, 0.1F).compostable(ContextIntProviders.COMPOSTABLE_LOW));
		ROASTED_COFFEE_BEANS = registerItem("roasted_coffee_beans", Item::new, new ReticulaItemProperties().meal(1, 0.1F, new MobEffectInstance(MobEffects.SPEED, 600)));
		WILD_TEA_BUSH = registerItem("wild_tea_bush", p -> new BlockItem(ReticulaBlocks.WILD_TEA_BUSH, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		TEA_SEEDS = registerItem("tea_seeds", p -> new BlockItem(ReticulaBlocks.SMALL_TEA_BUSH, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		GREEN_TEA_LEAVES = registerItem("green_tea_leaves", Item::new, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		YELLOW_TEA_LEAVES = registerItem("yellow_tea_leaves", Item::new, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		BLACK_TEA_LEAVES = registerItem("black_tea_leaves", Item::new, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		CHILI_PEPPER = registerItem("chili_pepper", Item::new, new ReticulaItemProperties().meal(2, 0.2F).compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
		BLUEBERRIES = registerItem("blueberries", p -> new BlockItem(ReticulaBlocks.WILD_BLUEBERRIES, p), new ReticulaItemProperties().meal(2, 0.1F).compostable(ContextIntProviders.COMPOSTABLE_LOW));
		STRAWBERRY = registerItem("strawberry", p -> new BlockItem(ReticulaBlocks.WILD_STRAWBERRIES, p), new ReticulaItemProperties().meal(2, 0.1F).compostable(ContextIntProviders.COMPOSTABLE_LOW));
		RASPBERRIES = registerItem("raspberries", p -> new BlockItem(ReticulaBlocks.WILD_RASPBERRIES, p), new ReticulaItemProperties().meal(2, 0.1F).compostable(ContextIntProviders.COMPOSTABLE_LOW));
		BLACKBERRIES = registerItem("blackberries", p -> new BlockItem(ReticulaBlocks.WILD_BLACKBERRIES, p), new ReticulaItemProperties().meal(2, 0.1F).compostable(ContextIntProviders.COMPOSTABLE_LOW));
		SEASHELL = registerItem("seashell", Item::new, new Item.Properties());
		CRAB_EGGS = registerBlockItem("crab_eggs", ReticulaBlocks.CRAB_EGGS);
		CRAB_SHELL = registerItem("crab_shell", Item::new, new Item.Properties());
		CRAB_SHELL_HELMET = registerItem("crab_shell_helmet", Item::new, new Item.Properties().humanoidArmor(ReticulaArmorMaterials.CRAB_SHELL, ArmorType.HELMET));
		CRAB_BUCKET = registerItem("crab_bucket",
				p -> new MobBucketItem(ReticulaEntities.CRAB, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
				new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY)
						.dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		CRAB_CLAW = registerItem("crab_claw", Item::new, new Item.Properties().attributes(ItemAttributeModifiers.builder()
				.add(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(Reticula.id("crab_claw_reach"), 3.0,
						AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.OFFHAND)
				.build()));
		PINECONE = registerItem("pinecone", Item::new, new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		TERMITES = registerItem("termites", Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.1F).build()));
		TERMITE_FUNGUS = registerItem("termite_fungus", Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build()));
		TERMITE_MOUND = registerBlockItem("termite_mound", ReticulaBlocks.TERMITE_MOUND);
		TERMITE_NEST = registerBlockItem("termite_nest", ReticulaBlocks.TERMITE_NEST);
		WILD_TOMATOES = registerItem("wild_tomatoes", p -> new BlockItem(ReticulaBlocks.WILD_TOMATOES, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_CARROTS = registerItem("wild_carrots", p -> new BlockItem(ReticulaBlocks.WILD_CARROTS, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_POTATOES = registerItem("wild_potatoes", p -> new BlockItem(ReticulaBlocks.WILD_POTATOES, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_BEETROOTS = registerItem("wild_beetroots", p -> new BlockItem(ReticulaBlocks.WILD_BEETROOTS, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		WILD_RICE = registerItem("wild_rice", p -> new BlockItem(ReticulaBlocks.WILD_RICE, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		SANDY_SHRUB = registerItem("sandy_shrub", p -> new BlockItem(ReticulaBlocks.SANDY_SHRUB, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		LOAM = registerBlockItem("loam", ReticulaBlocks.LOAM);
		COMPOST_HEAP = registerBlockItem("compost_heap", ReticulaBlocks.COMPOST_HEAP);
		RED_MUSHROOM_COLONY = registerItem("red_mushroom_colony", p -> new BlockItem(ReticulaBlocks.RED_MUSHROOM_COLONY, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		BROWN_MUSHROOM_COLONY = registerItem("brown_mushroom_colony", p -> new BlockItem(ReticulaBlocks.BROWN_MUSHROOM_COLONY, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		CABBAGE_CRATE = registerBlockItem("cabbage_crate", ReticulaBlocks.CABBAGE_CRATE);
		TOMATO_CRATE = registerBlockItem("tomato_crate", ReticulaBlocks.TOMATO_CRATE);
		ONION_CRATE = registerBlockItem("onion_crate", ReticulaBlocks.ONION_CRATE);
		CARROT_CRATE = registerBlockItem("carrot_crate", ReticulaBlocks.CARROT_CRATE);
		POTATO_CRATE = registerBlockItem("potato_crate", ReticulaBlocks.POTATO_CRATE);
		BEETROOT_CRATE = registerBlockItem("beetroot_crate", ReticulaBlocks.BEETROOT_CRATE);
		RICE_BAG = registerBlockItem("rice_bag", ReticulaBlocks.RICE_BAG);
		SUGAR_BAG = registerBlockItem("sugar_bag", ReticulaBlocks.SUGAR_BAG);
		GUNPOWDER_BAG = registerBlockItem("gunpowder_bag", ReticulaBlocks.GUNPOWDER_BAG);
		RICE_BALE = registerBlockItem("rice_bale", ReticulaBlocks.RICE_BALE);
		STRAW_BALE = registerBlockItem("straw_bale", ReticulaBlocks.STRAW_BALE);
		APPLE_PIE = registerItem("apple_pie", p -> new BlockItem(ReticulaBlocks.APPLE_PIE, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		CHOCOLATE_PIE = registerItem("chocolate_pie", p -> new BlockItem(ReticulaBlocks.CHOCOLATE_PIE, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		SWEET_BERRY_CHEESECAKE = registerItem("sweet_berry_cheesecake", p -> new BlockItem(ReticulaBlocks.SWEET_BERRY_CHEESECAKE, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		ROAST_CHICKEN_FEAST = registerItem("roast_chicken_feast", p -> new BlockItem(ReticulaBlocks.ROAST_CHICKEN_FEAST, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		STUFFED_PUMPKIN_FEAST = registerItem("stuffed_pumpkin_feast", p -> new BlockItem(ReticulaBlocks.STUFFED_PUMPKIN_FEAST, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		HONEY_HAM_FEAST = registerItem("honey_ham_feast", p -> new BlockItem(ReticulaBlocks.HONEY_HAM_FEAST, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		SHEPHERDS_PIE_FEAST = registerItem("shepherds_pie_feast", p -> new BlockItem(ReticulaBlocks.SHEPHERDS_PIE_FEAST, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		SUSHI_PLATTER = registerItem("sushi_platter", p -> new BlockItem(ReticulaBlocks.SUSHI_PLATTER, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		GLOW_SALAD_FEAST = registerItem("glow_salad_feast", p -> new BlockItem(ReticulaBlocks.GLOW_SALAD_FEAST, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		COOKING_POT = registerItem("cooking_pot", p -> new BlockItem(ReticulaBlocks.COOKING_POT, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		COPPER_TEA_POT = registerItem("copper_tea_pot", p -> new BlockItem(ReticulaBlocks.COPPER_TEA_POT, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));
		SKILLET = registerItem("skillet", p -> new BlockItem(ReticulaBlocks.SKILLET, p), new Item.Properties().useBlockDescriptionPrefix().stacksTo(1));

		STATUE = registerItem("statue", p -> new StatueItem(ReticulaBlocks.STATUE, p), new Item.Properties().useBlockDescriptionPrefix());

		CARVED_MELON = registerItem("carved_melon", p -> new BlockItem(ReticulaBlocks.CARVED_MELON, p), Waypoint.addHideAttribute(new Item.Properties())
				.component(DataComponents.EQUIPPABLE,
						Equippable.builder(EquipmentSlot.HEAD).setSwappable(false).setCameraOverlay(Identifier.withDefaultNamespace("misc/pumpkinblur")).build())
				.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM).dispensed(MelonCarvingEvents.CARVED_MELON_DISPENSE_BEHAVIOR).useBlockDescriptionPrefix());
		JACK_O_MELON = registerBlockItem("jack_o_melon", ReticulaBlocks.JACK_O_MELON);
		SNOWMAN_HEAD = registerItem("snowman_head", p -> new BlockItem(ReticulaBlocks.SNOWMAN_HEAD, p), Waypoint.addHideAttribute(new Item.Properties())
				.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setSwappable(false).build())
				.useBlockDescriptionPrefix());

		OAK_SHUTTER = registerItem("oak_shutter", p -> new BlockItem(ReticulaBlocks.OAK_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SPRUCE_SHUTTER = registerItem("spruce_shutter", p -> new BlockItem(ReticulaBlocks.SPRUCE_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_SHUTTER = registerItem("birch_shutter", p -> new BlockItem(ReticulaBlocks.BIRCH_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_SHUTTER = registerItem("jungle_shutter", p -> new BlockItem(ReticulaBlocks.JUNGLE_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_SHUTTER = registerItem("acacia_shutter", p -> new BlockItem(ReticulaBlocks.ACACIA_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_SHUTTER = registerItem("cherry_shutter", p -> new BlockItem(ReticulaBlocks.CHERRY_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		DARK_OAK_SHUTTER = registerItem("dark_oak_shutter", p -> new BlockItem(ReticulaBlocks.DARK_OAK_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_SHUTTER = registerItem("pale_oak_shutter", p -> new BlockItem(ReticulaBlocks.PALE_OAK_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_SHUTTER = registerItem("mangrove_shutter", p -> new BlockItem(ReticulaBlocks.MANGROVE_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_SHUTTER = registerItem("poplar_shutter", p -> new BlockItem(ReticulaBlocks.POPLAR_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_SHUTTER = registerItem("bamboo_shutter", p -> new BlockItem(ReticulaBlocks.BAMBOO_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CRIMSON_SHUTTER = registerBlockItem("crimson_shutter", ReticulaBlocks.CRIMSON_SHUTTER);
		WARPED_SHUTTER = registerBlockItem("warped_shutter", ReticulaBlocks.WARPED_SHUTTER);

		HARDWOOD_LOG = registerItem("hardwood_log", p -> new BlockItem(ReticulaBlocks.HARDWOOD_LOG, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_LOG = registerItem("softwood_log", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_LOG, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_HARDWOOD_LOG = registerItem("stripped_hardwood_log", p -> new BlockItem(ReticulaBlocks.STRIPPED_HARDWOOD_LOG, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_SOFTWOOD_LOG = registerItem("stripped_softwood_log", p -> new BlockItem(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_PLANKS = registerItem("hardwood_planks", p -> new BlockItem(ReticulaBlocks.HARDWOOD_PLANKS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_PLANKS = registerItem("softwood_planks", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_PLANKS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_DOOR = registerItem("hardwood_door", p -> new DoubleHighBlockItem(ReticulaBlocks.HARDWOOD_DOOR, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE));
		HARDWOOD_TRAPDOOR = registerItem("hardwood_trapdoor", p -> new BlockItem(ReticulaBlocks.HARDWOOD_TRAPDOOR, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_SHUTTER = registerItem("hardwood_shutter", p -> new BlockItem(ReticulaBlocks.HARDWOOD_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_STAIRS = registerItem("hardwood_stairs", p -> new BlockItem(ReticulaBlocks.HARDWOOD_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_SLAB = registerItem("hardwood_slab", p -> new BlockItem(ReticulaBlocks.HARDWOOD_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		HARDWOOD_VERTICAL_SLAB = registerItem("hardwood_vertical_slab", p -> new BlockItem(ReticulaBlocks.HARDWOOD_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		HARDWOOD_FENCE = registerItem("hardwood_fence", p -> new BlockItem(ReticulaBlocks.HARDWOOD_FENCE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_FENCE_GATE = registerItem("hardwood_fence_gate", p -> new BlockItem(ReticulaBlocks.HARDWOOD_FENCE_GATE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_BUTTON = registerItem("hardwood_button", p -> new BlockItem(ReticulaBlocks.HARDWOOD_BUTTON, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL));
		HARDWOOD_PRESSURE_PLATE = registerItem("hardwood_pressure_plate", p -> new BlockItem(ReticulaBlocks.HARDWOOD_PRESSURE_PLATE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_WALL = registerItem("hardwood_wall", p -> new BlockItem(ReticulaBlocks.HARDWOOD_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_DOOR = registerItem("softwood_door", p -> new DoubleHighBlockItem(ReticulaBlocks.SOFTWOOD_DOOR, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE));
		SOFTWOOD_TRAPDOOR = registerItem("softwood_trapdoor", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_TRAPDOOR, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_SHUTTER = registerItem("softwood_shutter", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_STAIRS = registerItem("softwood_stairs", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_SLAB = registerItem("softwood_slab", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		SOFTWOOD_VERTICAL_SLAB = registerItem("softwood_vertical_slab", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		SOFTWOOD_FENCE = registerItem("softwood_fence", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_FENCE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_FENCE_GATE = registerItem("softwood_fence_gate", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_FENCE_GATE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_BUTTON = registerItem("softwood_button", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_BUTTON, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL));
		SOFTWOOD_PRESSURE_PLATE = registerItem("softwood_pressure_plate", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_PRESSURE_PLATE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_WALL = registerItem("softwood_wall", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		FLOWERING_APPLE_LEAVES = registerBlockItem("flowering_apple_leaves", ReticulaBlocks.FLOWERING_APPLE_LEAVES);
		APPLE_LEAVES = registerBlockItem("apple_leaves", ReticulaBlocks.APPLE_LEAVES);
		APPLE_SAPLING = registerBlockItem("apple_sapling", ReticulaBlocks.APPLE_SAPLING);
		SNAPNUT_LEAVES = registerItem("snapnut_leaves", p -> new BlockItem(ReticulaBlocks.SNAPNUT_LEAVES, p), new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		SNAPNUT_SAPLING = registerItem("snapnut_sapling", p -> new BlockItem(ReticulaBlocks.SNAPNUT_SAPLING, p), new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS).compostable(ContextIntProviders.COMPOSTABLE_LOW));
		RED_SNAPNUT = registerItem("red_snapnut", p -> new BlockItem(ReticulaBlocks.HANGING_RED_SNAPNUT, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
		ORANGE_SNAPNUT = registerItem("orange_snapnut", p -> new BlockItem(ReticulaBlocks.HANGING_ORANGE_SNAPNUT, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
		YELLOW_SNAPNUT = registerItem("yellow_snapnut", p -> new BlockItem(ReticulaBlocks.HANGING_YELLOW_SNAPNUT, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
		GREEN_SNAPNUT = registerItem("green_snapnut", p -> new BlockItem(ReticulaBlocks.HANGING_GREEN_SNAPNUT, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
		BLUE_SNAPNUT = registerItem("blue_snapnut", p -> new BlockItem(ReticulaBlocks.HANGING_BLUE_SNAPNUT, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
		INDIGO_SNAPNUT = registerItem("indigo_snapnut", p -> new BlockItem(ReticulaBlocks.HANGING_INDIGO_SNAPNUT, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
		VIOLET_SNAPNUT = registerItem("violet_snapnut", p -> new BlockItem(ReticulaBlocks.HANGING_VIOLET_SNAPNUT, p), new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
		RED_SNAPNUT_SHELL = registerItem("red_snapnut_shell", Item::new, new Item.Properties());
		ORANGE_SNAPNUT_SHELL = registerItem("orange_snapnut_shell", Item::new, new Item.Properties());
		YELLOW_SNAPNUT_SHELL = registerItem("yellow_snapnut_shell", Item::new, new Item.Properties());
		GREEN_SNAPNUT_SHELL = registerItem("green_snapnut_shell", Item::new, new Item.Properties());
		BLUE_SNAPNUT_SHELL = registerItem("blue_snapnut_shell", Item::new, new Item.Properties());
		INDIGO_SNAPNUT_SHELL = registerItem("indigo_snapnut_shell", Item::new, new Item.Properties());
		VIOLET_SNAPNUT_SHELL = registerItem("violet_snapnut_shell", Item::new, new Item.Properties());

		BUTTERCUP = registerBlockItem("buttercup", ReticulaBlocks.BUTTERCUP);
		PINK_DAISY = registerBlockItem("pink_daisy", ReticulaBlocks.PINK_DAISY);

		ACORN = registerItem("acorn", Item::new, new Item.Properties());
		ACORN_PIPE = registerItem("acorn_pipe", AcornPipeItem::new, new Item.Properties().stacksTo(1));
		PIE_CRUST = registerItem("pie_crust", Item::new, new Item.Properties());

		MAPLE_PLANKS = registerItem("maple_planks", p -> new BlockItem(ReticulaBlocks.MAPLE_PLANKS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MAPLE_LOG = registerItem("maple_log", p -> new BlockItem(ReticulaBlocks.MAPLE_LOG, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_MAPLE_LOG = registerItem("stripped_maple_log", p -> new BlockItem(ReticulaBlocks.STRIPPED_MAPLE_LOG, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MAPLE_WOOD = registerItem("maple_wood", p -> new BlockItem(ReticulaBlocks.MAPLE_WOOD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_MAPLE_WOOD = registerItem("stripped_maple_wood", p -> new BlockItem(ReticulaBlocks.STRIPPED_MAPLE_WOOD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		LAGOON_TURF = registerBlockItem("lagoon_turf", ReticulaBlocks.LAGOON_TURF);
		LAGOON_LOAM = registerBlockItem("lagoon_loam", ReticulaBlocks.LAGOON_LOAM);
		LAGOON_JELLY = registerBlockItem("lagoon_jelly", ReticulaBlocks.LAGOON_JELLY);
		JELLYPALM_LOG = registerItem("jellypalm_log", p -> new BlockItem(ReticulaBlocks.JELLYPALM_LOG, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JELLYPALM_WOOD = registerItem("jellypalm_wood", p -> new BlockItem(ReticulaBlocks.JELLYPALM_WOOD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_JELLYPALM_LOG = registerItem("stripped_jellypalm_log", p -> new BlockItem(ReticulaBlocks.STRIPPED_JELLYPALM_LOG, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_JELLYPALM_WOOD = registerItem("stripped_jellypalm_wood", p -> new BlockItem(ReticulaBlocks.STRIPPED_JELLYPALM_WOOD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JELLYPALM_PLANKS = registerItem("jellypalm_planks", p -> new BlockItem(ReticulaBlocks.JELLYPALM_PLANKS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JELLYPALM_FRONDS = registerItem("jellypalm_fronds", p -> new BlockItem(ReticulaBlocks.JELLYPALM_FRONDS, p),
			new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		JELLYPALM_SPROUT = registerItem("jellypalm_sprout", p -> new BlockItem(ReticulaBlocks.JELLYPALM_SPROUT, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS).compostable(ContextIntProviders.COMPOSTABLE_LOW));
		REEF_TUFT = registerItem("reef_tuft", p -> new BlockItem(ReticulaBlocks.REEF_TUFT, p),
			new Item.Properties().useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW));
		JELLY_STRAND = registerBlockItem("jelly_strand", ReticulaBlocks.JELLY_STRAND);

		QUELLSKIN = registerBlockItem("quellskin", ReticulaBlocks.QUELLSKIN);
		QUELL_STEM = registerBlockItem("quell_stem", ReticulaBlocks.QUELL_STEM);
		QUELL_WOOD = registerBlockItem("quell_wood", ReticulaBlocks.QUELL_WOOD);
		STRIPPED_QUELL_STEM = registerBlockItem("stripped_quell_stem", ReticulaBlocks.STRIPPED_QUELL_STEM);
		STRIPPED_QUELL_WOOD = registerBlockItem("stripped_quell_wood", ReticulaBlocks.STRIPPED_QUELL_WOOD);
		QUELL_PLANKS = registerBlockItem("quell_planks", ReticulaBlocks.QUELL_PLANKS);
		QUELL_MEMBRANE = registerBlockItem("quell_membrane", ReticulaBlocks.QUELL_MEMBRANE);
		QUELL_BLADDER = registerBlockItem("quell_bladder", ReticulaBlocks.QUELL_BLADDER);
		QUELL_DRIP = registerBlockItem("quell_drip", ReticulaBlocks.QUELL_DRIP);
		QUELL_BUD = registerBlockItem("quell_bud", ReticulaBlocks.QUELL_BUD);
		SEEPCUP = registerBlockItem("seepcup", ReticulaBlocks.SEEPCUP);
		THREN_SOD = registerBlockItem("thren_sod", ReticulaBlocks.THREN_SOD);
		THREN_STALK = registerBlockItem("thren_stalk", ReticulaBlocks.THREN_STALK);
		THREN_WOOD = registerBlockItem("thren_wood", ReticulaBlocks.THREN_WOOD);
		STRIPPED_THREN_STALK = registerBlockItem("stripped_thren_stalk", ReticulaBlocks.STRIPPED_THREN_STALK);
		STRIPPED_THREN_WOOD = registerBlockItem("stripped_thren_wood", ReticulaBlocks.STRIPPED_THREN_WOOD);
		THREN_PLANKS = registerBlockItem("thren_planks", ReticulaBlocks.THREN_PLANKS);
		THREN_LATTICE = registerBlockItem("thren_lattice", ReticulaBlocks.THREN_LATTICE);
		THREN_SEED = registerBlockItem("thren_seed", ReticulaBlocks.THREN_SEED);
		WISP_BULB = registerBlockItem("wisp_bulb", ReticulaBlocks.WISP_BULB);
		FILAMENT_TUFT = registerBlockItem("filament_tuft", ReticulaBlocks.FILAMENT_TUFT);
		VESH_CRUST = registerBlockItem("vesh_crust", ReticulaBlocks.VESH_CRUST);
		VESH_STEM = registerBlockItem("vesh_stem", ReticulaBlocks.VESH_STEM);
		VESH_WOOD = registerBlockItem("vesh_wood", ReticulaBlocks.VESH_WOOD);
		STRIPPED_VESH_STEM = registerBlockItem("stripped_vesh_stem", ReticulaBlocks.STRIPPED_VESH_STEM);
		STRIPPED_VESH_WOOD = registerBlockItem("stripped_vesh_wood", ReticulaBlocks.STRIPPED_VESH_WOOD);
		VESH_PLANKS = registerBlockItem("vesh_planks", ReticulaBlocks.VESH_PLANKS);

		QUELL_CRAFTING_TABLE = registerBlockItem("quell_crafting_table", ReticulaBlocks.QUELL_CRAFTING_TABLE);
		QUELL_CHEST = registerBlockItem("quell_chest", ReticulaBlocks.QUELL_CHEST);
		QUELL_CARTOGRAPHY_TABLE = registerBlockItem("quell_cartography_table", ReticulaBlocks.QUELL_CARTOGRAPHY_TABLE);
		QUELL_FLETCHING_TABLE = registerBlockItem("quell_fletching_table", ReticulaBlocks.QUELL_FLETCHING_TABLE);
		QUELL_SMITHING_TABLE = registerBlockItem("quell_smithing_table", ReticulaBlocks.QUELL_SMITHING_TABLE);
		QUELL_LOOM = registerBlockItem("quell_loom", ReticulaBlocks.QUELL_LOOM);
		QUELL_LECTERN = registerBlockItem("quell_lectern", ReticulaBlocks.QUELL_LECTERN);
		QUELL_COMPOSTER = registerBlockItem("quell_composter", ReticulaBlocks.QUELL_COMPOSTER);
		QUELL_BARREL = registerItem("quell_barrel", p -> new BlockItem(ReticulaBlocks.QUELL_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
		QUELL_DOOR = registerItem("quell_door", p -> new DoubleHighBlockItem(ReticulaBlocks.QUELL_DOOR, p),
			new Item.Properties().useBlockDescriptionPrefix());
		QUELL_TRAPDOOR = registerBlockItem("quell_trapdoor", ReticulaBlocks.QUELL_TRAPDOOR);
		QUELL_SHUTTER = registerBlockItem("quell_shutter", ReticulaBlocks.QUELL_SHUTTER);
		QUELL_STAIRS = registerBlockItem("quell_stairs", ReticulaBlocks.QUELL_STAIRS);
		QUELL_SLAB = registerBlockItem("quell_slab", ReticulaBlocks.QUELL_SLAB);
		QUELL_VERTICAL_SLAB = registerBlockItem("quell_vertical_slab", ReticulaBlocks.QUELL_VERTICAL_SLAB);
		QUELL_FENCE = registerBlockItem("quell_fence", ReticulaBlocks.QUELL_FENCE);
		QUELL_FENCE_GATE = registerBlockItem("quell_fence_gate", ReticulaBlocks.QUELL_FENCE_GATE);
		QUELL_BUTTON = registerBlockItem("quell_button", ReticulaBlocks.QUELL_BUTTON);
		QUELL_PRESSURE_PLATE = registerBlockItem("quell_pressure_plate", ReticulaBlocks.QUELL_PRESSURE_PLATE);
		QUELL_WALL = registerBlockItem("quell_wall", ReticulaBlocks.QUELL_WALL);
		QUELL_CUTTING_BOARD = registerBlockItem("quell_cutting_board", ReticulaBlocks.QUELL_CUTTING_BOARD);
		QUELL_STEM_STAIRS = registerBlockItem("quell_stem_stairs", ReticulaBlocks.QUELL_STEM_STAIRS);
		QUELL_STEM_SLAB = registerBlockItem("quell_stem_slab", ReticulaBlocks.QUELL_STEM_SLAB);
		QUELL_STEM_WALL = registerBlockItem("quell_stem_wall", ReticulaBlocks.QUELL_STEM_WALL);
		STRIPPED_QUELL_STEM_STAIRS = registerBlockItem("stripped_quell_stem_stairs", ReticulaBlocks.STRIPPED_QUELL_STEM_STAIRS);
		STRIPPED_QUELL_STEM_SLAB = registerBlockItem("stripped_quell_stem_slab", ReticulaBlocks.STRIPPED_QUELL_STEM_SLAB);
		STRIPPED_QUELL_STEM_WALL = registerBlockItem("stripped_quell_stem_wall", ReticulaBlocks.STRIPPED_QUELL_STEM_WALL);
		QUELL_STUMP = registerBlockItem("quell_stump", ReticulaBlocks.QUELL_STUMP);
		STRIPPED_QUELL_STUMP = registerBlockItem("stripped_quell_stump", ReticulaBlocks.STRIPPED_QUELL_STUMP);

		THREN_CRAFTING_TABLE = registerBlockItem("thren_crafting_table", ReticulaBlocks.THREN_CRAFTING_TABLE);
		THREN_CHEST = registerBlockItem("thren_chest", ReticulaBlocks.THREN_CHEST);
		THREN_CARTOGRAPHY_TABLE = registerBlockItem("thren_cartography_table", ReticulaBlocks.THREN_CARTOGRAPHY_TABLE);
		THREN_FLETCHING_TABLE = registerBlockItem("thren_fletching_table", ReticulaBlocks.THREN_FLETCHING_TABLE);
		THREN_SMITHING_TABLE = registerBlockItem("thren_smithing_table", ReticulaBlocks.THREN_SMITHING_TABLE);
		THREN_LOOM = registerBlockItem("thren_loom", ReticulaBlocks.THREN_LOOM);
		THREN_LECTERN = registerBlockItem("thren_lectern", ReticulaBlocks.THREN_LECTERN);
		THREN_COMPOSTER = registerBlockItem("thren_composter", ReticulaBlocks.THREN_COMPOSTER);
		THREN_BARREL = registerItem("thren_barrel", p -> new BlockItem(ReticulaBlocks.THREN_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
		THREN_DOOR = registerItem("thren_door", p -> new DoubleHighBlockItem(ReticulaBlocks.THREN_DOOR, p),
			new Item.Properties().useBlockDescriptionPrefix());
		THREN_TRAPDOOR = registerBlockItem("thren_trapdoor", ReticulaBlocks.THREN_TRAPDOOR);
		THREN_SHUTTER = registerBlockItem("thren_shutter", ReticulaBlocks.THREN_SHUTTER);
		THREN_STAIRS = registerBlockItem("thren_stairs", ReticulaBlocks.THREN_STAIRS);
		THREN_SLAB = registerBlockItem("thren_slab", ReticulaBlocks.THREN_SLAB);
		THREN_VERTICAL_SLAB = registerBlockItem("thren_vertical_slab", ReticulaBlocks.THREN_VERTICAL_SLAB);
		THREN_FENCE = registerBlockItem("thren_fence", ReticulaBlocks.THREN_FENCE);
		THREN_FENCE_GATE = registerBlockItem("thren_fence_gate", ReticulaBlocks.THREN_FENCE_GATE);
		THREN_BUTTON = registerBlockItem("thren_button", ReticulaBlocks.THREN_BUTTON);
		THREN_PRESSURE_PLATE = registerBlockItem("thren_pressure_plate", ReticulaBlocks.THREN_PRESSURE_PLATE);
		THREN_WALL = registerBlockItem("thren_wall", ReticulaBlocks.THREN_WALL);
		THREN_CUTTING_BOARD = registerBlockItem("thren_cutting_board", ReticulaBlocks.THREN_CUTTING_BOARD);
		THREN_STALK_STAIRS = registerBlockItem("thren_stalk_stairs", ReticulaBlocks.THREN_STALK_STAIRS);
		THREN_STALK_SLAB = registerBlockItem("thren_stalk_slab", ReticulaBlocks.THREN_STALK_SLAB);
		THREN_STALK_WALL = registerBlockItem("thren_stalk_wall", ReticulaBlocks.THREN_STALK_WALL);
		STRIPPED_THREN_STALK_STAIRS = registerBlockItem("stripped_thren_stalk_stairs", ReticulaBlocks.STRIPPED_THREN_STALK_STAIRS);
		STRIPPED_THREN_STALK_SLAB = registerBlockItem("stripped_thren_stalk_slab", ReticulaBlocks.STRIPPED_THREN_STALK_SLAB);
		STRIPPED_THREN_STALK_WALL = registerBlockItem("stripped_thren_stalk_wall", ReticulaBlocks.STRIPPED_THREN_STALK_WALL);
		THREN_STUMP = registerBlockItem("thren_stump", ReticulaBlocks.THREN_STUMP);
		STRIPPED_THREN_STUMP = registerBlockItem("stripped_thren_stump", ReticulaBlocks.STRIPPED_THREN_STUMP);

		VESH_CRAFTING_TABLE = registerBlockItem("vesh_crafting_table", ReticulaBlocks.VESH_CRAFTING_TABLE);
		VESH_CHEST = registerBlockItem("vesh_chest", ReticulaBlocks.VESH_CHEST);
		VESH_CARTOGRAPHY_TABLE = registerBlockItem("vesh_cartography_table", ReticulaBlocks.VESH_CARTOGRAPHY_TABLE);
		VESH_FLETCHING_TABLE = registerBlockItem("vesh_fletching_table", ReticulaBlocks.VESH_FLETCHING_TABLE);
		VESH_SMITHING_TABLE = registerBlockItem("vesh_smithing_table", ReticulaBlocks.VESH_SMITHING_TABLE);
		VESH_LOOM = registerBlockItem("vesh_loom", ReticulaBlocks.VESH_LOOM);
		VESH_LECTERN = registerBlockItem("vesh_lectern", ReticulaBlocks.VESH_LECTERN);
		VESH_COMPOSTER = registerBlockItem("vesh_composter", ReticulaBlocks.VESH_COMPOSTER);
		VESH_BARREL = registerItem("vesh_barrel", p -> new BlockItem(ReticulaBlocks.VESH_BARREL, p),
			new Item.Properties().useBlockDescriptionPrefix().component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
		VESH_DOOR = registerItem("vesh_door", p -> new DoubleHighBlockItem(ReticulaBlocks.VESH_DOOR, p),
			new Item.Properties().useBlockDescriptionPrefix());
		VESH_TRAPDOOR = registerBlockItem("vesh_trapdoor", ReticulaBlocks.VESH_TRAPDOOR);
		VESH_SHUTTER = registerBlockItem("vesh_shutter", ReticulaBlocks.VESH_SHUTTER);
		VESH_STAIRS = registerBlockItem("vesh_stairs", ReticulaBlocks.VESH_STAIRS);
		VESH_SLAB = registerBlockItem("vesh_slab", ReticulaBlocks.VESH_SLAB);
		VESH_VERTICAL_SLAB = registerBlockItem("vesh_vertical_slab", ReticulaBlocks.VESH_VERTICAL_SLAB);
		VESH_FENCE = registerBlockItem("vesh_fence", ReticulaBlocks.VESH_FENCE);
		VESH_FENCE_GATE = registerBlockItem("vesh_fence_gate", ReticulaBlocks.VESH_FENCE_GATE);
		VESH_BUTTON = registerBlockItem("vesh_button", ReticulaBlocks.VESH_BUTTON);
		VESH_PRESSURE_PLATE = registerBlockItem("vesh_pressure_plate", ReticulaBlocks.VESH_PRESSURE_PLATE);
		VESH_WALL = registerBlockItem("vesh_wall", ReticulaBlocks.VESH_WALL);
		VESH_CUTTING_BOARD = registerBlockItem("vesh_cutting_board", ReticulaBlocks.VESH_CUTTING_BOARD);
		VESH_STEM_STAIRS = registerBlockItem("vesh_stem_stairs", ReticulaBlocks.VESH_STEM_STAIRS);
		VESH_STEM_SLAB = registerBlockItem("vesh_stem_slab", ReticulaBlocks.VESH_STEM_SLAB);
		VESH_STEM_WALL = registerBlockItem("vesh_stem_wall", ReticulaBlocks.VESH_STEM_WALL);
		STRIPPED_VESH_STEM_STAIRS = registerBlockItem("stripped_vesh_stem_stairs", ReticulaBlocks.STRIPPED_VESH_STEM_STAIRS);
		STRIPPED_VESH_STEM_SLAB = registerBlockItem("stripped_vesh_stem_slab", ReticulaBlocks.STRIPPED_VESH_STEM_SLAB);
		STRIPPED_VESH_STEM_WALL = registerBlockItem("stripped_vesh_stem_wall", ReticulaBlocks.STRIPPED_VESH_STEM_WALL);
		VESH_STUMP = registerBlockItem("vesh_stump", ReticulaBlocks.VESH_STUMP);
		STRIPPED_VESH_STUMP = registerBlockItem("stripped_vesh_stump", ReticulaBlocks.STRIPPED_VESH_STUMP);
		BLINKPOD = registerBlockItem("blinkpod", ReticulaBlocks.BLINKPOD);
		VESH_TENDRIL = registerBlockItem("vesh_tendril", ReticulaBlocks.VESH_TENDRIL);
		COIL_SPROUT = registerBlockItem("coil_sprout", ReticulaBlocks.COIL_SPROUT);
		MAPLE_DOOR = registerItem("maple_door", p -> new DoubleHighBlockItem(ReticulaBlocks.MAPLE_DOOR, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE));
		MAPLE_TRAPDOOR = registerItem("maple_trapdoor", p -> new BlockItem(ReticulaBlocks.MAPLE_TRAPDOOR, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MAPLE_SHUTTER = registerItem("maple_shutter", p -> new BlockItem(ReticulaBlocks.MAPLE_SHUTTER, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MAPLE_STAIRS = registerItem("maple_stairs", p -> new BlockItem(ReticulaBlocks.MAPLE_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MAPLE_SLAB = registerItem("maple_slab", p -> new BlockItem(ReticulaBlocks.MAPLE_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		MAPLE_VERTICAL_SLAB = registerItem("maple_vertical_slab", p -> new BlockItem(ReticulaBlocks.MAPLE_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		MAPLE_FENCE = registerItem("maple_fence", p -> new BlockItem(ReticulaBlocks.MAPLE_FENCE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MAPLE_FENCE_GATE = registerItem("maple_fence_gate", p -> new BlockItem(ReticulaBlocks.MAPLE_FENCE_GATE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MAPLE_BUTTON = registerItem("maple_button", p -> new BlockItem(ReticulaBlocks.MAPLE_BUTTON, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL));
		MAPLE_PRESSURE_PLATE = registerItem("maple_pressure_plate", p -> new BlockItem(ReticulaBlocks.MAPLE_PRESSURE_PLATE, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		STOVE = registerBlockItem("stove", ReticulaBlocks.STOVE);
		OAK_CUTTING_BOARD = registerItem("oak_cutting_board", p -> new BlockItem(ReticulaBlocks.OAK_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		SPRUCE_CUTTING_BOARD = registerItem("spruce_cutting_board", p -> new BlockItem(ReticulaBlocks.SPRUCE_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		BIRCH_CUTTING_BOARD = registerItem("birch_cutting_board", p -> new BlockItem(ReticulaBlocks.BIRCH_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		JUNGLE_CUTTING_BOARD = registerItem("jungle_cutting_board", p -> new BlockItem(ReticulaBlocks.JUNGLE_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		ACACIA_CUTTING_BOARD = registerItem("acacia_cutting_board", p -> new BlockItem(ReticulaBlocks.ACACIA_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		CHERRY_CUTTING_BOARD = registerItem("cherry_cutting_board", p -> new BlockItem(ReticulaBlocks.CHERRY_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		DARK_OAK_CUTTING_BOARD = registerItem("dark_oak_cutting_board", p -> new BlockItem(ReticulaBlocks.DARK_OAK_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		PALE_OAK_CUTTING_BOARD = registerItem("pale_oak_cutting_board", p -> new BlockItem(ReticulaBlocks.PALE_OAK_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		MANGROVE_CUTTING_BOARD = registerItem("mangrove_cutting_board", p -> new BlockItem(ReticulaBlocks.MANGROVE_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		POPLAR_CUTTING_BOARD = registerItem("poplar_cutting_board", p -> new BlockItem(ReticulaBlocks.POPLAR_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		BAMBOO_CUTTING_BOARD = registerItem("bamboo_cutting_board", p -> new BlockItem(ReticulaBlocks.BAMBOO_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		CRIMSON_CUTTING_BOARD = registerBlockItem("crimson_cutting_board", ReticulaBlocks.CRIMSON_CUTTING_BOARD);
		WARPED_CUTTING_BOARD = registerBlockItem("warped_cutting_board", ReticulaBlocks.WARPED_CUTTING_BOARD);
		HARDWOOD_CUTTING_BOARD = registerItem("hardwood_cutting_board", p -> new BlockItem(ReticulaBlocks.HARDWOOD_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		SOFTWOOD_CUTTING_BOARD = registerItem("softwood_cutting_board", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		MAPLE_CUTTING_BOARD = registerItem("maple_cutting_board", p -> new BlockItem(ReticulaBlocks.MAPLE_CUTTING_BOARD, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_SMALL));
		RAW_COB = registerBlockItem("raw_cob", ReticulaBlocks.RAW_COB);
		COB = registerBlockItem("cob", ReticulaBlocks.COB);
		COB_BRICKS = registerBlockItem("cob_bricks", ReticulaBlocks.COB_BRICKS);
		CLAY_GRAVEL = registerBlockItem("clay_gravel", ReticulaBlocks.CLAY_GRAVEL);
		CLAY_FURNACE = registerBlockItem("clay_furnace", ReticulaBlocks.CLAY_FURNACE);
		CORE_BURNER = registerBlockItem("core_burner", ReticulaBlocks.CORE_BURNER);
		TOOL_BENCH = registerBlockItem("tool_bench", ReticulaBlocks.TOOL_BENCH);
		// The assembly anvil became part of the tool bench on 2026-12-29.
		BuiltInRegistries.ITEM.addAlias(Reticula.id("assembly_anvil"), Reticula.id("tool_bench"));
		CRAFTING_BENCH = registerBlockItem("crafting_bench", ReticulaBlocks.CRAFTING_BENCH);
		SAWMILL = registerBlockItem("sawmill", ReticulaBlocks.SAWMILL);
		ENCHANTING_INFUSER = registerBlockItem("enchanting_infuser", ReticulaBlocks.ENCHANTING_INFUSER);
		BRICK_FURNACE = registerBlockItem("brick_furnace", ReticulaBlocks.BRICK_FURNACE);
		BRICK_DRAIN = registerBlockItem("brick_drain", ReticulaBlocks.BRICK_DRAIN);
		BRICK_HEATER = registerBlockItem("brick_heater", ReticulaBlocks.BRICK_HEATER);
		MUD_BRICK_FURNACE = registerBlockItem("mud_brick_furnace", ReticulaBlocks.MUD_BRICK_FURNACE);
		MUD_BRICK_DRAIN = registerBlockItem("mud_brick_drain", ReticulaBlocks.MUD_BRICK_DRAIN);
		MUD_BRICK_HEATER = registerBlockItem("mud_brick_heater", ReticulaBlocks.MUD_BRICK_HEATER);
		FIRECLAY_BRICKS = registerBlockItem("fireclay_bricks", ReticulaBlocks.FIRECLAY_BRICKS);
		FIRECLAY_SMELTER = registerBlockItem("fireclay_smelter", ReticulaBlocks.FIRECLAY_SMELTER);
		FIRECLAY_DRAIN = registerBlockItem("fireclay_drain", ReticulaBlocks.FIRECLAY_DRAIN);
		FIRECLAY_FUEL_TANK = registerBlockItem("fireclay_fuel_tank", ReticulaBlocks.FIRECLAY_FUEL_TANK);
		CINDER_BRICKS = registerBlockItem("cinder_bricks", ReticulaBlocks.CINDER_BRICKS);
		CINDER_SMELTER = registerBlockItem("cinder_smelter", ReticulaBlocks.CINDER_SMELTER);
		CINDER_DRAIN = registerBlockItem("cinder_drain", ReticulaBlocks.CINDER_DRAIN);
		CINDER_FUEL_TANK = registerBlockItem("cinder_fuel_tank", ReticulaBlocks.CINDER_FUEL_TANK);
		COPPER_FLUID_TANK = registerItem("copper_fluid_tank", p -> new FluidTankItem(ReticulaBlocks.COPPER_FLUID_TANK, p), new Item.Properties().useBlockDescriptionPrefix());
		XP_TANK = registerBlockItem("xp_tank", ReticulaBlocks.XP_TANK);
		XP_BOTTLE = registerItem("xp_bottle", Item::new, new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE)
				.component(ReticulaDataComponents.STORED_EXPERIENCE, StoredExperience.ofLevels(1)).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK));
		CASTING_TABLE = registerBlockItem("casting_table", ReticulaBlocks.CASTING_TABLE);
		CASTING_BASIN = registerBlockItem("casting_basin", ReticulaBlocks.CASTING_BASIN);
		FAUCET = registerBlockItem("faucet", ReticulaBlocks.FAUCET);
		CASTING_CHANNEL = registerBlockItem("casting_channel", ReticulaBlocks.CASTING_CHANNEL);
		VOID_BRINE_BUCKET = registerItem("void_brine_bucket", p -> new BucketItem(ReticulaFluids.VOID_BRINE, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_COPPER_BUCKET = registerItem("molten_copper_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_COPPER, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_GOLD_BUCKET = registerItem("molten_gold_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_GOLD, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_IRON_BUCKET = registerItem("molten_iron_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_IRON, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_DEBRIS_BUCKET = registerItem("molten_debris_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_DEBRIS, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_NETHERITE_BUCKET = registerItem("molten_netherite_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_NETHERITE, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_STEEL_BUCKET = registerItem("molten_steel_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_STEEL, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		MOLTEN_GLASS_BUCKET = registerItem("molten_glass_bucket", p -> new MoltenMetalBucketItem(ReticulaFluids.MOLTEN_GLASS, p),
				new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		CAMPFIRE_KINDLING = registerItem("campfire_kindling", p -> new BlockItem(ReticulaBlocks.CAMPFIRE_KINDLING, p),
				new Item.Properties().useBlockDescriptionPrefix().durability(CampfireKindlingBlock.DURABILITY));
		CRANK_RECORD_PLAYER = registerBlockItem("crank_record_player", ReticulaBlocks.CRANK_RECORD_PLAYER);
		PLACER = registerBlockItem("placer", ReticulaBlocks.PLACER);
		COPPER_WIRE = registerBlockItem("copper_wire", ReticulaBlocks.COPPER_WIRE);
		EXPOSED_COPPER_WIRE = registerBlockItem("exposed_copper_wire", ReticulaBlocks.EXPOSED_COPPER_WIRE);
		WEATHERED_COPPER_WIRE = registerBlockItem("weathered_copper_wire", ReticulaBlocks.WEATHERED_COPPER_WIRE);
		OXIDIZED_COPPER_WIRE = registerBlockItem("oxidized_copper_wire", ReticulaBlocks.OXIDIZED_COPPER_WIRE);
		WAXED_COPPER_WIRE = registerBlockItem("waxed_copper_wire", ReticulaBlocks.WAXED_COPPER_WIRE);
		WAXED_EXPOSED_COPPER_WIRE = registerBlockItem("waxed_exposed_copper_wire", ReticulaBlocks.WAXED_EXPOSED_COPPER_WIRE);
		WAXED_WEATHERED_COPPER_WIRE = registerBlockItem("waxed_weathered_copper_wire", ReticulaBlocks.WAXED_WEATHERED_COPPER_WIRE);
		WAXED_OXIDIZED_COPPER_WIRE = registerBlockItem("waxed_oxidized_copper_wire", ReticulaBlocks.WAXED_OXIDIZED_COPPER_WIRE);
		CHAIR = registerBlockItem("chair", ReticulaBlocks.CHAIR);
		TALL_CHAIR = registerBlockItem("tall_chair", ReticulaBlocks.TALL_CHAIR);

		OAK_VERTICAL_SLAB = registerItem("oak_vertical_slab", p -> new BlockItem(ReticulaBlocks.OAK_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		SPRUCE_VERTICAL_SLAB = registerItem("spruce_vertical_slab", p -> new BlockItem(ReticulaBlocks.SPRUCE_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		BIRCH_VERTICAL_SLAB = registerItem("birch_vertical_slab", p -> new BlockItem(ReticulaBlocks.BIRCH_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		JUNGLE_VERTICAL_SLAB = registerItem("jungle_vertical_slab", p -> new BlockItem(ReticulaBlocks.JUNGLE_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		ACACIA_VERTICAL_SLAB = registerItem("acacia_vertical_slab", p -> new BlockItem(ReticulaBlocks.ACACIA_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		DARK_OAK_VERTICAL_SLAB = registerItem("dark_oak_vertical_slab", p -> new BlockItem(ReticulaBlocks.DARK_OAK_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		MANGROVE_VERTICAL_SLAB = registerItem("mangrove_vertical_slab", p -> new BlockItem(ReticulaBlocks.MANGROVE_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		CHERRY_VERTICAL_SLAB = registerItem("cherry_vertical_slab", p -> new BlockItem(ReticulaBlocks.CHERRY_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		PALE_OAK_VERTICAL_SLAB = registerItem("pale_oak_vertical_slab", p -> new BlockItem(ReticulaBlocks.PALE_OAK_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		POPLAR_VERTICAL_SLAB = registerItem("poplar_vertical_slab", p -> new BlockItem(ReticulaBlocks.POPLAR_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		BAMBOO_VERTICAL_SLAB = registerItem("bamboo_vertical_slab", p -> new BlockItem(ReticulaBlocks.BAMBOO_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		BAMBOO_MOSAIC_VERTICAL_SLAB = registerItem("bamboo_mosaic_vertical_slab", p -> new BlockItem(ReticulaBlocks.BAMBOO_MOSAIC_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		CRIMSON_VERTICAL_SLAB = registerBlockItem("crimson_vertical_slab", ReticulaBlocks.CRIMSON_VERTICAL_SLAB);
		WARPED_VERTICAL_SLAB = registerBlockItem("warped_vertical_slab", ReticulaBlocks.WARPED_VERTICAL_SLAB);
		STONE_VERTICAL_SLAB = registerBlockItem("stone_vertical_slab", ReticulaBlocks.STONE_VERTICAL_SLAB);
		COBBLESTONE_VERTICAL_SLAB = registerBlockItem("cobblestone_vertical_slab", ReticulaBlocks.COBBLESTONE_VERTICAL_SLAB);
		MOSSY_COBBLESTONE_VERTICAL_SLAB = registerBlockItem("mossy_cobblestone_vertical_slab", ReticulaBlocks.MOSSY_COBBLESTONE_VERTICAL_SLAB);
		SMOOTH_STONE_VERTICAL_SLAB = registerBlockItem("smooth_stone_vertical_slab", ReticulaBlocks.SMOOTH_STONE_VERTICAL_SLAB);
		STONE_BRICK_VERTICAL_SLAB = registerBlockItem("stone_brick_vertical_slab", ReticulaBlocks.STONE_BRICK_VERTICAL_SLAB);
		MOSSY_STONE_BRICK_VERTICAL_SLAB = registerBlockItem("mossy_stone_brick_vertical_slab", ReticulaBlocks.MOSSY_STONE_BRICK_VERTICAL_SLAB);
		GRANITE_VERTICAL_SLAB = registerBlockItem("granite_vertical_slab", ReticulaBlocks.GRANITE_VERTICAL_SLAB);
		POLISHED_GRANITE_VERTICAL_SLAB = registerBlockItem("polished_granite_vertical_slab", ReticulaBlocks.POLISHED_GRANITE_VERTICAL_SLAB);
		DIORITE_VERTICAL_SLAB = registerBlockItem("diorite_vertical_slab", ReticulaBlocks.DIORITE_VERTICAL_SLAB);
		POLISHED_DIORITE_VERTICAL_SLAB = registerBlockItem("polished_diorite_vertical_slab", ReticulaBlocks.POLISHED_DIORITE_VERTICAL_SLAB);
		ANDESITE_VERTICAL_SLAB = registerBlockItem("andesite_vertical_slab", ReticulaBlocks.ANDESITE_VERTICAL_SLAB);
		POLISHED_ANDESITE_VERTICAL_SLAB = registerBlockItem("polished_andesite_vertical_slab", ReticulaBlocks.POLISHED_ANDESITE_VERTICAL_SLAB);
		COBBLED_DEEPSLATE_VERTICAL_SLAB = registerBlockItem("cobbled_deepslate_vertical_slab", ReticulaBlocks.COBBLED_DEEPSLATE_VERTICAL_SLAB);
		POLISHED_DEEPSLATE_VERTICAL_SLAB = registerBlockItem("polished_deepslate_vertical_slab", ReticulaBlocks.POLISHED_DEEPSLATE_VERTICAL_SLAB);
		DEEPSLATE_BRICK_VERTICAL_SLAB = registerBlockItem("deepslate_brick_vertical_slab", ReticulaBlocks.DEEPSLATE_BRICK_VERTICAL_SLAB);
		DEEPSLATE_TILE_VERTICAL_SLAB = registerBlockItem("deepslate_tile_vertical_slab", ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB);
		TUFF_VERTICAL_SLAB = registerBlockItem("tuff_vertical_slab", ReticulaBlocks.TUFF_VERTICAL_SLAB);
		POLISHED_TUFF_VERTICAL_SLAB = registerBlockItem("polished_tuff_vertical_slab", ReticulaBlocks.POLISHED_TUFF_VERTICAL_SLAB);
		TUFF_BRICK_VERTICAL_SLAB = registerBlockItem("tuff_brick_vertical_slab", ReticulaBlocks.TUFF_BRICK_VERTICAL_SLAB);
		BRICK_VERTICAL_SLAB = registerBlockItem("brick_vertical_slab", ReticulaBlocks.BRICK_VERTICAL_SLAB);
		MUD_BRICK_VERTICAL_SLAB = registerBlockItem("mud_brick_vertical_slab", ReticulaBlocks.MUD_BRICK_VERTICAL_SLAB);
		RESIN_BRICK_VERTICAL_SLAB = registerBlockItem("resin_brick_vertical_slab", ReticulaBlocks.RESIN_BRICK_VERTICAL_SLAB);
		SANDSTONE_VERTICAL_SLAB = registerBlockItem("sandstone_vertical_slab", ReticulaBlocks.SANDSTONE_VERTICAL_SLAB);
		SMOOTH_SANDSTONE_VERTICAL_SLAB = registerBlockItem("smooth_sandstone_vertical_slab", ReticulaBlocks.SMOOTH_SANDSTONE_VERTICAL_SLAB);
		CUT_SANDSTONE_VERTICAL_SLAB = registerBlockItem("cut_sandstone_vertical_slab", ReticulaBlocks.CUT_SANDSTONE_VERTICAL_SLAB);
		RED_SANDSTONE_VERTICAL_SLAB = registerBlockItem("red_sandstone_vertical_slab", ReticulaBlocks.RED_SANDSTONE_VERTICAL_SLAB);
		SMOOTH_RED_SANDSTONE_VERTICAL_SLAB = registerBlockItem("smooth_red_sandstone_vertical_slab", ReticulaBlocks.SMOOTH_RED_SANDSTONE_VERTICAL_SLAB);
		CUT_RED_SANDSTONE_VERTICAL_SLAB = registerBlockItem("cut_red_sandstone_vertical_slab", ReticulaBlocks.CUT_RED_SANDSTONE_VERTICAL_SLAB);
		CINNABAR_VERTICAL_SLAB = registerBlockItem("cinnabar_vertical_slab", ReticulaBlocks.CINNABAR_VERTICAL_SLAB);
		POLISHED_CINNABAR_VERTICAL_SLAB = registerBlockItem("polished_cinnabar_vertical_slab", ReticulaBlocks.POLISHED_CINNABAR_VERTICAL_SLAB);
		CINNABAR_BRICK_VERTICAL_SLAB = registerBlockItem("cinnabar_brick_vertical_slab", ReticulaBlocks.CINNABAR_BRICK_VERTICAL_SLAB);
		SULFUR_VERTICAL_SLAB = registerBlockItem("sulfur_vertical_slab", ReticulaBlocks.SULFUR_VERTICAL_SLAB);
		POLISHED_SULFUR_VERTICAL_SLAB = registerBlockItem("polished_sulfur_vertical_slab", ReticulaBlocks.POLISHED_SULFUR_VERTICAL_SLAB);
		SULFUR_BRICK_VERTICAL_SLAB = registerBlockItem("sulfur_brick_vertical_slab", ReticulaBlocks.SULFUR_BRICK_VERTICAL_SLAB);
		PRISMARINE_VERTICAL_SLAB = registerBlockItem("prismarine_vertical_slab", ReticulaBlocks.PRISMARINE_VERTICAL_SLAB);
		PRISMARINE_BRICK_VERTICAL_SLAB = registerBlockItem("prismarine_brick_vertical_slab", ReticulaBlocks.PRISMARINE_BRICK_VERTICAL_SLAB);
		DARK_PRISMARINE_VERTICAL_SLAB = registerBlockItem("dark_prismarine_vertical_slab", ReticulaBlocks.DARK_PRISMARINE_VERTICAL_SLAB);
		NETHER_BRICK_VERTICAL_SLAB = registerBlockItem("nether_brick_vertical_slab", ReticulaBlocks.NETHER_BRICK_VERTICAL_SLAB);
		RED_NETHER_BRICK_VERTICAL_SLAB = registerBlockItem("red_nether_brick_vertical_slab", ReticulaBlocks.RED_NETHER_BRICK_VERTICAL_SLAB);
		BLACKSTONE_VERTICAL_SLAB = registerBlockItem("blackstone_vertical_slab", ReticulaBlocks.BLACKSTONE_VERTICAL_SLAB);
		POLISHED_BLACKSTONE_VERTICAL_SLAB = registerBlockItem("polished_blackstone_vertical_slab", ReticulaBlocks.POLISHED_BLACKSTONE_VERTICAL_SLAB);
		POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB = registerBlockItem("polished_blackstone_brick_vertical_slab", ReticulaBlocks.POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB);
		END_STONE_BRICK_VERTICAL_SLAB = registerBlockItem("end_stone_brick_vertical_slab", ReticulaBlocks.END_STONE_BRICK_VERTICAL_SLAB);
		PURPUR_VERTICAL_SLAB = registerBlockItem("purpur_vertical_slab", ReticulaBlocks.PURPUR_VERTICAL_SLAB);
		QUARTZ_VERTICAL_SLAB = registerBlockItem("quartz_vertical_slab", ReticulaBlocks.QUARTZ_VERTICAL_SLAB);
		SMOOTH_QUARTZ_VERTICAL_SLAB = registerBlockItem("smooth_quartz_vertical_slab", ReticulaBlocks.SMOOTH_QUARTZ_VERTICAL_SLAB);
		CUT_COPPER_VERTICAL_SLAB = registerBlockItem("cut_copper_vertical_slab", ReticulaBlocks.CUT_COPPER_VERTICAL_SLAB);
		EXPOSED_CUT_COPPER_VERTICAL_SLAB = registerBlockItem("exposed_cut_copper_vertical_slab", ReticulaBlocks.EXPOSED_CUT_COPPER_VERTICAL_SLAB);
		WEATHERED_CUT_COPPER_VERTICAL_SLAB = registerBlockItem("weathered_cut_copper_vertical_slab", ReticulaBlocks.WEATHERED_CUT_COPPER_VERTICAL_SLAB);
		OXIDIZED_CUT_COPPER_VERTICAL_SLAB = registerBlockItem("oxidized_cut_copper_vertical_slab", ReticulaBlocks.OXIDIZED_CUT_COPPER_VERTICAL_SLAB);
		WAXED_CUT_COPPER_VERTICAL_SLAB = registerBlockItem("waxed_cut_copper_vertical_slab", ReticulaBlocks.WAXED_CUT_COPPER_VERTICAL_SLAB);
		WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB = registerBlockItem("waxed_exposed_cut_copper_vertical_slab", ReticulaBlocks.WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB);
		WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB = registerBlockItem("waxed_weathered_cut_copper_vertical_slab", ReticulaBlocks.WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB);
		WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB = registerBlockItem("waxed_oxidized_cut_copper_vertical_slab", ReticulaBlocks.WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB);
		WHITE_WOOL_VERTICAL_SLAB = registerItem("white_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.WHITE_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		ORANGE_WOOL_VERTICAL_SLAB = registerItem("orange_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.ORANGE_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		MAGENTA_WOOL_VERTICAL_SLAB = registerItem("magenta_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.MAGENTA_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		LIGHT_BLUE_WOOL_VERTICAL_SLAB = registerItem("light_blue_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.LIGHT_BLUE_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		YELLOW_WOOL_VERTICAL_SLAB = registerItem("yellow_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.YELLOW_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		LIME_WOOL_VERTICAL_SLAB = registerItem("lime_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.LIME_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		PINK_WOOL_VERTICAL_SLAB = registerItem("pink_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.PINK_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		GRAY_WOOL_VERTICAL_SLAB = registerItem("gray_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.GRAY_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		LIGHT_GRAY_WOOL_VERTICAL_SLAB = registerItem("light_gray_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.LIGHT_GRAY_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		CYAN_WOOL_VERTICAL_SLAB = registerItem("cyan_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.CYAN_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		PURPLE_WOOL_VERTICAL_SLAB = registerItem("purple_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.PURPLE_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		BLUE_WOOL_VERTICAL_SLAB = registerItem("blue_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.BLUE_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		BROWN_WOOL_VERTICAL_SLAB = registerItem("brown_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.BROWN_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		GREEN_WOOL_VERTICAL_SLAB = registerItem("green_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.GREEN_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		RED_WOOL_VERTICAL_SLAB = registerItem("red_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.RED_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		BLACK_WOOL_VERTICAL_SLAB = registerItem("black_wool_vertical_slab", p -> new BlockItem(ReticulaBlocks.BLACK_WOOL_VERTICAL_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOL_SLABS));
		WHITE_CONCRETE_VERTICAL_SLAB = registerBlockItem("white_concrete_vertical_slab", ReticulaBlocks.WHITE_CONCRETE_VERTICAL_SLAB);
		ORANGE_CONCRETE_VERTICAL_SLAB = registerBlockItem("orange_concrete_vertical_slab", ReticulaBlocks.ORANGE_CONCRETE_VERTICAL_SLAB);
		MAGENTA_CONCRETE_VERTICAL_SLAB = registerBlockItem("magenta_concrete_vertical_slab", ReticulaBlocks.MAGENTA_CONCRETE_VERTICAL_SLAB);
		LIGHT_BLUE_CONCRETE_VERTICAL_SLAB = registerBlockItem("light_blue_concrete_vertical_slab", ReticulaBlocks.LIGHT_BLUE_CONCRETE_VERTICAL_SLAB);
		YELLOW_CONCRETE_VERTICAL_SLAB = registerBlockItem("yellow_concrete_vertical_slab", ReticulaBlocks.YELLOW_CONCRETE_VERTICAL_SLAB);
		LIME_CONCRETE_VERTICAL_SLAB = registerBlockItem("lime_concrete_vertical_slab", ReticulaBlocks.LIME_CONCRETE_VERTICAL_SLAB);
		PINK_CONCRETE_VERTICAL_SLAB = registerBlockItem("pink_concrete_vertical_slab", ReticulaBlocks.PINK_CONCRETE_VERTICAL_SLAB);
		GRAY_CONCRETE_VERTICAL_SLAB = registerBlockItem("gray_concrete_vertical_slab", ReticulaBlocks.GRAY_CONCRETE_VERTICAL_SLAB);
		LIGHT_GRAY_CONCRETE_VERTICAL_SLAB = registerBlockItem("light_gray_concrete_vertical_slab", ReticulaBlocks.LIGHT_GRAY_CONCRETE_VERTICAL_SLAB);
		CYAN_CONCRETE_VERTICAL_SLAB = registerBlockItem("cyan_concrete_vertical_slab", ReticulaBlocks.CYAN_CONCRETE_VERTICAL_SLAB);
		PURPLE_CONCRETE_VERTICAL_SLAB = registerBlockItem("purple_concrete_vertical_slab", ReticulaBlocks.PURPLE_CONCRETE_VERTICAL_SLAB);
		BLUE_CONCRETE_VERTICAL_SLAB = registerBlockItem("blue_concrete_vertical_slab", ReticulaBlocks.BLUE_CONCRETE_VERTICAL_SLAB);
		BROWN_CONCRETE_VERTICAL_SLAB = registerBlockItem("brown_concrete_vertical_slab", ReticulaBlocks.BROWN_CONCRETE_VERTICAL_SLAB);
		GREEN_CONCRETE_VERTICAL_SLAB = registerBlockItem("green_concrete_vertical_slab", ReticulaBlocks.GREEN_CONCRETE_VERTICAL_SLAB);
		RED_CONCRETE_VERTICAL_SLAB = registerBlockItem("red_concrete_vertical_slab", ReticulaBlocks.RED_CONCRETE_VERTICAL_SLAB);
		BLACK_CONCRETE_VERTICAL_SLAB = registerBlockItem("black_concrete_vertical_slab", ReticulaBlocks.BLACK_CONCRETE_VERTICAL_SLAB);

		OAK_LOG_STAIRS = registerItem("oak_log_stairs", p -> new BlockItem(ReticulaBlocks.OAK_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		OAK_LOG_SLAB = registerItem("oak_log_slab", p -> new BlockItem(ReticulaBlocks.OAK_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		OAK_LOG_WALL = registerItem("oak_log_wall", p -> new BlockItem(ReticulaBlocks.OAK_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_OAK_LOG_STAIRS = registerItem("stripped_oak_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_OAK_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_OAK_LOG_SLAB = registerItem("stripped_oak_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_OAK_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_OAK_LOG_WALL = registerItem("stripped_oak_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_OAK_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		OAK_WALL = registerItem("oak_wall", p -> new BlockItem(ReticulaBlocks.OAK_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		SPRUCE_LOG_STAIRS = registerItem("spruce_log_stairs", p -> new BlockItem(ReticulaBlocks.SPRUCE_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SPRUCE_LOG_SLAB = registerItem("spruce_log_slab", p -> new BlockItem(ReticulaBlocks.SPRUCE_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		SPRUCE_LOG_WALL = registerItem("spruce_log_wall", p -> new BlockItem(ReticulaBlocks.SPRUCE_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_SPRUCE_LOG_STAIRS = registerItem("stripped_spruce_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_SPRUCE_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_SPRUCE_LOG_SLAB = registerItem("stripped_spruce_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_SPRUCE_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_SPRUCE_LOG_WALL = registerItem("stripped_spruce_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_SPRUCE_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SPRUCE_WALL = registerItem("spruce_wall", p -> new BlockItem(ReticulaBlocks.SPRUCE_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		BIRCH_LOG_STAIRS = registerItem("birch_log_stairs", p -> new BlockItem(ReticulaBlocks.BIRCH_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_LOG_SLAB = registerItem("birch_log_slab", p -> new BlockItem(ReticulaBlocks.BIRCH_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		BIRCH_LOG_WALL = registerItem("birch_log_wall", p -> new BlockItem(ReticulaBlocks.BIRCH_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_BIRCH_LOG_STAIRS = registerItem("stripped_birch_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_BIRCH_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_BIRCH_LOG_SLAB = registerItem("stripped_birch_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_BIRCH_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_BIRCH_LOG_WALL = registerItem("stripped_birch_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_BIRCH_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_WALL = registerItem("birch_wall", p -> new BlockItem(ReticulaBlocks.BIRCH_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		JUNGLE_LOG_STAIRS = registerItem("jungle_log_stairs", p -> new BlockItem(ReticulaBlocks.JUNGLE_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_LOG_SLAB = registerItem("jungle_log_slab", p -> new BlockItem(ReticulaBlocks.JUNGLE_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		JUNGLE_LOG_WALL = registerItem("jungle_log_wall", p -> new BlockItem(ReticulaBlocks.JUNGLE_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_JUNGLE_LOG_STAIRS = registerItem("stripped_jungle_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_JUNGLE_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_JUNGLE_LOG_SLAB = registerItem("stripped_jungle_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_JUNGLE_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_JUNGLE_LOG_WALL = registerItem("stripped_jungle_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_JUNGLE_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_WALL = registerItem("jungle_wall", p -> new BlockItem(ReticulaBlocks.JUNGLE_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		ACACIA_LOG_STAIRS = registerItem("acacia_log_stairs", p -> new BlockItem(ReticulaBlocks.ACACIA_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_LOG_SLAB = registerItem("acacia_log_slab", p -> new BlockItem(ReticulaBlocks.ACACIA_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		ACACIA_LOG_WALL = registerItem("acacia_log_wall", p -> new BlockItem(ReticulaBlocks.ACACIA_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_ACACIA_LOG_STAIRS = registerItem("stripped_acacia_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_ACACIA_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_ACACIA_LOG_SLAB = registerItem("stripped_acacia_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_ACACIA_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_ACACIA_LOG_WALL = registerItem("stripped_acacia_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_ACACIA_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_WALL = registerItem("acacia_wall", p -> new BlockItem(ReticulaBlocks.ACACIA_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		CHERRY_LOG_STAIRS = registerItem("cherry_log_stairs", p -> new BlockItem(ReticulaBlocks.CHERRY_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_LOG_SLAB = registerItem("cherry_log_slab", p -> new BlockItem(ReticulaBlocks.CHERRY_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		CHERRY_LOG_WALL = registerItem("cherry_log_wall", p -> new BlockItem(ReticulaBlocks.CHERRY_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_CHERRY_LOG_STAIRS = registerItem("stripped_cherry_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_CHERRY_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_CHERRY_LOG_SLAB = registerItem("stripped_cherry_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_CHERRY_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_CHERRY_LOG_WALL = registerItem("stripped_cherry_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_CHERRY_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_WALL = registerItem("cherry_wall", p -> new BlockItem(ReticulaBlocks.CHERRY_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		DARK_OAK_LOG_STAIRS = registerItem("dark_oak_log_stairs", p -> new BlockItem(ReticulaBlocks.DARK_OAK_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		DARK_OAK_LOG_SLAB = registerItem("dark_oak_log_slab", p -> new BlockItem(ReticulaBlocks.DARK_OAK_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		DARK_OAK_LOG_WALL = registerItem("dark_oak_log_wall", p -> new BlockItem(ReticulaBlocks.DARK_OAK_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_DARK_OAK_LOG_STAIRS = registerItem("stripped_dark_oak_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_DARK_OAK_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_DARK_OAK_LOG_SLAB = registerItem("stripped_dark_oak_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_DARK_OAK_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_DARK_OAK_LOG_WALL = registerItem("stripped_dark_oak_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_DARK_OAK_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		DARK_OAK_WALL = registerItem("dark_oak_wall", p -> new BlockItem(ReticulaBlocks.DARK_OAK_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		PALE_OAK_LOG_STAIRS = registerItem("pale_oak_log_stairs", p -> new BlockItem(ReticulaBlocks.PALE_OAK_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_LOG_SLAB = registerItem("pale_oak_log_slab", p -> new BlockItem(ReticulaBlocks.PALE_OAK_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		PALE_OAK_LOG_WALL = registerItem("pale_oak_log_wall", p -> new BlockItem(ReticulaBlocks.PALE_OAK_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_PALE_OAK_LOG_STAIRS = registerItem("stripped_pale_oak_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_PALE_OAK_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_PALE_OAK_LOG_SLAB = registerItem("stripped_pale_oak_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_PALE_OAK_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_PALE_OAK_LOG_WALL = registerItem("stripped_pale_oak_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_PALE_OAK_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_WALL = registerItem("pale_oak_wall", p -> new BlockItem(ReticulaBlocks.PALE_OAK_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		MANGROVE_LOG_STAIRS = registerItem("mangrove_log_stairs", p -> new BlockItem(ReticulaBlocks.MANGROVE_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_LOG_SLAB = registerItem("mangrove_log_slab", p -> new BlockItem(ReticulaBlocks.MANGROVE_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		MANGROVE_LOG_WALL = registerItem("mangrove_log_wall", p -> new BlockItem(ReticulaBlocks.MANGROVE_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_MANGROVE_LOG_STAIRS = registerItem("stripped_mangrove_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_MANGROVE_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_MANGROVE_LOG_SLAB = registerItem("stripped_mangrove_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_MANGROVE_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_MANGROVE_LOG_WALL = registerItem("stripped_mangrove_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_MANGROVE_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_WALL = registerItem("mangrove_wall", p -> new BlockItem(ReticulaBlocks.MANGROVE_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		POPLAR_LOG_STAIRS = registerItem("poplar_log_stairs", p -> new BlockItem(ReticulaBlocks.POPLAR_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_LOG_SLAB = registerItem("poplar_log_slab", p -> new BlockItem(ReticulaBlocks.POPLAR_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		POPLAR_LOG_WALL = registerItem("poplar_log_wall", p -> new BlockItem(ReticulaBlocks.POPLAR_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_POPLAR_LOG_STAIRS = registerItem("stripped_poplar_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_POPLAR_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_POPLAR_LOG_SLAB = registerItem("stripped_poplar_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_POPLAR_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_POPLAR_LOG_WALL = registerItem("stripped_poplar_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_POPLAR_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_LOG_STAIRS = registerItem("hardwood_log_stairs", p -> new BlockItem(ReticulaBlocks.HARDWOOD_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_LOG_SLAB = registerItem("hardwood_log_slab", p -> new BlockItem(ReticulaBlocks.HARDWOOD_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		HARDWOOD_LOG_WALL = registerItem("hardwood_log_wall", p -> new BlockItem(ReticulaBlocks.HARDWOOD_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_HARDWOOD_LOG_STAIRS = registerItem("stripped_hardwood_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_HARDWOOD_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_HARDWOOD_LOG_SLAB = registerItem("stripped_hardwood_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_HARDWOOD_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_HARDWOOD_LOG_WALL = registerItem("stripped_hardwood_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_HARDWOOD_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_LOG_STAIRS = registerItem("softwood_log_stairs", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_LOG_SLAB = registerItem("softwood_log_slab", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		SOFTWOOD_LOG_WALL = registerItem("softwood_log_wall", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_SOFTWOOD_LOG_STAIRS = registerItem("stripped_softwood_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_SOFTWOOD_LOG_SLAB = registerItem("stripped_softwood_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_SOFTWOOD_LOG_WALL = registerItem("stripped_softwood_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_WALL = registerItem("poplar_wall", p -> new BlockItem(ReticulaBlocks.POPLAR_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		MAPLE_LOG_STAIRS = registerItem("maple_log_stairs", p -> new BlockItem(ReticulaBlocks.MAPLE_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MAPLE_LOG_SLAB = registerItem("maple_log_slab", p -> new BlockItem(ReticulaBlocks.MAPLE_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		MAPLE_LOG_WALL = registerItem("maple_log_wall", p -> new BlockItem(ReticulaBlocks.MAPLE_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_MAPLE_LOG_STAIRS = registerItem("stripped_maple_log_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_MAPLE_LOG_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_MAPLE_LOG_SLAB = registerItem("stripped_maple_log_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_MAPLE_LOG_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_MAPLE_LOG_WALL = registerItem("stripped_maple_log_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_MAPLE_LOG_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MAPLE_WALL = registerItem("maple_wall", p -> new BlockItem(ReticulaBlocks.MAPLE_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		BAMBOO_BLOCK_STAIRS = registerItem("bamboo_block_stairs", p -> new BlockItem(ReticulaBlocks.BAMBOO_BLOCK_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_BLOCK_SLAB = registerItem("bamboo_block_slab", p -> new BlockItem(ReticulaBlocks.BAMBOO_BLOCK_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		BAMBOO_BLOCK_WALL = registerItem("bamboo_block_wall", p -> new BlockItem(ReticulaBlocks.BAMBOO_BLOCK_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_BAMBOO_BLOCK_STAIRS = registerItem("stripped_bamboo_block_stairs", p -> new BlockItem(ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_STAIRS, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_BAMBOO_BLOCK_SLAB = registerItem("stripped_bamboo_block_slab", p -> new BlockItem(ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_SLAB, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
		STRIPPED_BAMBOO_BLOCK_WALL = registerItem("stripped_bamboo_block_wall", p -> new BlockItem(ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BAMBOO_WALL = registerItem("bamboo_wall", p -> new BlockItem(ReticulaBlocks.BAMBOO_WALL, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));

		CRIMSON_STEM_STAIRS = registerBlockItem("crimson_stem_stairs", ReticulaBlocks.CRIMSON_STEM_STAIRS);
		CRIMSON_STEM_SLAB = registerBlockItem("crimson_stem_slab", ReticulaBlocks.CRIMSON_STEM_SLAB);
		CRIMSON_STEM_WALL = registerBlockItem("crimson_stem_wall", ReticulaBlocks.CRIMSON_STEM_WALL);
		STRIPPED_CRIMSON_STEM_STAIRS = registerBlockItem("stripped_crimson_stem_stairs", ReticulaBlocks.STRIPPED_CRIMSON_STEM_STAIRS);
		STRIPPED_CRIMSON_STEM_SLAB = registerBlockItem("stripped_crimson_stem_slab", ReticulaBlocks.STRIPPED_CRIMSON_STEM_SLAB);
		STRIPPED_CRIMSON_STEM_WALL = registerBlockItem("stripped_crimson_stem_wall", ReticulaBlocks.STRIPPED_CRIMSON_STEM_WALL);
		CRIMSON_WALL = registerBlockItem("crimson_wall", ReticulaBlocks.CRIMSON_WALL);

		WARPED_STEM_STAIRS = registerBlockItem("warped_stem_stairs", ReticulaBlocks.WARPED_STEM_STAIRS);
		WARPED_STEM_SLAB = registerBlockItem("warped_stem_slab", ReticulaBlocks.WARPED_STEM_SLAB);
		WARPED_STEM_WALL = registerBlockItem("warped_stem_wall", ReticulaBlocks.WARPED_STEM_WALL);
		STRIPPED_WARPED_STEM_STAIRS = registerBlockItem("stripped_warped_stem_stairs", ReticulaBlocks.STRIPPED_WARPED_STEM_STAIRS);
		STRIPPED_WARPED_STEM_SLAB = registerBlockItem("stripped_warped_stem_slab", ReticulaBlocks.STRIPPED_WARPED_STEM_SLAB);
		STRIPPED_WARPED_STEM_WALL = registerBlockItem("stripped_warped_stem_wall", ReticulaBlocks.STRIPPED_WARPED_STEM_WALL);
		WARPED_WALL = registerBlockItem("warped_wall", ReticulaBlocks.WARPED_WALL);

		OAK_STUMP = registerItem("oak_stump", p -> new BlockItem(ReticulaBlocks.OAK_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_OAK_STUMP = registerItem("stripped_oak_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_OAK_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SPRUCE_STUMP = registerItem("spruce_stump", p -> new BlockItem(ReticulaBlocks.SPRUCE_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_SPRUCE_STUMP = registerItem("stripped_spruce_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_SPRUCE_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		BIRCH_STUMP = registerItem("birch_stump", p -> new BlockItem(ReticulaBlocks.BIRCH_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_BIRCH_STUMP = registerItem("stripped_birch_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_BIRCH_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		JUNGLE_STUMP = registerItem("jungle_stump", p -> new BlockItem(ReticulaBlocks.JUNGLE_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_JUNGLE_STUMP = registerItem("stripped_jungle_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_JUNGLE_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		ACACIA_STUMP = registerItem("acacia_stump", p -> new BlockItem(ReticulaBlocks.ACACIA_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_ACACIA_STUMP = registerItem("stripped_acacia_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_ACACIA_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CHERRY_STUMP = registerItem("cherry_stump", p -> new BlockItem(ReticulaBlocks.CHERRY_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_CHERRY_STUMP = registerItem("stripped_cherry_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_CHERRY_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		DARK_OAK_STUMP = registerItem("dark_oak_stump", p -> new BlockItem(ReticulaBlocks.DARK_OAK_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_DARK_OAK_STUMP = registerItem("stripped_dark_oak_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_DARK_OAK_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		PALE_OAK_STUMP = registerItem("pale_oak_stump", p -> new BlockItem(ReticulaBlocks.PALE_OAK_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_PALE_OAK_STUMP = registerItem("stripped_pale_oak_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_PALE_OAK_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		MANGROVE_STUMP = registerItem("mangrove_stump", p -> new BlockItem(ReticulaBlocks.MANGROVE_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_MANGROVE_STUMP = registerItem("stripped_mangrove_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_MANGROVE_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		POPLAR_STUMP = registerItem("poplar_stump", p -> new BlockItem(ReticulaBlocks.POPLAR_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_POPLAR_STUMP = registerItem("stripped_poplar_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_POPLAR_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		HARDWOOD_STUMP = registerItem("hardwood_stump", p -> new BlockItem(ReticulaBlocks.HARDWOOD_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_HARDWOOD_STUMP = registerItem("stripped_hardwood_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_HARDWOOD_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		SOFTWOOD_STUMP = registerItem("softwood_stump", p -> new BlockItem(ReticulaBlocks.SOFTWOOD_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		STRIPPED_SOFTWOOD_STUMP = registerItem("stripped_softwood_stump", p -> new BlockItem(ReticulaBlocks.STRIPPED_SOFTWOOD_STUMP, p),
			new Item.Properties().useBlockDescriptionPrefix().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS));
		CRIMSON_STUMP = registerBlockItem("crimson_stump", ReticulaBlocks.CRIMSON_STUMP);
		STRIPPED_CRIMSON_STUMP = registerBlockItem("stripped_crimson_stump", ReticulaBlocks.STRIPPED_CRIMSON_STUMP);
		WARPED_STUMP = registerBlockItem("warped_stump", ReticulaBlocks.WARPED_STUMP);
		STRIPPED_WARPED_STUMP = registerBlockItem("stripped_warped_stump", ReticulaBlocks.STRIPPED_WARPED_STUMP);

	}

	private static void addMoldAlias(final String oldId, final String id) {
		BuiltInRegistries.ITEM.addAlias(Reticula.id(oldId), Reticula.id(id));
	}

	private static Item registerItem(final String name, final Function<Item.Properties, Item> factory, final Item.Properties properties) {
		ResourceKey<Item> id = ResourceKey.create(Registries.ITEM, Reticula.id(name));
		Item item = factory.apply(properties.setId(id));
		return Registry.register(BuiltInRegistries.ITEM, id, item);
	}

	private static Item registerBlockItem(final String name, final Block block) {
		return registerItem(name, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
	}

	private static Item registerPartItem(final String name, final Block block) {
		return registerItem(name, p -> new PartItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
	}

	public static void bootstrap() {
		CopperCanItem.registerStorage(COPPER_CAN);
		FluidStorage.combinedItemApiProvider(WOODEN_BUCKET)
				.register(context -> new EmptyItemFluidStorage(context, WOODEN_WATER_BUCKET, Fluids.WATER, FluidConstants.BUCKET));
		FluidStorage.combinedItemApiProvider(WOODEN_WATER_BUCKET)
				.register(context -> new FullItemFluidStorage(context, WOODEN_BUCKET, FluidVariant.of(Fluids.WATER), FluidConstants.BUCKET));

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
				.register(output -> {
					final ItemStack charged = new ItemStack(COPPER_POWER_ARMOR);
					charged.set(ReticulaDataComponents.STORED_POWER, PowerSuit.COPPER.capacity());
					output.insertAfter(Items.NETHERITE_BOOTS, charged);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS)
				.register(output -> {
					output.insertAfter(Items.CRAFTER, BATTERY);
					output.insertAfter(BATTERY, POWER_CABLE);
					output.insertAfter(POWER_CABLE, HEAVY_CABLE);
					output.insertAfter(HEAVY_CABLE, BREAKER);
					output.insertAfter(BREAKER, POWER_SWITCH);
					output.insertAfter(POWER_SWITCH, METER);
					output.insertAfter(METER, SHAFT);
					output.insertAfter(SHAFT, SMALL_GEAR);
					output.insertAfter(SMALL_GEAR, LARGE_GEAR);
					output.insertAfter(LARGE_GEAR, GEARBOX);
					output.insertAfter(GEARBOX, CLUTCH);
					output.insertAfter(CLUTCH, FLYWHEEL);
					output.insertAfter(FLYWHEEL, HAND_CRANK);
					output.insertAfter(HAND_CRANK, WATER_WHEEL);
					output.insertAfter(WATER_WHEEL, WINDMILL);
					output.insertAfter(WINDMILL, SAIL);
					output.insertAfter(SAIL, DYNAMO);
					output.insertAfter(DYNAMO, MOTOR);
					output.insertAfter(MOTOR, PIPE);
					output.insertAfter(PIPE, VALVE);
					output.insertAfter(VALVE, PUMP);
					output.insertAfter(PUMP, EXTRACTOR);
					output.insertAfter(EXTRACTOR, SPLITTER);
					output.insertAfter(SPLITTER, CRUSHER);
					output.insertAfter(CRUSHER, WASHER);
					output.insertAfter(WASHER, PRESS);
					output.insertAfter(PRESS, LATHE);
					output.insertAfter(LATHE, WIRE_MILL);
					output.insertAfter(WIRE_MILL, WINDER);
					output.insertAfter(WINDER, ASSEMBLER);
					output.insertAfter(ASSEMBLER, STEEL_ELECTRIC_BLAST_FURNACE);
					output.insertAfter(STEEL_ELECTRIC_BLAST_FURNACE, STEEL_FURNACE_CASING);
					output.insertAfter(STEEL_FURNACE_CASING, STEEL_INPUT_HATCH);
					output.insertAfter(STEEL_INPUT_HATCH, STEEL_OUTPUT_HATCH);
					output.insertAfter(STEEL_OUTPUT_HATCH, STEEL_ENERGY_HATCH);
					output.insertAfter(STEEL_ENERGY_HATCH, CUPRONICKEL_HEATING_COIL);
					output.insertAfter(CUPRONICKEL_HEATING_COIL, STEEL_CASING);
					output.insertAfter(STEEL_CASING, RIBBED_CASING);
					output.insertAfter(RIBBED_CASING, LID_CASING);
					output.insertAfter(LID_CASING, MACHINE_CONTROLS);
					output.insertAfter(MACHINE_CONTROLS, ITEM_HATCH);
					output.insertAfter(ITEM_HATCH, PIPE_HATCH);
					output.insertAfter(PIPE_HATCH, POWER_HATCH);
					output.insertAfter(POWER_HATCH, SHAFT_BEARING);
					output.insertAfter(SHAFT_BEARING, GUIDE_RAIL);
					output.insertAfter(GUIDE_RAIL, HAMMER_WEIGHT);
					output.insertAfter(HAMMER_WEIGHT, HAMMER_ANVIL);
					output.insertAfter(HAMMER_ANVIL, WINDING_DRUM);
					output.insertAfter(WINDING_DRUM, WIRE_SPOOL);
					output.insertAfter(WIRE_SPOOL, WIRE_FEEDER);
					output.insertAfter(WIRE_FEEDER, FURNACE_TAP);
					output.insertAfter(FURNACE_TAP, FURNACE_DOOR);
					output.insertAfter(FURNACE_DOOR, SCRAP_HATCH);
					output.insertAfter(SCRAP_HATCH, ROD_PORT);
					output.insertAfter(ROD_PORT, GRAPHITE_ROD);
					output.insertAfter(GRAPHITE_ROD, ROD_CLAMP);
					output.insertAfter(ROD_CLAMP, COPPER_BAR);
					output.insertAfter(COPPER_BAR, BELT);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
				.register(output -> {
					output.insertAfter(Items.GOLD_INGOT, CRUSHED_IRON);
					output.insertAfter(CRUSHED_IRON, CRUSHED_COPPER);
					output.insertAfter(CRUSHED_COPPER, CRUSHED_GOLD);
					output.insertAfter(CRUSHED_GOLD, CRUSHED_TIN);
					output.insertAfter(CRUSHED_TIN, CRUSHED_ZINC);
					output.insertAfter(CRUSHED_ZINC, CRUSHED_NICKEL);
					output.insertAfter(CRUSHED_NICKEL, CLEAN_IRON);
					output.insertAfter(CLEAN_IRON, CLEAN_COPPER);
					output.insertAfter(CLEAN_COPPER, CLEAN_GOLD);
					output.insertAfter(CLEAN_GOLD, CLEAN_TIN);
					output.insertAfter(CLEAN_TIN, CLEAN_ZINC);
					output.insertAfter(CLEAN_ZINC, CLEAN_NICKEL);
					output.insertAfter(CLEAN_NICKEL, STEEL_FRAME);
					output.insertAfter(STEEL_FRAME, BRONZE_GEAR);
					output.insertAfter(BRONZE_GEAR, STEEL_FRAME_IRON_MOLD);
					output.insertAfter(STEEL_FRAME_IRON_MOLD, GEAR_IRON_MOLD);
					output.insertAfter(GEAR_IRON_MOLD, IRON_ROD);
					output.insertAfter(IRON_ROD, STEEL_ROD);
					output.insertAfter(STEEL_ROD, SCREW);
					output.insertAfter(SCREW, STEEL_NUGGET);
					output.insertAfter(STEEL_NUGGET, IRON_PLATE);
					output.insertAfter(IRON_PLATE, COPPER_PLATE);
					output.insertAfter(COPPER_PLATE, STEEL_PLATE);
					output.insertAfter(STEEL_PLATE, FINE_COPPER_WIRE);
					output.insertAfter(FINE_COPPER_WIRE, COPPER_COIL);
					output.insertAfter(COPPER_COIL, MAGNET);
					output.insertAfter(MAGNET, SILICON);
					output.insertAfter(SILICON, GLASS_TUBE);
					output.insertAfter(GLASS_TUBE, TUBE_CIRCUIT);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS)
				.register(output -> {
					output.insertAfter(Items.DEEPSLATE_IRON_ORE, TIN_ORE);
					output.insertAfter(TIN_ORE, DEEPSLATE_TIN_ORE);
					output.insertAfter(DEEPSLATE_TIN_ORE, ZINC_ORE);
					output.insertAfter(ZINC_ORE, DEEPSLATE_ZINC_ORE);
					output.insertAfter(DEEPSLATE_ZINC_ORE, NICKEL_ORE);
					output.insertAfter(NICKEL_ORE, DEEPSLATE_NICKEL_ORE);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS)
				.register(output -> {
					output.insertAfter(Items.IRON_BARS, TIN_BLOCK);
					output.insertAfter(TIN_BLOCK, ZINC_BLOCK);
					output.insertAfter(ZINC_BLOCK, NICKEL_BLOCK);
					output.insertAfter(NICKEL_BLOCK, CUPRONICKEL_BLOCK);
					output.insertAfter(CUPRONICKEL_BLOCK, BRONZE_BLOCK);
					output.insertAfter(BRONZE_BLOCK, BRASS_BLOCK);
					output.insertAfter(BRASS_BLOCK, CUT_BRASS);
					output.insertAfter(CUT_BRASS, CUT_BRASS_STAIRS);
					output.insertAfter(CUT_BRASS_STAIRS, CUT_BRASS_SLAB);
					output.insertAfter(CUT_BRASS_SLAB, CUT_BRASS_VERTICAL_SLAB);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
				.register(output -> {
					output.insertAfter(Items.SOUL_LANTERN, BRASS_LANTERN);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
				.register(output -> {
					output.insertAfter(Items.RAW_IRON, RAW_TIN);
					output.insertAfter(RAW_TIN, RAW_ZINC);
					output.insertAfter(RAW_ZINC, RAW_NICKEL);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(output -> {
					output.insertAfter(Items.SPYGLASS, CRAB_CLAW);
					output.insertAfter(Items.AXOLOTL_BUCKET, GLOW_SQUID_BUCKET);
					output.insertAfter(Items.TROPICAL_FISH_BUCKET, LARGEMOUTH_BASS_BUCKET);
					output.insertAfter(LARGEMOUTH_BASS_BUCKET, BLUEGILL_BUCKET);
					output.insertAfter(BLUEGILL_BUCKET, RAINBOW_TROUT_BUCKET);
					output.insertAfter(RAINBOW_TROUT_BUCKET, YELLOW_PERCH_BUCKET);
					output.insertAfter(YELLOW_PERCH_BUCKET, NORTHERN_PIKE_BUCKET);
					output.insertAfter(NORTHERN_PIKE_BUCKET, CATFISH_BUCKET);
					output.insertAfter(CATFISH_BUCKET, CARP_BUCKET);
					output.insertAfter(CARP_BUCKET, STURGEON_BUCKET);
					output.insertAfter(STURGEON_BUCKET, MACKEREL_BUCKET);
					output.insertAfter(MACKEREL_BUCKET, TUNA_BUCKET);
					output.insertAfter(TUNA_BUCKET, HERRING_BUCKET);
					output.insertAfter(HERRING_BUCKET, RED_SNAPPER_BUCKET);
					output.insertAfter(RED_SNAPPER_BUCKET, FLOUNDER_BUCKET);
					output.insertAfter(FLOUNDER_BUCKET, SWORDFISH_BUCKET);
					output.insertAfter(SWORDFISH_BUCKET, PIRANHA_BUCKET);
					output.insertAfter(PIRANHA_BUCKET, ALLIGATOR_GAR_BUCKET);
					output.insertAfter(ALLIGATOR_GAR_BUCKET, KOI_BUCKET);
					output.insertAfter(KOI_BUCKET, LIONFISH_BUCKET);
					output.insertAfter(LIONFISH_BUCKET, ANGLERFISH_BUCKET);
					output.insertAfter(ANGLERFISH_BUCKET, ARCTIC_CHAR_BUCKET);
					output.insertAfter(ARCTIC_CHAR_BUCKET, EEL_BUCKET);
					output.insertAfter(EEL_BUCKET, CAVEFISH_BUCKET);
					output.insertBefore(Items.BUCKET, WOODEN_BUCKET);
					output.insertAfter(Items.WATER_BUCKET, WOODEN_WATER_BUCKET);
					output.insertBefore(Items.BUCKET, COPPER_CAN);
					output.insertBefore(Items.BUNDLE, BARK_BASKET);
					output.insertAfter(BARK_BASKET, TABLE_CLOTH);
					output.insertAfter(Items.LAVA_BUCKET, VOID_BRINE_BUCKET);
					output.insertAfter(VOID_BRINE_BUCKET, MOLTEN_COPPER_BUCKET);
					output.insertAfter(MOLTEN_COPPER_BUCKET, MOLTEN_GOLD_BUCKET);
					output.insertAfter(MOLTEN_GOLD_BUCKET, MOLTEN_IRON_BUCKET);
					output.insertAfter(MOLTEN_IRON_BUCKET, MOLTEN_DEBRIS_BUCKET);
					output.insertAfter(MOLTEN_DEBRIS_BUCKET, MOLTEN_NETHERITE_BUCKET);
					output.insertAfter(MOLTEN_NETHERITE_BUCKET, MOLTEN_STEEL_BUCKET);
					output.insertAfter(MOLTEN_STEEL_BUCKET, MOLTEN_GLASS_BUCKET);
					output.insertAfter(MOLTEN_GLASS_BUCKET, MOLTEN_TIN_BUCKET);
					output.insertAfter(MOLTEN_TIN_BUCKET, MOLTEN_ZINC_BUCKET);
					output.insertAfter(MOLTEN_ZINC_BUCKET, MOLTEN_NICKEL_BUCKET);
					output.insertAfter(MOLTEN_NICKEL_BUCKET, MOLTEN_BRONZE_BUCKET);
					output.insertAfter(MOLTEN_BRONZE_BUCKET, MOLTEN_BRASS_BUCKET);
					output.insertAfter(MOLTEN_BRASS_BUCKET, MOLTEN_CUPRONICKEL_BUCKET);
					output.insertAfter(Items.MUSIC_DISC_FLURRY, MUSIC_DISC_SUNDAY_CLOTHES);
					output.insertAfter(MUSIC_DISC_SUNDAY_CLOTHES, MUSIC_DISC_SET_THE_WORLD_ON_FIRE);
					output.insertAfter(MUSIC_DISC_SET_THE_WORLD_ON_FIRE, MUSIC_DISC_MEET_AGAIN);
					output.insertAfter(MUSIC_DISC_MEET_AGAIN, MUSIC_DISC_TIME_GO_FISHING);
					output.insertAfter(MUSIC_DISC_TIME_GO_FISHING, MUSIC_DISC_NO_TIME_FOR_CAUTION);
					output.insertAfter(MUSIC_DISC_NO_TIME_FOR_CAUTION, MUSIC_DISC_LIBETS_DELAY);
					output.insertAfter(MUSIC_DISC_LIBETS_DELAY, MUSIC_DISC_AT_DOOMS_GATE);
					output.insertAfter(MUSIC_DISC_AT_DOOMS_GATE, MUSIC_DISC_COMPLEX);
					output.insertAfter(MUSIC_DISC_COMPLEX, MUSIC_DISC_LAVENDER_TOWN);
					output.insertAfter(MUSIC_DISC_LAVENDER_TOWN, MUSIC_DISC_BURNING_MEMORY);
					output.insertAfter(MUSIC_DISC_BURNING_MEMORY, MUSIC_DISC_LOBOTOMY);
					output.insertAfter(MUSIC_DISC_LOBOTOMY, MUSIC_DISC_HALO);
					output.insertAfter(Items.FISHING_ROD, BUILDER_WRENCH);
					output.insertAfter(BUILDER_WRENCH, LASHING_POTATO);
					output.insertAfter(LASHING_POTATO, GRAPPLING_HOOK);
					output.insertAfter(GRAPPLING_HOOK, GLIDER);
					output.insertAfter(GLIDER, RED_SNARE_BALL);
					output.insertAfter(RED_SNARE_BALL, ORANGE_SNARE_BALL);
					output.insertAfter(ORANGE_SNARE_BALL, YELLOW_SNARE_BALL);
					output.insertAfter(YELLOW_SNARE_BALL, GREEN_SNARE_BALL);
					output.insertAfter(GREEN_SNARE_BALL, BLUE_SNARE_BALL);
					output.insertAfter(BLUE_SNARE_BALL, INDIGO_SNARE_BALL);
					output.insertAfter(INDIGO_SNARE_BALL, VIOLET_SNARE_BALL);
					output.insertAfter(Items.WOODEN_AXE, FLINT_HATCHET);
					output.insertBefore(Items.WOODEN_SHOVEL, FLINT_SHOVEL);
					output.insertAfter(Items.WRITABLE_BOOK, FIELD_GUIDE);
					output.insertAfter(FIELD_GUIDE, FORGE_HANDBOOK);
					output.insertAfter(FORGE_HANDBOOK, ENGINEERS_HANDBOOK);
					output.insertAfter(FORGE_HANDBOOK, ENCHANTERS_CODEX);
					output.insertAfter(ENCHANTERS_CODEX, COOK_BOOK);
					output.insertAfter(COOK_BOOK, ANGLERS_BESTIARY);
					output.insertAfter(ENCHANTERS_CODEX, SPELL_BOOK);
					output.insertAfter(SPELL_BOOK, BLANK_TABLET);
					output.insertAfter(BLANK_TABLET, TIDAL_TABLET);
					output.insertAfter(TIDAL_TABLET, MARINER_TABLET);
					output.insertAfter(MARINER_TABLET, INFERNAL_TABLET);
					output.insertAfter(INFERNAL_TABLET, PIGLIN_TABLET);
					output.insertAfter(PIGLIN_TABLET, DELVER_TABLET);
					output.insertAfter(DELVER_TABLET, DESERT_TABLET);
					output.insertAfter(DESERT_TABLET, JUNGLE_TABLET);
					output.insertAfter(JUNGLE_TABLET, RAIDER_TABLET);
					output.insertAfter(RAIDER_TABLET, MANSION_TABLET);
					output.insertAfter(MANSION_TABLET, FROST_TABLET);
					output.insertAfter(FROST_TABLET, STRONGHOLD_TABLET);
					output.insertAfter(STRONGHOLD_TABLET, SCULK_TABLET);
					output.insertAfter(SCULK_TABLET, TRIAL_TABLET);
					output.insertAfter(TRIAL_TABLET, END_TABLET);
					output.insertAfter(Items.ENDER_EYE, DESERT_EYE);
					output.insertAfter(DESERT_EYE, JUNGLE_EYE);
					output.insertAfter(JUNGLE_EYE, FROST_EYE);
					output.insertAfter(FROST_EYE, MARINER_EYE);
					output.insertAfter(MARINER_EYE, TIDAL_EYE);
					output.insertAfter(TIDAL_EYE, DELVER_EYE);
					output.insertAfter(DELVER_EYE, RAIDER_EYE);
					output.insertAfter(RAIDER_EYE, MANSION_EYE);
					output.insertAfter(MANSION_EYE, INFERNAL_EYE);
					output.insertAfter(INFERNAL_EYE, PIGLIN_EYE);
					output.insertAfter(PIGLIN_EYE, SCULK_EYE);
					output.insertAfter(SCULK_EYE, TRIAL_EYE);
					output.insertAfter(Items.WOODEN_HOE, CRUDE_HOE);
					output.insertAfter(Items.FLINT_AND_STEEL, FLINT_STRIKER);
					output.insertAfter(FLINT_STRIKER, REDSTONE_STRIKER);
					output.insertAfter(REDSTONE_STRIKER, ACORN_PIPE);
					output.insertAfter(Items.BUNDLE, BACKPACK);
					output.insertAfter(BACKPACK, TOOL_BELT);
					output.insertAfter(Items.SPYGLASS, SKIN_TALISMAN);
					output.insertAfter(Items.BRUSH, PACKING_TAPE);
					output.insertAfter(SKIN_TALISMAN, HAPPY_GHAST_BALLOON);
					output.insertAfter(Items.IRON_PICKAXE, IRON_HAMMER);
					output.insertAfter(Items.GOLDEN_PICKAXE, GOLDEN_HAMMER);
					output.insertAfter(Items.DIAMOND_PICKAXE, DIAMOND_HAMMER);
					output.insertAfter(Items.NETHERITE_PICKAXE, NETHERITE_HAMMER);
					output.insertAfter(IRON_HAMMER, IRON_DOLABRA);
					output.insertAfter(GOLDEN_HAMMER, GOLDEN_DOLABRA);
					output.insertAfter(DIAMOND_HAMMER, DIAMOND_DOLABRA);
					output.insertAfter(NETHERITE_HAMMER, NETHERITE_DOLABRA);
					output.insertAfter(IRON_DOLABRA, IRON_HALBERD);
					output.insertAfter(GOLDEN_DOLABRA, GOLDEN_HALBERD);
					output.insertAfter(DIAMOND_DOLABRA, DIAMOND_HALBERD);
					output.insertAfter(NETHERITE_DOLABRA, NETHERITE_HALBERD);
					output.insertAfter(Items.IRON_HOE, STEEL_SHOVEL);
					output.insertAfter(STEEL_SHOVEL, STEEL_PICKAXE);
					output.insertAfter(STEEL_PICKAXE, STEEL_HAMMER);
					output.insertAfter(STEEL_HAMMER, STEEL_DOLABRA);
					output.insertAfter(STEEL_DOLABRA, STEEL_AXE);
					output.insertAfter(STEEL_AXE, STEEL_HOE);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS)
				.register(output -> {
					output.insertAfter(Items.BAMBOO_BUTTON, JELLYPALM_LOG);
					output.insertAfter(JELLYPALM_LOG, JELLYPALM_WOOD);
					output.insertAfter(JELLYPALM_WOOD, STRIPPED_JELLYPALM_LOG);
					output.insertAfter(STRIPPED_JELLYPALM_LOG, STRIPPED_JELLYPALM_WOOD);
					output.insertAfter(STRIPPED_JELLYPALM_WOOD, JELLYPALM_PLANKS);
					output.insertAfter(Items.WARPED_BUTTON, QUELL_STEM);
					output.insertAfter(QUELL_STEM, QUELL_WOOD);
					output.insertAfter(QUELL_WOOD, STRIPPED_QUELL_STEM);
					output.insertAfter(STRIPPED_QUELL_STEM, STRIPPED_QUELL_WOOD);
					output.insertAfter(STRIPPED_QUELL_WOOD, QUELL_PLANKS);
					output.insertAfter(QUELL_PLANKS, THREN_STALK);
					output.insertAfter(THREN_STALK, THREN_WOOD);
					output.insertAfter(THREN_WOOD, STRIPPED_THREN_STALK);
					output.insertAfter(STRIPPED_THREN_STALK, STRIPPED_THREN_WOOD);
					output.insertAfter(STRIPPED_THREN_WOOD, THREN_PLANKS);
					output.insertAfter(THREN_PLANKS, VESH_STEM);
					output.insertAfter(VESH_STEM, VESH_WOOD);
					output.insertAfter(VESH_WOOD, STRIPPED_VESH_STEM);
					output.insertAfter(STRIPPED_VESH_STEM, STRIPPED_VESH_WOOD);
					output.insertAfter(STRIPPED_VESH_WOOD, VESH_PLANKS);
					output.insertAfter(QUELL_PLANKS, QUELL_STAIRS);
					output.insertAfter(QUELL_STAIRS, QUELL_SLAB);
					output.insertAfter(QUELL_SLAB, QUELL_VERTICAL_SLAB);
					output.insertAfter(QUELL_VERTICAL_SLAB, QUELL_FENCE);
					output.insertAfter(QUELL_FENCE, QUELL_WALL);
					output.insertAfter(QUELL_WALL, QUELL_FENCE_GATE);
					output.insertAfter(QUELL_FENCE_GATE, QUELL_DOOR);
					output.insertAfter(QUELL_DOOR, QUELL_TRAPDOOR);
					output.insertAfter(QUELL_TRAPDOOR, QUELL_SHUTTER);
					output.insertAfter(QUELL_SHUTTER, QUELL_PRESSURE_PLATE);
					output.insertAfter(QUELL_PRESSURE_PLATE, QUELL_BUTTON);
					output.insertAfter(STRIPPED_QUELL_WOOD, QUELL_STEM_STAIRS);
					output.insertAfter(QUELL_STEM_STAIRS, QUELL_STEM_SLAB);
					output.insertAfter(QUELL_STEM_SLAB, QUELL_STEM_WALL);
					output.insertAfter(QUELL_STEM_WALL, STRIPPED_QUELL_STEM_STAIRS);
					output.insertAfter(STRIPPED_QUELL_STEM_STAIRS, STRIPPED_QUELL_STEM_SLAB);
					output.insertAfter(STRIPPED_QUELL_STEM_SLAB, STRIPPED_QUELL_STEM_WALL);
					output.insertAfter(STRIPPED_QUELL_STEM_WALL, QUELL_STUMP);
					output.insertAfter(QUELL_STUMP, STRIPPED_QUELL_STUMP);
					output.insertAfter(THREN_PLANKS, THREN_STAIRS);
					output.insertAfter(THREN_STAIRS, THREN_SLAB);
					output.insertAfter(THREN_SLAB, THREN_VERTICAL_SLAB);
					output.insertAfter(THREN_VERTICAL_SLAB, THREN_FENCE);
					output.insertAfter(THREN_FENCE, THREN_WALL);
					output.insertAfter(THREN_WALL, THREN_FENCE_GATE);
					output.insertAfter(THREN_FENCE_GATE, THREN_DOOR);
					output.insertAfter(THREN_DOOR, THREN_TRAPDOOR);
					output.insertAfter(THREN_TRAPDOOR, THREN_SHUTTER);
					output.insertAfter(THREN_SHUTTER, THREN_PRESSURE_PLATE);
					output.insertAfter(THREN_PRESSURE_PLATE, THREN_BUTTON);
					output.insertAfter(STRIPPED_THREN_WOOD, THREN_STALK_STAIRS);
					output.insertAfter(THREN_STALK_STAIRS, THREN_STALK_SLAB);
					output.insertAfter(THREN_STALK_SLAB, THREN_STALK_WALL);
					output.insertAfter(THREN_STALK_WALL, STRIPPED_THREN_STALK_STAIRS);
					output.insertAfter(STRIPPED_THREN_STALK_STAIRS, STRIPPED_THREN_STALK_SLAB);
					output.insertAfter(STRIPPED_THREN_STALK_SLAB, STRIPPED_THREN_STALK_WALL);
					output.insertAfter(STRIPPED_THREN_STALK_WALL, THREN_STUMP);
					output.insertAfter(THREN_STUMP, STRIPPED_THREN_STUMP);
					output.insertAfter(VESH_PLANKS, VESH_STAIRS);
					output.insertAfter(VESH_STAIRS, VESH_SLAB);
					output.insertAfter(VESH_SLAB, VESH_VERTICAL_SLAB);
					output.insertAfter(VESH_VERTICAL_SLAB, VESH_FENCE);
					output.insertAfter(VESH_FENCE, VESH_WALL);
					output.insertAfter(VESH_WALL, VESH_FENCE_GATE);
					output.insertAfter(VESH_FENCE_GATE, VESH_DOOR);
					output.insertAfter(VESH_DOOR, VESH_TRAPDOOR);
					output.insertAfter(VESH_TRAPDOOR, VESH_SHUTTER);
					output.insertAfter(VESH_SHUTTER, VESH_PRESSURE_PLATE);
					output.insertAfter(VESH_PRESSURE_PLATE, VESH_BUTTON);
					output.insertAfter(STRIPPED_VESH_WOOD, VESH_STEM_STAIRS);
					output.insertAfter(VESH_STEM_STAIRS, VESH_STEM_SLAB);
					output.insertAfter(VESH_STEM_SLAB, VESH_STEM_WALL);
					output.insertAfter(VESH_STEM_WALL, STRIPPED_VESH_STEM_STAIRS);
					output.insertAfter(STRIPPED_VESH_STEM_STAIRS, STRIPPED_VESH_STEM_SLAB);
					output.insertAfter(STRIPPED_VESH_STEM_SLAB, STRIPPED_VESH_STEM_WALL);
					output.insertAfter(STRIPPED_VESH_STEM_WALL, VESH_STUMP);
					output.insertAfter(VESH_STUMP, STRIPPED_VESH_STUMP);
					output.insertAfter(Items.BRICK_WALL, FIRECLAY_BRICKS);
					output.insertAfter(Items.PACKED_MUD, COB);
					output.insertAfter(COB, COB_BRICKS);
					output.insertAfter(FIRECLAY_BRICKS, CINDER_BRICKS);
					output.insertAfter(Items.IRON_BLOCK, STEEL_BLOCK);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
				.register(output -> {
					output.insertAfter(Items.LADDER, TRELLIS);
					output.insertAfter(Items.SMOKER, OAK_CUTTING_BOARD);
					output.insertAfter(OAK_CUTTING_BOARD, SPRUCE_CUTTING_BOARD);
					output.insertAfter(SPRUCE_CUTTING_BOARD, BIRCH_CUTTING_BOARD);
					output.insertAfter(BIRCH_CUTTING_BOARD, JUNGLE_CUTTING_BOARD);
					output.insertAfter(JUNGLE_CUTTING_BOARD, ACACIA_CUTTING_BOARD);
					output.insertAfter(ACACIA_CUTTING_BOARD, CHERRY_CUTTING_BOARD);
					output.insertAfter(CHERRY_CUTTING_BOARD, DARK_OAK_CUTTING_BOARD);
					output.insertAfter(DARK_OAK_CUTTING_BOARD, PALE_OAK_CUTTING_BOARD);
					output.insertAfter(PALE_OAK_CUTTING_BOARD, MANGROVE_CUTTING_BOARD);
					output.insertAfter(MANGROVE_CUTTING_BOARD, POPLAR_CUTTING_BOARD);
					output.insertAfter(POPLAR_CUTTING_BOARD, BAMBOO_CUTTING_BOARD);
					output.insertAfter(BAMBOO_CUTTING_BOARD, CRIMSON_CUTTING_BOARD);
					output.insertAfter(CRIMSON_CUTTING_BOARD, WARPED_CUTTING_BOARD);
					output.insertAfter(WARPED_CUTTING_BOARD, HARDWOOD_CUTTING_BOARD);
					output.insertAfter(HARDWOOD_CUTTING_BOARD, SOFTWOOD_CUTTING_BOARD);
					output.insertAfter(SOFTWOOD_CUTTING_BOARD, QUELL_CUTTING_BOARD);
					output.insertAfter(QUELL_CUTTING_BOARD, THREN_CUTTING_BOARD);
					output.insertAfter(THREN_CUTTING_BOARD, VESH_CUTTING_BOARD);
					output.insertAfter(SOFTWOOD_CUTTING_BOARD, MAPLE_CUTTING_BOARD);
					output.insertAfter(Items.JUKEBOX, CRANK_RECORD_PLAYER);
					output.insertAfter(Items.CAMPFIRE, CAMPFIRE_KINDLING);
					output.insertAfter(Items.STONECUTTER, SAWMILL);
					output.insertAfter(Items.CRAFTING_TABLE, CRAFTING_BENCH);
					output.insertAfter(Items.SMITHING_TABLE, TOOL_BENCH);
					output.insertBefore(Items.FURNACE, CLAY_FURNACE);
					output.insertAfter(Items.ENCHANTING_TABLE, ENCHANTING_INFUSER);
					output.insertAfter(ENCHANTING_INFUSER, XP_TANK);
					output.insertAfter(TOOL_BENCH, BRICK_FURNACE);
					output.insertAfter(BRICK_FURNACE, BRICK_DRAIN);
					output.insertAfter(BRICK_DRAIN, BRICK_HEATER);
					output.insertAfter(BRICK_HEATER, MUD_BRICK_FURNACE);
					output.insertAfter(MUD_BRICK_FURNACE, MUD_BRICK_DRAIN);
					output.insertAfter(MUD_BRICK_DRAIN, MUD_BRICK_HEATER);
					output.insertAfter(MUD_BRICK_HEATER, FIRECLAY_SMELTER);
					output.insertAfter(FIRECLAY_SMELTER, FIRECLAY_DRAIN);
					output.insertAfter(FIRECLAY_DRAIN, FIRECLAY_FUEL_TANK);
					output.insertAfter(FIRECLAY_FUEL_TANK, CINDER_SMELTER);
					output.insertAfter(CINDER_SMELTER, CINDER_DRAIN);
					output.insertAfter(CINDER_DRAIN, CINDER_FUEL_TANK);
					output.insertAfter(CINDER_FUEL_TANK, CASTING_TABLE);
					output.insertAfter(CASTING_TABLE, CASTING_BASIN);
					output.insertAfter(CASTING_BASIN, FAUCET);
					output.insertAfter(FAUCET, CASTING_CHANNEL);
					output.insertAfter(CASTING_CHANNEL, COPPER_FLUID_TANK);
					output.insertAfter(Items.CRAFTING_TABLE, SPRUCE_CRAFTING_TABLE);
					output.insertAfter(SPRUCE_CRAFTING_TABLE, BIRCH_CRAFTING_TABLE);
					output.insertAfter(BIRCH_CRAFTING_TABLE, JUNGLE_CRAFTING_TABLE);
					output.insertAfter(JUNGLE_CRAFTING_TABLE, ACACIA_CRAFTING_TABLE);
					output.insertAfter(ACACIA_CRAFTING_TABLE, DARK_OAK_CRAFTING_TABLE);
					output.insertAfter(DARK_OAK_CRAFTING_TABLE, PALE_OAK_CRAFTING_TABLE);
					output.insertAfter(PALE_OAK_CRAFTING_TABLE, MANGROVE_CRAFTING_TABLE);
					output.insertAfter(MANGROVE_CRAFTING_TABLE, BAMBOO_CRAFTING_TABLE);
					output.insertAfter(BAMBOO_CRAFTING_TABLE, CHERRY_CRAFTING_TABLE);
					output.insertAfter(CHERRY_CRAFTING_TABLE, POPLAR_CRAFTING_TABLE);
					output.insertAfter(POPLAR_CRAFTING_TABLE, CRIMSON_CRAFTING_TABLE);
					output.insertAfter(CRIMSON_CRAFTING_TABLE, WARPED_CRAFTING_TABLE);
					output.insertAfter(WARPED_CRAFTING_TABLE, HARDWOOD_CRAFTING_TABLE);
					output.insertAfter(HARDWOOD_CRAFTING_TABLE, SOFTWOOD_CRAFTING_TABLE);
					output.insertAfter(SOFTWOOD_CRAFTING_TABLE, QUELL_CRAFTING_TABLE);
					output.insertAfter(QUELL_CRAFTING_TABLE, THREN_CRAFTING_TABLE);
					output.insertAfter(THREN_CRAFTING_TABLE, VESH_CRAFTING_TABLE);
					output.insertAfter(Items.CHEST, OAK_CHEST);
					output.insertAfter(OAK_CHEST, SPRUCE_CHEST);
					output.insertAfter(SPRUCE_CHEST, BIRCH_CHEST);
					output.insertAfter(BIRCH_CHEST, JUNGLE_CHEST);
					output.insertAfter(JUNGLE_CHEST, ACACIA_CHEST);
					output.insertAfter(ACACIA_CHEST, DARK_OAK_CHEST);
					output.insertAfter(DARK_OAK_CHEST, PALE_OAK_CHEST);
					output.insertAfter(PALE_OAK_CHEST, MANGROVE_CHEST);
					output.insertAfter(MANGROVE_CHEST, BAMBOO_CHEST);
					output.insertAfter(BAMBOO_CHEST, CHERRY_CHEST);
					output.insertAfter(CHERRY_CHEST, CRIMSON_CHEST);
					output.insertAfter(CRIMSON_CHEST, WARPED_CHEST);
					output.insertAfter(WARPED_CHEST, HARDWOOD_CHEST);
					output.insertAfter(HARDWOOD_CHEST, SOFTWOOD_CHEST);
					output.insertAfter(SOFTWOOD_CHEST, QUELL_CHEST);
					output.insertAfter(QUELL_CHEST, THREN_CHEST);
					output.insertAfter(THREN_CHEST, VESH_CHEST);
					output.insertAfter(Items.CARTOGRAPHY_TABLE, OAK_CARTOGRAPHY_TABLE);
					output.insertAfter(OAK_CARTOGRAPHY_TABLE, SPRUCE_CARTOGRAPHY_TABLE);
					output.insertAfter(SPRUCE_CARTOGRAPHY_TABLE, BIRCH_CARTOGRAPHY_TABLE);
					output.insertAfter(BIRCH_CARTOGRAPHY_TABLE, JUNGLE_CARTOGRAPHY_TABLE);
					output.insertAfter(JUNGLE_CARTOGRAPHY_TABLE, ACACIA_CARTOGRAPHY_TABLE);
					output.insertAfter(ACACIA_CARTOGRAPHY_TABLE, PALE_OAK_CARTOGRAPHY_TABLE);
					output.insertAfter(PALE_OAK_CARTOGRAPHY_TABLE, MANGROVE_CARTOGRAPHY_TABLE);
					output.insertAfter(MANGROVE_CARTOGRAPHY_TABLE, BAMBOO_CARTOGRAPHY_TABLE);
					output.insertAfter(BAMBOO_CARTOGRAPHY_TABLE, CHERRY_CARTOGRAPHY_TABLE);
					output.insertAfter(CHERRY_CARTOGRAPHY_TABLE, POPLAR_CARTOGRAPHY_TABLE);
					output.insertAfter(POPLAR_CARTOGRAPHY_TABLE, CRIMSON_CARTOGRAPHY_TABLE);
					output.insertAfter(CRIMSON_CARTOGRAPHY_TABLE, WARPED_CARTOGRAPHY_TABLE);
					output.insertAfter(WARPED_CARTOGRAPHY_TABLE, HARDWOOD_CARTOGRAPHY_TABLE);
					output.insertAfter(HARDWOOD_CARTOGRAPHY_TABLE, SOFTWOOD_CARTOGRAPHY_TABLE);
					output.insertAfter(SOFTWOOD_CARTOGRAPHY_TABLE, QUELL_CARTOGRAPHY_TABLE);
					output.insertAfter(QUELL_CARTOGRAPHY_TABLE, THREN_CARTOGRAPHY_TABLE);
					output.insertAfter(THREN_CARTOGRAPHY_TABLE, VESH_CARTOGRAPHY_TABLE);
					output.insertAfter(Items.FLETCHING_TABLE, OAK_FLETCHING_TABLE);
					output.insertAfter(OAK_FLETCHING_TABLE, SPRUCE_FLETCHING_TABLE);
					output.insertAfter(SPRUCE_FLETCHING_TABLE, JUNGLE_FLETCHING_TABLE);
					output.insertAfter(JUNGLE_FLETCHING_TABLE, ACACIA_FLETCHING_TABLE);
					output.insertAfter(ACACIA_FLETCHING_TABLE, DARK_OAK_FLETCHING_TABLE);
					output.insertAfter(DARK_OAK_FLETCHING_TABLE, PALE_OAK_FLETCHING_TABLE);
					output.insertAfter(PALE_OAK_FLETCHING_TABLE, MANGROVE_FLETCHING_TABLE);
					output.insertAfter(MANGROVE_FLETCHING_TABLE, BAMBOO_FLETCHING_TABLE);
					output.insertAfter(BAMBOO_FLETCHING_TABLE, CHERRY_FLETCHING_TABLE);
					output.insertAfter(CHERRY_FLETCHING_TABLE, POPLAR_FLETCHING_TABLE);
					output.insertAfter(POPLAR_FLETCHING_TABLE, CRIMSON_FLETCHING_TABLE);
					output.insertAfter(CRIMSON_FLETCHING_TABLE, WARPED_FLETCHING_TABLE);
					output.insertAfter(WARPED_FLETCHING_TABLE, HARDWOOD_FLETCHING_TABLE);
					output.insertAfter(HARDWOOD_FLETCHING_TABLE, SOFTWOOD_FLETCHING_TABLE);
					output.insertAfter(SOFTWOOD_FLETCHING_TABLE, QUELL_FLETCHING_TABLE);
					output.insertAfter(QUELL_FLETCHING_TABLE, THREN_FLETCHING_TABLE);
					output.insertAfter(THREN_FLETCHING_TABLE, VESH_FLETCHING_TABLE);
					output.insertAfter(Items.SMITHING_TABLE, OAK_SMITHING_TABLE);
					output.insertAfter(OAK_SMITHING_TABLE, SPRUCE_SMITHING_TABLE);
					output.insertAfter(SPRUCE_SMITHING_TABLE, BIRCH_SMITHING_TABLE);
					output.insertAfter(BIRCH_SMITHING_TABLE, JUNGLE_SMITHING_TABLE);
					output.insertAfter(JUNGLE_SMITHING_TABLE, ACACIA_SMITHING_TABLE);
					output.insertAfter(ACACIA_SMITHING_TABLE, PALE_OAK_SMITHING_TABLE);
					output.insertAfter(PALE_OAK_SMITHING_TABLE, MANGROVE_SMITHING_TABLE);
					output.insertAfter(MANGROVE_SMITHING_TABLE, BAMBOO_SMITHING_TABLE);
					output.insertAfter(BAMBOO_SMITHING_TABLE, CHERRY_SMITHING_TABLE);
					output.insertAfter(CHERRY_SMITHING_TABLE, POPLAR_SMITHING_TABLE);
					output.insertAfter(POPLAR_SMITHING_TABLE, CRIMSON_SMITHING_TABLE);
					output.insertAfter(CRIMSON_SMITHING_TABLE, WARPED_SMITHING_TABLE);
					output.insertAfter(WARPED_SMITHING_TABLE, HARDWOOD_SMITHING_TABLE);
					output.insertAfter(HARDWOOD_SMITHING_TABLE, SOFTWOOD_SMITHING_TABLE);
					output.insertAfter(SOFTWOOD_SMITHING_TABLE, QUELL_SMITHING_TABLE);
					output.insertAfter(QUELL_SMITHING_TABLE, THREN_SMITHING_TABLE);
					output.insertAfter(THREN_SMITHING_TABLE, VESH_SMITHING_TABLE);
					output.insertAfter(Items.LOOM, SPRUCE_LOOM);
					output.insertAfter(SPRUCE_LOOM, BIRCH_LOOM);
					output.insertAfter(BIRCH_LOOM, JUNGLE_LOOM);
					output.insertAfter(JUNGLE_LOOM, ACACIA_LOOM);
					output.insertAfter(ACACIA_LOOM, DARK_OAK_LOOM);
					output.insertAfter(DARK_OAK_LOOM, PALE_OAK_LOOM);
					output.insertAfter(PALE_OAK_LOOM, MANGROVE_LOOM);
					output.insertAfter(MANGROVE_LOOM, BAMBOO_LOOM);
					output.insertAfter(BAMBOO_LOOM, CHERRY_LOOM);
					output.insertAfter(CHERRY_LOOM, POPLAR_LOOM);
					output.insertAfter(POPLAR_LOOM, CRIMSON_LOOM);
					output.insertAfter(CRIMSON_LOOM, WARPED_LOOM);
					output.insertAfter(WARPED_LOOM, HARDWOOD_LOOM);
					output.insertAfter(HARDWOOD_LOOM, SOFTWOOD_LOOM);
					output.insertAfter(SOFTWOOD_LOOM, QUELL_LOOM);
					output.insertAfter(QUELL_LOOM, THREN_LOOM);
					output.insertAfter(THREN_LOOM, VESH_LOOM);
					output.insertAfter(Items.LECTERN, SPRUCE_LECTERN);
					output.insertAfter(SPRUCE_LECTERN, BIRCH_LECTERN);
					output.insertAfter(BIRCH_LECTERN, JUNGLE_LECTERN);
					output.insertAfter(JUNGLE_LECTERN, ACACIA_LECTERN);
					output.insertAfter(ACACIA_LECTERN, DARK_OAK_LECTERN);
					output.insertAfter(DARK_OAK_LECTERN, PALE_OAK_LECTERN);
					output.insertAfter(PALE_OAK_LECTERN, MANGROVE_LECTERN);
					output.insertAfter(MANGROVE_LECTERN, BAMBOO_LECTERN);
					output.insertAfter(BAMBOO_LECTERN, CHERRY_LECTERN);
					output.insertAfter(CHERRY_LECTERN, POPLAR_LECTERN);
					output.insertAfter(POPLAR_LECTERN, CRIMSON_LECTERN);
					output.insertAfter(CRIMSON_LECTERN, WARPED_LECTERN);
					output.insertAfter(WARPED_LECTERN, HARDWOOD_LECTERN);
					output.insertAfter(HARDWOOD_LECTERN, SOFTWOOD_LECTERN);
					output.insertAfter(SOFTWOOD_LECTERN, QUELL_LECTERN);
					output.insertAfter(QUELL_LECTERN, THREN_LECTERN);
					output.insertAfter(THREN_LECTERN, VESH_LECTERN);
					output.insertAfter(Items.COMPOSTER, OAK_COMPOSTER);
					output.insertAfter(OAK_COMPOSTER, SPRUCE_COMPOSTER);
					output.insertAfter(SPRUCE_COMPOSTER, BIRCH_COMPOSTER);
					output.insertAfter(BIRCH_COMPOSTER, JUNGLE_COMPOSTER);
					output.insertAfter(JUNGLE_COMPOSTER, ACACIA_COMPOSTER);
					output.insertAfter(ACACIA_COMPOSTER, DARK_OAK_COMPOSTER);
					output.insertAfter(DARK_OAK_COMPOSTER, PALE_OAK_COMPOSTER);
					output.insertAfter(PALE_OAK_COMPOSTER, MANGROVE_COMPOSTER);
					output.insertAfter(MANGROVE_COMPOSTER, BAMBOO_COMPOSTER);
					output.insertAfter(BAMBOO_COMPOSTER, CHERRY_COMPOSTER);
					output.insertAfter(CHERRY_COMPOSTER, POPLAR_COMPOSTER);
					output.insertAfter(POPLAR_COMPOSTER, CRIMSON_COMPOSTER);
					output.insertAfter(CRIMSON_COMPOSTER, WARPED_COMPOSTER);
					output.insertAfter(WARPED_COMPOSTER, HARDWOOD_COMPOSTER);
					output.insertAfter(HARDWOOD_COMPOSTER, SOFTWOOD_COMPOSTER);
					output.insertAfter(SOFTWOOD_COMPOSTER, QUELL_COMPOSTER);
					output.insertAfter(QUELL_COMPOSTER, THREN_COMPOSTER);
					output.insertAfter(THREN_COMPOSTER, VESH_COMPOSTER);
					output.insertAfter(Items.BARREL, OAK_BARREL);
					output.insertAfter(OAK_BARREL, BIRCH_BARREL);
					output.insertAfter(BIRCH_BARREL, JUNGLE_BARREL);
					output.insertAfter(JUNGLE_BARREL, ACACIA_BARREL);
					output.insertAfter(ACACIA_BARREL, DARK_OAK_BARREL);
					output.insertAfter(DARK_OAK_BARREL, PALE_OAK_BARREL);
					output.insertAfter(PALE_OAK_BARREL, MANGROVE_BARREL);
					output.insertAfter(MANGROVE_BARREL, BAMBOO_BARREL);
					output.insertAfter(BAMBOO_BARREL, CHERRY_BARREL);
					output.insertAfter(CHERRY_BARREL, POPLAR_BARREL);
					output.insertAfter(POPLAR_BARREL, CRIMSON_BARREL);
					output.insertAfter(CRIMSON_BARREL, WARPED_BARREL);
					output.insertAfter(WARPED_BARREL, HARDWOOD_BARREL);
					output.insertAfter(HARDWOOD_BARREL, SOFTWOOD_BARREL);
					output.insertAfter(SOFTWOOD_BARREL, QUELL_BARREL);
					output.insertAfter(QUELL_BARREL, THREN_BARREL);
					output.insertAfter(THREN_BARREL, VESH_BARREL);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS)
				.register(output -> {
					output.insertAfter(Items.DROPPER, PLACER);
					output.insertAfter(Items.LEVER, REDSTONE_STRIKER);
					output.insertAfter(Items.TNT, CORE_BURNER);
					output.insertAfter(Items.REDSTONE, COPPER_WIRE);
					output.insertAfter(COPPER_WIRE, EXPOSED_COPPER_WIRE);
					output.insertAfter(EXPOSED_COPPER_WIRE, WEATHERED_COPPER_WIRE);
					output.insertAfter(WEATHERED_COPPER_WIRE, OXIDIZED_COPPER_WIRE);
					output.insertAfter(OXIDIZED_COPPER_WIRE, WAXED_COPPER_WIRE);
					output.insertAfter(WAXED_COPPER_WIRE, WAXED_EXPOSED_COPPER_WIRE);
					output.insertAfter(WAXED_EXPOSED_COPPER_WIRE, WAXED_WEATHERED_COPPER_WIRE);
					output.insertAfter(WAXED_WEATHERED_COPPER_WIRE, WAXED_OXIDIZED_COPPER_WIRE);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
				.register(output -> {
					output.insertAfter(Items.NETHERITE_BOOTS, PLAYER_MASK);
					output.insertBefore(Items.WOODEN_SWORD, FLINT_KNIFE);
					output.insertAfter(FLINT_KNIFE, COPPER_KNIFE);
					output.insertAfter(COPPER_KNIFE, IRON_KNIFE);
					output.insertAfter(IRON_KNIFE, STEEL_KNIFE);
					output.insertAfter(STEEL_KNIFE, GOLDEN_KNIFE);
					output.insertAfter(GOLDEN_KNIFE, DIAMOND_KNIFE);
					output.insertAfter(DIAMOND_KNIFE, NETHERITE_KNIFE);
					output.insertAfter(Items.IRON_SWORD, STEEL_SWORD);
					output.insertAfter(Items.IRON_SPEAR, STEEL_SPEAR);
					output.insertAfter(Items.TURTLE_HELMET, HORNED_LEATHER_HELMET);
					output.insertAfter(HORNED_LEATHER_HELMET, HORNED_CHAINMAIL_HELMET);
					output.insertAfter(HORNED_CHAINMAIL_HELMET, HORNED_COPPER_HELMET);
					output.insertAfter(HORNED_COPPER_HELMET, HORNED_IRON_HELMET);
					output.insertAfter(HORNED_IRON_HELMET, HORNED_STEEL_HELMET);
					output.insertAfter(HORNED_STEEL_HELMET, HORNED_GOLDEN_HELMET);
					output.insertAfter(HORNED_GOLDEN_HELMET, HORNED_DIAMOND_HELMET);
					output.insertAfter(HORNED_DIAMOND_HELMET, HORNED_NETHERITE_HELMET);
					output.insertAfter(HORNED_NETHERITE_HELMET, HORNED_TURTLE_HELMET);
					output.insertAfter(HORNED_TURTLE_HELMET, DANDELION_CROWN);
					output.insertAfter(DANDELION_CROWN, BUTTERCUP_CROWN);
					output.insertAfter(BUTTERCUP_CROWN, POPPY_CROWN);
					output.insertAfter(POPPY_CROWN, BLUE_ORCHID_CROWN);
					output.insertAfter(BLUE_ORCHID_CROWN, ALLIUM_CROWN);
					output.insertAfter(ALLIUM_CROWN, AZURE_BLUET_CROWN);
					output.insertAfter(AZURE_BLUET_CROWN, RED_TULIP_CROWN);
					output.insertAfter(RED_TULIP_CROWN, ORANGE_TULIP_CROWN);
					output.insertAfter(ORANGE_TULIP_CROWN, WHITE_TULIP_CROWN);
					output.insertAfter(WHITE_TULIP_CROWN, PINK_TULIP_CROWN);
					output.insertAfter(PINK_TULIP_CROWN, OXEYE_DAISY_CROWN);
					output.insertAfter(OXEYE_DAISY_CROWN, PINK_DAISY_CROWN);
					output.insertAfter(PINK_DAISY_CROWN, CORNFLOWER_CROWN);
					output.insertAfter(CORNFLOWER_CROWN, LILY_OF_THE_VALLEY_CROWN);
					output.insertAfter(LILY_OF_THE_VALLEY_CROWN, WITHER_ROSE_CROWN);
					output.insertAfter(WITHER_ROSE_CROWN, TORCHFLOWER_CROWN);
					output.insertAfter(TORCHFLOWER_CROWN, CLOSED_EYEBLOSSOM_CROWN);
					output.insertAfter(CLOSED_EYEBLOSSOM_CROWN, OPEN_EYEBLOSSOM_CROWN);
					output.insertAfter(Items.LEATHER_BOOTS, CLOTH_HELMET);
					output.insertAfter(CLOTH_HELMET, CLOTH_CHESTPLATE);
					output.insertAfter(CLOTH_CHESTPLATE, CLOTH_LEGGINGS);
					output.insertAfter(CLOTH_LEGGINGS, CLOTH_BOOTS);
					output.insertAfter(Items.IRON_BOOTS, STEEL_HELMET);
					output.insertAfter(STEEL_HELMET, STEEL_CHESTPLATE);
					output.insertAfter(STEEL_CHESTPLATE, STEEL_LEGGINGS);
					output.insertAfter(STEEL_LEGGINGS, STEEL_BOOTS);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
				.register(output -> {
					output.insertAfter(Items.EXPERIENCE_BOTTLE, XP_BOTTLE);
					output.insertAfter(Items.FLINT, ROCK);
					output.insertAfter(ROCK, FLINT_SHARD);
					output.insertAfter(FLINT_SHARD, BARK);
					output.insertAfter(Items.NAUTILUS_SHELL, SEASHELL);
					output.insertAfter(Items.STICK, PINECONE);
					output.insertAfter(PINECONE, TERMITES);
					output.insertBefore(Items.LEATHER, COW_HIDE);
					output.insertBefore(Items.LEATHER, MOOSHROOM_HIDE);
					output.insertBefore(Items.LEATHER, MOOBLOOM_HIDE);
					output.insertBefore(Items.LEATHER, MOOLIP_HIDE);
					output.insertBefore(Items.LEATHER, PIG_HIDE);
					output.insertBefore(Items.LEATHER, HOGLIN_HIDE);
					output.insertBefore(Items.LEATHER, SHEEP_HIDE);
					output.insertBefore(Items.LEATHER, HORSE_HIDE);
					output.insertBefore(Items.LEATHER, DONKEY_HIDE);
					output.insertBefore(Items.LEATHER, MULE_HIDE);
					output.insertBefore(Items.LEATHER, LLAMA_HIDE);
					output.insertAfter(Items.LEATHER, FAT);
					output.insertAfter(FAT, TALLOW);
					output.insertAfter(TALLOW, GREEN_TEA_LEAVES);
					output.insertAfter(GREEN_TEA_LEAVES, YELLOW_TEA_LEAVES);
					output.insertAfter(YELLOW_TEA_LEAVES, BLACK_TEA_LEAVES);
					output.insertAfter(BLACK_TEA_LEAVES, RED_SNAPNUT_SHELL);
					output.insertAfter(RED_SNAPNUT_SHELL, ORANGE_SNAPNUT_SHELL);
					output.insertAfter(ORANGE_SNAPNUT_SHELL, YELLOW_SNAPNUT_SHELL);
					output.insertAfter(YELLOW_SNAPNUT_SHELL, GREEN_SNAPNUT_SHELL);
					output.insertAfter(GREEN_SNAPNUT_SHELL, BLUE_SNAPNUT_SHELL);
					output.insertAfter(BLUE_SNAPNUT_SHELL, INDIGO_SNAPNUT_SHELL);
					output.insertAfter(INDIGO_SNAPNUT_SHELL, VIOLET_SNAPNUT_SHELL);
					output.insertAfter(Items.WHEAT_SEEDS, TOMATO_SEEDS);
					output.insertAfter(TOMATO_SEEDS, HEMP_SEEDS);
					output.insertAfter(HEMP_SEEDS, CABBAGE_SEEDS);
					output.insertAfter(CABBAGE_SEEDS, LETTUCE_SEEDS);
					output.insertAfter(LETTUCE_SEEDS, TEA_SEEDS);
					output.insertAfter(TEA_SEEDS, RICE);
					output.insertAfter(RICE, RICE_PANICLE);
					output.insertAfter(RICE_PANICLE, STRAW);
					output.insertAfter(STRAW, ROTTEN_TOMATO);
					output.insertAfter(ROTTEN_TOMATO, DOG_FOOD);
					output.insertAfter(DOG_FOOD, HORSE_FEED);
					output.insertAfter(Items.STRING, HEMP_FIBER);
					output.insertAfter(HEMP_FIBER, HEMP_STRING);
					output.insertAfter(HEMP_STRING, ROPE);
					output.insertAfter(ROPE, CLOTH);
					output.insertAfter(Items.STICK, HandleWood.WOODS.stream().map(ToolHandleItem::of).toList());
					output.insertAfter(Items.WHEAT, PIE_CRUST);
					output.insertAfter(Items.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE, PICKAXE_HEAD_CLAY_MOLD);
					output.insertAfter(PICKAXE_HEAD_CLAY_MOLD, AXE_HEAD_CLAY_MOLD);
					output.insertAfter(AXE_HEAD_CLAY_MOLD, SHOVEL_HEAD_CLAY_MOLD);
					output.insertAfter(SHOVEL_HEAD_CLAY_MOLD, HOE_HEAD_CLAY_MOLD);
					output.insertAfter(HOE_HEAD_CLAY_MOLD, SWORD_BLADE_CLAY_MOLD);
					output.insertAfter(SWORD_BLADE_CLAY_MOLD, SWORD_GUARD_CLAY_MOLD);
					output.insertAfter(SWORD_GUARD_CLAY_MOLD, SPEAR_HEAD_CLAY_MOLD);
					output.insertAfter(SPEAR_HEAD_CLAY_MOLD, HELMET_PLATE_CLAY_MOLD);
					output.insertAfter(HELMET_PLATE_CLAY_MOLD, CHESTPLATE_PLATE_CLAY_MOLD);
					output.insertAfter(CHESTPLATE_PLATE_CLAY_MOLD, LEGGINGS_PLATE_CLAY_MOLD);
					output.insertAfter(LEGGINGS_PLATE_CLAY_MOLD, BOOTS_PLATE_CLAY_MOLD);
					output.insertAfter(BOOTS_PLATE_CLAY_MOLD, INGOT_CLAY_MOLD);
					output.insertAfter(INGOT_CLAY_MOLD, NUGGET_CLAY_MOLD);
					output.insertAfter(NUGGET_CLAY_MOLD, BOTTLE_CLAY_MOLD);
					output.insertAfter(BOTTLE_CLAY_MOLD, PICKAXE_HEAD_FIRECLAY_MOLD);
					output.insertAfter(PICKAXE_HEAD_FIRECLAY_MOLD, AXE_HEAD_FIRECLAY_MOLD);
					output.insertAfter(AXE_HEAD_FIRECLAY_MOLD, SHOVEL_HEAD_FIRECLAY_MOLD);
					output.insertAfter(SHOVEL_HEAD_FIRECLAY_MOLD, HOE_HEAD_FIRECLAY_MOLD);
					output.insertAfter(HOE_HEAD_FIRECLAY_MOLD, SWORD_BLADE_FIRECLAY_MOLD);
					output.insertAfter(SWORD_BLADE_FIRECLAY_MOLD, SWORD_GUARD_FIRECLAY_MOLD);
					output.insertAfter(SWORD_GUARD_FIRECLAY_MOLD, SPEAR_HEAD_FIRECLAY_MOLD);
					output.insertAfter(SPEAR_HEAD_FIRECLAY_MOLD, HELMET_PLATE_FIRECLAY_MOLD);
					output.insertAfter(HELMET_PLATE_FIRECLAY_MOLD, CHESTPLATE_PLATE_FIRECLAY_MOLD);
					output.insertAfter(CHESTPLATE_PLATE_FIRECLAY_MOLD, LEGGINGS_PLATE_FIRECLAY_MOLD);
					output.insertAfter(LEGGINGS_PLATE_FIRECLAY_MOLD, BOOTS_PLATE_FIRECLAY_MOLD);
					output.insertAfter(BOOTS_PLATE_FIRECLAY_MOLD, INGOT_FIRECLAY_MOLD);
					output.insertAfter(INGOT_FIRECLAY_MOLD, NUGGET_FIRECLAY_MOLD);
					output.insertAfter(NUGGET_FIRECLAY_MOLD, BOTTLE_FIRECLAY_MOLD);
					output.insertAfter(BOTTLE_FIRECLAY_MOLD, PICKAXE_HEAD_NETHERITE_SCRAP_MOLD);
					output.insertAfter(PICKAXE_HEAD_NETHERITE_SCRAP_MOLD, AXE_HEAD_NETHERITE_SCRAP_MOLD);
					output.insertAfter(AXE_HEAD_NETHERITE_SCRAP_MOLD, SHOVEL_HEAD_NETHERITE_SCRAP_MOLD);
					output.insertAfter(SHOVEL_HEAD_NETHERITE_SCRAP_MOLD, HOE_HEAD_NETHERITE_SCRAP_MOLD);
					output.insertAfter(HOE_HEAD_NETHERITE_SCRAP_MOLD, SWORD_BLADE_NETHERITE_SCRAP_MOLD);
					output.insertAfter(SWORD_BLADE_NETHERITE_SCRAP_MOLD, SWORD_GUARD_NETHERITE_SCRAP_MOLD);
					output.insertAfter(SWORD_GUARD_NETHERITE_SCRAP_MOLD, SPEAR_HEAD_NETHERITE_SCRAP_MOLD);
					output.insertAfter(SPEAR_HEAD_NETHERITE_SCRAP_MOLD, HELMET_PLATE_NETHERITE_SCRAP_MOLD);
					output.insertAfter(HELMET_PLATE_NETHERITE_SCRAP_MOLD, CHESTPLATE_PLATE_NETHERITE_SCRAP_MOLD);
					output.insertAfter(CHESTPLATE_PLATE_NETHERITE_SCRAP_MOLD, LEGGINGS_PLATE_NETHERITE_SCRAP_MOLD);
					output.insertAfter(LEGGINGS_PLATE_NETHERITE_SCRAP_MOLD, BOOTS_PLATE_NETHERITE_SCRAP_MOLD);
					output.insertAfter(BOOTS_PLATE_NETHERITE_SCRAP_MOLD, INGOT_NETHERITE_SCRAP_MOLD);
					output.insertAfter(INGOT_NETHERITE_SCRAP_MOLD, NUGGET_NETHERITE_SCRAP_MOLD);
					output.insertAfter(Items.CLAY_BALL, FIRECLAY_BALL);
					output.insertAfter(Items.BRICK, FIRECLAY_BRICK);
					output.insertAfter(FIRECLAY_BRICK, CINDER_BRICK);
					output.insertAfter(NUGGET_NETHERITE_SCRAP_MOLD, BOTTLE_NETHERITE_SCRAP_MOLD);
					output.insertAfter(BOTTLE_NETHERITE_SCRAP_MOLD, COPPER_PICKAXE_HEAD);
					output.insertAfter(COPPER_PICKAXE_HEAD, COPPER_AXE_HEAD);
					output.insertAfter(COPPER_AXE_HEAD, COPPER_SHOVEL_HEAD);
					output.insertAfter(COPPER_SHOVEL_HEAD, COPPER_HOE_HEAD);
					output.insertAfter(COPPER_HOE_HEAD, COPPER_SWORD_BLADE);
					output.insertAfter(COPPER_SWORD_BLADE, COPPER_SWORD_GUARD);
					output.insertAfter(COPPER_SWORD_GUARD, COPPER_SPEAR_HEAD);
					output.insertAfter(COPPER_SPEAR_HEAD, IRON_PICKAXE_HEAD);
					output.insertAfter(IRON_PICKAXE_HEAD, IRON_AXE_HEAD);
					output.insertAfter(IRON_AXE_HEAD, IRON_SHOVEL_HEAD);
					output.insertAfter(IRON_SHOVEL_HEAD, IRON_HOE_HEAD);
					output.insertAfter(IRON_HOE_HEAD, IRON_SWORD_BLADE);
					output.insertAfter(IRON_SWORD_BLADE, IRON_SWORD_GUARD);
					output.insertAfter(IRON_SWORD_GUARD, IRON_SPEAR_HEAD);
					output.insertAfter(IRON_SPEAR_HEAD, GOLDEN_PICKAXE_HEAD);
					output.insertAfter(GOLDEN_PICKAXE_HEAD, GOLDEN_AXE_HEAD);
					output.insertAfter(GOLDEN_AXE_HEAD, GOLDEN_SHOVEL_HEAD);
					output.insertAfter(GOLDEN_SHOVEL_HEAD, GOLDEN_HOE_HEAD);
					output.insertAfter(GOLDEN_HOE_HEAD, GOLDEN_SWORD_BLADE);
					output.insertAfter(GOLDEN_SWORD_BLADE, GOLDEN_SWORD_GUARD);
					output.insertAfter(GOLDEN_SWORD_GUARD, GOLDEN_SPEAR_HEAD);
					output.insertAfter(GOLDEN_SPEAR_HEAD, NETHERITE_PICKAXE_HEAD);
					output.insertAfter(NETHERITE_PICKAXE_HEAD, NETHERITE_AXE_HEAD);
					output.insertAfter(NETHERITE_AXE_HEAD, NETHERITE_SHOVEL_HEAD);
					output.insertAfter(NETHERITE_SHOVEL_HEAD, NETHERITE_HOE_HEAD);
					output.insertAfter(NETHERITE_HOE_HEAD, NETHERITE_SWORD_BLADE);
					output.insertAfter(NETHERITE_SWORD_BLADE, NETHERITE_SWORD_GUARD);
					output.insertAfter(NETHERITE_SWORD_GUARD, NETHERITE_SPEAR_HEAD);
					output.insertAfter(NETHERITE_SPEAR_HEAD, STEEL_PICKAXE_HEAD);
					output.insertAfter(STEEL_PICKAXE_HEAD, STEEL_AXE_HEAD);
					output.insertAfter(STEEL_AXE_HEAD, STEEL_SHOVEL_HEAD);
					output.insertAfter(STEEL_SHOVEL_HEAD, STEEL_HOE_HEAD);
					output.insertAfter(STEEL_HOE_HEAD, STEEL_SWORD_BLADE);
					output.insertAfter(STEEL_SWORD_BLADE, STEEL_SWORD_GUARD);
					output.insertAfter(STEEL_SWORD_GUARD, STEEL_SPEAR_HEAD);
					output.insertAfter(Items.IRON_INGOT, STEEL_INGOT);
					output.insertAfter(STEEL_INGOT, TIN_INGOT);
					output.insertAfter(TIN_INGOT, ZINC_INGOT);
					output.insertAfter(ZINC_INGOT, NICKEL_INGOT);
					output.insertAfter(NICKEL_INGOT, BRONZE_INGOT);
					output.insertAfter(BRONZE_INGOT, BRASS_INGOT);
					output.insertAfter(BRASS_INGOT, CUPRONICKEL_INGOT);
					output.insertAfter(SPEAR_HEAD_FIRECLAY_MOLD, HAMMER_HEAD_FIRECLAY_MOLD);
					output.insertAfter(HAMMER_HEAD_FIRECLAY_MOLD, DOLABRA_HEAD_FIRECLAY_MOLD);
					output.insertAfter(SPEAR_HEAD_NETHERITE_SCRAP_MOLD, HAMMER_HEAD_NETHERITE_SCRAP_MOLD);
					output.insertAfter(HAMMER_HEAD_NETHERITE_SCRAP_MOLD, DOLABRA_HEAD_NETHERITE_SCRAP_MOLD);
					output.insertAfter(IRON_SPEAR_HEAD, IRON_HAMMER_HEAD);
					output.insertAfter(IRON_HAMMER_HEAD, IRON_DOLABRA_HEAD);
					output.insertAfter(GOLDEN_SPEAR_HEAD, GOLDEN_HAMMER_HEAD);
					output.insertAfter(GOLDEN_HAMMER_HEAD, GOLDEN_DOLABRA_HEAD);
					output.insertAfter(NETHERITE_SPEAR_HEAD, NETHERITE_HAMMER_HEAD);
					output.insertAfter(NETHERITE_HAMMER_HEAD, NETHERITE_DOLABRA_HEAD);
					output.insertAfter(STEEL_SPEAR_HEAD, STEEL_HAMMER_HEAD);
					output.insertAfter(STEEL_HAMMER_HEAD, STEEL_DOLABRA_HEAD);
					output.insertAfter(COPPER_SPEAR_HEAD, COPPER_HELM);
					output.insertAfter(COPPER_HELM, COPPER_CHEST_PLATING);
					output.insertAfter(COPPER_CHEST_PLATING, COPPER_GREAVES);
					output.insertAfter(COPPER_GREAVES, COPPER_SABATONS);
					output.insertAfter(IRON_DOLABRA_HEAD, IRON_HELM);
					output.insertAfter(IRON_HELM, IRON_CHEST_PLATING);
					output.insertAfter(IRON_CHEST_PLATING, IRON_GREAVES);
					output.insertAfter(IRON_GREAVES, IRON_SABATONS);
					output.insertAfter(GOLDEN_DOLABRA_HEAD, GOLDEN_HELM);
					output.insertAfter(GOLDEN_HELM, GOLDEN_CHEST_PLATING);
					output.insertAfter(GOLDEN_CHEST_PLATING, GOLDEN_GREAVES);
					output.insertAfter(GOLDEN_GREAVES, GOLDEN_SABATONS);
					output.insertAfter(STEEL_DOLABRA_HEAD, STEEL_HELM);
					output.insertAfter(STEEL_HELM, STEEL_CHEST_PLATING);
					output.insertAfter(STEEL_CHEST_PLATING, STEEL_GREAVES);
					output.insertAfter(STEEL_GREAVES, STEEL_SABATONS);
					output.insertAfter(SPEAR_HEAD_CLAY_MOLD, KNIFE_BLADE_CLAY_MOLD);
					output.insertAfter(SPEAR_HEAD_FIRECLAY_MOLD, KNIFE_BLADE_FIRECLAY_MOLD);
					output.insertAfter(SPEAR_HEAD_NETHERITE_SCRAP_MOLD, KNIFE_BLADE_NETHERITE_SCRAP_MOLD);
					output.insertAfter(COPPER_SPEAR_HEAD, COPPER_KNIFE_BLADE);
					output.insertAfter(IRON_SPEAR_HEAD, IRON_KNIFE_BLADE);
					output.insertAfter(GOLDEN_SPEAR_HEAD, GOLDEN_KNIFE_BLADE);
					output.insertAfter(NETHERITE_SPEAR_HEAD, NETHERITE_KNIFE_BLADE);
					output.insertAfter(STEEL_SPEAR_HEAD, STEEL_KNIFE_BLADE);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
				.register(output -> {
					output.insertAfter(Items.DRIED_KELP, TERMITE_FUNGUS);
					output.insertAfter(Items.SWEET_BERRIES, BLUEBERRIES);
					output.insertAfter(BLUEBERRIES, STRAWBERRY);
					output.insertAfter(STRAWBERRY, RASPBERRIES);
					output.insertAfter(RASPBERRIES, BLACKBERRIES);
					output.insertAfter(Items.COOKED_COD, COD_FILLET);
					output.insertAfter(Items.BEETROOT, CHILI_PEPPER);
					output.insertAfter(CHILI_PEPPER, COFFEE_CHERRIES);
					output.insertAfter(COFFEE_CHERRIES, ROASTED_COFFEE_BEANS);
					output.insertAfter(COD_FILLET, COOKED_COD_FILLET);
					output.insertAfter(Items.COOKED_SALMON, SALMON_FILLET);
					output.insertAfter(SALMON_FILLET, COOKED_SALMON_FILLET);
					output.insertAfter(COOKED_SALMON_FILLET, LARGEMOUTH_BASS);
					output.insertAfter(LARGEMOUTH_BASS, BLUEGILL);
					output.insertAfter(BLUEGILL, RAINBOW_TROUT);
					output.insertAfter(RAINBOW_TROUT, YELLOW_PERCH);
					output.insertAfter(YELLOW_PERCH, NORTHERN_PIKE);
					output.insertAfter(NORTHERN_PIKE, CATFISH);
					output.insertAfter(CATFISH, CARP);
					output.insertAfter(CARP, STURGEON);
					output.insertAfter(STURGEON, MACKEREL);
					output.insertAfter(MACKEREL, TUNA);
					output.insertAfter(TUNA, HERRING);
					output.insertAfter(HERRING, RED_SNAPPER);
					output.insertAfter(RED_SNAPPER, FLOUNDER);
					output.insertAfter(FLOUNDER, SWORDFISH);
					output.insertAfter(SWORDFISH, PIRANHA);
					output.insertAfter(PIRANHA, ALLIGATOR_GAR);
					output.insertAfter(ALLIGATOR_GAR, KOI);
					output.insertAfter(KOI, LIONFISH);
					output.insertAfter(LIONFISH, ANGLERFISH);
					output.insertAfter(ANGLERFISH, ARCTIC_CHAR);
					output.insertAfter(ARCTIC_CHAR, EEL);
					output.insertAfter(EEL, CAVEFISH);
					output.insertAfter(Items.CARROT, TOMATO);
					output.insertAfter(TOMATO, CABBAGE);
					output.insertAfter(CABBAGE, CABBAGE_LEAF);
					output.insertAfter(CABBAGE_LEAF, LETTUCE);
					output.insertAfter(LETTUCE, LETTUCE_LEAF);
					output.insertAfter(LETTUCE_LEAF, ONION);
					output.insertAfter(ONION, PUMPKIN_SLICE);
					output.insertAfter(PUMPKIN_SLICE, WHEAT_DOUGH);
					output.insertAfter(WHEAT_DOUGH, RAW_PASTA);
					output.insertAfter(RAW_PASTA, MINCED_BEEF);
					output.insertAfter(MINCED_BEEF, BEEF_PATTY);
					output.insertAfter(BEEF_PATTY, BACON);
					output.insertAfter(BACON, CHICKEN_CUTS);
					output.insertAfter(CHICKEN_CUTS, MUTTON_CHOPS);
					output.insertAfter(MUTTON_CHOPS, HAM);
					output.insertAfter(HAM, MILK_BOTTLE);
					output.insertAfter(MILK_BOTTLE, CRACKED_EGG);
					output.insertAfter(CRACKED_EGG, COOKED_BACON);
					output.insertAfter(COOKED_BACON, COOKED_CHICKEN_CUTS);
					output.insertAfter(COOKED_CHICKEN_CUTS, COOKED_MUTTON_CHOPS);
					output.insertAfter(COOKED_MUTTON_CHOPS, SMOKED_HAM);
					output.insertAfter(SMOKED_HAM, COOKED_RICE);
					output.insertAfter(COOKED_RICE, FRIED_EGG);
					output.insertAfter(FRIED_EGG, APPLE_CIDER);
					output.insertAfter(APPLE_CIDER, HOT_COCOA);
					output.insertAfter(HOT_COCOA, MELON_JUICE);
					output.insertAfter(MELON_JUICE, GREEN_TEA);
					output.insertAfter(GREEN_TEA, YELLOW_TEA);
					output.insertAfter(YELLOW_TEA, BLACK_TEA);
					output.insertAfter(BLACK_TEA, TOMATO_SAUCE);
					output.insertAfter(TOMATO_SAUCE, APPLE_PIE_SLICE);
					output.insertAfter(APPLE_PIE_SLICE, CHOCOLATE_PIE_SLICE);
					output.insertAfter(CHOCOLATE_PIE_SLICE, SWEET_BERRY_CHEESECAKE_SLICE);
					output.insertAfter(SWEET_BERRY_CHEESECAKE_SLICE, PUMPKIN_PIE_SLICE);
					output.insertAfter(PUMPKIN_PIE_SLICE, CAKE_SLICE);
					output.insertAfter(CAKE_SLICE, HONEY_COOKIE);
					output.insertAfter(HONEY_COOKIE, SWEET_BERRY_COOKIE);
					output.insertAfter(SWEET_BERRY_COOKIE, MELON_POPSICLE);
					output.insertAfter(MELON_POPSICLE, GLOW_BERRY_CUSTARD);
					output.insertAfter(GLOW_BERRY_CUSTARD, BARBECUE_STICK);
					output.insertAfter(BARBECUE_STICK, BACON_SANDWICH);
					output.insertAfter(BACON_SANDWICH, CHICKEN_SANDWICH);
					output.insertAfter(CHICKEN_SANDWICH, EGG_SANDWICH);
					output.insertAfter(EGG_SANDWICH, HAMBURGER);
					output.insertAfter(HAMBURGER, MUTTON_WRAP);
					output.insertAfter(MUTTON_WRAP, DUMPLINGS);
					output.insertAfter(DUMPLINGS, STUFFED_POTATO);
					output.insertAfter(STUFFED_POTATO, CABBAGE_ROLLS);
					output.insertAfter(CABBAGE_ROLLS, KELP_ROLL);
					output.insertAfter(KELP_ROLL, KELP_ROLL_SLICE);
					output.insertAfter(KELP_ROLL_SLICE, SALMON_ROLL);
					output.insertAfter(SALMON_ROLL, COD_ROLL);
					output.insertAfter(COD_ROLL, BONE_BROTH);
					output.insertAfter(BONE_BROTH, BEEF_STEW);
					output.insertAfter(BEEF_STEW, CHICKEN_SOUP);
					output.insertAfter(CHICKEN_SOUP, VEGETABLE_SOUP);
					output.insertAfter(VEGETABLE_SOUP, FISH_STEW);
					output.insertAfter(FISH_STEW, PUMPKIN_SOUP);
					output.insertAfter(PUMPKIN_SOUP, BAKED_COD_STEW);
					output.insertAfter(BAKED_COD_STEW, NOODLE_SOUP);
					output.insertAfter(NOODLE_SOUP, ONION_SOUP);
					output.insertAfter(ONION_SOUP, FRIED_RICE);
					output.insertAfter(FRIED_RICE, MUSHROOM_RICE);
					output.insertAfter(MUSHROOM_RICE, FRUIT_SALAD);
					output.insertAfter(FRUIT_SALAD, MIXED_SALAD);
					output.insertAfter(MIXED_SALAD, NETHER_SALAD);
					output.insertAfter(NETHER_SALAD, BACON_AND_EGGS);
					output.insertAfter(BACON_AND_EGGS, PASTA_WITH_MEATBALLS);
					output.insertAfter(PASTA_WITH_MEATBALLS, PASTA_WITH_MUTTON_CHOP);
					output.insertAfter(PASTA_WITH_MUTTON_CHOP, ROASTED_MUTTON_CHOPS);
					output.insertAfter(ROASTED_MUTTON_CHOPS, VEGETABLE_NOODLES);
					output.insertAfter(VEGETABLE_NOODLES, STEAK_AND_POTATOES);
					output.insertAfter(STEAK_AND_POTATOES, RATATOUILLE);
					output.insertAfter(RATATOUILLE, SQUID_INK_PASTA);
					output.insertAfter(SQUID_INK_PASTA, GRILLED_SALMON);
					output.insertAfter(GRILLED_SALMON, ROAST_CHICKEN);
					output.insertAfter(ROAST_CHICKEN, STUFFED_PUMPKIN);
					output.insertAfter(STUFFED_PUMPKIN, HONEY_GLAZED_HAM);
					output.insertAfter(HONEY_GLAZED_HAM, SHEPHERDS_PIE);
					output.insertAfter(SHEPHERDS_PIE, GLOW_SALAD);
					output.insertAfter(GLOW_SALAD, APPLE_PIE);
					output.insertAfter(APPLE_PIE, CHOCOLATE_PIE);
					output.insertAfter(CHOCOLATE_PIE, SWEET_BERRY_CHEESECAKE);
					output.insertAfter(SWEET_BERRY_CHEESECAKE, ROAST_CHICKEN_FEAST);
					output.insertAfter(ROAST_CHICKEN_FEAST, STUFFED_PUMPKIN_FEAST);
					output.insertAfter(STUFFED_PUMPKIN_FEAST, HONEY_HAM_FEAST);
					output.insertAfter(HONEY_HAM_FEAST, SHEPHERDS_PIE_FEAST);
					output.insertAfter(SHEPHERDS_PIE_FEAST, SUSHI_PLATTER);
					output.insertAfter(SUSHI_PLATTER, GLOW_SALAD_FEAST);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
				.register(output -> {
					output.insertAfter(STOVE, COOKING_POT);
					output.insertAfter(COOKING_POT, COPPER_TEA_POT);
					output.insertAfter(COPPER_TEA_POT, SKILLET);
					output.insertAfter(SKILLET, CABBAGE_CRATE);
					output.insertAfter(CABBAGE_CRATE, TOMATO_CRATE);
					output.insertAfter(TOMATO_CRATE, ONION_CRATE);
					output.insertAfter(ONION_CRATE, CARROT_CRATE);
					output.insertAfter(CARROT_CRATE, POTATO_CRATE);
					output.insertAfter(POTATO_CRATE, BEETROOT_CRATE);
					output.insertAfter(BEETROOT_CRATE, RICE_BAG);
					output.insertAfter(RICE_BAG, SUGAR_BAG);
					output.insertAfter(SUGAR_BAG, GUNPOWDER_BAG);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS)
				.register(output -> {
					output.insertAfter(Items.FLOWERING_AZALEA_LEAVES, SNAPNUT_LEAVES);
					output.insertAfter(Items.FLOWERING_AZALEA, SNAPNUT_SAPLING);
					output.insertAfter(Items.COCOA_BEANS, RED_SNAPNUT);
					output.insertAfter(RED_SNAPNUT, ORANGE_SNAPNUT);
					output.insertAfter(ORANGE_SNAPNUT, YELLOW_SNAPNUT);
					output.insertAfter(YELLOW_SNAPNUT, GREEN_SNAPNUT);
					output.insertAfter(GREEN_SNAPNUT, BLUE_SNAPNUT);
					output.insertAfter(BLUE_SNAPNUT, INDIGO_SNAPNUT);
					output.insertAfter(INDIGO_SNAPNUT, VIOLET_SNAPNUT);
					output.insertAfter(Items.COARSE_DIRT, TERMITE_MOUND);
					output.insertAfter(TERMITE_MOUND, TERMITE_NEST);
					output.insertAfter(Items.MOSS_BLOCK, LAGOON_TURF);
					output.insertAfter(LAGOON_TURF, LAGOON_LOAM);
					output.insertAfter(LAGOON_LOAM, LAGOON_JELLY);
					output.insertAfter(LAGOON_JELLY, JELLYPALM_LOG);
					output.insertAfter(JELLYPALM_LOG, JELLYPALM_FRONDS);
					output.insertAfter(JELLYPALM_FRONDS, JELLYPALM_SPROUT);
					output.insertAfter(JELLYPALM_SPROUT, REEF_TUFT);
					output.insertAfter(REEF_TUFT, JELLY_STRAND);
					output.insertAfter(Items.CHORUS_FLOWER, QUELLSKIN);
					output.insertAfter(QUELLSKIN, THREN_SOD);
					output.insertAfter(THREN_SOD, VESH_CRUST);
					output.insertAfter(VESH_CRUST, QUELL_STEM);
					output.insertAfter(QUELL_STEM, THREN_STALK);
					output.insertAfter(THREN_STALK, VESH_STEM);
					output.insertAfter(VESH_STEM, QUELL_MEMBRANE);
					output.insertAfter(QUELL_MEMBRANE, QUELL_BLADDER);
					output.insertAfter(QUELL_BLADDER, THREN_LATTICE);
					output.insertAfter(THREN_LATTICE, BLINKPOD);
					output.insertAfter(BLINKPOD, QUELL_BUD);
					output.insertAfter(QUELL_BUD, THREN_SEED);
					output.insertAfter(THREN_SEED, VESH_TENDRIL);
					output.insertAfter(VESH_TENDRIL, SEEPCUP);
					output.insertAfter(SEEPCUP, FILAMENT_TUFT);
					output.insertAfter(FILAMENT_TUFT, COIL_SPROUT);
					output.insertAfter(COIL_SPROUT, WISP_BULB);
					output.insertAfter(WISP_BULB, QUELL_DRIP);
					output.insertAfter(Items.DANDELION, BUTTERCUP);
					output.insertAfter(Items.BUSH, WILD_HEMP);
					output.insertAfter(WILD_HEMP, WILD_CABBAGES);
					output.insertAfter(WILD_CABBAGES, WILD_LETTUCE);
					output.insertAfter(WILD_LETTUCE, WILD_ONIONS);
					output.insertAfter(WILD_ONIONS, WILD_TOMATOES);
					output.insertAfter(WILD_TOMATOES, WILD_CARROTS);
					output.insertAfter(WILD_CARROTS, WILD_POTATOES);
					output.insertAfter(WILD_POTATOES, WILD_BEETROOTS);
					output.insertAfter(WILD_BEETROOTS, WILD_RICE);
					output.insertAfter(WILD_RICE, WILD_WHEAT);
					output.insertAfter(WILD_WHEAT, WILD_COFFEE);
					output.insertAfter(WILD_COFFEE, WILD_TEA_BUSH);
					output.insertAfter(WILD_TEA_BUSH, WILD_PEPPERS);
					output.insertAfter(WILD_PEPPERS, WILD_BLUEBERRIES);
					output.insertAfter(WILD_BLUEBERRIES, WILD_STRAWBERRIES);
					output.insertAfter(WILD_STRAWBERRIES, WILD_RASPBERRIES);
					output.insertAfter(WILD_RASPBERRIES, WILD_BLACKBERRIES);
					output.insertAfter(WILD_RICE, SANDY_SHRUB);
					output.insertAfter(SANDY_SHRUB, RED_MUSHROOM_COLONY);
					output.insertAfter(RED_MUSHROOM_COLONY, BROWN_MUSHROOM_COLONY);
					output.insertAfter(BROWN_MUSHROOM_COLONY, LOAM);
					output.insertAfter(LOAM, COMPOST_HEAP);
					output.insertAfter(COMPOST_HEAP, RICE_BALE);
					output.insertAfter(RICE_BALE, STRAW_BALE);
					output.insertAfter(Items.SUGAR_CANE, REEDS);
					output.insertAfter(Items.CLAY, CLAY_GRAVEL);
					output.insertAfter(Items.MUD, RAW_COB);
					output.insertAfter(Items.OXEYE_DAISY, PINK_DAISY);
					output.insertAfter(Items.JACK_O_LANTERN, CARVED_MELON);
					output.insertAfter(CARVED_MELON, JACK_O_MELON);
					output.insertAfter(Items.SNOW_BLOCK, SNOWMAN_HEAD);
					output.insertAfter(Items.POPLAR_LOG, HARDWOOD_LOG);
					output.insertAfter(HARDWOOD_LOG, SOFTWOOD_LOG);
					output.insertAfter(SOFTWOOD_LOG, MAPLE_LOG);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS)
				.register(output -> {
					output.insertAfter(Blocks.OAK_SLAB, OAK_VERTICAL_SLAB);
					output.insertAfter(Blocks.OAK_TRAPDOOR, OAK_SHUTTER);
					output.insertAfter(Blocks.SPRUCE_TRAPDOOR, SPRUCE_SHUTTER);
					output.insertAfter(Blocks.BIRCH_TRAPDOOR, BIRCH_SHUTTER);
					output.insertAfter(Blocks.JUNGLE_TRAPDOOR, JUNGLE_SHUTTER);
					output.insertAfter(Blocks.ACACIA_TRAPDOOR, ACACIA_SHUTTER);
					output.insertAfter(Blocks.CHERRY_TRAPDOOR, CHERRY_SHUTTER);
					output.insertAfter(Blocks.DARK_OAK_TRAPDOOR, DARK_OAK_SHUTTER);
					output.insertAfter(Blocks.PALE_OAK_TRAPDOOR, PALE_OAK_SHUTTER);
					output.insertAfter(Blocks.MANGROVE_TRAPDOOR, MANGROVE_SHUTTER);
					output.insertAfter(Blocks.POPLAR_TRAPDOOR, POPLAR_SHUTTER);
					output.insertAfter(Blocks.BAMBOO_TRAPDOOR, BAMBOO_SHUTTER);
					output.insertAfter(Blocks.CRIMSON_TRAPDOOR, CRIMSON_SHUTTER);
					output.insertAfter(Blocks.WARPED_TRAPDOOR, WARPED_SHUTTER);
					output.insertAfter(Blocks.SPRUCE_SLAB, SPRUCE_VERTICAL_SLAB);
					output.insertAfter(Blocks.BIRCH_SLAB, BIRCH_VERTICAL_SLAB);
					output.insertAfter(Blocks.JUNGLE_SLAB, JUNGLE_VERTICAL_SLAB);
					output.insertAfter(Blocks.ACACIA_SLAB, ACACIA_VERTICAL_SLAB);
					output.insertAfter(Blocks.DARK_OAK_SLAB, DARK_OAK_VERTICAL_SLAB);
					output.insertAfter(Blocks.MANGROVE_SLAB, MANGROVE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CHERRY_SLAB, CHERRY_VERTICAL_SLAB);
					output.insertAfter(Blocks.PALE_OAK_SLAB, PALE_OAK_VERTICAL_SLAB);
					output.insertAfter(Blocks.POPLAR_SLAB, POPLAR_VERTICAL_SLAB);
					output.insertAfter(Blocks.BAMBOO_SLAB, BAMBOO_VERTICAL_SLAB);
					output.insertAfter(Blocks.BAMBOO_MOSAIC_SLAB, BAMBOO_MOSAIC_VERTICAL_SLAB);
					output.insertAfter(Blocks.CRIMSON_SLAB, CRIMSON_VERTICAL_SLAB);
					output.insertAfter(Blocks.WARPED_SLAB, WARPED_VERTICAL_SLAB);
					output.insertAfter(Blocks.STONE_SLAB, STONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.COBBLESTONE_SLAB, COBBLESTONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.MOSSY_COBBLESTONE_SLAB, MOSSY_COBBLESTONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.SMOOTH_STONE_SLAB, SMOOTH_STONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.STONE_BRICK_SLAB, STONE_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.MOSSY_STONE_BRICK_SLAB, MOSSY_STONE_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.GRANITE_SLAB, GRANITE_VERTICAL_SLAB);
					output.insertAfter(Blocks.POLISHED_GRANITE_SLAB, POLISHED_GRANITE_VERTICAL_SLAB);
					output.insertAfter(Blocks.DIORITE_SLAB, DIORITE_VERTICAL_SLAB);
					output.insertAfter(Blocks.POLISHED_DIORITE_SLAB, POLISHED_DIORITE_VERTICAL_SLAB);
					output.insertAfter(Blocks.ANDESITE_SLAB, ANDESITE_VERTICAL_SLAB);
					output.insertAfter(Blocks.POLISHED_ANDESITE_SLAB, POLISHED_ANDESITE_VERTICAL_SLAB);
					output.insertAfter(Blocks.COBBLED_DEEPSLATE_SLAB, COBBLED_DEEPSLATE_VERTICAL_SLAB);
					output.insertAfter(Blocks.POLISHED_DEEPSLATE_SLAB, POLISHED_DEEPSLATE_VERTICAL_SLAB);
					output.insertAfter(Blocks.DEEPSLATE_BRICK_SLAB, DEEPSLATE_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.DEEPSLATE_TILE_SLAB, DEEPSLATE_TILE_VERTICAL_SLAB);
					output.insertAfter(Blocks.TUFF_SLAB, TUFF_VERTICAL_SLAB);
					output.insertAfter(Blocks.POLISHED_TUFF_SLAB, POLISHED_TUFF_VERTICAL_SLAB);
					output.insertAfter(Blocks.TUFF_BRICK_SLAB, TUFF_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.BRICK_SLAB, BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.MUD_BRICK_SLAB, MUD_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.RESIN_BRICK_SLAB, RESIN_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.SANDSTONE_SLAB, SANDSTONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.SMOOTH_SANDSTONE_SLAB, SMOOTH_SANDSTONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CUT_SANDSTONE_SLAB, CUT_SANDSTONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.RED_SANDSTONE_SLAB, RED_SANDSTONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.SMOOTH_RED_SANDSTONE_SLAB, SMOOTH_RED_SANDSTONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CUT_RED_SANDSTONE_SLAB, CUT_RED_SANDSTONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CINNABAR_SLAB, CINNABAR_VERTICAL_SLAB);
					output.insertAfter(Blocks.POLISHED_CINNABAR_SLAB, POLISHED_CINNABAR_VERTICAL_SLAB);
					output.insertAfter(Blocks.CINNABAR_BRICK_SLAB, CINNABAR_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.SULFUR_SLAB, SULFUR_VERTICAL_SLAB);
					output.insertAfter(Blocks.POLISHED_SULFUR_SLAB, POLISHED_SULFUR_VERTICAL_SLAB);
					output.insertAfter(Blocks.SULFUR_BRICK_SLAB, SULFUR_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.PRISMARINE_SLAB, PRISMARINE_VERTICAL_SLAB);
					output.insertAfter(Blocks.PRISMARINE_BRICK_SLAB, PRISMARINE_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.DARK_PRISMARINE_SLAB, DARK_PRISMARINE_VERTICAL_SLAB);
					output.insertAfter(Blocks.NETHER_BRICK_SLAB, NETHER_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.RED_NETHER_BRICK_SLAB, RED_NETHER_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.BLACKSTONE_SLAB, BLACKSTONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.POLISHED_BLACKSTONE_SLAB, POLISHED_BLACKSTONE_VERTICAL_SLAB);
					output.insertAfter(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.END_STONE_BRICK_SLAB, END_STONE_BRICK_VERTICAL_SLAB);
					output.insertAfter(Blocks.PURPUR_SLAB, PURPUR_VERTICAL_SLAB);
					output.insertAfter(Blocks.QUARTZ_SLAB, QUARTZ_VERTICAL_SLAB);
					output.insertAfter(Blocks.SMOOTH_QUARTZ_SLAB, SMOOTH_QUARTZ_VERTICAL_SLAB);
					output.insertAfter(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED), CUT_COPPER_VERTICAL_SLAB);
					output.insertAfter(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.EXPOSED), EXPOSED_CUT_COPPER_VERTICAL_SLAB);
					output.insertAfter(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.WEATHERED), WEATHERED_CUT_COPPER_VERTICAL_SLAB);
					output.insertAfter(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED), OXIDIZED_CUT_COPPER_VERTICAL_SLAB);
					output.insertAfter(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.UNAFFECTED), WAXED_CUT_COPPER_VERTICAL_SLAB);
					output.insertAfter(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.EXPOSED), WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB);
					output.insertAfter(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.WEATHERED), WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB);
					output.insertAfter(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.OXIDIZED), WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COLORED_BLOCKS)
				.register(output -> {
					output.insertAfter(Items.TINTED_GLASS, REINFORCED_GLASS);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.WHITE), WHITE_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.ORANGE), ORANGE_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.MAGENTA), MAGENTA_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_BLUE), LIGHT_BLUE_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.YELLOW), YELLOW_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.LIME), LIME_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.PINK), PINK_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.GRAY), GRAY_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_GRAY), LIGHT_GRAY_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.CYAN), CYAN_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.PURPLE), PURPLE_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.BLUE), BLUE_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.BROWN), BROWN_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.GREEN), GREEN_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.RED), RED_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.WOOL_SLAB.pick(DyeColor.BLACK), BLACK_WOOL_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.WHITE), WHITE_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.ORANGE), ORANGE_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.MAGENTA), MAGENTA_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_BLUE), LIGHT_BLUE_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.YELLOW), YELLOW_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.LIME), LIME_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.PINK), PINK_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.GRAY), GRAY_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_GRAY), LIGHT_GRAY_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.CYAN), CYAN_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.PURPLE), PURPLE_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.BLUE), BLUE_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.BROWN), BROWN_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.GREEN), GREEN_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.RED), RED_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.CONCRETE_SLAB.pick(DyeColor.BLACK), BLACK_CONCRETE_VERTICAL_SLAB);
					output.insertAfter(Blocks.STRIPPED_OAK_WOOD, OAK_LOG_STAIRS);
					output.insertAfter(OAK_LOG_STAIRS, OAK_LOG_SLAB);
					output.insertAfter(OAK_LOG_SLAB, OAK_LOG_WALL);
					output.insertAfter(OAK_LOG_WALL, STRIPPED_OAK_LOG_STAIRS);
					output.insertAfter(STRIPPED_OAK_LOG_STAIRS, STRIPPED_OAK_LOG_SLAB);
					output.insertAfter(STRIPPED_OAK_LOG_SLAB, STRIPPED_OAK_LOG_WALL);
					output.insertAfter(Blocks.OAK_FENCE, OAK_WALL);
					output.insertAfter(Blocks.STRIPPED_SPRUCE_WOOD, SPRUCE_LOG_STAIRS);
					output.insertAfter(SPRUCE_LOG_STAIRS, SPRUCE_LOG_SLAB);
					output.insertAfter(SPRUCE_LOG_SLAB, SPRUCE_LOG_WALL);
					output.insertAfter(SPRUCE_LOG_WALL, STRIPPED_SPRUCE_LOG_STAIRS);
					output.insertAfter(STRIPPED_SPRUCE_LOG_STAIRS, STRIPPED_SPRUCE_LOG_SLAB);
					output.insertAfter(STRIPPED_SPRUCE_LOG_SLAB, STRIPPED_SPRUCE_LOG_WALL);
					output.insertAfter(Blocks.SPRUCE_FENCE, SPRUCE_WALL);
					output.insertAfter(Blocks.STRIPPED_BIRCH_WOOD, BIRCH_LOG_STAIRS);
					output.insertAfter(BIRCH_LOG_STAIRS, BIRCH_LOG_SLAB);
					output.insertAfter(BIRCH_LOG_SLAB, BIRCH_LOG_WALL);
					output.insertAfter(BIRCH_LOG_WALL, STRIPPED_BIRCH_LOG_STAIRS);
					output.insertAfter(STRIPPED_BIRCH_LOG_STAIRS, STRIPPED_BIRCH_LOG_SLAB);
					output.insertAfter(STRIPPED_BIRCH_LOG_SLAB, STRIPPED_BIRCH_LOG_WALL);
					output.insertAfter(Blocks.BIRCH_FENCE, BIRCH_WALL);
					output.insertAfter(Blocks.STRIPPED_JUNGLE_WOOD, JUNGLE_LOG_STAIRS);
					output.insertAfter(JUNGLE_LOG_STAIRS, JUNGLE_LOG_SLAB);
					output.insertAfter(JUNGLE_LOG_SLAB, JUNGLE_LOG_WALL);
					output.insertAfter(JUNGLE_LOG_WALL, STRIPPED_JUNGLE_LOG_STAIRS);
					output.insertAfter(STRIPPED_JUNGLE_LOG_STAIRS, STRIPPED_JUNGLE_LOG_SLAB);
					output.insertAfter(STRIPPED_JUNGLE_LOG_SLAB, STRIPPED_JUNGLE_LOG_WALL);
					output.insertAfter(Blocks.JUNGLE_FENCE, JUNGLE_WALL);
					output.insertAfter(Blocks.STRIPPED_ACACIA_WOOD, ACACIA_LOG_STAIRS);
					output.insertAfter(ACACIA_LOG_STAIRS, ACACIA_LOG_SLAB);
					output.insertAfter(ACACIA_LOG_SLAB, ACACIA_LOG_WALL);
					output.insertAfter(ACACIA_LOG_WALL, STRIPPED_ACACIA_LOG_STAIRS);
					output.insertAfter(STRIPPED_ACACIA_LOG_STAIRS, STRIPPED_ACACIA_LOG_SLAB);
					output.insertAfter(STRIPPED_ACACIA_LOG_SLAB, STRIPPED_ACACIA_LOG_WALL);
					output.insertAfter(Blocks.ACACIA_FENCE, ACACIA_WALL);
					output.insertAfter(Blocks.STRIPPED_CHERRY_WOOD, CHERRY_LOG_STAIRS);
					output.insertAfter(CHERRY_LOG_STAIRS, CHERRY_LOG_SLAB);
					output.insertAfter(CHERRY_LOG_SLAB, CHERRY_LOG_WALL);
					output.insertAfter(CHERRY_LOG_WALL, STRIPPED_CHERRY_LOG_STAIRS);
					output.insertAfter(STRIPPED_CHERRY_LOG_STAIRS, STRIPPED_CHERRY_LOG_SLAB);
					output.insertAfter(STRIPPED_CHERRY_LOG_SLAB, STRIPPED_CHERRY_LOG_WALL);
					output.insertAfter(Blocks.CHERRY_FENCE, CHERRY_WALL);
					output.insertAfter(Blocks.STRIPPED_DARK_OAK_WOOD, DARK_OAK_LOG_STAIRS);
					output.insertAfter(DARK_OAK_LOG_STAIRS, DARK_OAK_LOG_SLAB);
					output.insertAfter(DARK_OAK_LOG_SLAB, DARK_OAK_LOG_WALL);
					output.insertAfter(DARK_OAK_LOG_WALL, STRIPPED_DARK_OAK_LOG_STAIRS);
					output.insertAfter(STRIPPED_DARK_OAK_LOG_STAIRS, STRIPPED_DARK_OAK_LOG_SLAB);
					output.insertAfter(STRIPPED_DARK_OAK_LOG_SLAB, STRIPPED_DARK_OAK_LOG_WALL);
					output.insertAfter(Blocks.DARK_OAK_FENCE, DARK_OAK_WALL);
					output.insertAfter(Blocks.STRIPPED_PALE_OAK_WOOD, PALE_OAK_LOG_STAIRS);
					output.insertAfter(PALE_OAK_LOG_STAIRS, PALE_OAK_LOG_SLAB);
					output.insertAfter(PALE_OAK_LOG_SLAB, PALE_OAK_LOG_WALL);
					output.insertAfter(PALE_OAK_LOG_WALL, STRIPPED_PALE_OAK_LOG_STAIRS);
					output.insertAfter(STRIPPED_PALE_OAK_LOG_STAIRS, STRIPPED_PALE_OAK_LOG_SLAB);
					output.insertAfter(STRIPPED_PALE_OAK_LOG_SLAB, STRIPPED_PALE_OAK_LOG_WALL);
					output.insertAfter(Blocks.PALE_OAK_FENCE, PALE_OAK_WALL);
					output.insertAfter(Blocks.STRIPPED_MANGROVE_WOOD, MANGROVE_LOG_STAIRS);
					output.insertAfter(MANGROVE_LOG_STAIRS, MANGROVE_LOG_SLAB);
					output.insertAfter(MANGROVE_LOG_SLAB, MANGROVE_LOG_WALL);
					output.insertAfter(MANGROVE_LOG_WALL, STRIPPED_MANGROVE_LOG_STAIRS);
					output.insertAfter(STRIPPED_MANGROVE_LOG_STAIRS, STRIPPED_MANGROVE_LOG_SLAB);
					output.insertAfter(STRIPPED_MANGROVE_LOG_SLAB, STRIPPED_MANGROVE_LOG_WALL);
					output.insertAfter(Blocks.MANGROVE_FENCE, MANGROVE_WALL);
					output.insertAfter(Blocks.STRIPPED_POPLAR_WOOD, POPLAR_LOG_STAIRS);
					output.insertAfter(POPLAR_LOG_STAIRS, POPLAR_LOG_SLAB);
					output.insertAfter(POPLAR_LOG_SLAB, POPLAR_LOG_WALL);
					output.insertAfter(POPLAR_LOG_WALL, STRIPPED_POPLAR_LOG_STAIRS);
					output.insertAfter(STRIPPED_POPLAR_LOG_STAIRS, STRIPPED_POPLAR_LOG_SLAB);
					output.insertAfter(STRIPPED_POPLAR_LOG_SLAB, STRIPPED_POPLAR_LOG_WALL);
					output.insertAfter(Blocks.POPLAR_FENCE, POPLAR_WALL);
					output.insertAfter(Items.POPLAR_BUTTON, HARDWOOD_LOG);
					output.insertAfter(HARDWOOD_LOG, STRIPPED_HARDWOOD_LOG);
					output.insertAfter(STRIPPED_HARDWOOD_LOG, SOFTWOOD_LOG);
					output.insertAfter(STRIPPED_HARDWOOD_LOG, HARDWOOD_PLANKS);
					output.insertAfter(HARDWOOD_PLANKS, HARDWOOD_STAIRS);
					output.insertAfter(HARDWOOD_STAIRS, HARDWOOD_SLAB);
					output.insertAfter(HARDWOOD_SLAB, HARDWOOD_VERTICAL_SLAB);
					output.insertAfter(HARDWOOD_VERTICAL_SLAB, HARDWOOD_FENCE);
					output.insertAfter(HARDWOOD_FENCE, HARDWOOD_WALL);
					output.insertAfter(HARDWOOD_WALL, HARDWOOD_FENCE_GATE);
					output.insertAfter(HARDWOOD_FENCE_GATE, HARDWOOD_DOOR);
					output.insertAfter(HARDWOOD_DOOR, HARDWOOD_TRAPDOOR);
					output.insertAfter(HARDWOOD_TRAPDOOR, HARDWOOD_SHUTTER);
					output.insertAfter(HARDWOOD_SHUTTER, HARDWOOD_PRESSURE_PLATE);
					output.insertAfter(HARDWOOD_PRESSURE_PLATE, HARDWOOD_BUTTON);
					output.insertAfter(SOFTWOOD_LOG, STRIPPED_SOFTWOOD_LOG);
					output.insertAfter(STRIPPED_SOFTWOOD_LOG, SOFTWOOD_PLANKS);
					output.insertAfter(SOFTWOOD_PLANKS, SOFTWOOD_STAIRS);
					output.insertAfter(SOFTWOOD_STAIRS, SOFTWOOD_SLAB);
					output.insertAfter(SOFTWOOD_SLAB, SOFTWOOD_VERTICAL_SLAB);
					output.insertAfter(SOFTWOOD_VERTICAL_SLAB, SOFTWOOD_FENCE);
					output.insertAfter(SOFTWOOD_FENCE, SOFTWOOD_WALL);
					output.insertAfter(SOFTWOOD_WALL, SOFTWOOD_FENCE_GATE);
					output.insertAfter(SOFTWOOD_FENCE_GATE, SOFTWOOD_DOOR);
					output.insertAfter(SOFTWOOD_DOOR, SOFTWOOD_TRAPDOOR);
					output.insertAfter(SOFTWOOD_TRAPDOOR, SOFTWOOD_SHUTTER);
					output.insertAfter(SOFTWOOD_SHUTTER, SOFTWOOD_PRESSURE_PLATE);
					output.insertAfter(SOFTWOOD_PRESSURE_PLATE, SOFTWOOD_BUTTON);
					output.insertAfter(STRIPPED_HARDWOOD_LOG, HARDWOOD_LOG_STAIRS);
					output.insertAfter(HARDWOOD_LOG_STAIRS, HARDWOOD_LOG_SLAB);
					output.insertAfter(HARDWOOD_LOG_SLAB, HARDWOOD_LOG_WALL);
					output.insertAfter(HARDWOOD_LOG_WALL, STRIPPED_HARDWOOD_LOG_STAIRS);
					output.insertAfter(STRIPPED_HARDWOOD_LOG_STAIRS, STRIPPED_HARDWOOD_LOG_SLAB);
					output.insertAfter(STRIPPED_HARDWOOD_LOG_SLAB, STRIPPED_HARDWOOD_LOG_WALL);
					output.insertAfter(STRIPPED_SOFTWOOD_LOG, SOFTWOOD_LOG_STAIRS);
					output.insertAfter(SOFTWOOD_LOG_STAIRS, SOFTWOOD_LOG_SLAB);
					output.insertAfter(SOFTWOOD_LOG_SLAB, SOFTWOOD_LOG_WALL);
					output.insertAfter(SOFTWOOD_LOG_WALL, STRIPPED_SOFTWOOD_LOG_STAIRS);
					output.insertAfter(STRIPPED_SOFTWOOD_LOG_STAIRS, STRIPPED_SOFTWOOD_LOG_SLAB);
					output.insertAfter(STRIPPED_SOFTWOOD_LOG_SLAB, STRIPPED_SOFTWOOD_LOG_WALL);
					output.insertAfter(SOFTWOOD_BUTTON, MAPLE_LOG);
					output.insertAfter(MAPLE_LOG, STRIPPED_MAPLE_LOG);
					output.insertAfter(STRIPPED_MAPLE_LOG, MAPLE_WOOD);
					output.insertAfter(MAPLE_WOOD, STRIPPED_MAPLE_WOOD);
					output.insertAfter(STRIPPED_MAPLE_WOOD, MAPLE_LOG_STAIRS);
					output.insertAfter(MAPLE_LOG_STAIRS, MAPLE_LOG_SLAB);
					output.insertAfter(MAPLE_LOG_SLAB, MAPLE_LOG_WALL);
					output.insertAfter(MAPLE_LOG_WALL, STRIPPED_MAPLE_LOG_STAIRS);
					output.insertAfter(STRIPPED_MAPLE_LOG_STAIRS, STRIPPED_MAPLE_LOG_SLAB);
					output.insertAfter(STRIPPED_MAPLE_LOG_SLAB, STRIPPED_MAPLE_LOG_WALL);
					output.insertAfter(STRIPPED_MAPLE_LOG_WALL, MAPLE_PLANKS);
					output.insertAfter(MAPLE_PLANKS, MAPLE_STAIRS);
					output.insertAfter(MAPLE_STAIRS, MAPLE_SLAB);
					output.insertAfter(MAPLE_SLAB, MAPLE_VERTICAL_SLAB);
					output.insertAfter(MAPLE_VERTICAL_SLAB, MAPLE_FENCE);
					output.insertAfter(MAPLE_FENCE, MAPLE_WALL);
					output.insertAfter(MAPLE_WALL, MAPLE_FENCE_GATE);
					output.insertAfter(MAPLE_FENCE_GATE, MAPLE_DOOR);
					output.insertAfter(MAPLE_DOOR, MAPLE_TRAPDOOR);
					output.insertAfter(MAPLE_TRAPDOOR, MAPLE_SHUTTER);
					output.insertAfter(MAPLE_SHUTTER, MAPLE_PRESSURE_PLATE);
					output.insertAfter(MAPLE_PRESSURE_PLATE, MAPLE_BUTTON);
					output.insertAfter(Blocks.STRIPPED_BAMBOO_BLOCK, BAMBOO_BLOCK_STAIRS);
					output.insertAfter(BAMBOO_BLOCK_STAIRS, BAMBOO_BLOCK_SLAB);
					output.insertAfter(BAMBOO_BLOCK_SLAB, BAMBOO_BLOCK_WALL);
					output.insertAfter(BAMBOO_BLOCK_WALL, STRIPPED_BAMBOO_BLOCK_STAIRS);
					output.insertAfter(STRIPPED_BAMBOO_BLOCK_STAIRS, STRIPPED_BAMBOO_BLOCK_SLAB);
					output.insertAfter(STRIPPED_BAMBOO_BLOCK_SLAB, STRIPPED_BAMBOO_BLOCK_WALL);
					output.insertAfter(Blocks.BAMBOO_FENCE, BAMBOO_WALL);
					output.insertAfter(Blocks.STRIPPED_CRIMSON_HYPHAE, CRIMSON_STEM_STAIRS);
					output.insertAfter(CRIMSON_STEM_STAIRS, CRIMSON_STEM_SLAB);
					output.insertAfter(CRIMSON_STEM_SLAB, CRIMSON_STEM_WALL);
					output.insertAfter(CRIMSON_STEM_WALL, STRIPPED_CRIMSON_STEM_STAIRS);
					output.insertAfter(STRIPPED_CRIMSON_STEM_STAIRS, STRIPPED_CRIMSON_STEM_SLAB);
					output.insertAfter(STRIPPED_CRIMSON_STEM_SLAB, STRIPPED_CRIMSON_STEM_WALL);
					output.insertAfter(Blocks.CRIMSON_FENCE, CRIMSON_WALL);
					output.insertAfter(Blocks.STRIPPED_WARPED_HYPHAE, WARPED_STEM_STAIRS);
					output.insertAfter(WARPED_STEM_STAIRS, WARPED_STEM_SLAB);
					output.insertAfter(WARPED_STEM_SLAB, WARPED_STEM_WALL);
					output.insertAfter(WARPED_STEM_WALL, STRIPPED_WARPED_STEM_STAIRS);
					output.insertAfter(STRIPPED_WARPED_STEM_STAIRS, STRIPPED_WARPED_STEM_SLAB);
					output.insertAfter(STRIPPED_WARPED_STEM_SLAB, STRIPPED_WARPED_STEM_WALL);
					output.insertAfter(Blocks.WARPED_FENCE, WARPED_WALL);
					output.insertAfter(STRIPPED_OAK_LOG_WALL, OAK_STUMP);
					output.insertAfter(OAK_STUMP, STRIPPED_OAK_STUMP);
					output.insertAfter(STRIPPED_SPRUCE_LOG_WALL, SPRUCE_STUMP);
					output.insertAfter(SPRUCE_STUMP, STRIPPED_SPRUCE_STUMP);
					output.insertAfter(STRIPPED_BIRCH_LOG_WALL, BIRCH_STUMP);
					output.insertAfter(BIRCH_STUMP, STRIPPED_BIRCH_STUMP);
					output.insertAfter(STRIPPED_JUNGLE_LOG_WALL, JUNGLE_STUMP);
					output.insertAfter(JUNGLE_STUMP, STRIPPED_JUNGLE_STUMP);
					output.insertAfter(STRIPPED_ACACIA_LOG_WALL, ACACIA_STUMP);
					output.insertAfter(ACACIA_STUMP, STRIPPED_ACACIA_STUMP);
					output.insertAfter(STRIPPED_CHERRY_LOG_WALL, CHERRY_STUMP);
					output.insertAfter(CHERRY_STUMP, STRIPPED_CHERRY_STUMP);
					output.insertAfter(STRIPPED_DARK_OAK_LOG_WALL, DARK_OAK_STUMP);
					output.insertAfter(DARK_OAK_STUMP, STRIPPED_DARK_OAK_STUMP);
					output.insertAfter(STRIPPED_PALE_OAK_LOG_WALL, PALE_OAK_STUMP);
					output.insertAfter(PALE_OAK_STUMP, STRIPPED_PALE_OAK_STUMP);
					output.insertAfter(STRIPPED_MANGROVE_LOG_WALL, MANGROVE_STUMP);
					output.insertAfter(MANGROVE_STUMP, STRIPPED_MANGROVE_STUMP);
					output.insertAfter(STRIPPED_POPLAR_LOG_WALL, POPLAR_STUMP);
					output.insertAfter(POPLAR_STUMP, STRIPPED_POPLAR_STUMP);
					output.insertAfter(STRIPPED_CRIMSON_STEM_WALL, CRIMSON_STUMP);
					output.insertAfter(CRIMSON_STUMP, STRIPPED_CRIMSON_STUMP);
					output.insertAfter(STRIPPED_WARPED_STEM_WALL, WARPED_STUMP);
					output.insertAfter(WARPED_STUMP, STRIPPED_WARPED_STUMP);
					output.insertAfter(STRIPPED_HARDWOOD_LOG_WALL, HARDWOOD_STUMP);
					output.insertAfter(HARDWOOD_STUMP, STRIPPED_HARDWOOD_STUMP);
					output.insertAfter(STRIPPED_SOFTWOOD_LOG_WALL, SOFTWOOD_STUMP);
					output.insertAfter(SOFTWOOD_STUMP, STRIPPED_SOFTWOOD_STUMP);
				});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS)
				.register(output -> {
					output.insertAfter(Items.SLIME_SPAWN_EGG, TROPICAL_SLIME_SPAWN_EGG);
					output.insertAfter(Items.MOOSHROOM_SPAWN_EGG, MOOBLOOM_SPAWN_EGG);
					output.insertAfter(MOOBLOOM_SPAWN_EGG, MOOLIP_SPAWN_EGG);
					output.insertAfter(Items.BAT_SPAWN_EGG, BUTTERFLY_SPAWN_EGG);
					output.insertAfter(Items.COW_SPAWN_EGG, CRAB_SPAWN_EGG);
					output.insertAfter(Items.POLAR_BEAR_SPAWN_EGG, BROWN_BEAR_SPAWN_EGG);
					output.insertAfter(Items.TROPICAL_FISH_SPAWN_EGG, LARGEMOUTH_BASS_SPAWN_EGG);
					output.insertAfter(LARGEMOUTH_BASS_SPAWN_EGG, BLUEGILL_SPAWN_EGG);
					output.insertAfter(BLUEGILL_SPAWN_EGG, RAINBOW_TROUT_SPAWN_EGG);
					output.insertAfter(RAINBOW_TROUT_SPAWN_EGG, YELLOW_PERCH_SPAWN_EGG);
					output.insertAfter(YELLOW_PERCH_SPAWN_EGG, NORTHERN_PIKE_SPAWN_EGG);
					output.insertAfter(NORTHERN_PIKE_SPAWN_EGG, CATFISH_SPAWN_EGG);
					output.insertAfter(CATFISH_SPAWN_EGG, CARP_SPAWN_EGG);
					output.insertAfter(CARP_SPAWN_EGG, STURGEON_SPAWN_EGG);
					output.insertAfter(STURGEON_SPAWN_EGG, MACKEREL_SPAWN_EGG);
					output.insertAfter(MACKEREL_SPAWN_EGG, TUNA_SPAWN_EGG);
					output.insertAfter(TUNA_SPAWN_EGG, HERRING_SPAWN_EGG);
					output.insertAfter(HERRING_SPAWN_EGG, RED_SNAPPER_SPAWN_EGG);
					output.insertAfter(RED_SNAPPER_SPAWN_EGG, FLOUNDER_SPAWN_EGG);
					output.insertAfter(FLOUNDER_SPAWN_EGG, SWORDFISH_SPAWN_EGG);
					output.insertAfter(SWORDFISH_SPAWN_EGG, PIRANHA_SPAWN_EGG);
					output.insertAfter(PIRANHA_SPAWN_EGG, ALLIGATOR_GAR_SPAWN_EGG);
					output.insertAfter(ALLIGATOR_GAR_SPAWN_EGG, KOI_SPAWN_EGG);
					output.insertAfter(KOI_SPAWN_EGG, LIONFISH_SPAWN_EGG);
					output.insertAfter(LIONFISH_SPAWN_EGG, ANGLERFISH_SPAWN_EGG);
					output.insertAfter(ANGLERFISH_SPAWN_EGG, ARCTIC_CHAR_SPAWN_EGG);
					output.insertAfter(ARCTIC_CHAR_SPAWN_EGG, EEL_SPAWN_EGG);
					output.insertAfter(EEL_SPAWN_EGG, CAVEFISH_SPAWN_EGG);
					output.insertAfter(Items.HUSK_SPAWN_EGG, ICEOLOGER_SPAWN_EGG);
					output.insertAfter(Items.SNOW_GOLEM_SPAWN_EGG, SNOWMAN_SPAWN_EGG);
					output.insertAfter(SNOWMAN_SPAWN_EGG, FROZEN_SNOWMAN_SPAWN_EGG);
					output.insertAfter(FROZEN_SNOWMAN_SPAWN_EGG, BLUE_ICE_SNOWMAN_SPAWN_EGG);
				});
	}

	private ReticulaItems() {
	}
}
