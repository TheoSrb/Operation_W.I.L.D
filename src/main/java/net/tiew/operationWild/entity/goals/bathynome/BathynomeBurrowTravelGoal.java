package net.tiew.operationWild.entity.goals.bathynome;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity;

import java.util.EnumSet;

public class BathynomeBurrowTravelGoal extends Goal {

    private static final int CHANCE = 260;
    private static final int RANGE = 14;
    private static final int TRAVEL_TIMEOUT = 220;
    private static final int REST_MIN = 30;
    private static final int REST_MAX = 70;
    private static final double SPEED = 0.9;

    private final BathynomeEntity bathynome;
    private Vec3 destination;
    private int travelTicks;
    private int restTicks;
    private boolean surfaced;

    public BathynomeBurrowTravelGoal(BathynomeEntity bathynome) {
        this.bathynome = bathynome;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (bathynome.isTame() || bathynome.isDried() || bathynome.isBaby() || bathynome.isPassenger() || bathynome.isBurrowBusy()) return false;
        if (bathynome.isNapping() || bathynome.isSleeping() || bathynome.isKnockedOut()) return false;
        if (bathynome.isSedationAgitated() || bathynome.isSedatedFleeing()) return false;
        if (bathynome.getRandom().nextInt(reducedTickDelay(CHANCE)) != 0) return false;
        if (!bathynome.isOnDiggableGround()) return false;
        destination = findDestination();
        return destination != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (bathynome.isTame() || bathynome.isPassenger() || bathynome.isKnockedOut()) return false;
        return bathynome.isBurrowBusy() || (surfaced && restTicks > 0);
    }

    @Override
    public void start() {
        travelTicks = 0;
        restTicks = 0;
        surfaced = false;
        if (!bathynome.beginBurrow(false)) destination = null;
    }

    @Override
    public void stop() {
        bathynome.getNavigation().stop();
        if (bathynome.isBurrowed()) bathynome.surface();
        destination = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (destination == null) return;
        int phase = bathynome.getBurrowPhase();
        if (phase == BathynomeEntity.BURROW_NONE) {
            if (!surfaced) {
                surfaced = true;
                restTicks = REST_MIN + bathynome.getRandom().nextInt(REST_MAX - REST_MIN);
            }
            restTicks--;
            return;
        }
        if (phase != BathynomeEntity.BURROW_HIDDEN) return;

        travelTicks++;
        if (travelTicks == 1 || (bathynome.getNavigation().isDone() && travelTicks % 20 == 0 && bathynome.distanceToSqr(destination) > 2.0)) {
            bathynome.getNavigation().moveTo(destination.x, destination.y, destination.z, SPEED);
        }
        boolean arrived = bathynome.distanceToSqr(destination) < 2.0;
        if (arrived || travelTicks > TRAVEL_TIMEOUT) {
            bathynome.getNavigation().stop();
            bathynome.surface();
        }
    }

    private Vec3 findDestination() {
        for (int i = 0; i < 8; i++) {
            Vec3 pos = DefaultRandomPos.getPos(bathynome, RANGE, 3);
            if (pos == null) continue;
            if (pos.distanceToSqr(bathynome.position()) < 25.0) continue;
            BlockPos below = BlockPos.containing(pos).below();
            if (bathynome.level().getBlockState(below).is(OWTags.Blocks.BATHYNOME_DIGGABLE)) return pos;
        }
        return null;
    }
}
