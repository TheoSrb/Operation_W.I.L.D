package net.tiew.operationWild.entity.misc;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

public final class MantisCling {

    public static final int FREE = 0;
    public static final int CLING = 1;
    public static final int WRAP = 2;
    public static final int LEAP = 3;
    public static final int GLIDE = 4;

    public static final int EVENT_NONE = 0;
    public static final int EVENT_GRIP = 1;
    public static final int EVENT_LEAP = 2;
    public static final int EVENT_LAND = 3;

    private static final double CONTACT_DEPTH = 0.12;
    private static final double AIR_CONTACT_DEPTH = 0.18;
    private static final double EDGE_INSET = 0.06;
    private static final double FLUSH = 1.0E-5;
    private static final double WEDGE_NUDGE = 0.08;
    private static final double WEDGE_REACH = 0.25;
    private static final int WEDGE_TICKS = 2;
    private static final double WEDGE_MIN_SPEED = 0.03;
    private static final double WEDGE_STILL_SQR = 1.0E-4;
    private static final double PRESS = 0.08;
    private static final double STEP_HEIGHT = 1.05;
    private static final double GROUND_GRIP_ALIGNMENT = 0.6;
    private static final double CLIMB_INTENT = 0.1;
    private static final double CORNER_ALIGNMENT = 0.6;
    private static final double UNLOCK_ALIGNMENT = 0.5;
    private static final double LOOK_DEAD_ZONE_SQR = 0.0625;
    private static final float HEADING_TURN = 16f;
    private static final float AIR_TURN = 22f;
    private static final double UNLOCK_LOOK = Math.cos(30 * Mth.DEG_TO_RAD);
    private static final double UNLOCK_BACKTRACK = -0.35;
    private static final int CORNER_COOLDOWN = 4;
    private static final double FOLLOW_DEPTH = 1.3;
    private static final double MAX_PRESS = 0.3;
    private static final double PRESS_RESPONSE = 0.35;
    private static final double STEP_LIFT = 1.2;
    private static final double STEP_SAMPLE = 0.1;
    private static final double STEP_LOOKAHEAD = 0.4;
    private static final double MIN_LIFT_SPEED = 0.12;
    private static final double HIGH_STEP = 0.3;
    private static final double HIGH_STEP_PACE = 0.6;

    private static final double LEAP_LIFT = 0.6;
    private static final double LEAP_WALK_FORWARD = 0.42;
    private static final double LEAP_RUN_FORWARD = 0.66;
    private static final int LEAP_COOLDOWN = 5;
    private static final double WALL_LAUNCH_SPEED = 0.95;
    private static final double WALL_LAUNCH_LIFT = 0.28;
    private static final double WALL_LAUNCH_CLEARANCE = 0.35;
    private static final double CEILING_LAUNCH_SPEED = 0.9;
    private static final double CEILING_LAUNCH_CLEARANCE = 0.12;
    private static final double SURGE_LOOK = 0.5;
    private static final double GLIDE_RESPONSE = 0.3;
    private static final float CEILING_GRIP_PITCH = -8f;
    private static final double SURGE_SPEED = 0.62;
    private static final int SURGE_TICKS = 8;
    private static final double SURGE_EXIT_LIFT = 0.42;
    private static final double SURGE_EXIT_FORWARD = 0.28;

    private static final double AIR_GRAVITY = 0.075;
    private static final double AIR_VERTICAL_DRAG = 0.98;
    private static final double AIR_DRAG = 0.985;
    private static final double AIR_STEER = 0.022;
    private static final double AIR_STEER_SPEED = 0.6;
    private static final double AIR_TERMINAL = -2.2;
    private static final double DESCENT_DEPTH = 3.7;
    private static final double DESCENT_SPEED = 1.3;
    private static final double DESCENT_FOLLOW_DEPTH = 5.0;
    private static final double DESCENT_MAX_RISE = 0.1;
    private static final int LEDGE_FALL_TICKS = 5;
    private static final int GLIDE_DELAY_TICKS = 9;

