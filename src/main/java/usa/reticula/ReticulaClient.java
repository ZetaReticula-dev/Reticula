package usa.reticula;

import usa.reticula.blocks.custom.power_armor.client.PowerArmorClient;
import usa.reticula.blocks.custom.motion.MotionBlockEntity;
import usa.reticula.blocks.custom.belt.BeltBlockEntity;
import usa.reticula.blocks.custom.belt.SplitterBlockEntity;
import usa.reticula.blocks.custom.workshop.WorkshopBlockEntity;
import usa.reticula.blocks.custom.electric.ElectricBlockEntity;
import usa.reticula.blocks.custom.electric.ElectricMenu;
import usa.reticula.blocks.custom.motion.client.MotionRenderer;
import usa.reticula.blocks.custom.workshop.client.WorkshopRenderer;
import usa.reticula.blocks.custom.electric.client.ElectricRenderer;
import usa.reticula.blocks.custom.electric.client.ElectricScreen;
import usa.reticula.blocks.custom.belt.client.BeltRenderer;
import usa.reticula.blocks.custom.belt.client.SplitterRenderer;
import usa.reticula.blocks.custom.blast_furnace.client.ElectricBlastFurnaceScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;
import java.util.List;

import com.mojang.serialization.MapCodec;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackType;
import net.minecraft.client.color.block.BlockTintSources;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.particles.ReticulaParticles;
import usa.reticula.particles.client.SteamParticle;
import usa.reticula.blocks.custom.client.ScaledFoliageTintSource;
import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.fluids.ReticulaFluids;
import usa.reticula.blocks.custom.client.FletchingTableScreen;
import usa.reticula.blocks.custom.client.ToolBenchScreen;
import usa.reticula.blocks.custom.sawmill.client.SawmillScreen;
import usa.reticula.blocks.custom.enchanting.client.EnchantingInfuserRenderer;
import usa.reticula.blocks.custom.enchanting.client.EnchantingInfuserScreen;
import usa.reticula.items.custom.enchanting.client.SpellBookScreen;
import usa.reticula.items.custom.fishing.AnglersBestiaryItem;
import usa.reticula.items.custom.fishing.FishingMinigameEvents;
import usa.reticula.items.custom.fishing.client.AnglersBestiaryScreen;
import usa.reticula.items.custom.fishing.client.FishingMinigameScreen;
import usa.reticula.blocks.custom.client.BarkBasketScreen;
import usa.reticula.blocks.custom.client.CraftingBenchRenderer;
import usa.reticula.blocks.custom.client.CuttingBoardRenderer;
import usa.reticula.items.custom.BarkBasketTooltip;
import usa.reticula.items.custom.client.ClientBarkBasketTooltip;
import usa.reticula.blocks.custom.smelting.client.CastingChannelRenderer;
import usa.reticula.blocks.custom.smelting.client.CastingRenderer;
import usa.reticula.blocks.custom.smelting.client.FaucetRenderer;
import usa.reticula.blocks.custom.smelting.client.SmelterRenderer;
import usa.reticula.blocks.custom.smelting.client.SmelterHeaterScreen;
import usa.reticula.blocks.custom.smelting.client.SmelterScreen;
import usa.reticula.blocks.custom.smelting.client.SmelterTankRenderer;
import usa.reticula.blocks.custom.fluid_tank.client.FluidTankRenderer;
import usa.reticula.blocks.custom.client.ReticulaChestRenderer;
import usa.reticula.blocks.custom.client.StatueRenderer;
import usa.reticula.blocks.custom.client.StoveRenderer;
import usa.reticula.blocks.custom.client.CrankRecordPlayerCrankModel;
import usa.reticula.blocks.custom.client.CrankRecordPlayerRenderer;
import usa.reticula.blocks.custom.client.CrankRecordPlayerSounds;
import usa.reticula.entities.ReticulaEntities;
import usa.reticula.entities.custom.client.AnimatedEntityTexture;
import usa.reticula.entities.custom.client.CoreBurnerRenderer;
import usa.reticula.entities.custom.client.IceChunkRenderer;
import usa.reticula.entities.custom.client.BrownBearModel;
import usa.reticula.entities.custom.client.BrownBearRenderer;
import usa.reticula.entities.custom.client.ButterflyModel;
import usa.reticula.entities.custom.client.CrabModel;
import usa.reticula.entities.custom.client.FishModel;
import usa.reticula.entities.custom.client.FishModels;
import usa.reticula.entities.custom.client.FishRenderer;
import usa.reticula.entities.custom.client.CritterRenderers;
import usa.reticula.entities.custom.client.IceologerModel;
import usa.reticula.entities.custom.client.IceologerRenderer;
import usa.reticula.entities.custom.client.GrapplingHookRenderer;
import usa.reticula.entities.custom.client.LashingPotatoHookRenderer;
import usa.reticula.entities.custom.client.MoobloomRenderer;
import usa.reticula.entities.custom.client.MoolipRenderer;
import usa.reticula.entities.custom.client.SnareBallModel;
import usa.reticula.entities.custom.client.SnareBallRenderer;
import usa.reticula.entities.custom.client.SnowmanRenderer;
import usa.reticula.entities.custom.client.TropicalSlimeRenderer;
import usa.reticula.items.custom.PlayerMaskItem;
import usa.reticula.items.custom.GuideBookItem;
import usa.reticula.items.custom.SkinTalismanItem;
import usa.reticula.items.custom.client.guide.GuideBookLoader;
import usa.reticula.items.custom.client.guide.GuideBookScreen;
import usa.reticula.items.custom.client.guide.MultiblockPictureRenderer;
import usa.reticula.items.custom.client.LashingPotatoExtended;
import usa.reticula.items.custom.client.SkinInputScreen;
import usa.reticula.items.custom.ToolBeltTooltip;
import usa.reticula.items.custom.client.ClientToolBeltTooltip;
import usa.reticula.items.custom.client.BackpackLayer;
import usa.reticula.items.custom.client.GliderLayer;
import usa.reticula.items.custom.client.FlowerCrownLayer;
import usa.reticula.items.custom.client.RamHornsLayer;
import usa.reticula.items.custom.client.GliderStaminaHud;
import usa.reticula.items.custom.client.ToolBeltLayer;
import usa.reticula.keybind.ReticulaKeybinds;
import usa.reticula.menus.ReticulaMenus;

