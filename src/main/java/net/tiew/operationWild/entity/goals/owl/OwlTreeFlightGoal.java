package net.tiew.operationWild.entity.goals.owl;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.flying.OwlEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Owl;

import java.util.EnumSet;

public class OwlTreeFlightGoal extends Goal {

    private static final double TAKEOFF_MAX_ENERGY = 0.6;
    private static final double SEARCH_DISTANCE = 40.0;
    private static final double SEARCH_CLIMB = 6.0;
    private static final int SEARCH_INTERVAL = 20;
    private static final double CRUISE_HEIGHT = 5.0;
    private static final double APPROACH_HEIGHT = 2.0;
    private static final double APPROACH_DISTANCE = 10.0;
    private static final double LANDING_DISTANCE = 2.5;
    private static final int KEEP_AIRBORNE_TICKS = 10;
    private static final int LANDING_PATIENCE = 100;

    private final OwlEntity owl;

    private Vec3 roost;
    private Vec3 heading;
    private int elapsed;
    private int landingTicks;

    public OwlTreeFlightGoal(OwlEntity owl) {
        this.owl = owl;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!isFree()) return false;
        if (this.owl.isAirborneFlight()) return true;
        if (this.owl.flightEnergyRatio() > TAKEOFF_MAX_ENERGY) return false;
        int chance = this.owl.isPerched() ? (this.owl.isNightActive() ? Owl.TREE_CHANGE_CHANCE : 0) : Owl.TREE_RETURN_CHANCE;
        return chance > 0 && this.owl.getRandom().nextInt(reducedTickDelay(chance)) == 0
                && this.owl.canFlyNow() && this.owl.canTakeoffFromHere();
    }

    @Override
    public boolean canContinueToUse() {
        return isFree() && this.owl.isAirborneFlight();
    }

    private boolean isFree() {
        return !this.owl.isTame() && !this.owl.isAlarmed() && !this.owl.isThreatening() && !this.owl.isSedatedFleeing()
                && !this.owl.isNapping() && !this.owl.isSleeping() && !this.owl.isKnockedOut() && !this.owl.isSitting();
    }

    @Override
    public void start() {
        this.elapsed = 0;
        this.landingTicks = 0;
        this.roost = this.owl.findRoost(this.owl.isAirborneFlight() ? 0 : Owl.TREE_CHANGE_MIN_DISTANCE, SEARCH_DISTANCE);
        pickHeading();
        if (!this.owl.isAirborneFlight()) this.owl.requestWildTakeoff();
    }

    @Override
    public void stop() {
        this.owl.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.elapsed++;
        if (this.landingTicks > 0) {
            if (++this.landingTicks < LANDING_PATIENCE) return;
            this.landingTicks = 0;
            this.roost = this.owl.findRoost(0, SEARCH_DISTANCE);
        }
        if (this.roost == null && this.elapsed % SEARCH_INTERVAL == 0) this.roost = this.owl.findRoost(0, SEARCH_DISTANCE);
        if (this.roost == null) {
            if (this.elapsed > Owl.TREE_SEARCH_MAX_TICKS) {
                land(null);
                return;
            }
            if (this.owl.position().subtract(this.heading).horizontalDistance() < APPROACH_DISTANCE) pickHeading();
            flyTo(this.heading);
            return;
        }

        double distance = this.owl.position().subtract(this.roost).horizontalDistance();
        if (distance <= LANDING_DISTANCE) land(this.roost);
        else flyTo(this.roost.add(0, distance > APPROACH_DISTANCE ? CRUISE_HEIGHT : APPROACH_HEIGHT, 0));
    }

    private void flyTo(Vec3 point) {
        this.owl.keepAirborne(KEEP_AIRBORNE_TICKS);
        this.owl.getMoveControl().setWantedPosition(point.x, point.y, point.z, 1.0);
    }

    private void land(Vec3 spot) {
        this.owl.requestWildLanding(spot);
        this.landingTicks = 1;
    }

    private void pickHeading() {
        Vec3 way = Vec3.directionFromRotation(0f, this.owl.getYRot() + (this.owl.getRandom().nextFloat() - 0.5f) * 120f).scale(SEARCH_DISTANCE);
        this.heading = this.owl.position().add(way.x, SEARCH_CLIMB, way.z);
    }
}
