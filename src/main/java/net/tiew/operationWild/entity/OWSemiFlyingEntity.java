package net.tiew.operationWild.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.core.OWArena;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Flight;
import net.tiew.operationWild.entity.goals.flying.OWAerialWanderGoal;
import net.tiew.operationWild.entity.navigation.OWGroundPathNavigation;
import org.jetbrains.annotations.Nullable;

public abstract class OWSemiFlyingEntity extends OWEntity {

    public static final int FLIGHT_GROUND = 0;
    public static final int FLIGHT_FLAP = 1;
    public static final int FLIGHT_FAST = 2;
    public static final int FLIGHT_CLIMB = 3;
    public static final int FLIGHT_GLIDE = 4;
    public static final int FLIGHT_HOVER = 5;

    private static final EntityDataAccessor<Integer> FLIGHT_STATE = SynchedEntityData.defineId(OWSemiFlyingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLIGHT_TAKEOFF = SynchedEntityData.defineId(OWSemiFlyingEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLIGHT_LAND = SynchedEntityData.defineId(OWSemiFlyingEntity.class, EntityDataSerializers.INT);

    private static final float AIR_BLEND_IN = 0.12f;
    private static final float AIR_BLEND_OUT = 0.2f;
    private static final float SOAR_BLEND_RATE = 0.06f;
    private static final float CLIMB_BLEND_RATE = 0.1f;
    private static final double ARRIVAL_DISTANCE_SQR = 1.5;
    private static final double LANDING_SLOWDOWN = 0.15;
    private static final int LANDING_SEARCH_RADIUS = 20;
    private static final int LANDING_SEARCH_SAMPLES = 14;
    private static final int KO_FALL_GRACE_TICKS = 10;

    private final OWFlightController flight = new OWFlightController(this);
    private final OWGroundPathNavigation groundNavigation;
    private final OWFlyingNavigation airNavigation;

    private int fallGraceTicks = 0;
    private int koFallTicks = 0;
    private boolean stoppedByWater = false;
    private boolean fellFromFlight = false;
    private int staleGroundTicks = 0;
    private int takeoffCooldown = 0;
    private int airTaskTicks = 0;
    private boolean landingRequested = false;
    private Vec3 landingTarget = null;
    private float wildYaw = 0f;
    private double wildSpeed = 0;
    private int wildSteerTick = Integer.MIN_VALUE;
    private double referenceMovementSpeed = 0;

    private int seenTakeoff = 0;
    private int seenLand = 0;
    private int takeoffAge = -1;
    private int landAge = -1;
    private float airBlend, airBlendO;
    private float soarBlend, soarBlendO;
    private float climbBlend, climbBlendO;
    private float hoverBlend, hoverBlendO;
    private float flapClock = 0f;
    private float flapClockO = 0f;

    protected OWSemiFlyingEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        this.groundNavigation = new OWGroundPathNavigation(this, level);
        this.airNavigation = new OWFlyingNavigation(this, level);
        this.moveControl = new OWFlyMoveControl(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FLIGHT_STATE, FLIGHT_GROUND);
        builder.define(FLIGHT_TAKEOFF, 0);
        builder.define(FLIGHT_LAND, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(9, new OWAerialWanderGoal(this));
    }

    /** Cruising speed in blocks per tick while the rider holds forward. */
    public double vehicleFlySpeed() {
        return Flight.FLY_SPEED;
    }

    /** Fast flight speed in blocks per tick, used while the rider sprints forward. */
    public double vehicleFlyRunSpeed() {
        return Flight.FLY_RUN_SPEED;
    }

    /** Top speed a glide can build up while diving. Flapping flight never dives faster than its own speed. */
    public double vehicleDiveSpeed() {
        return Flight.DIVE_SPEED;
    }

    /** Whether this species can glide at all. When false, it always flaps: diving only changes direction without building speed, and an exhausted flyer sinks slowly instead of gliding down. */
    public boolean canGlideInFlight() {
        return true;
    }

    /** Nose-down angle in degrees from which flying forward turns into a glide. Steeper values ask for a franker dive. */
    public float vehicleGlideEntryPitch() {
        return Flight.GLIDE_ENTRY_PITCH;
    }

    /** Speed below which a glide ends and the mount starts flapping again, once it no longer dives past the entry angle. */
    public double vehicleGlideExitSpeed() {
        return Flight.GLIDE_EXIT_SPEED;
    }

    /** Speed lost each tick while gliding; a higher value makes glides shorter. */
    public double vehicleGlideDrag() {
        return Flight.GLIDE_DRAG;
    }

    /** Height lost each tick while gliding level; lower values give flatter, longer glides. */
    public double vehicleGlideSink() {
        return Flight.GLIDE_SINK;
    }

    /** Speed gained per tick while gliding nose down, scaled by how steep the dive is. */
    public double vehicleGlideDiveGain() {
        return Flight.GLIDE_DIVE_GAIN;
    }

    /** Speed lost per tick while gliding nose up, scaled by how steep the climb is. */
    public double vehicleGlideClimbLoss() {
        return Flight.GLIDE_CLIMB_LOSS;
    }

    /** How much height a fast glide regains when pulling the nose up, trading speed for altitude. */
    public double vehicleGlideLiftFactor() {
        return Flight.GLIDE_LIFT_FACTOR;
    }

    /** Vertical speed while the rider holds Jump to climb; also caps how fast flying forward nose up can climb. */
    public double vehicleClimbSpeed() {
        return Flight.CLIMB_SPEED;
    }

    /** Length of the takeoff rise in ticks. A longer takeoff reaches the same height, just more slowly. */
    public int vehicleTakeoffDuration() {
        return Flight.TAKEOFF_TICKS;
    }

    /** Initial upward impulse on takeoff, which sets how high the mount jumps off the ground. */
    public double vehicleTakeoffLift() {
        return Flight.TAKEOFF_LIFT;
    }

    /** Fraction of the gap to the target speed recovered each tick when speeding up. Lower values feel heavier. */
    public double vehicleFlyAcceleration() {
        return Flight.FLY_ACCELERATION;
    }

    /** Fraction of the speed lost each tick when the rider releases forward. The Back key brake uses its own constant. */
    public double vehicleFlyDeceleration() {
        return Flight.FLY_DECELERATION;
    }

    /** Maximum turn rate in degrees per tick during normal flight; the actual rate eases in and out toward it. */
    public float vehicleFlyTurnSpeed() {
        return Flight.FLY_TURN_SPEED;
    }

    /** Maximum turn rate in degrees per tick during fast flight, usually wider than normal flight. */
    public float vehicleFlyRunTurnSpeed() {
        return Flight.FLY_RUN_TURN_SPEED;
    }

    /** Maximum turn rate in degrees per tick while gliding. */
    public float vehicleGlideTurnSpeed() {
        return Flight.GLIDE_TURN_SPEED;
    }

    /** Vital energy added each tick while flapping forward (energy is inverted: higher means more tired). */
    public float flyEnergyCost() {
        return Flight.FLY_ENERGY;
    }

    /** Extra vital energy per tick during fast flight, on top of the flapping cost. It replaces the ground running cost while airborne. */
    public float flyRunEnergyCost() {
        return Flight.FLY_RUN_ENERGY;
    }

    /** Vital energy added each tick while hovering in place. */
    public float hoverEnergyCost() {
        return Flight.HOVER_ENERGY;
    }

    /** Vital energy added each tick while climbing with Jump held. */
    public float climbEnergyCost() {
        return Flight.CLIMB_ENERGY;
    }

    /** Vital energy added each tick while gliding; kept very low so gliding is almost free. */
    public float glideEnergyCost() {
        return Flight.GLIDE_ENERGY;
    }

    /** Flat vital energy cost of each takeoff from the ground. */
    public float takeoffEnergyCost() {
        return Flight.TAKEOFF_ENERGY;
    }

    /** Flight speed of the unridden AI, multiplied when fleeing or chasing a target. */
    public double wildFlySpeed() {
        return Flight.WILD_FLY_SPEED;
    }

    /** Speed of the unridden AI while gliding in circles. */
    public double wildGlideSpeed() {
        return Flight.WILD_GLIDE_SPEED;
    }

    /** Turn rate of the unridden AI in degrees per tick. */
    public float wildFlyTurnSpeed() {
        return Flight.WILD_TURN_SPEED;
    }

    /** Half wingspan in blocks, used to place the wind trails at the wing tips. */
    public double wingSpan() {
        return this.getBbWidth() * 1.4 + 0.5;
    }

    /** Sound played on each wing beat, in sync with the flap cycle. Returns null for a silent flyer. */
    @Nullable
    public SoundEvent wingFlapSound() {
        return null;
    }

    /** Length in seconds of one wing beat for the given flight state; match it to the flight animations so sound and wings stay in sync. */
    public float wingFlapPitch() {
        return 1f;
    }

    public float flapCycleSeconds(int state) {
        return state == FLIGHT_FAST ? 0.5f : 1.0f;
    }

    /** Blocks that create a rising thermal under a gliding mount, slowing its descent. */
    public boolean isThermalSource(BlockState state) {
        return state.is(BlockTags.CAMPFIRES) || state.is(BlockTags.FIRE) || state.is(Blocks.LAVA) || state.is(Blocks.MAGMA_BLOCK);
    }

    @Override
    public int arenaTerrainMask() {
        return OWArena.Terrain.TERRESTRIAL.bit();
    }

    // ==================================================
    //                    ÉTAT DE VOL
    // ==================================================

    public int getSyncedFlightState() {
        return this.entityData.get(FLIGHT_STATE);
    }

    public int getFlightState() {
        if (flight == null) return FLIGHT_GROUND;
        if (flight.isLocalPilot()) return flight.localState();
        return getSyncedFlightState();
    }

    public boolean isAirborneFlight() {
        return getFlightState() != FLIGHT_GROUND;
    }

    public boolean isSoaring() {
        return getFlightState() == FLIGHT_GLIDE;
    }

    protected void setFlightState(int state) {
        if (getSyncedFlightState() == state) return;
        boolean wasAirborne = getSyncedFlightState() != FLIGHT_GROUND;
        this.entityData.set(FLIGHT_STATE, state);
        if (wasAirborne && state == FLIGHT_GROUND) {
            this.entityData.set(FLIGHT_LAND, this.entityData.get(FLIGHT_LAND) + 1);
            this.fallGraceTicks = Flight.FALL_GRACE_TICKS;
            this.landingRequested = false;
            this.landingTarget = null;
            if (this.getNavigation() == airNavigation) airNavigation.stop();
        }
    }

    /** Whether the mount may fly right now. If this turns false mid-air, the mount falls at a capped speed without fall damage. */
    public boolean canFlyNow() {
        return this.isAlive() && !this.isKnockedOut() && !this.isSleeping() && !this.isNapping() && !this.isBaby()
                && !this.isLeashed() && !this.isInResurrection() && !this.isSedationWaking() && !this.isPassenger()
                && !this.isImmobile() && !net.tiew.operationWild.effect.OWStun.isStunned(this);
    }

    /** Whether there is enough free space above the mount to take off. */
    public boolean hasTakeoffClearance() {
        return this.level().noCollision(this, this.getBoundingBox().move(0, 1.5, 0));
    }

    /** Whether the mount stands on solid ground with room above to take off. Taking off from water or any other liquid is not allowed. */
    public boolean canTakeoffFromHere() {
        if (!this.onGround() || this.isInWater() || this.isInLava() || !this.level().getFluidState(this.blockPosition()).isEmpty()) return false;
        return hasTakeoffClearance();
    }

    public float takeoffEnergy() {
        return takeoffEnergyCost();
    }

    public float flightEnergyRatio() {
        float capacity = this.getVitalEnergyCapacity();
        return capacity <= 0f ? 1f : this.getVitalEnergy() / capacity;
    }

    /** Multiplier applied to every flight speed: the mount's current movement speed (stat upgrades, natural variation, potion effects) divided by its species default, clamped between 0.5 and 2. */
    public double flightSpeedFactor() {
        if (referenceMovementSpeed <= 0) {
            AttributeSupplier defaults = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) this.getType());
            referenceMovementSpeed = defaults != null && defaults.hasAttribute(Attributes.MOVEMENT_SPEED) ? defaults.getBaseValue(Attributes.MOVEMENT_SPEED) : 0;
            if (referenceMovementSpeed <= 0) return 1.0;
        }
        return Mth.clamp(this.getAttributeValue(Attributes.MOVEMENT_SPEED) / referenceMovementSpeed, 0.5, 2.0);
    }

