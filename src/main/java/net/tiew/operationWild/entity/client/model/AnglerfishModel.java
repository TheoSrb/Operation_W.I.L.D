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
import net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity;
import net.tiew.operationWild.entity.client.animation.AnglerfishAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class AnglerfishModel<T extends AnglerfishEntity> extends OWComboModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "anglerfish_default"), "main");

    private static final float COMBO_ANIMATION_SPEED = 1.0f;
    private static final float MOVING_WEIGHT_FACTOR = 3.0f;
    private static final float SWIM_LENGTH = 1333.3f;
    private static final float SWIM_FAST_LENGTH = 666.7f;
    private static final float HEAD_MAX_YAW = 16f;
    private static final float HEAD_MAX_PITCH = 12f;
    private static final float HEAD_FOLLOW = 0.45f;
    private static final int DRIFT_TIP = 1;
    private static final float DRIFT_FIN_SWEEP = 0.4f;
    private static final float DRIFT_LURE_LAG = 0.7f;
    private static final float DRIFT_WAVE_DAMP = 0.5f;
    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(AnglerfishAnimations.SEDATED_FALL, AnglerfishAnimations.SEDATED_REST, AnglerfishAnimations.SEDATED_WAKE);
    private static final OWSedationAnimationSet SEDATION_LAND = new OWSedationAnimationSet(AnglerfishAnimations.SEDATED_FALL_LAND, AnglerfishAnimations.SEDATED_REST_LAND, AnglerfishAnimations.SEDATED_WAKE_LAND);

    public float externalRiderPitch = 0f;
    public float externalBankRoll = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart tail2;
    private final ModelPart head;
    private final ModelPart mouth_Up;
    private final ModelPart lure;
    private final ModelPart lure2;
    private final ModelPart light;
    private final ModelPart left_Fin;
    private final ModelPart right_Fin;

    public AnglerfishModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.head = this.body.getChild("head");
        this.mouth_Up = this.head.getChild("mouth_Up");
        this.lure = this.mouth_Up.getChild("lure");
        this.lure2 = this.lure.getChild("lure2");
        this.light = this.lure2.getChild("light");
        this.left_Fin = this.body.getChild("left_Fin");
        this.right_Fin = this.body.getChild("right_Fin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 2.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 13.0F, 11.0F, new CubeDeformation(0.0F))
        .texOffs(50, 0).addBox(-5.0F, -5.0F, 4.0F, 10.0F, 9.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(80, 0).addBox(0.0F, -10.0F, 3.0F, 0.0F, 5.0F, 6.0F, new CubeDeformation(0.01F))
        .texOffs(80, 12).addBox(0.0F, 4.0F, 5.0F, 0.0F, 3.0F, 4.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(94, 0).addBox(-3.0F, -2.5F, 0.0F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.5F, 9.0F));

        tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(92, 20).addBox(0.0F, -5.5F, -1.0F, 0.0F, 11.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 3.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -7.0F));

        PartDefinition mouth_Up = head.addOrReplaceChild("mouth_Up", CubeListBuilder.create().texOffs(0, 26).addBox(-6.0F, -3.0F, -5.0F, 12.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(36, 26).addBox(-5.0F, 2.0F, -4.6F, 10.0F, 4.0F, 0.0F, new CubeDeformation(0.01F))
        .texOffs(36, 32).addBox(5.6F, 2.0F, -4.0F, 0.0F, 4.0F, 4.0F, new CubeDeformation(0.01F))
        .texOffs(36, 32).mirror().addBox(-5.6F, 2.0F, -4.0F, 0.0F, 4.0F, 4.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, -3.0F, 0.0F));

        PartDefinition left_eye = mouth_Up.addOrReplaceChild("left_eye", CubeListBuilder.create().texOffs(60, 26).addBox(-3.6F, -1.05F, -1.4F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, -2.0F, -4.0F));

        left_eye.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(100, 50).addBox(-2.0F, -1.05F, 0.0F, 4.0F, 2.0F, 0.0F, new CubeDeformation(0.03F))
        .texOffs(100, 53).addBox(2.0F, -1.05F, 0.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.03F)), PartPose.offset(-1.6F, 0.0F, -1.4F));

        PartDefinition right_eye = mouth_Up.addOrReplaceChild("right_eye", CubeListBuilder.create().texOffs(60, 26).mirror().addBox(-0.4F, -1.05F, -1.4F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-6.0F, -2.0F, -4.0F));

        right_eye.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(100, 50).mirror().addBox(-2.0F, -1.05F, 0.0F, 4.0F, 2.0F, 0.0F, new CubeDeformation(0.03F)).mirror(false)
        .texOffs(100, 53).mirror().addBox(-2.0F, -1.05F, 0.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.03F)).mirror(false), PartPose.offset(1.6F, 0.0F, -1.4F));

        PartDefinition lure = mouth_Up.addOrReplaceChild("lure", CubeListBuilder.create().texOffs(80, 20).addBox(-0.5F, -6.5F, -0.5F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.5F, -3.5F, 0.2793F, 0.0F, 0.0F));

        PartDefinition lure2 = lure.addOrReplaceChild("lure2", CubeListBuilder.create().texOffs(80, 30).addBox(-0.5F, -5.7F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 1.0821F, 0.0F, 0.0F));

        lure2.addOrReplaceChild("light", CubeListBuilder.create().texOffs(86, 42).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(86, 48).addBox(-1.5F, 1.5F, 0.0F, 3.0F, 2.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, -1.3614F, 0.0F, 0.0F));

        head.addOrReplaceChild("mouth_Down", CubeListBuilder.create().texOffs(0, 40).addBox(-7.0F, -2.0F, -8.0F, 14.0F, 5.0F, 8.0F, new CubeDeformation(0.06F))
        .texOffs(46, 40).addBox(-6.0F, -8.0F, -7.5F, 12.0F, 6.0F, 0.0F, new CubeDeformation(0.01F))
        .texOffs(46, 48).addBox(6.5F, -7.0F, -7.0F, 0.0F, 5.0F, 6.0F, new CubeDeformation(0.01F))
        .texOffs(46, 48).mirror().addBox(-6.5F, -7.0F, -7.0F, 0.0F, 5.0F, 6.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 5.0F, 1.0F, -0.2094F, 0.0F, 0.0F));

        body.addOrReplaceChild("left_Fin", CubeListBuilder.create().texOffs(100, 42).addBox(0.0F, -2.0F, 0.0F, 0.0F, 4.0F, 4.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(7.0F, 2.0F, 0.0F, 0.0F, 0.6109F, 0.0F));

        body.addOrReplaceChild("right_Fin", CubeListBuilder.create().texOffs(100, 42).mirror().addBox(0.0F, -2.0F, 0.0F, 0.0F, 4.0F, 4.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-7.0F, 2.0F, 0.0F, 0.0F, -0.6109F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return switch (index) {
            case 1 -> AnglerfishAnimations.ATTACK_STRIKE;
            case 2 -> AnglerfishAnimations.ATTACK_STRIKE_2;
            case 3 -> AnglerfishAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return COMBO_ANIMATION_SPEED;
    }

    @Override
    public void setupAnim(T fish, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float pt = Mth.clamp(ageInTicks - fish.tickCount, 0f, 1f);

        float pitch = externalRiderPitch + fish.airPitch(pt);
        if (Math.abs(pitch) > 0.01f) this.ALL2.xRot = pitch * Mth.DEG_TO_RAD;
        if (Math.abs(externalBankRoll) > 0.01f) this.ALL2.zRot = externalBankRoll * Mth.DEG_TO_RAD;

        OWSedationAnimationSet sedationSet = fish.isSedatedOnLand() ? SEDATION_LAND : SEDATION;
        float sedation = OWSedationAnimator.weight(fish, sedationSet, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(fish, limbSwingAmount, ageInTicks, pt, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, fish, sedationSet, ageInTicks);
        this.drift(fish, pt, 1f - sedation);
        this.head.xRot += fish.getSedatedHeadNod(ageInTicks) * sedation;

        if (fish.isBaby()) {
            float headScale = 1.4f - 0.4f * fish.getMaturationPercentage() / 100f;
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(fish);
    }

    private void setupAwakeAnim(T fish, float limbSwingAmount, float ageInTicks, float pt, float netHeadYaw, float headPitch) {
        long time = (long) (ageInTicks * 50f);

        if (fish.transitionIdleSit.isStarted()) {
            this.animate(fish.transitionIdleSit, AnglerfishAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }
        if (fish.transitionSitIdle.isStarted()) {
            this.animate(fish.transitionSitIdle, AnglerfishAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }
        if (fish.isSitting()) {
            this.animate(fish.sittingAnimationState, AnglerfishAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float flop = smoothStep(fish.flopBlend(pt));
        float gesture = smoothStep(fish.gestureBlend(pt)) * (1f - flop);
        float moving = smoothStep(Math.min(limbSwingAmount * MOVING_WEIGHT_FACTOR, 1f)) * (1f - flop);
        float fast = smoothStep(fish.runBlend(pt));
        float idle = 1f - Math.max(moving, flop);
        float cycle = fish.swimCycle(pt);
        float wave = 1f - DRIFT_WAVE_DAMP * smoothStep(Math.abs(fish.driftYaw(DRIFT_TIP, pt)));

        this.applyHeadRotation(netHeadYaw, headPitch, (1f - flop) * (1f - gesture));

        if (idle > 0.001f) KeyframeAnimations.animate(this, AnglerfishAnimations.MISC_IDLE, time, idle, ANIM_VECTOR);
        if (moving * (1f - fast) > 0.001f) KeyframeAnimations.animate(this, AnglerfishAnimations.MOVE_SWIM, (long) (cycle * SWIM_LENGTH), moving * (1f - fast) * wave, ANIM_VECTOR);
        if (moving * fast > 0.001f) KeyframeAnimations.animate(this, AnglerfishAnimations.MOVE_SWIM_FAST, (long) (cycle % 1f * SWIM_FAST_LENGTH), moving * fast * wave, ANIM_VECTOR);

        this.animateWeighted(fish.flopAnimationState, AnglerfishAnimations.MISC_FLOP, ageInTicks, 1.0f, flop);
        this.animateWeighted(fish.gestureAnimationState, AnglerfishAnimations.MISC_LURE, ageInTicks, 1.0f, gesture);

        animateCombos(fish, ageInTicks, COMBO_ANIMATION_SPEED);
    }

    private void drift(T fish, float pt, float strength) {
        if (strength <= 0.001f) return;
        float pitch0 = fish.driftPitch(0, pt) * strength;
        float yaw0 = fish.driftYaw(0, pt) * strength;
        float pitch1 = fish.driftPitch(1, pt) * strength;
        float yaw1 = fish.driftYaw(1, pt) * strength;

        this.tail.xRot += pitch0;
        this.tail.yRot += yaw0;
        this.tail2.xRot += pitch1 - pitch0;
        this.tail2.yRot += yaw1 - yaw0;
        this.left_Fin.yRot += yaw0 * DRIFT_FIN_SWEEP;
        this.right_Fin.yRot += yaw0 * DRIFT_FIN_SWEEP;
        this.lure.zRot += yaw0 * DRIFT_LURE_LAG;
        this.lure2.zRot += (yaw1 - yaw0) * DRIFT_LURE_LAG;
        this.lure.xRot -= pitch0 * DRIFT_LURE_LAG;
    }

    private static float smoothStep(float t) {
        float u = Mth.clamp(t, 0f, 1f);
        return u * u * (3f - 2f * u);
    }

    private void captureBodyState(AnglerfishEntity fish) {
        if (!fish.level().isClientSide()) return;
        fish.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        fish.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));

        PoseStack bones = new PoseStack();
        this.ALL2.translateAndRotate(bones);
        this.ALL.translateAndRotate(bones);
        this.body.translateAndRotate(bones);
        fish.boneMatrix = new Matrix4f(bones.last().pose());
        this.head.translateAndRotate(bones);
        fish.jawMatrix = new Matrix4f(bones.last().pose());
        this.mouth_Up.translateAndRotate(bones);
        this.lure.translateAndRotate(bones);
        this.lure2.translateAndRotate(bones);
        this.light.translateAndRotate(bones);
        fish.lightMatrix = new Matrix4f(bones.last().pose());
        fish.lightPoseTick = fish.tickCount;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    public void renderLight(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        poseStack.pushPose();
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.head.translateAndRotate(poseStack);
        this.mouth_Up.translateAndRotate(poseStack);
        this.lure.translateAndRotate(poseStack);
        this.lure2.translateAndRotate(poseStack);
        this.light.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
        poseStack.popPose();
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch, float weight) {
        this.head.yRot += Mth.clamp(netHeadYaw, -HEAD_MAX_YAW, HEAD_MAX_YAW) * HEAD_FOLLOW * weight * Mth.DEG_TO_RAD;
        this.head.xRot += Mth.clamp(headPitch, -HEAD_MAX_PITCH, HEAD_MAX_PITCH) * HEAD_FOLLOW * weight * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }
}
