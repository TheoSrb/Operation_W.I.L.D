package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.screen.shipyard.ShipyardRecipe;

import java.util.List;

public class SeaCrawlerEntity extends Submarine {

    public static final int REINFORCED_DEPTH_BONUS = 50;
    public static final int MAX_DEPTH = 220;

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

    private static final EntityDataAccessor<Boolean> WRECKED = SynchedEntityData.defineId(SeaCrawlerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Long> DELIVERED = SynchedEntityData.defineId(SeaCrawlerEntity.class, EntityDataSerializers.LONG);
    private static final String WRECKED_TAG = "Wrecked";
    private static final String DELIVERED_TAG = "WreckDelivered";
    private static final int DELIVERED_BITS = 8;
    private static final long DELIVERED_MASK = 0xFFL;
    private static final double WELD_REACH = 8.0;

    private Vec3 stationAnchor = Vec3.ZERO;

    public SeaCrawlerEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 250.0D).add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.FOLLOW_RANGE, 10.0D).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WRECKED, false);
        builder.define(DELIVERED, 0L);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(WRECKED_TAG, isWrecked());
        tag.putLong(DELIVERED_TAG, this.entityData.get(DELIVERED));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setWrecked(tag.getBoolean(WRECKED_TAG));
        this.entityData.set(DELIVERED, tag.getLong(DELIVERED_TAG));
    }

    public boolean isWrecked() {
        return this.entityData.get(WRECKED);
    }

    public void setWrecked(boolean wrecked) {
        this.entityData.set(WRECKED, wrecked);
        if (wrecked) setPersistenceRequired();
    }

    public void repairWreck(Player player) {
        setWrecked(false);
        this.entityData.set(DELIVERED, 0L);
        setOwnerUUID(player.getUUID());
        setHealth(getMaxHealth());
        startAssembly();
        playSound(SoundEvents.ANVIL_USE, 1.0f, 0.8f);
        playSound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, 1.5f, 1.0f);
        OWAdvancementAwards.grant(player, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "captain"));
    }

    public int getDelivered(int cost) {
        return (int) (this.entityData.get(DELIVERED) >> cost * DELIVERED_BITS & DELIVERED_MASK);
    }

    private void setDelivered(int cost, int count) {
        int shift = cost * DELIVERED_BITS;
        this.entityData.set(DELIVERED, this.entityData.get(DELIVERED) & ~(DELIVERED_MASK << shift) | (long) count << shift);
    }

    public float getRepairProgress() {
        List<ShipyardRecipe.Cost> costs = ShipyardRecipe.wreckCosts();
        float progress = 0.0f;
        for (int cost = 0; cost < costs.size(); cost++) progress += (float) getDelivered(cost) / costs.get(cost).count();
        return progress / costs.size();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isWrecked()) return super.mobInteract(player, hand);
        ItemStack stack = player.getItemInHand(hand);
        List<ShipyardRecipe.Cost> costs = ShipyardRecipe.wreckCosts();
        for (int cost = 0; cost < costs.size(); cost++) {
            if (!stack.is(costs.get(cost).item())) continue;
            int missing = costs.get(cost).count() - getDelivered(cost);
            if (missing <= 0) return InteractionResult.CONSUME;
            if (this.level() instanceof ServerLevel server) {
                int given = player.isSecondaryUseActive() ? Math.min(missing, stack.getCount()) : 1;
                stack.consume(given, player);
                setDelivered(cost, getDelivered(cost) + given);
                weld(server, player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    private void weld(ServerLevel server, Player player) {
        Vec3 hit = this.getBoundingBox().clip(player.getEyePosition(), player.getEyePosition().add(player.getLookAngle().scale(WELD_REACH))).orElse(this.getBoundingBox().getCenter());
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y, hit.z, 8, 0.25, 0.25, 0.25, 0.1);
        server.sendParticles(ParticleTypes.BUBBLE, hit.x, hit.y, hit.z, 5, 0.3, 0.3, 0.3, 0.05);
        float progress = getRepairProgress();
        playSound(SoundEvents.ANVIL_PLACE, 0.25f, 1.0f + progress * 0.7f);
        if (progress >= 1.0f) repairWreck(player);
    }

    @Override
    protected Component getTypeName() {
        return isWrecked() ? Component.translatable("entity.ow.seacrawler.wreck") : super.getTypeName();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isWrecked() && !source.isCreativePlayer() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        return super.hurt(source, amount);
    }

    @Override
    public boolean isOff() {
        return isWrecked() || super.isOff();
    }

    @Override
    public void setNoGravity(boolean noGravity) {
        super.setNoGravity(noGravity && !isWrecked());
    }

    @Override
    public boolean isPushable() {
        return !isWrecked() && super.isPushable();
    }

    @Override
    public int getPressureExcess() {
        return isWrecked() ? 0 : super.getPressureExcess();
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
        return isWrecked() ? 0.0f : 0.35f;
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
        return broadcastsPosition() ? BEACON_RANGE : super.getWaypointMaxDistance();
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
}
