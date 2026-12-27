package net.tiew.operationWild.entity.goals.colossal_squid;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.misc.SubmarineDecoyEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

public class ColossalSquidSubmarineAmbushGoal extends Goal {

    private static final int SCAN_INTERVAL = 20;
    private static final int ESCAPE_SCAN_INTERVAL = 5;
    private static final int FLOOR_SCAN = 48;
    private static final double FLOOR_MARGIN = 3.0;
    private static final int SURFACE_MARGIN = 4;
    private static final double DEPTH_MARGIN = 3.0;
    private static final double LUNGE_SPEED = 3.0;
    private static final double CHARGE_SPEED = 0.43;
    private static final double CHARGE_RESPONSE = 0.35;
    private static final double CHARGE_BRAKE_RADIUS = 4.0;
    private static final float CHARGE_TURN = 14f;
    private static final double DRAG_RESPONSE = 0.06;
    private static final double DRAG_MAX_SPEED = 0.16;
    private static final double DRAG_SMOOTHING = 0.2;
    private static final double CARRY_SPEED = 0.42;
    private static final double CARRY_RAMP_TICKS = 14.0;
    private static final double CARRY_FINALE_PACE = 0.55;
    private static final float CARRY_TURN = 4f;
    private static final int ROUTE_INTERVAL = 5;
    private static final double ROUTE_STEP = 2.0;
    private static final double ROUTE_LENGTH = 40.0;
    private static final double ROUTE_ALERT = 8.0;
    static final float[] ROUTE_OFFSETS = {0f, 30f, -30f, 60f, -60f, 90f, -90f, 130f, -130f, 180f};

    private final ColossalSquidEntity squid;
    @Nullable
    private Submarine prey;
    private int scanCooldown;
    private double diveY;
    private double clearance;
    private float escapeYaw;
    private int routeCooldown;
    private boolean routePlanned;

