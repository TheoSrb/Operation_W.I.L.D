package net.tiew.operationWild.entity.goals.mole;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.animals.terrestrial.MoleEntity;

import java.util.EnumSet;

public class MoleBurrowTravelGoal extends Goal {

    private static final int CHANCE = 260;
    private static final int RANGE = 14;
    private static final int TRAVEL_TIMEOUT = 220;
    private static final int REST_MIN = 30;
    private static final int REST_MAX = 70;
    private static final double SPEED = 0.9;

    private final MoleEntity mole;
    private Vec3 destination;
    private int travelTicks;
    private int restTicks;
    private boolean surfaced;

    public MoleBurrowTravelGoal(MoleEntity mole) {
        this.mole = mole;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (mole.isTame() || mole.isBaby() || mole.isPassenger() || mole.isBurrowBusy()) return false;
        if (mole.getTarget() != null || mole.isNapping() || mole.isSleeping() || mole.isKnockedOut()) return false;
        if (mole.isSedationAgitated() || mole.isSedatedFleeing()) return false;
        if (mole.getRandom().nextInt(reducedTickDelay(CHANCE)) != 0) return false;
        if (!mole.isOnDiggableGround()) return false;
        destination = findDestination();
        return destination != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (mole.isTame() || mole.isPassenger() || mole.isKnockedOut()) return false;
        return mole.isBurrowBusy() || (surfaced && restTicks > 0);
    }

    @Override
    public void start() {
        travelTicks = 0;
        restTicks = 0;
        surfaced = false;
        if (!mole.beginBurrow(false)) destination = null;
    }

    @Override
    public void stop() {
        mole.getNavigation().stop();
        if (mole.isBurrowed()) mole.surface(false, false, false);
        destination = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (destination == null) return;
        int phase = mole.getBurrowPhase();
        if (phase == MoleEntity.BURROW_NONE) {
            if (!surfaced) {
                surfaced = true;
                restTicks = REST_MIN + mole.getRandom().nextInt(REST_MAX - REST_MIN);
            }
            restTicks--;
            return;
        }
        if (phase != MoleEntity.BURROW_HIDDEN) return;

        travelTicks++;
        if (travelTicks == 1 || (mole.getNavigation().isDone() && travelTicks % 20 == 0 && mole.distanceToSqr(destination) > 2.0)) {
            mole.getNavigation().moveTo(destination.x, destination.y, destination.z, SPEED);
        }
        boolean arrived = mole.distanceToSqr(destination) < 2.0;
        if (arrived || travelTicks > TRAVEL_TIMEOUT) {
            mole.getNavigation().stop();
            mole.surfaceWild();
        }
    }

    private Vec3 findDestination() {
        for (int i = 0; i < 8; i++) {
            Vec3 pos = DefaultRandomPos.getPos(mole, RANGE, 3);
            if (pos == null) continue;
            if (pos.distanceToSqr(mole.position()) < 25.0) continue;
            BlockPos below = BlockPos.containing(pos).below();
            if (mole.level().getBlockState(below).is(OWTags.Blocks.MOLE_DIGGABLE)) return pos;
        }
        return null;
    }
}
