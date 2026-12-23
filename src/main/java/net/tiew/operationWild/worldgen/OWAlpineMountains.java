package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeSource;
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
import net.tiew.operationWild.worldgen.biome.OWBiomes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class OWAlpineMountains {
    private static final int CELL = 16;
    private static final int REACH = 128;
    private static final int MARGIN = REACH / CELL + 1;
    private static final int SIZE = MARGIN * 2 + 2;
    private static final int PROBE_QUART_Y = 36;
    private static final double EDGE = 0.5D;
    private static final double PLATEAU = 0.98D;
    private static final double VALLEY = 100.0D;
    private static final double RELIEF = 62.0D;
    private static final double RIDGE_SCALE = 1.0D / 190.0D;
    private static final double SPUR_SCALE = 1.0D / 85.0D;
    private static final double SUMMIT_SCALE = 1.0D / 260.0D;
    private static final double DETAIL_SCALE = 1.0D / 19.0D;
    private static final int MAX_TOP = 250;
    private static final int STRUCTURE_FALLOFF = 12;
    private static final int STRUCTURE_DEPTH = 12;
    private static final int MAX_CACHE = 400_000;
    private static final ResourceLocation RANDOM_ID = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "alpine_mountains");
    private static final Map<RandomState, World> WORLDS = Collections.synchronizedMap(new WeakHashMap<>());

    private OWAlpineMountains() {
    }

    private record World(SimplexNoise ridge, SimplexNoise spur, SimplexNoise detail, Map<Long, Boolean> cells) {
        static World create(RandomState randomState) {
            var factory = randomState.getOrCreateRandomFactory(RANDOM_ID);
            return new World(new SimplexNoise(factory.fromHashOf("ridge")), new SimplexNoise(factory.fromHashOf("spur")),
                    new SimplexNoise(factory.fromHashOf("detail")), new ConcurrentHashMap<>());
        }

        double elevation(int x, int z) {
            double crest = 1.0D - Math.abs(ridge.getValue(x * RIDGE_SCALE, z * RIDGE_SCALE));
            double spurs = 1.0D - Math.abs(spur.getValue(x * SPUR_SCALE, z * SPUR_SCALE));
            double shape = Math.pow(crest, 1.3D) * (0.72D + 0.28D * spurs);
            double summit = 1.0D + 0.14D * ridge.getValue(x * SUMMIT_SCALE + 913.0D, z * SUMMIT_SCALE - 377.0D);
            return VALLEY + RELIEF * shape * summit + 2.0D * detail.getValue(x * DETAIL_SCALE, z * DETAIL_SCALE);
        }
    }

    public static void apply(NoiseBasedChunkGenerator generator, StructureManager structureManager, RandomState randomState, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        World world = world(randomState);
        boolean[] cells = cells(world, generator.getBiomeSource(), randomState, minX, minZ);
        if (cells == null) return;

        List<BoundingBox> blockers = new ArrayList<>();
        for (StructureStart start : structureManager.startsForStructure(chunk.getPos(), s -> s.terrainAdaptation() == TerrainAdjustment.BEARD_THIN || s.terrainAdaptation() == TerrainAdjustment.BEARD_BOX)) {
            for (StructurePiece piece : start.getPieces()) blockers.add(piece.getBoundingBox());
        }

        BlockState stone = generator.generatorSettings().value().defaultBlock();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = minX + lx;
                int z = minZ + lz;
                int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                double weight = weight(cells, lx, lz) * structureFactor(blockers, x, z, top);
                int raised = raised(world, x, z, top, weight);
                for (int y = top + 1; y <= raised; y++) {
                    chunk.setBlockState(cursor.set(x, y, z), stone, false);
                }
            }
        }
    }

    public static int height(NoiseBasedChunkGenerator generator, RandomState randomState, int x, int z, int top) {
        World world = world(randomState);
        int minX = x & ~15;
        int minZ = z & ~15;
        boolean[] cells = cells(world, generator.getBiomeSource(), randomState, minX, minZ);
        return cells == null ? top : raised(world, x, z, top, weight(cells, x - minX, z - minZ));
    }

    private static int raised(World world, int x, int z, int top, double weight) {
        if (weight <= 0.0D) return top;
        double gain = world.elevation(x, z) - top;
        return gain <= 0.0D ? top : Math.min(MAX_TOP, (int) Math.round(top + gain * weight));
    }

    private static World world(RandomState randomState) {
        World world = WORLDS.computeIfAbsent(randomState, World::create);
        if (world.cells().size() > MAX_CACHE) world.cells().clear();
        return world;
    }

    private static boolean[] cells(World world, BiomeSource source, RandomState randomState, int minX, int minZ) {
        boolean[] cells = new boolean[SIZE * SIZE];
        boolean any = false;
        int cellX = Math.floorDiv(minX, CELL) - MARGIN;
        int cellZ = Math.floorDiv(minZ, CELL) - MARGIN;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                boolean alpine = alpine(world, source, randomState, cellX + i, cellZ + j);
                cells[i * SIZE + j] = alpine;
                any |= alpine;
            }
        }
        return any ? cells : null;
    }

    private static boolean alpine(World world, BiomeSource source, RandomState randomState, int cellX, int cellZ) {
        long key = ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        Boolean cached = world.cells().get(key);
        if (cached != null) return cached;
        boolean alpine = source.getNoiseBiome(QuartPos.fromBlock(cellX * CELL), PROBE_QUART_Y, QuartPos.fromBlock(cellZ * CELL), randomState.sampler())
                .is(OWBiomes.ALPINE_FOREST_BIOME);
        world.cells().put(key, alpine);
        return alpine;
    }

    private static double weight(boolean[] cells, int lx, int lz) {
        double inside = 0.0D;
        double total = 0.0D;
        for (int i = 0; i < SIZE; i++) {
            double dx = (i - MARGIN) * CELL - lx;
            for (int j = 0; j < SIZE; j++) {
                double dz = (j - MARGIN) * CELL - lz;
                double falloff = 1.0D - (dx * dx + dz * dz) / (REACH * REACH);
                if (falloff <= 0.0D) continue;
                total += falloff * falloff;
                if (cells[i * SIZE + j]) inside += falloff * falloff;
            }
        }
        double depth = Mth.clamp((inside / total - EDGE) / (PLATEAU - EDGE), 0.0D, 1.0D);
        return 0.6D * depth + 0.4D * smooth(depth);
    }

    private static double structureFactor(List<BoundingBox> blockers, int x, int z, int top) {
        double factor = 1.0D;
        for (BoundingBox box : blockers) {
            if (box.maxY() < top - STRUCTURE_DEPTH) continue;
            int dx = Math.max(Math.max(box.minX() - x, x - box.maxX()), 0);
            int dz = Math.max(Math.max(box.minZ() - z, z - box.maxZ()), 0);
            factor = Math.min(factor, smooth(Math.sqrt(dx * dx + dz * dz) / STRUCTURE_FALLOFF));
        }
        return factor;
    }

    private static double smooth(double value) {
        double t = Mth.clamp(value, 0.0D, 1.0D);
        return t * t * (3.0D - 2.0D * t);
    }
}
