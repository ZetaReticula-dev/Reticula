package usa.reticula.blocks;

import usa.reticula.blocks.custom.power_armor.PowerArmorBlock;
import usa.reticula.blocks.custom.power_armor.PowerSuit;
import usa.reticula.blocks.custom.motion.ShaftBlock;
import usa.reticula.blocks.custom.motion.WheelBlock;
import usa.reticula.blocks.custom.motion.GearboxBlock;
import usa.reticula.blocks.custom.motion.ClutchBlock;
import usa.reticula.blocks.custom.motion.HandCrankBlock;
import usa.reticula.blocks.custom.motion.WaterWheelBlock;
import usa.reticula.blocks.custom.motion.WindmillBlock;
import usa.reticula.blocks.custom.motion.SailBlock;
import usa.reticula.blocks.custom.motion.DynamoBlock;
import usa.reticula.blocks.custom.motion.MotorBlock;
import usa.reticula.blocks.custom.power.BatteryBlock;
import usa.reticula.blocks.custom.power.BreakerBlock;
import usa.reticula.blocks.custom.power.PowerSwitchBlock;
import usa.reticula.blocks.custom.power.PowerCableBlock;
import usa.reticula.blocks.custom.power.MeterBlock;
import usa.reticula.blocks.custom.pipes.PipeLineBlock;
import usa.reticula.blocks.custom.pipes.ValveBlock;
import usa.reticula.blocks.custom.pipes.PumpBlock;
import usa.reticula.blocks.custom.belt.BeltBlock;
import usa.reticula.blocks.custom.belt.ExtractorBlock;
import usa.reticula.blocks.custom.belt.SplitterBlock;
import usa.reticula.blocks.custom.workshop.WorkshopBlock;
import usa.reticula.blocks.custom.electric.ElectricBlock;
import usa.reticula.blocks.custom.blast_furnace.ElectricBlastFurnaceBlock;
import usa.reticula.blocks.custom.blast_furnace.FurnaceCasingBlock;
import usa.reticula.blocks.custom.blast_furnace.FurnaceHatchBlock;
import usa.reticula.blocks.custom.blast_furnace.EnergyHatchBlock;
import usa.reticula.blocks.custom.blast_furnace.HeatingCoilBlock;
import usa.reticula.blocks.custom.machine.MachineKind;
import usa.reticula.blocks.custom.machine.MachineControlsBlock;
import usa.reticula.blocks.custom.machine.ItemHatchBlock;
import usa.reticula.blocks.custom.machine.PipeHatchBlock;
import usa.reticula.blocks.custom.machine.PowerHatchBlock;
import usa.reticula.blocks.custom.machine.WorkingBlock;
import usa.reticula.blocks.custom.machine.ThinBlock;
import usa.reticula.blocks.custom.motion.ShaftBearingBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MudBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.HayBlock;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.DryVegetationBlock;
import usa.reticula.blocks.custom.cooking.SkilletBlock;
import usa.reticula.blocks.custom.cooking.TeaPotBlock;
import usa.reticula.blocks.custom.cooking.CookingPotBlock;
import usa.reticula.blocks.custom.farming.*;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.LandPathTypeRegistry;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.sawmill.SawmillBlock;
import usa.reticula.blocks.custom.enchanting.EnchantingInfuserBlock;
import usa.reticula.blocks.custom.BackpackBlock;
import usa.reticula.blocks.custom.ender.ThemedEndPortalFrameBlock;
import usa.reticula.blocks.custom.end.BlinkpodBlock;
import usa.reticula.blocks.custom.end.EndPlantBlock;
import usa.reticula.blocks.custom.end.EndSaplingBlock;
import usa.reticula.blocks.custom.end.EndSodBlock;
import usa.reticula.blocks.custom.end.QuellDripBlock;
import usa.reticula.blocks.custom.end.QuellDripPlantBlock;
import usa.reticula.blocks.custom.end.QuellMembraneBlock;
import usa.reticula.blocks.custom.end.WispBulbBlock;
import usa.reticula.blocks.custom.BarkBasketBlock;
import usa.reticula.blocks.custom.CoreBurnerBlock;
import usa.reticula.blocks.custom.PackagedBlock;
import usa.reticula.blocks.custom.CraftingBenchBlock;
import usa.reticula.blocks.custom.cutting.CuttingBoardBlock;
import usa.reticula.blocks.custom.RedstoneSparkBlock;
import usa.reticula.blocks.custom.*;
import usa.reticula.blocks.custom.termites.TermiteMoundBlock;
import usa.reticula.blocks.custom.termites.TermiteNestBlock;
import usa.reticula.blocks.custom.smelting.CastingBlock;
import usa.reticula.blocks.custom.smelting.CastingChannelBlock;
import usa.reticula.blocks.custom.smelting.FaucetBlock;
import usa.reticula.blocks.custom.smelting.MoltenMetalBlock;
import usa.reticula.blocks.custom.smelting.SmelterDrainBlock;
import usa.reticula.blocks.custom.smelting.SmelterControlBlock;
import usa.reticula.blocks.custom.smelting.SmelterHeaterBlock;
import usa.reticula.blocks.custom.smelting.SmelterMoltenMetalBlock;
import usa.reticula.blocks.custom.smelting.SmelterTankBlock;
import usa.reticula.blocks.custom.fluid_tank.FluidTankBlock;
import usa.reticula.blocks.custom.lagoon.JellyStrandBlock;
import usa.reticula.blocks.custom.lagoon.JellypalmSproutBlock;
import usa.reticula.blocks.custom.lagoon.LagoonPlantBlock;
import usa.reticula.blocks.custom.lagoon.LagoonTurfBlock;
import usa.reticula.blocks.custom.xp_tank.XpTankBlock;
import usa.reticula.blocks.custom.smelting.SmelterTier;
import usa.reticula.fluids.ReticulaFluids;
import usa.reticula.items.ReticulaItems;
import usa.reticula.sounds.ReticulaSounds;
import usa.reticula.worldgen.ReticulaConfiguredFeatures;

