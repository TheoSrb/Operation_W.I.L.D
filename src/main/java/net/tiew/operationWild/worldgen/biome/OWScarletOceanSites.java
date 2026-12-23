package net.tiew.operationWild.worldgen.biome;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class OWScarletOceanSites {
    private static final int CELL = 960;
    private static final int TRIES = 48;
    private static final double MIN_RADIUS = 105.0D;
    private static final double RADIUS_SPREAD = 50.0D;
    private static final double WARP = 1.2D;
    private static final double DEEP_MARGIN = 80.0D;
    private static final int PROBE_QUART_Y = 15;
    private static final int MAX_CACHE = 50_000;
    private static final long SALT = 0x5CA41E7L;

    private record Site(double centerX, double centerZ, double radius, double phaseA, double phaseB, double phaseC) {
        boolean contains(double x, double z) {
            double dx = x - this.centerX;
            double dz = z - this.centerZ;
            double squared = dx * dx + dz * dz;
            if (squared > Mth.square(this.radius * WARP)) return false;
            double angle = Mth.atan2(dz, dx);
            double edge = this.radius * (1.0D + 0.10D * Math.sin(2.0D * angle + this.phaseA) + 0.06D * Math.sin(3.0D * angle + this.phaseB) + 0.03D * Math.sin(7.0D * angle + this.phaseC));
            return squared <= edge * edge;
        }
    }

    private final Holder<Biome> biome;
    private final Set<Holder<Biome>> deepOceans;
    private final Map<Long, Optional<Site>> sites = new ConcurrentHashMap<>();
    private volatile long boundSalt = Long.MIN_VALUE;

    private OWScarletOceanSites(Holder<Biome> biome, Set<Holder<Biome>> deepOceans) {
        this.biome = biome;
        this.deepOceans = deepOceans;
    }

    @Nullable
    public static OWScarletOceanSites create(Set<Holder<Biome>> possibleBiomes) {
        Set<Holder<Biome>> deepOceans = possibleBiomes.stream()
                .filter(b -> b.is(Biomes.DEEP_OCEAN) || b.is(Biomes.DEEP_COLD_OCEAN) || b.is(Biomes.DEEP_LUKEWARM_OCEAN) || b.is(Biomes.DEEP_FROZEN_OCEAN))
                .collect(Collectors.toSet());
        if (deepOceans.isEmpty()) return null;
        return possibleBiomes.stream().filter(b -> b.is(OWBiomes.SCARLET_OCEAN_BIOME)).findFirst()
                .map(b -> new OWScarletOceanSites(b, deepOceans)).orElse(null);
    }

    public Holder<Biome> apply(Holder<Biome> current, int quartX, int quartY, int quartZ, Climate.Sampler sampler, OWRedwoodGroves.RawBiomes surface) {
        if (quartY <= OWAbyssClimate.TOP_QUART_Y) return current;
        long salt = OWOasisSites.salt(sampler) ^ SALT;
        if (this.boundSalt != salt || this.sites.size() > MAX_CACHE) {
            synchronized (this) {
                if (this.boundSalt != salt || this.sites.size() > MAX_CACHE) {
                    this.sites.clear();
                    this.boundSalt = salt;
                }
            }
        }
        int x = QuartPos.toBlock(quartX) + 2;
        int z = QuartPos.toBlock(quartZ) + 2;
        int cellX = Math.floorDiv(x, CELL);
        int cellZ = Math.floorDiv(z, CELL);
        long key = OWOasisSites.key(cellX, cellZ);
        Optional<Site> site = this.sites.get(key);
        if (site == null) {
            site = Optional.ofNullable(find(salt, cellX, cellZ, surface));
            this.sites.put(key, site);
        }
        return site.isPresent() && site.get().contains(x, z) ? this.biome : current;
    }

    @Nullable
    private Site find(long salt, int cellX, int cellZ, OWRedwoodGroves.RawBiomes surface) {
        for (int attempt = 0; attempt < TRIES; attempt++) {
            double radius = MIN_RADIUS + RADIUS_SPREAD * draw(salt, cellX, cellZ, attempt, 0);
            double inset = radius * WARP + 8.0D;
            double centerX = cellX * (double) CELL + Mth.lerp(draw(salt, cellX, cellZ, attempt, 1), inset, CELL - inset);
            double centerZ = cellZ * (double) CELL + Mth.lerp(draw(salt, cellX, cellZ, attempt, 2), inset, CELL - inset);
            if (!surrounded(centerX, centerZ, radius * WARP, surface)) continue;
            return new Site(centerX, centerZ, radius, draw(salt, cellX, cellZ, attempt, 3) * Mth.TWO_PI,
                    draw(salt, cellX, cellZ, attempt, 4) * Mth.TWO_PI, draw(salt, cellX, cellZ, attempt, 5) * Mth.TWO_PI);
        }
        return null;
    }

    private boolean surrounded(double centerX, double centerZ, double reach, OWRedwoodGroves.RawBiomes surface) {
        if (!deep(centerX, centerZ, surface)) return false;
        double[] rings = {reach + DEEP_MARGIN, reach + DEEP_MARGIN * 0.66D, reach + DEEP_MARGIN * 0.33D, reach, reach * 0.75D, reach * 0.5D, reach * 0.25D};
        for (double ring : rings) {
            int probes = Math.max(8, Mth.ceil(ring * Mth.TWO_PI / 24.0D));
            for (int i = 0; i < probes; i++) {
                double angle = i * Mth.TWO_PI / probes;
                if (!deep(centerX + Math.cos(angle) * ring, centerZ + Math.sin(angle) * ring, surface)) return false;
            }
        }
        return true;
    }

    private boolean deep(double x, double z, OWRedwoodGroves.RawBiomes surface) {
        return this.deepOceans.contains(surface.at(QuartPos.fromBlock(Mth.floor(x)), PROBE_QUART_Y, QuartPos.fromBlock(Mth.floor(z))));
    }

    private static double draw(long salt, int cellX, int cellZ, int attempt, int channel) {
        return OWOasisSites.unit(salt, cellX, cellZ, 100 + attempt * 8 + channel);
    }
}
