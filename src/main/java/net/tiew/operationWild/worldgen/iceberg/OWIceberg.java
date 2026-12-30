package net.tiew.operationWild.worldgen.iceberg;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.jetbrains.annotations.Nullable;

public final class OWIceberg {
    public static final byte NONE = 0;
    public static final byte AIR = 1;
    public static final byte WATER = 2;
    public static final byte SNOW = 3;
    public static final byte FIRN = 4;
    public static final byte PACKED = 5;
    public static final byte BLUE = 6;
    public static final byte CLEAR = 7;
    public static final byte ICICLE = 8;
    public static final byte ICICLE_TIP = 9;
    public static final byte LAYERS = 16;

    private static final double BULGE = 0.3D;
    private static final double SHAPE_SPREAD = 1.12D;
    private static final double HULL_GUARD = 4.0D;

    public enum Kind {MOTHER, TABULAR, WEDGE, DOME, CASTLE, DRYDOCK, BIT}

    private record Fault(double nx, double nz, double offset, double drop) {
    }

    private record Crevasse(double nx, double nz, double offset, double from, double to, double width, double depth, double seed) {
    }

    private record Vein(double nx, double ny, double nz, double offset, double thickness) {
    }

    private record Spire(double x, double z, double radius, double height, double turn, int sides) {
    }

    private final long seed;
    public final Kind kind;
    public final double x;
    public final double z;
    public final double radius;
    public final double stretch;
    public final double height;
    public final double draft;
    private final double cos;
    private final double sin;
    private final double[] facetX;
    private final double[] facetZ;
    private final double[] facetDistance;
    private final double[] facetSlope;
    private final double keel;
    private final double leanX;
    private final double leanZ;
    private final double tiltX;
    private final double tiltZ;
    private final double notch;
    private final double channel;
    private final double archOffset;
    private final double archRadius;
    private final boolean striped;
    private final Fault[] faults;
    private final Crevasse[] crevasses;
    private final Vein[] veins;
    private final Spire[] spires;
    private final SimplexNoise noise;
    @Nullable
    private final OWIcebergCaves caves;

