package net.tiew.operationWild.entity.goals.colossal_squid;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.misc.SubmarineDecoyEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

public class ColossalSquidLightLureGoal extends Goal {

    private static final int SCAN_INTERVAL = 10;
    private static final int STEER_INTERVAL = 8;
    private static final int GIVE_UP_TICKS = 200;
    private static final int GIVE_UP_COOLDOWN = 300;
    private static final double KEEP_MARGIN = 1.1;
    private static final double MAX_LURE_FACTOR = 1.5;
    private static final double PROBE_DISTANCE = 12.0;
    private static final double CIRCLE_DISTANCE = 13.0;
    private static final double CIRCLE_STEP = 0.7;
    private static final double APPROACH_SPEED = 2.3;
    private static final double CIRCLE_SPEED = 1.1;
    private static final double[][] DETOURS = {{0, 0}, {0, 35}, {0, -35}, {45, 0}, {-45, 0}, {0, 70}, {90, 20}, {-90, 20}};

    private final ColossalSquidEntity squid;
    @Nullable
    private Entity lure;
    private Vec3 waypoint = Vec3.ZERO;
    private int scanCooldown;
    private int steerCooldown;
    private int stalledTicks;
    private double closest;
    private double side = 1.0;

    public ColossalSquidLightLureGoal(ColossalSquidEntity squid) {
        this.squid = squid;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    public static double lureRange(Submarine submarine) {
        if (!submarine.isLightOn()) return 0.0;
        double range = submarine.isLightSilent() ? OWAttacksConstants.ColossalSquid.SILENT_LIGHT_LURE_RANGE : OWAttacksConstants.ColossalSquid.LIGHT_LURE_RANGE;
        return range * submarine.getLureFactor();
    }

    @Override
    public boolean canUse() {
        if (--this.scanCooldown > 0) return false;
        this.scanCooldown = SCAN_INTERVAL;
        if (!isCurious()) return false;
        this.lure = findLure();
        return this.lure != null;
    }

    @Override
    public boolean canContinueToUse() {
        return isCurious() && this.stalledTicks < GIVE_UP_TICKS && isStillLuring();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private boolean isStillLuring() {
        if (this.lure instanceof SubmarineDecoyEntity decoy) return decoy.isLuring();
        return this.lure instanceof Submarine submarine && attracts(submarine, KEEP_MARGIN);
    }

    private void turnToDecoy() {
        if (this.lure instanceof SubmarineDecoyEntity || this.squid.tickCount % SCAN_INTERVAL != 0) return;
        SubmarineDecoyEntity decoy = findDecoy();
        if (decoy == null) return;
        this.lure = decoy;
        startApproach();
    }

    @Nullable
    private SubmarineDecoyEntity findDecoy() {
        return SubmarineDecoyEntity.nearest(this.squid, OWAttacksConstants.ColossalSquid.DECOY_LURE_RANGE);
    }

    private void startApproach() {
        this.steerCooldown = 0;
        this.stalledTicks = 0;
        this.closest = this.squid.distanceTo(this.lure);
    }

    @Override
    public void start() {
        startApproach();
        this.side = this.squid.getRandom().nextBoolean() ? 1.0 : -1.0;
        this.squid.getNavigation().stop();
    }

    @Override
    public void stop() {
        if (this.stalledTicks >= GIVE_UP_TICKS) this.scanCooldown = GIVE_UP_COOLDOWN;
        this.lure = null;
    }

    @Override
    public void tick() {
        turnToDecoy();
        double distance = this.squid.distanceTo(this.lure);
        boolean circling = distance <= CIRCLE_DISTANCE * 1.5;
        if (circling || distance < this.closest - 1.0) {
            this.closest = distance;
            this.stalledTicks = 0;
        } else {
            this.stalledTicks++;
        }

        if (--this.steerCooldown <= 0) {
            this.steerCooldown = STEER_INTERVAL;
            this.waypoint = steer(circling ? circlePoint() : this.lure.getBoundingBox().getCenter());
        }
        this.squid.getMoveControl().setWantedPosition(this.waypoint.x, this.waypoint.y, this.waypoint.z, circling ? CIRCLE_SPEED : APPROACH_SPEED);
    }

    private boolean isCurious() {
        return this.squid.canHuntSubmarine() && this.squid.getTarget() == null && !this.squid.isCombatFacing()
                && this.squid.getSubmarinePhase() == ColossalSquidEntity.SUBMARINE_NONE;
    }

    private boolean attracts(@Nullable Submarine submarine, double margin) {
        return submarine != null && submarine.isAlive() && submarine.isInWater() && !submarine.isPassenger()
                && this.squid.distanceTo(submarine) <= lureRange(submarine) * margin;
    }

    @Nullable
    private Entity findLure() {
        SubmarineDecoyEntity decoy = findDecoy();
        if (decoy != null) return decoy;
        return this.squid.level().getEntitiesOfClass(Submarine.class,
                        this.squid.getBoundingBox().inflate(OWAttacksConstants.ColossalSquid.LIGHT_LURE_RANGE * MAX_LURE_FACTOR), submarine -> attracts(submarine, 1.0))
                .stream()
                .min(Comparator.comparingDouble(this.squid::distanceToSqr))
                .orElse(null);
    }

    private Vec3 circlePoint() {
        Vec3 center = this.lure.getBoundingBox().getCenter();
        double angle = Mth.atan2(this.squid.getZ() - center.z, this.squid.getX() - center.x) + CIRCLE_STEP * this.side;
        return center.add(Math.cos(angle) * CIRCLE_DISTANCE, 0, Math.sin(angle) * CIRCLE_DISTANCE);
    }

    private Vec3 steer(Vec3 goal) {
        Vec3 from = this.squid.getBoundingBox().getCenter();
        Vec3 path = goal.subtract(from);
        double reach = Math.min(PROBE_DISTANCE, path.length());
        if (reach < 0.5) return goal;
        double yaw = Mth.atan2(path.z, path.x);
        double pitch = Math.atan2(path.y, path.horizontalDistance());
        for (double[] detour : DETOURS) {
            double turnedYaw = yaw + detour[0] * this.side * Mth.DEG_TO_RAD;
            double turnedPitch = Mth.clamp(pitch + detour[1] * Mth.DEG_TO_RAD, -1.5, 1.5);
            Vec3 aim = from.add(new Vec3(Math.cos(turnedYaw) * Math.cos(turnedPitch), Math.sin(turnedPitch), Math.sin(turnedYaw) * Math.cos(turnedPitch)).scale(reach));
            if (isOpenWater(from, aim)) return aim;
        }
        this.side = -this.side;
        return goal;
    }

    private boolean isOpenWater(Vec3 from, Vec3 aim) {
        if (!this.squid.level().getFluidState(BlockPos.containing(aim)).is(FluidTags.WATER)) return false;
        return this.squid.level().clip(new ClipContext(from, aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.squid)).getType() == HitResult.Type.MISS;
    }
}
