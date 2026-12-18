package net.tiew.operationWild.datagen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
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

import java.util.function.Function;

public class OWBlockStateProvider extends BlockStateProvider {
    public OWBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, OperationWild.MOD_ID, exFileHelper);
    }


    @Override
    protected void registerStatesAndModels() {
        blockWithItem(OWBlocks.JADE_ORE);
        blockWithItem(OWBlocks.DEEPSLATE_JADE_ORE);

        blockWithItem(OWBlocks.RUBY_ORE);
        blockWithItem(OWBlocks.DEEPSLATE_RUBY_ORE);

        simpleBlockWithItem(OWBlocks.LAVENDER.get(), models().cross(blockTexture(OWBlocks.LAVENDER.get()).getPath(), blockTexture(OWBlocks.LAVENDER.get())).renderType("cutout"));
        simpleBlockWithItem(OWBlocks.CAMELLIA.get(), models().cross(blockTexture(OWBlocks.CAMELLIA.get()).getPath(), blockTexture(OWBlocks.CAMELLIA.get())).renderType("cutout"));
        simpleBlockWithItem(OWBlocks.POTTED_LAVENDER.get(), models().singleTexture("potted_lavender", ResourceLocation.fromNamespaceAndPath("minecraft", "flower_pot_cross"), "plant", blockTexture(OWBlocks.LAVENDER.get())).renderType("cutout"));
        simpleBlockWithItem(OWBlocks.POTTED_CAMELLIA.get(), models().singleTexture("potted_camellia", ResourceLocation.fromNamespaceAndPath("minecraft", "flower_pot_cross"), "plant", blockTexture(OWBlocks.CAMELLIA.get())).renderType("cutout"));

        makeBush(((SavageBerryBushBlock) OWBlocks.SAVAGE_BERRY_BUSH.get()), "savage_berry_bush_stage", "savage_berry_bush_stage");

        blockWithItem(OWBlocks.MARKED_MUD);
        blockWithItem(OWBlocks.DNA_ANALYSER);




        logBlock((RotatedPillarBlock) OWBlocks.REDWOOD_LOG.get());
        axisBlock(((RotatedPillarBlock) OWBlocks.REDWOOD_WOOD.get()), blockTexture(OWBlocks.REDWOOD_LOG.get()), blockTexture(OWBlocks.REDWOOD_LOG.get()));
        axisBlock(((RotatedPillarBlock) OWBlocks.STRIPPED_REDWOOD_LOG.get()), blockTexture(OWBlocks.STRIPPED_REDWOOD_LOG.get()), ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "block/stripped_redwood_log_top"));
        axisBlock(((RotatedPillarBlock) OWBlocks.STRIPPED_REDWOOD_WOOD.get()), blockTexture(OWBlocks.STRIPPED_REDWOOD_LOG.get()), blockTexture(OWBlocks.STRIPPED_REDWOOD_LOG.get()));
        blockWithItem(OWBlocks.REDWOOD_PLANKS);
        saplingBlock(OWBlocks.REDWOOD_SAPLING);
        leavesBlock(OWBlocks.REDWOOD_LEAVES);
        stairsBlock(OWBlocks.REDWOOD_STAIRS.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        slabBlock(OWBlocks.REDWOOD_SLAB.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        buttonBlock(OWBlocks.REDWOOD_BUTTON.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        pressurePlateBlock(OWBlocks.REDWOOD_PRESSURE_PLATE.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        fenceBlock(OWBlocks.REDWOOD_FENCE.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        fenceGateBlock(OWBlocks.REDWOOD_FENCE_GATE.get(), blockTexture(OWBlocks.REDWOOD_PLANKS.get()));
        doorBlockWithRenderType(OWBlocks.REDWOOD_DOOR.get(), modLoc("block/redwood_door_bottom"), modLoc("block/redwood_door_top"), "cutout");
        trapdoorBlockWithRenderType(OWBlocks.REDWOOD_TRAPDOOR.get(), modLoc("block/redwood_trapdoor"), true, "cutout");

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