public class ReticulaBlocks {
	public static final Block SPRUCE_CRAFTING_TABLE;
	public static final Block BIRCH_CRAFTING_TABLE;
	public static final Block JUNGLE_CRAFTING_TABLE;
	public static final Block ACACIA_CRAFTING_TABLE;
	public static final Block DARK_OAK_CRAFTING_TABLE;
	public static final Block PALE_OAK_CRAFTING_TABLE;
	public static final Block MANGROVE_CRAFTING_TABLE;
	public static final Block BAMBOO_CRAFTING_TABLE;
	public static final Block CHERRY_CRAFTING_TABLE;
	public static final Block POPLAR_CRAFTING_TABLE;
	public static final Block CRIMSON_CRAFTING_TABLE;
	public static final Block WARPED_CRAFTING_TABLE;
	public static final Block HARDWOOD_CRAFTING_TABLE;
	public static final Block SOFTWOOD_CRAFTING_TABLE;
	public static final Block QUELL_CRAFTING_TABLE;
	public static final Block THREN_CRAFTING_TABLE;
	public static final Block VESH_CRAFTING_TABLE;
	public static final Block OAK_CHEST;
	public static final Block SPRUCE_CHEST;
	public static final Block BIRCH_CHEST;
	public static final Block JUNGLE_CHEST;
	public static final Block ACACIA_CHEST;
	public static final Block DARK_OAK_CHEST;
	public static final Block PALE_OAK_CHEST;
	public static final Block MANGROVE_CHEST;
	public static final Block BAMBOO_CHEST;
	public static final Block CHERRY_CHEST;
	public static final Block CRIMSON_CHEST;
	public static final Block WARPED_CHEST;
	public static final Block HARDWOOD_CHEST;
	public static final Block SOFTWOOD_CHEST;
	public static final Block QUELL_CHEST;
	public static final Block THREN_CHEST;
	public static final Block VESH_CHEST;
	public static final Block OAK_CARTOGRAPHY_TABLE;
	public static final Block SPRUCE_CARTOGRAPHY_TABLE;
	public static final Block BIRCH_CARTOGRAPHY_TABLE;
	public static final Block JUNGLE_CARTOGRAPHY_TABLE;
	public static final Block ACACIA_CARTOGRAPHY_TABLE;
	public static final Block PALE_OAK_CARTOGRAPHY_TABLE;
	public static final Block MANGROVE_CARTOGRAPHY_TABLE;
	public static final Block BAMBOO_CARTOGRAPHY_TABLE;
	public static final Block CHERRY_CARTOGRAPHY_TABLE;
	public static final Block POPLAR_CARTOGRAPHY_TABLE;
	public static final Block CRIMSON_CARTOGRAPHY_TABLE;
	public static final Block WARPED_CARTOGRAPHY_TABLE;
	public static final Block HARDWOOD_CARTOGRAPHY_TABLE;
	public static final Block SOFTWOOD_CARTOGRAPHY_TABLE;
	public static final Block QUELL_CARTOGRAPHY_TABLE;
	public static final Block THREN_CARTOGRAPHY_TABLE;
	public static final Block VESH_CARTOGRAPHY_TABLE;
	public static final Block OAK_FLETCHING_TABLE;
	public static final Block SPRUCE_FLETCHING_TABLE;
	public static final Block JUNGLE_FLETCHING_TABLE;
	public static final Block ACACIA_FLETCHING_TABLE;
	public static final Block DARK_OAK_FLETCHING_TABLE;
	public static final Block PALE_OAK_FLETCHING_TABLE;
	public static final Block MANGROVE_FLETCHING_TABLE;
	public static final Block BAMBOO_FLETCHING_TABLE;
	public static final Block CHERRY_FLETCHING_TABLE;
	public static final Block POPLAR_FLETCHING_TABLE;
	public static final Block CRIMSON_FLETCHING_TABLE;
	public static final Block WARPED_FLETCHING_TABLE;
	public static final Block HARDWOOD_FLETCHING_TABLE;
	public static final Block SOFTWOOD_FLETCHING_TABLE;
	public static final Block QUELL_FLETCHING_TABLE;
	public static final Block THREN_FLETCHING_TABLE;
	public static final Block VESH_FLETCHING_TABLE;
	public static final Block OAK_SMITHING_TABLE;
	public static final Block SPRUCE_SMITHING_TABLE;
	public static final Block BIRCH_SMITHING_TABLE;
	public static final Block JUNGLE_SMITHING_TABLE;
	public static final Block ACACIA_SMITHING_TABLE;
	public static final Block PALE_OAK_SMITHING_TABLE;
	public static final Block MANGROVE_SMITHING_TABLE;
	public static final Block BAMBOO_SMITHING_TABLE;
	public static final Block CHERRY_SMITHING_TABLE;
	public static final Block POPLAR_SMITHING_TABLE;
	public static final Block CRIMSON_SMITHING_TABLE;
	public static final Block WARPED_SMITHING_TABLE;
	public static final Block HARDWOOD_SMITHING_TABLE;
	public static final Block SOFTWOOD_SMITHING_TABLE;
	public static final Block QUELL_SMITHING_TABLE;
	public static final Block THREN_SMITHING_TABLE;
	public static final Block VESH_SMITHING_TABLE;
	public static final Block SPRUCE_LOOM;
	public static final Block BIRCH_LOOM;
	public static final Block JUNGLE_LOOM;
	public static final Block ACACIA_LOOM;
	public static final Block DARK_OAK_LOOM;
	public static final Block PALE_OAK_LOOM;
	public static final Block MANGROVE_LOOM;
	public static final Block BAMBOO_LOOM;
	public static final Block CHERRY_LOOM;
	public static final Block POPLAR_LOOM;
	public static final Block CRIMSON_LOOM;
	public static final Block WARPED_LOOM;
	public static final Block HARDWOOD_LOOM;
	public static final Block SOFTWOOD_LOOM;
	public static final Block QUELL_LOOM;
	public static final Block THREN_LOOM;
	public static final Block VESH_LOOM;
	public static final Block SPRUCE_LECTERN;
	public static final Block BIRCH_LECTERN;
	public static final Block JUNGLE_LECTERN;
	public static final Block ACACIA_LECTERN;
	public static final Block DARK_OAK_LECTERN;
	public static final Block PALE_OAK_LECTERN;
	public static final Block MANGROVE_LECTERN;
	public static final Block BAMBOO_LECTERN;
	public static final Block CHERRY_LECTERN;
	public static final Block POPLAR_LECTERN;
	public static final Block CRIMSON_LECTERN;
	public static final Block WARPED_LECTERN;
	public static final Block HARDWOOD_LECTERN;
	public static final Block SOFTWOOD_LECTERN;
	public static final Block QUELL_LECTERN;
	public static final Block THREN_LECTERN;
	public static final Block VESH_LECTERN;
	public static final Block OAK_COMPOSTER;
	public static final Block SPRUCE_COMPOSTER;
	public static final Block BIRCH_COMPOSTER;
	public static final Block JUNGLE_COMPOSTER;
	public static final Block ACACIA_COMPOSTER;
	public static final Block DARK_OAK_COMPOSTER;
	public static final Block PALE_OAK_COMPOSTER;
	public static final Block MANGROVE_COMPOSTER;
	public static final Block BAMBOO_COMPOSTER;
	public static final Block CHERRY_COMPOSTER;
	public static final Block POPLAR_COMPOSTER;
	public static final Block CRIMSON_COMPOSTER;
	public static final Block WARPED_COMPOSTER;
	public static final Block HARDWOOD_COMPOSTER;
	public static final Block SOFTWOOD_COMPOSTER;
	public static final Block QUELL_COMPOSTER;
	public static final Block THREN_COMPOSTER;
	public static final Block VESH_COMPOSTER;
	public static final Block OAK_BARREL;
	public static final Block BIRCH_BARREL;
	public static final Block JUNGLE_BARREL;
	public static final Block ACACIA_BARREL;
	public static final Block DARK_OAK_BARREL;
	public static final Block PALE_OAK_BARREL;
	public static final Block MANGROVE_BARREL;
	public static final Block BAMBOO_BARREL;
	public static final Block CHERRY_BARREL;
	public static final Block POPLAR_BARREL;
	public static final Block CRIMSON_BARREL;
	public static final Block WARPED_BARREL;
	public static final Block HARDWOOD_BARREL;
	public static final Block SOFTWOOD_BARREL;
	public static final Block QUELL_BARREL;
	public static final Block THREN_BARREL;
	public static final Block VESH_BARREL;
	public static final Block PUMPKIN_PIE;
	public static final Block TOMATO_CROP;
	public static final Block ROPE;
	public static final Block TRELLIS;
	public static final Block HEMP_CROP;
	public static final Block WILD_HEMP;
	public static final Block CABBAGE_CROP;
	public static final Block LETTUCE_CROP;
	public static final Block ONION_CROP;
	public static final Block RICE_CROP;
	public static final Block RICE_PANICLES;
	public static final Block WILD_CABBAGES;
	public static final Block WILD_LETTUCE;
	public static final Block WILD_ONIONS;
	public static final Block WILD_WHEAT;
	public static final Block WILD_COFFEE;
	public static final Block SMALL_TEA_BUSH;
	public static final Block TEA_BUSH;
	public static final Block WILD_TEA_BUSH;
	public static final Block WILD_PEPPERS;
	public static final Block WILD_BLUEBERRIES;
	public static final Block WILD_STRAWBERRIES;
	public static final Block WILD_RASPBERRIES;
	public static final Block WILD_BLACKBERRIES;
	public static final Block WILD_TOMATOES;
	public static final Block WILD_CARROTS;
	public static final Block WILD_POTATOES;
	public static final Block WILD_BEETROOTS;
	public static final Block WILD_RICE;
	public static final Block SANDY_SHRUB;
	public static final Block LOAM;
	public static final Block LOAM_FARMLAND;
	public static final Block COMPOST_HEAP;
	public static final Block RED_MUSHROOM_COLONY;
	public static final Block BROWN_MUSHROOM_COLONY;
	public static final Block CABBAGE_CRATE;
	public static final Block TOMATO_CRATE;
	public static final Block ONION_CRATE;
	public static final Block CARROT_CRATE;
	public static final Block POTATO_CRATE;
	public static final Block BEETROOT_CRATE;
	public static final Block RICE_BAG;
	public static final Block SUGAR_BAG;
	public static final Block GUNPOWDER_BAG;
	public static final Block RICE_BALE;
	public static final Block STRAW_BALE;
	public static final Block APPLE_PIE;
	public static final Block CHOCOLATE_PIE;
	public static final Block SWEET_BERRY_CHEESECAKE;
	public static final Block ROAST_CHICKEN_FEAST;
	public static final Block STUFFED_PUMPKIN_FEAST;
	public static final Block HONEY_HAM_FEAST;
	public static final Block SHEPHERDS_PIE_FEAST;
	public static final Block SUSHI_PLATTER;
	public static final Block GLOW_SALAD_FEAST;
	public static final Block COOKING_POT;
	public static final Block COPPER_TEA_POT;
	public static final Block SKILLET;
	public static final Block REEDS;
	public static final Block STATUE;
	public static final Block CARVED_MELON;
	public static final Block JACK_O_MELON;
	public static final Block SNOWMAN_HEAD;
	public static final Block OAK_SHUTTER;
	public static final Block SPRUCE_SHUTTER;
	public static final Block BIRCH_SHUTTER;
	public static final Block JUNGLE_SHUTTER;
	public static final Block ACACIA_SHUTTER;
	public static final Block CHERRY_SHUTTER;
	public static final Block DARK_OAK_SHUTTER;
	public static final Block PALE_OAK_SHUTTER;
	public static final Block MANGROVE_SHUTTER;
	public static final Block POPLAR_SHUTTER;
	public static final Block BAMBOO_SHUTTER;
	public static final Block CRIMSON_SHUTTER;
	public static final Block WARPED_SHUTTER;
	public static final Block HARDWOOD_LOG;
	public static final Block SOFTWOOD_LOG;
	public static final Block STRIPPED_HARDWOOD_LOG;
	public static final Block STRIPPED_SOFTWOOD_LOG;
	public static final Block HARDWOOD_PLANKS;
	public static final Block SOFTWOOD_PLANKS;
	public static final Block HARDWOOD_DOOR;
	public static final Block HARDWOOD_TRAPDOOR;
	public static final Block HARDWOOD_SHUTTER;
	public static final Block HARDWOOD_STAIRS;
	public static final Block HARDWOOD_SLAB;
	public static final Block HARDWOOD_VERTICAL_SLAB;
	public static final Block HARDWOOD_FENCE;
	public static final Block HARDWOOD_FENCE_GATE;
	public static final Block HARDWOOD_BUTTON;
	public static final Block HARDWOOD_PRESSURE_PLATE;
	public static final Block HARDWOOD_WALL;
	public static final Block SOFTWOOD_DOOR;
	public static final Block QUELL_DOOR;
	public static final Block THREN_DOOR;
	public static final Block VESH_DOOR;
	public static final Block SOFTWOOD_TRAPDOOR;
	public static final Block QUELL_TRAPDOOR;
	public static final Block THREN_TRAPDOOR;
	public static final Block VESH_TRAPDOOR;
	public static final Block SOFTWOOD_SHUTTER;
	public static final Block QUELL_SHUTTER;
	public static final Block THREN_SHUTTER;
	public static final Block VESH_SHUTTER;
	public static final Block SOFTWOOD_STAIRS;
	public static final Block QUELL_STAIRS;
	public static final Block THREN_STAIRS;
	public static final Block VESH_STAIRS;
	public static final Block SOFTWOOD_SLAB;
	public static final Block QUELL_SLAB;
	public static final Block THREN_SLAB;
	public static final Block VESH_SLAB;
	public static final Block SOFTWOOD_VERTICAL_SLAB;
	public static final Block QUELL_VERTICAL_SLAB;
	public static final Block THREN_VERTICAL_SLAB;
	public static final Block VESH_VERTICAL_SLAB;
	public static final Block SOFTWOOD_FENCE;
	public static final Block QUELL_FENCE;
	public static final Block THREN_FENCE;
	public static final Block VESH_FENCE;
	public static final Block SOFTWOOD_FENCE_GATE;
	public static final Block QUELL_FENCE_GATE;
	public static final Block THREN_FENCE_GATE;
	public static final Block VESH_FENCE_GATE;
	public static final Block SOFTWOOD_BUTTON;
	public static final Block QUELL_BUTTON;
	public static final Block THREN_BUTTON;
	public static final Block VESH_BUTTON;
	public static final Block SOFTWOOD_PRESSURE_PLATE;
	public static final Block QUELL_PRESSURE_PLATE;
	public static final Block THREN_PRESSURE_PLATE;
	public static final Block VESH_PRESSURE_PLATE;
	public static final Block SOFTWOOD_WALL;
	public static final Block QUELL_WALL;
	public static final Block THREN_WALL;
	public static final Block VESH_WALL;
	public static final Block FLOWERING_APPLE_LEAVES;
	public static final Block APPLE_LEAVES;
	public static final Block HANGING_APPLE;
	public static final Block APPLE_SAPLING;
	public static final Block SNAPNUT_LEAVES;
	public static final Block SNAPNUT_SAPLING;
	public static final Block HANGING_RED_SNAPNUT;
	public static final Block HANGING_ORANGE_SNAPNUT;
	public static final Block HANGING_YELLOW_SNAPNUT;
	public static final Block HANGING_GREEN_SNAPNUT;
	public static final Block HANGING_BLUE_SNAPNUT;
	public static final Block HANGING_INDIGO_SNAPNUT;
	public static final Block HANGING_VIOLET_SNAPNUT;
	public static final Block LAGOON_TURF;
	public static final Block LAGOON_LOAM;
	public static final Block LAGOON_JELLY;
	public static final Block JELLYPALM_LOG;
	public static final Block JELLYPALM_WOOD;
	public static final Block STRIPPED_JELLYPALM_LOG;
	public static final Block STRIPPED_JELLYPALM_WOOD;
	public static final Block JELLYPALM_PLANKS;
	public static final Block JELLYPALM_FRONDS;
	public static final Block JELLYPALM_SPROUT;
	public static final Block REEF_TUFT;
	public static final Block JELLY_STRAND;
	public static final Block QUELLSKIN;
	public static final Block QUELL_STEM;
	public static final Block QUELL_WOOD;
	public static final Block STRIPPED_QUELL_STEM;
	public static final Block STRIPPED_QUELL_WOOD;
	public static final Block QUELL_PLANKS;
	public static final Block QUELL_MEMBRANE;
	public static final Block QUELL_BLADDER;
	public static final Block QUELL_DRIP;
	public static final Block QUELL_DRIP_PLANT;
	public static final Block QUELL_BUD;
	public static final Block SEEPCUP;
	public static final Block THREN_SOD;
	public static final Block THREN_STALK;
	public static final Block THREN_WOOD;
	public static final Block STRIPPED_THREN_STALK;
	public static final Block STRIPPED_THREN_WOOD;
	public static final Block THREN_PLANKS;
	public static final Block THREN_LATTICE;
	public static final Block THREN_SEED;
	public static final Block WISP_BULB;
	public static final Block FILAMENT_TUFT;
	public static final Block VESH_CRUST;
	public static final Block VESH_STEM;
	public static final Block VESH_WOOD;
	public static final Block STRIPPED_VESH_STEM;
	public static final Block STRIPPED_VESH_WOOD;
	public static final Block VESH_PLANKS;
	public static final Block BLINKPOD;
	public static final Block VESH_TENDRIL;
	public static final Block COIL_SPROUT;
	public static final Block BUTTERCUP;
	public static final Block POTTED_BUTTERCUP;
	public static final Block PINK_DAISY;
	public static final Block POTTED_PINK_DAISY;
	public static final Block MAPLE_PLANKS;
	public static final Block MAPLE_LOG;
	public static final Block STRIPPED_MAPLE_LOG;
	public static final Block MAPLE_WOOD;
	public static final Block STRIPPED_MAPLE_WOOD;
	public static final Block MAPLE_DOOR;
	public static final Block MAPLE_TRAPDOOR;
	public static final Block MAPLE_SHUTTER;
	public static final Block MAPLE_STAIRS;
	public static final Block MAPLE_SLAB;
	public static final Block MAPLE_VERTICAL_SLAB;
	public static final Block MAPLE_FENCE;
	public static final Block MAPLE_FENCE_GATE;
	public static final Block MAPLE_BUTTON;
	public static final Block MAPLE_PRESSURE_PLATE;
	public static final Block STOVE;
	public static final Block BARK_BASKET;
	public static final Block BACKPACK;
	public static final Block PACKAGED_BLOCK;
	public static final Block TABLE_CLOTH;
	public static final Block THEMED_END_PORTAL_FRAME;
	public static final Block OAK_CUTTING_BOARD;
	public static final Block SPRUCE_CUTTING_BOARD;
	public static final Block BIRCH_CUTTING_BOARD;
	public static final Block JUNGLE_CUTTING_BOARD;
	public static final Block ACACIA_CUTTING_BOARD;
	public static final Block CHERRY_CUTTING_BOARD;
	public static final Block DARK_OAK_CUTTING_BOARD;
	public static final Block PALE_OAK_CUTTING_BOARD;
	public static final Block MANGROVE_CUTTING_BOARD;
	public static final Block POPLAR_CUTTING_BOARD;
	public static final Block BAMBOO_CUTTING_BOARD;
	public static final Block CRIMSON_CUTTING_BOARD;
	public static final Block WARPED_CUTTING_BOARD;
	public static final Block HARDWOOD_CUTTING_BOARD;
	public static final Block SOFTWOOD_CUTTING_BOARD;
	public static final Block QUELL_CUTTING_BOARD;
	public static final Block THREN_CUTTING_BOARD;
	public static final Block VESH_CUTTING_BOARD;
	public static final Block MAPLE_CUTTING_BOARD;
	public static final Block RAW_COB;
	public static final Block COB;
	public static final Block COB_BRICKS;
	public static final Block CLAY_GRAVEL;
	public static final Block CLAY_FURNACE;
	public static final Block LOOSE_ROCK;
	public static final Block LOOSE_FLINT;
	public static final Block MOSSY_LOOSE_ROCK;
	public static final Block SANDSTONE_LOOSE_ROCK;
	public static final Block RED_SANDSTONE_LOOSE_ROCK;
	public static final Block DEEPSLATE_LOOSE_ROCK;
	public static final Block BLACKSTONE_LOOSE_ROCK;
	public static final Block END_STONE_LOOSE_ROCK;
	public static final Block TWIGS;
	public static final Block BONE_PILE;
	public static final Block MOLEHILL;
	public static final Block FROSTED_LOOSE_ROCK;
	public static final Block TERMITE_MOUND;
	public static final Block TERMITE_NEST;
	public static final Block CHEWED_LOG;
	public static final Block SEASHELLS;
	public static final Block CRAB_EGGS;
	public static final Block PINECONES;
	public static final Block CORE_BURNER;
	public static final Block TOOL_BENCH;
	public static final Block CRAFTING_BENCH;
	public static final Block SAWMILL;
	public static final Block ASSEMBLY_ANVIL;
	public static final Block ENCHANTING_INFUSER;
	public static final Block BRICK_FURNACE;
	public static final Block BRICK_DRAIN;
	public static final Block BRICK_HEATER;
	public static final Block MUD_BRICK_FURNACE;
	public static final Block MUD_BRICK_DRAIN;
	public static final Block MUD_BRICK_HEATER;
	public static final Block FIRECLAY_BRICKS;
	public static final Block FIRECLAY_SMELTER;
	public static final Block FIRECLAY_DRAIN;
	public static final Block FIRECLAY_FUEL_TANK;
	public static final Block CINDER_BRICKS;
	public static final Block CINDER_SMELTER;
	public static final Block CINDER_DRAIN;
	public static final Block CINDER_FUEL_TANK;
	public static final Block CASTING_TABLE;
	public static final Block CASTING_BASIN;
	public static final Block FAUCET;
	public static final Block CASTING_CHANNEL;
	public static final Block SMELTER_MOLTEN_METAL;
	public static final Block VOID_BRINE;
	public static final Block MOLTEN_COPPER;
	public static final Block MOLTEN_GOLD;
	public static final Block MOLTEN_IRON;
	public static final Block MOLTEN_DEBRIS;
	public static final Block MOLTEN_NETHERITE;
	public static final Block MOLTEN_STEEL;
	public static final Block MOLTEN_GLASS;
	public static final Block STEEL_BLOCK;
	public static final Block BATTERY;
	public static final Block POWER_CABLE;
	public static final Block HEAVY_CABLE;
	public static final Block BREAKER;
	public static final Block POWER_SWITCH;
	public static final Block METER;
	public static final Block SHAFT;
	public static final Block SMALL_GEAR;
	public static final Block LARGE_GEAR;
	public static final Block GEARBOX;
	public static final Block CLUTCH;
	public static final Block FLYWHEEL;
	public static final Block HAND_CRANK;
	public static final Block WATER_WHEEL;
	public static final Block WINDMILL;
	public static final Block SAIL;
	public static final Block DYNAMO;
	public static final Block MOTOR;
	public static final Block PIPE;
	public static final Block VALVE;
	public static final Block PUMP;
	public static final Block BELT;
	public static final Block EXTRACTOR;
	public static final Block SPLITTER;
	public static final Block CRUSHER;
	public static final Block WASHER;
	public static final Block PRESS;
	public static final Block LATHE;
	public static final Block WIRE_MILL;
	public static final Block WINDER;
	public static final Block ASSEMBLER;
	public static final Block STEEL_ELECTRIC_BLAST_FURNACE;
	public static final Block STEEL_FURNACE_CASING;
	public static final Block STEEL_INPUT_HATCH;
	public static final Block STEEL_OUTPUT_HATCH;
	public static final Block STEEL_ENERGY_HATCH;
	public static final HeatingCoilBlock CUPRONICKEL_HEATING_COIL;
	public static final Block COPPER_POWER_ARMOR;
	public static final Block STEEL_CASING;
	public static final Block RIBBED_CASING;
	public static final Block LID_CASING;
	public static final Block MACHINE_CONTROLS;
	public static final Block ITEM_HATCH;
	public static final Block PIPE_HATCH;
	public static final Block POWER_HATCH;
	public static final Block SHAFT_BEARING;
	public static final Block GUIDE_RAIL;
	public static final Block HAMMER_WEIGHT;
	public static final Block HAMMER_ANVIL;
	public static final Block WINDING_DRUM;
	public static final Block WIRE_SPOOL;
	public static final Block WIRE_FEEDER;
	public static final Block FURNACE_TAP;
	public static final Block FURNACE_DOOR;
	public static final Block SCRAP_HATCH;
	public static final Block ROD_PORT;
	public static final Block GRAPHITE_ROD;
	public static final Block ROD_CLAMP;
	public static final Block COPPER_BAR;
	public static final Block TIN_ORE;
	public static final Block DEEPSLATE_TIN_ORE;
	public static final Block ZINC_ORE;
	public static final Block DEEPSLATE_ZINC_ORE;
	public static final Block NICKEL_ORE;
	public static final Block DEEPSLATE_NICKEL_ORE;
	public static final Block TIN_BLOCK;
	public static final Block ZINC_BLOCK;
	public static final Block NICKEL_BLOCK;
	public static final Block CUPRONICKEL_BLOCK;
	public static final Block BRONZE_BLOCK;
	public static final Block BRASS_BLOCK;
	public static final Block BRASS_LANTERN;
	public static final Block CUT_BRASS;
	public static final Block CUT_BRASS_STAIRS;
	public static final Block CUT_BRASS_SLAB;
	public static final Block CUT_BRASS_VERTICAL_SLAB;
	public static final Block MOLTEN_TIN;
	public static final Block MOLTEN_ZINC;
	public static final Block MOLTEN_NICKEL;
	public static final Block MOLTEN_BRONZE;
	public static final Block MOLTEN_BRASS;
	public static final Block MOLTEN_CUPRONICKEL;
	public static final Block REINFORCED_GLASS;
	public static final Block CAMPFIRE_KINDLING;
	public static final Block CRANK_RECORD_PLAYER;
	public static final Block PLACER;
	public static final Block COPPER_FLUID_TANK;
	public static final Block XP_TANK;
	public static final Block COPPER_WIRE;
	public static final Block EXPOSED_COPPER_WIRE;
	public static final Block WEATHERED_COPPER_WIRE;
	public static final Block OXIDIZED_COPPER_WIRE;
	public static final Block WAXED_COPPER_WIRE;
	public static final Block WAXED_EXPOSED_COPPER_WIRE;
	public static final Block WAXED_WEATHERED_COPPER_WIRE;
	public static final Block WAXED_OXIDIZED_COPPER_WIRE;
	public static final Block REDSTONE_SPARK;
	public static final Block CHAIR;
	public static final Block TALL_CHAIR;
	public static final Block OAK_VERTICAL_SLAB;
	public static final Block SPRUCE_VERTICAL_SLAB;
	public static final Block BIRCH_VERTICAL_SLAB;
	public static final Block JUNGLE_VERTICAL_SLAB;
	public static final Block ACACIA_VERTICAL_SLAB;
	public static final Block DARK_OAK_VERTICAL_SLAB;
	public static final Block MANGROVE_VERTICAL_SLAB;
	public static final Block CHERRY_VERTICAL_SLAB;
	public static final Block PALE_OAK_VERTICAL_SLAB;
	public static final Block POPLAR_VERTICAL_SLAB;
	public static final Block BAMBOO_VERTICAL_SLAB;
	public static final Block BAMBOO_MOSAIC_VERTICAL_SLAB;
	public static final Block CRIMSON_VERTICAL_SLAB;
	public static final Block WARPED_VERTICAL_SLAB;
	public static final Block STONE_VERTICAL_SLAB;
	public static final Block COBBLESTONE_VERTICAL_SLAB;
	public static final Block MOSSY_COBBLESTONE_VERTICAL_SLAB;
	public static final Block SMOOTH_STONE_VERTICAL_SLAB;
	public static final Block STONE_BRICK_VERTICAL_SLAB;
	public static final Block MOSSY_STONE_BRICK_VERTICAL_SLAB;
	public static final Block GRANITE_VERTICAL_SLAB;
	public static final Block POLISHED_GRANITE_VERTICAL_SLAB;
	public static final Block DIORITE_VERTICAL_SLAB;
	public static final Block POLISHED_DIORITE_VERTICAL_SLAB;
	public static final Block ANDESITE_VERTICAL_SLAB;
	public static final Block POLISHED_ANDESITE_VERTICAL_SLAB;
	public static final Block COBBLED_DEEPSLATE_VERTICAL_SLAB;
	public static final Block POLISHED_DEEPSLATE_VERTICAL_SLAB;
	public static final Block DEEPSLATE_BRICK_VERTICAL_SLAB;
	public static final Block DEEPSLATE_TILE_VERTICAL_SLAB;
	public static final Block TUFF_VERTICAL_SLAB;
	public static final Block POLISHED_TUFF_VERTICAL_SLAB;
	public static final Block TUFF_BRICK_VERTICAL_SLAB;
	public static final Block BRICK_VERTICAL_SLAB;
	public static final Block MUD_BRICK_VERTICAL_SLAB;
	public static final Block RESIN_BRICK_VERTICAL_SLAB;
	public static final Block SANDSTONE_VERTICAL_SLAB;
	public static final Block SMOOTH_SANDSTONE_VERTICAL_SLAB;
	public static final Block CUT_SANDSTONE_VERTICAL_SLAB;
	public static final Block RED_SANDSTONE_VERTICAL_SLAB;
	public static final Block SMOOTH_RED_SANDSTONE_VERTICAL_SLAB;
	public static final Block CUT_RED_SANDSTONE_VERTICAL_SLAB;
	public static final Block CINNABAR_VERTICAL_SLAB;
	public static final Block POLISHED_CINNABAR_VERTICAL_SLAB;
	public static final Block CINNABAR_BRICK_VERTICAL_SLAB;
	public static final Block SULFUR_VERTICAL_SLAB;
	public static final Block POLISHED_SULFUR_VERTICAL_SLAB;
	public static final Block SULFUR_BRICK_VERTICAL_SLAB;
	public static final Block PRISMARINE_VERTICAL_SLAB;
	public static final Block PRISMARINE_BRICK_VERTICAL_SLAB;
	public static final Block DARK_PRISMARINE_VERTICAL_SLAB;
	public static final Block NETHER_BRICK_VERTICAL_SLAB;
	public static final Block RED_NETHER_BRICK_VERTICAL_SLAB;
	public static final Block BLACKSTONE_VERTICAL_SLAB;
	public static final Block POLISHED_BLACKSTONE_VERTICAL_SLAB;
	public static final Block POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB;
	public static final Block END_STONE_BRICK_VERTICAL_SLAB;
	public static final Block PURPUR_VERTICAL_SLAB;
	public static final Block QUARTZ_VERTICAL_SLAB;
	public static final Block SMOOTH_QUARTZ_VERTICAL_SLAB;
	public static final Block CUT_COPPER_VERTICAL_SLAB;
	public static final Block EXPOSED_CUT_COPPER_VERTICAL_SLAB;
	public static final Block WEATHERED_CUT_COPPER_VERTICAL_SLAB;
	public static final Block OXIDIZED_CUT_COPPER_VERTICAL_SLAB;
	public static final Block WAXED_CUT_COPPER_VERTICAL_SLAB;
	public static final Block WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB;
	public static final Block WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB;
	public static final Block WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB;
	public static final Block WHITE_WOOL_VERTICAL_SLAB;
	public static final Block ORANGE_WOOL_VERTICAL_SLAB;
	public static final Block MAGENTA_WOOL_VERTICAL_SLAB;
	public static final Block LIGHT_BLUE_WOOL_VERTICAL_SLAB;
	public static final Block YELLOW_WOOL_VERTICAL_SLAB;
	public static final Block LIME_WOOL_VERTICAL_SLAB;
	public static final Block PINK_WOOL_VERTICAL_SLAB;
	public static final Block GRAY_WOOL_VERTICAL_SLAB;
	public static final Block LIGHT_GRAY_WOOL_VERTICAL_SLAB;
	public static final Block CYAN_WOOL_VERTICAL_SLAB;
	public static final Block PURPLE_WOOL_VERTICAL_SLAB;
	public static final Block BLUE_WOOL_VERTICAL_SLAB;
	public static final Block BROWN_WOOL_VERTICAL_SLAB;
	public static final Block GREEN_WOOL_VERTICAL_SLAB;
	public static final Block RED_WOOL_VERTICAL_SLAB;
	public static final Block BLACK_WOOL_VERTICAL_SLAB;
	public static final Block WHITE_CONCRETE_VERTICAL_SLAB;
	public static final Block ORANGE_CONCRETE_VERTICAL_SLAB;
	public static final Block MAGENTA_CONCRETE_VERTICAL_SLAB;
	public static final Block LIGHT_BLUE_CONCRETE_VERTICAL_SLAB;
	public static final Block YELLOW_CONCRETE_VERTICAL_SLAB;
	public static final Block LIME_CONCRETE_VERTICAL_SLAB;
	public static final Block PINK_CONCRETE_VERTICAL_SLAB;
	public static final Block GRAY_CONCRETE_VERTICAL_SLAB;
	public static final Block LIGHT_GRAY_CONCRETE_VERTICAL_SLAB;
	public static final Block CYAN_CONCRETE_VERTICAL_SLAB;
	public static final Block PURPLE_CONCRETE_VERTICAL_SLAB;
	public static final Block BLUE_CONCRETE_VERTICAL_SLAB;
	public static final Block BROWN_CONCRETE_VERTICAL_SLAB;
	public static final Block GREEN_CONCRETE_VERTICAL_SLAB;
	public static final Block RED_CONCRETE_VERTICAL_SLAB;
	public static final Block BLACK_CONCRETE_VERTICAL_SLAB;
	public static final Block OAK_LOG_STAIRS;
	public static final Block OAK_LOG_SLAB;
	public static final Block OAK_LOG_WALL;
	public static final Block STRIPPED_OAK_LOG_STAIRS;
	public static final Block STRIPPED_OAK_LOG_SLAB;
	public static final Block STRIPPED_OAK_LOG_WALL;
	public static final Block OAK_WALL;
	public static final Block SPRUCE_LOG_STAIRS;
	public static final Block SPRUCE_LOG_SLAB;
	public static final Block SPRUCE_LOG_WALL;
	public static final Block STRIPPED_SPRUCE_LOG_STAIRS;
	public static final Block STRIPPED_SPRUCE_LOG_SLAB;
	public static final Block STRIPPED_SPRUCE_LOG_WALL;
	public static final Block SPRUCE_WALL;
	public static final Block BIRCH_LOG_STAIRS;
	public static final Block BIRCH_LOG_SLAB;
	public static final Block BIRCH_LOG_WALL;
	public static final Block STRIPPED_BIRCH_LOG_STAIRS;
	public static final Block STRIPPED_BIRCH_LOG_SLAB;
	public static final Block STRIPPED_BIRCH_LOG_WALL;
	public static final Block BIRCH_WALL;
	public static final Block JUNGLE_LOG_STAIRS;
	public static final Block JUNGLE_LOG_SLAB;
	public static final Block JUNGLE_LOG_WALL;
	public static final Block STRIPPED_JUNGLE_LOG_STAIRS;
	public static final Block STRIPPED_JUNGLE_LOG_SLAB;
	public static final Block STRIPPED_JUNGLE_LOG_WALL;
	public static final Block JUNGLE_WALL;
	public static final Block ACACIA_LOG_STAIRS;
	public static final Block ACACIA_LOG_SLAB;
	public static final Block ACACIA_LOG_WALL;
	public static final Block STRIPPED_ACACIA_LOG_STAIRS;
	public static final Block STRIPPED_ACACIA_LOG_SLAB;
	public static final Block STRIPPED_ACACIA_LOG_WALL;
	public static final Block ACACIA_WALL;
	public static final Block CHERRY_LOG_STAIRS;
	public static final Block CHERRY_LOG_SLAB;
	public static final Block CHERRY_LOG_WALL;
	public static final Block STRIPPED_CHERRY_LOG_STAIRS;
	public static final Block STRIPPED_CHERRY_LOG_SLAB;
	public static final Block STRIPPED_CHERRY_LOG_WALL;
	public static final Block CHERRY_WALL;
	public static final Block DARK_OAK_LOG_STAIRS;
	public static final Block DARK_OAK_LOG_SLAB;
	public static final Block DARK_OAK_LOG_WALL;
	public static final Block STRIPPED_DARK_OAK_LOG_STAIRS;
	public static final Block STRIPPED_DARK_OAK_LOG_SLAB;
	public static final Block STRIPPED_DARK_OAK_LOG_WALL;
	public static final Block DARK_OAK_WALL;
	public static final Block PALE_OAK_LOG_STAIRS;
	public static final Block PALE_OAK_LOG_SLAB;
	public static final Block PALE_OAK_LOG_WALL;
	public static final Block STRIPPED_PALE_OAK_LOG_STAIRS;
	public static final Block STRIPPED_PALE_OAK_LOG_SLAB;
	public static final Block STRIPPED_PALE_OAK_LOG_WALL;
	public static final Block PALE_OAK_WALL;
	public static final Block MANGROVE_LOG_STAIRS;
	public static final Block MANGROVE_LOG_SLAB;
	public static final Block MANGROVE_LOG_WALL;
	public static final Block STRIPPED_MANGROVE_LOG_STAIRS;
	public static final Block STRIPPED_MANGROVE_LOG_SLAB;
	public static final Block STRIPPED_MANGROVE_LOG_WALL;
	public static final Block MANGROVE_WALL;
	public static final Block POPLAR_LOG_STAIRS;
	public static final Block POPLAR_LOG_SLAB;
	public static final Block POPLAR_LOG_WALL;
	public static final Block STRIPPED_POPLAR_LOG_STAIRS;
	public static final Block STRIPPED_POPLAR_LOG_SLAB;
	public static final Block STRIPPED_POPLAR_LOG_WALL;
	public static final Block HARDWOOD_LOG_STAIRS;
	public static final Block HARDWOOD_LOG_SLAB;
	public static final Block HARDWOOD_LOG_WALL;
	public static final Block STRIPPED_HARDWOOD_LOG_STAIRS;
	public static final Block STRIPPED_HARDWOOD_LOG_SLAB;
	public static final Block STRIPPED_HARDWOOD_LOG_WALL;
	public static final Block SOFTWOOD_LOG_STAIRS;
	public static final Block QUELL_STEM_STAIRS;
	public static final Block THREN_STALK_STAIRS;
	public static final Block VESH_STEM_STAIRS;
	public static final Block SOFTWOOD_LOG_SLAB;
	public static final Block QUELL_STEM_SLAB;
	public static final Block THREN_STALK_SLAB;
	public static final Block VESH_STEM_SLAB;
	public static final Block SOFTWOOD_LOG_WALL;
	public static final Block QUELL_STEM_WALL;
	public static final Block THREN_STALK_WALL;
	public static final Block VESH_STEM_WALL;
	public static final Block STRIPPED_SOFTWOOD_LOG_STAIRS;
	public static final Block STRIPPED_QUELL_STEM_STAIRS;
	public static final Block STRIPPED_THREN_STALK_STAIRS;
	public static final Block STRIPPED_VESH_STEM_STAIRS;
	public static final Block STRIPPED_SOFTWOOD_LOG_SLAB;
	public static final Block STRIPPED_QUELL_STEM_SLAB;
	public static final Block STRIPPED_THREN_STALK_SLAB;
	public static final Block STRIPPED_VESH_STEM_SLAB;
	public static final Block STRIPPED_SOFTWOOD_LOG_WALL;
	public static final Block STRIPPED_QUELL_STEM_WALL;
	public static final Block STRIPPED_THREN_STALK_WALL;
	public static final Block STRIPPED_VESH_STEM_WALL;
	public static final Block POPLAR_WALL;
	public static final Block MAPLE_LOG_STAIRS;
	public static final Block MAPLE_LOG_SLAB;
	public static final Block MAPLE_LOG_WALL;
	public static final Block STRIPPED_MAPLE_LOG_STAIRS;
	public static final Block STRIPPED_MAPLE_LOG_SLAB;
	public static final Block STRIPPED_MAPLE_LOG_WALL;
	public static final Block MAPLE_WALL;
	public static final Block BAMBOO_BLOCK_STAIRS;
	public static final Block BAMBOO_BLOCK_SLAB;
	public static final Block BAMBOO_BLOCK_WALL;
	public static final Block STRIPPED_BAMBOO_BLOCK_STAIRS;
	public static final Block STRIPPED_BAMBOO_BLOCK_SLAB;
	public static final Block STRIPPED_BAMBOO_BLOCK_WALL;
	public static final Block BAMBOO_WALL;
	public static final Block CRIMSON_STEM_STAIRS;
	public static final Block CRIMSON_STEM_SLAB;
	public static final Block CRIMSON_STEM_WALL;
	public static final Block STRIPPED_CRIMSON_STEM_STAIRS;
	public static final Block STRIPPED_CRIMSON_STEM_SLAB;
	public static final Block STRIPPED_CRIMSON_STEM_WALL;
	public static final Block CRIMSON_WALL;
	public static final Block WARPED_STEM_STAIRS;
	public static final Block WARPED_STEM_SLAB;
	public static final Block WARPED_STEM_WALL;
	public static final Block STRIPPED_WARPED_STEM_STAIRS;
	public static final Block STRIPPED_WARPED_STEM_SLAB;
	public static final Block STRIPPED_WARPED_STEM_WALL;
	public static final Block WARPED_WALL;
	public static final Block OAK_STUMP;
	public static final Block STRIPPED_OAK_STUMP;
	public static final Block SPRUCE_STUMP;
	public static final Block STRIPPED_SPRUCE_STUMP;
	public static final Block BIRCH_STUMP;
	public static final Block STRIPPED_BIRCH_STUMP;
	public static final Block JUNGLE_STUMP;
	public static final Block STRIPPED_JUNGLE_STUMP;
	public static final Block ACACIA_STUMP;
	public static final Block STRIPPED_ACACIA_STUMP;
	public static final Block CHERRY_STUMP;
	public static final Block STRIPPED_CHERRY_STUMP;
	public static final Block DARK_OAK_STUMP;
	public static final Block STRIPPED_DARK_OAK_STUMP;
	public static final Block PALE_OAK_STUMP;
	public static final Block STRIPPED_PALE_OAK_STUMP;
	public static final Block MANGROVE_STUMP;
	public static final Block STRIPPED_MANGROVE_STUMP;
	public static final Block POPLAR_STUMP;
	public static final Block STRIPPED_POPLAR_STUMP;
	public static final Block CRIMSON_STUMP;
	public static final Block STRIPPED_CRIMSON_STUMP;
	public static final Block WARPED_STUMP;
	public static final Block STRIPPED_WARPED_STUMP;
	public static final Block HARDWOOD_STUMP;
	public static final Block STRIPPED_HARDWOOD_STUMP;
	public static final Block SOFTWOOD_STUMP;
	public static final Block QUELL_STUMP;
	public static final Block THREN_STUMP;
	public static final Block VESH_STUMP;
	public static final Block STRIPPED_SOFTWOOD_STUMP;
	public static final Block STRIPPED_QUELL_STUMP;
	public static final Block STRIPPED_THREN_STUMP;
	public static final Block STRIPPED_VESH_STUMP;

