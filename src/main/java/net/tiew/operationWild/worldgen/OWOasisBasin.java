package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import net.tiew.operationWild.worldgen.biome.OWOasisSites;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class OWOasisBasin {
    private static final double EDGE_FADE = 22.0;
    private static final int POOL_SEAL = 12;
    private static final int BANK_SEAL = 10;
    private static final int MAX_CACHE = 50_000;
    private static final int NO_WATER = Integer.MIN_VALUE;
    private static final Map<RandomState, Map<Long, Integer>> WATER_LEVELS = Collections.synchronizedMap(new WeakHashMap<>());

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();
    private static final BlockState SAND = Blocks.SAND.defaultBlockState();
    private static final BlockState SANDSTONE = Blocks.SANDSTONE.defaultBlockState();
    private static final BlockState CALCITE = Blocks.CALCITE.defaultBlockState();
    private static final BlockState GRASS = Blocks.GRASS_BLOCK.defaultBlockState();
    private static final BlockState MOSS = Blocks.MOSS_BLOCK.defaultBlockState();
    private static final BlockState DIRT = Blocks.DIRT.defaultBlockState();
    private static final BlockState CLAY = Blocks.CLAY.defaultBlockState();
    private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();

    private OWOasisBasin() {
    }

    public static void apply(NoiseBasedChunkGenerator generator, LevelHeightAccessor heightAccessor, RandomState randomState, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        long salt = OWOasisSites.salt(randomState.sampler());
        List<OWOasisSites.Site> sites = new ArrayList<>();
        int cellX0 = Math.floorDiv(minX - OWOasisSites.CELL / 2, OWOasisSites.CELL);
        int cellZ0 = Math.floorDiv(minZ - OWOasisSites.CELL / 2, OWOasisSites.CELL);
        for (int cx = cellX0 - 1; cx <= cellX0 + 2; cx++) {
            for (int cz = cellZ0 - 1; cz <= cellZ0 + 2; cz++) {
                OWOasisSites.Site site = OWOasisSites.site(salt, cx, cz);
                double reach = site.maxReach();
                double nearX = Mth.clamp(site.centerX(), minX, minX + 15);
                double nearZ = Mth.clamp(site.centerZ(), minZ, minZ + 15);
                if (Mth.square(nearX - site.centerX()) + Mth.square(nearZ - site.centerZ()) > reach * reach) continue;
                if (!generator.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(Mth.floor(site.centerX())), QuartPos.fromBlock(72),
                        QuartPos.fromBlock(Mth.floor(site.centerZ())), randomState.sampler()).is(OWBiomes.OASIS_BIOME)) continue;
                sites.add(site);
            }
        }
        if (sites.isEmpty()) return;

        BlockState stone = generator.generatorSettings().value().defaultBlock();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minY = chunk.getMinBuildHeight() + 1;
        for (OWOasisSites.Site site : sites) {
            int water = waterLevel(generator, randomState, heightAccessor, site);
            if (water == NO_WATER) continue;
            for (int lx = 0; lx < 16; lx++) {
                for (int lz = 0; lz < 16; lz++) {
                    int x = minX + lx;
                    int z = minZ + lz;
                    double offsetX = x + 0.5 - site.centerX();
                    double offsetZ = z + 0.5 - site.centerZ();
                    double rho = Math.sqrt(offsetX * offsetX + offsetZ * offsetZ);
                    double angle = Mth.atan2(offsetZ, offsetX);
                    double edge = site.edgeAt(angle);
                    if (rho >= edge) continue;
                    int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                    double sdf = site.poolDistance(offsetX, offsetZ, angle);
                    if (sdf < 0) {
                        carvePool(chunk, cursor, site, x, z, top, sdf, water, stone, minY);
                        continue;
                    }
                    double fade = smooth((rho - (edge - EDGE_FADE)) / EDGE_FADE);
                    double target = water + 1 + Math.min(1.0, Math.max(0.0, sdf - 8.0) * 0.06);
                    target = Mth.lerp(fade, target, top);
                    int newTop = (int) Math.round(target);
                    if (sdf < 3.0) newTop = Math.max(newTop, water + 1);
                    if (newTop == top && fade > 0.999) continue;
                    reshapeColumn(chunk, cursor, site, x, z, top, newTop, sdf, angle, water, stone, minY);
                }
            }
        }
    }

    private static void carvePool(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, OWOasisSites.Site site, int x, int z, int top,
                                  double sdf, int water, BlockState stone, int minY) {
        double depth = Math.min(3.0 + OWOasisSites.unit(site.seed(), 70) * 1.5, 1.0 + -sdf * 0.4
                + 0.8 * Math.sin(x * 0.21 + site.phases()[4]) * Math.cos(z * 0.17 + site.phases()[5]));
        int floor = water - Math.max(1, (int) Math.round(depth));
        for (int y = Math.max(top, water); y > floor; y--) {
            chunk.setBlockState(cursor.set(x, y, z), y <= water ? WATER : AIR, false);
        }
        for (int y = top + 1; y <= floor; y++) {
            chunk.setBlockState(cursor.set(x, y, z), stone, false);
        }
        double pick = OWOasisSites.unit(site.seed(), x, z, 71);
        double patch = Math.sin(x * 0.31 + site.phases()[6]) + Math.cos(z * 0.27 + site.phases()[7]);
        BlockState bed = patch > 1.3 ? CLAY : patch < -1.45 ? GRAVEL : SAND;
        chunk.setBlockState(cursor.set(x, floor, z), bed, false);
        chunk.setBlockState(cursor.set(x, floor - 1, z), SAND, false);
        for (int y = floor - 2; y >= Math.max(minY, floor - POOL_SEAL); y--) {
            BlockState state = chunk.getBlockState(cursor.set(x, y, z));
            if (state.isAir() || !state.getFluidState().isEmpty()) chunk.setBlockState(cursor, SANDSTONE, false);
        }
        if (sdf > -3.0 && pick < 0.10) {
            int rockTop = water + (pick < 0.04 ? 1 : 0);
            for (int y = floor; y <= rockTop; y++) chunk.setBlockState(cursor.set(x, y, z), CALCITE, false);
        }
    }

    private static void reshapeColumn(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, OWOasisSites.Site site, int x, int z, int top,
                                      int newTop, double sdf, double angle, int water, BlockState stone, int minY) {
        if (newTop < top) {
            for (int y = top; y > newTop; y--) chunk.setBlockState(cursor.set(x, y, z), AIR, false);
        } else {
            for (int y = top + 1; y <= newTop; y++) {
                chunk.setBlockState(cursor.set(x, y, z), stone, false);
            }
        }
        for (int y = Math.min(top, newTop); y >= Math.max(minY, newTop - BANK_SEAL); y--) {
            BlockState state = chunk.getBlockState(cursor.set(x, y, z));
            if (state.isAir() || !state.getFluidState().isEmpty()) chunk.setBlockState(cursor, stone, false);
        }

        double pick = OWOasisSites.unit(site.seed(), x, z, 72);
        double grassWidth = 9.0 + 4.0 * Math.sin(2 * angle + site.phases()[1]) + 2.0 * Math.sin(7 * angle + site.phases()[3]);
        if (sdf < 1.1 && newTop <= water + 2) {
            paint(chunk, cursor, x, z, newTop, pick < 0.12 ? CALCITE : SAND, SAND, stone);
        } else if (sdf < grassWidth && newTop <= water + 3) {
            paint(chunk, cursor, x, z, newTop, pick < 0.13 ? MOSS : GRASS, DIRT, stone);
        } else {
            paint(chunk, cursor, x, z, newTop, SAND, SAND, stone);
        }
    }

    private static void paint(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int x, int z, int top, BlockState surface, BlockState under,
                              BlockState stone) {
        chunk.setBlockState(cursor.set(x, top, z), surface, false);
        for (int y = top - 1; y >= top - 3; y--) {
            BlockState state = chunk.getBlockState(cursor.set(x, y, z));
            if (state.is(stone.getBlock()) || state.is(Blocks.SAND) || state.is(Blocks.SANDSTONE)) chunk.setBlockState(cursor, under, false);
        }
        for (int y = top - 4; y >= top - 6; y--) {
            BlockState state = chunk.getBlockState(cursor.set(x, y, z));
            if (state.is(stone.getBlock())) chunk.setBlockState(cursor, SANDSTONE, false);
        }
    }

    private static int waterLevel(NoiseBasedChunkGenerator generator, RandomState randomState, LevelHeightAccessor heightAccessor, OWOasisSites.Site site) {
        Map<Long, Integer> cache = WATER_LEVELS.computeIfAbsent(randomState, r -> new ConcurrentHashMap<>());
        if (cache.size() > MAX_CACHE) cache.clear();
        return cache.computeIfAbsent(OWOasisSites.key(site.cellX(), site.cellZ()) ^ site.seed(), k -> {
            int lowest = Integer.MAX_VALUE;
            for (OWOasisSites.Lobe lobe : site.lobes()) {
                for (int i = 0; i < 5; i++) {
                    double angle = i * Mth.TWO_PI / 4.0;
                    double reach = i == 4 ? 0 : lobe.radius() * 0.6;
                    int x = Mth.floor(site.centerX() + lobe.x() + Math.cos(angle) * reach);
                    int z = Mth.floor(site.centerZ() + lobe.z() + Math.sin(angle) * reach);
                    lowest = Math.min(lowest, generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, heightAccessor, randomState));
                }
            }
            int seaLevel = generator.getSeaLevel();
            if (lowest < seaLevel - 4) return NO_WATER;
            return Math.max(seaLevel, lowest - 2);
        });
    }

    private static double smooth(double value) {
        double t = Mth.clamp(value, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }
}
