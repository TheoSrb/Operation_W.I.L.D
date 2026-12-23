package net.tiew.operationWild.entity.misc;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

public class SeaCrawlerEntity extends Submarine {

    public static final int MAX_DEPTH = 200;

    private static final SubmarineLamp[] LAMPS = {
            new SubmarineLamp(1.66, 1.13, 3.49, 0.42f, 4.0f),
            new SubmarineLamp(-1.66, 1.13, 3.49, 0.42f, -4.0f)
    };

    public SeaCrawlerEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 450.0D).add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.FOLLOW_RANGE, 10.0D).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public int getMaxDepth() {
        return MAX_DEPTH;
    }

    @Override
    public Steering getSteering() {
        return Steering.HELM;
    }

    @Override
    protected double getCruiseSpeed() {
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
    public double getBeamRange() {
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
        return 800;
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