    private static final double WRAP_CLEARANCE = 0.3;
    private static final double WRAP_PRESS_AFTER = 0.15;
    private static final double WRAP_MIN_SPEED = 0.14;
    private static final double WRAP_MAX_SPEED = 0.26;
    private static final int WRAP_TIMEOUT = 24;
    private static final int WRAP_STALL_TICKS = 2;
    private static final double WRAP_STALL_SQR = 4.0E-4;
    private static final float LEDGE_DIVE_PITCH = 50f;

    private static final int REGRIP_WALL_TICKS = 8;
    private static final int REGRIP_CEILING_TICKS = 12;
    private static final int JUMP_BUFFER_TICKS = 4;
    private static final float SYNC_STEP = 3f * Mth.DEG_TO_RAD;

    private static final Vec3 UP = new Vec3(0, 1, 0);

    public record Input(float forward, float strafe, float yaw, float pitch, boolean jumpPressed, boolean running) {
    }

    private final PrayingMantisEntity owner;

    private int mode = FREE;
    private Direction surface = Direction.DOWN;
    private Vec3 heading = new Vec3(0, 0, 1);
    private Vec3 locked = null;
    private Vec3 lockedLook = new Vec3(0, 0, 1);
    private int cornerCooldown = 0;
    private int wedgedTicks = 0;
    private Vec3 clingLast = Vec3.ZERO;
    private Vec3 velocity = Vec3.ZERO;
    private Vec3 travel = Vec3.ZERO;

    private Direction ignored = null;
    private int ignoredTicks = 0;
    private Direction groundLock = null;
    private int leapCooldown = 0;
    private int jumpBuffer = 0;
    private int airTicks = 0;
    private int surgeTicks = 0;
    private double approach = 0;
    private Vec3 surge = UP;
    private boolean wasGrounded = false;
    private boolean descending = false;

    private Direction wrapFrom = Direction.DOWN;
    private Direction wrapAlong = Direction.UP;
    private boolean wrapTurned = false;
    private int wrapTicks = 0;
    private Vec3 wrapStart = Vec3.ZERO;
    private Vec3 wrapLast = null;
    private int wrapStalled = 0;

    private int event = EVENT_NONE;
    private int sentMode = FREE;
    private final Quaternionf sentOrientation = new Quaternionf();

    public MantisCling(PrayingMantisEntity owner) {
        this.owner = owner;
    }

    public int mode() {
        return mode;
    }

    public Direction surface() {
        return surface;
    }

    public Vec3 heading() {
        return heading;
    }

    public static boolean isSurfaced(int mode) {
        return mode == CLING || mode == WRAP;
    }

    public boolean ownsMotion() {
        return mode == CLING || mode == WRAP || mode == LEAP;
    }

    public boolean allowsGlide() {
        return mode == FREE || mode == GLIDE || mode == LEAP && airTicks >= GLIDE_DELAY_TICKS;
    }

    public void reset() {
        mode = FREE;
        surface = Direction.DOWN;
        locked = null;
        velocity = Vec3.ZERO;
        travel = Vec3.ZERO;
        ignored = null;
        ignoredTicks = 0;
        groundLock = null;
        airTicks = 0;
        surgeTicks = 0;
        cornerCooldown = 0;
        jumpBuffer = 0;
        wasGrounded = false;
    }

    public void tick(Input in) {
        if (ignoredTicks > 0 && --ignoredTicks == 0) ignored = null;
        if (leapCooldown > 0) leapCooldown--;
        jumpBuffer = in.jumpPressed() ? JUMP_BUFFER_TICKS : Math.max(0, jumpBuffer - 1);

        if (!owner.canCling(mode)) {
            if (mode != FREE) reset();
            sync();
            return;
        }

        boolean gliding = owner.isGliding();
        if (mode == GLIDE && !gliding) {
            velocity = owner.getDeltaMovement();
            airTicks = GLIDE_DELAY_TICKS;
            if (owner.onGround()) land();
            else mode = LEAP;
        } else if (gliding && (mode == FREE || mode == LEAP)) {
            mode = GLIDE;
        }

        if (mode != FREE) descending = false;
        switch (mode) {
            case CLING -> tickCling(in);
            case WRAP -> tickWrap(in);
            case LEAP -> tickLeap(in);
            case GLIDE -> tickGlide(in);
            default -> tickFree(in);
        }

        if (ownsMotion()) {
            owner.setDeltaMovement(velocity);
            owner.hasImpulse = true;
            owner.fallDistance = 0f;
            if (mode != LEAP) owner.faceBodyYaw(bodyYaw());
        }
        sync();
    }

