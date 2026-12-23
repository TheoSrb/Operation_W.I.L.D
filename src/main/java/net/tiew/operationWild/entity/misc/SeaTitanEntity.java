package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.core.OWUtils;
import org.joml.Matrix4f;

import java.util.UUID;

public class SeaTitanEntity extends Submarine {

    public static final int MAX_DEPTH = 260;

    private static final double SINK_ACCELERATION = 0.024;
    private static final double DIVE_ACCELERATION = 0.014;
    private static final double THRUST_ACCELERATION = 0.044;
    private static final double VERTICAL_DRAG = 0.92;
    private static final double LAND_SPEED_RATIO = 0.6;
    private static final double GROUND_GLIDE_TICKS = 4.0;
    private static final double WATER_GLIDE_TICKS = 16.0;
    private static final double THRUST_MIN_SUBMERSION = 0.45;
    private static final double THRUST_FADE = 0.3;

    private static final int PUNCH_COOLDOWN = 15;
    private static final int PUNCH_IMPACT_TICK = 9;
    private static final double PUNCH_REACH = 5.0;
    private static final double PUNCH_WIDTH = 1.0;
    private static final float PUNCH_DAMAGE = 16.0f;
    private static final double PUNCH_KNOCKBACK = 0.9;

    private static final SubmarineLamp[] LAMPS = {
            new SubmarineLamp(1.25, 3.68, 0.8, 0.24f, 4.0f),
            new SubmarineLamp(-1.25, 3.68, 0.8, 0.24f, -4.0f)
    };
    private static final SubmarineLamp[] THRUSTERS = {
            new SubmarineLamp(0.41, 2.1, -1.2),
            new SubmarineLamp(-0.41, 2.1, -1.2)
    };

    private static final EntityDataAccessor<Integer> PUNCHES = SynchedEntityData.defineId(SeaTitanEntity.class, EntityDataSerializers.INT);

    public final SeaTitanMotion motion = new SeaTitanMotion();
    private Matrix4f cockpitPose;
    private int punchCooldown = 0;
    private int punchImpact = 0;

    public SeaTitanEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 600.0D).add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.FOLLOW_RANGE, 10.0D).add(Attributes.ATTACK_DAMAGE, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        if (punchCooldown > 0) punchCooldown--;
        if (punchImpact > 0 && --punchImpact == 0) landPunch();
        if (this.getControllingPassenger() == null && this.isInWater()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0, -SINK_ACCELERATION * 1.5, 0));
        }
    }

    @Override
    public void propel(float forward, float strafe, float rise) {
        if (!this.isAlive()) return;
        absorbCollisions();

        boolean inWater = this.isInWater();
        double power = getCruiseSpeed() * (inWater ? 1.0 : LAND_SPEED_RATIO) / Math.max(1.0, Math.sqrt(forward * forward + strafe * strafe));
        Vec3 stride = new Vec3(
                -strafe * getStrafeFactor() * power,
                0,
                forward * (forward < 0 ? getReverseFactor() : 1.0f) * power)
                .yRot(-this.getYRot() * Mth.DEG_TO_RAD);

        double keep = Math.exp(-1.0 / (this.onGround() ? GROUND_GLIDE_TICKS : WATER_GLIDE_TICKS));
        double x = pilotVelocity.x * keep + stride.x * (1.0 - keep);
        double z = pilotVelocity.z * keep + stride.z * (1.0 - keep);
        double y = inWater ? verticalVelocity(rise) : this.getDeltaMovement().y;

        pilotVelocity = new Vec3(x, y, z);
        this.setDeltaMovement(pilotVelocity);
    }

    private double verticalVelocity(float rise) {
        double velocity = pilotVelocity.y * VERTICAL_DRAG - SINK_ACCELERATION;
        if (rise > 0) {
            double submersion = Math.min(1.0, this.getFluidHeight(FluidTags.WATER) / this.getBbHeight());
            velocity += THRUST_ACCELERATION * Mth.clamp((submersion - THRUST_MIN_SUBMERSION) / THRUST_FADE, 0.0, 1.0);
        } else if (rise < 0) {
            velocity -= DIVE_ACCELERATION;
        }
        return velocity;
    }

    public void punch() {
        if (punchCooldown > 0 || isOff() || !this.isAlive()) return;
        punchCooldown = PUNCH_COOLDOWN;
        punchImpact = PUNCH_IMPACT_TICK;
        this.entityData.set(PUNCHES, this.entityData.get(PUNCHES) + 1);
        this.playSound(SoundEvents.PISTON_EXTEND, 0.9f, 0.55f + this.random.nextFloat() * 0.1f);
    }

    private void landPunch() {
        LivingEntity pilot = this.getControllingPassenger();
        if (pilot == null) return;
        Vec3 aim = getBeamDirection(1.0f);
        Vec3 shoulder = this.position().add(0, getBbHeight() * 0.7, 0);
        AABB area = new AABB(shoulder, shoulder.add(aim.scale(PUNCH_REACH))).inflate(PUNCH_WIDTH);
        boolean connected = false;
        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, area, living -> canPunch(pilot, living))) {
            if (!target.hurt(this.damageSources().mobAttack(this), PUNCH_DAMAGE)) continue;
            OWUtils.pushResisted(this, target, aim.x * PUNCH_KNOCKBACK, aim.y * PUNCH_KNOCKBACK * 0.5 + 0.15, aim.z * PUNCH_KNOCKBACK);
            connected = true;
        }
        if (connected) this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 0.6f);
    }

    private boolean canPunch(LivingEntity pilot, LivingEntity target) {
        if (target == this || !target.isAlive() || target instanceof ArmorStand || this.hasPassenger(target)) return false;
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
        if (PUNCHES.equals(key) && motion != null && this.level().isClientSide && this.tickCount > 2) {
            motion.startPunch(this, this.entityData.get(PUNCHES) % 2 == 0);
        }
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
        builder.define(PUNCHES, 0);
    }

    @Override
    protected void tickMotionVisuals(Vec3 moved) {
        motion.tick(this, moved);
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
        return this.isInWater() && rise > 0.0f;
    }

    @Override
    protected boolean absorbsFallDamage() {
        return true;
    }

    @Override
    public int getMaxDepth() {
        return MAX_DEPTH;
    }

    @Override
    public Steering getSteering() {
        return Steering.WALK;
    }

    @Override
    protected double getCruiseSpeed() {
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
    protected double getSeatHeight() {
        return 2.0;
    }

    @Override
    protected double getSeatForward() {
        return 0.12;
    }

    @Override
    public double getBeamRange() {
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
