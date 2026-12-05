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
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.WalrusEntity;
import net.tiew.operationWild.entity.client.animation.WalrusAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;

public class WalrusModel<T extends WalrusEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "walrus_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/elephant/elephant_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float WALK_ANIM_SPEED = 2.8f;
    private static final float RUN_ANIM_SPEED = 1.15f;
    private static final float WALK_WEIGHT_FACTOR = 4.0f;
    private static final float RUN_WEIGHT_FACTOR = 1.6f;
    private static final long WALK_STEP_LEFT_MS = 30L;
    private static final long WALK_STEP_RIGHT_MS = 667L;
    private static final long RUN_STEP_MS = 83L;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(WalrusAnimations.SEDATED_FALL, WalrusAnimations.SEDATED_REST, WalrusAnimations.SEDATED_WAKE);

    public float externalBankRoll = 0f;
    public float externalSwimPitch = 0f;

    private float prevLimbSwing = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart body_2;
    private final ModelPart head;
    private final ModelPart left_tusk;
    private final ModelPart right_tusk;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart left_arm;
    private final ModelPart right_arm;
    private final ModelPart left_leg;
    private final ModelPart right_leg;
    private final ModelPart mainFlag;
    private final ModelPart flag;

    public WalrusModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.tail = this.body.getChild("tail");
        this.body_2 = this.body.getChild("body_2");
        this.head = this.body_2.getChild("head");
        this.left_tusk = this.head.getChild("left_tusk");
        this.right_tusk = this.head.getChild("right_tusk");
        this.left_eyeBall = this.head.getChild("left_eyeBall");
        this.right_eyeBall = this.head.getChild("right_eyeBall");
        this.left_arm = this.ALL.getChild("left_arm");
        this.right_arm = this.ALL.getChild("right_arm");
        this.left_leg = this.ALL.getChild("left_leg");
        this.right_leg = this.ALL.getChild("right_leg");
        this.mainFlag = this.body_2.hasChild("mainFlag") ? this.body_2.getChild("mainFlag") : null;
        this.flag = this.mainFlag != null ? this.mainFlag.getChild("flag") : null;

        if (this.mainFlag != null) this.mainFlag.visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 42).addBox(-9.0F, -4.0F, 6.0F, 18.0F, 16.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(66, 42).addBox(-6.0F, -3.0F, 0.0F, 12.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 6.0F, 19.0F));

        PartDefinition body_2 = body.addOrReplaceChild("body_2", CubeListBuilder.create().texOffs(0, 0).addBox(-11.0F, -12.0F, -11.0F, 22.0F, 24.0F, 17.0F, new CubeDeformation(0.0F))
                .texOffs(183, 0).addBox(-6.0F, -14.0F, -5.0F, 12.0F, 2.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(121, 0).addBox(-11.0F, -12.0F, -11.0F, 22.0F, 24.0F, 17.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head = body_2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 74).addBox(-7.0F, -9.0F, -11.0F, 14.0F, 13.0F, 13.0F, new CubeDeformation(0.0F))
                .texOffs(132, 83).addBox(6.0F, -4.0F, -16.0F, 7.0F, 11.0F, 0.0F, new CubeDeformation(0.01F))
                .texOffs(132, 83).mirror().addBox(-13.0F, -4.0F, -16.0F, 7.0F, 11.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(103, 68).addBox(-6.0F, -1.0F, -17.0F, 12.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(101, 89).addBox(-4.0F, -4.0F, -18.0F, 8.0F, 4.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(187, 36).addBox(-7.0F, -9.0F, -11.0F, 14.0F, 13.0F, 13.0F, new CubeDeformation(0.25F))
                .texOffs(147, 51).addBox(-6.0F, -1.0F, -17.0F, 12.0F, 6.0F, 6.0F, new CubeDeformation(0.25F))
                .texOffs(218, 0).addBox(-8.0F, 4.0F, -14.0F, 16.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(0, 0).addBox(8.1F, 3.0F, -15.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(0, 0).mirror().addBox(-8.1F, 3.0F, -15.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(200, 0).addBox(8.3F, -8.0F, -14.0F, 0.0F, 14.0F, 21.0F, new CubeDeformation(0.01F))
                .texOffs(200, 0).mirror().addBox(-8.3F, -8.0F, -14.0F, 0.0F, 14.0F, 21.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, -10.0F, -8.0F));

        head.addOrReplaceChild("left_tusk", CubeListBuilder.create().texOffs(110, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 15.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(7, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.3F)), PartPose.offset(3.5F, 6.0F, -14.0F));

        head.addOrReplaceChild("right_tusk", CubeListBuilder.create().texOffs(110, 0).mirror().addBox(-1.0F, -1.0F, -1.0F, 2.0F, 15.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(7, 0).mirror().addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.3F)).mirror(false), PartPose.offset(-3.5F, 6.0F, -14.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(132, 0).addBox(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)), PartPose.offset(4.0F, -5.5F, -11.0F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(132, 0).mirror().addBox(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-4.0F, -5.5F, -11.0F));

        ALL.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(84, 0).addBox(-2.0F, 0.0F, -3.5F, 4.0F, 9.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(84, 20).addBox(2.0F, 7.0F, -5.5F, 8.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(13.0F, 3.0F, -5.5F));

        ALL.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(84, 0).mirror().addBox(-2.0F, 0.0F, -3.5F, 4.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(84, 20).mirror().addBox(-10.0F, 7.0F, -5.5F, 8.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-13.0F, 3.0F, -5.5F));

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(110, 42).addBox(-4.5F, -0.025F, 0.0F, 9.0F, 2.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(6.5F, 10.0F, 25.0F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(110, 42).mirror().addBox(-4.5F, -0.025F, 0.0F, 9.0F, 2.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-6.5F, 10.0F, 25.0F));

        addFlagParts(body_2);

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    public static void addFlagParts(PartDefinition chest) {
        PartDefinition mainFlag = chest.addOrReplaceChild("mainFlag", CubeListBuilder.create().texOffs(15, 1).addBox(-0.5F, -18.75F, -0.5F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -18.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -6.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(7, 15).addBox(-1.0F, -3.725F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(7, 15).addBox(-1.0F, 0.275F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(0, 8).addBox(-1.0F, -2.725F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F))
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(7.0F, -12.3F, 3.0F));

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
        this.body_2.translateAndRotate(poseStack);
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
        this.body_2.translateAndRotate(poseStack);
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
            case 1 -> WalrusAnimations.ATTACK_STRIKE;
            case 2 -> WalrusAnimations.ATTACK_STRIKE_2;
            case 3 -> WalrusAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    public void setupAnim(T walrus, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.prevLimbSwing = OWStepTracker.begin(walrus, limbSwing, ageInTicks);
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(walrus, SEDATION, ageInTicks);
        if (sedation < 1f) {
            this.setupAwakeAnim(walrus, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            applyLean(walrus, ageInTicks, 1f - sedation);
            applyJiggle(walrus, ageInTicks);
        }

        OWSedationAnimator.apply(this, walrus, SEDATION, ageInTicks);
        this.head.xRot += walrus.getSedatedHeadNod(ageInTicks) * sedation;

        if (walrus.isBaby()) {
            float maturationPercent = (float) walrus.getMaturationPercentage() / 100f;
            float headScale = 1.5f - (1.5f - 1.0f) * maturationPercent;

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        OWStepTracker.end(walrus, limbSwing);

        captureBodyState(walrus);
    }

    private void setupAwakeAnim(T walrus, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (walrus.napInState.isStarted()) {
            this.animate(walrus.napInState, WalrusAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (walrus.napOutState.isStarted()) {
            this.animate(walrus.napOutState, WalrusAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (walrus.isRestPosed()) {
            this.animate(walrus.restAnimationState, WalrusAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        float pt = Mth.clamp(ageInTicks - walrus.tickCount, 0f, 1f);
        float hold = walrus.holdBlend(pt);
        boolean gesture = walrus.tuskWallAnimationState.isStarted() || walrus.blubberReleaseAnimationState.isStarted();
        float gaze = gesture ? 0f : 1f - 0.7f * hold;
        this.applyHeadRotation(netHeadYaw * gaze, headPitch * gaze);

        animateCombos(walrus, ageInTicks);

        if (walrus.transitionSitIdle.isStarted()) {
            this.animate(walrus.transitionSitIdle, WalrusAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (walrus.transitionIdleSit.isStarted()) {
            this.animate(walrus.transitionIdleSit, WalrusAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (walrus.isSitting()) {
            this.animate(walrus.sittingAnimationState, WalrusAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float swim = swimWeight(walrus, ageInTicks);
        float land = 1f - swim;
        float moving = Math.min(limbSwingAmount * WALK_WEIGHT_FACTOR, 1.0f);
        float still = 1f - moving;
        float run = walrus.runBlend(pt);

        this.animateWeighted(walrus.idleAnimationState, WalrusAnimations.MISC_IDLE, ageInTicks, 1.0f, land * still);
        this.animateWeighted(walrus.bellowAnimationState, WalrusAnimations.MISC_BELLOW, ageInTicks, 1.0f, land * still);
        this.animateWeighted(walrus.scratchAnimationState, WalrusAnimations.MISC_SCRATCH, ageInTicks, 1.0f, land * still);
        this.animateWeighted(walrus.stretchAnimationState, WalrusAnimations.MISC_STRETCH, ageInTicks, 1.0f, land * still);
        this.animateWeighted(walrus.clapAnimationState, WalrusAnimations.MISC_CLAP, ageInTicks, 1.0f, land * still);

        this.animateWalkWeighted(WalrusAnimations.MOVE_WALK, limbSwing, limbSwingAmount, WALK_ANIM_SPEED, WALK_WEIGHT_FACTOR, land * (1f - run));
        this.animateWalkWeighted(WalrusAnimations.MOVE_RUN, limbSwing, limbSwingAmount, RUN_ANIM_SPEED, RUN_WEIGHT_FACTOR, land * run);
        if (land > 0.5f) playFootsteps(walrus, limbSwing, run);

        animateSwim(walrus, WalrusAnimations.SWIM, ageInTicks, swim);

        this.animateWeighted(walrus.blubberHoldAnimationState, WalrusAnimations.BLUBBER_HOLD, ageInTicks, 1.0f, hold);
        this.animate(walrus.blubberBraceAnimationState, WalrusAnimations.BLUBBER_BRACE, ageInTicks, 1.0f);
        this.animate(walrus.blubberReleaseAnimationState, WalrusAnimations.BLUBBER_RELEASE, ageInTicks, 1.0f);
        this.animate(walrus.tuskWallAnimationState, WalrusAnimations.TUSK_WALL, ageInTicks, 1.0f);
    }

    private void playFootsteps(T walrus, float limbSwing, float run) {
        boolean running = run >= 0.5f;
        AnimationDefinition move = running ? WalrusAnimations.MOVE_RUN : WalrusAnimations.MOVE_WALK;
        float speed = running ? RUN_ANIM_SPEED : WALK_ANIM_SPEED;
        if (walkAnimCrossed(move, limbSwing, speed, running ? RUN_STEP_MS : WALK_STEP_LEFT_MS)) walrus.onLeftFootDown();
        if (!running && walkAnimCrossed(move, limbSwing, speed, WALK_STEP_RIGHT_MS)) walrus.onRightFootDown();
    }

    private void applyLean(T walrus, float ageInTicks, float weight) {
        float swim = swimWeight(walrus, ageInTicks);
        if (Math.abs(externalSwimPitch) > 0.01f) this.ALL2.xRot += externalSwimPitch * Mth.DEG_TO_RAD * weight;
        if (Math.abs(externalBankRoll) <= 0.01f) return;
        float bank = externalBankRoll * Mth.DEG_TO_RAD * weight;
        this.ALL2.zRot += bank * swim;
        this.body.zRot += bank * (1f - swim);
    }

    private void applyJiggle(T walrus, float ageInTicks) {
        float jiggle = walrus.jiggle(Mth.clamp(ageInTicks - walrus.tickCount, 0f, 1f));
        if (Math.abs(jiggle) < 0.001f) return;
        this.body_2.xScale += jiggle;
        this.body_2.yScale -= jiggle * 0.35f;
        this.body_2.zScale += jiggle * 0.8f;
        this.body.xScale += jiggle * 0.5f;
        this.body.zScale += jiggle * 0.2f;
        this.tail.xScale += jiggle * 0.4f;
        this.head.xScale -= jiggle * 0.6f;
        this.head.zScale -= jiggle * 0.5f;
    }

    public void translateToSkin(PoseStack poseStack, boolean chest) {
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        if (chest) this.body_2.translateAndRotate(poseStack);
    }

    private void captureBodyState(WalrusEntity walrus) {
        if (!walrus.level().isClientSide()) return;
        walrus.setBodyZRot((float) Math.toDegrees(this.ALL2.zRot + this.ALL.zRot + this.body.zRot + this.body_2.zRot));
        walrus.setBodyXRot((float) -Math.toDegrees(this.ALL2.xRot + this.ALL.xRot + this.body.xRot + this.body_2.xRot));

        PoseStack bones = new PoseStack();
        translateToSkin(bones, true);
        walrus.boneMatrix = new Matrix4f(bones.last().pose());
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

    public void copyPoseFrom(WalrusModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.tail.copyFrom(src.tail);
        this.body_2.copyFrom(src.body_2);
        this.head.copyFrom(src.head);
        this.left_tusk.copyFrom(src.left_tusk);
        this.right_tusk.copyFrom(src.right_tusk);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.left_arm.copyFrom(src.left_arm);
        this.right_arm.copyFrom(src.right_arm);
        this.left_leg.copyFrom(src.left_leg);
        this.right_leg.copyFrom(src.right_leg);
    }
}
