package usa.reticula.generator;

import java.util.Map;
import java.util.Optional;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.Direction;
import net.minecraft.data.BlockFamily;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.xp_tank.XpTankBlock;
import usa.reticula.components.ReticulaDataComponents;
import usa.reticula.items.ReticulaItems;
import usa.reticula.blocks.custom.ClayFurnaceBlock;
import usa.reticula.blocks.custom.ShutterBlock;
import usa.reticula.blocks.custom.VerticalSlabBlock;
import usa.reticula.blocks.custom.ender.ThemedEndPortalFrameBlock;
import usa.reticula.blocks.custom.lagoon.JellyStrandBlock;
import usa.reticula.items.custom.ender.ThemedEye;

public class ReticulaBlockModelProvider extends FabricModelProvider {
    private static final ModelTemplate VERTICAL_SLAB = new ModelTemplate(
            Optional.of(Reticula.id("block/vertical_slab")), Optional.empty(), TextureSlot.BOTTOM, TextureSlot.TOP, TextureSlot.SIDE);

    private static final ModelTemplate STUMP = new ModelTemplate(
            Optional.of(Reticula.id("block/stump")), Optional.empty(), TextureSlot.TEXTURE, TextureSlot.PARTICLE);

    private static final ModelTemplate CUTTING_BOARD = new ModelTemplate(
            Optional.of(Reticula.id("block/template_cutting_board")), Optional.empty(), TextureSlot.TEXTURE);

    private static final TextureSlot EYE = TextureSlot.create("eye");
    private static final ModelTemplate END_PORTAL_FRAME_FILLED = new ModelTemplate(
            Optional.of(Identifier.withDefaultNamespace("block/end_portal_frame_filled")), Optional.empty(), EYE);

    private static final TextureSlot LECTERN_BASE = TextureSlot.create("base");
    private static final TextureSlot LECTERN_SIDES = TextureSlot.create("sides");
    private static final ModelTemplate LECTERN = new ModelTemplate(
            Optional.of(Identifier.withDefaultNamespace("block/lectern")), Optional.empty(),
            TextureSlot.PARTICLE, TextureSlot.BOTTOM, LECTERN_BASE, TextureSlot.FRONT, LECTERN_SIDES, TextureSlot.TOP);

    private static final ModelTemplate COMPOSTER = new ModelTemplate(
            Optional.of(Identifier.withDefaultNamespace("block/composter")), Optional.empty(),
            TextureSlot.PARTICLE, TextureSlot.TOP, TextureSlot.BOTTOM, TextureSlot.SIDE, TextureSlot.INSIDE);

    private static final ModelTemplate SHUTTER_INVENTORY = new ModelTemplate(
            Optional.of(Reticula.id("block/shutter_inventory")), Optional.of("_inventory"), TextureSlot.TEXTURE);
    private static final ModelTemplate SHUTTER_LEFT_CLOSED = new ModelTemplate(
            Optional.of(Reticula.id("block/shutter_left_closed")), Optional.of("_left_closed"), TextureSlot.TEXTURE);
    private static final ModelTemplate SHUTTER_LEFT_OPEN = new ModelTemplate(
            Optional.of(Reticula.id("block/shutter_left_open")), Optional.of("_left_open"), TextureSlot.TEXTURE);
    private static final ModelTemplate SHUTTER_RIGHT_CLOSED = new ModelTemplate(
            Optional.of(Reticula.id("block/shutter_right_closed")), Optional.of("_right_closed"), TextureSlot.TEXTURE);
    private static final ModelTemplate SHUTTER_RIGHT_OPEN = new ModelTemplate(
            Optional.of(Reticula.id("block/shutter_right_open")), Optional.of("_right_open"), TextureSlot.TEXTURE);

    private static final ModelTemplate COLUMN_WALL_POST = new ModelTemplate(
            Optional.of(Reticula.id("block/template_column_wall_post")), Optional.of("_post"), TextureSlot.SIDE, TextureSlot.END);
    private static final ModelTemplate COLUMN_WALL_LOW_SIDE = new ModelTemplate(
            Optional.of(Reticula.id("block/template_column_wall_side")), Optional.of("_side"), TextureSlot.SIDE, TextureSlot.END);
    private static final ModelTemplate COLUMN_WALL_TALL_SIDE = new ModelTemplate(
            Optional.of(Reticula.id("block/template_column_wall_side_tall")), Optional.of("_side_tall"), TextureSlot.SIDE, TextureSlot.END);
    private static final ModelTemplate COLUMN_WALL_INVENTORY = new ModelTemplate(
            Optional.of(Reticula.id("block/column_wall_inventory")), Optional.of("_inventory"), TextureSlot.SIDE, TextureSlot.END);

    private static final TextureSlot WIRE = TextureSlot.create("wire");
    private static final TextureSlot CORE = TextureSlot.create("core");
    private static final ModelTemplate COPPER_WIRE_CORE = new ModelTemplate(
            Optional.of(Reticula.id("block/template_copper_wire_core")), Optional.of("_core"), WIRE, CORE);
    private static final ModelTemplate COPPER_WIRE_CORE_POWERED = new ModelTemplate(
            Optional.of(Reticula.id("block/template_copper_wire_core")), Optional.of("_core_powered"), WIRE, CORE);
    private static final ModelTemplate COPPER_WIRE_SIDE = new ModelTemplate(
            Optional.of(Reticula.id("block/template_copper_wire_side")), Optional.of("_side"), WIRE);
    private static final ModelTemplate COPPER_WIRE_INVENTORY = new ModelTemplate(
            Optional.of(Reticula.id("block/template_copper_wire_inventory")), Optional.of("_inventory"), WIRE, CORE);

