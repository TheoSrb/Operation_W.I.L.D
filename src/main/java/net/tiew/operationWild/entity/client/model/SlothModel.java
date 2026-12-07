package net.tiew.operationWild.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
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
import net.tiew.operationWild.entity.animals.terrestrial.SlothEntity;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import net.tiew.operationWild.entity.client.animation.SlothAnimations;

public class SlothModel<T extends SlothEntity> extends OWComboModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sloth"), "main");

    private static final float WALK_ANIM_SPEED = 3.0f;
    private static final float WALK_WEIGHT_FACTOR = 4.0f;
    private static final float CLIMB_ANIM_SPEED = 2.6f;
    private static final float GESTURE_SPEED = 1.0f;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(SlothAnimations.SEDATED_FALL, SlothAnimations.SEDATED_REST, SlothAnimations.SEDATED_WAKE);

    private static final float PAW_REACH = 10.5f / 16f;
    private static final float PAW_FORWARD = -2.5f / 16f;

    private static final float GRIP_RELEASE_RATE = 0.25f;
    private static final float GRIP_HOLD_RATE = 0.12f;
    private static final org.joml.Vector3f GRIP_VECTOR = new org.joml.Vector3f();
    private static final float PERCH_RESET_TICKS = 5f;
    private static final float PERCH_TURN_SMOOTHING = 0.5f;
    private static final float PERCH_ROLL_REFERENCE = 12f;
    private static final float PERCH_ROLL_MAX = 18f;
    private static final float PERCH_ROLL_RISE = 0.3f;
    private static final float PERCH_ROLL_FALL = 0.12f;
    private static final float PERCH_SWAY_GAIN = 3.2f;
    private static final float PERCH_SWAY_MAX = 26f;
    private static final float PERCH_SWAY_STIFFNESS = 0.22f;
    private static final float PERCH_SWAY_DAMPING = 0.84f;
    private static final float PERCH_PITCH_GAIN = 40f;
    private static final float PERCH_PITCH_MAX = 26f;
    private static final float PERCH_PITCH_STIFFNESS = 0.28f;
    private static final float PERCH_PITCH_DAMPING = 0.78f;
    private static final float PERCH_SQUASH_IMPULSE = 0.8f;
    private static final float PERCH_SQUASH_STIFFNESS = 0.4f;
    private static final float PERCH_SQUASH_DAMPING = 0.66f;
    private static final float PERCH_IMPACT_REFERENCE = 0.7f;
    private static final float PERCH_LEAP_IMPULSE = 0.4f;
    private static final float PERCH_STRETCH_LIMIT = -0.45f;
    private static final double PERCH_LEAP_SPEED = 0.08;
    private static final float PERCH_STRIDE_RATE = 1.3324f;
    private static final float PERCH_STRIDE_SQUASH = 0.12f;

    public static boolean RENDER_AS_GROUNDED = false;

    private float prevLimbSwing = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart left_arm;
    private final ModelPart right_arm;
    private final ModelPart left_leg;
    private final ModelPart right_leg;

    public SlothModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.head = this.body.getChild("head");
        this.left_eyeBall = this.head.getChild("left_eyeBall");
        this.right_eyeBall = this.head.getChild("right_eyeBall");
        this.left_arm = this.ALL.getChild("left_arm");
        this.right_arm = this.ALL.getChild("right_arm");
        this.left_leg = this.ALL.getChild("left_leg");
        this.right_leg = this.ALL.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 2.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -5.0F, -8.0F, 12.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 19).addBox(-5.5F, -3.0F, 0.0F, 11.0F, 8.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(14, 38).addBox(6.2F, 2.0F, -7.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.01F))
                .texOffs(14, 38).mirror().addBox(-6.2F, 2.0F, -7.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(48, 38).addBox(-5.5F, 2.0F, 9.2F, 11.0F, 6.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(42, 0).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 7.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(72, 0).addBox(-2.0F, 1.0F, -6.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, -8.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(84, 0).addBox(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)), PartPose.offset(2.0F, -1.5F, -5.0F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(84, 0).mirror().addBox(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-2.0F, -1.5F, -5.0F));

        ALL.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(42, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 38).addBox(2.2F, 0.0F, -2.5F, 0.0F, 10.0F, 6.0F, new CubeDeformation(0.01F))
                .texOffs(78, 14).addBox(-2.5F, 10.95F, -6.0F, 5.0F, 0.0F, 4.0F, new CubeDeformation(0.01F)), PartPose.offset(7.5F, -1.0F, -5.5F));

        ALL.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(42, 14).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(0, 38).mirror().addBox(-2.2F, 0.0F, -2.5F, 0.0F, 10.0F, 6.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(78, 14).mirror().addBox(-2.5F, 10.95F, -6.0F, 5.0F, 0.0F, 4.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-7.5F, -1.0F, -5.5F));

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(60, 14).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(78, 19).addBox(-2.5F, 5.95F, -5.0F, 5.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(5.0F, 4.0F, 5.0F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(60, 14).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(78, 19).mirror().addBox(-2.5F, 5.95F, -5.0F, 5.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-5.0F, 4.0F, 5.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return switch (index) {
            case 1 -> SlothAnimations.ATTACK_STRIKE;
            case 2 -> SlothAnimations.ATTACK_STRIKE_2;
            case 3 -> SlothAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return switch (index) {
            case 2 -> 1.5f;
            case 3 -> 1.6f;
            default -> 1.4f;
        };
    }

    @Override
    public void setupAnim(T sloth, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.prevLimbSwing = OWStepTracker.begin(sloth, limbSwing, ageInTicks);
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(sloth, SEDATION, ageInTicks);
        boolean carried = !RENDER_AS_GROUNDED && sloth.isCarried();

        if (sedation < 1f) {
            if (carried) setupCarriedAnim(sloth, ageInTicks);
            else setupGroundAnim(sloth, limbSwing, RENDER_AS_GROUNDED ? 0f : limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        }

        OWSedationAnimator.apply(this, sloth, SEDATION, ageInTicks);
        this.head.xRot += sloth.getSedatedHeadNod(ageInTicks) * sedation;

        if (sloth.isBaby()) {
            float headScale = 1.5f - 0.5f * (sloth.getMaturationPercentage() / 100f);
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        OWStepTracker.end(sloth, limbSwing);
        captureBodyState(sloth);
    }

    private void setupCarriedAnim(T sloth, float ageInTicks) {
        float partialTicks = Mth.clamp(ageInTicks - sloth.tickCount, 0f, 1f);
        this.animate(sloth.backIdleAnimationState, SlothAnimations.BACK_IDLE, ageInTicks, 1.0f);
        animateGrip(sloth, ageInTicks);
        this.animate(sloth.mossThrowAnimationState, SlothAnimations.MOSS_THROW, ageInTicks, 1.0f);
        this.animate(sloth.mossReloadAnimationState, SlothAnimations.MOSS_RELOAD, ageInTicks, 1.0f);
        this.animate(sloth.mossRefuseAnimationState, SlothAnimations.MOSS_REFUSE, ageInTicks, 1.0f);
        this.animate(sloth.rewindDrawAnimationState, SlothAnimations.REWIND_DRAW, ageInTicks, 1.0f);
        this.animate(sloth.rewindPushAnimationState, SlothAnimations.REWIND_PUSH, ageInTicks, 1.0f);
        animatePerchPhysics(sloth, ageInTicks, partialTicks);
    }

    private void animateGrip(T sloth, float ageInTicks) {
        boolean acting = sloth.mossThrowAnimationState.isStarted() || sloth.mossReloadAnimationState.isStarted()
                || sloth.mossRefuseAnimationState.isStarted() || sloth.rewindDrawAnimationState.isStarted()
                || sloth.rewindPushAnimationState.isStarted();
        float dt = Float.isNaN(sloth.gripLastAge) ? 0f : Mth.clamp(ageInTicks - sloth.gripLastAge, 0f, 2f);
        sloth.gripLastAge = ageInTicks;
        float rate = acting ? GRIP_RELEASE_RATE : GRIP_HOLD_RATE;
        sloth.gripBlend = acting ? Math.max(0f, sloth.gripBlend - dt * rate) : Math.min(1f, sloth.gripBlend + dt * rate);
        float weight = sloth.gripBlend * sloth.gripBlend * (3f - 2f * sloth.gripBlend);
        if (weight > 0.001f) KeyframeAnimations.animate(this, SlothAnimations.BACK_GRIP, 0L, weight, GRIP_VECTOR);
    }

    private void animatePerchPhysics(T sloth, float ageInTicks, float pt) {
        Player carrier = sloth.getCarrier();
        if (carrier == null) return;

        float dt = Float.isNaN(sloth.perchLastAge) ? 0f : Mth.clamp(ageInTicks - sloth.perchLastAge, 0f, 2f);
        if (Float.isNaN(sloth.perchLastAge) || Math.abs(ageInTicks - sloth.perchLastAge) > PERCH_RESET_TICKS) sloth.perchLastCarrierYaw = Float.NaN;
        sloth.perchLastAge = ageInTicks;

        float carrierYaw = Mth.rotLerp(pt, carrier.yBodyRotO, carrier.yBodyRot);
        float yawDelta = Float.isNaN(sloth.perchLastCarrierYaw) ? 0f : Mth.wrapDegrees(carrierYaw - sloth.perchLastCarrierYaw);
        sloth.perchLastCarrierYaw = carrierYaw;
        if (dt > 1.0e-4f) stepPerchPhysics(sloth, carrier, yawDelta / dt, dt);

        float stride = 0f;
        if (carrier.onGround() && !carrier.isPassenger()) {
            stride = Math.min(carrier.walkAnimation.speed(pt), 1f) * Mth.cos(carrier.walkAnimation.position(pt) * PERCH_STRIDE_RATE);
        }

        float squash = sloth.perchSquash + PERCH_STRIDE_SQUASH * stride;
        float air = Mth.clamp(sloth.perchPitch / PERCH_PITCH_MAX, 0f, 1f);
        float roll = sloth.perchRoll * Mth.DEG_TO_RAD;
        float sway = sloth.perchSway * Mth.DEG_TO_RAD;

        this.ALL.yRot += roll;
        this.ALL.zRot += sway * 0.6f;
        this.ALL.z += 1.6f * squash - 0.8f * air;
        this.ALL.y -= 0.6f * Math.max(0f, squash);

        this.body.zScale *= 1f - 0.3f * squash + 0.16f * air;
        this.body.xScale *= 1f + 0.18f * squash - 0.07f * air;
        this.body.yScale *= 1f + 0.12f * squash - 0.05f * air;

        this.head.xRot += 0.38f * squash - 0.3f * air;
        this.head.zRot -= sway * 0.5f;
        this.head.yRot += roll * 0.4f;

        float flail = air + 0.6f * Math.max(0f, -squash);
        this.left_arm.zRot -= 0.55f * flail + 0.25f * Math.abs(sway);
        this.right_arm.zRot += 0.55f * flail + 0.25f * Math.abs(sway);
        this.left_arm.xRot -= 0.3f * flail;
        this.right_arm.xRot -= 0.3f * flail;
        this.left_leg.xRot += 0.7f * air + 0.35f * squash;
        this.right_leg.xRot += 0.7f * air + 0.35f * squash;
        this.left_leg.zRot += 0.35f * air - sway * 0.4f;
        this.right_leg.zRot -= 0.35f * air + sway * 0.4f;
    }

    private void stepPerchPhysics(T sloth, Player carrier, float turnRate, float dt) {
        sloth.perchTurnRate += (turnRate - sloth.perchTurnRate) * Math.min(1f, dt * PERCH_TURN_SMOOTHING);
        float smoothed = sloth.perchTurnRate;

        float shaped = Mth.clamp(Math.abs(smoothed) / PERCH_ROLL_REFERENCE, 0f, 1f);
        float rollTarget = Math.signum(smoothed) * shaped * PERCH_ROLL_MAX;
        float response = Math.abs(rollTarget) > Math.abs(sloth.perchRoll) ? PERCH_ROLL_RISE : PERCH_ROLL_FALL;
        sloth.perchRoll += (rollTarget - sloth.perchRoll) * Math.min(1f, response * dt);

        float swayTarget = Mth.clamp(-smoothed * PERCH_SWAY_GAIN, -PERCH_SWAY_MAX, PERCH_SWAY_MAX);
        sloth.perchSwayVelocity += (swayTarget - sloth.perchSway) * PERCH_SWAY_STIFFNESS * dt;
        sloth.perchSwayVelocity *= (float) Math.pow(PERCH_SWAY_DAMPING, dt);
        sloth.perchSway += sloth.perchSwayVelocity * dt;

        boolean airborne = !carrier.onGround() && !carrier.isPassenger();
        double verticalSpeed = carrier.getDeltaMovement().y;
        float pitchTarget = airborne ? Mth.clamp((float) Math.abs(verticalSpeed) * PERCH_PITCH_GAIN, 0f, PERCH_PITCH_MAX) : 0f;
        sloth.perchPitchVelocity += (pitchTarget - sloth.perchPitch) * PERCH_PITCH_STIFFNESS * dt;
        sloth.perchPitchVelocity *= (float) Math.pow(PERCH_PITCH_DAMPING, dt);
        sloth.perchPitch += sloth.perchPitchVelocity * dt;

        if (sloth.perchWasAirborne && !airborne) {
            sloth.perchSquashVelocity += PERCH_SQUASH_IMPULSE * Mth.clamp(Math.abs(sloth.perchLastVerticalSpeed) / PERCH_IMPACT_REFERENCE, 0.25f, 1f);
        }
        if (!sloth.perchWasAirborne && airborne && verticalSpeed > PERCH_LEAP_SPEED) sloth.perchSquashVelocity -= PERCH_LEAP_IMPULSE;
        sloth.perchWasAirborne = airborne;
        if (airborne) sloth.perchLastVerticalSpeed = (float) verticalSpeed;

        sloth.perchSquashVelocity -= sloth.perchSquash * PERCH_SQUASH_STIFFNESS * dt;
        sloth.perchSquashVelocity *= (float) Math.pow(PERCH_SQUASH_DAMPING, dt);
        sloth.perchSquash = Mth.clamp(sloth.perchSquash + sloth.perchSquashVelocity * dt, PERCH_STRETCH_LIMIT, 1f);
    }

    private void setupGroundAnim(T sloth, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!RENDER_AS_GROUNDED && sloth.climbOnAnimationState.isStarted()) {
            this.animate(sloth.climbOnAnimationState, SlothAnimations.CLIMB, ageInTicks, CLIMB_ANIM_SPEED);
            return;
        }

        if (!RENDER_AS_GROUNDED && sloth.jumpOffAnimationState.isStarted()) {
            this.animate(sloth.jumpOffAnimationState, SlothAnimations.JUMP_OFF, ageInTicks, 1.0f);
            return;
        }

        if (sloth.napInState.isStarted()) {
            this.animate(sloth.napInState, SlothAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (sloth.napOutState.isStarted()) {
            this.animate(sloth.napOutState, SlothAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (sloth.isRestPosed() && !RENDER_AS_GROUNDED) {
            this.animate(sloth.restAnimationState, SlothAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);
        if (!RENDER_AS_GROUNDED) animateCombos(sloth, ageInTicks);

        if (sloth.transitionSitIdle.isStarted()) {
            this.animate(sloth.transitionSitIdle, SlothAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (sloth.transitionIdleSit.isStarted()) {
            this.animate(sloth.transitionIdleSit, SlothAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (sloth.isSitting()) {
            this.animate(sloth.sittingAnimationState, SlothAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float swim = RENDER_AS_GROUNDED ? 0f : swimWeight(sloth, ageInTicks);
        float land = 1f - swim;
        float moving = Mth.clamp(limbSwingAmount * WALK_WEIGHT_FACTOR, 0f, 1f);
        this.animateWeighted(sloth.idleAnimationState, SlothAnimations.MISC_IDLE, ageInTicks, 1.0f, land * (1f - moving));
        this.animateWeighted(sloth.yawnAnimationState, SlothAnimations.MISC_YAWN, ageInTicks, GESTURE_SPEED, land * (1f - moving));
        this.animateWalkWeighted(SlothAnimations.WALK, limbSwing, limbSwingAmount, WALK_ANIM_SPEED, WALK_WEIGHT_FACTOR, land);
        animateSwim(sloth, SlothAnimations.SWIM, ageInTicks, swim);
    }

    private void captureBodyState(SlothEntity sloth) {
        if (!sloth.level().isClientSide()) return;
        sloth.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        sloth.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        netHeadYaw = Mth.clamp(netHeadYaw, -35.0F, 35.0F);
        headPitch = Mth.clamp(headPitch, -25.0F, 25.0F);

        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
    }

    public void translateToPaw(PoseStack poseStack, boolean left) {
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        (left ? this.left_arm : this.right_arm).translateAndRotate(poseStack);
        poseStack.translate(0f, PAW_REACH, PAW_FORWARD);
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
