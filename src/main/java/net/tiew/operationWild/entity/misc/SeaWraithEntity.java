package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.SubmarineSonar;

public class SeaWraithEntity extends Submarine {

    public static final int REINFORCED_DEPTH_BONUS = 30;
    public static final int MAX_DEPTH = 120;

    private static final double SILENT_ENGINE_FACTOR = 0.5;
    private static final double SONAR_RANGE = 96.0;
    private static final double INK_RANGE = 48.0;
    private static final int INK_TICKS = 160;
    private static final int INK_CLOUD_TICKS = 100;
    private static final int INK_BURST = 160;
    private static final int INK_PER_TICK = 14;
    private static final double INK_SPREAD = 2.4;

    private static final SubmarineLamp[] LAMPS = {
            new SubmarineLamp(1.1875, 1.0625, 1.96, 0.16f, 4.5f),
            new SubmarineLamp(-1.1875, 1.0625, 1.96, 0.16f, -4.5f)
    };

    private int inkTicks = 0;
    private Vec3 inkCenter = Vec3.ZERO;

    public SeaWraithEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 150.0D).add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.FOLLOW_RANGE, 10.0D).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || inkTicks <= 0) return;
        inkTicks--;
        if (inkTicks > INK_TICKS - INK_CLOUD_TICKS) spawnInk(INK_PER_TICK, 0.01);
    }

    @Override
    protected void triggerAbility(SubmarineModule module) {
        if (module == SubmarineModule.SONAR) {
            playSonarPing(1.0f);
        } else if (module == SubmarineModule.INK_CLOUD) {
            releaseInk();
        }
    }

    private void releaseInk() {
        inkTicks = INK_TICKS;
        inkCenter = this.getBoundingBox().getCenter();
        spawnInk(INK_BURST, 0.12);
        this.playSound(SoundEvents.SQUID_SQUIRT, 1.6f, 0.6f);
        for (Mob hunter : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(INK_RANGE))) {
            LivingEntity prey = hunter.getTarget();
            if (prey == null || prey.getRootVehicle() != this) continue;
            hunter.setTarget(null);
            hunter.setLastHurtByMob(null);
            hunter.getNavigation().stop();
        }
    }

    private void spawnInk(int count, double speed) {
        ((ServerLevel) this.level()).sendParticles(ParticleTypes.SQUID_INK, inkCenter.x, inkCenter.y, inkCenter.z, count, INK_SPREAD, INK_SPREAD * 0.8, INK_SPREAD, speed);
    }

    @Override
    public boolean isHiddenFrom(Mob hunter) {
        if (inkTicks > 0) return true;
        if (!hasModule(SubmarineModule.SILENT_ENGINE) || !hunter.isInWater()) return false;
        if (hunter instanceof TamableAnimal tamable && tamable.isTame()) return false;
        LivingEntity aggressor = hunter.getLastHurtByMob();
        if (aggressor != null && aggressor.getRootVehicle() == this) return false;
        return hunter.distanceTo(this) > hunter.getAttributeValue(Attributes.FOLLOW_RANGE) * SILENT_ENGINE_FACTOR;
    }

    @Override
    public double getLureFactor() {
        if (inkTicks > 0) return 0.0;
        return super.getLureFactor() * (hasModule(SubmarineModule.SILENT_ENGINE) ? SILENT_ENGINE_FACTOR : 1.0);
    }

    @Override
    protected void onAbilityUsed(SubmarineModule module) {
        if (module == SubmarineModule.SONAR) SubmarineSonar.ping(this, SONAR_RANGE);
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
        return 4;
    }

    @Override
    public int getHoldRows() {
        return 2;
    }

    @Override
    public int getPreviewScale() {
        return 9;
    }

    @Override
    protected double getBaseCruiseSpeed() {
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
    public double getWindowDistance() {
        return 1.85;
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
    protected double getBaseBeamRange() {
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
