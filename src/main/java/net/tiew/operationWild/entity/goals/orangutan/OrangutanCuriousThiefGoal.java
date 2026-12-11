package net.tiew.operationWild.entity.goals.orangutan;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity;

import java.util.EnumSet;

public class OrangutanCuriousThiefGoal extends Goal {

    private static final double NOTICE_RANGE = 14.0;
    private static final double GREET_DISTANCE = 3.2;
    private static final double STEAL_REACH = 1.3;
    private static final double LOSE_INTEREST_DISTANCE = 20.0;
    private static final int FIRST_DELAY_MIN = 400;
    private static final int FIRST_DELAY_MAX = 1600;
    private static final int COOLDOWN_MIN = 2400;
    private static final int COOLDOWN_MAX = 4800;
    private static final int APPROACH_MAX_TICKS = 240;
    private static final int GREET_TICKS = 70;
    private static final int STEAL_MAX_TICKS = 100;
    private static final int RUN_MAX_TICKS = 260;
    private static final int GROUND_FLEE_TICKS = 140;
    private static final int PERCH_MIN_TICKS = 300;
    private static final int PERCH_MAX_TICKS = 600;
    private static final int LANDING_MAX_TICKS = 120;
    private static final int SCRIPTED_MAX_TICKS = 400;
    private static final float STEAL_CHANCE = 0.6f;
    private static final int TREE_SEARCH_RADIUS = 18;
    private static final int TREE_SEARCH_DEPTH = 4;
    private static final int MIN_TRUNK_HEIGHT = 4;
    private static final int MAX_TRUNK_HEIGHT = 32;
    private static final double CLIMB_SPEED = 0.18;
    private static final double DESCEND_SPEED = 0.24;
    private static final double DESCEND_LEAP_HEIGHT = 1.6;
    private static final double GLIDE_SPEED = 0.15;
    private static final double RUN_SPEED = 1.7;
    private static final double STEAL_SPEED = 1.6;

    private enum Phase { APPROACH, GREET, STEAL, RUN_TO_TREE, HUG, CLIMB, TOP, PERCH, DESCEND_TOP, DESCEND, LANDING, GROUND_FLEE }

    private final OrangutanEntity orangutan;
    private Phase phase;
    private Player player;
    private int phaseTicks;
    private int perchTicks;
    private long nextEpisodeTime = -1L;
    private BlockPos trunk;
    private double perchY;
    private Direction face;
    private Vec3 hugPoint;
    private Vec3 perchPoint;

    public OrangutanCuriousThiefGoal(OrangutanEntity orangutan) {
        this.orangutan = orangutan;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        long now = orangutan.level().getGameTime();
        if (nextEpisodeTime < 0) nextEpisodeTime = now + FIRST_DELAY_MIN + orangutan.getRandom().nextInt(FIRST_DELAY_MAX - FIRST_DELAY_MIN);
        if (now < nextEpisodeTime || !isFreeToAct() || !orangutan.onGround() || orangutan.hasMouthItem()) return false;
        Player nearest = orangutan.level().getNearestPlayer(orangutan, NOTICE_RANGE);
        if (nearest == null || nearest.isSpectator() || !nearest.isAlive() || nearest.isPassenger() || !orangutan.hasLineOfSight(nearest)) return false;
        player = nearest;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (phase == null || !orangutan.isAlive() || orangutan.isTame() || orangutan.isKnockedOut() || orangutan.isVehicle()) return false;
        if (phase == Phase.APPROACH || phase == Phase.GREET || phase == Phase.STEAL) {
            return isFreeToAct() && player != null && player.isAlive() && !player.isSpectator()
                    && orangutan.distanceToSqr(player) < LOSE_INTEREST_DISTANCE * LOSE_INTEREST_DISTANCE;
        }
        return true;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        setPhase(Phase.APPROACH);
        orangutan.setSitting(false);
    }

    @Override
    public void stop() {
        orangutan.endWildClimb();
        orangutan.getNavigation().stop();
        orangutan.setGreeting(0);
        phase = null;
        player = null;
        trunk = null;
        nextEpisodeTime = orangutan.level().getGameTime() + COOLDOWN_MIN + orangutan.getRandom().nextInt(COOLDOWN_MAX - COOLDOWN_MIN);
    }