    public OWIceberg(long seed, Kind kind, double x, double z, double radius, double height, double draft) {
        RandomSource random = new LegacyRandomSource(seed);
        this.noise = new SimplexNoise(random);
        this.seed = seed;
        this.kind = kind;
        this.x = x;
        this.z = z;
        this.radius = radius;
        this.height = height;
        this.draft = draft;
        this.stretch = kind == Kind.MOTHER ? 1.22D : 1.0D + random.nextDouble() * 0.45D;
        double turn = random.nextDouble() * Mth.TWO_PI;
        this.cos = Math.cos(turn);
        this.sin = Math.sin(turn);
        int facets = kind == Kind.MOTHER ? 13 : kind == Kind.BIT ? 5 + random.nextInt(3) : 7 + random.nextInt(4);
        this.facetX = new double[facets];
        this.facetZ = new double[facets];
        this.facetDistance = new double[facets];
        this.facetSlope = new double[facets];
        for (int i = 0; i < facets; i++) {
            double angle = (i + (random.nextDouble() - 0.5D) * 0.7D) * Mth.TWO_PI / facets;
            this.facetX[i] = Math.cos(angle);
            this.facetZ[i] = Math.sin(angle);
            double support = Math.hypot(radius * this.stretch * this.facetX[i], radius * this.facetZ[i]);
            this.facetDistance[i] = support * (0.86D + random.nextDouble() * 0.24D);
            boolean cliff = kind != Kind.DOME && random.nextFloat() < 0.2F;
            this.facetSlope[i] = cliff ? 0.12D + random.nextDouble() * 0.14D : 0.6D + random.nextDouble() * 0.75D;
        }
        this.keel = kind == Kind.MOTHER ? 2.5D : kind == Kind.TABULAR || kind == Kind.DRYDOCK ? 1.9D : 1.4D + random.nextDouble() * 0.5D;
        double leanAngle = random.nextDouble() * Mth.TWO_PI;
        double lean = kind == Kind.MOTHER ? 0.06D : 0.1D + random.nextDouble() * 0.2D;
        this.leanX = Math.cos(leanAngle) * lean * radius;
        this.leanZ = Math.sin(leanAngle) * lean * radius;
        double tilt = kind == Kind.MOTHER ? 0.03D : kind == Kind.WEDGE ? 0.35D : 0.04D + random.nextDouble() * 0.1D;
        double tiltAngle = kind == Kind.WEDGE || kind == Kind.MOTHER ? 0.0D : random.nextDouble() * Mth.TWO_PI;
        this.tiltX = Math.cos(tiltAngle) * tilt;
        this.tiltZ = Math.sin(tiltAngle) * tilt;
        this.notch = Math.min(2.4D, radius * 0.08D);
        this.channel = kind == Kind.DRYDOCK ? (random.nextDouble() - 0.5D) * 0.3D * radius : 0.0D;
        boolean arch = kind != Kind.MOTHER && kind != Kind.BIT && kind != Kind.DRYDOCK && radius > 20.0D && random.nextFloat() < 0.55F;
        this.archOffset = arch ? (random.nextBoolean() ? 1.0D : -1.0D) * radius * this.stretch * (0.42D + random.nextDouble() * 0.12D) : 0.0D;
        this.archRadius = arch ? Math.min(height * 0.42D, radius * (0.2D + random.nextDouble() * 0.06D)) : 0.0D;
        this.striped = kind != Kind.MOTHER && random.nextFloat() < 0.14F;

        int faultCount = kind == Kind.MOTHER ? 4 : kind == Kind.TABULAR || kind == Kind.DRYDOCK || kind == Kind.WEDGE ? 1 + random.nextInt(2) : 0;
        this.faults = new Fault[faultCount];
        for (int i = 0; i < faultCount; i++) {
            double angle = kind == Kind.MOTHER ? Math.PI + (random.nextDouble() - 0.5D) * 2.4D : random.nextDouble() * Mth.TWO_PI;
            this.faults[i] = new Fault(Math.cos(angle), Math.sin(angle), radius * (0.45D + 0.32D * random.nextDouble()), height * (0.16D + random.nextDouble() * 0.2D));
        }
        int crevasseCount = kind == Kind.MOTHER ? 7 : radius > 22.0D && kind != Kind.DRYDOCK ? 1 + random.nextInt(2) : 0;
        this.crevasses = new Crevasse[crevasseCount];
        double grain = random.nextDouble() * Math.PI;
        for (int i = 0; i < crevasseCount; i++) {
            double angle = grain + (random.nextDouble() - 0.5D) * 0.7D;
            double from = (random.nextDouble() * 1.2D - 1.1D) * radius;
            this.crevasses[i] = new Crevasse(Math.cos(angle), Math.sin(angle), (random.nextDouble() * 1.7D - 0.85D) * radius, from,
                    from + radius * (0.5D + random.nextDouble() * 0.7D), 1.0D + random.nextDouble() * 1.4D, height * (0.3D + random.nextDouble() * 0.4D), i * 40.0D);
        }
        int veinCount = kind == Kind.BIT ? 1 : this.striped ? 7 : kind == Kind.MOTHER ? 9 : 2 + random.nextInt(2);
        this.veins = new Vein[veinCount];
        double veinTurn = random.nextDouble() * Mth.TWO_PI;
        double veinPitch = 0.5D + random.nextDouble() * 0.6D;
        double total = height + draft;
        for (int i = 0; i < veinCount; i++) {
            double angle = veinTurn + (random.nextDouble() - 0.5D) * (this.striped ? 0.1D : 1.2D);
            double pitch = veinPitch + (random.nextDouble() - 0.5D) * (this.striped ? 0.05D : 0.5D);
            this.veins[i] = new Vein(Math.cos(angle) * Math.sin(pitch), Math.cos(pitch), Math.sin(angle) * Math.sin(pitch),
                    height * 0.9D - total * (i + random.nextDouble() * 0.6D) / veinCount * 0.75D, 0.55D + random.nextDouble() * (kind == Kind.MOTHER ? 1.0D : 0.6D));
        }
        int spireCount = kind == Kind.CASTLE ? 3 + random.nextInt(2) : kind == Kind.MOTHER ? 3 : 0;
        this.spires = new Spire[spireCount];
        for (int i = 0; i < spireCount; i++) {
            if (kind == Kind.MOTHER) {
                double angle = (i - 1) * 0.55D + (random.nextDouble() - 0.5D) * 0.2D;
                double distance = radius * (0.72D + (i == 1 ? 0.06D : 0.0D));
                this.spires[i] = new Spire(Math.cos(angle) * distance, Math.sin(angle) * distance, radius * (0.42D + random.nextDouble() * 0.08D),
                        height * (i == 1 ? 1.5D : 1.18D + random.nextDouble() * 0.14D), random.nextDouble() * Mth.TWO_PI, 5 + random.nextInt(2));
            } else {
                double angle = random.nextDouble() * Mth.TWO_PI;
                double distance = i == 0 ? radius * 0.12D : radius * (0.4D + random.nextDouble() * 0.25D);
                this.spires[i] = new Spire(Math.cos(angle) * distance, Math.sin(angle) * distance, radius * (i == 0 ? 0.75D : 0.42D + random.nextDouble() * 0.15D),
                        height * (i == 0 ? 1.0D : 0.5D + random.nextDouble() * 0.3D), random.nextDouble() * Mth.TWO_PI, 4 + random.nextInt(3));
            }
        }
        this.caves = kind == Kind.MOTHER ? new OWIcebergCaves(this.noise, radius / 66.0D) : null;
    }

