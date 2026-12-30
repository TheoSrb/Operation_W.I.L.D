package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.tiew.operationWild.worldgen.biome.OWBiomeUtils;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class OWFloodplain {
    private static final int GRID = 8;
    private static final int WEIGHT_RADIUS = 3;
    private static final int MAX_DEPTH = 8;
    private static final int SEAL_DEPTH = 5;
    private static final int FILL_DEPTH = 10;
    private static final int MAX_CACHE = 400_000;
    private static final double DAM_WEIGHT = 0.25;
    private static final double RAMP_WEIGHT = 0.15;
    private static final double SOFT_HILL = 24.0;
    private static final double SHORE_JITTER = 0.55;
    private static final double BLEND = 0.8;
    private static final Map<RandomState, Map<Long, Boolean>> CACHE = Collections.synchronizedMap(new WeakHashMap<>());

    private OWFloodplain() {
    }

    public static double wetness(double channel, double pond, double lake, double shore) {
        double width = (0.045 + 0.03 * (pond + 1.0) * 0.5) * 1.5;
        double ratio = channel / width;
        double channelWet = Math.max(-3.0, 1.9 * (1.0 - ratio * ratio));
        double pondWet = Math.max(-3.0, (pond - 0.30) * 6.0);
        double lakeWet = Math.max(-3.0, lake * 7.0 + 0.4);
        return smoothMax(channelWet, smoothMax(pondWet, lakeWet)) + shore * SHORE_JITTER;
    }

    public static double poolDepth(double wetness, double bed, double ripple) {
        if (wetness <= 0.0) return 0.0;
        double shelf = Math.pow(wetness, 1.3);
        double relief = Math.min(1.0, wetness / 1.5) * (bed * 1.6 + ripple * 0.7);
        return Mth.clamp(MAX_DEPTH * shelf / (shelf + 3.5) + relief, 0.0, MAX_DEPTH);
    }

    public static double dryRise(double wetness, double bank) {
        double distance = Math.max(0.0, -wetness);
        return Mth.clamp(Math.min(distance * 1.3, 2.4) + bank * 0.8 * Math.min(1.0, distance), 0.0, 3.2);
    }

    public static double shapedTop(int seaLevel, double top, double target, double weight) {
        double hill = Math.max(0.0, top - (seaLevel + 2));
        double softened = target + hill * hill / (hill + SOFT_HILL);
        return top + (softened - top) * weight;
    }

    private static double smoothMax(double a, double b) {
        double overlap = Math.max(BLEND - Math.abs(a - b), 0.0) / BLEND;
        return Math.max(a, b) + overlap * overlap * BLEND * 0.25;
    }

    public static void apply(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int seaLevel = generator.getSeaLevel();
        double[][] nodes = nodeWeights(generator, randomState, minX, minZ, seaLevel);
        if (nodes == null) return;

        NormalNoise channelNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.FLOODPLAIN_CHANNEL);
        NormalNoise pondNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.FLOODPLAIN_POND);
        NormalNoise bankNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.FLOODPLAIN_BANK);
        NormalNoise lakeNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.FLOODPLAIN_LAKE);

        double[][] weight = new double[18][18];
        double[][] wet = new double[18][18];
        for (int i = 0; i < 18; i++) {
            for (int j = 0; j < 18; j++) {
                int x = minX + i - 1;
                int z = minZ + j - 1;
                weight[i][j] = lerp(nodes, i - 1, j - 1);
                wet[i][j] = wetness(channelNoise.getValue(x, 0.0, z), pondNoise.getValue(x, 0.0, z), lakeNoise.getValue(x, 0.0, z),
                        bankNoise.getValue(x + 7919, 0.0, z - 4513));
            }
        }

        BlockState stone = generator.generatorSettings().value().defaultBlock();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minY = chunk.getMinBuildHeight();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                double w = weight[lx + 1][lz + 1];
                if (w <= 0.0) continue;
                int x = minX + lx;
                int z = minZ + lz;
                int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                if (top >= seaLevel - 1 && !chunk.getBlockState(cursor.set(x, top + 1, z)).getFluidState().isEmpty()) continue;
                boolean flooded = top < seaLevel - 1 && chunk.getBlockState(cursor.set(x, seaLevel - 1, z)).getFluidState().is(FluidTags.WATER);
                double base = flooded ? top : Math.max(top, seaLevel - 1);

                double wetness = wet[lx + 1][lz + 1];
                double target = wetness > 0.0
                        ? seaLevel - 1 - poolDepth(wetness, bankNoise.getValue(x * 0.5 - 3301.0, 0.0, z * 0.5 + 6173.0), bankNoise.getValue(x + 2203, 0.0, z + 9341))
                        : seaLevel - 1 + dryRise(wetness, bankNoise.getValue(x, 0.0, z));
                int newTop = (int) Math.round(shapedTop(seaLevel, base, target, w));
                if (flooded) {
                    newTop = Math.min(newTop, seaLevel - 2);
                } else if (newTop < seaLevel - 1 && (wetness <= 0.0 || w < DAM_WEIGHT)) {
                    newTop = seaLevel - 1;
                }
                if (!flooded && top < seaLevel - 1 && w < DAM_WEIGHT) {
                    newTop = (int) Math.round(Mth.lerp(Math.min(1.0, w / RAMP_WEIGHT), top, seaLevel - 1));
                }

                boolean pool = newTop < seaLevel - 1 && (flooded || w >= DAM_WEIGHT);
                for (int y = top + 1; y <= newTop; y++) chunk.setBlockState(cursor.set(x, y, z), stone, false);
                for (int y = Math.max(top, pool ? seaLevel - 1 : newTop); y > newTop; y--) {
                    chunk.setBlockState(cursor.set(x, y, z), pool && y < seaLevel ? water : air, false);
                }
                if (pool) {
                    seal(chunk, cursor, stone, x, z, newTop, Math.max(minY + 1, newTop - SEAL_DEPTH));
                    continue;
                }
                if (newTop < top) seal(chunk, cursor, stone, x, z, newTop, Math.max(minY + 1, newTop - FILL_DEPTH));
                if (touchesPool(weight, wet, lx + 1, lz + 1)) {
                    seal(chunk, cursor, stone, x, z, Math.min(newTop, seaLevel), Math.max(minY + 1, seaLevel - 1 - MAX_DEPTH - SEAL_DEPTH));
                }
            }
        }
    }

    private static boolean touchesPool(double[][] weight, double[][] wet, int i, int j) {
        return wettable(weight, wet, i + 1, j) || wettable(weight, wet, i - 1, j) || wettable(weight, wet, i, j + 1) || wettable(weight, wet, i, j - 1);
    }

    private static boolean wettable(double[][] weight, double[][] wet, int i, int j) {
        return weight[i][j] > 0.0 && wet[i][j] > 0.0;
    }

    private static void seal(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, BlockState stone, int x, int z, int fromY, int toY) {
        for (int y = fromY; y >= toY; y--) {
            BlockState state = chunk.getBlockState(cursor.set(x, y, z));
            if (state.isAir() || (!state.getFluidState().isEmpty() && !state.getFluidState().isSource())) {
                chunk.setBlockState(cursor, stone, false);
            }
        }
    }

    private static double[][] nodeWeights(NoiseBasedChunkGenerator generator, RandomState randomState, int minX, int minZ, int seaLevel) {
        Map<Long, Boolean> cache = CACHE.computeIfAbsent(randomState, r -> new ConcurrentHashMap<>());
        if (cache.size() > MAX_CACHE) cache.clear();
        int gx0 = Math.floorDiv(minX, GRID);
        int gz0 = Math.floorDiv(minZ, GRID);
        double[][] weights = new double[3][3];
        boolean any = false;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int inside = 0;
                int count = 0;
                for (int di = -WEIGHT_RADIUS; di <= WEIGHT_RADIUS; di++) {
                    for (int dj = -WEIGHT_RADIUS; dj <= WEIGHT_RADIUS; dj++) {
                        if (isFloodplain(cache, generator, randomState, gx0 + i + di, gz0 + j + dj, seaLevel)) inside++;
                        count++;
                    }
                }
                weights[i][j] = smooth(inside / (double) count);
                any |= weights[i][j] > 0.0;
            }
        }
        return any ? weights : null;
    }

    private static double smooth(double share) {
        double w = Mth.clamp((share - 0.3) / 0.6, 0.0, 1.0);
        return w * w * (3.0 - 2.0 * w);
    }

    private static boolean isFloodplain(Map<Long, Boolean> cache, NoiseBasedChunkGenerator generator, RandomState randomState, int gx, int gz, int seaLevel) {
        long key = ((long) gx << 32) ^ (gz & 0xFFFFFFFFL);
        Boolean cached = cache.get(key);
        if (cached != null) return cached;
        Holder<Biome> biome = generator.getBiomeSource()
                .getNoiseBiome(QuartPos.fromBlock(gx * GRID), QuartPos.fromBlock(seaLevel + 8), QuartPos.fromBlock(gz * GRID), randomState.sampler());
        boolean result = biome.is(OWBiomes.FLOODPLAIN_BIOME);
        cache.put(key, result);
        return result;
    }

    private static double lerp(double[][] grid, int lx, int lz) {
        double u = Mth.clamp(lx / (double) GRID, 0.0, 2.0);
        double v = Mth.clamp(lz / (double) GRID, 0.0, 2.0);
        int a = Math.min(1, Mth.floor(u));
        int b = Math.min(1, Mth.floor(v));
        return Mth.lerp2(u - a, v - b, grid[a][b], grid[a + 1][b], grid[a][b + 1], grid[a + 1][b + 1]);
    }
}
