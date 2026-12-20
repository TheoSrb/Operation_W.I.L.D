package net.tiew.operationWild.worldgen.biome;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class OWOasisSites {

    public static final int CELL = 400;
    private static final int JITTER = 100;
    private static final int PROBE_Y = 72;
    private static final int PROBE_MARGIN = 14;
    private static final double ACTIVE_CHANCE = 0.85;
    private static final int MAX_CACHE = 200_000;
    private static final OWSamplerFingerprint FINGERPRINT = new OWSamplerFingerprint();

    public record Lobe(double x, double z, double radius) {
    }

    public record Site(int cellX, int cellZ, double centerX, double centerZ, Lobe[] lobes, double poolReach,
                       double edge, double[] phases, long seed) {

        public double edgeAt(double angle) {
            return this.edge * (1.0 + 0.07 * Math.sin(2 * angle + this.phases[0]) + 0.04 * Math.sin(5 * angle + this.phases[1]));
        }

        public double poolDistance(double offsetX, double offsetZ, double angle) {
            double best = Double.MAX_VALUE;
            for (Lobe lobe : this.lobes) {
                best = Math.min(best, Math.sqrt(Mth.square(offsetX - lobe.x) + Mth.square(offsetZ - lobe.z)) - lobe.radius);
            }
            return best + 1.6 * Math.sin(3 * angle + this.phases[2]) + 1.0 * Math.sin(5 * angle + this.phases[3]);
        }

        public double maxReach() {
            return this.edge * 1.12;
        }
    }

    private final Holder<Biome> oasis;
    private final Set<Holder<Biome>> hosts;
    private final Map<Long, Boolean> activeCells = new ConcurrentHashMap<>();
    private final Map<Long, Site> sites = new ConcurrentHashMap<>();
    private volatile long boundPrint = Long.MIN_VALUE;

    private OWOasisSites(Holder<Biome> oasis, Set<Holder<Biome>> hosts) {
        this.oasis = oasis;
        this.hosts = hosts;
    }

    @Nullable
    public static OWOasisSites create(Set<Holder<Biome>> possibleBiomes) {
        Holder<Biome> oasis = null;
        Set<Holder<Biome>> hosts = new java.util.HashSet<>();
        for (Holder<Biome> biome : possibleBiomes) {
            if (biome.is(OWBiomes.OASIS_BIOME)) oasis = biome;
            if (biome.is(Biomes.DESERT)) hosts.add(biome);
        }
        return oasis == null || hosts.isEmpty() ? null : new OWOasisSites(oasis, hosts);
    }

    public Holder<Biome> apply(Holder<Biome> raw, int quartX, int quartZ, Climate.Sampler sampler, OWRedwoodGroves.RawBiomes rawBiomes) {
        if (!this.hosts.contains(raw)) return raw;
        long salt = salt(sampler);
        if (this.boundPrint != salt) {
            synchronized (this) {
                if (this.boundPrint != salt) {
                    this.activeCells.clear();
                    this.sites.clear();
                    this.boundPrint = salt;
                }
            }
        }
        if (this.activeCells.size() > MAX_CACHE) this.activeCells.clear();
        if (this.sites.size() > MAX_CACHE) this.sites.clear();
        int blockX = QuartPos.toBlock(quartX) + 2;
        int blockZ = QuartPos.toBlock(quartZ) + 2;
        int cellX = Math.floorDiv(blockX, CELL);
        int cellZ = Math.floorDiv(blockZ, CELL);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = cellX + dx;
                int cz = cellZ + dz;
                Site site = this.sites.computeIfAbsent(key(cx, cz), k -> site(salt, cx, cz));
                double offsetX = blockX - site.centerX;
                double offsetZ = blockZ - site.centerZ;
                double reach = site.maxReach();
                if (offsetX * offsetX + offsetZ * offsetZ > reach * reach) continue;
                double edge = site.edgeAt(Mth.atan2(offsetZ, offsetX));
                if (offsetX * offsetX + offsetZ * offsetZ > edge * edge) continue;
                if (this.isActive(site, rawBiomes)) return this.oasis;
            }
        }
        return raw;
    }

    private boolean isActive(Site site, OWRedwoodGroves.RawBiomes rawBiomes) {
        long key = key(site.cellX, site.cellZ);
        Boolean cached = this.activeCells.get(key);
        if (cached != null) return cached;
        boolean active = unit(site.seed, 0, 0, 40) < ACTIVE_CHANCE && this.isHost(rawBiomes, site.centerX, site.centerZ);
        for (int i = 0; i < 16 && active; i++) {
            double angle = i * Mth.TWO_PI / 16.0;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            double inner = site.poolReach + PROBE_MARGIN;
            double outer = site.maxReach() + 8.0;
            active = this.isHost(rawBiomes, site.centerX + cos * inner, site.centerZ + sin * inner)
                    && !this.isWater(rawBiomes, site.centerX + cos * outer, site.centerZ + sin * outer)
                    && !this.isWater(rawBiomes, site.centerX + cos * (inner + outer) / 2, site.centerZ + sin * (inner + outer) / 2);
        }
        this.activeCells.put(key, active);
        return active;
    }

    private boolean isWater(OWRedwoodGroves.RawBiomes rawBiomes, double x, double z) {
        Holder<Biome> biome = rawBiomes.at(QuartPos.fromBlock(Mth.floor(x)), QuartPos.fromBlock(PROBE_Y), QuartPos.fromBlock(Mth.floor(z)));
        return biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH);
    }

    private boolean isHost(OWRedwoodGroves.RawBiomes rawBiomes, double x, double z) {
        return this.hosts.contains(rawBiomes.at(QuartPos.fromBlock(Mth.floor(x)), QuartPos.fromBlock(PROBE_Y), QuartPos.fromBlock(Mth.floor(z))));
    }

    public static long salt(Climate.Sampler sampler) {
        return FINGERPRINT.of(sampler) * 0x2545F4914F6CDD1DL + 0x0A515;
    }

    public static long key(int cellX, int cellZ) {
        return ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
    }

    public static Site site(long salt, int cellX, int cellZ) {
        long seed = salt ^ (cellX * 0x9E3779B97F4A7C15L) ^ (cellZ * 0xC2B2AE3D27D4EB4FL);
        double centerX = cellX * CELL + CELL / 2.0 + (unit(seed, 1) * 2 - 1) * JITTER;
        double centerZ = cellZ * CELL + CELL / 2.0 + (unit(seed, 2) * 2 - 1) * JITTER;
        double mainRadius = 10.0 + unit(seed, 3) * 5.0;
        int extra = 1 + (unit(seed, 4) < 0.6 ? 1 : 0);
        Lobe[] lobes = new Lobe[1 + extra];
        lobes[0] = new Lobe(0, 0, mainRadius);
        double reach = mainRadius;
        double firstAngle = unit(seed, 5) * Mth.TWO_PI;
        for (int i = 1; i <= extra; i++) {
            double angle = firstAngle + (i - 1) * (2.0 + unit(seed, 10 + i) * 1.6);
            double distance = mainRadius * 0.6 + unit(seed, 20 + i) * (mainRadius * 0.4 + 4.0);
            double radius = 6.0 + unit(seed, 30 + i) * 5.0;
            lobes[i] = new Lobe(Math.cos(angle) * distance, Math.sin(angle) * distance, radius);
            reach = Math.max(reach, distance + radius);
        }
        double poolReach = reach + 2.6;
        double edge = poolReach + 34.0 + unit(seed, 6) * 8.0;
        double[] phases = new double[8];
        for (int i = 0; i < phases.length; i++) phases[i] = unit(seed, 50 + i) * Mth.TWO_PI;
        return new Site(cellX, cellZ, centerX, centerZ, lobes, poolReach, edge, phases, seed);
    }

    public static double unit(long seed, int channel) {
        return unit(seed, 0, 0, channel);
    }

    public static double unit(long seed, int a, int b, int channel) {
        long hash = seed ^ (a * 0x9E3779B97F4A7C15L) ^ (b * 0xC2B2AE3D27D4EB4FL) ^ (channel * 0x165667B19E3779F9L);
        hash = (hash ^ (hash >>> 30)) * 0xBF58476D1CE4E5B9L;
        hash = (hash ^ (hash >>> 27)) * 0x94D049BB133111EBL;
        hash ^= hash >>> 31;
        return (hash >>> 11) * 0x1.0p-53;
    }
}
