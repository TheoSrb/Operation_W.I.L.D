package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SeaCrawlerEntity extends Submarine {

    public static final int REINFORCED_DEPTH_BONUS = 50;
    public static final int MAX_DEPTH = 200;

    private static final int EXTRA_HOLD_SLOTS = 27;
    private static final double OXYGEN_RADIUS = 10.0;
    private static final int OXYGEN_BUBBLES = 3;
    private static final double STATION_RADIUS = 12.0;
    private static final int STATION_INTERVAL = 100;
    private static final double PARKED_DISTANCE = 0.5;
    private static final int BEACON_RANGE = 1_000_000;

    private static final SubmarineLamp[] LAMPS = {
            new SubmarineLamp(1.66, 1.13, 3.49, 0.42f, 4.0f),
            new SubmarineLamp(-1.66, 1.13, 3.49, 0.42f, -4.0f)
    };

    private Vec3 stationAnchor = Vec3.ZERO;

    public SeaCrawlerEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 250.0D).add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.FOLLOW_RANGE, 10.0D).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (isOff() || !this.isAlive()) return;
        if (hasModule(SubmarineModule.OXYGEN_HALO) && this.isInWater()) tickOxygenHalo();
        if (!this.level().isClientSide && hasModule(SubmarineModule.CHARGING_STATION) && this.tickCount % STATION_INTERVAL == 0) tickStation();
    }

    private void tickOxygenHalo() {
        Vec3 center = this.getBoundingBox().getCenter();
        for (Player diver : this.level().getEntitiesOfClass(Player.class, new AABB(center, center).inflate(OXYGEN_RADIUS))) {
            if (diver.distanceToSqr(center) <= OXYGEN_RADIUS * OXYGEN_RADIUS) refillAir(diver);
        }
        if (!this.level().isClientSide) return;
        for (int i = 0; i < OXYGEN_BUBBLES; i++) {
            Vec3 edge = new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).normalize().scale(OXYGEN_RADIUS);
            this.level().addParticle(ParticleTypes.BUBBLE, center.x + edge.x, center.y + edge.y, center.z + edge.z, -edge.x * 0.01, 0.02, -edge.z * 0.01);
        }
    }

    private void tickStation() {
        boolean parked = this.position().distanceTo(stationAnchor) < PARKED_DISTANCE;
        stationAnchor = this.position();
        if (!parked) return;
        if (!rechargeFirst(getBatteryCount(), getFirstModuleSlot())) rechargeFirst(getFirstExtraHoldSlot(), getFirstArmSlot());
        for (Submarine docked : this.level().getEntitiesOfClass(Submarine.class, this.getBoundingBox().inflate(STATION_RADIUS), other -> other != this && other.isAlive())) {
            if (docked.rechargeBattery()) sparkOn(docked);
        }
    }

    private void sparkOn(Submarine docked) {
        ((ServerLevel) this.level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, docked.getX(), docked.getY(0.5), docked.getZ(), 10,
                docked.getBbWidth() * 0.4, docked.getBbHeight() * 0.3, docked.getBbWidth() * 0.4, 0.05);
    }

    @Override
    public int getExtraHoldSlots() {
        return EXTRA_HOLD_SLOTS;
    }

    @Override
    public boolean broadcastsPosition() {
        return hasModule(SubmarineModule.MOTHER_BEACON);
    }

    @Override
    protected int getBaseMaxDepth() {
        return MAX_DEPTH;
    }

    @Override
    protected int getReinforcedDepthBonus() {
        return REINFORCED_DEPTH_BONUS;
    }

    @Override
    public int getBatteryCount() {
        return 6;
    }

    @Override
    public int getHoldRows() {
        return 3;
    }

    @Override
    public int getPreviewScale() {
        return 6;
    }

    @Override
    public Steering getSteering() {
        return Steering.HELM;
    }

    @Override
    protected double getBaseCruiseSpeed() {
        return 0.26;
    }

    @Override
    public SubmarineLamp[] getLamps() {
        return LAMPS;
    }

    @Override
    protected float getGlideTicks() {
        return 18.0f;
    }

    @Override
    protected float getVerticalGlideTicks() {
        return 34.0f;
    }

    @Override
    protected float getReverseFactor() {
        return 0.5f;
    }

    @Override
    protected float getVerticalFactor() {
        return 0.6f;
    }

    @Override
    protected float getHelmTurnRate() {
        return 1.05f;
    }

    @Override
    protected float getHelmTurnResponse() {
        return 0.045f;
    }

    @Override
    public double getHullPivotHeight() {
        return 2.5;
    }

    @Override
    public boolean isColossalSquidPrey() {
        return false;
    }

    @Override
    protected double getSeatHeight() {
        return 1.32;
    }

    @Override
    protected double getSeatForward() {
        return 2.1;
    }

    @Override
    public SubmarineLamp getPropeller() {
        return new SubmarineLamp(0, 1.05, -1.6);
    }

    @Override
    protected double getBaseBeamRange() {
        return 40.0;
    }

    @Override
    public float getBeamRadius() {
        return 1.8f;
    }

    @Override
    public int getAmbientLightLevel() {
        return 10;
    }

    @Override
    public int getBeamColor() {
        return 0xFFF2D2;
    }

    @Override
    public float getHelmBeamTilt() {
        return 10.0f;
    }

    @Override
    protected int getIdleDrainInterval() {
        return 600;
    }

    @Override
    protected int getLitDrainInterval() {
        return 450;
    }

    @Override
    public float getMoveSoundPitch() {
        return 0.7f;
    }

    @Override
    public float getFogBoost() {
        return 2.0f;
    }

    @Override
    public float getHullWobble() {
        return 0.35f;
    }

    @Override
    public float getTheoreticalScale() {
        return 32.0f;
    }

    @Override
    public int getEntityColor() {
        return 0xF2A93B;
    }

    @Override
    public int getWaypointFillColor() {
        return 0xF2A93B;
    }

    @Override
    public int getWaypointBorderColor() {
        return 0xFFE1A8;
    }

    @Override
    public int getWaypointIconSize() {
        return 6;
    }

    @Override
    public int getWaypointMaxDistance() {
        return broadcastsPosition() ? BEACON_RANGE : 800;
    }

    @Override
    public float getWaypointMinDistance() {
        return 12.0f;
    }

    @Override
    public String getWaypointName() {
        return "SeaCrawler";
    }

    @Override
    public float getWaypointMinOpacity() {
        return 0.25f;
    }

    @Override
    public float getWaypointDistanceFontScale() {
        return 0.75f;
    }
}
