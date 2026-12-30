package net.tiew.operationWild.worldgen.iceberg;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

import java.util.ArrayList;
import java.util.List;

public final class OWIcebergField {
    public static final byte OPEN = 0;
    public static final byte THIN_ICE = 1;
    public static final byte SNOW_FLOE = 2;
    public static final byte RIDGE = 3;
    public static final double WARP = 1.14D;
    private static final double SHORE = 95.0D;
    private static final double SLOPE_OUTSIDE = 45.0D;
    private static final double SEABED = -1.0D;
    private static final double BASIN = -9.0D;
    private static final double FLOE_CELL = 12.0D;
    private static final double SHAPE_GAP = 9.0D;

    private record Scour(double x, double z, double cos, double sin, double length, double width, double depth, double phase) {
    }

    public final double centerX;
    public final double centerZ;
    public final double radius;
    public final List<OWIceberg> icebergs = new ArrayList<>();
    private final double phaseA;
    private final double phaseB;
    private final double phaseC;
    private final long seed;
    private final SimplexNoise noise;
    private final Scour[] scours;

    public OWIcebergField(long seed, double centerX, double centerZ, double radius) {
        RandomSource random = new LegacyRandomSource(seed);
        this.seed = seed;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.radius = radius;
        this.phaseA = random.nextDouble() * Mth.TWO_PI;
        this.phaseB = random.nextDouble() * Mth.TWO_PI;
        this.phaseC = random.nextDouble() * Mth.TWO_PI;
        this.noise = new SimplexNoise(random);

        double motherRadius = 62.0D + random.nextDouble() * 7.0D;
        this.icebergs.add(new OWIceberg(random.nextLong(), OWIceberg.Kind.MOTHER, centerX + (random.nextDouble() - 0.5D) * 24.0D,
                centerZ + (random.nextDouble() - 0.5D) * 24.0D, motherRadius, 27.0D + random.nextDouble() * 3.0D, 61.0D + random.nextDouble() * 2.0D));
        OWIceberg.Kind[] large = {OWIceberg.Kind.TABULAR, OWIceberg.Kind.CASTLE, OWIceberg.Kind.WEDGE, OWIceberg.Kind.DRYDOCK, OWIceberg.Kind.TABULAR, OWIceberg.Kind.CASTLE};
        int first = random.nextInt(large.length);
        for (int i = 0; i < 6; i++) {
            double r = 22.0D + random.nextDouble() * 11.0D;
            OWIceberg.Kind kind = large[(first + i) % large.length];
            double height = r * (kind == OWIceberg.Kind.CASTLE ? 0.85D : 0.52D + random.nextDouble() * 0.14D);
            scatter(random, kind, r, height, Math.min(50.0D, height * (2.1D + random.nextDouble() * 0.5D)), 90);
        }
        for (int i = 0; i < 15; i++) {
            double r = 10.0D + random.nextDouble() * 9.0D;
            float roll = random.nextFloat();
            OWIceberg.Kind kind = roll < 0.3F ? OWIceberg.Kind.WEDGE : roll < 0.6F ? OWIceberg.Kind.DOME : roll < 0.8F ? OWIceberg.Kind.CASTLE : OWIceberg.Kind.TABULAR;
            double height = r * (kind == OWIceberg.Kind.CASTLE ? 0.95D : 0.5D + random.nextDouble() * 0.25D);
            scatter(random, kind, r, height, Math.min(38.0D, height * (2.3D + random.nextDouble() * 0.6D)), 60);
        }
        for (int i = 0; i < 60; i++) {
            double r = 2.2D + 5.5D * Math.pow(random.nextDouble(), 1.6D);
            scatter(random, OWIceberg.Kind.BIT, r, r * (0.45D + random.nextDouble() * 0.45D), r * (1.5D + random.nextDouble() * 0.7D), 30);
        }

        this.scours = new Scour[7];
        double current = random.nextDouble() * Mth.TWO_PI;
        for (int i = 0; i < this.scours.length; i++) {
            double angle = current + (random.nextDouble() - 0.5D) * 0.7D;
            double length = 120.0D + random.nextDouble() * 160.0D;
            this.scours[i] = new Scour(centerX + (random.nextDouble() - 0.5D) * radius * 1.4D - Math.cos(angle) * length * 0.5D,
                    centerZ + (random.nextDouble() - 0.5D) * radius * 1.4D - Math.sin(angle) * length * 0.5D, Math.cos(angle), Math.sin(angle),
                    length, 4.0D + random.nextDouble() * 4.0D, 2.0D + random.nextDouble() * 2.5D, i * 30.0D);
        }
    }

