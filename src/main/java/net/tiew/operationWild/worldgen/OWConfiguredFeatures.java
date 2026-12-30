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
import net.minecraft.world.level.levelgen.feature.foliageplacers.BushFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.SpruceFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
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
import net.minecraft.world.level.levelgen.feature.treedecorators.BeehiveDecorator;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.treedecorators.LeaveVineDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TrunkVineDecorator;

import java.util.List;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.material.Fluids;
import net.tiew.operationWild.worldgen.tree.trunk.WillowTrunkPlacer;
import net.tiew.operationWild.worldgen.tree.foliage.WillowFoliagePlacer;
import net.tiew.operationWild.worldgen.tree.trunk.LarchTrunkPlacer;
import net.tiew.operationWild.worldgen.tree.foliage.LarchFoliagePlacer;
import net.tiew.operationWild.worldgen.tree.trunk.ParasolTrunkPlacer;
import net.tiew.operationWild.worldgen.tree.foliage.ParasolFoliagePlacer;

public class OWConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> JADE_ORE = registerKey("jade_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RUBY_ORE = registerKey("ruby_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TOPAZ_ORE = registerKey("topaz_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TOPAZ_ORE_MEDIUM = registerKey("topaz_ore_medium");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TOPAZ_ORE_LARGE = registerKey("topaz_ore_large");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TOPAZ_ORE_BURIED = registerKey("topaz_ore_buried");

    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVAGE_BERRY_BUSH = registerKey("savage_berry_bush");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ALPINE_BERRY_BUSH = registerKey("alpine_berry_bush");

    public static final ResourceKey<ConfiguredFeature<?, ?>> REDWOOD = registerKey("redwood");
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
    public static final ResourceKey<ConfiguredFeature<?, ?>> PINE = registerKey("pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_PINE = registerKey("giant_pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LARCH = registerKey("larch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_LARCH = registerKey("giant_larch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_LARCH_LOG = registerKey("fallen_larch_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PALM = registerKey("palm");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PALM_CLUSTER = registerKey("palm_cluster");
    public static final ResourceKey<ConfiguredFeature<?, ?>> KARST_PILLAR = registerKey("karst_pillar");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVENDER_PATCH = registerKey("lavender_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVENDER_FIELDS_BIRCH = registerKey("lavender_fields_birch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVENDER_FIELDS_OAK = registerKey("lavender_fields_oak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_ACACIA = registerKey("prairie_acacia");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PRAIRIE_BUSH = registerKey("prairie_bush");

    public static final ResourceKey<ConfiguredFeature<?, ?>> WILLOW = registerKey("willow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GREAT_WILLOW = registerKey("great_willow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> POLLARD_WILLOW = registerKey("pollard_willow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOODPLAIN_REED = registerKey("floodplain_reed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOODPLAIN_FLOWERS = registerKey("floodplain_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABYSS_KELP = registerKey("abyss_kelp");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABYSS_DETACHED_ROCK = registerKey("abyss_detached_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABYSS_SEAGRASS = registerKey("abyss_seagrass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARLET_ROCK = registerKey("scarlet_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARLET_SKELETON = registerKey("scarlet_skeleton");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARLET_VENT = registerKey("scarlet_vent");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARLET_MEADOW = registerKey("scarlet_meadow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DROPSTONE = registerKey("dropstone");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIAL_SEABED = registerKey("glacial_seabed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ALGAE_MEADOW = registerKey("algae_meadow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABYSS_FERN = registerKey("abyss_fern");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABYSS_FLOWER = registerKey("abyss_flower");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABYSS_MUSHROOM = registerKey("abyss_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OIL_MEADOW = registerKey("oil_meadow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TOXIC_LAKE = registerKey("toxic_lake");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIDNIGHT_ALGAE = registerKey("midnight_algae");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIDNIGHT_MEADOW = registerKey("midnight_meadow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIDNIGHT_MUSHROOM = registerKey("midnight_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIDNIGHT_VAPOR = registerKey("midnight_vapor");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABYSS_MOSS = registerKey("abyss_moss");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABYSS_MOSS_VEIL = registerKey("abyss_moss_veil");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABYSS_TENDON = registerKey("abyss_tendon");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BASALT_MONUMENT = registerKey("basalt_monument");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLACK_SMOKER = registerKey("black_smoker");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABYSSAL_LAVA_FALL = registerKey("abyssal_lava_fall");
    public static final ResourceKey<ConfiguredFeature<?, ?>> INCANDESCENT_MEADOW = registerKey("incandescent_meadow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OIL_DEPOSIT = registerKey("oil_deposit");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABYSS_SKELETON = registerKey("abyss_skeleton");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SEACRAWLER_WRECK = registerKey("seacrawler_wreck");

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

        List<OreConfiguration.TargetBlockState> topazOres = List.of(
                OreConfiguration.target(stoneReplaceable, OWBlocks.TOPAZ_ORE.get().defaultBlockState()),
                OreConfiguration.target(deepslateReplaceable, OWBlocks.DEEPSLATE_TOPAZ_ORE.get().defaultBlockState())
        );

        register(context, JADE_ORE, Feature.ORE, new OreConfiguration(jadeOres, 5));    // countPerVeins
        register(context, RUBY_ORE, Feature.ORE, new OreConfiguration(rubyOres, 3));
        register(context, TOPAZ_ORE, Feature.ORE, new OreConfiguration(topazOres, 4, 0.5f));
        register(context, TOPAZ_ORE_MEDIUM, Feature.ORE, new OreConfiguration(topazOres, 8, 0.5f));
        register(context, TOPAZ_ORE_LARGE, Feature.ORE, new OreConfiguration(topazOres, 12, 0.7f));
        register(context, TOPAZ_ORE_BURIED, Feature.ORE, new OreConfiguration(topazOres, 8, 1.0f));

        register(context, SAVAGE_BERRY_BUSH, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(OWBlocks.SAVAGE_BERRY_BUSH.get().defaultBlockState().setValue(SavageBerryBushBlock.AGE, Integer.valueOf(3)))), List.of(Blocks.GRASS_BLOCK)));
        register(context, ALPINE_BERRY_BUSH, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(OWBlocks.ALPINE_BERRY_BUSH.get().defaultBlockState().setValue(SavageBerryBushBlock.AGE, Integer.valueOf(3)))), List.of(Blocks.GRASS_BLOCK)));


        createTree(context);
        createEbonyTrees(context);
        createCypressMarsh(context);
        createBaobabSavanna(context);
        createKarstSpires(context);
        createAlpineForest(context);
        createOasis(context);
        createLavenderFields(context);
        createTemperatePrairie(context);
        createFloodplain(context);
        createBioluminescentAbyss(context);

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
                new BaobabTrunkPlacer(4, 1, 0, 1, 1.0F, 3, 2),
                BlockStateProvider.simple(OWBlocks.BAOBAB_LEAVES.get()),
                new BaobabFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), 2),
                new TwoLayersFeatureSize(1, 0, 1))
                .ignoreVines()
                .build());

        register(context, BAOBAB, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.BAOBAB_LOG.get()),
                new BaobabTrunkPlacer(8, 2, 1, 2, 1.8F, 5, 4),
                BlockStateProvider.simple(OWBlocks.BAOBAB_LEAVES.get()),
                new BaobabFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), 2),
                new TwoLayersFeatureSize(1, 1, 1))
                .ignoreVines()
                .build());

        register(context, GIANT_BAOBAB, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.BAOBAB_LOG.get()),
                new BaobabTrunkPlacer(12, 3, 2, 3, 2.7F, 7, 6),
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

    private static void createKarstSpires(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        register(context, PINE, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.PINE_LOG.get()),
                new net.tiew.operationWild.worldgen.tree.trunk.PineTrunkPlacer(9, 3, 1, 1, 2, 4, 4),
                BlockStateProvider.simple(OWBlocks.PINE_LEAVES.get()),
                new net.tiew.operationWild.worldgen.tree.foliage.PineFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0)),
                new TwoLayersFeatureSize(1, 0, 1))
                .ignoreVines()
                .build());

        register(context, GIANT_PINE, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.PINE_LOG.get()),
                new net.tiew.operationWild.worldgen.tree.trunk.PineTrunkPlacer(12, 4, 2, 2, 3, 6, 5),
                BlockStateProvider.simple(OWBlocks.PINE_LEAVES.get()),
                new net.tiew.operationWild.worldgen.tree.foliage.PineFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0)),
                new TwoLayersFeatureSize(1, 1, 2))
                .ignoreVines()
                .build());

        register(context, KARST_PILLAR, OWFeatures.KARST_PILLAR.get(), NoneFeatureConfiguration.INSTANCE);
    }

    private static void createAlpineForest(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        register(context, LARCH, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.LARCH_LOG.get()),
                new LarchTrunkPlacer(14, 4, 2, 1, 0),
                BlockStateProvider.simple(OWBlocks.LARCH_LEAVES.get()),
                new LarchFoliagePlacer(ConstantInt.of(3), UniformInt.of(1, 2), 3),
                new TwoLayersFeatureSize(1, 0, 0))
                .ignoreVines()
                .build());

        register(context, GIANT_LARCH, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.LARCH_LOG.get()),
                new LarchTrunkPlacer(26, 5, 3, 2, 4),
                BlockStateProvider.simple(OWBlocks.LARCH_LEAVES.get()),
                new LarchFoliagePlacer(ConstantInt.of(4), UniformInt.of(2, 3), 6),
                new TwoLayersFeatureSize(1, 0, 0))
                .ignoreVines()
                .build());

        register(context, FALLEN_LARCH_LOG, OWFeatures.FALLEN_LOG.get(),
                new SimpleBlockConfiguration(BlockStateProvider.simple(OWBlocks.LARCH_LOG.get())));
    }

    private static void createBioluminescentAbyss(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        register(context, SCARLET_ROCK, OWFeatures.SCARLET_ROCK.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, SCARLET_SKELETON, OWFeatures.SCARLET_SKELETON.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, SCARLET_VENT, OWFeatures.SCARLET_VENT.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, SCARLET_MEADOW, OWFeatures.SCARLET_MEADOW.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, DROPSTONE, OWFeatures.DROPSTONE.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, GLACIAL_SEABED, OWFeatures.GLACIAL_SEABED.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, ABYSS_KELP, OWFeatures.ABYSS_KELP.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, ABYSS_DETACHED_ROCK, OWFeatures.ABYSS_DETACHED_ROCK.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, ABYSS_SEAGRASS, Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(OWBlocks.ABYSSAL_ALGAE.get())));
        register(context, ALGAE_MEADOW, Feature.RANDOM_PATCH, abyssPatch(OWBlocks.ABYSSAL_ALGAE.get(), 56, 6));
        register(context, ABYSS_FERN, Feature.RANDOM_PATCH, abyssPatch(OWBlocks.ABYSSAL_FERN.get(), 18, 4));
        register(context, ABYSS_FLOWER, Feature.RANDOM_PATCH, abyssPatch(OWBlocks.ABYSSAL_FLOWER.get(), 12, 4));
        register(context, ABYSS_MUSHROOM, Feature.RANDOM_PATCH, abyssPatch(OWBlocks.ABYSSAL_MUSHROOM.get(), 14, 3));
        register(context, OIL_MEADOW, OWFeatures.OIL_MEADOW.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, TOXIC_LAKE, OWFeatures.TOXIC_LAKE.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, MIDNIGHT_ALGAE, OWFeatures.MIDNIGHT_ALGAE.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, MIDNIGHT_MEADOW, OWFeatures.MIDNIGHT_MEADOW.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, MIDNIGHT_MUSHROOM, OWFeatures.MIDNIGHT_MUSHROOM.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, MIDNIGHT_VAPOR, OWFeatures.MIDNIGHT_VAPOR.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, ABYSS_MOSS, OWFeatures.ABYSS_MOSS.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, ABYSS_MOSS_VEIL, OWFeatures.ABYSS_MOSS_VEIL.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, ABYSS_TENDON, OWFeatures.ABYSS_TENDON.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, BASALT_MONUMENT, OWFeatures.BASALT_MONUMENT.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, BLACK_SMOKER, OWFeatures.BLACK_SMOKER.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, ABYSSAL_LAVA_FALL, OWFeatures.ABYSSAL_LAVA_FALL.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, INCANDESCENT_MEADOW, OWFeatures.INCANDESCENT_MEADOW.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, OIL_DEPOSIT, OWFeatures.OIL_DEPOSIT.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, ABYSS_SKELETON, OWFeatures.ABYSS_SKELETON.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, SEACRAWLER_WRECK, OWFeatures.SEACRAWLER_WRECK.get(), NoneFeatureConfiguration.INSTANCE);
    }

    private static void createLavenderFields(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        register(context, LAVENDER_PATCH, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(OWBlocks.LAVENDER.get())),
                List.of(Blocks.GRASS_BLOCK)));

        register(context, LAVENDER_FIELDS_BIRCH, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.BIRCH_LOG),
                new StraightTrunkPlacer(4, 1, 0),
                BlockStateProvider.simple(Blocks.BIRCH_LEAVES),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1))
                .decorators(List.of(new BeehiveDecorator(0.05F)))
                .ignoreVines()
                .build());

        register(context, LAVENDER_FIELDS_OAK, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new StraightTrunkPlacer(4, 2, 0),
                BlockStateProvider.simple(Blocks.OAK_LEAVES),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1))
                .decorators(List.of(new BeehiveDecorator(0.05F)))
                .ignoreVines()
                .build());
    }

    private static void createTemperatePrairie(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        register(context, PRAIRIE_ACACIA, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.ACACIA_LOG),
                new ParasolTrunkPlacer(6, 2, 1, 0.55F),
                BlockStateProvider.simple(Blocks.ACACIA_LEAVES),
                new ParasolFoliagePlacer(UniformInt.of(3, 4), ConstantInt.of(0)),
                new TwoLayersFeatureSize(1, 0, 2))
                .ignoreVines()
                .build());

        register(context, PRAIRIE_BUSH, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.ACACIA_LOG),
                new StraightTrunkPlacer(1, 0, 0),
                BlockStateProvider.simple(Blocks.ACACIA_LEAVES),
                new BushFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), 2),
                new TwoLayersFeatureSize(0, 0, 0))
                .build());
    }

    private static void createFloodplain(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        register(context, WILLOW, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.WILLOW_LOG.get()),
                new WillowTrunkPlacer(7, 2, 2, 1, 4, 4, false),
                BlockStateProvider.simple(OWBlocks.WILLOW_LEAVES.get()),
                new WillowFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), 2),
                new TwoLayersFeatureSize(1, 0, 1))
                .ignoreVines()
                .build());

        register(context, GREAT_WILLOW, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.WILLOW_LOG.get()),
                new WillowTrunkPlacer(11, 3, 2, 2, 6, 6, false),
                BlockStateProvider.simple(OWBlocks.WILLOW_LEAVES.get()),
                new WillowFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), 2),
                new TwoLayersFeatureSize(1, 1, 2))
                .decorators(List.of(
                        new AlterGroundDecorator(new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.MUD.defaultBlockState(), 2)
                                .add(Blocks.ROOTED_DIRT.defaultBlockState(), 2)
                                .add(Blocks.COARSE_DIRT.defaultBlockState(), 1)))))
                .ignoreVines()
                .build());

        register(context, POLLARD_WILLOW, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.WILLOW_LOG.get()),
                new WillowTrunkPlacer(3, 1, 0, 1, 0, 1, true),
                BlockStateProvider.simple(OWBlocks.WILLOW_LEAVES.get()),
                new WillowFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 1))
                .ignoreVines()
                .build());

        register(context, FLOODPLAIN_REED, Feature.RANDOM_PATCH, new RandomPatchConfiguration(96, 5, 1,
                PlacementUtils.filtered(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(OWBlocks.REED.get())),
                        BlockPredicate.allOf(
                                BlockPredicate.anyOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.matchesFluids(Fluids.WATER)),
                                BlockPredicate.wouldSurvive(OWBlocks.REED.get().defaultBlockState(), Vec3i.ZERO)))));

        register(context, FLOODPLAIN_FLOWERS, Feature.RANDOM_PATCH, FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(Blocks.CORNFLOWER.defaultBlockState(), 3)
                        .add(Blocks.ALLIUM.defaultBlockState(), 2)
                        .add(Blocks.OXEYE_DAISY.defaultBlockState(), 1))),
                List.of(Blocks.GRASS_BLOCK)));
    }

    private static void createOasis(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        register(context, PALM, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.PALM_LOG.get()),
                new net.tiew.operationWild.worldgen.tree.trunk.PalmTrunkPlacer(7, 4, 3, 1, 4),
                BlockStateProvider.simple(OWBlocks.PALM_LEAVES.get()),
                new net.tiew.operationWild.worldgen.tree.foliage.PalmFoliagePlacer(net.minecraft.util.valueproviders.UniformInt.of(3, 4), ConstantInt.of(0), 0.35F, 0.85F),
                new TwoLayersFeatureSize(1, 0, 1))
                .ignoreVines()
                .build());

        register(context, PALM_CLUSTER, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(OWBlocks.PALM_LOG.get()),
                new net.tiew.operationWild.worldgen.tree.trunk.PalmTrunkPlacer(9, 4, 2, 3, 4),
                BlockStateProvider.simple(OWBlocks.PALM_LEAVES.get()),
                new net.tiew.operationWild.worldgen.tree.foliage.PalmFoliagePlacer(ConstantInt.of(4), ConstantInt.of(0), 0.3F, 0.85F),
                new TwoLayersFeatureSize(1, 1, 2))
                .ignoreVines()
                .build());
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

    private static RandomPatchConfiguration abyssPatch(net.minecraft.world.level.block.Block plant, int tries, int spread) {
        return new RandomPatchConfiguration(tries, spread, 2, PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(plant)),
                BlockPredicate.allOf(BlockPredicate.matchesBlocks(Blocks.WATER), BlockPredicate.not(BlockPredicate.matchesBlocks(net.minecraft.core.Direction.DOWN.getNormal(), OWBlocks.MIDNIGHT_ROCK.get(), OWBlocks.SCORCHED_ROCK.get(), OWBlocks.INCANDESCENT_ROCK.get())), BlockPredicate.wouldSurvive(plant.defaultBlockState(), net.minecraft.core.BlockPos.ZERO))));
    }
}