    /** Airborne, the ground running cost is replaced by {@link #flyRunEnergyCost()}, charged with the flight energy. */
    @Override
    protected float runningEnergyCost() {
        return isAirborneFlight() ? 0f : super.runningEnergyCost();
    }

    /** A gliding mount is never running: sprint has no effect on a glide, and the running energy drain stops while it lasts. */
    @Override
    public boolean isRunning() {
        return super.isRunning() && getFlightState() != FLIGHT_GLIDE;
    }

    /** A velocity that replaces the pilot's flight for this tick, or null to let the controller fly normally. */
    public @Nullable Vec3 pilotMotionOverride(Player pilot) {
        return null;
    }

    /** Whether this player is the one flying the mount. Remote pilots are not passengers, so they override this. */
    public boolean isFlownBy(Player player) {
        return this.hasPassenger(player);
    }

    /** Adds a one-off push to the flight of the local pilot, on top of the velocity the controller keeps. */
    public void addFlightImpulse(double x, double y, double z) {
        flight.impulse(x, y, z);
    }

    public float flightFovModifier() {
        return flight.fovModifier();
    }

    @Override
    public float windRushTarget(Player rider) {
        if (getFlightState() != FLIGHT_GLIDE || !isFlownBy(rider)) return super.windRushTarget(rider);
        return Mth.clamp(0.45f + (flight.speedFactor() - 0.6f) * 0.55f, 0.45f, 1f);
    }

