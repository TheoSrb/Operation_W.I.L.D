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
import net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity;
import net.tiew.operationWild.entity.client.animation.GoblinSharkAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class GoblinSharkModel<T extends GoblinSharkEntity> extends OWComboModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "goblin_shark_default"), "main");

    private static final float COMBO_ANIMATION_SPEED = 1.0f;
    private static final float STRIKE_SPEED = 1.1f;
    private static final float FINISHER_SPEED = 1.13f;
    private static final float MOVING_WEIGHT_FACTOR = 3.0f;
    private static final float SWIM_LENGTH = 1666.7f;
    private static final float SWIM_FAST_LENGTH = 833.3f;
    private static final float HEAD_MAX_YAW = 22f;
    private static final float HEAD_MAX_PITCH = 14f;
    private static final float HEAD_FOLLOW = 0.45f;
    private static final int DRIFT_TIP = 2;
    private static final float DRIFT_FIN_SWEEP = 0.45f;
    private static final float DRIFT_FIN_FLAP = 0.35f;
    private static final float DRIFT_HEAD_LEAD = 0.4f;
    private static final float DRIFT_WAVE_DAMP = 0.55f;
    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(GoblinSharkAnimations.SEDATED_FALL, GoblinSharkAnimations.SEDATED_REST, GoblinSharkAnimations.SEDATED_WAKE);
    private static final OWSedationAnimationSet SEDATION_LAND = new OWSedationAnimationSet(GoblinSharkAnimations.SEDATED_FALL_LAND, GoblinSharkAnimations.SEDATED_REST_LAND, GoblinSharkAnimations.SEDATED_WAKE_LAND);

    public float externalRiderPitch = 0f;
    public float externalBankRoll = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart left_fin_2;
    private final ModelPart right_fin_2;
    private final ModelPart head;
    private final ModelPart left_Fin;
    private final ModelPart right_Fin;

    public GoblinSharkModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.left_fin_2 = this.tail.getChild("left_fin_2");
        this.right_fin_2 = this.tail.getChild("right_fin_2");
        this.head = this.body.getChild("head");
        this.left_Fin = this.body.getChild("left_Fin");
        this.right_Fin = this.body.getChild("right_Fin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -6.0F, -12.0F, 16.0F, 14.0F, 26.0F, new CubeDeformation(0.0F))
        .texOffs(88, 134).addBox(-5.0F, -8.0F, -11.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F))
        .texOffs(0, 108).addBox(-8.0F, -6.0F, -12.0F, 16.0F, 14.0F, 26.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 42).addBox(-6.0F, -5.0F, 0.0F, 12.0F, 11.0F, 18.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 14.0F));

        PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 74).addBox(-4.0F, -3.0F, 0.0F, 8.0F, 7.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 18.0F));

        PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 15.0F));

        tail3.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(120, 60).addBox(0.0F, 0.0F, -3.0F, 0.0F, 10.0F, 6.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.733F, 0.0F, 0.0F));

        tail3.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(100, 60).addBox(0.0F, -26.0F, -4.0F, 0.0F, 26.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.1519F, 0.0F, 0.0F));

        PartDefinition anal_Fin = tail2.addOrReplaceChild("anal_Fin", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 5.0F));

        anal_Fin.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(140, 0).addBox(0.0F, -1.0F, -4.0F, 0.0F, 8.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.384F, 0.0F, 0.0F));

        PartDefinition dorsal_Fin_2 = tail.addOrReplaceChild("dorsal_Fin_2", CubeListBuilder.create(), PartPose.offset(0.0F, -4.0F, 10.0F));

        dorsal_Fin_2.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(120, 0).addBox(-1.0F, -7.0F, -3.0F, 2.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, 0.0F));

        tail.addOrReplaceChild("left_fin_2", CubeListBuilder.create().texOffs(140, 76).addBox(0.0F, -0.5F, -3.0F, 6.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.0F, 5.0F, 6.0F, 0.0F, 0.0F, 0.384F));

        tail.addOrReplaceChild("right_fin_2", CubeListBuilder.create().texOffs(140, 76).mirror().addBox(-6.0F, -0.5F, -3.0F, 6.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-6.0F, 5.0F, 6.0F, 0.0F, 0.0F, -0.384F));

        PartDefinition dorsal_Fin = body.addOrReplaceChild("dorsal_Fin", CubeListBuilder.create(), PartPose.offset(0.0F, -5.0F, 3.0F));

        dorsal_Fin.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(100, 0).addBox(-1.0F, -9.0F, -3.0F, 2.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5585F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(86, 20).addBox(-7.0F, -5.5F, -12.0F, 14.0F, 11.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(88, 108).addBox(-7.0F, -5.5F, -12.0F, 14.0F, 11.0F, 12.0F, new CubeDeformation(0.25F))
        .texOffs(144, 126).addBox(-8.0F, 3.0F, -14.0F, 16.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
        .texOffs(184, 126).addBox(8.1F, 2.0F, -15.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
        .texOffs(184, 126).mirror().addBox(-8.1F, 2.0F, -15.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
        .texOffs(196, 108).addBox(8.3F, -11.0F, -14.0F, 0.0F, 16.0F, 15.0F, new CubeDeformation(0.01F))
        .texOffs(196, 108).mirror().addBox(-8.3F, -11.0F, -14.0F, 0.0F, 16.0F, 15.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 0.0F, -12.0F));

        head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(140, 20).addBox(-5.0F, -2.0F, -10.0F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.0F))
        .texOffs(182, 20).addBox(-3.0F, -1.0F, -22.0F, 6.0F, 2.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(144, 108).addBox(-5.0F, -2.0F, -10.0F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, -3.0F, -12.0F));

        PartDefinition jaws = head.addOrReplaceChild("jaws", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, -10.0F));

        jaws.addOrReplaceChild("mouth_Up", CubeListBuilder.create().texOffs(140, 40).addBox(-5.0F, -2.0F, -11.0F, 10.0F, 3.0F, 13.0F, new CubeDeformation(0.0F))
        .texOffs(190, 40).addBox(-5.0F, 1.0F, -10.6F, 10.0F, 3.0F, 0.0F, new CubeDeformation(0.01F))
        .texOffs(206, 60).addBox(-3.0F, 0.6F, -13.0F, 6.0F, 0.0F, 2.0F, new CubeDeformation(0.01F))
        .texOffs(212, 40).addBox(4.6F, 1.0F, -10.0F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.01F))
        .texOffs(212, 40).mirror().addBox(-4.6F, 1.0F, -10.0F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, -1.0F, 0.0F));

        jaws.addOrReplaceChild("mouth_Down", CubeListBuilder.create().texOffs(140, 58).addBox(-4.5F, 0.0F, -12.0F, 9.0F, 3.0F, 13.0F, new CubeDeformation(0.0F))
        .texOffs(190, 48).addBox(-4.0F, -3.0F, -11.6F, 8.0F, 3.0F, 0.0F, new CubeDeformation(0.01F))
        .texOffs(190, 54).addBox(-3.0F, 0.4F, -14.0F, 6.0F, 0.0F, 2.0F, new CubeDeformation(0.01F))
        .texOffs(212, 44).addBox(4.0F, -3.0F, -11.0F, 0.0F, 3.0F, 9.0F, new CubeDeformation(0.01F))
        .texOffs(212, 44).mirror().addBox(-4.0F, -3.0F, -11.0F, 0.0F, 3.0F, 9.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 3.0F, 3.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(184, 2).addBox(0.0F, -1.5F, -0.5F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.025F)), PartPose.offset(7.0F, -4.0F, -10.5F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(184, 2).mirror().addBox(0.0F, -1.5F, -0.5F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-7.0F, -4.0F, -10.5F));

        body.addOrReplaceChild("left_Fin", CubeListBuilder.create().texOffs(140, 88).addBox(0.0F, 0.0F, -3.0F, 11.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.0F, 6.0F, -5.0F, 0.0F, 0.0F, 0.2443F));

        body.addOrReplaceChild("right_Fin", CubeListBuilder.create().texOffs(140, 88).mirror().addBox(-11.0F, 0.0F, -3.0F, 11.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-8.0F, 6.0F, -5.0F, 0.0F, 0.0F, -0.2443F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return switch (index) {
            case 1 -> GoblinSharkAnimations.ATTACK_STRIKE;
            case 2 -> GoblinSharkAnimations.ATTACK_STRIKE_2;
            case 3 -> GoblinSharkAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return index == 3 ? FINISHER_SPEED : STRIKE_SPEED;
    }

    @Override
    public void setupAnim(T shark, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float pt = Mth.clamp(ageInTicks - shark.tickCount, 0f, 1f);

        float pitch = externalRiderPitch + shark.airPitch(pt);
        if (Math.abs(pitch) > 0.01f) this.ALL2.xRot = pitch * Mth.DEG_TO_RAD;
        if (Math.abs(externalBankRoll) > 0.01f) this.ALL2.zRot = externalBankRoll * Mth.DEG_TO_RAD;

        OWSedationAnimationSet sedationSet = shark.isSedatedOnLand() ? SEDATION_LAND : SEDATION;
        float sedation = OWSedationAnimator.weight(shark, sedationSet, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(shark, limbSwingAmount, ageInTicks, pt, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, shark, sedationSet, ageInTicks);
        this.drift(shark, pt, 1f - sedation);
        this.head.xRot += shark.getSedatedHeadNod(ageInTicks) * sedation;

        if (shark.isBaby()) {
            float headScale = 1.4f - 0.4f * shark.getMaturationPercentage() / 100f;
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(shark);
    }

    private void setupAwakeAnim(T shark, float limbSwingAmount, float ageInTicks, float pt, float netHeadYaw, float headPitch) {
        long time = (long) (ageInTicks * 50f);

        if (shark.transitionIdleSit.isStarted()) {
            this.animate(shark.transitionIdleSit, GoblinSharkAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }
        if (shark.transitionSitIdle.isStarted()) {
            this.animate(shark.transitionSitIdle, GoblinSharkAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }
        if (shark.isSitting()) {
            this.animate(shark.sittingAnimationState, GoblinSharkAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float flop = smoothStep(shark.flopBlend(pt));
        float gesture = smoothStep(shark.gestureBlend(pt)) * (1f - flop);
        float moving = smoothStep(Math.min(limbSwingAmount * MOVING_WEIGHT_FACTOR, 1f)) * (1f - flop);
        float fast = smoothStep(shark.runBlend(pt));
        float idle = 1f - Math.max(moving, flop);
        float cycle = shark.swimCycle(pt);
        float wave = 1f - DRIFT_WAVE_DAMP * smoothStep(Math.abs(shark.driftYaw(DRIFT_TIP, pt)));

        this.applyHeadRotation(netHeadYaw, headPitch, (1f - flop) * (1f - gesture));

        if (idle > 0.001f) KeyframeAnimations.animate(this, GoblinSharkAnimations.MISC_IDLE, time, idle, ANIM_VECTOR);
        if (moving * (1f - fast) > 0.001f) KeyframeAnimations.animate(this, GoblinSharkAnimations.MOVE_SWIM, (long) (cycle * SWIM_LENGTH), moving * (1f - fast) * wave, ANIM_VECTOR);
        if (moving * fast > 0.001f) {
            float bite = smoothStep(shark.huntBlend(pt));
            if (bite < 0.999f) KeyframeAnimations.animate(this, GoblinSharkAnimations.MOVE_SWIM_FAST, (long) (cycle % 1f * SWIM_FAST_LENGTH), moving * fast * wave * (1f - bite), ANIM_VECTOR);
            if (bite > 0.001f) KeyframeAnimations.animate(this, GoblinSharkAnimations.MOVE_SWIM_FAST_BITE, (long) (cycle * SWIM_FAST_LENGTH), moving * fast * wave * bite, ANIM_VECTOR);
        }

        this.animateWeighted(shark.flopAnimationState, GoblinSharkAnimations.MISC_FLOP, ageInTicks, 1.0f, flop);
        this.animateWeighted(shark.gestureAnimationState, GoblinSharkAnimations.MISC_SCAN, ageInTicks, 1.0f, gesture);

        animateCombos(shark, ageInTicks, COMBO_ANIMATION_SPEED);
    }

    private void drift(T shark, float pt, float strength) {
        if (strength <= 0.001f) return;
        float pitch0 = shark.driftPitch(0, pt) * strength;
        float yaw0 = shark.driftYaw(0, pt) * strength;
        float pitch1 = shark.driftPitch(1, pt) * strength;
        float yaw1 = shark.driftYaw(1, pt) * strength;
        float pitch2 = shark.driftPitch(2, pt) * strength;
        float yaw2 = shark.driftYaw(2, pt) * strength;

        this.tail.xRot += pitch0;
        this.tail.yRot += yaw0;
        this.tail2.xRot += pitch1 - pitch0;
        this.tail2.yRot += yaw1 - yaw0;
        this.tail3.xRot += pitch2 - pitch1;
        this.tail3.yRot += yaw2 - yaw1;
        this.head.yRot -= yaw0 * DRIFT_HEAD_LEAD;

        this.left_Fin.yRot += yaw0 * DRIFT_FIN_SWEEP;
        this.right_Fin.yRot += yaw0 * DRIFT_FIN_SWEEP;
        this.left_fin_2.yRot += (yaw1 - yaw0) * DRIFT_FIN_SWEEP;
        this.right_fin_2.yRot += (yaw1 - yaw0) * DRIFT_FIN_SWEEP;
        this.left_Fin.zRot += pitch0 * DRIFT_FIN_FLAP;
        this.right_Fin.zRot -= pitch0 * DRIFT_FIN_FLAP;
        this.left_fin_2.zRot += (pitch1 - pitch0) * DRIFT_FIN_FLAP;
        this.right_fin_2.zRot -= (pitch1 - pitch0) * DRIFT_FIN_FLAP;
    }

    private static float smoothStep(float t) {
        float u = Mth.clamp(t, 0f, 1f);
        return u * u * (3f - 2f * u);
    }

    private void captureBodyState(GoblinSharkEntity shark) {
        if (!shark.level().isClientSide()) return;
        shark.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        shark.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));

        PoseStack bones = new PoseStack();
        this.ALL2.translateAndRotate(bones);
        this.ALL.translateAndRotate(bones);
        this.body.translateAndRotate(bones);
        shark.boneMatrix = new Matrix4f(bones.last().pose());
        this.head.translateAndRotate(bones);
        shark.jawMatrix = new Matrix4f(bones.last().pose());
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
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
