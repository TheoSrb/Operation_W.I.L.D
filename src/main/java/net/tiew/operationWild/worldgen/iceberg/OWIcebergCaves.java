package net.tiew.operationWild.worldgen.iceberg;

import net.minecraft.world.level.levelgen.synth.SimplexNoise;

final class OWIcebergCaves {
    private static final double LAGOON_X = -15.0D;
    private static final double LAGOON_FLOOR = -7.0D;
    private static final double HALL_ROOF = 25.0D;
    private static final double[][] SHAFTS = {{11.0D, -7.0D, 3.0D}, {-9.0D, 9.0D, 2.3D}, {20.0D, 9.0D, 2.0D}, {-3.0D, -16.0D, 2.0D}};
    private static final double SANCTUM_X = 4.0D;
    private static final double SANCTUM_H = -31.0D;
    private static final double SANCTUM_WALL = 22.0D;
    private static final double SANCTUM_FLOOR = -40.0D;
    private static final double NICHE_FRONT = SANCTUM_WALL + 2.5D;
    private static final double[][] INLET = {{-14.0D, 0.0D, 0.8D, 5.5D}, {-40.0D, -4.0D, 0.8D, 5.8D}, {-70.0D, 2.0D, 0.8D, 6.8D}, {-125.0D, 8.0D, 0.8D, 8.5D}};
    private static final double[][] DIVE = {{-17.0D, 6.0D, -5.0D, 3.6D}, {-31.0D, 27.0D, -12.0D, 3.4D}, {-50.0D, 52.0D, -21.0D, 4.0D}, {-78.0D, 104.0D, -28.0D, 5.0D}};
    private static final double[][] BALCONY = {{26.0D, 7.0D, 5.0D, 3.4D}, {44.0D, 14.0D, 7.5D, 3.2D}, {62.0D, 11.0D, 10.0D, 3.4D}, {125.0D, 16.0D, 12.0D, 4.6D}};
    private static final double[][] DESCENT = descent();
    private static final double[][] CHAMBERS = {{24.0D, -44.0D, -8.0D, 7.5D}, {-14.0D, -43.0D, -20.0D, 8.5D}};

    private final SimplexNoise noise;
    private final double scale;

    OWIcebergCaves(SimplexNoise noise, double scale) {
        this.noise = noise;
        this.scale = scale;
    }

    private static double[][] descent() {
        int steps = 11;
        double[][] path = new double[steps + 3][];
        path[0] = new double[]{24.0D, -5.0D, 4.6D, 3.4D};
        for (int i = 0; i <= steps; i++) {
            double angle = Math.toRadians(-10.0D - 152.0D * i / steps);
            path[i + 1] = new double[]{38.0D * Math.cos(angle), 34.0D * Math.sin(angle), 3.6D - 40.0D * i / steps, 3.3D};
        }
        path[steps + 2] = new double[]{-12.0D, -4.0D, -37.6D, 3.6D};
        return path;
    }

    boolean crevasseAllowed(double u, double v, double h) {
        double pu = u / this.scale - 4.0D;
        double pv = v / this.scale;
        return h > HALL_ROOF || (pu * pu) / (40.0D * 40.0D) + (pv * pv) / (34.0D * 34.0D) > 1.0D && h > 12.0D;
    }

    double roof(double u, double v) {
        double pu = u / this.scale - 4.0D;
        double pv = v / this.scale;
        double t = (pu * pu) / (36.0D * 36.0D) + (pv * pv) / (30.0D * 30.0D);
        return t < 1.0D ? HALL_ROOF : Math.max(0.0D, HALL_ROOF - (t - 1.0D) * 36.0D);
    }

    boolean frozenWall(double u, double h) {
        return h > SANCTUM_FLOOR && h < SANCTUM_H + 13.0D && u / this.scale > SANCTUM_WALL - 1.0D && u / this.scale < NICHE_FRONT + 0.5D;
    }

    boolean niche(double u, double h) {
        return h < SANCTUM_H + 14.0D && u / this.scale > NICHE_FRONT;
    }

    boolean wallFront(double u, double h) {
        return h < SANCTUM_H + 14.0D && u / this.scale > SANCTUM_WALL - 7.0D && u / this.scale <= SANCTUM_WALL;
    }

    boolean onWall(double u) {
        return u / this.scale > SANCTUM_WALL - 1.4D;
    }

    boolean beforeWall(double u, double v) {
        double depth = SANCTUM_WALL - u / this.scale;
        return depth > 1.0D && depth < 6.0D && Math.abs(v / this.scale) < 8.0D;
    }

    double floorLevel() {
        return SANCTUM_FLOOR;
    }

    private double wobble(double u, double v, double h) {
        return 1.7D * this.noise.getValue(u / 12.0D + 1000.0D, h / 10.0D, v / 12.0D) + 0.6D * this.noise.getValue(u / 4.5D, h / 4.5D, v / 4.5D + 1100.0D);
    }

