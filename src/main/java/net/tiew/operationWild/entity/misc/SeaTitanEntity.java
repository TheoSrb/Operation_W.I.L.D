package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.item.custom.SeaTitanArmItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.SubmarineSonar;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.sound.OWSounds;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.UUID;

public class SeaTitanEntity extends Submarine {

    public static final int MAX_DEPTH = 260;

    private static final double SINK_ACCELERATION = 0.04;
    private static final double DIVE_ACCELERATION = 0.014;
    private static final double THRUST_ACCELERATION = 0.06;
    private static final double JUMP_VELOCITY = 0.9;
    static final double THRUST_IGNITION_SPEED = 0.12;
    private static final int HEADINGS = 9;
    private static final int JUMP_COYOTE_TICKS = 3;
    private static final int JUMP_RECOVERY_TICKS = 6;
    private static final double VERTICAL_DRAG = 0.92;
    private static final double LAND_SPEED_RATIO = 0.6;
    private static final double GROUND_GLIDE_TICKS = 4.0;
    private static final double WATER_GLIDE_TICKS = 16.0;
    private static final double THRUST_MIN_SUBMERSION = 0.45;
    private static final double THRUST_FADE = 0.3;
    private static final int THRUST_TICKS = 140;
    private static final int AUXILIARY_TANK_FACTOR = 2;
    private static final float COOLING_TICKS = 60.0f;
    public static final int OVERHEAT_TICKS = 40;
    private static final int HEAT_REPORT_INTERVAL = 4;
    private static final float HEAT_FOLLOW = 0.35f;
    private static final float HEAT_ALARM = 0.8f;
    private static final float FULL_HEAT = 0.999f;
    private static final float HEAT_SMOKE = 0.45f;
    private static final int OVERHEAT_BURST = 26;

    private static final double LOCK_RANGE = 40.0;
    private static final double WATER_LOCK_RANGE = 28.0;
    private static final double LOCK_MARGIN = 0.5;
    private static final double LOCK_SPREAD = 0.06;
    private static final double LOCK_MAX_MARGIN = 2.2;
    private static final double LOCK_CENTERING = 0.35;
    private static final double LOCK_MEMORY_CONE = 0.94;
    private static final int LEAD_PASSES = 2;

    public static final int BOOST_TICKS = 12;
    private static final int BOOST_COOLDOWN = 50;
    private static final int BOOST_COOLDOWN_LENIENCY = 5;
    private static final double BOOST_PEAK_SPEED = 0.85;
    private static final double BOOST_END_SPEED = 0.25;
    private static final double BOOST_VERTICAL_DRAG = 0.7;
    private static final float BOOST_HEAT_TICKS = 28.0f;
    private static final int BOOST_TRAIL_BUBBLES = 26;
    private static final int BOOST_EXHAUST_BUBBLES = 6;

    private static final int JET_FLAMES = 3;
    private static final int DASH_TRAIL_PUFFS = 8;
    private static final int DASH_EXHAUST_FLAMES = 5;

    private static final int JUMP_JET_PARTICLES = 14;
    private static final int JUMP_RING_POINTS = 28;

    private static final double STOMP_MIN_DROP = 6.0;
    private static final double STOMP_MAX_DROP = 20.0;
    private static final float STOMP_MIN_DAMAGE = 8.0f;
    private static final float STOMP_MAX_DAMAGE = 24.0f;
    private static final double STOMP_MIN_RADIUS = 4.0;
    private static final double STOMP_MAX_RADIUS = 7.0;
    private static final double STOMP_KNOCKBACK = 1.1;
    private static final int STOMP_RING_POINTS = 40;

    private static final int PUNCH_COOLDOWN = 15;
    private static final int PUNCH_IMPACT_TICK = 9;
    private static final double PUNCH_REACH = 5.0;
    private static final double PUNCH_MIN_REACH = 2.5;
    private static final double PUNCH_FOLLOW_THROUGH = 0.8;
    private static final double PUNCH_RADIUS = 0.6;
    private static final double PUNCH_SIGHT = 7.0;
    private static final float PUNCH_AIM_MARGIN = 0.4f;
    private static final int PUNCH_CHAIN_DELAY = 10;
    private static final int ARM_SLOTS = 2;
    private static final int DEFAULT_ARMS = SeaTitanArm.encode(SeaTitanArm.BASIC, 0) | SeaTitanArm.encode(SeaTitanArm.BASIC, 1);
    private static final int NOT_READY_LENIENCY = 4;
    private static final double PUNCH_OUTWARD_ANGLE = 75.0;
    private static final double PUNCH_INWARD_ANGLE = 45.0;
    private static final double PUNCH_LIFT_ANGLE = 75.0;
    private static final double PUNCH_BLIND_RADIUS = 0.4;
    private static final double SHOULDER_SIDE = 1.375;
    private static final double SHOULDER_HEIGHT = 3.6;
    private static final double SHOULDER_FORWARD = 0.3;
    private static final float PUNCH_DAMAGE = 5.0f;
    private static final double PUNCH_KNOCKBACK = 0.45;
    private static final double PUNCH_LIFT = 0.17;

    private static final int ANCHOR_COOLDOWN = 120;

    static final int SHOT_TICK = 5;
    private static final int SHOT_COOLDOWN = 40;
    private static final float SHOT_SPEED = 3.4f;
    private static final double SHOT_ALIGNMENT = 0.8;
    private static final double MUZZLE_REACH = 3.3;
    private static final double MUZZLE_BACKOFF = 0.3;
    private static final double DART_HIT_MARGIN = 0.35;

    private static final double DRILL_REACH = 5.5;
    private static final double DRILL_ALIGNMENT = 0.94;
    private static final float DRILL_DAMAGE = 1.0f;
    private static final double DRILL_KNOCKBACK = 0.1;

    private static final int PULSE_COOLDOWN = 160;

    private static final float RIVET_DAMAGE = 1.0f;
    private static final float RIVET_SPEED = 2.6f;
    private static final float RIVET_SPREAD = 1.6f;
    private static final float RIVET_HEAT_TICKS = 160.0f;

    private static final float SHIELDED_BLOW = 0.5f;

    private static final double SCANNER_RANGE = 64.0;

    private static final SubmarineLamp[] LAMPS = {
            new SubmarineLamp(1.25, 3.68, 0.8, 0.24f, 4.0f),
            new SubmarineLamp(-1.25, 3.68, 0.8, 0.24f, -4.0f)
    };
    private static final SubmarineLamp[] THRUSTERS = {
            new SubmarineLamp(0.41, 2.1, -1.2),
            new SubmarineLamp(-0.41, 2.1, -1.2)
    };

