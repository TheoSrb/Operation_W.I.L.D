package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.OWClientHooks;
import net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity;

public final class OrangutanCanopy {

    public static final int NONE = 0;
    public static final int CLIMB = 1;
    public static final int HANG = 2;
    public static final int LAUNCH = 3;
    public static final int MANTLE = 4;

    public static final int EVENT_NONE = 0;
    public static final int EVENT_GRIP = 1;
    public static final int EVENT_LAUNCH = 2;
    public static final int EVENT_FLIP = 3;
    public static final int EVENT_SIDE_FLIP = 4;
    public static final int EVENT_MANTLE = 5;
    public static final int EVENT_LAND = 6;
    public static final int EVENT_HOP = 7;

    private static final double CLIMB_SPEED = 0.15;
    private static final double CLIMB_SPRINT_SPEED = 0.23;
    private static final double HANG_SPEED = 0.12;
    private static final double HANG_SPRINT_SPEED = 0.18;
    private static final double WALL_PRESS = 0.07;
    private static final double CEILING_PRESS = 0.06;
    private static final double PROBE_DEPTH = 0.3;
    private static final float LOOK_DOWN_START = 40f;
    private static final float LOOK_DOWN_RANGE = 25f;
    private static final float WALK_OFF_ANGLE = 110f;
    private static final float FACE_TURN_DEGREES = 22f;
    private static final float HANG_TURN_DEGREES = 14f;
    private static final double WALL_LAUNCH_SPEED = 0.95;
    private static final double WALL_LAUNCH_LIFT = 0.28;
    private static final double WALL_SURGE_SPEED = 0.62;
    private static final double HANG_LAUNCH_SPEED = 0.9;
    private static final double HANG_LAUNCH_LIFT = 0.12;
    private static final double HOP_LIFT = 0.5;
    private static final double HOP_FORWARD = 0.42;
    private static final double AIR_GRAVITY = 0.075;
    private static final double AIR_DRAG = 0.985;
    private static final double AIR_STEER = 0.018;
    private static final double AIR_MAX_STEER_SPEED = 0.55;
    private static final int REGRIP_SAME_FACE_TICKS = 7;
    private static final int REGRIP_DROP_TICKS = 10;
    private static final int NO_GRIP_GRACE_TICKS = 6;
    private static final int WRAP_AFTER_TICKS = 2;
    private static final int MANTLE_RISE_TICKS = 5;
    private static final int MANTLE_TICKS = 9;
    private static final double MANTLE_RISE = 0.34;
    private static final double MANTLE_FORWARD = 0.24;
    private static final int SURGE_TICKS = 7;
    private static final int HOP_COOLDOWN_TICKS = 8;
    private static final double FLIP_MIN_SPEED = 0.8;
    private static final double WRAP_SPEED = 0.26;
    private static final double WRAP_GAP = 0.03;
    private static final int WRAP_MAX_TICKS = 24;
    private static final int WRAP_GRACE_TICKS = 16;
    private static final int PILLAR_MAX_WIDTH = 2;
    private static final double PILLAR_REACH = 0.6;
    private static final double ORBIT_GAP = 0.03;
    private static final double ORBIT_MAX_STEP = 0.35;
    private static final double ORBIT_SIDE_HYSTERESIS = 0.08;
    private static final double ORBIT_CORNER_BULGE = 0.07;
    private static final double PILLAR_PROBE_DEPTH = 0.4;
    private static final double ORBIT_RESYNC_DISTANCE = 0.3;
    private static final double ORBIT_CORNER_BULGE_WIDTH = 0.5;
    private static final float FACE_YAW_SYNC_STEP = 3f;
    private static final int VINE_REGRIP_AIR_TICKS = 5;

    private final OrangutanEntity owner;

    private int mode = NONE;
    private Direction face = Direction.SOUTH;
    private Vec3 velocity = Vec3.ZERO;
    private Direction ignoredFace = null;
    private int ignoreTicks = 0;
    private int regripCooldown = 0;
    private int noGripTicks = 0;
    private int mantleTicks = 0;
    private int surgeTicks = 0;
    private int airTicks = 0;
    private int hopCooldown = 0;
    private int lateralSign = 0;
    private int wrapStage = 0;
    private int wrapTicks = 0;
    private int wrapGraceTicks = 0;
    private int wrapLateral = 0;
    private Vec3 wrapCorner = Vec3.ZERO;
    private Vec3 wrapTarget = Vec3.ZERO;
    private boolean jumpWasDown = false;
    private int sentMode = -1;
    private float sentFace = Float.NaN;
    private int pendingEvent = EVENT_NONE;
    private boolean onPillar = false;
    private boolean orbitValid = false;
    private double orbitAt, orbitCx, orbitCz;
    private float pillarYaw = 0f;

    public OrangutanCanopy(OrangutanEntity owner) {
        this.owner = owner;
    }

    public static boolean isGrip(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.is(BlockTags.CLIMBABLE)
                || state.is(Blocks.BAMBOO) || state.is(Blocks.MUSHROOM_STEM) || state.is(Blocks.BROWN_MUSHROOM_BLOCK)
                || state.is(Blocks.RED_MUSHROOM_BLOCK) || state.is(Blocks.MANGROVE_ROOTS) || state.is(Blocks.MUDDY_MANGROVE_ROOTS)
                || state.is(BlockTags.WOODEN_FENCES);
    }

