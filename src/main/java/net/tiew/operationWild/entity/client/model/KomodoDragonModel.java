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
import net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.client.animation.KomodoDragonAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;

public class KomodoDragonModel<T extends KomodoDragonEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "komodo_dragon_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/elephant/elephant_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float REST_POSE_Y_SUM = 14f;
    private static final float WALK_ANIM_SPEED = 4.0f;
    private static final float RUN_ANIM_SPEED = 1.2f;
    private static final float WALK_WEIGHT_FACTOR = 4.0f;
    private static final float RUN_WEIGHT_FACTOR = 1.25f;
    private static final long BITE_SNAP_MS = 470L;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(KomodoDragonAnimations.SEDATED_FALL, KomodoDragonAnimations.SEDATED_REST, KomodoDragonAnimations.SEDATED_WAKE);

    private float prevLimbSwing = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart mouth_Up;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart mouth_Down;
    private final ModelPart tongue;
    private final ModelPart tail;
    private final ModelPart tail2;
    private final ModelPart mainFlag;
    private final ModelPart flag;
    private final ModelPart left_arm;
    private final ModelPart right_arm;
    private final ModelPart left_leg;
    private final ModelPart right_leg;

    public KomodoDragonModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.mouth_Up = this.head.getChild("mouth_Up");
        this.left_eyeBall = this.mouth_Up.getChild("left_eyeBall");
        this.right_eyeBall = this.mouth_Up.getChild("right_eyeBall");
        this.mouth_Down = this.head.getChild("mouth_Down");
        this.tongue = this.mouth_Down.getChild("tongue");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.mainFlag = this.body.hasChild("mainFlag") ? this.body.getChild("mainFlag") : null;
        this.flag = this.mainFlag != null ? this.mainFlag.getChild("flag") : null;
        this.left_arm = this.ALL.getChild("left_arm");
        this.right_arm = this.ALL.getChild("right_arm");
        this.left_leg = this.ALL.getChild("left_leg");
        this.right_leg = this.ALL.getChild("right_leg");

        if (this.mainFlag != null) this.mainFlag.visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.5F, -6.0F, -12.0F, 15.0F, 11.0F, 24.0F, new CubeDeformation(0.0F))
                .texOffs(192, 96).addBox(-5.0F, -8.0F, -11.0F, 10.0F, 2.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(192, 96).addBox(-5.0F, -8.0F, 2.0F, 10.0F, 2.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(0, 80).addBox(-7.5F, -6.0F, -12.0F, 15.0F, 11.0F, 24.0F, new CubeDeformation(0.5F))
                .texOffs(167, 80).addBox(8.25F, -11.0F, -5.0F, 1.0F, 12.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(167, 80).mirror().addBox(-9.25F, -11.0F, -5.0F, 1.0F, 12.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 38).addBox(-5.5F, -4.5F, -6.0F, 11.0F, 9.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(192, 80).addBox(-5.5F, -4.5F, -6.0F, 11.0F, 9.0F, 6.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, -0.5F, -12.0F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(227, 80).addBox(-6.5F, -1.0F, -9.0F, 13.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(227, 83).addBox(6.6F, -2.0F, -10.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(227, 83).mirror().addBox(-6.6F, -2.0F, -10.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(79, 80).addBox(6.8F, -11.0F, -9.0F, 0.0F, 12.0F, 20.0F, new CubeDeformation(0.01F))
                .texOffs(79, 80).mirror().addBox(-6.8F, -11.0F, -9.0F, 0.0F, 12.0F, 20.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 0.5F, -6.0F));

        PartDefinition mouth_Up = head.addOrReplaceChild("mouth_Up", CubeListBuilder.create().texOffs(36, 38).addBox(-4.5F, -4.0F, -14.0F, 9.0F, 4.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(120, 80).addBox(-4.5F, -4.0F, -14.0F, 9.0F, 4.0F, 14.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        mouth_Up.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(222, 38).addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)), PartPose.offset(4.5F, -3.5F, -4.5F));

        mouth_Up.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(222, 38).mirror().addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-4.5F, -3.5F, -4.5F));

        PartDefinition mouth_Down = head.addOrReplaceChild("mouth_Down", CubeListBuilder.create().texOffs(36, 58).addBox(-4.5F, 0.0F, -14.0F, 9.0F, 3.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        mouth_Down.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(0, 56).addBox(-1.5F, 0.0F, -10.0F, 3.0F, 0.0F, 10.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 1.0F, -3.0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(80, 0).addBox(-4.0F, -3.0F, 0.0F, 8.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 12.0F));

        tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(130, 0).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 18.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.0F, 16.0F));

        addFlagParts(body);

        ALL.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(106, 38).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(190, 38).addBox(-3.5F, 8.0F, -5.5F, 7.0F, 0.0F, 7.0F, new CubeDeformation(0.05F)), PartPose.offset(9.5F, 2.0F, -7.0F));

        ALL.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(106, 38).mirror().addBox(-2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(190, 38).mirror().addBox(-3.5F, 8.0F, -5.5F, 7.0F, 0.0F, 7.0F, new CubeDeformation(0.05F)).mirror(false), PartPose.offset(-9.5F, 2.0F, -7.0F));

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(146, 38).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(190, 48).addBox(-3.5F, 9.0F, -6.0F, 7.0F, 0.0F, 7.0F, new CubeDeformation(0.05F)), PartPose.offset(10.0F, 1.0F, 8.0F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(146, 38).mirror().addBox(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(190, 48).mirror().addBox(-3.5F, 9.0F, -6.0F, 7.0F, 0.0F, 7.0F, new CubeDeformation(0.05F)).mirror(false), PartPose.offset(-10.0F, 1.0F, 8.0F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    public static void addFlagParts(PartDefinition body) {
        PartDefinition mainFlag = body.addOrReplaceChild("mainFlag", CubeListBuilder.create().texOffs(15, 1).addBox(-0.5F, -18.75F, -0.5F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -18.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -6.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(7, 15).addBox(-1.0F, -3.725F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(7, 15).addBox(-1.0F, 0.275F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(0, 8).addBox(-1.0F, -2.725F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F))
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, -8.3F, 8.0F));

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
            case 1 -> KomodoDragonAnimations.ATTACK_STRIKE;
            case 2 -> KomodoDragonAnimations.ATTACK_STRIKE_2;
            case 3 -> KomodoDragonAnimations.ATTACK_STRIKE_3;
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
    public void setupAnim(T komodo, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.prevLimbSwing = OWStepTracker.begin(komodo, limbSwing, ageInTicks);
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(komodo, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(komodo, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, komodo, SEDATION, ageInTicks);
        this.head.xRot += komodo.getSedatedHeadNod(ageInTicks) * sedation;

        if (komodo.isBaby()) {
            float maturationPercent = (float) komodo.getMaturationPercentage() / 100f;
            float headScale = 1.6f - (1.6f - 1.0f) * maturationPercent;

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        OWStepTracker.end(komodo, limbSwing);

        captureBodyState(komodo);
    }

    private void setupAwakeAnim(T komodo, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (komodo.napInState.isStarted()) {
            this.animate(komodo.napInState, KomodoDragonAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (komodo.napOutState.isStarted()) {
            this.animate(komodo.napOutState, KomodoDragonAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (komodo.isRestPosed()) {
            this.animate(komodo.restAnimationState, KomodoDragonAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);
        this.applyGaze(komodo, ageInTicks);

        animateCombos(komodo, ageInTicks);
        trackBiteSnap(komodo);

        if (komodo.transitionSitIdle.isStarted()) {
            this.animate(komodo.transitionSitIdle, KomodoDragonAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (komodo.transitionIdleSit.isStarted()) {
            this.animate(komodo.transitionIdleSit, KomodoDragonAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (komodo.isSitting()) {
            this.animate(komodo.sittingAnimationState, KomodoDragonAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float swim = swimWeight(komodo, ageInTicks);
        float land = 1f - swim;
        this.animateWeighted(komodo.idleAnimationState, KomodoDragonAnimations.MISC_IDLE, ageInTicks, 1.0f, land);
        this.animateWeighted(komodo.idleGestureAnimationState, KomodoDragonAnimations.MISC_IDLE_2, ageInTicks, 1.0f, land);

        if (komodo.isRunning() || komodo.getState() == 2) {
            this.animateWalkWeighted(KomodoDragonAnimations.MOVE_RUN, limbSwing, limbSwingAmount, RUN_ANIM_SPEED, RUN_WEIGHT_FACTOR, land);

            if (land > 0.5f && walkAnimCrossed(KomodoDragonAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, 5L)) komodo.onLeftFootDown();
            if (land > 0.5f && walkAnimCrossed(KomodoDragonAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, 333L)) komodo.onRightFootDown();
        } else {
            this.animateWalkWeighted(KomodoDragonAnimations.MOVE_WALK, limbSwing, limbSwingAmount, WALK_ANIM_SPEED, WALK_WEIGHT_FACTOR, land);

            if (land > 0.5f && walkAnimCrossed(KomodoDragonAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, 5L)) komodo.onLeftFootDown();
            if (land > 0.5f && walkAnimCrossed(KomodoDragonAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, 625L)) komodo.onRightFootDown();
        }

        animateSwim(komodo, KomodoDragonAnimations.SWIM, ageInTicks, swim);

        this.animate(komodo.acidSpitAnimationState, KomodoDragonAnimations.ATTACK_ACID_SPIT, ageInTicks, 1.0f);
        this.animate(komodo.eruptionAnimationState, KomodoDragonAnimations.ULTIMATE_ERUPTION, ageInTicks, 1.0f);
    }

    private void applyGaze(T komodo, float ageInTicks) {
        float pt = Mth.clamp(ageInTicks - komodo.tickCount, 0f, 1f);
        float weight = komodo.gazeWeight(pt) * (komodo.isErupting() ? 0f : 1f);
        if (weight <= 0.001f) return;
        float yaw = komodo.gazeYaw(pt);
        float neckYaw = Mth.clamp(yaw * OWAttacksConstants.KomodoDragon.GAZE_NECK_SHARE,
                -OWAttacksConstants.KomodoDragon.GAZE_MAX_NECK_YAW, OWAttacksConstants.KomodoDragon.GAZE_MAX_NECK_YAW);
        float headYaw = Mth.clamp(yaw - neckYaw,
                -OWAttacksConstants.KomodoDragon.GAZE_MAX_HEAD_YAW, OWAttacksConstants.KomodoDragon.GAZE_MAX_HEAD_YAW);
        float headPitch = Mth.clamp(-komodo.gazePitch(pt),
                -OWAttacksConstants.KomodoDragon.GAZE_MAX_HEAD_PITCH, OWAttacksConstants.KomodoDragon.GAZE_MAX_HEAD_PITCH);
        this.neck.yRot = Mth.lerp(weight, this.neck.yRot, neckYaw * Mth.DEG_TO_RAD);
        this.head.yRot = Mth.lerp(weight, this.head.yRot, headYaw * Mth.DEG_TO_RAD);
        this.head.xRot = Mth.lerp(weight, this.head.xRot, headPitch * Mth.DEG_TO_RAD);
    }

    private void trackBiteSnap(KomodoDragonEntity komodo) {
        long biteMs = komodo.attack2Combo.isStarted() ? komodo.attack2Combo.getAccumulatedTime() : -1L;
        if (biteMs >= BITE_SNAP_MS && komodo.biteAnimMs >= 0L && komodo.biteAnimMs < BITE_SNAP_MS) komodo.onBiteSnap();
        komodo.biteAnimMs = biteMs;
    }

    private void captureBodyState(KomodoDragonEntity komodo) {
        if (!komodo.level().isClientSide()) return;
        komodo.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        komodo.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));
        float ySum = this.ALL2.y + this.ALL.y + this.body.y;
        komodo.bodyAnimY = ySum - (REST_POSE_Y_SUM * komodo.getScale());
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

    public void copyPoseFrom(KomodoDragonModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.neck.copyFrom(src.neck);
        this.head.copyFrom(src.head);
        this.mouth_Up.copyFrom(src.mouth_Up);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.mouth_Down.copyFrom(src.mouth_Down);
        this.tongue.copyFrom(src.tongue);
        this.tail.copyFrom(src.tail);
        this.tail2.copyFrom(src.tail2);
        this.left_arm.copyFrom(src.left_arm);
        this.right_arm.copyFrom(src.right_arm);
        this.left_leg.copyFrom(src.left_leg);
        this.right_leg.copyFrom(src.right_leg);
    }
}
