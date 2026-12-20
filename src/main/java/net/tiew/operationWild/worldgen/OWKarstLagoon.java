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
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

public final class OWKarstLagoon {
    public static final int FLOOR = 58;
    public static final int FLOOD_TOP = 68;
    private static final int WINDOW = 6;
    private static final int MARGIN = WINDOW + 1;
    private static final int SIZE = 4 + MARGIN * 2;
    private static final int SEAL_DEPTH = 14;

    private OWKarstLagoon() {
    }

    public static int target(double noise) {
        return Mth.clamp(FLOOR - 1 + (int) Math.round(-5.0D * noise), 53, 60);
    }

    public static void apply(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk) {
        int seaLevel = generator.getSeaLevel();
        int quartY = QuartPos.fromBlock(seaLevel);
        int chunkQuartX = QuartPos.fromBlock(chunk.getPos().getMinBlockX());
        int chunkQuartZ = QuartPos.fromBlock(chunk.getPos().getMinBlockZ());
        boolean[][] own = new boolean[4][4];
        boolean any = false;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                own[i][j] = chunk.getNoiseBiome(chunkQuartX + i, quartY, chunkQuartZ + j).is(OWBiomes.KARST_SPIRES_BIOME);
                any |= own[i][j];
            }
        }
        if (!any) return;

        BiomeSource source = generator.getBiomeSource();
        int[][] sums = new int[SIZE + 1][SIZE + 1];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                boolean karst = source.getNoiseBiome(chunkQuartX - MARGIN + i, quartY, chunkQuartZ - MARGIN + j, randomState.sampler())
                        .is(OWBiomes.KARST_SPIRES_BIOME);
                sums[i + 1][j + 1] = sums[i][j + 1] + sums[i + 1][j] - sums[i][j] + (karst ? 1 : 0);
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
                double w = Mth.clamp((count / (double) window - 0.5) * 2.2, 0.0, 1.0);
                weights[a][b] = w * w * (3.0 - 2.0 * w);
            }
        }

        NormalNoise depthNoise = randomState.getOrCreateNoise(Noises.SWAMP);
        BlockState stone = generator.generatorSettings().value().defaultBlock();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int minY = chunk.getMinBuildHeight();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (!own[lx >> 2][lz >> 2]) continue;
                double weight = interpolate(weights, lx, lz);
                if (weight <= 0.0) continue;
                int x = minX + lx;
                int z = minZ + lz;
                int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                if (top > FLOOD_TOP) continue;
                int target = target(depthNoise.getValue(x, 0.0, z));
                int newTop = (int) Math.round(top + (target - top) * weight);
                for (int y = top; y > newTop; y--) {
                    chunk.setBlockState(cursor.set(x, y, z), y < seaLevel ? water : air, false);
                }
                for (int y = Math.max(minY + 1, newTop - SEAL_DEPTH); y <= newTop; y++) {
                    BlockState state = chunk.getBlockState(cursor.set(x, y, z));
                    if (state.isAir() || !state.getFluidState().isEmpty()) {
                        chunk.setBlockState(cursor, stone, false);
                    }
                }
            }
        }
    }

    private static double interpolate(double[][] weights, int lx, int lz) {
        double u = (lx - 1.5) / 4.0 + 1.0;
        double v = (lz - 1.5) / 4.0 + 1.0;
        int a = Mth.clamp(Mth.floor(u), 0, 4);
        int b = Mth.clamp(Mth.floor(v), 0, 4);
        return Mth.lerp2(u - a, v - b, weights[a][b], weights[a + 1][b], weights[a][b + 1], weights[a + 1][b + 1]);
    }
}