    @Override
    public void tick() {
        if (phase == null) return;
        phaseTicks++;
        switch (phase) {
            case APPROACH -> tickApproach();
            case GREET -> tickGreet();
            case STEAL -> tickSteal();
            case RUN_TO_TREE -> tickRunToTree();
            case HUG -> tickHug();
            case CLIMB -> tickClimb();
            case TOP -> tickTop();
            case PERCH -> tickPerch();
            case DESCEND_TOP -> tickDescendTop();
            case DESCEND -> tickDescend();
            case LANDING -> tickLanding();
            case GROUND_FLEE -> tickGroundFlee();
        }
    }

    private boolean isFreeToAct() {
        return !orangutan.isTame() && !orangutan.isBaby() && orangutan.isAlive() && !orangutan.isNapping() && !orangutan.isSleeping()
                && !orangutan.isKnockedOut() && !orangutan.isSedatedFleeing() && orangutan.getTarget() == null
                && !orangutan.isVehicle() && !orangutan.isPassenger() && !orangutan.isInWater();
    }

    private void setPhase(Phase next) {
        phase = next;
        phaseTicks = 0;
    }

    private void finish() {
        phase = null;
    }

    private double reachTo(Player target) {
        return orangutan.distanceTo(target) - orangutan.getBbWidth() * 0.5 - target.getBbWidth() * 0.5;
    }

    private void tickApproach() {
        orangutan.getLookControl().setLookAt(player, 30f, 30f);
        if (reachTo(player) <= GREET_DISTANCE) {
            orangutan.getNavigation().stop();
            orangutan.setGreeting(GREET_TICKS);
            orangutan.playSound(SoundEvents.PANDA_AMBIENT, 1.2f, 1.25f);
            setPhase(Phase.GREET);
            return;
        }
        if (phaseTicks % 10 == 1) orangutan.getNavigation().moveTo(player, 1.0);
        if (phaseTicks > APPROACH_MAX_TICKS) finish();
    }

    private void tickGreet() {
        orangutan.getNavigation().stop();
        orangutan.getLookControl().setLookAt(player.getX(), player.getEyeY(), player.getZ(), 40f, 40f);
        if (reachTo(player) > GREET_DISTANCE * 2.5) {
            finish();
            return;
        }
        if (phaseTicks < GREET_TICKS) return;
        if (!player.getMainHandItem().isEmpty() && orangutan.getRandom().nextFloat() < STEAL_CHANCE) {
            orangutan.setGreeting(0);
            setPhase(Phase.STEAL);
        } else {
            finish();
        }
    }

    private void tickSteal() {
        orangutan.getLookControl().setLookAt(player, 40f, 40f);
        if (reachTo(player) <= STEAL_REACH) {
            if (orangutan.stealFrom(player)) {
                beginEscape();
            } else {
                finish();
            }
            return;
        }
        if (phaseTicks % 5 == 1) orangutan.getNavigation().moveTo(player, STEAL_SPEED);
        if (phaseTicks > STEAL_MAX_TICKS) finish();
    }

    private void beginEscape() {
        orangutan.getNavigation().stop();
        trunk = findTree();
        if (trunk != null) {
            setPhase(Phase.RUN_TO_TREE);
            moveToTrunk();
        } else {
            startGroundFlee();
        }
    }

    private void startGroundFlee() {
        setPhase(Phase.GROUND_FLEE);
        Vec3 away = player != null ? DefaultRandomPos.getPosAway(orangutan, 16, 7, player.position()) : null;
        if (away != null) orangutan.getNavigation().moveTo(away.x, away.y, away.z, RUN_SPEED);
    }

    private void moveToTrunk() {
        double half = orangutan.getBbWidth() * 0.5;
        Vec3 center = Vec3.atBottomCenterOf(trunk);
        Vec3 offset = orangutan.position().subtract(center);
        Vec3 flat = new Vec3(offset.x, 0, offset.z);
        flat = flat.lengthSqr() > 1.0E-4 ? flat.normalize() : new Vec3(1, 0, 0);
        Vec3 goal = center.add(flat.scale(0.5 + half + 0.2));
        orangutan.getNavigation().moveTo(goal.x, goal.y, goal.z, RUN_SPEED);
    }

