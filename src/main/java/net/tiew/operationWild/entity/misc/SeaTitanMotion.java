package net.tiew.operationWild.entity.misc;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class SeaTitanMotion {

    private static final float WALK_CYCLE_PIXELS = 36.0f;
    private static final float STRAFE_CYCLE_PIXELS = 17.3f;
    private static final float TURN_PIXELS_PER_DEGREE = 0.19f;
    private static final float TURN_STRIDE = 0.45f;
    private static final float FULL_STRIDE_SPEED = 0.07f;
    private static final float TERMINAL_FALL = 0.5f;
    private static final float LEAP_SPEED = 0.4f;
    private static final int GROUND_GRACE_TICKS = 3;
    private static final int LANDING_MIN_AIR_TICKS = 5;
    private static final int LANDING_TICKS = 20;
    private static final int PUNCH_TICKS = 22;
    private static final int BOOST_ANIMATION_TICKS = 20;
    private static final float DIAGONAL = 0.75f;
    private static final int SHOT_AIM_TICKS = 26;
    private static final float HOLD_RISE = 0.22f;
    private static final float HOLD_FALL = 0.12f;
    private static final float RECOIL_DECAY = 0.62f;
    private static final float STALL_BLEND = 0.2f;
    private static final float BARREL_SPIN = 1.6f;
    private static final float BARREL_SPIN_UP = 0.12f;
    private static final float RIVET_KICK = 0.35f;
    private static final float CHARGE_FALL = 0.35f;
    private static final float SHIELD_RISE = 0.2f;
    private static final float SHIELD_FALL = 0.25f;
    private static final float FLASH_DECAY = 0.75f;
    private static final float DRILL_SPIN = 1.15f;
    private static final float DRILL_SPIN_UP = 0.3f;
    private static final float DRILL_SPIN_DOWN = 0.1f;

    public final AnimationState rightPunch = new AnimationState();
    public final AnimationState leftPunch = new AnimationState();
    private final Vec3[] punchTarget = {Vec3.ZERO, Vec3.ZERO};
    private final Vec3[] punchTargetO = {Vec3.ZERO, Vec3.ZERO};
    private final float[] hold = new float[2];
    private final float[] holdO = new float[2];
    private final int[] shotTick = {-1, -1};
    private final float[] recoil = new float[2];
    private final float[] recoilO = new float[2];
    private final float[] spin = new float[2];
    private final float[] spinO = new float[2];
    private final float[] spinSpeed = new float[2];
    private final float[] charge = new float[2];
    private final float[] chargeO = new float[2];
    private float shield;
    private float shieldO;
    private float flash;
    private float flashO;
    private final Vec3[] anchorTip = {null, null};
    private final Vec3[] anchorTipO = {null, null};
    public final AnimationState landing = new AnimationState();
    public final AnimationState boost = new AnimationState();
    public final AnimationState overheat = new AnimationState();
    public float boostForward;
    public float boostSide;
    public float landingStrength;

    public float thrust;
    private float ascent;
    private float ascentO;
    private boolean leaping;
    private float walkCycle;
    private float walkCycleO;
    private float strafeCycle;
    private float strafeCycleO;
    private float moving;
    private float movingO;
    private float strafing;
    private float strafingO;
    private float air;
    private float airO;
    private float power;
    private float powerO;
    private float clock;
    private float clockO;

    private float fallSpeed;
    private int airborneTicks;
    private int rightPunchEnd;
    private int leftPunchEnd;
    private int landingEnd;
    private int boostEnd;
    private int overheatEnd;
    private float stalled;
    private float stalledO;
    private int boostTicks;

    public float walkCycle(float partialTick) {
        return Mth.lerp(partialTick, walkCycleO, walkCycle);
    }

    public float strafeCycle(float partialTick) {
        return Mth.lerp(partialTick, strafeCycleO, strafeCycle);
    }

    public float moving(float partialTick) {
        return Mth.lerp(partialTick, movingO, moving);
    }

    public float strafing(float partialTick) {
        return Mth.lerp(partialTick, strafingO, strafing);
    }

    public float air(float partialTick) {
        return Mth.lerp(partialTick, airO, air);
    }

    public float ascent(float partialTick) {
        return Mth.lerp(partialTick, ascentO, ascent);
    }

    public float power(float partialTick) {
        return Mth.lerp(partialTick, powerO, power);
    }

    public float clock(float partialTick) {
        return Mth.lerp(partialTick, clockO, clock);
    }

    public Vec3 punchTarget(boolean right, float partialTick) {
        int arm = right ? 0 : 1;
        return punchTargetO[arm].lerp(punchTarget[arm], partialTick);
    }

    private void trackPunch(SeaTitanEntity titan, boolean right) {
        int arm = right ? 0 : 1;
        punchTargetO[arm] = punchTarget[arm];
        if (titan.isAnchorOut(right)) {
            punchTarget[arm] = titan.toHull(titan.getAnchorTip(right).subtract(titan.position()));
            return;
        }
        LivingEntity pilot = titan.getControllingPassenger();
        if (pilot != null && ((right ? rightPunch : leftPunch).isStarted() || isAiming(titan, right))) punchTarget[arm] = titan.aimArm(pilot, right);
    }

    private boolean isAiming(SeaTitanEntity titan, boolean right) {
        if (titan.isOverheated()) return false;
        int fired = shotTick[right ? 0 : 1];
        return titan.isEngaged(right) || titan.isAnchorOut(right) || fired >= 0 && titan.tickCount < fired + SHOT_AIM_TICKS;
    }

    private void tickArm(SeaTitanEntity titan, boolean right) {
        int arm = right ? 0 : 1;
        holdO[arm] = hold[arm];
        recoilO[arm] = recoil[arm];
        spinO[arm] = spin[arm];
        boolean aiming = isAiming(titan, right);
        hold[arm] = Mth.approach(hold[arm], aiming ? 1.0f : 0.0f, aiming ? HOLD_RISE : HOLD_FALL);
        recoil[arm] = shotTick[arm] >= 0 && titan.tickCount == shotTick[arm] + SeaTitanEntity.SHOT_TICK ? 1.0f : recoil[arm] * RECOIL_DECAY;
        if (titan.isFiring(right) && titan.tickCount % SeaTitanRiveter.SHOT_INTERVAL == 0) recoil[arm] = RIVET_KICK;
        chargeO[arm] = charge[arm];
        boolean charging = titan.isWorking(SeaTitanArm.PULSE, right);
        charge[arm] = Mth.approach(charge[arm], charging ? 1.0f : 0.0f, charging ? 1.0f / SeaTitanPulse.CHARGE_TICKS : CHARGE_FALL);
        boolean drilling = titan.isDrilling(right);
        boolean rolling = titan.isWorking(SeaTitanArm.RIVETER, right);
        float wanted = drilling ? DRILL_SPIN : rolling ? BARREL_SPIN : 0.0f;
        spinSpeed[arm] += (wanted - spinSpeed[arm]) * (drilling ? DRILL_SPIN_UP : rolling ? BARREL_SPIN_UP : DRILL_SPIN_DOWN);
        spin[arm] += spinSpeed[arm];

        if (titan.isAnchorOut(right)) {
            Vec3 tip = titan.getAnchorTip(right);
            anchorTipO[arm] = anchorTip[arm] == null ? titan.shoulderInWorld(right) : anchorTip[arm];
            anchorTip[arm] = tip;
        } else {
            anchorTip[arm] = null;
        }
    }

    public float hold(boolean right, float partialTick) {
        int arm = right ? 0 : 1;
        return Mth.lerp(partialTick, holdO[arm], hold[arm]);
    }

    public float recoil(boolean right, float partialTick) {
        int arm = right ? 0 : 1;
        return Mth.lerp(partialTick, recoilO[arm], recoil[arm]);
    }

    public float charge(boolean right, float partialTick) {
        int arm = right ? 0 : 1;
        return Mth.lerp(partialTick, chargeO[arm], charge[arm]);
    }

    public float shield(float partialTick) {
        return Mth.lerp(partialTick, shieldO, shield);
    }

    public float shieldFlash(float partialTick) {
        return Mth.lerp(partialTick, flashO, flash);
    }

    void flashShield() {
        flash = 1.0f;
    }

    private void tickShield(SeaTitanEntity titan) {
        shieldO = shield;
        flashO = flash;
        boolean raised = titan.isShielding() && !titan.isOverheated();
        shield = Mth.approach(shield, raised ? 1.0f : 0.0f, raised ? SHIELD_RISE : SHIELD_FALL);
        flash *= FLASH_DECAY;
    }

    public float spin(boolean right, float partialTick) {
        int arm = right ? 0 : 1;
        return Mth.lerp(partialTick, spinO[arm], spin[arm]);
    }

    @Nullable
    public Vec3 anchorTip(boolean right, float partialTick) {
        int arm = right ? 0 : 1;
        return anchorTip[arm] == null ? null : anchorTipO[arm].lerp(anchorTip[arm], partialTick);
    }

    void startPunch(SeaTitanEntity titan, boolean right) {
        if (titan.getArm(right) == SeaTitanArm.TRANQUILIZER) {
            shotTick[right ? 0 : 1] = titan.tickCount;
        } else if (titan.getArm(right) == SeaTitanArm.PULSE) {
            shotTick[right ? 0 : 1] = titan.tickCount + 1 - SeaTitanEntity.SHOT_TICK;
        } else if (right) {
            rightPunch.start(titan.tickCount);
            rightPunchEnd = titan.tickCount + PUNCH_TICKS;
        } else {
            leftPunch.start(titan.tickCount);
            leftPunchEnd = titan.tickCount + PUNCH_TICKS;
        }
        trackPunch(titan, right);
        punchTargetO[right ? 0 : 1] = punchTarget[right ? 0 : 1];
    }

    void startBoost(SeaTitanEntity titan, int forward, int side) {
        float share = forward != 0 && side != 0 ? DIAGONAL : 1.0f;
        boostForward = forward * share;
        boostSide = side * share;
        boost.start(titan.tickCount);
        boostEnd = titan.tickCount + BOOST_ANIMATION_TICKS;
        boostTicks = SeaTitanEntity.BOOST_TICKS;
    }

    void startOverheat(SeaTitanEntity titan) {
        overheat.start(titan.tickCount);
        overheatEnd = titan.tickCount + SeaTitanEntity.OVERHEAT_TICKS;
    }

    public float stalled(float partialTick) {
        return Mth.lerp(partialTick, stalledO, stalled);
    }

    void startDoubleJump() {
        leaping = true;
        thrust = 1.0f;
    }

    boolean isBoosting() {
        return boostTicks > 0;
    }

    void tick(SeaTitanEntity titan, Vec3 moved) {
        walkCycleO = walkCycle;
        strafeCycleO = strafeCycle;
        movingO = moving;
        strafingO = strafing;
        airO = air;
        ascentO = ascent;
        powerO = power;
        clockO = clock;

        if (titan.tickCount >= rightPunchEnd) rightPunch.stop();
        if (titan.tickCount >= leftPunchEnd) leftPunch.stop();
        if (titan.tickCount >= landingEnd) landing.stop();
        if (titan.tickCount >= boostEnd) boost.stop();
        if (titan.tickCount >= overheatEnd) overheat.stop();
        if (boostTicks > 0) boostTicks--;
        stalledO = stalled;
        stalled = Mth.approach(stalled, titan.isOverheated() ? 1.0f : 0.0f, STALL_BLEND);

        power = Mth.approach(power, titan.isOff() ? 0.0f : 1.0f, 0.05f);
        clock += power;

        for (boolean right : new boolean[]{true, false}) {
            trackPunch(titan, right);
            tickArm(titan, right);
        }
        tickShield(titan);
        tickAir(titan, moved);
        tickSteps(titan, moved);
    }

    private void tickSteps(SeaTitanEntity titan, Vec3 moved) {
        Vec3 local = moved.yRot(titan.getYRot() * Mth.DEG_TO_RAD);
        float speed = (float) local.horizontalDistance();
        float turn = Math.abs(Mth.wrapDegrees(titan.getYRot() - titan.yRotO));
        boolean grounded = !isAirborne();

        float target = 0.0f;
        if (grounded && speed > 0.005f) {
            target = Math.min(1.0f, speed / FULL_STRIDE_SPEED);
            float ahead = Math.abs((float) local.z);
            float aside = Math.abs((float) local.x);
            strafing += (aside / (ahead + aside) - strafing) * 0.3f;
        } else if (grounded && turn > 0.5f) {
            target = Math.min(TURN_STRIDE, turn * 0.2f);
            strafing += -strafing * 0.3f;
        }
        moving += (target - moving) * 0.28f;
        if (!grounded) return;

        float walked = (float) local.z * 16.0f;
        if (Math.abs(walked) < turn * TURN_PIXELS_PER_DEGREE) walked = turn * TURN_PIXELS_PER_DEGREE;
        float walkBefore = walkCycle;
        float strafeBefore = strafeCycle;
        walkCycle += walked / WALK_CYCLE_PIXELS;
        strafeCycle -= (float) local.x * 16.0f / STRAFE_CYCLE_PIXELS;
        if (moving < 0.15f) return;
        boolean stepped = strafing < 0.5f ? crossedHalf(walkBefore, walkCycle) : crossedHalf(strafeBefore, strafeCycle);
        if (stepped) titan.onFootfall(0.0f);
    }

    private static boolean crossedHalf(float before, float after) {
        return Mth.floor(before * 2.0f) != Mth.floor(after * 2.0f);
    }

    private boolean isAirborne() {
        return leaping || isBoosting() || airborneTicks > GROUND_GRACE_TICKS;
    }

    private void tickAir(SeaTitanEntity titan, Vec3 moved) {
        if (titan.onGround()) {
            if (airborneTicks >= LANDING_MIN_AIR_TICKS && titan.tickCount > LANDING_MIN_AIR_TICKS * 2) {
                landingStrength = Mth.clamp(fallSpeed / TERMINAL_FALL, 0.25f, 1.0f);
                landing.start(titan.tickCount);
                landingEnd = titan.tickCount + LANDING_TICKS;
                titan.onFootfall(landingStrength);
            }
            airborneTicks = 0;
            fallSpeed = 0.0f;
        } else {
            airborneTicks++;
            fallSpeed = (float) Math.max(0.0, -moved.y);
        }
        if (!leaping && airborneTicks > 0 && moved.y > LEAP_SPEED) {
            leaping = true;
            titan.onLeap();
        } else if (moved.y <= SeaTitanEntity.THRUST_IGNITION_SPEED) {
            leaping = false;
        }

        boolean rising = isBoosting() || airborneTicks > 1 && moved.y > 0.02;
        boolean thrusting = isBoosting() || rising && !leaping && titan.isInOperatingMedium() && !titan.isOff();
        air += ((isAirborne() ? 1.0f : 0.0f) - air) * (airborneTicks == 0 ? 0.45f : 0.2f);
        thrust += ((thrusting ? 1.0f : 0.0f) - thrust) * 0.22f;
        ascent += ((rising ? 1.0f : 0.0f) - ascent) * 0.22f;
    }
}
