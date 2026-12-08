package net.tiew.operationWild.entity.goals.mole;

import net.minecraft.world.entity.ai.goal.Goal;
import net.tiew.operationWild.entity.animals.terrestrial.MoleEntity;

import java.util.EnumSet;

public class MoleProspectGoal extends Goal {

    private static final int START_DELAY = 40;
    private static final int DIG_MIN_TICKS = 400;
    private static final int DIG_MAX_TICKS = 700;
    private static final int BREAK_MIN_TICKS = 60;
    private static final int BREAK_MAX_TICKS = 120;

    private final MoleEntity mole;
    private int waitTicks;
    private int hiddenTicks;
    private int hiddenGoal;

    public MoleProspectGoal(MoleEntity mole) {
        this.mole = mole;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    private boolean eligible() {
        return mole.isTame() && mole.isSitting() && !mole.isPassenger() && !mole.isClimbing() && !mole.isBaby()
                && !mole.isKnockedOut() && !mole.isInResurrection() && !mole.isNapping() && !mole.isSleeping();
    }

    @Override
    public boolean canUse() {
        return eligible() && (mole.isBurrowBusy() || mole.isOnDiggableGround()) && mole.canProspectToday();
    }

    @Override
    public boolean canContinueToUse() {
        if (eligible()) return mole.isBurrowBusy() || mole.isOnDiggableGround();
        return mole.isBurrowBusy();
    }

    @Override
    public void start() {
        waitTicks = mole.isBurrowBusy() ? 0 : START_DELAY;
        hiddenTicks = 0;
        hiddenGoal = rollHiddenGoal();
    }

    @Override
    public void stop() {
        if (mole.isBurrowed()) mole.surface(false, false, false);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        mole.getNavigation().stop();
        int phase = mole.getBurrowPhase();

        if (!eligible()) {
            if (phase == MoleEntity.BURROW_HIDDEN) mole.surface(false, false, false);
            return;
        }

        if (phase == MoleEntity.BURROW_HIDDEN) {
            if (++hiddenTicks < hiddenGoal) return;
            boolean found = mole.canProspectToday() && mole.getRandom().nextFloat() < mole.prospectChance();
            mole.surface(found, true, false);
            hiddenTicks = 0;
            hiddenGoal = rollHiddenGoal();
            waitTicks = BREAK_MIN_TICKS + mole.getRandom().nextInt(BREAK_MAX_TICKS - BREAK_MIN_TICKS);
            return;
        }
        if (phase != MoleEntity.BURROW_NONE || !mole.getHeldFind().isEmpty()) return;
        if (--waitTicks > 0) return;
        if (!mole.canProspectToday()) return;
        mole.beginBurrow(false);
    }

    private int rollHiddenGoal() {
        return DIG_MIN_TICKS + mole.getRandom().nextInt(DIG_MAX_TICKS - DIG_MIN_TICKS);
    }
}
