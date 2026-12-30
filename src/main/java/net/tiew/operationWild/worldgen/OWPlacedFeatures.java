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
import net.minecraft.data.worldgen.features.AquaticFeatures;

import java.util.List;

public class OWPlacedFeatures {
    public static final ResourceKey<PlacedFeature> JADE_ORE_PLACED = registerKey("jade_ore_placed");
    public static final ResourceKey<PlacedFeature> RUBY_ORE_PLACED = registerKey("ruby_ore_placed");
    public static final ResourceKey<PlacedFeature> TOPAZ_ORE_PLACED = registerKey("topaz_ore_placed");
    public static final ResourceKey<PlacedFeature> TOPAZ_ORE_MEDIUM_PLACED = registerKey("topaz_ore_medium_placed");
    public static final ResourceKey<PlacedFeature> TOPAZ_ORE_LARGE_PLACED = registerKey("topaz_ore_large_placed");
    public static final ResourceKey<PlacedFeature> TOPAZ_ORE_BURIED_PLACED = registerKey("topaz_ore_buried_placed");
    public static final ResourceKey<PlacedFeature> DEEP_DIAMOND_ORE_PLACED = registerKey("deep_diamond_ore_placed");
    public static final ResourceKey<PlacedFeature> DEEP_DIAMOND_ORE_MEDIUM_PLACED = registerKey("deep_diamond_ore_medium_placed");
    public static final ResourceKey<PlacedFeature> DEEP_DIAMOND_ORE_BURIED_PLACED = registerKey("deep_diamond_ore_buried_placed");
    public static final ResourceKey<PlacedFeature> DEEP_DIAMOND_ORE_LARGE_PLACED = registerKey("deep_diamond_ore_large_placed");
    public static final ResourceKey<PlacedFeature> DEEP_REDSTONE_ORE_PLACED = registerKey("deep_redstone_ore_placed");
    public static final ResourceKey<PlacedFeature> DEEP_LAPIS_ORE_PLACED = registerKey("deep_lapis_ore_placed");
    public static final ResourceKey<PlacedFeature> DEEP_GOLD_ORE_PLACED = registerKey("deep_gold_ore_placed");
    public static final ResourceKey<PlacedFeature> DEEP_IRON_ORE_PLACED = registerKey("deep_iron_ore_placed");
    public static final ResourceKey<PlacedFeature> DEEP_TUFF_PLACED = registerKey("deep_tuff_placed");
    public static final ResourceKey<PlacedFeature> DEEP_TOPAZ_ORE_PLACED = registerKey("deep_topaz_ore_placed");
    public static final ResourceKey<PlacedFeature> DEEP_TOPAZ_ORE_BURIED_PLACED = registerKey("deep_topaz_ore_buried_placed");
    public static final ResourceKey<PlacedFeature> DEEP_TOPAZ_ORE_LARGE_PLACED = registerKey("deep_topaz_ore_large_placed");
    public static final ResourceKey<PlacedFeature> DEEP_RUBY_ORE_PLACED = registerKey("deep_ruby_ore_placed");
    public static final ResourceKey<PlacedFeature> DEEP_JADE_ORE_PLACED = registerKey("deep_jade_ore_placed");
    public static final List<ResourceKey<PlacedFeature>> DEEP_ORES = List.of(DEEP_DIAMOND_ORE_PLACED, DEEP_DIAMOND_ORE_MEDIUM_PLACED, DEEP_DIAMOND_ORE_BURIED_PLACED, DEEP_DIAMOND_ORE_LARGE_PLACED, DEEP_REDSTONE_ORE_PLACED, DEEP_LAPIS_ORE_PLACED, DEEP_GOLD_ORE_PLACED, DEEP_IRON_ORE_PLACED, DEEP_TUFF_PLACED, DEEP_TOPAZ_ORE_PLACED, DEEP_TOPAZ_ORE_BURIED_PLACED, DEEP_TOPAZ_ORE_LARGE_PLACED, DEEP_RUBY_ORE_PLACED, DEEP_JADE_ORE_PLACED);
    private static final int DEEP_ORE_BOTTOM = OWWorldDepth.MIN_Y + 4;

    public static final ResourceKey<PlacedFeature> SAVAGE_BERRY_BUSH_PLACED = registerKey("savage_berry_bush_placed");

