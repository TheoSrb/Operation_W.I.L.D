package net.tiew.operationWild.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.worldgen.feature.OWFallenLogFeature;
import net.tiew.operationWild.worldgen.feature.OWTermiteMoundFeature;

public class OWFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, OperationWild.MOD_ID);

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWAbyssKelpFeature> ABYSS_KELP =
            FEATURES.register("abyss_kelp", () -> new net.tiew.operationWild.worldgen.feature.OWAbyssKelpFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWAbyssDetachedRockFeature> ABYSS_DETACHED_ROCK =
            FEATURES.register("abyss_detached_rock", () -> new net.tiew.operationWild.worldgen.feature.OWAbyssDetachedRockFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWToxicLakeFeature> TOXIC_LAKE =
            FEATURES.register("toxic_lake", () -> new net.tiew.operationWild.worldgen.feature.OWToxicLakeFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWOilDepositFeature> OIL_DEPOSIT =
            FEATURES.register("oil_deposit", () -> new net.tiew.operationWild.worldgen.feature.OWOilDepositFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWAbyssSkeletonFeature> ABYSS_SKELETON =
            FEATURES.register("abyss_skeleton", () -> new net.tiew.operationWild.worldgen.feature.OWAbyssSkeletonFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWSeaCrawlerWreckFeature> SEACRAWLER_WRECK =
            FEATURES.register("seacrawler_wreck", () -> new net.tiew.operationWild.worldgen.feature.OWSeaCrawlerWreckFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWOilMeadowFeature> OIL_MEADOW =
            FEATURES.register("oil_meadow", () -> new net.tiew.operationWild.worldgen.feature.OWOilMeadowFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWAbyssMossFeature> ABYSS_MOSS =
            FEATURES.register("abyss_moss", () -> new net.tiew.operationWild.worldgen.feature.OWAbyssMossFeature(net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC, false));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWAbyssMossFeature> ABYSS_MOSS_VEIL =
            FEATURES.register("abyss_moss_veil", () -> new net.tiew.operationWild.worldgen.feature.OWAbyssMossFeature(net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC, true));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.note.OWNoteFeature> ADVENTURER_NOTES =
            FEATURES.register("adventurer_notes", () -> new net.tiew.operationWild.note.OWNoteFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWAbyssTendonFeature> ABYSS_TENDON =
            FEATURES.register("abyss_tendon", () -> new net.tiew.operationWild.worldgen.feature.OWAbyssTendonFeature(net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWBasaltMonumentFeature> BASALT_MONUMENT =
            FEATURES.register("basalt_monument", () -> new net.tiew.operationWild.worldgen.feature.OWBasaltMonumentFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWBlackSmokerFeature> BLACK_SMOKER =
            FEATURES.register("black_smoker", () -> new net.tiew.operationWild.worldgen.feature.OWBlackSmokerFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWAbyssalLavaFallFeature> ABYSSAL_LAVA_FALL =
            FEATURES.register("abyssal_lava_fall", () -> new net.tiew.operationWild.worldgen.feature.OWAbyssalLavaFallFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWIncandescentMeadowFeature> INCANDESCENT_MEADOW =
            FEATURES.register("incandescent_meadow", () -> new net.tiew.operationWild.worldgen.feature.OWIncandescentMeadowFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWMidnightVaporFeature> MIDNIGHT_VAPOR =
            FEATURES.register("midnight_vapor", () -> new net.tiew.operationWild.worldgen.feature.OWMidnightVaporFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWMidnightMushroomFeature> MIDNIGHT_MUSHROOM =
            FEATURES.register("midnight_mushroom", () -> new net.tiew.operationWild.worldgen.feature.OWMidnightMushroomFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWMidnightAlgaeFeature> MIDNIGHT_ALGAE =
            FEATURES.register("midnight_algae", () -> new net.tiew.operationWild.worldgen.feature.OWMidnightAlgaeFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWMidnightMeadowFeature> MIDNIGHT_MEADOW =
            FEATURES.register("midnight_meadow", () -> new net.tiew.operationWild.worldgen.feature.OWMidnightMeadowFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OWFallenLogFeature> FALLEN_LOG =
            FEATURES.register("fallen_log", () -> new OWFallenLogFeature(SimpleBlockConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OWTermiteMoundFeature> TERMITE_MOUND =
            FEATURES.register("termite_mound", () -> new OWTermiteMoundFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWKarstPillarFeature> KARST_PILLAR =
            FEATURES.register("karst_pillar", () -> new net.tiew.operationWild.worldgen.feature.OWKarstPillarFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWScarletRockFeature> SCARLET_ROCK =
            FEATURES.register("scarlet_rock", () -> new net.tiew.operationWild.worldgen.feature.OWScarletRockFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWScarletSkeletonFeature> SCARLET_SKELETON =
            FEATURES.register("scarlet_skeleton", () -> new net.tiew.operationWild.worldgen.feature.OWScarletSkeletonFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWScarletVentFeature> SCARLET_VENT =
            FEATURES.register("scarlet_vent", () -> new net.tiew.operationWild.worldgen.feature.OWScarletVentFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWScarletMeadowFeature> SCARLET_MEADOW =
            FEATURES.register("scarlet_meadow", () -> new net.tiew.operationWild.worldgen.feature.OWScarletMeadowFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWDropstoneFeature> DROPSTONE =
            FEATURES.register("dropstone", () -> new net.tiew.operationWild.worldgen.feature.OWDropstoneFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWGlacialSeabedFeature> GLACIAL_SEABED =
            FEATURES.register("glacial_seabed", () -> new net.tiew.operationWild.worldgen.feature.OWGlacialSeabedFeature(NoneFeatureConfiguration.CODEC));

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}
