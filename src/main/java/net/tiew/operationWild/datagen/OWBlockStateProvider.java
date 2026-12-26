package net.tiew.operationWild.datagen;

import net.tiew.operationWild.block.custom.DateClusterBlock;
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
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.function.Function;

public class OWBlockStateProvider extends BlockStateProvider {
    private static final int KELP_SHINE = 6;
    private static final int MUSHROOM_SHINE = 8;
    private static final int HEART_SHINE = 11;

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
        blockWithItem(OWBlocks.DEPLETED_OIL_DEPOSIT);
        oilDeposit();
        tallAbyssalPlants();
        toxicMist();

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

        makeBush(((SavageBerryBushBlock) OWBlocks.SAVAGE_BERRY_BUSH.get()), "savage_berry_bush_stage", "savage_berry_bush_stage");
        makeBush(((SavageBerryBushBlock) OWBlocks.ALPINE_BERRY_BUSH.get()), "alpine_berry_bush_stage", "alpine_berry_bush_stage");

        blockWithItem(OWBlocks.MARKED_MUD);
        blockWithItem(OWBlocks.DNA_ANALYSER);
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
        meatBlock(OWBlocks.MEAT_BLOCK);
        meatBlock(OWBlocks.COOKED_MEAT_BLOCK);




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

    private void oilDeposit() {
        ModelFile calm = models().cubeBottomTop("oil_deposit", modLoc("block/oil_deposit_side"), modLoc("block/depleted_oil_deposit"), modLoc("block/oil_deposit_top"));
        ModelFile burning = models().cubeBottomTop("oil_deposit_burning", modLoc("block/oil_deposit_side_burning"), modLoc("block/depleted_oil_deposit"), modLoc("block/oil_deposit_top_burning"));
        getVariantBuilder(OWBlocks.OIL_DEPOSIT.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(net.tiew.operationWild.block.custom.OilDepositBlock.BURNING) ? burning : calm).build(),
                net.tiew.operationWild.block.custom.OilDepositBlock.RESERVE, net.tiew.operationWild.block.custom.OilDepositBlock.VENT);
        simpleBlockItem(OWBlocks.OIL_DEPOSIT.get(), calm);
    }

    private void toxicMist() {
        ModelFile inner = models().getBuilder("toxic_mist_inner").texture("particle", modLoc("block/toxic_mist"));
        getVariantBuilder(OWBlocks.TOXIC_MIST.get()).forAllStates(state -> {
            if (!state.getValue(net.tiew.operationWild.block.custom.ToxicMistBlock.SURFACE)) return ConfiguredModel.builder().modelFile(inner).build();
            int x = state.getValue(net.tiew.operationWild.block.custom.ToxicMistBlock.TILE_X);
            int z = state.getValue(net.tiew.operationWild.block.custom.ToxicMistBlock.TILE_Z);
            BlockModelBuilder model = models().getBuilder("toxic_mist_" + x + "_" + z).ao(false).renderType("translucent")
                    .texture("mist", modLoc("block/toxic_mist")).texture("particle", modLoc("block/toxic_mist"));
            mistLayer(model, 12.0F, x, z);
            mistLayer(model, 5.0F, (x + 2) % 4, (z + 1) % 4);
            return ConfiguredModel.builder().modelFile(model).build();
        });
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

    private void blockWithItem(DeferredHolder<Block, Block> block) {
        simpleBlockWithItem(block.get(), cubeAll(block.get()));
    }
}