	static {
		SPRUCE_CRAFTING_TABLE = registerBlock("spruce_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BIRCH_CRAFTING_TABLE = registerBlock("birch_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		JUNGLE_CRAFTING_TABLE = registerBlock("jungle_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		ACACIA_CRAFTING_TABLE = registerBlock("acacia_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		DARK_OAK_CRAFTING_TABLE = registerBlock("dark_oak_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		PALE_OAK_CRAFTING_TABLE = registerBlock("pale_oak_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		MANGROVE_CRAFTING_TABLE = registerBlock("mangrove_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BAMBOO_CRAFTING_TABLE = registerBlock("bamboo_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CHERRY_CRAFTING_TABLE = registerBlock("cherry_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		POPLAR_CRAFTING_TABLE = registerBlock("poplar_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CRIMSON_CRAFTING_TABLE = registerBlock("crimson_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		WARPED_CRAFTING_TABLE = registerBlock("warped_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));

		OAK_CHEST = registerBlock("oak_chest", p -> new ReticulaChestBlock(p, "oak"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SPRUCE_CHEST = registerBlock("spruce_chest", p -> new ReticulaChestBlock(p, "spruce"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BIRCH_CHEST = registerBlock("birch_chest", p -> new ReticulaChestBlock(p, "birch"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		JUNGLE_CHEST = registerBlock("jungle_chest", p -> new ReticulaChestBlock(p, "jungle"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		ACACIA_CHEST = registerBlock("acacia_chest", p -> new ReticulaChestBlock(p, "acacia"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		DARK_OAK_CHEST = registerBlock("dark_oak_chest", p -> new ReticulaChestBlock(p, "dark_oak"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		PALE_OAK_CHEST = registerBlock("pale_oak_chest", p -> new ReticulaChestBlock(p, "pale_oak"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		MANGROVE_CHEST = registerBlock("mangrove_chest", p -> new ReticulaChestBlock(p, "mangrove"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BAMBOO_CHEST = registerBlock("bamboo_chest", p -> new ReticulaChestBlock(p, "bamboo"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CHERRY_CHEST = registerBlock("cherry_chest", p -> new ReticulaChestBlock(p, "cherry"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CRIMSON_CHEST = registerBlock("crimson_chest", p -> new ReticulaChestBlock(p, "crimson"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		WARPED_CHEST = registerBlock("warped_chest", p -> new ReticulaChestBlock(p, "warped"), BlockBehaviour.Properties.of()
				.mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));

		OAK_CARTOGRAPHY_TABLE = registerBlock("oak_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SPRUCE_CARTOGRAPHY_TABLE = registerBlock("spruce_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BIRCH_CARTOGRAPHY_TABLE = registerBlock("birch_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		JUNGLE_CARTOGRAPHY_TABLE = registerBlock("jungle_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		ACACIA_CARTOGRAPHY_TABLE = registerBlock("acacia_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		PALE_OAK_CARTOGRAPHY_TABLE = registerBlock("pale_oak_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		MANGROVE_CARTOGRAPHY_TABLE = registerBlock("mangrove_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BAMBOO_CARTOGRAPHY_TABLE = registerBlock("bamboo_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CHERRY_CARTOGRAPHY_TABLE = registerBlock("cherry_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		POPLAR_CARTOGRAPHY_TABLE = registerBlock("poplar_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CRIMSON_CARTOGRAPHY_TABLE = registerBlock("crimson_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		WARPED_CARTOGRAPHY_TABLE = registerBlock("warped_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		OAK_FLETCHING_TABLE = registerBlock("oak_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SPRUCE_FLETCHING_TABLE = registerBlock("spruce_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		JUNGLE_FLETCHING_TABLE = registerBlock("jungle_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		ACACIA_FLETCHING_TABLE = registerBlock("acacia_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		DARK_OAK_FLETCHING_TABLE = registerBlock("dark_oak_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		PALE_OAK_FLETCHING_TABLE = registerBlock("pale_oak_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		MANGROVE_FLETCHING_TABLE = registerBlock("mangrove_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BAMBOO_FLETCHING_TABLE = registerBlock("bamboo_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CHERRY_FLETCHING_TABLE = registerBlock("cherry_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		POPLAR_FLETCHING_TABLE = registerBlock("poplar_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CRIMSON_FLETCHING_TABLE = registerBlock("crimson_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		WARPED_FLETCHING_TABLE = registerBlock("warped_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		OAK_SMITHING_TABLE = registerBlock("oak_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SPRUCE_SMITHING_TABLE = registerBlock("spruce_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BIRCH_SMITHING_TABLE = registerBlock("birch_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		JUNGLE_SMITHING_TABLE = registerBlock("jungle_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		ACACIA_SMITHING_TABLE = registerBlock("acacia_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		PALE_OAK_SMITHING_TABLE = registerBlock("pale_oak_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		MANGROVE_SMITHING_TABLE = registerBlock("mangrove_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BAMBOO_SMITHING_TABLE = registerBlock("bamboo_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CHERRY_SMITHING_TABLE = registerBlock("cherry_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		POPLAR_SMITHING_TABLE = registerBlock("poplar_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CRIMSON_SMITHING_TABLE = registerBlock("crimson_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		WARPED_SMITHING_TABLE = registerBlock("warped_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		SPRUCE_LOOM = registerBlock("spruce_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BIRCH_LOOM = registerBlock("birch_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		JUNGLE_LOOM = registerBlock("jungle_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		ACACIA_LOOM = registerBlock("acacia_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		DARK_OAK_LOOM = registerBlock("dark_oak_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		PALE_OAK_LOOM = registerBlock("pale_oak_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		MANGROVE_LOOM = registerBlock("mangrove_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BAMBOO_LOOM = registerBlock("bamboo_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CHERRY_LOOM = registerBlock("cherry_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		POPLAR_LOOM = registerBlock("poplar_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CRIMSON_LOOM = registerBlock("crimson_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		WARPED_LOOM = registerBlock("warped_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		SPRUCE_LECTERN = registerBlock("spruce_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BIRCH_LECTERN = registerBlock("birch_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		JUNGLE_LECTERN = registerBlock("jungle_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		ACACIA_LECTERN = registerBlock("acacia_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		DARK_OAK_LECTERN = registerBlock("dark_oak_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		PALE_OAK_LECTERN = registerBlock("pale_oak_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		MANGROVE_LECTERN = registerBlock("mangrove_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BAMBOO_LECTERN = registerBlock("bamboo_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CHERRY_LECTERN = registerBlock("cherry_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		POPLAR_LECTERN = registerBlock("poplar_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CRIMSON_LECTERN = registerBlock("crimson_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		WARPED_LECTERN = registerBlock("warped_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		OAK_COMPOSTER = registerBlock("oak_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SPRUCE_COMPOSTER = registerBlock("spruce_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BIRCH_COMPOSTER = registerBlock("birch_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		JUNGLE_COMPOSTER = registerBlock("jungle_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		ACACIA_COMPOSTER = registerBlock("acacia_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		DARK_OAK_COMPOSTER = registerBlock("dark_oak_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		PALE_OAK_COMPOSTER = registerBlock("pale_oak_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		MANGROVE_COMPOSTER = registerBlock("mangrove_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BAMBOO_COMPOSTER = registerBlock("bamboo_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CHERRY_COMPOSTER = registerBlock("cherry_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		POPLAR_COMPOSTER = registerBlock("poplar_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CRIMSON_COMPOSTER = registerBlock("crimson_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.NETHER_WOOD));
		WARPED_COMPOSTER = registerBlock("warped_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.NETHER_WOOD));
		OAK_BARREL = registerBlock("oak_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BIRCH_BARREL = registerBlock("birch_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		JUNGLE_BARREL = registerBlock("jungle_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		ACACIA_BARREL = registerBlock("acacia_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		DARK_OAK_BARREL = registerBlock("dark_oak_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		PALE_OAK_BARREL = registerBlock("pale_oak_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		MANGROVE_BARREL = registerBlock("mangrove_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		BAMBOO_BARREL = registerBlock("bamboo_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CHERRY_BARREL = registerBlock("cherry_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		POPLAR_BARREL = registerBlock("poplar_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		CRIMSON_BARREL = registerBlock("crimson_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		WARPED_BARREL = registerBlock("warped_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));

		PUMPKIN_PIE = registerBlock("pumpkin_pie", PumpkinPieBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).forceSolidOn().strength(0.5F).sound(BlockSoundSets.WOOL).pushReaction(PushReaction.POPPED));

		TOMATO_CROP = registerBlock("tomato_crop", TomatoCropBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));

		ROPE = registerBlock("rope", RopeBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).noCollision().noOcclusion().strength(0.2F).sound(BlockSoundSets.WOOL).ignitedByLava().pushReaction(PushReaction.POPPED));
		TRELLIS = registerBlock("trellis", TrellisBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).noOcclusion().strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());

		HEMP_CROP = registerBlock("hemp_crop", HempCropBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));

		WILD_HEMP = registerBlock("wild_hemp", BushBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		CABBAGE_CROP = registerBlock("cabbage_crop", CabbageCropBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));
		LETTUCE_CROP = registerBlock("lettuce_crop", LettuceCropBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));
		ONION_CROP = registerBlock("onion_crop", OnionCropBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));
		RICE_CROP = registerBlock("rice_crop", RiceCropBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));
		RICE_PANICLES = registerBlock("rice_panicles", RicePanicleBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));
		WILD_CABBAGES = registerBlock("wild_cabbages", WildCropBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		WILD_LETTUCE = registerBlock("wild_lettuce", WildCropBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		WILD_ONIONS = registerBlock("wild_onions", WildCropBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		WILD_WHEAT = registerBlock("wild_wheat", BushBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		WILD_COFFEE = registerBlock("wild_coffee", BushBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		SMALL_TEA_BUSH = registerBlock("small_tea_bush", SmallTeaBushBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH));
		TEA_BUSH = registerBlock("tea_bush", TeaBushBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH));
		WILD_TEA_BUSH = registerBlock("wild_tea_bush", BushBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		WILD_PEPPERS = registerBlock("wild_peppers", BushBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		WILD_BLUEBERRIES = registerBlock("wild_blueberries", p -> new BerryBushBlock(() -> ReticulaItems.BLUEBERRIES, "wild_blueberries", true, p), BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH));
		WILD_STRAWBERRIES = registerBlock("wild_strawberries", p -> new BerryBushBlock(() -> ReticulaItems.STRAWBERRY, "wild_strawberries", false, p), BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH));
		WILD_RASPBERRIES = registerBlock("wild_raspberries", p -> new BerryBushBlock(() -> ReticulaItems.RASPBERRIES, "wild_raspberries", true, p), BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH));
		WILD_BLACKBERRIES = registerBlock("wild_blackberries", p -> new BerryBushBlock(() -> ReticulaItems.BLACKBERRIES, "wild_blackberries", true, p), BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH));
		WILD_TOMATOES = registerBlock("wild_tomatoes", WildCropBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		WILD_CARROTS = registerBlock("wild_carrots", WildCropBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		WILD_POTATOES = registerBlock("wild_potatoes", WildCropBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		WILD_BEETROOTS = registerBlock("wild_beetroots", WildCropBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BUSH));
		WILD_RICE = registerBlock("wild_rice", WildRiceBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS));
		SANDY_SHRUB = registerBlock("sandy_shrub", DryVegetationBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DEAD_BUSH));
		LOAM = registerBlock("loam", LoamBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.COLOR_BROWN).randomTicks());
		LOAM_FARMLAND = registerBlock("loam_farmland", LoamFarmlandBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.FARMLAND).mapColor(MapColor.COLOR_BROWN).randomTicks());
		COMPOST_HEAP = registerBlock("compost_heap", CompostHeapBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.TERRACOTTA_BROWN).strength(0.5F).sound(BlockSoundSets.WET_GRASS).randomTicks());
		RED_MUSHROOM_COLONY = registerBlock("red_mushroom_colony", p -> new MushroomColonyBlock(Items.RED_MUSHROOM, p), BlockBehaviour.Properties.ofFullCopy(Blocks.RED_MUSHROOM).randomTicks());
		BROWN_MUSHROOM_COLONY = registerBlock("brown_mushroom_colony", p -> new MushroomColonyBlock(Items.BROWN_MUSHROOM, p), BlockBehaviour.Properties.ofFullCopy(Blocks.BROWN_MUSHROOM).randomTicks());
		CABBAGE_CRATE = registerBlock("cabbage_crate", Block::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_PLANKS).strength(1.5F, 3.0F).ignitedByLava());
		TOMATO_CRATE = registerBlock("tomato_crate", Block::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_PLANKS).strength(1.5F, 3.0F).ignitedByLava());
		ONION_CRATE = registerBlock("onion_crate", Block::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_PLANKS).strength(1.5F, 3.0F).ignitedByLava());
		CARROT_CRATE = registerBlock("carrot_crate", Block::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_PLANKS).strength(1.5F, 3.0F).ignitedByLava());
		POTATO_CRATE = registerBlock("potato_crate", Block::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_PLANKS).strength(1.5F, 3.0F).ignitedByLava());
		BEETROOT_CRATE = registerBlock("beetroot_crate", Block::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_PLANKS).strength(1.5F, 3.0F).ignitedByLava());
		RICE_BAG = registerBlock("rice_bag", Block::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL.white()).strength(0.5F));
		SUGAR_BAG = registerBlock("sugar_bag", Block::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL.white()).strength(0.5F));
		GUNPOWDER_BAG = registerBlock("gunpowder_bag", Block::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL.white()).strength(0.5F));
		RICE_BALE = registerBlock("rice_bale", HayBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK));
		STRAW_BALE = registerBlock("straw_bale", HayBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK));
		APPLE_PIE = registerBlock("apple_pie", p -> new PieBlock(() -> ReticulaItems.APPLE_PIE_SLICE, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).forceSolidOn().strength(0.5F).sound(BlockSoundSets.WOOL).pushReaction(PushReaction.POPPED));
		CHOCOLATE_PIE = registerBlock("chocolate_pie", p -> new PieBlock(() -> ReticulaItems.CHOCOLATE_PIE_SLICE, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).forceSolidOn().strength(0.5F).sound(BlockSoundSets.WOOL).pushReaction(PushReaction.POPPED));
		SWEET_BERRY_CHEESECAKE = registerBlock("sweet_berry_cheesecake", p -> new CheesecakeBlock(() -> ReticulaItems.SWEET_BERRY_CHEESECAKE_SLICE, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).forceSolidOn().strength(0.5F).sound(BlockSoundSets.WOOL).pushReaction(PushReaction.POPPED));
		ROAST_CHICKEN_FEAST = registerBlock("roast_chicken_feast", p -> new FeastBlock(() -> ReticulaItems.ROAST_CHICKEN, Items.BOWL, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).forceSolidOn().strength(0.5F).sound(BlockSoundSets.WOOL).noOcclusion().pushReaction(PushReaction.POPPED));
		STUFFED_PUMPKIN_FEAST = registerBlock("stuffed_pumpkin_feast", p -> new FeastBlock(() -> ReticulaItems.STUFFED_PUMPKIN, Items.BOWL, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).forceSolidOn().strength(0.5F).sound(BlockSoundSets.WOOL).noOcclusion().pushReaction(PushReaction.POPPED));
		HONEY_HAM_FEAST = registerBlock("honey_ham_feast", p -> new FeastBlock(() -> ReticulaItems.HONEY_GLAZED_HAM, Items.BOWL, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).forceSolidOn().strength(0.5F).sound(BlockSoundSets.WOOL).noOcclusion().pushReaction(PushReaction.POPPED));
		SHEPHERDS_PIE_FEAST = registerBlock("shepherds_pie_feast", p -> new FeastBlock(() -> ReticulaItems.SHEPHERDS_PIE, Items.BOWL, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).forceSolidOn().strength(0.5F).sound(BlockSoundSets.WOOL).noOcclusion().pushReaction(PushReaction.POPPED));
		SUSHI_PLATTER = registerBlock("sushi_platter", p -> new FeastBlock(() -> ReticulaItems.SALMON_ROLL, Items.AIR, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).forceSolidOn().strength(0.5F).sound(BlockSoundSets.WOOL).noOcclusion().pushReaction(PushReaction.POPPED));
		GLOW_SALAD_FEAST = registerBlock("glow_salad_feast", p -> new FeastBlock(() -> ReticulaItems.GLOW_SALAD, Items.BOWL, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).forceSolidOn().strength(0.5F).sound(BlockSoundSets.WOOL).noOcclusion().pushReaction(PushReaction.POPPED));
		COOKING_POT = registerBlock("cooking_pot", CookingPotBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(2.0F, 6.0F).sound(BlockSoundSets.LANTERN).noOcclusion());
		COPPER_TEA_POT = registerBlock("copper_tea_pot", TeaPotBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(2.0F, 6.0F).sound(BlockSoundSets.LANTERN).noOcclusion());
		SKILLET = registerBlock("skillet", SkilletBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(2.0F, 6.0F).sound(BlockSoundSets.LANTERN).noOcclusion());

		REEDS = registerBlock("reeds", ReedsBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.SUGAR_CANE));

		STATUE = registerBlock("statue", StatueBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.STONE).strength(1.5F, 6.0F).requiresCorrectToolForDrops().sound(BlockSoundSets.STONE));

		CARVED_MELON = registerBlock("carved_melon", CarvedPumpkinBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_LIGHT_GREEN).strength(1.0F).sound(BlockSoundSets.WOOD).isValidSpawn(Blocks::always).pushReaction(PushReaction.POPPED));
		JACK_O_MELON = registerBlock("jack_o_melon", CarvedPumpkinBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_LIGHT_GREEN).strength(1.0F).sound(BlockSoundSets.WOOD).lightLevel(state -> 15).isValidSpawn(Blocks::always)
				.pushReaction(PushReaction.POPPED));
		SNOWMAN_HEAD = registerBlock("snowman_head", SnowmanHeadBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.SNOW).strength(0.2F).sound(BlockSoundSets.SNOW).isValidSpawn(Blocks::always).pushReaction(PushReaction.POPPED));

		OAK_SHUTTER = registerBlock("oak_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_TRAPDOOR).isValidSpawn(Blocks::never));
		SPRUCE_SHUTTER = registerBlock("spruce_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.SPRUCE_TRAPDOOR).isValidSpawn(Blocks::never));
		BIRCH_SHUTTER = registerBlock("birch_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.BIRCH_TRAPDOOR).isValidSpawn(Blocks::never));
		JUNGLE_SHUTTER = registerBlock("jungle_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_TRAPDOOR).isValidSpawn(Blocks::never));
		ACACIA_SHUTTER = registerBlock("acacia_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.ACACIA_TRAPDOOR).isValidSpawn(Blocks::never));
		CHERRY_SHUTTER = registerBlock("cherry_shutter", p -> new ShutterBlock(BlockSetType.CHERRY, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHERRY_TRAPDOOR).isValidSpawn(Blocks::never));
		DARK_OAK_SHUTTER = registerBlock("dark_oak_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.DARK_OAK_TRAPDOOR).isValidSpawn(Blocks::never));
		PALE_OAK_SHUTTER = registerBlock("pale_oak_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.PALE_OAK_TRAPDOOR).isValidSpawn(Blocks::never));
		MANGROVE_SHUTTER = registerBlock("mangrove_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.MANGROVE_TRAPDOOR).isValidSpawn(Blocks::never));
		POPLAR_SHUTTER = registerBlock("poplar_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.POPLAR_TRAPDOOR).isValidSpawn(Blocks::never));
		BAMBOO_SHUTTER = registerBlock("bamboo_shutter", p -> new ShutterBlock(BlockSetType.BAMBOO, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.BAMBOO_TRAPDOOR).isValidSpawn(Blocks::never));
		CRIMSON_SHUTTER = registerBlock("crimson_shutter", p -> new ShutterBlock(BlockSetType.CRIMSON, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.CRIMSON_TRAPDOOR).isValidSpawn(Blocks::never));
		WARPED_SHUTTER = registerBlock("warped_shutter", p -> new ShutterBlock(BlockSetType.WARPED, p),
				BlockBehaviour.Properties.ofLegacyCopy(Blocks.WARPED_TRAPDOOR).isValidSpawn(Blocks::never));

		HARDWOOD_LOG = registerBlock("hardwood_log", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN)
				.instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_LOG = registerBlock("softwood_log", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL)
				.instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(BlockSoundSets.WOOD).ignitedByLava());
		STRIPPED_HARDWOOD_LOG = registerBlock("stripped_hardwood_log", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN)
				.instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(BlockSoundSets.WOOD).ignitedByLava());
		STRIPPED_SOFTWOOD_LOG = registerBlock("stripped_softwood_log", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD)
				.instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(BlockSoundSets.WOOD).ignitedByLava());
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_LOG, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_LOG, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_HARDWOOD_LOG, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_SOFTWOOD_LOG, 5, 5);

		HARDWOOD_PLANKS = registerBlock("hardwood_planks", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_PLANKS = registerBlock("softwood_planks", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD).ignitedByLava());
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_PLANKS, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_PLANKS, 5, 20);

		HARDWOOD_DOOR = registerBlock("hardwood_door", p -> new ReticulaDoorBlock(BlockSetType.DEFAULT_WOOD, p), BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.ignitedByLava().pushReaction(PushReaction.POPPED));
		HARDWOOD_TRAPDOOR = registerBlock("hardwood_trapdoor", p -> new ReticulaTrapDoorBlock(BlockSetType.DEFAULT_WOOD, p), BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.isValidSpawn(Blocks::never).ignitedByLava());
		HARDWOOD_SHUTTER = registerBlock("hardwood_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(HARDWOOD_TRAPDOOR).isValidSpawn(Blocks::never));
		HARDWOOD_STAIRS = registerBlock("hardwood_stairs", p -> new ReticulaStairBlock(HARDWOOD_PLANKS.defaultBlockState(), p),
				BlockBehaviour.Properties.ofLegacyCopy(HARDWOOD_PLANKS));
		HARDWOOD_SLAB = registerBlock("hardwood_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(HARDWOOD_PLANKS));
		HARDWOOD_VERTICAL_SLAB = registerBlock("hardwood_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(HARDWOOD_SLAB));
		HARDWOOD_FENCE = registerBlock("hardwood_fence", FenceBlock::new, BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD).ignitedByLava());
		HARDWOOD_FENCE_GATE = registerBlock("hardwood_fence_gate", p -> new FenceGateBlock(WoodType.OAK, p), BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F).ignitedByLava());
		HARDWOOD_BUTTON = registerBlock("hardwood_button", p -> new ReticulaButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p), BlockBehaviour.Properties.of()
				.noCollision().strength(0.5F).pushReaction(PushReaction.POPPED));
		HARDWOOD_PRESSURE_PLATE = registerBlock("hardwood_pressure_plate", p -> new ReticulaPressurePlateBlock(BlockSetType.DEFAULT_WOOD, p), BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.noCollision().strength(0.5F).ignitedByLava().pushReaction(PushReaction.POPPED));
		HARDWOOD_WALL = registerBlock("hardwood_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(HARDWOOD_PLANKS).forceSolidOn());

		SOFTWOOD_DOOR = registerBlock("softwood_door", p -> new ReticulaDoorBlock(BlockSetType.DEFAULT_WOOD, p), BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.ignitedByLava().pushReaction(PushReaction.POPPED));
		SOFTWOOD_TRAPDOOR = registerBlock("softwood_trapdoor", p -> new ReticulaTrapDoorBlock(BlockSetType.DEFAULT_WOOD, p), BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.isValidSpawn(Blocks::never).ignitedByLava());
		SOFTWOOD_SHUTTER = registerBlock("softwood_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(SOFTWOOD_TRAPDOOR).isValidSpawn(Blocks::never));
		SOFTWOOD_STAIRS = registerBlock("softwood_stairs", p -> new ReticulaStairBlock(SOFTWOOD_PLANKS.defaultBlockState(), p),
				BlockBehaviour.Properties.ofLegacyCopy(SOFTWOOD_PLANKS));
		SOFTWOOD_SLAB = registerBlock("softwood_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SOFTWOOD_PLANKS));
		SOFTWOOD_VERTICAL_SLAB = registerBlock("softwood_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SOFTWOOD_SLAB));
		SOFTWOOD_FENCE = registerBlock("softwood_fence", FenceBlock::new, BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_FENCE_GATE = registerBlock("softwood_fence_gate", p -> new FenceGateBlock(WoodType.OAK, p), BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F).ignitedByLava());
		SOFTWOOD_BUTTON = registerBlock("softwood_button", p -> new ReticulaButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p), BlockBehaviour.Properties.of()
				.noCollision().strength(0.5F).pushReaction(PushReaction.POPPED));
		SOFTWOOD_PRESSURE_PLATE = registerBlock("softwood_pressure_plate", p -> new ReticulaPressurePlateBlock(BlockSetType.DEFAULT_WOOD, p), BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.noCollision().strength(0.5F).ignitedByLava().pushReaction(PushReaction.POPPED));
		SOFTWOOD_WALL = registerBlock("softwood_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SOFTWOOD_PLANKS).forceSolidOn());

		HARDWOOD_CRAFTING_TABLE = registerBlock("hardwood_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_CRAFTING_TABLE = registerBlock("softwood_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		HARDWOOD_CHEST = registerBlock("hardwood_chest", p -> new ReticulaChestBlock(p, "hardwood"), BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_CHEST = registerBlock("softwood_chest", p -> new ReticulaChestBlock(p, "softwood"), BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		HARDWOOD_CARTOGRAPHY_TABLE = registerBlock("hardwood_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_CARTOGRAPHY_TABLE = registerBlock("softwood_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		HARDWOOD_FLETCHING_TABLE = registerBlock("hardwood_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_FLETCHING_TABLE = registerBlock("softwood_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		HARDWOOD_SMITHING_TABLE = registerBlock("hardwood_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_SMITHING_TABLE = registerBlock("softwood_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		HARDWOOD_LOOM = registerBlock("hardwood_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_LOOM = registerBlock("softwood_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		HARDWOOD_LECTERN = registerBlock("hardwood_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_LECTERN = registerBlock("softwood_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		HARDWOOD_COMPOSTER = registerBlock("hardwood_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_COMPOSTER = registerBlock("softwood_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.WOOD).ignitedByLava());
		HARDWOOD_BARREL = registerBlock("hardwood_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(HARDWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		SOFTWOOD_BARREL = registerBlock("softwood_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(SOFTWOOD_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.WOOD).ignitedByLava());
		HARDWOOD_LOG_STAIRS = registerBlock("hardwood_log_stairs", p -> new ReticulaStairBlock(HARDWOOD_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(HARDWOOD_LOG).mapColor(HARDWOOD_PLANKS.defaultMapColor()));
		HARDWOOD_LOG_SLAB = registerBlock("hardwood_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(HARDWOOD_LOG).mapColor(HARDWOOD_PLANKS.defaultMapColor()));
		HARDWOOD_LOG_WALL = registerBlock("hardwood_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(HARDWOOD_LOG).mapColor(HARDWOOD_PLANKS.defaultMapColor()).forceSolidOn());
		STRIPPED_HARDWOOD_LOG_STAIRS = registerBlock("stripped_hardwood_log_stairs", p -> new ReticulaStairBlock(STRIPPED_HARDWOOD_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_HARDWOOD_LOG).mapColor(HARDWOOD_PLANKS.defaultMapColor()));
		STRIPPED_HARDWOOD_LOG_SLAB = registerBlock("stripped_hardwood_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_HARDWOOD_LOG).mapColor(HARDWOOD_PLANKS.defaultMapColor()));
		STRIPPED_HARDWOOD_LOG_WALL = registerBlock("stripped_hardwood_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_HARDWOOD_LOG).mapColor(HARDWOOD_PLANKS.defaultMapColor()).forceSolidOn());
		SOFTWOOD_LOG_STAIRS = registerBlock("softwood_log_stairs", p -> new ReticulaStairBlock(SOFTWOOD_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(SOFTWOOD_LOG).mapColor(SOFTWOOD_PLANKS.defaultMapColor()));
		SOFTWOOD_LOG_SLAB = registerBlock("softwood_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SOFTWOOD_LOG).mapColor(SOFTWOOD_PLANKS.defaultMapColor()));
		SOFTWOOD_LOG_WALL = registerBlock("softwood_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SOFTWOOD_LOG).mapColor(SOFTWOOD_PLANKS.defaultMapColor()).forceSolidOn());
		STRIPPED_SOFTWOOD_LOG_STAIRS = registerBlock("stripped_softwood_log_stairs", p -> new ReticulaStairBlock(STRIPPED_SOFTWOOD_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_SOFTWOOD_LOG).mapColor(SOFTWOOD_PLANKS.defaultMapColor()));
		STRIPPED_SOFTWOOD_LOG_SLAB = registerBlock("stripped_softwood_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_SOFTWOOD_LOG).mapColor(SOFTWOOD_PLANKS.defaultMapColor()));
		STRIPPED_SOFTWOOD_LOG_WALL = registerBlock("stripped_softwood_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_SOFTWOOD_LOG).mapColor(SOFTWOOD_PLANKS.defaultMapColor()).forceSolidOn());
		HARDWOOD_STUMP = registerBlock("hardwood_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(HARDWOOD_LOG).mapColor(HARDWOOD_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_HARDWOOD_STUMP = registerBlock("stripped_hardwood_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_HARDWOOD_LOG).mapColor(HARDWOOD_PLANKS.defaultMapColor()).noOcclusion());
		SOFTWOOD_STUMP = registerBlock("softwood_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SOFTWOOD_LOG).mapColor(SOFTWOOD_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_SOFTWOOD_STUMP = registerBlock("stripped_softwood_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_SOFTWOOD_LOG).mapColor(SOFTWOOD_PLANKS.defaultMapColor()).noOcclusion());

		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_STAIRS, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_FENCE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_FENCE_GATE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_STAIRS, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_FENCE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_FENCE_GATE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_WALL, 5, 20);

		FLOWERING_APPLE_LEAVES = registerBlock("flowering_apple_leaves",
				// 1 in 15 per random tick (3x slower than the default 5) for each stage and for each hanging apple:
				// about 17 min a stage, ~50 min from budding to grown, then ~17 min per apple at randomTickSpeed 3.
				p -> new FloweringLeavesBlock(() -> Items.APPLE, 1, 3, () -> ReticulaBlocks.HANGING_APPLE, 15, 15, p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES));

		FlammableBlockRegistry.getDefaultInstance().add(FLOWERING_APPLE_LEAVES, 30, 60);

		APPLE_LEAVES = registerBlock("apple_leaves", p -> new LeavesBlock(Optional.empty(), p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES));

		FlammableBlockRegistry.getDefaultInstance().add(APPLE_LEAVES, 30, 60);

		HANGING_APPLE = registerBlock("hanging_apple", p -> new HangingFruitBlock(() -> ReticulaBlocks.FLOWERING_APPLE_LEAVES, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.SWEET_BERRY_BUSH).pushReaction(PushReaction.POPPED));

		TreeGrower appleTreeGrower = new TreeGrower(
				WeightedList.of(new Weighted<>(ReticulaConfiguredFeatures.APPLE_TREE, 9), new Weighted<>(ReticulaConfiguredFeatures.APPLE_TREE_FANCY, 1)),
				WeightedList.of(),
				WeightedList.of(),
				ReticulaConfiguredFeatures.APPLE_TREE);
		APPLE_SAPLING = registerBlock("apple_sapling", p -> new ReticulaSaplingBlock(appleTreeGrower, p), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING));

		SNAPNUT_LEAVES = registerBlock("snapnut_leaves", p -> new LeavesBlock(Optional.empty(), p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES));

		FlammableBlockRegistry.getDefaultInstance().add(SNAPNUT_LEAVES, 30, 60);

		TreeGrower snapnutTreeGrower = new TreeGrower(
				WeightedList.of(ReticulaConfiguredFeatures.SNAPNUT_TREE),
				WeightedList.of(),
				WeightedList.of(),
				ReticulaConfiguredFeatures.SNAPNUT_TREE);
		SNAPNUT_SAPLING = registerBlock("snapnut_sapling", p -> new ReticulaSaplingBlock(snapnutTreeGrower, p), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING));

		HANGING_RED_SNAPNUT = registerBlock("hanging_red_snapnut", p -> new HangingSnapnutBlock(() -> ReticulaBlocks.SNAPNUT_LEAVES, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).randomTicks().noCollision().instabreak().sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
		HANGING_ORANGE_SNAPNUT = registerBlock("hanging_orange_snapnut", p -> new HangingSnapnutBlock(() -> ReticulaBlocks.SNAPNUT_LEAVES, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).randomTicks().noCollision().instabreak().sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
		HANGING_YELLOW_SNAPNUT = registerBlock("hanging_yellow_snapnut", p -> new HangingSnapnutBlock(() -> ReticulaBlocks.SNAPNUT_LEAVES, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).randomTicks().noCollision().instabreak().sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
		HANGING_GREEN_SNAPNUT = registerBlock("hanging_green_snapnut", p -> new HangingSnapnutBlock(() -> ReticulaBlocks.SNAPNUT_LEAVES, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).randomTicks().noCollision().instabreak().sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
		HANGING_BLUE_SNAPNUT = registerBlock("hanging_blue_snapnut", p -> new HangingSnapnutBlock(() -> ReticulaBlocks.SNAPNUT_LEAVES, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).randomTicks().noCollision().instabreak().sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
		HANGING_INDIGO_SNAPNUT = registerBlock("hanging_indigo_snapnut", p -> new HangingSnapnutBlock(() -> ReticulaBlocks.SNAPNUT_LEAVES, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).randomTicks().noCollision().instabreak().sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
		HANGING_VIOLET_SNAPNUT = registerBlock("hanging_violet_snapnut", p -> new HangingSnapnutBlock(() -> ReticulaBlocks.SNAPNUT_LEAVES, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT).randomTicks().noCollision().instabreak().sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));

		LAGOON_TURF = registerBlock("lagoon_turf", p -> new LagoonTurfBlock(ReticulaConfiguredFeatures.LAGOON_TURF_BONEMEAL, p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.MOSS_BLOCK).mapColor(MapColor.COLOR_LIGHT_GREEN).sound(ReticulaSounds.LAGOON_TURF_SOUNDS).bounceRestitution(0.7F).randomTicks());
		LAGOON_LOAM = registerBlock("lagoon_loam", Block::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.COLOR_CYAN).sound(ReticulaSounds.LAGOON_LOAM_SOUNDS));
		LAGOON_JELLY = registerBlock("lagoon_jelly", SlimeBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.SLIME_BLOCK).mapColor(MapColor.COLOR_LIGHT_BLUE).sound(BlockSoundSets.HONEY_BLOCK));
		JELLYPALM_LOG = registerBlock("jellypalm_log", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.COLOR_PINK : MapColor.COLOR_CYAN)
				.instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(ReticulaSounds.JELLYPALM_SOUNDS).ignitedByLava());
		JELLYPALM_WOOD = registerBlock("jellypalm_wood", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_CYAN).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(ReticulaSounds.JELLYPALM_SOUNDS).ignitedByLava());
		STRIPPED_JELLYPALM_LOG = registerBlock("stripped_jellypalm_log", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_PINK).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(ReticulaSounds.JELLYPALM_SOUNDS).ignitedByLava());
		STRIPPED_JELLYPALM_WOOD = registerBlock("stripped_jellypalm_wood", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_PINK).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(ReticulaSounds.JELLYPALM_SOUNDS).ignitedByLava());
		JELLYPALM_PLANKS = registerBlock("jellypalm_planks", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_PINK).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(ReticulaSounds.JELLYPALM_SOUNDS).ignitedByLava());
		JELLYPALM_FRONDS = registerBlock("jellypalm_fronds", p -> new LeavesBlock(Optional.empty(), p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.COLOR_LIGHT_BLUE).sound(ReticulaSounds.LAGOON_TURF_SOUNDS));
		TreeGrower jellypalmTreeGrower = new TreeGrower(WeightedList.of(ReticulaConfiguredFeatures.JELLYPALM_TREE), WeightedList.of(), WeightedList.of(), ReticulaConfiguredFeatures.JELLYPALM_TREE);
		JELLYPALM_SPROUT = registerBlock("jellypalm_sprout", p -> new JellypalmSproutBlock(jellypalmTreeGrower, p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING).mapColor(MapColor.COLOR_LIGHT_BLUE).sound(ReticulaSounds.LAGOON_TURF_SOUNDS));
		REEF_TUFT = registerBlock("reef_tuft", LagoonPlantBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS).mapColor(MapColor.COLOR_ORANGE).sound(ReticulaSounds.LAGOON_TURF_SOUNDS));
		JELLY_STRAND = registerBlock("jelly_strand", JellyStrandBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.WEEPING_VINES_PLANT).mapColor(MapColor.COLOR_LIGHT_BLUE).sound(BlockSoundSets.HONEY_BLOCK));
		FlammableBlockRegistry.getDefaultInstance().add(JELLYPALM_LOG, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(JELLYPALM_WOOD, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_JELLYPALM_LOG, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_JELLYPALM_WOOD, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(JELLYPALM_PLANKS, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JELLYPALM_FRONDS, 30, 60);

		QUELLSKIN = registerBlock("quellskin", p -> new EndSodBlock(ReticulaConfiguredFeatures.QUELLSKIN_BONEMEAL, p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_NYLIUM).mapColor(MapColor.COLOR_CYAN).sound(BlockSoundSets.HONEY_BLOCK));
		QUELL_STEM = registerBlock("quell_stem", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_STEM).mapColor(MapColor.WARPED_STEM).sound(BlockSoundSets.HONEY_BLOCK));
		QUELL_WOOD = registerBlock("quell_wood", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_HYPHAE).mapColor(MapColor.WARPED_STEM).sound(BlockSoundSets.HONEY_BLOCK));
		STRIPPED_QUELL_STEM = registerBlock("stripped_quell_stem", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_WARPED_STEM).mapColor(MapColor.COLOR_CYAN).sound(BlockSoundSets.HONEY_BLOCK));
		STRIPPED_QUELL_WOOD = registerBlock("stripped_quell_wood", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_WARPED_HYPHAE).mapColor(MapColor.COLOR_CYAN).sound(BlockSoundSets.HONEY_BLOCK));
		QUELL_PLANKS = registerBlock("quell_planks", Block::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_PLANKS).mapColor(MapColor.COLOR_CYAN));
		QUELL_MEMBRANE = registerBlock("quell_membrane", QuellMembraneBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.SLIME_BLOCK).mapColor(MapColor.COLOR_CYAN).friction(0.6F).isValidSpawn(Blocks::never));
		QUELL_BLADDER = registerBlock("quell_bladder", HalfTransparentBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.SLIME_BLOCK).mapColor(MapColor.COLOR_LIGHT_GREEN).friction(0.6F).lightLevel(state -> 12)
						.isValidSpawn(Blocks::never));
		QUELL_DRIP = registerBlock("quell_drip", QuellDripBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.WEEPING_VINES).mapColor(MapColor.COLOR_CYAN).lightLevel(state -> 10).sound(BlockSoundSets.HONEY_BLOCK));
		QUELL_DRIP_PLANT = registerBlock("quell_drip_plant", QuellDripPlantBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.WEEPING_VINES_PLANT).mapColor(MapColor.COLOR_CYAN).lightLevel(state -> 4).sound(BlockSoundSets.HONEY_BLOCK));
		TreeGrower quellTreeGrower = new TreeGrower(WeightedList.of(ReticulaConfiguredFeatures.QUELL_TREE), WeightedList.of(), WeightedList.of(), ReticulaConfiguredFeatures.QUELL_TREE);
		QUELL_BUD = registerBlock("quell_bud", p -> new EndSaplingBlock(quellTreeGrower, p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING).mapColor(MapColor.COLOR_CYAN).sound(BlockSoundSets.HONEY_BLOCK).lightLevel(state -> 5));
		SEEPCUP = registerBlock("seepcup", p -> new EndPlantBlock(Block.column(10.0, 0.0, 8.0), p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_ROOTS).mapColor(MapColor.COLOR_CYAN).lightLevel(state -> 7));

		THREN_SOD = registerBlock("thren_sod", p -> new EndSodBlock(ReticulaConfiguredFeatures.THREN_SOD_BONEMEAL, p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_NYLIUM).mapColor(MapColor.SAND));
		THREN_STALK = registerBlock("thren_stalk", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_STEM).mapColor(MapColor.QUARTZ).sound(BlockSoundSets.BONE_BLOCK));
		THREN_WOOD = registerBlock("thren_wood", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_HYPHAE).mapColor(MapColor.QUARTZ).sound(BlockSoundSets.BONE_BLOCK));
		STRIPPED_THREN_STALK = registerBlock("stripped_thren_stalk", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_WARPED_STEM).mapColor(MapColor.GOLD).sound(BlockSoundSets.BONE_BLOCK));
		STRIPPED_THREN_WOOD = registerBlock("stripped_thren_wood", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_WARPED_HYPHAE).mapColor(MapColor.GOLD).sound(BlockSoundSets.BONE_BLOCK));
		THREN_PLANKS = registerBlock("thren_planks", Block::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_PLANKS).mapColor(MapColor.GOLD));
		THREN_LATTICE = registerBlock("thren_lattice", TransparentBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.COLOR_PURPLE).lightLevel(state -> 13).sound(BlockSoundSets.AMETHYST_CLUSTER));
		TreeGrower threnTreeGrower = new TreeGrower(WeightedList.of(ReticulaConfiguredFeatures.THREN_TREE), WeightedList.of(), WeightedList.of(), ReticulaConfiguredFeatures.THREN_TREE);
		THREN_SEED = registerBlock("thren_seed", p -> new EndSaplingBlock(threnTreeGrower, p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING).mapColor(MapColor.GOLD).lightLevel(state -> 5));
		WISP_BULB = registerBlock("wisp_bulb", WispBulbBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.END_ROD).mapColor(MapColor.COLOR_PURPLE).noCollision().lightLevel(state -> 10).sound(BlockSoundSets.AMETHYST_CLUSTER));
		FILAMENT_TUFT = registerBlock("filament_tuft", p -> new EndPlantBlock(Block.column(12.0, 0.0, 13.0), p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_ROOTS).mapColor(MapColor.SAND));

		VESH_CRUST = registerBlock("vesh_crust", p -> new EndSodBlock(ReticulaConfiguredFeatures.VESH_CRUST_BONEMEAL, p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_NYLIUM).mapColor(MapColor.CRIMSON_NYLIUM).sound(BlockSoundSets.SCULK));
		VESH_STEM = registerBlock("vesh_stem", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_STEM).mapColor(MapColor.TERRACOTTA_BLACK).sound(BlockSoundSets.SCULK));
		VESH_WOOD = registerBlock("vesh_wood", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_HYPHAE).mapColor(MapColor.TERRACOTTA_BLACK).sound(BlockSoundSets.SCULK));
		STRIPPED_VESH_STEM = registerBlock("stripped_vesh_stem", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_CRIMSON_STEM).mapColor(MapColor.COLOR_MAGENTA).sound(BlockSoundSets.SCULK));
		STRIPPED_VESH_WOOD = registerBlock("stripped_vesh_wood", RotatedPillarBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_CRIMSON_HYPHAE).mapColor(MapColor.COLOR_MAGENTA).sound(BlockSoundSets.SCULK));
		VESH_PLANKS = registerBlock("vesh_planks", Block::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_PLANKS).mapColor(MapColor.COLOR_MAGENTA));

		QUELL_DOOR = registerBlock("quell_door", p -> new ReticulaDoorBlock(BlockSetType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.pushReaction(PushReaction.POPPED));
		QUELL_TRAPDOOR = registerBlock("quell_trapdoor", p -> new ReticulaTrapDoorBlock(BlockSetType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.isValidSpawn(Blocks::never));
		QUELL_SHUTTER = registerBlock("quell_shutter", p -> new ShutterBlock(BlockSetType.WARPED, p),
				BlockBehaviour.Properties.ofLegacyCopy(QUELL_TRAPDOOR).isValidSpawn(Blocks::never));
		QUELL_STAIRS = registerBlock("quell_stairs", p -> new ReticulaStairBlock(QUELL_PLANKS.defaultBlockState(), p),
				BlockBehaviour.Properties.ofLegacyCopy(QUELL_PLANKS));
		QUELL_SLAB = registerBlock("quell_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(QUELL_PLANKS));
		QUELL_VERTICAL_SLAB = registerBlock("quell_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(QUELL_SLAB));
		QUELL_FENCE = registerBlock("quell_fence", FenceBlock::new, BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F).sound(BlockSoundSets.NETHER_WOOD));
		QUELL_FENCE_GATE = registerBlock("quell_fence_gate", p -> new FenceGateBlock(WoodType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F));
		QUELL_BUTTON = registerBlock("quell_button", p -> new ReticulaButtonBlock(BlockSetType.WARPED, 30, p), BlockBehaviour.Properties.of()
				.noCollision().strength(0.5F).pushReaction(PushReaction.POPPED));
		QUELL_PRESSURE_PLATE = registerBlock("quell_pressure_plate", p -> new ReticulaPressurePlateBlock(BlockSetType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.noCollision().strength(0.5F).pushReaction(PushReaction.POPPED));
		QUELL_WALL = registerBlock("quell_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(QUELL_PLANKS).forceSolidOn());
		QUELL_CRAFTING_TABLE = registerBlock("quell_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		QUELL_CHEST = registerBlock("quell_chest", p -> new ReticulaChestBlock(p, "quell"), BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		QUELL_CARTOGRAPHY_TABLE = registerBlock("quell_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		QUELL_FLETCHING_TABLE = registerBlock("quell_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		QUELL_SMITHING_TABLE = registerBlock("quell_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		QUELL_LOOM = registerBlock("quell_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		QUELL_LECTERN = registerBlock("quell_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		QUELL_COMPOSTER = registerBlock("quell_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.NETHER_WOOD));
		QUELL_BARREL = registerBlock("quell_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(QUELL_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		QUELL_STEM_STAIRS = registerBlock("quell_stem_stairs", p -> new ReticulaStairBlock(QUELL_STEM.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(QUELL_STEM).mapColor(QUELL_PLANKS.defaultMapColor()));
		QUELL_STEM_SLAB = registerBlock("quell_stem_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(QUELL_STEM).mapColor(QUELL_PLANKS.defaultMapColor()));
		QUELL_STEM_WALL = registerBlock("quell_stem_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(QUELL_STEM).mapColor(QUELL_PLANKS.defaultMapColor()).forceSolidOn());
		STRIPPED_QUELL_STEM_STAIRS = registerBlock("stripped_quell_stem_stairs", p -> new ReticulaStairBlock(STRIPPED_QUELL_STEM.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_QUELL_STEM).mapColor(QUELL_PLANKS.defaultMapColor()));
		STRIPPED_QUELL_STEM_SLAB = registerBlock("stripped_quell_stem_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_QUELL_STEM).mapColor(QUELL_PLANKS.defaultMapColor()));
		STRIPPED_QUELL_STEM_WALL = registerBlock("stripped_quell_stem_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_QUELL_STEM).mapColor(QUELL_PLANKS.defaultMapColor()).forceSolidOn());
		QUELL_STUMP = registerBlock("quell_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(QUELL_STEM).mapColor(QUELL_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_QUELL_STUMP = registerBlock("stripped_quell_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_QUELL_STEM).mapColor(QUELL_PLANKS.defaultMapColor()).noOcclusion());
		QUELL_CUTTING_BOARD = registerBlock("quell_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(QUELL_PLANKS).strength(0.5F, 1.0F).noOcclusion());

		THREN_DOOR = registerBlock("thren_door", p -> new ReticulaDoorBlock(BlockSetType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.pushReaction(PushReaction.POPPED));
		THREN_TRAPDOOR = registerBlock("thren_trapdoor", p -> new ReticulaTrapDoorBlock(BlockSetType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.isValidSpawn(Blocks::never));
		THREN_SHUTTER = registerBlock("thren_shutter", p -> new ShutterBlock(BlockSetType.WARPED, p),
				BlockBehaviour.Properties.ofLegacyCopy(THREN_TRAPDOOR).isValidSpawn(Blocks::never));
		THREN_STAIRS = registerBlock("thren_stairs", p -> new ReticulaStairBlock(THREN_PLANKS.defaultBlockState(), p),
				BlockBehaviour.Properties.ofLegacyCopy(THREN_PLANKS));
		THREN_SLAB = registerBlock("thren_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(THREN_PLANKS));
		THREN_VERTICAL_SLAB = registerBlock("thren_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(THREN_SLAB));
		THREN_FENCE = registerBlock("thren_fence", FenceBlock::new, BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F).sound(BlockSoundSets.NETHER_WOOD));
		THREN_FENCE_GATE = registerBlock("thren_fence_gate", p -> new FenceGateBlock(WoodType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F));
		THREN_BUTTON = registerBlock("thren_button", p -> new ReticulaButtonBlock(BlockSetType.WARPED, 30, p), BlockBehaviour.Properties.of()
				.noCollision().strength(0.5F).pushReaction(PushReaction.POPPED));
		THREN_PRESSURE_PLATE = registerBlock("thren_pressure_plate", p -> new ReticulaPressurePlateBlock(BlockSetType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.noCollision().strength(0.5F).pushReaction(PushReaction.POPPED));
		THREN_WALL = registerBlock("thren_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(THREN_PLANKS).forceSolidOn());
		THREN_CRAFTING_TABLE = registerBlock("thren_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		THREN_CHEST = registerBlock("thren_chest", p -> new ReticulaChestBlock(p, "thren"), BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		THREN_CARTOGRAPHY_TABLE = registerBlock("thren_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		THREN_FLETCHING_TABLE = registerBlock("thren_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		THREN_SMITHING_TABLE = registerBlock("thren_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		THREN_LOOM = registerBlock("thren_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		THREN_LECTERN = registerBlock("thren_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		THREN_COMPOSTER = registerBlock("thren_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.NETHER_WOOD));
		THREN_BARREL = registerBlock("thren_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(THREN_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		THREN_STALK_STAIRS = registerBlock("thren_stalk_stairs", p -> new ReticulaStairBlock(THREN_STALK.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(THREN_STALK).mapColor(THREN_PLANKS.defaultMapColor()));
		THREN_STALK_SLAB = registerBlock("thren_stalk_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(THREN_STALK).mapColor(THREN_PLANKS.defaultMapColor()));
		THREN_STALK_WALL = registerBlock("thren_stalk_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(THREN_STALK).mapColor(THREN_PLANKS.defaultMapColor()).forceSolidOn());
		STRIPPED_THREN_STALK_STAIRS = registerBlock("stripped_thren_stalk_stairs", p -> new ReticulaStairBlock(STRIPPED_THREN_STALK.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_THREN_STALK).mapColor(THREN_PLANKS.defaultMapColor()));
		STRIPPED_THREN_STALK_SLAB = registerBlock("stripped_thren_stalk_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_THREN_STALK).mapColor(THREN_PLANKS.defaultMapColor()));
		STRIPPED_THREN_STALK_WALL = registerBlock("stripped_thren_stalk_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_THREN_STALK).mapColor(THREN_PLANKS.defaultMapColor()).forceSolidOn());
		THREN_STUMP = registerBlock("thren_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(THREN_STALK).mapColor(THREN_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_THREN_STUMP = registerBlock("stripped_thren_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_THREN_STALK).mapColor(THREN_PLANKS.defaultMapColor()).noOcclusion());
		THREN_CUTTING_BOARD = registerBlock("thren_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(THREN_PLANKS).strength(0.5F, 1.0F).noOcclusion());

		VESH_DOOR = registerBlock("vesh_door", p -> new ReticulaDoorBlock(BlockSetType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.pushReaction(PushReaction.POPPED));
		VESH_TRAPDOOR = registerBlock("vesh_trapdoor", p -> new ReticulaTrapDoorBlock(BlockSetType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.isValidSpawn(Blocks::never));
		VESH_SHUTTER = registerBlock("vesh_shutter", p -> new ShutterBlock(BlockSetType.WARPED, p),
				BlockBehaviour.Properties.ofLegacyCopy(VESH_TRAPDOOR).isValidSpawn(Blocks::never));
		VESH_STAIRS = registerBlock("vesh_stairs", p -> new ReticulaStairBlock(VESH_PLANKS.defaultBlockState(), p),
				BlockBehaviour.Properties.ofLegacyCopy(VESH_PLANKS));
		VESH_SLAB = registerBlock("vesh_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(VESH_PLANKS));
		VESH_VERTICAL_SLAB = registerBlock("vesh_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(VESH_SLAB));
		VESH_FENCE = registerBlock("vesh_fence", FenceBlock::new, BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F).sound(BlockSoundSets.NETHER_WOOD));
		VESH_FENCE_GATE = registerBlock("vesh_fence_gate", p -> new FenceGateBlock(WoodType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F));
		VESH_BUTTON = registerBlock("vesh_button", p -> new ReticulaButtonBlock(BlockSetType.WARPED, 30, p), BlockBehaviour.Properties.of()
				.noCollision().strength(0.5F).pushReaction(PushReaction.POPPED));
		VESH_PRESSURE_PLATE = registerBlock("vesh_pressure_plate", p -> new ReticulaPressurePlateBlock(BlockSetType.WARPED, p), BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.noCollision().strength(0.5F).pushReaction(PushReaction.POPPED));
		VESH_WALL = registerBlock("vesh_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(VESH_PLANKS).forceSolidOn());
		VESH_CRAFTING_TABLE = registerBlock("vesh_crafting_table", ReticulaCraftingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		VESH_CHEST = registerBlock("vesh_chest", p -> new ReticulaChestBlock(p, "vesh"), BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		VESH_CARTOGRAPHY_TABLE = registerBlock("vesh_cartography_table", ReticulaCartographyTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		VESH_FLETCHING_TABLE = registerBlock("vesh_fletching_table", Block::new, BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		VESH_SMITHING_TABLE = registerBlock("vesh_smithing_table", ReticulaSmithingTableBlock::new, BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		VESH_LOOM = registerBlock("vesh_loom", ReticulaLoomBlock::new, BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		VESH_LECTERN = registerBlock("vesh_lectern", LecternBlock::new, BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		VESH_COMPOSTER = registerBlock("vesh_composter", ComposterBlock::new, BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(0.6F).sound(BlockSoundSets.NETHER_WOOD));
		VESH_BARREL = registerBlock("vesh_barrel", BarrelBlock::new, BlockBehaviour.Properties.of()
				.mapColor(VESH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(BlockSoundSets.NETHER_WOOD));
		VESH_STEM_STAIRS = registerBlock("vesh_stem_stairs", p -> new ReticulaStairBlock(VESH_STEM.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(VESH_STEM).mapColor(VESH_PLANKS.defaultMapColor()));
		VESH_STEM_SLAB = registerBlock("vesh_stem_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(VESH_STEM).mapColor(VESH_PLANKS.defaultMapColor()));
		VESH_STEM_WALL = registerBlock("vesh_stem_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(VESH_STEM).mapColor(VESH_PLANKS.defaultMapColor()).forceSolidOn());
		STRIPPED_VESH_STEM_STAIRS = registerBlock("stripped_vesh_stem_stairs", p -> new ReticulaStairBlock(STRIPPED_VESH_STEM.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_VESH_STEM).mapColor(VESH_PLANKS.defaultMapColor()));
		STRIPPED_VESH_STEM_SLAB = registerBlock("stripped_vesh_stem_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_VESH_STEM).mapColor(VESH_PLANKS.defaultMapColor()));
		STRIPPED_VESH_STEM_WALL = registerBlock("stripped_vesh_stem_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_VESH_STEM).mapColor(VESH_PLANKS.defaultMapColor()).forceSolidOn());
		VESH_STUMP = registerBlock("vesh_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(VESH_STEM).mapColor(VESH_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_VESH_STUMP = registerBlock("stripped_vesh_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_VESH_STEM).mapColor(VESH_PLANKS.defaultMapColor()).noOcclusion());
		VESH_CUTTING_BOARD = registerBlock("vesh_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(VESH_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		BLINKPOD = registerBlock("blinkpod", BlinkpodBlock::new,
				BlockBehaviour.Properties.ofFullCopy(Blocks.SHROOMLIGHT).mapColor(MapColor.COLOR_MAGENTA).randomTicks()
						.lightLevel(state -> state.getValue(BlinkpodBlock.OPEN) ? 12 : 1));
		TreeGrower veshTreeGrower = new TreeGrower(WeightedList.of(ReticulaConfiguredFeatures.VESH_TREE), WeightedList.of(), WeightedList.of(), ReticulaConfiguredFeatures.VESH_TREE);
		VESH_TENDRIL = registerBlock("vesh_tendril", p -> new EndSaplingBlock(veshTreeGrower, p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING).mapColor(MapColor.COLOR_MAGENTA).sound(BlockSoundSets.SCULK));
		COIL_SPROUT = registerBlock("coil_sprout", p -> new EndPlantBlock(Block.column(12.0, 0.0, 13.0), p),
				BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).mapColor(MapColor.COLOR_MAGENTA));

		BUTTERCUP = registerBlock("buttercup", p -> new FlowerBlock(MobEffects.SATURATION, 0.35F, p), BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION));
		POTTED_BUTTERCUP = registerBlock("potted_buttercup", p -> new FlowerPotBlock(BUTTERCUP, p), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_DANDELION));
		PINK_DAISY = registerBlock("pink_daisy", p -> new FlowerBlock(MobEffects.REGENERATION, 7.0F, p), BlockBehaviour.Properties.ofFullCopy(Blocks.OXEYE_DAISY));
		POTTED_PINK_DAISY = registerBlock("potted_pink_daisy", p -> new FlowerPotBlock(PINK_DAISY, p), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_OXEYE_DAISY));

		MAPLE_PLANKS = registerBlock("maple_planks", Block::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD).ignitedByLava());

		MAPLE_LOG = registerBlock("maple_log", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.WOOD : MapColor.PODZOL)
				.instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(BlockSoundSets.WOOD).ignitedByLava());

		STRIPPED_MAPLE_LOG = registerBlock("stripped_maple_log", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(BlockSoundSets.WOOD).ignitedByLava());

		MAPLE_WOOD = registerBlock("maple_wood", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(BlockSoundSets.WOOD).ignitedByLava());
		STRIPPED_MAPLE_WOOD = registerBlock("stripped_maple_wood", RotatedPillarBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(BlockSoundSets.WOOD).ignitedByLava());

		MAPLE_DOOR = registerBlock("maple_door", p -> new ReticulaDoorBlock(BlockSetType.DEFAULT_WOOD, p), BlockBehaviour.Properties.of()
				.mapColor(MAPLE_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.ignitedByLava().pushReaction(PushReaction.POPPED));
		MAPLE_TRAPDOOR = registerBlock("maple_trapdoor", p -> new ReticulaTrapDoorBlock(BlockSetType.DEFAULT_WOOD, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion()
				.isValidSpawn(Blocks::never).ignitedByLava());
		MAPLE_SHUTTER = registerBlock("maple_shutter", p -> new ShutterBlock(BlockSetType.DEFAULT_WOOD, p),
				BlockBehaviour.Properties.ofLegacyCopy(MAPLE_TRAPDOOR).isValidSpawn(Blocks::never));

		MAPLE_STAIRS = registerBlock("maple_stairs", p -> new ReticulaStairBlock(MAPLE_PLANKS.defaultBlockState(), p),
				BlockBehaviour.Properties.ofLegacyCopy(MAPLE_PLANKS));
		MAPLE_SLAB = registerBlock("maple_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(MAPLE_PLANKS));
		MAPLE_VERTICAL_SLAB = registerBlock("maple_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(MAPLE_SLAB));

		MAPLE_FENCE = registerBlock("maple_fence", FenceBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MAPLE_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD).ignitedByLava());
		MAPLE_FENCE_GATE = registerBlock("maple_fence_gate", p -> new FenceGateBlock(WoodType.OAK, p), BlockBehaviour.Properties.of()
				.mapColor(MAPLE_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.strength(2.0F, 3.0F).ignitedByLava());

		MAPLE_BUTTON = registerBlock("maple_button", p -> new ReticulaButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p), BlockBehaviour.Properties.of()
				.noCollision().strength(0.5F).pushReaction(PushReaction.POPPED));
		MAPLE_PRESSURE_PLATE = registerBlock("maple_pressure_plate", p -> new ReticulaPressurePlateBlock(BlockSetType.DEFAULT_WOOD, p), BlockBehaviour.Properties.of()
				.mapColor(MAPLE_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS)
				.noCollision().strength(0.5F).ignitedByLava().pushReaction(PushReaction.POPPED));

		STOVE = registerBlock("stove", StoveBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0F, 6.0F).sound(BlockSoundSets.LANTERN)
				.lightLevel(Blocks.litBlockEmission(15)));

		BARK_BASKET = registerBlock("bark_basket", BarkBasketBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_PLANKS).strength(0.5F).noOcclusion());
		BACKPACK = registerBlock("backpack", BackpackBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL.brown()).noOcclusion().pushReaction(PushReaction.POPPED));
		PACKAGED_BLOCK = registerBlock("packaged_block", PackagedBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_PLANKS).strength(0.5F));
		TABLE_CLOTH = registerBlock("table_cloth", usa.reticula.blocks.custom.TableClothBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CARPET.white()).strength(0.5F, 1200.0F).pushReaction(net.minecraft.world.level.material.PushReaction.IMMOVEABLE));
		THEMED_END_PORTAL_FRAME = registerBlock("themed_end_portal_frame", ThemedEndPortalFrameBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.END_PORTAL_FRAME));
		OAK_CUTTING_BOARD = registerBlock("oak_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		SPRUCE_CUTTING_BOARD = registerBlock("spruce_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SPRUCE_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		BIRCH_CUTTING_BOARD = registerBlock("birch_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BIRCH_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		JUNGLE_CUTTING_BOARD = registerBlock("jungle_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		ACACIA_CUTTING_BOARD = registerBlock("acacia_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.ACACIA_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		CHERRY_CUTTING_BOARD = registerBlock("cherry_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHERRY_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		DARK_OAK_CUTTING_BOARD = registerBlock("dark_oak_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.DARK_OAK_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		PALE_OAK_CUTTING_BOARD = registerBlock("pale_oak_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.PALE_OAK_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		MANGROVE_CUTTING_BOARD = registerBlock("mangrove_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.MANGROVE_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		POPLAR_CUTTING_BOARD = registerBlock("poplar_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POPLAR_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		BAMBOO_CUTTING_BOARD = registerBlock("bamboo_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BAMBOO_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		CRIMSON_CUTTING_BOARD = registerBlock("crimson_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CRIMSON_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		WARPED_CUTTING_BOARD = registerBlock("warped_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WARPED_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		HARDWOOD_CUTTING_BOARD = registerBlock("hardwood_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(HARDWOOD_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		SOFTWOOD_CUTTING_BOARD = registerBlock("softwood_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(SOFTWOOD_PLANKS).strength(0.5F, 1.0F).noOcclusion());
		MAPLE_CUTTING_BOARD = registerBlock("maple_cutting_board", CuttingBoardBlock::new, BlockBehaviour.Properties.ofLegacyCopy(MAPLE_PLANKS).strength(0.5F, 1.0F).noOcclusion());

		RAW_COB = registerBlock("raw_cob", MudBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.MUD));
		COB = registerBlock("cob", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.PACKED_MUD));
		COB_BRICKS = registerBlock("cob_bricks", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.MUD_BRICKS));
		CLAY_GRAVEL = registerBlock("clay_gravel", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CLAY));
		CLAY_FURNACE = registerBlock("clay_furnace", ClayFurnaceBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CLAY).lightLevel(Blocks.litBlockEmission(13)));
		LOOSE_ROCK = registerBlock("loose_rock", LooseRockBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).noCollision().instabreak()
				.sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
		LOOSE_FLINT = registerBlock("loose_flint", LooseRockBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).noCollision().instabreak()
				.sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
		MOSSY_LOOSE_ROCK = registerBlock("mossy_loose_rock", LooseRockBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).noCollision().instabreak()
				.sound(BlockSoundSets.STONE).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
		SANDSTONE_LOOSE_ROCK = registerBlock("sandstone_loose_rock", LooseRockBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).noCollision().instabreak()
				.sound(BlockSoundSets.STONE).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
		RED_SANDSTONE_LOOSE_ROCK = registerBlock("red_sandstone_loose_rock", LooseRockBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).noCollision().instabreak()
				.sound(BlockSoundSets.STONE).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
		DEEPSLATE_LOOSE_ROCK = registerBlock("deepslate_loose_rock", LooseRockBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).noCollision().instabreak()
				.sound(BlockSoundSets.STONE).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
		BLACKSTONE_LOOSE_ROCK = registerBlock("blackstone_loose_rock", LooseRockBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).noCollision().instabreak()
				.sound(BlockSoundSets.STONE).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
		END_STONE_LOOSE_ROCK = registerBlock("end_stone_loose_rock", LooseRockBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).noCollision().instabreak()
				.sound(BlockSoundSets.STONE).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
		TWIGS = registerBlock("twigs", properties -> new GroundClutterBlock(properties, Block.column(12.0, 0.0, 2.0), 1.0F / 16.0F), BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
				.noCollision().instabreak().sound(BlockSoundSets.WOOD).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED).ignitedByLava());
		BONE_PILE = registerBlock("bone_pile", properties -> new GroundClutterBlock(properties, Block.column(14.0, 0.0, 1.0)), BlockBehaviour.Properties.of().mapColor(MapColor.SAND)
				.noCollision().instabreak().sound(BlockSoundSets.BONE_BLOCK).pushReaction(PushReaction.POPPED));
		MOLEHILL = registerBlock("molehill", properties -> new GroundClutterBlock(properties, Block.column(10.0, 0.0, 4.0)), BlockBehaviour.Properties.of().mapColor(MapColor.DIRT)
				.noCollision().strength(0.1F).sound(BlockSoundSets.ROOTED_DIRT).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
		FROSTED_LOOSE_ROCK = registerBlock("frosted_loose_rock", LooseRockBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).noCollision().instabreak()
				.sound(BlockSoundSets.STONE).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
		TERMITE_MOUND = registerBlock("termite_mound", TermiteMoundBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.COARSE_DIRT)
				.strength(0.8F).pushReaction(PushReaction.POPPED));
		TERMITE_NEST = registerBlock("termite_nest", TermiteNestBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.COARSE_DIRT)
				.strength(1.5F).randomTicks().pushReaction(PushReaction.IMMOVEABLE));
		CHEWED_LOG = registerBlock("chewed_log", RotatedPillarBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_LOG).strength(1.0F));
		CRAB_EGGS = registerBlock("crab_eggs", CrabEggBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_ORANGE).forceSolidOn().strength(0.5F).sound(BlockSoundSets.METAL).randomTicks().noOcclusion()
				.pushReaction(PushReaction.POPPED));
		SEASHELLS = registerBlock("seashells", properties -> new GroundClutterBlock(properties, Block.column(12.0, 0.0, 1.0), 1.0F / 16.0F), BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ)
				.noCollision().instabreak().sound(BlockSoundSets.BONE_BLOCK).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
		PINECONES = registerBlock("pinecones", properties -> new GroundClutterBlock(properties, Block.column(12.0, 0.0, 2.0)), BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL)
				.noCollision().instabreak().sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED).ignitedByLava());
		CORE_BURNER = registerBlock("core_burner", CoreBurnerBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.TNT));

		TOOL_BENCH = registerBlock("tool_bench", ToolBenchBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).noOcclusion());
		CRAFTING_BENCH = registerBlock("crafting_bench", CraftingBenchBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).noOcclusion());
		SAWMILL = registerBlock("sawmill", SawmillBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE));
		ASSEMBLY_ANVIL = registerBlock("assembly_anvil", AssemblyAnvilBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.ANVIL));
		ENCHANTING_INFUSER = registerBlock("enchanting_infuser", EnchantingInfuserBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.ENCHANTING_TABLE));
		BRICK_FURNACE = registerBlock("brick_furnace", p -> new SmelterControlBlock(SmelterTier.BRICK, p), BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).lightLevel(Blocks.litBlockEmission(13)));
		BRICK_DRAIN = registerBlock("brick_drain", SmelterDrainBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS));
		BRICK_HEATER = registerBlock("brick_heater", p -> new SmelterHeaterBlock(SmelterTier.BRICK, p), BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).lightLevel(Blocks.litBlockEmission(13)));
		MUD_BRICK_FURNACE = registerBlock("mud_brick_furnace", p -> new SmelterControlBlock(SmelterTier.MUD_BRICK, p), BlockBehaviour.Properties.ofFullCopy(Blocks.MUD_BRICKS).lightLevel(Blocks.litBlockEmission(13)));
		MUD_BRICK_DRAIN = registerBlock("mud_brick_drain", SmelterDrainBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.MUD_BRICKS));
		MUD_BRICK_HEATER = registerBlock("mud_brick_heater", p -> new SmelterHeaterBlock(SmelterTier.MUD_BRICK, p), BlockBehaviour.Properties.ofFullCopy(Blocks.MUD_BRICKS).lightLevel(Blocks.litBlockEmission(13)));
		FIRECLAY_BRICKS = registerBlock("fireclay_bricks", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS));
		FIRECLAY_SMELTER = registerBlock("fireclay_smelter", p -> new SmelterControlBlock(SmelterTier.FIRECLAY, p), BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).lightLevel(Blocks.litBlockEmission(13)));
		FIRECLAY_DRAIN = registerBlock("fireclay_drain", SmelterDrainBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS));
		FIRECLAY_FUEL_TANK = registerBlock("fireclay_fuel_tank", SmelterTankBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).noOcclusion());
		CINDER_BRICKS = registerBlock("cinder_bricks", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE_BRICKS));
		CINDER_SMELTER = registerBlock("cinder_smelter", p -> new SmelterControlBlock(SmelterTier.CINDER, p), BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE_BRICKS).lightLevel(Blocks.litBlockEmission(13)));
		CINDER_DRAIN = registerBlock("cinder_drain", SmelterDrainBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE_BRICKS));
		CINDER_FUEL_TANK = registerBlock("cinder_fuel_tank", SmelterTankBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE_BRICKS).noOcclusion());
		CASTING_TABLE = registerBlock("casting_table", p -> new CastingBlock(false, p), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).noOcclusion());
		CASTING_BASIN = registerBlock("casting_basin", p -> new CastingBlock(true, p), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).noOcclusion());
		FAUCET = registerBlock("faucet", FaucetBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).noOcclusion());
		CASTING_CHANNEL = registerBlock("casting_channel", CastingChannelBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).noOcclusion());
		SMELTER_MOLTEN_METAL = registerBlock("smelter_molten_metal", SmelterMoltenMetalBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).noCollision().strength(100.0F).lightLevel(state -> 15).pushReaction(PushReaction.IMMOVEABLE).noLootTable().liquid().noSound());
		LandPathTypeRegistry.register(SMELTER_MOLTEN_METAL, PathType.LAVA, PathType.FIRE_IN_NEIGHBOR);
		VOID_BRINE = registerBlock("void_brine", p -> new LiquidBlock(ReticulaFluids.VOID_BRINE, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.COLOR_CYAN).replaceable().noCollision().strength(100.0F).lightLevel(state -> 11)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_COPPER = registerBlock("molten_copper", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_COPPER, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_GOLD = registerBlock("molten_gold", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_GOLD, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_IRON = registerBlock("molten_iron", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_IRON, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_DEBRIS = registerBlock("molten_debris", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_DEBRIS, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_NETHERITE = registerBlock("molten_netherite", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_NETHERITE, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_STEEL = registerBlock("molten_steel", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_STEEL, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_GLASS = registerBlock("molten_glass", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_GLASS, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		STEEL_BLOCK = registerBlock("steel_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
		TIN_ORE = registerBlock("tin_ore", p -> new DropExperienceBlock(ConstantInt.of(0), p), BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE));
		DEEPSLATE_TIN_ORE = registerBlock("deepslate_tin_ore", p -> new DropExperienceBlock(ConstantInt.of(0), p), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE));
		ZINC_ORE = registerBlock("zinc_ore", p -> new DropExperienceBlock(ConstantInt.of(0), p), BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE));
		DEEPSLATE_ZINC_ORE = registerBlock("deepslate_zinc_ore", p -> new DropExperienceBlock(ConstantInt.of(0), p), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE));
		NICKEL_ORE = registerBlock("nickel_ore", p -> new DropExperienceBlock(ConstantInt.of(0), p), BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE));
		DEEPSLATE_NICKEL_ORE = registerBlock("deepslate_nickel_ore", p -> new DropExperienceBlock(ConstantInt.of(0), p), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE));
		TIN_BLOCK = registerBlock("tin_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
		ZINC_BLOCK = registerBlock("zinc_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
		NICKEL_BLOCK = registerBlock("nickel_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
		CUPRONICKEL_BLOCK = registerBlock("cupronickel_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
		BRONZE_BLOCK = registerBlock("bronze_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_ORANGE).sound(BlockSoundSets.COPPER));
		BRASS_BLOCK = registerBlock("brass_block", Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.GOLD).sound(BlockSoundSets.COPPER));
		BRASS_LANTERN = registerBlock("brass_lantern", LanternBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN).mapColor(MapColor.GOLD));
		CUT_BRASS = registerBlock("cut_brass", Block::new, BlockBehaviour.Properties.ofFullCopy(BRASS_BLOCK));
		CUT_BRASS_STAIRS = registerBlock("cut_brass_stairs", p -> new ReticulaStairBlock(CUT_BRASS.defaultBlockState(), p), BlockBehaviour.Properties.ofFullCopy(CUT_BRASS));
		CUT_BRASS_SLAB = registerBlock("cut_brass_slab", SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(CUT_BRASS));
		CUT_BRASS_VERTICAL_SLAB = registerBlock("cut_brass_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofFullCopy(CUT_BRASS));
		MOLTEN_TIN = registerBlock("molten_tin", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_TIN, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_ZINC = registerBlock("molten_zinc", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_ZINC, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_NICKEL = registerBlock("molten_nickel", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_NICKEL, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_BRONZE = registerBlock("molten_bronze", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_BRONZE, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_BRASS = registerBlock("molten_brass", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_BRASS, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		MOLTEN_CUPRONICKEL = registerBlock("molten_cupronickel", p -> new MoltenMetalBlock(ReticulaFluids.MOLTEN_CUPRONICKEL, p), BlockBehaviour.Properties.of()
				.mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0F).lightLevel(state -> 15)
				.pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
		BATTERY = registerBlock("battery", BatteryBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON));
		POWER_CABLE = registerBlock("power_cable", PowerCableBlock::copper, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.5F).sound(BlockSoundSets.IRON).noOcclusion());
		HEAVY_CABLE = registerBlock("heavy_cable", PowerCableBlock::heavy, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.8F).sound(BlockSoundSets.IRON).noOcclusion());
		BREAKER = registerBlock("breaker", BreakerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON));
		POWER_SWITCH = registerBlock("power_switch", PowerSwitchBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON));
		METER = registerBlock("meter", MeterBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON));
		SHAFT = registerBlock("shaft", ShaftBlock::plain, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F, 3.0F).sound(BlockSoundSets.WOOD).noOcclusion());
		SMALL_GEAR = registerBlock("small_gear", ShaftBlock::geared, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F, 3.0F).sound(BlockSoundSets.WOOD).noOcclusion());
		LARGE_GEAR = registerBlock("large_gear", WheelBlock::gear, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F, 3.0F).sound(BlockSoundSets.WOOD).noOcclusion().pushReaction(PushReaction.IMMOVEABLE));
		GEARBOX = registerBlock("gearbox", GearboxBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON));
		CLUTCH = registerBlock("clutch", ClutchBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON));
		FLYWHEEL = registerBlock("flywheel", WheelBlock::flywheel, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON).noOcclusion().pushReaction(PushReaction.IMMOVEABLE));
		HAND_CRANK = registerBlock("hand_crank", HandCrankBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F, 3.0F).sound(BlockSoundSets.WOOD).noOcclusion());
		WATER_WHEEL = registerBlock("water_wheel", WaterWheelBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F, 3.0F).sound(BlockSoundSets.WOOD).noOcclusion().pushReaction(PushReaction.IMMOVEABLE));
		WINDMILL = registerBlock("windmill", WindmillBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F, 3.0F).sound(BlockSoundSets.WOOD).noOcclusion());
		SAIL = registerBlock("sail", SailBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F, 3.0F).sound(BlockSoundSets.WOOD).noOcclusion().strength(0.8F).sound(BlockSoundSets.WOOL));
		DYNAMO = registerBlock("dynamo", DynamoBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON));
		MOTOR = registerBlock("motor", MotorBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON));
		PIPE = registerBlock("pipe", PipeLineBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.5F).sound(BlockSoundSets.IRON).noOcclusion());
		VALVE = registerBlock("valve", ValveBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON));
		PUMP = registerBlock("pump", PumpBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON));
		BELT = registerBlock("belt", BeltBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(1.0F, 3.0F).sound(BlockSoundSets.WOOL).noOcclusion().pushReaction(PushReaction.IMMOVEABLE));
		EXTRACTOR = registerBlock("extractor", ExtractorBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON).noOcclusion());
		SPLITTER = registerBlock("splitter", SplitterBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 6.0F).sound(BlockSoundSets.IRON).noOcclusion());
		CRUSHER = registerBlock("crusher", p -> new WorkshopBlock(MachineKind.CRUSHER, p), BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.5F, 6.0F).sound(BlockSoundSets.COPPER).noOcclusion());
		WASHER = registerBlock("washer", p -> new WorkshopBlock(MachineKind.WASHER, p), BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.5F, 6.0F).sound(BlockSoundSets.COPPER).noOcclusion());
		PRESS = registerBlock("press", p -> new WorkshopBlock(MachineKind.PRESS, p), BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.5F, 6.0F).sound(BlockSoundSets.COPPER).noOcclusion());
		LATHE = registerBlock("lathe", p -> new WorkshopBlock(MachineKind.LATHE, p), BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.5F, 6.0F).sound(BlockSoundSets.COPPER).noOcclusion());
		WIRE_MILL = registerBlock("wire_mill", p -> new WorkshopBlock(MachineKind.WIRE_MILL, p), BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.5F, 6.0F).sound(BlockSoundSets.COPPER).noOcclusion());
		WINDER = registerBlock("winder", p -> new ElectricBlock(MachineKind.WINDER, p), BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F, 6.0F).sound(BlockSoundSets.IRON).noOcclusion());
		ASSEMBLER = registerBlock("assembler", p -> new ElectricBlock(MachineKind.ASSEMBLER, p), BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F, 6.0F).sound(BlockSoundSets.IRON).noOcclusion());
		STEEL_ELECTRIC_BLAST_FURNACE = registerBlock("steel_electric_blast_furnace", ElectricBlastFurnaceBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BLAST_FURNACE));
		STEEL_FURNACE_CASING = registerBlock("steel_furnace_casing", FurnaceCasingBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
		STEEL_INPUT_HATCH = registerBlock("steel_input_hatch", p -> new FurnaceHatchBlock(false, p), BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
		STEEL_OUTPUT_HATCH = registerBlock("steel_output_hatch", p -> new FurnaceHatchBlock(true, p), BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
		STEEL_ENERGY_HATCH = registerBlock("steel_energy_hatch", EnergyHatchBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));
		CUPRONICKEL_HEATING_COIL = (HeatingCoilBlock) registerBlock("cupronickel_heating_coil", p -> new HeatingCoilBlock(1600, p), BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).lightLevel(state -> state.getValue(HeatingCoilBlock.LIT) ? 12 : 0));
		STEEL_CASING = registerBlock("steel_casing", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		RIBBED_CASING = registerBlock("ribbed_casing", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		LID_CASING = registerBlock("lid_casing", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		BuiltInRegistries.BLOCK.addAlias(Reticula.id("fire_bricks"), Reticula.id("fireclay_bricks"));
		MACHINE_CONTROLS = registerBlock("machine_controls", MachineControlsBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON).lightLevel(state -> state.getValue(WorkingBlock.LIT) ? 6 : 0));
		ITEM_HATCH = registerBlock("item_hatch", ItemHatchBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		PIPE_HATCH = registerBlock("pipe_hatch", PipeHatchBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		POWER_HATCH = registerBlock("power_hatch", PowerHatchBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		SHAFT_BEARING = registerBlock("shaft_bearing", ShaftBearingBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		GUIDE_RAIL = registerBlock("guide_rail", RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		HAMMER_WEIGHT = registerBlock("hammer_weight", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		HAMMER_ANVIL = registerBlock("hammer_anvil", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		WINDING_DRUM = registerBlock("winding_drum", p -> new ThinBlock(12.0, p), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.5F, 6.0F).sound(BlockSoundSets.COPPER).noOcclusion());
		WIRE_SPOOL = registerBlock("wire_spool", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.5F, 6.0F).sound(BlockSoundSets.COPPER));
		WIRE_FEEDER = registerBlock("wire_feeder", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		FURNACE_TAP = registerBlock("furnace_tap", WorkingBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.0F, 6.0F).sound(BlockSoundSets.STONE).lightLevel(state -> state.getValue(WorkingBlock.LIT) ? 15 : 0));
		FURNACE_DOOR = registerBlock("furnace_door", WorkingBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON).lightLevel(state -> state.getValue(WorkingBlock.LIT) ? 10 : 0));
		SCRAP_HATCH = registerBlock("scrap_hatch", ItemHatchBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON));
		ROD_PORT = registerBlock("rod_port", WorkingBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON).lightLevel(state -> state.getValue(WorkingBlock.LIT) ? 13 : 0));
		GRAPHITE_ROD = registerBlock("graphite_rod", p -> new ThinBlock(10.0, p), BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 9.0F).sound(BlockSoundSets.IRON).mapColor(MapColor.COLOR_BLACK).noOcclusion());
		ROD_CLAMP = registerBlock("rod_clamp", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.5F, 6.0F).sound(BlockSoundSets.COPPER));
		COPPER_BAR = registerBlock("copper_bar", p -> new ThinBlock(6.0, p), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.5F, 6.0F).sound(BlockSoundSets.COPPER).noOcclusion());
		COPPER_POWER_ARMOR = registerBlock("copper_power_armor", p -> new PowerArmorBlock(p, PowerSuit.COPPER), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
				.strength(3.0F, 12.0F).sound(BlockSoundSets.COPPER).noOcclusion().pushReaction(PushReaction.IMMOVEABLE).isSuffocating((state, level, pos) -> false));
		REINFORCED_GLASS = registerBlock("reinforced_glass", TransparentBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).requiresCorrectToolForDrops().strength(5.0F, 30.0F));

		CAMPFIRE_KINDLING = registerBlock("campfire_kindling", CampfireKindlingBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CAMPFIRE));

		CRANK_RECORD_PLAYER = registerBlock("crank_record_player", CrankRecordPlayerBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.0F, 6.0F).sound(BlockSoundSets.WOOD).ignitedByLava().noOcclusion());

		PLACER = registerBlock("placer", PlacerBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5F));

		COPPER_FLUID_TANK = registerBlock("copper_fluid_tank", FluidTankBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK.waxed().pick(WeatheringCopper.WeatherState.UNAFFECTED)).noOcclusion().lightLevel(Blocks.litBlockEmission(FluidTankBlock.LIT_LIGHT)));
		XP_TANK = registerBlock("xp_tank", XpTankBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(2.0F, 1200.0F).lightLevel(XpTankBlock::lightFor));
		COPPER_WIRE = registerBlock("copper_wire", p -> new WeatheringCopperWireBlock(WeatheringCopper.WeatherState.UNAFFECTED, p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.LIGHTNING_ROD.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED)).strength(0.5F, 6.0F).pushReaction(PushReaction.POPPED));
		EXPOSED_COPPER_WIRE = registerBlock("exposed_copper_wire", p -> new WeatheringCopperWireBlock(WeatheringCopper.WeatherState.EXPOSED, p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.LIGHTNING_ROD.weathering().pick(WeatheringCopper.WeatherState.EXPOSED)).strength(0.5F, 6.0F).pushReaction(PushReaction.POPPED));
		WEATHERED_COPPER_WIRE = registerBlock("weathered_copper_wire", p -> new WeatheringCopperWireBlock(WeatheringCopper.WeatherState.WEATHERED, p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.LIGHTNING_ROD.weathering().pick(WeatheringCopper.WeatherState.WEATHERED)).strength(0.5F, 6.0F).pushReaction(PushReaction.POPPED));
		OXIDIZED_COPPER_WIRE = registerBlock("oxidized_copper_wire", p -> new WeatheringCopperWireBlock(WeatheringCopper.WeatherState.OXIDIZED, p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.LIGHTNING_ROD.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED)).strength(0.5F, 6.0F).pushReaction(PushReaction.POPPED));
		WAXED_COPPER_WIRE = registerBlock("waxed_copper_wire", CopperWireBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.LIGHTNING_ROD.waxed().pick(WeatheringCopper.WeatherState.UNAFFECTED)).strength(0.5F, 6.0F).pushReaction(PushReaction.POPPED));
		WAXED_EXPOSED_COPPER_WIRE = registerBlock("waxed_exposed_copper_wire", CopperWireBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.LIGHTNING_ROD.waxed().pick(WeatheringCopper.WeatherState.EXPOSED)).strength(0.5F, 6.0F).pushReaction(PushReaction.POPPED));
		WAXED_WEATHERED_COPPER_WIRE = registerBlock("waxed_weathered_copper_wire", CopperWireBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.LIGHTNING_ROD.waxed().pick(WeatheringCopper.WeatherState.WEATHERED)).strength(0.5F, 6.0F).pushReaction(PushReaction.POPPED));
		WAXED_OXIDIZED_COPPER_WIRE = registerBlock("waxed_oxidized_copper_wire", CopperWireBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.LIGHTNING_ROD.waxed().pick(WeatheringCopper.WeatherState.OXIDIZED)).strength(0.5F, 6.0F).pushReaction(PushReaction.POPPED));

		REDSTONE_SPARK = registerBlock("redstone_spark", RedstoneSparkBlock::new, BlockBehaviour.Properties.of()
				.replaceable().strength(-1.0F, 3600000.8F).mapColor(MapColor.NONE).noLootTable().noOcclusion().noCollision().pushReaction(PushReaction.POPPED));

		CHAIR = registerBlock("chair", ChairBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD).ignitedByLava().noOcclusion());

		TALL_CHAIR = registerBlock("tall_chair", TallChairBlock::new, BlockBehaviour.Properties.of()
				.mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(BlockSoundSets.WOOD).ignitedByLava().noOcclusion()
				.pushReaction(PushReaction.POPPED));

		OAK_VERTICAL_SLAB = registerBlock("oak_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_SLAB));
		SPRUCE_VERTICAL_SLAB = registerBlock("spruce_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SPRUCE_SLAB));
		BIRCH_VERTICAL_SLAB = registerBlock("birch_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BIRCH_SLAB));
		JUNGLE_VERTICAL_SLAB = registerBlock("jungle_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_SLAB));
		ACACIA_VERTICAL_SLAB = registerBlock("acacia_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.ACACIA_SLAB));
		DARK_OAK_VERTICAL_SLAB = registerBlock("dark_oak_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.DARK_OAK_SLAB));
		MANGROVE_VERTICAL_SLAB = registerBlock("mangrove_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.MANGROVE_SLAB));
		CHERRY_VERTICAL_SLAB = registerBlock("cherry_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHERRY_SLAB));
		PALE_OAK_VERTICAL_SLAB = registerBlock("pale_oak_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.PALE_OAK_SLAB));
		POPLAR_VERTICAL_SLAB = registerBlock("poplar_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POPLAR_SLAB));
		BAMBOO_VERTICAL_SLAB = registerBlock("bamboo_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BAMBOO_SLAB));
		BAMBOO_MOSAIC_VERTICAL_SLAB = registerBlock("bamboo_mosaic_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BAMBOO_MOSAIC_SLAB));
		CRIMSON_VERTICAL_SLAB = registerBlock("crimson_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CRIMSON_SLAB));
		WARPED_VERTICAL_SLAB = registerBlock("warped_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WARPED_SLAB));
		STONE_VERTICAL_SLAB = registerBlock("stone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STONE_SLAB));
		COBBLESTONE_VERTICAL_SLAB = registerBlock("cobblestone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.COBBLESTONE_SLAB));
		MOSSY_COBBLESTONE_VERTICAL_SLAB = registerBlock("mossy_cobblestone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.MOSSY_COBBLESTONE_SLAB));
		SMOOTH_STONE_VERTICAL_SLAB = registerBlock("smooth_stone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SMOOTH_STONE_SLAB));
		STONE_BRICK_VERTICAL_SLAB = registerBlock("stone_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STONE_BRICK_SLAB));
		MOSSY_STONE_BRICK_VERTICAL_SLAB = registerBlock("mossy_stone_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.MOSSY_STONE_BRICK_SLAB));
		GRANITE_VERTICAL_SLAB = registerBlock("granite_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.GRANITE_SLAB));
		POLISHED_GRANITE_VERTICAL_SLAB = registerBlock("polished_granite_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POLISHED_GRANITE_SLAB));
		DIORITE_VERTICAL_SLAB = registerBlock("diorite_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.DIORITE_SLAB));
		POLISHED_DIORITE_VERTICAL_SLAB = registerBlock("polished_diorite_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POLISHED_DIORITE_SLAB));
		ANDESITE_VERTICAL_SLAB = registerBlock("andesite_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.ANDESITE_SLAB));
		POLISHED_ANDESITE_VERTICAL_SLAB = registerBlock("polished_andesite_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POLISHED_ANDESITE_SLAB));
		COBBLED_DEEPSLATE_VERTICAL_SLAB = registerBlock("cobbled_deepslate_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.COBBLED_DEEPSLATE_SLAB));
		POLISHED_DEEPSLATE_VERTICAL_SLAB = registerBlock("polished_deepslate_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POLISHED_DEEPSLATE_SLAB));
		DEEPSLATE_BRICK_VERTICAL_SLAB = registerBlock("deepslate_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.DEEPSLATE_BRICK_SLAB));
		DEEPSLATE_TILE_VERTICAL_SLAB = registerBlock("deepslate_tile_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.DEEPSLATE_TILE_SLAB));
		TUFF_VERTICAL_SLAB = registerBlock("tuff_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.TUFF_SLAB));
		POLISHED_TUFF_VERTICAL_SLAB = registerBlock("polished_tuff_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POLISHED_TUFF_SLAB));
		TUFF_BRICK_VERTICAL_SLAB = registerBlock("tuff_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.TUFF_BRICK_SLAB));
		BRICK_VERTICAL_SLAB = registerBlock("brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BRICK_SLAB));
		MUD_BRICK_VERTICAL_SLAB = registerBlock("mud_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.MUD_BRICK_SLAB));
		RESIN_BRICK_VERTICAL_SLAB = registerBlock("resin_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.RESIN_BRICK_SLAB));
		SANDSTONE_VERTICAL_SLAB = registerBlock("sandstone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SANDSTONE_SLAB));
		SMOOTH_SANDSTONE_VERTICAL_SLAB = registerBlock("smooth_sandstone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SMOOTH_SANDSTONE_SLAB));
		CUT_SANDSTONE_VERTICAL_SLAB = registerBlock("cut_sandstone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CUT_SANDSTONE_SLAB));
		RED_SANDSTONE_VERTICAL_SLAB = registerBlock("red_sandstone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.RED_SANDSTONE_SLAB));
		SMOOTH_RED_SANDSTONE_VERTICAL_SLAB = registerBlock("smooth_red_sandstone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SMOOTH_RED_SANDSTONE_SLAB));
		CUT_RED_SANDSTONE_VERTICAL_SLAB = registerBlock("cut_red_sandstone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CUT_RED_SANDSTONE_SLAB));
		CINNABAR_VERTICAL_SLAB = registerBlock("cinnabar_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CINNABAR_SLAB));
		POLISHED_CINNABAR_VERTICAL_SLAB = registerBlock("polished_cinnabar_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POLISHED_CINNABAR_SLAB));
		CINNABAR_BRICK_VERTICAL_SLAB = registerBlock("cinnabar_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CINNABAR_BRICK_SLAB));
		SULFUR_VERTICAL_SLAB = registerBlock("sulfur_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SULFUR_SLAB));
		POLISHED_SULFUR_VERTICAL_SLAB = registerBlock("polished_sulfur_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POLISHED_SULFUR_SLAB));
		SULFUR_BRICK_VERTICAL_SLAB = registerBlock("sulfur_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SULFUR_BRICK_SLAB));
		PRISMARINE_VERTICAL_SLAB = registerBlock("prismarine_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.PRISMARINE_SLAB));
		PRISMARINE_BRICK_VERTICAL_SLAB = registerBlock("prismarine_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.PRISMARINE_BRICK_SLAB));
		DARK_PRISMARINE_VERTICAL_SLAB = registerBlock("dark_prismarine_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.DARK_PRISMARINE_SLAB));
		NETHER_BRICK_VERTICAL_SLAB = registerBlock("nether_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.NETHER_BRICK_SLAB));
		RED_NETHER_BRICK_VERTICAL_SLAB = registerBlock("red_nether_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.RED_NETHER_BRICK_SLAB));
		BLACKSTONE_VERTICAL_SLAB = registerBlock("blackstone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BLACKSTONE_SLAB));
		POLISHED_BLACKSTONE_VERTICAL_SLAB = registerBlock("polished_blackstone_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POLISHED_BLACKSTONE_SLAB));
		POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB = registerBlock("polished_blackstone_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB));
		END_STONE_BRICK_VERTICAL_SLAB = registerBlock("end_stone_brick_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.END_STONE_BRICK_SLAB));
		PURPUR_VERTICAL_SLAB = registerBlock("purpur_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.PURPUR_SLAB));
		QUARTZ_VERTICAL_SLAB = registerBlock("quartz_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.QUARTZ_SLAB));
		SMOOTH_QUARTZ_VERTICAL_SLAB = registerBlock("smooth_quartz_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SMOOTH_QUARTZ_SLAB));
		CUT_COPPER_VERTICAL_SLAB = registerBlock("cut_copper_vertical_slab", p -> new WeatheringCopperVerticalSlabBlock(WeatheringCopper.WeatherState.UNAFFECTED, p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED)));
		EXPOSED_CUT_COPPER_VERTICAL_SLAB = registerBlock("exposed_cut_copper_vertical_slab", p -> new WeatheringCopperVerticalSlabBlock(WeatheringCopper.WeatherState.EXPOSED, p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.EXPOSED)));
		WEATHERED_CUT_COPPER_VERTICAL_SLAB = registerBlock("weathered_cut_copper_vertical_slab", p -> new WeatheringCopperVerticalSlabBlock(WeatheringCopper.WeatherState.WEATHERED, p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.WEATHERED)));
		OXIDIZED_CUT_COPPER_VERTICAL_SLAB = registerBlock("oxidized_cut_copper_vertical_slab", p -> new WeatheringCopperVerticalSlabBlock(WeatheringCopper.WeatherState.OXIDIZED, p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.CUT_COPPER_SLAB.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED)));
		WAXED_CUT_COPPER_VERTICAL_SLAB = registerBlock("waxed_cut_copper_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.UNAFFECTED)));
		WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB = registerBlock("waxed_exposed_cut_copper_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.EXPOSED)));
		WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB = registerBlock("waxed_weathered_cut_copper_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.WEATHERED)));
		WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB = registerBlock("waxed_oxidized_cut_copper_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CUT_COPPER_SLAB.waxed().pick(WeatheringCopper.WeatherState.OXIDIZED)));
		WHITE_WOOL_VERTICAL_SLAB = registerBlock("white_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.WHITE)));
		ORANGE_WOOL_VERTICAL_SLAB = registerBlock("orange_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.ORANGE)));
		MAGENTA_WOOL_VERTICAL_SLAB = registerBlock("magenta_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.MAGENTA)));
		LIGHT_BLUE_WOOL_VERTICAL_SLAB = registerBlock("light_blue_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_BLUE)));
		YELLOW_WOOL_VERTICAL_SLAB = registerBlock("yellow_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.YELLOW)));
		LIME_WOOL_VERTICAL_SLAB = registerBlock("lime_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.LIME)));
		PINK_WOOL_VERTICAL_SLAB = registerBlock("pink_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.PINK)));
		GRAY_WOOL_VERTICAL_SLAB = registerBlock("gray_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.GRAY)));
		LIGHT_GRAY_WOOL_VERTICAL_SLAB = registerBlock("light_gray_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.LIGHT_GRAY)));
		CYAN_WOOL_VERTICAL_SLAB = registerBlock("cyan_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.CYAN)));
		PURPLE_WOOL_VERTICAL_SLAB = registerBlock("purple_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.PURPLE)));
		BLUE_WOOL_VERTICAL_SLAB = registerBlock("blue_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.BLUE)));
		BROWN_WOOL_VERTICAL_SLAB = registerBlock("brown_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.BROWN)));
		GREEN_WOOL_VERTICAL_SLAB = registerBlock("green_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.GREEN)));
		RED_WOOL_VERTICAL_SLAB = registerBlock("red_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.RED)));
		BLACK_WOOL_VERTICAL_SLAB = registerBlock("black_wool_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WOOL_SLAB.pick(DyeColor.BLACK)));
		WHITE_CONCRETE_VERTICAL_SLAB = registerBlock("white_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.WHITE)));
		ORANGE_CONCRETE_VERTICAL_SLAB = registerBlock("orange_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.ORANGE)));
		MAGENTA_CONCRETE_VERTICAL_SLAB = registerBlock("magenta_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.MAGENTA)));
		LIGHT_BLUE_CONCRETE_VERTICAL_SLAB = registerBlock("light_blue_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_BLUE)));
		YELLOW_CONCRETE_VERTICAL_SLAB = registerBlock("yellow_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.YELLOW)));
		LIME_CONCRETE_VERTICAL_SLAB = registerBlock("lime_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.LIME)));
		PINK_CONCRETE_VERTICAL_SLAB = registerBlock("pink_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.PINK)));
		GRAY_CONCRETE_VERTICAL_SLAB = registerBlock("gray_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.GRAY)));
		LIGHT_GRAY_CONCRETE_VERTICAL_SLAB = registerBlock("light_gray_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.LIGHT_GRAY)));
		CYAN_CONCRETE_VERTICAL_SLAB = registerBlock("cyan_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.CYAN)));
		PURPLE_CONCRETE_VERTICAL_SLAB = registerBlock("purple_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.PURPLE)));
		BLUE_CONCRETE_VERTICAL_SLAB = registerBlock("blue_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.BLUE)));
		BROWN_CONCRETE_VERTICAL_SLAB = registerBlock("brown_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.BROWN)));
		GREEN_CONCRETE_VERTICAL_SLAB = registerBlock("green_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.GREEN)));
		RED_CONCRETE_VERTICAL_SLAB = registerBlock("red_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.RED)));
		BLACK_CONCRETE_VERTICAL_SLAB = registerBlock("black_concrete_vertical_slab", VerticalSlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CONCRETE_SLAB.pick(DyeColor.BLACK)));

		OAK_LOG_STAIRS = registerBlock("oak_log_stairs", p -> new ReticulaStairBlock(Blocks.OAK_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_LOG).mapColor(MapColor.WOOD));
		OAK_LOG_SLAB = registerBlock("oak_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_LOG).mapColor(MapColor.WOOD));
		OAK_LOG_WALL = registerBlock("oak_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_LOG).mapColor(MapColor.WOOD).forceSolidOn());
		STRIPPED_OAK_LOG_STAIRS = registerBlock("stripped_oak_log_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_OAK_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_OAK_LOG).mapColor(MapColor.WOOD));
		STRIPPED_OAK_LOG_SLAB = registerBlock("stripped_oak_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_OAK_LOG).mapColor(MapColor.WOOD));
		STRIPPED_OAK_LOG_WALL = registerBlock("stripped_oak_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_OAK_LOG).mapColor(MapColor.WOOD).forceSolidOn());
		OAK_WALL = registerBlock("oak_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_PLANKS).forceSolidOn());

		SPRUCE_LOG_STAIRS = registerBlock("spruce_log_stairs", p -> new ReticulaStairBlock(Blocks.SPRUCE_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.SPRUCE_LOG).mapColor(MapColor.PODZOL));
		SPRUCE_LOG_SLAB = registerBlock("spruce_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SPRUCE_LOG).mapColor(MapColor.PODZOL));
		SPRUCE_LOG_WALL = registerBlock("spruce_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SPRUCE_LOG).mapColor(MapColor.PODZOL).forceSolidOn());
		STRIPPED_SPRUCE_LOG_STAIRS = registerBlock("stripped_spruce_log_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_SPRUCE_LOG).mapColor(MapColor.PODZOL));
		STRIPPED_SPRUCE_LOG_SLAB = registerBlock("stripped_spruce_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_SPRUCE_LOG).mapColor(MapColor.PODZOL));
		STRIPPED_SPRUCE_LOG_WALL = registerBlock("stripped_spruce_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_SPRUCE_LOG).mapColor(MapColor.PODZOL).forceSolidOn());
		SPRUCE_WALL = registerBlock("spruce_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SPRUCE_PLANKS).forceSolidOn());

		BIRCH_LOG_STAIRS = registerBlock("birch_log_stairs", p -> new ReticulaStairBlock(Blocks.BIRCH_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.BIRCH_LOG).mapColor(MapColor.SAND));
		BIRCH_LOG_SLAB = registerBlock("birch_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BIRCH_LOG).mapColor(MapColor.SAND));
		BIRCH_LOG_WALL = registerBlock("birch_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BIRCH_LOG).mapColor(MapColor.SAND).forceSolidOn());
		STRIPPED_BIRCH_LOG_STAIRS = registerBlock("stripped_birch_log_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_BIRCH_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_BIRCH_LOG).mapColor(MapColor.SAND));
		STRIPPED_BIRCH_LOG_SLAB = registerBlock("stripped_birch_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_BIRCH_LOG).mapColor(MapColor.SAND));
		STRIPPED_BIRCH_LOG_WALL = registerBlock("stripped_birch_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_BIRCH_LOG).mapColor(MapColor.SAND).forceSolidOn());
		BIRCH_WALL = registerBlock("birch_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BIRCH_PLANKS).forceSolidOn());

		JUNGLE_LOG_STAIRS = registerBlock("jungle_log_stairs", p -> new ReticulaStairBlock(Blocks.JUNGLE_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_LOG).mapColor(MapColor.DIRT));
		JUNGLE_LOG_SLAB = registerBlock("jungle_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_LOG).mapColor(MapColor.DIRT));
		JUNGLE_LOG_WALL = registerBlock("jungle_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_LOG).mapColor(MapColor.DIRT).forceSolidOn());
		STRIPPED_JUNGLE_LOG_STAIRS = registerBlock("stripped_jungle_log_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_JUNGLE_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_JUNGLE_LOG).mapColor(MapColor.DIRT));
		STRIPPED_JUNGLE_LOG_SLAB = registerBlock("stripped_jungle_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_JUNGLE_LOG).mapColor(MapColor.DIRT));
		STRIPPED_JUNGLE_LOG_WALL = registerBlock("stripped_jungle_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_JUNGLE_LOG).mapColor(MapColor.DIRT).forceSolidOn());
		JUNGLE_WALL = registerBlock("jungle_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_PLANKS).forceSolidOn());

		ACACIA_LOG_STAIRS = registerBlock("acacia_log_stairs", p -> new ReticulaStairBlock(Blocks.ACACIA_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.ACACIA_LOG).mapColor(MapColor.COLOR_ORANGE));
		ACACIA_LOG_SLAB = registerBlock("acacia_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.ACACIA_LOG).mapColor(MapColor.COLOR_ORANGE));
		ACACIA_LOG_WALL = registerBlock("acacia_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.ACACIA_LOG).mapColor(MapColor.COLOR_ORANGE).forceSolidOn());
		STRIPPED_ACACIA_LOG_STAIRS = registerBlock("stripped_acacia_log_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_ACACIA_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_ACACIA_LOG).mapColor(MapColor.COLOR_ORANGE));
		STRIPPED_ACACIA_LOG_SLAB = registerBlock("stripped_acacia_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_ACACIA_LOG).mapColor(MapColor.COLOR_ORANGE));
		STRIPPED_ACACIA_LOG_WALL = registerBlock("stripped_acacia_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_ACACIA_LOG).mapColor(MapColor.COLOR_ORANGE).forceSolidOn());
		ACACIA_WALL = registerBlock("acacia_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.ACACIA_PLANKS).forceSolidOn());

		CHERRY_LOG_STAIRS = registerBlock("cherry_log_stairs", p -> new ReticulaStairBlock(Blocks.CHERRY_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHERRY_LOG).mapColor(MapColor.TERRACOTTA_WHITE));
		CHERRY_LOG_SLAB = registerBlock("cherry_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHERRY_LOG).mapColor(MapColor.TERRACOTTA_WHITE));
		CHERRY_LOG_WALL = registerBlock("cherry_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHERRY_LOG).mapColor(MapColor.TERRACOTTA_WHITE).forceSolidOn());
		STRIPPED_CHERRY_LOG_STAIRS = registerBlock("stripped_cherry_log_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_CHERRY_LOG.defaultBlockState(), p), BlockBehaviour.Properties. ofLegacyCopy(Blocks.STRIPPED_CHERRY_LOG).mapColor(MapColor.TERRACOTTA_WHITE));
		STRIPPED_CHERRY_LOG_SLAB = registerBlock("stripped_cherry_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_CHERRY_LOG).mapColor(MapColor.TERRACOTTA_WHITE));
		STRIPPED_CHERRY_LOG_WALL = registerBlock("stripped_cherry_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_CHERRY_LOG).mapColor(MapColor.TERRACOTTA_WHITE).forceSolidOn());
		CHERRY_WALL = registerBlock("cherry_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHERRY_PLANKS).forceSolidOn());

		DARK_OAK_LOG_STAIRS = registerBlock("dark_oak_log_stairs", p -> new ReticulaStairBlock(Blocks.DARK_OAK_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.DARK_OAK_LOG).mapColor(MapColor.COLOR_BROWN));
		DARK_OAK_LOG_SLAB = registerBlock("dark_oak_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.DARK_OAK_LOG).mapColor(MapColor.COLOR_BROWN));
		DARK_OAK_LOG_WALL = registerBlock("dark_oak_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.DARK_OAK_LOG).mapColor(MapColor.COLOR_BROWN).forceSolidOn());
		STRIPPED_DARK_OAK_LOG_STAIRS = registerBlock("stripped_dark_oak_log_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(MapColor.COLOR_BROWN));
		STRIPPED_DARK_OAK_LOG_SLAB = registerBlock("stripped_dark_oak_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(MapColor.COLOR_BROWN));
		STRIPPED_DARK_OAK_LOG_WALL = registerBlock("stripped_dark_oak_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(MapColor.COLOR_BROWN).forceSolidOn());
		DARK_OAK_WALL = registerBlock("dark_oak_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.DARK_OAK_PLANKS).forceSolidOn());

		PALE_OAK_LOG_STAIRS = registerBlock("pale_oak_log_stairs", p -> new ReticulaStairBlock(Blocks.PALE_OAK_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.PALE_OAK_LOG).mapColor(Blocks.PALE_OAK_PLANKS.defaultMapColor()));
		PALE_OAK_LOG_SLAB = registerBlock("pale_oak_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.PALE_OAK_LOG).mapColor(Blocks.PALE_OAK_PLANKS.defaultMapColor()));
		PALE_OAK_LOG_WALL = registerBlock("pale_oak_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.PALE_OAK_LOG).mapColor(Blocks.PALE_OAK_PLANKS.defaultMapColor()).forceSolidOn());
		STRIPPED_PALE_OAK_LOG_STAIRS = registerBlock("stripped_pale_oak_log_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_PALE_OAK_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_PALE_OAK_LOG).mapColor(Blocks.PALE_OAK_PLANKS.defaultMapColor()));
		STRIPPED_PALE_OAK_LOG_SLAB = registerBlock("stripped_pale_oak_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_PALE_OAK_LOG).mapColor(Blocks.PALE_OAK_PLANKS.defaultMapColor()));
		STRIPPED_PALE_OAK_LOG_WALL = registerBlock("stripped_pale_oak_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_PALE_OAK_LOG).mapColor(Blocks.PALE_OAK_PLANKS.defaultMapColor()).forceSolidOn());
		PALE_OAK_WALL = registerBlock("pale_oak_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.PALE_OAK_PLANKS).forceSolidOn());

		MANGROVE_LOG_STAIRS = registerBlock("mangrove_log_stairs", p -> new ReticulaStairBlock(Blocks.MANGROVE_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.MANGROVE_LOG).mapColor(MapColor.COLOR_RED));
		MANGROVE_LOG_SLAB = registerBlock("mangrove_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.MANGROVE_LOG).mapColor(MapColor.COLOR_RED));
		MANGROVE_LOG_WALL = registerBlock("mangrove_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.MANGROVE_LOG).mapColor(MapColor.COLOR_RED).forceSolidOn());
		STRIPPED_MANGROVE_LOG_STAIRS = registerBlock("stripped_mangrove_log_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_MANGROVE_LOG).mapColor(MapColor.COLOR_RED));
		STRIPPED_MANGROVE_LOG_SLAB = registerBlock("stripped_mangrove_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_MANGROVE_LOG).mapColor(MapColor.COLOR_RED));
		STRIPPED_MANGROVE_LOG_WALL = registerBlock("stripped_mangrove_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_MANGROVE_LOG).mapColor(MapColor.COLOR_RED).forceSolidOn());
		MANGROVE_WALL = registerBlock("mangrove_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.MANGROVE_PLANKS).forceSolidOn());

		POPLAR_LOG_STAIRS = registerBlock("poplar_log_stairs", p -> new ReticulaStairBlock(Blocks.POPLAR_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.POPLAR_LOG).mapColor(MapColor.COLOR_LIGHT_GRAY));
		POPLAR_LOG_SLAB = registerBlock("poplar_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POPLAR_LOG).mapColor(MapColor.COLOR_LIGHT_GRAY));
		POPLAR_LOG_WALL = registerBlock("poplar_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POPLAR_LOG).mapColor(MapColor.COLOR_LIGHT_GRAY).forceSolidOn());
		STRIPPED_POPLAR_LOG_STAIRS = registerBlock("stripped_poplar_log_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_POPLAR_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_POPLAR_LOG).mapColor(Blocks.POPLAR_PLANKS.defaultMapColor()));
		STRIPPED_POPLAR_LOG_SLAB = registerBlock("stripped_poplar_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_POPLAR_LOG).mapColor(Blocks.POPLAR_PLANKS.defaultMapColor()));
		STRIPPED_POPLAR_LOG_WALL = registerBlock("stripped_poplar_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_POPLAR_LOG).mapColor(Blocks.POPLAR_PLANKS.defaultMapColor()).forceSolidOn());
		POPLAR_WALL = registerBlock("poplar_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POPLAR_PLANKS).forceSolidOn());

		MAPLE_LOG_STAIRS = registerBlock("maple_log_stairs", p -> new ReticulaStairBlock(MAPLE_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(MAPLE_LOG).mapColor(MapColor.WOOD));
		MAPLE_LOG_SLAB = registerBlock("maple_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(MAPLE_LOG).mapColor(MapColor.WOOD));
		MAPLE_LOG_WALL = registerBlock("maple_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(MAPLE_LOG).mapColor(MapColor.WOOD).forceSolidOn());
		STRIPPED_MAPLE_LOG_STAIRS = registerBlock("stripped_maple_log_stairs", p -> new ReticulaStairBlock(STRIPPED_MAPLE_LOG.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_MAPLE_LOG).mapColor(MapColor.WOOD));
		STRIPPED_MAPLE_LOG_SLAB = registerBlock("stripped_maple_log_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_MAPLE_LOG).mapColor(MapColor.WOOD));
		STRIPPED_MAPLE_LOG_WALL = registerBlock("stripped_maple_log_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(STRIPPED_MAPLE_LOG).mapColor(MapColor.WOOD).forceSolidOn());
		MAPLE_WALL = registerBlock("maple_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(MAPLE_PLANKS).forceSolidOn());

		BAMBOO_BLOCK_STAIRS = registerBlock("bamboo_block_stairs", p -> new ReticulaStairBlock(Blocks.BAMBOO_BLOCK.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.BAMBOO_BLOCK).mapColor(MapColor.COLOR_YELLOW));
		BAMBOO_BLOCK_SLAB = registerBlock("bamboo_block_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BAMBOO_BLOCK).mapColor(MapColor.COLOR_YELLOW));
		BAMBOO_BLOCK_WALL = registerBlock("bamboo_block_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BAMBOO_BLOCK).mapColor(MapColor.COLOR_YELLOW).forceSolidOn());
		STRIPPED_BAMBOO_BLOCK_STAIRS = registerBlock("stripped_bamboo_block_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_BAMBOO_BLOCK.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_BAMBOO_BLOCK).mapColor(MapColor.COLOR_YELLOW));
		STRIPPED_BAMBOO_BLOCK_SLAB = registerBlock("stripped_bamboo_block_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_BAMBOO_BLOCK).mapColor(MapColor.COLOR_YELLOW));
		STRIPPED_BAMBOO_BLOCK_WALL = registerBlock("stripped_bamboo_block_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_BAMBOO_BLOCK).mapColor(MapColor.COLOR_YELLOW).forceSolidOn());
		BAMBOO_WALL = registerBlock("bamboo_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BAMBOO_PLANKS).forceSolidOn());

		CRIMSON_STEM_STAIRS = registerBlock("crimson_stem_stairs", p -> new ReticulaStairBlock(Blocks.CRIMSON_STEM.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.CRIMSON_STEM).mapColor(MapColor.CRIMSON_STEM));
		CRIMSON_STEM_SLAB = registerBlock("crimson_stem_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CRIMSON_STEM).mapColor(MapColor.CRIMSON_STEM));
		CRIMSON_STEM_WALL = registerBlock("crimson_stem_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CRIMSON_STEM).mapColor(MapColor.CRIMSON_STEM).forceSolidOn());
		STRIPPED_CRIMSON_STEM_STAIRS = registerBlock("stripped_crimson_stem_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_CRIMSON_STEM).mapColor(MapColor.CRIMSON_STEM));
		STRIPPED_CRIMSON_STEM_SLAB = registerBlock("stripped_crimson_stem_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_CRIMSON_STEM).mapColor(MapColor.CRIMSON_STEM));
		STRIPPED_CRIMSON_STEM_WALL = registerBlock("stripped_crimson_stem_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_CRIMSON_STEM).mapColor(MapColor.CRIMSON_STEM).forceSolidOn());
		CRIMSON_WALL = registerBlock("crimson_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CRIMSON_PLANKS).forceSolidOn());

		WARPED_STEM_STAIRS = registerBlock("warped_stem_stairs", p -> new ReticulaStairBlock(Blocks.WARPED_STEM.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.WARPED_STEM).mapColor(MapColor.WARPED_STEM));
		WARPED_STEM_SLAB = registerBlock("warped_stem_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WARPED_STEM).mapColor(MapColor.WARPED_STEM));
		WARPED_STEM_WALL = registerBlock("warped_stem_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WARPED_STEM).mapColor(MapColor.WARPED_STEM).forceSolidOn());
		STRIPPED_WARPED_STEM_STAIRS = registerBlock("stripped_warped_stem_stairs", p -> new ReticulaStairBlock(Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), p), BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_WARPED_STEM).mapColor(MapColor.WARPED_STEM));
		STRIPPED_WARPED_STEM_SLAB = registerBlock("stripped_warped_stem_slab", SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_WARPED_STEM).mapColor(MapColor.WARPED_STEM));
		STRIPPED_WARPED_STEM_WALL = registerBlock("stripped_warped_stem_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_WARPED_STEM).mapColor(MapColor.WARPED_STEM).forceSolidOn());
		WARPED_WALL = registerBlock("warped_wall", WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WARPED_PLANKS).forceSolidOn());

		OAK_STUMP = registerBlock("oak_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_LOG).mapColor(Blocks.OAK_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_OAK_STUMP = registerBlock("stripped_oak_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_OAK_LOG).mapColor(Blocks.OAK_PLANKS.defaultMapColor()).noOcclusion());

		SPRUCE_STUMP = registerBlock("spruce_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.SPRUCE_LOG).mapColor(Blocks.SPRUCE_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_SPRUCE_STUMP = registerBlock("stripped_spruce_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_SPRUCE_LOG).mapColor(Blocks.SPRUCE_PLANKS.defaultMapColor()).noOcclusion());

		BIRCH_STUMP = registerBlock("birch_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BIRCH_LOG).mapColor(Blocks.BIRCH_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_BIRCH_STUMP = registerBlock("stripped_birch_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_BIRCH_LOG).mapColor(Blocks.BIRCH_PLANKS.defaultMapColor()).noOcclusion());

		JUNGLE_STUMP = registerBlock("jungle_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_LOG).mapColor(Blocks.JUNGLE_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_JUNGLE_STUMP = registerBlock("stripped_jungle_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_JUNGLE_LOG).mapColor(Blocks.JUNGLE_PLANKS.defaultMapColor()).noOcclusion());

		ACACIA_STUMP = registerBlock("acacia_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.ACACIA_LOG).mapColor(Blocks.ACACIA_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_ACACIA_STUMP = registerBlock("stripped_acacia_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_ACACIA_LOG).mapColor(Blocks.ACACIA_PLANKS.defaultMapColor()).noOcclusion());

		CHERRY_STUMP = registerBlock("cherry_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHERRY_LOG).mapColor(Blocks.CHERRY_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_CHERRY_STUMP = registerBlock("stripped_cherry_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_CHERRY_LOG).mapColor(Blocks.CHERRY_PLANKS.defaultMapColor()).noOcclusion());

		DARK_OAK_STUMP = registerBlock("dark_oak_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.DARK_OAK_LOG).mapColor(Blocks.DARK_OAK_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_DARK_OAK_STUMP = registerBlock("stripped_dark_oak_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_DARK_OAK_LOG).mapColor(Blocks.DARK_OAK_PLANKS.defaultMapColor()).noOcclusion());

		PALE_OAK_STUMP = registerBlock("pale_oak_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.PALE_OAK_LOG).mapColor(Blocks.PALE_OAK_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_PALE_OAK_STUMP = registerBlock("stripped_pale_oak_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_PALE_OAK_LOG).mapColor(Blocks.PALE_OAK_PLANKS.defaultMapColor()).noOcclusion());

		MANGROVE_STUMP = registerBlock("mangrove_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.MANGROVE_LOG).mapColor(Blocks.MANGROVE_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_MANGROVE_STUMP = registerBlock("stripped_mangrove_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_MANGROVE_LOG).mapColor(Blocks.MANGROVE_PLANKS.defaultMapColor()).noOcclusion());

		POPLAR_STUMP = registerBlock("poplar_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.POPLAR_LOG).mapColor(Blocks.POPLAR_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_POPLAR_STUMP = registerBlock("stripped_poplar_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_POPLAR_LOG).mapColor(Blocks.POPLAR_PLANKS.defaultMapColor()).noOcclusion());

		CRIMSON_STUMP = registerBlock("crimson_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CRIMSON_STEM).mapColor(Blocks.CRIMSON_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_CRIMSON_STUMP = registerBlock("stripped_crimson_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_CRIMSON_STEM).mapColor(Blocks.CRIMSON_PLANKS.defaultMapColor()).noOcclusion());

		WARPED_STUMP = registerBlock("warped_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.WARPED_STEM).mapColor(Blocks.WARPED_PLANKS.defaultMapColor()).noOcclusion());
		STRIPPED_WARPED_STUMP = registerBlock("stripped_warped_stump", StumpBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_WARPED_STEM).mapColor(Blocks.WARPED_PLANKS.defaultMapColor()).noOcclusion());

		FlammableBlockRegistry.getDefaultInstance().add(OAK_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_MOSAIC_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(WHITE_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(ORANGE_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(MAGENTA_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(LIGHT_BLUE_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(YELLOW_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(LIME_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(PINK_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(GRAY_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(LIGHT_GRAY_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(CYAN_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(PURPLE_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(BLUE_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(BROWN_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(GREEN_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(RED_WOOL_VERTICAL_SLAB, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(BLACK_WOOL_VERTICAL_SLAB, 30, 60);

		FlammableBlockRegistry.getDefaultInstance().add(OAK_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(OAK_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(OAK_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_OAK_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_OAK_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_OAK_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(OAK_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_SPRUCE_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_SPRUCE_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_SPRUCE_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_BIRCH_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_BIRCH_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_BIRCH_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_JUNGLE_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_JUNGLE_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_JUNGLE_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_ACACIA_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_ACACIA_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_ACACIA_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_CHERRY_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_CHERRY_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_CHERRY_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_DARK_OAK_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_DARK_OAK_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_DARK_OAK_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_PALE_OAK_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_PALE_OAK_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_PALE_OAK_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_MANGROVE_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_MANGROVE_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_MANGROVE_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_POPLAR_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_POPLAR_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_POPLAR_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_HARDWOOD_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_HARDWOOD_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_HARDWOOD_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_SOFTWOOD_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_SOFTWOOD_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_SOFTWOOD_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_MAPLE_LOG_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_MAPLE_LOG_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_MAPLE_LOG_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_BLOCK_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_BLOCK_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_BLOCK_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_BAMBOO_BLOCK_STAIRS, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_BAMBOO_BLOCK_SLAB, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_BAMBOO_BLOCK_WALL, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_WALL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(TWIGS, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHEWED_LOG, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(OAK_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_OAK_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_SPRUCE_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_BIRCH_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_JUNGLE_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_ACACIA_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_CHERRY_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_DARK_OAK_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_PALE_OAK_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_MANGROVE_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_POPLAR_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_HARDWOOD_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_SOFTWOOD_STUMP, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_HEMP, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(ROPE, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(TRELLIS, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_CABBAGES, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_LETTUCE, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_ONIONS, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_WHEAT, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_COFFEE, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(SMALL_TEA_BUSH, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(TEA_BUSH, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_TEA_BUSH, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_PEPPERS, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_BLUEBERRIES, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_STRAWBERRIES, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_RASPBERRIES, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_BLACKBERRIES, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(PINECONES, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_TOMATOES, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_CARROTS, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_POTATOES, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_BEETROOTS, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(WILD_RICE, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(SANDY_SHRUB, 60, 100);
		FlammableBlockRegistry.getDefaultInstance().add(RICE_BALE, 60, 20);
		FlammableBlockRegistry.getDefaultInstance().add(STRAW_BALE, 60, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CABBAGE_CRATE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(TOMATO_CRATE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ONION_CRATE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CARROT_CRATE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POTATO_CRATE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BEETROOT_CRATE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(RICE_BAG, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(SUGAR_BAG, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(GUNPOWDER_BAG, 30, 60);
		FlammableBlockRegistry.getDefaultInstance().add(COMPOST_HEAP, 5, 20);
		BlockTransformerHelper.registerTilling(LOAM, LOAM_FARMLAND.defaultBlockState());
		FlammableBlockRegistry.getDefaultInstance().add(BARK_BASKET, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(OAK_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_CUTTING_BOARD, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(OAK_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_CARTOGRAPHY_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(OAK_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_FLETCHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(OAK_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_SMITHING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_LOOM, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_LECTERN, 30, 20);
		FlammableBlockRegistry.getDefaultInstance().add(OAK_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_COMPOSTER, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(OAK_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_BARREL, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(HARDWOOD_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SOFTWOOD_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(POPLAR_CRAFTING_TABLE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(OAK_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(SPRUCE_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BIRCH_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(JUNGLE_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(ACACIA_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(DARK_OAK_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(PALE_OAK_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MANGROVE_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(BAMBOO_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(CHERRY_CHEST, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_PLANKS, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_LOG, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_MAPLE_LOG, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_WOOD, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(STRIPPED_MAPLE_WOOD, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_STAIRS, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_VERTICAL_SLAB, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_FENCE, 5, 20);
		FlammableBlockRegistry.getDefaultInstance().add(MAPLE_FENCE_GATE, 5, 20);

		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(OAK_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(SPRUCE_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(BIRCH_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(JUNGLE_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(ACACIA_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(PALE_OAK_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(MANGROVE_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(BAMBOO_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(CHERRY_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(POPLAR_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(CRIMSON_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(WARPED_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(HARDWOOD_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(SOFTWOOD_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(QUELL_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(THREN_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.CARTOGRAPHER, Set.copyOf(VESH_CARTOGRAPHY_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(OAK_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(SPRUCE_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(JUNGLE_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(ACACIA_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(DARK_OAK_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(PALE_OAK_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(MANGROVE_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(BAMBOO_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(CHERRY_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(POPLAR_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(CRIMSON_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(WARPED_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(HARDWOOD_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(SOFTWOOD_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(QUELL_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(THREN_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FLETCHER, Set.copyOf(VESH_FLETCHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(OAK_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(SPRUCE_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(BIRCH_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(JUNGLE_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(ACACIA_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(PALE_OAK_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(MANGROVE_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(BAMBOO_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(CHERRY_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(POPLAR_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(CRIMSON_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(WARPED_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(HARDWOOD_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(SOFTWOOD_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(QUELL_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(THREN_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.TOOLSMITH, Set.copyOf(VESH_SMITHING_TABLE.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(SPRUCE_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(BIRCH_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(JUNGLE_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(ACACIA_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(DARK_OAK_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(PALE_OAK_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(MANGROVE_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(BAMBOO_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(CHERRY_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(POPLAR_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(CRIMSON_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(WARPED_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(HARDWOOD_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(SOFTWOOD_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(QUELL_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(THREN_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.SHEPHERD, Set.copyOf(VESH_LOOM.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(SPRUCE_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(BIRCH_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(JUNGLE_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(ACACIA_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(DARK_OAK_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(PALE_OAK_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(MANGROVE_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(BAMBOO_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(CHERRY_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(POPLAR_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(CRIMSON_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(WARPED_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(HARDWOOD_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(SOFTWOOD_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(QUELL_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(THREN_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.LIBRARIAN, Set.copyOf(VESH_LECTERN.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(OAK_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(SPRUCE_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(BIRCH_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(JUNGLE_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(ACACIA_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(DARK_OAK_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(PALE_OAK_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(MANGROVE_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(BAMBOO_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(CHERRY_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(POPLAR_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(CRIMSON_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(WARPED_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(HARDWOOD_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(SOFTWOOD_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(QUELL_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(THREN_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FARMER, Set.copyOf(VESH_COMPOSTER.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(OAK_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(BIRCH_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(JUNGLE_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(ACACIA_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(DARK_OAK_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(PALE_OAK_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(MANGROVE_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(BAMBOO_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(CHERRY_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(POPLAR_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(CRIMSON_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(WARPED_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(HARDWOOD_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(SOFTWOOD_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(QUELL_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(THREN_BARREL.getStateDefinition().getPossibleStates()));
		PoiTypes.registerBlockStates(PoiTypes.FISHERMAN, Set.copyOf(VESH_BARREL.getStateDefinition().getPossibleStates()));

		OxidizableBlocksRegistry.registerNextStage(CUT_COPPER_VERTICAL_SLAB, EXPOSED_CUT_COPPER_VERTICAL_SLAB);
		OxidizableBlocksRegistry.registerNextStage(EXPOSED_CUT_COPPER_VERTICAL_SLAB, WEATHERED_CUT_COPPER_VERTICAL_SLAB);
		OxidizableBlocksRegistry.registerNextStage(WEATHERED_CUT_COPPER_VERTICAL_SLAB, OXIDIZED_CUT_COPPER_VERTICAL_SLAB);
		OxidizableBlocksRegistry.registerWaxable(CUT_COPPER_VERTICAL_SLAB, WAXED_CUT_COPPER_VERTICAL_SLAB);
		OxidizableBlocksRegistry.registerWaxable(EXPOSED_CUT_COPPER_VERTICAL_SLAB, WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB);
		OxidizableBlocksRegistry.registerWaxable(WEATHERED_CUT_COPPER_VERTICAL_SLAB, WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB);
		OxidizableBlocksRegistry.registerWaxable(OXIDIZED_CUT_COPPER_VERTICAL_SLAB, WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB);
		OxidizableBlocksRegistry.registerNextStage(COPPER_WIRE, EXPOSED_COPPER_WIRE);
		OxidizableBlocksRegistry.registerNextStage(EXPOSED_COPPER_WIRE, WEATHERED_COPPER_WIRE);
		OxidizableBlocksRegistry.registerNextStage(WEATHERED_COPPER_WIRE, OXIDIZED_COPPER_WIRE);
		OxidizableBlocksRegistry.registerWaxable(COPPER_WIRE, WAXED_COPPER_WIRE);
		OxidizableBlocksRegistry.registerWaxable(EXPOSED_COPPER_WIRE, WAXED_EXPOSED_COPPER_WIRE);
		OxidizableBlocksRegistry.registerWaxable(WEATHERED_COPPER_WIRE, WAXED_WEATHERED_COPPER_WIRE);
		OxidizableBlocksRegistry.registerWaxable(OXIDIZED_COPPER_WIRE, WAXED_OXIDIZED_COPPER_WIRE);

		BlockTransformerHelper.registerStripping(HARDWOOD_LOG, STRIPPED_HARDWOOD_LOG);
		BlockTransformerHelper.registerStripping(SOFTWOOD_LOG, STRIPPED_SOFTWOOD_LOG);
		BlockTransformerHelper.registerStripping(MAPLE_WOOD, STRIPPED_MAPLE_WOOD);
		BlockTransformerHelper.registerStripping(MAPLE_LOG, STRIPPED_MAPLE_LOG);
		BlockTransformerHelper.registerStripping(JELLYPALM_LOG, STRIPPED_JELLYPALM_LOG);
		BlockTransformerHelper.registerStripping(JELLYPALM_WOOD, STRIPPED_JELLYPALM_WOOD);
		BlockTransformerHelper.registerStripping(QUELL_STEM, STRIPPED_QUELL_STEM);
		BlockTransformerHelper.registerStripping(QUELL_WOOD, STRIPPED_QUELL_WOOD);
		BlockTransformerHelper.registerStripping(THREN_STALK, STRIPPED_THREN_STALK);
		BlockTransformerHelper.registerStripping(THREN_WOOD, STRIPPED_THREN_WOOD);
		BlockTransformerHelper.registerStripping(VESH_STEM, STRIPPED_VESH_STEM);
		BlockTransformerHelper.registerStripping(VESH_WOOD, STRIPPED_VESH_WOOD);
		BlockTransformerHelper.registerStripping(OAK_LOG_STAIRS, STRIPPED_OAK_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(OAK_LOG_SLAB, STRIPPED_OAK_LOG_SLAB);
		BlockTransformerHelper.registerStripping(OAK_LOG_WALL, STRIPPED_OAK_LOG_WALL);
		BlockTransformerHelper.registerStripping(SPRUCE_LOG_STAIRS, STRIPPED_SPRUCE_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(SPRUCE_LOG_SLAB, STRIPPED_SPRUCE_LOG_SLAB);
		BlockTransformerHelper.registerStripping(SPRUCE_LOG_WALL, STRIPPED_SPRUCE_LOG_WALL);
		BlockTransformerHelper.registerStripping(BIRCH_LOG_STAIRS, STRIPPED_BIRCH_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(BIRCH_LOG_SLAB, STRIPPED_BIRCH_LOG_SLAB);
		BlockTransformerHelper.registerStripping(BIRCH_LOG_WALL, STRIPPED_BIRCH_LOG_WALL);
		BlockTransformerHelper.registerStripping(JUNGLE_LOG_STAIRS, STRIPPED_JUNGLE_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(JUNGLE_LOG_SLAB, STRIPPED_JUNGLE_LOG_SLAB);
		BlockTransformerHelper.registerStripping(JUNGLE_LOG_WALL, STRIPPED_JUNGLE_LOG_WALL);
		BlockTransformerHelper.registerStripping(ACACIA_LOG_STAIRS, STRIPPED_ACACIA_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(ACACIA_LOG_SLAB, STRIPPED_ACACIA_LOG_SLAB);
		BlockTransformerHelper.registerStripping(ACACIA_LOG_WALL, STRIPPED_ACACIA_LOG_WALL);
		BlockTransformerHelper.registerStripping(CHERRY_LOG_STAIRS, STRIPPED_CHERRY_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(CHERRY_LOG_SLAB, STRIPPED_CHERRY_LOG_SLAB);
		BlockTransformerHelper.registerStripping(CHERRY_LOG_WALL, STRIPPED_CHERRY_LOG_WALL);
		BlockTransformerHelper.registerStripping(DARK_OAK_LOG_STAIRS, STRIPPED_DARK_OAK_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(DARK_OAK_LOG_SLAB, STRIPPED_DARK_OAK_LOG_SLAB);
		BlockTransformerHelper.registerStripping(DARK_OAK_LOG_WALL, STRIPPED_DARK_OAK_LOG_WALL);
		BlockTransformerHelper.registerStripping(PALE_OAK_LOG_STAIRS, STRIPPED_PALE_OAK_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(PALE_OAK_LOG_SLAB, STRIPPED_PALE_OAK_LOG_SLAB);
		BlockTransformerHelper.registerStripping(PALE_OAK_LOG_WALL, STRIPPED_PALE_OAK_LOG_WALL);
		BlockTransformerHelper.registerStripping(MANGROVE_LOG_STAIRS, STRIPPED_MANGROVE_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(MANGROVE_LOG_SLAB, STRIPPED_MANGROVE_LOG_SLAB);
		BlockTransformerHelper.registerStripping(MANGROVE_LOG_WALL, STRIPPED_MANGROVE_LOG_WALL);
		BlockTransformerHelper.registerStripping(POPLAR_LOG_STAIRS, STRIPPED_POPLAR_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(POPLAR_LOG_SLAB, STRIPPED_POPLAR_LOG_SLAB);
		BlockTransformerHelper.registerStripping(POPLAR_LOG_WALL, STRIPPED_POPLAR_LOG_WALL);
		BlockTransformerHelper.registerStripping(HARDWOOD_LOG_STAIRS, STRIPPED_HARDWOOD_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(HARDWOOD_LOG_SLAB, STRIPPED_HARDWOOD_LOG_SLAB);
		BlockTransformerHelper.registerStripping(HARDWOOD_LOG_WALL, STRIPPED_HARDWOOD_LOG_WALL);
		BlockTransformerHelper.registerStripping(SOFTWOOD_LOG_STAIRS, STRIPPED_SOFTWOOD_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(QUELL_STEM_STAIRS, STRIPPED_QUELL_STEM_STAIRS);
		BlockTransformerHelper.registerStripping(THREN_STALK_STAIRS, STRIPPED_THREN_STALK_STAIRS);
		BlockTransformerHelper.registerStripping(VESH_STEM_STAIRS, STRIPPED_VESH_STEM_STAIRS);
		BlockTransformerHelper.registerStripping(SOFTWOOD_LOG_SLAB, STRIPPED_SOFTWOOD_LOG_SLAB);
		BlockTransformerHelper.registerStripping(QUELL_STEM_SLAB, STRIPPED_QUELL_STEM_SLAB);
		BlockTransformerHelper.registerStripping(THREN_STALK_SLAB, STRIPPED_THREN_STALK_SLAB);
		BlockTransformerHelper.registerStripping(VESH_STEM_SLAB, STRIPPED_VESH_STEM_SLAB);
		BlockTransformerHelper.registerStripping(SOFTWOOD_LOG_WALL, STRIPPED_SOFTWOOD_LOG_WALL);
		BlockTransformerHelper.registerStripping(QUELL_STEM_WALL, STRIPPED_QUELL_STEM_WALL);
		BlockTransformerHelper.registerStripping(THREN_STALK_WALL, STRIPPED_THREN_STALK_WALL);
		BlockTransformerHelper.registerStripping(VESH_STEM_WALL, STRIPPED_VESH_STEM_WALL);
		BlockTransformerHelper.registerStripping(MAPLE_LOG_STAIRS, STRIPPED_MAPLE_LOG_STAIRS);
		BlockTransformerHelper.registerStripping(MAPLE_LOG_SLAB, STRIPPED_MAPLE_LOG_SLAB);
		BlockTransformerHelper.registerStripping(MAPLE_LOG_WALL, STRIPPED_MAPLE_LOG_WALL);
		BlockTransformerHelper.registerStripping(BAMBOO_BLOCK_STAIRS, STRIPPED_BAMBOO_BLOCK_STAIRS);
		BlockTransformerHelper.registerStripping(BAMBOO_BLOCK_SLAB, STRIPPED_BAMBOO_BLOCK_SLAB);
		BlockTransformerHelper.registerStripping(BAMBOO_BLOCK_WALL, STRIPPED_BAMBOO_BLOCK_WALL);
		BlockTransformerHelper.registerStripping(CRIMSON_STEM_STAIRS, STRIPPED_CRIMSON_STEM_STAIRS);
		BlockTransformerHelper.registerStripping(CRIMSON_STEM_SLAB, STRIPPED_CRIMSON_STEM_SLAB);
		BlockTransformerHelper.registerStripping(CRIMSON_STEM_WALL, STRIPPED_CRIMSON_STEM_WALL);
		BlockTransformerHelper.registerStripping(WARPED_STEM_STAIRS, STRIPPED_WARPED_STEM_STAIRS);
		BlockTransformerHelper.registerStripping(WARPED_STEM_SLAB, STRIPPED_WARPED_STEM_SLAB);
		BlockTransformerHelper.registerStripping(WARPED_STEM_WALL, STRIPPED_WARPED_STEM_WALL);
		BlockTransformerHelper.registerStripping(OAK_STUMP, STRIPPED_OAK_STUMP);
		BlockTransformerHelper.registerStripping(SPRUCE_STUMP, STRIPPED_SPRUCE_STUMP);
		BlockTransformerHelper.registerStripping(BIRCH_STUMP, STRIPPED_BIRCH_STUMP);
		BlockTransformerHelper.registerStripping(JUNGLE_STUMP, STRIPPED_JUNGLE_STUMP);
		BlockTransformerHelper.registerStripping(ACACIA_STUMP, STRIPPED_ACACIA_STUMP);
		BlockTransformerHelper.registerStripping(CHERRY_STUMP, STRIPPED_CHERRY_STUMP);
		BlockTransformerHelper.registerStripping(DARK_OAK_STUMP, STRIPPED_DARK_OAK_STUMP);
		BlockTransformerHelper.registerStripping(PALE_OAK_STUMP, STRIPPED_PALE_OAK_STUMP);
		BlockTransformerHelper.registerStripping(MANGROVE_STUMP, STRIPPED_MANGROVE_STUMP);
		BlockTransformerHelper.registerStripping(POPLAR_STUMP, STRIPPED_POPLAR_STUMP);
		BlockTransformerHelper.registerStripping(CRIMSON_STUMP, STRIPPED_CRIMSON_STUMP);
		BlockTransformerHelper.registerStripping(WARPED_STUMP, STRIPPED_WARPED_STUMP);
		BlockTransformerHelper.registerStripping(HARDWOOD_STUMP, STRIPPED_HARDWOOD_STUMP);
		BlockTransformerHelper.registerStripping(SOFTWOOD_STUMP, STRIPPED_SOFTWOOD_STUMP);
		BlockTransformerHelper.registerStripping(QUELL_STUMP, STRIPPED_QUELL_STUMP);
		BlockTransformerHelper.registerStripping(THREN_STUMP, STRIPPED_THREN_STUMP);
		BlockTransformerHelper.registerStripping(VESH_STUMP, STRIPPED_VESH_STUMP);

		BlockTransformerHelper.registerAxe(BlockTransformer.BlockTransformData.builder(RuleBasedStateProvider.builder()
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(EXPOSED_CUT_COPPER_VERTICAL_SLAB), new CopyPropertiesProvider(CUT_COPPER_VERTICAL_SLAB))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(WEATHERED_CUT_COPPER_VERTICAL_SLAB), new CopyPropertiesProvider(EXPOSED_CUT_COPPER_VERTICAL_SLAB))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(OXIDIZED_CUT_COPPER_VERTICAL_SLAB), new CopyPropertiesProvider(WEATHERED_CUT_COPPER_VERTICAL_SLAB))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(EXPOSED_COPPER_WIRE), new CopyPropertiesProvider(COPPER_WIRE))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(WEATHERED_COPPER_WIRE), new CopyPropertiesProvider(EXPOSED_COPPER_WIRE))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(OXIDIZED_COPPER_WIRE), new CopyPropertiesProvider(WEATHERED_COPPER_WIRE))
				.build()).sound(SoundEvents.AXE_SCRAPE).particle(BlockTransformer.TransformParticle.SCRAPE).consumeOnUse(false).build());

		BlockTransformerHelper.registerAxe(BlockTransformer.BlockTransformData.builder(RuleBasedStateProvider.builder()
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(WAXED_CUT_COPPER_VERTICAL_SLAB), new CopyPropertiesProvider(CUT_COPPER_VERTICAL_SLAB))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB), new CopyPropertiesProvider(EXPOSED_CUT_COPPER_VERTICAL_SLAB))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB), new CopyPropertiesProvider(WEATHERED_CUT_COPPER_VERTICAL_SLAB))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB), new CopyPropertiesProvider(OXIDIZED_CUT_COPPER_VERTICAL_SLAB))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(WAXED_COPPER_WIRE), new CopyPropertiesProvider(COPPER_WIRE))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(WAXED_EXPOSED_COPPER_WIRE), new CopyPropertiesProvider(EXPOSED_COPPER_WIRE))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(WAXED_WEATHERED_COPPER_WIRE), new CopyPropertiesProvider(WEATHERED_COPPER_WIRE))
				.ifTrueThenProvide(BlockPredicate.matchesBlocks(WAXED_OXIDIZED_COPPER_WIRE), new CopyPropertiesProvider(OXIDIZED_COPPER_WIRE))
				.build()).sound(SoundEvents.AXE_WAX_OFF).particle(BlockTransformer.TransformParticle.WAX_OFF).consumeOnUse(false).build());
	}

	private static Block registerBlock(final String name, final Function<BlockBehaviour.Properties, Block> factory, final BlockBehaviour.Properties properties) {
		ResourceKey<Block> id = ResourceKey.create(Registries.BLOCK, Reticula.id(name));
		Block block = factory.apply(properties.setId(id));
		return Registry.register(BuiltInRegistries.BLOCK, id, block);
	}

	public static void bootstrap() {
	}
}
