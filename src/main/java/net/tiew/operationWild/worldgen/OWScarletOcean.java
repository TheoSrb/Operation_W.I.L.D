package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.tiew.operationWild.worldgen.biome.OWBiomeUtils;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class OWScarletOcean {
    public static final int FLOOR = 0;
    private static final int CELL = 8;
    private static final int WINDOW = 7;
    private static final int WEIGHTS = 4;
    private static final int CELLS = WEIGHTS + WINDOW * 2;
    private static final int SEAL_DEPTH = 14;
    private static final int NATURAL_FLOOR = 32;
    private static final double NATURAL_RELIEF = 0.15D;
    private static final double FULL_COVER = 0.95D;
    private static final int MAX_CELLS = 200_000;
    private static final Map<RandomState, Map<Long, Boolean>> SCARLET_CELLS = new WeakHashMap<>();

    private OWScarletOcean() {
    }

    @Nullable
    public static boolean[][] apply(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk) {
        if (!OWWorldDepth.isOverworld(generator)) return null;
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        double[][] weights = weights(generator.getBiomeSource(), randomState, minX, minZ, generator.getSeaLevel());
        if (weights == null) return null;

        int seaLevel = generator.getSeaLevel();
        NormalNoise swell = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_CHAMBER);
        NormalNoise ripple = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_PILLAR);
        BlockState stone = generator.generatorSettings().value().defaultBlock();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean[][] shaped = new boolean[16][16];
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                double weight = interpolate(weights, lx, lz);
                if (weight <= 0.0D) continue;
                int x = minX + lx;
                int z = minZ + lz;
                int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                if (top >= seaLevel) continue;
                double target = FLOOR + 6.0D * swell.getValue(x * 1.3D, 4000.0D, z * 1.3D) + 1.6D * ripple.getValue(x * 0.6D, 5000.0D, z * 0.6D)
                        + NATURAL_RELIEF * Mth.clamp(top - NATURAL_FLOOR, -20, 20);
                int newTop = (int) Math.round(Mth.lerp(weight, top, target));
                for (int y = top; y > newTop; y--) {
                    chunk.setBlockState(cursor.set(x, y, z), water, false);
                }
                for (int y = newTop - SEAL_DEPTH; y <= newTop; y++) {
                    BlockState state = chunk.getBlockState(cursor.set(x, y, z));
                    if (state.isAir() || !state.getFluidState().isEmpty()) chunk.setBlockState(cursor, stone, false);
                }
                shaped[lx][lz] = true;
            }
        }
        return shaped;
    }

    @Nullable
    private static double[][] weights(BiomeSource source, RandomState randomState, int minX, int minZ, int seaLevel) {
        Map<Long, Boolean> cache;
        synchronized (SCARLET_CELLS) {
            cache = SCARLET_CELLS.computeIfAbsent(randomState, state -> new ConcurrentHashMap<>());
        }
        if (cache.size() > MAX_CELLS) cache.clear();
        int startX = Math.floorDiv(minX, CELL) - 1 - WINDOW;
        int startZ = Math.floorDiv(minZ, CELL) - 1 - WINDOW;
        int[][] sums = new int[CELLS + 1][CELLS + 1];
        for (int i = 0; i < CELLS; i++) {
            for (int j = 0; j < CELLS; j++) {
                boolean scarlet = scarlet(cache, source, randomState, startX + i, startZ + j, seaLevel);
                sums[i + 1][j + 1] = sums[i][j + 1] + sums[i + 1][j] - sums[i][j] + (scarlet ? 1 : 0);
            }
        }
        if (sums[CELLS][CELLS] == 0) return null;
        double[][] weights = new double[WEIGHTS][WEIGHTS];
        int side = WINDOW * 2 + 1;
        boolean any = false;
        for (int a = 0; a < WEIGHTS; a++) {
            for (int b = 0; b < WEIGHTS; b++) {
                int count = sums[a + side][b + side] - sums[a][b + side] - sums[a + side][b] + sums[a][b];
                double w = Mth.clamp(count / (side * side * FULL_COVER), 0.0D, 1.0D);
                weights[a][b] = w * w * (3.0D - 2.0D * w);
                any |= w > 0.0D;
            }
        }
        return any ? weights : null;
    }

    private static boolean scarlet(Map<Long, Boolean> cache, BiomeSource source, RandomState randomState, int cellX, int cellZ, int seaLevel) {
        long key = ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        Boolean cached = cache.get(key);
        if (cached != null) return cached;
        boolean scarlet = source.getNoiseBiome(QuartPos.fromBlock(cellX * CELL + CELL / 2), QuartPos.fromBlock(seaLevel),
                QuartPos.fromBlock(cellZ * CELL + CELL / 2), randomState.sampler()).is(OWBiomes.SCARLET_OCEAN_BIOME);
        cache.put(key, scarlet);
        return scarlet;
    }

    private static double interpolate(double[][] weights, int lx, int lz) {
        double u = (lx + 0.5D - CELL / 2.0D) / CELL + 1.0D;
        double v = (lz + 0.5D - CELL / 2.0D) / CELL + 1.0D;
        int a = Mth.clamp(Mth.floor(u), 0, WEIGHTS - 2);
        int b = Mth.clamp(Mth.floor(v), 0, WEIGHTS - 2);
        return Mth.lerp2(u - a, v - b, weights[a][b], weights[a + 1][b], weights[a][b + 1], weights[a + 1][b + 1]);
    }
}
