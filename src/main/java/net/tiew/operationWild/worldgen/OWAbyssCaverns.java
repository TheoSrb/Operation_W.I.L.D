package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BlockTags;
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

public final class OWAbyssCaverns {
    public static final int CEILING = 10;
    public static final int FLOOR = -56;
    public static final int SAMPLE_Y = -32;
    private static final int WINDOW = 5;
    private static final int MARGIN = WINDOW + 1;
    private static final int SIZE = 4 + MARGIN * 2;
    private static final int ROCK_UNDER_SEAFLOOR = 14;
    private static final int GRID_BOTTOM = -64;
    private static final int GRID_LAYERS = 30;
    private static final double RIFT_WIDTH = 0.045D;
    private static final double SEAL = 0.3D;
    private static final int RIM = 3;
    private static final int WATER_CAP = 60;

    private OWAbyssCaverns() {
    }

    public static boolean isAbyss(ChunkAccess chunk, int quartX, int quartZ) {
        return chunk.getNoiseBiome(quartX, QuartPos.fromBlock(SAMPLE_Y), quartZ).is(OWBiomes.BIOLUMINESCENT_ABYSS_BIOME);
    }

    public static void apply(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk) {
        int minY = chunk.getMinBuildHeight();
        if (minY > FLOOR - 4) return;
        int chunkQuartX = QuartPos.fromBlock(chunk.getPos().getMinBlockX());
        int chunkQuartZ = QuartPos.fromBlock(chunk.getPos().getMinBlockZ());
        boolean[][] own = new boolean[4][4];
        boolean any = false;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                own[i][j] = isAbyss(chunk, chunkQuartX + i, chunkQuartZ + j);
                any |= own[i][j];
            }
        }
        if (!any) return;

        Field field = field(generator.getBiomeSource(), randomState, chunkQuartX, chunkQuartZ);
        NormalNoise ceilingNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_CEILING);
        NormalNoise floorNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_FLOOR);
        NormalNoise shapeNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_SHAPE);
        NormalNoise pillarNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_PILLAR);
        NormalNoise chamberNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_CHAMBER);
        NormalNoise riftNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_RIFT);
        NormalNoise riftGateNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_RIFT_GATE);
        NormalNoise clayNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ROOTED_PATCH);
        NormalNoise sandNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.PODZOL_PATCH);

        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        double[][][] shape = new double[5][GRID_LAYERS][5];
        for (int i = 0; i < 5; i++) {
            for (int k = 0; k < GRID_LAYERS; k++) {
                for (int j = 0; j < 5; j++) {
                    shape[i][k][j] = shapeNoise.getValue(minX + i * 4, GRID_BOTTOM + k * 4, minZ + j * 4);
                }
            }
        }

        BlockState water = Blocks.WATER.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (!own[lx >> 2][lz >> 2]) continue;
                int x = minX + lx;
                int z = minZ + lz;
                double weight = interpolate(field.weights(), lx, lz);
                boolean rim = field.rim(lx, lz, weight);
                double open = Mth.clamp((weight - SEAL) / (1.0D - SEAL), 0.0D, 1.0D);
                int seafloor = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                double chamber = chamberNoise.getValue(x, 0.0D, z);
                double ceiling = CEILING + 12.0D * ceilingNoise.getValue(x, 0.0D, z) - 14.0D * Math.max(0.0D, chamber - 0.3D);
                double floor = FLOOR + 3.0D * floorNoise.getValue(x, 0.0D, z) + 10.0D * Math.max(0.0D, -chamber - 0.4D);
                ceiling = Math.min(ceiling, seafloor - ROCK_UNDER_SEAFLOOR);
                floor = Math.max(floor, minY + 5);
                double middle = (ceiling + floor) * 0.5D;
                double half = (ceiling - floor) * 0.5D;
                double pillar = pillarNoise.getValue(x, 0.0D, z);

                if (!rim && open > 0.05D && half > 2.0D) {
                    int bottom = Mth.floor(floor) - 4;
                    int top = Mth.ceil(ceiling) + 4;
                    for (int y = Math.max(minY + 1, bottom); y <= top; y++) {
                        double t = (y - middle) / half;
                        double n = shape(shape, lx, y, lz);
                        if (Math.abs(t) >= open * (0.9D + 0.3D * n) - 0.05D) continue;
                        double t2 = t * t;
                        if (pillar > 0.55D - 0.3D * t2 * t2 + 0.12D * n) continue;
                        setWater(chunk, cursor.set(x, y, z), water);
                    }
                }

                double gate = Mth.clamp((riftGateNoise.getValue(x, 0.0D, z) + 0.05D) / 0.25D, 0.0D, 1.0D);
                double width = RIFT_WIDTH * gate * Mth.clamp((weight - 0.5D) / 0.3D, 0.0D, 1.0D);
                if (!rim && width > 0.0D) {
                    double ridge = Math.abs(riftNoise.getValue(x, 0.0D, z));
                    if (ridge < width * 1.3D) {
                        for (int y = Mth.floor(ceiling) - 4; y < seafloor; y++) {
                            double jitter = 0.8D + 0.4D * shapeNoise.getValue(x * 2.0D, y * 2.0D, z * 2.0D);
                            if (ridge < width * jitter) setWater(chunk, cursor.set(x, y, z), water);
                        }
                    }
                }

                int floodTop = Math.min(seafloor - 1, WATER_CAP);
                fill(chunk, cursor, x, z, minY + 1, WATER_CAP, rim);
                if (rim) continue;

                BlockState sediment = sediment(clayNoise.getValue(x, 0.0D, z), sandNoise.getValue(x, 0.0D, z));
                for (int y = minY + 3; y < Math.min(floodTop, seafloor - 2); y++) {
                    if (!chunk.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER)) continue;
                    if (!chunk.getBlockState(cursor.set(x, y - 1, z)).is(BlockTags.BASE_STONE_OVERWORLD)) continue;
                    chunk.setBlockState(cursor, sediment, false);
                    if (chunk.getBlockState(cursor.set(x, y - 2, z)).is(BlockTags.BASE_STONE_OVERWORLD)
                            && chunk.getBlockState(cursor.set(x, y - 3, z)).isSolid()) {
                        chunk.setBlockState(cursor.set(x, y - 2, z), sediment, false);
                    }
                }
            }
        }
    }

    public static void refill(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk) {
        int minY = chunk.getMinBuildHeight();
        if (minY > FLOOR - 4) return;
        int chunkQuartX = QuartPos.fromBlock(chunk.getPos().getMinBlockX());
        int chunkQuartZ = QuartPos.fromBlock(chunk.getPos().getMinBlockZ());
        boolean any = false;
        for (int qx = 0; qx < 4 && !any; qx++) {
            for (int qz = 0; qz < 4 && !any; qz++) {
                any = isAbyss(chunk, chunkQuartX + qx, chunkQuartZ + qz);
            }
        }
        if (!any) return;
        Field field = field(generator.getBiomeSource(), randomState, chunkQuartX, chunkQuartZ);
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (!isAbyss(chunk, chunkQuartX + (lx >> 2), chunkQuartZ + (lz >> 2))) continue;
                boolean rim = field.rim(lx, lz, interpolate(field.weights(), lx, lz));
                fill(chunk, cursor, minX + lx, minZ + lz, minY + 1, WATER_CAP, rim);
            }
        }
    }

    private static void fill(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int x, int z, int bottom, int top, boolean rim) {
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        for (int y = bottom; y <= top; y++) {
            BlockState state = chunk.getBlockState(cursor.set(x, y, z));
            if (!state.isAir() && !state.is(Blocks.LAVA)) continue;
            chunk.setBlockState(cursor, rim ? (y < 0 ? deepslate : stone) : water, false);
        }
    }

    private static BlockState sediment(double clay, double sand) {
        if (clay > 0.45D) return Blocks.CLAY.defaultBlockState();
        if (sand > 0.3D) return Blocks.SAND.defaultBlockState();
        return Blocks.GRAVEL.defaultBlockState();
    }

    private static void setWater(ChunkAccess chunk, BlockPos pos, BlockState water) {
        BlockState state = chunk.getBlockState(pos);
        if (state.is(Blocks.BEDROCK) || state.is(Blocks.WATER)) return;
        chunk.setBlockState(pos, water, false);
    }

    private static double shape(double[][][] grid, int lx, int y, int lz) {
        double u = lx / 4.0D;
        double v = (y - GRID_BOTTOM) / 4.0D;
        double w = lz / 4.0D;
        int i = Mth.clamp(Mth.floor(u), 0, 3);
        int k = Mth.clamp(Mth.floor(v), 0, GRID_LAYERS - 2);
        int j = Mth.clamp(Mth.floor(w), 0, 3);
        return Mth.lerp3(u - i, Mth.clamp(v - k, 0.0D, 1.0D), w - j,
                grid[i][k][j], grid[i + 1][k][j], grid[i][k + 1][j], grid[i + 1][k + 1][j],
                grid[i][k][j + 1], grid[i + 1][k][j + 1], grid[i][k + 1][j + 1], grid[i + 1][k + 1][j + 1]);
    }

    private record Field(boolean[][] grid, double[][] weights) {
        boolean rim(int lx, int lz, double weight) {
            if (weight < SEAL) return true;
            for (int qx = Math.floorDiv(lx - RIM, 4); qx <= Math.floorDiv(lx + RIM, 4); qx++) {
                for (int qz = Math.floorDiv(lz - RIM, 4); qz <= Math.floorDiv(lz + RIM, 4); qz++) {
                    if (!grid[qx + MARGIN][qz + MARGIN]) return true;
                }
            }
            return false;
        }
    }

    private static Field field(BiomeSource source, RandomState randomState, int chunkQuartX, int chunkQuartZ) {
        int quartY = QuartPos.fromBlock(SAMPLE_Y);
        boolean[][] grid = new boolean[SIZE][SIZE];
        int[][] sums = new int[SIZE + 1][SIZE + 1];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                boolean abyss = source.getNoiseBiome(chunkQuartX - MARGIN + i, quartY, chunkQuartZ - MARGIN + j, randomState.sampler())
                        .is(OWBiomes.BIOLUMINESCENT_ABYSS_BIOME);
                grid[i][j] = abyss;
                sums[i + 1][j + 1] = sums[i][j + 1] + sums[i + 1][j] - sums[i][j] + (abyss ? 1 : 0);
            }
        }
        double[][] weights = new double[6][6];
        int window = (WINDOW * 2 + 1) * (WINDOW * 2 + 1);
        for (int a = 0; a < 6; a++) {
            for (int b = 0; b < 6; b++) {
                int ci = a - 1 + MARGIN;
                int cj = b - 1 + MARGIN;
                int count = sums[ci + WINDOW + 1][cj + WINDOW + 1] - sums[ci - WINDOW][cj + WINDOW + 1]
                        - sums[ci + WINDOW + 1][cj - WINDOW] + sums[ci - WINDOW][cj - WINDOW];
                double w = Mth.clamp((count / (double) window - 0.45D) * 2.2D, 0.0D, 1.0D);
                weights[a][b] = w * w * (3.0D - 2.0D * w);
            }
        }
        return new Field(grid, weights);
    }

    private static double interpolate(double[][] weights, int lx, int lz) {
        double u = (lx - 1.5D) / 4.0D + 1.0D;
        double v = (lz - 1.5D) / 4.0D + 1.0D;
        int a = Mth.clamp(Mth.floor(u), 0, 4);
        int b = Mth.clamp(Mth.floor(v), 0, 4);
        return Mth.lerp2(u - a, v - b, weights[a][b], weights[a + 1][b], weights[a][b + 1], weights[a + 1][b + 1]);
    }
}