    private void tickFree(Input in) {
        boolean grounded = owner.onGround();
        airTicks = grounded ? 0 : airTicks + 1;
        approach = Math.abs(owner.getCurrentRiddenSpeed());
        if (in.forward() <= 0) groundLock = null;

        if (grounded && consumeJump(leapCooldown == 0 && !owner.isCombo())) {
            leapFromGround(in);
            return;
        }

        boolean following = descending;
        descending = false;
        if (!grounded && descend(following)) {
            airTicks = 0;
            return;
        }

        Vec3 look = Vec3.directionFromRotation(in.pitch(), in.yaw());
        Vec3 wish = flatWish(in);
        if (in.forward() > 0 && owner.horizontalCollision) {
            Direction wall = wallAlong(wish, GROUND_GRIP_ALIGNMENT, CONTACT_DEPTH);
            if (wall != null && wall != groundLock && climbIntent(look, wall) > CLIMB_INTENT
                    && touches(raised(owner.getBoundingBox()), wall, CONTACT_DEPTH)) {
                grip(wall, look, in.yaw());
                return;
            }
        }

        if (!grounded && wasGrounded && in.forward() > 0 && in.pitch() > LEDGE_DIVE_PITCH && !owner.isInWater()) {
            wasGrounded = false;
            surface = Direction.DOWN;
            heading = flatLook(in.yaw());
            travel = wish.scale(WRAP_MIN_SPEED);
            beginWrap(dominant(wish), heading, look);
            tickWrap(in);
            return;
        }
        wasGrounded = grounded;

        if (!grounded && airTicks >= LEDGE_FALL_TICKS && !owner.isInWater()) {
            velocity = owner.getDeltaMovement();
            mode = LEAP;
        }
    }

    private boolean descend(boolean following) {
        Vec3 motion = owner.getDeltaMovement();
        if (!wasGrounded || owner.isInWater() || motion.y > DESCENT_MAX_RISE) return false;
        AABB box = owner.getBoundingBox();
        double depth = following ? DESCENT_FOLLOW_DEPTH : DESCENT_DEPTH;
        double drop = -Entity.collideBoundingBox(owner, new Vec3(0, -depth, 0), box, owner.level(), List.of()).y;
        if (drop >= depth - 1.0E-3) return false;
        owner.setDeltaMovement(motion.x, -Math.min(drop + PRESS, DESCENT_SPEED), motion.z);
        owner.fallDistance = 0f;
        descending = true;
        return true;
    }

    public boolean isDescending() { return descending; }

