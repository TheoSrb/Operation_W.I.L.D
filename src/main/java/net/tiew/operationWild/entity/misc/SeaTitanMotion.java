package net.tiew.operationWild.entity.misc;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.phys.Vec3;

public final class SeaTitanMotion {

    private static final float WALK_CYCLE_PIXELS = 36.0f;
    private static final float STRAFE_CYCLE_PIXELS = 17.3f;
    private static final float TURN_PIXELS_PER_DEGREE = 0.19f;
    private static final float TURN_STRIDE = 0.45f;
    private static final float FULL_STRIDE_SPEED = 0.07f;
    private static final float TERMINAL_FALL = 0.3f;
    private static final int GROUND_GRACE_TICKS = 3;
    private static final int LANDING_MIN_AIR_TICKS = 5;
    private static final int LANDING_TICKS = 20;
    private static final int PUNCH_TICKS = 22;

    public final AnimationState rightPunch = new AnimationState();
    public final AnimationState leftPunch = new AnimationState();
    public final AnimationState landing = new AnimationState();
    public float landingStrength;

    public float thrust;
    private float thrustO;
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

    public float thrust(float partialTick) {
        return Mth.lerp(partialTick, thrustO, thrust);
    }

    public float power(float partialTick) {
        return Mth.lerp(partialTick, powerO, power);
    }

    public float clock(float partialTick) {
        return Mth.lerp(partialTick, clockO, clock);
    }

    void startPunch(SeaTitanEntity titan, boolean right) {
        if (right) {
            rightPunch.start(titan.tickCount);
            rightPunchEnd = titan.tickCount + PUNCH_TICKS;
        } else {
            leftPunch.start(titan.tickCount);
            leftPunchEnd = titan.tickCount + PUNCH_TICKS;
        }
    }

    void tick(SeaTitanEntity titan, Vec3 moved) {
        walkCycleO = walkCycle;
        strafeCycleO = strafeCycle;
        movingO = moving;
        strafingO = strafing;
        airO = air;
        thrustO = thrust;
        powerO = power;
        clockO = clock;

        if (titan.tickCount >= rightPunchEnd) rightPunch.stop();
        if (titan.tickCount >= leftPunchEnd) leftPunch.stop();
        if (titan.tickCount >= landingEnd) landing.stop();

        power = Mth.approach(power, titan.isOff() ? 0.0f : 1.0f, 0.05f);
        clock += power;

        tickAir(titan, moved);
        tickSteps(titan, moved);
    }

    private void tickSteps(SeaTitanEntity titan, Vec3 moved) {
        Vec3 local = moved.yRot(titan.getYRot() * Mth.DEG_TO_RAD);
        float speed = (float) local.horizontalDistance();
        float turn = Math.abs(Mth.wrapDegrees(titan.getYRot() - titan.yRotO));
        boolean grounded = airborneTicks <= GROUND_GRACE_TICKS;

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
        boolean rising = airborneTicks > 1 && moved.y > 0.02 && titan.isInWater();
        air += ((airborneTicks > GROUND_GRACE_TICKS ? 1.0f : 0.0f) - air) * (airborneTicks == 0 ? 0.45f : 0.2f);
        thrust += ((rising ? 1.0f : 0.0f) - thrust) * 0.22f;
    }
}
