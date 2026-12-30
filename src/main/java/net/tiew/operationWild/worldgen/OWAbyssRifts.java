package net.tiew.operationWild.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.tiew.operationWild.worldgen.biome.OWAbyssClimate;
import net.tiew.operationWild.worldgen.biome.OWBiomeUtils;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

final class OWAbyssRifts {
    private static final double HALF_WIDTH = 8.5D;
    private static final double MIN_HALF_WIDTH = 3.5D;
    private static final double DISTANCE_CAP = 64.0D;
    private static final double GATE = 0.2D;
    private static final double WARP = 14.0D;
    private static final double DRIFT_RADIUS = 24.0D;
    private static final double DRIFT_TURN = Math.PI * 2.0D / 150.0D;
    private static final double DRIFT_START = 32.0D;
    private static final double DRIFT_EASE = 14.0D;
    private static final double MOUTH_FLARE = 0.9D;
    private static final double MOUTH_DEPTH = 26.0D;
    private static final int BOTTOM = -120;
    private static final int TOP = 60;
    private static final int LAYERS = (TOP - BOTTOM) / 4 + 1;
    private static final int REACH = 13;
    private static final int GRID = 5 + REACH * 2;
    private static final int WEIGHT_WINDOW = 5;
    private static final int OCEAN_WINDOW = 2;
    private static final int BIOME_MARGIN = REACH * 2 + WEIGHT_WINDOW + 2;
    private static final int BIOMES = 5 + BIOME_MARGIN * 2;
    private static final int MAX_TILES = 20000;
    private static final double[] PATH_CHECKS = {-10.0D, -50.0D, -84.0D, -110.0D};
    private static final Map<RandomState, Map<Long, Integer>> TILES = new WeakHashMap<>();

    private final double[][][] distance = new double[5][LAYERS][5];
    private final double[][][] width = new double[5][LAYERS][5];
    private final double[][][] ledge = new double[5][LAYERS][5];

    private OWAbyssRifts() {
    }