    private void tickCling(Input in) {
        if (surgeTicks > 0) surgeTicks--;
        if (cornerCooldown > 0) cornerCooldown--;
        Vec3 look = Vec3.directionFromRotation(in.pitch(), in.yaw());
        boolean moving = in.forward() != 0 || in.strafe() != 0;
        Vec3 natural = naturalForward(look, in.yaw());
        if (locked != null && releasesLock(moving, natural, look)) locked = null;
        Vec3 forward = locked != null ? locked : natural != null ? natural : heading;

        if (consumeJump(surgeTicks == 0 && !owner.isCombo())) {
            launch(look, forward);
            if (mode != CLING) return;
        }

        double gap = gapTo(surface);
        if (gap < 0) {
            leaveSurface(in, moving, forward);
            return;
        }

        Vec3 out = unit(surface).reverse();
        boolean surging = surgeTicks > 0;
        if (!moving && !surging) {
            if (owner.isCombo()) heading = turnToward(heading, forward, out, HEADING_TURN);
            travel = travel.scale(1 - GLIDE_RESPONSE);
            if (travel.lengthSqr() < 1.0E-4 || gapAfter(travel.scale(2), surface) < 0) travel = Vec3.ZERO;
            velocity = travel.add(out.scale(-pressSpeed(gap)));
            return;
        }

        Vec3 wish = surging ? surge : forward.scale(in.forward()).add(rightOf(forward).scale(-in.strafe())).normalize();
        heading = turnToward(heading, forward, out, HEADING_TURN);

        double pace = owner.clingSpeed(in.running());
        double speed = surging ? Math.max(pace, SURGE_SPEED * Math.sqrt(surgeTicks / (double) SURGE_TICKS)) : pace;
        Vec3 aim = wish;
        if (!surging) {
            Vec3 eased = travel.add(wish.scale(speed).subtract(travel).scale(GLIDE_RESPONSE));
            speed = eased.length();
            if (speed > 1.0E-3) wish = eased.scale(1 / speed);
        }
        double lift = clearHeight(wish, speed, out, gap);
        if (Double.isNaN(lift)) {
            Direction corner = cornerCooldown == 0 ? cornerAlong(aim) : null;
            if (corner != null) {
                surgeTicks = 0;
                enterCorner(corner, forward, look);
                return;
            }
            lift = -gap;
        }
        travel = wish.scale(speed);
        Vec3 here = owner.position();
        wedgedTicks = speed > WEDGE_MIN_SPEED && here.distanceToSqr(clingLast) < WEDGE_STILL_SQR ? wedgedTicks + 1 : 0;
        clingLast = here;
        if (wedgedTicks >= WEDGE_TICKS) {
            Vec3 nudge = unwedge(wish, out);
            if (nudge != null) {
                velocity = nudge;
                return;
            }
        }
        if (lift > 0) {
            double rise = Math.min(lift, Math.max(speed, MIN_LIFT_SPEED));
            velocity = wish.scale(speed * (lift > HIGH_STEP ? HIGH_STEP_PACE : 1.0)).add(out.scale(rise));
        } else {
            velocity = travel.add(out.scale(-(gap + lift < STEP_SAMPLE ? pressSpeed(gap) : Math.min(-lift, pressSpeed(gap)))));
        }
    }

    private boolean releasesLock(boolean moving, Vec3 natural, Vec3 look) {
        if (!moving) return true;
        if (natural == null) return false;
        double agreement = natural.dot(locked);
        return agreement > UNLOCK_ALIGNMENT || look.dot(lockedLook) < UNLOCK_LOOK && agreement > UNLOCK_BACKTRACK;
    }

    private void leaveSurface(Input in, boolean moving, Vec3 forward) {
        if (surgeTicks > 0) {
            surgeTicks = 0;
            leave(unit(surface).scale(SURGE_EXIT_FORWARD).add(surge.scale(SURGE_EXIT_LIFT)), 0);
        } else if (travel.lengthSqr() > 1.0E-4) {
            beginWrap(dominant(travel), forward, Vec3.directionFromRotation(in.pitch(), in.yaw()));
            tickWrap(in);
        } else if (!reattach()) {
            leave(Vec3.ZERO, REGRIP_WALL_TICKS);
        }
    }

    private boolean reattach() {
        Direction best = null;
        double nearest = FOLLOW_DEPTH;
        for (Direction d : Direction.values()) {
            double gap = d == ignored ? -1 : gapTo(d);
            if (gap < 0 || gap >= nearest) continue;
            nearest = gap;
            best = d;
        }
        if (best == null) return false;
        Vec3 from = unit(surface).reverse();
        Vec3 along = unit(best);
        if (best.getAxis() != surface.getAxis()) {
            heading = transport(heading, along, from);
            if (locked != null) locked = transport(locked, along, from);
        }
        surface = best;
        travel = Vec3.ZERO;
        velocity = along.scale(pressSpeed(nearest));
        mode = best == Direction.DOWN ? FREE : CLING;
        if (mode == FREE) settleOnGround(0);
        return true;
    }

    private void settleOnGround(double speed) {
        if (Math.abs(heading.y) > 0.99) heading = flatLook(owner.getYRot());
        heading = new Vec3(heading.x, 0, heading.z).normalize();
        owner.faceBodyYaw(yawOf(heading));
        owner.carryClingSpeed((float) speed);
        mode = FREE;
        locked = null;
        wasGrounded = true;
        airTicks = 0;
    }

