package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BiomeTags;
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
    private static final int WEIGHT_RADIUS = 2;
    private static final double POOL_WEIGHT = 0.97;
    private static final int FADE_START = 8;
    private static final double FADE_RANGE = 12.0;
    private static final int MAX_DEPTH = 4;
    private static final int SEAL_DEPTH = 5;
    private static final int FILL_DEPTH = 10;
    private static final int MAX_CACHE = 400_000;
    private static final double POOL_CORE = 0.5;
    private static final byte OTHER = 0;
    private static final byte FLOODPLAIN = 1;
    private static final byte OPEN_WATER = 2;
    private static final Map<RandomState, Map<Long, Byte>> CACHE = Collections.synchronizedMap(new WeakHashMap<>());

    private OWFloodplain() {
    }

    public static double wetness(double channel, double pond, double lake) {
        double width = (0.045 + 0.03 * (pond + 1.0) * 0.5) * 1.5;
        double channelWet = (width - Math.abs(channel)) / width * 2.2;
        double pondWet = (pond - 0.30) * 7.0;
        double lakeWet = lake * 7.0;
        return Math.max(channelWet, Math.max(pondWet, lakeWet));
    }

    public static int poolDepth(double wetness) {
        return wetness <= 0.0 ? 0 : Math.min(MAX_DEPTH, 1 + (int) wetness);
    }

    public static int dryTarget(int seaLevel, double wetness, double bank) {
        return seaLevel + Mth.clamp((int) Math.round(-wetness * 1.2 + bank * 0.8), 0, 2);
    }

    public static void apply(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int seaLevel = generator.getSeaLevel();
        double[][][] nodes = nodeWeights(generator, randomState, minX, minZ, seaLevel);
        if (nodes == null) return;

        NormalNoise channelNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.FLOODPLAIN_CHANNEL);
        NormalNoise pondNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.FLOODPLAIN_POND);
        NormalNoise bankNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.FLOODPLAIN_BANK);
        NormalNoise lakeNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.FLOODPLAIN_LAKE);

        double[][] weight = new double[18][18];
        double[][] wet = new double[18][18];
        boolean[][] poolable = new boolean[18][18];
        for (int i = 0; i < 18; i++) {
            for (int j = 0; j < 18; j++) {
                int lx = i - 1;
                int lz = j - 1;
                weight[i][j] = lerp(nodes[0], lx, lz);
                wet[i][j] = wetness(channelNoise.getValue(minX + lx, 0.0, minZ + lz), pondNoise.getValue(minX + lx, 0.0, minZ + lz), lakeNoise.getValue(minX + lx, 0.0, minZ + lz));
                poolable[i][j] = wet[i][j] > 0.0 && weight[i][j] >= POOL_CORE && lerp(nodes[1], lx, lz) >= POOL_WEIGHT;
            }
        }

        BlockState stone = generator.generatorSettings().value().defaultBlock();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minY = chunk.getMinBuildHeight();
        int[][] tops = new int[16][16];
        boolean[][] pools = new boolean[16][16];

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                tops[lx][lz] = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
            }
        }

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                double w = weight[lx + 1][lz + 1];
                if (w < 0.02) continue;
                int x = minX + lx;
                int z = minZ + lz;
                int top = tops[lx][lz];
                if (!chunk.getBlockState(cursor.set(x, top + 1, z)).getFluidState().isEmpty()) continue;
                double fade = Mth.clamp((seaLevel + FADE_START + FADE_RANGE - top) / FADE_RANGE, 0.0, 1.0);
                double factor = w * fade;
                if (factor < 0.02) continue;
                double wetness = wet[lx + 1][lz + 1];

                if (poolable[lx + 1][lz + 1] && fade >= 1.0) {
                    pools[lx][lz] = true;
                    int floor = seaLevel - 1 - poolDepth(wetness);
                    int ceiling = Math.max(top, seaLevel - 1);
                    for (int y = ceiling; y > floor; y--) {
                        chunk.setBlockState(cursor.set(x, y, z), y < seaLevel ? water : air, false);
                    }
                    seal(chunk, cursor, stone, x, z, floor, Math.max(minY + 1, floor - SEAL_DEPTH));
                    continue;
                }

                int target = dryTarget(seaLevel, wetness, bankNoise.getValue(x, 0.0, z));
                int newTop = (int) Math.round(top + (target - top) * factor);
                if (newTop < top) {
                    for (int y = newTop + 1; y <= top; y++) chunk.setBlockState(cursor.set(x, y, z), air, false);
                    seal(chunk, cursor, stone, x, z, newTop, Math.max(minY + 1, newTop - FILL_DEPTH));
                } else if (newTop > top) {
                    for (int y = top + 1; y <= newTop; y++) chunk.setBlockState(cursor.set(x, y, z), stone, false);
                }
                tops[lx][lz] = newTop;
            }
        }

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (pools[lx][lz]) continue;
                boolean rim = false;
                for (int[] step : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    int ni = lx + 1 + step[0];
                    int nj = lz + 1 + step[1];
                    if (poolable[ni][nj]) rim = true;
                }
                if (!rim) continue;
                int x = minX + lx;
                int z = minZ + lz;
                if (tops[lx][lz] < seaLevel - 1 && chunk.getBlockState(cursor.set(x, tops[lx][lz] + 1, z)).getFluidState().isEmpty()) {
                    for (int y = tops[lx][lz] + 1; y <= seaLevel - 1; y++) chunk.setBlockState(cursor.set(x, y, z), stone, false);
                    tops[lx][lz] = seaLevel - 1;
                }
                int top = Math.min(tops[lx][lz], seaLevel);
                seal(chunk, cursor, stone, x, z, top, Math.max(minY + 1, seaLevel - 1 - MAX_DEPTH - SEAL_DEPTH));
            }
        }
    }

    private static void seal(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, BlockState stone, int x, int z, int fromY, int toY) {
        for (int y = fromY; y >= toY; y--) {
            BlockState state = chunk.getBlockState(cursor.set(x, y, z));
            if (state.isAir() || (!state.getFluidState().isEmpty() && !state.getFluidState().isSource())) {
                chunk.setBlockState(cursor, stone, false);
            }
        }
    }

    private static double[][][] nodeWeights(NoiseBasedChunkGenerator generator, RandomState randomState, int minX, int minZ, int seaLevel) {
        Map<Long, Byte> cache = CACHE.computeIfAbsent(randomState, r -> new ConcurrentHashMap<>());
        if (cache.size() > MAX_CACHE) cache.clear();
        int gx0 = Math.floorDiv(minX, GRID);
        int gz0 = Math.floorDiv(minZ, GRID);
        double[][][] weights = new double[2][3][3];
        boolean any = false;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int inside = 0;
                int open = 0;
                int count = 0;
                for (int di = -WEIGHT_RADIUS; di <= WEIGHT_RADIUS; di++) {
                    for (int dj = -WEIGHT_RADIUS; dj <= WEIGHT_RADIUS; dj++) {
                        byte kind = kind(cache, generator, randomState, gx0 + i + di, gz0 + j + dj, seaLevel);
                        if (kind == FLOODPLAIN) inside++;
                        if (kind != OTHER) open++;
                        count++;
                    }
                }
                weights[0][i][j] = smooth(inside / (double) count);
                weights[1][i][j] = smooth(open / (double) count);
                any |= weights[0][i][j] > 0.0;
            }
        }
        return any ? weights : null;
    }

    private static double smooth(double share) {
        double w = Mth.clamp((share - 0.3) / 0.6, 0.0, 1.0);
        return w * w * (3.0 - 2.0 * w);
    }

    private static byte kind(Map<Long, Byte> cache, NoiseBasedChunkGenerator generator, RandomState randomState, int gx, int gz, int seaLevel) {
        long key = ((long) gx << 32) ^ (gz & 0xFFFFFFFFL);
        Byte cached = cache.get(key);
        if (cached != null) return cached;
        Holder<Biome> biome = generator.getBiomeSource()
                .getNoiseBiome(QuartPos.fromBlock(gx * GRID), QuartPos.fromBlock(seaLevel + 8), QuartPos.fromBlock(gz * GRID), randomState.sampler());
        byte result = biome.is(OWBiomes.FLOODPLAIN_BIOME) ? FLOODPLAIN : biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_OCEAN) ? OPEN_WATER : OTHER;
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
