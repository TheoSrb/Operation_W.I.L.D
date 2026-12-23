package net.tiew.operationWild.entity.client.render.submarine;

import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.misc.SubmarineLamp;

public final class SubmarineSpotlight {

    public static final int MAX_LAMPS = 2;

    private static final float OUTER_FACTOR = 2.8f;
    private static final double SECTION_RADIUS = 13.9;
    private static final double OCCLUSION_TOLERANCE = 1.6;

    final Submarine submarine;
    final Vec3[] lamps;
    final Vec3[] directions;
    final float[] radii;
    final Vec3 direction;
    final Vec3 center;
    final float inner;
    final float outer;
    final float reach;
    final float range;
    final float ambientRadius;
    final float ambientStrength;
    final float red;
    final float green;
    final float blue;
    final float power;
    final boolean submerged;

    private final Vec3 middle;

    SubmarineSpotlight(Submarine submarine, float partialTick, float power) {
        this.submarine = submarine;
        float silent = submarine.getSilentPower(partialTick);
        this.power = power * Mth.lerp(silent, 1.0f, 0.8f);
        this.direction = submarine.getBeamDirection(partialTick).normalize();
        this.center = submarine.getPosition(partialTick).add(0, submarine.getBbHeight() * 0.5, 0);
        this.inner = submarine.getBeamRadius() / 10.0f;
        this.outer = inner * OUTER_FACTOR;
        this.range = (float) submarine.getBeamRange() * 1.25f * Mth.lerp(silent, 1.0f, 0.8f);
        this.ambientRadius = submarine.getAmbientLightLevel() + submarine.getBbWidth() * 0.5f;
        this.ambientStrength = submarine.getAmbientLightLevel() / 15.0f;
        int rgb = submarine.getLightColor(partialTick);
        this.red = ((rgb >> 16) & 0xFF) / 255.0f;
        this.green = ((rgb >> 8) & 0xFF) / 255.0f;
        this.blue = (rgb & 0xFF) / 255.0f;
        this.submerged = submarine.isInWater();

        SubmarineLamp[] source = submarine.getLamps();
        this.lamps = new Vec3[Math.min(MAX_LAMPS, source.length)];
        this.directions = new Vec3[lamps.length];
        this.radii = new float[lamps.length];
        float widest = 0.0f;
        Vec3 sum = Vec3.ZERO;
        for (int i = 0; i < lamps.length; i++) {
            lamps[i] = unobstructed(submarine.getLampWorldPosition(source[i], partialTick));
            directions[i] = submarine.getLampDirection(source[i], partialTick);
            radii[i] = source[i].radius();
            widest = Math.max(widest, Math.abs(source[i].spread()));
            sum = sum.add(lamps[i]);
        }
        this.reach = (float) Math.tan(Math.atan(outer) + widest * Mth.DEG_TO_RAD);
        this.middle = lamps.length == 0 ? center : sum.scale(1.0 / lamps.length);
    }

    private Vec3 unobstructed(Vec3 lamp) {
        BlockHitResult hit = submarine.level().clip(new ClipContext(center, lamp, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, submarine));
        if (hit.getType() == HitResult.Type.MISS) return lamp;
        Vec3 path = hit.getLocation().subtract(center);
        double length = path.length();
        return length < 1.0E-3 ? center : center.add(path.scale(Math.max(0.0, length - 0.25) / length));
    }

    boolean reachesSection(double x, double y, double z) {
        Vec3 point = new Vec3(x, y, z);
        double near = ambientRadius + SECTION_RADIUS;
        if (point.distanceToSqr(center) < near * near) return true;
        Vec3 offset = point.subtract(middle);
        double along = offset.dot(direction);
        if (along < -SECTION_RADIUS || along > range + SECTION_RADIUS) return false;
        double radial = offset.subtract(direction.scale(along)).length();
        return radial < Math.max(0.0, along) * reach + SECTION_RADIUS * (1.0 + reach * 0.5) + 2.0;
    }

    double distanceToSqr(Vec3 point) {
        return point.distanceToSqr(middle);
    }

    float strengthAt(Vec3 point, float floor, boolean checkOcclusion) {
        float distance = (float) point.distanceTo(center);
        float ambient = ambientStrength * Mth.clamp(1.0f - distance / ambientRadius, 0.0f, 1.0f) * power;
        float beam = 0.0f;
        for (int i = 0; i < lamps.length; i++) beam = Math.max(beam, beamAt(point, lamps[i], directions[i], radii[i]));
        beam *= power;
        if (beam > Math.max(ambient, floor) && checkOcclusion && isOccluded(point)) beam = 0.0f;
        return Math.max(ambient, beam);
    }

    private float beamAt(Vec3 point, Vec3 lamp, Vec3 axis, float radius) {
        Vec3 offset = point.subtract(lamp);
        float distance = (float) offset.length();
        if (distance >= range || distance < 0.05f) return 0.0f;
        double along = offset.dot(axis);
        if (along <= 0.0) return 0.0f;
        float slope = (float) (Math.sqrt(Math.max(0.0, distance * distance - along * along)) / (along + radius / inner));
        if (slope >= outer) return 0.0f;
        float edge = 1.0f - smooth((slope - inner * 0.35f) / (outer - inner * 0.35f));
        float ratio = distance / range;
        float window = 1.0f - ratio * ratio * ratio * ratio;
        float falloff = window / (1.0f + 4.0f * ratio * ratio);
        return Mth.clamp(1.0f - (float) Math.exp(-3.2f * edge * falloff), 0.0f, 1.0f);
    }

    private boolean isOccluded(Vec3 point) {
        BlockHitResult hit = submarine.level().clip(new ClipContext(middle, point, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, submarine));
        return hit.getType() != HitResult.Type.MISS && hit.getLocation().distanceTo(point) > OCCLUSION_TOLERANCE;
    }

    private static float smooth(float value) {
        float t = Mth.clamp(value, 0.0f, 1.0f);
        return t * t * (3.0f - 2.0f * t);
    }
}
