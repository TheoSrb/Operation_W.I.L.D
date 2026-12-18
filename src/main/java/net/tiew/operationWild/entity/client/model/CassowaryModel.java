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
import net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity;
import net.tiew.operationWild.entity.client.animation.CassowaryAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;

public class CassowaryModel<T extends CassowaryEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "cassowary_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/tiger/tiger_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float REST_POSE_Y_SUM = 6f;
    private static final float WALK_ANIM_SPEED = 4.2f;
    private static final float RUN_ANIM_SPEED = 1.15f;
    private static final float WALK_WEIGHT_FACTOR = 4.0f;
    private static final float RUN_WEIGHT_FACTOR = 1.25f;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(CassowaryAnimations.SEDATED_FALL, CassowaryAnimations.SEDATED_REST, CassowaryAnimations.SEDATED_WAKE);

    private float prevLimbSwing = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart neck;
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

    public CassowaryModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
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

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 10.0F, 1.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -5.0F, -8.0F, 10.0F, 10.0F, 15.0F, new CubeDeformation(0.0F))
                .texOffs(20, 28).addBox(5.5F, 3.0F, -6.0F, 0.0F, 5.0F, 13.0F, new CubeDeformation(0.01F))
                .texOffs(20, 28).mirror().addBox(-5.5F, 3.0F, -6.0F, 0.0F, 5.0F, 13.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(76, 77).addBox(-3.0F, -7.0F, -5.0F, 6.0F, 2.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(0, 60).addBox(-5.0F, -5.0F, -8.0F, 10.0F, 10.0F, 15.0F, new CubeDeformation(0.5F))
                .texOffs(51, 60).addBox(6.25F, -6.0F, -6.0F, 1.0F, 12.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(51, 60).mirror().addBox(-7.25F, -6.0F, -6.0F, 1.0F, 12.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, -4.0F, 0.0F));

        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(60, 0).addBox(-2.0F, -8.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(116, 0).addBox(-1.0F, -8.0F, -3.0F, 2.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.0F, -8.0F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(78, 0).addBox(-2.0F, -3.5F, -3.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(100, 0).addBox(-1.0F, -1.5F, -6.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(99, 60).addBox(-2.0F, -3.5F, -3.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.25F))
                .texOffs(120, 60).addBox(-1.0F, -1.5F, -4.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.3F))
                .texOffs(120, 64).addBox(2.3F, -1.5F, -4.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.01F))
                .texOffs(120, 64).mirror().addBox(-2.3F, -1.5F, -4.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(76, 60).addBox(2.45F, -1.5F, -3.5F, 0.0F, 5.0F, 11.0F, new CubeDeformation(0.01F))
                .texOffs(76, 60).mirror().addBox(-2.45F, -1.5F, -3.5F, 0.0F, 5.0F, 11.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, -8.5F, 0.0F));

        head.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(107, 71).addBox(-1.0F, -5.0F, -2.5F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.3F))
                .texOffs(100, 8).addBox(-1.0F, -8.0F, -2.5F, 2.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, -0.5F, -0.2618F, 0.0F, 0.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(116, 6).addBox(0.0F, -1.0F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)), PartPose.offset(2.0F, -2.5F, 0.5F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(116, 6).mirror().addBox(0.0F, -1.0F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-2.0F, -2.5F, 0.5F));

        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 28).addBox(0.0F, 0.0F, 0.0F, 1.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, -2.0F, -5.0F));

        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 28).mirror().addBox(-1.0F, 0.0F, 0.0F, 1.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-5.0F, -2.0F, -5.0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(50, 28).addBox(-5.0F, 2.0F, 0.5F, 10.0F, 7.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 7.0F));

        addFlagParts(body);

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 14.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(16, 50).addBox(-2.5F, 14.0F, -6.0F, 5.0F, 0.0F, 7.0F, new CubeDeformation(0.01F)), PartPose.offset(3.0F, 0.0F, 0.0F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 44).mirror().addBox(-0.5F, 0.0F, -0.5F, 1.0F, 14.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(16, 50).mirror().addBox(-2.5F, 14.0F, -6.0F, 5.0F, 0.0F, 7.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-3.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    public static void addFlagParts(PartDefinition body) {
        PartDefinition mainFlag = body.addOrReplaceChild("mainFlag", CubeListBuilder.create().texOffs(15, 1).addBox(-0.5F, -18.75F, -0.5F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -18.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -6.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(7, 15).addBox(-1.0F, -3.725F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(7, 15).addBox(-1.0F, 0.275F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(0, 8).addBox(-1.0F, -2.725F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F))
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(3.5F, -5.3F, 5.5F));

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
            case 1 -> CassowaryAnimations.ATTACK_STRIKE;
            case 2 -> CassowaryAnimations.ATTACK_STRIKE_2;
            case 3 -> CassowaryAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return switch (index) {
            case 2 -> 1.1f;
            case 3 -> 1.2f;
            default -> 1.0f;
        };
    }

    @Override
    public void setupAnim(T cassowary, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.prevLimbSwing = OWStepTracker.begin(cassowary, limbSwing, ageInTicks);
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(cassowary, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(cassowary, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, cassowary, SEDATION, ageInTicks);
        this.head.xRot += cassowary.getSedatedHeadNod(ageInTicks) * sedation;

        if (cassowary.isBaby()) {
            float maturationPercent = (float) cassowary.getMaturationPercentage() / 100f;
            float headScale = 1.6f - (1.6f - 1.0f) * maturationPercent;

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        OWStepTracker.end(cassowary, limbSwing);

        captureBodyState(cassowary);
    }

    private void setupAwakeAnim(T cassowary, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (cassowary.napInState.isStarted()) {
            this.animate(cassowary.napInState, CassowaryAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (cassowary.napOutState.isStarted()) {
            this.animate(cassowary.napOutState, CassowaryAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (cassowary.isRestPosed()) {
            this.animate(cassowary.restAnimationState, CassowaryAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);

        animateCombos(cassowary, ageInTicks);

        if (cassowary.transitionSitIdle.isStarted()) {
            this.animate(cassowary.transitionSitIdle, CassowaryAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (cassowary.transitionIdleSit.isStarted()) {
            this.animate(cassowary.transitionIdleSit, CassowaryAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (cassowary.isSitting()) {
            this.animate(cassowary.sittingAnimationState, CassowaryAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float jump = cassowary.getJumpBlend(ageInTicks - cassowary.tickCount);
        float swim = swimWeight(cassowary, ageInTicks);
        float land = (1f - swim) * (1f - jump);
        this.animateWeighted(cassowary.idleAnimationState, CassowaryAnimations.MISC_IDLE, ageInTicks, 1.0f, land);
        this.animateWeighted(cassowary.idleGestureAnimationState, CassowaryAnimations.MISC_IDLE_2, ageInTicks, 1.0f, land);
        this.animateWeighted(cassowary.boomAnimationState, CassowaryAnimations.MISC_BOOM, ageInTicks, 1.0f, land);

        if (cassowary.isRunning() || cassowary.getState() == 2) {
            this.animateWalkWeighted(CassowaryAnimations.MOVE_RUN, limbSwing, limbSwingAmount, RUN_ANIM_SPEED, RUN_WEIGHT_FACTOR, land);

            if (land > 0.5f && walkAnimCrossed(CassowaryAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, 5L)) cassowary.onLeftFootDown();
            if (land > 0.5f && walkAnimCrossed(CassowaryAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, 250L)) cassowary.onRightFootDown();
        } else {
            this.animateWalkWeighted(CassowaryAnimations.MOVE_WALK, limbSwing, limbSwingAmount, WALK_ANIM_SPEED, WALK_WEIGHT_FACTOR, land);

            if (land > 0.5f && walkAnimCrossed(CassowaryAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, 5L)) cassowary.onLeftFootDown();
            if (land > 0.5f && walkAnimCrossed(CassowaryAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, 500L)) cassowary.onRightFootDown();
        }

        animateSwim(cassowary, CassowaryAnimations.SWIM, ageInTicks, swim);
        this.animateWeighted(cassowary.jumpAnimationState, CassowaryAnimations.MOVE_JUMP, ageInTicks, 1.0f, jump);
    }

    private void captureBodyState(CassowaryEntity cassowary) {
        if (!cassowary.level().isClientSide()) return;
        cassowary.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        cassowary.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));
        float ySum = this.ALL2.y + this.ALL.y + this.body.y;
        cassowary.bodyAnimY = ySum - (REST_POSE_Y_SUM * cassowary.getScale());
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
        pNetHeadYaw = Mth.clamp(pNetHeadYaw, -40.0F, 40.0F);
        pHeadPitch = Mth.clamp(pHeadPitch, -30.0F, 30.0F);

        this.neck.yRot = pNetHeadYaw * 0.4f * Mth.DEG_TO_RAD;
        this.head.yRot = pNetHeadYaw * 0.6f * Mth.DEG_TO_RAD;
        this.head.xRot = pHeadPitch * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }

    public void copyPoseFrom(CassowaryModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.neck.copyFrom(src.neck);
        this.head.copyFrom(src.head);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.left_wing.copyFrom(src.left_wing);
        this.right_wing.copyFrom(src.right_wing);
        this.tail.copyFrom(src.tail);
        this.left_leg.copyFrom(src.left_leg);
        this.right_leg.copyFrom(src.right_leg);
    }
}
