package net.tiew.operationWild.entity.goals.global;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.tiew.operationWild.entity.OWEntity;

import java.util.EnumSet;

public class OWSitWhenOrderedToGoal extends Goal {
    private final OWEntity mob;

    public OWSitWhenOrderedToGoal(OWEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public boolean canUse() {
        if (!mob.isTame() || mob.isInWaterOrBubble() || !mob.onGround()) return false;
        if (mob.isOrderedToSit()) return true;
        return mob.getOwnerUUID() != null && mob.getOwner() == null && !hasLiveTarget() && mob.sitReturnPos == null;
    }

    private boolean hasLiveTarget() {
        LivingEntity target = mob.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public void start() {
        mob.getNavigation().stop();
        mob.setInSittingPose(mob.isOrderedToSit());
    }

    @Override
    public void stop() {
        mob.setInSittingPose(false);
    }
}
