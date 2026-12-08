package net.tiew.operationWild.entity.goals.mole;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.animals.terrestrial.MoleEntity;

import java.util.EnumSet;

public class MoleEscapeBurrowGoal extends Goal {

    private static final int RECENT_HURT_TICKS = 60;
    private static final int FLEE_RANGE = 16;
    private static final int FLEE_TIMEOUT = 140;
    private static final double SAFE_DISTANCE_SQR = 14.0 * 14.0;
    private static final double SPEED = 1.5;

    private final MoleEntity mole;
    private LivingEntity threat;
    private Vec3 destination;
    private int fleeTicks;

    public MoleEscapeBurrowGoal(MoleEntity mole) {
        this.mole = mole;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (mole.isTame() || mole.isBaby() || mole.isPassenger() || mole.getBurrowPhase() == MoleEntity.BURROW_EMERGING) return false;
        if (mole.isKnockedOut() || mole.isSedatedFleeing() || mole.isSedationAgitated() || mole.getTamingHits() > 0) return false;
        if (!mole.isBurrowBusy() && mole.getHealth() >= mole.getMaxHealth() * MoleEntity.ESCAPE_HEALTH_RATIO) return false;
        LivingEntity attacker = mole.getLastHurtByMob();
        if (attacker == null || !attacker.isAlive()) return false;
        if (mole.tickCount - mole.getLastHurtByMobTimestamp() > RECENT_HURT_TICKS) return false;
        if (!mole.isBurrowBusy() && !mole.isOnDiggableGround()) return false;
        threat = attacker;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (mole.isTame() || mole.isPassenger() || mole.isKnockedOut()) return false;
        int phase = mole.getBurrowPhase();
        return phase == MoleEntity.BURROW_DIGGING || phase == MoleEntity.BURROW_HIDDEN;
    }

    @Override
    public void start() {
        fleeTicks = 0;
        destination = null;
        mole.setTarget(null);
        if (!mole.isBurrowBusy()) mole.beginBurrow(true);
    }

    @Override
    public void stop() {
        mole.getNavigation().stop();
        if (mole.isBurrowed()) mole.surfaceWild();
        threat = null;
        destination = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (!mole.isBurrowed()) return;
        fleeTicks++;
        if (destination == null || (mole.getNavigation().isDone() && fleeTicks % 10 == 0)) {
            destination = findEscape();
            if (destination != null) mole.getNavigation().moveTo(destination.x, destination.y, destination.z, SPEED);
        }
        boolean safe = threat == null || !threat.isAlive() || mole.distanceToSqr(threat) > SAFE_DISTANCE_SQR;
        boolean arrived = destination != null && mole.distanceToSqr(destination) < 2.0 && safe;
        if (arrived || fleeTicks > FLEE_TIMEOUT) {
            mole.getNavigation().stop();
            mole.setLastHurtByMob(null);
            mole.surfaceWild();
        }
    }

    private Vec3 findEscape() {
        Vec3 away = threat != null ? threat.position() : mole.position();
        Vec3 fallback = null;
        for (int i = 0; i < 10; i++) {
            Vec3 pos = DefaultRandomPos.getPosAway(mole, FLEE_RANGE, 4, away);
            if (pos == null) continue;
            if (fallback == null) fallback = pos;
            if (mole.level().getBlockState(BlockPos.containing(pos).below()).is(OWTags.Blocks.MOLE_DIGGABLE)) return pos;
        }
        return fallback;
    }
}