    private void enterCorner(Direction corner, Vec3 forward, Vec3 look) {
        Vec3 from = unit(surface).reverse();
        Vec3 along = unit(corner);
        cornerCooldown = CORNER_COOLDOWN;
        if (corner == Direction.DOWN) {
            groundLock = surface;
            heading = transport(heading, along, from);
            surface = Direction.DOWN;
            velocity = Vec3.ZERO;
            settleOnGround(travel.length());
            return;
        }
        heading = transport(heading, along, from);
        locked = transport(forward, along, from);
        lockedLook = look;
        travel = transport(travel, along, from);
        surface = corner;
        velocity = travel.add(along.scale(PRESS));
    }

    private double pressSpeed(double gap) {
        return Math.min(MAX_PRESS, Math.max(PRESS, gap * PRESS_RESPONSE));
    }

    private Vec3 unwedge(Vec3 wish, Vec3 out) {
        AABB box = owner.getBoundingBox().deflate(FLUSH);
        Vec3 side = wish.cross(out);
        Vec3 ahead = wish.scale(WEDGE_REACH);
        for (Vec3 way : new Vec3[]{out, side, side.reverse(), out.reverse()}) {
            Vec3 nudge = way.scale(WEDGE_NUDGE);
            if (owner.level().noBlockCollision(owner, box.move(nudge)) && owner.level().noBlockCollision(owner, box.move(nudge).move(ahead))) return nudge;
        }
        return null;
    }

    private double clearHeight(Vec3 wish, double speed, Vec3 out, double gap) {
        AABB box = owner.getBoundingBox().deflate(FLUSH);
        Vec3 ahead = wish.scale(speed + STEP_LOOKAHEAD);
        for (double h = -gap; h < 0; h += STEP_SAMPLE) {
            if (owner.level().noBlockCollision(owner, box.move(out.scale(h)).move(ahead))) return h;
        }
        for (double h = 0; h <= STEP_LIFT; h += STEP_SAMPLE) {
            AABB raised = box.move(out.scale(h));
            if (h > 0 && !owner.level().noBlockCollision(owner, raised)) return Double.NaN;
            if (owner.level().noBlockCollision(owner, raised.move(ahead))) return h;
        }
        return Double.NaN;
    }

    private double gapTo(Direction d) {
        return gapAfter(Vec3.ZERO, d);
    }

    private double gapAfter(Vec3 offset, Direction d) {
        double x = d.getAxis() == Direction.Axis.X ? 0 : EDGE_INSET;
        double y = d.getAxis() == Direction.Axis.Y ? 0 : EDGE_INSET;
        double z = d.getAxis() == Direction.Axis.Z ? 0 : EDGE_INSET;
        AABB box = owner.getBoundingBox().move(offset).deflate(x, y, z);
        double gap = Entity.collideBoundingBox(owner, unit(d).scale(FOLLOW_DEPTH), box, owner.level(), List.of()).length();
        return gap >= FOLLOW_DEPTH - 1.0E-3 ? -1 : gap;
    }

    private void beginWrap(Direction along, Vec3 forward, Vec3 look) {
        lockedLook = look;
        wrapFrom = surface;
        wrapAlong = along;
        wrapTurned = false;
        wrapTicks = 0;
        wrapLast = null;
        wrapStalled = 0;
        locked = forward;
        mode = WRAP;
    }