    public OWIceberg at(double newX, double newZ) {
        return new OWIceberg(this.seed, this.kind, newX, newZ, this.radius, this.height, this.draft);
    }

    public double reach() {
        return this.radius * this.stretch * SHAPE_SPREAD * (1.0D + BULGE) + this.radius * 0.3D + 6.0D;
    }

    public double waterReach() {
        return this.radius * this.stretch * SHAPE_SPREAD;
    }

    public int lowest(int seaLevel) {
        return Mth.floor(seaLevel - this.draft * 1.05D) - 2;
    }

    public int highest(int seaLevel) {
        return Mth.ceil(seaLevel + this.height * (this.kind == Kind.MOTHER ? 1.6D : 1.2D)) + 4;
    }

    public boolean overlaps(int minX, int minZ) {
        double reach = reach();
        return this.x + reach >= minX && this.x - reach <= minX + 16 && this.z + reach >= minZ && this.z - reach <= minZ + 16;
    }

    public double waterline(double blockX, double blockZ) {
        double dx = blockX - this.x;
        double dz = blockZ - this.z;
        return outline(dx * this.cos + dz * this.sin, dz * this.cos - dx * this.sin, 0.0D);
    }

    public double[] toWorld(double u, double v) {
        return new double[]{this.x + u * this.cos - v * this.sin, this.z + u * this.sin + v * this.cos};
    }

