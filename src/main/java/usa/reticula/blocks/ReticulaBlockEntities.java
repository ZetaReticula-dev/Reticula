package usa.reticula.blocks;

import usa.reticula.blocks.custom.power_armor.PowerArmorBlockEntity;
import usa.reticula.blocks.custom.motion.MotionBlockEntity;
import usa.reticula.blocks.custom.power.BatteryBlockEntity;
import usa.reticula.blocks.custom.power.InstrumentBlockEntity;
import usa.reticula.blocks.custom.belt.BeltBlock;
import usa.reticula.blocks.custom.belt.BeltBlockEntity;
import usa.reticula.blocks.custom.belt.ExtractorBlockEntity;
import usa.reticula.blocks.custom.belt.SplitterBlockEntity;
import usa.reticula.blocks.custom.belt.BeltStorage;
import usa.reticula.blocks.custom.workshop.WorkshopBlockEntity;
import usa.reticula.blocks.custom.electric.ElectricBlockEntity;
import usa.reticula.blocks.custom.blast_furnace.ElectricBlastFurnaceBlockEntity;
import usa.reticula.blocks.custom.blast_furnace.FurnaceHatchBlockEntity;
import usa.reticula.blocks.custom.blast_furnace.EnergyHatchBlockEntity;
import usa.reticula.blocks.custom.machine.ItemHatchBlockEntity;
import usa.reticula.blocks.custom.machine.MachineBlockEntity;
import net.minecraft.core.Direction;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import java.util.HashSet;
import java.util.Set;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.TickTask;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.CopperWireBlockEntity;
import usa.reticula.blocks.custom.CraftingBenchBlockEntity;
import usa.reticula.blocks.custom.CrankRecordPlayerBlockEntity;
import usa.reticula.blocks.custom.ReticulaChestBlockEntity;
import usa.reticula.blocks.custom.PlacerBlockEntity;
import usa.reticula.blocks.custom.ClayFurnaceBlockEntity;
import usa.reticula.blocks.custom.StatueBlockEntity;
import usa.reticula.blocks.custom.BackpackBlockEntity;
import usa.reticula.blocks.custom.BarkBasketBlockEntity;
import usa.reticula.blocks.custom.PackagedBlockEntity;
import usa.reticula.blocks.custom.StoveBlockEntity;
import usa.reticula.blocks.custom.cooking.CookingPotBlockEntity;
import usa.reticula.blocks.custom.cooking.SkilletBlockEntity;
import usa.reticula.blocks.custom.cooking.TeaPotBlockEntity;
import usa.reticula.blocks.custom.cutting.CuttingBoardBlockEntity;
import usa.reticula.blocks.custom.enchanting.EnchantingInfuserBlockEntity;
import usa.reticula.blocks.custom.smelting.CastingBlockEntity;
import usa.reticula.blocks.custom.smelting.CastingChannelBlockEntity;
import usa.reticula.blocks.custom.smelting.FaucetBlockEntity;
import usa.reticula.blocks.custom.smelting.SmelterControlBlockEntity;
import usa.reticula.blocks.custom.smelting.SmelterHeaterBlockEntity;
import usa.reticula.blocks.custom.smelting.SmelterTankBlockEntity;
import usa.reticula.blocks.custom.fluid_tank.FluidTankBlockEntity;
import usa.reticula.blocks.custom.xp_tank.XpTankBlockEntity;

