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
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity;
import net.tiew.operationWild.entity.client.animation.RhinocerosAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class RhinocerosModel<T extends RhinocerosEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "rhinoceros_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/elephant/elephant_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float WALK_ANIM_SPEED = 3.4f;
    private static final float RUN_ANIM_SPEED = 1.1f;
    private static final float WALK_WEIGHT_FACTOR = 4.0f;
    private static final float RUN_WEIGHT_FACTOR = 1.25f;
    private static final float CHARGE_RUN_MIN_SPEED = 0.7f;
    private static final float CHARGE_RUN_SPEED_GAIN = 0.5f;
    private static final long WALK_STEP_LEFT_MS = 417L;
    private static final long WALK_STEP_RIGHT_MS = 1250L;
    private static final long RUN_STEP_LEFT_MS = 500L;
    private static final long RUN_STEP_RIGHT_MS = 417L;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(RhinocerosAnimations.SEDATED_FALL, RhinocerosAnimations.SEDATED_REST, RhinocerosAnimations.SEDATED_WAKE);
    private static final Vector3f ANIM_VECTOR = new Vector3f();

    public float externalBankRoll = 0f;

    private float prevLimbSwing = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart head;
    private final ModelPart left_ear;
    private final ModelPart right_ear;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart left_arm;
    private final ModelPart right_arm;
    private final ModelPart left_leg;
    private final ModelPart right_leg;
    private final ModelPart mainFlag;
    private final ModelPart flag;

    public RhinocerosModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.tail = this.body.getChild("tail");
        this.head = this.body.getChild("head");
        this.left_ear = this.head.getChild("left_ear");
        this.right_ear = this.head.getChild("right_ear");
        this.left_eyeBall = this.head.getChild("left_eyeBall");
        this.right_eyeBall = this.head.getChild("right_eyeBall");
        this.left_arm = this.ALL.getChild("left_arm");
        this.right_arm = this.ALL.getChild("right_arm");
        this.left_leg = this.ALL.getChild("left_leg");
        this.right_leg = this.ALL.getChild("right_leg");
        this.mainFlag = this.body.hasChild("mainFlag") ? this.body.getChild("mainFlag") : null;
        this.flag = this.mainFlag != null ? this.mainFlag.getChild("flag") : null;

        if (this.mainFlag != null) this.mainFlag.visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 1.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(60, 76).addBox(-8.0F, -8.0F, -20.0F, 16.0F, 15.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-11.0F, -9.0F, 1.0F, 22.0F, 20.0F, 17.0F, new CubeDeformation(0.0F))
                .texOffs(0, 100).addBox(-12.0F, -14.0F, -17.0F, 24.0F, 25.0F, 18.0F, new CubeDeformation(0.0F))
                .texOffs(0, 168).addBox(-7.0F, -17.0F, -14.0F, 14.0F, 3.0F, 13.0F, new CubeDeformation(0.0F))
                .texOffs(0, 186).addBox(-12.0F, -14.0F, -17.0F, 24.0F, 25.0F, 18.0F, new CubeDeformation(0.5F))
                .texOffs(90, 186).addBox(12.75F, -7.0F, -14.0F, 1.0F, 12.0F, 22.0F, new CubeDeformation(0.0F))
                .texOffs(90, 186).mirror().addBox(-13.75F, -7.0F, -14.0F, 1.0F, 12.0F, 22.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, -1.0F, 0.0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(150, 14).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(156, 14).addBox(-1.5F, 8.0F, 0.5F, 3.0F, 6.0F, 0.0F, new CubeDeformation(0.01F))
                .texOffs(164, 14).addBox(0.0F, 8.0F, -1.0F, 0.0F, 6.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -7.0F, 18.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 56).addBox(-6.0F, -3.0F, -12.0F, 12.0F, 14.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(0, 146).addBox(-5.0F, 3.0F, -22.0F, 10.0F, 9.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(176, 0).addBox(-2.0F, -7.0F, -21.4F, 4.0F, 10.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(176, 16).addBox(-1.5F, -1.0F, -15.4F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(140, 186).addBox(-6.0F, -3.0F, -12.0F, 12.0F, 14.0F, 14.0F, new CubeDeformation(0.25F))
                .texOffs(140, 216).addBox(-5.0F, 3.0F, -22.0F, 10.0F, 9.0F, 10.0F, new CubeDeformation(0.25F))
                .texOffs(60, 168).addBox(-7.0F, 9.0F, -15.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(90, 168).addBox(7.1F, 8.0F, -16.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(90, 168).mirror().addBox(-7.1F, 8.0F, -16.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(100, 168).addBox(-2.0F, 1.0F, -21.4F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.3F))
                .texOffs(196, 186).addBox(7.3F, -18.0F, -15.0F, 0.0F, 29.0F, 18.0F, new CubeDeformation(0.01F))
                .texOffs(196, 186).mirror().addBox(-7.3F, -18.0F, -15.0F, 0.0F, 29.0F, 18.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, -1.0F, -17.0F));

        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(100, 56).addBox(-0.5F, -5.0F, 0.0F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(4.5F, -3.0F, -6.0F));

        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(100, 56).mirror().addBox(-1.5F, -5.0F, 0.0F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-4.5F, -3.0F, -6.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(112, 56).addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)), PartPose.offset(6.0F, 3.5F, -8.5F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(112, 56).mirror().addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-6.0F, 3.5F, -8.5F));

        addFlagParts(body);

        ALL.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(116, 14).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(7.0F, 9.0F, -10.0F));

        ALL.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(116, 14).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-7.0F, 9.0F, -10.0F));

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(116, 14).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, 9.0F, 12.0F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(116, 14).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-6.0F, 9.0F, 12.0F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    public static void addFlagParts(PartDefinition body) {
        PartDefinition mainFlag = body.addOrReplaceChild("mainFlag", CubeListBuilder.create().texOffs(15, 1).addBox(-0.5F, -18.75F, -0.5F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -18.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -6.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(7, 15).addBox(-1.0F, -3.725F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(7, 15).addBox(-1.0F, 0.275F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(0, 8).addBox(-1.0F, -2.725F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F))
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, -11.3F, 10.0F));

        mainFlag.addOrReplaceChild("flag", CubeListBuilder.create().texOffs(0, 98).addBox(0.0F, -5.75F, 0.5F, 0.0F, 11.0F, 19.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -12.0F, 0.0F));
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
        return switch (index) {
            case 1 -> RhinocerosAnimations.ATTACK_STRIKE;
            case 2 -> RhinocerosAnimations.ATTACK_STRIKE_2;
            case 3 -> RhinocerosAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return switch (index) {
            case 2 -> 1.05f;
            default -> 1.0f;
        };
    }

    @Override
    public void setupAnim(T rhinoceros, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.prevLimbSwing = OWStepTracker.begin(rhinoceros, limbSwing, ageInTicks);
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(rhinoceros, SEDATION, ageInTicks);
        if (sedation < 1f) {
            this.setupAwakeAnim(rhinoceros, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (Math.abs(externalBankRoll) > 0.01f) this.body.zRot += externalBankRoll * Mth.DEG_TO_RAD * (1f - sedation);
        }

        OWSedationAnimator.apply(this, rhinoceros, SEDATION, ageInTicks);
        this.head.xRot += rhinoceros.getSedatedHeadNod(ageInTicks) * sedation;

        if (rhinoceros.isBaby()) {
            float maturationPercent = (float) rhinoceros.getMaturationPercentage() / 100f;
            float headScale = 1.5f - (1.5f - 1.0f) * maturationPercent;

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        OWStepTracker.end(rhinoceros, limbSwing);

        captureBodyState(rhinoceros);
    }

    private void setupAwakeAnim(T rhinoceros, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (rhinoceros.napInState.isStarted()) {
            this.animate(rhinoceros.napInState, RhinocerosAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (rhinoceros.napOutState.isStarted()) {
            this.animate(rhinoceros.napOutState, RhinocerosAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (rhinoceros.isRestPosed()) {
            this.animate(rhinoceros.restAnimationState, RhinocerosAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        float pt = Mth.clamp(ageInTicks - rhinoceros.tickCount, 0f, 1f);
        float paw = rhinoceros.pawBlend(pt);
        float run = rhinoceros.runBlend(pt);
        float stun = rhinoceros.stunBlend(pt);
        float charge = Mth.clamp(paw + run + stun, 0f, 1f);

        float gaze = rhinoceros.chargeImpactAnimationState.isStarted() || rhinoceros.thunderAnimationState.isStarted() ? 0f : 1f - charge;
        this.applyHeadRotation(netHeadYaw * gaze, headPitch * gaze);

        animateCombos(rhinoceros, ageInTicks);

        if (rhinoceros.transitionSitIdle.isStarted()) {
            this.animate(rhinoceros.transitionSitIdle, RhinocerosAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (rhinoceros.transitionIdleSit.isStarted()) {
            this.animate(rhinoceros.transitionIdleSit, RhinocerosAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (rhinoceros.isSitting()) {
            this.animate(rhinoceros.sittingAnimationState, RhinocerosAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float swim = swimWeight(rhinoceros, ageInTicks) * (1f - charge);
        float land = (1f - swim) * (1f - charge);
        this.animateWeighted(rhinoceros.idleAnimationState, RhinocerosAnimations.MISC_IDLE, ageInTicks, 1.0f, land);
        this.animateWeighted(rhinoceros.idleGestureAnimationState, RhinocerosAnimations.MISC_IDLE_2, ageInTicks, 1.0f, land);

        if (rhinoceros.isRunning() || rhinoceros.getState() == 2) {
            this.animateWalkWeighted(RhinocerosAnimations.MOVE_RUN, limbSwing, limbSwingAmount, RUN_ANIM_SPEED, RUN_WEIGHT_FACTOR, land);

            if (land > 0.5f && walkAnimCrossed(RhinocerosAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, RUN_STEP_LEFT_MS)) rhinoceros.onLeftFootDown();
            if (land > 0.5f && walkAnimCrossed(RhinocerosAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, RUN_STEP_RIGHT_MS)) rhinoceros.onRightFootDown();
        } else {
            this.animateWalkWeighted(RhinocerosAnimations.MOVE_WALK, limbSwing, limbSwingAmount, WALK_ANIM_SPEED, WALK_WEIGHT_FACTOR, land);

            if (land > 0.5f && walkAnimCrossed(RhinocerosAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, WALK_STEP_LEFT_MS)) rhinoceros.onLeftFootDown();
            if (land > 0.5f && walkAnimCrossed(RhinocerosAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, WALK_STEP_RIGHT_MS)) rhinoceros.onRightFootDown();
        }

        animateSwim(rhinoceros, RhinocerosAnimations.SWIM, ageInTicks, swim);

        if (paw > 0.001f) KeyframeAnimations.animate(this, RhinocerosAnimations.CHARGE_PAW, (long) (rhinoceros.pawSeconds(pt) * 1000f), paw, ANIM_VECTOR);
        this.animateWeighted(rhinoceros.chargeRunAnimationState, RhinocerosAnimations.CHARGE_RUN, ageInTicks,
                CHARGE_RUN_MIN_SPEED + CHARGE_RUN_SPEED_GAIN * rhinoceros.chargeSpeedRatio(), run);
        this.animateWeighted(rhinoceros.chargeStunAnimationState, RhinocerosAnimations.CHARGE_STUN, ageInTicks, 1.0f, stun);
        this.animate(rhinoceros.chargeImpactAnimationState, RhinocerosAnimations.CHARGE_IMPACT, ageInTicks, 1.0f);
        this.animate(rhinoceros.thunderAnimationState, RhinocerosAnimations.THUNDER, ageInTicks, 1.0f);
    }

    private void captureBodyState(RhinocerosEntity rhinoceros) {
        if (!rhinoceros.level().isClientSide()) return;
        rhinoceros.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        rhinoceros.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));

        PoseStack bones = new PoseStack();
        this.ALL2.translateAndRotate(bones);
        this.ALL.translateAndRotate(bones);
        this.body.translateAndRotate(bones);
        rhinoceros.boneMatrix = new Matrix4f(bones.last().pose());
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

    private void applyHeadRotation(float pNetHeadYaw, float pHeadPitch) {
        pNetHeadYaw = Mth.clamp(pNetHeadYaw, -30.0F, 30.0F);
        pHeadPitch = Mth.clamp(pHeadPitch, -25.0F, 25.0F);

        this.head.yRot = pNetHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = pHeadPitch * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }

    public void copyPoseFrom(RhinocerosModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.tail.copyFrom(src.tail);
        this.head.copyFrom(src.head);
        this.left_ear.copyFrom(src.left_ear);
        this.right_ear.copyFrom(src.right_ear);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.left_arm.copyFrom(src.left_arm);
        this.right_arm.copyFrom(src.right_arm);
        this.left_leg.copyFrom(src.left_leg);
        this.right_leg.copyFrom(src.right_leg);
    }
}
