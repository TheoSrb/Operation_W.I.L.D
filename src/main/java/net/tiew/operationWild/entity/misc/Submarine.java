package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import net.tiew.operationWild.core.OWDamageSources;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.entity.IOWWaypointEntity;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityUtils;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.sound.OWSounds;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public abstract class Submarine extends OWEntity implements IOWWaypointEntity, OWEntityUtils {

    public enum Steering { MOUSE, HELM, WALK }

    public static final int BATTERY_SLOT_1 = 0;
    public static final int BATTERY_SLOT_2 = 1;
    public static final int LAST_MODULE_SLOT = 5;
    private static final int BATTERY_DIVISOR = 2;
    private static final int AUTO_LIGHT_BRIGHTNESS = 4;
    private static final double FLOAT_SUBMERSION = 0.4;
    private static final double SURFACE_FADE = 0.3;
    private static final double SURFACE_WEIGHT = 0.03;
    private static final double COAST_FRICTION = 0.003;
    private static final double OVERSPEED_RATIO = 1.25;
    private static final float HELM_GRIP = 0.6f;
    private static final int SILENT_LIGHT_COLOR = 0xFF5A1C;

    private static final EntityDataAccessor<Boolean> IS_LIGHT_ON = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SILENT_LIGHTS = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_OFF = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> ENERGY = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> JAMMED = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BATTERY_1 = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BATTERY_2 = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.BOOLEAN);

    public float turnVelocity = 0.0f;
    public boolean isPlayingMoveSound = false;

    public float propellerAngle;
    public float propellerAngleO;
    public float propellerSpin;
    public float visualRoll;
    public float visualRollO;
    public float visualPitch;
    public float visualPitchO;
    public float lastSpeed;
    public float lightPower;
    public float lightPowerO;
    public float silentPower;
    public float silentPowerO;

    protected Vec3 pilotVelocity = Vec3.ZERO;
    private float yawVelocity = 0.0f;
    private float pitchVelocity = 0.0f;
    private int lastPilotTick = -2;
    private boolean propelledInWater = false;
    private float pendingRiderYaw = 0.0f;
    private int pressureTicks = 0;
    private int jamTicks = 0;
    private boolean lightsManuallyOff = false;
    private boolean wasPiloted = false;

    protected Submarine(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public abstract int getMaxDepth();

    protected abstract double getCruiseSpeed();

    public abstract SubmarineLamp[] getLamps();

    public Steering getSteering() {
        return Steering.MOUSE;
    }

    public boolean isHullUpright() {
        return getSteering() != Steering.MOUSE;
    }

    protected float getGlideTicks() {
        return 12.0f;
    }

    protected float getVerticalGlideTicks() {
        return getGlideTicks();
    }

    protected float getStrafeFactor() {
        return 0.5f;
    }

    protected float getReverseFactor() {
        return 0.5f;
    }

    protected float getVerticalFactor() {
        return 0.8f;
    }

    protected float getTurnSmoothTicks() {
        return 3.5f;
    }

    protected float getMaxPitch() {
        return 75.0f;
    }

    protected float getHelmTurnRate() {
        return 2.0f;
    }

    protected float getHelmTurnResponse() {
        return 0.14f;
    }

    public double getHullPivotHeight() {
        return getBbHeight() * 0.5;
    }

    protected double getSeatHeight() {
        return 0.2;
    }

    protected double getSeatForward() {
        return 0.0;
    }

    public SubmarineLamp getPropeller() {
        return new SubmarineLamp(0, getBbHeight() * 0.4, -getBbWidth() * 0.6);
    }

    public double getBeamRange() {
        return 24.0;
    }

    public float getBeamRadius() {
        return 2.2f;
    }

    public int getAmbientLightLevel() {
        return 9;
    }

    public int getBeamColor() {
        return 0xFFFFFF;
    }

    public float getHelmBeamTilt() {
        return 12.0f;
    }

    protected int getIdleDrainInterval() {
        return 800;
    }

    protected int getLitDrainInterval() {
        return 600;
    }

    public float getMoveSoundPitch() {
        return 1.25f;
    }

    public float getFogBoost() {
        return 1.5f;
    }

    public float getHullWobble() {
        return 1.0f;
    }

    public int getDepth() {
        return (int) (this.level().getSeaLevel() - this.getY());
    }

    public boolean isBeyondMaxDepth() {
        return getDepth() > getMaxDepth();
    }

    public int getPressureExcess() {
        return Math.max(0, getDepth() - getMaxDepth());
    }

    public float getLightPower(float partialTick) {
        return Mth.lerp(partialTick, lightPowerO, lightPower);
    }

    public float getSilentPower(float partialTick) {
        return Mth.lerp(partialTick, silentPowerO, silentPower);
    }

    public int getLightColor(float partialTick) {
        return FastColor.ARGB32.lerp(getSilentPower(partialTick), 0xFF000000 | getBeamColor(), 0xFF000000 | SILENT_LIGHT_COLOR);
    }

    public Vec3 getBeamDirection(float partialTick) {
        float yaw = this.getViewYRot(partialTick);
        float pitch = getSteering() == Steering.HELM ? getHelmBeamTilt() : this.getViewXRot(partialTick);
        return Vec3.directionFromRotation(pitch, yaw);
    }

    public Vec3 toWorld(SubmarineLamp local, float partialTick) {
        float yaw = this.getViewYRot(partialTick);
        float pitch = isHullUpright() ? 0.0f : this.getViewXRot(partialTick);
        double pivot = getHullPivotHeight();
        Vec3 offset = new Vec3(-local.right(), local.up() - pivot, local.forward())
                .xRot(-pitch * Mth.DEG_TO_RAD)
                .yRot(-yaw * Mth.DEG_TO_RAD);
        return this.getPosition(partialTick).add(0, pivot, 0).add(offset);
    }

    public Vec3 getLampWorldPosition(SubmarineLamp lamp, float partialTick) {
        double pivot = getHullPivotHeight();
        Vec3 offset = new Vec3(-lamp.right(), lamp.up() - pivot, lamp.forward())
                .zRot(getRenderRoll(partialTick) * Mth.DEG_TO_RAD)
                .xRot(-getRenderPitch(partialTick) * Mth.DEG_TO_RAD)
                .yRot(-this.getViewYRot(partialTick) * Mth.DEG_TO_RAD);
        return this.getPosition(partialTick).add(0, pivot, 0).add(offset);
    }

    public Vec3 getLampDirection(SubmarineLamp lamp, float partialTick) {
        float pitch = getSteering() == Steering.HELM ? getHelmBeamTilt() : this.getViewXRot(partialTick);
        return new Vec3(0, 0, 1)
                .yRot(-lamp.spread() * Mth.DEG_TO_RAD)
                .xRot(-pitch * Mth.DEG_TO_RAD)
                .yRot(-this.getViewYRot(partialTick) * Mth.DEG_TO_RAD);
    }

    public float getRenderPitch(float partialTick) {
        if (isHullUpright()) return Mth.lerp(partialTick, visualPitchO, visualPitch);
        return this.getViewXRot(partialTick);
    }

    public float getRenderRoll(float partialTick) {
        return Mth.lerp(partialTick, visualRollO, visualRoll);
    }

    public float getPropellerAngle(float partialTick) {
        return Mth.lerp(partialTick, propellerAngleO, propellerAngle);
    }

    public void setOff(boolean isOff) {
        this.entityData.set(IS_OFF, isOff);
    }

    public boolean isOff() {
        return this.entityData.get(IS_OFF) || isJammed();
    }

    public boolean isJammed() {
        return this.entityData.get(JAMMED);
    }

    public void jam(int ticks) {
        this.jamTicks = Math.max(this.jamTicks, ticks);
        if (!isJammed()) this.entityData.set(JAMMED, true);
    }

    private void tickJam() {
        if (this.level().isClientSide) {
            if (isJammed() && this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                        this.getRandomX(0.6D), this.getRandomY(), this.getRandomZ(0.6D),
                        this.random.nextGaussian() * 0.15D, this.random.nextGaussian() * 0.15D, this.random.nextGaussian() * 0.15D);
            }
            return;
        }
        if (jamTicks > 0 && --jamTicks == 0) this.entityData.set(JAMMED, false);
    }

    public void setLightOn(boolean isLightOn) {
        if (isLightOn == this.isLightOn()) return;
        if (isLightOn) this.entityData.set(SILENT_LIGHTS, false);
        this.entityData.set(IS_LIGHT_ON, isLightOn);
        float pitch = (float) OWUtils.generateRandomInterval(0.9, 1.1);
        this.playSound(OWSounds.SUBMARINE_SWITCH_LIGHT.get(), 1.0f, pitch);
    }

    public void toggleLightsByPilot() {
        if (isOff()) return;
        if (isLightOn() && !isLightSilent()) {
            setLightSilent(true);
            return;
        }
        boolean on = !isLightOn();
        setLightOn(on);
        lightsManuallyOff = !on;
    }

    public void setLightSilent(boolean silent) {
        if (!isLightOn() || silent == isLightSilent()) return;
        this.entityData.set(SILENT_LIGHTS, silent);
        this.playSound(OWSounds.SUBMARINE_SWITCH_LIGHT.get(), 0.6f, silent ? 0.7f : 1.0f);
    }

    public boolean isLightSilent() {
        return isLightOn() && this.entityData.get(SILENT_LIGHTS);
    }

    public boolean isLightOn() {
        return this.entityData.get(IS_LIGHT_ON);
    }

    public void setEnergy(float energy) {
        this.entityData.set(ENERGY, energy);
    }

    public float getEnergy() {
        return this.entityData.get(ENERGY);
    }

    public float getDisplayedEnergy() {
        return isJammed() ? 0f : getEnergy();
    }

    public boolean isAlimentedByBattery1() {
        return this.entityData.get(BATTERY_1);
    }

    public boolean isAlimentedByBattery2() {
        return this.entityData.get(BATTERY_2);
    }

    public ItemStack getItemInSlot(int slot) {
        if (slot < this.itemStackHandlerSeaBug.getSlots()) {
            return this.itemStackHandlerSeaBug.getStackInSlot(slot);
        }
        return ItemStack.EMPTY;
    }

    private static int remainingCharge(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(OWItems.BATTERY.get())) return 0;
        return Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
    }

    private void tickBatteries() {
        ItemStack first = getItemInSlot(BATTERY_SLOT_1);
        ItemStack second = getItemInSlot(BATTERY_SLOT_2);
        boolean hasFirst = first.is(OWItems.BATTERY.get());
        boolean hasSecond = second.is(OWItems.BATTERY.get());
        if (isAlimentedByBattery1() != hasFirst) this.entityData.set(BATTERY_1, hasFirst);
        if (isAlimentedByBattery2() != hasSecond) this.entityData.set(BATTERY_2, hasSecond);

        float energy = (remainingCharge(first) + remainingCharge(second)) / (float) BATTERY_DIVISOR;
        if (getEnergy() != energy) setEnergy(energy);
        setOff(energy <= 0);

        boolean working = getControllingPassenger() != null || isLightOn();
        int interval = isLightOn() ? getLitDrainInterval() : getIdleDrainInterval();
        if (!working || this.tickCount % interval != 0) return;

        if (remainingCharge(first) > 0) {
            first.setDamageValue(first.getDamageValue() + 1);
        } else if (remainingCharge(second) > 0) {
            second.setDamageValue(second.getDamageValue() + 1);
        }
    }

    private void tickPressure() {
        Player rider = getControllingPassenger() instanceof Player p ? p : null;
        boolean immune = rider != null && rider.isCreative();
        int excess = getPressureExcess();

        if (this.level().isClientSide) {
            if (excess > 0 && !immune && rider != null) {
                SubmarineClient.onPressure(this, rider, excess);
            }
            return;
        }

        if (excess <= 0 || immune) {
            pressureTicks = 0;
            return;
        }

        int interval = Math.max(5, 40 - excess * 3);
        if (++pressureTicks >= interval) {
            pressureTicks = 0;
            this.invulnerableTime = 0;
            DamageSource crush = OWDamageSources.createWaterPressureDamage((ServerLevel) this.level());
            this.hurt(crush, this.getMaxHealth() * (0.02f + excess * 0.004f));
            this.invulnerableTime = 0;
        }
    }

    private void tickAutoLights() {
        LivingEntity pilot = getControllingPassenger();
        boolean piloted = pilot != null;
        if (!piloted && wasPiloted) lightsManuallyOff = false;
        wasPiloted = piloted;
        if (!piloted || isOff() || isLightOn() || lightsManuallyOff || !isInWater()) return;
        if (this.tickCount % 10 != 0) return;
        BlockPos eye = BlockPos.containing(this.getX(), this.getY() + getBbHeight() * 0.6, this.getZ());
        if (this.level().getMaxLocalRawBrightness(eye) <= AUTO_LIGHT_BRIGHTNESS) {
            setLightOn(true);
        }
    }

    private void tickVisuals() {
        Vec3 moved = this.position().subtract(this.xo, this.yo, this.zo);
        float speed = (float) moved.length();
        lastSpeed = speed;

        lightPowerO = lightPower;
        lightPower = Mth.approach(lightPower, isLightOn() && !isOff() ? 1.0f : 0.0f, 0.25f);

        silentPowerO = silentPower;
        float silentTarget = this.entityData.get(SILENT_LIGHTS) ? 1.0f : 0.0f;
        silentPower = lightPowerO <= 0.0f ? silentTarget : Mth.approach(silentPower, silentTarget, 0.15f);
        if (lightPowerO <= 0.0f) silentPowerO = silentPower;

        propellerAngleO = propellerAngle;
        propellerSpin += (getPropellerSpinTarget(speed) - propellerSpin) * 0.08f;
        propellerAngle += propellerSpin;
        if (propellerAngle > Mth.TWO_PI * 8) {
            propellerAngle -= Mth.TWO_PI * 8;
            propellerAngleO -= Mth.TWO_PI * 8;
        }

        visualRollO = visualRoll;
        visualPitchO = visualPitch;
        float yawDelta = Mth.wrapDegrees(this.getYRot() - this.yRotO);
        float rollGain = switch (getSteering()) {
            case MOUSE -> 1.2f;
            case HELM -> 3.0f;
            case WALK -> 0.0f;
        };
        float rollTarget = Mth.clamp(yawDelta * rollGain, -9.0f, 9.0f);
        float pitchTarget = getSteering() == Steering.HELM ? Mth.clamp((float) -moved.y * 45.0f, -7.0f, 7.0f) : 0.0f;
        visualRoll += (rollTarget - visualRoll) * 0.08f;
        visualPitch += (pitchTarget - visualPitch) * 0.06f;
        tickMotionVisuals(moved);

        if (!isInWater()) return;

        spawnPropellerBubbles(moved, speed);

        float damage = 1.0f - this.getHealth() / this.getMaxHealth();
        if (damage > 0.6f && this.random.nextFloat() < (damage - 0.6f) * 1.5f) {
            this.level().addParticle(ParticleTypes.BUBBLE_COLUMN_UP,
                    this.getRandomX(0.5), this.getY() + this.random.nextDouble() * getBbHeight(), this.getRandomZ(0.5),
                    0, 0.05, 0);
        }
    }

    protected void tickMotionVisuals(Vec3 moved) {
    }

    protected float getPropellerSpinTarget(float speed) {
        if (isOff()) return 0.0f;
        return Mth.clamp(speed * 3.5f, 0.0f, 1.2f) + (getControllingPassenger() != null ? 0.08f : 0.0f);
    }

    protected void spawnPropellerBubbles(Vec3 moved, float speed) {
        if (speed <= 0.04f || this.random.nextFloat() >= Math.min(1.0f, speed * 3.0f)) return;
        Vec3 prop = toWorld(getPropeller(), 1.0f);
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(ParticleTypes.BUBBLE,
                    prop.x + this.random.nextGaussian() * 0.25, prop.y + this.random.nextGaussian() * 0.25, prop.z + this.random.nextGaussian() * 0.25,
                    -moved.x * 0.5, -moved.y * 0.5 + 0.02, -moved.z * 0.5);
        }
    }

    @Override
    public void tick() {
        super.tick();
        tickJam();

        if (isOff() && isLightOn() && !this.level().isClientSide) setLightOn(false);
        this.setSaddle(!isOff());
        setNoGravity(isInWater());

        if (!isOff()) refillPilotAir();

        if (!this.level().isClientSide) {
            tickBatteries();
            tickAutoLights();
            if (getControllingPassenger() == null && Math.abs(this.getXRot()) > 0.5f) {
                this.setXRot(this.getXRot() * 0.9f);
            }
        } else {
            tickVisuals();
        }

        tickPressure();
        showSubmarine(15);
    }

    private void refillPilotAir() {
        for (Entity passenger : this.getPassengers()) {
            if (passenger instanceof LivingEntity living && living.isUnderWater() && living.getAirSupply() < living.getMaxAirSupply()) {
                living.setAirSupply(Math.min(living.getAirSupply() + 5, living.getMaxAirSupply()));
            }
        }
    }

    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
        double reach = getBbWidth() + (isLightOn() ? getBeamRange() : 0.0);
        return super.getBoundingBoxForCulling().inflate(reach);
    }

    public void showSubmarine(int distance) {
        UUID ownerUUID = this.getOwnerUUID();
        if (ownerUUID == null) return;

        List<Player> players = level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(distance));
        boolean ownerFound = false;
        for (Player player : players) {
            if (player.getUUID().equals(ownerUUID)) {
                ownerFound = true;
                break;
            }
        }
        this.setSitting(!ownerFound);
    }

    @Override
    public Vec2 getRiddenRotation(LivingEntity livingEntity) {
        return new Vec2(this.getXRot(), this.getYRot());
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 input) {
        return Vec3.ZERO;
    }

    @Override
    public void tickRidden(Player player, Vec3 vec3) {
        super.tickRidden(player, vec3);

        if (this.isControlledByLocalInstance()) {
            if (this.tickCount - lastPilotTick > 1) resetPiloting();
            lastPilotTick = this.tickCount;
            if (getSteering() == Steering.HELM) {
                this.setXRot(0.0f);
            } else {
                steerTowardLook(player);
            }
            if (this.level().isClientSide()) SubmarineClient.tickPiloting(this, player);
        } else {
            this.yBodyRot = this.yHeadRot = this.getYRot();
        }
        player.resetFallDistance();
    }

    private void resetPiloting() {
        pilotVelocity = Vec3.ZERO;
        yawVelocity = 0.0f;
        pitchVelocity = 0.0f;
        turnVelocity = 0.0f;
        propelledInWater = false;
    }

    private void steerTowardLook(Player player) {
        if (isOff()) {
            yawVelocity = 0.0f;
            pitchVelocity = 0.0f;
            return;
        }
        float omega = 2.0f / getTurnSmoothTicks();
        float decay = 1.0f / (1.0f + omega + 0.48f * omega * omega + 0.235f * omega * omega * omega);

        float yawGap = Mth.wrapDegrees(this.getYRot() - player.getYRot());
        float yawPull = yawVelocity + omega * yawGap;
        yawVelocity = (yawVelocity - omega * yawPull) * decay;
        float newYaw = this.getYRot() - yawGap + (yawGap + yawPull) * decay;

        float targetPitch = Mth.clamp(player.getXRot(), -getMaxPitch(), getMaxPitch());
        float pitchGap = this.getXRot() - targetPitch;
        float pitchPull = pitchVelocity + omega * pitchGap;
        pitchVelocity = (pitchVelocity - omega * pitchPull) * decay;

        this.setXRot(targetPitch + (pitchGap + pitchPull) * decay);
        this.setYRot(newYaw);
        this.yBodyRot = this.yHeadRot = newYaw;
    }

    public void steerHelm(float turn) {
        float speedFactor = 0.55f + 0.45f * (float) Math.min(1.0, pilotVelocity.length() / getCruiseSpeed());
        turnVelocity += (turn * getHelmTurnRate() * speedFactor - turnVelocity) * getHelmTurnResponse();
        if (turn == 0.0f && Math.abs(turnVelocity) < 0.02f) turnVelocity = 0.0f;
        if (turnVelocity == 0.0f) return;

        float newYaw = this.getYRot() + turnVelocity;
        this.setYRot(newYaw);
        this.yBodyRot = this.yHeadRot = newYaw;
        pendingRiderYaw += turnVelocity;
        pilotVelocity = pilotVelocity.yRot(-turnVelocity * HELM_GRIP * Mth.DEG_TO_RAD);
    }

    public void propel(float forward, float strafe, float rise) {
        if (!this.isAlive()) return;
        absorbCollisions();

        if (!this.isInWater()) {
            if (propelledInWater) this.setDeltaMovement(pilotVelocity);
            propelledInWater = false;
            pilotVelocity = this.getDeltaMovement();
            return;
        }
        propelledInWater = true;

        double submersion = Math.min(1.0, this.getFluidHeight(FluidTags.WATER) / this.getBbHeight());
        Vec3 thrust = thrustVelocity(forward, strafe, rise);
        if (thrust.y > 0) {
            thrust = thrust.multiply(1.0, Mth.clamp((submersion - FLOAT_SUBMERSION) / SURFACE_FADE, 0.0, 1.0), 1.0);
        }

        double keep = Math.exp(-1.0 / getGlideTicks());
        double keepVertical = Math.exp(-1.0 / getVerticalGlideTicks());
        Vec3 velocity = pilotVelocity.multiply(keep, keepVertical, keep).add(thrust.multiply(1.0 - keep, 1.0 - keepVertical, 1.0 - keep));
        double speed = velocity.length();
        double limit = getCruiseSpeed() * OVERSPEED_RATIO;
        if (speed > limit) {
            velocity = velocity.scale(Mth.lerp(0.2, 1.0, limit / speed));
        } else if (forward == 0.0f && strafe == 0.0f && rise == 0.0f) {
            velocity = speed <= COAST_FRICTION ? Vec3.ZERO : velocity.scale(1.0 - COAST_FRICTION / speed);
        }
        if (submersion < FLOAT_SUBMERSION) {
            velocity = velocity.add(0, -SURFACE_WEIGHT * (1.0 - submersion / FLOAT_SUBMERSION), 0);
        }

        pilotVelocity = velocity;
        this.setDeltaMovement(velocity);
    }

    private Vec3 thrustVelocity(float forward, float strafe, float rise) {
        double length = Math.sqrt(forward * forward + strafe * strafe + rise * rise);
        if (length == 0.0) return Vec3.ZERO;
        double power = getCruiseSpeed() / Math.max(1.0, length);
        return new Vec3(
                -strafe * getStrafeFactor() * power,
                rise * getVerticalFactor() * power,
                forward * (forward < 0 ? getReverseFactor() : 1.0f) * power)
                .xRot(-this.getXRot() * Mth.DEG_TO_RAD)
                .yRot(-this.getYRot() * Mth.DEG_TO_RAD);
    }

    protected void absorbCollisions() {
        Vec3 left = this.getDeltaMovement();
        if (this.horizontalCollision) {
            pilotVelocity = new Vec3(left.x == 0 ? 0 : pilotVelocity.x, pilotVelocity.y, left.z == 0 ? 0 : pilotVelocity.z);
        }
        if (this.verticalCollision) {
            pilotVelocity = new Vec3(pilotVelocity.x, 0, pilotVelocity.z);
        }
    }

    public boolean isEngineAudible(float forward, float strafe, float rise) {
        boolean thrusting = forward != 0.0f || strafe != 0.0f || rise != 0.0f;
        return this.isInWater() && (thrusting || getPilotSpeed() > getCruiseSpeed() * 0.3);
    }

    public double getPilotSpeed() {
        return pilotVelocity.length();
    }

    public double cruiseSpeed() {
        return getCruiseSpeed();
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger)) return;
        float yaw = this.getYRot();
        Vec3 seat = new Vec3(0, getSeatHeight(), getSeatForward()).yRot(-yaw * Mth.DEG_TO_RAD);
        passenger.fallDistance = 0f;
        function.accept(passenger, this.getX() + seat.x, this.getY() + seat.y, this.getZ() + seat.z);

        if (pendingRiderYaw != 0.0f && passenger == this.getControllingPassenger()) {
            passenger.setYRot(passenger.getYRot() + pendingRiderYaw);
            passenger.setYHeadRot(passenger.getYHeadRot() + pendingRiderYaw);
            pendingRiderYaw = 0.0f;
            clampPassengerYaw(passenger);
        }
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        if (getSteering() == Steering.HELM) clampPassengerYaw(passenger);
    }

    private void clampPassengerYaw(Entity passenger) {
        if (getSteering() != Steering.HELM) return;
        float relative = Mth.wrapDegrees(passenger.getYRot() - this.getYRot());
        float clamped = Mth.clamp(relative, -120.0f, 120.0f);
        passenger.yRotO += clamped - relative;
        passenger.setYRot(passenger.getYRot() + clamped - relative);
        passenger.setYHeadRot(passenger.getYRot());
    }

    @Override
    public boolean usesAggressiveTaming() {
        return false;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity living) {
        this.isPlayingMoveSound = false;
        return super.getDismountLocationForPassenger(living);
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        float pitch = (float) OWUtils.generateRandomInterval(0.9, 1.1) * Math.min(1.0f, getMoveSoundPitch());
        this.playSound(SoundEvents.GLASS_BREAK, 1.0f, pitch);
        return super.hurt(damageSource, amount);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        this.isPlayingMoveSound = false;
        if (this.level().isClientSide) return;
        for (int slot = 0; slot <= LAST_MODULE_SLOT; slot++) {
            ItemStack stack = getItemInSlot(slot);
            if (!stack.isEmpty()) {
                this.spawnAtLocation(stack.copy());
                this.itemStackHandlerSeaBug.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    @Override
    public boolean canDrownInFluidType(FluidType type) {
        return false;
    }

    @Override
    public boolean isPushedByFluid(FluidType type) {
        return false;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        this.setSaddle(true);
        if (!this.level().isClientSide && this.getOwnerUUID() == null) this.setOwnerUUID(player.getUUID());
        player.startRiding(this);
        return super.mobInteract(player, hand);
    }

    @Override
    public void onInsideBubbleColumn(boolean b) {
        if (!isVehicle()) {
            super.onAboveBubbleCol(b);
        }
        this.resetFallDistance();
    }

    @Override
    public void onAboveBubbleCol(boolean b) {
        if (!isVehicle()) {
            super.onAboveBubbleCol(b);
        }
    }

    @Override
    public boolean canFightInArena() {
        return false;
    }

    @Override
    public boolean addEffect(MobEffectInstance mobEffectInstance, @Nullable Entity entity) {
        if (mobEffectInstance.getEffect() == MobEffects.GLOWING) {
            return super.addEffect(mobEffectInstance, entity);
        }
        return false;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    public float getEntityScale() {
        return 0;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_LIGHT_ON, false);
        builder.define(SILENT_LIGHTS, false);
        builder.define(ENERGY, 0.0f);
        builder.define(IS_OFF, false);
        builder.define(JAMMED, false);
        builder.define(BATTERY_1, false);
        builder.define(BATTERY_2, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("isLightOn", this.isLightOn());
        tag.putBoolean("silentLights", this.isLightSilent());
        tag.putBoolean("isOff", this.entityData.get(IS_OFF));
        tag.putFloat("getEnergy", this.getEnergy());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(IS_LIGHT_ON, tag.getBoolean("isLightOn"));
        this.entityData.set(SILENT_LIGHTS, tag.getBoolean("silentLights"));
        this.entityData.set(IS_OFF, tag.getBoolean("isOff"));
        this.entityData.set(ENERGY, tag.getFloat("getEnergy"));
    }

    @Override
    protected int experienceRewardMin() {
        return 0;
    }

    @Override
    protected int experienceRewardMax() {
        return 0;
    }
}
