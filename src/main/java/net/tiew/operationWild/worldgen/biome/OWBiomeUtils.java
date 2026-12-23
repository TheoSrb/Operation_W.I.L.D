package net.tiew.operationWild.worldgen.biome;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.tiew.operationWild.OperationWild;

public class OWBiomeUtils {

    public static int calculateSkyColor(float temperature) {
        float $$1 = temperature / 3.0F;
        $$1 = Mth.clamp($$1, -1.0F, 1.0F);
        return Mth.hsvToRgb(0.62222224F - $$1 * 0.05F, 0.5F + $$1 * 0.1F, 1.0F);
    }

    public static class OWNoises {
        public static final ResourceKey<NormalNoise.NoiseParameters> PODZOL_PATCH = createKey("podzol_patch");
        public static final ResourceKey<NormalNoise.NoiseParameters> ROOTED_PATCH = createKey("rooted_patch");
        public static final ResourceKey<NormalNoise.NoiseParameters> ABYSS_CEILING = createKey("abyss_ceiling");
        public static final ResourceKey<NormalNoise.NoiseParameters> ABYSS_FLOOR = createKey("abyss_floor");
        public static final ResourceKey<NormalNoise.NoiseParameters> ABYSS_SHAPE = createKey("abyss_shape");
        public static final ResourceKey<NormalNoise.NoiseParameters> ABYSS_PILLAR = createKey("abyss_pillar");
        public static final ResourceKey<NormalNoise.NoiseParameters> ABYSS_CHAMBER = createKey("abyss_chamber");
        public static final ResourceKey<NormalNoise.NoiseParameters> ABYSS_RIFT = createKey("abyss_rift");
        public static final ResourceKey<NormalNoise.NoiseParameters> ABYSS_RIFT_GATE = createKey("abyss_rift_gate");
        public static final ResourceKey<NormalNoise.NoiseParameters> ABYSS_WARP_A = createKey("abyss_warp_a");
        public static final ResourceKey<NormalNoise.NoiseParameters> ABYSS_WARP_B = createKey("abyss_warp_b");
        public static final ResourceKey<NormalNoise.NoiseParameters> ABYSS_LEDGE = createKey("abyss_ledge");
        public static final ResourceKey<NormalNoise.NoiseParameters> FLOODPLAIN_CHANNEL = createKey("floodplain_channel");
        public static final ResourceKey<NormalNoise.NoiseParameters> FLOODPLAIN_POND = createKey("floodplain_pond");
        public static final ResourceKey<NormalNoise.NoiseParameters> FLOODPLAIN_BANK = createKey("floodplain_bank");
        public static final ResourceKey<NormalNoise.NoiseParameters> FLOODPLAIN_LAKE = createKey("floodplain_lake");

        private static ResourceKey<NormalNoise.NoiseParameters> createKey(String name) {
            return ResourceKey.create(Registries.NOISE, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, name));
        }

    }
}