    public static final ResourceKey<PlacedFeature> REDWOOD_TREE_PLACED = registerKey("redwood_tree_placed");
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
    public static final ResourceKey<PlacedFeature> KARST_PILLAR_PLACED = registerKey("karst_pillar_placed");
    public static final ResourceKey<PlacedFeature> KARST_PINE_PLACED = registerKey("karst_pine_placed");
    public static final ResourceKey<PlacedFeature> ALPINE_GIANT_LARCH_PLACED = registerKey("alpine_giant_larch_placed");
    public static final ResourceKey<PlacedFeature> ALPINE_LARCH_PLACED = registerKey("alpine_larch_placed");
    public static final ResourceKey<PlacedFeature> ALPINE_FALLEN_LOG_PLACED = registerKey("alpine_fallen_log_placed");
    public static final ResourceKey<PlacedFeature> ALPINE_GRASS_PLACED = registerKey("alpine_grass_placed");
    public static final ResourceKey<PlacedFeature> ALPINE_LARGE_FERN_PLACED = registerKey("alpine_large_fern_placed");
    public static final ResourceKey<PlacedFeature> ALPINE_BERRY_BUSH_PLACED = registerKey("alpine_berry_bush_placed");
    public static final ResourceKey<PlacedFeature> ALPINE_MOSS_CARPET_PLACED = registerKey("alpine_moss_carpet_placed");
    public static final ResourceKey<PlacedFeature> OASIS_PALM_PLACED = registerKey("oasis_palm_placed");
    public static final ResourceKey<PlacedFeature> OASIS_PALM_CLUSTER_PLACED = registerKey("oasis_palm_cluster_placed");
    public static final ResourceKey<PlacedFeature> OASIS_SAND_PALM_PLACED = registerKey("oasis_sand_palm_placed");
    public static final ResourceKey<PlacedFeature> OASIS_GRASS_PLACED = registerKey("oasis_grass_placed");
    public static final ResourceKey<PlacedFeature> OASIS_TALL_GRASS_PLACED = registerKey("oasis_tall_grass_placed");
    public static final ResourceKey<PlacedFeature> OASIS_SUGAR_CANE_PLACED = registerKey("oasis_sugar_cane_placed");
    public static final ResourceKey<PlacedFeature> OASIS_DEAD_BUSH_PLACED = registerKey("oasis_dead_bush_placed");
    public static final ResourceKey<PlacedFeature> OASIS_CACTUS_PLACED = registerKey("oasis_cactus_placed");
    public static final ResourceKey<PlacedFeature> OASIS_SEAGRASS_PLACED = registerKey("oasis_seagrass_placed");
    public static final ResourceKey<PlacedFeature> KARST_JUNGLE_TREE_PLACED = registerKey("karst_jungle_tree_placed");
    public static final ResourceKey<PlacedFeature> KARST_BUSH_PLACED = registerKey("karst_bush_placed");
    public static final ResourceKey<PlacedFeature> KARST_BAMBOO_PLACED = registerKey("karst_bamboo_placed");
    public static final ResourceKey<PlacedFeature> KARST_GRASS_PLACED = registerKey("karst_grass_placed");
    public static final ResourceKey<PlacedFeature> KARST_LARGE_FERN_PLACED = registerKey("karst_large_fern_placed");
    public static final ResourceKey<PlacedFeature> KARST_LILY_PAD_PLACED = registerKey("karst_lily_pad_placed");
    public static final ResourceKey<PlacedFeature> KARST_SEAGRASS_PLACED = registerKey("karst_seagrass_placed");
    public static final ResourceKey<PlacedFeature> BAOBAB_SAVANNA_GRASS_PLACED = registerKey("baobab_savanna_grass_placed");
    public static final ResourceKey<PlacedFeature> BAOBAB_SAVANNA_TALL_GRASS_PLACED = registerKey("baobab_savanna_tall_grass_placed");
    public static final ResourceKey<PlacedFeature> BAOBAB_SAVANNA_DEAD_BUSH_PLACED = registerKey("baobab_savanna_dead_bush_placed");
    public static final ResourceKey<PlacedFeature> WILLOW_GROVE_PLACED = registerKey("willow_grove_placed");
    public static final ResourceKey<PlacedFeature> GREAT_WILLOW_PLACED = registerKey("great_willow_placed");
    public static final ResourceKey<PlacedFeature> LONE_WILLOW_PLACED = registerKey("lone_willow_placed");
    public static final ResourceKey<PlacedFeature> POLLARD_WILLOW_PLACED = registerKey("pollard_willow_placed");
    public static final ResourceKey<PlacedFeature> FLOODPLAIN_OAK_PLACED = registerKey("floodplain_oak_placed");
    public static final ResourceKey<PlacedFeature> FLOODPLAIN_REED_WATER_PLACED = registerKey("floodplain_reed_water_placed");
    public static final ResourceKey<PlacedFeature> FLOODPLAIN_REED_LAND_PLACED = registerKey("floodplain_reed_land_placed");
    public static final ResourceKey<PlacedFeature> FLOODPLAIN_LILY_PAD_PLACED = registerKey("floodplain_lily_pad_placed");
    public static final ResourceKey<PlacedFeature> FLOODPLAIN_SEAGRASS_PLACED = registerKey("floodplain_seagrass_placed");
    public static final ResourceKey<PlacedFeature> FLOODPLAIN_GRASS_PLACED = registerKey("floodplain_grass_placed");
    public static final ResourceKey<PlacedFeature> FLOODPLAIN_TALL_GRASS_PLACED = registerKey("floodplain_tall_grass_placed");
    public static final ResourceKey<PlacedFeature> FLOODPLAIN_FLOWERS_PLACED = registerKey("floodplain_flowers_placed");
    public static final ResourceKey<PlacedFeature> LAVENDER_FIELDS_OAK_PLACED = registerKey("lavender_fields_oak_placed");
    public static final ResourceKey<PlacedFeature> LAVENDER_FIELDS_BIRCH_PLACED = registerKey("lavender_fields_birch_placed");
    public static final ResourceKey<PlacedFeature> LAVENDER_PATCH_PLACED = registerKey("lavender_patch_placed");
    public static final ResourceKey<PlacedFeature> LAVENDER_FIELDS_GRASS_PLACED = registerKey("lavender_fields_grass_placed");
    public static final ResourceKey<PlacedFeature> LAVENDER_FIELDS_TALL_GRASS_PLACED = registerKey("lavender_fields_tall_grass_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_ACACIA_PLACED = registerKey("prairie_acacia_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_BUSH_PLACED = registerKey("prairie_bush_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_TALL_GRASS_PLACED = registerKey("prairie_tall_grass_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_GRASS_PLACED = registerKey("prairie_grass_placed");
    public static final ResourceKey<PlacedFeature> PRAIRIE_DEAD_BUSH_PLACED = registerKey("prairie_dead_bush_placed");

    public static final ResourceKey<PlacedFeature> ARCHIPELAGO_OAK_PLACED = registerKey("archipelago_oak_placed");
    public static final ResourceKey<PlacedFeature> ARCHIPELAGO_JUNGLE_TREE_PLACED = registerKey("archipelago_jungle_tree_placed");
    public static final ResourceKey<PlacedFeature> ARCHIPELAGO_ACACIA_PLACED = registerKey("archipelago_acacia_placed");
    public static final ResourceKey<PlacedFeature> ARCHIPELAGO_BUSH_PLACED = registerKey("archipelago_bush_placed");
    public static final ResourceKey<PlacedFeature> ARCHIPELAGO_GRASS_PLACED = registerKey("archipelago_grass_placed");
    public static final ResourceKey<PlacedFeature> ARCHIPELAGO_TALL_GRASS_PLACED = registerKey("archipelago_tall_grass_placed");
    public static final ResourceKey<PlacedFeature> ARCHIPELAGO_DEAD_BUSH_PLACED = registerKey("archipelago_dead_bush_placed");
    public static final ResourceKey<PlacedFeature> ARCHIPELAGO_CACTUS_PLACED = registerKey("archipelago_cactus_placed");
    public static final ResourceKey<PlacedFeature> ARCHIPELAGO_CORAL_PLACED = registerKey("archipelago_coral_placed");
    public static final ResourceKey<PlacedFeature> ARCHIPELAGO_SEAGRASS_PLACED = registerKey("archipelago_seagrass_placed");
    public static final ResourceKey<PlacedFeature> ARCHIPELAGO_SEA_PICKLE_PLACED = registerKey("archipelago_sea_pickle_placed");

    public static final ResourceKey<PlacedFeature> ABYSS_KELP_PLACED = registerKey("abyss_kelp_placed");
    public static final ResourceKey<PlacedFeature> ABYSS_DETACHED_ROCK_PLACED = registerKey("abyss_detached_rock_placed");
    public static final ResourceKey<PlacedFeature> ABYSS_SEAGRASS_PLACED = registerKey("abyss_seagrass_placed");
    public static final ResourceKey<PlacedFeature> SCARLET_ROCK_PLACED = registerKey("scarlet_rock_placed");
    public static final ResourceKey<PlacedFeature> SCARLET_SKELETON_PLACED = registerKey("scarlet_skeleton_placed");
    public static final ResourceKey<PlacedFeature> SCARLET_VENT_PLACED = registerKey("scarlet_vent_placed");
    public static final ResourceKey<PlacedFeature> SCARLET_MEADOW_PLACED = registerKey("scarlet_meadow_placed");
    public static final ResourceKey<PlacedFeature> DROPSTONE_PLACED = registerKey("dropstone_placed");
    public static final ResourceKey<PlacedFeature> GLACIAL_SEABED_PLACED = registerKey("glacial_seabed_placed");
    public static final ResourceKey<PlacedFeature> ALGAE_MEADOW_PLACED = registerKey("algae_meadow_placed");
    public static final ResourceKey<PlacedFeature> ABYSS_FERN_PLACED = registerKey("abyss_fern_placed");
    public static final ResourceKey<PlacedFeature> ABYSS_FLOWER_PLACED = registerKey("abyss_flower_placed");
    public static final ResourceKey<PlacedFeature> ABYSS_MUSHROOM_PLACED = registerKey("abyss_mushroom_placed");
    public static final ResourceKey<PlacedFeature> OIL_MEADOW_PLACED = registerKey("oil_meadow_placed");
    public static final ResourceKey<PlacedFeature> TOXIC_LAKE_PLACED = registerKey("toxic_lake_placed");
    public static final ResourceKey<PlacedFeature> MIDNIGHT_ALGAE_PLACED = registerKey("midnight_algae_placed");
    public static final ResourceKey<PlacedFeature> MIDNIGHT_MEADOW_PLACED = registerKey("midnight_meadow_placed");
    public static final ResourceKey<PlacedFeature> MIDNIGHT_MUSHROOM_PLACED = registerKey("midnight_mushroom_placed");
    public static final ResourceKey<PlacedFeature> MIDNIGHT_VAPOR_PLACED = registerKey("midnight_vapor_placed");
    public static final ResourceKey<PlacedFeature> ABYSS_MOSS_PLACED = registerKey("abyss_moss_placed");
    public static final ResourceKey<PlacedFeature> ABYSS_MOSS_VEIL_PLACED = registerKey("abyss_moss_veil_placed");
    public static final ResourceKey<PlacedFeature> ABYSS_TENDON_PLACED = registerKey("abyss_tendon_placed");
    public static final ResourceKey<PlacedFeature> BASALT_MONUMENT_PLACED = registerKey("basalt_monument_placed");
    public static final ResourceKey<PlacedFeature> BLACK_SMOKER_PLACED = registerKey("black_smoker_placed");
    public static final ResourceKey<PlacedFeature> ABYSSAL_LAVA_FALL_PLACED = registerKey("abyssal_lava_fall_placed");
    public static final ResourceKey<PlacedFeature> INCANDESCENT_MEADOW_PLACED = registerKey("incandescent_meadow_placed");
    public static final ResourceKey<PlacedFeature> OIL_DEPOSIT_PLACED = registerKey("oil_deposit_placed");
    public static final ResourceKey<PlacedFeature> ABYSS_SKELETON_PLACED = registerKey("abyss_skeleton_placed");
    public static final ResourceKey<PlacedFeature> SEACRAWLER_WRECK_PLACED = registerKey("seacrawler_wreck_placed");

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);
        registerRainforest(context);
        registerCypressMarsh(context);
        registerBaobabSavanna(context);
        registerKarstSpires(context);
        registerAlpineForest(context);
        registerOasis(context);
        registerLavenderFields(context);
        registerTemperatePrairie(context);
        registerFloodplain(context);
        registerVolcanicArchipelago(context);
        registerBioluminescentAbyss(context);

        register(context, JADE_ORE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.JADE_ORE),
                OWOrePlacement.commonOrePlacement(8, HeightRangePlacement.triangle(VerticalAnchor.absolute(-30), VerticalAnchor.absolute(40))));