    public ReticulaBlockModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModelGenerators) {
        blockModelGenerators.createAirLikeBlock(ReticulaBlocks.REDSTONE_SPARK, Items.REDSTONE);
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.TOOL_BENCH,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.TOOL_BENCH))));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.TOOL_BENCH, ModelLocationUtils.getModelLocation(ReticulaBlocks.TOOL_BENCH));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.CRAFTING_BENCH,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.CRAFTING_BENCH))));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.CRAFTING_BENCH, ModelLocationUtils.getModelLocation(ReticulaBlocks.CRAFTING_BENCH));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.ASSEMBLY_ANVIL,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.ASSEMBLY_ANVIL))).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.ASSEMBLY_ANVIL, ModelLocationUtils.getModelLocation(ReticulaBlocks.ASSEMBLY_ANVIL));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.SAWMILL,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.SAWMILL))).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.SAWMILL, ModelLocationUtils.getModelLocation(ReticulaBlocks.SAWMILL));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.ENCHANTING_INFUSER,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.ENCHANTING_INFUSER))));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.ENCHANTING_INFUSER, ModelLocationUtils.getModelLocation(ReticulaBlocks.ENCHANTING_INFUSER));
        blockModelGenerators.createTrivialCube(ReticulaBlocks.RAW_COB);
        blockModelGenerators.createTrivialBlock(ReticulaBlocks.CORE_BURNER, TexturedModel.createDefault(block -> new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.LODESTONE, "_side"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(Blocks.LODESTONE, "_top"))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(Blocks.CHISELED_POLISHED_BLACKSTONE)), ModelTemplates.CUBE_BOTTOM_TOP));
        blockModelGenerators.createTrivialBlock(ReticulaBlocks.COB, TexturedModel.COLUMN);
        blockModelGenerators.createTrivialBlock(ReticulaBlocks.PACKAGED_BLOCK, TexturedModel.COLUMN);
        blockModelGenerators.createTrivialCube(ReticulaBlocks.COB_BRICKS);
        blockModelGenerators.createTrivialCube(ReticulaBlocks.CLAY_GRAVEL);
        final Identifier clayFurnaceModel = TexturedModel.ORIENTABLE_ONLY_TOP.create(ReticulaBlocks.CLAY_FURNACE, blockModelGenerators.modelOutput);
        final MultiVariant clayFurnace = BlockModelGenerators.plainVariant(clayFurnaceModel);
        final TextureMapping firedClayFurnace = new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(ReticulaBlocks.CLAY_FURNACE, "_fired_side"))
                .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(ReticulaBlocks.CLAY_FURNACE, "_fired_front"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(ReticulaBlocks.CLAY_FURNACE, "_fired_top"));
        final Identifier firedClayFurnaceModel = ModelTemplates.CUBE_ORIENTABLE.createWithSuffix(ReticulaBlocks.CLAY_FURNACE, "_fired", firedClayFurnace, blockModelGenerators.modelOutput);
        final MultiVariant firedClayFurnaceOff = BlockModelGenerators.plainVariant(firedClayFurnaceModel);
        final MultiVariant firedClayFurnaceOn = BlockModelGenerators.plainVariant(
                ModelTemplates.CUBE_ORIENTABLE.createWithSuffix(ReticulaBlocks.CLAY_FURNACE, "_fired_on",
                        firedClayFurnace.copyAndUpdate(TextureSlot.FRONT, TextureMapping.getBlockTexture(ReticulaBlocks.CLAY_FURNACE, "_fired_front_on")),
                        blockModelGenerators.modelOutput));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.CLAY_FURNACE)
                .with(PropertyDispatch.initial(ClayFurnaceBlock.FIRED, BlockStateProperties.LIT)
                        .select(false, false, clayFurnace)
                        .select(false, true, firedClayFurnaceOn)
                        .select(true, false, firedClayFurnaceOff)
                        .select(true, true, firedClayFurnaceOn))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.itemModelOutput.accept(ReticulaBlocks.CLAY_FURNACE.asItem(), ItemModelUtils.selectBlockItemProperty(ClayFurnaceBlock.FIRED,
                ItemModelUtils.plainModel(clayFurnaceModel), Map.of(true, ItemModelUtils.plainModel(firedClayFurnaceModel))));
        blockModelGenerators.createFurnace(ReticulaBlocks.BRICK_FURNACE, TexturedModel.createDefault(block -> new TextureMapping()
                .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_front"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.BRICKS))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(Blocks.BRICKS)), ModelTemplates.CUBE_ORIENTABLE));
        final Identifier brickDrainModel = ModelTemplates.CUBE.create(ReticulaBlocks.BRICK_DRAIN, new TextureMapping()
                .put(TextureSlot.NORTH, TextureMapping.getBlockTexture(ReticulaBlocks.BRICK_DRAIN, "_front"))
                .put(TextureSlot.SOUTH, TextureMapping.getBlockTexture(ReticulaBlocks.BRICK_DRAIN, "_back"))
                .put(TextureSlot.EAST, TextureMapping.getBlockTexture(Blocks.BRICKS))
                .put(TextureSlot.WEST, TextureMapping.getBlockTexture(Blocks.BRICKS))
                .put(TextureSlot.UP, TextureMapping.getBlockTexture(Blocks.BRICKS))
                .put(TextureSlot.DOWN, TextureMapping.getBlockTexture(Blocks.BRICKS))
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(Blocks.BRICKS)), blockModelGenerators.modelOutput);
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.BRICK_DRAIN,
                BlockModelGenerators.plainVariant(brickDrainModel)).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.BRICK_DRAIN, brickDrainModel);
        blockModelGenerators.createFurnace(ReticulaBlocks.BRICK_HEATER, TexturedModel.createDefault(block -> new TextureMapping()
                .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_front"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.BRICKS))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(Blocks.BRICKS)), ModelTemplates.CUBE_ORIENTABLE));
        blockModelGenerators.createFurnace(ReticulaBlocks.MUD_BRICK_FURNACE, TexturedModel.createDefault(block -> new TextureMapping()
                .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_front"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.MUD_BRICKS))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(Blocks.MUD_BRICKS)), ModelTemplates.CUBE_ORIENTABLE));
        final Identifier mudBrickDrainModel = ModelTemplates.CUBE.create(ReticulaBlocks.MUD_BRICK_DRAIN, new TextureMapping()
                .put(TextureSlot.NORTH, TextureMapping.getBlockTexture(ReticulaBlocks.MUD_BRICK_DRAIN, "_front"))
                .put(TextureSlot.SOUTH, TextureMapping.getBlockTexture(ReticulaBlocks.MUD_BRICK_DRAIN, "_back"))
                .put(TextureSlot.EAST, TextureMapping.getBlockTexture(Blocks.MUD_BRICKS))
                .put(TextureSlot.WEST, TextureMapping.getBlockTexture(Blocks.MUD_BRICKS))
                .put(TextureSlot.UP, TextureMapping.getBlockTexture(Blocks.MUD_BRICKS))
                .put(TextureSlot.DOWN, TextureMapping.getBlockTexture(Blocks.MUD_BRICKS))
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(Blocks.MUD_BRICKS)), blockModelGenerators.modelOutput);
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.MUD_BRICK_DRAIN,
                BlockModelGenerators.plainVariant(mudBrickDrainModel)).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.MUD_BRICK_DRAIN, mudBrickDrainModel);
        blockModelGenerators.createFurnace(ReticulaBlocks.MUD_BRICK_HEATER, TexturedModel.createDefault(block -> new TextureMapping()
                .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_front"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.MUD_BRICKS))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(Blocks.MUD_BRICKS)), ModelTemplates.CUBE_ORIENTABLE));
        blockModelGenerators.createTrivialCube(ReticulaBlocks.FIRECLAY_BRICKS);
        blockModelGenerators.createFurnace(ReticulaBlocks.FIRECLAY_SMELTER, TexturedModel.createDefault(block -> new TextureMapping()
                .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_front"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(ReticulaBlocks.FIRECLAY_BRICKS))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(ReticulaBlocks.FIRECLAY_BRICKS)), ModelTemplates.CUBE_ORIENTABLE));
        final Identifier fireclayDrainModel = ModelTemplates.CUBE.create(ReticulaBlocks.FIRECLAY_DRAIN, new TextureMapping()
                .put(TextureSlot.NORTH, TextureMapping.getBlockTexture(ReticulaBlocks.FIRECLAY_DRAIN, "_front"))
                .put(TextureSlot.SOUTH, TextureMapping.getBlockTexture(ReticulaBlocks.FIRECLAY_DRAIN, "_back"))
                .put(TextureSlot.EAST, TextureMapping.getBlockTexture(ReticulaBlocks.FIRECLAY_DRAIN, "_front"))
                .put(TextureSlot.WEST, TextureMapping.getBlockTexture(ReticulaBlocks.FIRECLAY_DRAIN, "_front"))
                .put(TextureSlot.UP, TextureMapping.getBlockTexture(ReticulaBlocks.FIRECLAY_DRAIN, "_front"))
                .put(TextureSlot.DOWN, TextureMapping.getBlockTexture(ReticulaBlocks.FIRECLAY_DRAIN, "_front"))
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(ReticulaBlocks.FIRECLAY_BRICKS)), blockModelGenerators.modelOutput);
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.FIRECLAY_DRAIN,
                BlockModelGenerators.plainVariant(fireclayDrainModel)).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.FIRECLAY_DRAIN, fireclayDrainModel);
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.FIRECLAY_FUEL_TANK,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.FIRECLAY_FUEL_TANK))));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.FIRECLAY_FUEL_TANK, ModelLocationUtils.getModelLocation(ReticulaBlocks.FIRECLAY_FUEL_TANK));
        blockModelGenerators.createTrivialCube(ReticulaBlocks.CINDER_BRICKS);
        blockModelGenerators.createFurnace(ReticulaBlocks.CINDER_SMELTER, TexturedModel.createDefault(block -> new TextureMapping()
                .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_front"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(ReticulaBlocks.CINDER_BRICKS))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(ReticulaBlocks.CINDER_BRICKS)), ModelTemplates.CUBE_ORIENTABLE));
        final Identifier cinderDrainModel = ModelTemplates.CUBE.create(ReticulaBlocks.CINDER_DRAIN, new TextureMapping()
                .put(TextureSlot.NORTH, TextureMapping.getBlockTexture(ReticulaBlocks.CINDER_DRAIN, "_front"))
                .put(TextureSlot.SOUTH, TextureMapping.getBlockTexture(ReticulaBlocks.CINDER_DRAIN, "_back"))
                .put(TextureSlot.EAST, TextureMapping.getBlockTexture(ReticulaBlocks.CINDER_DRAIN, "_front"))
                .put(TextureSlot.WEST, TextureMapping.getBlockTexture(ReticulaBlocks.CINDER_DRAIN, "_front"))
                .put(TextureSlot.UP, TextureMapping.getBlockTexture(ReticulaBlocks.CINDER_DRAIN, "_front"))
                .put(TextureSlot.DOWN, TextureMapping.getBlockTexture(ReticulaBlocks.CINDER_DRAIN, "_front"))
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(ReticulaBlocks.CINDER_BRICKS)), blockModelGenerators.modelOutput);
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.CINDER_DRAIN,
                BlockModelGenerators.plainVariant(cinderDrainModel)).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.CINDER_DRAIN, cinderDrainModel);
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.CINDER_FUEL_TANK,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.CINDER_FUEL_TANK))));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.CINDER_FUEL_TANK, ModelLocationUtils.getModelLocation(ReticulaBlocks.CINDER_FUEL_TANK));
        FluidTankModels.create(blockModelGenerators, ReticulaBlocks.COPPER_FLUID_TANK);
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.XP_TANK)
                .with(PropertyDispatch.initial(XpTankBlock.FILL).generate(fill ->
                        BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.XP_TANK, "_" + fill)))));
        blockModelGenerators.itemModelOutput.accept(ReticulaItems.XP_TANK, ItemModelUtils.conditional(
                ItemModelUtils.hasComponent(ReticulaDataComponents.STORED_EXPERIENCE),
                ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ReticulaBlocks.XP_TANK, "_" + XpTankBlock.MAX_FILL)),
                ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(ReticulaBlocks.XP_TANK, "_0"))));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.CASTING_TABLE,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.CASTING_TABLE))));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.CASTING_TABLE, ModelLocationUtils.getModelLocation(ReticulaBlocks.CASTING_TABLE));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.CASTING_BASIN,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.CASTING_BASIN))));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.CASTING_BASIN, ModelLocationUtils.getModelLocation(ReticulaBlocks.CASTING_BASIN));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.FAUCET,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.FAUCET))).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.FAUCET, ModelLocationUtils.getModelLocation(ReticulaBlocks.FAUCET));
        createCastingChannel(blockModelGenerators, ReticulaBlocks.CASTING_CHANNEL);
        blockModelGenerators.createParticleOnlyBlock(ReticulaBlocks.SMELTER_MOLTEN_METAL, ReticulaBlocks.MOLTEN_IRON);
        blockModelGenerators.createParticleOnlyBlock(ReticulaBlocks.VOID_BRINE, Blocks.WATER);
        blockModelGenerators.createParticleOnlyBlock(ReticulaBlocks.MOLTEN_COPPER);
        blockModelGenerators.createParticleOnlyBlock(ReticulaBlocks.MOLTEN_GOLD);
        blockModelGenerators.createParticleOnlyBlock(ReticulaBlocks.MOLTEN_IRON);
        blockModelGenerators.createParticleOnlyBlock(ReticulaBlocks.MOLTEN_DEBRIS);
        blockModelGenerators.createParticleOnlyBlock(ReticulaBlocks.MOLTEN_NETHERITE);
        blockModelGenerators.createParticleOnlyBlock(ReticulaBlocks.MOLTEN_STEEL);
        blockModelGenerators.createParticleOnlyBlock(ReticulaBlocks.MOLTEN_GLASS, ReticulaBlocks.MOLTEN_GOLD);
        blockModelGenerators.createTrivialCube(ReticulaBlocks.STEEL_BLOCK);
        final TextureMapping cutBrassTextures = new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.CUT_SANDSTONE))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(Blocks.CUT_SANDSTONE))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(Blocks.CUT_SANDSTONE));
        final TextureMapping cutChromeTextures = new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.QUARTZ_BRICKS))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(Blocks.QUARTZ_BRICKS))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(Blocks.QUARTZ_BRICKS));
        final TextureMapping cutStainlessSteelTextures = new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(Blocks.POLISHED_TUFF))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(Blocks.POLISHED_TUFF))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(Blocks.POLISHED_TUFF));
        final TextureMapping brassLanternTextures = new TextureMapping().put(TextureSlot.LANTERN, TextureMapping.getBlockTexture(Blocks.LANTERN));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.REINFORCED_GLASS,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.REINFORCED_GLASS))));
        blockModelGenerators.registerSimpleItemModel(ReticulaBlocks.REINFORCED_GLASS, ModelLocationUtils.getModelLocation(ReticulaBlocks.REINFORCED_GLASS));
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.SPRUCE_CRAFTING_TABLE, Blocks.SPRUCE_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.BIRCH_CRAFTING_TABLE, Blocks.BIRCH_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.JUNGLE_CRAFTING_TABLE, Blocks.JUNGLE_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.ACACIA_CRAFTING_TABLE, Blocks.ACACIA_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.DARK_OAK_CRAFTING_TABLE, Blocks.DARK_OAK_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.PALE_OAK_CRAFTING_TABLE, Blocks.PALE_OAK_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.MANGROVE_CRAFTING_TABLE, Blocks.MANGROVE_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.BAMBOO_CRAFTING_TABLE, Blocks.BAMBOO_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.CHERRY_CRAFTING_TABLE, Blocks.CHERRY_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.POPLAR_CRAFTING_TABLE, Blocks.POPLAR_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.CRIMSON_CRAFTING_TABLE, Blocks.CRIMSON_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.WARPED_CRAFTING_TABLE, Blocks.WARPED_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.HARDWOOD_CRAFTING_TABLE, ReticulaBlocks.HARDWOOD_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.SOFTWOOD_CRAFTING_TABLE, ReticulaBlocks.SOFTWOOD_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.QUELL_CRAFTING_TABLE, ReticulaBlocks.QUELL_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.THREN_CRAFTING_TABLE, ReticulaBlocks.THREN_PLANKS, TextureMapping::craftingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.VESH_CRAFTING_TABLE, ReticulaBlocks.VESH_PLANKS, TextureMapping::craftingTable);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.OAK_CARTOGRAPHY_TABLE, Blocks.OAK_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.SPRUCE_CARTOGRAPHY_TABLE, Blocks.SPRUCE_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.BIRCH_CARTOGRAPHY_TABLE, Blocks.BIRCH_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.JUNGLE_CARTOGRAPHY_TABLE, Blocks.JUNGLE_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.ACACIA_CARTOGRAPHY_TABLE, Blocks.ACACIA_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.PALE_OAK_CARTOGRAPHY_TABLE, Blocks.PALE_OAK_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.MANGROVE_CARTOGRAPHY_TABLE, Blocks.MANGROVE_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.BAMBOO_CARTOGRAPHY_TABLE, Blocks.BAMBOO_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.CHERRY_CARTOGRAPHY_TABLE, Blocks.CHERRY_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.POPLAR_CARTOGRAPHY_TABLE, Blocks.POPLAR_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.CRIMSON_CARTOGRAPHY_TABLE, Blocks.CRIMSON_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.WARPED_CARTOGRAPHY_TABLE, Blocks.WARPED_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.HARDWOOD_CARTOGRAPHY_TABLE, ReticulaBlocks.HARDWOOD_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.SOFTWOOD_CARTOGRAPHY_TABLE, ReticulaBlocks.SOFTWOOD_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.QUELL_CARTOGRAPHY_TABLE, ReticulaBlocks.QUELL_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.THREN_CARTOGRAPHY_TABLE, ReticulaBlocks.THREN_PLANKS);
        createCartographyTable(blockModelGenerators, ReticulaBlocks.VESH_CARTOGRAPHY_TABLE, ReticulaBlocks.VESH_PLANKS);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.OAK_FLETCHING_TABLE, Blocks.OAK_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.SPRUCE_FLETCHING_TABLE, Blocks.SPRUCE_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.JUNGLE_FLETCHING_TABLE, Blocks.JUNGLE_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.ACACIA_FLETCHING_TABLE, Blocks.ACACIA_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.DARK_OAK_FLETCHING_TABLE, Blocks.DARK_OAK_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.PALE_OAK_FLETCHING_TABLE, Blocks.PALE_OAK_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.MANGROVE_FLETCHING_TABLE, Blocks.MANGROVE_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.BAMBOO_FLETCHING_TABLE, Blocks.BAMBOO_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.CHERRY_FLETCHING_TABLE, Blocks.CHERRY_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.POPLAR_FLETCHING_TABLE, Blocks.POPLAR_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.CRIMSON_FLETCHING_TABLE, Blocks.CRIMSON_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.WARPED_FLETCHING_TABLE, Blocks.WARPED_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.HARDWOOD_FLETCHING_TABLE, ReticulaBlocks.HARDWOOD_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.SOFTWOOD_FLETCHING_TABLE, ReticulaBlocks.SOFTWOOD_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.QUELL_FLETCHING_TABLE, ReticulaBlocks.QUELL_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.THREN_FLETCHING_TABLE, ReticulaBlocks.THREN_PLANKS, TextureMapping::fletchingTable);
        blockModelGenerators.createCraftingTableLike(ReticulaBlocks.VESH_FLETCHING_TABLE, ReticulaBlocks.VESH_PLANKS, TextureMapping::fletchingTable);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.OAK_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.SPRUCE_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.BIRCH_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.JUNGLE_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.ACACIA_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.PALE_OAK_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.MANGROVE_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.BAMBOO_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.CHERRY_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.POPLAR_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.CRIMSON_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.WARPED_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.HARDWOOD_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.SOFTWOOD_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.QUELL_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.THREN_SMITHING_TABLE);
        createSmithingTable(blockModelGenerators, ReticulaBlocks.VESH_SMITHING_TABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.SPRUCE_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.BIRCH_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.JUNGLE_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.ACACIA_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.DARK_OAK_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.PALE_OAK_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.MANGROVE_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.BAMBOO_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.CHERRY_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.POPLAR_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.CRIMSON_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.WARPED_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.HARDWOOD_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.SOFTWOOD_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.QUELL_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.THREN_LOOM, TexturedModel.ORIENTABLE);
        blockModelGenerators.createHorizontallyRotatedBlock(ReticulaBlocks.VESH_LOOM, TexturedModel.ORIENTABLE);
        createLectern(blockModelGenerators, ReticulaBlocks.SPRUCE_LECTERN, Blocks.SPRUCE_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.BIRCH_LECTERN, Blocks.BIRCH_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.JUNGLE_LECTERN, Blocks.JUNGLE_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.ACACIA_LECTERN, Blocks.ACACIA_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.DARK_OAK_LECTERN, Blocks.DARK_OAK_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.PALE_OAK_LECTERN, Blocks.PALE_OAK_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.MANGROVE_LECTERN, Blocks.MANGROVE_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.BAMBOO_LECTERN, Blocks.BAMBOO_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.CHERRY_LECTERN, Blocks.CHERRY_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.POPLAR_LECTERN, Blocks.POPLAR_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.CRIMSON_LECTERN, Blocks.CRIMSON_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.WARPED_LECTERN, Blocks.WARPED_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.HARDWOOD_LECTERN, ReticulaBlocks.HARDWOOD_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.SOFTWOOD_LECTERN, ReticulaBlocks.SOFTWOOD_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.QUELL_LECTERN, ReticulaBlocks.QUELL_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.THREN_LECTERN, ReticulaBlocks.THREN_PLANKS);
        createLectern(blockModelGenerators, ReticulaBlocks.VESH_LECTERN, ReticulaBlocks.VESH_PLANKS);
        createComposter(blockModelGenerators, ReticulaBlocks.OAK_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.SPRUCE_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.BIRCH_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.JUNGLE_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.ACACIA_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.DARK_OAK_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.PALE_OAK_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.MANGROVE_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.BAMBOO_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.CHERRY_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.POPLAR_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.CRIMSON_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.WARPED_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.HARDWOOD_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.SOFTWOOD_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.QUELL_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.THREN_COMPOSTER);
        createComposter(blockModelGenerators, ReticulaBlocks.VESH_COMPOSTER);
        createBarrel(blockModelGenerators, ReticulaBlocks.OAK_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.BIRCH_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.JUNGLE_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.ACACIA_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.DARK_OAK_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.PALE_OAK_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.MANGROVE_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.BAMBOO_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.CHERRY_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.POPLAR_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.CRIMSON_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.WARPED_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.HARDWOOD_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.SOFTWOOD_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.QUELL_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.THREN_BARREL);
        createBarrel(blockModelGenerators, ReticulaBlocks.VESH_BARREL);

        Material top = TextureMapping.getBlockTexture(ReticulaBlocks.STOVE, "_top");
        Material topOn = TextureMapping.getBlockTexture(ReticulaBlocks.STOVE, "_top_on");
        Material side = TextureMapping.getBlockTexture(ReticulaBlocks.STOVE, "_side");
        Material bottom = TextureMapping.getBlockTexture(ReticulaBlocks.STOVE, "_bottom");
        Material front = TextureMapping.getBlockTexture(ReticulaBlocks.STOVE);
        Material frontOn = TextureMapping.getBlockTexture(ReticulaBlocks.STOVE, "_on");

        TextureMapping unlitStoveTextures = new TextureMapping().put(TextureSlot.TOP, top).put(TextureSlot.SIDE, side).put(TextureSlot.BOTTOM, bottom).put(TextureSlot.FRONT, front);
        TextureMapping litStoveTextures = new TextureMapping().put(TextureSlot.TOP, topOn).put(TextureSlot.SIDE, side).put(TextureSlot.BOTTOM, bottom).put(TextureSlot.FRONT, frontOn);

        MultiVariant unlitStoveModel = BlockModelGenerators.plainVariant(
                ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM.create(ReticulaBlocks.STOVE, unlitStoveTextures, blockModelGenerators.modelOutput));
        MultiVariant litStoveModel = BlockModelGenerators.plainVariant(
                ModelTemplates.CUBE_ORIENTABLE_TOP_BOTTOM.createWithSuffix(ReticulaBlocks.STOVE, "_on", litStoveTextures, blockModelGenerators.modelOutput));

        blockModelGenerators.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(ReticulaBlocks.STOVE)
                        .with(BlockModelGenerators.createBooleanModelDispatch(BlockStateProperties.LIT, litStoveModel, unlitStoveModel))
                        .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));

        blockModelGenerators.createDispenserBlock(ReticulaBlocks.PLACER);
        createCopperWire(blockModelGenerators, ReticulaBlocks.COPPER_WIRE, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED));
        createCopperWire(blockModelGenerators, ReticulaBlocks.EXPOSED_COPPER_WIRE, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.EXPOSED));
        createCopperWire(blockModelGenerators, ReticulaBlocks.WEATHERED_COPPER_WIRE, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.WEATHERED));
        createCopperWire(blockModelGenerators, ReticulaBlocks.OXIDIZED_COPPER_WIRE, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED));
        createWaxedCopperWire(blockModelGenerators, ReticulaBlocks.WAXED_COPPER_WIRE, ReticulaBlocks.COPPER_WIRE);
        createWaxedCopperWire(blockModelGenerators, ReticulaBlocks.WAXED_EXPOSED_COPPER_WIRE, ReticulaBlocks.EXPOSED_COPPER_WIRE);
        createWaxedCopperWire(blockModelGenerators, ReticulaBlocks.WAXED_WEATHERED_COPPER_WIRE, ReticulaBlocks.WEATHERED_COPPER_WIRE);
        createWaxedCopperWire(blockModelGenerators, ReticulaBlocks.WAXED_OXIDIZED_COPPER_WIRE, ReticulaBlocks.OXIDIZED_COPPER_WIRE);

        blockModelGenerators.createPumpkinVariant(ReticulaBlocks.CARVED_MELON, TextureMapping.column(Blocks.MELON));
        blockModelGenerators.createPumpkinVariant(ReticulaBlocks.JACK_O_MELON, TextureMapping.column(Blocks.MELON));
        blockModelGenerators.createPumpkinVariant(ReticulaBlocks.SNOWMAN_HEAD,
                TextureMapping.column(TextureMapping.getBlockTexture(Blocks.SNOW), TextureMapping.getBlockTexture(Blocks.SNOW)));

        blockModelGenerators.woodProvider(ReticulaBlocks.HARDWOOD_LOG).logWithHorizontal(ReticulaBlocks.HARDWOOD_LOG);
        blockModelGenerators.woodProvider(ReticulaBlocks.SOFTWOOD_LOG).logWithHorizontal(ReticulaBlocks.SOFTWOOD_LOG);
        blockModelGenerators.woodProvider(ReticulaBlocks.STRIPPED_HARDWOOD_LOG).logWithHorizontal(ReticulaBlocks.STRIPPED_HARDWOOD_LOG);
        blockModelGenerators.woodProvider(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG).logWithHorizontal(ReticulaBlocks.STRIPPED_SOFTWOOD_LOG);
        BlockFamily hardwoodFamily = new BlockFamily.Builder(ReticulaBlocks.HARDWOOD_PLANKS)
                .door(ReticulaBlocks.HARDWOOD_DOOR)
                .trapdoor(ReticulaBlocks.HARDWOOD_TRAPDOOR)
                .fence(ReticulaBlocks.HARDWOOD_FENCE)
                .fenceGate(ReticulaBlocks.HARDWOOD_FENCE_GATE)
                .slab(ReticulaBlocks.HARDWOOD_SLAB)
                .stairs(ReticulaBlocks.HARDWOOD_STAIRS)
                .button(ReticulaBlocks.HARDWOOD_BUTTON)
                .pressurePlate(ReticulaBlocks.HARDWOOD_PRESSURE_PLATE)
                .getFamily();
        blockModelGenerators.family(ReticulaBlocks.HARDWOOD_PLANKS).generateFor(hardwoodFamily);
        BlockFamily softwoodFamily = new BlockFamily.Builder(ReticulaBlocks.SOFTWOOD_PLANKS)
                .door(ReticulaBlocks.SOFTWOOD_DOOR)
                .trapdoor(ReticulaBlocks.SOFTWOOD_TRAPDOOR)
                .fence(ReticulaBlocks.SOFTWOOD_FENCE)
                .fenceGate(ReticulaBlocks.SOFTWOOD_FENCE_GATE)
                .slab(ReticulaBlocks.SOFTWOOD_SLAB)
                .stairs(ReticulaBlocks.SOFTWOOD_STAIRS)
                .button(ReticulaBlocks.SOFTWOOD_BUTTON)
                .pressurePlate(ReticulaBlocks.SOFTWOOD_PRESSURE_PLATE)
                .getFamily();
        BlockFamily quellFamily = new BlockFamily.Builder(ReticulaBlocks.QUELL_PLANKS)
                .door(ReticulaBlocks.QUELL_DOOR)
                .trapdoor(ReticulaBlocks.QUELL_TRAPDOOR)
                .fence(ReticulaBlocks.QUELL_FENCE)
                .fenceGate(ReticulaBlocks.QUELL_FENCE_GATE)
                .slab(ReticulaBlocks.QUELL_SLAB)
                .stairs(ReticulaBlocks.QUELL_STAIRS)
                .button(ReticulaBlocks.QUELL_BUTTON)
                .pressurePlate(ReticulaBlocks.QUELL_PRESSURE_PLATE)
                .getFamily();
        BlockFamily threnFamily = new BlockFamily.Builder(ReticulaBlocks.THREN_PLANKS)
                .door(ReticulaBlocks.THREN_DOOR)
                .trapdoor(ReticulaBlocks.THREN_TRAPDOOR)
                .fence(ReticulaBlocks.THREN_FENCE)
                .fenceGate(ReticulaBlocks.THREN_FENCE_GATE)
                .slab(ReticulaBlocks.THREN_SLAB)
                .stairs(ReticulaBlocks.THREN_STAIRS)
                .button(ReticulaBlocks.THREN_BUTTON)
                .pressurePlate(ReticulaBlocks.THREN_PRESSURE_PLATE)
                .getFamily();
        BlockFamily veshFamily = new BlockFamily.Builder(ReticulaBlocks.VESH_PLANKS)
                .door(ReticulaBlocks.VESH_DOOR)
                .trapdoor(ReticulaBlocks.VESH_TRAPDOOR)
                .fence(ReticulaBlocks.VESH_FENCE)
                .fenceGate(ReticulaBlocks.VESH_FENCE_GATE)
                .slab(ReticulaBlocks.VESH_SLAB)
                .stairs(ReticulaBlocks.VESH_STAIRS)
                .button(ReticulaBlocks.VESH_BUTTON)
                .pressurePlate(ReticulaBlocks.VESH_PRESSURE_PLATE)
                .getFamily();
        blockModelGenerators.family(ReticulaBlocks.SOFTWOOD_PLANKS).generateFor(softwoodFamily);
        blockModelGenerators.family(ReticulaBlocks.QUELL_PLANKS).generateFor(quellFamily);
        blockModelGenerators.family(ReticulaBlocks.THREN_PLANKS).generateFor(threnFamily);
        blockModelGenerators.family(ReticulaBlocks.VESH_PLANKS).generateFor(veshFamily);

        blockModelGenerators.woodProvider(ReticulaBlocks.MAPLE_LOG).logWithHorizontal(ReticulaBlocks.MAPLE_LOG).wood(ReticulaBlocks.MAPLE_WOOD);
        blockModelGenerators.woodProvider(ReticulaBlocks.STRIPPED_MAPLE_LOG).logWithHorizontal(ReticulaBlocks.STRIPPED_MAPLE_LOG).wood(ReticulaBlocks.STRIPPED_MAPLE_WOOD);

        BlockFamily mapleFamily = new BlockFamily.Builder(ReticulaBlocks.MAPLE_PLANKS)
                .door(ReticulaBlocks.MAPLE_DOOR)
                .trapdoor(ReticulaBlocks.MAPLE_TRAPDOOR)
                .fence(ReticulaBlocks.MAPLE_FENCE)
                .fenceGate(ReticulaBlocks.MAPLE_FENCE_GATE)
                .slab(ReticulaBlocks.MAPLE_SLAB)
                .stairs(ReticulaBlocks.MAPLE_STAIRS)
                .button(ReticulaBlocks.MAPLE_BUTTON)
                .pressurePlate(ReticulaBlocks.MAPLE_PRESSURE_PLATE)
                .getFamily();
        blockModelGenerators.family(ReticulaBlocks.MAPLE_PLANKS).generateFor(mapleFamily);

        blockModelGenerators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(ReticulaBlocks.LAGOON_TURF,
                BlockModelGenerators.createRotatedVariants(BlockModelGenerators.plainModel(ModelTemplates.CUBE_BOTTOM_TOP.create(ReticulaBlocks.LAGOON_TURF, new TextureMapping()
                        .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(ReticulaBlocks.LAGOON_LOAM))
                        .put(TextureSlot.TOP, TextureMapping.getBlockTexture(ReticulaBlocks.LAGOON_TURF))
                        .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(ReticulaBlocks.LAGOON_TURF, "_side")), blockModelGenerators.modelOutput)))));
        blockModelGenerators.createRotatedVariantBlock(ReticulaBlocks.LAGOON_LOAM);
        blockModelGenerators.createTrivialCube(ReticulaBlocks.LAGOON_JELLY);
        blockModelGenerators.createTrivialCube(ReticulaBlocks.JELLYPALM_PLANKS);
        blockModelGenerators.createTrivialCube(ReticulaBlocks.JELLYPALM_FRONDS);
        blockModelGenerators.woodProvider(ReticulaBlocks.JELLYPALM_LOG).logWithHorizontal(ReticulaBlocks.JELLYPALM_LOG).wood(ReticulaBlocks.JELLYPALM_WOOD);
        blockModelGenerators.woodProvider(ReticulaBlocks.STRIPPED_JELLYPALM_LOG).logWithHorizontal(ReticulaBlocks.STRIPPED_JELLYPALM_LOG).wood(ReticulaBlocks.STRIPPED_JELLYPALM_WOOD);
        blockModelGenerators.createCrossBlockWithDefaultItem(ReticulaBlocks.JELLYPALM_SPROUT, BlockModelGenerators.PlantType.NOT_TINTED);
        blockModelGenerators.createCrossBlockWithDefaultItem(ReticulaBlocks.REEF_TUFT, BlockModelGenerators.PlantType.NOT_TINTED);
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.JELLY_STRAND)
                .with(BlockModelGenerators.createBooleanModelDispatch(JellyStrandBlock.TIP,
                        BlockModelGenerators.plainVariant(ModelTemplates.CROSS.createWithSuffix(ReticulaBlocks.JELLY_STRAND, "_tip",
                                TextureMapping.cross(TextureMapping.getBlockTexture(ReticulaBlocks.JELLY_STRAND, "_tip")), blockModelGenerators.modelOutput)),
                        BlockModelGenerators.plainVariant(ModelTemplates.CROSS.create(ReticulaBlocks.JELLY_STRAND,
                                TextureMapping.cross(ReticulaBlocks.JELLY_STRAND), blockModelGenerators.modelOutput)))));
        blockModelGenerators.registerSimpleFlatItemModel(ReticulaBlocks.JELLY_STRAND, "_tip");

        createEndSod(blockModelGenerators, ReticulaBlocks.QUELLSKIN);
        createEndSod(blockModelGenerators, ReticulaBlocks.THREN_SOD);
        createEndSod(blockModelGenerators, ReticulaBlocks.VESH_CRUST);
        blockModelGenerators.woodProvider(ReticulaBlocks.QUELL_STEM).logWithHorizontal(ReticulaBlocks.QUELL_STEM).wood(ReticulaBlocks.QUELL_WOOD);
        blockModelGenerators.woodProvider(ReticulaBlocks.STRIPPED_QUELL_STEM).logWithHorizontal(ReticulaBlocks.STRIPPED_QUELL_STEM).wood(ReticulaBlocks.STRIPPED_QUELL_WOOD);
        blockModelGenerators.woodProvider(ReticulaBlocks.THREN_STALK).logWithHorizontal(ReticulaBlocks.THREN_STALK).wood(ReticulaBlocks.THREN_WOOD);
        blockModelGenerators.woodProvider(ReticulaBlocks.STRIPPED_THREN_STALK).logWithHorizontal(ReticulaBlocks.STRIPPED_THREN_STALK).wood(ReticulaBlocks.STRIPPED_THREN_WOOD);
        blockModelGenerators.woodProvider(ReticulaBlocks.VESH_STEM).logWithHorizontal(ReticulaBlocks.VESH_STEM).wood(ReticulaBlocks.VESH_WOOD);
        blockModelGenerators.woodProvider(ReticulaBlocks.STRIPPED_VESH_STEM).logWithHorizontal(ReticulaBlocks.STRIPPED_VESH_STEM).wood(ReticulaBlocks.STRIPPED_VESH_WOOD);
        blockModelGenerators.createTrivialCube(ReticulaBlocks.QUELL_MEMBRANE);
        blockModelGenerators.createTrivialCube(ReticulaBlocks.QUELL_BLADDER);
        blockModelGenerators.createTrivialCube(ReticulaBlocks.THREN_LATTICE);
        createBlinkpod(blockModelGenerators, ReticulaBlocks.BLINKPOD);
        blockModelGenerators.createGrowingPlant(ReticulaBlocks.QUELL_DRIP, ReticulaBlocks.QUELL_DRIP_PLANT, BlockModelGenerators.PlantType.NOT_TINTED);
        blockModelGenerators.registerSimpleFlatItemModel(ReticulaBlocks.QUELL_DRIP, "_plant");
        blockModelGenerators.createCrossBlockWithDefaultItem(ReticulaBlocks.QUELL_BUD, BlockModelGenerators.PlantType.NOT_TINTED);
        blockModelGenerators.createCrossBlockWithDefaultItem(ReticulaBlocks.THREN_SEED, BlockModelGenerators.PlantType.NOT_TINTED);
        blockModelGenerators.createCrossBlockWithDefaultItem(ReticulaBlocks.VESH_TENDRIL, BlockModelGenerators.PlantType.NOT_TINTED);
        blockModelGenerators.createCrossBlockWithDefaultItem(ReticulaBlocks.SEEPCUP, BlockModelGenerators.PlantType.NOT_TINTED);
        blockModelGenerators.createCrossBlockWithDefaultItem(ReticulaBlocks.FILAMENT_TUFT, BlockModelGenerators.PlantType.NOT_TINTED);
        blockModelGenerators.createCrossBlockWithDefaultItem(ReticulaBlocks.COIL_SPROUT, BlockModelGenerators.PlantType.NOT_TINTED);
        blockModelGenerators.createCrossBlockWithDefaultItem(ReticulaBlocks.WISP_BULB, BlockModelGenerators.PlantType.NOT_TINTED);

        createShutter(blockModelGenerators, ReticulaBlocks.OAK_SHUTTER, TextureMapping.defaultTexture(Blocks.OAK_TRAPDOOR));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.BARK_BASKET,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.BARK_BASKET))).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.THEMED_END_PORTAL_FRAME)
                .with(PropertyDispatch.initial(ThemedEndPortalFrameBlock.EYE)
                        .select(ThemedEye.DESERT, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_desert",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_desert_eye"))), blockModelGenerators.modelOutput)))
                        .select(ThemedEye.JUNGLE, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_jungle",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_jungle_eye"))), blockModelGenerators.modelOutput)))
                        .select(ThemedEye.FROST, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_frost",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_frost_eye"))), blockModelGenerators.modelOutput)))
                        .select(ThemedEye.MARINER, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_mariner",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_mariner_eye"))), blockModelGenerators.modelOutput)))
                        .select(ThemedEye.TIDAL, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_tidal",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_tidal_eye"))), blockModelGenerators.modelOutput)))
                        .select(ThemedEye.DELVER, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_delver",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_delver_eye"))), blockModelGenerators.modelOutput)))
                        .select(ThemedEye.RAIDER, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_raider",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_raider_eye"))), blockModelGenerators.modelOutput)))
                        .select(ThemedEye.MANSION, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_mansion",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_mansion_eye"))), blockModelGenerators.modelOutput)))
                        .select(ThemedEye.INFERNAL, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_infernal",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_infernal_eye"))), blockModelGenerators.modelOutput)))
                        .select(ThemedEye.PIGLIN, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_piglin",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_piglin_eye"))), blockModelGenerators.modelOutput)))
                        .select(ThemedEye.SCULK, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_sculk",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_sculk_eye"))), blockModelGenerators.modelOutput)))
                        .select(ThemedEye.TRIAL, BlockModelGenerators.plainVariant(END_PORTAL_FRAME_FILLED.createWithSuffix(ReticulaBlocks.THEMED_END_PORTAL_FRAME, "_trial",
                                new TextureMapping().put(EYE, new Material(Reticula.id("block/end_portal_frame_trial_eye"))), blockModelGenerators.modelOutput))))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING_ALT));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ReticulaBlocks.BACKPACK,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(ReticulaBlocks.BACKPACK))).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.OAK_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.SPRUCE_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.BIRCH_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.JUNGLE_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.ACACIA_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.CHERRY_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.DARK_OAK_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.PALE_OAK_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.MANGROVE_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.POPLAR_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.BAMBOO_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.CRIMSON_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.WARPED_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.HARDWOOD_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.SOFTWOOD_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.QUELL_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.THREN_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.VESH_CUTTING_BOARD);
        createCuttingBoard(blockModelGenerators, ReticulaBlocks.MAPLE_CUTTING_BOARD);
        createShutter(blockModelGenerators, ReticulaBlocks.SPRUCE_SHUTTER, TextureMapping.defaultTexture(Blocks.SPRUCE_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.BIRCH_SHUTTER, TextureMapping.defaultTexture(Blocks.BIRCH_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.JUNGLE_SHUTTER, TextureMapping.defaultTexture(Blocks.JUNGLE_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.ACACIA_SHUTTER, TextureMapping.defaultTexture(ReticulaBlocks.ACACIA_SHUTTER));
        createShutter(blockModelGenerators, ReticulaBlocks.CHERRY_SHUTTER, TextureMapping.defaultTexture(Blocks.CHERRY_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.DARK_OAK_SHUTTER, TextureMapping.defaultTexture(Blocks.DARK_OAK_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.PALE_OAK_SHUTTER, TextureMapping.defaultTexture(Blocks.PALE_OAK_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.MANGROVE_SHUTTER, TextureMapping.defaultTexture(Blocks.MANGROVE_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.POPLAR_SHUTTER, TextureMapping.defaultTexture(Blocks.POPLAR_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.BAMBOO_SHUTTER, TextureMapping.defaultTexture(Blocks.BAMBOO_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.CRIMSON_SHUTTER, TextureMapping.defaultTexture(Blocks.CRIMSON_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.WARPED_SHUTTER, TextureMapping.defaultTexture(Blocks.WARPED_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.MAPLE_SHUTTER, TextureMapping.defaultTexture(ReticulaBlocks.MAPLE_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.HARDWOOD_SHUTTER, TextureMapping.defaultTexture(ReticulaBlocks.HARDWOOD_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.SOFTWOOD_SHUTTER, TextureMapping.defaultTexture(ReticulaBlocks.SOFTWOOD_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.QUELL_SHUTTER, TextureMapping.defaultTexture(ReticulaBlocks.QUELL_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.THREN_SHUTTER, TextureMapping.defaultTexture(ReticulaBlocks.THREN_TRAPDOOR));
        createShutter(blockModelGenerators, ReticulaBlocks.VESH_SHUTTER, TextureMapping.defaultTexture(ReticulaBlocks.VESH_TRAPDOOR));

        createVerticalSlab(blockModelGenerators, ReticulaBlocks.MAPLE_VERTICAL_SLAB, ReticulaBlocks.MAPLE_PLANKS, TextureMapping.cube(ReticulaBlocks.MAPLE_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.HARDWOOD_VERTICAL_SLAB, ReticulaBlocks.HARDWOOD_PLANKS, TextureMapping.cube(ReticulaBlocks.HARDWOOD_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.SOFTWOOD_VERTICAL_SLAB, ReticulaBlocks.SOFTWOOD_PLANKS, TextureMapping.cube(ReticulaBlocks.SOFTWOOD_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.QUELL_VERTICAL_SLAB, ReticulaBlocks.QUELL_PLANKS, TextureMapping.cube(ReticulaBlocks.QUELL_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.THREN_VERTICAL_SLAB, ReticulaBlocks.THREN_PLANKS, TextureMapping.cube(ReticulaBlocks.THREN_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.VESH_VERTICAL_SLAB, ReticulaBlocks.VESH_PLANKS, TextureMapping.cube(ReticulaBlocks.VESH_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.OAK_VERTICAL_SLAB, Blocks.OAK_PLANKS, TextureMapping.cube(Blocks.OAK_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.SPRUCE_VERTICAL_SLAB, Blocks.SPRUCE_PLANKS, TextureMapping.cube(Blocks.SPRUCE_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.BIRCH_VERTICAL_SLAB, Blocks.BIRCH_PLANKS, TextureMapping.cube(Blocks.BIRCH_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.JUNGLE_VERTICAL_SLAB, Blocks.JUNGLE_PLANKS, TextureMapping.cube(Blocks.JUNGLE_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.ACACIA_VERTICAL_SLAB, Blocks.ACACIA_PLANKS, TextureMapping.cube(Blocks.ACACIA_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.DARK_OAK_VERTICAL_SLAB, Blocks.DARK_OAK_PLANKS, TextureMapping.cube(Blocks.DARK_OAK_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.MANGROVE_VERTICAL_SLAB, Blocks.MANGROVE_PLANKS, TextureMapping.cube(Blocks.MANGROVE_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.CHERRY_VERTICAL_SLAB, Blocks.CHERRY_PLANKS, TextureMapping.cube(Blocks.CHERRY_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.PALE_OAK_VERTICAL_SLAB, Blocks.PALE_OAK_PLANKS, TextureMapping.cube(Blocks.PALE_OAK_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.POPLAR_VERTICAL_SLAB, Blocks.POPLAR_PLANKS, TextureMapping.cube(Blocks.POPLAR_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.BAMBOO_VERTICAL_SLAB, Blocks.BAMBOO_PLANKS, TextureMapping.cube(Blocks.BAMBOO_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.BAMBOO_MOSAIC_VERTICAL_SLAB, Blocks.BAMBOO_MOSAIC, TextureMapping.cube(Blocks.BAMBOO_MOSAIC));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.CRIMSON_VERTICAL_SLAB, Blocks.CRIMSON_PLANKS, TextureMapping.cube(Blocks.CRIMSON_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.WARPED_VERTICAL_SLAB, Blocks.WARPED_PLANKS, TextureMapping.cube(Blocks.WARPED_PLANKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.STONE_VERTICAL_SLAB, Blocks.STONE, TextureMapping.cube(Blocks.STONE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.COBBLESTONE_VERTICAL_SLAB, Blocks.COBBLESTONE, TextureMapping.cube(Blocks.COBBLESTONE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.MOSSY_COBBLESTONE_VERTICAL_SLAB, Blocks.MOSSY_COBBLESTONE, TextureMapping.cube(Blocks.MOSSY_COBBLESTONE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.SMOOTH_STONE_VERTICAL_SLAB, Blocks.SMOOTH_STONE, TextureMapping.cube(Blocks.SMOOTH_STONE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.STONE_BRICK_VERTICAL_SLAB, Blocks.STONE_BRICKS, TextureMapping.cube(Blocks.STONE_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.MOSSY_STONE_BRICK_VERTICAL_SLAB, Blocks.MOSSY_STONE_BRICKS, TextureMapping.cube(Blocks.MOSSY_STONE_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.GRANITE_VERTICAL_SLAB, Blocks.GRANITE, TextureMapping.cube(Blocks.GRANITE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.POLISHED_GRANITE_VERTICAL_SLAB, Blocks.POLISHED_GRANITE, TextureMapping.cube(Blocks.POLISHED_GRANITE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.DIORITE_VERTICAL_SLAB, Blocks.DIORITE, TextureMapping.cube(Blocks.DIORITE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.POLISHED_DIORITE_VERTICAL_SLAB, Blocks.POLISHED_DIORITE, TextureMapping.cube(Blocks.POLISHED_DIORITE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.ANDESITE_VERTICAL_SLAB, Blocks.ANDESITE, TextureMapping.cube(Blocks.ANDESITE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.POLISHED_ANDESITE_VERTICAL_SLAB, Blocks.POLISHED_ANDESITE, TextureMapping.cube(Blocks.POLISHED_ANDESITE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.COBBLED_DEEPSLATE_VERTICAL_SLAB, Blocks.COBBLED_DEEPSLATE, TextureMapping.cube(Blocks.COBBLED_DEEPSLATE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.POLISHED_DEEPSLATE_VERTICAL_SLAB, Blocks.POLISHED_DEEPSLATE, TextureMapping.cube(Blocks.POLISHED_DEEPSLATE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.DEEPSLATE_BRICK_VERTICAL_SLAB, Blocks.DEEPSLATE_BRICKS, TextureMapping.cube(Blocks.DEEPSLATE_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.DEEPSLATE_TILE_VERTICAL_SLAB, Blocks.DEEPSLATE_TILES, TextureMapping.cube(Blocks.DEEPSLATE_TILES));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.TUFF_VERTICAL_SLAB, Blocks.TUFF, TextureMapping.cube(Blocks.TUFF));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.POLISHED_TUFF_VERTICAL_SLAB, Blocks.POLISHED_TUFF, TextureMapping.cube(Blocks.POLISHED_TUFF));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.TUFF_BRICK_VERTICAL_SLAB, Blocks.TUFF_BRICKS, TextureMapping.cube(Blocks.TUFF_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.BRICK_VERTICAL_SLAB, Blocks.BRICKS, TextureMapping.cube(Blocks.BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.MUD_BRICK_VERTICAL_SLAB, Blocks.MUD_BRICKS, TextureMapping.cube(Blocks.MUD_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.RESIN_BRICK_VERTICAL_SLAB, Blocks.RESIN_BRICKS, TextureMapping.cube(Blocks.RESIN_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.SANDSTONE_VERTICAL_SLAB, Blocks.SANDSTONE, new TextureMapping()
                        .put(TextureSlot.BOTTOM, new Material(Identifier.withDefaultNamespace("block/sandstone_bottom")))
                        .put(TextureSlot.TOP, new Material(Identifier.withDefaultNamespace("block/sandstone_top")))
                        .put(TextureSlot.SIDE, new Material(Identifier.withDefaultNamespace("block/sandstone"))));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.SMOOTH_SANDSTONE_VERTICAL_SLAB, Blocks.SMOOTH_SANDSTONE, new TextureMapping()
                        .put(TextureSlot.BOTTOM, new Material(Identifier.withDefaultNamespace("block/sandstone_top")))
                        .put(TextureSlot.TOP, new Material(Identifier.withDefaultNamespace("block/sandstone_top")))
                        .put(TextureSlot.SIDE, new Material(Identifier.withDefaultNamespace("block/sandstone_top"))));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.CUT_SANDSTONE_VERTICAL_SLAB, Blocks.CUT_SANDSTONE, new TextureMapping()
                        .put(TextureSlot.BOTTOM, new Material(Identifier.withDefaultNamespace("block/sandstone_top")))
                        .put(TextureSlot.TOP, new Material(Identifier.withDefaultNamespace("block/sandstone_top")))
                        .put(TextureSlot.SIDE, new Material(Identifier.withDefaultNamespace("block/cut_sandstone"))));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.RED_SANDSTONE_VERTICAL_SLAB, Blocks.RED_SANDSTONE, new TextureMapping()
                        .put(TextureSlot.BOTTOM, new Material(Identifier.withDefaultNamespace("block/red_sandstone_bottom")))
                        .put(TextureSlot.TOP, new Material(Identifier.withDefaultNamespace("block/red_sandstone_top")))
                        .put(TextureSlot.SIDE, new Material(Identifier.withDefaultNamespace("block/red_sandstone"))));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.SMOOTH_RED_SANDSTONE_VERTICAL_SLAB, Blocks.SMOOTH_RED_SANDSTONE, new TextureMapping()
                        .put(TextureSlot.BOTTOM, new Material(Identifier.withDefaultNamespace("block/red_sandstone_top")))
                        .put(TextureSlot.TOP, new Material(Identifier.withDefaultNamespace("block/red_sandstone_top")))
                        .put(TextureSlot.SIDE, new Material(Identifier.withDefaultNamespace("block/red_sandstone_top"))));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.CUT_RED_SANDSTONE_VERTICAL_SLAB, Blocks.CUT_RED_SANDSTONE, new TextureMapping()
                        .put(TextureSlot.BOTTOM, new Material(Identifier.withDefaultNamespace("block/red_sandstone_top")))
                        .put(TextureSlot.TOP, new Material(Identifier.withDefaultNamespace("block/red_sandstone_top")))
                        .put(TextureSlot.SIDE, new Material(Identifier.withDefaultNamespace("block/cut_red_sandstone"))));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.CINNABAR_VERTICAL_SLAB, Blocks.CINNABAR, TextureMapping.cube(Blocks.CINNABAR));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.POLISHED_CINNABAR_VERTICAL_SLAB, Blocks.POLISHED_CINNABAR, TextureMapping.cube(Blocks.POLISHED_CINNABAR));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.CINNABAR_BRICK_VERTICAL_SLAB, Blocks.CINNABAR_BRICKS, TextureMapping.cube(Blocks.CINNABAR_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.SULFUR_VERTICAL_SLAB, Blocks.SULFUR, TextureMapping.cube(Blocks.SULFUR));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.POLISHED_SULFUR_VERTICAL_SLAB, Blocks.POLISHED_SULFUR, TextureMapping.cube(Blocks.POLISHED_SULFUR));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.SULFUR_BRICK_VERTICAL_SLAB, Blocks.SULFUR_BRICKS, TextureMapping.cube(Blocks.SULFUR_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.PRISMARINE_VERTICAL_SLAB, Blocks.PRISMARINE, TextureMapping.cube(Blocks.PRISMARINE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.PRISMARINE_BRICK_VERTICAL_SLAB, Blocks.PRISMARINE_BRICKS, TextureMapping.cube(Blocks.PRISMARINE_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.DARK_PRISMARINE_VERTICAL_SLAB, Blocks.DARK_PRISMARINE, TextureMapping.cube(Blocks.DARK_PRISMARINE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.NETHER_BRICK_VERTICAL_SLAB, Blocks.NETHER_BRICKS, TextureMapping.cube(Blocks.NETHER_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.RED_NETHER_BRICK_VERTICAL_SLAB, Blocks.RED_NETHER_BRICKS, TextureMapping.cube(Blocks.RED_NETHER_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.BLACKSTONE_VERTICAL_SLAB, Blocks.BLACKSTONE, new TextureMapping()
                        .put(TextureSlot.BOTTOM, new Material(Identifier.withDefaultNamespace("block/blackstone_top")))
                        .put(TextureSlot.TOP, new Material(Identifier.withDefaultNamespace("block/blackstone_top")))
                        .put(TextureSlot.SIDE, new Material(Identifier.withDefaultNamespace("block/blackstone"))));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.POLISHED_BLACKSTONE_VERTICAL_SLAB, Blocks.POLISHED_BLACKSTONE, TextureMapping.cube(Blocks.POLISHED_BLACKSTONE));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.POLISHED_BLACKSTONE_BRICK_VERTICAL_SLAB, Blocks.POLISHED_BLACKSTONE_BRICKS, TextureMapping.cube(Blocks.POLISHED_BLACKSTONE_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.END_STONE_BRICK_VERTICAL_SLAB, Blocks.END_STONE_BRICKS, TextureMapping.cube(Blocks.END_STONE_BRICKS));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.PURPUR_VERTICAL_SLAB, Blocks.PURPUR_BLOCK, TextureMapping.cube(Blocks.PURPUR_BLOCK));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.QUARTZ_VERTICAL_SLAB, Blocks.QUARTZ_BLOCK, new TextureMapping()
                        .put(TextureSlot.BOTTOM, new Material(Identifier.withDefaultNamespace("block/quartz_block_top")))
                        .put(TextureSlot.TOP, new Material(Identifier.withDefaultNamespace("block/quartz_block_top")))
                        .put(TextureSlot.SIDE, new Material(Identifier.withDefaultNamespace("block/quartz_block_side"))));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.SMOOTH_QUARTZ_VERTICAL_SLAB, Blocks.SMOOTH_QUARTZ, new TextureMapping()
                        .put(TextureSlot.BOTTOM, new Material(Identifier.withDefaultNamespace("block/quartz_block_bottom")))
                        .put(TextureSlot.TOP, new Material(Identifier.withDefaultNamespace("block/quartz_block_bottom")))
                        .put(TextureSlot.SIDE, new Material(Identifier.withDefaultNamespace("block/quartz_block_bottom"))));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED), TextureMapping.cube(Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.EXPOSED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.EXPOSED), TextureMapping.cube(Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.EXPOSED)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.WEATHERED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.WEATHERED), TextureMapping.cube(Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.WEATHERED)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.OXIDIZED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED), TextureMapping.cube(Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.WAXED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED), TextureMapping.cube(Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.WAXED_EXPOSED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.EXPOSED), TextureMapping.cube(Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.EXPOSED)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.WAXED_WEATHERED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.WEATHERED), TextureMapping.cube(Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.WEATHERED)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.WAXED_OXIDIZED_CUT_COPPER_VERTICAL_SLAB, Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED), TextureMapping.cube(Blocks.CUT_COPPER.weathering().pick(WeatheringCopper.WeatherState.OXIDIZED)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.WHITE_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.WHITE), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.WHITE)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.ORANGE_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.ORANGE), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.ORANGE)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.MAGENTA_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.MAGENTA), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.MAGENTA)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.LIGHT_BLUE_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.LIGHT_BLUE), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.LIGHT_BLUE)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.YELLOW_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.YELLOW), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.YELLOW)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.LIME_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.LIME), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.LIME)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.PINK_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.PINK), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.PINK)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.GRAY_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.GRAY), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.GRAY)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.LIGHT_GRAY_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.LIGHT_GRAY), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.LIGHT_GRAY)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.CYAN_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.CYAN), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.CYAN)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.PURPLE_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.PURPLE), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.PURPLE)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.BLUE_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.BLUE), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.BLUE)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.BROWN_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.BROWN), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.BROWN)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.GREEN_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.GREEN), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.GREEN)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.RED_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.RED), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.RED)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.BLACK_WOOL_VERTICAL_SLAB, Blocks.WOOL.pick(DyeColor.BLACK), TextureMapping.cube(Blocks.WOOL.pick(DyeColor.BLACK)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.WHITE_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.WHITE), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.WHITE)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.ORANGE_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.ORANGE), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.ORANGE)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.MAGENTA_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.MAGENTA), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.MAGENTA)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.LIGHT_BLUE_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.LIGHT_BLUE), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.LIGHT_BLUE)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.YELLOW_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.YELLOW), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.YELLOW)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.LIME_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.LIME), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.LIME)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.PINK_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.PINK), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.PINK)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.GRAY_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.GRAY), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.GRAY)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.LIGHT_GRAY_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.LIGHT_GRAY), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.LIGHT_GRAY)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.CYAN_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.CYAN), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.CYAN)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.PURPLE_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.PURPLE), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.PURPLE)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.BLUE_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.BLUE), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.BLUE)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.BROWN_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.BROWN), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.BROWN)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.GREEN_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.GREEN), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.GREEN)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.RED_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.RED), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.RED)));
        createVerticalSlab(blockModelGenerators, ReticulaBlocks.BLACK_CONCRETE_VERTICAL_SLAB, Blocks.CONCRETE.pick(DyeColor.BLACK), TextureMapping.cube(Blocks.CONCRETE.pick(DyeColor.BLACK)));

        createColumnStairs(blockModelGenerators, ReticulaBlocks.OAK_LOG_STAIRS, Blocks.OAK_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.OAK_LOG_SLAB, Blocks.OAK_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.OAK_LOG_WALL, Blocks.OAK_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_OAK_LOG_STAIRS, Blocks.STRIPPED_OAK_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_OAK_LOG_SLAB, Blocks.STRIPPED_OAK_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_OAK_LOG_WALL, Blocks.STRIPPED_OAK_LOG);
        createPlankWall(blockModelGenerators, ReticulaBlocks.OAK_WALL, Blocks.OAK_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.SPRUCE_LOG_STAIRS, Blocks.SPRUCE_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.SPRUCE_LOG_SLAB, Blocks.SPRUCE_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.SPRUCE_LOG_WALL, Blocks.SPRUCE_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_SPRUCE_LOG_STAIRS, Blocks.STRIPPED_SPRUCE_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_SPRUCE_LOG_SLAB, Blocks.STRIPPED_SPRUCE_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_SPRUCE_LOG_WALL, Blocks.STRIPPED_SPRUCE_LOG);
        createPlankWall(blockModelGenerators, ReticulaBlocks.SPRUCE_WALL, Blocks.SPRUCE_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.BIRCH_LOG_STAIRS, Blocks.BIRCH_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.BIRCH_LOG_SLAB, Blocks.BIRCH_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.BIRCH_LOG_WALL, Blocks.BIRCH_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_BIRCH_LOG_STAIRS, Blocks.STRIPPED_BIRCH_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_BIRCH_LOG_SLAB, Blocks.STRIPPED_BIRCH_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_BIRCH_LOG_WALL, Blocks.STRIPPED_BIRCH_LOG);
        createPlankWall(blockModelGenerators, ReticulaBlocks.BIRCH_WALL, Blocks.BIRCH_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.JUNGLE_LOG_STAIRS, Blocks.JUNGLE_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.JUNGLE_LOG_SLAB, Blocks.JUNGLE_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.JUNGLE_LOG_WALL, Blocks.JUNGLE_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_JUNGLE_LOG_STAIRS, Blocks.STRIPPED_JUNGLE_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_JUNGLE_LOG_SLAB, Blocks.STRIPPED_JUNGLE_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_JUNGLE_LOG_WALL, Blocks.STRIPPED_JUNGLE_LOG);
        createPlankWall(blockModelGenerators, ReticulaBlocks.JUNGLE_WALL, Blocks.JUNGLE_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.ACACIA_LOG_STAIRS, Blocks.ACACIA_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.ACACIA_LOG_SLAB, Blocks.ACACIA_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.ACACIA_LOG_WALL, Blocks.ACACIA_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_ACACIA_LOG_STAIRS, Blocks.STRIPPED_ACACIA_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_ACACIA_LOG_SLAB, Blocks.STRIPPED_ACACIA_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_ACACIA_LOG_WALL, Blocks.STRIPPED_ACACIA_LOG);
        createPlankWall(blockModelGenerators, ReticulaBlocks.ACACIA_WALL, Blocks.ACACIA_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.CHERRY_LOG_STAIRS, Blocks.CHERRY_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.CHERRY_LOG_SLAB, Blocks.CHERRY_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.CHERRY_LOG_WALL, Blocks.CHERRY_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_CHERRY_LOG_STAIRS, Blocks.STRIPPED_CHERRY_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_CHERRY_LOG_SLAB, Blocks.STRIPPED_CHERRY_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_CHERRY_LOG_WALL, Blocks.STRIPPED_CHERRY_LOG);
        createPlankWall(blockModelGenerators, ReticulaBlocks.CHERRY_WALL, Blocks.CHERRY_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.DARK_OAK_LOG_STAIRS, Blocks.DARK_OAK_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.DARK_OAK_LOG_SLAB, Blocks.DARK_OAK_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.DARK_OAK_LOG_WALL, Blocks.DARK_OAK_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_DARK_OAK_LOG_STAIRS, Blocks.STRIPPED_DARK_OAK_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_DARK_OAK_LOG_SLAB, Blocks.STRIPPED_DARK_OAK_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_DARK_OAK_LOG_WALL, Blocks.STRIPPED_DARK_OAK_LOG);
        createPlankWall(blockModelGenerators, ReticulaBlocks.DARK_OAK_WALL, Blocks.DARK_OAK_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.PALE_OAK_LOG_STAIRS, Blocks.PALE_OAK_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.PALE_OAK_LOG_SLAB, Blocks.PALE_OAK_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.PALE_OAK_LOG_WALL, Blocks.PALE_OAK_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_PALE_OAK_LOG_STAIRS, Blocks.STRIPPED_PALE_OAK_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_PALE_OAK_LOG_SLAB, Blocks.STRIPPED_PALE_OAK_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_PALE_OAK_LOG_WALL, Blocks.STRIPPED_PALE_OAK_LOG);
        createPlankWall(blockModelGenerators, ReticulaBlocks.PALE_OAK_WALL, Blocks.PALE_OAK_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.MANGROVE_LOG_STAIRS, Blocks.MANGROVE_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.MANGROVE_LOG_SLAB, Blocks.MANGROVE_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.MANGROVE_LOG_WALL, Blocks.MANGROVE_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_MANGROVE_LOG_STAIRS, Blocks.STRIPPED_MANGROVE_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_MANGROVE_LOG_SLAB, Blocks.STRIPPED_MANGROVE_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_MANGROVE_LOG_WALL, Blocks.STRIPPED_MANGROVE_LOG);
        createPlankWall(blockModelGenerators, ReticulaBlocks.MANGROVE_WALL, Blocks.MANGROVE_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.POPLAR_LOG_STAIRS, Blocks.POPLAR_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.POPLAR_LOG_SLAB, Blocks.POPLAR_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.POPLAR_LOG_WALL, Blocks.POPLAR_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_POPLAR_LOG_STAIRS, Blocks.STRIPPED_POPLAR_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_POPLAR_LOG_SLAB, Blocks.STRIPPED_POPLAR_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_POPLAR_LOG_WALL, Blocks.STRIPPED_POPLAR_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.HARDWOOD_LOG_STAIRS, ReticulaBlocks.HARDWOOD_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.HARDWOOD_LOG_SLAB, ReticulaBlocks.HARDWOOD_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.HARDWOOD_LOG_WALL, ReticulaBlocks.HARDWOOD_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_HARDWOOD_LOG_STAIRS, ReticulaBlocks.STRIPPED_HARDWOOD_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_HARDWOOD_LOG_SLAB, ReticulaBlocks.STRIPPED_HARDWOOD_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_HARDWOOD_LOG_WALL, ReticulaBlocks.STRIPPED_HARDWOOD_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.SOFTWOOD_LOG_STAIRS, ReticulaBlocks.SOFTWOOD_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.QUELL_STEM_STAIRS, ReticulaBlocks.QUELL_STEM);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.THREN_STALK_STAIRS, ReticulaBlocks.THREN_STALK);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.VESH_STEM_STAIRS, ReticulaBlocks.VESH_STEM);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.SOFTWOOD_LOG_SLAB, ReticulaBlocks.SOFTWOOD_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.QUELL_STEM_SLAB, ReticulaBlocks.QUELL_STEM);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.THREN_STALK_SLAB, ReticulaBlocks.THREN_STALK);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.VESH_STEM_SLAB, ReticulaBlocks.VESH_STEM);
        createColumnWall(blockModelGenerators, ReticulaBlocks.SOFTWOOD_LOG_WALL, ReticulaBlocks.SOFTWOOD_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.QUELL_STEM_WALL, ReticulaBlocks.QUELL_STEM);
        createColumnWall(blockModelGenerators, ReticulaBlocks.THREN_STALK_WALL, ReticulaBlocks.THREN_STALK);
        createColumnWall(blockModelGenerators, ReticulaBlocks.VESH_STEM_WALL, ReticulaBlocks.VESH_STEM);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_STAIRS, ReticulaBlocks.STRIPPED_SOFTWOOD_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_QUELL_STEM_STAIRS, ReticulaBlocks.STRIPPED_QUELL_STEM);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_THREN_STALK_STAIRS, ReticulaBlocks.STRIPPED_THREN_STALK);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_VESH_STEM_STAIRS, ReticulaBlocks.STRIPPED_VESH_STEM);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_SLAB, ReticulaBlocks.STRIPPED_SOFTWOOD_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_QUELL_STEM_SLAB, ReticulaBlocks.STRIPPED_QUELL_STEM);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_THREN_STALK_SLAB, ReticulaBlocks.STRIPPED_THREN_STALK);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_VESH_STEM_SLAB, ReticulaBlocks.STRIPPED_VESH_STEM);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_SOFTWOOD_LOG_WALL, ReticulaBlocks.STRIPPED_SOFTWOOD_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_QUELL_STEM_WALL, ReticulaBlocks.STRIPPED_QUELL_STEM);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_THREN_STALK_WALL, ReticulaBlocks.STRIPPED_THREN_STALK);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_VESH_STEM_WALL, ReticulaBlocks.STRIPPED_VESH_STEM);
        createPlankWall(blockModelGenerators, ReticulaBlocks.POPLAR_WALL, Blocks.POPLAR_PLANKS);
        createPlankWall(blockModelGenerators, ReticulaBlocks.HARDWOOD_WALL, ReticulaBlocks.HARDWOOD_PLANKS);
        createPlankWall(blockModelGenerators, ReticulaBlocks.SOFTWOOD_WALL, ReticulaBlocks.SOFTWOOD_PLANKS);
        createPlankWall(blockModelGenerators, ReticulaBlocks.QUELL_WALL, ReticulaBlocks.QUELL_PLANKS);
        createPlankWall(blockModelGenerators, ReticulaBlocks.THREN_WALL, ReticulaBlocks.THREN_PLANKS);
        createPlankWall(blockModelGenerators, ReticulaBlocks.VESH_WALL, ReticulaBlocks.VESH_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.MAPLE_LOG_STAIRS, ReticulaBlocks.MAPLE_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.MAPLE_LOG_SLAB, ReticulaBlocks.MAPLE_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.MAPLE_LOG_WALL, ReticulaBlocks.MAPLE_LOG);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_MAPLE_LOG_STAIRS, ReticulaBlocks.STRIPPED_MAPLE_LOG);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_MAPLE_LOG_SLAB, ReticulaBlocks.STRIPPED_MAPLE_LOG);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_MAPLE_LOG_WALL, ReticulaBlocks.STRIPPED_MAPLE_LOG);
        createPlankWall(blockModelGenerators, ReticulaBlocks.MAPLE_WALL, ReticulaBlocks.MAPLE_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.BAMBOO_BLOCK_STAIRS, Blocks.BAMBOO_BLOCK);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.BAMBOO_BLOCK_SLAB, Blocks.BAMBOO_BLOCK);
        createColumnWall(blockModelGenerators, ReticulaBlocks.BAMBOO_BLOCK_WALL, Blocks.BAMBOO_BLOCK);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_STAIRS, Blocks.STRIPPED_BAMBOO_BLOCK);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_SLAB, Blocks.STRIPPED_BAMBOO_BLOCK);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_BAMBOO_BLOCK_WALL, Blocks.STRIPPED_BAMBOO_BLOCK);
        createPlankWall(blockModelGenerators, ReticulaBlocks.BAMBOO_WALL, Blocks.BAMBOO_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.CRIMSON_STEM_STAIRS, Blocks.CRIMSON_STEM);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.CRIMSON_STEM_SLAB, Blocks.CRIMSON_STEM);
        createColumnWall(blockModelGenerators, ReticulaBlocks.CRIMSON_STEM_WALL, Blocks.CRIMSON_STEM);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_CRIMSON_STEM_STAIRS, Blocks.STRIPPED_CRIMSON_STEM);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_CRIMSON_STEM_SLAB, Blocks.STRIPPED_CRIMSON_STEM);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_CRIMSON_STEM_WALL, Blocks.STRIPPED_CRIMSON_STEM);
        createPlankWall(blockModelGenerators, ReticulaBlocks.CRIMSON_WALL, Blocks.CRIMSON_PLANKS);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.WARPED_STEM_STAIRS, Blocks.WARPED_STEM);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.WARPED_STEM_SLAB, Blocks.WARPED_STEM);
        createColumnWall(blockModelGenerators, ReticulaBlocks.WARPED_STEM_WALL, Blocks.WARPED_STEM);
        createColumnStairs(blockModelGenerators, ReticulaBlocks.STRIPPED_WARPED_STEM_STAIRS, Blocks.STRIPPED_WARPED_STEM);
        createColumnSlab(blockModelGenerators, ReticulaBlocks.STRIPPED_WARPED_STEM_SLAB, Blocks.STRIPPED_WARPED_STEM);
        createColumnWall(blockModelGenerators, ReticulaBlocks.STRIPPED_WARPED_STEM_WALL, Blocks.STRIPPED_WARPED_STEM);
        createPlankWall(blockModelGenerators, ReticulaBlocks.WARPED_WALL, Blocks.WARPED_PLANKS);
        createStump(blockModelGenerators, ReticulaBlocks.OAK_STUMP, Blocks.OAK_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_OAK_STUMP, Blocks.STRIPPED_OAK_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.SPRUCE_STUMP, Blocks.SPRUCE_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_SPRUCE_STUMP, Blocks.STRIPPED_SPRUCE_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.BIRCH_STUMP, Blocks.BIRCH_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_BIRCH_STUMP, Blocks.STRIPPED_BIRCH_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.JUNGLE_STUMP, Blocks.JUNGLE_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_JUNGLE_STUMP, Blocks.STRIPPED_JUNGLE_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.ACACIA_STUMP, Blocks.ACACIA_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_ACACIA_STUMP, Blocks.STRIPPED_ACACIA_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.CHERRY_STUMP, Blocks.CHERRY_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_CHERRY_STUMP, Blocks.STRIPPED_CHERRY_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.DARK_OAK_STUMP, Blocks.DARK_OAK_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_DARK_OAK_STUMP, Blocks.STRIPPED_DARK_OAK_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.PALE_OAK_STUMP, Blocks.PALE_OAK_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_PALE_OAK_STUMP, Blocks.STRIPPED_PALE_OAK_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.MANGROVE_STUMP, Blocks.MANGROVE_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_MANGROVE_STUMP, Blocks.STRIPPED_MANGROVE_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.POPLAR_STUMP, Blocks.POPLAR_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_POPLAR_STUMP, Blocks.STRIPPED_POPLAR_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.CRIMSON_STUMP, Blocks.CRIMSON_STEM);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_CRIMSON_STUMP, Blocks.STRIPPED_CRIMSON_STEM);
        createStump(blockModelGenerators, ReticulaBlocks.WARPED_STUMP, Blocks.WARPED_STEM);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_WARPED_STUMP, Blocks.STRIPPED_WARPED_STEM);
        createStump(blockModelGenerators, ReticulaBlocks.HARDWOOD_STUMP, ReticulaBlocks.HARDWOOD_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_HARDWOOD_STUMP, ReticulaBlocks.STRIPPED_HARDWOOD_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.SOFTWOOD_STUMP, ReticulaBlocks.SOFTWOOD_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.QUELL_STUMP, ReticulaBlocks.QUELL_STEM);
        createStump(blockModelGenerators, ReticulaBlocks.THREN_STUMP, ReticulaBlocks.THREN_STALK);
        createStump(blockModelGenerators, ReticulaBlocks.VESH_STUMP, ReticulaBlocks.VESH_STEM);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_SOFTWOOD_STUMP, ReticulaBlocks.STRIPPED_SOFTWOOD_LOG);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_QUELL_STUMP, ReticulaBlocks.STRIPPED_QUELL_STEM);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_THREN_STUMP, ReticulaBlocks.STRIPPED_THREN_STALK);
        createStump(blockModelGenerators, ReticulaBlocks.STRIPPED_VESH_STUMP, ReticulaBlocks.STRIPPED_VESH_STEM);
    }

    private static void createCopperWire(final BlockModelGenerators blockModelGenerators, final Block wire, final Block copper) {
        final TextureMapping off = new TextureMapping()
                .put(WIRE, TextureMapping.getBlockTexture(copper))
                .put(CORE, TextureMapping.getBlockTexture(Blocks.REDSTONE_LAMP));
        final TextureMapping on = off.copyAndUpdate(CORE, TextureMapping.getBlockTexture(Blocks.REDSTONE_LAMP, "_on"));
        final Identifier core = COPPER_WIRE_CORE.create(wire, off, blockModelGenerators.modelOutput);
        final Identifier corePowered = COPPER_WIRE_CORE_POWERED.create(wire, on, blockModelGenerators.modelOutput);
        final Identifier side = COPPER_WIRE_SIDE.create(wire, off, blockModelGenerators.modelOutput);
        blockModelGenerators.blockStateOutput.accept(createCopperWireMultiPart(wire, core, corePowered, side));
        blockModelGenerators.registerSimpleItemModel(wire, COPPER_WIRE_INVENTORY.create(wire, off, blockModelGenerators.modelOutput));
    }

    private static void createWaxedCopperWire(final BlockModelGenerators blockModelGenerators, final Block waxed, final Block unwaxed) {
        blockModelGenerators.blockStateOutput.accept(createCopperWireMultiPart(waxed, ModelLocationUtils.getModelLocation(unwaxed, "_core"),
                ModelLocationUtils.getModelLocation(unwaxed, "_core_powered"), ModelLocationUtils.getModelLocation(unwaxed, "_side")));
        blockModelGenerators.registerSimpleItemModel(waxed, ModelLocationUtils.getModelLocation(unwaxed, "_inventory"));
    }

    private static MultiPartGenerator createCopperWireMultiPart(final Block wire, final Identifier core, final Identifier corePowered, final Identifier side) {
        final MultiVariant arm = BlockModelGenerators.plainVariant(side);
        return MultiPartGenerator.multiPart(wire)
                .with(BlockModelGenerators.condition().term(BlockStateProperties.POWERED, false), BlockModelGenerators.plainVariant(core))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.POWERED, true), BlockModelGenerators.plainVariant(corePowered))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.NORTH, true), arm.with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.EAST, true), arm.with(BlockModelGenerators.Y_ROT_90).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.SOUTH, true), arm.with(BlockModelGenerators.Y_ROT_180).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.WEST, true), arm.with(BlockModelGenerators.Y_ROT_270).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.UP, true), arm.with(BlockModelGenerators.X_ROT_270).with(BlockModelGenerators.UV_LOCK))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.DOWN, true), arm.with(BlockModelGenerators.X_ROT_90).with(BlockModelGenerators.UV_LOCK));
    }

    private static void createCastingChannel(final BlockModelGenerators blockModelGenerators, final Block channel) {
        final MultiVariant arm = BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(channel, "_arm"));
        final MultiVariant wall = BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(channel, "_wall"));
        blockModelGenerators.blockStateOutput.accept(MultiPartGenerator.multiPart(channel)
                .with(BlockModelGenerators.condition().term(BlockStateProperties.DOWN, false), BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(channel, "_floor")))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.DOWN, true), BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(channel, "_spout")))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.NORTH, true), arm)
                .with(BlockModelGenerators.condition().term(BlockStateProperties.EAST, true), arm.with(BlockModelGenerators.Y_ROT_90))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.SOUTH, true), arm.with(BlockModelGenerators.Y_ROT_180))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.WEST, true), arm.with(BlockModelGenerators.Y_ROT_270))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.NORTH, false), wall)
                .with(BlockModelGenerators.condition().term(BlockStateProperties.EAST, false), wall.with(BlockModelGenerators.Y_ROT_90))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.SOUTH, false), wall.with(BlockModelGenerators.Y_ROT_180))
                .with(BlockModelGenerators.condition().term(BlockStateProperties.WEST, false), wall.with(BlockModelGenerators.Y_ROT_270)));
        blockModelGenerators.registerSimpleItemModel(channel, ModelLocationUtils.getModelLocation(channel, "_inventory"));
    }

    private static TextureMapping columnTopBottom(final Block column) {
        final TextureMapping logColumn = TextureMapping.logColumn(column);
        return new TextureMapping()
                .put(TextureSlot.SIDE, logColumn.get(TextureSlot.SIDE))
                .put(TextureSlot.TOP, logColumn.get(TextureSlot.END))
                .put(TextureSlot.BOTTOM, logColumn.get(TextureSlot.END));
    }

    private static void createStairs(final BlockModelGenerators blockModelGenerators, final Block stairs, final TextureMapping textures) {
        final MultiVariant inner = BlockModelGenerators.plainVariant(ModelTemplates.STAIRS_INNER.create(stairs, textures, blockModelGenerators.modelOutput));
        final Identifier straightModel = ModelTemplates.STAIRS_STRAIGHT.create(stairs, textures, blockModelGenerators.modelOutput);
        final MultiVariant outer = BlockModelGenerators.plainVariant(ModelTemplates.STAIRS_OUTER.create(stairs, textures, blockModelGenerators.modelOutput));
        blockModelGenerators.blockStateOutput.accept(BlockModelGenerators.createStairs(stairs, inner, BlockModelGenerators.plainVariant(straightModel), outer));
        blockModelGenerators.registerSimpleItemModel(stairs, straightModel);
    }

    private static void createSlab(final BlockModelGenerators blockModelGenerators, final Block slab, final Block fullBlock, final TextureMapping textures) {
        final Identifier bottomModel = ModelTemplates.SLAB_BOTTOM.create(slab, textures, blockModelGenerators.modelOutput);
        final MultiVariant top = BlockModelGenerators.plainVariant(ModelTemplates.SLAB_TOP.create(slab, textures, blockModelGenerators.modelOutput));
        blockModelGenerators.blockStateOutput.accept(BlockModelGenerators.createSlab(slab, BlockModelGenerators.plainVariant(bottomModel), top,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(fullBlock))));
        blockModelGenerators.registerSimpleItemModel(slab, bottomModel);
    }

    private static void createColumnStairs(final BlockModelGenerators blockModelGenerators, final Block stairs, final Block column) {
        final TextureMapping textures = columnTopBottom(column);
        final MultiVariant inner = BlockModelGenerators.plainVariant(ModelTemplates.STAIRS_INNER.create(stairs, textures, blockModelGenerators.modelOutput));
        final Identifier straightModel = ModelTemplates.STAIRS_STRAIGHT.create(stairs, textures, blockModelGenerators.modelOutput);
        final MultiVariant outer = BlockModelGenerators.plainVariant(ModelTemplates.STAIRS_OUTER.create(stairs, textures, blockModelGenerators.modelOutput));
        blockModelGenerators.blockStateOutput.accept(BlockModelGenerators.createStairs(stairs, inner, BlockModelGenerators.plainVariant(straightModel), outer));
        blockModelGenerators.registerSimpleItemModel(stairs, straightModel);
    }

    private static void createColumnSlab(final BlockModelGenerators blockModelGenerators, final Block slab, final Block column) {
        final TextureMapping textures = columnTopBottom(column);
        final Identifier bottomModel = ModelTemplates.SLAB_BOTTOM.create(slab, textures, blockModelGenerators.modelOutput);
        final MultiVariant top = BlockModelGenerators.plainVariant(ModelTemplates.SLAB_TOP.create(slab, textures, blockModelGenerators.modelOutput));
        blockModelGenerators.blockStateOutput.accept(BlockModelGenerators.createSlab(slab, BlockModelGenerators.plainVariant(bottomModel), top,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(column))));
        blockModelGenerators.registerSimpleItemModel(slab, bottomModel);
    }

    private static void createColumnWall(final BlockModelGenerators blockModelGenerators, final Block wall, final Block column) {
        final TextureMapping textures = TextureMapping.logColumn(column);
        final MultiVariant post = BlockModelGenerators.plainVariant(COLUMN_WALL_POST.create(wall, textures, blockModelGenerators.modelOutput));
        final MultiVariant low = BlockModelGenerators.plainVariant(COLUMN_WALL_LOW_SIDE.create(wall, textures, blockModelGenerators.modelOutput));
        final MultiVariant tall = BlockModelGenerators.plainVariant(COLUMN_WALL_TALL_SIDE.create(wall, textures, blockModelGenerators.modelOutput));
        blockModelGenerators.blockStateOutput.accept(BlockModelGenerators.createWall(wall, post, low, tall));
        blockModelGenerators.registerSimpleItemModel(wall, COLUMN_WALL_INVENTORY.create(wall, textures, blockModelGenerators.modelOutput));
    }

    private static void createPlankWall(final BlockModelGenerators blockModelGenerators, final Block wall, final Block planks) {
        final TextureMapping textures = TextureMapping.singleSlot(TextureSlot.WALL, TextureMapping.getBlockTexture(planks));
        final MultiVariant post = BlockModelGenerators.plainVariant(ModelTemplates.WALL_POST.create(wall, textures, blockModelGenerators.modelOutput));
        final MultiVariant low = BlockModelGenerators.plainVariant(ModelTemplates.WALL_LOW_SIDE.create(wall, textures, blockModelGenerators.modelOutput));
        final MultiVariant tall = BlockModelGenerators.plainVariant(ModelTemplates.WALL_TALL_SIDE.create(wall, textures, blockModelGenerators.modelOutput));
        blockModelGenerators.blockStateOutput.accept(BlockModelGenerators.createWall(wall, post, low, tall));
        blockModelGenerators.registerSimpleItemModel(wall, ModelTemplates.WALL_INVENTORY.create(wall, textures, blockModelGenerators.modelOutput));
    }

    private static void createVerticalSlab(final BlockModelGenerators blockModelGenerators, final Block verticalSlab, final Block fullBlock, final TextureMapping textures) {
        Identifier singleModel = VERTICAL_SLAB.create(verticalSlab, textures, blockModelGenerators.modelOutput);
        blockModelGenerators.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(verticalSlab)
                        .with(BlockModelGenerators.createBooleanModelDispatch(VerticalSlabBlock.DOUBLE,
                                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(fullBlock)), BlockModelGenerators.plainVariant(singleModel)))
                        .with(PropertyDispatch.modify(VerticalSlabBlock.FACING)
                                .select(Direction.NORTH, BlockModelGenerators.UV_LOCK)
                                .select(Direction.EAST, BlockModelGenerators.Y_ROT_90.then(BlockModelGenerators.UV_LOCK))
                                .select(Direction.SOUTH, BlockModelGenerators.Y_ROT_180.then(BlockModelGenerators.UV_LOCK))
                                .select(Direction.WEST, BlockModelGenerators.Y_ROT_270.then(BlockModelGenerators.UV_LOCK))));
        blockModelGenerators.registerSimpleItemModel(verticalSlab, singleModel);
    }

    private static void createStump(final BlockModelGenerators blockModelGenerators, final Block stump, final Block log) {
        final TextureMapping textures = new TextureMapping()
                .put(TextureSlot.TEXTURE, TextureMapping.getBlockTexture(stump))
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(log));
        final Identifier model = STUMP.create(stump, textures, blockModelGenerators.modelOutput);
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(stump, BlockModelGenerators.plainVariant(model))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.registerSimpleItemModel(stump, model);
    }

    private static void createEndSod(final BlockModelGenerators blockModelGenerators, final Block sod) {
        final TextureMapping textures = new TextureMapping()
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(Blocks.END_STONE))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(sod))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(sod, "_side"));
        blockModelGenerators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(sod,
                BlockModelGenerators.createRotatedVariants(BlockModelGenerators.plainModel(
                        ModelTemplates.CUBE_BOTTOM_TOP.create(sod, textures, blockModelGenerators.modelOutput)))));
    }

    private static void createBlinkpod(final BlockModelGenerators blockModelGenerators, final Block pod) {
        final MultiVariant closed = BlockModelGenerators.plainVariant(ModelTemplates.CUBE_ALL.create(pod, TextureMapping.cube(pod), blockModelGenerators.modelOutput));
        final MultiVariant open = BlockModelGenerators.plainVariant(ModelTemplates.CUBE_ALL.createWithSuffix(pod, "_open",
                TextureMapping.cube(TextureMapping.getBlockTexture(pod, "_open")), blockModelGenerators.modelOutput));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(pod)
                .with(BlockModelGenerators.createBooleanModelDispatch(BlockStateProperties.OPEN, open, closed)));
    }

    private static void createShutter(final BlockModelGenerators blockModelGenerators, final Block shutter, final TextureMapping textures) {
        final Identifier inventoryModel = SHUTTER_INVENTORY.create(shutter, textures, blockModelGenerators.modelOutput);
        final Map<ShutterBlock.Position, MultiVariant> left = Map.of(
                ShutterBlock.Position.CLOSED, BlockModelGenerators.plainVariant(SHUTTER_LEFT_CLOSED.create(shutter, textures, blockModelGenerators.modelOutput)),
                ShutterBlock.Position.OPEN, BlockModelGenerators.plainVariant(SHUTTER_LEFT_OPEN.create(shutter, textures, blockModelGenerators.modelOutput)));
        final Map<ShutterBlock.Position, MultiVariant> right = Map.of(
                ShutterBlock.Position.CLOSED, BlockModelGenerators.plainVariant(SHUTTER_RIGHT_CLOSED.create(shutter, textures, blockModelGenerators.modelOutput)),
                ShutterBlock.Position.OPEN, BlockModelGenerators.plainVariant(SHUTTER_RIGHT_OPEN.create(shutter, textures, blockModelGenerators.modelOutput)));

        final MultiPartGenerator generator = MultiPartGenerator.multiPart(shutter);
        for (final Direction facing : Direction.Plane.HORIZONTAL) {
            final VariantMutator rotation = switch (facing) {
                case EAST -> BlockModelGenerators.Y_ROT_90;
                case SOUTH -> BlockModelGenerators.Y_ROT_180;
                case WEST -> BlockModelGenerators.Y_ROT_270;
                default -> BlockModelGenerators.NOP;
            };
            for (final ShutterBlock.Position position : ShutterBlock.Position.values()) {
                generator.with(BlockModelGenerators.condition().term(ShutterBlock.FACING, facing).term(ShutterBlock.LEFT, position),
                        left.get(position).with(rotation));
                generator.with(BlockModelGenerators.condition().term(ShutterBlock.FACING, facing).term(ShutterBlock.RIGHT, position),
                        right.get(position).with(rotation));
            }
        }
        blockModelGenerators.blockStateOutput.accept(generator);
        blockModelGenerators.registerSimpleItemModel(shutter, inventoryModel);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerators) {

    }

    @Override
    public String getName() {
        return "ReticulaBlockModelProvider";
    }

    private static void createCuttingBoard(final BlockModelGenerators blockModelGenerators, final Block board) {
        final Identifier model = CUTTING_BOARD.create(board, TextureMapping.defaultTexture(board), blockModelGenerators.modelOutput);
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(board, BlockModelGenerators.plainVariant(model))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModelGenerators.registerSimpleItemModel(board, model);
    }

    private static void createCartographyTable(final BlockModelGenerators blockModelGenerators, final Block table, final Block bottomWood) {
        final TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(table, "_side3"))
                .put(TextureSlot.DOWN, TextureMapping.getBlockTexture(bottomWood))
                .put(TextureSlot.UP, TextureMapping.getBlockTexture(table, "_top"))
                .put(TextureSlot.NORTH, TextureMapping.getBlockTexture(table, "_side3"))
                .put(TextureSlot.EAST, TextureMapping.getBlockTexture(table, "_side3"))
                .put(TextureSlot.SOUTH, TextureMapping.getBlockTexture(table, "_side1"))
                .put(TextureSlot.WEST, TextureMapping.getBlockTexture(table, "_side2"));
        blockModelGenerators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(table,
                BlockModelGenerators.plainVariant(ModelTemplates.CUBE.create(table, mapping, blockModelGenerators.modelOutput))));
    }

    private static void createSmithingTable(final BlockModelGenerators blockModelGenerators, final Block table) {
        final TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(table, "_front"))
                .put(TextureSlot.DOWN, TextureMapping.getBlockTexture(table, "_bottom"))
                .put(TextureSlot.UP, TextureMapping.getBlockTexture(table, "_top"))
                .put(TextureSlot.NORTH, TextureMapping.getBlockTexture(table, "_front"))
                .put(TextureSlot.SOUTH, TextureMapping.getBlockTexture(table, "_front"))
                .put(TextureSlot.EAST, TextureMapping.getBlockTexture(table, "_side"))
                .put(TextureSlot.WEST, TextureMapping.getBlockTexture(table, "_side"));
        blockModelGenerators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(table,
                BlockModelGenerators.plainVariant(ModelTemplates.CUBE.create(table, mapping, blockModelGenerators.modelOutput))));
    }

    private static void createLectern(final BlockModelGenerators blockModelGenerators, final Block lectern, final Block bottomWood) {
        final TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(lectern, "_sides"))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(bottomWood))
                .put(LECTERN_BASE, TextureMapping.getBlockTexture(lectern, "_base"))
                .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(lectern, "_front"))
                .put(LECTERN_SIDES, TextureMapping.getBlockTexture(lectern, "_sides"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(lectern, "_top"));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(lectern,
                BlockModelGenerators.plainVariant(LECTERN.create(lectern, mapping, blockModelGenerators.modelOutput))).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
    }

    private static void createComposter(final BlockModelGenerators blockModelGenerators, final Block composter) {
        final TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(composter, "_side"))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(composter, "_top"))
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(composter, "_bottom"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(composter, "_side"))
                .put(TextureSlot.INSIDE, TextureMapping.getBlockTexture(composter, "_bottom"));
        final MultiPartGenerator generator = MultiPartGenerator.multiPart(composter)
                .with(BlockModelGenerators.plainVariant(COMPOSTER.create(composter, mapping, blockModelGenerators.modelOutput)));
        for (int level = 1; level <= 8; level++) {
            final String contents = level == 8 ? "_contents_ready" : "_contents" + level;
            generator.with(BlockModelGenerators.condition().term(BlockStateProperties.LEVEL_COMPOSTER, level),
                    BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(Blocks.COMPOSTER, contents)));
        }
        blockModelGenerators.blockStateOutput.accept(generator);
    }

    private static void createBarrel(final BlockModelGenerators blockModelGenerators, final Block barrel) {
        final Material openTop = TextureMapping.getBlockTexture(barrel, "_top_open");
        final MultiVariant closedModel = BlockModelGenerators.plainVariant(TexturedModel.CUBE_BOTTOM_TOP.create(barrel, blockModelGenerators.modelOutput));
        final MultiVariant openModel = BlockModelGenerators.plainVariant(TexturedModel.CUBE_BOTTOM_TOP.get(barrel)
                .updateTextures(t -> t.put(TextureSlot.TOP, openTop))
                .createWithSuffix(barrel, "_open", blockModelGenerators.modelOutput));
        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(barrel)
                .with(PropertyDispatch.initial(BlockStateProperties.OPEN).select(false, closedModel).select(true, openModel))
                .with(BlockModelGenerators.ROTATIONS_COLUMN_WITH_FACING));
    }
}