    public static boolean isHangingGrip(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.is(Blocks.MANGROVE_ROOTS)
                || state.is(Blocks.MUSHROOM_STEM) || state.is(Blocks.BROWN_MUSHROOM_BLOCK) || state.is(Blocks.RED_MUSHROOM_BLOCK)
                || state.is(Blocks.VINE) || state.is(Blocks.CAVE_VINES) || state.is(Blocks.CAVE_VINES_PLANT)
                || state.is(Blocks.WEEPING_VINES) || state.is(Blocks.WEEPING_VINES_PLANT);
    }

    public static boolean wallGrip(Level level, AABB box, Direction face, double fromY, double toY) {
        double half = (box.maxX - box.minX) * 0.5;
        double cx = (box.minX + box.maxX) * 0.5;
        double cz = (box.minZ + box.maxZ) * 0.5;
        double edge = half + PROBE_DEPTH * 0.5;
        double px = cx + face.getStepX() * edge;
        double pz = cz + face.getStepZ() * edge;
        Direction side = face.getClockWise();
        double[] lateral = {-half * 0.75, 0.0, half * 0.75};
        double span = toY - fromY;
        int rows = Math.max(2, (int) Math.ceil(span / 0.5) + 1);
        for (int r = 0; r < rows; r++) {
            double y = fromY + span * r / (rows - 1);
            for (double l : lateral) {
                BlockPos pos = BlockPos.containing(px + side.getStepX() * l, y, pz + side.getStepZ() * l);
                if (isGrip(level.getBlockState(pos))) return true;
            }
        }
        return false;
    }

    public static boolean ceilingGrip(Level level, AABB box) {
        double y = box.maxY + 0.25;
        double cx = (box.minX + box.maxX) * 0.5;
        double cz = (box.minZ + box.maxZ) * 0.5;
        double r = (box.maxX - box.minX) * 0.38;
        int hits = 0;
        double[][] points = {{0, 0}, {r, r}, {-r, r}, {r, -r}, {-r, -r}};
        for (double[] p : points) {
            if (isHangingGrip(level.getBlockState(BlockPos.containing(cx + p[0], y, cz + p[1])))) {
                if (p[0] == 0 && p[1] == 0) return true;
                hits++;
            }
        }
        return hits >= 2;
    }

    public static boolean isSolidGrip(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return isGrip(state) && !state.getCollisionShape(level, pos).isEmpty();
    }

    public static boolean solidWallGrip(Level level, AABB box, Direction face, double fromY, double toY) {
        double half = (box.maxX - box.minX) * 0.5;
        double cx = (box.minX + box.maxX) * 0.5;
        double cz = (box.minZ + box.maxZ) * 0.5;
        double edge = half + PROBE_DEPTH * 0.5;
        double px = cx + face.getStepX() * edge;
        double pz = cz + face.getStepZ() * edge;
        Direction side = face.getClockWise();
        double[] lateral = {-half * 0.75, 0.0, half * 0.75};
        double span = toY - fromY;
        int rows = Math.max(2, (int) Math.ceil(span / 0.5) + 1);
        for (int r = 0; r < rows; r++) {
            double y = fromY + span * r / (rows - 1);
            for (double l : lateral) {
                if (isSolidGrip(level, BlockPos.containing(px + side.getStepX() * l, y, pz + side.getStepZ() * l))) return true;
            }
        }
        return false;
    }

