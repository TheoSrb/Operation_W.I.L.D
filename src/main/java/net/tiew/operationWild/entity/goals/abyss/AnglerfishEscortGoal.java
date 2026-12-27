package net.tiew.operationWild.entity.goals.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity;

import java.util.EnumSet;

public class AnglerfishEscortGoal extends Goal {

    private static final double SIDE_GAP = 1.3;
    private static final double FORWARD_GAP = 0.55;
    private static final double RISE = -0.15;
    private static final double BOB = 0.12;
    private static final double SURFACE_MARGIN = 0.5;
    private static final double PULL = 0.16;
    private static final double RESPONSE = 0.3;
    private static final double MAX_SPEED = 1.4;
    private static final double RUSH_SPEED = 0.16;
    private static final double TURN_SPEED = 0.06;
    private static final double DETOUR_DISTANCE = 5.0;
    private static final double RECALL_DISTANCE = 18.0;
    private static final double NAVIGATION_SPEED = 3.0;

    private final AnglerfishEntity fish;
    private Vec3 lastAnchor;
    private double side = 1.0;
    private int detourTicks;

    public AnglerfishEscortGoal(AnglerfishEntity fish) {
        this.fish = fish;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.fish.escortedInWater() != null && this.fish.getTarget() == null && this.fish.isInWater();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.lastAnchor = null;
        this.detourTicks = 0;
        this.fish.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.fish.setRushing(false);
        this.fish.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity owner = this.fish.escortedInWater();
        if (owner == null) return;
        Entity carrier = owner.getRootVehicle();
        Vec3 anchor = carrier.position();
        Vec3 drift = this.lastAnchor == null ? Vec3.ZERO : anchor.subtract(this.lastAnchor);
        if (drift.lengthSqr() > MAX_SPEED * MAX_SPEED * 4.0) drift = Vec3.ZERO;
        this.lastAnchor = anchor;

        double distance = this.fish.distanceTo(owner);
        boolean sees = this.fish.getSensing().hasLineOfSight(owner);
        if (distance > RECALL_DISTANCE && !sees && owner == this.fish.getOwner()) {
            this.fish.tryToTeleportToOwner();
            this.fish.getNavigation().stop();
            return;
        }
        if (distance > DETOUR_DISTANCE && !sees) this.detourTicks = 20;
        if (this.detourTicks > 0 && !(sees && distance < DETOUR_DISTANCE)) {
            this.detourTicks--;
            this.fish.setRushing(true);
            if (this.fish.getNavigation().isDone() || this.fish.tickCount % 10 == 0) this.fish.getNavigation().moveTo(carrier, NAVIGATION_SPEED);
            return;
        }
        this.detourTicks = 0;
        if (!this.fish.getNavigation().isDone()) this.fish.getNavigation().stop();

        Vec3 toStation = station(owner, carrier).subtract(this.fish.position());
        Vec3 wanted = drift.add(toStation.scale(PULL));
        double speed = wanted.length();
        if (speed > MAX_SPEED) wanted = wanted.scale(MAX_SPEED / speed);
        Vec3 velocity = this.fish.getDeltaMovement().lerp(wanted, RESPONSE);
        this.fish.setDeltaMovement(velocity);
        this.fish.setRushing(velocity.length() > RUSH_SPEED);

        Vec3 heading = velocity.horizontalDistance() > TURN_SPEED ? velocity : Vec3.directionFromRotation(0f, owner.getYHeadRot());
        this.fish.turnTowards(new Vec3(heading.x, 0.0, heading.z));
    }

    private Vec3 station(LivingEntity owner, Entity carrier) {
        Vec3 first = stationAt(owner, carrier, this.side);
        if (isReachable(owner, first)) return first;
        Vec3 other = stationAt(owner, carrier, -this.side);
        if (isReachable(owner, other)) {
            this.side = -this.side;
            return other;
        }
        return owner.getEyePosition().subtract(Vec3.directionFromRotation(0f, owner.getYRot())).add(0.0, -this.fish.getBbHeight() * 0.5, 0.0);
    }

    private Vec3 stationAt(LivingEntity owner, Entity carrier, double side) {
        double yaw = owner.getYRot() * Mth.DEG_TO_RAD;
        double hull = carrier == owner ? 0.0 : carrier.getBbWidth() * 0.5;
        double lateral = (SIDE_GAP + hull) * side;
        double forward = FORWARD_GAP + hull * 0.5;
        double x = -Math.cos(yaw) * lateral - Math.sin(yaw) * forward;
        double z = -Math.sin(yaw) * lateral + Math.cos(yaw) * forward;
        double y = owner.getEyeY() - this.fish.getBbHeight() * 0.5 + RISE + Math.sin(this.fish.tickCount * 0.08) * BOB;
        Vec3 station = new Vec3(owner.getX() + x, y, owner.getZ() + z);
        while (station.y > owner.getY() - 2.0 && !isWater(station.add(0.0, this.fish.getBbHeight() + SURFACE_MARGIN, 0.0))) station = station.add(0.0, -0.5, 0.0);
        return station;
    }

    private boolean isReachable(LivingEntity owner, Vec3 station) {
        Vec3 center = station.add(0.0, this.fish.getBbHeight() * 0.5, 0.0);
        if (!isWater(center)) return false;
        return this.fish.level().clip(new ClipContext(owner.getEyePosition(), center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner)).getType() == HitResult.Type.MISS;
    }

    private boolean isWater(Vec3 point) {
        return this.fish.level().getFluidState(BlockPos.containing(point)).is(FluidTags.WATER);
    }
}