    // ==================================================
    //                  PILOTAGE MONTÉ
    // ==================================================

    @Override
    protected boolean ownsRiddenMotion() {
        return flight.ownsMotion();
    }

    @Override
    protected void afterRiddenTick(Player player, float yawOBefore, float yawBefore, float bodyBefore) {
        flight.afterRiddenRotation(player, yawOBefore, yawBefore, bodyBefore);
    }

    public void serverRiderTakeoff(Player rider) {
        if (this.level().isClientSide() || takeoffCooldown > 0 || !canFlyNow() || !canTakeoffFromHere()) return;
        this.setVitalEnergy(Math.min(this.getVitalEnergyCapacity(), this.getVitalEnergy() + takeoffEnergy()));
        beginServerTakeoff(rider);
    }

    public void serverRiderState(int state) {
        if (this.level().isClientSide()) return;
        if (state != FLIGHT_GROUND && !canFlyNow()) return;
        if (state < FLIGHT_GROUND || state > FLIGHT_HOVER) return;
        if (state != FLIGHT_GROUND) staleGroundTicks = 0;
        setFlightState(state);
    }

    public void serverRiderLand() {
        if (this.level().isClientSide()) return;
        setFlightState(FLIGHT_GROUND);
    }

    protected void beginServerTakeoff(@Nullable Player rider) {
        takeoffCooldown = Math.max(0, Flight.TAKEOFF_COOLDOWN_TICKS - 4);
        staleGroundTicks = 0;
        fellFromFlight = false;
        this.entityData.set(FLIGHT_STATE, FLIGHT_HOVER);
        this.entityData.set(FLIGHT_TAKEOFF, this.entityData.get(FLIGHT_TAKEOFF) + 1);
        this.resetFallDistance();
        if (this.level() instanceof ServerLevel server) spawnTakeoffDust(server);
        SoundEvent flap = wingFlapSound();
        if (flap != null) {
            this.level().playSound(rider, this.getX(), this.getY(), this.getZ(), flap, SoundSource.NEUTRAL, 1.2f, (0.75f + this.random.nextFloat() * 0.15f) * wingFlapPitch());
        }
    }

