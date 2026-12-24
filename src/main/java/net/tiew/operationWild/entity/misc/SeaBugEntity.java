package net.tiew.operationWild.entity.misc;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.variants.SeaBugVariant;
import org.jetbrains.annotations.Nullable;

public class SeaBugEntity extends Submarine {

    public static final int REINFORCED_DEPTH_BONUS = 15;
    public static final int MAX_DEPTH = 50;
    private static final double DECOY_EJECTION_SPEED = 0.5;

    private static final SubmarineLamp[] LAMPS = {
            new SubmarineLamp(0.406, 0.6375, 1.4, 0.12f, 6.0f),
            new SubmarineLamp(-0.406, 0.6375, 1.4, 0.12f, -6.0f)
    };

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(SeaBugEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> IS_CHEST_AMELIORATED = SynchedEntityData.defineId(SeaBugEntity.class, EntityDataSerializers.BOOLEAN);

    public SeaBugEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 100.0D).add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.FOLLOW_RANGE, 10.0D).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
    }

    public SeaBugVariant getVariant() {
        return SeaBugVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(SeaBugVariant variant) {
        this.entityData.set(VARIANT, variant.getId() & 255);
    }

    public SeaBugVariant getInitialVariant() {
        return SeaBugVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(SeaBugVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public void setChestAmelioration(boolean isChestAmeliorated) {
        this.entityData.set(IS_CHEST_AMELIORATED, isChestAmeliorated);
    }

    public boolean isChestAmeliorated() {
        return this.entityData.get(IS_CHEST_AMELIORATED);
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
    protected void triggerAbility(SubmarineModule module) {
        if (module != SubmarineModule.LIGHT_DECOY) return;
        Vec3 stern = Vec3.directionFromRotation(0.0f, this.getYRot()).scale(-DECOY_EJECTION_SPEED);
        SubmarineDecoyEntity.drop((ServerLevel) this.level(), toWorld(getPropeller(), 1.0f), stern);
        this.playSound(SoundEvents.DISPENSER_LAUNCH, 1.0f, 0.8f);
    }

    @Override
    public int getBatteryCount() {
        return 2;
    }

    @Override
    public int getHoldRows() {
        return 1;
    }

    @Override
    public int getPreviewScale() {
        return 13;
    }

    @Override
    protected double getBaseCruiseSpeed() {
        return 0.5;
    }

    @Override
    public SubmarineLamp[] getLamps() {
        return LAMPS;
    }

    @Override
    protected float getTurnSmoothTicks() {
        return 3.0f;
    }

    @Override
    protected float getGlideTicks() {
        return 11.0f;
    }

    @Override
    protected float getStrafeFactor() {
        return 0.85f;
    }

    @Override
    protected float getReverseFactor() {
        return 0.55f;
    }

    @Override
    protected float getVerticalFactor() {
        return 0.8f;
    }

    @Override
    public double getHullPivotHeight() {
        return 1.7;
    }

    @Override
    protected double getSeatHeight() {
        return 0.175;
    }

    @Override
    public SubmarineLamp getPropeller() {
        return new SubmarineLamp(0, 1.45, -1.5);
    }

    @Override
    protected double getBaseBeamRange() {
        return 22.0;
    }

    @Override
    public float getBeamRadius() {
        return 1.4f;
    }

    @Override
    public int getAmbientLightLevel() {
        return 8;
    }

    @Override
    public int getBeamColor() {
        return 0xFFF3D6;
    }

    @Override
    public float getMoveSoundPitch() {
        return 1.25f;
    }

    @Override
    public float getFogBoost() {
        return 1.45f;
    }

    @Override
    public int getWaypointFillColor() {
        return 0x521aff;
    }

    @Override
    public int getWaypointBorderColor() {
        return 0xb3aaff;
    }

    @Override
    public int getWaypointTextColor() {
        return 0xFFFFFF;
    }

    @Override
    public int getWaypointIconSize() {
        return 5;
    }

    @Override
    public int getWaypointMaxDistance() {
        return 500;
    }

    @Override
    public float getWaypointMinDistance() {
        return 7.0f;
    }

    @Override
    public String getWaypointName() {
        return "SeaBug";
    }

    @Override
    public float getWaypointMinOpacity() {
        return 0.25f;
    }

    @Override
    public float getWaypointDistanceFontScale() {
        return 0.75f;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        this.setVariant(SeaBugVariant.DEFAULT);
        this.setInitialVariant(this.getVariant());
        this.setSaddle(true);
        return super.finalizeSpawn(levelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
    }

    @Override
    public int getEntityColor() {
        return 14212580;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(IS_CHEST_AMELIORATED, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("getInitialVariant", this.getInitialVariant().getId());
        tag.putInt("Variant", this.getTypeVariant());
        tag.putBoolean("isChestAmeliorated", this.isChestAmeliorated());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.entityData.set(IS_CHEST_AMELIORATED, tag.getBoolean("isChestAmeliorated"));
    }
}
