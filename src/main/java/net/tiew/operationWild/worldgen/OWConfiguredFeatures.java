package net.tiew.operationWild.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.SpruceFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.SavageBerryBushBlock;
import net.tiew.operationWild.worldgen.tree.foliage.RedwoodFoliagePlacer;
import net.tiew.operationWild.worldgen.tree.trunk.RedwoodTrunkPlacer;
import net.tiew.operationWild.worldgen.tree.trunk.EbonyTrunkPlacer;
import net.tiew.operationWild.worldgen.tree.foliage.EbonyFoliagePlacer;
import net.tiew.operationWild.worldgen.tree.trunk.CypressTrunkPlacer;
import net.tiew.operationWild.worldgen.tree.foliage.CypressFoliagePlacer;
import net.tiew.operationWild.worldgen.tree.trunk.BaobabTrunkPlacer;
import net.tiew.operationWild.worldgen.tree.foliage.BaobabFoliagePlacer;
import net.minecraft.core.Direction;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.AlterGroundDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.LeaveVineDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TrunkVineDecorator;

import java.util.List;

public class OWConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> JADE_ORE = registerKey("jade_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RUBY_ORE = registerKey("ruby_ore");

    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVAGE_BERRY_BUSH = registerKey("savage_berry_bush");

    public static final ResourceKey<ConfiguredFeature<?, ?>> REDWOOD = registerKey("redwood");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEEP_TRENCH = registerKey("deep_trench");
    public static final ResourceKey<ConfiguredFeature<?, ?>> EBONY = registerKey("ebony");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_EBONY = registerKey("giant_ebony");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RAINFOREST_MOSS_CARPET = registerKey("rainforest_moss_carpet");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CYPRESS = registerKey("cypress");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_CYPRESS = registerKey("giant_cypress");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CYPRESS_STUMP = registerKey("cypress_stump");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_CYPRESS_LOG = registerKey("fallen_cypress_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> YOUNG_BAOBAB = registerKey("young_baobab");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BAOBAB = registerKey("baobab");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_BAOBAB = registerKey("giant_baobab");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TERMITE_MOUND = registerKey("termite_mound");

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest stoneReplaceable = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplaceable = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);

        List<OreConfiguration.TargetBlockState> jadeOres = List.of(
                OreConfiguration.target(stoneReplaceable, OWBlocks.JADE_ORE.get().defaultBlockState()),
                OreConfiguration.target(deepslateReplaceable, OWBlocks.DEEPSLATE_JADE_ORE.get().defaultBlockState())
        );

        List<OreConfiguration.TargetBlockState> rubyOres = List.of(
                OreConfiguration.target(stoneReplaceable, OWBlocks.RUBY_ORE.get().defaultBlockState()),
                OreConfiguration.target(deepslateReplaceable, OWBlocks.DEEPSLATE_RUBY_ORE.get().defaultBlockState())
        );

        register(context, JADE_ORE, Feature.ORE, new OreConfiguration(jadeOres, 5));    // countPerVeins
        register(context, RUBY_ORE, Feature.ORE, new OreConfiguration(rubyOres, 3));

        register(context, SAVAGE_BERRY_BUSH, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(OWBlocks.SAVAGE_BERRY_BUSH.get().defaultBlockState().setValue(SavageBerryBushBlock.AGE, Integer.valueOf(3)))), List.of(Blocks.GRASS_BLOCK)));


        register(context, DEEP_TRENCH, OWFeatures.DEEP_TRENCH.get(), NoneFeatureConfiguration.INSTANCE);
        createTree(context);
        createEbonyTrees(context);
        createCypressMarsh(context);
        createBaobabSavanna(context);

        register(context, RAINFOREST_MOSS_CARPET, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.MOSS_CARPET)),
                List.of(Blocks.GRASS_BLOCK, Blocks.MOSS_BLOCK, Blocks.PODZOL, Blocks.ROOTED_DIRT)));
    }

    private static void createEbonyTrees(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        register(context, EBONY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.EBONY_LOG.get()),
                new EbonyTrunkPlacer(13, 4, 3, 1, 2, 2),
                BlockStateProvider.simple(OWBlocks.EBONY_LEAVES.get()),
                new EbonyFoliagePlacer(ConstantInt.of(3), ConstantInt.of(1), 4),
                new TwoLayersFeatureSize(1, 0, 1))
                .decorators(List.of(new TrunkVineDecorator(), new LeaveVineDecorator(0.15F)))
                .ignoreVines()
                .build());

        register(context, GIANT_EBONY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.EBONY_LOG.get()),
                new EbonyTrunkPlacer(26, 6, 4, 2, 5, 4),
                BlockStateProvider.simple(OWBlocks.EBONY_LEAVES.get()),
                new EbonyFoliagePlacer(ConstantInt.of(4), ConstantInt.of(1), 4),
                new TwoLayersFeatureSize(1, 1, 2))
                .decorators(List.of(
                        new TrunkVineDecorator(),
                        new LeaveVineDecorator(0.25F),
                        new AlterGroundDecorator(new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.PODZOL.defaultBlockState(), 3)
                                .add(Blocks.ROOTED_DIRT.defaultBlockState(), 2)
                                .add(Blocks.MOSS_BLOCK.defaultBlockState(), 2)))))
                .ignoreVines()
                .build());
    }

    private static void createCypressMarsh(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        register(context, CYPRESS, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.CYPRESS_LOG.get()),
                new CypressTrunkPlacer(17, 5, 4, 1, 1, 3, 3),
                BlockStateProvider.simple(OWBlocks.CYPRESS_LEAVES.get()),
                new CypressFoliagePlacer(ConstantInt.of(3), ConstantInt.of(1), 2),
                new TwoLayersFeatureSize(1, 0, 1))
                .decorators(List.of(new LeaveVineDecorator(0.06F)))
                .ignoreVines()
                .build());

        register(context, GIANT_CYPRESS, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.CYPRESS_LOG.get()),
                new CypressTrunkPlacer(27, 4, 3, 2, 3, 5, 8),
                BlockStateProvider.simple(OWBlocks.CYPRESS_LEAVES.get()),
                new CypressFoliagePlacer(ConstantInt.of(4), ConstantInt.of(1), 3),
                new TwoLayersFeatureSize(1, 1, 2))
                .decorators(List.of(
                        new LeaveVineDecorator(0.08F),
                        new AlterGroundDecorator(new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.MUD.defaultBlockState(), 3)
                                .add(Blocks.ROOTED_DIRT.defaultBlockState(), 2)
                                .add(Blocks.MOSS_BLOCK.defaultBlockState(), 2)))))
                .ignoreVines()
                .build());

        register(context, CYPRESS_STUMP, Feature.BLOCK_COLUMN, new BlockColumnConfiguration(
                List.of(BlockColumnConfiguration.layer(UniformInt.of(1, 3), BlockStateProvider.simple(OWBlocks.CYPRESS_LOG.get()))),
                Direction.UP, BlockPredicate.ONLY_IN_AIR_OR_WATER_PREDICATE, false));

        register(context, FALLEN_CYPRESS_LOG, OWFeatures.FALLEN_LOG.get(),
                new SimpleBlockConfiguration(BlockStateProvider.simple(OWBlocks.CYPRESS_LOG.get())));
    }

    private static void createBaobabSavanna(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        register(context, YOUNG_BAOBAB, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.BAOBAB_LOG.get()),
                new BaobabTrunkPlacer(5, 2, 0, 1, 0.5F, 3, 2),
                BlockStateProvider.simple(OWBlocks.BAOBAB_LEAVES.get()),
                new BaobabFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), 2),
                new TwoLayersFeatureSize(1, 0, 1))
                .ignoreVines()
                .build());

        register(context, BAOBAB, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.BAOBAB_LOG.get()),
                new BaobabTrunkPlacer(10, 3, 2, 2, 0.8F, 5, 3),
                BlockStateProvider.simple(OWBlocks.BAOBAB_LEAVES.get()),
                new BaobabFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), 2),
                new TwoLayersFeatureSize(1, 1, 1))
                .ignoreVines()
                .build());

        register(context, GIANT_BAOBAB, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.BAOBAB_LOG.get()),
                new BaobabTrunkPlacer(16, 4, 3, 3, 1.2F, 6, 5),
                BlockStateProvider.simple(OWBlocks.BAOBAB_LEAVES.get()),
                new BaobabFoliagePlacer(ConstantInt.of(3), ConstantInt.of(1), 2),
                new TwoLayersFeatureSize(1, 2, 2))
                .decorators(List.of(
                        new AlterGroundDecorator(new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.COARSE_DIRT.defaultBlockState(), 3)
                                .add(Blocks.ROOTED_DIRT.defaultBlockState(), 1)
                                .add(Blocks.GRASS_BLOCK.defaultBlockState(), 2)))))
                .ignoreVines()
                .build());

        register(context, TERMITE_MOUND, OWFeatures.TERMITE_MOUND.get(), NoneFeatureConfiguration.INSTANCE);
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, name));
    }

    public static void createTree(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        register(context, REDWOOD, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.REDWOOD_LOG.get()),
                new RedwoodTrunkPlacer(25, 15, 10),

                BlockStateProvider.simple(OWBlocks.REDWOOD_LEAVES.get()),
                new RedwoodFoliagePlacer(UniformInt.of(5, 7), UniformInt.of(2, 5), 3),

                new TwoLayersFeatureSize(1, 0, 2)).build());
    }

    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(BootstrapContext<ConfiguredFeature<?, ?>> context,
                                                                                          ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC config) {
        context.register(key, new ConfiguredFeature<>(feature, config));
    }

}
