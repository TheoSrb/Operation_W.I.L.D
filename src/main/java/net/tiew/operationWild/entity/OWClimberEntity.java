package net.tiew.operationWild.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.OWClientHooks;
import net.tiew.operationWild.entity.misc.MantisCling;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public abstract class OWClimberEntity extends OWEntity {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    protected static final float DIAGONAL_RATIO = 0.7071f;
    protected static final int CLING_FALL_GRACE_TICKS = 14;
    protected static final float ORIENT_RATE = 0.27f;
    protected static final float ORIENT_MIN_STEP = 1.5f * Mth.DEG_TO_RAD;
    protected static final float ORIENT_MAX_STEP = 19f * Mth.DEG_TO_RAD;
    protected static final float ORIENT_ACCELERATION = 5f * Mth.DEG_TO_RAD;
    protected static final double RELIEF_AHEAD = 0.65;
    protected static final double RELIEF_SIDE = 0.55;
    protected static final double RELIEF_DEPTH = 0.6;
    protected static final float RELIEF_SHARE = 0.7f;
    protected static final float RELIEF_MAX_TILT = 26f * Mth.DEG_TO_RAD;
    protected static final float RELIEF_MAX_SINK = 0.35f;
    protected static final float RELIEF_RESPONSE = 0.22f;
    protected static final double STRIKE_SURFACE_DEPTH = 0.5;
    protected static final double STEP_MIN_RISE = 0.3;
    protected static final double STEP_MAX_RISE = 1.1;
    protected static final float STEP_DRAG = 0.62f;
    protected static final float DROP_MAX_LIFT = 1.1f;
    protected static final float ORIENT_EPSILON = 0.5f * Mth.DEG_TO_RAD;
    protected static final float CLING_BLEND_STEP = 0.2f;
    protected static final float RUN_BLEND_STEP = 0.2f;
    protected static final double GAIT_ORIGIN = 4096.0;
    protected static final float MODEL_ORIGIN_Y = 1.501f;
    protected static final double CLING_STEP_HEIGHT = 1.05;

    private static final EntityDataAccessor<Integer> DATA_CLING_MODE = SynchedEntityData.defineId(OWClimberEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Quaternionf> DATA_CLING_ORIENTATION = SynchedEntityData.defineId(OWClimberEntity.class, EntityDataSerializers.QUATERNION);

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    protected final MantisCling cling = new MantisCling(this);
    protected boolean clingJumpWasDown = false;
    protected int clingFallGrace = 0;

    protected final Quaternionf orientation = new Quaternionf();
    protected final Quaternionf orientationO = new Quaternionf();
    protected boolean leaning = false;
    protected boolean leaningO = false;
    protected float orientationYaw = 0f;
    protected float orientationTurn = 0f;
    protected float reliefPitch = 0f;
    protected float reliefRoll = 0f;
    protected float reliefSink = 0f;
    protected float reliefSinkO = 0f;
    protected float stepSink = 0f;
    protected float stepSinkO = 0f;

    protected int airborneTicks = 0;
    protected float clingBlend = 0f;
    protected float clingBlendO = 0f;
    protected float runBlend = 0f;
    protected float runBlendO = 0f;
    protected double gait = GAIT_ORIGIN;
    protected double gaitO = GAIT_ORIGIN;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    protected OWClimberEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CLING_MODE, MantisCling.FREE);
        builder.define(DATA_CLING_ORIENTATION, new Quaternionf());
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        float speed = super.getRiddenSpeedVehicle(player);
        return player.xxa != 0 && player.zza != 0 ? speed * DIAGONAL_RATIO : speed;
    }

    @Override
    protected boolean canStrafeRidden() {
        return true;
    }

    @Override
    public boolean ridesEvenlyAllWays() {
        return true;
    }

    @Override
    protected float riddenReverseSpeed() {
        return this.clingSpeed(this.isRunning());
    }

    @Override
    protected float riddenStrafeSpeed(Player player) {
        float speed = this.clingSpeed(this.isRunning());
        return player.zza != 0 ? speed * DIAGONAL_RATIO : speed;
    }

    protected float riddenRunSpeed() {
        return this.getSpeed() * (vehicleRunSpeedMultiplier() / 1.75f);
    }

    protected float riddenWalkSpeed() {
        return (this.getSpeed() / 3) * (vehicleWalkSpeedMultiplier() / 2);
    }

    // ------------ ESCALADE, BOND ET PLANÉ ------------

    @Override
    public void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        if (!this.isLocalPilot()) return;
        boolean jumpDown = OWClientHooks.isJumpKeyDown();
        cling.tick(new MantisCling.Input(Math.signum(player.zza), Math.signum(player.xxa), player.getYRot(), player.getXRot(),
                jumpDown && !clingJumpWasDown, this.isRunning()));
        clingJumpWasDown = jumpDown;
    }

    protected boolean isLocalPilot() {
        return this.level().isClientSide() && this.isControlledByLocalInstance() && this.getControllingPassenger() instanceof Player;
    }

    public MantisCling cling() { return cling; }

    protected boolean drivesOwnCling() {
        return false;
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.level().isClientSide() || !this.drivesOwnCling() || !cling.ownsMotion()) {
            super.travel(travelVector);
            return;
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.calculateEntityAnimation(false);
        this.tryCheckInsideBlocks();
    }

    public double clingLeapFactor() {
        return 1.0;
    }

    public AABB clingGripBox(AABB box) {
        return new AABB(box.minX, Math.min(box.minY + CLING_STEP_HEIGHT, box.maxY - 0.2), box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    protected void playLeapSound() {
    }

    public boolean canCling(int mode) {
        return this.isAlive() && !(MantisCling.isSurfaced(mode) ? this.isUnderWater() : this.isInWater()) && !this.isInLava() && !this.isSitting() && !this.isKnockedOut()
                && !this.isSleeping() && !this.isNapping() && !this.isSliding() && !this.isSlideMotionActive()
                && !(MantisCling.isSurfaced(mode) && this.isAttackLocked());
    }

    public float clingSpeed(boolean running) {
        return running ? this.riddenRunSpeed() : this.riddenWalkSpeed();
    }

    public void carryClingSpeed(float speed) {
        this.carryRiddenSpeed(speed);
    }

    public void faceBodyYaw(float yaw) {
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    public void publishCling(int mode, Quaternionf orientation, int event) {
        if (this.level().isClientSide()) OWClientHooks.sendMantisCling(mode, new Quaternionf(orientation), event);
        else this.receiveCling(mode, orientation, event);
    }

    public void receiveCling(int mode, Quaternionf orientation, int event) {
        int safeMode = Mth.clamp(mode, MantisCling.FREE, MantisCling.GLIDE);
        if (!orientation.isFinite() || orientation.lengthSquared() < 1.0E-4f) return;
        this.entityData.set(DATA_CLING_MODE, safeMode);
        this.entityData.set(DATA_CLING_ORIENTATION, new Quaternionf(orientation).normalize());
        if (safeMode != MantisCling.FREE) this.refreshFallGrace();
        if (event > MantisCling.EVENT_NONE && event <= MantisCling.EVENT_LAND) this.playClingEvent(event);
    }

    protected void refreshFallGrace() {
        this.fallDistance = 0f;
        clingFallGrace = CLING_FALL_GRACE_TICKS;
    }

    protected void playClingEvent(int event) {
        Direction surface = this.surfaceDirection();
        Vec3 into = new Vec3(surface.getStepX(), surface.getStepY(), surface.getStepZ());
        Vec3 center = this.getBoundingBox().getCenter();
        double reach = (surface.getAxis() == Direction.Axis.Y ? this.getBbHeight() : this.getBbWidth()) * 0.5;
        BlockState state = this.level().getBlockState(BlockPos.containing(center.add(into.scale(reach + 0.3))));
        SoundType sound = state.getSoundType();
        switch (event) {
            case MantisCling.EVENT_GRIP -> {
                if (!state.isAir()) this.playSound(sound.getHitSound(), sound.getVolume() * 0.8f, sound.getPitch() * 1.2f);
            }
            case MantisCling.EVENT_LAND -> {
                if (!state.isAir()) this.playSound(sound.getFallSound(), sound.getVolume() * 0.8f, sound.getPitch());
            }
            case MantisCling.EVENT_LEAP -> this.playLeapSound();
            default -> {
            }
        }
        if (state.isAir() || !(this.level() instanceof ServerLevel server)) return;
        Vec3 at = center.add(into.scale(reach));
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y, at.z, 6, 0.3, 0.25, 0.3, 0.1);
    }

    protected void tickClingServer() {
        if (clingFallGrace > 0) clingFallGrace--;
        int mode = this.entityData.get(DATA_CLING_MODE);
        if (mode == MantisCling.FREE) return;
        if (!(this.getControllingPassenger() instanceof Player) && !this.isNoAi() && !this.drivesOwnCling()) {
            this.entityData.set(DATA_CLING_MODE, MantisCling.FREE);
            return;
        }
        this.refreshFallGrace();
    }

    public int clingMode() { return this.isLocalPilot() ? cling.mode() : this.entityData.get(DATA_CLING_MODE); }

    public boolean isClinging() { return MantisCling.isSurfaced(this.clingMode()); }

    public boolean hangsUpsideDown() { return this.isClinging() && this.surfaceDirection() == Direction.UP; }

    protected Direction surfaceDirection() {
        if (!this.isClinging()) return Direction.DOWN;
        Vector3f normal = this.targetOrientation().transform(new Vector3f(0f, 1f, 0f));
        return Direction.getNearest(-normal.x, -normal.y, -normal.z);
    }

    protected Quaternionf targetOrientation() {
        return this.isLocalPilot() ? cling.orientation() : new Quaternionf(this.entityData.get(DATA_CLING_ORIENTATION));
    }

    @Override
    protected boolean ownsRiddenMotion() {
        return this.isLocalPilot() && cling.ownsMotion();
    }

    @Override
    protected void afterRiddenTick(Player player, float yawOBefore, float yawBefore, float bodyBefore) {
        int mode = this.clingMode();
        if (mode == MantisCling.FREE || mode == MantisCling.GLIDE) return;
        this.yRotO = yawOBefore;
        this.setYRot(yawBefore);
        this.yBodyRot = this.level().isClientSide() ? bodyBefore : yawBefore;
        this.yHeadRot = this.yBodyRot;
    }

    @Override
    protected AABB strikeBox(double width, double height, double reach) {
        if (!this.isClinging()) return super.strikeBox(width, height, reach);
        Vec3 up = this.surfaceAxis(0f, 1f, 0f);
        Vec3 foot = this.surfaceContact().add(this.surfaceAxis(0f, 0f, 1f).scale(reach));
        double half = width / 2;
        return new AABB(foot.subtract(up.scale(STRIKE_SURFACE_DEPTH)), foot.add(up.scale(height + STRIKE_SURFACE_DEPTH)))
                .inflate(half * (1 - Math.abs(up.x)), half * (1 - Math.abs(up.y)), half * (1 - Math.abs(up.z)));
    }

    protected Vec3 surfaceAxis(float x, float y, float z) {
        return new Vec3(this.targetOrientation().transform(new Vector3f(x, y, z)));
    }

    protected Vec3 surfaceContact() {
        Vec3 up = this.surfaceAxis(0f, 1f, 0f);
        double base = Math.abs(up.y) > 0.5 ? this.getBbHeight() * 0.5 : this.getBbWidth() * 0.5;
        return this.getBoundingBox().getCenter().subtract(up.scale(base));
    }

    @Override
    public float maxUpStep() {
        return this.isClinging() ? 0f : super.maxUpStep();
    }

    @Override
    public boolean onClimbable() {
        return this.clingMode() == MantisCling.FREE && super.onClimbable();
    }

    @Override
    protected boolean absorbsFallDamage() {
        return clingFallGrace > 0 || this.clingMode() != MantisCling.FREE;
    }

    @Override
    public void calculateEntityAnimation(boolean includeHeight) {
        super.calculateEntityAnimation(includeHeight || this.isClinging());
    }

    protected abstract Vector3f seatFeet(Entity passenger);

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

        Vector3f feet = this.seatFeet(passenger);
        float scale = this.modelRenderScale();
        Vector3f seat = new Vector3f(feet.x, MODEL_ORIGIN_Y - feet.y, -feet.z).mul(scale);

        passenger.fallDistance = 0f;
        Quaternionf lean = this.worldOrientation(seatPartialTick);
        if (lean == null) {
            yawRotation(this.yBodyRot).transform(seat);
            function.accept(passenger, this.getX() + seat.x, this.getY() + seat.y + this.stepSink(seatPartialTick), this.getZ() + seat.z);
        } else {
            float eye = passenger.getEyeHeight();
            Vec3 origin = this.surfaceOrigin(lean, seatPartialTick);
            lean.transform(seat);
            Vector3f head = lean.transform(new Vector3f(0f, eye, 0f));
            function.accept(passenger, this.getX() + origin.x + seat.x + head.x,
                    this.getY() + origin.y + seat.y + head.y - eye, this.getZ() + origin.z + seat.z + head.z);
        }
        if (passenger instanceof LivingEntity living) living.yBodyRot = this.yBodyRot;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        if (!this.isClinging()) return super.getDismountLocationForPassenger(passenger);
        super.getDismountLocationForPassenger(passenger);
        AABB box = this.getBoundingBox();
        double top = box.maxY - passenger.getBbHeight() - 0.02;
        AABB hanging = passenger.getDimensions(passenger.getPose()).makeBoundingBox(this.getX(), top, this.getZ());
        return new Vec3(this.getX(), this.level().noBlockCollision(passenger, hanging) ? top : box.minY, this.getZ());
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    protected void tickClingClient() {
        tickOrientation();
        tickStepSink();

        clingBlendO = clingBlend;
        runBlendO = runBlend;
        int mode = this.clingMode();
        airborneTicks = this.onGround() || this.isInWater() || MantisCling.isSurfaced(mode) ? 0 : airborneTicks + 1;
        tickAirPose(mode);
        clingBlend = Mth.approach(clingBlend, MantisCling.isSurfaced(mode) ? 1f : 0f, CLING_BLEND_STEP);
        runBlend = Mth.approach(runBlend, this.isRunning() || this.getState() == 2 ? 1f : 0f, RUN_BLEND_STEP);

        tickGait();
    }

    protected void tickAirPose(int mode) {
    }

    protected boolean hasLegsInAir() {
        return false;
    }

    protected void tickLegSteps() {
    }

    protected void tickStepSink() {
        stepSinkO = stepSink;
        stepSink *= STEP_DRAG;
        double rise = this.getY() - this.yo;
        double shift = Math.max(Math.abs(this.getX() - this.xo), Math.abs(this.getZ() - this.zo));
        if (this.onGround() && !this.isClinging() && rise > STEP_MIN_RISE && rise < STEP_MAX_RISE && shift < 1.0) stepSink -= (float) rise * STEP_DRAG;
        if (cling.isDescending() && rise < -STEP_MIN_RISE && shift < 1.0) stepSink = Math.min(DROP_MAX_LIFT, stepSink - (float) rise * STEP_DRAG);
        if (Math.abs(stepSink) < 0.01f) stepSink = 0f;
    }

    protected float stepSink(float partialTick) { return Mth.lerp(partialTick, stepSinkO, stepSink); }

    protected void tickGait() {
        gaitO = gait;
        Vector3f ahead = orientation.transform(new Vector3f(0f, 0f, 1f));
        Vector3f up = orientation.transform(new Vector3f(0f, 1f, 0f));
        Vec3 moved = new Vec3(this.getX() - this.xo, this.getY() - this.yo, this.getZ() - this.zo);
        Vec3 normal = new Vec3(up);
        Vec3 along = moved.subtract(normal.scale(moved.dot(normal)));
        double distance = Math.min(1.0, along.length());
        if (distance < 1.0E-4) return;
        gait += along.dot(new Vec3(ahead)) < -0.3 * distance ? -distance : distance;

        if (this.hasLegsInAir() || this.isInWater() || airborneTicks > 1) return;
        tickLegSteps();
    }

    protected void tickOrientation() {
        orientationO.set(orientation);
        leaningO = leaning;
        Quaternionf upright = yawRotation(this.yBodyRot);
        reliefSinkO = reliefSink;
        if (this.isClinging()) {
            Quaternionf target = this.targetOrientation();
            this.tickRelief(target);
            approach(orientation, target.rotateX(reliefPitch).rotateZ(-reliefRoll));
            leaning = true;
        } else if (leaning) {
            Quaternionf residual = new Quaternionf(orientation).mul(yawRotation(orientationYaw).invert());
            leaning = approach(residual, new Quaternionf()) > ORIENT_EPSILON;
            orientation.set(leaning ? residual.mul(upright) : upright);
            settleRelief(0f, 0f, 0f);
        } else {
            orientation.set(upright);
            orientationTurn = 0f;
            reliefPitch = reliefRoll = reliefSink = 0f;
        }
        orientationYaw = this.yBodyRot;
    }

    protected void tickRelief(Quaternionf target) {
        if (this.clingMode() != MantisCling.CLING) {
            settleRelief(0f, 0f, 0f);
            return;
        }
        Vec3 normal = new Vec3(target.transform(new Vector3f(0f, 1f, 0f)));
        Vec3 ahead = new Vec3(target.transform(new Vector3f(0f, 0f, 1f))).scale(RELIEF_AHEAD);
        Vec3 side = new Vec3(target.transform(new Vector3f(1f, 0f, 0f))).scale(RELIEF_SIDE);
        double frontLeft = reliefDepth(ahead.add(side), normal);
        double frontRight = reliefDepth(ahead.subtract(side), normal);
        double backLeft = reliefDepth(side.subtract(ahead), normal);
        double backRight = reliefDepth(side.add(ahead).reverse(), normal);
        double middle = reliefDepth(Vec3.ZERO, normal);

        float pitch = (float) Math.atan((frontLeft + frontRight - backLeft - backRight) / (4 * RELIEF_AHEAD));
        float roll = (float) Math.atan((frontLeft + backLeft - frontRight - backRight) / (4 * RELIEF_SIDE));
        double sink = (frontLeft + frontRight + backLeft + backRight + middle) / 5;
        settleRelief(Mth.clamp(pitch * RELIEF_SHARE, -RELIEF_MAX_TILT, RELIEF_MAX_TILT),
                Mth.clamp(roll * RELIEF_SHARE, -RELIEF_MAX_TILT, RELIEF_MAX_TILT),
                (float) Mth.clamp(sink * RELIEF_SHARE, 0, RELIEF_MAX_SINK));
    }

    protected void settleRelief(float pitch, float roll, float sink) {
        reliefPitch += (pitch - reliefPitch) * RELIEF_RESPONSE;
        reliefRoll += (roll - reliefRoll) * RELIEF_RESPONSE;
        reliefSink += (sink - reliefSink) * RELIEF_RESPONSE;
    }

    protected double reliefDepth(Vec3 offset, Vec3 normal) {
        double base = Math.abs(normal.y) > 0.5 ? this.getBbHeight() * 0.5 : this.getBbWidth() * 0.5;
        Vec3 from = this.getBoundingBox().getCenter().add(offset);
        Vec3 to = from.subtract(normal.scale(base + RELIEF_DEPTH));
        BlockHitResult hit = this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() == HitResult.Type.MISS) return RELIEF_DEPTH;
        return Math.max(-RELIEF_DEPTH, hit.getLocation().distanceTo(from) - base);
    }

    protected float approach(Quaternionf from, Quaternionf to) {
        float angle = 2f * (float) Math.acos(Mth.clamp(Math.abs(from.dot(to)), 0f, 1f));
        if (angle <= ORIENT_EPSILON) {
            from.set(to);
            orientationTurn = 0f;
            return 0f;
        }
        float step = Mth.clamp(Math.min(angle * ORIENT_RATE, orientationTurn + ORIENT_ACCELERATION), ORIENT_MIN_STEP, ORIENT_MAX_STEP);
        orientationTurn = step;
        from.slerp(to, Math.min(1f, step / angle)).normalize();
        return Math.max(0f, angle - step);
    }

    protected static Quaternionf yawRotation(float yaw) {
        return new Quaternionf().rotationY(-yaw * Mth.DEG_TO_RAD);
    }

    @Nullable
    protected Quaternionf worldOrientation(float partialTick) {
        if (!this.level().isClientSide()) return this.isClinging() ? this.targetOrientation() : null;
        if (!leaning && !leaningO) return null;
        return new Quaternionf(orientationO).slerp(orientation, partialTick);
    }

    protected Vec3 surfaceOrigin(Quaternionf orientation, float partialTick) {
        Vector3f normal = orientation.transform(new Vector3f(0f, 1f, 0f));
        float halfHeight = this.getBbHeight() * 0.5f;
        float flat = Mth.sqrt(normal.x * normal.x + normal.z * normal.z);
        float reach = this.getBbWidth() * 0.5f * flat + halfHeight * Math.abs(normal.y) + Mth.lerp(partialTick, reliefSinkO, reliefSink);
        return new Vec3(-normal.x * reach, halfHeight - normal.y * reach + this.stepSink(partialTick), -normal.z * reach);
    }

    @Override
    public @Nullable Quaternionf riderSurfaceRotation(float partialTick) {
        Quaternionf world = this.worldOrientation(partialTick);
        if (world == null) return null;
        return world.mul(yawRotation(Mth.rotLerp(partialTick, this.yBodyRotO, this.yBodyRot)).invert());
    }

    public Vec3 surfaceOffset(float partialTick) {
        Quaternionf world = this.worldOrientation(partialTick);
        return world == null ? new Vec3(0, this.stepSink(partialTick), 0) : this.surfaceOrigin(world, partialTick);
    }

    public float clingBlend(float partialTick) { return Mth.lerp(partialTick, clingBlendO, clingBlend); }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public double gait(float partialTick) { return Mth.lerp(partialTick, gaitO, gait); }
}