public class ReticulaBlockEntities {
	public static final BlockEntityType<MotionBlockEntity> MOTION = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("motion"),
			new BlockEntityType<>(MotionBlockEntity::new, Set.of(ReticulaBlocks.SHAFT, ReticulaBlocks.SMALL_GEAR, ReticulaBlocks.LARGE_GEAR, ReticulaBlocks.FLYWHEEL, ReticulaBlocks.HAND_CRANK, ReticulaBlocks.WATER_WHEEL, ReticulaBlocks.WINDMILL, ReticulaBlocks.DYNAMO, ReticulaBlocks.MOTOR, ReticulaBlocks.SHAFT_BEARING)));
	public static final BlockEntityType<InstrumentBlockEntity> INSTRUMENT = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("instrument"),
			new BlockEntityType<>(InstrumentBlockEntity::new, Set.of(ReticulaBlocks.METER)));
	public static final BlockEntityType<BatteryBlockEntity> BATTERY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("battery"),
			new BlockEntityType<>(BatteryBlockEntity::new, Set.of(ReticulaBlocks.BATTERY)));
	public static final BlockEntityType<WorkshopBlockEntity> WORKSHOP = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("workshop"),
			new BlockEntityType<>(WorkshopBlockEntity::new, Set.of(ReticulaBlocks.CRUSHER, ReticulaBlocks.WASHER, ReticulaBlocks.PRESS, ReticulaBlocks.LATHE, ReticulaBlocks.WIRE_MILL)));
	public static final BlockEntityType<ElectricBlockEntity> ELECTRIC = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("electric"),
			new BlockEntityType<>(ElectricBlockEntity::new, Set.of(ReticulaBlocks.WINDER, ReticulaBlocks.ASSEMBLER)));
	public static final BlockEntityType<MachineBlockEntity> MACHINE_CONTROLS = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("machine_controls"),
			new BlockEntityType<>(MachineBlockEntity::new, Set.of(ReticulaBlocks.MACHINE_CONTROLS)));
	public static final BlockEntityType<ItemHatchBlockEntity> ITEM_HATCH = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("item_hatch"),
			new BlockEntityType<>(ItemHatchBlockEntity::new, Set.of(ReticulaBlocks.ITEM_HATCH, ReticulaBlocks.SCRAP_HATCH)));
	public static final BlockEntityType<ElectricBlastFurnaceBlockEntity> ELECTRIC_BLAST_FURNACE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("electric_blast_furnace"),
			new BlockEntityType<>(ElectricBlastFurnaceBlockEntity::new, Set.of(ReticulaBlocks.STEEL_ELECTRIC_BLAST_FURNACE)));
	public static final BlockEntityType<FurnaceHatchBlockEntity> FURNACE_HATCH = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("furnace_hatch"),
			new BlockEntityType<>(FurnaceHatchBlockEntity::new, Set.of(ReticulaBlocks.STEEL_INPUT_HATCH, ReticulaBlocks.STEEL_OUTPUT_HATCH)));
	public static final BlockEntityType<EnergyHatchBlockEntity> ENERGY_HATCH = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("energy_hatch"),
			new BlockEntityType<>(EnergyHatchBlockEntity::new, Set.of(ReticulaBlocks.STEEL_ENERGY_HATCH)));
	public static final BlockEntityType<BeltBlockEntity> BELT = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("belt"),
			new BlockEntityType<>(BeltBlockEntity::new, Set.of(ReticulaBlocks.BELT)));
	public static final BlockEntityType<ExtractorBlockEntity> EXTRACTOR = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("extractor"),
			new BlockEntityType<>(ExtractorBlockEntity::new, Set.of(ReticulaBlocks.EXTRACTOR)));
	public static final BlockEntityType<SplitterBlockEntity> SPLITTER = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("splitter"),
			new BlockEntityType<>(SplitterBlockEntity::new, Set.of(ReticulaBlocks.SPLITTER)));
	public static final BlockEntityType<PowerArmorBlockEntity> COPPER_POWER_ARMOR = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reticula.id("copper_power_armor"),
			new BlockEntityType<>(PowerArmorBlockEntity::new, Set.of(ReticulaBlocks.COPPER_POWER_ARMOR)));
	public static final BlockEntityType<ReticulaChestBlockEntity> CHEST;

	public static final BlockEntityType<StatueBlockEntity> STATUE;

	public static final BlockEntityType<StoveBlockEntity> STOVE;

	public static final BlockEntityType<CuttingBoardBlockEntity> CUTTING_BOARD;

	public static final BlockEntityType<CookingPotBlockEntity> COOKING_POT;
	public static final BlockEntityType<TeaPotBlockEntity> COPPER_TEA_POT;
	public static final BlockEntityType<SkilletBlockEntity> SKILLET;

	public static final BlockEntityType<CraftingBenchBlockEntity> CRAFTING_BENCH;

	public static final BlockEntityType<BarkBasketBlockEntity> BARK_BASKET;
	public static final BlockEntityType<BackpackBlockEntity> BACKPACK;
	public static final BlockEntityType<PackagedBlockEntity> PACKAGED_BLOCK;
	public static final BlockEntityType<usa.reticula.blocks.custom.TableClothBlockEntity> TABLE_CLOTH;

	public static final BlockEntityType<ClayFurnaceBlockEntity> CLAY_FURNACE;

	public static final BlockEntityType<SmelterControlBlockEntity> SMELTER_CONTROL_BLOCK;

	public static final BlockEntityType<SmelterTankBlockEntity> SMELTER_TANK;
	public static final BlockEntityType<FluidTankBlockEntity> FLUID_TANK;
	public static final BlockEntityType<XpTankBlockEntity> XP_TANK;
	public static final BlockEntityType<SmelterHeaterBlockEntity> SMELTER_HEATER;


	public static final BlockEntityType<CastingBlockEntity> CASTING;

	public static final BlockEntityType<FaucetBlockEntity> FAUCET;
	public static final BlockEntityType<CastingChannelBlockEntity> CASTING_CHANNEL;

	public static final BlockEntityType<CrankRecordPlayerBlockEntity> CRANK_RECORD_PLAYER;

	public static final BlockEntityType<PlacerBlockEntity> PLACER;

	public static final BlockEntityType<CopperWireBlockEntity> COPPER_WIRE;

	public static final BlockEntityType<EnchantingInfuserBlockEntity> ENCHANTING_INFUSER;

	static {
		Set<Block> chestBlocks = new HashSet<>(Set.of(
				ReticulaBlocks.OAK_CHEST, ReticulaBlocks.SPRUCE_CHEST, ReticulaBlocks.BIRCH_CHEST, ReticulaBlocks.JUNGLE_CHEST,
				ReticulaBlocks.ACACIA_CHEST, ReticulaBlocks.DARK_OAK_CHEST, ReticulaBlocks.PALE_OAK_CHEST, ReticulaBlocks.MANGROVE_CHEST,
				ReticulaBlocks.BAMBOO_CHEST, ReticulaBlocks.CHERRY_CHEST, ReticulaBlocks.CRIMSON_CHEST, ReticulaBlocks.WARPED_CHEST, ReticulaBlocks.HARDWOOD_CHEST, ReticulaBlocks.SOFTWOOD_CHEST, ReticulaBlocks.QUELL_CHEST, ReticulaBlocks.THREN_CHEST, ReticulaBlocks.VESH_CHEST));

		ResourceKey<BlockEntityType<?>> chestId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("chest"));
		CHEST = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, chestId,
				new BlockEntityType<>(ReticulaChestBlockEntity::new, chestBlocks));

		ResourceKey<BlockEntityType<?>> statueId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("statue"));
		STATUE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, statueId,
				new BlockEntityType<>(StatueBlockEntity::new, Set.of(ReticulaBlocks.STATUE)));

		ResourceKey<BlockEntityType<?>> stoveId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("stove"));
		STOVE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, stoveId,
				new BlockEntityType<>(StoveBlockEntity::new, Set.of(ReticulaBlocks.STOVE)));

		ResourceKey<BlockEntityType<?>> barkBasketId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("bark_basket"));
		BARK_BASKET = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, barkBasketId,
				new BlockEntityType<>(BarkBasketBlockEntity::new, Set.of(ReticulaBlocks.BARK_BASKET)));

		ResourceKey<BlockEntityType<?>> backpackId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("backpack"));
		BACKPACK = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, backpackId,
				new BlockEntityType<>(BackpackBlockEntity::new, Set.of(ReticulaBlocks.BACKPACK)));

		ResourceKey<BlockEntityType<?>> tableClothId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("table_cloth"));
		TABLE_CLOTH = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, tableClothId,
				new BlockEntityType<>(usa.reticula.blocks.custom.TableClothBlockEntity::new, Set.of(ReticulaBlocks.TABLE_CLOTH)));

		ResourceKey<BlockEntityType<?>> packagedBlockId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("packaged_block"));
		PACKAGED_BLOCK = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, packagedBlockId,
				new BlockEntityType<>(PackagedBlockEntity::new, Set.of(ReticulaBlocks.PACKAGED_BLOCK)));

		ResourceKey<BlockEntityType<?>> cuttingBoardId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("cutting_board"));
		CUTTING_BOARD = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, cuttingBoardId,
				new BlockEntityType<>(CuttingBoardBlockEntity::new, Set.of(ReticulaBlocks.OAK_CUTTING_BOARD, ReticulaBlocks.SPRUCE_CUTTING_BOARD, ReticulaBlocks.BIRCH_CUTTING_BOARD, ReticulaBlocks.JUNGLE_CUTTING_BOARD, ReticulaBlocks.ACACIA_CUTTING_BOARD, ReticulaBlocks.CHERRY_CUTTING_BOARD, ReticulaBlocks.DARK_OAK_CUTTING_BOARD, ReticulaBlocks.PALE_OAK_CUTTING_BOARD, ReticulaBlocks.MANGROVE_CUTTING_BOARD, ReticulaBlocks.POPLAR_CUTTING_BOARD, ReticulaBlocks.BAMBOO_CUTTING_BOARD, ReticulaBlocks.CRIMSON_CUTTING_BOARD, ReticulaBlocks.WARPED_CUTTING_BOARD, ReticulaBlocks.HARDWOOD_CUTTING_BOARD, ReticulaBlocks.SOFTWOOD_CUTTING_BOARD, ReticulaBlocks.QUELL_CUTTING_BOARD, ReticulaBlocks.THREN_CUTTING_BOARD, ReticulaBlocks.VESH_CUTTING_BOARD, ReticulaBlocks.MAPLE_CUTTING_BOARD)));

		ResourceKey<BlockEntityType<?>> cookingPotId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("cooking_pot"));
		COOKING_POT = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, cookingPotId,
				new BlockEntityType<>(CookingPotBlockEntity::new, Set.of(ReticulaBlocks.COOKING_POT)));

		ResourceKey<BlockEntityType<?>> copperTeaPotId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("copper_tea_pot"));
		COPPER_TEA_POT = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, copperTeaPotId,
				new BlockEntityType<>(TeaPotBlockEntity::new, Set.of(ReticulaBlocks.COPPER_TEA_POT)));

		ResourceKey<BlockEntityType<?>> skilletId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("skillet"));
		SKILLET = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, skilletId,
				new BlockEntityType<>(SkilletBlockEntity::new, Set.of(ReticulaBlocks.SKILLET)));

		ResourceKey<BlockEntityType<?>> craftingBenchId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("crafting_bench"));
		CRAFTING_BENCH = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, craftingBenchId,
				new BlockEntityType<>(CraftingBenchBlockEntity::new, Set.of(ReticulaBlocks.CRAFTING_BENCH)));

		ResourceKey<BlockEntityType<?>> clayFurnaceId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("clay_furnace"));
		CLAY_FURNACE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, clayFurnaceId,
				new BlockEntityType<>(ClayFurnaceBlockEntity::new, Set.of(ReticulaBlocks.CLAY_FURNACE)));

		ResourceKey<BlockEntityType<?>> smelterControlBlockId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("smelter_control_block"));
		SMELTER_CONTROL_BLOCK = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, smelterControlBlockId,
				new BlockEntityType<>(SmelterControlBlockEntity::new, Set.of(ReticulaBlocks.BRICK_FURNACE, ReticulaBlocks.MUD_BRICK_FURNACE, ReticulaBlocks.FIRECLAY_SMELTER, ReticulaBlocks.CINDER_SMELTER)));

		ResourceKey<BlockEntityType<?>> smelterHeaterId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("smelter_heater"));
		SMELTER_HEATER = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, smelterHeaterId,
				new BlockEntityType<>(SmelterHeaterBlockEntity::new, Set.of(ReticulaBlocks.BRICK_HEATER, ReticulaBlocks.MUD_BRICK_HEATER)));

		ResourceKey<BlockEntityType<?>> smelterTankId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("smelter_fuel_tank"));
		SMELTER_TANK = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, smelterTankId,
				new BlockEntityType<>(SmelterTankBlockEntity::new, Set.of(ReticulaBlocks.FIRECLAY_FUEL_TANK, ReticulaBlocks.CINDER_FUEL_TANK)));

		ResourceKey<BlockEntityType<?>> fluidTankId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("fluid_tank"));
		FLUID_TANK = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, fluidTankId,
				new BlockEntityType<>(FluidTankBlockEntity::new, Set.of(ReticulaBlocks.COPPER_FLUID_TANK)));

		ResourceKey<BlockEntityType<?>> xpTankId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("xp_tank"));
		XP_TANK = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, xpTankId,
				new BlockEntityType<>(XpTankBlockEntity::new, Set.of(ReticulaBlocks.XP_TANK)));

		ResourceKey<BlockEntityType<?>> castingId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("casting"));
		CASTING = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, castingId,
				new BlockEntityType<>(CastingBlockEntity::new, Set.of(ReticulaBlocks.CASTING_TABLE, ReticulaBlocks.CASTING_BASIN)));

		ResourceKey<BlockEntityType<?>> faucetId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("faucet"));
		FAUCET = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, faucetId,
				new BlockEntityType<>(FaucetBlockEntity::new, Set.of(ReticulaBlocks.FAUCET)));

		ResourceKey<BlockEntityType<?>> castingChannelId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("casting_channel"));
		CASTING_CHANNEL = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, castingChannelId,
				new BlockEntityType<>(CastingChannelBlockEntity::new, Set.of(ReticulaBlocks.CASTING_CHANNEL)));

		ResourceKey<BlockEntityType<?>> crankRecordPlayerId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("crank_record_player"));
		CRANK_RECORD_PLAYER = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, crankRecordPlayerId,
				new BlockEntityType<>(CrankRecordPlayerBlockEntity::new, Set.of(ReticulaBlocks.CRANK_RECORD_PLAYER)));

		ResourceKey<BlockEntityType<?>> placerId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("placer"));
		PLACER = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, placerId,
				new BlockEntityType<>(PlacerBlockEntity::new, Set.of(ReticulaBlocks.PLACER)));

		ResourceKey<BlockEntityType<?>> copperWireId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("copper_wire"));
		COPPER_WIRE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, copperWireId,
				new BlockEntityType<>(CopperWireBlockEntity::new, Set.of(ReticulaBlocks.COPPER_WIRE, ReticulaBlocks.EXPOSED_COPPER_WIRE, ReticulaBlocks.WEATHERED_COPPER_WIRE, ReticulaBlocks.OXIDIZED_COPPER_WIRE,
						ReticulaBlocks.WAXED_COPPER_WIRE, ReticulaBlocks.WAXED_EXPOSED_COPPER_WIRE, ReticulaBlocks.WAXED_WEATHERED_COPPER_WIRE, ReticulaBlocks.WAXED_OXIDIZED_COPPER_WIRE)));

		ResourceKey<BlockEntityType<?>> enchantingInfuserId = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Reticula.id("enchanting_infuser"));
		ENCHANTING_INFUSER = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, enchantingInfuserId,
				new BlockEntityType<>(EnchantingInfuserBlockEntity::new, Set.of(ReticulaBlocks.ENCHANTING_INFUSER)));
	}

	public static void bootstrap() {
		// Without this, pipes of other mods would go through what hoppers use, which can't take anything back.
		ItemStorage.SIDED.registerForBlocks((level, pos, state, blockEntity, side) -> {
			final BeltBlockEntity belt = side == Direction.UP ? BeltBlock.belt(level, pos, state) : null;
			return belt == null ? Storage.empty() : new BeltStorage(belt, BeltBlock.middle(level, pos, state));
		}, ReticulaBlocks.BELT);
		FluidStorage.SIDED.registerForBlockEntity((tank, side) -> tank.controller().fluidStorage(), FLUID_TANK);
		ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> {
			if (blockEntity instanceof final FluidTankBlockEntity tank) {
				level.getServer().schedule(new TickTask(level.getServer().getTickCount(), tank::checkAfterLoad));
			}
		});
		BlockEntityTypes.CAMPFIRE.addValidBlock(ReticulaBlocks.CAMPFIRE_KINDLING);
		BlockEntityTypes.ENCHANTING_TABLE.addValidBlock(ReticulaBlocks.ENCHANTING_INFUSER);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.SPRUCE_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.BIRCH_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.JUNGLE_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.ACACIA_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.DARK_OAK_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.PALE_OAK_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.MANGROVE_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.BAMBOO_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.CHERRY_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.POPLAR_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.CRIMSON_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.WARPED_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.HARDWOOD_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.SOFTWOOD_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.QUELL_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.THREN_LECTERN);
		BlockEntityTypes.LECTERN.addValidBlock(ReticulaBlocks.VESH_LECTERN);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.OAK_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.BIRCH_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.JUNGLE_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.ACACIA_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.DARK_OAK_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.PALE_OAK_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.MANGROVE_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.BAMBOO_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.CHERRY_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.POPLAR_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.CRIMSON_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.WARPED_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.HARDWOOD_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.SOFTWOOD_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.QUELL_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.THREN_BARREL);
		BlockEntityTypes.BARREL.addValidBlock(ReticulaBlocks.VESH_BARREL);
	}
}
