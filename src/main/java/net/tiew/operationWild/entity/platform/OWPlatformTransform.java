package net.tiew.operationWild.entity.platform;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public final class OWPlatformTransform {

    public final double x;
    public final double y;
    public final double z;
    public final float yaw;
    public final float roll;
    public final float pitch;
    private final double halfWidth;
    private final double halfLength;
    private final double bxx, bxy, bxz;
    private final double byx, byy, byz;
    private final double bzx, bzy, bzz;

    public record BonePose(double dx, double dy, double dz, double xx, double xy, double xz, double zx, double zy, double zz) {}

    private static final double BONE_MAX_OFFSET = 48.0;

    private OWPlatformTransform(double x, double y, double z, float yaw, double halfWidth, double halfLength, double[] local) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.halfWidth = halfWidth;
        this.halfLength = halfLength;
        double radians = Math.toRadians(yaw);
        double c = Math.cos(radians);
        double s = Math.sin(radians);
        double lxx = local[0], lxy = local[1], lxz = local[2];
        double lzx = local[3], lzy = local[4], lzz = local[5];
        double lyx = lzy * lxz - lzz * lxy;
        double lyy = lzz * lxx - lzx * lxz;
        double lyz = lzx * lxy - lzy * lxx;
        this.bxx = lxx * c - lxz * s;
        this.bxy = lxy;
        this.bxz = lxx * s + lxz * c;
        this.byx = lyx * c - lyz * s;
        this.byy = lyy;
        this.byz = lyx * s + lyz * c;
        this.bzx = lzx * c - lzz * s;
        this.bzy = lzy;
        this.bzz = lzx * s + lzz * c;
        this.roll = (float) Math.toDegrees(Math.asin(Mth.clamp(-lxy, -1.0, 1.0)));
        this.pitch = (float) Math.toDegrees(Math.asin(Mth.clamp(-lzy, -1.0, 1.0)));
    }

    public static float bodyYaw(Entity carrier) {
        return carrier instanceof net.minecraft.world.entity.LivingEntity living ? living.yBodyRot : carrier.getYRot();
    }

    private static float bodyYaw(Entity carrier, float partialTick) {
        return carrier instanceof net.minecraft.world.entity.LivingEntity living
                ? Mth.rotLerp(partialTick, living.yBodyRotO, living.yBodyRot)
                : Mth.rotLerp(partialTick, carrier.yRotO, carrier.getYRot());
    }

    private static double[] tiltBasis(float roll, float pitch) {
        double sr = Math.sin(Math.toRadians(roll));
        double cr = Math.cos(Math.toRadians(roll));
        double sp = Math.sin(Math.toRadians(pitch));
        double cp = Math.cos(Math.toRadians(pitch));
        return new double[]{cr, -sr, 0.0, -sp * sr, -sp * cr, cp};
    }

    @Nullable
    public static BonePose measure(Vec3 deckCenter, Vec3 axisX, Vec3 axisZ, double px, double py, double pz, float bodyYaw) {
        double radians = Math.toRadians(bodyYaw);
        double c = Math.cos(radians);
        double s = Math.sin(radians);
        double wx = deckCenter.x - px;
        double wz = deckCenter.z - pz;
        double dx = wx * c + wz * s;
        double dz = -wx * s + wz * c;
        double dy = deckCenter.y - py;
        if (dx * dx + dy * dy + dz * dz > BONE_MAX_OFFSET * BONE_MAX_OFFSET) return null;
        double xLength = axisX.length();
        double zLength = axisZ.length();
        if (xLength < 0.5 || xLength > 2.0 || zLength < 0.5 || zLength > 2.0) return null;
        Vec3 ex = new Vec3(axisX.x * c + axisX.z * s, axisX.y, -axisX.x * s + axisX.z * c).normalize();
        Vec3 ez = new Vec3(axisZ.x * c + axisZ.z * s, axisZ.y, -axisZ.x * s + axisZ.z * c);
        Vec3 ey = ez.cross(ex);
        if (ey.lengthSqr() < 1.0E-6) return null;
        ey = ey.normalize();
        ez = ex.cross(ey);
        return new BonePose(dx, dy, dz, ex.x, ex.y, ex.z, ez.x, ez.y, ez.z);
    }

    private static OWPlatformTransform animated(OWPlatformProfile profile, BonePose bone, double px, double py, double pz, float bodyYaw) {
        double radians = Math.toRadians(bodyYaw);
        double c = Math.cos(radians);
        double s = Math.sin(radians);
        double ax = px + bone.dx() * c - bone.dz() * s;
        double az = pz + bone.dx() * s + bone.dz() * c;
        return new OWPlatformTransform(ax, py + bone.dy(), az, bodyYaw, profile.centerX(), profile.centerZ(),
                new double[]{bone.xx(), bone.xy(), bone.xz(), bone.zx(), bone.zy(), bone.zz()});
    }

    public static OWPlatformTransform of(Entity carrier, OWPlatformProfile profile, float scale, double drop, @Nullable BonePose bone) {
        if (bone != null) return animated(profile, bone, carrier.getX(), carrier.getY(), carrier.getZ(), bodyYaw(carrier));
        return of(carrier, profile, scale, drop);
    }

    public static OWPlatformTransform interpolated(Entity carrier, OWPlatformProfile profile, float scale, double drop, float partialTick,
                                                   @Nullable BonePose bone) {
        if (bone == null) return interpolated(carrier, profile, scale, drop, partialTick);
        return animated(profile, bone, Mth.lerp(partialTick, carrier.xo, carrier.getX()), Mth.lerp(partialTick, carrier.yo, carrier.getY()),
                Mth.lerp(partialTick, carrier.zo, carrier.getZ()), bodyYaw(carrier, partialTick));
    }

    public static OWPlatformTransform of(Entity carrier, OWPlatformProfile profile, float scale, double drop) {
        float roll = carrier instanceof IOWPlatformCarrier tilting ? tilting.platformRoll(1f) : 0f;
        float pitch = carrier instanceof IOWPlatformCarrier tilting ? tilting.platformPitch(1f) : 0f;
        return build(carrier, carrier.getX(), carrier.getY() - drop * scale, carrier.getZ(), bodyYaw(carrier), roll, pitch, profile, scale);
    }

    public static OWPlatformTransform interpolated(Entity carrier, OWPlatformProfile profile, float scale, double drop, float partialTick) {
        double px = Mth.lerp(partialTick, carrier.xo, carrier.getX());
        double py = Mth.lerp(partialTick, carrier.yo, carrier.getY()) - drop * scale;
        double pz = Mth.lerp(partialTick, carrier.zo, carrier.getZ());
        float roll = carrier instanceof IOWPlatformCarrier tilting ? tilting.platformRoll(partialTick) : 0f;
        float pitch = carrier instanceof IOWPlatformCarrier tilting ? tilting.platformPitch(partialTick) : 0f;
        return build(carrier, px, py, pz, bodyYaw(carrier, partialTick), roll, pitch, profile, scale);
    }

    private static OWPlatformTransform build(Entity carrier, double px, double py, double pz, float yaw, float roll, float pitch,
                                             OWPlatformProfile profile, float scale) {
        double pivotUp = carrier instanceof IOWPlatformCarrier tilting ? tilting.platformTiltPivotUp() : profile.anchorUp();
        double forward = profile.anchorForward() * scale;
        double deckAbovePivot = (profile.anchorUp() - pivotUp) * scale;
        OWPlatformTransform pivot = new OWPlatformTransform(px, py + pivotUp * scale, pz, yaw, profile.centerX(), profile.centerZ(),
                tiltBasis(roll, pitch));
        Vec3 offset = pivot.vectorToWorld(new Vec3(0.0, deckAbovePivot, forward));
        return new OWPlatformTransform(pivot.x + offset.x, pivot.y + offset.y, pivot.z + offset.z, yaw, profile.centerX(), profile.centerZ(),
                tiltBasis(roll, pitch));
    }

    public Vec3 toWorld(double gx, double gy, double gz) {
        double lx = gx - halfWidth;
        double lz = gz - halfLength;
        return new Vec3(x + bxx * lx + byx * gy + bzx * lz, y + bxy * lx + byy * gy + bzy * lz, z + bxz * lx + byz * gy + bzz * lz);
    }

    public Vec3 toWorld(Vec3 grid) {
        return toWorld(grid.x, grid.y, grid.z);
    }

    public Vec3 toGrid(double wx, double wy, double wz) {
        double dx = wx - x;
        double dy = wy - y;
        double dz = wz - z;
        return new Vec3(bxx * dx + bxy * dy + bxz * dz + halfWidth, byx * dx + byy * dy + byz * dz, bzx * dx + bzy * dy + bzz * dz + halfLength);
    }

    public Vec3 toGrid(Vec3 world) {
        return toGrid(world.x, world.y, world.z);
    }

    public Vec3 vectorToWorld(Vec3 grid) {
        return new Vec3(bxx * grid.x + byx * grid.y + bzx * grid.z, bxy * grid.x + byy * grid.y + bzy * grid.z,
                bxz * grid.x + byz * grid.y + bzz * grid.z);
    }

    public Vec3 vectorToGrid(Vec3 world) {
        return new Vec3(bxx * world.x + bxy * world.y + bxz * world.z, byx * world.x + byy * world.y + byz * world.z,
                bzx * world.x + bzy * world.y + bzz * world.z);
    }

    public AABB worldBounds(double radius, double below, double above) {
        double tilt = Math.sqrt(Math.max(0.0, 1.0 - byy * byy));
        double horizontal = radius + Math.max(above, below) * tilt;
        return new AABB(x - horizontal, y - below - radius * tilt, z - horizontal, x + horizontal, y + above + radius * tilt, z + horizontal);
    }
}
