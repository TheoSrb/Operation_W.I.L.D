package net.tiew.operationWild.worldgen.tree.foliage;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tiew.operationWild.OperationWild;

public class OWFoliagePlacerType {
    public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACERS = DeferredRegister.create(Registries.FOLIAGE_PLACER_TYPE, OperationWild.MOD_ID);
    public static void register(IEventBus bus) { FOLIAGE_PLACERS.register(bus);}

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<RedwoodFoliagePlacer>> REDWOOD_FOLIAGE =
            FOLIAGE_PLACERS.register("rewood_foliage", () -> new FoliagePlacerType<>(RedwoodFoliagePlacer.CODEC));

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<EbonyFoliagePlacer>> EBONY_FOLIAGE =
            FOLIAGE_PLACERS.register("ebony_foliage", () -> new FoliagePlacerType<>(EbonyFoliagePlacer.CODEC));

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<CypressFoliagePlacer>> CYPRESS_FOLIAGE =
            FOLIAGE_PLACERS.register("cypress_foliage", () -> new FoliagePlacerType<>(CypressFoliagePlacer.CODEC));

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<BaobabFoliagePlacer>> BAOBAB_FOLIAGE =
            FOLIAGE_PLACERS.register("baobab_foliage", () -> new FoliagePlacerType<>(BaobabFoliagePlacer.CODEC));

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<PineFoliagePlacer>> PINE_FOLIAGE =
            FOLIAGE_PLACERS.register("pine_foliage", () -> new FoliagePlacerType<>(PineFoliagePlacer.CODEC));

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<LarchFoliagePlacer>> LARCH_FOLIAGE =
            FOLIAGE_PLACERS.register("larch_foliage", () -> new FoliagePlacerType<>(LarchFoliagePlacer.CODEC));

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<PalmFoliagePlacer>> PALM_FOLIAGE =
            FOLIAGE_PLACERS.register("palm_foliage", () -> new FoliagePlacerType<>(PalmFoliagePlacer.CODEC));

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<WillowFoliagePlacer>> WILLOW_FOLIAGE =
            FOLIAGE_PLACERS.register("willow_foliage", () -> new FoliagePlacerType<>(WillowFoliagePlacer.CODEC));

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<ParasolFoliagePlacer>> PARASOL_FOLIAGE =
            FOLIAGE_PLACERS.register("parasol_foliage", () -> new FoliagePlacerType<>(ParasolFoliagePlacer.CODEC));
}