    double shaft(double u, double v, double h) {
        double best = Double.MAX_VALUE;
        for (double[] shaft : SHAFTS) best = Math.min(best, Math.hypot(u / this.scale - shaft[0], v / this.scale - shaft[1]) - shaft[2]);
        return best - Math.max(0.0D, h - 16.0D) * 0.16D;
    }

    double wet(double u, double v, double h) {
        if (h > 50.0D || h < -40.0D) return 100.0D;
        double pu = u / this.scale;
        double pv = v / this.scale;
        double hall = ellipsoid(pu - 4.0D, h - 4.0D, pv, 31.0D, 15.5D, 25.0D);
        double lu = (pu - LAGOON_X) / 14.0D;
        double lv = pv / 13.0D;
        double pool = 1.0D - OWIceberg.smooth(0.42D, 1.3D, Math.sqrt(lu * lu + lv * lv));
        double ground = 1.7D + 1.1D * this.noise.getValue(u / 14.0D, v / 14.0D + 1300.0D);
        ground += 6.0D * OWIceberg.smooth(0.6D, 1.05D, Math.hypot((pu - 4.0D) / 31.0D, pv / 25.0D)) * OWIceberg.smooth(-6.0D, 12.0D, pu);
        ground += (LAGOON_FLOOR - ground) * pool;
        hall = Math.max(hall, ground - h);
        double skylight = Math.max(shaft(u, v, h), 11.0D - h);
        double inlet = tube(INLET, pu, pv, h, 0.92D, 0.9D);
        double dive = tube(DIVE, pu, pv, h, 1.0D, 1.0D);
        return Math.min(Math.min(hall, skylight), Math.min(inlet, dive)) + wobble(u, v, h);
    }

    double dry(double u, double v, double h) {
        if (h > 24.0D || h < -48.0D) return 100.0D;
        double pu = u / this.scale;
        double pv = v / this.scale;
        double sanctum = ellipsoid(pu - SANCTUM_X, h - SANCTUM_H, pv, 27.0D, 13.0D, 21.0D);
        double ground = SANCTUM_FLOOR + 0.9D * this.noise.getValue(u / 14.0D, v / 14.0D - 1300.0D);
        ground += 7.0D * OWIceberg.smooth(0.55D, 1.05D, Math.hypot(Math.min(0.0D, pu - SANCTUM_X) / 27.0D, pv / 21.0D));
        double wobble = wobble(u, v, h);
        sanctum = Math.max(Math.max(sanctum + wobble, ground - h), pu - SANCTUM_WALL);
        double niche = ellipsoid(pu - NICHE_FRONT, h - SANCTUM_H, pv, 20.0D, 11.0D, 16.0D);
        niche = Math.max(Math.max(niche + wobble, ground - h), NICHE_FRONT - pu);
        double tunnels = Math.min(tube(DESCENT, pu, pv, h, 1.0D, 1.7D), tube(BALCONY, pu, pv, h, 1.0D, 1.7D));
        for (double[] chamber : CHAMBERS) {
            double du = pu - chamber[0];
            double dv = pv - chamber[1];
            double dh = h - chamber[2];
            double ball = Math.sqrt(du * du + dv * dv + dh * dh) - chamber[3];
            tunnels = Math.min(tunnels, Math.max(ball, -2.6D - dh));
        }
        return Math.min(Math.min(sanctum, niche), tunnels + wobble * 0.6D);
    }

    private static double ellipsoid(double a, double b, double c, double ra, double rb, double rc) {
        double k0 = Math.sqrt(a * a / (ra * ra) + b * b / (rb * rb) + c * c / (rc * rc));
        double k1 = Math.sqrt(a * a / (ra * ra * ra * ra) + b * b / (rb * rb * rb * rb) + c * c / (rc * rc * rc * rc));
        return k1 < 1.0E-6D ? -Math.min(ra, Math.min(rb, rc)) : k0 * (k0 - 1.0D) / k1;
    }

    private static double tube(double[][] path, double u, double v, double h, double rise, double sink) {
        double best = Double.MAX_VALUE;
        for (int i = 1; i < path.length; i++) {
            double[] a = path[i - 1];
            double[] b = path[i];
            double du = b[0] - a[0];
            double dv = b[1] - a[1];
            double t = ((u - a[0]) * du + (v - a[1]) * dv) / (du * du + dv * dv);
            t = Math.max(0.0D, Math.min(1.0D, t));
            double pu = u - a[0] - du * t;
            double pv = v - a[1] - dv * t;
            double ph = h - a[2] - (b[2] - a[2]) * t;
            ph *= ph > 0.0D ? rise : sink;
            best = Math.min(best, Math.sqrt(pu * pu + pv * pv + ph * ph) - a[3] - (b[3] - a[3]) * t);
        }
        return best;
    }
}