public class ReticulaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		usa.reticula.items.custom.client.CanFluidTint.bootstrap();
		// Each has to have the same name as its block entity type.
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Reticula.id("motion"),
				(BlockEntityRendererProvider<MotionBlockEntity, MotionRenderer.State>) MotionRenderer::new);
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Reticula.id("workshop"),
				(BlockEntityRendererProvider<WorkshopBlockEntity, WorkshopRenderer.State>) WorkshopRenderer::new);
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Reticula.id("electric"),
				(BlockEntityRendererProvider<ElectricBlockEntity, ElectricRenderer.State>) ElectricRenderer::new);
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Reticula.id("belt"),
				(BlockEntityRendererProvider<BeltBlockEntity, BeltRenderer.State>) BeltRenderer::new);
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Reticula.id("splitter"),
				(BlockEntityRendererProvider<SplitterBlockEntity, SplitterRenderer.State>) SplitterRenderer::new);
		WorkshopRenderer.registerModels();
		PowerArmorClient.register();
		ElectricRenderer.registerModels();
		MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, ReticulaMenus.ELECTRIC_BLAST_FURNACE,
				ElectricBlastFurnaceScreen::new);
		MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, ReticulaMenus.WINDER, electricScreen());
		MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, ReticulaMenus.ASSEMBLER, electricScreen());
		// Renderers and screens are client registries since 26.4; Fabric defers their freeze until after client init.
		final WritableRegistry<BlockEntityRendererProvider<?, ?>> blockEntityRenderers =
				(WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;
		final WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> menuScreens =
				(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN;
		final Registry<EntityRendererProvider<?>> entityRenderers = BuiltInClientRegistries.ENTITY_RENDERER;

		// Copies vanilla's chest model/animation but reads the sprite per wood type - see ReticulaChestRenderer.
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.CHEST, ReticulaChestRenderer::new);

		// Renders the real PlayerModel textured with the statue's stored profile - see StatueRenderer.
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.STATUE, StatueRenderer::new);

		// Copies vanilla's campfire item renderer, in a 2x3 grid instead of 4 spread around the rim - see StoveRenderer.
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.STOVE, StoveRenderer::new);
		// Smelter metal is real fluid blocks except each metal's under-a-block remainder; casting fills and faucet streams are only amounts. Renderers draw those.
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.SMELTER_CONTROL_BLOCK, SmelterRenderer::new);
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.CASTING, CastingRenderer::new);
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.CUTTING_BOARD, CuttingBoardRenderer::new);
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.CRAFTING_BENCH, CraftingBenchRenderer::new);
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.FAUCET, FaucetRenderer::new);
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.CASTING_CHANNEL, CastingChannelRenderer::new);
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.SMELTER_TANK, SmelterTankRenderer::new);
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.FLUID_TANK, FluidTankRenderer::new);

		// Vanilla's floating book with the infuser's own texture - see EnchantingInfuserRenderer.
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.ENCHANTING_INFUSER, EnchantingInfuserRenderer::new);

		// Same shape as vanilla's lava FluidModel (FluidStateModelSet): still + flowing sprite, no overlay, no tint.
		// Vanilla's grey water textures, tinted ender teal.
		FluidRenderingRegistry.register(ReticulaFluids.VOID_BRINE, new FluidModel.Unbaked(new Material(Identifier.withDefaultNamespace("block/water_still")),
				new Material(Identifier.withDefaultNamespace("block/water_flow")), new Material(Identifier.withDefaultNamespace("block/water_overlay")),
				BlockTintSources.constant(0xFF3FE0C5)));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_COPPER, new FluidModel.Unbaked(new Material(Reticula.id("block/molten_copper")),
				new Material(Reticula.id("block/molten_copper_flow")), null, null));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_GOLD, new FluidModel.Unbaked(new Material(Reticula.id("block/molten_gold")),
				new Material(Reticula.id("block/molten_gold_flow")), null, null));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_IRON, new FluidModel.Unbaked(new Material(Reticula.id("block/molten_iron")),
				new Material(Reticula.id("block/molten_iron_flow")), null, null));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_DEBRIS, new FluidModel.Unbaked(new Material(Reticula.id("block/molten_debris")),
				new Material(Reticula.id("block/molten_debris_flow")), null, null));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_NETHERITE, new FluidModel.Unbaked(new Material(Reticula.id("block/molten_netherite")),
				new Material(Reticula.id("block/molten_netherite_flow")), null, null));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_TIN, new FluidModel.Unbaked(new Material(MoltenMetal.TIN.texture()),
				new Material(MoltenMetal.TIN.texture().withSuffix("_flow")), null, null));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_ZINC, new FluidModel.Unbaked(new Material(MoltenMetal.ZINC.texture()),
				new Material(MoltenMetal.ZINC.texture().withSuffix("_flow")), null, null));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_NICKEL, new FluidModel.Unbaked(new Material(MoltenMetal.NICKEL.texture()),
				new Material(MoltenMetal.NICKEL.texture().withSuffix("_flow")), null, null));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_BRONZE, new FluidModel.Unbaked(new Material(MoltenMetal.BRONZE.texture()),
				new Material(MoltenMetal.BRONZE.texture().withSuffix("_flow")), null, null));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_BRASS, new FluidModel.Unbaked(new Material(MoltenMetal.BRASS.texture()),
				new Material(MoltenMetal.BRASS.texture().withSuffix("_flow")), null, null));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_CUPRONICKEL, new FluidModel.Unbaked(new Material(MoltenMetal.CUPRONICKEL.texture()),
				new Material(MoltenMetal.CUPRONICKEL.texture().withSuffix("_flow")), null, null));
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_STEEL, new FluidModel.Unbaked(new Material(Reticula.id("block/molten_steel")),
				new Material(Reticula.id("block/molten_steel_flow")), null, null));
		// Vanilla's lava until molten glass has a texture of its own (MoltenGeometry.textureId borrows it too).
		FluidRenderingRegistry.register(ReticulaFluids.MOLTEN_GLASS, new FluidModel.Unbaked(new Material(Identifier.withDefaultNamespace("block/lava_still")),
				new Material(Identifier.withDefaultNamespace("block/lava_flow")), null, null));

		// Lays the inserted disc flat on the platter and spins it with the song - see CrankRecordPlayerRenderer.
		BlockEntityRenderers.register(blockEntityRenderers, ReticulaBlockEntities.CRANK_RECORD_PLAYER, CrankRecordPlayerRenderer::new);
		// The crank is a model part rather than part of the block model so the renderer can turn it.
		ModelLayerRegistry.registerModelLayer(CrankRecordPlayerCrankModel.METAL_LAYER, CrankRecordPlayerCrankModel::createMetalLayer);
		ModelLayerRegistry.registerModelLayer(CrankRecordPlayerCrankModel.HANDLE_LAYER, CrankRecordPlayerCrankModel::createHandleLayer);
		// Starts/resumes each record player's pausable song - vanilla jukeboxes do this off a level event instead.
		CrankRecordPlayerSounds.bootstrap();

		ParticleProviderRegistry.getInstance().register(ReticulaParticles.STEAM, SteamParticle.Provider::new);

		// Vanilla's fletching table gets a menu - see FletchingTableEvents.
		MenuScreens.register(menuScreens, ReticulaMenus.FLETCHING_TABLE, FletchingTableScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.TOOL_BENCH, ToolBenchScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.SAWMILL, SawmillScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.ENCHANTING_INFUSER, EnchantingInfuserScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.SPELL_BOOK, SpellBookScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.BRICK_FURNACE, SmelterScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.MUD_BRICK_FURNACE, SmelterScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.SMELTER_HEATER, SmelterHeaterScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.FIRECLAY_SMELTER, SmelterScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.CINDER_SMELTER, SmelterScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.BARK_BASKET, BarkBasketScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.COOKING_POT, usa.reticula.blocks.custom.cooking.client.CookingPotScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.COPPER_TEA_POT, usa.reticula.blocks.custom.cooking.client.TeaPotScreen::new);
		MenuScreens.register(menuScreens, ReticulaMenus.TABLE_CLOTH, usa.reticula.blocks.custom.client.TableClothScreen::new);

		// Vanilla's foliage tint (oak/jungle/acacia/dark oak) pushed sage for apple and blue-green for snapnut, so they
		// stand apart from oak in every biome. Both textures are neutral, so a new leaf block needs a line here too.
		BlockColorRegistry.register(List.of(new ScaledFoliageTintSource(1.06F, 1.0F, 1.75F)), ReticulaBlocks.FLOWERING_APPLE_LEAVES,
				ReticulaBlocks.APPLE_LEAVES);
		BlockColorRegistry.register(List.of(new ScaledFoliageTintSource(0.68F, 0.93F, 1.7F)), ReticulaBlocks.SNAPNUT_LEAVES);

		// Vanilla tints fern/short grass with this source. Reeds use grass() rather than sugarCane() so particles
		// and other level-less contexts still get the default grass green instead of the raw greyscale texture.
		// Only tintindex 0 (the greyscale stems/leaves) is tinted; the cattail-brown overlay is not.
		BlockColorRegistry.register(List.of(BlockTintSources.grass()), ReticulaBlocks.REEDS);

		// Copies vanilla's slime renderer/model; the inner texture animates - see AnimatedEntityTexture.
		ModelLayerRegistry.registerModelLayer(TropicalSlimeRenderer.LAYER, TropicalSlimeRenderer::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(TropicalSlimeRenderer.OUTER_LAYER, TropicalSlimeRenderer::createOuterLayer);
		ModelLayerRegistry.registerModelLayer(TropicalSlimeRenderer.EYES_LAYER, TropicalSlimeRenderer::createEyesLayer);
		EntityRenderers.register(entityRenderers, ReticulaEntities.TROPICAL_SLIME, TropicalSlimeRenderer::new);

		// Copies vanilla's mooshroom renderer/cow model; flowers are model cubes instead of a block layer - see MoobloomRenderer.
		ModelLayerRegistry.registerModelLayer(MoobloomRenderer.LAYER, MoobloomRenderer::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(MoobloomRenderer.BABY_LAYER, MoobloomRenderer::createBabyLayer);
		EntityRenderers.register(entityRenderers, ReticulaEntities.MOOBLOOM, MoobloomRenderer::new);

		// Same as the moobloom with its own skin and flower layout - see MoolipRenderer.
		ModelLayerRegistry.registerModelLayer(MoolipRenderer.LAYER, MoolipRenderer::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(MoolipRenderer.BABY_LAYER, MoolipRenderer::createBabyLayer);
		EntityRenderers.register(entityRenderers, ReticulaEntities.MOOLIP, MoolipRenderer::new);

		// Vanilla's evoker renderer/illager model plus a hood and cape - see IceologerModel. The ice chunk is a
		// falling block render repeated over its 6-block shape.
		ModelLayerRegistry.registerModelLayer(IceologerRenderer.LAYER, IceologerModel::createBodyLayer);
		EntityRenderers.register(entityRenderers, ReticulaEntities.ICEOLOGER, IceologerRenderer::new);
		EntityRenderers.register(entityRenderers, ReticulaEntities.ICE_CHUNK, IceChunkRenderer::new);
		ModelLayerRegistry.registerModelLayer(CritterRenderers.BUTTERFLY_LAYER, ButterflyModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(CritterRenderers.CRAB_LAYER, CrabModel::createBodyLayer);
		EntityRenderers.register(entityRenderers, ReticulaEntities.BUTTERFLY, CritterRenderers.ButterflyRenderer::new);
		EntityRenderers.register(entityRenderers, ReticulaEntities.CRAB, CritterRenderers.CrabRenderer::new);
		ModelLayerRegistry.registerModelLayer(BrownBearRenderer.LAYER, BrownBearModel::createBodyLayer);
		EntityRenderers.register(entityRenderers, ReticulaEntities.BROWN_BEAR, BrownBearRenderer::new);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("largemouth_bass"), FishModels::createLargemouthBass);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("bluegill"), FishModels::createBluegill);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("rainbow_trout"), FishModels::createRainbowTrout);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("yellow_perch"), FishModels::createYellowPerch);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("northern_pike"), FishModels::createNorthernPike);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("catfish"), FishModels::createCatfish);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("carp"), FishModels::createCarp);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("sturgeon"), FishModels::createSturgeon);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("mackerel"), FishModels::createMackerel);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("tuna"), FishModels::createTuna);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("herring"), FishModels::createHerring);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("red_snapper"), FishModels::createRedSnapper);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("flounder"), FishModels::createFlounder);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("swordfish"), FishModels::createSwordfish);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("piranha"), FishModels::createPiranha);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("alligator_gar"), FishModels::createAlligatorGar);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("koi"), FishModels::createKoi);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("lionfish"), FishModels::createLionfish);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("anglerfish"), FishModels::createAnglerfish);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("arctic_char"), FishModels::createArcticChar);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("eel"), FishModels::createEel);
		ModelLayerRegistry.registerModelLayer(FishRenderer.layer("cavefish"), FishModels::createCavefish);
		EntityRenderers.register(entityRenderers, ReticulaEntities.LARGEMOUTH_BASS, context -> new FishRenderer(context, "largemouth_bass", 0.3F, FishModel.Swim.SMALL));
		EntityRenderers.register(entityRenderers, ReticulaEntities.BLUEGILL, context -> new FishRenderer(context, "bluegill", 0.25F, FishModel.Swim.SMALL));
		EntityRenderers.register(entityRenderers, ReticulaEntities.RAINBOW_TROUT, context -> new FishRenderer(context, "rainbow_trout", 0.3F, FishModel.Swim.SMALL));
		EntityRenderers.register(entityRenderers, ReticulaEntities.YELLOW_PERCH, context -> new FishRenderer(context, "yellow_perch", 0.25F, FishModel.Swim.SMALL));
		EntityRenderers.register(entityRenderers, ReticulaEntities.NORTHERN_PIKE, context -> new FishRenderer(context, "northern_pike", 0.4F, FishModel.Swim.LARGE));
		EntityRenderers.register(entityRenderers, ReticulaEntities.CATFISH, context -> new FishRenderer(context, "catfish", 0.35F, FishModel.Swim.LARGE));
		EntityRenderers.register(entityRenderers, ReticulaEntities.CARP, context -> new FishRenderer(context, "carp", 0.35F, FishModel.Swim.SMALL));
		EntityRenderers.register(entityRenderers, ReticulaEntities.STURGEON, context -> new FishRenderer(context, "sturgeon", 0.5F, FishModel.Swim.LARGE));
		EntityRenderers.register(entityRenderers, ReticulaEntities.MACKEREL, context -> new FishRenderer(context, "mackerel", 0.25F, FishModel.Swim.FAST));
		EntityRenderers.register(entityRenderers, ReticulaEntities.TUNA, context -> new FishRenderer(context, "tuna", 0.45F, FishModel.Swim.FAST));
		EntityRenderers.register(entityRenderers, ReticulaEntities.HERRING, context -> new FishRenderer(context, "herring", 0.2F, FishModel.Swim.FAST));
		EntityRenderers.register(entityRenderers, ReticulaEntities.RED_SNAPPER, context -> new FishRenderer(context, "red_snapper", 0.3F, FishModel.Swim.SMALL));
		EntityRenderers.register(entityRenderers, ReticulaEntities.FLOUNDER, context -> new FishRenderer(context, "flounder", 0.35F, FishModel.Swim.FLAT));
		EntityRenderers.register(entityRenderers, ReticulaEntities.SWORDFISH, context -> new FishRenderer(context, "swordfish", 0.5F, FishModel.Swim.FAST));
		EntityRenderers.register(entityRenderers, ReticulaEntities.PIRANHA, context -> new FishRenderer(context, "piranha", 0.25F, FishModel.Swim.FAST));
		EntityRenderers.register(entityRenderers, ReticulaEntities.ALLIGATOR_GAR, context -> new FishRenderer(context, "alligator_gar", 0.5F, FishModel.Swim.LARGE));
		EntityRenderers.register(entityRenderers, ReticulaEntities.KOI, context -> new FishRenderer(context, "koi", 0.3F, FishModel.Swim.SMALL));
		EntityRenderers.register(entityRenderers, ReticulaEntities.LIONFISH, context -> new FishRenderer(context, "lionfish", 0.35F, FishModel.Swim.SMALL));
		EntityRenderers.register(entityRenderers, ReticulaEntities.ANGLERFISH, context -> new FishRenderer(context, "anglerfish", 0.4F, FishModel.Swim.LARGE));
		EntityRenderers.register(entityRenderers, ReticulaEntities.ARCTIC_CHAR, context -> new FishRenderer(context, "arctic_char", 0.3F, FishModel.Swim.SMALL));
		EntityRenderers.register(entityRenderers, ReticulaEntities.EEL, context -> new FishRenderer(context, "eel", 0.3F, FishModel.Swim.EEL));
		EntityRenderers.register(entityRenderers, ReticulaEntities.CAVEFISH, context -> new FishRenderer(context, "cavefish", 0.25F, FishModel.Swim.SMALL));
		EntityRenderers.register(entityRenderers, ReticulaEntities.CORE_BURNER, CoreBurnerRenderer::new);

		// Vanilla's snow golem renderer with each snowman's own skin - see SnowmanRenderer.
		EntityRenderers.register(entityRenderers, ReticulaEntities.SNOWMAN,
				context -> new SnowmanRenderer(context, "snowman"));
		EntityRenderers.register(entityRenderers, ReticulaEntities.FROZEN_SNOWMAN,
				context -> new SnowmanRenderer(context, "frozen_snowman"));
		EntityRenderers.register(entityRenderers, ReticulaEntities.BLUE_ICE_SNOWMAN,
				context -> new SnowmanRenderer(context, "blue_ice_snowman"));

		// The chair seat is only something to ride, so it draws nothing - see SeatEntity.
		EntityRenderers.register(entityRenderers, ReticulaEntities.SEAT, NoopRenderer::new);

		// Port of the 24w14potato lashing potato: the hook draws as a potato on a beam - see LashingPotatoHookRenderer. The
		// item swaps to its extended texture while a hook is out, through a condition property like vanilla's fishing_rod/cast.
		EntityRenderers.register(entityRenderers, ReticulaEntities.LASHING_POTATO_HOOK, LashingPotatoHookRenderer::new);
		Registry.register((WritableRegistry<MapCodec<? extends ConditionalItemModelProperty>>) BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE,
				Reticula.id("lashing_potato/extended"), LashingPotatoExtended.MAP_CODEC);

		// The grappling hook's rope is a vanilla lead drawn through the leash render state - see GrapplingHookRenderer.
		EntityRenderers.register(entityRenderers, ReticulaEntities.GRAPPLING_HOOK, GrapplingHookRenderer::new);

		// A hinged 3D ball that opens, pulls the mob in and shakes - see SnareBallRenderer. The pearl inside is its own layer so it can glow.
		ModelLayerRegistry.registerModelLayer(SnareBallRenderer.SHELL_LAYER, SnareBallModel::createShellLayer);
		ModelLayerRegistry.registerModelLayer(SnareBallRenderer.PEARL_LAYER, SnareBallModel::createPearlLayer);
		EntityRenderers.register(entityRenderers, ReticulaEntities.SNARE_BALL, SnareBallRenderer::new);
		EntityRenderers.register(entityRenderers, ReticulaEntities.ROTTEN_TOMATO, ThrownItemRenderer::new);

		// Deferred to the next frame so the screen swap doesn't happen mid-click inside the container screen.
		PlayerMaskItem.setSkinEditorOpener(slot -> {
			final Minecraft minecraft = Minecraft.getInstance();
			minecraft.schedule(() -> minecraft.gui.setScreen(SkinInputScreen.forPlayerMask(minecraft.gui.screen(), slot)));
		});
		GuideBookItem.setScreenOpener(book -> Minecraft.getInstance().gui.setScreen(new GuideBookScreen(book)));
		AnglersBestiaryItem.setScreenOpener(() -> Minecraft.getInstance().gui.setScreen(new AnglersBestiaryScreen()));
		// Guide books are client resources (assets/<namespace>/guide/<book>/), so resource packs can restyle them and F3+T reloads them.
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(Reticula.id("guide_books"), new GuideBookLoader());
		PictureInPictureRendererRegistry.register(context -> new MultiblockPictureRenderer(context.minecraft()));
		SkinTalismanItem.setSkinEditorOpener(hand -> {
			final Minecraft minecraft = Minecraft.getInstance();
			if (minecraft.player != null) {
				minecraft.gui.setScreen(SkinInputScreen.forSkinTalisman(minecraft.player.getItemInHand(hand), hand));
			}
		});

		ClientPlayNetworking.registerGlobalReceiver(FishingMinigameEvents.StartPayload.TYPE, (payload, context) -> FishingMinigameScreen.open(payload));
		ClientPlayNetworking.registerGlobalReceiver(FishingMinigameEvents.StopPayload.TYPE, (payload, context) -> FishingMinigameScreen.stop(payload.id()));

		ClientTooltipComponentCallback.EVENT.register(component ->
				component instanceof final BarkBasketTooltip basket ? new ClientBarkBasketTooltip(basket) : null);
		ClientTooltipComponentCallback.EVENT.register(component ->
				component instanceof final ToolBeltTooltip toolBelt ? new ClientToolBeltTooltip(toolBelt.contents()) : null);

		// A worn tool belt draws on players as a skin-overlay-sized equipment layer - see ToolBeltLayer. A worn backpack
		// draws its block model on the back - see BackpackLayer. An open glider is held overhead - see GliderLayer.
		ModelLayerRegistry.registerModelLayer(ToolBeltLayer.LAYER, ToolBeltLayer::createLayer);
		// Horned helmets and flower crowns: drawn on anything that can show a helmet - see RamHornsLayer, FlowerCrownLayer.
		ModelLayerRegistry.registerModelLayer(RamHornsLayer.LAYER, RamHornsLayer::createLayer);
		ModelLayerRegistry.registerModelLayer(FlowerCrownLayer.LAYER, FlowerCrownLayer::createLayer);
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
			if (renderer.getModel() instanceof HumanoidModel<?>) {
				@SuppressWarnings("unchecked")
				final RenderLayerParent<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> parent =
						(RenderLayerParent<HumanoidRenderState, HumanoidModel<HumanoidRenderState>>) (Object) renderer;
				helper.register(new RamHornsLayer<>(parent, context.getModelSet().bakeLayer(RamHornsLayer.LAYER)));
				helper.register(new FlowerCrownLayer<>(parent, context.getModelSet().bakeLayer(FlowerCrownLayer.LAYER)));
			}
			if (renderer instanceof final AvatarRenderer<?> avatar) {
				helper.register(new ToolBeltLayer(avatar, context.getModelSet(), context.getEquipmentRenderer()));
				helper.register(new BackpackLayer(avatar));
				helper.register(new GliderLayer(avatar));
			}
		});

		HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, Reticula.id("glider_stamina"), new GliderStaminaHud());

		// Bindings are read from raw input by KeyboardHandlerKeybindMixin/MouseHandlerKeybindMixin - see Keybind.
		ReticulaKeybinds.bootstrap();
		ReticulaKeybinds.load();

		// The TextureManager doesn't exist yet during onInitializeClient. Registered once here as a TextureProvider,
		// so TextureManager re-creates it itself on every later resource reload. Ticked here since 26.4 dropped
		// TickableTexture.
		final AnimatedEntityTexture tropicalSlimeTexture = new AnimatedEntityTexture();
		ClientLifecycleEvents.CLIENT_STARTED.register(usa.reticula.sounds.client.HoneySoundLayer::register);
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> client.getTextureManager()
				.registerProvider(TropicalSlimeRenderer.TEXTURE, tropicalSlimeTexture));
		ClientTickEvents.END_CLIENT_TICK.register(client -> tropicalSlimeTexture.tick());
	}

	/**
	 * A new object for every menu. {@code ElectricScreen::new} is the same one each time it's asked for, and Minecraft won't register that twice:
	 * the game doesn't start.
	 */
	private static MenuScreens.ScreenConstructor<ElectricMenu, ElectricScreen> electricScreen() {
		return new MenuScreens.ScreenConstructor<>() {
			@Override
			public ElectricScreen create(final ElectricMenu menu, final Inventory inventory, final Component title) {
				return new ElectricScreen(menu, inventory, title);
			}
		};
	}
}