    private double horizontalDistanceToTrunk() {
        double dx = trunk.getX() + 0.5 - orangutan.getX();
        double dz = trunk.getZ() + 0.5 - orangutan.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    private void tickRunToTree() {
        double contact = 0.5 + orangutan.getBbWidth() * 0.5 + 1.2;
        double distance = horizontalDistanceToTrunk();
        boolean stalled = phaseTicks > 10 && orangutan.getNavigation().isDone() && distance <= contact + 1.8;
        if ((distance <= contact || stalled) && Math.abs(orangutan.getY() - trunk.getY()) < 1.5) {
            startHug();
            return;
        }
        if (phaseTicks % 20 == 0) moveToTrunk();
        if (phaseTicks > RUN_MAX_TICKS) startGroundFlee();
    }

    private void startHug() {
        double dx = trunk.getX() + 0.5 - orangutan.getX();
        double dz = trunk.getZ() + 0.5 - orangutan.getZ();
        face = Direction.getNearest(dx, 0, dz);
        double gap = 0.5 + orangutan.getBbWidth() * 0.5 + 0.02;
        hugPoint = new Vec3(trunk.getX() + 0.5 - face.getStepX() * gap, orangutan.getY(), trunk.getZ() + 0.5 - face.getStepZ() * gap);
        perchPoint = new Vec3(trunk.getX() + 0.5, perchY, trunk.getZ() + 0.5);
        orangutan.beginWildClimb(face.toYRot());
        setPhase(Phase.HUG);
    }

    private void faceTrunk() {
        float yaw = face.toYRot();
        orangutan.setYRot(yaw);
        orangutan.yBodyRot = yaw;
        orangutan.yHeadRot = yaw;
    }

    private boolean glideTo(Vec3 target, double speed) {
        Vec3 delta = target.subtract(orangutan.position());
        double length = delta.length();
        if (length <= speed) {
            orangutan.setPos(target.x, target.y, target.z);
            return true;
        }
        Vec3 step = delta.scale(speed / length);
        orangutan.setPos(orangutan.getX() + step.x, orangutan.getY() + step.y, orangutan.getZ() + step.z);
        return false;
    }

    private void tickHug() {
        faceTrunk();
        if (glideTo(hugPoint, GLIDE_SPEED)) setPhase(Phase.CLIMB);
        if (phaseTicks > SCRIPTED_MAX_TICKS) leapDown();
    }

    private void tickClimb() {
        faceTrunk();
        orangutan.setDeltaMovement(Vec3.ZERO);
        if (glideTo(new Vec3(hugPoint.x, perchY, hugPoint.z), CLIMB_SPEED)) setPhase(Phase.TOP);
        if (phaseTicks > SCRIPTED_MAX_TICKS) leapDown();
    }

    private void tickTop() {
        faceTrunk();
        if (!glideTo(perchPoint, GLIDE_SPEED)) {
            if (phaseTicks > SCRIPTED_MAX_TICKS) leapDown();
            return;
        }
        AABB box = orangutan.getDimensions(orangutan.getPose()).makeBoundingBox(perchPoint);
        if (!orangutan.level().noCollision(orangutan, box)) {
            leapDown();
            return;
        }
        orangutan.endWildClimb();
        orangutan.setDeltaMovement(Vec3.ZERO);
        perchTicks = PERCH_MIN_TICKS + orangutan.getRandom().nextInt(PERCH_MAX_TICKS - PERCH_MIN_TICKS);
        orangutan.playSound(SoundEvents.PANDA_AMBIENT, 1.4f, 1.4f);
        setPhase(Phase.PERCH);
    }

    private void tickPerch() {
        orangutan.getNavigation().stop();
        if (player != null && player.isAlive() && orangutan.distanceToSqr(player) < 48 * 48) {
            orangutan.getLookControl().setLookAt(player, 20f, 20f);
        }
        if (orangutan.getY() < perchY - 2.5) {
            finish();
            return;
        }
        if (orangutan.hurtTime > 0) {
            leapDown();
        } else if (phaseTicks >= perchTicks) {
            orangutan.beginWildClimb(face.toYRot());
            setPhase(Phase.DESCEND_TOP);
        }
    }

    private void tickDescendTop() {
        faceTrunk();
        if (glideTo(new Vec3(hugPoint.x, perchY, hugPoint.z), GLIDE_SPEED)) setPhase(Phase.DESCEND);
        if (phaseTicks > SCRIPTED_MAX_TICKS) leapDown();
    }

    private void tickDescend() {
        faceTrunk();
        orangutan.setDeltaMovement(Vec3.ZERO);
        double bottom = trunk.getY() + DESCEND_LEAP_HEIGHT;
        if (glideTo(new Vec3(hugPoint.x, bottom, hugPoint.z), DESCEND_SPEED) || phaseTicks > SCRIPTED_MAX_TICKS) leapDown();
    }

    private void leapDown() {
        Vec3 out;
        if (trunk != null) {
            Vec3 fromTrunk = orangutan.position().subtract(Vec3.atBottomCenterOf(trunk));
            out = new Vec3(fromTrunk.x, 0, fromTrunk.z);
            if (out.lengthSqr() < 0.04) out = Vec3.directionFromRotation(0f, orangutan.getRandom().nextFloat() * 360f);
        } else {
            out = Vec3.directionFromRotation(0f, orangutan.getYRot());
        }
        if (player != null) {
            Vec3 fromPlayer = orangutan.position().subtract(player.position());
            Vec3 flatAway = new Vec3(fromPlayer.x, 0, fromPlayer.z);
            if (flatAway.lengthSqr() > 1.0E-4) out = out.normalize().add(flatAway.normalize().scale(0.6));
        }
        orangutan.wildCanopyLeap(out);
        orangutan.playSound(SoundEvents.PANDA_AMBIENT, 1.3f, 1.6f);
        setPhase(Phase.LANDING);
    }

    private void tickLanding() {
        if ((orangutan.onGround() && phaseTicks > 5) || phaseTicks > LANDING_MAX_TICKS) finish();
    }

    private void tickGroundFlee() {
        if (phaseTicks > 10 && orangutan.getNavigation().isDone() || phaseTicks > GROUND_FLEE_TICKS) finish();
    }

    private BlockPos findTree() {
        Level level = orangutan.level();
        BlockPos origin = orangutan.blockPosition();
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -TREE_SEARCH_RADIUS; dx <= TREE_SEARCH_RADIUS; dx++) {
            for (int dz = -TREE_SEARCH_RADIUS; dz <= TREE_SEARCH_RADIUS; dz++) {
                for (int dy = -TREE_SEARCH_DEPTH; dy <= TREE_SEARCH_DEPTH; dy++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!level.getBlockState(cursor).is(BlockTags.LOGS) || level.getBlockState(cursor.below()).is(BlockTags.LOGS)) continue;
                    if (level.getBlockState(cursor.below()).getCollisionShape(level, cursor.below()).isEmpty()) continue;
                    double score = dx * dx + dz * dz + dy * dy * 4.0;
                    if (player != null && player.distanceToSqr(Vec3.atBottomCenterOf(cursor)) < 9.0) score += 400.0;
                    if (score >= bestScore) continue;
                    Double top = perchHeight(level, cursor.immutable());
                    if (top == null) continue;
                    best = cursor.immutable();
                    bestScore = score;
                    perchY = top;
                }
            }
        }
        return best;
    }

    private Double perchHeight(Level level, BlockPos base) {
        int height = 0;
        BlockPos.MutableBlockPos cursor = base.mutable();
        while (height < MAX_TRUNK_HEIGHT && level.getBlockState(cursor).is(BlockTags.LOGS)) {
            height++;
            cursor.move(Direction.UP);
        }
        if (height < MIN_TRUNK_HEIGHT || height >= MAX_TRUNK_HEIGHT) return null;
        boolean leafy = false;
        for (int up = -2; up <= 2 && !leafy; up++) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockState state = level.getBlockState(cursor.offset(side.getStepX(), up, side.getStepZ()));
                if (state.is(BlockTags.LEAVES)) {
                    leafy = true;
                    break;
                }
            }
        }
        if (!leafy && !level.getBlockState(cursor).is(BlockTags.LEAVES)) return null;
        for (int extra = 0; extra <= 5; extra++) {
            BlockPos at = cursor.above(extra);
            boolean free = level.getBlockState(at).getCollisionShape(level, at).isEmpty()
                    && level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty();
            boolean support = !level.getBlockState(at.below()).getCollisionShape(level, at.below()).isEmpty();
            if (free && support) return (double) at.getY();
        }
        return null;
    }
}
