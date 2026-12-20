package net.tiew.operationWild.worldgen.biome;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class OWBiomeMinimumSize {

    private static final int CELL_QUARTS = 4;
    private static final int PROBE_QUART_Y = 17;
    private static final int[][] CORE_PROBES = ring(5);
    private static final int KEEP_RADIUS = 5;
    private static final int GROW_RADIUS = 9;
    private static final int[][] DISC = disc(GROW_RADIUS);
    private static final int MAX_CACHE = 300_000;

    private final Holder<Biome> target;
    private final Holder<Biome> fallback;
    private final Map<Long, Boolean> rawCells = new ConcurrentHashMap<>();
    private final Map<Long, Boolean> coreCells = new ConcurrentHashMap<>();
    private final Map<Long, Boolean> keptCells = new ConcurrentHashMap<>();
    private final Map<Long, Boolean> grownCells = new ConcurrentHashMap<>();
    private final Set<Holder<Biome>> hosts;
    private final OWSamplerFingerprint fingerprint = new OWSamplerFingerprint();
    private volatile long boundPrint = Long.MIN_VALUE;

    private OWBiomeMinimumSize(Holder<Biome> target, Holder<Biome> fallback, Set<Holder<Biome>> hosts) {
        this.target = target;
        this.fallback = fallback;
        this.hosts = hosts;
    }

    @Nullable
    public static OWBiomeMinimumSize karstSpires(Set<Holder<Biome>> possibleBiomes) {
        return create(possibleBiomes, OWBiomes.KARST_SPIRES_BIOME, Biomes.LUKEWARM_OCEAN,
                List.of(Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.OCEAN, Biomes.BEACH, Biomes.STONY_SHORE, Biomes.RIVER));
    }

    @Nullable
    public static OWBiomeMinimumSize volcanicArchipelago(Set<Holder<Biome>> possibleBiomes) {
        return create(possibleBiomes, OWBiomes.VOLCANIC_ARCHIPELAGO_BIOME, Biomes.WARM_OCEAN,
                List.of(Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN));
    }

    @Nullable
    private static OWBiomeMinimumSize create(Set<Holder<Biome>> possibleBiomes, ResourceKey<Biome> targetKey, ResourceKey<Biome> fallbackKey, List<ResourceKey<Biome>> hostKeys) {
        Holder<Biome> target = null;
        Holder<Biome> fallback = null;
        Set<Holder<Biome>> hosts = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Holder<Biome> biome : possibleBiomes) {
            if (biome.is(targetKey)) target = biome;
            if (biome.is(fallbackKey)) fallback = biome;
            if (hostKeys.stream().anyMatch(biome::is)) hosts.add(biome);
        }
        return target == null || fallback == null ? null : new OWBiomeMinimumSize(target, fallback, hosts);
    }

    public Holder<Biome> apply(Holder<Biome> biome, int quartX, int quartZ, Climate.Sampler sampler, OWRedwoodGroves.RawBiomes rawBiomes) {
        boolean isTarget = biome == target;
        if (!isTarget && !hosts.contains(biome)) return biome;
        bind(sampler);
        int cellX = Math.floorDiv(quartX, CELL_QUARTS);
        int cellZ = Math.floorDiv(quartZ, CELL_QUARTS);
        if (isTarget) {
            return near(keptCells, cellX, cellZ, KEEP_RADIUS, rawBiomes) ? target : fallback;
        }
        return near(grownCells, cellX, cellZ, GROW_RADIUS, rawBiomes) ? target : biome;
    }

    private boolean near(Map<Long, Boolean> cache, int cellX, int cellZ, int radius, OWRedwoodGroves.RawBiomes rawBiomes) {
        long key = key(cellX, cellZ);
        Boolean cached = cache.get(key);
        if (cached != null) return cached;
        int limit = radius * radius;
        boolean found = false;
        for (int i = 0; !found && i < DISC.length; i++) {
            int dx = DISC[i][0];
            int dz = DISC[i][1];
            if (dx * dx + dz * dz > limit) break;
            found = core(cellX + dx, cellZ + dz, rawBiomes);
        }
        cache.put(key, found);
        return found;
    }

    private boolean core(int cellX, int cellZ, OWRedwoodGroves.RawBiomes rawBiomes) {
        long key = key(cellX, cellZ);
        Boolean cached = coreCells.get(key);
        if (cached != null) return cached;
        boolean core = raw(cellX, cellZ, rawBiomes);
        for (int i = 0; core && i < CORE_PROBES.length; i++) {
            core = raw(cellX + CORE_PROBES[i][0], cellZ + CORE_PROBES[i][1], rawBiomes);
        }
        coreCells.put(key, core);
        return core;
    }

    private boolean raw(int cellX, int cellZ, OWRedwoodGroves.RawBiomes rawBiomes) {
        long key = key(cellX, cellZ);
        Boolean cached = rawCells.get(key);
        if (cached != null) return cached;
        boolean isTarget = rawBiomes.at(cellX * CELL_QUARTS + CELL_QUARTS / 2, PROBE_QUART_Y, cellZ * CELL_QUARTS + CELL_QUARTS / 2) == target;
        rawCells.put(key, isTarget);
        return isTarget;
    }

    private void bind(Climate.Sampler sampler) {
        long print = fingerprint.of(sampler);
        if (boundPrint == print && rawCells.size() < MAX_CACHE) return;
        synchronized (this) {
            if (boundPrint == print && rawCells.size() < MAX_CACHE) return;
            rawCells.clear();
            coreCells.clear();
            keptCells.clear();
            grownCells.clear();
            boundPrint = print;
        }
    }

    private static long key(int cellX, int cellZ) {
        return ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
    }

    private static int[][] ring(int radius) {
        int diagonal = Math.round(radius / (float) Math.sqrt(2.0));
        return new int[][]{{radius, 0}, {-radius, 0}, {0, radius}, {0, -radius},
                {diagonal, diagonal}, {diagonal, -diagonal}, {-diagonal, diagonal}, {-diagonal, -diagonal}};
    }

    private static int[][] disc(int radius) {
        List<int[]> offsets = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz <= radius * radius) offsets.add(new int[]{dx, dz});
            }
        }
        offsets.sort(Comparator.comparingInt(o -> o[0] * o[0] + o[1] * o[1]));
        return offsets.toArray(new int[0][]);
    }
}
