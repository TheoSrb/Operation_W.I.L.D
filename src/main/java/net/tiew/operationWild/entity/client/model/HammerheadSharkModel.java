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
import net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity;
import net.tiew.operationWild.entity.client.animation.HammerheadSharkAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class HammerheadSharkModel<T extends HammerheadSharkEntity> extends OWComboModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "hammerhead_shark_default"), "main");

    private static final float COMBO_ANIMATION_SPEED = 1.0f;
    private static final float BITE_SPEED = 1.46f;
    private static final float FINISHER_SPEED = 1.08f;
    private static final float MOVING_WEIGHT_FACTOR = 3.0f;
    private static final float SWIM_LENGTH = 1500f;
    private static final float SWIM_FAST_LENGTH = 1000f;
    private static final float HEAD_MAX_YAW = 24f;
    private static final float HEAD_MAX_PITCH = 14f;
    private static final float HEAD_FOLLOW = 0.45f;
    private static final float DRIFT_FIN_SWEEP = 0.45f;
    private static final float DRIFT_FIN_FLAP = 0.35f;
    private static final float DRIFT_HEAD_LEAD = 0.4f;
    private static final float DRIFT_WAVE_DAMP = 0.55f;
    private static final float FRENZY_JAW = 9f * Mth.DEG_TO_RAD;
    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(HammerheadSharkAnimations.SEDATED_FALL, HammerheadSharkAnimations.SEDATED_REST, HammerheadSharkAnimations.SEDATED_WAKE);
    private static final OWSedationAnimationSet SEDATION_LAND = new OWSedationAnimationSet(HammerheadSharkAnimations.SEDATED_FALL_LAND, HammerheadSharkAnimations.SEDATED_REST_LAND, HammerheadSharkAnimations.SEDATED_WAKE_LAND);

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
    private final ModelPart mouth_Up;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart mouth_Down;
    private final ModelPart left_Fin;
    private final ModelPart right_Fin;

    public HammerheadSharkModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.left_fin_2 = this.tail.getChild("left_fin_2");
        this.right_fin_2 = this.tail.getChild("right_fin_2");
        this.head = this.body.getChild("head");
        this.mouth_Up = this.head.getChild("mouth_Up");
        this.left_eyeBall = this.mouth_Up.getChild("left_eyeBall");
        this.right_eyeBall = this.mouth_Up.getChild("right_eyeBall");
        this.mouth_Down = this.head.getChild("mouth_Down");
        this.left_Fin = this.body.getChild("left_Fin");
        this.right_Fin = this.body.getChild("right_Fin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 17.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -7.5F, -14.0F, 18.0F, 15.0F, 28.0F, new CubeDeformation(0.0F))
                .texOffs(125, 67).addBox(-5.0F, -9.5F, 6.0F, 10.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(162, 67).addBox(9.6F, -13.5F, -14.0F, 0.0F, 14.0F, 25.0F, new CubeDeformation(0.01F))
                .texOffs(162, 67).mirror().addBox(-9.6F, -13.5F, -14.0F, 0.0F, 14.0F, 25.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(143, 23).addBox(-9.0F, -7.5F, -14.0F, 18.0F, 15.0F, 28.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, -0.5F, 0.0F));

        PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(96, 20).addBox(-1.0F, -15.0F, -4.5F, 2.0F, 17.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.5F, -1.5F, -0.4363F, 0.0F, 0.0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 46).addBox(-7.0F, -6.0F, 0.0F, 14.0F, 12.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.5F, 14.0F));

        PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 80).addBox(-5.0F, -4.0F, 0.0F, 10.0F, 9.0F, 18.0F, new CubeDeformation(0.0F))
                .texOffs(130, 20).addBox(0.0F, -9.0F, 6.0F, 0.0F, 5.0F, 6.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 20.0F));

        PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, 18.0F));

        PartDefinition cube_r2 = tail3.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(112, 56).addBox(0.0F, -1.0F, -2.5F, 0.0F, 14.0F, 6.0F, new CubeDeformation(0.025F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.6981F, 0.0F, 0.0F));

        PartDefinition cube_r3 = tail3.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(96, 56).addBox(0.0F, -23.0F, -3.0F, 0.0F, 24.0F, 7.0F, new CubeDeformation(0.026F)), PartPose.offsetAndRotation(0.0F, -1.5F, -2.0F, -0.829F, 0.0F, 0.0F));

        PartDefinition left_fin_2 = tail.addOrReplaceChild("left_fin_2", CubeListBuilder.create().texOffs(96, 12).addBox(0.0F, -0.5F, -2.0F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(7.0F, 5.5F, 5.0F));

        PartDefinition right_fin_2 = tail.addOrReplaceChild("right_fin_2", CubeListBuilder.create().texOffs(96, 12).mirror().addBox(-4.0F, -0.5F, -2.0F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-7.0F, 5.5F, 5.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(185, 0).addBox(-9.0F, -1.0F, -6.0F, 18.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(224, 0).addBox(9.1F, -2.0F, -7.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(224, 0).mirror().addBox(-9.1F, -2.0F, -7.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(236, 21).addBox(9.6F, -5.0F, -6.0F, 0.0F, 7.0F, 6.0F, new CubeDeformation(0.01F))
                .texOffs(236, 21).mirror().addBox(-9.6F, -5.0F, -6.0F, 0.0F, 7.0F, 6.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, -0.5F, -14.0F));

        PartDefinition mouth_Up = head.addOrReplaceChild("mouth_Up", CubeListBuilder.create().texOffs(0, 110).addBox(-16.0F, -3.0F, -15.0F, 32.0F, 4.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(0, 126).addBox(-7.0F, -4.0F, -6.0F, 14.0F, 5.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(150, 0).addBox(5.0F, 1.0F, -10.0F, 0.0F, 2.0F, 6.0F, new CubeDeformation(0.05F))
                .texOffs(150, 0).mirror().addBox(-5.0F, 1.0F, -10.0F, 0.0F, 2.0F, 6.0F, new CubeDeformation(0.05F)).mirror(false)
                .texOffs(164, 0).addBox(-5.0F, 1.0F, -10.0F, 10.0F, 2.0F, 0.0F, new CubeDeformation(0.05F))
                .texOffs(69, 47).addBox(-7.0F, -4.0F, -6.0F, 14.0F, 5.0F, 7.0F, new CubeDeformation(0.25F))
                .texOffs(171, 7).addBox(-16.0F, -3.0F, -15.0F, 32.0F, 4.0F, 9.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, -1.0F, -1.0F));

        PartDefinition left_eyeBall = mouth_Up.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(144, 0).addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)), PartPose.offset(16.0F, -1.5F, -10.5F));

        PartDefinition right_eyeBall = mouth_Up.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(144, 0).mirror().addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-16.0F, -1.5F, -10.5F));

        PartDefinition mouth_Down = head.addOrReplaceChild("mouth_Down", CubeListBuilder.create().texOffs(0, 140).addBox(-6.0F, -1.0F, -11.0F, 12.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(150, 10).addBox(4.0F, -3.0F, -9.5F, 0.0F, 2.0F, 10.0F, new CubeDeformation(0.05F))
                .texOffs(150, 10).mirror().addBox(-4.0F, -3.0F, -9.5F, 0.0F, 2.0F, 10.0F, new CubeDeformation(0.05F)).mirror(false)
                .texOffs(172, 4).addBox(-4.0F, -3.0F, -9.5F, 8.0F, 2.0F, 0.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 1.0F, -1.0F));

        PartDefinition left_Fin = body.addOrReplaceChild("left_Fin", CubeListBuilder.create().texOffs(96, 0).addBox(0.0F, 0.0F, -3.0F, 13.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(9.0F, 5.5F, -6.0F));

        PartDefinition right_Fin = body.addOrReplaceChild("right_Fin", CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-13.0F, 0.0F, -3.0F, 13.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-9.0F, 5.5F, -6.0F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return switch (index) {
            case 1 -> HammerheadSharkAnimations.ATTACK_STRIKE;
            case 2 -> HammerheadSharkAnimations.ATTACK_STRIKE_2;
            case 3 -> HammerheadSharkAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return index == 3 ? FINISHER_SPEED : BITE_SPEED;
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
            this.animate(shark.transitionIdleSit, HammerheadSharkAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }
        if (shark.transitionSitIdle.isStarted()) {
            this.animate(shark.transitionSitIdle, HammerheadSharkAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }
        if (shark.isSitting()) {
            this.animate(shark.sittingAnimationState, HammerheadSharkAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float flop = smoothStep(shark.flopBlend(pt));
        float scan = smoothStep(shark.scanBlend(pt)) * (1f - flop);
        float moving = smoothStep(Math.min(limbSwingAmount * MOVING_WEIGHT_FACTOR, 1f)) * (1f - flop);
        float fast = smoothStep(shark.runBlend(pt));
        float idle = 1f - Math.max(moving, flop);
        float cycle = shark.swimCycle(pt);
        float wave = 1f - DRIFT_WAVE_DAMP * smoothStep(Math.abs(shark.driftYaw(2, pt)));

        this.applyHeadRotation(netHeadYaw, headPitch, (1f - flop) * (1f - scan));

        if (idle > 0.001f) KeyframeAnimations.animate(this, HammerheadSharkAnimations.MISC_IDLE, time, idle, ANIM_VECTOR);
        if (moving * (1f - fast) > 0.001f) KeyframeAnimations.animate(this, HammerheadSharkAnimations.MOVE_SWIM, (long) (cycle * SWIM_LENGTH), moving * (1f - fast) * wave, ANIM_VECTOR);
        if (moving * fast > 0.001f) KeyframeAnimations.animate(this, HammerheadSharkAnimations.MOVE_SWIM_FAST, (long) (cycle * SWIM_FAST_LENGTH), moving * fast * wave, ANIM_VECTOR);

        this.animateWeighted(shark.flopAnimationState, HammerheadSharkAnimations.MISC_FLOP, ageInTicks, 1.0f, flop);
        this.animateWeighted(shark.scanAnimationState, HammerheadSharkAnimations.MISC_SCAN, ageInTicks, 1.0f, scan);

        animateCombos(shark, ageInTicks, COMBO_ANIMATION_SPEED);

        float frenzy = shark.frenzyBlend(pt);
        if (frenzy > 0.001f && !shark.isCombo()) {
            this.mouth_Down.xRot += FRENZY_JAW * frenzy * (0.7f + 0.3f * Mth.sin(ageInTicks * 0.5f));
        }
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

    private void captureBodyState(HammerheadSharkEntity shark) {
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

    public void copyPoseFrom(HammerheadSharkModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.tail.copyFrom(src.tail);
        this.tail2.copyFrom(src.tail2);
        this.tail3.copyFrom(src.tail3);
        this.left_fin_2.copyFrom(src.left_fin_2);
        this.right_fin_2.copyFrom(src.right_fin_2);
        this.head.copyFrom(src.head);
        this.mouth_Up.copyFrom(src.mouth_Up);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.mouth_Down.copyFrom(src.mouth_Down);
        this.left_Fin.copyFrom(src.left_Fin);
        this.right_Fin.copyFrom(src.right_Fin);
    }
}
