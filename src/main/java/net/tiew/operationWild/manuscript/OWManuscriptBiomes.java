package net.tiew.operationWild.manuscript;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class OWManuscriptBiomes {

    private static final int CHECK_TICKS = 20;

    private static final List<ResourceKey<Biome>> SURFACE = List.of(
            OWBiomes.REDWOOD_FOREST_BIOME, OWBiomes.ALPINE_FOREST_BIOME, OWBiomes.LAVENDER_FIELDS_BIOME, OWBiomes.TEMPERATE_PRAIRIE_BIOME,
            OWBiomes.BAOBAB_SAVANNA_BIOME, OWBiomes.OASIS_BIOME, OWBiomes.CANOPY_RAINFOREST_BIOME, OWBiomes.CYPRESS_MARSH_BIOME,
            OWBiomes.FLOODPLAIN_BIOME, OWBiomes.KARST_SPIRES_BIOME, OWBiomes.VOLCANIC_ARCHIPELAGO_BIOME, OWBiomes.SCARLET_OCEAN_BIOME,
            OWBiomes.ICEBERG_SEA_BIOME);
    private static final List<ResourceKey<Biome>> DEEP = List.of(OWBiomes.OIL_ABYSS_BIOME, OWBiomes.BIOLOGICAL_ABYSS_BIOME, OWBiomes.INCANDESCENT_ABYSS_BIOME);
    private static final List<ResourceLocation> ALL = java.util.stream.Stream.concat(SURFACE.stream(), DEEP.stream())
            .map(ResourceKey::location).toList();

    private OWManuscriptBiomes() {
    }

    public static List<ResourceLocation> all() {
        return ALL;
    }

    public static List<ResourceLocation> surface() {
        return SURFACE.stream().map(ResourceKey::location).toList();
    }

    public static List<ResourceLocation> deep() {
        return DEEP.stream().map(ResourceKey::location).toList();
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % CHECK_TICKS != 0 || player.isSpectator()) return;
        player.level().getBiome(player.blockPosition()).unwrapKey().map(ResourceKey::location).filter(ALL::contains)
                .ifPresent(biome -> OWManuscriptLedger.get(player.server).discoverBiome(player, biome));
    }
}
