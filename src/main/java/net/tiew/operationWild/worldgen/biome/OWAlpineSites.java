package net.tiew.operationWild.worldgen.biome;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class OWAlpineSites {

    private static final int CELL = 832;
    private static final int JITTER = 300;
    private static final int RADIUS_MIN = 110;
    private static final int RADIUS_MAX = 170;
    private static final double STRETCH = 0.3;
    private static final double WOBBLE = 0.12;
    private static final int ATTEMPTS = 11;
    private static final int PROBE_STEP = 24;
    private static final int PROBE_Y = 128;
    private static final double MIN_HOSTS = 0.85;

    private static final List<ResourceKey<Biome>> SEEDS = List.of(
            Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.WINDSWEPT_FOREST,
            Biomes.WINDSWEPT_HILLS, Biomes.MEADOW, Biomes.GROVE, Biomes.STONY_PEAKS, Biomes.FOREST, Biomes.BIRCH_FOREST);
    private static final List<ResourceKey<Biome>> HOSTS = List.of(
            Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.WINDSWEPT_FOREST,
            Biomes.WINDSWEPT_HILLS, Biomes.MEADOW, Biomes.GROVE, Biomes.STONY_PEAKS, Biomes.JAGGED_PEAKS,
            Biomes.FROZEN_PEAKS, Biomes.SNOWY_SLOPES, Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST,
            Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.PLAINS, Biomes.CHERRY_GROVE);
    private static final List<ResourceKey<Biome>> WATERS = List.of(
            Biomes.RIVER, Biomes.FROZEN_RIVER, Biomes.BEACH, Biomes.SNOWY_BEACH, Biomes.STONY_SHORE, Biomes.SWAMP,
            Biomes.OCEAN, Biomes.DEEP_OCEAN, Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN,
            Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN);

    private static final Site NONE = new Site(0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0);

    private final Holder<Biome> alpine;
    private final Set<Holder<Biome>> seeds;
    private final Set<Holder<Biome>> hosts;
    private final Set<Holder<Biome>> waters;
    private final Map<Long, Site> sites = new ConcurrentHashMap<>();
    private final OWSamplerFingerprint fingerprint = new OWSamplerFingerprint();
    private volatile long boundPrint = Long.MIN_VALUE;
    private volatile long salt;

    private record Site(double x, double z, double radius, double stretch, double angle, double phaseA, double phaseB) {
        double reach() {
            return radius * stretch * (1 + WOBBLE);
        }

        boolean contains(double blockX, double blockZ, double margin) {
            double dx = blockX - x;
            double dz = blockZ - z;
            double along = (dx * Math.cos(angle) + dz * Math.sin(angle)) / stretch;
            double across = dz * Math.cos(angle) - dx * Math.sin(angle);
            double bearing = Mth.atan2(across, along);
            double edge = margin + radius * (1 + WOBBLE * (0.6 * Math.sin(2 * bearing + phaseA) + 0.4 * Math.sin(5 * bearing + phaseB)));
            return along * along + across * across <= edge * edge;
        }
    }

    private OWAlpineSites(Holder<Biome> alpine, Set<Holder<Biome>> seeds, Set<Holder<Biome>> hosts, Set<Holder<Biome>> waters) {
        this.alpine = alpine;
        this.seeds = seeds;
        this.hosts = hosts;
        this.waters = waters;
    }

    @Nullable
    public static OWAlpineSites create(Set<Holder<Biome>> possibleBiomes) {
        Holder<Biome> alpine = possibleBiomes.stream().filter(b -> b.is(OWBiomes.ALPINE_FOREST_BIOME)).findFirst().orElse(null);
        Set<Holder<Biome>> seeds = select(possibleBiomes, SEEDS);
        return alpine == null || seeds.isEmpty() ? null : new OWAlpineSites(alpine, seeds, select(possibleBiomes, HOSTS), select(possibleBiomes, WATERS));
    }

    private static Set<Holder<Biome>> select(Set<Holder<Biome>> possibleBiomes, List<ResourceKey<Biome>> keys) {
        Set<Holder<Biome>> selected = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Holder<Biome> biome : possibleBiomes) {
            if (keys.stream().anyMatch(biome::is)) selected.add(biome);
        }
        return selected;
    }

    public Holder<Biome> apply(Holder<Biome> raw, int quartX, int quartZ, Climate.Sampler sampler, OWRedwoodGroves.RawBiomes rawBiomes) {
        if (!hosts.contains(raw)) return raw;
        bind(sampler);
        int blockX = QuartPos.toBlock(quartX);
        int blockZ = QuartPos.toBlock(quartZ);
        int cellX = Math.floorDiv(blockX, CELL);
        int cellZ = Math.floorDiv(blockZ, CELL);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Site site = site(cellX + dx, cellZ + dz, rawBiomes);
                if (site != NONE && Math.abs(blockX - site.x()) <= site.reach() && Math.abs(blockZ - site.z()) <= site.reach()
                        && site.contains(blockX, blockZ, 0.0)) return alpine;
            }
        }
        return raw;
    }

    private void bind(Climate.Sampler sampler) {
        long print = fingerprint.of(sampler);
        if (boundPrint == print) return;
        synchronized (this) {
            if (boundPrint == print) return;
            Climate.TargetPoint probe = sampler.sample(QuartPos.fromBlock(CELL * 5), 0, QuartPos.fromBlock(-CELL * 9));
            salt = probe.temperature() * 37L + probe.humidity() * 19L + probe.weirdness();
            sites.clear();
            boundPrint = print;
        }
    }

    private Site site(int cellX, int cellZ, OWRedwoodGroves.RawBiomes rawBiomes) {
        long key = ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        Site cached = sites.get(key);
        if (cached != null) return cached;
        Site found = NONE;
        for (int attempt = 0; found == NONE && attempt < ATTEMPTS; attempt++) {
            int channel = attempt * 8;
            Site candidate = new Site(
                    cellX * CELL + CELL / 2.0 + (unit(cellX, cellZ, channel + 1) * 2 - 1) * JITTER,
                    cellZ * CELL + CELL / 2.0 + (unit(cellX, cellZ, channel + 2) * 2 - 1) * JITTER,
                    RADIUS_MIN + unit(cellX, cellZ, channel + 3) * (RADIUS_MAX - RADIUS_MIN) * (1.0 - attempt / (double) ATTEMPTS),
                    1.0 + unit(cellX, cellZ, channel + 4) * STRETCH,
                    unit(cellX, cellZ, channel + 5) * Math.PI,
                    unit(cellX, cellZ, channel + 6) * Mth.TWO_PI,
                    unit(cellX, cellZ, channel + 7) * Mth.TWO_PI);
            if (suits(candidate, rawBiomes)) found = candidate;
        }
        sites.put(key, found);
        return found;
    }

    private boolean suits(Site site, OWRedwoodGroves.RawBiomes rawBiomes) {
        if (!seeds.contains(raw(site.x(), site.z(), rawBiomes))) return false;
        int probes = 0;
        int suited = 0;
        double reach = site.reach() + PROBE_STEP;
        for (double dx = -reach; dx <= reach; dx += PROBE_STEP) {
            for (double dz = -reach; dz <= reach; dz += PROBE_STEP) {
                if (!site.contains(site.x() + dx, site.z() + dz, PROBE_STEP / 2.0)) continue;
                Holder<Biome> biome = raw(site.x() + dx, site.z() + dz, rawBiomes);
                if (waters.contains(biome)) return false;
                probes++;
                if (hosts.contains(biome)) suited++;
            }
        }
        return suited >= probes * MIN_HOSTS;
    }

    private static Holder<Biome> raw(double x, double z, OWRedwoodGroves.RawBiomes rawBiomes) {
        return rawBiomes.at(QuartPos.fromBlock(Mth.floor(x)), QuartPos.fromBlock(PROBE_Y), QuartPos.fromBlock(Mth.floor(z)));
    }

    private double unit(int cellX, int cellZ, int channel) {
        long hash = salt ^ (cellX * 0x9E3779B97F4A7C15L) ^ (cellZ * 0xC2B2AE3D27D4EB4FL) ^ (channel * 0x165667B19E3779F9L);
        hash = (hash ^ (hash >>> 30)) * 0xBF58476D1CE4E5B9L;
        hash = (hash ^ (hash >>> 27)) * 0x94D049BB133111EBL;
        hash ^= hash >>> 31;
        return (hash >>> 11) * 0x1.0p-53;
    }
}
