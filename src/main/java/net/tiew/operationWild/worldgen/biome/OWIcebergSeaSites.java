package net.tiew.operationWild.worldgen.biome;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.tiew.operationWild.worldgen.iceberg.OWIcebergField;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class OWIcebergSeaSites {
    private static final int CELL = 1152;
    private static final int TRIES = 160;
    private static final double MIN_RADIUS = 205.0D;
    private static final double RADIUS_SPREAD = 45.0D;
    private static final double CORE_SHARE = 0.12D;
    private static final double SHORE_SHARE = 0.18D;
    private static final int PROBE_QUART_Y = 15;
    private static final int MAX_CACHE = 20_000;
    private static final long SALT = 0x1CEBE26L;

    public interface Source {
        @Nullable
        OWIcebergField ow$icebergField(int blockX, int blockZ, Climate.Sampler sampler);
    }

    private final Holder<Biome> biome;
    private final Set<Holder<Biome>> frozen;
    private final Set<Holder<Biome>> waters;
    private final Map<Long, Optional<OWIcebergField>> fields = new ConcurrentHashMap<>();
    private volatile long boundSalt = Long.MIN_VALUE;

    private OWIcebergSeaSites(Holder<Biome> biome, Set<Holder<Biome>> frozen, Set<Holder<Biome>> waters) {
        this.biome = biome;
        this.frozen = frozen;
        this.waters = waters;
    }

    @Nullable
    public static OWIcebergSeaSites create(Set<Holder<Biome>> possibleBiomes) {
        Set<Holder<Biome>> frozen = possibleBiomes.stream().filter(b -> b.is(Biomes.DEEP_FROZEN_OCEAN)).collect(Collectors.toSet());
        Set<Holder<Biome>> waters = possibleBiomes.stream()
                .filter(b -> b.is(Biomes.DEEP_FROZEN_OCEAN) || b.is(Biomes.FROZEN_OCEAN) || b.is(Biomes.DEEP_COLD_OCEAN) || b.is(Biomes.COLD_OCEAN))
                .collect(Collectors.toSet());
        if (frozen.isEmpty()) return null;
        return possibleBiomes.stream().filter(b -> b.is(OWBiomes.ICEBERG_SEA_BIOME)).findFirst()
                .map(b -> new OWIcebergSeaSites(b, frozen, waters)).orElse(null);
    }

    public Holder<Biome> apply(Holder<Biome> current, int quartX, int quartY, int quartZ, Climate.Sampler sampler, OWRedwoodGroves.RawBiomes surface) {
        if (quartY <= OWAbyssClimate.TOP_QUART_Y) return current;
        int x = QuartPos.toBlock(quartX) + 2;
        int z = QuartPos.toBlock(quartZ) + 2;
        OWIcebergField field = field(x, z, sampler, surface);
        return field != null && field.inside(x, z) >= 0.0D ? this.biome : current;
    }

    @Nullable
    public OWIcebergField field(int blockX, int blockZ, Climate.Sampler sampler, OWRedwoodGroves.RawBiomes surface) {
        long salt = OWOasisSites.salt(sampler) ^ SALT;
        if (this.boundSalt != salt || this.fields.size() > MAX_CACHE) {
            synchronized (this) {
                if (this.boundSalt != salt || this.fields.size() > MAX_CACHE) {
                    this.fields.clear();
                    this.boundSalt = salt;
                }
            }
        }
        int cellX = Math.floorDiv(blockX, CELL);
        int cellZ = Math.floorDiv(blockZ, CELL);
        long key = OWOasisSites.key(cellX, cellZ);
        Optional<OWIcebergField> field = this.fields.get(key);
        if (field == null) {
            field = Optional.ofNullable(find(salt, cellX, cellZ, surface));
            this.fields.put(key, field);
        }
        return field.orElse(null);
    }

    @Nullable
    private OWIcebergField find(long salt, int cellX, int cellZ, OWRedwoodGroves.RawBiomes surface) {
        for (int attempt = 0; attempt < TRIES; attempt++) {
            double radius = MIN_RADIUS + RADIUS_SPREAD * draw(salt, cellX, cellZ, attempt, 0);
            double inset = radius * OWIcebergField.WARP + 64.0D;
            double centerX = cellX * (double) CELL + Mth.lerp(draw(salt, cellX, cellZ, attempt, 1), inset, CELL - inset);
            double centerZ = cellZ * (double) CELL + Mth.lerp(draw(salt, cellX, cellZ, attempt, 2), inset, CELL - inset);
            if (!suits(centerX, centerZ, radius * OWIcebergField.WARP, surface)) continue;
            long seed = Double.doubleToLongBits(draw(salt, cellX, cellZ, attempt, 3)) * 31L ^ OWOasisSites.key(cellX, cellZ) ^ salt;
            return new OWIcebergField(seed, centerX, centerZ, radius);
        }
        return null;
    }

    private boolean suits(double centerX, double centerZ, double reach, OWRedwoodGroves.RawBiomes surface) {
        if (!this.waters.contains(at(centerX, centerZ, surface))) return false;
        double[] rings = {reach * 0.75D, reach * 0.5D, reach * 0.25D, reach, reach + 40.0D};
        int probes = 0;
        int core = 0;
        for (double ring : rings) {
            int count = Math.max(8, Mth.ceil(ring * Mth.TWO_PI / 40.0D));
            int shore = ring >= reach ? (int) (count * SHORE_SHARE) : 0;
            for (int i = 0; i < count; i++) {
                double angle = i * Mth.TWO_PI / count;
                Holder<Biome> found = at(centerX + Math.cos(angle) * ring, centerZ + Math.sin(angle) * ring, surface);
                if (!this.waters.contains(found) && --shore < 0) return false;
                probes++;
                if (this.frozen.contains(found)) core++;
            }
        }
        return core >= probes * CORE_SHARE;
    }

    private static Holder<Biome> at(double x, double z, OWRedwoodGroves.RawBiomes surface) {
        return surface.at(QuartPos.fromBlock(Mth.floor(x)), PROBE_QUART_Y, QuartPos.fromBlock(Mth.floor(z)));
    }

    private static double draw(long salt, int cellX, int cellZ, int attempt, int channel) {
        return OWOasisSites.unit(salt, cellX, cellZ, 100 + attempt * 8 + channel);
    }
}