    void playTakeoffEffectsLocal() {
        SoundEvent flap = wingFlapSound();
        if (flap != null) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), flap, this.getSoundSource(), 1.2f, (0.75f + this.random.nextFloat() * 0.15f) * wingFlapPitch(), false);
        }
    }

    private void spawnTakeoffDust(ServerLevel server) {
        BlockPos below = this.blockPosition().below();
        BlockState ground = server.getBlockState(below);
        if (!ground.isAir()) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.1, this.getZ(),
                    14, this.getBbWidth() * 1.2, 0.1, this.getBbWidth() * 1.2, 0.15);
        }
        server.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.2, this.getZ(), 3, this.getBbWidth(), 0.1, this.getBbWidth(), 0.02);
    }

    // ==================================================
    //                 CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            flight.tickVisuals();
            tickFlightVisuals();
            return;
        }

        if (takeoffCooldown > 0) takeoffCooldown--;
        boolean ridden = this.getControllingPassenger() instanceof Player;
        int state = getSyncedFlightState();

        if (state != FLIGHT_GROUND) {
            this.resetFallDistance();
            fallGraceTicks = Flight.FALL_GRACE_TICKS;
            drainFlightEnergy(state);

            if (!canFlyNow() || this.isInLava()) {
                fellFromFlight = true;
                setFlightState(FLIGHT_GROUND);
            } else if (ridden) {
                boolean grounded = this.onGround() || (this.isInWater() && !staysAboveWater());
                staleGroundTicks = grounded ? staleGroundTicks + 1 : 0;
                if (staleGroundTicks > Flight.STALE_GROUND_TICKS) setFlightState(FLIGHT_GROUND);
            } else if (this.isEffectiveAi()) {
                tickWildAirborne();
            }
        } else {
            if (fallGraceTicks > 0) fallGraceTicks--;
            if (!ridden && this.isEffectiveAi()) tickWildGrounded();
        }

        if (fellFromFlight) tickKnockedOutFall();
        if (!ridden && this.isEffectiveAi()) switchNavigation();
    }

    private void drainFlightEnergy(int state) {
        float drain = switch (state) {
            case FLIGHT_CLIMB -> climbEnergyCost();
            case FLIGHT_GLIDE -> glideEnergyCost();
            case FLIGHT_HOVER -> hoverEnergyCost();
            case FLIGHT_FAST -> flyEnergyCost() + flyRunEnergyCost();
            default -> flyEnergyCost();
        };
        this.setVitalEnergy(Math.min(this.getVitalEnergyCapacity(), this.getVitalEnergy() + drain));
    }

    private void tickKnockedOutFall() {
        Vec3 motion = this.getDeltaMovement();
        if (motion.y < -Flight.KO_FALL_SPEED_LIMIT) {
            this.setDeltaMovement(motion.x * 0.9, -Flight.KO_FALL_SPEED_LIMIT, motion.z * 0.9);
            this.hasImpulse = true;
        }
        this.resetFallDistance();
        if (this.onGround() || this.isInWater()) {
            if (++koFallTicks > KO_FALL_GRACE_TICKS) {
                fellFromFlight = false;
                koFallTicks = 0;
            }
        }
    }

    @Override
    protected boolean absorbsFallDamage() {
        return isAirborneFlight() || fallGraceTicks > 0 || fellFromFlight;
    }

    @Override
    protected boolean pausesEnergyRecovery() {
        return isAirborneFlight() || super.pausesEnergyRecovery();
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (isAirborneFlight()) {
            boolean piloted = this.getControllingPassenger() instanceof Player;
            if ((piloted && this.isControlledByLocalInstance()) || (!piloted && this.isEffectiveAi())) {
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.calculateEntityAnimation(false);
                return;
            }
        }
        super.travel(travelVector);
    }

    @Override
    public void move(MoverType type, Vec3 motion) {
        boolean guarded = type == MoverType.SELF && staysAboveWater() && flight != null && flight.isLocalPilot();
        super.move(type, guarded ? keepOutOfWater(motion) : motion);
    }

    /** Whether the pilot of this flyer can never take it into water: it levels out above the surface and keeps flying. */
    protected boolean staysAboveWater() {
        return false;
    }

    boolean isStoppedByWater() {
        return stoppedByWater;
    }

    private Vec3 keepOutOfWater(Vec3 motion) {
        stoppedByWater = false;
        AABB box = this.getBoundingBox().deflate(1.0E-3);
        if (touchesWater(box)) return new Vec3(motion.x, Math.max(motion.y, Flight.WATER_RISE_SPEED), motion.z);

        double x = motion.x;
        double y = motion.y;
        double z = motion.z;
        if (touchesWater(box.expandTowards(x, 0, z))) {
            boolean step = !touchesWater(box.move(0, Flight.WATER_STEP_HEIGHT, 0).expandTowards(x, 0, z));
            if (step) y = Math.max(y, Flight.WATER_RISE_SPEED);
            if (touchesWater(box.expandTowards(x, 0, 0))) x = 0;
            if (touchesWater(box.move(x, 0, 0).expandTowards(0, 0, z))) z = 0;
            stoppedByWater = !step;
        }
        if (y < 0 && touchesWater(box.move(x, 0, z).expandTowards(0, y, 0))) y = 0;
        return new Vec3(x, y, z);
    }

    private boolean touchesWater(AABB box) {
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            FluidState fluid = this.level().getFluidState(pos);
            if (fluid.is(FluidTags.WATER) && pos.getY() + fluid.getHeight(this.level(), pos) > box.minY) return true;
        }
        return false;
    }

    /** Height left above the water under the flyer or just ahead of it, or infinity when there is none close below. */
    double heightAboveWater(double vx, double vz) {
        double surface = Math.max(waterSurface(this.getX(), this.getZ()),
                waterSurface(this.getX() + vx * Flight.WATER_LOOK_AHEAD, this.getZ() + vz * Flight.WATER_LOOK_AHEAD));
        return surface == Double.NEGATIVE_INFINITY ? Double.POSITIVE_INFINITY : this.getY() - surface;
    }

    private double waterSurface(double x, double z) {
        int top = Mth.floor(this.getY()) + 1;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(Mth.floor(x), top, Mth.floor(z));
        for (int y = top; y >= top - Flight.WATER_SCAN_DEPTH; y--) {
            cursor.setY(y);
            BlockState state = this.level().getBlockState(cursor);
            FluidState fluid = state.getFluidState();
            if (!state.getCollisionShape(this.level(), cursor).isEmpty()) return Double.NEGATIVE_INFINITY;
            if (fluid.is(FluidTags.WATER)) return y + fluid.getHeight(this.level(), cursor);
        }
        return Double.NEGATIVE_INFINITY;
    }

    // ==================================================
    //                    VOL SAUVAGE
    // ==================================================

    public void keepAirborne(int ticks) {
        airTaskTicks = Math.max(airTaskTicks, ticks);
        if (ticks > 0) landingRequested = false;
    }

    public boolean requestWildTakeoff() {
        if (this.level().isClientSide() || isAirborneFlight() || takeoffCooldown > 0 || !canFlyNow() || !canTakeoffFromHere()) return false;
        if (this.getVitalEnergy() > this.getVitalEnergyCapacity() - takeoffEnergy()) return false;
        this.setVitalEnergy(this.getVitalEnergy() + takeoffEnergy());
        beginServerTakeoff(null);
        wildYaw = this.getYRot();
        wildSpeed = this.getDeltaMovement().horizontalDistance();
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(motion.x, vehicleTakeoffLift() * Flight.TAKEOFF_TICKS / (double) Math.max(1, vehicleTakeoffDuration()), motion.z);
        this.hasImpulse = true;
        keepAirborne(Flight.AIR_TASK_GRACE_TICKS * 3);
        return true;
    }

    public void beginSpawnFlight(int airTicks) {
        this.entityData.set(FLIGHT_STATE, FLIGHT_GLIDE);
        this.fellFromFlight = false;
        this.resetFallDistance();
        wildYaw = this.getYRot();
        wildSpeed = wildGlideSpeed();
        keepAirborne(airTicks);
    }

    public void requestWildLanding(@Nullable Vec3 spot) {
        landingRequested = true;
        airTaskTicks = 0;
        landingTarget = spot != null ? spot : findLandingSpot(false);
    }

    /** A flyer that can take off joins its owner by air, so it only teleports when the owner is really far away. */
    @Override
    public boolean shouldTryTeleportToOwner() {
        if (!super.shouldTryTeleportToOwner()) return false;
        LivingEntity owner = this.getOwner();
        if (owner == null || !canFlyNow()) return true;
        return this.distanceToSqr(owner) >= Flight.OWNER_TELEPORT_DISTANCE * Flight.OWNER_TELEPORT_DISTANCE;
    }

    private enum AirIntent { NONE, FOLLOW, CHASE, FLEE }

    private AirIntent airIntent() {
        if (fleeThreatPosition() != null) return AirIntent.FLEE;
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && target.level() == this.level()) return AirIntent.CHASE;
        if (this.isTame() && !this.isSitting() && this.isFollowingOwner()) {
            LivingEntity owner = this.getOwner();
            if (owner != null && owner.isAlive() && owner.level() == this.level()) return AirIntent.FOLLOW;
        }
        return AirIntent.NONE;
    }

    @Nullable
    protected Vec3 fleeThreatPosition() {
        if (this.isTame()) return null;
        if (this.isSedatedFleeing()) {
            Entity threat = this.aggressiveTaming.getThreat();
            return threat != null ? threat.position() : null;
        }
        if (this.sedationResponse != null && this.sedationResponse.isRetreating()) return this.sedationResponse.getThreatPosition();
        return null;
    }

    protected double fleeHeight(int x, int z) {
        return groundBelow(x, z) + Flight.FLEE_ALTITUDE;
    }

    private double horizontalDistanceTo(Entity entity) {
        double dx = entity.getX() - this.getX();
        double dz = entity.getZ() - this.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static boolean isEntityAirborne(LivingEntity entity) {
        if (entity.isFallFlying()) return true;
        if (entity.getRootVehicle() instanceof OWSemiFlyingEntity mount && mount.isAirborneFlight()) return true;
        if (entity instanceof OWSemiFlyingEntity flyer && flyer.isAirborneFlight()) return true;
        if (entity instanceof Player player && player.getAbilities().flying) return true;
        return !entity.onGround() && !entity.isInWater() && entity.isNoGravity();
    }

    private boolean wantsToStayAirborne() {
        return switch (airIntent()) {
            case FLEE -> true;
            case CHASE -> {
                LivingEntity target = this.getTarget();
                yield target != null && (isEntityAirborne(target) || horizontalDistanceTo(target) > Flight.CHASE_LAND_DISTANCE
                        || target.getY() - this.getY() > Flight.TARGET_ABOVE_HEIGHT);
            }
            case FOLLOW -> {
                LivingEntity owner = this.getOwner();
                yield owner != null && (isEntityAirborne(owner) || horizontalDistanceTo(owner) > Flight.OWNER_LAND_DISTANCE
                        || owner.getY() - this.getY() > Flight.OWNER_AIRBORNE_HEIGHT);
            }
            case NONE -> false;
        };
    }

    private void tickWildGrounded() {
        if (takeoffCooldown > 0 || !canFlyNow() || this.isSitting()) return;
        boolean wants = switch (airIntent()) {
            case FLEE -> true;
            case CHASE -> {
                LivingEntity target = this.getTarget();
                yield target != null && (isEntityAirborne(target) || horizontalDistanceTo(target) > Flight.CHASE_TAKEOFF_DISTANCE
                        || target.getY() - this.getY() > Flight.TARGET_ABOVE_HEIGHT);
            }
            case FOLLOW -> {
                LivingEntity owner = this.getOwner();
                yield owner != null && (horizontalDistanceTo(owner) > Flight.OWNER_TAKEOFF_DISTANCE
                        || owner.getY() - this.getY() > Flight.OWNER_AIRBORNE_HEIGHT
                        || (isEntityAirborne(owner) && this.distanceTo(owner) > Flight.OWNER_LAND_DISTANCE));
            }
            case NONE -> false;
        };
        if (wants) requestWildTakeoff();
    }

    @Nullable
    private Vec3 intentLandingSpot(AirIntent intent) {
        LivingEntity anchor = switch (intent) {
            case CHASE -> this.getTarget();
            case FOLLOW -> this.getOwner();
            default -> null;
        };
        if (anchor == null) return null;
        double offset = (intent == AirIntent.CHASE ? Flight.CHASE_LANDING_OFFSET : Flight.OWNER_LANDING_OFFSET) + this.getBbWidth() * 0.5;
        Vec3 away = new Vec3(this.getX() - anchor.getX(), 0, this.getZ() - anchor.getZ());
        away = away.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0f, this.getYRot()).scale(-1) : away.normalize();
        double x = anchor.getX() + away.x * offset;
        double z = anchor.getZ() + away.z * offset;
        return new Vec3(x, groundBelow(Mth.floor(x), Mth.floor(z)), z);
    }

    @Nullable
    private Vec3 intentSteerPoint(AirIntent intent) {
        switch (intent) {
            case FLEE -> {
                Vec3 threat = fleeThreatPosition();
                if (threat == null) return null;
                Vec3 away = new Vec3(this.getX() - threat.x, 0, this.getZ() - threat.z);
                away = away.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0f, this.getYRot()) : away.normalize();
                double x = this.getX() + away.x * Flight.FLEE_DISTANCE;
                double z = this.getZ() + away.z * Flight.FLEE_DISTANCE;
                double y = Math.max(fleeHeight(Mth.floor(x), Mth.floor(z)), this.getY() + 1.0);
                return new Vec3(x, Math.min(y, this.level().getMaxBuildHeight() - 4), z);
            }
            case CHASE -> {
                LivingEntity target = this.getTarget();
                if (target == null) return null;
                if (isEntityAirborne(target)) return target.position().add(0, target.getBbHeight() * 0.5, 0);
                if (horizontalDistanceTo(target) > Flight.CHASE_SWOOP_DISTANCE) {
                    return new Vec3(target.getX(), Math.max(target.getY(), this.getY() - 2.0) + Flight.APPROACH_ALTITUDE, target.getZ());
                }
                return target.position().add(0, target.getBbHeight() * 0.6, 0);
            }
            case FOLLOW -> {
                LivingEntity owner = this.getOwner();
                if (owner == null) return null;
                if (isEntityAirborne(owner)) {
                    Vec3 look = owner.getLookAngle();
                    Vec3 back = new Vec3(look.x, 0, look.z);
                    back = back.lengthSqr() < 1.0E-4 ? Vec3.ZERO : back.normalize().scale(-Flight.OWNER_TRAIL_DISTANCE);
                    return owner.position().add(back.x, 1.0, back.z);
                }
                if (horizontalDistanceTo(owner) > Flight.OWNER_TAKEOFF_DISTANCE) {
                    return new Vec3(owner.getX(), Math.max(owner.getY(), this.getY() - 2.0) + Flight.APPROACH_ALTITUDE, owner.getZ());
                }
                return owner.position().add(0, 2.0, 0);
            }
            default -> {
                return null;
            }
        }
    }

    private double intentSpeedModifier(AirIntent intent) {
        return switch (intent) {
            case FLEE, CHASE -> Flight.URGENT_SPEED_MODIFIER;
            case FOLLOW -> {
                LivingEntity owner = this.getOwner();
                yield owner != null && (this.distanceTo(owner) > Flight.OWNER_FAR_DISTANCE || isEntityAirborne(owner))
                        ? Flight.URGENT_SPEED_MODIFIER : 1.0;
            }
            case NONE -> 1.0;
        };
    }

    private void tickWildAirborne() {
        if (airTaskTicks > 0) airTaskTicks--;
        boolean exhausted = flightEnergyRatio() >= 0.98f;
        boolean task = !exhausted && !this.isSitting() && (airTaskTicks > 0 || wantsToStayAirborne());
        if (!task && !landingRequested) requestWildLanding(exhausted ? null : intentLandingSpot(airIntent()));
        if (task && landingRequested) landingRequested = false;

        steerWild(exhausted);

        if (landingRequested && (this.onGround() || this.isInWater())) {
            setFlightState(FLIGHT_GROUND);
        } else if (!landingRequested && this.onGround() && this.verticalCollisionBelow && this.getDeltaMovement().y <= 0) {
            setFlightState(FLIGHT_GROUND);
        }
    }

    private void steerWild(boolean exhausted) {
        double k = flightSpeedFactor();
        Vec3 target = null;
        double speedModifier = 1.0;
        if (landingRequested) {
            if (landingTarget == null) landingTarget = findLandingSpot(false);
            target = landingTarget;
        }
        AirIntent intent = landingRequested ? AirIntent.NONE : airIntent();
        Vec3 intentPoint = landingRequested ? null : intentSteerPoint(intent);
        if (intentPoint != null) {
            target = intentPoint;
            speedModifier = intentSpeedModifier(intent);
        } else if (!landingRequested && this.moveControl instanceof OWFlyMoveControl fly && fly.hasWanted()) {
            target = new Vec3(fly.getWantedX(), fly.getWantedY(), fly.getWantedZ());
            speedModifier = Mth.clamp(fly.getSpeedModifier(), 0.6, 1.6);
        }

        boolean urgent = intent == AirIntent.FLEE || intent == AirIntent.CHASE || speedModifier > 1.2;
        Vec3 motion = this.getDeltaMovement();
        double vx = motion.x;
        double vy = motion.y;
        double vz = motion.z;
        int state;

        if (wildSteerTick != this.tickCount - 1) {
            wildYaw = this.getYRot();
            wildSpeed = motion.horizontalDistance();
        }
        wildSteerTick = this.tickCount;

        if (target == null) {
            wildYaw += wildFlyTurnSpeed() * 0.5f;
            wildSpeed += ((wildGlideSpeed() * k) - wildSpeed) * Flight.WILD_ACCEL;
            vy += (-(vehicleGlideSink() * k) * 0.6 - vy) * 0.15;
            state = canGlideInFlight() ? FLIGHT_GLIDE : FLIGHT_FLAP;
        } else {
            double dx = target.x - this.getX();
            double dy = target.y - this.getY();
            double dz = target.z - this.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            if (!landingRequested && dx * dx + dy * dy + dz * dz < ARRIVAL_DISTANCE_SQR && this.moveControl instanceof OWFlyMoveControl fly) {
                fly.arrive();
            }

            float desiredYaw = horizontal > 0.3 ? (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f : wildYaw;
            float turn = wildFlyTurnSpeed() * (horizontal < 6.0 ? 2.2f : 1f) * (urgent ? 1.5f : 1f);
            wildYaw = Mth.approachDegrees(wildYaw, desiredYaw, turn);
            double align = Mth.clamp(Mth.cos(Mth.wrapDegrees(desiredYaw - wildYaw) * Mth.DEG_TO_RAD), 0.25, 1.0);

            double cruise = (wildFlySpeed() * k) * speedModifier;
            if (landingRequested || horizontal < 8.0) cruise = Math.min(cruise, horizontal * LANDING_SLOWDOWN + 0.06);

            double vyTarget = Mth.clamp(dy * 0.12, -0.45, (vehicleClimbSpeed() * k));
            boolean climbing = vyTarget > 0.06 && !exhausted;
            boolean glide = canGlideInFlight() && (exhausted || (!climbing && !urgent && dy <= 1.5));
            if (glide && !exhausted && !landingRequested) vyTarget = Math.min(vyTarget, -(vehicleGlideSink() * k) * 0.5);
            if (exhausted) vyTarget = Math.min(vyTarget, -(vehicleGlideSink() * k));

            double wanted = glide ? Math.min(cruise, (wildGlideSpeed() * k) * speedModifier) : cruise;
            wildSpeed += (wanted * align - wildSpeed) * Flight.WILD_ACCEL;
            vy += (vyTarget - vy) * 0.15;
            state = glide ? FLIGHT_GLIDE : vyTarget > 0.15 ? FLIGHT_CLIMB : urgent && !landingRequested ? FLIGHT_FAST : FLIGHT_FLAP;
        }

        if (this.horizontalCollision) {
            wildSpeed *= 0.6;
            vy = Math.max(vy, 0.12);
        }
        Vec3 dir = Vec3.directionFromRotation(0f, wildYaw);
        vx += (dir.x * wildSpeed - vx) * 0.25;
        vz += (dir.z * wildSpeed - vz) * 0.25;
        this.setDeltaMovement(vx, vy, vz);
        this.hasImpulse = true;
        this.setYRot(wildYaw);
        this.yBodyRot = wildYaw;
        if (this.getTarget() == null) this.yHeadRot = wildYaw;
        setFlightState(state);
    }

    public Vec3 findLandingSpot(boolean preferHigh) {
        int baseX = Mth.floor(this.getX());
        int baseZ = Mth.floor(this.getZ());
        Vec3 best = null;
        int bestY = Integer.MIN_VALUE;
        double bestDistance = Double.MAX_VALUE;
        int samples = preferHigh ? LANDING_SEARCH_SAMPLES : 1;
        for (int i = 0; i < samples; i++) {
            int x = baseX;
            int z = baseZ;
            if (i > 0 || preferHigh) {
                x += this.random.nextInt(LANDING_SEARCH_RADIUS * 2 + 1) - LANDING_SEARCH_RADIUS;
                z += this.random.nextInt(LANDING_SEARCH_RADIUS * 2 + 1) - LANDING_SEARCH_RADIUS;
            }
            int y = groundBelow(x, z);
            BlockPos ground = new BlockPos(x, y - 1, z);
            if (!this.level().getFluidState(ground).isEmpty() && preferHigh) continue;
            double distance = (x - this.getX()) * (x - this.getX()) + (z - this.getZ()) * (z - this.getZ());
            if (best == null || (preferHigh ? y > bestY || (y == bestY && distance < bestDistance) : distance < bestDistance)) {
                best = new Vec3(x + 0.5, y, z + 0.5);
                bestY = y;
                bestDistance = distance;
            }
        }
        if (best == null) {
            int y = groundBelow(baseX, baseZ);
            best = new Vec3(baseX + 0.5, y, baseZ + 0.5);
        }
        return best;
    }

    private int groundBelow(int x, int z) {
        int top = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        int start = Mth.floor(this.getY());
        if (top <= start + 1) return top;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, start, z);
        for (int y = start; y > this.level().getMinBuildHeight(); y--) {
            cursor.setY(y - 1);
            BlockState state = this.level().getBlockState(cursor);
            if (!state.getCollisionShape(this.level(), cursor).isEmpty() || !state.getFluidState().isEmpty()) return y;
        }
        return top;
    }

    private void switchNavigation() {
        PathNavigation wanted = isAirborneFlight() ? airNavigation : groundNavigation;
        if (this.navigation == wanted) return;
        PathNavigation previous = this.navigation;
        BlockPos destination = previous.isDone() ? null : previous.getTargetPos();
        previous.stop();
        this.navigation = wanted;
        if (destination != null) wanted.moveTo(destination.getX() + 0.5, destination.getY(), destination.getZ() + 0.5, 1.0);
    }

    // ==================================================
    //                     INCLINAISON
    // ==================================================

    @Override
    protected boolean canLean() {
        return isAirborneFlight() && !this.isSitting();
    }

    @Override
    protected LivingEntity leaningRider() {
        return null;
    }

    @Override
    protected float bankMaxAngle() {
        return Flight.BANK_MAX_ANGLE;
    }

    @Override
    protected float bankReferenceYawRate(boolean ridden) {
        return this.getControllingPassenger() instanceof Player ? 3.2f : 2.0f;
    }

    @Override
    protected float pitchMaxAngle() {
        return Flight.PITCH_MAX_ANGLE;
    }

    @Override
    protected boolean leanPitchWhenFree() {
        return true;
    }

    @Override
    public boolean riderCameraFollowsBodyTilt() {
        return true;
    }

    // ==================================================
    //                 VISUELS DU VOL
    // ==================================================

    private void tickFlightVisuals() {
        int takeoff = this.entityData.get(FLIGHT_TAKEOFF);
        if (takeoff != seenTakeoff) {
            boolean fresh = seenTakeoff != 0 || this.tickCount > 5;
            seenTakeoff = takeoff;
            if (fresh) takeoffAge = 0;
        } else if (takeoffAge >= 0 && ++takeoffAge > 60) {
            takeoffAge = -1;
        }

        int land = this.entityData.get(FLIGHT_LAND);
        if (land != seenLand) {
            boolean fresh = seenLand != 0 || this.tickCount > 5;
            seenLand = land;
            if (fresh) {
                landAge = 0;
                takeoffAge = -1;
            }
        } else if (landAge >= 0 && ++landAge > 60) {
            landAge = -1;
        }

        int state = getFlightState();
        boolean airborne = state != FLIGHT_GROUND;
        airBlendO = airBlend;
        airBlend = approach(airBlend, airborne ? 1f : 0f, airborne ? AIR_BLEND_IN : AIR_BLEND_OUT);
        soarBlendO = soarBlend;
        soarBlend = approach(soarBlend, state == FLIGHT_GLIDE ? 1f : 0f, SOAR_BLEND_RATE);
        climbBlendO = climbBlend;
        climbBlend = approach(climbBlend, state == FLIGHT_CLIMB ? 1f : 0f, CLIMB_BLEND_RATE);
        hoverBlendO = hoverBlend;
        hoverBlend = approach(hoverBlend, state == FLIGHT_HOVER ? 1f : 0f, SOAR_BLEND_RATE);

        flapClockO = flapClock;
        if (airborne && state != FLIGHT_GLIDE) {
            float cycle = flapCycleSeconds(state) / (state == FLIGHT_CLIMB ? 1.35f : 1f);
            flapClock += 0.05f / cycle;
            if ((int) flapClock != (int) flapClockO) playFlapSound(state);
        }
    }

    private void playFlapSound(int state) {
        SoundEvent flap = wingFlapSound();
        if (flap == null) return;
        float volume = state == FLIGHT_CLIMB ? 0.7f : 0.45f;
        float pitch = (state == FLIGHT_FAST ? 1.1f : 0.85f) + this.random.nextFloat() * 0.1f;
        pitch *= wingFlapPitch();
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), flap, this.getSoundSource(), volume, pitch, false);
    }

    private static float approach(float value, float target, float step) {
        return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
    }

    private static float lerpTick(float partialTick, float previous, float current) {
        return previous + (current - previous) * partialTick;
    }

    public float airBlend(float partialTick) { return lerpTick(partialTick, airBlendO, airBlend); }

    public float soarBlend(float partialTick) { return lerpTick(partialTick, soarBlendO, soarBlend); }

    public float climbBlend(float partialTick) { return lerpTick(partialTick, climbBlendO, climbBlend); }

    public float hoverBlend(float partialTick) { return lerpTick(partialTick, hoverBlendO, hoverBlend); }

    public float dashBlend(float partialTick) { return flight.fastBlend(partialTick); }

    public float flapPhase(float partialTick) {
        float clock = lerpTick(partialTick, flapClockO, flapClock);
        return clock - Mth.floor(clock);
    }

    public float takeoffSeconds(float partialTick) { return takeoffAge < 0 ? -1f : (takeoffAge + partialTick) / 20f; }

    public float landingSeconds(float partialTick) { return landAge < 0 ? -1f : (landAge + partialTick) / 20f; }

    // ==================================================
    //                    NAVIGATION
    // ==================================================

    private static class OWFlyingNavigation extends FlyingPathNavigation {
        OWFlyingNavigation(OWSemiFlyingEntity mob, Level level) {
            super(mob, level);
            this.setCanOpenDoors(false);
            this.setCanFloat(true);
            this.setCanPassDoors(true);
        }
    }

    public static class OWFlyMoveControl extends OWMoveControl {

        private final OWSemiFlyingEntity flyer;

        public OWFlyMoveControl(OWSemiFlyingEntity mob) {
            super(mob);
            this.flyer = mob;
        }

        @Override
        public void tick() {
            if (!flyer.isAirborneFlight()) {
                super.tick();
                return;
            }
            this.mob.setZza(0f);
            this.mob.setYya(0f);
            this.mob.setXxa(0f);
        }

        void arrive() {
            this.operation = Operation.WAIT;
        }
    }
}
