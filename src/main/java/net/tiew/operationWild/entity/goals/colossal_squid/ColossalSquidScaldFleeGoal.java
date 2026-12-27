package net.tiew.operationWild.entity.goals.colossal_squid;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;

import java.util.EnumSet;

public class ColossalSquidScaldFleeGoal extends Goal {

    private static final double FLEE_SPEED = 2.0;
    private static final double FLEE_LENGTH = 24.0;
    private static final int ROUTE_INTERVAL = 10;
    private static final int TRAIL_INTERVAL = 3;

    private final ColossalSquidEntity squid;
    private int routeCooldown;
    private Vec3 refuge = Vec3.ZERO;

    public ColossalSquidScaldFleeGoal(ColossalSquidEntity squid) {
        this.squid = squid;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.squid.isScalded() && this.squid.isInWater() && !this.squid.isKnockedOut() && !this.squid.isSleeping();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.squid.getNavigation().stop();
        this.routeCooldown = 0;
    }

    @Override
    public void tick() {
        if (--this.routeCooldown <= 0) planRoute();
        this.squid.getMoveControl().setWantedPosition(this.refuge.x, this.refuge.y, this.refuge.z, FLEE_SPEED);
        if (this.squid.tickCount % TRAIL_INTERVAL == 0 && this.squid.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.CLOUD, this.squid.getX(), this.squid.getY(0.5), this.squid.getZ(), 3, 0.6, 0.4, 0.6, 0.02);
        }
    }

    private void planRoute() {
        this.routeCooldown = ROUTE_INTERVAL;
        Vec3 away = this.squid.position().subtract(this.squid.getScaldOrigin());
        float yaw = (float) (Mth.atan2(away.z, away.x) * Mth.RAD_TO_DEG) - 90f;
        double best = -1.0;
        for (float offset : ColossalSquidSubmarineAmbushGoal.ROUTE_OFFSETS) {
            double open = ColossalSquidSubmarineAmbushGoal.openWater(this.squid, yaw + offset, FLEE_LENGTH);
            if (open <= best) continue;
            best = open;
            this.refuge = this.squid.position().add(Vec3.directionFromRotation(0f, yaw + offset).scale(open));
            if (open >= FLEE_LENGTH) return;
        }
    }
}