        register(context, RUBY_ORE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.RUBY_ORE),
                OWOrePlacement.commonOrePlacement(6, HeightRangePlacement.triangle(VerticalAnchor.absolute(-50), VerticalAnchor.absolute(10))));

        register(context, TOPAZ_ORE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.TOPAZ_ORE),
                OWOrePlacement.commonOrePlacement(7, HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));
        register(context, TOPAZ_ORE_MEDIUM_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.TOPAZ_ORE_MEDIUM),
                OWOrePlacement.commonOrePlacement(2, HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-4))));
        register(context, TOPAZ_ORE_LARGE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.TOPAZ_ORE_LARGE),
                OWOrePlacement.rareOrePlacement(9, HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));
        register(context, TOPAZ_ORE_BURIED_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.TOPAZ_ORE_BURIED),
                OWOrePlacement.commonOrePlacement(4, HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));

        register(context, DEEP_DIAMOND_ORE_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.OreFeatures.ORE_DIAMOND_SMALL), OWOrePlacement.commonOrePlacement(7, deepRange(-128)));
        register(context, DEEP_DIAMOND_ORE_MEDIUM_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.OreFeatures.ORE_DIAMOND_MEDIUM), OWOrePlacement.commonOrePlacement(3, deepRange(-128)));
        register(context, DEEP_DIAMOND_ORE_BURIED_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.OreFeatures.ORE_DIAMOND_BURIED), OWOrePlacement.commonOrePlacement(4, deepRange(-128)));
        register(context, DEEP_DIAMOND_ORE_LARGE_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.OreFeatures.ORE_DIAMOND_LARGE), OWOrePlacement.rareOrePlacement(7, deepRange(-128)));
        register(context, DEEP_REDSTONE_ORE_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.OreFeatures.ORE_REDSTONE), OWOrePlacement.commonOrePlacement(12, deepRange(-90)));
        register(context, DEEP_LAPIS_ORE_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.OreFeatures.ORE_LAPIS_BURIED), OWOrePlacement.commonOrePlacement(6, deepRange(-66)));
        register(context, DEEP_GOLD_ORE_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.OreFeatures.ORE_GOLD_BURIED), OWOrePlacement.commonOrePlacement(6, deepRange(-66)));
        register(context, DEEP_IRON_ORE_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.OreFeatures.ORE_IRON_SMALL), OWOrePlacement.commonOrePlacement(13, deepRange(-66)));
        register(context, DEEP_TUFF_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.OreFeatures.ORE_TUFF), OWOrePlacement.commonOrePlacement(4, deepRange(-66)));
        register(context, DEEP_TOPAZ_ORE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.TOPAZ_ORE), OWOrePlacement.commonOrePlacement(5, deepRange(-128)));
        register(context, DEEP_TOPAZ_ORE_BURIED_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.TOPAZ_ORE_BURIED), OWOrePlacement.commonOrePlacement(4, deepRange(-128)));
        register(context, DEEP_TOPAZ_ORE_LARGE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.TOPAZ_ORE_LARGE), OWOrePlacement.rareOrePlacement(7, deepRange(-128)));
        register(context, DEEP_RUBY_ORE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.RUBY_ORE), OWOrePlacement.commonOrePlacement(6, deepRange(-66)));
        register(context, DEEP_JADE_ORE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.JADE_ORE), OWOrePlacement.commonOrePlacement(6, deepRange(-66)));

        register(context, SAVAGE_BERRY_BUSH_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.SAVAGE_BERRY_BUSH),
                List.of(RarityFilter.onAverageOnceEvery(6), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), BiomeFilter.biome()));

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
                savannaTreePlacement(RarityFilter.onAverageOnceEvery(14)));
        register(context, BAOBAB_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.BAOBAB),
                savannaTreePlacement(RarityFilter.onAverageOnceEvery(7)));
        register(context, SAVANNA_ACACIA_PLACED, configuredFeatures.getOrThrow(TreeFeatures.ACACIA),
                savannaTreePlacement(RarityFilter.onAverageOnceEvery(10)));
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

    private static void registerKarstSpires(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, KARST_PILLAR_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.KARST_PILLAR),
                List.of(PlacementUtils.countExtra(0, 0.5F, 1),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome()));
        register(context, KARST_PINE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.PINE),
                karstTreePlacement(RarityFilter.onAverageOnceEvery(3), OWBlocks.PINE_SAPLING.get()));
        register(context, KARST_JUNGLE_TREE_PLACED, configuredFeatures.getOrThrow(TreeFeatures.JUNGLE_TREE_NO_VINE),
                karstTreePlacement(PlacementUtils.countExtra(0, 0.5F, 1), Blocks.JUNGLE_SAPLING));
        register(context, KARST_BUSH_PLACED, configuredFeatures.getOrThrow(TreeFeatures.JUNGLE_BUSH),
                karstTreePlacement(PlacementUtils.countExtra(3, 0.5F, 2), Blocks.JUNGLE_SAPLING));
        register(context, KARST_BAMBOO_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.BAMBOO_SOME_PODZOL),
                List.of(NoiseBasedCountPlacement.of(40, 24.0D, -0.45D), InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(0),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), BiomeFilter.biome()));
        register(context, KARST_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_GRASS_JUNGLE),
                groundPlacement(14));
        register(context, KARST_LARGE_FERN_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                groundPlacement(3));
        register(context, KARST_LILY_PAD_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_WATERLILY),
                waterSurfacePlacement(3));
        register(context, KARST_SEAGRASS_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.AquaticFeatures.SEAGRASS_SHORT),
                List.of(InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG),
                        CountPlacement.of(40), BiomeFilter.biome()));
    }

    private static void registerAlpineForest(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, ALPINE_GIANT_LARCH_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.GIANT_LARCH),
                karstTreePlacement(PlacementUtils.countExtra(3, 0.5F, 1), OWBlocks.LARCH_SAPLING.get()));
        register(context, ALPINE_LARCH_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.LARCH),
                karstTreePlacement(PlacementUtils.countExtra(14, 0.5F, 4), OWBlocks.LARCH_SAPLING.get()));
        register(context, ALPINE_FALLEN_LOG_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.FALLEN_LARCH_LOG),
                karstTreePlacement(RarityFilter.onAverageOnceEvery(3), OWBlocks.LARCH_SAPLING.get()));
        register(context, ALPINE_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_TAIGA_GRASS),
                groundPlacement(8));
        register(context, ALPINE_LARGE_FERN_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_LARGE_FERN),
                groundPlacement(3));
        register(context, ALPINE_BERRY_BUSH_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ALPINE_BERRY_BUSH),
                List.of(RarityFilter.onAverageOnceEvery(6), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), BiomeFilter.biome()));
        register(context, ALPINE_MOSS_CARPET_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.RAINFOREST_MOSS_CARPET),
                groundPlacement(1));
    }

    private static void registerOasis(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);
        BlockPredicate onGrass = BlockPredicate.matchesBlocks(Direction.DOWN.getNormal(), Blocks.GRASS_BLOCK, Blocks.MOSS_BLOCK);
        BlockPredicate onSand = BlockPredicate.matchesBlocks(Direction.DOWN.getNormal(), Blocks.SAND);

        register(context, OASIS_PALM_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.PALM),
                archipelagoTreePlacement(CountPlacement.of(14), onGrass, OWBlocks.PALM_SAPLING.get()));
        register(context, OASIS_PALM_CLUSTER_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.PALM_CLUSTER),
                archipelagoTreePlacement(PlacementUtils.countExtra(1, 0.5F, 1), onGrass, OWBlocks.PALM_SAPLING.get()));
        register(context, OASIS_SAND_PALM_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.PALM),
                archipelagoTreePlacement(CountPlacement.of(1), onSand, OWBlocks.PALM_SAPLING.get()));
        register(context, OASIS_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_GRASS),
                groundPlacement(12));
        register(context, OASIS_TALL_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                groundPlacement(3));
        register(context, OASIS_SUGAR_CANE_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_SUGAR_CANE),
                groundPlacement(10));
        register(context, OASIS_DEAD_BUSH_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_DEAD_BUSH),
                groundPlacement(2));
        register(context, OASIS_CACTUS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_CACTUS),
                List.of(RarityFilter.onAverageOnceEvery(4), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), BiomeFilter.biome()));
        register(context, OASIS_SEAGRASS_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.AquaticFeatures.SEAGRASS_SHORT),
                List.of(InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG),
                        CountPlacement.of(24), BiomeFilter.biome()));
    }

    private static void registerVolcanicArchipelago(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);
        BlockPredicate onGrass = BlockPredicate.matchesBlocks(Direction.DOWN.getNormal(), Blocks.GRASS_BLOCK);
        BlockPredicate onGrassOrMoss = BlockPredicate.matchesBlocks(Direction.DOWN.getNormal(), Blocks.GRASS_BLOCK, Blocks.MOSS_BLOCK);

        register(context, ARCHIPELAGO_OAK_PLACED, configuredFeatures.getOrThrow(TreeFeatures.OAK),
                archipelagoTreePlacement(PlacementUtils.countExtra(4, 0.5F, 2), onGrass, Blocks.OAK_SAPLING));
        register(context, ARCHIPELAGO_JUNGLE_TREE_PLACED, configuredFeatures.getOrThrow(TreeFeatures.JUNGLE_TREE_NO_VINE),
                archipelagoTreePlacement(PlacementUtils.countExtra(2, 0.5F, 1), onGrass, Blocks.JUNGLE_SAPLING));
        register(context, ARCHIPELAGO_ACACIA_PLACED, configuredFeatures.getOrThrow(TreeFeatures.ACACIA),
                archipelagoTreePlacement(RarityFilter.onAverageOnceEvery(2), onGrass, Blocks.ACACIA_SAPLING));
        register(context, ARCHIPELAGO_BUSH_PLACED, configuredFeatures.getOrThrow(TreeFeatures.JUNGLE_BUSH),
                archipelagoTreePlacement(CountPlacement.of(10), onGrassOrMoss, Blocks.JUNGLE_SAPLING));
        register(context, ARCHIPELAGO_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_GRASS),
                groundPlacement(8));
        register(context, ARCHIPELAGO_TALL_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                groundPlacement(1));
        register(context, ARCHIPELAGO_DEAD_BUSH_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_DEAD_BUSH),
                groundPlacement(2));
        register(context, ARCHIPELAGO_CACTUS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_CACTUS),
                List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), BiomeFilter.biome()));
        register(context, ARCHIPELAGO_CORAL_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.AquaticFeatures.WARM_OCEAN_VEGETATION),
                List.of(NoiseBasedCountPlacement.of(12, 400.0D, 0.0D), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome()));
        register(context, ARCHIPELAGO_SEAGRASS_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.AquaticFeatures.SEAGRASS_SHORT),
                List.of(InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG),
                        CountPlacement.of(32), BiomeFilter.biome()));
        register(context, ARCHIPELAGO_SEA_PICKLE_PLACED, configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.AquaticFeatures.SEA_PICKLE),
                List.of(RarityFilter.onAverageOnceEvery(16), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome()));
    }

    private static List<PlacementModifier> archipelagoTreePlacement(PlacementModifier count, BlockPredicate ground, net.minecraft.world.level.block.Block sapling) {
        return List.of(
                count,
                InSquarePlacement.spread(),
                SurfaceWaterDepthFilter.forMaxDepth(0),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                BlockPredicateFilter.forPredicate(ground),
                PlacementUtils.filteredByBlockSurvival(sapling),
                BiomeFilter.biome());
    }

    private static List<PlacementModifier> karstTreePlacement(PlacementModifier count, net.minecraft.world.level.block.Block sapling) {
        return List.of(
                count,
                InSquarePlacement.spread(),
                SurfaceWaterDepthFilter.forMaxDepth(0),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                PlacementUtils.filteredByBlockSurvival(sapling),
                BiomeFilter.biome());
    }

    private static void registerBioluminescentAbyss(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);
        register(context, SCARLET_ROCK_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.SCARLET_ROCK), List.of(
                RarityFilter.onAverageOnceEvery(3),
                InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG),
                BiomeFilter.biome()));
        register(context, SCARLET_SKELETON_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.SCARLET_SKELETON), List.of(
                RarityFilter.onAverageOnceEvery(110),
                InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG),
                BiomeFilter.biome()));
        register(context, SCARLET_VENT_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.SCARLET_VENT), List.of(
                RarityFilter.onAverageOnceEvery(30),
                InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG),
                BiomeFilter.biome()));
        register(context, SCARLET_MEADOW_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.SCARLET_MEADOW), List.of());
        register(context, GLACIAL_SEABED_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.GLACIAL_SEABED), List.of());
        register(context, DROPSTONE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.DROPSTONE), List.of(
                RarityFilter.onAverageOnceEvery(3),
                InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG),
                BiomeFilter.biome()));
        register(context, ABYSS_KELP_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ABYSS_KELP), abyssFloorPlacement(8));
        register(context, ABYSS_DETACHED_ROCK_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ABYSS_DETACHED_ROCK), List.of());
        register(context, ABYSS_SEAGRASS_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ABYSS_SEAGRASS), abyssFloorPlacement(18));
        register(context, ALGAE_MEADOW_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ALGAE_MEADOW), abyssFloorPlacement(3));
        register(context, ABYSS_FERN_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ABYSS_FERN), abyssFloorPlacement(2));
        register(context, ABYSS_FLOWER_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ABYSS_FLOWER), abyssFloorPlacement(1));
        register(context, ABYSS_MUSHROOM_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ABYSS_MUSHROOM), abyssFloorPlacement(1));
        register(context, OIL_MEADOW_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.OIL_MEADOW), abyssFloorPlacement(2));
        register(context, TOXIC_LAKE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.TOXIC_LAKE), List.of());
        register(context, MIDNIGHT_ALGAE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.MIDNIGHT_ALGAE), List.of());
        register(context, MIDNIGHT_MEADOW_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.MIDNIGHT_MEADOW), List.of());
        register(context, MIDNIGHT_MUSHROOM_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.MIDNIGHT_MUSHROOM), List.of());
        register(context, MIDNIGHT_VAPOR_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.MIDNIGHT_VAPOR), List.of());
        register(context, ABYSS_MOSS_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ABYSS_MOSS), List.of());
        register(context, ABYSS_MOSS_VEIL_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ABYSS_MOSS_VEIL), List.of());
        register(context, ABYSS_TENDON_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ABYSS_TENDON), List.of());
        register(context, BASALT_MONUMENT_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.BASALT_MONUMENT), List.of());
        register(context, BLACK_SMOKER_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.BLACK_SMOKER), List.of());
        register(context, ABYSSAL_LAVA_FALL_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ABYSSAL_LAVA_FALL), List.of());
        register(context, INCANDESCENT_MEADOW_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.INCANDESCENT_MEADOW), List.of());
        register(context, OIL_DEPOSIT_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.OIL_DEPOSIT), abyssFloorPlacement(3));
        register(context, SEACRAWLER_WRECK_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.SEACRAWLER_WRECK), List.of(net.minecraft.world.level.levelgen.placement.RarityFilter.onAverageOnceEvery(250), InSquarePlacement.spread()));
        register(context, ABYSS_SKELETON_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.ABYSS_SKELETON), List.of(net.minecraft.world.level.levelgen.placement.RarityFilter.onAverageOnceEvery(4), InSquarePlacement.spread(), HeightRangePlacement.uniform(VerticalAnchor.absolute(-130), VerticalAnchor.absolute(-120)), BiomeFilter.biome()));
    }

    private static List<PlacementModifier> abyssCeilingPlacement(int count) {
        return List.of(
                CountPlacement.of(count),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-146), VerticalAnchor.absolute(-66)),
                EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.solid(), BlockPredicate.matchesBlocks(Blocks.WATER), 32),
                RandomOffsetPlacement.vertical(net.minecraft.util.valueproviders.ConstantInt.of(-1)),
                BiomeFilter.biome());
    }

    private static PlacementModifier deepRange(int top) {
        return HeightRangePlacement.uniform(VerticalAnchor.absolute(DEEP_ORE_BOTTOM), VerticalAnchor.absolute(top));
    }

    private static List<PlacementModifier> abyssFloorPlacement(int count) {
        return List.of(
                CountPlacement.of(count),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-156), VerticalAnchor.absolute(-108)),
                EnvironmentScanPlacement.scanningFor(Direction.DOWN, BlockPredicate.solid(), BlockPredicate.matchesBlocks(Blocks.WATER), 32),
                RandomOffsetPlacement.vertical(net.minecraft.util.valueproviders.ConstantInt.of(1)),
                net.minecraft.world.level.levelgen.placement.BlockPredicateFilter.forPredicate(BlockPredicate.not(BlockPredicate.matchesBlocks(Direction.DOWN.getNormal(), net.tiew.operationWild.block.OWBlocks.MIDNIGHT_ROCK.get(), net.tiew.operationWild.block.OWBlocks.SCORCHED_ROCK.get(), net.tiew.operationWild.block.OWBlocks.INCANDESCENT_ROCK.get()))),
                BiomeFilter.biome());
    }

    private static void registerLavenderFields(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, LAVENDER_FIELDS_OAK_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.LAVENDER_FIELDS_OAK),
                lavenderTreePlacement(RarityFilter.onAverageOnceEvery(2), Blocks.OAK_SAPLING));
        register(context, LAVENDER_FIELDS_BIRCH_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.LAVENDER_FIELDS_BIRCH),
                lavenderTreePlacement(RarityFilter.onAverageOnceEvery(3), Blocks.BIRCH_SAPLING));

        register(context, LAVENDER_PATCH_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.LAVENDER_PATCH),
                groundPlacement(24));
        register(context, LAVENDER_FIELDS_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_GRASS),
                groundPlacement(5));
        register(context, LAVENDER_FIELDS_TALL_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                groundPlacement(1));
    }

    private static void registerTemperatePrairie(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, PRAIRIE_ACACIA_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.PRAIRIE_ACACIA),
                lavenderTreePlacement(RarityFilter.onAverageOnceEvery(8), Blocks.ACACIA_SAPLING));
        register(context, PRAIRIE_BUSH_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.PRAIRIE_BUSH),
                lavenderTreePlacement(RarityFilter.onAverageOnceEvery(2), Blocks.ACACIA_SAPLING));
        register(context, PRAIRIE_TALL_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                groundPlacement(14));
        register(context, PRAIRIE_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_GRASS),
                groundPlacement(4));
        register(context, PRAIRIE_DEAD_BUSH_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_DEAD_BUSH),
                List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES), BiomeFilter.biome()));
    }

    private static void registerFloodplain(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, GREAT_WILLOW_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.GREAT_WILLOW),
                willowPlacement(NoiseBasedCountPlacement.of(3, 48.0D, -0.5D), OWBlocks.WILLOW_SAPLING.get()));
        register(context, WILLOW_GROVE_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.WILLOW),
                willowPlacement(NoiseBasedCountPlacement.of(12, 48.0D, -0.35D), OWBlocks.WILLOW_SAPLING.get()));
        register(context, LONE_WILLOW_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.WILLOW),
                willowPlacement(RarityFilter.onAverageOnceEvery(3), OWBlocks.WILLOW_SAPLING.get()));
        register(context, POLLARD_WILLOW_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.POLLARD_WILLOW),
                willowPlacement(RarityFilter.onAverageOnceEvery(6), OWBlocks.WILLOW_SAPLING.get()));
        register(context, FLOODPLAIN_OAK_PLACED, configuredFeatures.getOrThrow(TreeFeatures.OAK),
                willowPlacement(RarityFilter.onAverageOnceEvery(5), Blocks.OAK_SAPLING));

        register(context, FLOODPLAIN_REED_WATER_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.FLOODPLAIN_REED),
                List.of(CountPlacement.of(10), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG),
                        SurfaceWaterDepthFilter.forMaxDepth(2),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesFluids(net.minecraft.world.level.material.Fluids.WATER)),
                        BiomeFilter.biome()));
        register(context, FLOODPLAIN_REED_LAND_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.FLOODPLAIN_REED),
                List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome()));
        register(context, FLOODPLAIN_LILY_PAD_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_WATERLILY),
                waterSurfacePlacement(8));
        register(context, FLOODPLAIN_SEAGRASS_PLACED, configuredFeatures.getOrThrow(AquaticFeatures.SEAGRASS_SHORT),
                List.of(CountPlacement.of(16), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG),
                        BiomeFilter.biome()));
        register(context, FLOODPLAIN_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_GRASS),
                groundPlacement(12));
        register(context, FLOODPLAIN_TALL_GRASS_PLACED, configuredFeatures.getOrThrow(VegetationFeatures.PATCH_TALL_GRASS),
                groundPlacement(4));
        register(context, FLOODPLAIN_FLOWERS_PLACED, configuredFeatures.getOrThrow(OWConfiguredFeatures.FLOODPLAIN_FLOWERS),
                List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome()));
    }

    private static List<PlacementModifier> willowPlacement(PlacementModifier count, net.minecraft.world.level.block.Block sapling) {
        return List.of(
                count,
                InSquarePlacement.spread(),
                SurfaceWaterDepthFilter.forMaxDepth(0),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                PlacementUtils.filteredByBlockSurvival(sapling),
                BiomeFilter.biome());
    }

    private static List<PlacementModifier> lavenderTreePlacement(PlacementModifier rarity, net.minecraft.world.level.block.Block sapling) {
        return List.of(
                rarity,
                InSquarePlacement.spread(),
                SurfaceWaterDepthFilter.forMaxDepth(0),
                HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                PlacementUtils.filteredByBlockSurvival(sapling),
                BiomeFilter.biome());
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
