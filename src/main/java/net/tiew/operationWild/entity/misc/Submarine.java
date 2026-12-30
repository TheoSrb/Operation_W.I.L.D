package net.tiew.operationWild.entity.misc;

import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.tiew.operationWild.core.OWDamageSources;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.entity.IOWWaypointEntity;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.OWEntityUtils;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.item.custom.CrabClawWrenchItem;
import net.tiew.operationWild.item.custom.SeaTitanArmItem;
import net.tiew.operationWild.item.custom.SubmarineModuleItem;
import net.tiew.operationWild.screen.entity.submarine.SubmarineInventoryMenu;
import net.tiew.operationWild.sound.OWSounds;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public abstract class Submarine extends OWEntity implements IOWWaypointEntity, OWEntityUtils {

    public enum Steering { MOUSE, HELM, WALK }

    public static final int HOLD_COLUMNS = 9;
    public static final int MODULE_SLOTS = 4;
    private static final String INVENTORY_TAG = "SubmarineInventory";
    private static final String LEGACY_INVENTORY_TAG = "itemStackHandlerSeaBug";
    private static final int AUTO_LIGHT_BRIGHTNESS = 4;
    private static final double FLOAT_SUBMERSION = 0.4;
    private static final double SURFACE_FADE = 0.3;
    private static final double SURFACE_WEIGHT = 0.03;
    private static final double COAST_FRICTION = 0.003;
    private static final double OVERSPEED_RATIO = 1.25;
    private static final float HELM_GRIP = 0.6f;
    private static final int SILENT_LIGHT_COLOR = 0xFF5A1C;

    public static final int SECOND_HULL_FACTOR = 2;
    private static final int INSULATION_JAM_DIVISOR = 2;
    private static final float POWER_SAVER_DRAIN = 0.7f;
    private static final float RACING_DRAIN = 1.5f;
    private static final float SILENT_LIGHT_DRAIN = 5.0f;
    private static final double RACING_SPEED = 1.2;
    private static final double LONG_RANGE_FACTOR = 1.5;
    private static final double CRASH_MIN_RATIO = 0.5;
    private static final float CRASH_FULL_SPEED_DAMAGE = 0.12f;
    private static final int CRASH_COOLDOWN = 10;
    private static final double PILOT_EYE_HEIGHT = 1.62;
    private static final double THROW_SPEED = 1.3;
    private static final double THROW_SINK = 0.25;
    private static final int TURBINE_INTERVAL = 60;
    private static final int REPAIR_DELAY = 200;
    private static final int REPAIR_INTERVAL = 20;
    private static final int REPAIR_DRAIN_INTERVAL = 60;
    private static final float REPAIR_RATIO = 0.01f;
    private static final float STEAM_PURGE_ENERGY = 20.0f;
    private static final int STEAM_TICKS = 16;
    private static final int STEAM_VENTS = 8;
    private static final double STEAM_SPEED = 0.35;

    private static final EntityDataAccessor<Boolean> IS_LIGHT_ON = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SILENT_LIGHTS = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_OFF = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> ENERGY = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> MODULES = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> FIRST_ABILITY_READY = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> SECOND_ABILITY_READY = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> THIRD_ABILITY_READY = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> JAMMED = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.BOOLEAN);

    public static final int ASSEMBLY_TICKS = 50;
    private static final int ASSEMBLY_SPARKS = 10;
    private static final int ASSEMBLY_HAMMER_INTERVAL = 8;
    private static final float ASSEMBLY_START_SCALE = 0.2f;
    private static final EntityDataAccessor<Integer> ASSEMBLY = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.INT);

    private final ItemStackHandler inventory = new ItemStackHandler(getFirstArmSlot() + getArmSlots()) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot < getBatteryCount()) return stack.is(OWItems.BATTERY.get());
            if (slot < getFirstModuleSlot()) return true;
            if (slot < getFirstExtraHoldSlot()) return canInstall(slot, stack);
            return slot < getFirstArmSlot() ? hasExtraHold() : canFitArm(slot, stack);
        }
    };

    public float turnVelocity = 0.0f;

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
    private boolean heldBySquid = false;
    private float forcedLightPower = -1.0f;
    private boolean propelledInWater = false;
    private float pendingRiderYaw = 0.0f;
    private int pressureTicks = 0;
    private int jamTicks = 0;
    private int steamTicks = 0;
    private int lastHurtTick = -REPAIR_DELAY;
    private int lastCrashTick = -CRASH_COOLDOWN;
    private boolean lightsManuallyOff = false;
    private boolean wasPiloted = false;

    protected Submarine(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    protected abstract int getBaseMaxDepth();

    protected int getReinforcedDepthBonus() {
        return 0;
    }

    public int getMaxDepth() {
        if (hasModule(SubmarineModule.HULL_REINFORCEMENT_2)) return getBaseMaxDepth() + getReinforcedDepthBonus() * SECOND_HULL_FACTOR;
        return getBaseMaxDepth() + (hasModule(SubmarineModule.HULL_REINFORCEMENT_1) ? getReinforcedDepthBonus() : 0);
    }

    public boolean supportsModule(SubmarineModule module) {
        return module.fits(this.getType());
    }

    public boolean hasModule(SubmarineModule module) {
        return (this.entityData.get(MODULES) & module.bit()) != 0;
    }

    @Nullable
    public SubmarineModule getAbility(int slot) {
        for (SubmarineModule module : SubmarineModule.values()) {
            if (module.getAbilitySlot() == slot && hasModule(module)) return module;
        }
        return null;
    }

    public float getAbilityCooldown(SubmarineModule module, float partialTick) {
        long ready = this.entityData.get(abilityKey(module.getAbilitySlot()));
        return Mth.clamp((ready - this.level().getGameTime() - partialTick) / module.getCooldown(), 0.0f, 1.0f);
    }

    private static EntityDataAccessor<Long> abilityKey(int slot) {
        return switch (slot) {
            case 0 -> FIRST_ABILITY_READY;
            case 1 -> SECOND_ABILITY_READY;
            default -> THIRD_ABILITY_READY;
        };
    }

    public boolean isInOperatingMedium() {
        return this.isInWater();
    }

    public void useAbility(int slot) {
        if (slot < 0 || slot >= SubmarineModule.ABILITY_SLOTS) return;
        SubmarineModule module = getAbility(slot);
        long now = this.level().getGameTime();
        if (module == null || isOff() || !this.isAlive() || !isInOperatingMedium() || this.entityData.get(abilityKey(slot)) > now) return;
        if (module == SubmarineModule.STEAM_PURGE) {
            if (!(this.getVehicle() instanceof ColossalSquidEntity squid) || !spendEnergy(STEAM_PURGE_ENERGY)) return;
            this.entityData.set(abilityKey(slot), now + module.getCooldown());
            purgeSteam(squid);
            return;
        }
        this.entityData.set(abilityKey(slot), now + module.getCooldown());
        triggerAbility(module);
    }

    public boolean isAbilityArmed(int slot) {
        boolean purging = isInSquidGrasp() && hasModule(SubmarineModule.STEAM_PURGE);
        return switch (slot) {
            case 0 -> !purging;
            case 1 -> true;
            default -> purging;
        };
    }

    public boolean hasSteamPressure() {
        return !isOff() && getEnergy() >= STEAM_PURGE_ENERGY;
    }

    private void purgeSteam(ColossalSquidEntity squid) {
        this.playSound(SoundEvents.FIRE_EXTINGUISH, 2.5f, 0.55f);
        this.playSound(SoundEvents.LAVA_EXTINGUISH, 2.0f, 0.7f);
        squid.scaldBySteam(this);
    }

    private void tickSteam() {
        if (steamTicks <= 0) return;
        steamTicks--;
        Vec3 drift = this.getDeltaMovement();
        for (int vent = 0; vent < STEAM_VENTS; vent++) {
            Vec3 out = Vec3.directionFromRotation(0.0f, this.getYRot() + (vent + 0.5f) * 360.0f / STEAM_VENTS);
            Vec3 from = this.position().add(out.scale(getBbWidth() * 0.55)).add(0, getBbHeight() * (vent % 2 == 0 ? 0.35 : 0.7), 0);
            for (int puff = 0; puff < 3; puff++) {
                double speed = STEAM_SPEED * (0.6 + this.random.nextDouble() * 0.8);
                double x = out.x * speed + drift.x + this.random.nextGaussian() * 0.04;
                double y = out.y * speed + drift.y + this.random.nextGaussian() * 0.05;
                double z = out.z * speed + drift.z + this.random.nextGaussian() * 0.04;
                this.level().addParticle(puff == 0 ? ParticleTypes.BUBBLE : ParticleTypes.CLOUD, from.x, from.y, from.z, x, y, z);
            }
        }
    }

    protected void triggerAbility(SubmarineModule module) {
    }

    protected void onAbilityUsed(SubmarineModule module) {
    }

    protected void playSonarPing(float pitch) {
        this.playSound(SoundEvents.CONDUIT_AMBIENT_SHORT, 1.2f, 1.5f * pitch);
        this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, 0.6f * pitch);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!this.level().isClientSide || this.tickCount <= 2) return;
        for (int slot = 0; slot < SubmarineModule.ABILITY_SLOTS; slot++) {
            SubmarineModule module = abilityKey(slot).equals(key) ? getAbility(slot) : null;
            if (module == SubmarineModule.STEAM_PURGE) {
                steamTicks = STEAM_TICKS;
                SubmarineClient.onSteamPurge(this);
            } else if (module != null) {
                onAbilityUsed(module);
            }
        }
    }

    public boolean isHiddenFrom(Mob hunter) {
        return false;
    }

    public boolean broadcastsPosition() {
        return false;
    }

    public double getLureFactor() {
        return hasModule(SubmarineModule.LONG_RANGE_LIGHTS) ? LONG_RANGE_FACTOR : 1.0;
    }

    protected abstract double getBaseCruiseSpeed();

    protected double getCruiseSpeed() {
        return getBaseCruiseSpeed() * (hasModule(SubmarineModule.RACING_PROPELLER) ? RACING_SPEED : 1.0);
    }

    public abstract SubmarineLamp[] getLamps();

    public abstract int getBatteryCount();

    public abstract int getHoldRows();

    public abstract int getPreviewScale();

    public int getExtraHoldSlots() {
        return 0;
    }

    public int getArmSlots() {
        return 0;
    }

    protected boolean canFitArm(int slot, ItemStack stack) {
        return SeaTitanArmItem.armOf(stack) != null;
    }

    protected boolean isSteeringFrozen() {
        return false;
    }

    protected void fitDefaultArms() {
    }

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

    public double getPilotEyeHeight() {
        return getSeatHeight() + PILOT_EYE_HEIGHT;
    }

    public double getPilotEyeForward() {
        return getSeatForward();
    }

    public double getWindowDistance() {
        return 0.9;
    }

    public boolean isColossalSquidPrey() {
        return true;
    }

    public boolean isInSquidGrasp() {
        return this.getVehicle() instanceof ColossalSquidEntity;
    }

    public void forceLightPower(float power) {
        this.forcedLightPower = power;
    }

    public static Vec3 throwVelocity(float squidYaw) {
        return Vec3.directionFromRotation(0f, squidYaw).scale(THROW_SPEED).add(0, -THROW_SINK, 0);
    }

    public SubmarineLamp getPropeller() {
        return new SubmarineLamp(0, getBbHeight() * 0.4, -getBbWidth() * 0.6);
    }

    protected double getBaseBeamRange() {
        return 24.0;
    }

    public double getBeamRange() {
        return getBaseBeamRange() * (hasModule(SubmarineModule.LONG_RANGE_LIGHTS) ? LONG_RANGE_FACTOR : 1.0);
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
        int duration = hasModule(SubmarineModule.ELECTRIC_INSULATION) ? ticks / INSULATION_JAM_DIVISOR : ticks;
        this.jamTicks = Math.max(this.jamTicks, duration);
        if (!isJammed()) this.entityData.set(JAMMED, true);
    }

    private void tickJam() {
        if (this.level().isClientSide) {
            tickSteam();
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
        if (isLightOn() && !isLightSilent() && hasModule(SubmarineModule.SILENT_LIGHTS)) {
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

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public float getBatteryCharge(int slot) {
        ItemStack battery = inventory.getStackInSlot(slot);
        if (!battery.is(OWItems.BATTERY.get())) return 0.0f;
        return 1.0f - battery.getDamageValue() / (float) battery.getMaxDamage();
    }

    public float getStoredEnergy() {
        float charge = 0.0f;
        for (int slot = 0; slot < getBatteryCount(); slot++) charge += getBatteryCharge(slot);
        return 100.0f * charge / getBatteryCount();
    }

    public int getFirstModuleSlot() {
        return getBatteryCount() + getHoldRows() * HOLD_COLUMNS;
    }

    public int getFirstExtraHoldSlot() {
        return getFirstModuleSlot() + MODULE_SLOTS;
    }

    public int getFirstArmSlot() {
        return getFirstExtraHoldSlot() + getExtraHoldSlots();
    }

    public boolean hasExtraHold() {
        return getExtraHoldSlots() > 0 && (installedModules(-1) & SubmarineModule.EXTENDED_HOLD.bit()) != 0;
    }

    public boolean canRemoveModule(int slot) {
        if (SubmarineModuleItem.moduleOf(inventory.getStackInSlot(slot)) != SubmarineModule.EXTENDED_HOLD) return true;
        for (int extra = getFirstExtraHoldSlot(); extra < getFirstArmSlot(); extra++) {
            if (!inventory.getStackInSlot(extra).isEmpty()) return false;
        }
        return true;
    }

    protected boolean isHoldSlot(int slot) {
        return slot >= getBatteryCount() && slot < getFirstModuleSlot() || slot >= getFirstExtraHoldSlot() && slot < getFirstArmSlot();
    }

    protected ItemStack storeInHold(ItemStack stack) {
        ItemStack rest = stack;
        for (boolean merging : new boolean[]{true, false}) {
            for (int slot = 0; slot < getFirstArmSlot() && !rest.isEmpty(); slot++) {
                if (!isHoldSlot(slot) || merging && inventory.getStackInSlot(slot).isEmpty()) continue;
                rest = inventory.insertItem(slot, rest, false);
            }
        }
        return rest;
    }

    private boolean canInstall(int slot, ItemStack stack) {
        SubmarineModule module = SubmarineModuleItem.moduleOf(stack);
        return module != null && supportsModule(module) && (installedModules(slot) & module.exclusionMask()) == 0;
    }

    private int installedModules(int ignoredSlot) {
        int installed = 0;
        for (int slot = getFirstModuleSlot(); slot < getFirstExtraHoldSlot(); slot++) {
            SubmarineModule module = slot == ignoredSlot ? null : SubmarineModuleItem.moduleOf(inventory.getStackInSlot(slot));
            if (module != null) installed |= module.bit();
        }
        return installed;
    }

    private void tickModules() {
        int installed = installedModules(-1);
        if (this.entityData.get(MODULES) != installed) this.entityData.set(MODULES, installed);
        if (isLightSilent() && !hasModule(SubmarineModule.SILENT_LIGHTS)) setLightSilent(false);
        if (hasModule(SubmarineModule.RECHARGE_TURBINE) && this.tickCount % TURBINE_INTERVAL == 0 && isInCurrent()) rechargeBattery();
        if (hasModule(SubmarineModule.AUTO_REPAIR)) tickRepair();
    }

    private void tickRepair() {
        if (isOff() || !this.isAlive() || this.getHealth() >= this.getMaxHealth() || this.tickCount - lastHurtTick < REPAIR_DELAY) return;
        if (this.tickCount % REPAIR_DRAIN_INTERVAL == 0) drainBattery();
        if (this.tickCount % REPAIR_INTERVAL != 0) return;
        this.setHealth(this.getHealth() + this.getMaxHealth() * REPAIR_RATIO);
        ((ServerLevel) this.level()).sendParticles(ParticleTypes.WAX_ON, this.getX(), this.getY(0.5), this.getZ(), 4, getBbWidth() * 0.45, getBbHeight() * 0.35, getBbWidth() * 0.45, 0.0);
    }

    public boolean isHullDamaged() {
        return this.getHealth() < this.getMaxHealth();
    }

    public float getHullRatio() {
        return this.getHealth() / this.getMaxHealth();
    }

    public void repairHull(float amount) {
        if (this.isAlive()) this.setHealth(this.getHealth() + amount);
    }

    private boolean isInCurrent() {
        AABB hull = this.getBoundingBox().deflate(0.1);
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(hull.minX, hull.minY, hull.minZ), BlockPos.containing(hull.maxX, hull.maxY, hull.maxZ))) {
            BlockState state = this.level().getBlockState(pos);
            if (state.is(Blocks.BUBBLE_COLUMN)) return true;
            FluidState fluid = state.getFluidState();
            if (fluid.is(FluidTags.WATER) && !fluid.isSource() && fluid.getFlow(this.level(), pos).lengthSqr() > 0.0) return true;
        }
        return false;
    }

    public boolean rechargeBattery() {
        return rechargeFirst(0, getBatteryCount());
    }

    protected boolean rechargeFirst(int from, int to) {
        for (int slot = from; slot < to; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.is(OWItems.BATTERY.get()) || stack.getDamageValue() <= 0) continue;
            stack.setDamageValue(stack.getDamageValue() - 1);
            return true;
        }
        return false;
    }

    private void tickBatteries() {
        float energy = getStoredEnergy();
        if (getEnergy() != energy) setEnergy(energy);
        setOff(energy <= 0);

        boolean working = getControllingPassenger() != null || isLightOn();
        int interval = Math.round((isLightOn() ? getLitDrainInterval() : getIdleDrainInterval()) / getDrainFactor());
        if (working && this.tickCount % interval == 0) drainBattery();
    }

    private float getDrainFactor() {
        float factor = hasModule(SubmarineModule.POWER_SAVER) ? POWER_SAVER_DRAIN : 1.0f;
        if (hasModule(SubmarineModule.RACING_PROPELLER)) factor *= RACING_DRAIN;
        return isLightSilent() ? factor * SILENT_LIGHT_DRAIN : factor;
    }

    private boolean spendEnergy(float percent) {
        if (getStoredEnergy() < percent) return false;
        int units = Mth.ceil(percent * getBatteryCount() * OWItems.BATTERY.get().getDefaultInstance().getMaxDamage() / 100.0f);
        for (int unit = 0; unit < units; unit++) drainBattery();
        return true;
    }

    protected void drainBattery() {
        for (int slot = 0; slot < getBatteryCount(); slot++) {
            if (getBatteryCharge(slot) <= 0.0f) continue;
            ItemStack battery = inventory.getStackInSlot(slot);
            battery.setDamageValue(battery.getDamageValue() + 1);
            return;
        }
    }

    public void openInventory(ServerPlayer player) {
        String nickname = this.getNickname();
        Component title = nickname == null || nickname.isBlank() ? this.getType().getDescription() : Component.literal(nickname);
        player.openMenu(new SimpleMenuProvider(this, title), buffer -> buffer.writeVarInt(this.getId()));
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new SubmarineInventoryMenu(id, playerInventory, this);
    }

    private void loadInventory(CompoundTag tag) {
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(this.registryAccess(), tag);
        for (int slot = 0; slot < inventory.getSlots(); slot++) inventory.setStackInSlot(slot, ItemStack.EMPTY);
        for (int slot = 0; slot < saved.getSlots(); slot++) {
            ItemStack stack = saved.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            boolean fits = slot < inventory.getSlots() && inventory.getStackInSlot(slot).isEmpty() && inventory.isItemValid(slot, stack);
            if (fits) inventory.setStackInSlot(slot, stack);
            else {
                ItemStack rest = ItemHandlerHelper.insertItem(inventory, stack, false);
                if (!rest.isEmpty() && slot < inventory.getSlots() && inventory.getStackInSlot(slot).isEmpty()) inventory.setStackInSlot(slot, rest);
            }
        }
        if (saved.getSlots() <= getFirstArmSlot()) fitDefaultArms();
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
        lightPower = forcedLightPower >= 0.0f ? forcedLightPower : Mth.approach(lightPower, isLightOn() && !isOff() ? 1.0f : 0.0f, 0.25f);
        forcedLightPower = -1.0f;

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

    public void startAssembly() {
        this.entityData.set(ASSEMBLY, ASSEMBLY_TICKS);
    }

    public boolean isAssembling() {
        return this.entityData.get(ASSEMBLY) > 0;
    }

    public float getAssemblyScale(float partialTick) {
        int left = this.entityData.get(ASSEMBLY);
        if (left <= 0) return 1.0f;
        float progress = Mth.clamp(1.0f - (left - partialTick) / ASSEMBLY_TICKS, 0.0f, 1.0f);
        float eased = 1.0f - (1.0f - progress) * (1.0f - progress);
        return Mth.lerp(eased, ASSEMBLY_START_SCALE, 1.0f);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return !isAssembling() && super.canAddPassenger(passenger);
    }

    private void tickAssembly() {
        int left = this.entityData.get(ASSEMBLY);
        if (left <= 0 || !(level() instanceof ServerLevel server)) return;
        this.entityData.set(ASSEMBLY, left - 1);
        setDeltaMovement(Vec3.ZERO);
        AABB box = getBoundingBox();
        double height = box.minY + box.getYsize() * (1.0 - (double) left / ASSEMBLY_TICKS);
        double radius = box.getXsize() * 0.55;
        for (int spark = 0; spark < ASSEMBLY_SPARKS; spark++) {
            double angle = left * 0.35 + spark * Math.PI * 2.0 / ASSEMBLY_SPARKS;
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX() + Math.cos(angle) * radius, height,
                    getZ() + Math.sin(angle) * radius, 2, 0.05, 0.05, 0.05, 0.1);
        }
        if (left % ASSEMBLY_HAMMER_INTERVAL == 0) {
            playSound(SoundEvents.ANVIL_PLACE, 0.35f, 1.3f + random.nextFloat() * 0.4f);
        }
        if (left == 1) {
            server.sendParticles(ParticleTypes.END_ROD, getX(), box.getCenter().y, getZ(), 50,
                    box.getXsize() * 0.3, box.getYsize() * 0.3, box.getZsize() * 0.3, 0.12);
            server.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, getX(), box.getCenter().y, getZ(), 120,
                    box.getXsize() * 0.4, box.getYsize() * 0.4, box.getZsize() * 0.4, 0.1);
            playSound(SoundEvents.BEACON_ACTIVATE, 1.0f, 1.4f);
        }
    }

    @Override
    public void tick() {
        tickAssembly();
        super.tick();
        tickJam();

        if (isOff() && isLightOn() && !this.level().isClientSide) setLightOn(false);
        this.setSaddle(!isOff());
        setNoGravity(isInWater());

        if (!isOff()) refillPilotAir();

        if (!this.level().isClientSide) {
            tickModules();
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
            if (passenger instanceof LivingEntity living) refillAir(living);
        }
    }

    protected static void refillAir(LivingEntity living) {
        if (!living.isUnderWater() || living.getAirSupply() >= living.getMaxAirSupply()) return;
        living.setAirSupply(Math.min(living.getAirSupply() + 5, living.getMaxAirSupply()));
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
        if (!ownerFound) this.ejectPassengers();
    }

    @Override
    public void setSitting(boolean sitting) {
        super.setSitting(false);
    }

    @Override
    protected boolean isSittingToggleLocked() {
        return true;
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
        if (isInSquidGrasp()) {
            heldBySquid = true;
            resetPiloting();
            lastPilotTick = this.tickCount;
            if (this.level().isClientSide()) SubmarineClient.releaseMoveSound();
            player.resetFallDistance();
            return;
        }

        if (this.isControlledByLocalInstance()) {
            if (this.tickCount - lastPilotTick > 1) resetPiloting();
            lastPilotTick = this.tickCount;
            if (heldBySquid) {
                heldBySquid = false;
                propelledInWater = true;
                pilotVelocity = throwVelocity(this.getYRot() + 180.0f);
                lastCrashTick = this.tickCount;
            }
            if (getSteering() == Steering.HELM) {
                this.setXRot(0.0f);
            } else if (!isSteeringFrozen()) {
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
        Vec3 before = pilotVelocity;
        if (this.horizontalCollision) {
            pilotVelocity = new Vec3(left.x == 0 ? 0 : pilotVelocity.x, pilotVelocity.y, left.z == 0 ? 0 : pilotVelocity.z);
        }
        if (this.verticalCollision) {
            pilotVelocity = new Vec3(pilotVelocity.x, 0, pilotVelocity.z);
        }
        reportCrash(before.distanceTo(pilotVelocity));
    }

    protected boolean suffersCrashes() {
        return true;
    }

    private float crashSeverity(double impactSpeed) {
        double ratio = Math.min(impactSpeed / getBaseCruiseSpeed(), OVERSPEED_RATIO * getCruiseSpeed() / getBaseCruiseSpeed());
        return (float) Math.max(0.0, (ratio - CRASH_MIN_RATIO) / (1.0 - CRASH_MIN_RATIO));
    }

    private boolean startCrashCooldown() {
        if (this.tickCount - lastCrashTick < CRASH_COOLDOWN) return false;
        lastCrashTick = this.tickCount;
        return true;
    }

    private void reportCrash(double impactSpeed) {
        if (!this.level().isClientSide || !suffersCrashes() || !this.isInWater()) return;
        float severity = crashSeverity(impactSpeed);
        if (severity <= 0.0f || !startCrashCooldown()) return;
        SubmarineClient.onCrash(this, (float) impactSpeed, severity);
    }

    public void crash(float impactSpeed) {
        if (!suffersCrashes() || !this.isAlive() || !Float.isFinite(impactSpeed)) return;
        float severity = crashSeverity(impactSpeed);
        if (severity <= 0.0f || !startCrashCooldown()) return;
        this.playSound(SoundEvents.IRON_GOLEM_DAMAGE, Math.min(1.0f, 0.5f + severity * 0.5f), 0.6f);
        if (getControllingPassenger() instanceof Player pilot && pilot.isCreative()) return;
        OWAdvancementAwards.grant(getControllingPassenger(), OWAdvancements.FENDER_BENDER);
        this.hurt(this.damageSources().flyIntoWall(), this.getMaxHealth() * CRASH_FULL_SPEED_DAMAGE * severity);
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
    public boolean hurt(DamageSource damageSource, float amount) {
        float pitch = (float) OWUtils.generateRandomInterval(0.9, 1.1) * Math.min(1.0f, getMoveSoundPitch());
        this.playSound(SoundEvents.GLASS_BREAK, 1.0f, pitch);
        boolean damaged = super.hurt(damageSource, amount);
        if (damaged) lastHurtTick = this.tickCount;
        return damaged;
    }

    @Override
    public void die(DamageSource damageSource) {
        List<Entity> crew = List.copyOf(this.getPassengers());
        super.die(damageSource);
        if (this.level().isClientSide) return;
        if (hasModule(SubmarineModule.EMERGENCY_EJECTION) && this.isInWater()) {
            for (Entity castaway : crew) {
                if (castaway instanceof LivingEntity living) EscapeBubbleEntity.rescue((ServerLevel) this.level(), living, this.position());
            }
        }
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            this.spawnAtLocation(stack.copy());
            inventory.setStackInSlot(slot, ItemStack.EMPTY);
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
        if (player.getItemInHand(hand).getItem() instanceof CrabClawWrenchItem wrench) return wrench.beginRepair(this, player, hand);
        this.setSaddle(true);
        if (!this.level().isClientSide && this.getOwnerUUID() == null) this.setOwnerUUID(player.getUUID());
        if (!player.isSteppingCarefully()) player.startRiding(this);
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
    public boolean canLevelUp() {
        return false;
    }

    @Override
    public boolean canFightInArena() {
        return false;
    }

    @Override
    public boolean canRepresentTribe() {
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
        builder.define(ASSEMBLY, 0);
        builder.define(MODULES, 0);
        builder.define(FIRST_ABILITY_READY, 0L);
        builder.define(SECOND_ABILITY_READY, 0L);
        builder.define(THIRD_ABILITY_READY, 0L);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("isLightOn", this.isLightOn());
        tag.putBoolean("silentLights", this.isLightSilent());
        tag.putBoolean("isOff", this.entityData.get(IS_OFF));
        tag.putFloat("getEnergy", this.getEnergy());
        tag.putLong("firstAbilityReady", this.entityData.get(FIRST_ABILITY_READY));
        tag.putLong("secondAbilityReady", this.entityData.get(SECOND_ABILITY_READY));
        tag.putLong("thirdAbilityReady", this.entityData.get(THIRD_ABILITY_READY));
        tag.put(INVENTORY_TAG, inventory.serializeNBT(this.registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setSitting(false);
        this.setInSittingPose(false);
        this.setLevel(Math.min(1, this.getLevel()));
        this.setLevelPoints(0);
        this.setXp(0);
        this.entityData.set(IS_LIGHT_ON, tag.getBoolean("isLightOn"));
        this.entityData.set(SILENT_LIGHTS, tag.getBoolean("silentLights"));
        this.entityData.set(IS_OFF, tag.getBoolean("isOff"));
        this.entityData.set(ENERGY, tag.getFloat("getEnergy"));
        this.entityData.set(FIRST_ABILITY_READY, tag.getLong("firstAbilityReady"));
        this.entityData.set(SECOND_ABILITY_READY, tag.getLong("secondAbilityReady"));
        this.entityData.set(THIRD_ABILITY_READY, tag.getLong("thirdAbilityReady"));
        String inventoryTag = tag.contains(INVENTORY_TAG) ? INVENTORY_TAG : LEGACY_INVENTORY_TAG;
        if (tag.contains(inventoryTag)) loadInventory(tag.getCompound(inventoryTag));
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
