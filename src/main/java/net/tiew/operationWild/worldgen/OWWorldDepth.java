package net.tiew.operationWild.worldgen;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import org.slf4j.Logger;

public final class OWWorldDepth {
    public static final int MIN_Y = -160;
    public static final int REFERENCE_MIN_Y = -64;
    public static final int EXTENSION = REFERENCE_MIN_Y - MIN_Y;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static volatile boolean warned;

    private OWWorldDepth() {
    }

    public static boolean isOverworld(ChunkGenerator generator) {
        return generator instanceof NoiseBasedChunkGenerator noise
                && (noise.stable(NoiseGeneratorSettings.OVERWORLD)
                || noise.stable(NoiseGeneratorSettings.LARGE_BIOMES)
                || noise.stable(NoiseGeneratorSettings.AMPLIFIED));
    }

    public static void warnIfShallow(ChunkGenerator generator, int minY) {
        if (warned || !isOverworld(generator)) return;
        warned = true;
        LOGGER.warn("Overworld starts at y {} instead of {}: another mod or datapack replaces the overworld dimension type or noise settings, abysses are disabled", minY, MIN_Y);
    }
}
