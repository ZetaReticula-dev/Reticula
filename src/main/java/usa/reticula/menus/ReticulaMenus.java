package usa.reticula.menus;

import usa.reticula.blocks.custom.electric.ElectricMenu;
import usa.reticula.blocks.custom.blast_furnace.ElectricBlastFurnaceMenu;
import usa.reticula.blocks.custom.machine.MachineKind;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.AssemblyAnvilMenu;
import usa.reticula.blocks.custom.BarkBasketMenu;
import usa.reticula.blocks.custom.FletchingTableMenu;
import usa.reticula.blocks.custom.ToolBenchMenu;
import usa.reticula.blocks.custom.cooking.CookingPotMenu;
import usa.reticula.blocks.custom.cooking.TeaPotMenu;
import usa.reticula.blocks.custom.enchanting.EnchantingInfuserMenu;
import usa.reticula.blocks.custom.sawmill.SawmillMenu;
import usa.reticula.blocks.custom.smelting.SmelterHeaterMenu;
import usa.reticula.blocks.custom.smelting.SmelterMenu;
import usa.reticula.blocks.custom.smelting.SmelterTier;
import usa.reticula.items.custom.enchanting.SpellBookMenu;

public final class ReticulaMenus {
	public static final MenuType<ElectricMenu> WINDER = Registry.register(BuiltInRegistries.MENU, Reticula.id("winder"),
			new MenuType<>((id, inventory) -> new ElectricMenu(MachineKind.WINDER, id, inventory), FeatureFlags.VANILLA_SET));
	public static final MenuType<ElectricMenu> ASSEMBLER = Registry.register(BuiltInRegistries.MENU, Reticula.id("assembler"),
			new MenuType<>((id, inventory) -> new ElectricMenu(MachineKind.ASSEMBLER, id, inventory), FeatureFlags.VANILLA_SET));
	public static final MenuType<ElectricBlastFurnaceMenu> ELECTRIC_BLAST_FURNACE = Registry.register(BuiltInRegistries.MENU, Reticula.id("electric_blast_furnace"),
			new MenuType<>(ElectricBlastFurnaceMenu::new, FeatureFlags.VANILLA_SET));
	public static final MenuType<FletchingTableMenu> FLETCHING_TABLE = Registry.register(BuiltInRegistries.MENU, Reticula.id("fletching_table"),
			new MenuType<>(FletchingTableMenu::new, FeatureFlags.VANILLA_SET));
	public static final MenuType<ToolBenchMenu> TOOL_BENCH = Registry.register(BuiltInRegistries.MENU, Reticula.id("tool_bench"),
			new MenuType<>(ToolBenchMenu::new, FeatureFlags.VANILLA_SET));
	public static final MenuType<SawmillMenu> SAWMILL = Registry.register(BuiltInRegistries.MENU, Reticula.id("sawmill"),
			new MenuType<>(SawmillMenu::new, FeatureFlags.VANILLA_SET));
	public static final MenuType<AssemblyAnvilMenu> ASSEMBLY_ANVIL = Registry.register(BuiltInRegistries.MENU, Reticula.id("assembly_anvil"),
			new MenuType<>(AssemblyAnvilMenu::new, FeatureFlags.VANILLA_SET));
	public static final MenuType<SmelterMenu> BRICK_FURNACE = Registry.register(BuiltInRegistries.MENU, Reticula.id("brick_furnace"),
			new MenuType<>((containerId, inventory) -> new SmelterMenu(containerId, inventory, SmelterTier.BRICK), FeatureFlags.VANILLA_SET));
	public static final MenuType<SmelterMenu> MUD_BRICK_FURNACE = Registry.register(BuiltInRegistries.MENU, Reticula.id("mud_brick_furnace"),
			new MenuType<>((containerId, inventory) -> new SmelterMenu(containerId, inventory, SmelterTier.MUD_BRICK), FeatureFlags.VANILLA_SET));
	public static final MenuType<SmelterHeaterMenu> SMELTER_HEATER = Registry.register(BuiltInRegistries.MENU, Reticula.id("smelter_heater"),
			new MenuType<>(SmelterHeaterMenu::new, FeatureFlags.VANILLA_SET));
	public static final MenuType<SmelterMenu> FIRECLAY_SMELTER = Registry.register(BuiltInRegistries.MENU, Reticula.id("fireclay_smelter"),
			new MenuType<>((containerId, inventory) -> new SmelterMenu(containerId, inventory, SmelterTier.FIRECLAY), FeatureFlags.VANILLA_SET));
	public static final MenuType<SmelterMenu> CINDER_SMELTER = Registry.register(BuiltInRegistries.MENU, Reticula.id("cinder_smelter"),
			new MenuType<>((containerId, inventory) -> new SmelterMenu(containerId, inventory, SmelterTier.CINDER), FeatureFlags.VANILLA_SET));

	public static final MenuType<TeaPotMenu> COPPER_TEA_POT = Registry.register(BuiltInRegistries.MENU, Reticula.id("copper_tea_pot"),
			new MenuType<>(TeaPotMenu::new, FeatureFlags.VANILLA_SET));
	public static final MenuType<CookingPotMenu> COOKING_POT = Registry.register(BuiltInRegistries.MENU, Reticula.id("cooking_pot"),
			new MenuType<>(CookingPotMenu::new, FeatureFlags.VANILLA_SET));

	public static final MenuType<BarkBasketMenu> BARK_BASKET = Registry.register(BuiltInRegistries.MENU, Reticula.id("bark_basket"),
			new MenuType<>(BarkBasketMenu::new, FeatureFlags.VANILLA_SET));

	public static final MenuType<usa.reticula.blocks.custom.TableClothMenu> TABLE_CLOTH = Registry.register(BuiltInRegistries.MENU, Reticula.id("table_cloth"),
			new MenuType<>(usa.reticula.blocks.custom.TableClothMenu::new, FeatureFlags.VANILLA_SET));

	public static final MenuType<EnchantingInfuserMenu> ENCHANTING_INFUSER = Registry.register(BuiltInRegistries.MENU, Reticula.id("enchanting_infuser"),
			new ExtendedMenuType<EnchantingInfuserMenu, ItemEnchantments>(EnchantingInfuserMenu::new, ItemEnchantments.STREAM_CODEC));
	public static final MenuType<SpellBookMenu> SPELL_BOOK = Registry.register(BuiltInRegistries.MENU, Reticula.id("spell_book"),
			new ExtendedMenuType<SpellBookMenu, ItemEnchantments>(SpellBookMenu::new, ItemEnchantments.STREAM_CODEC));

	public static void bootstrap() {
	}

	private ReticulaMenus() {
	}
}
