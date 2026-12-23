package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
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
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.tiew.operationWild.OperationWild;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public class OWTerrainSmoothing {
    public static final TagKey<Biome> FLATTENED_TERRAIN = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "flattened_terrain"));
    private static final ResourceLocation RANDOM_ID = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "terrain_smoothing");
    private static final int GRID = 8;
    private static final int SAMPLE = 4;
    private static final int HEIGHT_RADIUS = 12;
    private static final int WEIGHT_RADIUS = 2;
    private static final double FLATTEN = 0.8;
    private static final double SWELL = 2.6;
    private static final double SWELL_SCALE = 1.0 / 90.0;
    private static final double RIPPLE = 1.0;
    private static final double RIPPLE_SCALE = 1.0 / 30.0;
    private static final int WATER_RADIUS = 48;
    private static final double SAMPLE_REACH = 1.5;
    private static final double BANK_SLOPE = 0.35;
    private static final double BANK_BEND = 24.0;
    private static final double BANK_CURVE = 0.03;
    private static final double SHORE_FLAT = 4.0;
    private static final int STRUCTURE_FALLOFF = 12;
    private static final int STRUCTURE_DEPTH = 12;
    private static final int FILL_DEPTH = 24;
    private static final int MAX_CACHE = 400_000;
    private static final int NO_WATER = Integer.MIN_VALUE;
    private static final Map<RandomState, Map<Long, Long>> CACHE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<RandomState, SimplexNoise> NOISES = Collections.synchronizedMap(new WeakHashMap<>());

    public static void apply(NoiseBasedChunkGenerator generator, LevelHeightAccessor heightAccessor, StructureManager structureManager, RandomState randomState, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        Map<Long, Long> cache = CACHE.computeIfAbsent(randomState, r -> new ConcurrentHashMap<>());
        if (cache.size() > MAX_CACHE) cache.clear();
        Field field = Field.compute(cache, generator, randomState, heightAccessor, minX, minZ);
        if (field.isEmpty()) return;

        List<BoundingBox> blockers = new ArrayList<>();
        for (StructureStart start : structureManager.startsForStructure(chunk.getPos(), s -> s.terrainAdaptation() != TerrainAdjustment.NONE && s.terrainAdaptation() != TerrainAdjustment.ENCAPSULATE)) {
            for (StructurePiece piece : start.getPieces()) blockers.add(piece.getBoundingBox());
        }

        Water water = Water.around(cache, generator, randomState, heightAccessor, minX, minZ);
        SimplexNoise noise = NOISES.computeIfAbsent(randomState, r -> new SimplexNoise(r.getOrCreateRandomFactory(RANDOM_ID).fromHashOf("undulation")));
        int seaLevel = generator.getSeaLevel();
        BlockState stone = generator.generatorSettings().value().defaultBlock();
        BlockState air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = minX + lx;
                int z = minZ + lz;
                int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                if (top < seaLevel) continue;
                double weight = field.weight(lx, lz) * structureFactor(blockers, x, z, top);
                if (weight < 0.02) continue;
                if (!chunk.getBlockState(cursor.set(x, top + 1, z)).getFluidState().isEmpty()) continue;
                double target = field.top(lx, lz) + undulation(noise, x, z);
                int newTop = newTop(top, target, weight, seaLevel, water, x, z);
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

    public static int newTop(int top, double target, double weight, int seaLevel, Water water, int x, int z) {
        double desired = top + (target - top) * weight * FLATTEN;
        double upper = Double.MAX_VALUE;
        double lower = -Double.MAX_VALUE;
        for (int i = 0; i < water.count; i++) {
            double dx = water.xs[i] - x;
            double dz = water.zs[i] - z;
            double squared = dx * dx + dz * dz;
            if (squared > (WATER_RADIUS + SAMPLE_REACH) * (WATER_RADIUS + SAMPLE_REACH)) continue;
            double distance = Math.max(Math.sqrt(squared) - SAMPLE_REACH, 0.0);
            double surface = water.levels[i] + 1;
            upper = Math.min(upper, surface + bank(distance));
            lower = Math.max(lower, surface - Math.max(distance - SHORE_FLAT, 0.0) * BANK_SLOPE);
        }
        desired = Math.min(desired, Math.max(top, upper));
        desired = Math.max(desired, Math.min(top, lower));
        return Math.max((int) Math.round(desired), seaLevel);
    }

    private static double bank(double distance) {
        double bend = Math.max(distance - BANK_BEND, 0.0);
        return distance * BANK_SLOPE + bend * bend * BANK_CURVE;
    }

    private static double undulation(SimplexNoise noise, int x, int z) {
        return SWELL * noise.getValue(x * SWELL_SCALE, z * SWELL_SCALE)
                + RIPPLE * noise.getValue(x * RIPPLE_SCALE + 517.0, z * RIPPLE_SCALE - 263.0);
    }

    private static double structureFactor(List<BoundingBox> blockers, int x, int z, int top) {
        double factor = 1.0;
        for (BoundingBox box : blockers) {
            if (box.maxY() < top - STRUCTURE_DEPTH) continue;
            int dx = Math.max(Math.max(box.minX() - x, x - box.maxX()), 0);
            int dz = Math.max(Math.max(box.minZ() - z, z - box.maxZ()), 0);
            double distance = Math.sqrt(dx * dx + dz * dz);
            double t = Mth.clamp(distance / STRUCTURE_FALLOFF, 0.0, 1.0);
            factor = Math.min(factor, t * t * (3.0 - 2.0 * t));
        }
        return factor;
    }

    private static long key(int x, int z, int kind) {
        return ((((long) x) << 32) ^ (z & 0xFFFFFFFFL)) * 2 + kind;
    }

    private static long column(Map<Long, Long> cache, NoiseBasedChunkGenerator generator, RandomState randomState, LevelHeightAccessor heightAccessor, int sx, int sz) {
        long key = key(sx, sz, 1);
        Long cached = cache.get(key);
        if (cached != null) return cached;
        int floor = heightAccessor.getMinBuildHeight();
        int level = NO_WATER;
        NoiseColumn column = generator.getBaseColumn(sx * SAMPLE, sz * SAMPLE, heightAccessor, randomState);
        if (column != null) {
            for (int y = heightAccessor.getMaxBuildHeight() - 1; y >= heightAccessor.getMinBuildHeight(); y--) {
                BlockState state = column.getBlock(y);
                if (state.isAir()) continue;
                if (!state.getFluidState().isEmpty()) {
                    if (level == NO_WATER) level = y;
                    continue;
                }
                floor = y + 1;
                break;
            }
        }
        long packed = ((long) floor << 32) | (level & 0xFFFFFFFFL);
        cache.put(key, packed);
        return packed;
    }

    private static int floor(long packed) {
        return (int) (packed >> 32);
    }

    private static int waterLevel(long packed) {
        return (int) packed;
    }

    public record Water(int count, int[] xs, int[] zs, int[] levels) {
        public static Water around(Map<Long, Long> cache, NoiseBasedChunkGenerator generator, RandomState randomState, LevelHeightAccessor heightAccessor, int minX, int minZ) {
            int sx0 = Math.floorDiv(minX - WATER_RADIUS, SAMPLE);
            int sz0 = Math.floorDiv(minZ - WATER_RADIUS, SAMPLE);
            int sx1 = Math.floorDiv(minX + 15 + WATER_RADIUS, SAMPLE) + 1;
            int sz1 = Math.floorDiv(minZ + 15 + WATER_RADIUS, SAMPLE) + 1;
            int capacity = (sx1 - sx0 + 1) * (sz1 - sz0 + 1);
            int[] xs = new int[capacity];
            int[] zs = new int[capacity];
            int[] levels = new int[capacity];
            int count = 0;
            for (int sx = sx0; sx <= sx1; sx++) {
                for (int sz = sz0; sz <= sz1; sz++) {
                    int level = waterLevel(column(cache, generator, randomState, heightAccessor, sx, sz));
                    if (level == NO_WATER) continue;
                    xs[count] = sx * SAMPLE;
                    zs[count] = sz * SAMPLE;
                    levels[count] = level;
                    count++;
                }
            }
            return new Water(count, xs, zs, levels);
        }
    }

    public record Field(double[][] tops, double[][] weights) {
        public static Field compute(Map<Long, Long> cache, NoiseBasedChunkGenerator generator, RandomState randomState, LevelHeightAccessor heightAccessor, int minX, int minZ) {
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
            int step = GRID / SAMPLE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    double heightSum = 0;
                    int heightCount = 0;
                    for (int di = -HEIGHT_RADIUS; di <= HEIGHT_RADIUS; di++) {
                        for (int dj = -HEIGHT_RADIUS; dj <= HEIGHT_RADIUS; dj++) {
                            heightSum += floor(column(cache, generator, randomState, heightAccessor, (gx0 + i + di) * step, (gz0 + j + dj) * step));
                            heightCount++;
                        }
                    }
                    tops[i][j] = heightSum / heightCount - 1;
                }
            }
            return new Field(tops, weights);
        }

        private static boolean flattened(Map<Long, Long> cache, NoiseBasedChunkGenerator generator, RandomState randomState, int gx, int gz) {
            long key = key(gx, gz, 0);
            Long cached = cache.get(key);
            if (cached != null) return cached == 1L;
            boolean flattened = generator.getBiomeSource()
                    .getNoiseBiome(QuartPos.fromBlock(gx * GRID), QuartPos.fromBlock(generator.getSeaLevel() + 8), QuartPos.fromBlock(gz * GRID), randomState.sampler())
                    .is(FLATTENED_TERRAIN);
            cache.put(key, flattened ? 1L : 0L);
            return flattened;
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