    private void scatter(RandomSource random, OWIceberg.Kind kind, double radius, double height, double draft, int tries) {
        OWIceberg iceberg = new OWIceberg(random.nextLong(), kind, 0.0D, 0.0D, radius, height, draft);
        for (int i = 0; i < tries; i++) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            double distance = Math.sqrt(random.nextDouble()) * this.radius;
            double x = this.centerX + Math.cos(angle) * distance;
            double z = this.centerZ + Math.sin(angle) * distance;
            double reach = iceberg.waterReach();
            if (inside(x, z) < reach * 0.8D + 10.0D) continue;
            boolean free = true;
            for (OWIceberg other : this.icebergs) {
                double gap = other.kind == OWIceberg.Kind.MOTHER && radius < 9.0D ? other.waterline(x, z) - reach
                        : Math.hypot(x - other.x, z - other.z) - other.waterReach() - reach;
                if (gap < Math.min(SHAPE_GAP, radius) + (other.kind == OWIceberg.Kind.MOTHER && radius >= 9.0D ? 12.0D : 2.0D)) {
                    free = false;
                    break;
                }
            }
            if (!free) continue;
            this.icebergs.add(iceberg.at(x, z));
            return;
        }
    }

    public OWIceberg mother() {
        return this.icebergs.get(0);
    }

    public double inside(double x, double z) {
        double dx = x - this.centerX;
        double dz = z - this.centerZ;
        double angle = Math.atan2(dz, dx);
        double edge = this.radius * (1.0D + 0.07D * Math.sin(2.0D * angle + this.phaseA) + 0.045D * Math.sin(3.0D * angle + this.phaseB) + 0.02D * Math.sin(7.0D * angle + this.phaseC));
        return edge - Math.sqrt(dx * dx + dz * dz);
    }

    public double reach() {
        return this.radius * WARP + SLOPE_OUTSIDE;
    }

    public double depthWeight(double x, double z) {
        return OWIceberg.smooth(-SLOPE_OUTSIDE, SHORE - SLOPE_OUTSIDE + 20.0D, inside(x, z));
    }

    public double seabed(double x, double z) {
        double floor = SEABED + 3.4D * this.noise.getValue(x / 58.0D, z / 58.0D) + 1.1D * this.noise.getValue(x / 17.0D + 40.0D, z / 17.0D);
        OWIceberg mother = mother();
        double distance = Math.hypot(x - mother.x, z - mother.z) / mother.waterReach();
        floor += (BASIN + 0.35D * (floor - SEABED) - floor) * (1.0D - OWIceberg.smooth(0.55D, 1.35D, distance));
        for (Scour scour : this.scours) {
            double dx = x - scour.x;
            double dz = z - scour.z;
            double along = dx * scour.cos + dz * scour.sin;
            if (along < 0.0D || along > scour.length) continue;
            double across = Math.abs(dz * scour.cos - dx * scour.sin + 7.0D * this.noise.getValue(along / 60.0D + scour.phase, 77.0D));
            if (across > scour.width + 4.0D) continue;
            double taper = OWIceberg.smooth(0.0D, 25.0D, Math.min(along, scour.length - along));
            double t = across / scour.width;
            floor += taper * (t < 1.0D ? -scour.depth * (1.0D - t * t) : 1.2D * (1.0D - (across - scour.width) / 4.0D));
        }
        return floor;
    }

    public int drift(int blockX, int blockZ) {
        return Mth.clamp(Mth.floor(1.2D + 2.6D * this.noise.getValue(blockX / 9.0D + 30.0D, blockZ / 9.0D - 60.0D)), 0, 4);
    }

    public byte floe(int blockX, int blockZ) {
        double x = blockX + 0.5D;
        double z = blockZ + 0.5D;
        double inside = inside(x, z);
        if (inside < 2.0D) return OPEN;
        double wx = x + 2.4D * this.noise.getValue(x / 14.0D, z / 14.0D + 90.0D);
        double wz = z + 2.4D * this.noise.getValue(x / 14.0D + 90.0D, z / 14.0D);
        int cellX = Mth.floor(wx / FLOE_CELL);
        int cellZ = Mth.floor(wz / FLOE_CELL);
        double nearest = Double.MAX_VALUE;
        double second = Double.MAX_VALUE;
        double siteX = 0.0D;
        double siteZ = 0.0D;
        double nextX = 0.0D;
        double nextZ = 0.0D;
        long id = 0L;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                long hash = hash(cellX + i, cellZ + j);
                double px = (cellX + i + 0.12D + 0.76D * (hash & 1023L) / 1023.0D) * FLOE_CELL;
                double pz = (cellZ + j + 0.12D + 0.76D * (hash >>> 10 & 1023L) / 1023.0D) * FLOE_CELL;
                double distance = Math.sqrt(Mth.square(px - wx) + Mth.square(pz - wz));
                if (distance < nearest) {
                    second = nearest;
                    nextX = siteX;
                    nextZ = siteZ;
                    nearest = distance;
                    siteX = px;
                    siteZ = pz;
                    id = hash;
                } else if (distance < second) {
                    second = distance;
                    nextX = px;
                    nextZ = pz;
                }
            }
        }
        double cover = 0.5D + 0.62D * this.noise.getValue(siteX / 75.0D + 700.0D, siteZ / 75.0D);
        cover *= OWIceberg.smooth(0.0D, 70.0D, inside(siteX, siteZ));
        double roll = (id >>> 20 & 1023L) / 1023.0D;
        if (roll > cover) return OPEN;
        double border = (second * second - nearest * nearest) / (2.0D * Math.max(1.0D, Math.hypot(nextX - siteX, nextZ - siteZ)));
        double gap = 0.55D + 1.5D * (id >>> 30 & 255L) / 255.0D + 2.2D * Math.max(0.0D, roll / Math.max(0.05D, cover) - 0.6D);
        if (border < gap || nearest > FLOE_CELL * 0.95D) return OPEN;
        boolean thin = (id >>> 38 & 255L) < 92L;
        if (thin) return THIN_ICE;
        if (border < gap + 1.1D && (id >>> 46 & 7L) < 3L && (hash(blockX, blockZ) & 7L) < 5L) return RIDGE;
        return SNOW_FLOE;
    }

    private long hash(int a, int b) {
        long h = this.seed ^ a * 0x9E3779B97F4A7C15L ^ b * 0xC2B2AE3D27D4EB4FL;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return h ^ h >>> 31;
    }
}
