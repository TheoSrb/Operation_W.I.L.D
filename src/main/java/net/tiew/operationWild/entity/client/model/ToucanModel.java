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
import net.tiew.operationWild.entity.animals.flying.ToucanEntity;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.client.animation.ToucanAnimations;
import org.joml.Vector3f;

public class ToucanModel<T extends ToucanEntity> extends OWComboModel<T> implements OWFlagModel {

    public static boolean RENDER_AS_GROUNDED = false;

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "toucan_default"), "main");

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
    private static final float TAKEOFF_SPEED = 1.3f;
    private static final float LANDING_SPEED = 1.2f;
    private static final float PERCH_MOVE_SPEED_FACTOR = 2.2f;
    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(ToucanAnimations.SEDATED_FALL, ToucanAnimations.SEDATED_REST, ToucanAnimations.SEDATED_WAKE);

    private static final float PERCH_RESET_TICKS = 5f;
    private static final float PERCH_FOOT_HEIGHT = 9f;
    private static final float PERCH_LEG_LENGTH = 6f;
    private static final float PERCH_LEG_SINK = 1.9f;
    private static final float PERCH_BODY_SINK = 1.2f;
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
    private static final float PERCH_LIFT_IMPULSE = 0.42f;
    private static final float PERCH_STRETCH_LIMIT = -0.4f;
    private static final double PERCH_LEAP_SPEED = 0.08;
    private static final float PERCH_FLAP_FALL_SPEED = 0.45f;

    private float prevLimbSwing = 0f;
    private float perchFlapStartAge = -1000f;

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

    public ToucanModel(ModelPart root) {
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

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 15.0F, 1.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 9.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(28, 0).addBox(-3.0F, -1.0F, 0.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(54, 0).addBox(-3.0F, -5.0F, -4.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(80, 0).addBox(-2.0F, -5.0F, -14.0F, 4.0F, 7.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.0F, -5.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(72, 18).addBox(0.0F, -1.0F, -1.0F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)), PartPose.offset(3.0F, -3.0F, -2.0F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(72, 18).mirror().addBox(0.0F, -1.0F, -1.0F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-3.0F, -3.0F, -2.0F));

        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(26, 18).addBox(0.0F, 0.0F, 0.0F, 0.0F, 6.0F, 10.0F, new CubeDeformation(0.01F)), PartPose.offset(3.6F, -3.0F, -4.0F));

        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(26, 18).mirror().addBox(0.0F, 0.0F, 0.0F, 0.0F, 6.0F, 10.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-3.6F, -3.0F, -4.0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 18).addBox(-2.5F, 0.0F, -1.0F, 5.0F, 0.0F, 9.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 3.0F, 6.0F));

        VultureModel.addFlagParts(body);

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(48, 18).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(54, 18).addBox(-1.5F, 6.0F, -2.5F, 3.0F, 0.0F, 5.0F, new CubeDeformation(0.01F)), PartPose.offset(2.0F, 3.0F, 0.0F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(48, 18).mirror().addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(54, 18).mirror().addBox(-1.5F, 6.0F, -2.5F, 3.0F, 0.0F, 5.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-2.0F, 3.0F, 0.0F));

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
    public void setupAnim(T toucan, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.prevLimbSwing = OWStepTracker.begin(toucan, limbSwing, ageInTicks);
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(toucan, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(toucan, limbSwing, RENDER_AS_GROUNDED ? 0f : limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, toucan, SEDATION, ageInTicks);
        this.head.xRot += toucan.getSedatedHeadNod(ageInTicks) * sedation;

        if (toucan.isBaby()) {
            float maturationPercent = (float) toucan.getMaturationPercentage() / 100f;
            float headScale = 1.6f - 0.6f * maturationPercent;
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        OWStepTracker.end(toucan, limbSwing);

        captureBodyState(toucan);
    }

    private void setupAwakeAnim(T toucan, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float pt = Mth.clamp(ageInTicks - toucan.tickCount, 0f, 1f);
        long time = (long) (ageInTicks * 50f);

        float takeoff = fullPoseWeight(ToucanAnimations.TAKEOFF, toucan.takeoffSeconds(pt), TAKEOFF_SPEED);
        float landing = fullPoseWeight(ToucanAnimations.LANDING, toucan.landingSeconds(pt), LANDING_SPEED) * (1f - takeoff);
        float free = 1f - takeoff - landing;

        float flying = RENDER_AS_GROUNDED ? 0f : smoothStep(toucan.airBlend(pt));
        float perch = RENDER_AS_GROUNDED ? 0f : smoothStep(toucan.perchBlend(pt)) * (1f - flying) * free;
        float ground = (1f - flying) * free - perch;
        float air = flying * free;

        float rest = smoothStep(toucan.restBlend(pt)) * ground;
        float sit = smoothStep(toucan.sitBlend(pt)) * Math.max(0f, ground - rest);
        float stance = Math.max(0f, ground - rest - sit);

        float look = (1f - rest) * (1f - 0.4f * sit) * (1f - 0.5f * air) * (1f - 0.7f * perch);
        this.applyHeadRotation(netHeadYaw * look, headPitch * look);

        if (sit > 0.001f) KeyframeAnimations.animate(this, ToucanAnimations.SIT, time, sit, ANIM_VECTOR);
        if (rest > 0.001f) KeyframeAnimations.animate(this, ToucanAnimations.NAP, time, rest, ANIM_VECTOR);
        if (perch > 0.001f) animatePerch(toucan, time, ageInTicks, pt, perch);

        float swim = swimWeight(toucan, ageInTicks);
        float land = stance * (1f - swim);
        if (land > 0.001f) {
            float moving = animateLocomotion(toucan, limbSwing, limbSwingAmount, pt, land);
            float idle = land * (1f - moving);
            if (idle > 0.001f) {
                KeyframeAnimations.animate(this, ToucanAnimations.MISC_IDLE, time, idle, ANIM_VECTOR);
                animateGesture(toucan.preenAnimationState, ToucanAnimations.MISC_PREEN, ageInTicks, idle);
                animateGesture(toucan.fruitTossAnimationState, ToucanAnimations.MISC_FRUIT_TOSS, ageInTicks, idle);
            }
        }
        animateSwim(toucan, ToucanAnimations.SWIM, ageInTicks, stance * swim);

        if (air > 0.001f) animateFlight(toucan, pt, time, air);

        playFullPose(ToucanAnimations.TAKEOFF, toucan.takeoffSeconds(pt), TAKEOFF_SPEED, takeoff);
        playFullPose(ToucanAnimations.LANDING, toucan.landingSeconds(pt), LANDING_SPEED, landing);
    }

    private void animatePerch(T toucan, long time, float ageInTicks, float pt, float weight) {
        float charge = smoothStep(toucan.chargeBlend(pt)) * weight;
        float lift = smoothStep(toucan.liftBlend(pt)) * weight;
        float glide = smoothStep(toucan.glideBlend(pt)) * weight * (1f - lift);
        float singSeconds = toucan.singSeconds(pt);
        float action = Math.min(1f, charge + lift + glide);
        float calm = Math.max(0f, weight - action * weight);
        float singLength = ToucanAnimations.SING.lengthInSeconds();
        float singTotal = toucan.singTicks() / 20f;
        float singPass = singTotal / OWAttacksConstants.Toucan.SERENADE_SING_PASSES;
        float sing = repeatedWeight(singSeconds, singTotal) * calm;

        Player carrier = toucan.getCarrier();
        float walk = 0f;
        if (carrier != null && carrier.onGround() && !carrier.isPassenger()) {
            walk = Mth.clamp(carrier.walkAnimation.speed(pt) * PERCH_MOVE_SPEED_FACTOR, 0f, 1f);
        }

        float flapAge = ageInTicks - perchFlapStartAge;
        float steady = Math.max(0f, calm - sing);
        float balance = oneShotWeight(ToucanAnimations.PERCH_FLAP, flapAge / 20f) * steady;
        float idle = (steady - balance) * (1f - walk);
        float move = (steady - balance) * walk;
        if (idle > 0.001f) KeyframeAnimations.animate(this, ToucanAnimations.PERCH_IDLE, time, idle, ANIM_VECTOR);
        if (move > 0.001f) KeyframeAnimations.animate(this, ToucanAnimations.PERCH_MOVE, time, move, ANIM_VECTOR);
        if (sing > 0.001f) KeyframeAnimations.animate(this, ToucanAnimations.SING, (long) ((singSeconds % singPass) / singPass * singLength * 1000f), sing, ANIM_VECTOR);

        if (charge > 0.001f) KeyframeAnimations.animate(this, ToucanAnimations.LIFT_CHARGE, time, charge, ANIM_VECTOR);
        if (lift > 0.001f) KeyframeAnimations.animate(this, ToucanAnimations.LIFT, time, lift, ANIM_VECTOR);
        if (glide > 0.001f) {
            KeyframeAnimations.animate(this, ToucanAnimations.HEAD_GLIDE, time, glide, ANIM_VECTOR);
            float flapSeconds = toucan.glideFlapSeconds(pt);
            float flap = oneShotWeight(ToucanAnimations.GLIDE_FLAP, flapSeconds) * glide;
            if (flap > 0.001f) KeyframeAnimations.animate(this, ToucanAnimations.GLIDE_FLAP, (long) (flapSeconds * 1000f), flap, ANIM_VECTOR);
        }

        if (balance > 0.001f) KeyframeAnimations.animate(this, ToucanAnimations.PERCH_FLAP, (long) (flapAge * 50f), balance, ANIM_VECTOR);

        animatePerchPhysics(toucan, ageInTicks, pt, weight * (1f - 0.75f * Math.max(lift, glide)));
    }

    private void animatePerchPhysics(T toucan, float ageInTicks, float pt, float weight) {
        Player carrier = toucan.getCarrier();
        float dt = Float.isNaN(toucan.perchLastAge) ? 0f : Mth.clamp(ageInTicks - toucan.perchLastAge, 0f, 2f);
        if (Math.abs(ageInTicks - toucan.perchLastAge) > PERCH_RESET_TICKS) toucan.perchLastCarrierYaw = Float.NaN;
        toucan.perchLastAge = ageInTicks;

        float carrierYaw = Mth.rotLerp(pt, toucan.yBodyRotO, toucan.yBodyRot);
        float yawDelta = Float.isNaN(toucan.perchLastCarrierYaw) ? 0f : Mth.wrapDegrees(carrierYaw - toucan.perchLastCarrierYaw);
        toucan.perchLastCarrierYaw = carrierYaw;
        if (dt > 1.0e-4f) stepPerchPhysics(toucan, carrier, yawDelta / dt, dt, ageInTicks);

        float stride = 0f;
        if (carrier != null && carrier.onGround() && !carrier.isPassenger()) {
            stride = Math.min(carrier.walkAnimation.speed(pt), 1f) * Mth.cos(carrier.walkAnimation.position(pt) * PERCH_STRIDE_RATE);
        }

        float squash = (toucan.perchSquash + PERCH_STRIDE_SQUASH * stride) * weight;
        float air = Mth.clamp(toucan.perchPitch / PERCH_PITCH_MAX, 0f, 1f) * weight;
        float pitch = toucan.perchPitch * Mth.DEG_TO_RAD * weight;
        float roll = toucan.perchRoll * Mth.DEG_TO_RAD * weight;
        float swing = toucan.perchTailSwing * Mth.DEG_TO_RAD * weight;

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

    private void stepPerchPhysics(T toucan, Player carrier, float turnRate, float dt, float ageInTicks) {
        toucan.perchTurnRate += (turnRate - toucan.perchTurnRate) * Math.min(1f, dt * PERCH_TURN_SMOOTHING);
        float smoothed = toucan.perchTurnRate;

        float shaped = (float) Math.pow(Mth.clamp(Math.abs(smoothed) / PERCH_ROLL_REFERENCE, 0f, 1f), PERCH_ROLL_SHARPNESS);
        float rollTarget = -Math.signum(smoothed) * shaped * PERCH_ROLL_MAX;
        float response = Math.abs(rollTarget) > Math.abs(toucan.perchRoll) ? PERCH_ROLL_RISE : PERCH_ROLL_FALL;
        toucan.perchRoll += (rollTarget - toucan.perchRoll) * Math.min(1f, response * dt);

        float swingTarget = Mth.clamp(-smoothed * PERCH_TAIL_GAIN, -PERCH_TAIL_MAX, PERCH_TAIL_MAX);
        toucan.perchTailSwingVelocity += (swingTarget - toucan.perchTailSwing) * PERCH_TAIL_STIFFNESS * dt;
        toucan.perchTailSwingVelocity *= (float) Math.pow(PERCH_TAIL_DAMPING, dt);
        toucan.perchTailSwing += toucan.perchTailSwingVelocity * dt;

        boolean supported = toucan.isLifting() || toucan.isCarrierGliding();
        boolean airborne = carrier != null && !carrier.onGround() && !carrier.isPassenger() && !carrier.isInWater();
        double verticalSpeed = carrier == null ? 0 : carrier.getDeltaMovement().y;
        float pitchTarget = airborne && !supported ? Mth.clamp((float) Math.abs(verticalSpeed) * PERCH_PITCH_GAIN, 0f, PERCH_PITCH_MAX) : 0f;
        toucan.perchPitchVelocity += (pitchTarget - toucan.perchPitch) * PERCH_PITCH_STIFFNESS * dt;
        toucan.perchPitchVelocity *= (float) Math.pow(PERCH_PITCH_DAMPING, dt);
        toucan.perchPitch += toucan.perchPitchVelocity * dt;

        if (toucan.perchWasAirborne && !airborne) {
            float impact = Mth.clamp(Math.abs(toucan.perchLastVerticalSpeed) / PERCH_IMPACT_REFERENCE, 0f, 1f);
            toucan.perchSquashVelocity += PERCH_SQUASH_IMPULSE * impact;
            if (Math.abs(toucan.perchLastVerticalSpeed) > PERCH_FLAP_FALL_SPEED) perchFlapStartAge = ageInTicks;
        }
        if (!toucan.perchWasAirborne && airborne && verticalSpeed > PERCH_LEAP_SPEED) toucan.perchSquashVelocity -= PERCH_LEAP_IMPULSE;
        if (airborne && !supported && verticalSpeed < -PERCH_FLAP_FALL_SPEED && ageInTicks - perchFlapStartAge > 20f) perchFlapStartAge = ageInTicks;
        toucan.perchWasAirborne = airborne;
        if (airborne) toucan.perchLastVerticalSpeed = (float) verticalSpeed;

        boolean lifting = toucan.isLifting();
        if (lifting && !toucan.perchWasLifting) toucan.perchSquashVelocity += PERCH_LIFT_IMPULSE;
        toucan.perchWasLifting = lifting;

        toucan.perchSquashVelocity -= toucan.perchSquash * PERCH_SQUASH_STIFFNESS * dt;
        toucan.perchSquashVelocity *= (float) Math.pow(PERCH_SQUASH_DAMPING, dt);
        toucan.perchSquash = Mth.clamp(toucan.perchSquash + toucan.perchSquashVelocity * dt, PERCH_STRETCH_LIMIT, 1f);
    }

    private void animateFlight(T toucan, float pt, long time, float air) {
        float soar = smoothStep(toucan.soarBlend(pt));
        float flap = air * (1f - soar);
        if (flap > 0.001f) {
            long ms = (long) (toucan.flapPhase(pt) * ToucanAnimations.FLY.lengthInSeconds() * 1000f);
            KeyframeAnimations.animate(this, ToucanAnimations.FLY, ms, flap, ANIM_VECTOR);
        }
        if (air * soar > 0.001f) KeyframeAnimations.animate(this, ToucanAnimations.FLY_GLIDE, time, air * soar, ANIM_VECTOR);

        float hover = smoothStep(toucan.hoverBlend(pt)) * flap;
        if (hover > 0.001f) {
            this.ALL.xRot -= 18f * hover * Mth.DEG_TO_RAD;
            this.head.xRot += 14f * hover * Mth.DEG_TO_RAD;
            this.tail.xRot += 24f * hover * Mth.DEG_TO_RAD;
        }
        float climb = toucan.climbBlend(pt) * flap;
        if (climb > 0.001f) {
            this.ALL.xRot -= 12f * climb * Mth.DEG_TO_RAD;
            this.tail.xRot += 16f * climb * Mth.DEG_TO_RAD;
        }
    }

    private static float oneShotWeight(AnimationDefinition animation, float seconds) {
        return repeatedWeight(seconds, animation.lengthInSeconds());
    }

    private static float repeatedWeight(float seconds, float totalSeconds) {
        if (seconds < 0f) return 0f;
        float ms = seconds * 1000f;
        float total = totalSeconds * 1000f;
        if (ms >= total) return 0f;
        return smoothStep(Math.min(ms / ONE_SHOT_FADE_MS, (total - ms) / ONE_SHOT_FADE_MS));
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

    private void animateGesture(AnimationState state, AnimationDefinition animation, float ageInTicks, float weight) {
        if (!state.isStarted()) return;
        state.updateTime(ageInTicks, 1f);
        long ms = state.getAccumulatedTime();
        long length = (long) (animation.lengthInSeconds() * 1000f);
        if (ms >= length) return;
        float in = Mth.clamp(ms / GESTURE_FADE_MS, 0f, 1f);
        float out = Mth.clamp((length - ms) / GESTURE_FADE_MS, 0f, 1f);
        KeyframeAnimations.animate(this, animation, ms, weight * smoothStep(Math.min(in, out)), ANIM_VECTOR);
    }

    private float animateLocomotion(T toucan, float limbSwing, float limbSwingAmount, float pt, float stance) {
        float run = smoothStep(toucan.runBlend(pt));
        float moving = Mth.lerp(run, Math.min(limbSwingAmount * WALK_WEIGHT_FACTOR, 1f), Math.min(limbSwingAmount * RUN_WEIGHT_FACTOR, 1f));
        float walkWeight = moving * (1f - run) * stance;
        float runWeight = moving * run * stance;

        if (walkWeight > 0.001f) {
            KeyframeAnimations.animate(this, ToucanAnimations.MOVE_WALK, (long) (limbSwing * 50f * WALK_ANIM_SPEED), walkWeight, ANIM_VECTOR);
        }
        if (runWeight > 0.001f) {
            KeyframeAnimations.animate(this, ToucanAnimations.MOVE_RUN, (long) (limbSwing * 50f * RUN_ANIM_SPEED), runWeight, ANIM_VECTOR);
        }

        if (run >= 0.5f && runWeight > STEP_WEIGHT_MIN) {
            if (walkAnimCrossed(ToucanAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, 0L)) toucan.onLeftFootDown();
            if (walkAnimCrossed(ToucanAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, 208L)) toucan.onRightFootDown();
        } else if (run < 0.5f && walkWeight > STEP_WEIGHT_MIN) {
            if (walkAnimCrossed(ToucanAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, 0L)) toucan.onLeftFootDown();
            if (walkAnimCrossed(ToucanAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, 333L)) toucan.onRightFootDown();
        }
        return moving;
    }

    private static float smoothStep(float t) {
        float u = Mth.clamp(t, 0f, 1f);
        return u * u * (3f - 2f * u);
    }

    private void captureBodyState(ToucanEntity toucan) {
        if (!toucan.level().isClientSide()) return;
        toucan.setBodyZRot((float) Math.toDegrees(this.ALL2.zRot + this.ALL.zRot + this.body.zRot));
        toucan.setBodyXRot((float) -Math.toDegrees(this.ALL2.xRot + this.ALL.xRot + this.body.xRot));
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
        netHeadYaw = Mth.clamp(netHeadYaw, -60.0F, 60.0F);
        headPitch = Mth.clamp(headPitch, -35.0F, 35.0F);
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }
}