    public static boolean insideClimbable(Level level, AABB box) {
        AABB inner = box.deflate(0.15);
        int x0 = Mth.floor(inner.minX), x1 = Mth.floor(inner.maxX);
        int y0 = Mth.floor(inner.minY), y1 = Mth.floor(inner.maxY);
        int z0 = Mth.floor(inner.minZ), z1 = Mth.floor(inner.maxZ);
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    BlockState state = level.getBlockState(new BlockPos(x, y, z));
                    if (state.is(BlockTags.CLIMBABLE) || state.is(Blocks.BAMBOO)) return true;
                }
            }
        }
        return false;
    }

    public static Direction gripFaceAround(Level level, AABB box, Direction preferred) {
        return gripFaceAround(level, box, preferred, true);
    }

    public static Direction gripFaceAround(Level level, AABB box, Direction preferred, boolean allowVines) {
        double lo = box.minY + (box.maxY - box.minY) * 0.35;
        double hi = box.maxY - 0.05;
        if (preferred != null && solidWallGrip(level, box, preferred, lo, hi)) return preferred;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (d != preferred && solidWallGrip(level, box, d, lo, hi)) return d;
        }
        if (!allowVines) return null;
        if (preferred != null && wallGrip(level, box, preferred, lo, hi)) return preferred;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (d != preferred && wallGrip(level, box, d, lo, hi)) return d;
        }
        return null;
    }

    private record Pillar(double cx, double cz, double hx, double hz) {}

    private boolean anySolidInPlane(Level level, boolean faceOnX, int wallF, double[] heights, double centerR, double half) {
        for (double y : heights) {
            int by = Mth.floor(y);
            for (int r = Mth.floor(centerR - half - PILLAR_REACH); r <= Mth.floor(centerR + half + PILLAR_REACH); r++) {
                if (isSolidGrip(level, at(faceOnX, wallF, by, r))) return true;
            }
        }
        return false;
    }

    private Pillar findPillar(Level level, AABB box) {
        double half = (box.maxX - box.minX) * 0.5;
        boolean faceOnX = face.getAxis() == Direction.Axis.X;
        int fStep = faceOnX ? face.getStepX() : face.getStepZ();
        double centerF = faceOnX ? owner.getX() : owner.getZ();
        double centerR = faceOnX ? owner.getZ() : owner.getX();
        double[] heights = {box.minY + (box.maxY - box.minY) * 0.45, box.minY + (box.maxY - box.minY) * 0.8, box.minY + 0.2};
        int wallF = Mth.floor(centerF + fStep * (half + 0.05));
        if (!anySolidInPlane(level, faceOnX, wallF, heights, centerR, half)) wallF = Mth.floor(centerF + fStep * (half + PILLAR_PROBE_DEPTH));
        for (double y : heights) {
            int by = Mth.floor(y);
            Integer start = null;
            double best = Double.MAX_VALUE;
            for (int r = Mth.floor(centerR - half - PILLAR_REACH); r <= Mth.floor(centerR + half + PILLAR_REACH); r++) {
                if (!isSolidGrip(level, at(faceOnX, wallF, by, r))) continue;
                double d = Math.abs(r + 0.5 - centerR);
                if (d < best) {
                    best = d;
                    start = r;
                }
            }
            if (start == null) continue;
            int r0 = start, r1 = start;
            while (r0 - 1 >= start - PILLAR_MAX_WIDTH && isSolidGrip(level, at(faceOnX, wallF, by, r0 - 1))) r0--;
            while (r1 + 1 <= start + PILLAR_MAX_WIDTH && isSolidGrip(level, at(faceOnX, wallF, by, r1 + 1))) r1++;
            if (r1 - r0 + 1 > PILLAR_MAX_WIDTH) return null;
            int f0 = wallF, f1 = wallF;
            while (Math.abs(f1 + fStep - wallF) < PILLAR_MAX_WIDTH + 1 && isSolidGrip(level, at(faceOnX, f1 + fStep, by, start))) f1 += fStep;
            if (Math.abs(f1 - f0) + 1 > PILLAR_MAX_WIDTH) return null;
            for (int f = Math.min(f0, f1); f <= Math.max(f0, f1); f++) {
                if (isSolidGrip(level, at(faceOnX, f, by, r0 - 1)) || isSolidGrip(level, at(faceOnX, f, by, r1 + 1))) return null;
            }
            if (isSolidGrip(level, at(faceOnX, f1 + fStep, by, r0)) || isSolidGrip(level, at(faceOnX, f1 + fStep, by, r1))) return null;
            double fMin = Math.min(f0, f1), fMax = Math.max(f0, f1) + 1;
            double rMin = r0, rMax = r1 + 1;
            double cF = (fMin + fMax) * 0.5, hF = (fMax - fMin) * 0.5;
            double cR = (rMin + rMax) * 0.5, hR = (rMax - rMin) * 0.5;
            return faceOnX ? new Pillar(cF, cR, hF, hR) : new Pillar(cR, cF, hR, hF);
        }
        return null;
    }

    private static BlockPos at(boolean faceOnX, int f, int y, int r) {
        return faceOnX ? new BlockPos(f, y, r) : new BlockPos(r, y, f);
    }

    private void orbit(Pillar pillar, double move, double vertical, double half) {
        double sx = pillar.hx() + half + ORBIT_GAP;
        double sz = pillar.hz() + half + ORBIT_GAP;
        double lx = owner.getX() - pillar.cx();
        double lz = owner.getZ() - pillar.cz();
        double perimeter = 4 * (sx + sz);
        double at = perimeterOf(lx, lz, sx, sz);
        if (orbitValid && orbitCx == pillar.cx() && orbitCz == pillar.cz()) {
            double[] expected = orbitPoint(orbitAt, sx, sz);
            if (Mth.square(expected[0] - lx) + Mth.square(expected[1] - lz) < ORBIT_RESYNC_DISTANCE * ORBIT_RESYNC_DISTANCE) at = orbitAt;
        }
        double[] from = orbitPoint(at, sx, sz);
        double advance = move;
        for (int i = 0; i < 3 && Math.abs(move) > 1.0E-6; i++) {
            double[] probe = orbitPoint(Mth.positiveModulo(at + advance, perimeter), sx, sz);
            double length = Math.sqrt(Mth.square(probe[0] - from[0]) + Mth.square(probe[1] - from[1]));
            if (length < 1.0E-6) break;
            advance *= Math.abs(move) / length;
        }
        double next = Mth.positiveModulo(at + advance, perimeter);
        double[] target = orbitPoint(next, sx, sz);
        Direction side = sideOf(next, sx, sz);
        double[] span = sideRange(side, sx, sz);
        double fromStart = next - span[0];
        double toEnd = span[1] - next;
        orbitAt = next;
        orbitCx = pillar.cx();
        orbitCz = pillar.cz();
        orbitValid = true;
        double vx = pillar.cx() + target[0] - owner.getX();
        double vz = pillar.cz() + target[1] - owner.getZ();
        double step = Math.sqrt(vx * vx + vz * vz);
        if (step > ORBIT_MAX_STEP) {
            vx *= ORBIT_MAX_STEP / step;
            vz *= ORBIT_MAX_STEP / step;
        }
        velocity = new Vec3(vx, vertical, vz);

        double[] range = sideRange(face.getOpposite(), sx, sz);
        boolean keep = range != null && inRange(next, range[0] - ORBIT_SIDE_HYSTERESIS, range[1] + ORBIT_SIDE_HYSTERESIS, perimeter);
        if (!keep && side.getOpposite() != face) {
            face = side.getOpposite();
            event(EVENT_GRIP);
        }

        double zone = half + ORBIT_GAP;
        float sideYaw = side.getOpposite().toYRot();
        float corner = 0f;
        if (toEnd < zone) corner = 45f * (float) (1 - toEnd / zone);
        else if (fromStart < zone) corner = -45f * (float) (1 - fromStart / zone);
        pillarYaw = Mth.wrapDegrees(sideYaw + corner);
        onPillar = true;
        turnBody(pillarYaw, FACE_TURN_DEGREES);
    }

    private static double[] orbitPoint(double at, double sx, double sz) {
        double[] point = pointAt(at, sx, sz);
        Direction side = sideOf(at, sx, sz);
        double[] span = sideRange(side, sx, sz);
        double fromStart = at - span[0];
        double toEnd = span[1] - at;
        double fade = Mth.clamp(Math.min(fromStart, toEnd) / ORBIT_CORNER_BULGE_WIDTH, 0, 1);
        double bulge = ORBIT_CORNER_BULGE * (1 - fade * fade * (3 - 2 * fade));
        Direction adjacent = toEnd < fromStart ? side.getClockWise() : side.getCounterClockWise();
        double diagonal = bulge * Mth.SQRT_OF_TWO * 0.5;
        point[0] += (side.getStepX() + adjacent.getStepX()) * diagonal;
        point[1] += (side.getStepZ() + adjacent.getStepZ()) * diagonal;
        return point;
    }

    private static double perimeterOf(double lx, double lz, double sx, double sz) {
        if (Math.abs(lx) * sz >= Math.abs(lz) * sx) {
            double z = Mth.clamp(lz, -sz, sz);
            return lx >= 0 ? z + sz : 2 * sz + 2 * sx + (sz - z);
        }
        double x = Mth.clamp(lx, -sx, sx);
        return lz >= 0 ? 2 * sz + (sx - x) : 4 * sz + 2 * sx + (x + sx);
    }

    private static double[] pointAt(double at, double sx, double sz) {
        if (at < 2 * sz) return new double[]{sx, at - sz};
        at -= 2 * sz;
        if (at < 2 * sx) return new double[]{sx - at, sz};
        at -= 2 * sx;
        if (at < 2 * sz) return new double[]{-sx, sz - at};
        at -= 2 * sz;
        return new double[]{at - sx, -sz};
    }

    private static Direction sideOf(double at, double sx, double sz) {
        if (at < 2 * sz) return Direction.EAST;
        if (at < 2 * sz + 2 * sx) return Direction.SOUTH;
        if (at < 4 * sz + 2 * sx) return Direction.WEST;
        return Direction.NORTH;
    }

    private static double[] sideRange(Direction side, double sx, double sz) {
        return switch (side) {
            case EAST -> new double[]{0, 2 * sz};
            case SOUTH -> new double[]{2 * sz, 2 * sz + 2 * sx};
            case WEST -> new double[]{2 * sz + 2 * sx, 4 * sz + 2 * sx};
            case NORTH -> new double[]{4 * sz + 2 * sx, 4 * sz + 4 * sx};
            default -> null;
        };
    }

    private static boolean inRange(double at, double from, double to, double perimeter) {
        return (at >= from && at <= to) || (at + perimeter >= from && at + perimeter <= to) || (at - perimeter >= from && at - perimeter <= to);
    }

    public int mode() {
        return mode;
    }

    public Direction face() {
        return face;
    }

    public float faceYaw() {
        return onPillar && mode == CLIMB ? pillarYaw : face.toYRot();
    }

    public boolean ownsMotion() {
        return mode != NONE;
    }

    public boolean isGripping() {
        return mode == CLIMB || mode == HANG;
    }

    public void reset() {
        setMode(NONE);
        orbitValid = false;
        velocity = Vec3.ZERO;
        noGripTicks = 0;
        mantleTicks = 0;
        surgeTicks = 0;
        wrapStage = 0;
        wrapGraceTicks = 0;
    }

    public void tickRider(Player rider) {
        if (regripCooldown > 0) regripCooldown--;
        if (ignoreTicks > 0 && --ignoreTicks == 0) ignoredFace = null;
        if (hopCooldown > 0) hopCooldown--;

        boolean jumpDown = OWClientHooks.isJumpKeyDown();
        boolean jumpPressed = jumpDown && !jumpWasDown;
        jumpWasDown = jumpDown;

        if (!canUseCanopy()) {
            if (mode != NONE) reset();
            sync();
            return;
        }

        absorbCollisions();

        switch (mode) {
            case CLIMB -> tickClimb(rider, jumpPressed);
            case HANG -> tickHang(rider, jumpPressed);
            case LAUNCH -> tickAir(rider);
            case MANTLE -> tickMantle();
            default -> tickFree(rider, jumpPressed);
        }

        if (mode != NONE) {
            owner.setDeltaMovement(velocity);
            owner.hasImpulse = true;
            owner.fallDistance = 0f;
        }
        sync();
    }

    private boolean canUseCanopy() {
        return !owner.isInWater() && !owner.isInLava() && !owner.isSitting() && !owner.isKnockedOut()
                && !owner.isSleeping() && owner.isAlive()
                && !(mode == LAUNCH ? owner.isCanopyActionLocked() : owner.isCanopyLocked())
                && !owner.isSliding() && !owner.isSlideMotionActive();
    }

    private void absorbCollisions() {
        if (owner.horizontalCollision) {
            Vec3 actual = owner.getDeltaMovement();
            velocity = new Vec3(Math.abs(actual.x) < 1.0E-4 ? 0 : velocity.x, velocity.y, Math.abs(actual.z) < 1.0E-4 ? 0 : velocity.z);
        }
        if (owner.verticalCollision && mode == LAUNCH) {
            velocity = new Vec3(velocity.x, Math.min(0, velocity.y), velocity.z);
        }
    }

    private void tickFree(Player rider, boolean jumpPressed) {
        Level level = owner.level();
        AABB box = owner.getBoundingBox();
        airTicks = owner.onGround() ? 0 : airTicks + 1;

        if (owner.onGround()) {
            Direction ahead = Direction.fromYRot(owner.getYRot());
            boolean pushing = rider.zza > 0 && owner.horizontalCollision;
            boolean tallWall = wallGrip(level, box, ahead, box.minY + 1.1, box.maxY + 0.4);
            if ((pushing || jumpPressed) && tallWall) {
                grip(CLIMB, ahead);
                if (jumpPressed) surgeTicks = SURGE_TICKS;
                return;
            }
            if (rider.zza > 0 && rider.getXRot() < -15f && insideClimbable(level, box)) {
                grip(CLIMB, ahead);
                return;
            }
            if (jumpPressed && hopCooldown == 0 && !owner.isCombo()) {
                hop(rider);
            }
            return;
        }

        if (airTicks >= 2) tryRegrip(rider);
    }

    private void hop(Player rider) {
        Vec3 look = Vec3.directionFromRotation(0f, rider.getYRot());
        double forward = rider.zza > 0 ? HOP_FORWARD * (owner.isRunning() ? 1.35 : 1.0) : 0.12;
        Vec3 current = owner.getDeltaMovement();
        velocity = new Vec3(current.x * 0.5 + look.x * forward, HOP_LIFT, current.z * 0.5 + look.z * forward);
        hopCooldown = HOP_COOLDOWN_TICKS;
        airTicks = 0;
        setMode(LAUNCH);
        event(EVENT_HOP);
    }

    private boolean tryRegrip(Player rider) {
        if (regripCooldown > 0 || rider.zza < 0) return false;
        Level level = owner.level();
        AABB box = owner.getBoundingBox();
        if (velocity.y > -0.25 && ceilingGrip(level, box) && (owner.verticalCollision || velocity.y > 0)) {
            grip(HANG, Direction.fromYRot(owner.getYRot()));
            return true;
        }
        Vec3 motion = mode == LAUNCH ? velocity : owner.getDeltaMovement();
        Direction preferred = motion.horizontalDistanceSqr() > 1.0E-3
                ? Direction.getNearest(motion.x, 0, motion.z)
                : Direction.fromYRot(owner.getYRot());
        boolean allowVines = rider.zza > 0 && airTicks >= VINE_REGRIP_AIR_TICKS;
        Direction found = gripFaceAround(level, box, preferred, allowVines);
        if (found != null && found == ignoredFace) found = null;
        if (found != null) {
            grip(CLIMB, found);
            return true;
        }
        if (allowVines && insideClimbable(level, box)) {
            grip(CLIMB, Direction.fromYRot(owner.getYRot()));
            return true;
        }
        return false;
    }

    private void grip(int newMode, Direction newFace) {
        face = newFace;
        onPillar = false;
        orbitValid = false;
        noGripTicks = 0;
        lateralSign = 0;
        wrapStage = 0;
        velocity = Vec3.ZERO;
        setMode(newMode);
        event(EVENT_GRIP);
    }

    private void tickClimb(Player rider, boolean jumpPressed) {
        Level level = owner.level();
        AABB box = owner.getBoundingBox();
        Pillar pillar = wrapStage == 0 ? findPillar(level, box) : null;
        onPillar = pillar != null;
        if (!onPillar) orbitValid = false;
        float faceYaw = onPillar ? owner.getYRot() : face.toYRot();
        if (!onPillar) turnBody(faceYaw, FACE_TURN_DEGREES);
        if (wrapStage != 0) {
            tickWrap();
            return;
        }
        if (wrapGraceTicks > 0) wrapGraceTicks--;

        float rel = Mth.wrapDegrees(rider.getYRot() - faceYaw);
        float pitch = rider.getXRot();

        if (jumpPressed) {
            launchFromWall(rider, rel, pitch);
            return;
        }

        if (rider.zza < 0) {
            detach(face.getOpposite(), 0.18, 0.0, REGRIP_DROP_TICKS);
            return;
        }

        if (pillar != null) {
            tickPillar(rider, pillar, rel, pitch, box);
            return;
        }

        if (rider.zza > 0 && Math.abs(rel) > WALK_OFF_ANGLE && wrapGraceTicks == 0) {
            Vec3 away = Vec3.directionFromRotation(0f, rider.getYRot());
            detach(null, 0, 0.12, REGRIP_SAME_FACE_TICKS);
            velocity = new Vec3(away.x * 0.3, 0.12, away.z * 0.3);
            return;
        }

        Direction right = face.getClockWise();
        double up = 0, lateral = 0;
        if (rider.zza > 0 && wrapGraceTicks > 0 && Math.abs(rel) > 90f) {
            lateral += wrapLateral;
        } else if (rider.zza > 0) {
            float vertical = Mth.clamp((LOOK_DOWN_START - pitch) / LOOK_DOWN_RANGE, -1f, 1f);
            up += Mth.cos(rel * Mth.DEG_TO_RAD) * vertical;
            lateral += Mth.sin(rel * Mth.DEG_TO_RAD);
        }
        lateral -= rider.xxa;
        double length = Math.sqrt(up * up + lateral * lateral);
        if (length > 1) {
            up /= length;
            lateral /= length;
        }
        double speed = owner.isRunning() ? CLIMB_SPRINT_SPEED : CLIMB_SPEED;
        if (surgeTicks > 0) {
            surgeTicks--;
            up = Math.max(up, 0) + WALL_SURGE_SPEED * surgeTicks / SURGE_TICKS / speed;
        }
        lateralSign = Math.abs(lateral) > 0.2 ? (lateral > 0 ? 1 : -1) : 0;

        boolean onVines = insideClimbable(level, box);
        boolean hasWall = wallGrip(level, box, face, box.minY + 0.1, box.maxY - 0.05);
        double press = hasWall || !onVines ? WALL_PRESS : 0;

        velocity = new Vec3(
                right.getStepX() * lateral * speed + face.getStepX() * press,
                up * speed,
                right.getStepZ() * lateral * speed + face.getStepZ() * press);

        if (lateralSign != 0 && owner.horizontalCollision) {
            Direction inner = lateralSign > 0 ? right : right.getOpposite();
            if (wallGrip(level, box, inner, box.minY + 0.3, box.maxY - 0.05)) {
                face = inner;
                event(EVENT_GRIP);
                return;
            }
        }

        if (up > 0.1 && owner.verticalCollision && ceilingGrip(level, box)) {
            grip(HANG, face);
            return;
        }

        boolean topGrip = wallGrip(level, box, face, box.maxY - 0.35, box.maxY + 0.15);
        boolean lowGrip = wallGrip(level, box, face, box.minY + 0.05, box.minY + 0.6);
        if (up > 0.05 && hasWall && !topGrip && lowGrip && mantleRoom(level, box)) {
            mantleTicks = 0;
            setMode(MANTLE);
            event(EVENT_MANTLE);
            return;
        }

        if (up < -0.05 && owner.onGround()) {
            setMode(NONE);
            velocity = Vec3.ZERO;
            event(EVENT_LAND);
            return;
        }

        if (hasWall || onVines) {
            noGripTicks = 0;
            return;
        }

        noGripTicks++;
        if (noGripTicks >= WRAP_AFTER_TICKS && noGripTicks <= NO_GRIP_GRACE_TICKS && lateralSign != 0
                && startWrap(lateralSign > 0 ? right : right.getOpposite())) {
            return;
        }
        if (noGripTicks > WRAP_AFTER_TICKS && noGripTicks <= NO_GRIP_GRACE_TICKS) {
            velocity = velocity.add(face.getStepX() * 0.12, 0, face.getStepZ() * 0.12);
            return;
        }
        if (noGripTicks > NO_GRIP_GRACE_TICKS) detach(null, 0, 0, 0);
    }

    private void tickPillar(Player rider, Pillar pillar, float rel, float pitch, AABB box) {
        Level level = owner.level();
        noGripTicks = 0;
        double lateral = -rider.xxa;
        double up = 0;
        if (rider.zza > 0) {
            lateral += Mth.sin(rel * Mth.DEG_TO_RAD);
            if (Math.abs(rel) < 90f) {
                float vertical = Mth.clamp((LOOK_DOWN_START - pitch) / LOOK_DOWN_RANGE, -1f, 1f);
                up = Mth.cos(rel * Mth.DEG_TO_RAD) * vertical;
            }
        }
        double length = Math.sqrt(up * up + lateral * lateral);
        if (length > 1) {
            up /= length;
            lateral /= length;
        }
        double speed = owner.isRunning() ? CLIMB_SPRINT_SPEED : CLIMB_SPEED;
        if (surgeTicks > 0) {
            surgeTicks--;
            up = Math.max(up, 0) + WALL_SURGE_SPEED * surgeTicks / SURGE_TICKS / speed;
        }
        lateralSign = Math.abs(lateral) > 0.2 ? (lateral > 0 ? 1 : -1) : 0;
        orbit(pillar, -lateral * speed, up * speed, (box.maxX - box.minX) * 0.5);

        if (up > 0.1 && owner.verticalCollision && ceilingGrip(level, box)) {
            grip(HANG, face);
            return;
        }
        boolean topGrip = solidWallGrip(level, box, face, box.maxY - 0.35, box.maxY + 0.15);
        boolean lowGrip = solidWallGrip(level, box, face, box.minY + 0.05, box.minY + 0.6);
        if (up > 0.05 && !topGrip && lowGrip && mantleRoom(level, box)) {
            mantleTicks = 0;
            setMode(MANTLE);
            event(EVENT_MANTLE);
            return;
        }
        if (up < -0.05 && owner.onGround()) {
            setMode(NONE);
            velocity = Vec3.ZERO;
            event(EVENT_LAND);
        }
    }

    private boolean startWrap(Direction lateralDir) {
        Level level = owner.level();
        AABB box = owner.getBoundingBox();
        double half = (box.maxX - box.minX) * 0.5;
        boolean faceOnX = face.getAxis() == Direction.Axis.X;
        int fStep = faceOnX ? face.getStepX() : face.getStepZ();
        int rStep = faceOnX ? lateralDir.getStepZ() : lateralDir.getStepX();
        double centerF = faceOnX ? owner.getX() : owner.getZ();
        double centerR = faceOnX ? owner.getZ() : owner.getX();
        double front = centerF + fStep * half;
        int wallF = Mth.floor(front + fStep * 0.05);
        double lo = box.minY + 0.3;
        double hi = box.maxY - 0.05;

        Integer cornerR = null;
        for (int k = 0; k <= 14 && cornerR == null; k++) {
            double r = centerR + rStep * half - rStep * k * 0.25;
            for (int row = 0; row < 3; row++) {
                double y = lo + (hi - lo) * row / 2.0;
                BlockPos pos = faceOnX ? BlockPos.containing(wallF + 0.5, y, r) : BlockPos.containing(r, y, wallF + 0.5);
                if (isSolidGrip(level, pos)) {
                    cornerR = Mth.floor(r);
                    break;
                }
            }
        }
        if (cornerR == null) return false;

        double edge = rStep > 0 ? cornerR + 1 : cornerR;
        double targetR = edge + rStep * (half + WRAP_GAP);
        double targetF = wallF + 0.5;
        Vec3 corner = faceOnX ? new Vec3(centerF, owner.getY(), targetR) : new Vec3(targetR, owner.getY(), centerF);
        Vec3 target = faceOnX ? new Vec3(targetF, owner.getY(), targetR) : new Vec3(targetR, owner.getY(), targetF);
        AABB size = box.move(-owner.getX(), -owner.getY(), -owner.getZ());
        if (!level.noCollision(owner, size.move(corner)) || !level.noCollision(owner, size.move(target))) return false;

        wrapCorner = corner;
        wrapTarget = target;
        wrapStage = 1;
        wrapTicks = 0;
        wrapLateral = lateralSign;
        face = lateralDir.getOpposite();
        velocity = Vec3.ZERO;
        return true;
    }

    private void tickWrap() {
        wrapTicks++;
        Vec3 goal = wrapStage == 1 ? wrapCorner : wrapTarget;
        double dx = goal.x - owner.getX();
        double dz = goal.z - owner.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist <= WRAP_SPEED) {
            velocity = new Vec3(dx, 0, dz);
            if (wrapStage == 1) {
                wrapStage = 2;
            } else {
                wrapStage = 0;
                noGripTicks = 0;
                wrapGraceTicks = WRAP_GRACE_TICKS;
                event(EVENT_GRIP);
            }
        } else {
            velocity = new Vec3(dx / dist * WRAP_SPEED, 0, dz / dist * WRAP_SPEED);
        }
        if (wrapTicks > WRAP_MAX_TICKS) {
            wrapStage = 0;
            detach(null, 0, 0, 0);
        }
    }

    private boolean mantleRoom(Level level, AABB box) {
        AABB above = box.move(face.getStepX() * 0.9, 1.05, face.getStepZ() * 0.9);
        return level.noCollision(owner, above);
    }

    private void tickMantle() {
        mantleTicks++;
        turnBody(face.toYRot(), FACE_TURN_DEGREES);
        if (mantleTicks <= MANTLE_RISE_TICKS) {
            velocity = new Vec3(face.getStepX() * 0.03, MANTLE_RISE, face.getStepZ() * 0.03);
        } else {
            velocity = new Vec3(face.getStepX() * MANTLE_FORWARD, 0.04, face.getStepZ() * MANTLE_FORWARD);
        }
        if (mantleTicks >= MANTLE_TICKS || (mantleTicks > MANTLE_RISE_TICKS && owner.onGround())) {
            setMode(NONE);
            velocity = Vec3.ZERO;
            event(EVENT_LAND);
        }
    }

    private void tickHang(Player rider, boolean jumpPressed) {
        Level level = owner.level();
        AABB box = owner.getBoundingBox();
        if (jumpPressed) {
            launchFromCeiling(rider);
            return;
        }

        Vec3 forward = Vec3.directionFromRotation(0f, rider.getYRot());
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        Vec3 wish = forward.scale(rider.zza).add(right.scale(-rider.xxa));
        if (wish.lengthSqr() > 1) wish = wish.normalize();
        double speed = owner.isRunning() ? HANG_SPRINT_SPEED : HANG_SPEED;
        velocity = new Vec3(wish.x * speed, CEILING_PRESS, wish.z * speed);
        if (wish.lengthSqr() > 1.0E-3) {
            float yaw = (float) (Mth.atan2(wish.z, wish.x) * Mth.RAD_TO_DEG) - 90f;
            turnBody(yaw, HANG_TURN_DEGREES);
        } else {
            turnBody(rider.getYRot(), HANG_TURN_DEGREES * 0.5f);
        }

        if (ceilingGrip(level, box)) {
            noGripTicks = 0;
            return;
        }
        noGripTicks++;
        if (wish.lengthSqr() > 1.0E-3) {
            Direction ahead = Direction.getNearest(wish.x, 0, wish.z);
            if (wallGrip(level, box, ahead, box.minY + 0.2, box.maxY + 0.3)) {
                grip(CLIMB, ahead);
                return;
            }
        }
        if (noGripTicks > 3) detach(null, 0, 0, REGRIP_DROP_TICKS);
    }

    private void launchFromWall(Player rider, float rel, float pitch) {
        Vec3 look = Vec3.directionFromRotation(pitch, rider.getYRot());
        Vec3 into = new Vec3(face.getStepX(), 0, face.getStepZ());
        if (look.dot(into) > 0.35 && Math.abs(rel) < 60f) {
            surgeTicks = SURGE_TICKS;
            event(EVENT_LAUNCH);
            return;
        }
        Vec3 out = look.subtract(into.scale(Math.max(0, look.dot(into))));
        Vec3 push = out.normalize().scale(WALL_LAUNCH_SPEED).add(0, WALL_LAUNCH_LIFT, 0);
        ignoredFace = face;
        ignoreTicks = REGRIP_SAME_FACE_TICKS;
        launch(push, Math.abs(rel) > 60f && Math.abs(rel) < 120f);
    }

    private void launchFromCeiling(Player rider) {
        if (rider.getXRot() > 55f) {
            detach(null, 0, -0.05, REGRIP_DROP_TICKS);
            return;
        }
        Vec3 look = Vec3.directionFromRotation(Math.min(rider.getXRot(), 20f), rider.getYRot());
        Vec3 push = new Vec3(look.x, Math.max(look.y, -0.2), look.z).normalize().scale(HANG_LAUNCH_SPEED).add(0, HANG_LAUNCH_LIFT, 0);
        regripCooldown = 3;
        launch(push, false);
    }

    private void launch(Vec3 push, boolean sideways) {
        velocity = push;
        airTicks = 0;
        setMode(LAUNCH);
        boolean flip = push.horizontalDistance() >= FLIP_MIN_SPEED * 0.75 || push.length() >= FLIP_MIN_SPEED;
        event(!flip ? EVENT_LAUNCH : sideways ? EVENT_SIDE_FLIP : EVENT_FLIP);
    }

    private void detach(Direction push, double strength, double lift, int cooldown) {
        Vec3 v = push == null ? Vec3.ZERO : new Vec3(push.getStepX() * strength, 0, push.getStepZ() * strength);
        velocity = new Vec3(v.x, lift, v.z);
        regripCooldown = cooldown;
        if (cooldown > 0) {
            ignoredFace = face;
            ignoreTicks = cooldown;
        }
        airTicks = 0;
        setMode(LAUNCH);
    }

    private void tickAir(Player rider) {
        airTicks++;
        if (owner.onGround() && airTicks > 1) {
            setMode(NONE);
            event(EVENT_LAND);
            velocity = Vec3.ZERO;
            return;
        }
        if (airTicks >= 2 && !owner.isCombo() && tryRegrip(rider)) return;

        Vec3 forward = Vec3.directionFromRotation(0f, rider.getYRot());
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        Vec3 wish = forward.scale(rider.zza).add(right.scale(-rider.xxa));
        double vx = velocity.x * AIR_DRAG;
        double vz = velocity.z * AIR_DRAG;
        if (wish.lengthSqr() > 1.0E-3 && Math.sqrt(vx * vx + vz * vz) < AIR_MAX_STEER_SPEED) {
            wish = wish.normalize();
            vx += wish.x * AIR_STEER;
            vz += wish.z * AIR_STEER;
        }
        velocity = new Vec3(vx, Math.max(-3.0, (velocity.y - AIR_GRAVITY) * 0.98), vz);
        if (velocity.horizontalDistanceSqr() > 0.01) {
            float yaw = (float) (Mth.atan2(velocity.z, velocity.x) * Mth.RAD_TO_DEG) - 90f;
            turnBody(yaw, 9f);
        }
    }

    private void turnBody(float yaw, float maxStep) {
        float turned = Mth.approachDegrees(owner.getYRot(), yaw, maxStep);
        owner.setYRot(turned);
        owner.yBodyRot = turned;
        owner.yHeadRot = turned;
    }

    private void setMode(int newMode) {
        if (mode == newMode) return;
        mode = newMode;
        if (mode != CLIMB && mode != HANG) noGripTicks = 0;
    }

    private void event(int type) {
        pendingEvent = type;
    }

    private void sync() {
        float faceYaw = faceYaw();
        boolean faceMoved = Float.isNaN(sentFace) || Math.abs(Mth.wrapDegrees(faceYaw - sentFace)) >= FACE_YAW_SYNC_STEP
                || (faceYaw != sentFace && !onPillar);
        if (mode == sentMode && !faceMoved && pendingEvent == EVENT_NONE) return;
        sentMode = mode;
        sentFace = faceYaw;
        owner.onLocalCanopyChanged(mode, faceYaw, pendingEvent);
        OWClientHooks.sendCanopy(mode, faceYaw, pendingEvent);
        pendingEvent = EVENT_NONE;
    }
}