    private static final EntityDataAccessor<Integer> RIGHT_PUNCHES = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LEFT_PUNCHES = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FITTED_ARMS = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ENGAGED = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FIRING = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SHIELD_STRAIN = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RIGHT_ANCHOR_PHASE = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LEFT_ANCHOR_PHASE = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> RIGHT_ANCHOR_TIP = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> LEFT_ANCHOR_TIP = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> RIGHT_ANCHOR_CATCH = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LEFT_ANCHOR_CATCH = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BOOSTS = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DOUBLE_JUMPS = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HEAT = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OVERHEATS = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);

    public final SeaTitanMotion motion = new SeaTitanMotion();
    private Matrix4f cockpitPose;
    private boolean leaping = false;
    private boolean thrusting = false;
    private float heat = 0.0f;
    private float heatO = 0.0f;
    private int overheatTicks = 0;
    private int reportedHeat = 0;
    private boolean propelledInWater = false;
    private int airTicks = 0;
    private int jumpRecovery = 0;
    private boolean doubleJumping = false;
    private boolean doubleJumpSpent = false;
    private final int[] armCooldown = new int[ARM_SLOTS];
    private final int[] armCooldownSpan = {1, 1};
    private final LivingEntity[] armTarget = new LivingEntity[ARM_SLOTS];
    private final int[] armImpact = new int[ARM_SLOTS];
    private final SeaTitanAnchor[] anchors = {new SeaTitanAnchor(this, false), new SeaTitanAnchor(this, true)};
    private final SeaTitanDrill[] drills = {new SeaTitanDrill(this, false), new SeaTitanDrill(this, true)};
    private final SeaTitanRiveter[] riveters = {new SeaTitanRiveter(this, false), new SeaTitanRiveter(this, true)};
    private final SeaTitanShield[] shields = {new SeaTitanShield(this), new SeaTitanShield(this)};
    private final SeaTitanPulse[] pulses = {new SeaTitanPulse(this), new SeaTitanPulse(this)};
    private final boolean[] armHeld = new boolean[ARM_SLOTS];
    private int feltStrain = 0;
    private int boostDebt = 0;
    private double peakY = Double.NEGATIVE_INFINITY;
    private int boostTicks = 0;
    private Vec3 boostDirection = Vec3.ZERO;

    public SeaTitanEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        fitDefaultArms();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 300.0D).add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.FOLLOW_RANGE, 10.0D).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public void tick() {
        heatO = heat;
        super.tick();
        if (boostDebt > 0) boostDebt--;
        tickHeat();
        for (int arm = 0; arm < ARM_SLOTS; arm++) {
            if (armCooldown[arm] > 0) armCooldown[arm]--;
        }
        if (this.level().isClientSide) return;
        tickFall();
        tickArms();
        if (this.getControllingPassenger() == null && this.isInWater()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0, -SINK_ACCELERATION * 1.5, 0));
        }
    }

    private int getThrustCapacity() {
        return hasModule(SubmarineModule.AUXILIARY_TANK) ? THRUST_TICKS * AUXILIARY_TANK_FACTOR : THRUST_TICKS;
    }

    public float getHeat(float partialTick) {
        return Mth.clamp(Mth.lerp(partialTick, heatO, heat), 0.0f, 1.0f);
    }

    public boolean isOverheated() {
        return overheatTicks > 0;
    }

    @Override
    protected boolean isSteeringFrozen() {
        return isOverheated();
    }

    private boolean isPilotedElsewhere() {
        if (this.level().isClientSide) return !(this.getControllingPassenger() instanceof Player && this.isControlledByLocalInstance());
        return this.getControllingPassenger() instanceof ServerPlayer;
    }

    private void tickHeat() {
        if (isOverheated()) {
            overheatTicks--;
            heat = Math.max(0.0f, heat - 1.0f / OVERHEAT_TICKS);
        } else if (isPilotedElsewhere()) {
            heat += (this.entityData.get(HEAT) / 100.0f - heat) * HEAT_FOLLOW;
        } else if (isFiring(true) || isFiring(false)) {
            addHeat(1.0f / RIVET_HEAT_TICKS);
        } else if (this.onGround() && boostTicks == 0 && !isShielding() && !(thrusting && this.getControllingPassenger() != null)) {
            heat = Math.max(0.0f, heat - 1.0f / COOLING_TICKS);
        }
        if (this.level().isClientSide) reportHeat();
        else if (isOverheated() || !isPilotedElsewhere()) this.entityData.set(HEAT, Math.round(heat * 100.0f));
    }

    private void reportHeat() {
        if (isPilotedElsewhere() || this.tickCount % HEAT_REPORT_INTERVAL != 0) return;
        int percent = Math.round(heat * 100.0f);
        if (percent == reportedHeat) return;
        reportedHeat = percent;
        SubmarineClient.reportHeat(percent, false);
    }

    private void warmUp() {
        addHeat(1.0f / getThrustCapacity());
    }

    private void addHeat(float amount) {
        if (isOverheated()) return;
        float before = heat;
        heat = Math.min(1.0f, heat + amount);
        if (this.level().isClientSide && before < HEAT_ALARM && heat >= HEAT_ALARM) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), this.getSoundSource(), 0.8f, 0.7f, false);
        }
        if (heat < FULL_HEAT) return;
        if (this.level().isClientSide) {
            beginOverheat();
            motion.startOverheat(this);
            onOverheat();
            SubmarineClient.reportHeat(100, true);
        } else {
            overheat();
        }
    }

    public void receiveHeat(int percent, boolean overheated) {
        if (overheated) overheat();
        else if (!isOverheated()) {
            this.entityData.set(HEAT, Mth.clamp(percent, 0, 100));
        }
    }

    private void overheat() {
        if (isOverheated()) return;
        beginOverheat();
        for (int arm = 0; arm < ARM_SLOTS; arm++) {
            armImpact[arm] = 0;
            armHeld[arm] = false;
        }
        this.entityData.set(HEAT, 100);
        this.entityData.set(OVERHEATS, this.entityData.get(OVERHEATS) + 1);
        this.playSound(SoundEvents.FIRE_EXTINGUISH, 1.2f, 0.6f);
        this.playSound(SoundEvents.BEACON_DEACTIVATE, 1.4f, 0.8f);
    }

    private void beginOverheat() {
        overheatTicks = OVERHEAT_TICKS;
        heat = 1.0f;
        thrusting = false;
        boostTicks = 0;
    }

    @Override
    public void propel(float forward, float strafe, float rise) {
        if (!this.isAlive()) return;
        absorbCollisions();
        if (isOverheated()) {
            forward = 0.0f;
            strafe = 0.0f;
            rise = 0.0f;
        }

        boolean inWater = this.isInWater();
        if (boostTicks > 0 && isInOperatingMedium()) {
            propelBoost(inWater);
            return;
        }
        boostTicks = 0;

        double power = getCruiseSpeed() * (isInOperatingMedium() ? 1.0 : LAND_SPEED_RATIO) / Math.max(1.0, Math.sqrt(forward * forward + strafe * strafe));
        Vec3 stride = new Vec3(
                -strafe * getStrafeFactor() * power,
                0,
                forward * (forward < 0 ? getReverseFactor() : 1.0f) * power)
                .yRot(-this.getYRot() * Mth.DEG_TO_RAD);

        double keep = Math.exp(-1.0 / (this.onGround() ? GROUND_GLIDE_TICKS : WATER_GLIDE_TICKS));
        double x = pilotVelocity.x * keep + stride.x * (1.0 - keep);
        double z = pilotVelocity.z * keep + stride.z * (1.0 - keep);
        double y = verticalVelocity(inWater, rise);
        propelledInWater = inWater;

        pilotVelocity = new Vec3(x, y, z);
        this.setDeltaMovement(pilotVelocity);
    }

    private void propelBoost(boolean inWater) {
        tickFooting();
        thrusting = false;
        propelledInWater = inWater;
        double progress = 1.0 - boostTicks-- / (double) BOOST_TICKS;
        Vec3 surge = boostDirection.scale(Mth.lerp(progress * progress, BOOST_PEAK_SPEED, BOOST_END_SPEED));
        double y = this.onGround() ? -SINK_ACCELERATION : pilotVelocity.y * BOOST_VERTICAL_DRAG;
        pilotVelocity = new Vec3(surge.x, y, surge.z);
        this.setDeltaMovement(pilotVelocity);
        addHeat(BOOST_HEAT_TICKS / BOOST_TICKS / getThrustCapacity());
    }

    @Override
    public boolean isInOperatingMedium() {
        return this.isInWater() || hasModule(SubmarineModule.VERSATILITY);
    }

    public boolean canHoldAir() {
        return hasModule(SubmarineModule.VERSATILITY) && !isOff();
    }

    public boolean canBoost() {
        return isInOperatingMedium() && !isOff() && !isOverheated() && this.isAlive();
    }

    public boolean startBoost(float forward, float strafe) {
        if (!canBoost() || boostTicks > 0 || !hasBoostCharge(0)) return false;
        boostDebt += BOOST_COOLDOWN;
        boostTicks = BOOST_TICKS;
        boostDirection = new Vec3(-strafe, 0, forward).normalize().yRot(-this.getYRot() * Mth.DEG_TO_RAD);
        SubmarineClient.shakeFromStep(this, 0.45f);
        return true;
    }

    private boolean hasBoostCharge(int leniency) {
        int spare = hasModule(SubmarineModule.CAPACITOR) ? BOOST_COOLDOWN : 0;
        return boostDebt <= spare + leniency;
    }

    private boolean canDoubleJump() {
        return hasModule(SubmarineModule.DOUBLE_JUMP) && !doubleJumpSpent && !isOff() && !isOverheated() && this.isAlive();
    }

    public boolean startDoubleJump() {
        if (!canDoubleJump() || this.onGround() || airTicks <= JUMP_COYOTE_TICKS) return false;
        doubleJumpSpent = true;
        doubleJumping = true;
        boostTicks = 0;
        return true;
    }

    public void doubleJump() {
        if (!canDoubleJump()) return;
        doubleJumpSpent = true;
        this.entityData.set(DOUBLE_JUMPS, this.entityData.get(DOUBLE_JUMPS) + 1);
        if (this.isInWater()) {
            this.playSound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.7f, 0.85f + this.random.nextFloat() * 0.08f);
            this.playSound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.0f, 1.0f);
        } else {
            this.playSound(SoundEvents.BREEZE_JUMP, 1.0f, 0.6f + this.random.nextFloat() * 0.08f);
        }
    }

    private void tickFall() {
        boolean grounded = this.level().getBlockCollisions(this, this.getBoundingBox().expandTowards(0, -0.1, 0)).iterator().hasNext();
        if (!grounded) {
            peakY = Math.max(peakY, this.getY());
            return;
        }
        doubleJumpSpent = false;
        double drop = peakY - this.getY();
        peakY = this.getY();
        if (drop >= STOMP_MIN_DROP && hasModule(SubmarineModule.HEAVY_SOLES) && !isOff()) stomp(drop);
    }

    private void stomp(double drop) {
        LivingEntity pilot = this.getControllingPassenger();
        if (pilot == null) return;
        float power = (float) Mth.clamp((drop - STOMP_MIN_DROP) / (STOMP_MAX_DROP - STOMP_MIN_DROP), 0.0, 1.0);
        double radius = Mth.lerp(power, STOMP_MIN_RADIUS, STOMP_MAX_RADIUS);
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius, 1.5, radius), living -> canPunch(pilot, living))) {
            Vec3 away = target.position().subtract(this.position()).multiply(1, 0, 1);
            if (away.length() > radius + this.getBbWidth() * 0.5) continue;
            if (!target.hurt(this.damageSources().mobAttack(this), Mth.lerp(power, STOMP_MIN_DAMAGE, STOMP_MAX_DAMAGE))) continue;
            Vec3 push = away.lengthSqr() < 1.0E-4 ? Vec3.ZERO : away.normalize().scale(STOMP_KNOCKBACK);
            OWUtils.pushResisted(this, target, push.x, 0.4, push.z);
        }
        spawnStompRing(radius);
        this.playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.4f, 0.6f);
    }

    private void spawnStompRing(double radius) {
        ServerLevel level = (ServerLevel) this.level();
        BlockState ground = level.getBlockState(BlockPos.containing(this.getX(), this.getY() - 0.2, this.getZ()));
        for (int i = 0; i < STOMP_RING_POINTS; i++) {
            double angle = Mth.TWO_PI * i / STOMP_RING_POINTS;
            double x = Math.cos(angle);
            double z = Math.sin(angle);
            if (!ground.isAir()) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX() + x * radius * 0.6, this.getY() + 0.2, this.getZ() + z * radius * 0.6, 3, 0.4, 0.1, 0.4, 0.15);
            }
            level.sendParticles(this.isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.CLOUD, this.getX() + x * 1.6, this.getY() + 0.3, this.getZ() + z * 1.6, 0, x, 0.1, z, radius * 0.09);
        }
    }

    public static int packHeading(float forward, float strafe) {
        return (Mth.sign(forward) + 1) * 3 + Mth.sign(strafe) + 1;
    }

    public void boost(int heading) {
        if (heading < 0 || heading >= HEADINGS || !canBoost() || !hasBoostCharge(BOOST_COOLDOWN_LENIENCY)) return;
        boostDebt += BOOST_COOLDOWN;
        this.entityData.set(BOOSTS, (this.entityData.get(BOOSTS) / HEADINGS + 1) * HEADINGS + heading);
        if (this.isInWater()) {
            this.playSound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.8f, 0.65f + this.random.nextFloat() * 0.08f);
            this.playSound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.0f, 0.8f);
        } else {
            this.playSound(SoundEvents.FIRECHARGE_USE, 0.8f, 0.6f + this.random.nextFloat() * 0.08f);
            this.playSound(SoundEvents.BREEZE_SHOOT, 1.0f, 0.6f);
        }
    }

    private double verticalVelocity(boolean inWater, float rise) {
        tickFooting();
        thrusting = false;
        if (doubleJumping) {
            doubleJumping = false;
            leaping = true;
            return JUMP_VELOCITY;
        }
        if (rise > 0 && !leaping && jumpRecovery == 0 && airTicks <= JUMP_COYOTE_TICKS) {
            leaping = true;
            airTicks = JUMP_COYOTE_TICKS + 1;
            return JUMP_VELOCITY;
        }
        thrusting = rise > 0 && !leaping && jumpRecovery == 0 && isInOperatingMedium() && !isOverheated();
        if (thrusting) warmUp();
        if (!inWater && !thrusting) return propelledInWater ? pilotVelocity.y : this.getDeltaMovement().y;

        double velocity = pilotVelocity.y * VERTICAL_DRAG - SINK_ACCELERATION;
        if (thrusting) {
            velocity += THRUST_ACCELERATION * thrustGrip();
        } else if (rise < 0) {
            velocity -= DIVE_ACCELERATION;
        }
        return velocity;
    }

    private double thrustGrip() {
        if (hasModule(SubmarineModule.VERSATILITY)) return 1.0;
        double submersion = Math.min(1.0, this.getFluidHeight(FluidTags.WATER) / this.getBbHeight());
        return Mth.clamp((submersion - THRUST_MIN_SUBMERSION) / THRUST_FADE, 0.0, 1.0);
    }

    private void tickFooting() {
        if (jumpRecovery > 0) jumpRecovery--;
        if (this.onGround()) {
            if (airTicks > JUMP_COYOTE_TICKS) jumpRecovery = JUMP_RECOVERY_TICKS;
            airTicks = 0;
            doubleJumpSpent = false;
        } else {
            airTicks++;
        }
        if (pilotVelocity.y <= THRUST_IGNITION_SPEED) leaping = false;
    }

    public void pressArm(boolean right) {
        int arm = armIndex(right);
        SeaTitanArm fitted = getArm(right);
        LivingEntity pilot = this.getControllingPassenger();
        if (fitted == null || pilot == null || isOff() || isOverheated() || !this.isAlive()) return;
        if (fitted.isHeld() && fitted != SeaTitanArm.PULSE) {
            armHeld[arm] = true;
            return;
        }
        if (armCooldown[arm] > 0 || anchors[arm].isOut()) {
            if (fitted != SeaTitanArm.BASIC && armCooldown[arm] > NOT_READY_LENIENCY) this.playSound(SoundEvents.DISPENSER_FAIL, 0.4f, 1.2f);
            return;
        }
        if (fitted == SeaTitanArm.PULSE) {
            armHeld[arm] = true;
            return;
        }
        if (fitted == SeaTitanArm.TRANQUILIZER) {
            if (findAmmo(pilot, OWItems.SEATITAN_TRANQUILIZER_DART.get()).isEmpty()) {
                this.playSound(SoundEvents.DISPENSER_FAIL, 0.6f, 1.4f);
                if (pilot instanceof Player player) player.displayClientMessage(Component.translatable("submarine.arm.tranquilizer.empty"), true);
                return;
            }
            armImpact[arm] = SHOT_TICK;
        } else {
            armImpact[arm] = PUNCH_IMPACT_TICK;
            this.playSound(SoundEvents.PISTON_EXTEND, 0.9f, 0.55f + this.random.nextFloat() * 0.1f);
        }
        startCooldown(arm, fitted);
        armTarget[arm] = fitted.isAssisted() ? findLock(pilot, fitted) : null;
        announceBlow(right);
    }

    private void announceBlow(boolean right) {
        EntityDataAccessor<Integer> punches = right ? RIGHT_PUNCHES : LEFT_PUNCHES;
        this.entityData.set(punches, this.entityData.get(punches) + 1);
    }

    private void startCooldown(int arm, SeaTitanArm fitted) {
        int span = switch (fitted) {
            case TRANQUILIZER -> SHOT_COOLDOWN;
            case ANCHOR -> ANCHOR_COOLDOWN;
            case PULSE -> PULSE_COOLDOWN;
            default -> PUNCH_COOLDOWN;
        };
        armCooldown[arm] = span;
        armCooldownSpan[arm] = span;
        if (fitted == SeaTitanArm.TRANQUILIZER || fitted == SeaTitanArm.PULSE || armCooldown[1 - arm] >= PUNCH_CHAIN_DELAY) return;
        SeaTitanArm other = getArm(1 - arm == armIndex(true));
        if (other != null && other.isHeld()) return;
        armCooldown[1 - arm] = PUNCH_CHAIN_DELAY;
        armCooldownSpan[1 - arm] = PUNCH_CHAIN_DELAY;
    }

    public float getArmCooldown(boolean right, float partialTick) {
        int arm = armIndex(right);
        return Mth.clamp((armCooldown[arm] - partialTick) / armCooldownSpan[arm], 0.0f, 1.0f);
    }

    public int getArmCooldownTicks(boolean right) {
        return armCooldown[armIndex(right)];
    }

    public void releaseArm(boolean right) {
        int arm = armIndex(right);
        if (armHeld[arm] && getArm(right) == SeaTitanArm.PULSE && workingPilot() != null) {
            pulses[arm].release(this.getControllingPassenger(), right);
            startCooldown(arm, SeaTitanArm.PULSE);
            announceBlow(right);
        }
        armHeld[arm] = false;
    }

    @Nullable
    private ServerPlayer workingPilot() {
        return this.getControllingPassenger() instanceof ServerPlayer pilot && !isOff() && !isOverheated() && this.isAlive() ? pilot : null;
    }

    private void tickHeldArm(int arm) {
        boolean right = arm == armIndex(true);
        SeaTitanArm fitted = getArm(right);
        ServerPlayer pilot = workingPilot();
        if (pilot == null || fitted == null || !fitted.isHeld()) armHeld[arm] = false;
        boolean held = armHeld[arm];
        publish(ENGAGED, right, held);
        drills[arm].tick(held && fitted == SeaTitanArm.DRILL ? pilot : null);
        riveters[arm].tick(held && fitted == SeaTitanArm.RIVETER ? pilot : null);
        shields[arm].tick(held && fitted == SeaTitanArm.SHIELD);
        pulses[arm].tick(held && fitted == SeaTitanArm.PULSE);
    }

    public boolean isShieldedFrom(DamageSource source) {
        for (SeaTitanShield shield : shields) {
            if (shield.stops(source)) return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && amount > 0.0f && this.isAlive()) {
            for (SeaTitanShield shield : shields) {
                if (!shield.stops(source)) continue;
                shield.absorb(source, amount);
                return false;
            }
        }
        return super.hurt(source, amount);
    }

    void strainShield(int percent) {
        this.entityData.set(SHIELD_STRAIN, this.entityData.get(SHIELD_STRAIN) + percent);
    }

    float easeBlow(float damage) {
        return isShielding() ? damage * SHIELDED_BLOW : damage;
    }

    private void tickArms() {
        int fitted = 0;
        for (int arm = 0; arm < ARM_SLOTS; arm++) {
            fitted |= SeaTitanArm.encode(SeaTitanArmItem.armOf(getInventory().getStackInSlot(getFirstArmSlot() + arm)), arm);
        }
        if (this.entityData.get(FITTED_ARMS) != fitted) this.entityData.set(FITTED_ARMS, fitted);
        for (int arm = 0; arm < ARM_SLOTS; arm++) {
            if (armImpact[arm] > 0 && --armImpact[arm] == 0) triggerArm(arm == armIndex(true));
            anchors[arm].tick();
            tickHeldArm(arm);
        }
    }

    private void triggerArm(boolean right) {
        SeaTitanArm fitted = getArm(right);
        LivingEntity pilot = this.getControllingPassenger();
        if (fitted == null || pilot == null) return;
        switch (fitted) {
            case BASIC -> {
                if (strikeAlong(pilot, right, PUNCH_DAMAGE, PUNCH_KNOCKBACK)) this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 0.6f);
            }
            case ANCHOR -> {
                LivingEntity prey = recallTarget(pilot, right, fitted);
                anchors[armIndex(right)].launch(shoulderInWorld(right), throwDirection(pilot, right, prey), prey);
            }
            case TRANQUILIZER -> fireDart(pilot, right);
            default -> { }
        }
    }

    ItemStack findAmmo(LivingEntity pilot, Item ammo) {
        for (int slot = 0; slot < getFirstArmSlot(); slot++) {
            ItemStack stack = getInventory().getStackInSlot(slot);
            if (isHoldSlot(slot) && stack.is(ammo)) return stack;
        }
        if (!(pilot instanceof Player player)) return ItemStack.EMPTY;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ammo)) return stack;
        }
        return player.hasInfiniteMaterials() ? new ItemStack(ammo) : ItemStack.EMPTY;
    }

    private void fireDart(LivingEntity pilot, boolean right) {
        ItemStack darts = findAmmo(pilot, OWItems.SEATITAN_TRANQUILIZER_DART.get());
        if (darts.isEmpty()) return;
        ItemStack loaded = darts.copyWithCount(1);
        darts.consume(1, pilot);

        Vec3 shoulder = shoulderInWorld(right);
        Vec3 aim = armDirection(pilot, right);
        LivingEntity[] pressed = new LivingEntity[1];
        Vec3 muzzle = findMuzzle(pilot, shoulder, aim, pressed);

        LivingEntity prey = recallTarget(pilot, right, SeaTitanArm.TRANQUILIZER);
        TranquilizerDart dart = new TranquilizerDart(pilot, this.level(), loaded, null, false);
        dart.setHeavy(true);
        dart.setPos(muzzle);
        Vec3 path = pressed[0] == null ? shotDirection(muzzle, focusOn(pilot, SeaTitanArm.TRANQUILIZER, prey), prey, aim) : aim;
        dart.shoot(path.x, path.y, path.z, SHOT_SPEED, 0.0f);
        this.level().addFreshEntity(dart);

        ServerLevel level = (ServerLevel) this.level();
        level.sendParticles(this.isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.POOF, muzzle.x, muzzle.y, muzzle.z, 8, 0.08, 0.08, 0.08, 0.03);
        this.playSound(OWSounds.SYRINGE_RIFLE_SHOOT.get(), 1.0f, 0.75f + this.random.nextFloat() * 0.05f);
        this.playSound(OWSounds.SYRINGE_RIFLE_CRACK.get(), 1.0f, 0.75f + this.random.nextFloat() * 0.05f);
    }

    void fireRivet(LivingEntity pilot, boolean right) {
        Vec3 shoulder = shoulderInWorld(right);
        Vec3 aim = armDirection(pilot, right);
        LivingEntity[] pressed = new LivingEntity[1];
        Vec3 muzzle = findMuzzle(pilot, shoulder, aim, pressed);
        Vec3 line = focusOn(pilot, SeaTitanArm.RIVETER, null).subtract(muzzle).normalize();
        Vec3 path = pressed[0] == null && line.dot(aim) > SHOT_ALIGNMENT ? line : aim;

        SeaTitanRivet rivet = new SeaTitanRivet(pilot, this.level(), easeBlow(RIVET_DAMAGE));
        rivet.setPos(muzzle);
        rivet.shoot(path.x, path.y, path.z, RIVET_SPEED, RIVET_SPREAD);
        this.level().addFreshEntity(rivet);

        ServerLevel level = (ServerLevel) this.level();
        level.sendParticles(this.isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 2, 0.05, 0.05, 0.05, 0.02);
        this.playSound(SoundEvents.PISTON_EXTEND, 0.45f, 1.7f + this.random.nextFloat() * 0.2f);
        this.playSound(SoundEvents.CHAIN_BREAK, 0.5f, 0.8f + this.random.nextFloat() * 0.15f);
    }

    private Vec3 findMuzzle(LivingEntity pilot, Vec3 shoulder, Vec3 aim, LivingEntity[] struck) {
        Vec3 muzzle = shoulder.add(aim.scale(MUZZLE_REACH));
        HitResult wall = this.level().clip(new ClipContext(shoulder, muzzle, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (wall.getType() != HitResult.Type.MISS) muzzle = wall.getLocation().subtract(aim.scale(MUZZLE_BACKOFF));
        LivingEntity pressed = firstStruck(pilot, shoulder, muzzle, DART_HIT_MARGIN);
        if (pressed != null) {
            Vec3 behind = shoulder.subtract(aim.scale(MUZZLE_REACH));
            muzzle = pressed.getBoundingBox().inflate(DART_HIT_MARGIN).clip(behind, muzzle).orElse(behind).subtract(aim.scale(MUZZLE_BACKOFF));
        }
        struck[0] = pressed;
        return muzzle;
    }

    private static int armIndex(boolean right) {
        return right ? 1 : 0;
    }

    @Nullable
    public SeaTitanArm getArm(boolean right) {
        return SeaTitanArm.decode(this.entityData.get(FITTED_ARMS), armIndex(right));
    }

    public boolean isDrilling(boolean right) {
        return isWorking(SeaTitanArm.DRILL, right);
    }

    public boolean isEngaged(boolean right) {
        return (this.entityData.get(ENGAGED) & 1 << armIndex(right)) != 0;
    }

    public boolean isFiring(boolean right) {
        return (this.entityData.get(FIRING) & 1 << armIndex(right)) != 0;
    }

    public boolean isWorking(SeaTitanArm type, boolean right) {
        return isEngaged(right) && getArm(right) == type;
    }

    public boolean isShielding() {
        return isWorking(SeaTitanArm.SHIELD, true) || isWorking(SeaTitanArm.SHIELD, false);
    }

    public boolean isAnchorOut(boolean right) {
        return this.entityData.get(right ? RIGHT_ANCHOR_PHASE : LEFT_ANCHOR_PHASE) != SeaTitanAnchor.Phase.DOCKED.ordinal();
    }

    @Nullable
    public Entity getAnchorCatch(boolean right) {
        int id = this.entityData.get(right ? RIGHT_ANCHOR_CATCH : LEFT_ANCHOR_CATCH);
        return id < 0 ? null : this.level().getEntity(id);
    }

    Vec3 getAnchorTip(boolean right) {
        return new Vec3(this.entityData.get(right ? RIGHT_ANCHOR_TIP : LEFT_ANCHOR_TIP));
    }

    void publishAnchor(boolean right, SeaTitanAnchor.Phase phase, Vec3 tip, int caught) {
        this.entityData.set(right ? RIGHT_ANCHOR_TIP : LEFT_ANCHOR_TIP, tip.toVector3f());
        this.entityData.set(right ? RIGHT_ANCHOR_CATCH : LEFT_ANCHOR_CATCH, caught);
        this.entityData.set(right ? RIGHT_ANCHOR_PHASE : LEFT_ANCHOR_PHASE, phase.ordinal());
    }

    void publishFiring(boolean right, boolean firing) {
        publish(FIRING, right, firing);
    }

    private void publish(EntityDataAccessor<Integer> flags, boolean right, boolean active) {
        int bit = 1 << armIndex(right);
        int current = this.entityData.get(flags);
        this.entityData.set(flags, active ? current | bit : current & ~bit);
    }

    SeaTitanDrill drillOf(boolean right) {
        return drills[armIndex(right)];
    }

    @Override
    public int getArmSlots() {
        return ARM_SLOTS;
    }

    @Override
    protected boolean canFitArm(int slot, ItemStack stack) {
        if (!super.canFitArm(slot, stack)) return false;
        int other = getFirstArmSlot() + 1 - (slot - getFirstArmSlot());
        SeaTitanArm fitted = SeaTitanArmItem.armOf(stack);
        return fitted == null || !fitted.isUnique() || SeaTitanArmItem.armOf(getInventory().getStackInSlot(other)) != fitted;
    }

    @Override
    protected void fitDefaultArms() {
        for (int arm = 0; arm < ARM_SLOTS; arm++) {
            getInventory().setStackInSlot(getFirstArmSlot() + arm, new ItemStack(OWItems.SEATITAN_BASIC_ARM.get()));
        }
    }

    Vec3 toHull(Vec3 world) {
        return world.yRot(this.getYRot() * Mth.DEG_TO_RAD);
    }

    Vec3 fromHull(Vec3 local) {
        return local.yRot(-this.getYRot() * Mth.DEG_TO_RAD);
    }

    private static Vec3 shoulderOf(boolean right) {
        return new Vec3(right ? -SHOULDER_SIDE : SHOULDER_SIDE, SHOULDER_HEIGHT, SHOULDER_FORWARD);
    }

    Vec3 shoulderInWorld(boolean right) {
        return this.position().add(fromHull(shoulderOf(right)));
    }

    private Vec3 findFocus(LivingEntity pilot, SeaTitanArm fitted) {
        return focusOn(pilot, fitted, fitted.isAssisted() ? findLock(pilot, fitted) : null);
    }

    private Vec3 focusOn(LivingEntity pilot, SeaTitanArm fitted, @Nullable LivingEntity prey) {
        Vec3 eye = pilot.getEyePosition();
        Vec3 look = Vec3.directionFromRotation(pilot.getXRot(), pilot.getYRot());
        if (prey != null) return lockSpot(prey.getBoundingBox(), eye, look);
        Vec3 end = this.level().clip(new ClipContext(eye, eye.add(look.scale(fitted.sight)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
        EntityHitResult seen = ProjectileUtil.getEntityHitResult(this.level(), this, eye, end, new AABB(eye, end).inflate(1.0),
                target -> target instanceof LivingEntity living && canPunch(pilot, living), PUNCH_AIM_MARGIN);
        return seen == null ? end : seenSpot(seen.getEntity().getBoundingBox(), eye, end);
    }

    private static Vec3 seenSpot(AABB body, Vec3 eye, Vec3 end) {
        Vec3 spot = body.clip(eye, end).or(() -> body.inflate(PUNCH_AIM_MARGIN).clip(eye, end)).orElse(body.getCenter());
        return clampInto(body, spot);
    }

    private static Vec3 lockSpot(AABB body, Vec3 eye, Vec3 look) {
        Vec3 near = eye.add(look.scale(Math.max(0.0, body.getCenter().subtract(eye).dot(look))));
        Vec3 spot = clampInto(body, near);
        return spot.distanceToSqr(near) < 1.0E-6 ? spot : spot.lerp(body.getCenter(), LOCK_CENTERING);
    }

    static Vec3 clampInto(AABB body, Vec3 spot) {
        return new Vec3(Mth.clamp(spot.x, body.minX, body.maxX), Mth.clamp(spot.y, body.minY, body.maxY), Mth.clamp(spot.z, body.minZ, body.maxZ));
    }

    @Nullable
    private LivingEntity findLock(LivingEntity pilot, SeaTitanArm fitted) {
        double range = lockRange(fitted);
        Vec3 eye = pilot.getEyePosition();
        Vec3 look = Vec3.directionFromRotation(pilot.getXRot(), pilot.getYRot());
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(eye, eye.add(look.scale(range))).inflate(LOCK_MAX_MARGIN + 1.0), living -> canPunch(pilot, living))) {
            AABB body = target.getBoundingBox();
            double along = body.getCenter().subtract(eye).dot(look);
            if (along <= 0.0 || Math.sqrt(body.distanceToSqr(shoulderInWorld(true))) > range) continue;
            Vec3 near = eye.add(look.scale(along));
            double gap = near.distanceTo(clampInto(body, near));
            double margin = Math.min(LOCK_MAX_MARGIN, LOCK_MARGIN + along * LOCK_SPREAD);
            if (gap > margin) continue;
            double score = gap > 0.0 ? 1.0 + gap / margin : along / (range * 2.0);
            if (score >= bestScore || !isExposed(pilot, target)) continue;
            best = target;
            bestScore = score;
        }
        return best;
    }

    private double lockRange(SeaTitanArm fitted) {
        if (fitted == SeaTitanArm.ANCHOR) return SeaTitanAnchor.RANGE;
        return this.isInWater() ? WATER_LOCK_RANGE : LOCK_RANGE;
    }

    @Nullable
    private LivingEntity recallTarget(LivingEntity pilot, boolean right, SeaTitanArm fitted) {
        LivingEntity remembered = armTarget[armIndex(right)];
        armTarget[armIndex(right)] = null;
        LivingEntity seen = findLock(pilot, fitted);
        if (seen != null || remembered == null || !canPunch(pilot, remembered)) return seen;
        Vec3 towards = remembered.getBoundingBox().getCenter().subtract(pilot.getEyePosition());
        boolean faced = towards.normalize().dot(Vec3.directionFromRotation(pilot.getXRot(), pilot.getYRot())) > LOCK_MEMORY_CONE;
        return faced && towards.length() <= lockRange(fitted) && isExposed(pilot, remembered) ? remembered : null;
    }

    private static Vec3 driftOf(@Nullable LivingEntity prey) {
        if (prey == null) return Vec3.ZERO;
        return new Vec3(prey.getX() - prey.xo, prey.getY() - prey.yo, prey.getZ() - prey.zo);
    }

    private Vec3 throwDirection(LivingEntity pilot, boolean right, @Nullable LivingEntity prey) {
        Vec3 shoulder = shoulderInWorld(right);
        Vec3 aim = armDirection(pilot, right);
        Vec3 spot = focusOn(pilot, SeaTitanArm.ANCHOR, prey);
        Vec3 line = spot.add(driftOf(prey).scale(spot.distanceTo(shoulder) / SeaTitanAnchor.FLIGHT_SPEED)).subtract(shoulder).normalize();
        return line.dot(aim) > SHOT_ALIGNMENT ? line : aim;
    }

    private Vec3 shotDirection(Vec3 muzzle, Vec3 spot, @Nullable LivingEntity prey, Vec3 aim) {
        TranquilizerDart.Flight flight = TranquilizerDart.flightTo(muzzle, spot, SHOT_SPEED, this.isInWater());
        Vec3 drift = driftOf(prey);
        for (int pass = 0; pass < LEAD_PASSES && prey != null; pass++) {
            flight = TranquilizerDart.flightTo(muzzle, spot.add(drift.scale(flight.ticks())), SHOT_SPEED, this.isInWater());
        }
        return flight.direction().dot(aim) > SHOT_ALIGNMENT ? flight.direction() : aim;
    }

    Vec3 aimArm(LivingEntity pilot, boolean right) {
        SeaTitanArm fitted = getArm(right);
        Vec3 shoulder = shoulderOf(right);
        Vec3 aim = toHull(findFocus(pilot, fitted == null ? SeaTitanArm.BASIC : fitted).subtract(this.position())).subtract(shoulder);
        double flat = aim.horizontalDistance();
        double turn = flat < PUNCH_BLIND_RADIUS ? 0.0 : Math.toDegrees(Math.atan2(-aim.x, aim.z));
        double outward = Mth.clamp(right ? turn : -turn, -PUNCH_INWARD_ANGLE, PUNCH_OUTWARD_ANGLE);
        double lift = Mth.clamp(Math.toDegrees(Math.atan2(aim.y, flat)), -PUNCH_LIFT_ANGLE, PUNCH_LIFT_ANGLE);
        double length = Mth.clamp(aim.length() + PUNCH_FOLLOW_THROUGH, PUNCH_MIN_REACH, PUNCH_REACH);
        return shoulder.add(Vec3.directionFromRotation((float) -lift, (float) (right ? outward : -outward)).scale(length));
    }

    Vec3 armDirection(LivingEntity pilot, boolean right) {
        return fromHull(aimArm(pilot, right).subtract(shoulderOf(right))).normalize();
    }

    private boolean strikeAlong(LivingEntity pilot, boolean right, float damage, double knockback) {
        Vec3 shoulder = shoulderInWorld(right);
        Vec3 fist = this.position().add(fromHull(aimArm(pilot, right)));
        Vec3 aim = fist.subtract(shoulder).normalize();
        boolean connected = false;
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(shoulder, fist).inflate(PUNCH_RADIUS), living -> canPunch(pilot, living))) {
            AABB body = target.getBoundingBox().inflate(PUNCH_RADIUS);
            if (!body.contains(shoulder) && body.clip(shoulder, fist).isEmpty() || !isExposed(pilot, target)) continue;
            if (!target.hurt(this.damageSources().mobAttack(this), easeBlow(damage))) continue;
            OWUtils.pushResisted(this, target, aim.x * knockback, (aim.y * 0.5 + PUNCH_LIFT) * knockback, aim.z * knockback);
            connected = true;
        }
        return connected;
    }

    void drillThrough(LivingEntity pilot, boolean right) {
        strikeAlong(pilot, right, DRILL_DAMAGE, DRILL_KNOCKBACK);
    }

    @Nullable
    BlockHitResult findDrillTarget(LivingEntity pilot, boolean right) {
        Vec3 eye = pilot.getEyePosition();
        Vec3 end = eye.add(Vec3.directionFromRotation(pilot.getXRot(), pilot.getYRot()).scale(SeaTitanArm.DRILL.sight));
        BlockHitResult seen = this.level().clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this));
        if (seen.getType() == HitResult.Type.MISS) return null;
        Vec3 reach = seen.getLocation().subtract(shoulderInWorld(right));
        if (reach.length() > DRILL_REACH || reach.normalize().dot(armDirection(pilot, right)) < DRILL_ALIGNMENT) return null;
        return seen;
    }

    @Nullable
    LivingEntity firstStruck(LivingEntity pilot, Vec3 from, Vec3 to, double margin) {
        LivingEntity first = null;
        double nearest = Double.MAX_VALUE;
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(margin + 1.0), living -> canPunch(pilot, living))) {
            AABB body = target.getBoundingBox().inflate(margin);
            Vec3 contact = body.contains(from) ? from : body.clip(from, to).orElse(null);
            if (contact == null || contact.distanceToSqr(from) >= nearest) continue;
            nearest = contact.distanceToSqr(from);
            first = target;
        }
        return first;
    }

    boolean isExposed(LivingEntity pilot, LivingEntity target) {
        Vec3 eye = pilot.getEyePosition();
        return isClear(eye, target.getBoundingBox().getCenter()) || isClear(eye, target.getEyePosition());
    }

    private boolean isClear(Vec3 from, Vec3 to) {
        return this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }

    @Override
    protected void triggerAbility(SubmarineModule module) {
        if (module == SubmarineModule.TERRAIN_SCANNER) playSonarPing(0.75f);
    }

    @Override
    protected void onAbilityUsed(SubmarineModule module) {
        if (module == SubmarineModule.TERRAIN_SCANNER) SubmarineSonar.ping(this, SCANNER_RANGE);
    }

    boolean canPunch(LivingEntity pilot, LivingEntity target) {
        if (target == this || !target.isAlive() || target instanceof ArmorStand || this.hasIndirectPassenger(target)) return false;
        if (target instanceof Player player && (player.isSpectator() || pilot instanceof Player attacker && !attacker.canHarmPlayer(player))) return false;
        if (target instanceof TamableAnimal tamed) {
            UUID owner = tamed.getOwnerUUID();
            if (owner != null && (owner.equals(pilot.getUUID()) || owner.equals(this.getOwnerUUID()))) return false;
        }
        return !OWEntity.shareTribe(this, target);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if ((RIGHT_PUNCHES.equals(key) || LEFT_PUNCHES.equals(key)) && motion != null && this.level().isClientSide && this.tickCount > 2) {
            boolean right = RIGHT_PUNCHES.equals(key);
            if (getArm(right) != null) startCooldown(armIndex(right), getArm(right));
            motion.startPunch(this, right);
        }
        if (SHIELD_STRAIN.equals(key) && motion != null && this.level().isClientSide) feelStrain(this.entityData.get(SHIELD_STRAIN));
        if (OVERHEATS.equals(key) && motion != null && this.level().isClientSide && this.tickCount > 2 && !isOverheated()) {
            beginOverheat();
            motion.startOverheat(this);
            onOverheat();
        }
        if (BOOSTS.equals(key) && motion != null && this.level().isClientSide && this.tickCount > 2) {
            int heading = this.entityData.get(BOOSTS) % HEADINGS;
            motion.startBoost(this, heading / 3 - 1, heading % 3 - 1);
        }
        if (DOUBLE_JUMPS.equals(key) && motion != null && this.level().isClientSide && this.tickCount > 2) {
            motion.startDoubleJump();
            onDoubleJump();
        }
    }

    private void feelStrain(int total) {
        int added = total - feltStrain;
        feltStrain = total;
        if (this.tickCount <= 2 || added <= 0) return;
        motion.flashShield();
        if (!isPilotedElsewhere()) addHeat(added / 100.0f);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        AABB hull = super.getBoundingBoxForCulling();
        for (boolean right : new boolean[]{true, false}) {
            if (isAnchorOut(right)) hull = hull.minmax(AABB.ofSize(getAnchorTip(right), 2.0, 2.0, 2.0));
        }
        return hull;
    }

    @Override
    public Vec3 captureSeatPosition(Entity passenger, float partialTick) {
        if (!this.level().isClientSide) return super.captureSeatPosition(passenger, partialTick);
        cockpitPose = SeaTitanCockpit.pose(this, partialTick);
        return this.position().add(SeaTitanCockpit.carry(this, cockpitPose, 0.0, getSeatHeight(), getSeatForward(), partialTick));
    }

    @Override
    public Matrix4f riderBoneMatrix() {
        return cockpitPose;
    }

    @Override
    public boolean riderCameraFollowsBodyTilt() {
        return true;
    }

    @Override
    public Vec3 getLampWorldPosition(SubmarineLamp lamp, float partialTick) {
        if (!this.level().isClientSide) return super.getLampWorldPosition(lamp, partialTick);
        Matrix4f pose = SeaTitanCockpit.pose(this, partialTick);
        return this.getPosition(partialTick).add(SeaTitanCockpit.carry(this, pose, lamp.right(), lamp.up(), lamp.forward(), partialTick));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RIGHT_PUNCHES, 0);
        builder.define(LEFT_PUNCHES, 0);
        builder.define(FITTED_ARMS, DEFAULT_ARMS);
        builder.define(ENGAGED, 0);
        builder.define(FIRING, 0);
        builder.define(SHIELD_STRAIN, 0);
        builder.define(RIGHT_ANCHOR_PHASE, 0);
        builder.define(LEFT_ANCHOR_PHASE, 0);
        builder.define(RIGHT_ANCHOR_TIP, new Vector3f());
        builder.define(LEFT_ANCHOR_TIP, new Vector3f());
        builder.define(RIGHT_ANCHOR_CATCH, -1);
        builder.define(LEFT_ANCHOR_CATCH, -1);
        builder.define(BOOSTS, 0);
        builder.define(DOUBLE_JUMPS, 0);
        builder.define(HEAT, 0);
        builder.define(OVERHEATS, 0);
    }

    @Override
    protected void tickMotionVisuals(Vec3 moved) {
        motion.tick(this, moved);
        if (this.isInWater()) {
            if (motion.isBoosting()) spawnBoostTrail(moved);
        } else if (motion.isBoosting()) {
            spawnDashFlames(moved);
        } else if (motion.thrust >= 0.2f && !this.onGround()) {
            spawnJetFlames(moved);
        }
        spawnHeatHaze();
    }

    private void spawnHeatHaze() {
        float glow = getHeat(1.0f);
        if (glow < HEAT_SMOKE || this.random.nextFloat() > (glow - HEAT_SMOKE) / (1.0f - HEAT_SMOKE)) return;
        SubmarineLamp vent = THRUSTERS[this.random.nextInt(THRUSTERS.length)];
        Vec3 top = toWorld(vent, 1.0f).add(this.random.nextGaussian() * 0.12, 1.0, this.random.nextGaussian() * 0.12);
        boolean stalled = isOverheated();
        this.level().addParticle(this.isInWater() ? ParticleTypes.BUBBLE_COLUMN_UP : stalled ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, top.x, top.y, top.z, 0.0, 0.06, 0.0);
        if (stalled) {
            this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getRandomX(0.5), this.getY() + 1.5 + this.random.nextDouble() * 2.5, this.getRandomZ(0.5),
                    this.random.nextGaussian() * 0.2, this.random.nextGaussian() * 0.2, this.random.nextGaussian() * 0.2);
        }
    }

    private void onOverheat() {
        SubmarineClient.shakeFromStep(this, 0.7f);
        boolean inWater = this.isInWater();
        for (SubmarineLamp thruster : THRUSTERS) {
            Vec3 vent = toWorld(thruster, 1.0f).add(0.0, 0.8, 0.0);
            for (int i = 0; i < OVERHEAT_BURST; i++) {
                this.level().addParticle(inWater ? ParticleTypes.BUBBLE_COLUMN_UP : i % 3 == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CLOUD,
                        vent.x + this.random.nextGaussian() * 0.2, vent.y + this.random.nextGaussian() * 0.3, vent.z + this.random.nextGaussian() * 0.2,
                        this.random.nextGaussian() * 0.08, 0.05 + this.random.nextDouble() * 0.15, this.random.nextGaussian() * 0.08);
            }
        }
    }

    private void spawnJetFlames(Vec3 moved) {
        for (SubmarineLamp thruster : THRUSTERS) {
            Vec3 exhaust = toWorld(thruster, 1.0f);
            for (int i = 0; i < JET_FLAMES; i++) {
                this.level().addParticle(ParticleTypes.FLAME,
                        exhaust.x + this.random.nextGaussian() * 0.08, exhaust.y - this.random.nextDouble() * 0.3, exhaust.z + this.random.nextGaussian() * 0.08,
                        moved.x * 0.5 + this.random.nextGaussian() * 0.01, moved.y - 0.3 * motion.thrust, moved.z * 0.5 + this.random.nextGaussian() * 0.01);
            }
            this.level().addParticle(ParticleTypes.SMOKE,
                    exhaust.x + this.random.nextGaussian() * 0.12, exhaust.y - 0.6, exhaust.z + this.random.nextGaussian() * 0.12,
                    0.0, -0.15 * motion.thrust, 0.0);
        }
    }

    private void spawnDashFlames(Vec3 moved) {
        for (int i = 0; i < DASH_TRAIL_PUFFS; i++) {
            Vec3 point = this.position().subtract(moved.scale(this.random.nextDouble()));
            this.level().addParticle(ParticleTypes.CLOUD,
                    point.x + this.random.nextGaussian() * 0.55, point.y + 0.4 + this.random.nextDouble() * 2.4, point.z + this.random.nextGaussian() * 0.55,
                    -moved.x * 0.2, 0.0, -moved.z * 0.2);
        }
        for (SubmarineLamp thruster : THRUSTERS) {
            Vec3 exhaust = toWorld(thruster, 1.0f);
            for (int i = 0; i < DASH_EXHAUST_FLAMES; i++) {
                Vec3 point = exhaust.subtract(moved.scale(i / (double) DASH_EXHAUST_FLAMES));
                this.level().addParticle(ParticleTypes.FLAME,
                        point.x + this.random.nextGaussian() * 0.1, point.y + this.random.nextGaussian() * 0.1, point.z + this.random.nextGaussian() * 0.1,
                        -moved.x * 0.3, 0.0, -moved.z * 0.3);
            }
        }
    }

    private void spawnBoostTrail(Vec3 moved) {
        for (int i = 0; i < BOOST_TRAIL_BUBBLES; i++) {
            Vec3 point = this.position().subtract(moved.scale(this.random.nextDouble()));
            this.level().addParticle(i % 3 == 0 ? ParticleTypes.BUBBLE_COLUMN_UP : ParticleTypes.BUBBLE,
                    point.x + this.random.nextGaussian() * 0.55, point.y + 0.6 + this.random.nextDouble() * 3.0, point.z + this.random.nextGaussian() * 0.55,
                    -moved.x * 0.35 + this.random.nextGaussian() * 0.05, this.random.nextGaussian() * 0.05, -moved.z * 0.35 + this.random.nextGaussian() * 0.05);
        }
        for (SubmarineLamp thruster : THRUSTERS) {
            Vec3 exhaust = toWorld(thruster, 1.0f);
            for (int i = 0; i < BOOST_EXHAUST_BUBBLES; i++) {
                Vec3 point = exhaust.subtract(moved.scale(i / (double) BOOST_EXHAUST_BUBBLES));
                this.level().addParticle(ParticleTypes.BUBBLE,
                        point.x + this.random.nextGaussian() * 0.15, point.y + this.random.nextGaussian() * 0.15, point.z + this.random.nextGaussian() * 0.15,
                        -moved.x * 0.6, 0.0, -moved.z * 0.6);
            }
        }
    }

    private void onDoubleJump() {
        SubmarineClient.shakeFromStep(this, 0.4f);
        boolean inWater = this.isInWater();
        for (SubmarineLamp thruster : THRUSTERS) {
            Vec3 exhaust = toWorld(thruster, 1.0f);
            for (int i = 0; i < JUMP_JET_PARTICLES; i++) {
                this.level().addParticle(inWater ? ParticleTypes.BUBBLE : ParticleTypes.CLOUD,
                        exhaust.x + this.random.nextGaussian() * 0.15, exhaust.y - this.random.nextDouble() * 1.2, exhaust.z + this.random.nextGaussian() * 0.15,
                        this.random.nextGaussian() * 0.04, -0.3 - this.random.nextDouble() * 0.3, this.random.nextGaussian() * 0.04);
            }
        }
        for (int i = 0; i < JUMP_RING_POINTS; i++) {
            double angle = Mth.TWO_PI * i / JUMP_RING_POINTS;
            double x = Math.cos(angle);
            double z = Math.sin(angle);
            this.level().addParticle(inWater ? ParticleTypes.BUBBLE : ParticleTypes.CLOUD,
                    this.getX() + x * 0.8, this.getY() + 0.1, this.getZ() + z * 0.8, x * 0.25, -0.05, z * 0.25);
        }
    }

    void onLeap() {
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.PISTON_EXTEND, this.getSoundSource(), 1.0f, 0.45f + this.random.nextFloat() * 0.08f, false);
        SubmarineClient.shakeFromStep(this, 0.4f);
    }

    void onFootfall(float strength) {
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.IRON_GOLEM_STEP, this.getSoundSource(), 0.55f + 0.45f * strength, 0.5f + this.random.nextFloat() * 0.08f, false);
        SubmarineClient.shakeFromStep(this, 0.18f + strength * 0.9f);

        BlockPos below = BlockPos.containing(this.getX(), this.getY() - 0.2, this.getZ());
        BlockState ground = this.level().getBlockState(below);
        if (ground.getRenderShape() == RenderShape.INVISIBLE) return;
        int count = 4 + (int) (strength * 22);
        for (int i = 0; i < count; i++) {
            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                    this.getRandomX(0.6), this.getY() + 0.1, this.getRandomZ(0.6),
                    this.random.nextGaussian() * 0.12, 0.08 + strength * 0.12, this.random.nextGaussian() * 0.12);
        }
    }

    @Override
    protected float getPropellerSpinTarget(float speed) {
        return isOff() ? 0.0f : 0.05f + motion.thrust * 1.3f;
    }

    @Override
    protected void spawnPropellerBubbles(Vec3 moved, float speed) {
        if (motion.thrust < 0.2f) return;
        for (SubmarineLamp thruster : THRUSTERS) {
            Vec3 exhaust = toWorld(thruster, 1.0f);
            for (int i = 0; i < 2; i++) {
                this.level().addParticle(ParticleTypes.BUBBLE,
                        exhaust.x + this.random.nextGaussian() * 0.12, exhaust.y, exhaust.z + this.random.nextGaussian() * 0.12,
                        this.random.nextGaussian() * 0.02, -0.35 * motion.thrust, this.random.nextGaussian() * 0.02);
            }
        }
    }

    @Override
    public boolean isEngineAudible(float forward, float strafe, float rise) {
        return isInOperatingMedium() && (thrusting || boostTicks > 0);
    }

    @Override
    protected boolean suffersCrashes() {
        return false;
    }

    @Override
    protected boolean absorbsFallDamage() {
        return true;
    }

    @Override
    protected int getBaseMaxDepth() {
        return MAX_DEPTH;
    }

    @Override
    public int getBatteryCount() {
        return 3;
    }

    @Override
    public int getHoldRows() {
        return 1;
    }

    @Override
    public int getPreviewScale() {
        return 10;
    }

    @Override
    public Steering getSteering() {
        return Steering.WALK;
    }

    @Override
    protected double getBaseCruiseSpeed() {
        return 0.17;
    }

    @Override
    protected float getStrafeFactor() {
        return 0.5f;
    }

    @Override
    protected float getReverseFactor() {
        return 0.65f;
    }

    @Override
    protected float getTurnSmoothTicks() {
        return 5.0f;
    }

    @Override
    protected float getMaxPitch() {
        return 65.0f;
    }

    @Override
    public SubmarineLamp[] getLamps() {
        return LAMPS;
    }

    @Override
    public double getHullPivotHeight() {
        return 2.2;
    }

    @Override
    public double getWindowDistance() {
        return 0.8;
    }

    @Override
    protected double getSeatHeight() {
        return 2.0;
    }

    @Override
    protected double getSeatForward() {
        return 0.12;
    }

    @Override
    protected double getBaseBeamRange() {
        return 36.0;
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
    public float getMoveSoundPitch() {
        return 0.85f;
    }

    @Override
    public float getFogBoost() {
        return 2.0f;
    }

    @Override
    public float getHullWobble() {
        return 0.0f;
    }

    @Override
    public float getTheoreticalScale() {
        return 26.0f;
    }

    @Override
    public int getEntityColor() {
        return 0xC2CAD0;
    }

    @Override
    public int getWaypointFillColor() {
        return 0xC2CAD0;
    }

    @Override
    public int getWaypointBorderColor() {
        return 0xF1F3F5;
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
        return "SeaTitan";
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
