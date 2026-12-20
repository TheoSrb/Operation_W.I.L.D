package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.tiew.operationWild.OperationWild;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public class OWTerrainSmoothing {
    public static final TagKey<Biome> FLATTENED_TERRAIN = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "flattened_terrain"));
    private static final int GRID = 8;
    private static final int HEIGHT_RADIUS = 12;
    private static final int WEIGHT_RADIUS = 2;
    private static final int STRUCTURE_FALLOFF = 12;
    private static final int FILL_DEPTH = 24;
    private static final int MAX_CACHE = 400_000;
    private static final Map<RandomState, Map<Long, Integer>> CACHE = Collections.synchronizedMap(new WeakHashMap<>());

    public static void apply(NoiseBasedChunkGenerator generator, LevelHeightAccessor heightAccessor, StructureManager structureManager, RandomState randomState, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        Field field = Field.compute(generator, randomState, heightAccessor, minX, minZ);
        if (field.isEmpty()) return;

        List<BoundingBox> blockers = new ArrayList<>();
        for (StructureStart start : structureManager.startsForStructure(chunk.getPos(), s -> s.terrainAdaptation() != TerrainAdjustment.NONE && s.terrainAdaptation() != TerrainAdjustment.ENCAPSULATE)) {
            for (StructurePiece piece : start.getPieces()) blockers.add(piece.getBoundingBox());
        }

        int seaLevel = generator.getSeaLevel();
        BlockState stone = generator.generatorSettings().value().defaultBlock();
        BlockState air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = minX + lx;
                int z = minZ + lz;
                double weight = field.weight(lx, lz) * structureFactor(blockers, x, z);
                if (weight < 0.02) continue;
                int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                if (top < seaLevel) continue;
                if (!chunk.getBlockState(cursor.set(x, top + 1, z)).getFluidState().isEmpty()) continue;
                int newTop = newTop(top, field.top(lx, lz), weight, seaLevel);
                if (newTop < top) {
                    for (int y = newTop + 1; y <= top; y++) chunk.setBlockState(cursor.set(x, y, z), air, false);
                    for (int y = newTop; y > newTop - FILL_DEPTH; y--) {
                        BlockState state = chunk.getBlockState(cursor.set(x, y, z));
                        if (!state.isAir() && state.getFluidState().isEmpty()) break;
                        chunk.setBlockState(cursor, stone, false);
                    }
                } else if (newTop > top) {
                    for (int y = top + 1; y <= newTop; y++) chunk.setBlockState(cursor.set(x, y, z), stone, false);
                }
            }
        }
    }

    public static int newTop(int top, double target, double weight, int seaLevel) {
        int result = (int) Math.round(top + (target - top) * weight);
        return Math.max(result, seaLevel);
    }

    private static double structureFactor(List<BoundingBox> blockers, int x, int z) {
        double factor = 1.0;
        for (BoundingBox box : blockers) {
            int dx = Math.max(Math.max(box.minX() - x, x - box.maxX()), 0);
            int dz = Math.max(Math.max(box.minZ() - z, z - box.maxZ()), 0);
            factor = Math.min(factor, Mth.clamp(Math.max(dx, dz) / (double) STRUCTURE_FALLOFF, 0.0, 1.0));
        }
        return factor;
    }

    public record Field(double[][] tops, double[][] weights) {
        public static Field compute(NoiseBasedChunkGenerator generator, RandomState randomState, LevelHeightAccessor heightAccessor, int minX, int minZ) {
            Map<Long, Integer> cache = CACHE.computeIfAbsent(randomState, r -> new ConcurrentHashMap<>());
            if (cache.size() > MAX_CACHE) cache.clear();
            int gx0 = Math.floorDiv(minX, GRID);
            int gz0 = Math.floorDiv(minZ, GRID);
            double[][] tops = new double[3][3];
            double[][] weights = new double[3][3];
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    double inside = 0;
                    int weightCount = 0;
                    for (int di = -WEIGHT_RADIUS; di <= WEIGHT_RADIUS; di++) {
                        for (int dj = -WEIGHT_RADIUS; dj <= WEIGHT_RADIUS; dj++) {
                            inside += flattened(cache, generator, randomState, gx0 + i + di, gz0 + j + dj) ? 1 : 0;
                            weightCount++;
                        }
                    }
                    double w = Mth.clamp(inside / weightCount * 2.0, 0.0, 1.0);
                    weights[i][j] = w * w * (3.0 - 2.0 * w);
                }
            }
            boolean any = false;
            for (double[] row : weights) for (double w : row) any |= w > 0;
            if (!any) return new Field(tops, weights);
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    double heightSum = 0;
                    int heightCount = 0;
                    for (int di = -HEIGHT_RADIUS; di <= HEIGHT_RADIUS; di++) {
                        for (int dj = -HEIGHT_RADIUS; dj <= HEIGHT_RADIUS; dj++) {
                            heightSum += height(cache, generator, randomState, heightAccessor, gx0 + i + di, gz0 + j + dj);
                            heightCount++;
                        }
                    }
                    tops[i][j] = heightSum / heightCount - 1;
                }
            }
            return new Field(tops, weights);
        }

        private static boolean flattened(Map<Long, Integer> cache, NoiseBasedChunkGenerator generator, RandomState randomState, int gx, int gz) {
            long key = (((long) gx << 32) ^ (gz & 0xFFFFFFFFL)) * 2;
            Integer cached = cache.get(key);
            if (cached != null) return cached == 1;
            boolean flattened = generator.getBiomeSource()
                    .getNoiseBiome(QuartPos.fromBlock(gx * GRID), QuartPos.fromBlock(generator.getSeaLevel() + 8), QuartPos.fromBlock(gz * GRID), randomState.sampler())
                    .is(FLATTENED_TERRAIN);
            cache.put(key, flattened ? 1 : 0);
            return flattened;
        }

        private static int height(Map<Long, Integer> cache, NoiseBasedChunkGenerator generator, RandomState randomState, LevelHeightAccessor heightAccessor, int gx, int gz) {
            long key = (((long) gx << 32) ^ (gz & 0xFFFFFFFFL)) * 2 + 1;
            Integer cached = cache.get(key);
            if (cached != null) return cached;
            int height = generator.getBaseHeight(gx * GRID, gz * GRID, Heightmap.Types.OCEAN_FLOOR_WG, heightAccessor, randomState);
            cache.put(key, height);
            return height;
        }

        public boolean isEmpty() {
            for (double[] row : weights) for (double w : row) if (w > 0) return false;
            return true;
        }

        public double weight(int lx, int lz) {
            return lerp(weights, lx, lz);
        }

        public double top(int lx, int lz) {
            return lerp(tops, lx, lz);
        }

        private static double lerp(double[][] grid, int lx, int lz) {
            int i = lx / GRID;
            int j = lz / GRID;
            double tx = (lx % GRID) / (double) GRID;
            double tz = (lz % GRID) / (double) GRID;
            return Mth.lerp2(tx, tz, grid[i][j], grid[i + 1][j], grid[i][j + 1], grid[i + 1][j + 1]);
        }
    }
}
