package net.tiew.operationWild.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;

import java.util.List;

public class OWPlacedFeatures {
    public static final ResourceKey<PlacedFeature> JADE_ORE_PLACED = registerKey("jade_ore_placed");
    public static final ResourceKey<PlacedFeature> RUBY_ORE_PLACED = registerKey("ruby_ore_placed");

    public static final ResourceKey<PlacedFeature> SAVAGE_BERRY_BUSH_PLACED = registerKey("savage_berry_bush_placed");

    public static final ResourceKey<PlacedFeature> REDWOOD_TREE_PLACED = registerKey("redwood_tree_placed");
    public static final ResourceKey<PlacedFeature> DEEP_TRENCH_PLACED = registerKey("deep_trench_placed");
    public static final ResourceKey<PlacedFeature> EBONY_PLACED = registerKey("ebony_placed");
    public static final ResourceKey<PlacedFeature> GIANT_EBONY_PLACED = registerKey("giant_ebony_placed");
    public static final ResourceKey<PlacedFeature> RAINFOREST_BUSH_PLACED = registerKey("rainforest_bush_placed");
    public static final ResourceKey<PlacedFeature> RAINFOREST_GRASS_PLACED = registerKey("rainforest_grass_placed");
    public static final ResourceKey<PlacedFeature> RAINFOREST_LARGE_FERN_PLACED = registerKey("rainforest_large_fern_placed");
    public static final ResourceKey<PlacedFeature> RAINFOREST_MOSS_CARPET_PLACED = registerKey("rainforest_moss_carpet_placed");
    public static final ResourceKey<PlacedFeature> CYPRESS_PLACED = registerKey("cypress_placed");
    public static final ResourceKey<PlacedFeature> GIANT_CYPRESS_PLACED = registerKey("giant_cypress_placed");
    public static final ResourceKey<PlacedFeature> CYPRESS_STUMP_PLACED = registerKey("cypress_stump_placed");
    public static final ResourceKey<PlacedFeature> FALLEN_CYPRESS_LOG_PLACED = registerKey("fallen_cypress_log_placed");
    public static final ResourceKey<PlacedFeature> MARSH_GRASS_PLACED = registerKey("marsh_grass_placed");
    public static final ResourceKey<PlacedFeature> MARSH_TALL_GRASS_PLACED = registerKey("marsh_tall_grass_placed");
    public static final ResourceKey<PlacedFeature> MARSH_LARGE_FERN_PLACED = registerKey("marsh_large_fern_placed");
    public static final ResourceKey<PlacedFeature> MARSH_MOSS_CARPET_PLACED = registerKey("marsh_moss_carpet_placed");
    public static final ResourceKey<PlacedFeature> MARSH_LILY_PAD_PLACED = registerKey("marsh_lily_pad_placed");
    public static final ResourceKey<PlacedFeature> BAOBAB_PLACED = registerKey("baobab_placed");
    public static final ResourceKey<PlacedFeature> GIANT_BAOBAB_PLACED = registerKey("giant_baobab_placed");
    public static final ResourceKey<PlacedFeature> SAVANNA_ACACIA_PLACED = registerKey("savanna_acacia_placed");
    public static final ResourceKey<PlacedFeature> TERMITE_MOUND_PLACED = registerKey("termite_mound_placed");
    public static final ResourceKey<PlacedFeature> BAOBAB_SAVANNA_GRASS_PLACED = registerKey("baobab_savanna_grass_placed");
    public static final ResourceKey<PlacedFeature> BAOBAB_SAVANNA_TALL_GRASS_PLACED = registerKey("baobab_savanna_tall_grass_placed");
    public static final ResourceKey<PlacedFeature> BAOBAB_SAVANNA_DEAD_BUSH_PLACED = registerKey("baobab_savanna_dead_bush_placed");

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);
        registerRainforest(context);
        registerCypressMarsh(context);
        registerBaobabSavanna(context);

        register(context, JADE_ORE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.JADE_ORE),
                OWOrePlacement.commonOrePlacement(8, HeightRangePlacement.triangle(VerticalAnchor.absolute(-30), VerticalAnchor.absolute(40))));

        register(context, RUBY_ORE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.RUBY_ORE),
                OWOrePlacement.commonOrePlacement(6, HeightRangePlacement.triangle(VerticalAnchor.absolute(-50), VerticalAnchor.absolute(10))));

        register(context, SAVAGE_BERRY_BUSH_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.SAVAGE_BERRY_BUSH),
                List.of(RarityFilter.onAverageOnceEvery(32), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));

        // Pas de BiomeFilter → tourne dans Mine Field ET DEEP_COLD_OCEAN pour fondre les deux côtés
        register(context, DEEP_TRENCH_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.DEEP_TRENCH),
                List.of(CountPlacement.of(1)));

        register(context, REDWOOD_TREE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.REDWOOD),
                List.of(
                        CountPlacement.of(3),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BlockPredicateFilter.forPredicate(BlockPredicate.anyOf(
                                BlockPredicate.matchesTag(Direction.DOWN.getNormal(), BlockTags.DIRT),
                                BlockPredicate.matchesBlocks(Direction.DOWN.getNormal(), Blocks.PACKED_MUD))),
                        BlockPredicateFilter.forPredicate(BlockPredicate.not(BlockPredicate.anyOf(
                                BlockPredicate.matchesBlocks(Direction.NORTH.getNormal(), Blocks.WATER),
                                BlockPredicate.matchesBlocks(Direction.SOUTH.getNormal(), Blocks.WATER),
                                BlockPredicate.matchesBlocks(Direction.EAST.getNormal(), Blocks.WATER),
                                BlockPredicate.matchesBlocks(Direction.WEST.getNormal(), Blocks.WATER),
                                BlockPredicate.matchesBlocks(Direction.UP.getNormal(), Blocks.WATER),
                                BlockPredicate.matchesBlocks(Direction.DOWN.getNormal(), Blocks.WATER)
                        ))),
                        BiomeFilter.biome()
                ));
    }

    private static void registerRainforest(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, EBONY_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.EBONY),
                treePlacement(PlacementUtils.countExtra(6, 0.5F, 2)));
        register(context, GIANT_EBONY_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.GIANT_EBONY),
                treePlacement(PlacementUtils.countExtra(0, 0.5F, 1)));
        register(context, RAINFOREST_BUSH_PLACED, configuredFeatures.getOrThrow(TreeFeatures.JUNGLE_BUSH),
                treePlacement(CountPlacement.of(4)));

        register(context, RAINFOREST_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_GRASS_JUNGLE),
                groundPlacement(28));
        register(context, RAINFOREST_LARGE_FERN_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                groundPlacement(4));
        register(context, RAINFOREST_MOSS_CARPET_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.RAINFOREST_MOSS_CARPET),
                groundPlacement(3));
    }

    private static void registerCypressMarsh(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, GIANT_CYPRESS_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.GIANT_CYPRESS),
                marshTreePlacement(PlacementUtils.countExtra(0, 0.25F, 1)));
        register(context, CYPRESS_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.CYPRESS),
                marshTreePlacement(PlacementUtils.countExtra(5, 0.5F, 2)));
        register(context, CYPRESS_STUMP_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.CYPRESS_STUMP),
                marshTreePlacement(CountPlacement.of(2)));
        register(context, FALLEN_CYPRESS_LOG_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.FALLEN_CYPRESS_LOG),
                List.of(CountPlacement.of(3), InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(4),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), BiomeFilter.biome()));

        register(context, MARSH_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_GRASS),
                groundPlacement(10));
        register(context, MARSH_TALL_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                groundPlacement(2));
        register(context, MARSH_LARGE_FERN_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                groundPlacement(2));
        register(context, MARSH_MOSS_CARPET_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.RAINFOREST_MOSS_CARPET),
                groundPlacement(2));
        register(context, MARSH_LILY_PAD_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_WATERLILY),
                waterSurfacePlacement(12));
    }

    private static void registerBaobabSavanna(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, GIANT_BAOBAB_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.GIANT_BAOBAB),
                savannaTreePlacement(RarityFilter.onAverageOnceEvery(5)));
        register(context, BAOBAB_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.BAOBAB),
                savannaTreePlacement(PlacementUtils.countExtra(0, 0.5F, 1)));
        register(context, SAVANNA_ACACIA_PLACED, configuredFeatures.getOrThrow(TreeFeatures.ACACIA),
                savannaTreePlacement(PlacementUtils.countExtra(0, 0.25F, 1)));
        register(context, TERMITE_MOUND_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.TERMITE_MOUND),
                List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(0),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome()));

        register(context, BAOBAB_SAVANNA_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_GRASS),
                groundPlacement(12));
        register(context, BAOBAB_SAVANNA_TALL_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                groundPlacement(4));
        register(context, BAOBAB_SAVANNA_DEAD_BUSH_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_DEAD_BUSH),
                groundPlacement(1));
    }

    private static List<PlacementModifier> savannaTreePlacement(PlacementModifier count) {
        return List.of(
                count,
                InSquarePlacement.spread(),
                SurfaceWaterDepthFilter.forMaxDepth(0),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                PlacementUtils.filteredByBlockSurvival(OWBlocks.BAOBAB_SAPLING.get()),
                BiomeFilter.biome());
    }

    private static List<PlacementModifier> marshTreePlacement(PlacementModifier count) {
        return List.of(
                count,
                InSquarePlacement.spread(),
                SurfaceWaterDepthFilter.forMaxDepth(2),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR),
                PlacementUtils.filteredByBlockSurvival(OWBlocks.CYPRESS_SAPLING.get()),
                BiomeFilter.biome());
    }

    private static List<PlacementModifier> waterSurfacePlacement(int count) {
        return List.of(
                CountPlacement.of(count),
                InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                BiomeFilter.biome());
    }

    private static List<PlacementModifier> treePlacement(PlacementModifier count) {
        return List.of(
                count,
                InSquarePlacement.spread(),
                SurfaceWaterDepthFilter.forMaxDepth(0),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                PlacementUtils.filteredByBlockSurvival(OWBlocks.EBONY_SAPLING.get()),
                BiomeFilter.biome());
    }

    private static List<PlacementModifier> groundPlacement(int count) {
        return List.of(
                CountPlacement.of(count),
                InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                BiomeFilter.biome());
    }

    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, name));
    }

    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<ConfiguredFeature<?, ?>> configuration, List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }
}
