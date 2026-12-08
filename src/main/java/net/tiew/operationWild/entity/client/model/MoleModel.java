package net.tiew.operationWild.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.MoleEntity;
import net.tiew.operationWild.entity.client.animation.MoleAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;

public class MoleModel<T extends MoleEntity> extends OWComboModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "mole"), "main");

    private static final float WALK_ANIM_SPEED = 4.0f;
    private static final float WALK_WEIGHT_FACTOR = 3.0f;
    private static final float RUN_ANIM_SPEED = 3.2f;
    private static final float RUN_START = 0.45f;
    private static final float RUN_RANGE = 0.35f;
    private static final long STEP_LEFT_MS = 20L;
    private static final long STEP_RIGHT_MS = 330L;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(MoleAnimations.SEDATED_FALL, MoleAnimations.SEDATED_REST, MoleAnimations.SEDATED_WAKE);

    private static final float NOSE_FORWARD = -5.5f / 16f;
    private static final float NOSE_DOWN = 1.2f / 16f;

    private static final float SNIFF_LOOK_MAX = 70f;
    private static final float SNIFF_LOOK_RATE = 0.18f;

    private static final float PERCH_RESET_TICKS = 5f;
    private static final float PERCH_TURN_SMOOTHING = 0.5f;
    private static final float PERCH_ROLL_REFERENCE = 12f;
    private static final float PERCH_ROLL_MAX = 22f;
    private static final float PERCH_ROLL_RISE = 0.3f;
    private static final float PERCH_ROLL_FALL = 0.12f;
    private static final float PERCH_SWAY_GAIN = 3.6f;
    private static final float PERCH_SWAY_MAX = 30f;
    private static final float PERCH_SWAY_STIFFNESS = 0.24f;
    private static final float PERCH_SWAY_DAMPING = 0.82f;
    private static final float PERCH_PITCH_GAIN = 44f;
    private static final float PERCH_PITCH_MAX = 30f;
    private static final float PERCH_PITCH_STIFFNESS = 0.3f;
    private static final float PERCH_PITCH_DAMPING = 0.76f;
    private static final float PERCH_SQUASH_IMPULSE = 1.0f;
    private static final float PERCH_SQUASH_STIFFNESS = 0.42f;
    private static final float PERCH_SQUASH_DAMPING = 0.62f;
    private static final float PERCH_IMPACT_REFERENCE = 0.7f;
    private static final float PERCH_LEAP_IMPULSE = 0.5f;
    private static final float PERCH_STRETCH_LIMIT = -0.5f;
    private static final double PERCH_LEAP_SPEED = 0.08;
    private static final float PERCH_STRIDE_RATE = 1.3324f;
    private static final float PERCH_STRIDE_SQUASH = 0.16f;

    public static boolean RENDER_AS_GROUNDED = false;
    private static final float TOSS_GRAB_TICKS = 3f;

    private float prevLimbSwing = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart left_arm;
    private final ModelPart right_arm;
    private final ModelPart left_leg;
    private final ModelPart right_leg;

    public MoleModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
        this.left_arm = this.ALL.getChild("left_arm");
        this.right_arm = this.ALL.getChild("right_arm");
        this.left_leg = this.ALL.getChild("left_leg");
        this.right_leg = this.ALL.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 1.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.0F, -2.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 14).addBox(-4.0F, -3.0F, -3.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(22, 14).addBox(-2.0F, 0.0F, -5.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -2.0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(36, 14).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(38, 4).addBox(-1.5F, 0.0F, 1.0F, 3.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -0.5F, 6.0F));

        PartDefinition left_arm = ALL.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(2.5F, 1.5F, -4.0F, 0.5323F, -0.5131F, -0.2347F));

        left_arm.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 29).addBox(-0.5F, 0.0F, -6.0F, 5.0F, 0.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(0, 23).addBox(-0.5F, -0.5F, -3.0F, 5.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4363F, 0.0F));

        PartDefinition right_arm = ALL.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.5F, 1.5F, -4.0F, 0.5323F, 0.5131F, 0.2347F));

        right_arm.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 29).mirror().addBox(-4.5F, 0.0F, -6.0F, 5.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(0, 23).mirror().addBox(-4.5F, -0.5F, -3.0F, 5.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4363F, 0.0F));

        PartDefinition left_leg = ALL.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2.5F, 2.5F, 4.0F));

        left_leg.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(18, 29).addBox(-0.5F, 0.0F, 3.0F, 4.0F, 0.0F, 2.0F, new CubeDeformation(0.01F))
                .texOffs(20, 23).addBox(-0.5F, -0.5F, -1.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4363F, 0.0F));

        PartDefinition right_leg = ALL.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2.5F, 2.5F, 4.0F));

        right_leg.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(18, 29).mirror().addBox(-3.5F, 0.0F, 3.0F, 4.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(20, 23).mirror().addBox(-3.5F, -0.5F, -1.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4363F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return switch (index) {
            case 1 -> MoleAnimations.ATTACK_STRIKE;
            case 2 -> MoleAnimations.ATTACK_STRIKE_2;
            case 3 -> MoleAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    public void setupAnim(T mole, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.prevLimbSwing = OWStepTracker.begin(mole, limbSwing, ageInTicks);
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(mole, SEDATION, ageInTicks);
        boolean carried = !RENDER_AS_GROUNDED && mole.isCarried();

        if (sedation < 1f) {
            if (carried) setupCarriedAnim(mole, ageInTicks);
            else setupGroundAnim(mole, limbSwing, RENDER_AS_GROUNDED ? 0f : limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        }

        OWSedationAnimator.apply(this, mole, SEDATION, ageInTicks);
        this.head.xRot += mole.getSedatedHeadNod(ageInTicks) * sedation;

        if (mole.isBaby()) {
            float headScale = 1.5f - 0.5f * (mole.getMaturationPercentage() / 100f);
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        OWStepTracker.end(mole, limbSwing);
        captureBodyState(mole);
    }

    private void setupCarriedAnim(T mole, float ageInTicks) {
        float partialTicks = Mth.clamp(ageInTicks - mole.tickCount, 0f, 1f);
        this.animate(mole.shoulderIdleAnimationState, MoleAnimations.SHOULDER_IDLE, ageInTicks, 1.0f);
        this.animate(mole.shoulderSniffAnimationState, MoleAnimations.SHOULDER_SNIFF, ageInTicks, 1.0f);
        animateSniffLook(mole, ageInTicks, partialTicks);
        animatePerchPhysics(mole, ageInTicks, partialTicks);
        if (mole.isTossCharging()) {
            float grab = Mth.clamp((mole.tossChargeTicksClient + partialTicks) / TOSS_GRAB_TICKS, 0f, 1f);
            this.animateWeighted(mole.tossCurlAnimationState, MoleAnimations.TOSS_CURL, ageInTicks, 1.0f, grab * grab * (3f - 2f * grab));
        }
    }

    private void animateSniffLook(T mole, float ageInTicks, float partialTicks) {
        Player carrier = mole.getCarrier();
        float target = 0f;
        int sniff = mole.getSniffTimer();
        if (carrier != null && sniff > 0) {
            BlockPos ore = mole.getSniffTarget();
            double dx = ore.getX() + 0.5 - mole.getX();
            double dz = ore.getZ() + 0.5 - mole.getZ();
            float bodyYaw = Mth.rotLerp(partialTicks, carrier.yBodyRotO, carrier.yBodyRot);
            float toward = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
            float elapsed = MoleEntity.SNIFF_TICKS - sniff;
            float envelope = Mth.clamp((elapsed - 8f) / 6f, 0f, 1f) * Mth.clamp(sniff / 8f, 0f, 1f);
            target = Mth.clamp(Mth.wrapDegrees(toward - bodyYaw), -SNIFF_LOOK_MAX, SNIFF_LOOK_MAX) * envelope;
        }
        float dt = Float.isNaN(mole.perchLastAge) ? 1f : Mth.clamp(ageInTicks - mole.perchLastAge, 0f, 2f);
        mole.sniffLook += (target - mole.sniffLook) * Math.min(1f, SNIFF_LOOK_RATE * dt);
        float look = -mole.sniffLook * Mth.DEG_TO_RAD;
        this.ALL.yRot += look * 0.35f;
        this.head.yRot += look * 0.65f;
    }

    private void animatePerchPhysics(T mole, float ageInTicks, float pt) {
        Player carrier = mole.getCarrier();
        if (carrier == null) return;

        float dt = Float.isNaN(mole.perchLastAge) ? 0f : Mth.clamp(ageInTicks - mole.perchLastAge, 0f, 2f);
        if (Float.isNaN(mole.perchLastAge) || Math.abs(ageInTicks - mole.perchLastAge) > PERCH_RESET_TICKS) mole.perchLastCarrierYaw = Float.NaN;
        mole.perchLastAge = ageInTicks;

        float carrierYaw = Mth.rotLerp(pt, carrier.yBodyRotO, carrier.yBodyRot);
        float yawDelta = Float.isNaN(mole.perchLastCarrierYaw) ? 0f : Mth.wrapDegrees(carrierYaw - mole.perchLastCarrierYaw);
        mole.perchLastCarrierYaw = carrierYaw;
        if (dt > 1.0e-4f) stepPerchPhysics(mole, carrier, yawDelta / dt, dt);

        float stride = 0f;
        if (carrier.onGround() && !carrier.isPassenger()) {
            stride = Math.min(carrier.walkAnimation.speed(pt), 1f) * Mth.cos(carrier.walkAnimation.position(pt) * PERCH_STRIDE_RATE);
        }

        float squash = mole.perchSquash + PERCH_STRIDE_SQUASH * stride;
        float air = Mth.clamp(mole.perchPitch / PERCH_PITCH_MAX, 0f, 1f);
        float roll = mole.perchRoll * Mth.DEG_TO_RAD;
        float sway = mole.perchSway * Mth.DEG_TO_RAD;

        this.ALL.yRot += roll;
        this.ALL.zRot += sway * 0.7f;
        this.ALL.y += 1.2f * Math.max(0f, squash) - 0.9f * air;

        this.body.yScale *= 1f - 0.34f * squash + 0.14f * air;
        this.body.xScale *= 1f + 0.22f * squash - 0.06f * air;
        this.body.zScale *= 1f + 0.16f * squash + 0.1f * air;

        this.head.xRot += 0.42f * squash - 0.35f * air;
        this.head.zRot -= sway * 0.5f;
        this.head.yRot += roll * 0.4f;
        this.head.y += 0.8f * Math.max(0f, squash);

        float flail = air + 0.7f * Math.max(0f, -squash);
        this.left_arm.zRot -= 0.7f * flail + 0.3f * Math.abs(sway);
        this.right_arm.zRot += 0.7f * flail + 0.3f * Math.abs(sway);
        this.left_arm.xRot -= 0.4f * flail - 0.25f * squash;
        this.right_arm.xRot -= 0.4f * flail - 0.25f * squash;
        this.left_leg.xRot += 0.8f * air + 0.3f * squash;
        this.right_leg.xRot += 0.8f * air + 0.3f * squash;
        this.left_leg.zRot += 0.4f * air - sway * 0.4f;
        this.right_leg.zRot -= 0.4f * air + sway * 0.4f;
        this.tail.xRot -= 0.9f * air + 0.5f * squash;
        this.tail.yRot += sway * 1.2f;
    }

    private void stepPerchPhysics(T mole, Player carrier, float turnRate, float dt) {
        mole.perchTurnRate += (turnRate - mole.perchTurnRate) * Math.min(1f, dt * PERCH_TURN_SMOOTHING);
        float smoothed = mole.perchTurnRate;

        float shaped = Mth.clamp(Math.abs(smoothed) / PERCH_ROLL_REFERENCE, 0f, 1f);
        float rollTarget = Math.signum(smoothed) * shaped * PERCH_ROLL_MAX;
        float response = Math.abs(rollTarget) > Math.abs(mole.perchRoll) ? PERCH_ROLL_RISE : PERCH_ROLL_FALL;
        mole.perchRoll += (rollTarget - mole.perchRoll) * Math.min(1f, response * dt);

        float swayTarget = Mth.clamp(-smoothed * PERCH_SWAY_GAIN, -PERCH_SWAY_MAX, PERCH_SWAY_MAX);
        mole.perchSwayVelocity += (swayTarget - mole.perchSway) * PERCH_SWAY_STIFFNESS * dt;
        mole.perchSwayVelocity *= (float) Math.pow(PERCH_SWAY_DAMPING, dt);
        mole.perchSway += mole.perchSwayVelocity * dt;

        boolean airborne = !carrier.onGround() && !carrier.isPassenger();
        double verticalSpeed = carrier.getDeltaMovement().y;
        float pitchTarget = airborne ? Mth.clamp((float) Math.abs(verticalSpeed) * PERCH_PITCH_GAIN, 0f, PERCH_PITCH_MAX) : 0f;
        mole.perchPitchVelocity += (pitchTarget - mole.perchPitch) * PERCH_PITCH_STIFFNESS * dt;
        mole.perchPitchVelocity *= (float) Math.pow(PERCH_PITCH_DAMPING, dt);
        mole.perchPitch += mole.perchPitchVelocity * dt;

        if (mole.perchWasAirborne && !airborne) {
            mole.perchSquashVelocity += PERCH_SQUASH_IMPULSE * Mth.clamp(Math.abs(mole.perchLastVerticalSpeed) / PERCH_IMPACT_REFERENCE, 0.25f, 1f);
        }
        if (!mole.perchWasAirborne && airborne && verticalSpeed > PERCH_LEAP_SPEED) mole.perchSquashVelocity -= PERCH_LEAP_IMPULSE;
        mole.perchWasAirborne = airborne;
        if (airborne) mole.perchLastVerticalSpeed = (float) verticalSpeed;

        mole.perchSquashVelocity -= mole.perchSquash * PERCH_SQUASH_STIFFNESS * dt;
        mole.perchSquashVelocity *= (float) Math.pow(PERCH_SQUASH_DAMPING, dt);
        mole.perchSquash = Mth.clamp(mole.perchSquash + mole.perchSquashVelocity * dt, PERCH_STRETCH_LIMIT, 1f);
    }

    private void setupGroundAnim(T mole, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!RENDER_AS_GROUNDED && mole.isTossing()) {
            this.animate(mole.tossCurlAnimationState, MoleAnimations.TOSS_CURL, ageInTicks, 1.0f);
            this.animate(mole.tossDrillAnimationState, MoleAnimations.TOSS_DRILL, ageInTicks, 1.0f);
            this.animate(mole.tossLatchAnimationState, MoleAnimations.TOSS_LATCH, ageInTicks, 1.0f);
            return;
        }

        if (!RENDER_AS_GROUNDED && mole.climbOnAnimationState.isStarted()) {
            this.animate(mole.climbOnAnimationState, MoleAnimations.CLIMB_ON, ageInTicks, 1.0f);
            return;
        }

        if (!RENDER_AS_GROUNDED && mole.jumpOffAnimationState.isStarted()) {
            this.animate(mole.jumpOffAnimationState, MoleAnimations.JUMP_OFF, ageInTicks, 1.0f);
            return;
        }

        if (!RENDER_AS_GROUNDED && mole.isBurrowBusy()) {
            this.animate(mole.digAnimationState, MoleAnimations.TRANSITION_IDLE_BURROW, ageInTicks, mole.digAnimSpeed());
            this.animate(mole.burrowedAnimationState, MoleAnimations.MISC_BURROWED, ageInTicks, 1.0f);
            this.animate(mole.emergeAnimationState, MoleAnimations.TRANSITION_BURROW_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (mole.napInState.isStarted()) {
            this.animate(mole.napInState, MoleAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (mole.napOutState.isStarted()) {
            this.animate(mole.napOutState, MoleAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (mole.isRestPosed() && !RENDER_AS_GROUNDED) {
            this.animate(mole.restAnimationState, MoleAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);
        if (!RENDER_AS_GROUNDED) animateCombos(mole, ageInTicks);

        float swim = RENDER_AS_GROUNDED ? 0f : swimWeight(mole, ageInTicks);
        float land = 1f - swim;
        float moving = Mth.clamp(limbSwingAmount * WALK_WEIGHT_FACTOR, 0f, 1f);
        float run = Mth.clamp((limbSwingAmount - RUN_START) / RUN_RANGE, 0f, 1f);
        run = run * run * (3f - 2f * run);
        this.animateWeighted(mole.idleAnimationState, MoleAnimations.MISC_IDLE, ageInTicks, 1.0f, land * (1f - moving));
        this.animateWeighted(mole.sniffAnimationState, MoleAnimations.MISC_IDLE_2, ageInTicks, 1.0f, land * (1f - moving));
        this.animateWalkWeighted(MoleAnimations.WALK, limbSwing, limbSwingAmount, WALK_ANIM_SPEED, WALK_WEIGHT_FACTOR, land * (1f - run));
        this.animateWalkWeighted(MoleAnimations.RUN, limbSwing, limbSwingAmount, RUN_ANIM_SPEED, WALK_WEIGHT_FACTOR, land * run);
        animateSwim(mole, MoleAnimations.SWIM, ageInTicks, swim);

        if (!RENDER_AS_GROUNDED && land > 0.5f && run < 0.5f) {
            if (walkAnimCrossed(MoleAnimations.WALK, limbSwing, WALK_ANIM_SPEED, STEP_RIGHT_MS)) mole.onRightFootDown();
            if (walkAnimCrossed(MoleAnimations.WALK, limbSwing, WALK_ANIM_SPEED, STEP_LEFT_MS)) mole.onLeftFootDown();
        }
    }

    private boolean walkAnimCrossed(AnimationDefinition animation, float limbSwing, float speedScale, long triggerTimeMs) {
        long durationMs = (long) (animation.lengthInSeconds() * 1000f);
        if (durationMs <= 0) return false;

        long cur = ((long) (limbSwing * 50f * speedScale)) % durationMs;
        long prev = ((long) (prevLimbSwing * 50f * speedScale)) % durationMs;

        if (prev <= cur) return prev < triggerTimeMs && cur >= triggerTimeMs;
        return triggerTimeMs <= cur || triggerTimeMs > prev;
    }

    private void captureBodyState(MoleEntity mole) {
        if (!mole.level().isClientSide()) return;
        mole.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        mole.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        netHeadYaw = Mth.clamp(netHeadYaw, -35.0F, 35.0F);
        headPitch = Mth.clamp(headPitch, -25.0F, 25.0F);

        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
    }

    public void translateToNose(PoseStack poseStack) {
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.head.translateAndRotate(poseStack);
        poseStack.translate(0f, NOSE_DOWN, NOSE_FORWARD);
    }

    public void renderGeometryOnly(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }
}
