package net.tiew.operationWild.entity.goals.bathynome;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity;

import java.util.EnumSet;

public class BathynomeEscapeBurrowGoal extends Goal {

    private static final int RECENT_HURT_TICKS = 100;
    private static final int FLEE_RANGE = 16;
    private static final int FLEE_TIMEOUT = 140;
    private static final double SAFE_DISTANCE_SQR = 14.0 * 14.0;
    private static final double SPEED = 1.5;

    private final BathynomeEntity bathynome;
    private LivingEntity threat;
    private Vec3 destination;
    private int fleeTicks;

    public BathynomeEscapeBurrowGoal(BathynomeEntity bathynome) {
        this.bathynome = bathynome;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (bathynome.isTame() || bathynome.isDried() || bathynome.isBaby() || bathynome.isPassenger() || bathynome.getBurrowPhase() == BathynomeEntity.BURROW_EMERGING) return false;
        if (bathynome.isKnockedOut() || bathynome.isSedatedFleeing() || bathynome.isSedationAgitated() || bathynome.getTamingHits() > 0) return false;
        LivingEntity attacker = bathynome.getLastHurtByMob();
        if (attacker == null || !attacker.isAlive()) return false;
        if (bathynome.tickCount - bathynome.getLastHurtByMobTimestamp() > RECENT_HURT_TICKS) return false;
        if (!bathynome.isBurrowBusy() && !bathynome.isOnDiggableGround()) return false;
        threat = attacker;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (bathynome.isTame() || bathynome.isPassenger() || bathynome.isKnockedOut()) return false;
        int phase = bathynome.getBurrowPhase();
        return phase == BathynomeEntity.BURROW_DIGGING || phase == BathynomeEntity.BURROW_HIDDEN;
    }

    @Override
    public void start() {
        fleeTicks = 0;
        destination = null;
        if (!bathynome.isBurrowBusy()) bathynome.beginBurrow(true);
    }

    @Override
    public void stop() {
        bathynome.getNavigation().stop();
        if (bathynome.isBurrowed()) bathynome.surface();
        threat = null;
        destination = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (!bathynome.isBurrowed()) return;
        fleeTicks++;
        if (destination == null || (bathynome.getNavigation().isDone() && fleeTicks % 10 == 0)) {
            destination = findEscape();
            if (destination != null) bathynome.getNavigation().moveTo(destination.x, destination.y, destination.z, SPEED);
        }
        boolean safe = threat == null || !threat.isAlive() || bathynome.distanceToSqr(threat) > SAFE_DISTANCE_SQR;
        boolean arrived = destination != null && bathynome.distanceToSqr(destination) < 2.0 && safe;
        if (arrived || fleeTicks > FLEE_TIMEOUT) {
            bathynome.getNavigation().stop();
            bathynome.setLastHurtByMob(null);
            bathynome.surface();
        }
    }

    private Vec3 findEscape() {
        Vec3 away = threat != null ? threat.position() : bathynome.position();
        Vec3 fallback = null;
        for (int i = 0; i < 10; i++) {
            Vec3 pos = DefaultRandomPos.getPosAway(bathynome, FLEE_RANGE, 4, away);
            if (pos == null) continue;
            if (fallback == null) fallback = pos;
            if (bathynome.level().getBlockState(BlockPos.containing(pos).below()).is(OWTags.Blocks.BATHYNOME_DIGGABLE)) return pos;
        }
        return fallback;
    }
}
