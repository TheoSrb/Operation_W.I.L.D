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
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.flying.OwlEntity;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import net.tiew.operationWild.entity.client.animation.OwlAnimations;
import org.joml.Vector3f;

public class OwlModel<T extends OwlEntity> extends OWComboModel<T> implements OWFlagModel {

    public static boolean RENDER_AS_GROUNDED = false;

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "owl_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/elephant/elephant_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float WALK_ANIM_SPEED = 1.5f;
    private static final float RUN_ANIM_SPEED = 0.8f;
    private static final float WALK_WEIGHT_FACTOR = 4.0f;
    private static final float RUN_WEIGHT_FACTOR = 1.4f;
    private static final float STEP_WEIGHT_MIN = 0.3f;
    private static final float GESTURE_FADE_MS = 300f;
    private static final float ONE_SHOT_FADE_MS = 160f;
    private static final float TAKEOFF_SPEED = 1.35f;
    private static final float LANDING_SPEED = 1.2f;
    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(OwlAnimations.SEDATED_FALL, OwlAnimations.SEDATED_REST, OwlAnimations.SEDATED_WAKE);

    private static final float PERCH_SIT_SHARE = 0.55f;
    private static final float PERCH_BALANCE_SHARE = 0.85f;
    private static final float PERCH_RESET_TICKS = 5f;
    private static final float PERCH_FOOT_HEIGHT = 8.95f;
    private static final float PERCH_LEG_LENGTH = 2.95f;
    private static final float PERCH_LEG_SINK = 0.7f;
    private static final float PERCH_BODY_SINK = 0.7f;
    private static final float PERCH_STRIDE_RATE = 1.3324f;
    private static final float PERCH_STRIDE_SQUASH = 0.14f;
    private static final float PERCH_TURN_SMOOTHING = 0.55f;
    private static final float PERCH_ROLL_REFERENCE = 11f;
    private static final float PERCH_ROLL_SHARPNESS = 0.7f;
    private static final float PERCH_ROLL_MAX = 15f;
    private static final float PERCH_ROLL_RISE = 0.35f;
    private static final float PERCH_ROLL_FALL = 0.14f;
    private static final float PERCH_TAIL_GAIN = 5f;
    private static final float PERCH_TAIL_MAX = 40f;
    private static final float PERCH_TAIL_STIFFNESS = 0.26f;
    private static final float PERCH_TAIL_DAMPING = 0.86f;
    private static final float PERCH_PITCH_GAIN = 34f;
    private static final float PERCH_PITCH_MAX = 22f;
    private static final float PERCH_PITCH_STIFFNESS = 0.30f;
    private static final float PERCH_PITCH_DAMPING = 0.80f;
    private static final float PERCH_SQUASH_IMPULSE = 0.68f;
    private static final float PERCH_SQUASH_STIFFNESS = 0.45f;
    private static final float PERCH_SQUASH_DAMPING = 0.68f;
    private static final float PERCH_IMPACT_REFERENCE = 0.7f;
    private static final float PERCH_LEAP_IMPULSE = 0.34f;
    private static final float PERCH_STRETCH_LIMIT = -0.4f;
    private static final double PERCH_LEAP_SPEED = 0.08;

    public float externalRiderPitch = 0f;
    public float externalBankRoll = 0f;
    private float prevLimbSwing = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart left_wing;
    private final ModelPart right_wing;
    private final ModelPart tail;
    private final ModelPart mainFlag;
    private final ModelPart flag;
    private final ModelPart left_leg;
    private final ModelPart right_leg;

    public OwlModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.head = this.body.getChild("head");
        this.left_eyeBall = this.head.getChild("left_eyeBall");
        this.right_eyeBall = this.head.getChild("right_eyeBall");
        this.left_wing = this.body.getChild("left_wing");
        this.right_wing = this.body.getChild("right_wing");
        this.tail = this.body.getChild("tail");
        this.mainFlag = this.body.hasChild("mainFlag") ? this.body.getChild("mainFlag") : null;
        this.flag = this.mainFlag != null ? this.mainFlag.getChild("flag") : null;
        this.left_leg = this.ALL.getChild("left_leg");
        this.right_leg = this.ALL.getChild("right_leg");