    public ColossalSquidSubmarineAmbushGoal(ColossalSquidEntity squid) {
        this.squid = squid;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.scanCooldown > 0) return false;
        this.scanCooldown = SCAN_INTERVAL;
        if (!this.squid.canHuntSubmarine() || seesDecoy()) return false;
        this.prey = findPrey();
        return this.prey != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.squid.getSubmarinePhase() != ColossalSquidEntity.SUBMARINE_NONE;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.diveY = this.squid.getY();
        if (this.prey != null) this.squid.beginSubmarineHunt(this.prey);
    }

    @Override
    public void stop() {
        if (this.squid.getSubmarinePhase() != ColossalSquidEntity.SUBMARINE_NONE) {
            this.squid.endSubmarineAssault(OWAttacksConstants.ColossalSquid.SUBMARINE_COOLDOWN_TICKS);
        }
        this.prey = null;
    }

    @Override
    public void tick() {
        Submarine submarine = this.squid.getHuntedSubmarine();
        if (submarine == null) return;
        switch (this.squid.getSubmarinePhase()) {
            case ColossalSquidEntity.SUBMARINE_LUNGE -> {
                if (!hasLostTrack(submarine)) lunge(submarine);
            }
            case ColossalSquidEntity.SUBMARINE_SEIZE, ColossalSquidEntity.SUBMARINE_SHAKE, ColossalSquidEntity.SUBMARINE_FINALE -> drag(submarine);
            default -> { }
        }
    }

    private boolean hasLostTrack(Submarine submarine) {
        if (this.squid.tickCount % ESCAPE_SCAN_INTERVAL != 0) return false;
        if (submarine.isInWater() && !submarine.isPassenger() && !submarine.isHiddenFrom(this.squid) && !seesDecoy()) return false;
        this.squid.abandonSubmarineHunt();
        return true;
    }

    private void lunge(Submarine submarine) {
        this.squid.getLookControl().setLookAt(submarine, 30f, 30f);
        if (this.squid.distanceTo(submarine) <= OWAttacksConstants.ColossalSquid.SUBMARINE_TURN_RANGE * this.squid.getScale()) this.squid.requestCombatFacing();
        Vec3 aim = submarine.getBoundingBox().getCenter();
        this.squid.getMoveControl().setWantedPosition(aim.x, aim.y, aim.z, LUNGE_SPEED);
        charge(submarine, aim);
        if (!this.squid.readyToSeizeSubmarine()) return;
        this.squid.seizeSubmarine();
        this.routePlanned = false;
        planRoute(submarine);
        double deepest = this.squid.level().getSeaLevel() - submarine.getMaxDepth() + DEPTH_MARGIN + submarine.getPilotEyeHeight();
        double dive = Math.max(deepest, this.squid.getY() - OWAttacksConstants.ColossalSquid.SUBMARINE_DIVE_STEP);
        this.diveY = Math.max(this.clearance, Math.min(this.squid.getY(), dive));
    }

    private void charge(Submarine submarine, Vec3 aim) {
        Vec3 path = aim.subtract(this.squid.position());
        double contact = submarine.getBbWidth() * 0.5 + this.squid.getBbWidth() * 0.5;
        double speed = CHARGE_SPEED * Mth.clamp((path.length() - contact) / CHARGE_BRAKE_RADIUS, 0.0, 1.0);
        Vec3 motion = this.squid.getDeltaMovement();
        this.squid.setDeltaMovement(motion.add(path.normalize().scale(speed).subtract(motion).scale(CHARGE_RESPONSE)));
        if (path.horizontalDistanceSqr() < 1.0) return;
        float wanted = (float) (Mth.atan2(path.z, path.x) * Mth.RAD_TO_DEG) - 90f;
        this.squid.setYRot(Mth.approachDegrees(this.squid.getYRot(), wanted, CHARGE_TURN));
        this.squid.yBodyRot = this.squid.getYRot();
    }

    private void drag(Submarine submarine) {
        this.squid.getMoveControl().setWantedPosition(this.squid.getX(), this.squid.getY(), this.squid.getZ(), 0.0);
        boolean carrying = submarine.getVehicle() == this.squid;
        if (carrying && --this.routeCooldown <= 0) planRoute(submarine);
        double gap = Math.max(this.diveY, this.clearance) - this.squid.getY();
        boolean diving = this.squid.getSubmarinePhase() == ColossalSquidEntity.SUBMARINE_SHAKE;
        boolean rising = gap > 0 && this.squid.level().getFluidState(this.squid.blockPosition().above(SURFACE_MARGIN)).is(FluidTags.WATER);
        double sink = diving && gap < 0 || rising ? Mth.clamp(gap * DRAG_RESPONSE, -DRAG_MAX_SPEED, DRAG_MAX_SPEED) : 0.0;
        Vec3 motion = this.squid.getDeltaMovement();
        Vec3 flight = Vec3.ZERO;
        double pace = carrying ? carryPace() : 0.0;
        if (pace > 0.0) {
            this.squid.setYRot(Mth.approachDegrees(this.squid.getYRot(), this.escapeYaw + 180f, CARRY_TURN));
            this.squid.yBodyRot = this.squid.getYRot();
            flight = Vec3.directionFromRotation(0f, this.squid.getYRot() + 180f).scale(CARRY_SPEED * pace);
        }
        this.squid.setDeltaMovement(
                motion.x + (flight.x - motion.x) * DRAG_SMOOTHING,
                motion.y + (sink - motion.y) * DRAG_SMOOTHING,
                motion.z + (flight.z - motion.z) * DRAG_SMOOTHING);
    }

    private double carryPace() {
        int ticks = this.squid.getSubmarinePhaseTicks();
        return switch (this.squid.getSubmarinePhase()) {
            case ColossalSquidEntity.SUBMARINE_SEIZE ->
                    Mth.clamp((ticks - OWAttacksConstants.ColossalSquid.SUBMARINE_SECOND_STRIKE_TICK) / CARRY_RAMP_TICKS, 0.0, 1.0);
            case ColossalSquidEntity.SUBMARINE_SHAKE -> 1.0;
            default -> CARRY_FINALE_PACE;
        };
    }

    private void planRoute(Submarine submarine) {
        this.routeCooldown = ROUTE_INTERVAL;
        this.clearance = Math.max(floorBelow(this.squid.blockPosition()), floorBelow(submarine.blockPosition().above()))
                + FLOOR_MARGIN + submarine.getPilotEyeHeight();
        float away = this.squid.getYRot() + 180f;
        if (this.routePlanned && !this.squid.horizontalCollision && openWater(this.squid, this.escapeYaw, ROUTE_ALERT) >= ROUTE_ALERT) return;
        this.routePlanned = true;
        double best = -1.0;
        for (float offset : ROUTE_OFFSETS) {
            double open = openWater(this.squid, away + offset, ROUTE_LENGTH);
            if (open <= best) continue;
            best = open;
            this.escapeYaw = away + offset;
            if (open >= ROUTE_LENGTH) return;
        }
    }

    static double openWater(ColossalSquidEntity squid, float yaw, double length) {
        Vec3 direction = Vec3.directionFromRotation(0f, yaw);
        AABB body = squid.getBoundingBox().inflate(0.5);
        Vec3 centre = body.getCenter();
        for (double distance = ROUTE_STEP; distance <= length; distance += ROUTE_STEP) {
            Vec3 offset = direction.scale(distance);
            BlockPos at = BlockPos.containing(centre.add(offset));
            if (!squid.level().isLoaded(at) || !squid.level().getFluidState(at).is(FluidTags.WATER)
                    || !squid.level().noBlockCollision(squid, body.move(offset))) return distance - ROUTE_STEP;
        }
        return length;
    }

    private boolean seesDecoy() {
        return SubmarineDecoyEntity.nearest(this.squid, OWAttacksConstants.ColossalSquid.DECOY_LURE_RANGE) != null;
    }

    @Nullable
    private Submarine findPrey() {
        double range = OWAttacksConstants.ColossalSquid.SUBMARINE_DETECT_RANGE * this.squid.getScale();
        return this.squid.level().getEntitiesOfClass(Submarine.class, this.squid.getBoundingBox().inflate(range), submarine -> isPrey(submarine, range))
                .stream()
                .min(Comparator.comparingInt((Submarine submarine) -> submarine.getControllingPassenger() instanceof Player ? 0 : 1)
                        .thenComparingDouble(this.squid::distanceToSqr))
                .orElse(null);
    }

    private boolean isPrey(Submarine submarine, double range) {
        return submarine.isColossalSquidPrey() && submarine.isAlive() && submarine.isInWater() && !submarine.isPassenger()
                && !submarine.isHiddenFrom(this.squid) && this.squid.distanceTo(submarine) <= noticeRange(submarine, range);
    }

    private static double noticeRange(Submarine submarine, double range) {
        boolean discreet = !submarine.isLightOn() || submarine.isLightSilent();
        return discreet ? Math.min(range, OWAttacksConstants.ColossalSquid.SILENT_LIGHT_LURE_RANGE) : range;
    }

    private double floorBelow(BlockPos pos) {
        int floor = pos.getY();
        while (floor > pos.getY() - FLOOR_SCAN && this.squid.level().getFluidState(pos.atY(floor - 1)).is(FluidTags.WATER)) floor--;
        return floor;
    }
}