    private void tickWrap(Input in) {
        AABB box = owner.getBoundingBox();
        Vec3 from = unit(wrapFrom);
        Vec3 along = unit(wrapAlong);
        double speed = Mth.clamp(travel.length(), WRAP_MIN_SPEED, WRAP_MAX_SPEED);

        wrapStalled = wrapLast != null && wrapLast.distanceToSqr(owner.position()) < WRAP_STALL_SQR ? wrapStalled + 1 : 0;
        wrapLast = owner.position();
        if (wrapTurned && wrapStalled >= WRAP_STALL_TICKS && wrapTicks <= WRAP_TIMEOUT) {
            Vec3 nudge = unwedge(from, unit(surface).reverse());
            if (nudge != null) {
                wrapTicks++;
                wrapStalled = 0;
                velocity = nudge;
                return;
            }
        }
        if (++wrapTicks > WRAP_TIMEOUT || wrapStalled >= WRAP_STALL_TICKS) {
            if (!reattach()) leave(Vec3.ZERO, REGRIP_WALL_TICKS);
            return;
        }

        if (!wrapTurned) {
            if (!owner.level().noBlockCollision(owner, box.move(from.scale(WRAP_CLEARANCE)))) {
                if (touches(box, wrapAlong, EDGE_INSET)) {
                    surface = wrapFrom;
                    mode = CLING;
                    travel = Vec3.ZERO;
                    enterCorner(wrapAlong, locked, lockedLook);
                    return;
                }
                velocity = along.scale(Math.min(speed, WRAP_MIN_SPEED));
                return;
            }
            heading = transport(heading, along, from);
            locked = transport(locked, along, from);
            surface = wrapAlong.getOpposite();
            wrapStart = owner.position();
            wrapTurned = true;
        }

        double advanced = owner.position().subtract(wrapStart).dot(from);
        double extent = wrapFrom.getAxis() == Direction.Axis.Y ? owner.getBbHeight() : owner.getBbWidth();
        boolean blocked = advanced > WRAP_PRESS_AFTER && touches(box, wrapFrom, EDGE_INSET);
        if ((advanced >= extent * 0.5 || blocked) && gapTo(surface) >= 0) {
            if (surface == Direction.DOWN) {
                settleOnGround(speed);
                return;
            }
            mode = CLING;
            travel = from.scale(speed);
            velocity = travel.add(unit(surface).scale(PRESS));
            return;
        }
        if (advanced > extent + EDGE_INSET && reattach()) return;
        velocity = from.scale(blocked ? 0 : speed);
        if (advanced >= WRAP_PRESS_AFTER) velocity = velocity.add(unit(surface).scale(CONTACT_DEPTH));
    }

    private void tickLeap(Input in) {
        airTicks++;
        approach = velocity.horizontalDistance();
        Vec3 before = velocity;
        Vec3 actual = owner.getDeltaMovement();
        if (owner.horizontalCollision) {
            velocity = new Vec3(Math.abs(actual.x) < 1.0E-4 ? 0 : velocity.x, velocity.y, Math.abs(actual.z) < 1.0E-4 ? 0 : velocity.z);
        }
        if (owner.verticalCollision) velocity = new Vec3(velocity.x, Math.min(0, velocity.y), velocity.z);

        if (owner.onGround() && airTicks > 1) {
            land();
            return;
        }
        if (airTicks > 1 && gripFromAir(in, before)) return;

        double vx = velocity.x * AIR_DRAG;
        double vz = velocity.z * AIR_DRAG;
        Vec3 wish = flatWish(in);
        if (wish.lengthSqr() > 0 && (vx * wish.x + vz * wish.z) < AIR_STEER_SPEED) {
            vx += wish.x * AIR_STEER;
            vz += wish.z * AIR_STEER;
        }
        velocity = new Vec3(vx, Math.max(AIR_TERMINAL, (velocity.y - AIR_GRAVITY) * AIR_VERTICAL_DRAG), vz);
        float yaw = in.forward() > 0 && velocity.horizontalDistanceSqr() > 0.01 ? yawOf(velocity) : in.yaw();
        owner.faceBodyYaw(Mth.approachDegrees(owner.getYRot(), yaw, AIR_TURN));
    }

    private void tickGlide(Input in) {
        approach = owner.getDeltaMovement().horizontalDistance();
        gripFromAir(in, owner.getDeltaMovement());
    }

    private boolean gripFromAir(Input in, Vec3 motion) {
        if (in.forward() < 0) return false;
        AABB box = owner.getBoundingBox();
        Vec3 look = Vec3.directionFromRotation(in.pitch(), in.yaw());

        if (ignored != Direction.UP && in.pitch() < CEILING_GRIP_PITCH && motion.y > -0.02 && touches(box, Direction.UP, AIR_CONTACT_DEPTH)) {
            grip(Direction.UP, look, in.yaw());
            return true;
        }

        Vec3 flat = new Vec3(motion.x, 0, motion.z);
        Direction wall = flat.lengthSqr() > 1.0E-3 ? wallAlong(flat.normalize(), 0.35, AIR_CONTACT_DEPTH) : null;
        if (wall == null) wall = wallAlong(flatWish(in), CORNER_ALIGNMENT, AIR_CONTACT_DEPTH);
        if (wall == null || wall == ignored) return false;
        grip(wall, look, in.yaw());
        return true;
    }