        if (this.mainFlag != null) this.mainFlag.visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 15.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(68, 0).addBox(-5.0F, -3.5F, -4.0F, 10.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -9.5F, -5.0F, 12.0F, 10.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(118, 10).addBox(-1.0F, -4.5F, -7.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, 0.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(95, 19).addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)), PartPose.offset(3.0F, -6.0F, -5.0F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(95, 19).mirror().addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-3.0F, -6.0F, -5.0F));

        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(105, 0).addBox(-4.0F, -7.0F, -0.1F, 8.0F, 9.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(4.0F, -8.5F, -5.0F));

        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(105, 0).mirror().addBox(-4.0F, -7.0F, -0.1F, 8.0F, 9.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-4.0F, -8.5F, -5.0F));

        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(43, 0).addBox(-0.5F, 0.0F, -3.5F, 2.0F, 9.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, -3.0F, -1.0F, 0.1745F, 0.0F, -0.1571F));

        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(43, 0).mirror().addBox(-1.5F, 0.0F, -3.5F, 2.0F, 9.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-5.0F, -3.0F, -1.0F, 0.1745F, 0.0F, 0.1571F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(68, 19).addBox(-3.0F, -1.0F, -0.5F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, 3.5F, -0.4887F, 0.0F, 0.0F));

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(105, 10).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(105, 17).addBox(-2.0F, 2.45F, -4.0F, 4.0F, 0.0F, 5.0F, new CubeDeformation(0.01F)), PartPose.offset(2.5F, 6.5F, 0.0F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(105, 10).mirror().addBox(-1.5F, -0.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(105, 17).mirror().addBox(-2.0F, 2.45F, -4.0F, 4.0F, 0.0F, 5.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-2.5F, 6.5F, 0.0F));

        VultureModel.addFlagParts(body);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public boolean hasTribeFlag() {
        return this.mainFlag != null && this.flag != null;
    }

    @Override
    public void renderTribeFlagPole(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay) {
        if (!hasTribeFlag()) return;
        poseStack.pushPose();
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.mainFlag.visible = true;
        this.mainFlag.render(poseStack, buffer, packedLight, packedOverlay, 0xFFFFFFFF);
        this.mainFlag.visible = false;
        poseStack.popPose();
    }

    @Override
    public void translateToTribeFlag(PoseStack poseStack) {
        if (!hasTribeFlag()) return;
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.mainFlag.translateAndRotate(poseStack);
        this.flag.translateAndRotate(poseStack);
    }

    @Override
    public ResourceLocation tribeFlagPoleTexture() {
        return FLAG_POLE_TEXTURE;
    }

    @Override
    public Anchor tribeFlagAnchor() {
        return FLAG_ANCHOR;
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return null;
    }

    @Override
    public void setupAnim(T owl, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (RENDER_AS_GROUNDED && owl.isPassenger()) netHeadYaw = Mth.wrapDegrees(owl.yHeadRot - owl.yBodyRot);
        this.prevLimbSwing = OWStepTracker.begin(owl, limbSwing, ageInTicks);
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(owl, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(owl, limbSwing, RENDER_AS_GROUNDED ? 0f : limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, owl, SEDATION, ageInTicks);
        this.head.xRot += owl.getSedatedHeadNod(ageInTicks) * sedation;

        if (owl.isBaby()) {
            float maturationPercent = (float) owl.getMaturationPercentage() / 100f;
            float headScale = 1.25f - 0.25f * maturationPercent;
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        OWStepTracker.end(owl, limbSwing);

        captureBodyState(owl);
    }

    private void setupAwakeAnim(T owl, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.ALL2.xRot += this.externalRiderPitch * Mth.DEG_TO_RAD;
        this.ALL2.zRot += this.externalBankRoll * Mth.DEG_TO_RAD;

        float pt = Mth.clamp(ageInTicks - owl.tickCount, 0f, 1f);
        long time = (long) (ageInTicks * 50f);

        float takeoff = fullPoseWeight(OwlAnimations.TAKEOFF, owl.takeoffSeconds(pt), TAKEOFF_SPEED);
        float landing = fullPoseWeight(OwlAnimations.LANDING, owl.landingSeconds(pt), LANDING_SPEED) * (1f - takeoff);
        float free = 1f - takeoff - landing;

        float flying = RENDER_AS_GROUNDED ? 0f : smoothStep(owl.airBlend(pt));
        float perch = RENDER_AS_GROUNDED ? 0f : smoothStep(owl.perchBlend(pt)) * (1f - flying) * free;
        float ground = (1f - flying) * free - perch;
        float air = flying * free;

        float rest = smoothStep(owl.restBlend(pt)) * ground;
        float sit = smoothStep(owl.sitBlend(pt)) * Math.max(0f, ground - rest);
        float stance = Math.max(0f, ground - rest - sit);

        float look = (1f - rest) * (1f - 0.4f * sit) * (1f - 0.5f * air) * (1f - 0.7f * perch);
        this.applyHeadRotation(netHeadYaw * look, headPitch * look);

        if (sit > 0.001f) KeyframeAnimations.animate(this, OwlAnimations.SIT, time, sit, ANIM_VECTOR);
        if (rest > 0.001f) KeyframeAnimations.animate(this, OwlAnimations.NAP, time, rest, ANIM_VECTOR);
        if (perch > 0.001f) animatePerch(owl, time, ageInTicks, pt, perch);

        float swim = swimWeight(owl, ageInTicks);
        float land = stance * (1f - swim);
        if (land > 0.001f) {
            float moving = animateLocomotion(owl, limbSwing, limbSwingAmount, pt, land);
            float idle = land * (1f - moving);
            if (idle > 0.001f) {
                float gesture = 1f - animateGestures(owl, ageInTicks, idle);
                KeyframeAnimations.animate(this, OwlAnimations.MISC_IDLE, time, idle * gesture, ANIM_VECTOR);
            }
        }
        animateSwim(owl, OwlAnimations.SWIM, ageInTicks, stance * swim);

        if (air > 0.001f) animateFlight(owl, pt, time, air);

        playFullPose(OwlAnimations.TAKEOFF, owl.takeoffSeconds(pt), TAKEOFF_SPEED, takeoff);
        playFullPose(OwlAnimations.LANDING, owl.landingSeconds(pt), LANDING_SPEED, landing);
    }

    private void animatePerch(T owl, long time, float ageInTicks, float pt, float weight) {
        float balance = smoothStep(owl.balanceBlend(pt)) * PERCH_BALANCE_SHARE * weight;
        float calm = weight - balance;
        KeyframeAnimations.animate(this, OwlAnimations.SIT, time, calm * PERCH_SIT_SHARE, ANIM_VECTOR);
        KeyframeAnimations.animate(this, OwlAnimations.MISC_IDLE, time, calm * (1f - PERCH_SIT_SHARE), ANIM_VECTOR);
        if (balance > 0.001f) KeyframeAnimations.animate(this, OwlAnimations.FLY_HOVER, time, balance, ANIM_VECTOR);
        animatePerchPhysics(owl, ageInTicks, pt, weight);
    }

    private void animatePerchPhysics(T owl, float ageInTicks, float pt, float weight) {
        Player carrier = owl.getCarrier();
        float dt = Float.isNaN(owl.perchLastAge) ? 0f : Mth.clamp(ageInTicks - owl.perchLastAge, 0f, 2f);
        if (Math.abs(ageInTicks - owl.perchLastAge) > PERCH_RESET_TICKS) owl.perchLastCarrierYaw = Float.NaN;
        owl.perchLastAge = ageInTicks;

        float carrierYaw = Mth.rotLerp(pt, owl.yBodyRotO, owl.yBodyRot);
        float yawDelta = Float.isNaN(owl.perchLastCarrierYaw) ? 0f : Mth.wrapDegrees(carrierYaw - owl.perchLastCarrierYaw);
        owl.perchLastCarrierYaw = carrierYaw;
        if (dt > 1.0e-4f) stepPerchPhysics(owl, carrier, yawDelta / dt, dt, ageInTicks);

        float stride = 0f;
        if (carrier != null && carrier.onGround() && !carrier.isPassenger()) {
            stride = Math.min(carrier.walkAnimation.speed(pt), 1f) * Mth.cos(carrier.walkAnimation.position(pt) * PERCH_STRIDE_RATE);
        }

        float squash = (owl.perchSquash + PERCH_STRIDE_SQUASH * stride) * weight;
        float air = Mth.clamp(owl.perchPitch / PERCH_PITCH_MAX, 0f, 1f) * weight;
        float pitch = owl.perchPitch * Mth.DEG_TO_RAD * weight;
        float roll = owl.perchRoll * Mth.DEG_TO_RAD * weight;
        float swing = owl.perchTailSwing * Mth.DEG_TO_RAD * weight;

        this.ALL.xRot -= pitch;
        this.ALL.zRot += roll;
        this.ALL.x += PERCH_FOOT_HEIGHT * Mth.sin(roll);
        this.ALL.z += PERCH_FOOT_HEIGHT * Mth.sin(pitch);
        this.ALL.y += PERCH_FOOT_HEIGHT * (2f - Mth.cos(roll) - Mth.cos(pitch));

        float sink = PERCH_LEG_SINK * squash;
        for (ModelPart leg : new ModelPart[]{this.left_leg, this.right_leg}) {
            leg.y += sink;
            leg.yScale *= (PERCH_LEG_LENGTH - sink) / PERCH_LEG_LENGTH;
        }

        this.body.y += sink + PERCH_BODY_SINK * squash;
        this.body.yScale *= 1f - 0.34f * squash + 0.18f * air;
        this.body.xScale *= 1f + 0.23f * squash - 0.09f * air;
        this.body.zScale *= 1f + 0.23f * squash - 0.09f * air;

        this.head.yScale *= 1f - 0.12f * squash + 0.08f * air;
        this.head.xScale *= 1f + 0.09f * squash - 0.04f * air;
        this.head.zScale *= 1f + 0.09f * squash - 0.04f * air;

        this.head.xRot += pitch * 0.6f - 0.3f * squash;
        this.head.zRot -= roll * 0.5f;

        this.tail.xRot += 0.6f * squash - pitch * 0.6f;
        this.tail.yRot += swing;

        float flare = Math.max(0f, squash);
        float lift = Math.max(0f, -squash);
        float sway = Mth.abs(roll);
        this.left_wing.zRot -= 0.5f * flare + 0.35f * lift + 0.5f * sway;
        this.right_wing.zRot += 0.5f * flare + 0.35f * lift + 0.5f * sway;
        this.left_wing.yRot += 0.25f * flare + 0.4f * swing;
        this.right_wing.yRot -= 0.25f * flare - 0.4f * swing;
    }

    private void stepPerchPhysics(T owl, Player carrier, float turnRate, float dt, float ageInTicks) {
        owl.perchTurnRate += (turnRate - owl.perchTurnRate) * Math.min(1f, dt * PERCH_TURN_SMOOTHING);
        float smoothed = owl.perchTurnRate;

        float shaped = (float) Math.pow(Mth.clamp(Math.abs(smoothed) / PERCH_ROLL_REFERENCE, 0f, 1f), PERCH_ROLL_SHARPNESS);
        float rollTarget = -Math.signum(smoothed) * shaped * PERCH_ROLL_MAX;
        float response = Math.abs(rollTarget) > Math.abs(owl.perchRoll) ? PERCH_ROLL_RISE : PERCH_ROLL_FALL;
        owl.perchRoll += (rollTarget - owl.perchRoll) * Math.min(1f, response * dt);

        float swingTarget = Mth.clamp(-smoothed * PERCH_TAIL_GAIN, -PERCH_TAIL_MAX, PERCH_TAIL_MAX);
        owl.perchTailSwingVelocity += (swingTarget - owl.perchTailSwing) * PERCH_TAIL_STIFFNESS * dt;
        owl.perchTailSwingVelocity *= (float) Math.pow(PERCH_TAIL_DAMPING, dt);
        owl.perchTailSwing += owl.perchTailSwingVelocity * dt;

        boolean airborne = carrier != null && !carrier.onGround() && !carrier.isPassenger() && !carrier.isInWater();
        double verticalSpeed = carrier == null ? 0 : carrier.getDeltaMovement().y;
        float pitchTarget = airborne ? Mth.clamp((float) Math.abs(verticalSpeed) * PERCH_PITCH_GAIN, 0f, PERCH_PITCH_MAX) : 0f;
        owl.perchPitchVelocity += (pitchTarget - owl.perchPitch) * PERCH_PITCH_STIFFNESS * dt;
        owl.perchPitchVelocity *= (float) Math.pow(PERCH_PITCH_DAMPING, dt);
        owl.perchPitch += owl.perchPitchVelocity * dt;

        if (owl.perchWasAirborne && !airborne) {
            float impact = Mth.clamp(Math.abs(owl.perchLastVerticalSpeed) / PERCH_IMPACT_REFERENCE, 0f, 1f);
            owl.perchSquashVelocity += PERCH_SQUASH_IMPULSE * impact;
        }
        if (!owl.perchWasAirborne && airborne && verticalSpeed > PERCH_LEAP_SPEED) owl.perchSquashVelocity -= PERCH_LEAP_IMPULSE;
        owl.perchWasAirborne = airborne;
        if (airborne) owl.perchLastVerticalSpeed = (float) verticalSpeed;

        owl.perchSquashVelocity -= owl.perchSquash * PERCH_SQUASH_STIFFNESS * dt;
        owl.perchSquashVelocity *= (float) Math.pow(PERCH_SQUASH_DAMPING, dt);
        owl.perchSquash = Mth.clamp(owl.perchSquash + owl.perchSquashVelocity * dt, PERCH_STRETCH_LIMIT, 1f);
    }

    private void animateFlight(T owl, float pt, long time, float air) {
        float dive = smoothStep(owl.diveBlend(pt)) * air;
        float soar = smoothStep(owl.soarBlend(pt)) * (air - dive);
        float hover = smoothStep(owl.hoverBlend(pt)) * (air - dive - soar);
        float flap = air - dive - soar - hover;
        if (flap > 0.001f) {
            long ms = (long) (owl.flapPhase(pt) * OwlAnimations.FLY.lengthInSeconds() * 1000f);
            KeyframeAnimations.animate(this, OwlAnimations.FLY, ms, flap, ANIM_VECTOR);
        }
        if (soar > 0.001f) KeyframeAnimations.animate(this, OwlAnimations.FLY_GLIDE, time, soar, ANIM_VECTOR);
        if (hover > 0.001f) KeyframeAnimations.animate(this, OwlAnimations.FLY_HOVER, time, hover, ANIM_VECTOR);
        if (dive > 0.001f) KeyframeAnimations.animate(this, OwlAnimations.FLY_DIVE, time, dive, ANIM_VECTOR);

        float climb = owl.climbBlend(pt) * flap;
        if (climb > 0.001f) {
            this.ALL.xRot -= 12f * climb * Mth.DEG_TO_RAD;
            this.tail.xRot += 16f * climb * Mth.DEG_TO_RAD;
        }
    }

    private static float fullPoseWeight(AnimationDefinition animation, float seconds, float speed) {
        if (seconds < 0f) return 0f;
        float ms = seconds * speed * 1000f;
        float total = animation.lengthInSeconds() * 1000f;
        if (ms >= total) return 0f;
        return smoothStep(Math.min(ms / ONE_SHOT_FADE_MS, (total - ms) / ONE_SHOT_FADE_MS));
    }

    private void playFullPose(AnimationDefinition animation, float seconds, float speed, float weight) {
        if (weight <= 0.001f) return;
        KeyframeAnimations.animate(this, animation, (long) (seconds * speed * 1000f), weight, ANIM_VECTOR);
    }

    private float animateGestures(T owl, float ageInTicks, float weight) {
        float share = animateGesture(owl.hootAnimationState, OwlAnimations.MISC_HOOT, ageInTicks, weight);
        share = Math.max(share, animateGesture(owl.threatAnimationState, OwlAnimations.MISC_THREAT, ageInTicks, weight));
        share = Math.max(share, animateGesture(owl.lookAnimationState, OwlAnimations.MISC_IDLE_2, ageInTicks, weight));
        share = Math.max(share, animateGesture(owl.preenAnimationState, OwlAnimations.MISC_PREEN, ageInTicks, weight));
        share = Math.max(share, animateGesture(owl.shakeAnimationState, OwlAnimations.MISC_SHAKE, ageInTicks, weight));
        return Math.max(share, animateGesture(owl.pelletAnimationState, OwlAnimations.MISC_PELLET, ageInTicks, weight));
    }

    private float animateGesture(AnimationState state, AnimationDefinition animation, float ageInTicks, float weight) {
        if (!state.isStarted()) return 0f;
        state.updateTime(ageInTicks, 1f);
        long ms = state.getAccumulatedTime();
        long length = (long) (animation.lengthInSeconds() * 1000f);
        if (ms >= length) return 0f;
        float in = Mth.clamp(ms / GESTURE_FADE_MS, 0f, 1f);
        float out = Mth.clamp((length - ms) / GESTURE_FADE_MS, 0f, 1f);
        float share = smoothStep(Math.min(in, out));
        KeyframeAnimations.animate(this, animation, ms, weight * share, ANIM_VECTOR);
        return share;
    }

    private float animateLocomotion(T owl, float limbSwing, float limbSwingAmount, float pt, float stance) {
        float run = smoothStep(owl.runBlend(pt));
        float moving = Mth.lerp(run, Math.min(limbSwingAmount * WALK_WEIGHT_FACTOR, 1f), Math.min(limbSwingAmount * RUN_WEIGHT_FACTOR, 1f));
        float walkWeight = moving * (1f - run) * stance;
        float runWeight = moving * run * stance;

        if (walkWeight > 0.001f) {
            KeyframeAnimations.animate(this, OwlAnimations.MOVE_WALK, (long) (limbSwing * 50f * WALK_ANIM_SPEED), walkWeight, ANIM_VECTOR);
        }
        if (runWeight > 0.001f) {
            KeyframeAnimations.animate(this, OwlAnimations.MOVE_RUN, (long) (limbSwing * 50f * RUN_ANIM_SPEED), runWeight, ANIM_VECTOR);
        }

        if (run >= 0.5f && runWeight > STEP_WEIGHT_MIN) {
            if (walkAnimCrossed(OwlAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, 0L)) owl.onLeftFootDown();
            if (walkAnimCrossed(OwlAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, 40L)) owl.onRightFootDown();
        } else if (run < 0.5f && walkWeight > STEP_WEIGHT_MIN) {
            if (walkAnimCrossed(OwlAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, 0L)) owl.onLeftFootDown();
            if (walkAnimCrossed(OwlAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, 417L)) owl.onRightFootDown();
        }
        return moving;
    }

    private static float smoothStep(float t) {
        float u = Mth.clamp(t, 0f, 1f);
        return u * u * (3f - 2f * u);
    }

    private void captureBodyState(OwlEntity owl) {
        if (!owl.level().isClientSide()) return;
        owl.setBodyZRot((float) Math.toDegrees(this.ALL2.zRot + this.ALL.zRot + this.body.zRot));
        owl.setBodyXRot((float) -Math.toDegrees(this.ALL2.xRot + this.ALL.xRot + this.body.xRot));
    }

    private boolean walkAnimCrossed(AnimationDefinition animation, float limbSwing, float speedScale, long triggerTimeMs) {
        long durationMs = (long) (animation.lengthInSeconds() * 1000f);
        if (durationMs <= 0) return false;

        long cur = ((long) (limbSwing * 50f * speedScale)) % durationMs;
        long prev = ((long) (prevLimbSwing * 50f * speedScale)) % durationMs;

        if (prev <= cur) return prev < triggerTimeMs && cur >= triggerTimeMs;
        return triggerTimeMs <= cur || triggerTimeMs > prev;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        netHeadYaw = Mth.clamp(netHeadYaw, -OwlEntity.MAX_HEAD_YAW, OwlEntity.MAX_HEAD_YAW);
        headPitch = Mth.clamp(headPitch, -35.0F, 35.0F);
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }
}
