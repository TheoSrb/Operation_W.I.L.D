package net.tiew.operationWild.entity.goals.porcupine;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class PorcupineEscortGoal extends Goal {

    private static final double SIDE_GAP = 0.95;
    private static final double BACK_GAP = 0.45;
    private static final double START_GAP = 0.9;
    private static final double ARRIVED_GAP = 0.3;
    private static final double DIRECT_GAP = 4.0;
    private static final double LINE_STEP = 0.4;
    private static final double STILL_SPEED = 0.03;
    private static final double CATCH_UP = 0.14;
    private static final double MIN_SPEED = 0.05;
    private static final double MAX_SPEED = 0.55;
    private static final double RUN_SPEED = 0.14;
    private static final double WALK_SPEED = 0.1;
    private static final double GROUND_DRAG = 0.4633;
    private static final double MAX_ANCHOR_STEP = 2.0;
    private static final double RECALL_DISTANCE = 16.0;
    private static final double LOST_DISTANCE = 7.0;
    private static final int LOST_TICKS = 60;
    private static final int RECALL_TRIES = 16;
    private static final int RECALL_INTERVAL = 10;
    private static final int PATH_INTERVAL = 5;
    private static final int[] FLOOR_OFFSETS = {0, -1, 1, -2};

    private final PorcupineEntity porcupine;
    private Vec3 lastAnchor;
    private Vec3 heading = Vec3.ZERO;
    private double ownerSpeed;
    private double side = 1.0;
    private boolean moving;
    private int lostTicks;
    private float oldWaterCost;

    public PorcupineEscortGoal(PorcupineEntity porcupine) {
        this.porcupine = porcupine;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.porcupine.escorted() != null && this.porcupine.getTarget() == null && !this.porcupine.isSedatedFleeing();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        Player owner = this.porcupine.escorted();
        this.lastAnchor = null;
        this.heading = owner == null ? Vec3.ZERO : Vec3.directionFromRotation(0f, owner.getYRot());
        this.ownerSpeed = 0.0;
        this.moving = false;
        this.lostTicks = 0;
        this.oldWaterCost = this.porcupine.getPathfindingMalus(PathType.WATER);
        this.porcupine.setPathfindingMalus(PathType.WATER, 0.0F);
        this.porcupine.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.porcupine.setPathfindingMalus(PathType.WATER, this.oldWaterCost);
        halt();
    }

    @Override
    public void tick() {
        Player owner = this.porcupine.escorted();
        if (owner == null) return;
        Entity carrier = owner.getRootVehicle();
        trackCarrier(carrier);
        this.porcupine.getLookControl().setLookAt(owner, 10.0F, (float) this.porcupine.getMaxHeadXRot());

        double distance = this.porcupine.distanceTo(carrier);
        this.lostTicks = distance > LOST_DISTANCE && !this.porcupine.getSensing().hasLineOfSight(owner) ? this.lostTicks + 1 : 0;
        if (distance > RECALL_DISTANCE || this.lostTicks > LOST_TICKS) {
            if (this.porcupine.tickCount % RECALL_INTERVAL == 0 && recallBeside(carrier)) return;
        }

        Vec3 station = station(carrier);
        Vec3 goal = station != null ? station : carrier.position();
        double gap = goal.subtract(this.porcupine.position()).horizontalDistance();
        if (station == null) gap = Math.max(0.0, gap - SIDE_GAP - carrier.getBbWidth() * 0.5);

        if (!this.moving && gap > START_GAP) this.moving = true;
        if (this.moving && gap < ARRIVED_GAP && this.ownerSpeed < STILL_SPEED) halt();
        if (!this.moving) return;

        double speed = Mth.clamp(this.ownerSpeed + gap * CATCH_UP, MIN_SPEED, MAX_SPEED);
        this.porcupine.setRunning(speed > (this.porcupine.isRunning() ? WALK_SPEED : RUN_SPEED));
        double modifier = speedModifier(speed);

        if (station != null && gap < DIRECT_GAP && isClearLine(station)) {
            this.porcupine.getNavigation().stop();
            this.porcupine.getMoveControl().setWantedPosition(station.x, station.y, station.z, modifier);
            return;
        }
        if (this.porcupine.getNavigation().isDone() || this.porcupine.tickCount % PATH_INTERVAL == 0) {
            boolean found = station != null && this.porcupine.getNavigation().moveTo(station.x, station.y, station.z, 0, modifier);
            if (!found) this.porcupine.getNavigation().moveTo(carrier, modifier);
        }
        this.porcupine.getNavigation().setSpeedModifier(modifier);
    }

    private void halt() {
        this.moving = false;
        this.porcupine.setRunning(false);
        this.porcupine.getNavigation().stop();
        this.porcupine.getMoveControl().setWantedPosition(this.porcupine.getX(), this.porcupine.getY(), this.porcupine.getZ(), 0.0);
    }

    private void trackCarrier(Entity carrier) {
        Vec3 anchor = carrier.position();
        Vec3 step = this.lastAnchor == null ? Vec3.ZERO : anchor.subtract(this.lastAnchor).multiply(1.0, 0.0, 1.0);
        if (step.length() > MAX_ANCHOR_STEP) step = Vec3.ZERO;
        this.lastAnchor = anchor;
        this.ownerSpeed = Mth.lerp(0.3, this.ownerSpeed, step.length());
        if (this.ownerSpeed < STILL_SPEED || step.length() < STILL_SPEED) return;

        Vec3 turned = this.heading.lerp(step.normalize(), 0.2);
        this.heading = turned.lengthSqr() < 1.0E-3 ? step.normalize() : turned.normalize();
    }

    private double speedModifier(double blocksPerTick) {
        double thrust = this.porcupine.getSpeed() * this.porcupine.getAttributeValue(Attributes.MOVEMENT_SPEED);
        return thrust <= 0.0 ? 1.0 : blocksPerTick * GROUND_DRAG / thrust;
    }

    private @Nullable Vec3 station(Entity carrier) {
        Vec3 first = stationAt(carrier, this.side);
        if (first != null) return first;
        Vec3 other = stationAt(carrier, -this.side);
        if (other != null) this.side = -this.side;
        return other;
    }

    private @Nullable Vec3 stationAt(Entity carrier, double side) {
        double hull = carrier instanceof Player ? 0.0 : carrier.getBbWidth() * 0.5;
        double lateral = (SIDE_GAP + hull) * side;
        double x = carrier.getX() - this.heading.z * lateral - this.heading.x * BACK_GAP;
        double z = carrier.getZ() + this.heading.x * lateral - this.heading.z * BACK_GAP;
        int floor = Mth.floor(carrier.getY() + 0.01);
        for (int offset : FLOOR_OFFSETS) {
            if (isWalkable(BlockPos.containing(x, floor + offset, z))) return new Vec3(x, floor + offset, z);
        }
        return null;
    }

    private boolean isWalkable(BlockPos pos) {
        PathType type = WalkNodeEvaluator.getPathTypeStatic(this.porcupine, pos);
        return type != PathType.OPEN && type != PathType.BLOCKED && this.porcupine.getPathfindingMalus(type) >= 0.0F;
    }

    private boolean isClearLine(Vec3 station) {
        Vec3 from = this.porcupine.position();
        Vec3 path = station.subtract(from);
        int samples = Mth.ceil(path.horizontalDistance() / LINE_STEP);
        for (int i = 1; i <= samples; i++) {
            Vec3 point = from.add(path.scale((double) i / samples));
            BlockPos pos = BlockPos.containing(point.x, point.y + 0.2, point.z);
            if (!isWalkable(pos) && !isWalkable(pos.above()) && !isWalkable(pos.below())) return false;
        }
        return true;
    }

    private boolean recallBeside(Entity carrier) {
        BlockPos around = carrier.blockPosition();
        for (int i = 0; i < RECALL_TRIES; i++) {
            int dx = this.porcupine.getRandom().nextInt(7) - 3;
            int dz = this.porcupine.getRandom().nextInt(7) - 3;
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2) continue;
            BlockPos pos = around.offset(dx, this.porcupine.getRandom().nextInt(3) - 1, dz);
            if (WalkNodeEvaluator.getPathTypeStatic(this.porcupine, pos) != PathType.WALKABLE) continue;
            if (!this.porcupine.level().noCollision(this.porcupine, this.porcupine.getBoundingBox().move(pos.subtract(this.porcupine.blockPosition())))) continue;

            this.porcupine.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, this.porcupine.getYRot(), this.porcupine.getXRot());
            this.porcupine.getNavigation().stop();
            this.lostTicks = 0;
            return true;
        }
        return false;
    }
}