    private void grip(Direction into, Vec3 look, float yaw) {
        surface = into;
        Vec3 natural = naturalForward(look, yaw);
        heading = into == Direction.UP ? flatLook(yaw) : natural != null ? natural : UP;
        locked = null;
        travel = heading.scale(Math.min(approach, owner.clingSpeed(true)));
        surgeTicks = 0;
        velocity = unit(into).scale(PRESS);
        mode = CLING;
        event = EVENT_GRIP;
    }

    private void leapFromGround(Input in) {
        Vec3 wish = flatWish(in);
        double push = wish.lengthSqr() == 0 ? 0 : in.running() ? LEAP_RUN_FORWARD : LEAP_WALK_FORWARD;
        velocity = new Vec3(wish.x * push, LEAP_LIFT, wish.z * push);
        airTicks = 0;
        leapCooldown = LEAP_COOLDOWN;
        mode = LEAP;
        event = EVENT_LEAP;
    }

    private void launch(Vec3 look, Vec3 forward) {
        Vec3 into = unit(surface);
        event = EVENT_LEAP;
        if (surface != Direction.UP && look.dot(into) > SURGE_LOOK) {
            surgeTicks = SURGE_TICKS;
            surge = forward;
            return;
        }
        boolean ceiling = surface == Direction.UP;
        Vec3 out = into.reverse();
        double clearance = look.dot(out);
        double wanted = ceiling ? CEILING_LAUNCH_CLEARANCE : WALL_LAUNCH_CLEARANCE;
        Vec3 direction = clearance < wanted ? look.add(out.scale(wanted - clearance)).normalize() : look;
        leave(direction.scale(ceiling ? CEILING_LAUNCH_SPEED : WALL_LAUNCH_SPEED).add(0, ceiling ? 0 : WALL_LAUNCH_LIFT, 0),
                ceiling ? REGRIP_CEILING_TICKS : REGRIP_WALL_TICKS);
    }

    private void leave(Vec3 speed, int ticks) {
        ignored = ticks > 0 ? surface : null;
        ignoredTicks = ticks;
        surface = Direction.DOWN;
        locked = null;
        velocity = speed;
        airTicks = 0;
        mode = LEAP;
    }

