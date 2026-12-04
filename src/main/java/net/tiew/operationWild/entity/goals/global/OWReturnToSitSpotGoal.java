package net.tiew.operationWild.entity.goals.global;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.tiew.operationWild.entity.OWEntity;

import java.util.EnumSet;

public class OWReturnToSitSpotGoal extends Goal {
    private static final int CALM_TICKS = 60;
    private static final int TIMEOUT_TICKS = 300;
    private static final double GIVE_UP_DISTANCE_SQR = 32 * 32;

    private final OWEntity entity;
    private int ticks;

    public OWReturnToSitSpotGoal(OWEntity entity) {
        this.entity = entity;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (entity.sitReturnPos == null || !entity.isTame() || entity.isPilotRiding()) return false;
        if (entity.getTarget() != null && entity.getTarget().isAlive()) return false;
        return entity.tickCount - entity.getLastHurtByMobTimestamp() > CALM_TICKS;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse() && ticks < TIMEOUT_TICKS;
    }

    @Override
    public void start() {
        ticks = 0;
        BlockPos spot = entity.sitReturnPos;
        if (spot == null) return;
        if (entity.distanceToSqr(spot.getCenter()) > GIVE_UP_DISTANCE_SQR) {
            entity.getNavigation().stop();
            entity.setSitting(true);
            return;
        }
        entity.getNavigation().moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 1.0);
    }

    @Override
    public void tick() {
        ticks++;
        BlockPos spot = entity.sitReturnPos;
        if (spot == null) return;
        double distSqr = entity.distanceToSqr(spot.getX() + 0.5, entity.getY(), spot.getZ() + 0.5);
        double arrive = Math.max(1.5, entity.getBbWidth() * 0.9);
        if (distSqr < arrive * arrive || ticks >= TIMEOUT_TICKS - 1) {
            entity.getNavigation().stop();
            entity.setSitting(true);
            return;
        }
        if (ticks % 20 == 0 && entity.getNavigation().isDone()) {
            entity.getNavigation().moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 1.0);
        }
    }

    @Override
    public void stop() {
        entity.getNavigation().stop();
    }
}
