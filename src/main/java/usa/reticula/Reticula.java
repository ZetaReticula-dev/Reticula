package usa.reticula;

import usa.reticula.commands.ReticulaCommands;
import usa.reticula.blocks.custom.power_armor.PowerArmor;
import usa.reticula.blocks.custom.machine.MachineRecipe;
import usa.reticula.blocks.custom.power.PowerNets;
import usa.reticula.blocks.custom.motion.ShaftNets;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import usa.reticula.creative_tabs.ReticulaItemsTab;
import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.components.ReticulaDataComponents;
import usa.reticula.effects.ReticulaMobEffects;
import usa.reticula.creative_tabs.ReticulaBlocksTab;
import usa.reticula.creative_tabs.ReticulaWoodVariantsTab;
import usa.reticula.blocks.custom.FletchingTableEvents;
import usa.reticula.blocks.custom.MelonCarvingEvents;
import usa.reticula.blocks.custom.PumpkinPieEvents;
import usa.reticula.items.custom.MilkBottleEvents;
import usa.reticula.blocks.custom.xp_tank.XpTankEvents;
import usa.reticula.config.ReticulaConfig;
import usa.reticula.fluids.ReticulaFluids;
import usa.reticula.entities.ButterflySpawner;
import usa.reticula.entities.ReticulaEntities;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.entities.WornBackpack;
import usa.reticula.entities.WornHat;
import usa.reticula.entities.WornToolBelt;
import usa.reticula.gamerules.ReticulaGameRules;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.HappyGhastBalloonEvents;
import usa.reticula.items.custom.PlayerMaskNetworking;
import usa.reticula.items.custom.SkinTalismanNetworking;
import usa.reticula.items.custom.GlowSquidBucketEvents;
import usa.reticula.items.custom.GliderStamina;
import usa.reticula.items.custom.enchanting.EnchantingTablets;
import usa.reticula.items.custom.fishing.FishBestiary;
import usa.reticula.items.custom.fishing.FishingCatches;
import usa.reticula.items.custom.fishing.FishingMinigameEvents;
import usa.reticula.items.custom.ender.ThemedEyes;
import usa.reticula.items.custom.AbandonedCampLootEvents;
import usa.reticula.items.custom.KnifeLootEvents;
import usa.reticula.items.custom.FieldGuideEvents;
import usa.reticula.items.custom.knapping.KnappingEvents;
import usa.reticula.items.custom.BackpackNetworking;
import usa.reticula.items.custom.ToolBeltNetworking;
import usa.reticula.menus.ReticulaMenus;
import usa.reticula.particles.ReticulaParticles;
import usa.reticula.recipes.ReticulaRecipes;
import usa.reticula.recipes.SharedRecipeUnlocks;
import usa.reticula.sounds.ReticulaSounds;
import usa.reticula.worldgen.ReticulaBiomes;
import usa.reticula.worldgen.ReticulaConfiguredFeatures;
import usa.reticula.worldgen.ReticulaDensityFunctions;

public class Reticula implements ModInitializer {
	public static final String MOD_ID = "reticula";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ReticulaConfig.bootstrap();
		ReticulaSounds.bootstrap();
		ReticulaParticles.bootstrap();
		ReticulaGameRules.bootstrap();
		ReticulaDataComponents.bootstrap();
		ReticulaMobEffects.bootstrap();
		ReticulaFluids.bootstrap();
		ReticulaBlocks.bootstrap();
		ReticulaBlockEntities.bootstrap();
		ReticulaMenus.bootstrap();
		ReticulaRecipes.bootstrap();
		MachineRecipe.register();
		ReticulaEntities.bootstrap();
		ReticulaItems.bootstrap();
		PowerNets.register();
		ShaftNets.register();
		PowerArmor.register();
		ReticulaBlocksTab.bootstrap();
		ReticulaWoodVariantsTab.bootstrap();
		PumpkinPieEvents.bootstrap();
		MilkBottleEvents.bootstrap();
		XpTankEvents.bootstrap();
		FletchingTableEvents.bootstrap();
		MelonCarvingEvents.bootstrap();
		PlayerMaskNetworking.bootstrap();
		SkinTalismanNetworking.bootstrap();
		HappyGhastBalloonEvents.bootstrap();
		ButterflySpawner.bootstrap();
		ToolBeltNetworking.bootstrap();
		BackpackNetworking.bootstrap();
		GliderStamina.bootstrap();
		GlowSquidBucketEvents.bootstrap();
		KnifeLootEvents.bootstrap();
		AbandonedCampLootEvents.bootstrap();
		FishBestiary.bootstrap();
		FishingCatches.bootstrap();
		FishingMinigameEvents.bootstrap();
		EnchantingTablets.bootstrap();
		ThemedEyes.bootstrap();
		KnappingEvents.bootstrap();
		SharedRecipeUnlocks.bootstrap();
		FieldGuideEvents.bootstrap();
		PlayerWornItems.bootstrap();
		WornHat.bootstrap();
		WornToolBelt.bootstrap();
		WornBackpack.bootstrap();
		ReticulaCommands.bootstrap();
		ReticulaConfiguredFeatures.bootstrap();
		ReticulaBiomes.bootstrap();
		ReticulaDensityFunctions.bootstrap();
		ReticulaItemsTab.bootstrap();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