    static OWAbyssRifts create(BiomeSource source, RandomState randomState, int chunkX, int chunkZ) {
        int minX = chunkX << 4;
        int minZ = chunkZ << 4;
        NormalNoise gate = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_RIFT_GATE);
        NormalNoise turn = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_CHAMBER);
        double[][] gates = new double[GRID][GRID];
        boolean any = false;
        for (int i = 0; i < GRID; i++) {
            for (int j = 0; j < GRID; j++) {
                double value = Mth.clamp((gate.getValue(minX + (i - REACH) * 4, 0.0D, minZ + (j - REACH) * 4) + GATE) / 0.25D, 0.0D, 1.0D);
                gates[i][j] = value;
                any |= value * HALF_WIDTH >= MIN_HALF_WIDTH;
            }
        }
        if (!any) return null;

        int[][] abyssSums = new int[BIOMES + 1][BIOMES + 1];
        int[][] oceanSums = new int[BIOMES + 1][BIOMES + 1];
        if (!biomeSums(source, randomState, chunkX, chunkZ, abyssSums, oceanSums)) return null;

        double[][] distances = new double[GRID][GRID];
        double[][] widths = new double[GRID][GRID];
        NormalNoise rift = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_RIFT);
        NormalNoise warpA = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_WARP_A);
        NormalNoise warpB = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_WARP_B);
        any = false;
        for (int i = 0; i < GRID; i++) {
            for (int j = 0; j < GRID; j++) {
                double x = minX + (i - REACH) * 4;
                double z = minZ + (j - REACH) * 4;
                double value = HALF_WIDTH * gates[i][j];
                if (value > 0.0D) value *= openness(oceanSums, abyssSums, turn, x, z, minX, minZ);
                widths[i][j] = value;
                any |= value >= MIN_HALF_WIDTH;
                double wx = x + WARP * warpA.getValue(x, 0.0D, z);
                double wz = z + WARP * warpB.getValue(x, 0.0D, z);
                double n = rift.getValue(wx, 0.0D, wz);
                double gx = rift.getValue(wx + 2.0D, 0.0D, wz) - n;
                double gz = rift.getValue(wx, 0.0D, wz + 2.0D) - n;
                double gradient = Math.sqrt(gx * gx + gz * gz) * 0.5D;
                distances[i][j] = Mth.clamp(n / Math.max(gradient, 1.0E-6D), -DISTANCE_CAP, DISTANCE_CAP);
            }
        }
        if (!any) return null;

        OWAbyssRifts rifts = new OWAbyssRifts();
        NormalNoise ledgeNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_LEDGE);
        boolean found = false;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                double x = minX + i * 4;
                double z = minZ + j * 4;
                double angle = angle(turn, x, z);
                for (int k = 0; k < LAYERS; k++) {
                    double y = BOTTOM + k * 4;
                    double u = Mth.clamp((i * 4 - offsetX(angle, y)) / 4.0D + REACH, 0.0D, GRID - 1.001D);
                    double v = Mth.clamp((j * 4 - offsetZ(angle, y)) / 4.0D + REACH, 0.0D, GRID - 1.001D);
                    rifts.distance[i][k][j] = sample(distances, u, v);
                    rifts.width[i][k][j] = sample(widths, u, v);
                    rifts.ledge[i][k][j] = ledgeNoise.getValue(x * 0.5D, y * 1.6D, z * 0.5D);
                    found |= rifts.width[i][k][j] >= MIN_HALF_WIDTH && Math.abs(rifts.distance[i][k][j]) < HALF_WIDTH * 4.0D;
                }
            }
        }
        return found ? rifts : null;
    }

    boolean open(int lx, int y, int lz, int seafloor, NormalNoise shape, int x, int z) {
        double half = interpolate(width, lx, y, lz);
        if (half < MIN_HALF_WIDTH) return false;
        double ridge = Math.abs(interpolate(distance, lx, y, lz));
        if (ridge >= half * (1.0D + MOUTH_FLARE) * 1.4D) return false;
        double shelf = Mth.clamp(interpolate(ledge, lx, y, lz) + 0.3D, -0.6D, 1.0D);
        double mouth = 1.0D + MOUTH_FLARE * Mth.square(Mth.clamp(1.0D - (seafloor - y) / MOUTH_DEPTH, 0.0D, 1.0D));
        double jitter = 0.85D + 0.3D * shape.getValue(x * 2.0D, y * 2.0D, z * 2.0D);
        double carved = half * mouth * (0.7D + 0.45D * shelf) * jitter;
        return ridge < Math.max(carved, MIN_HALF_WIDTH + 1.2D * Math.max(0.0D, shelf));
    }

    private static double openness(int[][] oceanSums, int[][] abyssSums, NormalNoise turn, double x, double z, int minX, int minZ) {
        double ocean = Mth.clamp((share(oceanSums, x, z, minX, minZ, OCEAN_WINDOW) - 0.6D) / 0.4D, 0.0D, 1.0D);
        if (ocean <= 0.0D) return 0.0D;
        double angle = angle(turn, x, z);
        double abyss = share(abyssSums, x, z, minX, minZ, WEIGHT_WINDOW);
        for (double y : PATH_CHECKS) {
            abyss = Math.min(abyss, share(abyssSums, x + offsetX(angle, y), z + offsetZ(angle, y), minX, minZ, WEIGHT_WINDOW));
        }
        double inner = Mth.clamp((abyss - 0.74D) / 0.14D, 0.0D, 1.0D);
        double allow = ocean * inner;
        return allow * allow * (3.0D - 2.0D * allow);
    }

    private static double angle(NormalNoise noise, double x, double z) {
        return 6.0D * noise.getValue(x * 0.12D, 700.0D, z * 0.12D);
    }

    private static double turned(double y) {
        double depth = Math.max(0.0D, DRIFT_START - y);
        return DRIFT_TURN * depth * depth / (depth + DRIFT_EASE);
    }

    private static double offsetX(double angle, double y) {
        return DRIFT_RADIUS * (Math.cos(angle + turned(y)) - Math.cos(angle));
    }

    private static double offsetZ(double angle, double y) {
        return DRIFT_RADIUS * (Math.sin(angle + turned(y)) - Math.sin(angle));
    }

    private static double share(int[][] sums, double x, double z, int minX, int minZ, int window) {
        int i = Mth.clamp(Mth.floor((x - minX) / 4.0D) + BIOME_MARGIN, window, BIOMES - 1 - window);
        int j = Mth.clamp(Mth.floor((z - minZ) / 4.0D) + BIOME_MARGIN, window, BIOMES - 1 - window);
        int count = sums[i + window + 1][j + window + 1] - sums[i - window][j + window + 1] - sums[i + window + 1][j - window] + sums[i - window][j - window];
        return count / (double) Mth.square(window * 2 + 1);
    }

    private static boolean biomeSums(BiomeSource source, RandomState randomState, int chunkX, int chunkZ, int[][] abyssSums, int[][] oceanSums) {
        Map<Long, Integer> tiles;
        synchronized (TILES) {
            tiles = TILES.computeIfAbsent(randomState, state -> new ConcurrentHashMap<>());
        }
        if (tiles.size() > MAX_TILES) tiles.clear();
        int startX = (chunkX << 2) - BIOME_MARGIN;
        int startZ = (chunkZ << 2) - BIOME_MARGIN;
        for (int i = 0; i < BIOMES; i++) {
            for (int j = 0; j < BIOMES; j++) {
                int quartX = startX + i;
                int quartZ = startZ + j;
                long key = ((long) (quartX >> 2) << 32) ^ ((quartZ >> 2) & 0xFFFFFFFFL);
                Integer tile = tiles.get(key);
                if (tile == null) {
                    tile = tile(source, randomState, quartX >> 2, quartZ >> 2);
                    tiles.put(key, tile);
                }
                int bit = (quartX & 3) << 2 | quartZ & 3;
                abyssSums[i + 1][j + 1] = abyssSums[i][j + 1] + abyssSums[i + 1][j] - abyssSums[i][j] + (tile >>> bit & 1);
                oceanSums[i + 1][j + 1] = oceanSums[i][j + 1] + oceanSums[i + 1][j] - oceanSums[i][j] + (tile >>> bit + 16 & 1);
            }
        }
        return oceanSums[BIOMES][BIOMES] > 0;
    }

    private static int tile(BiomeSource source, RandomState randomState, int chunkX, int chunkZ) {
        int tile = 0;
        int abyssY = QuartPos.fromBlock(OWAbyssCaverns.SAMPLE_Y);
        for (int bit = 0; bit < 16; bit++) {
            int quartX = (chunkX << 2) + (bit >> 2);
            int quartZ = (chunkZ << 2) + (bit & 3);
            if (!OWBiomes.isAbyss(source.getNoiseBiome(quartX, abyssY, quartZ, randomState.sampler()))) continue;
            tile |= 1 << bit;
            Holder<Biome> surface = source.getNoiseBiome(quartX, OWAbyssClimate.SURFACE_QUART_Y, quartZ, randomState.sampler());
            if (surface.is(BiomeTags.IS_DEEP_OCEAN) || surface.is(OWBiomes.SCARLET_OCEAN_BIOME) || surface.is(OWBiomes.ICEBERG_SEA_BIOME)) tile |= 1 << bit + 16;
        }
        return tile;
    }

    private static double sample(double[][] grid, double u, double v) {
        int i = Mth.floor(u);
        int j = Mth.floor(v);
        return Mth.lerp2(u - i, v - j, grid[i][j], grid[i + 1][j], grid[i][j + 1], grid[i + 1][j + 1]);
    }

    private static double interpolate(double[][][] grid, int lx, int y, int lz) {
        double v = Mth.clamp((y - BOTTOM) / 4.0D, 0.0D, LAYERS - 1.0D);
        int i = lx >> 2;
        int k = Math.min(Mth.floor(v), LAYERS - 2);
        int j = lz >> 2;
        return Mth.lerp3((lx & 3) / 4.0D, v - k, (lz & 3) / 4.0D,
                grid[i][k][j], grid[i + 1][k][j], grid[i][k + 1][j], grid[i + 1][k + 1][j],
                grid[i][k][j + 1], grid[i + 1][k][j + 1], grid[i][k + 1][j + 1], grid[i + 1][k + 1][j + 1]);
    }
}
