package net.tiew.operationWild.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.worldgen.feature.OWDeepTrenchFeature;
import net.tiew.operationWild.worldgen.feature.OWFallenLogFeature;
import net.tiew.operationWild.worldgen.feature.OWTermiteMoundFeature;

public class OWFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, OperationWild.MOD_ID);

    public static final DeferredHolder<Feature<?>, OWDeepTrenchFeature> DEEP_TRENCH =
            FEATURES.register("deep_trench", () -> new OWDeepTrenchFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OWFallenLogFeature> FALLEN_LOG =
            FEATURES.register("fallen_log", () -> new OWFallenLogFeature(SimpleBlockConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OWTermiteMoundFeature> TERMITE_MOUND =
            FEATURES.register("termite_mound", () -> new OWTermiteMoundFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, net.tiew.operationWild.worldgen.feature.OWKarstPillarFeature> KARST_PILLAR =
            FEATURES.register("karst_pillar", () -> new net.tiew.operationWild.worldgen.feature.OWKarstPillarFeature(NoneFeatureConfiguration.CODEC));


    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}