    private double outline(double u, double v, double h) {
        double t = h < 0.0D ? Math.min(1.0D, -h / this.draft) : 0.0D;
        double pu = u - this.leanX * t;
        double pv = v - this.leanZ * t;
        double scale = h < 0.0D ? (1.0D + BULGE * smooth(0.0D, 0.24D, t)) * Math.sqrt(Math.max(0.0D, 1.0D - Math.pow(t, this.keel))) : 1.0D;
        double blend = this.radius * (0.02D + 0.42D * smooth(0.0D, 0.3D, t));
        double best = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < this.facetX.length; i++) {
            double distance = pu * this.facetX[i] + pv * this.facetZ[i] - this.facetDistance[i] * scale;
            if (h > 0.0D) distance += h * this.facetSlope[i];
            double gap = Math.max(blend - Math.abs(best - distance), 0.0D) / blend;
            best = Math.max(best, distance) + (best == Double.NEGATIVE_INFINITY ? 0.0D : gap * gap * blend * 0.25D);
        }
        return best;
    }

    private double roughness(double u, double v, double h) {
        double broad = Math.min(5.0D, this.radius * 0.11D);
        double fine = Math.min(1.3D, this.radius * 0.07D);
        double rough = broad * this.noise.getValue(u / 25.0D, h / 19.0D, v / 25.0D) + fine * this.noise.getValue(u / 8.0D + 50.0D, h / 7.0D, v / 8.0D);
        if (h > -1.0D) rough += fine * 0.8D * this.noise.getValue(u / 4.5D + 90.0D, v / 4.5D);
        double wave = (h - 0.4D) / 2.1D;
        return rough + this.notch * Math.max(0.0D, 1.0D - wave * wave);
    }

    private double top(double u, double v, double edge) {
        double relief = this.noise.getValue(u / 31.0D + 200.0D, v / 31.0D) * Math.min(2.2D, this.height * 0.12D)
                + this.noise.getValue(u / 11.0D + 300.0D, v / 11.0D) * 0.6D;
        double q = Mth.clamp(-edge / (this.radius * 0.9D), 0.0D, 1.0D);
        double top;
        switch (this.kind) {
            case WEDGE -> top = this.height * (0.1D + 0.9D * Mth.clamp((u + this.radius * this.stretch) / (2.0D * this.radius * this.stretch), 0.0D, 1.0D));
            case DOME -> top = this.height * (1.0D - Math.pow(1.0D - q, 2.2D)) + 0.5D;
            case CASTLE -> top = this.height * 0.26D;
            case BIT -> top = this.height * (0.55D + 0.45D * Math.sqrt(q)) + this.tiltX * 4.0D * u + this.tiltZ * 4.0D * v;
            default -> top = this.height + this.tiltX * u + this.tiltZ * v;
        }
        for (Spire spire : this.spires) top = Math.max(top, spire(spire, u, v));
        for (int i = 0; i < this.faults.length; i++) {
            Fault fault = this.faults[i];
            double bend = this.noise.getValue(u / 15.0D, v / 15.0D + 400.0D + i * 50.0D) * 2.6D;
            top -= fault.drop * smooth(-fault.drop, fault.drop, u * fault.nx + v * fault.nz + bend - fault.offset);
        }
        if (this.kind == Kind.DRYDOCK) {
            double across = Math.abs(v - this.channel + this.noise.getValue(u / 20.0D, 700.0D) * 3.0D);
            double width = this.radius * 0.24D;
            if (u < this.radius * this.stretch * 0.45D) top = Math.min(top, -4.0D + Math.max(0.0D, across - width) * 1.6D);
        }
        if (top > 0.0D && this.kind != Kind.BIT) {
            double shoulder = 1.0D - smooth(0.0D, 1.0D, Mth.clamp(-edge / (this.radius * 0.42D), 0.0D, 1.0D));
            top -= top * 0.5D * shoulder;
        }
        return top + relief;
    }

    private double spire(Spire spire, double u, double v) {
        double du = u - spire.x;
        double dv = v - spire.z;
        double facet = 0.0D;
        for (int i = 0; i < spire.sides; i++) {
            double angle = spire.turn + i * Mth.TWO_PI / spire.sides;
            facet = Math.max(facet, (du * Math.cos(angle) + dv * Math.sin(angle)) * (i % 2 == 0 ? 1.0D : 0.8D));
        }
        double t = facet / spire.radius;
        return t >= 1.3D ? Double.NEGATIVE_INFINITY : spire.height * Math.min(0.94D, 1.12D - Math.pow(Math.max(0.0D, t), 1.15D));
    }

    private double crevasse(double u, double v, double depth) {
        double open = 0.0D;
        for (Crevasse crevasse : this.crevasses) {
            if (depth > crevasse.depth) continue;
            double along = v * crevasse.nx - u * crevasse.nz;
            if (along < crevasse.from || along > crevasse.to) continue;
            double taper = Math.min(1.0D, Math.min(along - crevasse.from, crevasse.to - along) / 9.0D);
            double wander = this.noise.getValue(along / 24.0D + crevasse.seed, 900.0D) * 5.0D + this.noise.getValue(along / 7.0D + crevasse.seed, 950.0D) * 1.2D;
            double distance = Math.abs(u * crevasse.nx + v * crevasse.nz - crevasse.offset + wander);
            double width = crevasse.width * taper * Math.pow(1.0D - depth / crevasse.depth, 0.55D);
            open = Math.max(open, width - distance);
        }
        return open;
    }

    public void column(double blockX, double blockZ, int seaLevel, int minY, byte[] out) {
        double dx = blockX - this.x;
        double dz = blockZ - this.z;
        double u = dx * this.cos + dz * this.sin;
        double v = dz * this.cos - dx * this.sin;
        double reach = reach();
        if (u * u + v * v > reach * reach) return;
        double edge = outline(u, v, 0.0D);
        double top = top(u, v, edge);
        double skylight = this.caves == null ? 0.0D : this.caves.roof(u, v);
        if (skylight > 0.0D) top = Math.max(top, skylight);
        int from = Math.max(minY, lowest(seaLevel));
        int to = Math.min(minY + out.length - 2, Math.min(highest(seaLevel), Mth.floor(seaLevel + top)));
        byte above = NONE;
        boolean capped = false;
        for (int y = to; y >= from; y--) {
            double h = y + 0.5D - seaLevel;
            if (h > top) continue;
            double side = outline(u, v, h);
            if (side > 8.0D) {
                above = NONE;
                continue;
            }
            side += roughness(u, v, h);
            if (side >= 0.0D) {
                above = NONE;
                continue;
            }
            double depth = top - h;
            byte cell = NONE;
            double cave = Double.POSITIVE_INFINITY;
            if (h > 1.0D && crevasse(u, v, depth) > 0.0D && (this.caves == null || this.caves.crevasseAllowed(u, v, h))) {
                cell = AIR;
            } else if (this.archRadius > 0.0D) {
                cave = arch(u, v, h);
                if (cave < 0.0D) cell = h < 0.0D ? WATER : AIR;
            } else if (this.caves != null) {
                double wet = this.caves.wet(u, v, h);
                double dry = this.caves.dry(u, v, h);
                if (h < 1.0D && (wet < 3.5D || side > -HULL_GUARD)) dry = Math.max(dry, 0.5D);
                cave = Math.min(wet, dry);
                if (wet < 0.0D) cell = h < 0.0D ? WATER : AIR;
                else if (dry < 0.0D) cell = AIR;
            }
            if (cell == NONE) {
                cell = material(u, v, h, side, depth, cave, above);
                if (!capped && depth < 1.0D && (cell == SNOW || cell == FIRN)) {
                    int layers = (int) (depth * 8.0D);
                    if (layers > 0) out[y + 1 - minY] = (byte) (LAYERS + layers);
                }
            }
            capped = true;
            out[y - minY] = cell;
            above = cell;
        }
        if (this.caves != null || this.archRadius > 0.0D) hang(blockX, blockZ, u, v, seaLevel, from, to, minY, out);
    }

    private double arch(double u, double v, double h) {
        double du = u - this.archOffset + this.noise.getValue(v / 18.0D, 1200.0D) * 3.0D;
        double flare = this.archRadius * (1.0D + 0.35D * Mth.square(v / this.radius));
        double dh = h < 0.0D ? h * 0.8D : h / 1.25D;
        return Math.sqrt(du * du + dh * dh) - flare + 0.8D * this.noise.getValue(u / 6.0D, h / 6.0D, v / 6.0D);
    }

    private byte material(double u, double v, double h, double side, double depth, double cave, byte above) {
        double grainNoise = this.noise.getValue(u / 13.0D + 500.0D, h / 9.0D, v / 13.0D);
        boolean floor = above == AIR && cave < 2.5D;
        if (this.caves != null && h > 13.0D && this.caves.shaft(u, v, h) < 2.2D) return CLEAR;
        if (cave < 2.6D) {
            if (floor && h < 14.0D) return this.noise.getValue(u / 10.0D, v / 10.0D + 60.0D) > -0.25D ? SNOW : FIRN;
            if (this.caves != null && this.caves.frozenWall(u, h)) return CLEAR;
            return grainNoise > 0.18D ? BLUE : PACKED;
        }
        double strata = h - this.tiltX * u - this.tiltZ * v + 1.4D * this.noise.getValue(u / 28.0D, v / 28.0D - 600.0D);
        for (Vein vein : this.veins) {
            double distance = u * vein.nx + h * vein.ny + v * vein.nz + 3.2D * this.noise.getValue(u / 27.0D, h / 27.0D, v / 27.0D + 70.0D) - vein.offset;
            if (Math.abs(distance) < vein.thickness) return BLUE;
        }
        if (h > 0.0D) {
            double cap = Math.min(3.4D, 1.2D + this.height * 0.07D) + grainNoise;
            if (depth < cap) return SNOW;
            if (above == AIR) return FIRN;
            double line = strata + grainNoise * 0.7D;
            double level = line / Math.max(6.0D, this.height);
            double band = Math.sin(line * 1.15D) + 0.55D * Math.sin(line * 0.43D + 1.7D);
            if (level > 0.62D) return band > 0.9D ? FIRN : SNOW;
            if (level > 0.2D) return band > 0.75D ? PACKED : band < -0.55D ? SNOW : FIRN;
            return band > 0.55D ? FIRN : PACKED;
        }
        double sunk = -h / this.draft;
        double shade = 0.75D * this.noise.getValue(u / 34.0D + 1700.0D, h / 22.0D, v / 34.0D) + 0.25D * grainNoise;
        return shade > 0.7D - 0.95D * sunk ? BLUE : PACKED;
    }

    public boolean frosted(int blockX, int blockY, int blockZ, int seaLevel) {
        if (this.caves == null) return false;
        double h = blockY + 0.5D - seaLevel;
        if (h > 24.0D) return false;
        double u = localU(blockX, blockZ);
        double v = (blockZ + 0.5D - this.z) * this.cos - (blockX + 0.5D - this.x) * this.sin;
        long hash = Mth.getSeed(blockX, blockY, blockZ) >>> 14;
        boolean front = this.caves.wallFront(u, h);
        if (front && this.caves.onWall(u)) return Math.floorMod(hash, 14L) == 0L;
        boolean niche = this.caves.niche(u, h);
        if (this.noise.getValue(u / 6.0D + 2600.0D, h / 6.0D, v / 6.0D) < (niche || front ? -0.3D : h < -14.0D ? 0.12D : 0.42D)) return false;
        if ((hash & 7L) > (niche ? 6L : h < -14.0D ? 4L : 3L)) return false;
        double cave = Math.min(this.caves.wet(u, v, h), this.caves.dry(u, v, h));
        return cave < 0.0D && cave > -2.5D;
    }

    public boolean frostedFloor(int blockX, int blockY, int blockZ, int seaLevel) {
        double u = localU(blockX, blockZ);
        double h = blockY + 0.5D - seaLevel;
        return this.caves != null && (this.caves.wallFront(u, h) || this.caves.niche(u, h)) && (Mth.getSeed(blockX, blockY, blockZ) >>> 20 & 3L) == 0L;
    }

    public boolean facesFrozenWall(int blockX, int blockZ) {
        double v = (blockZ + 0.5D - this.z) * this.cos - (blockX + 0.5D - this.x) * this.sin;
        return this.caves != null && this.caves.beforeWall(localU(blockX, blockZ), v);
    }

    public int frozenFloor(int seaLevel) {
        return this.caves == null ? seaLevel : Mth.floor(seaLevel + this.caves.floorLevel());
    }

    private double localU(int blockX, int blockZ) {
        return (blockX + 0.5D - this.x) * this.cos + (blockZ + 0.5D - this.z) * this.sin;
    }

    private void hang(double blockX, double blockZ, double u, double v, int seaLevel, int from, int to, int minY, byte[] out) {
        double patch = this.noise.getValue(u / 8.0D + 2000.0D, v / 8.0D);
        long hash = Mth.getSeed(Mth.floor(blockX), 7, Mth.floor(blockZ)) >>> 12;
        if ((hash & 255L) > (patch > 0.25D ? 78L : 12L)) return;
        for (int y = to; y > from; y--) {
            int i = y - minY;
            if (out[i] != AIR || out[i + 1] < SNOW || out[i + 1] > CLEAR) continue;
            int space = 0;
            while (i - space >= 0 && out[i - space] == AIR && space < 9) space++;
            if (space < 4) continue;
            int length = 1 + (int) ((hash >>> 8 & 3L) + (patch > 0.55D ? 2L : 0L));
            length = Math.min(length, space - 3);
            for (int k = 0; k < length; k++) out[i - k] = k == length - 1 ? ICICLE_TIP : ICICLE;
        }
    }

    static double smooth(double from, double to, double value) {
        double t = Mth.clamp((value - from) / (to - from), 0.0D, 1.0D);
        return t * t * (3.0D - 2.0D * t);
    }
}
