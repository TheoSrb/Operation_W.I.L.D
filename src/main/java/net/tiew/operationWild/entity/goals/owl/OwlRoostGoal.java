package net.tiew.operationWild.entity.goals.owl;

import net.tiew.operationWild.entity.animals.flying.OwlEntity;
import net.tiew.operationWild.entity.goals.NapGoal;

public class OwlRoostGoal extends NapGoal {

    private static final int ROOST_TICKS = 12000;

    private final OwlEntity owl;

    public OwlRoostGoal(OwlEntity owl) {
        super(owl, 1f, ROOST_TICKS, true);
        this.owl = owl;
    }

    @Override
    public boolean canUse() {
        return this.owl.wantsToRoost() && this.owl.isPerched() && this.owl.canStartNap() && this.owl.getTarget() == null
                && !this.owl.isSedationAgitated();
    }

    @Override
    public boolean canContinueToUse() {
        return this.owl.wantsToRoost() && (!this.owl.onGround() || this.owl.isPerched()) && super.canContinueToUse();
    }
}
