package net.tiew.operationWild.datagen;

import net.minecraft.world.level.block.PipeBlock;
import net.tiew.operationWild.block.custom.DateClusterBlock;
import net.tiew.operationWild.block.custom.DragonFruitBlock;
import net.tiew.operationWild.block.custom.IcicleBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.SavageBerryBushBlock;
import net.tiew.operationWild.block.custom.MeatBlock;
import net.tiew.operationWild.block.custom.ReedBlock;
import net.tiew.operationWild.block.custom.AbyssalKelpBlock;
import net.tiew.operationWild.block.custom.GlowingKelpBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.function.Function;

public class OWBlockStateProvider extends BlockStateProvider {
    private static final int KELP_SHINE = 6;
    private static final int CAP_SHINE = 13;
    private static final int PETAL_SHINE = 13;
    private static final int GILL_SHINE = 14;
    private static final int ALGAE_SHINE = 10;
    private static final int MUSHROOM_SHINE = 8;
    private static final int HEART_SHINE = 11;
    private static final float POT_SOIL = 4.0F;
    private static final float POT_RIM = 6.0F;

    public OWBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, OperationWild.MOD_ID, exFileHelper);
    }


    @Override
    protected void registerStatesAndModels() {
        blockWithItem(OWBlocks.JADE_ORE);
        blockWithItem(OWBlocks.DEEPSLATE_JADE_ORE);

        blockWithItem(OWBlocks.RUBY_ORE);
        blockWithItem(OWBlocks.DEEPSLATE_RUBY_ORE);

        blockWithItem(OWBlocks.TOPAZ_ORE);
        blockWithItem(OWBlocks.DEEPSLATE_TOPAZ_ORE);
        blockWithItem(OWBlocks.STEEL_BLOCK);
        blockWithItem(OWBlocks.TEMPLE_DOOR);
        wreck(OWBlocks.SEATITAN_WRECK_TORSO.get(), "seatitan_wreck_torso", 0);
        wreck(OWBlocks.SEATITAN_WRECK_ARM.get(), "seatitan_wreck_arm", 90);
        wreck(OWBlocks.SEATITAN_WRECK_LEG.get(), "seatitan_wreck_leg", 90);
        wreck(OWBlocks.SEATITAN_WRECK_HUSK.get(), "seatitan_wreck_husk", 90);
        wreck(OWBlocks.SEABUG_WRECK_COCKPIT.get(), "seabug_wreck_cockpit", 0);
        wreck(OWBlocks.SEABUG_WRECK_HULL.get(), "seabug_wreck_hull", 0);
        wreck(OWBlocks.SEABUG_WRECK_PORTHOLE.get(), "seabug_wreck_porthole", 0);
        simpleBlockWithItem(OWBlocks.SUBMARINE_UPGRADE_TABLE.get(), models().cube("submarine_upgrade_table", modLoc("block/submarine_upgrade_table_bottom"), modLoc("block/submarine_upgrade_table_top"),
                modLoc("block/submarine_upgrade_table_front"), modLoc("block/submarine_upgrade_table_front"), modLoc("block/submarine_upgrade_table_side"), modLoc("block/submarine_upgrade_table_side"))
                .texture("particle", modLoc("block/submarine_upgrade_table_side")));
        simpleBlockWithItem(OWBlocks.CORRODED_STEEL_PLATING.get(), models().cubeAll("corroded_steel_plating", modLoc("block/corroded_steel_plating")).renderType("solid"));
        simpleBlockWithItem(OWBlocks.CORRODED_STEEL_FLOOR.get(), models().cubeAll("corroded_steel_floor", modLoc("block/corroded_steel_floor")).renderType("solid"));
        simpleBlockWithItem(OWBlocks.CORRODED_STEEL_BEAM.get(), models().cubeAll("corroded_steel_beam", modLoc("block/corroded_steel_beam")).renderType("solid"));
        simpleBlockWithItem(OWBlocks.CORRODED_STEEL_GRATE.get(), models().cubeAll("corroded_steel_grate", modLoc("block/corroded_steel_grate")).renderType("cutout"));
        simpleBlockWithItem(OWBlocks.CORRODED_STEEL_LAMP.get(), models().cubeAll("corroded_steel_lamp", modLoc("block/corroded_steel_lamp")).renderType("solid"));
        stairsBlock((net.minecraft.world.level.block.StairBlock) OWBlocks.CORRODED_STEEL_FLOOR_STAIRS.get(), modLoc("block/corroded_steel_floor"));
        simpleBlockWithItem(OWBlocks.PATINATED_STEEL_PLATING.get(), models().cubeAll("patinated_steel_plating", modLoc("block/patinated_steel_plating")).renderType("solid"));
        simpleBlockWithItem(OWBlocks.PATINATED_STEEL_FLOOR.get(), models().cubeAll("patinated_steel_floor", modLoc("block/patinated_steel_floor")).renderType("solid"));
        simpleBlockWithItem(OWBlocks.PATINATED_STEEL_BEAM.get(), models().cubeAll("patinated_steel_beam", modLoc("block/patinated_steel_beam")).renderType("solid"));
        simpleBlockWithItem(OWBlocks.PATINATED_STEEL_GRATE.get(), models().cubeAll("patinated_steel_grate", modLoc("block/patinated_steel_grate")).renderType("cutout"));
        simpleBlockWithItem(OWBlocks.PATINATED_STEEL_LAMP.get(), models().cubeAll("patinated_steel_lamp", modLoc("block/patinated_steel_lamp")).renderType("solid"));
        stairsBlock((net.minecraft.world.level.block.StairBlock) OWBlocks.PATINATED_STEEL_FLOOR_STAIRS.get(), modLoc("block/patinated_steel_floor"));
        itemModels().withExistingParent("corroded_steel_floor_stairs", modLoc("block/corroded_steel_floor_stairs"));
        itemModels().withExistingParent("patinated_steel_floor_stairs", modLoc("block/patinated_steel_floor_stairs"));
        blockWithItem(OWBlocks.FIRN);
        ModelFile icicleBody = models().cross("icicle", modLoc("block/icicle")).renderType("cutout");
        ModelFile icicleTip = models().cross("icicle_tip", modLoc("block/icicle_tip")).renderType("cutout");
        getVariantBuilder(OWBlocks.ICICLE.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(IcicleBlock.TIP) ? icicleTip : icicleBody).build());
        itemModels().withExistingParent("icicle", "item/generated").texture("layer0", modLoc("block/icicle_tip"));
        glowingFrost();
        blockWithItem(OWBlocks.DEPLETED_OIL_DEPOSIT);
        oilDeposit();
        tallAbyssalPlants();
        mist("toxic_mist", OWBlocks.TOXIC_MIST.get());
        mist("midnight_vapor", OWBlocks.MIDNIGHT_VAPOR.get());
        midnightAbyss();
        incandescentAbyss();

        ModelFile reedBottom = models().cross("reed_bottom", modLoc("block/reed_bottom")).renderType("cutout");
        ModelFile reedTop = models().cross("reed_top", modLoc("block/reed_top")).renderType("cutout");
        getVariantBuilder(OWBlocks.REED.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? reedTop : reedBottom).build(), ReedBlock.WATERLOGGED);
        simpleBlockWithItem(OWBlocks.LAVENDER.get(), models().cross(blockTexture(OWBlocks.LAVENDER.get()).getPath(), blockTexture(OWBlocks.LAVENDER.get())).renderType("cutout"));
        simpleBlockWithItem(OWBlocks.CAMELLIA.get(), models().cross(blockTexture(OWBlocks.CAMELLIA.get()).getPath(), blockTexture(OWBlocks.CAMELLIA.get())).renderType("cutout"));
        simpleBlockWithItem(OWBlocks.POTTED_LAVENDER.get(), models().singleTexture("potted_lavender", ResourceLocation.fromNamespaceAndPath("minecraft", "flower_pot_cross"), "plant", blockTexture(OWBlocks.LAVENDER.get())).renderType("cutout"));
        simpleBlockWithItem(OWBlocks.POTTED_CAMELLIA.get(), models().singleTexture("potted_camellia", ResourceLocation.fromNamespaceAndPath("minecraft", "flower_pot_cross"), "plant", blockTexture(OWBlocks.CAMELLIA.get())).renderType("cutout"));

        glowingKelp();
        abyssalPlants();
        algae("red", OWBlocks.RED_ALGAE.get(), OWBlocks.TALL_RED_ALGAE.get());
        algae("purple", OWBlocks.PURPLE_ALGAE.get(), OWBlocks.TALL_PURPLE_ALGAE.get());
        pottedSeaPlants();

        makeBush(((SavageBerryBushBlock) OWBlocks.SAVAGE_BERRY_BUSH.get()), "savage_berry_bush_stage", "savage_berry_bush_stage");
        makeBush(((SavageBerryBushBlock) OWBlocks.ALPINE_BERRY_BUSH.get()), "alpine_berry_bush_stage", "alpine_berry_bush_stage");

        blockWithItem(OWBlocks.MARKED_MUD);
        simpleBlockWithItem(OWBlocks.SUBMARINE_SHIPYARD.get(), models().cube("submarine_shipyard", modLoc("block/steel_block"), modLoc("block/submarine_shipyard_top"),
                modLoc("block/submarine_shipyard_front"), modLoc("block/submarine_shipyard_front"), modLoc("block/submarine_shipyard_side"), modLoc("block/submarine_shipyard_side"))
                .texture("particle", modLoc("block/submarine_shipyard_side")));
        simpleBlockWithItem(OWBlocks.DNA_ANALYSER.get(), models().cube("dna_analyser", modLoc("block/dna_analyser_bottom"), modLoc("block/dna_analyser_top"),
                modLoc("block/dna_analyser_front"), modLoc("block/dna_analyser_front"), modLoc("block/dna_analyser_side"), modLoc("block/dna_analyser_side"))
                .texture("particle", modLoc("block/dna_analyser_front")));
        blockWithItem(OWBlocks.IVORY_BLOCK);
        blockWithItem(OWBlocks.SMOOTH_IVORY);
        blockWithItem(OWBlocks.IVORY_BRICKS);
        blockWithItem(OWBlocks.CHISELED_IVORY_BLOCK);
        simpleBlockWithItem(OWBlocks.IVORY_FRIEZE.get(), models().cubeColumn("ivory_frieze", modLoc("block/ivory_frieze"), modLoc("block/ivory_frieze_top")));
        axisBlock(OWBlocks.IVORY_PILLAR.get(), modLoc("block/ivory_pillar"), modLoc("block/ivory_pillar_top"));
        stairsBlock(OWBlocks.SMOOTH_IVORY_STAIRS.get(), blockTexture(OWBlocks.SMOOTH_IVORY.get()));
        slabBlock(OWBlocks.SMOOTH_IVORY_SLAB.get(), blockTexture(OWBlocks.SMOOTH_IVORY.get()), blockTexture(OWBlocks.SMOOTH_IVORY.get()));
        stairsBlock(OWBlocks.IVORY_BRICK_STAIRS.get(), blockTexture(OWBlocks.IVORY_BRICKS.get()));
        slabBlock(OWBlocks.IVORY_BRICK_SLAB.get(), blockTexture(OWBlocks.IVORY_BRICKS.get()), blockTexture(OWBlocks.IVORY_BRICKS.get()));
        blockItem(OWBlocks.IVORY_PILLAR);
        blockItem(OWBlocks.SMOOTH_IVORY_STAIRS);
        blockItem(OWBlocks.SMOOTH_IVORY_SLAB);
        blockItem(OWBlocks.IVORY_BRICK_STAIRS);
        blockItem(OWBlocks.IVORY_BRICK_SLAB);
        blockWithItem(OWBlocks.TEMPLE_BRICKS);
        blockWithItem(OWBlocks.MOSSY_TEMPLE_BRICKS);
        blockWithItem(OWBlocks.CRACKED_TEMPLE_BRICKS);
        blockWithItem(OWBlocks.CHISELED_TEMPLE_BRICKS);
        blockWithItem(OWBlocks.TEMPLE_BLOCK);
        masonry(OWBlocks.TEMPLE_BRICKS, OWBlocks.TEMPLE_BRICK_STAIRS, OWBlocks.TEMPLE_BRICK_SLAB, OWBlocks.TEMPLE_BRICK_WALL);
        masonry(OWBlocks.MOSSY_TEMPLE_BRICKS, OWBlocks.MOSSY_TEMPLE_BRICK_STAIRS, OWBlocks.MOSSY_TEMPLE_BRICK_SLAB, OWBlocks.MOSSY_TEMPLE_BRICK_WALL);
        meatBlock(OWBlocks.MEAT_BLOCK);
        meatBlock(OWBlocks.COOKED_MEAT_BLOCK);
        dragonFruit();




        logBlock((RotatedPillarBlock) OWBlocks.REDWOOD_LOG.get());
        axisBlock(((RotatedPillarBlock) OWBlocks.REDWOOD_WOOD.get()), blockTexture(OWBlocks.REDWOOD_LOG.get()), blockTexture(OWBlocks.REDWOOD_LOG.get()));
        axisBlock(((RotatedPillarBlock) OWBlocks.STRIPPED_REDWOOD_LOG.get()), blockTexture(OWBlocks.STRIPPED_REDWOOD_LOG.get()), ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "block/stripped_redwood_log_top"));
        axisBlock(((RotatedPillarBlock) OWBlocks.STRIPPED_REDWOOD_WOOD.get()), blockTexture(OWBlocks.STRIPPED_REDWOOD_LOG.get()), blockTexture(OWBlocks.STRIPPED_REDWOOD_LOG.get()));
        blockWithItem(OWBlocks.REDWOOD_PLANKS);
        saplingBlock(OWBlocks.REDWOOD_SAPLING);
        simpleBlock(OWBlocks.POTTED_REDWOOD_SAPLING.get(), models().singleTexture("potted_redwood_sapling", mcLoc("flower_pot_cross"), "plant", blockTexture(OWBlocks.REDWOOD_SAPLING.get())).renderType("cutout"));
        leavesBlock(OWBlocks.REDWOOD_LEAVES);
        stairsBlock(OWBlocks.REDWOOD_STAIRS.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        slabBlock(OWBlocks.REDWOOD_SLAB.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        buttonBlock(OWBlocks.REDWOOD_BUTTON.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        pressurePlateBlock(OWBlocks.REDWOOD_PRESSURE_PLATE.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        fenceBlock(OWBlocks.REDWOOD_FENCE.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        fenceGateBlock(OWBlocks.REDWOOD_FENCE_GATE.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        doorBlockWithRenderType(OWBlocks.REDWOOD_DOOR.get(), modLoc("block/redwood_door_bottom"), modLoc("block/redwood_door_top"), "cutout");
        trapdoorBlockWithRenderType(OWBlocks.REDWOOD_TRAPDOOR.get(), modLoc("block/redwood_trapdoor"), true, "cutout");
        signBlock(OWBlocks.REDWOOD_SIGN.get(), OWBlocks.REDWOOD_WALL_SIGN.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        ModelFile redwoodHangingSign = models().sign("redwood_hanging_sign", blockTexture(OWBlocks.STRIPPED_REDWOOD_LOG.get()));
        simpleBlock(OWBlocks.REDWOOD_HANGING_SIGN.get(), redwoodHangingSign);
        simpleBlock(OWBlocks.REDWOOD_WALL_HANGING_SIGN.get(), redwoodHangingSign);

        blockItem(OWBlocks.REDWOOD_LOG);
        blockItem(OWBlocks.REDWOOD_WOOD);
        blockItem(OWBlocks.STRIPPED_REDWOOD_LOG);
        blockItem(OWBlocks.STRIPPED_REDWOOD_WOOD);
        blockItem(OWBlocks.REDWOOD_STAIRS);
        blockItem(OWBlocks.REDWOOD_SLAB);
        blockItem(OWBlocks.REDWOOD_PRESSURE_PLATE);
        blockItem(OWBlocks.REDWOOD_FENCE_GATE);
        blockItem(OWBlocks.REDWOOD_TRAPDOOR, "_bottom");

        ebonyBlocks();
        cypressBlocks();
        baobabBlocks();
        pineBlocks();
        larchBlocks();
        palmBlocks();
        willowBlocks();
    }

    private void dragonFruit() {
        ModelFile whole = models().getExistingFile(modLoc("block/dragon_fruit"));
        ModelFile half = models().getExistingFile(modLoc("block/dragon_fruit_half"));
        getVariantBuilder(OWBlocks.DRAGON_FRUIT.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(DragonFruitBlock.HALVED) ? half : whole)
                .rotationY((int) state.getValue(DragonFruitBlock.FACING).toYRot())
                .build());
    }

    private void meatBlock(DeferredBlock<Block> block) {
        String name = block.getId().getPath();
        ResourceLocation side = modLoc("block/" + name + "_side");
        ModelFile[] slices = new ModelFile[MeatBlock.MAX_BITES + 1];
        for (int bites = 0; bites < slices.length; bites++) {
            int start = bites * MeatBlock.SLICE;
            BlockModelBuilder model = models().withExistingParent(bites == 0 ? name : name + "_slice" + bites, mcLoc("block/block"))
                    .texture("particle", side).texture("side", side).texture("end", modLoc("block/" + name + "_end"));
            model.element().from(0, 0, start).to(16, 16, 16).allFaces((face, builder) -> {
                switch (face) {
                    case NORTH, SOUTH -> builder.texture("#end").uvs(0, 0, 16, 16);
                    case EAST -> builder.texture("#side").uvs(0, 0, 16 - start, 16);
                    case WEST -> builder.texture("#side").uvs(start, 0, 16, 16);
                    default -> builder.texture("#side").uvs(start, 0, 16, 16).rotation(ModelBuilder.FaceRotation.CLOCKWISE_90);
                }
                if (face != Direction.NORTH || start == 0) builder.cullface(face);
            }).end();
            slices[bites] = model;
        }
        getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(slices[state.getValue(MeatBlock.BITES)])
                .rotationY(((int) state.getValue(MeatBlock.FACING).toYRot() + 180) % 360)
                .build());
        simpleBlockItem(block.get(), slices[0]);
    }

    private void ebonyBlocks() {
        ResourceLocation planks = blockTexture(OWBlocks.EBONY_PLANKS.get());
        ResourceLocation strippedLog = blockTexture(OWBlocks.STRIPPED_EBONY_LOG.get());

        logBlock((RotatedPillarBlock) OWBlocks.EBONY_LOG.get());
        axisBlock((RotatedPillarBlock) OWBlocks.EBONY_WOOD.get(), blockTexture(OWBlocks.EBONY_LOG.get()), blockTexture(OWBlocks.EBONY_LOG.get()));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_EBONY_LOG.get(), strippedLog, modLoc("block/stripped_ebony_log_top"));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_EBONY_WOOD.get(), strippedLog, strippedLog);
        blockWithItem(OWBlocks.EBONY_PLANKS);
        saplingBlock(OWBlocks.EBONY_SAPLING);
        simpleBlock(OWBlocks.POTTED_EBONY_SAPLING.get(), models().singleTexture("potted_ebony_sapling", mcLoc("flower_pot_cross"), "plant", blockTexture(OWBlocks.EBONY_SAPLING.get())).renderType("cutout"));
        leavesBlock(OWBlocks.EBONY_LEAVES);
        stairsBlock(OWBlocks.EBONY_STAIRS.get(), planks);
        slabBlock(OWBlocks.EBONY_SLAB.get(), planks, planks);
        buttonBlock(OWBlocks.EBONY_BUTTON.get(), planks);
        pressurePlateBlock(OWBlocks.EBONY_PRESSURE_PLATE.get(), planks);
        fenceBlock(OWBlocks.EBONY_FENCE.get(), planks);
        fenceGateBlock(OWBlocks.EBONY_FENCE_GATE.get(), planks);
        doorBlockWithRenderType(OWBlocks.EBONY_DOOR.get(), modLoc("block/ebony_door_bottom"), modLoc("block/ebony_door_top"), "cutout");
        trapdoorBlockWithRenderType(OWBlocks.EBONY_TRAPDOOR.get(), modLoc("block/ebony_trapdoor"), true, "cutout");
        signBlock(OWBlocks.EBONY_SIGN.get(), OWBlocks.EBONY_WALL_SIGN.get(), planks);
        ModelFile hangingSign = models().sign("ebony_hanging_sign", strippedLog);
        simpleBlock(OWBlocks.EBONY_HANGING_SIGN.get(), hangingSign);
        simpleBlock(OWBlocks.EBONY_WALL_HANGING_SIGN.get(), hangingSign);

        blockItem(OWBlocks.EBONY_LOG);
        blockItem(OWBlocks.EBONY_WOOD);
        blockItem(OWBlocks.STRIPPED_EBONY_LOG);
        blockItem(OWBlocks.STRIPPED_EBONY_WOOD);
        blockItem(OWBlocks.EBONY_STAIRS);
        blockItem(OWBlocks.EBONY_SLAB);
        blockItem(OWBlocks.EBONY_PRESSURE_PLATE);
        blockItem(OWBlocks.EBONY_FENCE_GATE);
        blockItem(OWBlocks.EBONY_TRAPDOOR, "_bottom");
    }

    private void cypressBlocks() {
        ResourceLocation planks = blockTexture(OWBlocks.CYPRESS_PLANKS.get());
        ResourceLocation strippedLog = blockTexture(OWBlocks.STRIPPED_CYPRESS_LOG.get());

        logBlock((RotatedPillarBlock) OWBlocks.CYPRESS_LOG.get());
        axisBlock((RotatedPillarBlock) OWBlocks.CYPRESS_WOOD.get(), blockTexture(OWBlocks.CYPRESS_LOG.get()), blockTexture(OWBlocks.CYPRESS_LOG.get()));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_CYPRESS_LOG.get(), strippedLog, modLoc("block/stripped_cypress_log_top"));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_CYPRESS_WOOD.get(), strippedLog, strippedLog);
        blockWithItem(OWBlocks.CYPRESS_PLANKS);
        saplingBlock(OWBlocks.CYPRESS_SAPLING);
        simpleBlock(OWBlocks.POTTED_CYPRESS_SAPLING.get(), models().singleTexture("potted_cypress_sapling", mcLoc("flower_pot_cross"), "plant", blockTexture(OWBlocks.CYPRESS_SAPLING.get())).renderType("cutout"));
        leavesBlock(OWBlocks.CYPRESS_LEAVES);
        stairsBlock(OWBlocks.CYPRESS_STAIRS.get(), planks);
        slabBlock(OWBlocks.CYPRESS_SLAB.get(), planks, planks);
        buttonBlock(OWBlocks.CYPRESS_BUTTON.get(), planks);
        pressurePlateBlock(OWBlocks.CYPRESS_PRESSURE_PLATE.get(), planks);
        fenceBlock(OWBlocks.CYPRESS_FENCE.get(), planks);
        fenceGateBlock(OWBlocks.CYPRESS_FENCE_GATE.get(), planks);
        doorBlockWithRenderType(OWBlocks.CYPRESS_DOOR.get(), modLoc("block/cypress_door_bottom"), modLoc("block/cypress_door_top"), "cutout");
        trapdoorBlockWithRenderType(OWBlocks.CYPRESS_TRAPDOOR.get(), modLoc("block/cypress_trapdoor"), true, "cutout");
        signBlock(OWBlocks.CYPRESS_SIGN.get(), OWBlocks.CYPRESS_WALL_SIGN.get(), planks);
        ModelFile hangingSign = models().sign("cypress_hanging_sign", strippedLog);
        simpleBlock(OWBlocks.CYPRESS_HANGING_SIGN.get(), hangingSign);
        simpleBlock(OWBlocks.CYPRESS_WALL_HANGING_SIGN.get(), hangingSign);

        blockItem(OWBlocks.CYPRESS_LOG);
        blockItem(OWBlocks.CYPRESS_WOOD);
        blockItem(OWBlocks.STRIPPED_CYPRESS_LOG);
        blockItem(OWBlocks.STRIPPED_CYPRESS_WOOD);
        blockItem(OWBlocks.CYPRESS_STAIRS);
        blockItem(OWBlocks.CYPRESS_SLAB);
        blockItem(OWBlocks.CYPRESS_PRESSURE_PLATE);
        blockItem(OWBlocks.CYPRESS_FENCE_GATE);
        blockItem(OWBlocks.CYPRESS_TRAPDOOR, "_bottom");
    }

    private void baobabBlocks() {
        ResourceLocation planks = blockTexture(OWBlocks.BAOBAB_PLANKS.get());
        ResourceLocation strippedLog = blockTexture(OWBlocks.STRIPPED_BAOBAB_LOG.get());

        logBlock((RotatedPillarBlock) OWBlocks.BAOBAB_LOG.get());
        axisBlock((RotatedPillarBlock) OWBlocks.BAOBAB_WOOD.get(), blockTexture(OWBlocks.BAOBAB_LOG.get()), blockTexture(OWBlocks.BAOBAB_LOG.get()));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_BAOBAB_LOG.get(), strippedLog, modLoc("block/stripped_baobab_log_top"));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_BAOBAB_WOOD.get(), strippedLog, strippedLog);
        blockWithItem(OWBlocks.BAOBAB_PLANKS);
        saplingBlock(OWBlocks.BAOBAB_SAPLING);
        simpleBlock(OWBlocks.POTTED_BAOBAB_SAPLING.get(), models().singleTexture("potted_baobab_sapling", mcLoc("flower_pot_cross"), "plant", blockTexture(OWBlocks.BAOBAB_SAPLING.get())).renderType("cutout"));
        leavesBlock(OWBlocks.BAOBAB_LEAVES);
        stairsBlock(OWBlocks.BAOBAB_STAIRS.get(), planks);
        slabBlock(OWBlocks.BAOBAB_SLAB.get(), planks, planks);
        buttonBlock(OWBlocks.BAOBAB_BUTTON.get(), planks);
        pressurePlateBlock(OWBlocks.BAOBAB_PRESSURE_PLATE.get(), planks);
        fenceBlock(OWBlocks.BAOBAB_FENCE.get(), planks);
        fenceGateBlock(OWBlocks.BAOBAB_FENCE_GATE.get(), planks);
        doorBlockWithRenderType(OWBlocks.BAOBAB_DOOR.get(), modLoc("block/baobab_door_bottom"), modLoc("block/baobab_door_top"), "cutout");
        trapdoorBlockWithRenderType(OWBlocks.BAOBAB_TRAPDOOR.get(), modLoc("block/baobab_trapdoor"), true, "cutout");
        signBlock(OWBlocks.BAOBAB_SIGN.get(), OWBlocks.BAOBAB_WALL_SIGN.get(), planks);
        ModelFile hangingSign = models().sign("baobab_hanging_sign", strippedLog);
        simpleBlock(OWBlocks.BAOBAB_HANGING_SIGN.get(), hangingSign);
        simpleBlock(OWBlocks.BAOBAB_WALL_HANGING_SIGN.get(), hangingSign);

        blockItem(OWBlocks.BAOBAB_LOG);
        blockItem(OWBlocks.BAOBAB_WOOD);
        blockItem(OWBlocks.STRIPPED_BAOBAB_LOG);
        blockItem(OWBlocks.STRIPPED_BAOBAB_WOOD);
        blockItem(OWBlocks.BAOBAB_STAIRS);
        blockItem(OWBlocks.BAOBAB_SLAB);
        blockItem(OWBlocks.BAOBAB_PRESSURE_PLATE);
        blockItem(OWBlocks.BAOBAB_FENCE_GATE);
        blockItem(OWBlocks.BAOBAB_TRAPDOOR, "_bottom");
    }

    private void pineBlocks() {
        ResourceLocation planks = blockTexture(OWBlocks.PINE_PLANKS.get());
        ResourceLocation strippedLog = blockTexture(OWBlocks.STRIPPED_PINE_LOG.get());

        logBlock((RotatedPillarBlock) OWBlocks.PINE_LOG.get());
        axisBlock((RotatedPillarBlock) OWBlocks.PINE_WOOD.get(), blockTexture(OWBlocks.PINE_LOG.get()), blockTexture(OWBlocks.PINE_LOG.get()));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_PINE_LOG.get(), strippedLog, modLoc("block/stripped_pine_log_top"));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_PINE_WOOD.get(), strippedLog, strippedLog);
        blockWithItem(OWBlocks.PINE_PLANKS);
        saplingBlock(OWBlocks.PINE_SAPLING);
        simpleBlock(OWBlocks.POTTED_PINE_SAPLING.get(), models().singleTexture("potted_pine_sapling", mcLoc("flower_pot_cross"), "plant", blockTexture(OWBlocks.PINE_SAPLING.get())).renderType("cutout"));
        leavesBlock(OWBlocks.PINE_LEAVES);
        stairsBlock(OWBlocks.PINE_STAIRS.get(), planks);
        slabBlock(OWBlocks.PINE_SLAB.get(), planks, planks);
        buttonBlock(OWBlocks.PINE_BUTTON.get(), planks);
        pressurePlateBlock(OWBlocks.PINE_PRESSURE_PLATE.get(), planks);
        fenceBlock(OWBlocks.PINE_FENCE.get(), planks);
        fenceGateBlock(OWBlocks.PINE_FENCE_GATE.get(), planks);
        doorBlockWithRenderType(OWBlocks.PINE_DOOR.get(), modLoc("block/pine_door_bottom"), modLoc("block/pine_door_top"), "cutout");
        trapdoorBlockWithRenderType(OWBlocks.PINE_TRAPDOOR.get(), modLoc("block/pine_trapdoor"), true, "cutout");
        signBlock(OWBlocks.PINE_SIGN.get(), OWBlocks.PINE_WALL_SIGN.get(), planks);
        ModelFile hangingSign = models().sign("pine_hanging_sign", strippedLog);
        simpleBlock(OWBlocks.PINE_HANGING_SIGN.get(), hangingSign);
        simpleBlock(OWBlocks.PINE_WALL_HANGING_SIGN.get(), hangingSign);

        blockItem(OWBlocks.PINE_LOG);
        blockItem(OWBlocks.PINE_WOOD);
        blockItem(OWBlocks.STRIPPED_PINE_LOG);
        blockItem(OWBlocks.STRIPPED_PINE_WOOD);
        blockItem(OWBlocks.PINE_STAIRS);
        blockItem(OWBlocks.PINE_SLAB);
        blockItem(OWBlocks.PINE_PRESSURE_PLATE);
        blockItem(OWBlocks.PINE_FENCE_GATE);
        blockItem(OWBlocks.PINE_TRAPDOOR, "_bottom");
    }

    private void larchBlocks() {
        ResourceLocation planks = blockTexture(OWBlocks.LARCH_PLANKS.get());
        ResourceLocation strippedLog = blockTexture(OWBlocks.STRIPPED_LARCH_LOG.get());

        logBlock((RotatedPillarBlock) OWBlocks.LARCH_LOG.get());
        axisBlock((RotatedPillarBlock) OWBlocks.LARCH_WOOD.get(), blockTexture(OWBlocks.LARCH_LOG.get()), blockTexture(OWBlocks.LARCH_LOG.get()));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_LARCH_LOG.get(), strippedLog, modLoc("block/stripped_larch_log_top"));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_LARCH_WOOD.get(), strippedLog, strippedLog);
        blockWithItem(OWBlocks.LARCH_PLANKS);
        saplingBlock(OWBlocks.LARCH_SAPLING);
        simpleBlock(OWBlocks.POTTED_LARCH_SAPLING.get(), models().singleTexture("potted_larch_sapling", mcLoc("flower_pot_cross"), "plant", blockTexture(OWBlocks.LARCH_SAPLING.get())).renderType("cutout"));
        leavesBlock(OWBlocks.LARCH_LEAVES);
        stairsBlock(OWBlocks.LARCH_STAIRS.get(), planks);
        slabBlock(OWBlocks.LARCH_SLAB.get(), planks, planks);
        buttonBlock(OWBlocks.LARCH_BUTTON.get(), planks);
        pressurePlateBlock(OWBlocks.LARCH_PRESSURE_PLATE.get(), planks);
        fenceBlock(OWBlocks.LARCH_FENCE.get(), planks);
        fenceGateBlock(OWBlocks.LARCH_FENCE_GATE.get(), planks);
        doorBlockWithRenderType(OWBlocks.LARCH_DOOR.get(), modLoc("block/larch_door_bottom"), modLoc("block/larch_door_top"), "cutout");
        trapdoorBlockWithRenderType(OWBlocks.LARCH_TRAPDOOR.get(), modLoc("block/larch_trapdoor"), true, "cutout");
        signBlock(OWBlocks.LARCH_SIGN.get(), OWBlocks.LARCH_WALL_SIGN.get(), planks);
        ModelFile hangingSign = models().sign("larch_hanging_sign", strippedLog);
        simpleBlock(OWBlocks.LARCH_HANGING_SIGN.get(), hangingSign);
        simpleBlock(OWBlocks.LARCH_WALL_HANGING_SIGN.get(), hangingSign);

        blockItem(OWBlocks.LARCH_LOG);
        blockItem(OWBlocks.LARCH_WOOD);
        blockItem(OWBlocks.STRIPPED_LARCH_LOG);
        blockItem(OWBlocks.STRIPPED_LARCH_WOOD);
        blockItem(OWBlocks.LARCH_STAIRS);
        blockItem(OWBlocks.LARCH_SLAB);
        blockItem(OWBlocks.LARCH_PRESSURE_PLATE);
        blockItem(OWBlocks.LARCH_FENCE_GATE);
        blockItem(OWBlocks.LARCH_TRAPDOOR, "_bottom");
    }

    private void palmBlocks() {
        ResourceLocation planks = blockTexture(OWBlocks.PALM_PLANKS.get());
        ResourceLocation strippedLog = blockTexture(OWBlocks.STRIPPED_PALM_LOG.get());

        logBlock((RotatedPillarBlock) OWBlocks.PALM_LOG.get());
        axisBlock((RotatedPillarBlock) OWBlocks.PALM_WOOD.get(), blockTexture(OWBlocks.PALM_LOG.get()), blockTexture(OWBlocks.PALM_LOG.get()));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_PALM_LOG.get(), strippedLog, modLoc("block/stripped_palm_log_top"));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_PALM_WOOD.get(), strippedLog, strippedLog);
        blockWithItem(OWBlocks.PALM_PLANKS);
        saplingBlock(OWBlocks.PALM_SAPLING);
        simpleBlock(OWBlocks.POTTED_PALM_SAPLING.get(), models().singleTexture("potted_palm_sapling", mcLoc("flower_pot_cross"), "plant", blockTexture(OWBlocks.PALM_SAPLING.get())).renderType("cutout"));
        leavesBlock(OWBlocks.PALM_LEAVES);
        stairsBlock(OWBlocks.PALM_STAIRS.get(), planks);
        slabBlock(OWBlocks.PALM_SLAB.get(), planks, planks);
        buttonBlock(OWBlocks.PALM_BUTTON.get(), planks);
        pressurePlateBlock(OWBlocks.PALM_PRESSURE_PLATE.get(), planks);
        fenceBlock(OWBlocks.PALM_FENCE.get(), planks);
        fenceGateBlock(OWBlocks.PALM_FENCE_GATE.get(), planks);
        doorBlockWithRenderType(OWBlocks.PALM_DOOR.get(), modLoc("block/palm_door_bottom"), modLoc("block/palm_door_top"), "cutout");
        trapdoorBlockWithRenderType(OWBlocks.PALM_TRAPDOOR.get(), modLoc("block/palm_trapdoor"), true, "cutout");
        signBlock(OWBlocks.PALM_SIGN.get(), OWBlocks.PALM_WALL_SIGN.get(), planks);
        ModelFile hangingSign = models().sign("palm_hanging_sign", strippedLog);
        simpleBlock(OWBlocks.PALM_HANGING_SIGN.get(), hangingSign);
        simpleBlock(OWBlocks.PALM_WALL_HANGING_SIGN.get(), hangingSign);

        blockItem(OWBlocks.PALM_LOG);
        blockItem(OWBlocks.PALM_WOOD);
        blockItem(OWBlocks.STRIPPED_PALM_LOG);
        blockItem(OWBlocks.STRIPPED_PALM_WOOD);
        blockItem(OWBlocks.PALM_STAIRS);
        blockItem(OWBlocks.PALM_SLAB);
        blockItem(OWBlocks.PALM_PRESSURE_PLATE);
        blockItem(OWBlocks.PALM_FENCE_GATE);
        blockItem(OWBlocks.PALM_TRAPDOOR, "_bottom");
        getVariantBuilder(OWBlocks.DATE_CLUSTER.get()).forAllStates(state -> {
            int age = state.getValue(DateClusterBlock.AGE);
            return ConfiguredModel.builder().modelFile(models().cross("date_cluster_stage" + age, modLoc("block/date_cluster_stage" + age)).renderType("cutout")).build();
        });
    }

    private void willowBlocks() {
        ResourceLocation planks = blockTexture(OWBlocks.WILLOW_PLANKS.get());
        ResourceLocation strippedLog = blockTexture(OWBlocks.STRIPPED_WILLOW_LOG.get());

        logBlock((RotatedPillarBlock) OWBlocks.WILLOW_LOG.get());
        axisBlock((RotatedPillarBlock) OWBlocks.WILLOW_WOOD.get(), blockTexture(OWBlocks.WILLOW_LOG.get()), blockTexture(OWBlocks.WILLOW_LOG.get()));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_WILLOW_LOG.get(), strippedLog, modLoc("block/stripped_willow_log_top"));
        axisBlock((RotatedPillarBlock) OWBlocks.STRIPPED_WILLOW_WOOD.get(), strippedLog, strippedLog);
        blockWithItem(OWBlocks.WILLOW_PLANKS);
        saplingBlock(OWBlocks.WILLOW_SAPLING);
        simpleBlock(OWBlocks.POTTED_WILLOW_SAPLING.get(), models().singleTexture("potted_willow_sapling", mcLoc("flower_pot_cross"), "plant", blockTexture(OWBlocks.WILLOW_SAPLING.get())).renderType("cutout"));
        leavesBlock(OWBlocks.WILLOW_LEAVES);
        stairsBlock(OWBlocks.WILLOW_STAIRS.get(), planks);
        slabBlock(OWBlocks.WILLOW_SLAB.get(), planks, planks);
        buttonBlock(OWBlocks.WILLOW_BUTTON.get(), planks);
        pressurePlateBlock(OWBlocks.WILLOW_PRESSURE_PLATE.get(), planks);
        fenceBlock(OWBlocks.WILLOW_FENCE.get(), planks);
        fenceGateBlock(OWBlocks.WILLOW_FENCE_GATE.get(), planks);
        doorBlockWithRenderType(OWBlocks.WILLOW_DOOR.get(), modLoc("block/willow_door_bottom"), modLoc("block/willow_door_top"), "cutout");
        trapdoorBlockWithRenderType(OWBlocks.WILLOW_TRAPDOOR.get(), modLoc("block/willow_trapdoor"), true, "cutout");
        signBlock(OWBlocks.WILLOW_SIGN.get(), OWBlocks.WILLOW_WALL_SIGN.get(), planks);
        ModelFile hangingSign = models().sign("willow_hanging_sign", strippedLog);
        simpleBlock(OWBlocks.WILLOW_HANGING_SIGN.get(), hangingSign);
        simpleBlock(OWBlocks.WILLOW_WALL_HANGING_SIGN.get(), hangingSign);

        blockItem(OWBlocks.WILLOW_LOG);
        blockItem(OWBlocks.WILLOW_WOOD);
        blockItem(OWBlocks.STRIPPED_WILLOW_LOG);
        blockItem(OWBlocks.STRIPPED_WILLOW_WOOD);
        blockItem(OWBlocks.WILLOW_STAIRS);
        blockItem(OWBlocks.WILLOW_SLAB);
        blockItem(OWBlocks.WILLOW_PRESSURE_PLATE);
        blockItem(OWBlocks.WILLOW_FENCE_GATE);
        blockItem(OWBlocks.WILLOW_TRAPDOOR, "_bottom");
    }


    private void algae(String color, Block small, Block tall) {
        simpleBlock(small, algaeModel(color + "_algae"));
        ModelFile bottom = algaeModel("tall_" + color + "_algae_bottom");
        ModelFile top = algaeModel("tall_" + color + "_algae_top");
        getVariantBuilder(tall).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(net.minecraft.world.level.block.TallSeagrassBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER ? bottom : top).build());
    }

    private ModelFile algaeModel(String name) {
        return models().singleTexture(name, mcLoc("block/template_seagrass"), "texture", modLoc("block/" + name)).renderType("cutout");
    }

    private void pottedSeaPlants() {
        pottedCross(OWBlocks.POTTED_ABYSSAL_ALGAE, "abyssal_algae", 12.0F, 5.0F, KELP_SHINE, 0);
        pottedCross(OWBlocks.POTTED_ABYSSAL_FERN, "abyssal_fern", 13.0F, POT_SOIL, KELP_SHINE, 0);
        BlockModelBuilder flower = pottedCross(OWBlocks.POTTED_ABYSSAL_FLOWER, "abyssal_flower", 13.0F, POT_SOIL, KELP_SHINE, 0).texture("heart", modLoc("block/abyssal_flower_heart"));
        scaledCross(flower, "#heart", 13.0F, POT_SOIL, 13.0F, HEART_SHINE, -1);
        pottedCross(OWBlocks.POTTED_ABYSSAL_MUSHROOM, "abyssal_mushroom", 13.0F, POT_SOIL, MUSHROOM_SHINE, 0);
        pottedCross(OWBlocks.POTTED_RED_ALGAE, "red_algae", 10.0F, POT_RIM, 0, -1);
        pottedCross(OWBlocks.POTTED_PURPLE_ALGAE, "purple_algae", 10.0F, POT_RIM, 0, -1);
        pottedCross(OWBlocks.POTTED_BLAZING_CORAL, "blazing_coral", 13.0F, POT_SOIL, EMBER_SHINE, -1);
        pottedCross(OWBlocks.POTTED_SULFUR_SPONGE, "sulfur_sponge", 10.0F, POT_RIM, WORM_SHINE, -1);
        pottedCross(OWBlocks.POTTED_MIDNIGHT_ANEMONE, "midnight_anemone", 11.0F, POT_SOIL, CAP_SHINE, 0);
        pottedCross(OWBlocks.POTTED_MIDNIGHT_FLOWER, "midnight_flower", 13.0F, POT_SOIL, PETAL_SHINE, 0);
        pottedKelp(OWBlocks.POTTED_ABYSSAL_KELP, false);
        pottedKelp(OWBlocks.POTTED_GLOWING_KELP, true);
    }

    private BlockModelBuilder pottedPlant(DeferredBlock<Block> pot) {
        BlockModelBuilder plant = models().getBuilder(pot.getId().getPath()).ao(false).renderType("cutout").texture("particle", mcLoc("block/flower_pot"));
        getMultipartBuilder(pot.get()).part().modelFile(models().getExistingFile(mcLoc("block/flower_pot"))).addModel().end()
                .part().modelFile(plant).addModel().end();
        return plant;
    }

    private BlockModelBuilder pottedCross(DeferredBlock<Block> pot, String texture, float size, float bottom, int shine, int tint) {
        BlockModelBuilder plant = pottedPlant(pot).texture("plant", modLoc("block/" + texture));
        scaledCross(plant, "#plant", size, bottom, size, shine, tint);
        return plant;
    }

    private void pottedKelp(DeferredBlock<Block> pot, boolean bulbs) {
        BlockModelBuilder plant = pottedPlant(pot);
        String[] segments = {"a", "top"};
        for (int i = 0; i < segments.length; i++) {
            float bottom = POT_SOIL + i * 8.0F;
            plant.texture("plant_" + i, modLoc("block/abyssal_kelp_" + segments[i]));
            scaledCross(plant, "#plant_" + i, 24.0F, bottom, 8.0F, KELP_SHINE, 0);
            if (!bulbs) continue;
            plant.texture("bulbs_" + i, modLoc("block/glowing_kelp_" + segments[i])).texture("glow_" + i, modLoc("block/glowing_kelp_glow_" + segments[i]));
            scaledCross(plant, "#bulbs_" + i, 24.0F, bottom, 8.0F, KELP_SHINE, -1);
            scaledCross(plant, "#glow_" + i, 24.0F, bottom, 8.0F, 15, -1);
        }
    }

    private static void scaledCross(BlockModelBuilder model, String texture, float width, float bottom, float height, int shine, int tint) {
        float near = 8.0F - width / 2.0F;
        float far = 8.0F + width / 2.0F;
        for (boolean x : new boolean[]{true, false}) {
            ModelBuilder<BlockModelBuilder>.ElementBuilder plane = model.element().shade(false)
                    .from(x ? 8.0F : near, bottom, x ? near : 8.0F).to(x ? 8.0F : far, bottom + height, x ? far : 8.0F);
            plane.rotation().origin(8.0F, 8.0F, 8.0F).axis(Direction.Axis.Y).angle(45.0F).end();
            plane.face(x ? Direction.WEST : Direction.SOUTH).uvs(0, 0, 16, 16).texture(texture).tintindex(tint).end();
            plane.face(x ? Direction.EAST : Direction.NORTH).uvs(16, 0, 0, 16).texture(texture).tintindex(tint).end();
            if (shine > 0) plane.emissivity(shine, shine == 15 ? 15 : 0);
        }
    }

    private void glowingKelp() {
        ModelFile[] stems = {wideKelp("abyssal_kelp_1", "a", "b", false), wideKelp("abyssal_kelp_2", "b", "a", false)};
        ModelFile[] bulbs = {wideKelp("glowing_kelp_1", "a", "b", true), wideKelp("glowing_kelp_2", "b", "a", true)};
        ModelFile base = wideKelp("abyssal_kelp_base", "base", "base", false);
        ModelFile top = wideKelp("abyssal_kelp_top", "top", "top", false);
        ModelFile glowingTop = wideKelp("glowing_kelp_top", "top", "top", true);
        getVariantBuilder(OWBlocks.ABYSSAL_KELP.get()).forAllStatesExcept(state ->
                kelpModels(state.getValue(AbyssalKelpBlock.TIP) ? new ModelFile[]{top} : state.getValue(AbyssalKelpBlock.BARE) ? new ModelFile[]{base} : stems), AbyssalKelpBlock.WATERLOGGED);
        getVariantBuilder(OWBlocks.GLOWING_KELP.get()).forAllStatesExcept(state -> {
            boolean lit = state.getValue(GlowingKelpBlock.BULBS);
            if (state.getValue(AbyssalKelpBlock.TIP)) return kelpModels(lit ? glowingTop : top);
            if (lit) return kelpModels(bulbs);
            return state.getValue(AbyssalKelpBlock.BARE) ? kelpModels(base) : kelpModels(stems);
        }, AbyssalKelpBlock.WATERLOGGED);
    }

    private static ConfiguredModel[] kelpModels(ModelFile... models) {
        ConfiguredModel[] configured = new ConfiguredModel[models.length];
        for (int i = 0; i < models.length; i++) configured[i] = new ConfiguredModel(models[i]);
        return configured;
    }

    private ModelFile wideKelp(String name, String first, String second, boolean bulbs) {
        BlockModelBuilder model = models().getBuilder(name).ao(false).renderType("cutout")
                .texture("particle", modLoc("block/abyssal_kelp_base"))
                .texture("plant_1", modLoc("block/abyssal_kelp_" + first)).texture("plant_2", modLoc("block/abyssal_kelp_" + second));
        widePlanes(model, "#plant_1", "#plant_2", KELP_SHINE, 0);
        if (bulbs) {
            model.texture("bulbs_1", modLoc("block/glowing_kelp_" + first)).texture("bulbs_2", modLoc("block/glowing_kelp_" + second))
                    .texture("glow_1", modLoc("block/glowing_kelp_glow_" + first)).texture("glow_2", modLoc("block/glowing_kelp_glow_" + second));
            widePlanes(model, "#bulbs_1", "#bulbs_2", KELP_SHINE, -1);
            widePlanes(model, "#glow_1", "#glow_2", 15, -1);
        }
        return model;
    }

    private void abyssalPlants() {
        BlockModelBuilder algae = abyssalPlant("abyssal_algae");
        for (float offset : new float[]{4.0F, 12.0F}) {
            shiningPlane(algae, "#plant", Direction.Axis.X, offset, 0.0F, KELP_SHINE, 0);
            shiningPlane(algae, "#plant", Direction.Axis.Z, offset, 0.0F, KELP_SHINE, 0);
        }
        simpleBlock(OWBlocks.ABYSSAL_ALGAE.get(), algae);

        BlockModelBuilder fern = abyssalPlant("abyssal_fern");
        shiningCross(fern, "#plant", KELP_SHINE, 0);
        simpleBlock(OWBlocks.ABYSSAL_FERN.get(), fern);

        BlockModelBuilder flower = abyssalPlant("abyssal_flower").texture("heart", modLoc("block/abyssal_flower_heart"));
        shiningCross(flower, "#plant", KELP_SHINE, 0);
        shiningCross(flower, "#heart", HEART_SHINE, -1);
        simpleBlock(OWBlocks.ABYSSAL_FLOWER.get(), flower);

        BlockModelBuilder mushroom = abyssalPlant("abyssal_mushroom");
        shiningCross(mushroom, "#plant", MUSHROOM_SHINE, 0);
        simpleBlock(OWBlocks.ABYSSAL_MUSHROOM.get(), mushroom);
    }

    private void tallAbyssalPlants() {
        ModelFile[] algae = new ModelFile[2];
        ModelFile[] fern = new ModelFile[2];
        for (int half = 0; half < 2; half++) {
            String suffix = half == 0 ? "_bottom" : "_top";
            BlockModelBuilder tendrils = abyssalPlant("tall_abyssal_algae" + suffix);
            shiningCross(tendrils, "#plant", KELP_SHINE, -1);
            algae[half] = tendrils;
            BlockModelBuilder fronds = abyssalPlant("tall_abyssal_fern" + suffix);
            shiningCross(fronds, "#plant", KELP_SHINE, -1);
            fern[half] = fronds;
        }
        getVariantBuilder(OWBlocks.TALL_ABYSSAL_ALGAE.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(algae[state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? 1 : 0]).build());
        getVariantBuilder(OWBlocks.TALL_ABYSSAL_FERN.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(fern[state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? 1 : 0]).build());
    }

    private void glowingFrost() {
        ModelFile frost = models().withExistingParent("glowing_frost", mcLoc("block/glow_lichen"))
                .texture("glow_lichen", modLoc("block/glowing_frost")).texture("particle", modLoc("block/glowing_frost")).renderType("cutout");
        var builder = getMultipartBuilder(OWBlocks.GLOWING_FROST.get());
        for (Direction side : Direction.values()) {
            int x = side == Direction.UP ? 270 : side == Direction.DOWN ? 90 : 0;
            int y = side.getAxis().isVertical() ? 0 : ((int) side.toYRot() + 180) % 360;
            builder.part().modelFile(frost).rotationX(x).rotationY(y).uvLock(x + y != 0).addModel().condition(PipeBlock.PROPERTY_BY_DIRECTION.get(side), true).end();
        }
        itemModels().withExistingParent("glowing_frost", "item/generated").texture("layer0", modLoc("block/glowing_frost"));
    }

    private void oilDeposit() {
        ModelFile calm = models().cubeBottomTop("oil_deposit", modLoc("block/oil_deposit_side"), modLoc("block/depleted_oil_deposit"), modLoc("block/oil_deposit_top"));
        ModelFile burning = models().cubeBottomTop("oil_deposit_burning", modLoc("block/oil_deposit_side_burning"), modLoc("block/depleted_oil_deposit"), modLoc("block/oil_deposit_top_burning"));
        getVariantBuilder(OWBlocks.OIL_DEPOSIT.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(net.tiew.operationWild.block.custom.OilDepositBlock.BURNING) ? burning : calm).build(),
                net.tiew.operationWild.block.custom.OilDepositBlock.RESERVE, net.tiew.operationWild.block.custom.OilDepositBlock.VENT);
        simpleBlockItem(OWBlocks.OIL_DEPOSIT.get(), calm);
    }

    private void mist(String name, Block block) {
        ModelFile inner = models().getBuilder(name + "_inner").texture("particle", modLoc("block/" + name));
        getVariantBuilder(block).forAllStates(state -> {
            if (!state.getValue(net.tiew.operationWild.block.custom.AbyssMistBlock.SURFACE)) return ConfiguredModel.builder().modelFile(inner).build();
            int x = state.getValue(net.tiew.operationWild.block.custom.AbyssMistBlock.TILE_X);
            int z = state.getValue(net.tiew.operationWild.block.custom.AbyssMistBlock.TILE_Z);
            BlockModelBuilder model = models().getBuilder(name + "_" + x + "_" + z).ao(false).renderType("translucent")
                    .texture("mist", modLoc("block/" + name)).texture("particle", modLoc("block/" + name));
            mistLayer(model, 12.0F, x, z);
            mistLayer(model, 5.0F, (x + 2) % 4, (z + 1) % 4);
            return ConfiguredModel.builder().modelFile(model).build();
        });
    }

    private static final int EMBER_SHINE = 14;
    private static final int WORM_SHINE = 3;
    private static final int MOSS_SHINE = 6;
    private static final int TENDON_SHINE = 5;

    private void midnightAbyss() {
        ConfiguredModel[] rocks = new ConfiguredModel[4];
        for (int i = 0; i < rocks.length; i++) {
            String name = i == 0 ? "midnight_rock" : "midnight_rock_" + i;
            rocks[i] = new ConfiguredModel(models().cubeAll(name, modLoc("block/" + name)));
        }
        getVariantBuilder(OWBlocks.MIDNIGHT_ROCK.get()).partialState().setModels(rocks);
        simpleBlockItem(OWBlocks.MIDNIGHT_ROCK.get(), rocks[0].model);
        shiningCube("violet_midnight_mushroom_block", OWBlocks.VIOLET_MIDNIGHT_MUSHROOM_BLOCK.get(), CAP_SHINE);
        shiningCube("pink_midnight_mushroom_block", OWBlocks.PINK_MIDNIGHT_MUSHROOM_BLOCK.get(), CAP_SHINE);
        shiningCube("midnight_mushroom_gills", OWBlocks.MIDNIGHT_MUSHROOM_GILLS.get(), GILL_SHINE);
        shiningCube("midnight_mushroom_stem", OWBlocks.MIDNIGHT_MUSHROOM_STEM.get(), 2);

        BlockModelBuilder strands = abyssalPlant("midnight_algae");
        shiningCross(strands, "#plant", ALGAE_SHINE, 0);
        BlockModelBuilder tip = abyssalPlant("midnight_algae_tip");
        shiningCross(tip, "#plant", ALGAE_SHINE, 0);
        getVariantBuilder(OWBlocks.MIDNIGHT_ALGAE.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(net.tiew.operationWild.block.custom.MidnightAlgaeBlock.TIP) ? tip : strands).build(), net.tiew.operationWild.block.custom.MidnightAlgaeBlock.WATERLOGGED);
        ModelFile[] algae = new ModelFile[2];
        for (int half = 0; half < 2; half++) {
            BlockModelBuilder stalks = abyssalPlant("tall_midnight_algae" + (half == 0 ? "_bottom" : "_top"));
            shiningCross(stalks, "#plant", ALGAE_SHINE, 0);
            algae[half] = stalks;
        }
        getVariantBuilder(OWBlocks.TALL_MIDNIGHT_ALGAE.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(algae[state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? 1 : 0]).build());
        BlockModelBuilder anemone = abyssalPlant("midnight_anemone");
        shiningCross(anemone, "#plant", CAP_SHINE, 0);
        simpleBlock(OWBlocks.MIDNIGHT_ANEMONE.get(), anemone);
        BlockModelBuilder flower = abyssalPlant("midnight_flower");
        shiningCross(flower, "#plant", PETAL_SHINE, 0);
        simpleBlock(OWBlocks.MIDNIGHT_FLOWER.get(), flower);
    }

    private void incandescentAbyss() {
        livingAbyss();
        shiningVariants("scorched_rock", OWBlocks.SCORCHED_ROCK.get(), 0);
        simpleBlockWithItem(OWBlocks.BLACK_SMOKER.get(), models().cubeBottomTop("black_smoker", modLoc("block/black_smoker_side"), modLoc("block/scorched_rock"), modLoc("block/black_smoker_top")));

        ModelFile[][] falling = new ModelFile[4][4];
        ModelFile[][][] still = new ModelFile[4][4][4];
        ModelFile[][][] rock = new ModelFile[4][4][4];
        for (int x = 0; x < 4; x++) {
            for (int z = 0; z < 4; z++) {
                falling[x][z] = lavaFall("abyssal_lava_falling_" + x + "_" + z, x, z);
                still[0][x][z] = lavaCube("abyssal_lava_" + x + "_" + z, "abyssal_lava", 16.0F, x, z, 4.0F);
                still[1][x][z] = lavaCube("abyssal_lava_surface_" + x + "_" + z, "abyssal_lava", 14.0F, x, z, 4.0F);
                still[2][x][z] = lavaCube("abyssal_lava_flow_1_" + x + "_" + z, "abyssal_lava", 9.0F, x, z, 4.0F);
                still[3][x][z] = lavaCube("abyssal_lava_flow_2_" + x + "_" + z, "abyssal_lava", 5.0F, x, z, 4.0F);
                for (int y = 0; y < 4; y++) rock[x][y][z] = tiledRock("incandescent_rock_" + x + "_" + y + "_" + z, "incandescent_rock", x, y, z);
            }
        }
        getVariantBuilder(OWBlocks.ABYSSAL_LAVA.get()).forAllStatesExcept(state -> {
            int x = state.getValue(net.tiew.operationWild.block.custom.AbyssalLavaBlock.TILE_X);
            int z = state.getValue(net.tiew.operationWild.block.custom.AbyssalLavaBlock.TILE_Z);
            int layer = state.getValue(net.tiew.operationWild.block.custom.AbyssalLavaBlock.SURFACE) ? 1 + state.getValue(net.tiew.operationWild.block.custom.AbyssalLavaBlock.FLOW) : 0;
            return ConfiguredModel.builder().modelFile(state.getValue(net.tiew.operationWild.block.custom.AbyssalLavaBlock.FALLING) ? falling[x][z] : still[layer][x][z]).build();
        }, net.tiew.operationWild.block.custom.AbyssalLavaBlock.WATERLOGGED);
        getVariantBuilder(OWBlocks.INCANDESCENT_ROCK.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(rock[state.getValue(net.tiew.operationWild.block.custom.IncandescentRockBlock.TILE_X)][state.getValue(net.tiew.operationWild.block.custom.IncandescentRockBlock.TILE_Y)][state.getValue(net.tiew.operationWild.block.custom.IncandescentRockBlock.TILE_Z)]).build());
        simpleBlockItem(OWBlocks.INCANDESCENT_ROCK.get(), rock[1][1][1]);

        ModelFile[] worms = new ModelFile[2];
        for (int half = 0; half < 2; half++) {
            BlockModelBuilder tubes = abyssalPlant("giant_tube_worms" + (half == 0 ? "_bottom" : "_top"));
            shiningCross(tubes, "#plant", WORM_SHINE, -1);
            worms[half] = tubes;
        }
        getVariantBuilder(OWBlocks.GIANT_TUBE_WORMS.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(worms[state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? 1 : 0]).build());
        BlockModelBuilder coral = abyssalPlant("blazing_coral");
        shiningCross(coral, "#plant", EMBER_SHINE, -1);
        simpleBlock(OWBlocks.BLAZING_CORAL.get(), coral);
        BlockModelBuilder sponge = abyssalPlant("sulfur_sponge");
        shiningCross(sponge, "#plant", WORM_SHINE, -1);
        simpleBlock(OWBlocks.SULFUR_SPONGE.get(), sponge);
    }

    private void livingAbyss() {
        shiningVariants("abyssal_moss", OWBlocks.ABYSSAL_MOSS.get(), MOSS_SHINE);
        ConfiguredModel[][] veils = new ConfiguredModel[6][4];
        for (int i = 0; i < 4; i++) {
            String name = "abyssal_moss_veil" + (i == 0 ? "" : "_" + i);
            BlockModelBuilder veil = models().getBuilder(name).ao(false).renderType("cutout").texture("particle", modLoc("block/" + name)).texture("veil", modLoc("block/" + name));
            veil.element().from(0.0F, 0.0F, 0.1F).to(16.0F, 16.0F, 0.1F).face(Direction.NORTH).uvs(16.0F, 0.0F, 0.0F, 16.0F).texture("#veil").tintindex(0).end().face(Direction.SOUTH).uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#veil").tintindex(0).end().emissivity(MOSS_SHINE, 0);
            for (Direction side : Direction.values()) {
                int tilt = side == Direction.UP ? 270 : side == Direction.DOWN ? 90 : 0;
                int turn = side.getAxis().isVertical() ? 0 : ((int) side.toYRot() + 180) % 360;
                veils[side.ordinal()][i] = new ConfiguredModel(veil, tilt, turn, false);
            }
        }
        var multipart = getMultipartBuilder(OWBlocks.ABYSSAL_MOSS_VEIL.get());
        for (Direction side : Direction.values()) {
            var part = multipart.part();
            for (int i = 0; i < 4; i++) {
                part = part.modelFile(veils[side.ordinal()][i].model).rotationX(veils[side.ordinal()][i].rotationX).rotationY(veils[side.ordinal()][i].rotationY);
                if (i < 3) part = part.nextModel();
            }
            part.addModel().condition(net.minecraft.world.level.block.MultifaceBlock.getFaceProperty(side), true).end();
        }
        itemModels().withExistingParent("abyssal_moss_veil", mcLoc("item/generated")).texture("layer0", modLoc("block/abyssal_moss_veil"));

        ModelFile[][][][] tendons = new ModelFile[3][4][4][4];
        for (Direction.Axis axis : Direction.Axis.values()) {
            for (int x = 0; x < 4; x++) for (int y = 0; y < 4; y++) for (int z = 0; z < 4; z++) tendons[axis.ordinal()][x][y][z] = tendon(axis, x, y, z);
        }
        getVariantBuilder(OWBlocks.ABYSSAL_TENDON.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(tendons[state.getValue(net.tiew.operationWild.block.custom.AbyssalTendonBlock.AXIS).ordinal()][state.getValue(net.tiew.operationWild.block.custom.AbyssalTendonBlock.TILE_X)][state.getValue(net.tiew.operationWild.block.custom.AbyssalTendonBlock.TILE_Y)][state.getValue(net.tiew.operationWild.block.custom.AbyssalTendonBlock.TILE_Z)]).build());
        simpleBlockItem(OWBlocks.ABYSSAL_TENDON.get(), tendons[Direction.Axis.Y.ordinal()][0][1][0]);
    }

    private ModelFile tendon(Direction.Axis axis, int x, int y, int z) {
        BlockModelBuilder model = models().withExistingParent("abyssal_tendon_" + axis.getName() + "_" + x + "_" + y + "_" + z, mcLoc("block/block")).renderType("cutout").texture("particle", modLoc("block/abyssal_tendon_end"));
        for (String part : new String[]{"skin", "side", "end"}) {
            String texture = "block/abyssal_tendon" + (part.equals("skin") ? "" : "_" + part);
            model.texture(part, modLoc(texture));
            if (!part.equals("end")) model.texture(part + "_glow", modLoc(texture + "_glow"));
        }
        for (int layer = 0; layer < 2; layer++) {
            String suffix = layer == 0 ? "" : "_glow";
            ModelBuilder<BlockModelBuilder>.ElementBuilder cube = model.element().from(0.0F, 0.0F, 0.0F).to(16.0F, 16.0F, 16.0F).shade(layer == 0);
            for (Direction direction : Direction.values()) {
                boolean end = direction.getAxis() == axis;
                if (end && layer == 1) continue;
                var face = cube.face(direction).cullface(direction);
                if (end) {
                    face.uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#end");
                    continue;
                }
                boolean mirrored = direction == Direction.NORTH || direction == Direction.EAST;
                boolean lying = direction.getAxis() == Direction.Axis.X ? axis == Direction.Axis.Z : axis == Direction.Axis.X;
                float left = (direction.getAxis() == Direction.Axis.X ? z : x) * 4.0F;
                float top = (direction == Direction.UP ? z : direction == Direction.DOWN ? 3 - z : 3 - y) * 4.0F;
                face.uvs(mirrored ? left + 4.0F : left, top, mirrored ? left : left + 4.0F, top + 4.0F).texture((lying ? "#side" : "#skin") + suffix);
            }
            cube.emissivity(layer == 0 ? TENDON_SHINE : 15, 0);
        }
        return model;
    }

    private ModelFile tiledRock(String name, String texture, int x, int y, int z) {
        BlockModelBuilder model = models().withExistingParent(name, mcLoc("block/block")).texture("particle", modLoc("block/" + texture)).texture("all", modLoc("block/" + texture));
        ModelBuilder<BlockModelBuilder>.ElementBuilder cube = model.element().from(0.0F, 0.0F, 0.0F).to(16.0F, 16.0F, 16.0F);
        cube.allFaces((direction, face) -> {
            boolean mirrored = direction == Direction.NORTH || direction == Direction.EAST;
            float left = (direction.getAxis() == Direction.Axis.X ? z : x) * 4.0F;
            float top = (direction == Direction.UP ? z : direction == Direction.DOWN ? 3 - z : 3 - y) * 4.0F;
            face.uvs(mirrored ? left + 4.0F : left, top, mirrored ? left : left + 4.0F, top + 4.0F).texture("#all").cullface(direction);
        });
        cube.emissivity(EMBER_SHINE, 0);
        return model;
    }

    private ModelFile lavaFall(String name, int across, int height) {
        BlockModelBuilder model = models().getBuilder(name).ao(false).texture("particle", modLoc("block/abyssal_lava_flow")).texture("lava", modLoc("block/abyssal_lava_flow"));
        ModelBuilder<BlockModelBuilder>.ElementBuilder cube = model.element().from(0.0F, 0.0F, 0.0F).to(16.0F, 16.0F, 16.0F).shade(false);
        float left = across * 4.0F;
        float top = (3 - height) * 4.0F;
        cube.allFaces((direction, face) -> {
            boolean mirrored = direction == Direction.NORTH || direction == Direction.EAST;
            face.uvs(mirrored ? left + 4.0F : left, top, mirrored ? left : left + 4.0F, top + 4.0F).texture("#lava").cullface(direction);
        });
        cube.emissivity(15, 0);
        return model;
    }

    private ModelFile lavaCube(String name, String texture, float height, int x, int z, float tile) {
        BlockModelBuilder model = models().getBuilder(name).ao(false).texture("particle", modLoc("block/" + texture)).texture("lava", modLoc("block/" + texture));
        ModelBuilder<BlockModelBuilder>.ElementBuilder cube = model.element().from(0.0F, 0.0F, 0.0F).to(16.0F, height, 16.0F).shade(false);
        cube.allFaces((direction, face) -> {
            float top = z * tile + (direction.getAxis().isVertical() ? 0.0F : (16.0F - height) / 16.0F * tile);
            face.uvs(x * tile, top, x * tile + tile, z * tile + tile).texture("#lava");
            if (direction != Direction.UP || height == 16.0F) face.cullface(direction);
        });
        cube.emissivity(15, 0);
        return model;
    }

    private void shiningVariants(String name, Block block, int shine) {
        ConfiguredModel[] rocks = new ConfiguredModel[4];
        for (int i = 0; i < rocks.length; i++) {
            String variant = i == 0 ? name : name + "_" + i;
            BlockModelBuilder model = models().withExistingParent(variant, mcLoc("block/block")).texture("particle", modLoc("block/" + variant)).texture("all", modLoc("block/" + variant));
            ModelBuilder<BlockModelBuilder>.ElementBuilder cube = model.element().from(0.0F, 0.0F, 0.0F).to(16.0F, 16.0F, 16.0F);
            cube.allFaces((direction, face) -> face.uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#all").tintindex(shine > 0 ? 0 : -1).cullface(direction));
            if (shine > 0) cube.emissivity(shine, 0);
            rocks[i] = new ConfiguredModel(model);
        }
        getVariantBuilder(block).partialState().setModels(rocks);
        simpleBlockItem(block, rocks[0].model);
    }

    private void shiningCube(String name, Block block, int shine) {
        BlockModelBuilder model = models().withExistingParent(name, mcLoc("block/block")).texture("particle", modLoc("block/" + name)).texture("all", modLoc("block/" + name));
        ModelBuilder<BlockModelBuilder>.ElementBuilder cube = model.element().from(0.0F, 0.0F, 0.0F).to(16.0F, 16.0F, 16.0F);
        cube.allFaces((direction, face) -> face.uvs(0.0F, 0.0F, 16.0F, 16.0F).texture("#all").tintindex(0).cullface(direction));
        cube.emissivity(shine, 0);
        simpleBlockWithItem(block, model);
    }

    private void mistLayer(BlockModelBuilder model, float height, int x, int z) {
        var layer = model.element().from(0.0F, height, 0.0F).to(16.0F, height, 16.0F).shade(false);
        layer.face(Direction.UP).uvs(x * 4.0F, z * 4.0F, x * 4.0F + 4.0F, z * 4.0F + 4.0F).texture("#mist").end();
        layer.face(Direction.DOWN).uvs(x * 4.0F, z * 4.0F + 4.0F, x * 4.0F + 4.0F, z * 4.0F).texture("#mist").end();
    }

    private BlockModelBuilder abyssalPlant(String name) {
        return models().getBuilder(name).ao(false).renderType("cutout")
                .texture("particle", modLoc("block/" + name)).texture("plant", modLoc("block/" + name));
    }

    private static void shiningCross(BlockModelBuilder model, String texture, int shine, int tint) {
        shiningPlane(model, texture, Direction.Axis.X, 8.0F, 45.0F, shine, tint);
        shiningPlane(model, texture, Direction.Axis.Z, 8.0F, 45.0F, shine, tint);
    }

    private static void shiningPlane(BlockModelBuilder model, String texture, Direction.Axis normal, float offset, float angle, int shine, int tint) {
        boolean x = normal == Direction.Axis.X;
        ModelBuilder<BlockModelBuilder>.ElementBuilder plane = model.element().shade(false)
                .from(x ? offset : 0.0F, 0.0F, x ? 0.0F : offset).to(x ? offset : 16.0F, 16.0F, x ? 16.0F : offset);
        if (angle != 0.0F) plane.rotation().origin(8.0F, 8.0F, 8.0F).axis(Direction.Axis.Y).angle(angle).end();
        plane.face(x ? Direction.WEST : Direction.SOUTH).uvs(0, 0, 16, 16).texture(texture).tintindex(tint).end();
        plane.face(x ? Direction.EAST : Direction.NORTH).uvs(16, 0, 0, 16).texture(texture).tintindex(tint).end();
        plane.emissivity(shine, 0);
    }

    private static void widePlanes(BlockModelBuilder model, String firstTexture, String secondTexture, int shine, int tint) {
        ModelBuilder<BlockModelBuilder>.ElementBuilder first = model.element().from(-16.0F, 0.0F, 8.0F).to(32.0F, 16.0F, 8.0F).shade(false);
        first.rotation().origin(8.0F, 8.0F, 8.0F).axis(Direction.Axis.Y).angle(45.0F).end();
        first.face(Direction.NORTH).uvs(16, 0, 0, 16).texture(firstTexture).tintindex(tint).end();
        first.face(Direction.SOUTH).uvs(0, 0, 16, 16).texture(firstTexture).tintindex(tint).end();
        first.emissivity(shine, shine == 15 ? 15 : 0);
        ModelBuilder<BlockModelBuilder>.ElementBuilder second = model.element().from(8.0F, 0.0F, -16.0F).to(8.0F, 16.0F, 32.0F).shade(false);
        second.rotation().origin(8.0F, 8.0F, 8.0F).axis(Direction.Axis.Y).angle(45.0F).end();
        second.face(Direction.WEST).uvs(0, 0, 16, 16).texture(secondTexture).tintindex(tint).end();
        second.face(Direction.EAST).uvs(16, 0, 0, 16).texture(secondTexture).tintindex(tint).end();
        second.emissivity(shine, shine == 15 ? 15 : 0);
    }

    private void masonry(DeferredBlock<Block> block, DeferredBlock<StairBlock> stairs, DeferredBlock<SlabBlock> slab, DeferredBlock<WallBlock> wall) {
        ResourceLocation texture = blockTexture(block.get());
        stairsBlock(stairs.get(), texture);
        slabBlock(slab.get(), texture, texture);
        wallBlock(wall.get(), texture);
        blockItem(stairs);
        blockItem(slab);
        simpleBlockItem(wall.get(), models().wallInventory(wall.getId().getPath() + "_inventory", texture));
    }

    private void blockItem(DeferredBlock<?> deferredBlock) {
        simpleBlockItem(deferredBlock.get(), new ModelFile.UncheckedModelFile("ow:block/" + deferredBlock.getId().getPath()));
    }

    private void blockItem(DeferredBlock<?> deferredBlock, String appendix) {
        simpleBlockItem(deferredBlock.get(), new ModelFile.UncheckedModelFile("ow:block/" + deferredBlock.getId().getPath() + appendix));
    }

    private void leavesBlock(DeferredBlock<Block> blockRegistryObject) {
        simpleBlockWithItem(blockRegistryObject.get(),
                models().withExistingParent(BuiltInRegistries.BLOCK.getKey(blockRegistryObject.get()).getPath(), "minecraft:block/leaves")
                        .texture("all", blockTexture(blockRegistryObject.get()))
                        .renderType("cutout"));
    }

    private void saplingBlock(DeferredBlock<Block> blockRegistryObject) {
        simpleBlock(blockRegistryObject.get(),
                models().cross(BuiltInRegistries.BLOCK.getKey(blockRegistryObject.get()).getPath(), blockTexture(blockRegistryObject.get())).renderType("cutout"));
    }

    public void makeBush(SavageBerryBushBlock block, String modelName, String textureName) {
        Function<BlockState, ConfiguredModel[]> function = state -> states(state, modelName, textureName);

        getVariantBuilder(block).forAllStates(function);
    }

    private ConfiguredModel[] states(BlockState state, String modelName, String textureName) {
        ConfiguredModel[] models = new ConfiguredModel[1];
        models[0] = new ConfiguredModel(models().cross(modelName + state.getValue(SavageBerryBushBlock.AGE),
                ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "block/" + textureName + state.getValue(SavageBerryBushBlock.AGE))).renderType("cutout"));
        return models;
    }

    private void wreck(Block block, String name, int tilt) {
        var model = models().getExistingFile(modLoc("block/" + name));
        getVariantBuilder(block).forAllStatesExcept(state -> net.neoforged.neoforge.client.model.generators.ConfiguredModel.builder()
                .modelFile(model)
                .rotationX(tilt)
                .rotationY(((int) state.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING).toYRot() + 180) % 360)
                .build(), net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED);
        itemModels().withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("item/" + name));
    }

    private void blockWithItem(DeferredHolder<Block, Block> block) {
        simpleBlockWithItem(block.get(), cubeAll(block.get()));
    }
}