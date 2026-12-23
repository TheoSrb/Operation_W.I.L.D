package net.tiew.operationWild.entity.misc;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

public class SeaWraithEntity extends Submarine {

    public static final int MAX_DEPTH = 120;

    private static final SubmarineLamp[] LAMPS = {
            new SubmarineLamp(1.1875, 1.0625, 1.96, 0.16f, 4.5f),
            new SubmarineLamp(-1.1875, 1.0625, 1.96, 0.16f, -4.5f)
    };

    public SeaWraithEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 220.0D).add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.FOLLOW_RANGE, 10.0D).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    public int getMaxDepth() {
        return MAX_DEPTH;
    }

    @Override
    protected double getCruiseSpeed() {
        return 0.36;
    }

    @Override
    public SubmarineLamp[] getLamps() {
        return LAMPS;
    }

    @Override
    protected float getGlideTicks() {
        return 14.0f;
    }

    @Override
    protected float getTurnSmoothTicks() {
        return 4.5f;
    }

    @Override
    protected float getMaxPitch() {
        return 55.0f;
    }

    @Override
    protected float getStrafeFactor() {
        return 0.7f;
    }

    @Override
    protected float getReverseFactor() {
        return 0.5f;
    }

    @Override
    protected float getVerticalFactor() {
        return 0.7f;
    }

    @Override
    public double getHullPivotHeight() {
        return 2.75;
    }

    @Override
    protected double getSeatHeight() {
        return 1.275;
    }

    @Override
    protected double getSeatForward() {
        return 0.16;
    }

    @Override
    public SubmarineLamp getPropeller() {
        return new SubmarineLamp(0, 0.62, -1.3);
    }

    @Override
    public double getBeamRange() {
        return 30.0;
    }

    @Override
    public float getBeamRadius() {
        return 1.65f;
    }

    @Override
    public int getAmbientLightLevel() {
        return 9;
    }

    @Override
    public int getBeamColor() {
        return 0xFFF4DA;
    }

    @Override
    protected int getIdleDrainInterval() {
        return 700;
    }

    @Override
    protected int getLitDrainInterval() {
        return 520;
    }

    @Override
    public float getMoveSoundPitch() {
        return 1.0f;
    }

    @Override
    public float getFogBoost() {
        return 1.7f;
    }

    @Override
    public float getHullWobble() {
        return 0.6f;
    }

    @Override
    public float getTheoreticalScale() {
        return 18.0f;
    }

    @Override
    public int getEntityColor() {
        return 0x2A9DF4;
    }

    @Override
    public int getWaypointFillColor() {
        return 0x2A9DF4;
    }

    @Override
    public int getWaypointBorderColor() {
        return 0xB5E1FF;
    }

    @Override
    public int getWaypointIconSize() {
        return 6;
    }

    @Override
    public int getWaypointMaxDistance() {
        return 600;
    }

    @Override
    public float getWaypointMinDistance() {
        return 9.0f;
    }

    @Override
    public String getWaypointName() {
        return "SeaWraith";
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
