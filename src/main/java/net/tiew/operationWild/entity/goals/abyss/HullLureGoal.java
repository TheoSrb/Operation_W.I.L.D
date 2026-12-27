package net.tiew.operationWild.entity.goals.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.aquatic.AbyssPredatorEntity;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.misc.SubmarineDecoyEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

public class HullLureGoal extends Goal {

    public record Senses(double brightRange, double silentRange, double pilotedRange, double engageRange, boolean prefersHulls) {

        public double rangeTo(Submarine submarine) {
            if (submarine.isLightOn()) return (submarine.isLightSilent() ? silentRange : brightRange) * submarine.getLureFactor();
            return submarine.getControllingPassenger() instanceof Player ? pilotedRange : 0.0;
        }

        public double widest() {
            return Math.max(brightRange, silentRange) * MAX_LURE_FACTOR;
        }
    }

    private static final double MAX_LURE_FACTOR = 1.5;
    private static final double KEEP_MARGIN = 1.1;
    private static final int SCAN_INTERVAL = 10;
    private static final int STEER_INTERVAL = 8;
    private static final int GIVE_UP_TICKS = 200;
    private static final int GIVE_UP_COOLDOWN = 200;
    private static final double PROBE_DISTANCE = 12.0;
    private static final double CIRCLE_DISTANCE = 5.0;
    private static final double CIRCLE_STEP = 0.8;
    private static final double APPROACH_SPEED = 2.0;
    private static final double[][] DETOURS = {{0, 0}, {0, 35}, {0, -35}, {45, 0}, {-45, 0}, {0, 70}, {90, 20}, {-90, 20}};

    private final AbyssPredatorEntity fish;
    private final Senses senses;
    @Nullable
    private Entity lure;
    private int scanCooldown;
    private int steerCooldown;
    private int stalledTicks;
    private double closest;
    private double side = 1.0;

    public HullLureGoal(AbyssPredatorEntity fish, Senses senses) {
        this.fish = fish;
        this.senses = senses;
        this.setFlags(EnumSet.of(Flag.MOVE));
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
        if (this.stalledTicks >= GIVE_UP_TICKS || !isCurious()) return false;
        if (this.lure instanceof SubmarineDecoyEntity decoy) return decoy.isLuring();
        return this.lure instanceof Submarine submarine && attracts(submarine, KEEP_MARGIN);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.steerCooldown = 0;
        this.stalledTicks = 0;
        this.closest = this.fish.distanceTo(this.lure);
        this.side = this.fish.getRandom().nextBoolean() ? 1.0 : -1.0;
        this.fish.getNavigation().stop();
        this.fish.setRushing(true);
    }

    @Override
    public void stop() {
        if (this.stalledTicks >= GIVE_UP_TICKS) this.scanCooldown = GIVE_UP_COOLDOWN;
        this.lure = null;
        this.fish.setRushing(false);
        this.fish.getNavigation().stop();
    }

    @Override
    public void tick() {
        double distance = this.fish.distanceTo(this.lure);
        if (this.lure instanceof Submarine submarine && distance <= this.senses.engageRange() + submarine.getBbWidth() * 0.5
                && this.fish.getSensing().hasLineOfSight(submarine)) {
            this.fish.setTarget(submarine);
            return;
        }

        boolean circling = this.lure instanceof SubmarineDecoyEntity && distance <= CIRCLE_DISTANCE * 1.6;
        if (circling || distance < this.closest - 1.0) {
            this.closest = distance;
            this.stalledTicks = 0;
        } else {
            this.stalledTicks++;
        }

        if (--this.steerCooldown > 0) return;
        this.steerCooldown = STEER_INTERVAL;
        Vec3 waypoint = steer(circling ? circlePoint() : this.lure.getBoundingBox().getCenter());
        this.fish.getNavigation().moveTo(waypoint.x, waypoint.y, waypoint.z, APPROACH_SPEED);
    }

    private boolean isCurious() {
        if (this.fish.isTame() || this.fish.isBaby() || this.fish.isKnockedOut() || this.fish.isSedatedFleeing() || !this.fish.isInWater()) return false;
        LivingEntity target = this.fish.getTarget();
        return target == null || this.senses.prefersHulls() && !(target instanceof Submarine) && !(target instanceof Player);
    }

    private boolean attracts(Submarine submarine, double margin) {
        return this.fish.huntsHull(submarine) && this.fish.distanceTo(submarine) <= this.senses.rangeTo(submarine) * margin;
    }

    @Nullable
    private Entity findLure() {
        SubmarineDecoyEntity decoy = SubmarineDecoyEntity.nearest(this.fish, this.senses.brightRange());
        if (decoy != null) return decoy;
        return this.fish.level().getEntitiesOfClass(Submarine.class, this.fish.getBoundingBox().inflate(this.senses.widest()), submarine -> attracts(submarine, 1.0))
                .stream()
                .min(Comparator.comparingDouble(this.fish::distanceToSqr))
                .orElse(null);
    }

    private Vec3 circlePoint() {
        Vec3 center = this.lure.getBoundingBox().getCenter();
        double angle = Mth.atan2(this.fish.getZ() - center.z, this.fish.getX() - center.x) + CIRCLE_STEP * this.side;
        return center.add(Math.cos(angle) * CIRCLE_DISTANCE, 0, Math.sin(angle) * CIRCLE_DISTANCE);
    }

    private Vec3 steer(Vec3 goal) {
        Vec3 from = this.fish.getBoundingBox().getCenter();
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
        if (!this.fish.level().getFluidState(BlockPos.containing(aim)).is(FluidTags.WATER)) return false;
        return this.fish.level().clip(new ClipContext(from, aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.fish)).getType() == HitResult.Type.MISS;
    }
}
