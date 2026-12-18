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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.FennecEntity;
import net.tiew.operationWild.entity.client.animation.FennecAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;

public class FennecModel<T extends FennecEntity> extends OWComboModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "fennec"), "main");

    private static final float WALK_ANIM_SPEED = 4.0f;
    private static final float WALK_WEIGHT_FACTOR = 3.0f;
    private static final float RUN_ANIM_SPEED = 2.4f;
    private static final float RUN_START = 0.45f;
    private static final float RUN_RANGE = 0.35f;
    private static final long STEP_LEFT_MS = 0L;
    private static final long STEP_RIGHT_MS = 333L;
    private static final long RUN_STEP_HIND_MS = 0L;
    private static final long RUN_STEP_FRONT_MS = 250L;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(FennecAnimations.SEDATED_FALL, FennecAnimations.SEDATED_REST, FennecAnimations.SEDATED_WAKE);

    private static final float PERCH_RESET_TICKS = 5f;
    private static final float PERCH_TURN_SMOOTHING = 0.5f;
    private static final float PERCH_ROLL_REFERENCE = 12f;
    private static final float PERCH_ROLL_MAX = 20f;
    private static final float PERCH_ROLL_RISE = 0.3f;
    private static final float PERCH_ROLL_FALL = 0.12f;
    private static final float PERCH_SWAY_GAIN = 3.6f;
    private static final float PERCH_SWAY_MAX = 32f;
    private static final float PERCH_SWAY_STIFFNESS = 0.22f;
    private static final float PERCH_SWAY_DAMPING = 0.84f;
    private static final float PERCH_PITCH_GAIN = 44f;
    private static final float PERCH_PITCH_MAX = 30f;
    private static final float PERCH_PITCH_STIFFNESS = 0.3f;
    private static final float PERCH_PITCH_DAMPING = 0.76f;
    private static final float PERCH_SQUASH_IMPULSE = 1.0f;
    private static final float PERCH_SQUASH_STIFFNESS = 0.4f;
    private static final float PERCH_SQUASH_DAMPING = 0.62f;
    private static final float PERCH_IMPACT_REFERENCE = 0.7f;
    private static final float PERCH_LEAP_IMPULSE = 0.5f;
    private static final float PERCH_STRETCH_LIMIT = -0.5f;
    private static final double PERCH_LEAP_SPEED = 0.08;
    private static final float PERCH_STRIDE_RATE = 1.3324f;
    private static final float PERCH_STRIDE_SQUASH = 0.14f;
    private static final float PERCH_TAIL_STIFFNESS = 0.18f;
    private static final float PERCH_TAIL_DAMPING = 0.8f;
    private static final float PERCH_EAR_STIFFNESS = 0.35f;
    private static final float PERCH_EAR_DAMPING = 0.7f;
    private static final float CHARGE_GRAB_TICKS = 3f;
    private static final float LISTEN_BLEND_RATE = 0.2f;

    public static boolean RENDER_AS_GROUNDED = false;

    private float prevLimbSwing = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart left_ear;
    private final ModelPart right_ear;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart tail;
    private final ModelPart left_arm;
    private final ModelPart right_arm;
    private final ModelPart left_leg;
    private final ModelPart right_leg;

    public FennecModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.head = this.body.getChild("head");
        this.left_ear = this.head.getChild("left_ear");
        this.right_ear = this.head.getChild("right_ear");
        this.left_eyeBall = this.head.getChild("left_eyeBall");
        this.right_eyeBall = this.head.getChild("right_eyeBall");
        this.tail = this.body.getChild("tail");
        this.left_arm = this.ALL.getChild("left_arm");
        this.right_arm = this.ALL.getChild("right_arm");
        this.left_leg = this.ALL.getChild("left_leg");
        this.right_leg = this.ALL.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 15).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(30, 22).addBox(-2.0F, -1.0F, -7.0F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(16, 28).addBox(-2.5F, 2.0F, -0.6F, 5.0F, 4.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -3.0F, -4.0F));

        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(46, 15).addBox(-2.5F, -6.0F, -0.5F, 5.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, -3.0F, -1.0F));

        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(46, 15).mirror().addBox(-2.5F, -6.0F, -0.5F, 5.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-3.0F, -3.0F, -1.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(42, 15).addBox(-1.0F, -1.5F, 0.0F, 2.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)), PartPose.offset(2.0F, -1.5F, -4.0F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(42, 15).mirror().addBox(-1.0F, -1.5F, 0.0F, 2.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-2.0F, -1.5F, -4.0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(30, 0).addBox(-2.5F, -2.0F, -1.0F, 5.0F, 5.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(0, 37).addBox(0.0F, -3.0F, 6.0F, 0.0F, 7.0F, 5.0F, new CubeDeformation(0.01F))
                .texOffs(12, 37).addBox(-3.5F, 0.5F, 6.0F, 7.0F, 0.0F, 5.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -1.5F, 5.0F));

        ALL.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 28).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(1.5F, 2.0F, -2.0F));

        ALL.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 28).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-1.5F, 2.0F, -2.0F));

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(8, 28).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(1.5F, 2.0F, 3.0F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(8, 28).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-1.5F, 2.0F, 3.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return switch (index) {
            case 1 -> FennecAnimations.ATTACK_STRIKE;
            case 2 -> FennecAnimations.ATTACK_STRIKE_2;
            case 3 -> FennecAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    public void setupAnim(T fennec, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.prevLimbSwing = OWStepTracker.begin(fennec, limbSwing, ageInTicks);
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(fennec, SEDATION, ageInTicks);
        boolean carried = !RENDER_AS_GROUNDED && fennec.isCarried();

        if (sedation < 1f) {
            if (carried) setupCarriedAnim(fennec, ageInTicks);
            else setupGroundAnim(fennec, limbSwing, RENDER_AS_GROUNDED ? 0f : limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        }

        OWSedationAnimator.apply(this, fennec, SEDATION, ageInTicks);
        this.head.xRot += fennec.getSedatedHeadNod(ageInTicks) * sedation;

        if (fennec.isBaby()) {
            float headScale = 1.5f - 0.5f * (fennec.getMaturationPercentage() / 100f);
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        OWStepTracker.end(fennec, limbSwing);
        captureBodyState(fennec);
    }

    private void setupCarriedAnim(T fennec, float ageInTicks) {
        float partialTicks = Mth.clamp(ageInTicks - fennec.tickCount, 0f, 1f);
        this.animate(fennec.neckIdleAnimationState, FennecAnimations.NECK_IDLE, ageInTicks, 1.0f);
        animateListen(fennec, ageInTicks);
        animatePerchPhysics(fennec, ageInTicks, partialTicks);
        if (fennec.isPounceCharging()) {
            float grab = Mth.clamp((fennec.pounceChargeTicksClient + partialTicks) / CHARGE_GRAB_TICKS, 0f, 1f);
            this.animateWeighted(fennec.pounceChargeAnimationState, FennecAnimations.POUNCE_CHARGE, ageInTicks, 1.0f, grab * grab * (3f - 2f * grab));
        }
    }

    private void animateListen(T fennec, float ageInTicks) {
        float dt = Float.isNaN(fennec.listenBlendAge) ? 0f : Mth.clamp(ageInTicks - fennec.listenBlendAge, 0f, 2f);
        fennec.listenBlendAge = ageInTicks;
        float target = fennec.isHearing() ? 1f : 0f;
        fennec.listenBlend += (target - fennec.listenBlend) * Math.min(1f, LISTEN_BLEND_RATE * dt);
        if (fennec.listenBlend <= 0.01f) return;
        float w = fennec.listenBlend;
        this.animateWeighted(fennec.listenAnimationState, FennecAnimations.EAR_LISTEN, ageInTicks, 1.0f, w * w * (3f - 2f * w));
    }

    private void animatePerchPhysics(T fennec, float ageInTicks, float pt) {
        Player carrier = fennec.getCarrier();
        if (carrier == null) return;

        float dt = Float.isNaN(fennec.perchLastAge) ? 0f : Mth.clamp(ageInTicks - fennec.perchLastAge, 0f, 2f);
        if (Float.isNaN(fennec.perchLastAge) || Math.abs(ageInTicks - fennec.perchLastAge) > PERCH_RESET_TICKS) fennec.perchLastCarrierYaw = Float.NaN;
        fennec.perchLastAge = ageInTicks;

        float carrierYaw = Mth.rotLerp(pt, carrier.yBodyRotO, carrier.yBodyRot);
        float yawDelta = Float.isNaN(fennec.perchLastCarrierYaw) ? 0f : Mth.wrapDegrees(carrierYaw - fennec.perchLastCarrierYaw);
        fennec.perchLastCarrierYaw = carrierYaw;
        if (dt > 1.0e-4f) stepPerchPhysics(fennec, carrier, yawDelta / dt, dt);

        float stride = 0f;
        if (carrier.onGround() && !carrier.isPassenger()) {
            stride = Math.min(carrier.walkAnimation.speed(pt), 1f) * Mth.cos(carrier.walkAnimation.position(pt) * PERCH_STRIDE_RATE);
        }

        float squash = fennec.perchSquash + PERCH_STRIDE_SQUASH * stride;
        float air = Mth.clamp(fennec.perchPitch / PERCH_PITCH_MAX, 0f, 1f);
        float roll = fennec.perchRoll * Mth.DEG_TO_RAD;
        float sway = fennec.perchSway * Mth.DEG_TO_RAD;
        float tailLag = fennec.perchTailLag * Mth.DEG_TO_RAD;
        float earLag = fennec.perchEarLag * Mth.DEG_TO_RAD;

        this.ALL.yRot -= roll * 0.35f;
        this.ALL.xRot += sway * 0.25f;
        this.ALL.y += 1.1f * Math.max(0f, squash) - 0.6f * air;

        this.body.yScale *= 1f - 0.3f * squash + 0.1f * air;
        this.body.xScale *= 1f + 0.18f * squash - 0.05f * air;
        this.body.zScale *= 1f + 0.08f * squash + 0.08f * air;

        this.head.yRot -= roll * 0.7f + sway * 0.35f;
        this.head.xRot += 0.45f * squash - 0.4f * air;
        this.head.zRot += sway * 0.3f;
        this.head.y += 0.6f * Math.max(0f, squash);

        this.left_ear.xRot += earLag * 0.9f - 0.5f * air;
        this.right_ear.xRot += earLag * 0.9f - 0.5f * air;
        this.left_ear.zRot += earLag * 0.5f + sway * 0.4f;
        this.right_ear.zRot -= earLag * 0.5f - sway * 0.4f;

        this.tail.yRot -= roll * 1.1f + tailLag;
        this.tail.xRot += 0.6f * squash - 0.9f * air + Math.abs(tailLag) * 0.2f;
        this.tail.zRot += sway * 0.4f;

        float flail = air + 0.6f * Math.max(0f, -squash);
        this.left_arm.xRot -= 0.6f * flail - 0.2f * squash;
        this.right_arm.xRot -= 0.6f * flail - 0.2f * squash;
        this.left_arm.zRot -= 0.35f * flail + 0.25f * Math.abs(sway);
        this.right_arm.zRot += 0.35f * flail + 0.25f * Math.abs(sway);
        this.left_leg.xRot += 0.5f * air + 0.25f * squash;
        this.right_leg.xRot += 0.5f * air + 0.25f * squash;
    }

    private void stepPerchPhysics(T fennec, Player carrier, float turnRate, float dt) {
        fennec.perchTurnRate += (turnRate - fennec.perchTurnRate) * Math.min(1f, dt * PERCH_TURN_SMOOTHING);
        float smoothed = fennec.perchTurnRate;

        float shaped = Mth.clamp(Math.abs(smoothed) / PERCH_ROLL_REFERENCE, 0f, 1f);
        float rollTarget = Math.signum(smoothed) * shaped * PERCH_ROLL_MAX;
        float response = Math.abs(rollTarget) > Math.abs(fennec.perchRoll) ? PERCH_ROLL_RISE : PERCH_ROLL_FALL;
        fennec.perchRoll += (rollTarget - fennec.perchRoll) * Math.min(1f, response * dt);

        float swayTarget = Mth.clamp(-smoothed * PERCH_SWAY_GAIN, -PERCH_SWAY_MAX, PERCH_SWAY_MAX);
        fennec.perchSwayVelocity += (swayTarget - fennec.perchSway) * PERCH_SWAY_STIFFNESS * dt;
        fennec.perchSwayVelocity *= (float) Math.pow(PERCH_SWAY_DAMPING, dt);
        fennec.perchSway += fennec.perchSwayVelocity * dt;

        fennec.perchTailLagVelocity += (fennec.perchRoll * 1.4f - fennec.perchTailLag) * PERCH_TAIL_STIFFNESS * dt;
        fennec.perchTailLagVelocity *= (float) Math.pow(PERCH_TAIL_DAMPING, dt);
        fennec.perchTailLag += fennec.perchTailLagVelocity * dt;

        boolean airborne = !carrier.onGround() && !carrier.isPassenger();
        double verticalSpeed = carrier.getDeltaMovement().y;
        float pitchTarget = airborne ? Mth.clamp((float) Math.abs(verticalSpeed) * PERCH_PITCH_GAIN, 0f, PERCH_PITCH_MAX) : 0f;
        fennec.perchPitchVelocity += (pitchTarget - fennec.perchPitch) * PERCH_PITCH_STIFFNESS * dt;
        fennec.perchPitchVelocity *= (float) Math.pow(PERCH_PITCH_DAMPING, dt);
        fennec.perchPitch += fennec.perchPitchVelocity * dt;

        if (fennec.perchWasAirborne && !airborne) {
            fennec.perchSquashVelocity += PERCH_SQUASH_IMPULSE * Mth.clamp(Math.abs(fennec.perchLastVerticalSpeed) / PERCH_IMPACT_REFERENCE, 0.25f, 1f);
        }
        if (!fennec.perchWasAirborne && airborne && verticalSpeed > PERCH_LEAP_SPEED) fennec.perchSquashVelocity -= PERCH_LEAP_IMPULSE;
        fennec.perchWasAirborne = airborne;
        if (airborne) fennec.perchLastVerticalSpeed = (float) verticalSpeed;

        fennec.perchSquashVelocity -= fennec.perchSquash * PERCH_SQUASH_STIFFNESS * dt;
        fennec.perchSquashVelocity *= (float) Math.pow(PERCH_SQUASH_DAMPING, dt);
        fennec.perchSquash = Mth.clamp(fennec.perchSquash + fennec.perchSquashVelocity * dt, PERCH_STRETCH_LIMIT, 1f);

        float earTarget = fennec.perchSquash * 30f + fennec.perchPitch * 0.6f;
        fennec.perchEarLagVelocity += (earTarget - fennec.perchEarLag) * PERCH_EAR_STIFFNESS * dt;
        fennec.perchEarLagVelocity *= (float) Math.pow(PERCH_EAR_DAMPING, dt);
        fennec.perchEarLag += fennec.perchEarLagVelocity * dt;
    }

    private void setupGroundAnim(T fennec, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!RENDER_AS_GROUNDED && fennec.isPouncing()) {
            this.animate(fennec.pounceAirAnimationState, FennecAnimations.POUNCE_AIR, ageInTicks, 1.0f);
            this.animate(fennec.latchAnimationState, FennecAnimations.LATCH_SCRATCH, ageInTicks, 1.0f);
            return;
        }

        if (!RENDER_AS_GROUNDED && fennec.climbOnAnimationState.isStarted()) {
            this.animate(fennec.climbOnAnimationState, FennecAnimations.CLIMB_ON, ageInTicks, 1.0f);
            return;
        }

        if (!RENDER_AS_GROUNDED && fennec.jumpOffAnimationState.isStarted()) {
            this.animate(fennec.jumpOffAnimationState, FennecAnimations.JUMP_OFF, ageInTicks, 1.0f);
            return;
        }

        if (fennec.napInState.isStarted()) {
            this.animate(fennec.napInState, FennecAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (fennec.napOutState.isStarted()) {
            this.animate(fennec.napOutState, FennecAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (fennec.isRestPosed() && !RENDER_AS_GROUNDED) {
            this.animate(fennec.restAnimationState, FennecAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        if (fennec.sitInState.isStarted()) {
            this.animate(fennec.sitInState, FennecAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (fennec.isSitting() && !RENDER_AS_GROUNDED) {
            this.applyHeadRotation(netHeadYaw, headPitch);
            this.animate(fennec.sittingAnimationState, FennecAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        if (fennec.sitOutState.isStarted()) {
            this.animate(fennec.sitOutState, FennecAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);
        if (!RENDER_AS_GROUNDED) animateCombos(fennec, ageInTicks);

        float swim = RENDER_AS_GROUNDED ? 0f : swimWeight(fennec, ageInTicks);
        float land = 1f - swim;
        float moving = Mth.clamp(limbSwingAmount * WALK_WEIGHT_FACTOR, 0f, 1f);
        float run = Mth.clamp((limbSwingAmount - RUN_START) / RUN_RANGE, 0f, 1f);
        run = run * run * (3f - 2f * run);
        if (!RENDER_AS_GROUNDED && (fennec.isRunning() || fennec.getState() == 2)) run = 1f;
        float still = land * (1f - moving);
        this.animateWeighted(fennec.idleAnimationState, FennecAnimations.MISC_IDLE, ageInTicks, 1.0f, still);
        if (!RENDER_AS_GROUNDED) {
            this.animateWeighted(fennec.tiltAnimationState, FennecAnimations.MISC_IDLE_2, ageInTicks, 1.0f, still);
            this.animateWeighted(fennec.tailChaseAnimationState, FennecAnimations.MISC_TAIL_CHASE, ageInTicks, 1.0f, still);
            this.animateWeighted(fennec.scratchAnimationState, FennecAnimations.MISC_SCRATCH, ageInTicks, 1.0f, still);
            this.animateWeighted(fennec.sneezeAnimationState, FennecAnimations.MISC_SNEEZE, ageInTicks, 1.0f, still);
        }
        this.animateWalkWeighted(FennecAnimations.MOVE_WALK, limbSwing, limbSwingAmount, WALK_ANIM_SPEED, WALK_WEIGHT_FACTOR, land * (1f - run));
        this.animateWalkWeighted(FennecAnimations.MOVE_RUN, limbSwing, limbSwingAmount, RUN_ANIM_SPEED, WALK_WEIGHT_FACTOR, land * run);
        animateSwim(fennec, FennecAnimations.SWIM, ageInTicks, swim);

        if (!RENDER_AS_GROUNDED && land > 0.5f && run < 0.5f) {
            if (walkAnimCrossed(FennecAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, STEP_RIGHT_MS)) fennec.onRightFootDown();
            if (walkAnimCrossed(FennecAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, STEP_LEFT_MS)) fennec.onLeftFootDown();
        } else if (!RENDER_AS_GROUNDED && land > 0.5f) {
            if (walkAnimCrossed(FennecAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, RUN_STEP_HIND_MS)) fennec.onLeftFootDown();
            if (walkAnimCrossed(FennecAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, RUN_STEP_FRONT_MS)) fennec.onRightFootDown();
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

    private void captureBodyState(FennecEntity fennec) {
        if (!fennec.level().isClientSide()) return;
        fennec.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        fennec.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        netHeadYaw = Mth.clamp(netHeadYaw, -40.0F, 40.0F);
        headPitch = Mth.clamp(headPitch, -25.0F, 25.0F);

        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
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