    private void land() {
        if (airTicks > 6) event = EVENT_LAND;
        owner.carryClingSpeed((float) Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z));
        mode = FREE;
        surface = Direction.DOWN;
        airTicks = 0;
        leapCooldown = LEAP_COOLDOWN;
        wasGrounded = true;
    }

    private boolean consumeJump(boolean allowed) {
        if (!allowed || jumpBuffer == 0) return false;
        jumpBuffer = 0;
        return true;
    }

    private Vec3 naturalForward(Vec3 look, float yaw) {
        if (surface == Direction.UP) return flatLook(yaw);
        Vec3 into = unit(surface);
        Vec3 side = UP.cross(into.reverse());
        double climb = climbIntent(look, surface);
        double lateral = look.dot(side);
        if (climb * climb + lateral * lateral < LOOK_DEAD_ZONE_SQR) return null;
        return UP.scale(climb).add(side.scale(lateral)).normalize();
    }

    private Vec3 rightOf(Vec3 forward) {
        return surface == Direction.UP ? forward.cross(UP) : forward.cross(unit(surface).reverse());
    }

    private Direction cornerAlong(Vec3 wish) {
        AABB box = owner.getBoundingBox();
        Direction best = null;
        double strongest = CORNER_ALIGNMENT;
        for (Direction d : Direction.values()) {
            double alignment = unit(d).dot(wish);
            if (d.getAxis() == surface.getAxis() || alignment <= strongest || !touches(box, d, EDGE_INSET)) continue;
            strongest = alignment;
            best = d;
        }
        return best;
    }

    private Direction wallAlong(Vec3 direction, double alignment, double depth) {
        AABB box = owner.getBoundingBox();
        Direction best = null;
        double strongest = alignment;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            double value = unit(d).dot(direction);
            if (value < strongest || !touches(box, d, depth)) continue;
            strongest = value;
            best = d;
        }
        return best;
    }

    private boolean touches(AABB box, Direction d, double depth) {
        double x = d.getAxis() == Direction.Axis.X ? 0 : EDGE_INSET;
        double y = d.getAxis() == Direction.Axis.Y ? 0 : EDGE_INSET;
        double z = d.getAxis() == Direction.Axis.Z ? 0 : EDGE_INSET;
        AABB inner = box.deflate(x, y, z);
        AABB slab = switch (d) {
            case EAST -> new AABB(inner.maxX, inner.minY, inner.minZ, inner.maxX + depth, inner.maxY, inner.maxZ);
            case WEST -> new AABB(inner.minX - depth, inner.minY, inner.minZ, inner.minX, inner.maxY, inner.maxZ);
            case SOUTH -> new AABB(inner.minX, inner.minY, inner.maxZ, inner.maxX, inner.maxY, inner.maxZ + depth);
            case NORTH -> new AABB(inner.minX, inner.minY, inner.minZ - depth, inner.maxX, inner.maxY, inner.minZ);
            case UP -> new AABB(inner.minX, inner.maxY, inner.minZ, inner.maxX, inner.maxY + depth, inner.maxZ);
            default -> new AABB(inner.minX, inner.minY - depth, inner.minZ, inner.maxX, inner.minY, inner.maxZ);
        };
        return !owner.level().noBlockCollision(owner, slab);
    }

    private static AABB raised(AABB box) {
        return new AABB(box.minX, Math.min(box.minY + STEP_HEIGHT, box.maxY - 0.2), box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    private static double climbIntent(Vec3 look, Direction wall) {
        return Math.max(0, look.dot(unit(wall))) + look.y;
    }

    private static Vec3 flatLook(float yaw) {
        return Vec3.directionFromRotation(0f, yaw);
    }

    private static Vec3 flatWish(Input in) {
        if (in.forward() == 0 && in.strafe() == 0) return Vec3.ZERO;
        Vec3 forward = flatLook(in.yaw());
        Vec3 right = forward.cross(UP);
        return forward.scale(in.forward()).add(right.scale(-in.strafe())).normalize();
    }

    private static Vec3 unit(Direction d) {
        return new Vec3(d.getStepX(), d.getStepY(), d.getStepZ());
    }

    private static Direction dominant(Vec3 v) {
        return Direction.getNearest(v.x, v.y, v.z);
    }

    private static Vec3 transport(Vec3 v, Vec3 along, Vec3 becomes) {
        Vec3 axis = along.cross(becomes);
        return becomes.scale(v.dot(along)).subtract(along.scale(v.dot(becomes))).add(axis.scale(v.dot(axis)));
    }

    private static Vec3 turnToward(Vec3 from, Vec3 to, Vec3 normal, float degrees) {
        double angle = Math.atan2(from.cross(to).dot(normal), from.dot(to));
        double limit = degrees * Mth.DEG_TO_RAD;
        if (Math.abs(angle) <= limit) return to;
        double step = Math.signum(angle) * limit;
        return from.scale(Math.cos(step)).add(normal.cross(from).scale(Math.sin(step))).normalize();
    }

    private static float yawOf(Vec3 v) {
        return (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90f;
    }

    public float bodyYaw() {
        if (surface.getAxis() == Direction.Axis.Y) return yawOf(heading);
        return yawOf(unit(surface).scale(heading.y).add(heading.x, 0, heading.z));
    }

    public Quaternionf orientation() {
        return orientation(unit(surface).reverse(), heading);
    }

    public static Quaternionf orientation(Vec3 normal, Vec3 heading) {
        Vector3f y = normal.toVector3f();
        Vector3f z = heading.toVector3f();
        Vector3f x = new Vector3f(y).cross(z).normalize();
        return new Matrix3f(x, y, new Vector3f(x).cross(y)).getNormalizedRotation(new Quaternionf());
    }

    private void sync() {
        boolean surfaced = isSurfaced(mode);
        Quaternionf orientation = surfaced ? orientation() : new Quaternionf();
        boolean turned = surfaced && Math.abs(orientation.dot(sentOrientation)) < Math.cos(SYNC_STEP * 0.5);
        if (mode == sentMode && event == EVENT_NONE && !turned) return;
        sentMode = mode;
        sentOrientation.set(orientation);
        owner.publishCling(mode, orientation, event);
        event = EVENT_NONE;
    }
}
