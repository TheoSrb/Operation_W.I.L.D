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
import net.tiew.operationWild.entity.animals.aquatic.MantaEntity;
import net.tiew.operationWild.entity.client.animation.MantaAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class MantaModel<T extends MantaEntity> extends OWComboModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "manta_default"), "main");

    private static final float COMBO_ANIMATION_SPEED = 1.0f;
    private static final float MOVING_WEIGHT_FACTOR = 3.0f;
    private static final float GLIDE_WING_LIFT = 7f * Mth.DEG_TO_RAD;
    private static final float GLIDE_TIP_CURL = 9f * Mth.DEG_TO_RAD;
    private static final float DRIFT_WING_SWEEP = 0.35f;
    private static final float DRIFT_WING_FLAP = 0.4f;
    private static final float LAG_WING = 0.55f;
    private static final float LAG_TIP = 0.75f;
    private static final float[] WING_1_BOX = {0f, -1f, -11f, 15f, 1f, 13f};
    private static final float[] WING_2_BOX = {0f, -1f, -8f, 14f, 1f, 8f};
    private static final Vector3f LEFT_TIP = new Vector3f(13.5f / 16f, 0f, 3f / 16f);
    private static final Vector3f RIGHT_TIP = new Vector3f(-13.5f / 16f, 0f, 3f / 16f);
    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(MantaAnimations.SEDATED_FALL, MantaAnimations.SEDATED_REST, MantaAnimations.SEDATED_WAKE);

    public float externalRiderPitch = 0f;
    public float externalBankRoll = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart left_wing_1;
    private final ModelPart left_wing_2;
    private final ModelPart right_wing_1;
    private final ModelPart right_wing_2;
    private final ModelPart body2;
    private final ModelPart tail;

    public MantaModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.head = this.body.getChild("head");
        this.left_wing_1 = this.body.getChild("left_wing_1");
        this.left_wing_2 = this.left_wing_1.getChild("left_wing_2");
        this.right_wing_1 = this.body.getChild("right_wing_1");
        this.right_wing_2 = this.right_wing_1.getChild("right_wing_2");
        this.body2 = this.body.getChild("body2");
        this.tail = this.body2.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 21.0F, 5.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-13.0F, -3.0F, -15.0F, 26.0F, 5.0F, 32.0F, new CubeDeformation(0.0F))
                .texOffs(0, 63).addBox(-13.0F, 2.0F, -11.0F, 26.0F, 2.0F, 21.0F, new CubeDeformation(0.0F))
                .texOffs(95, 47).addBox(-5.0F, -5.0F, -7.0F, 10.0F, 2.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(117, 9).addBox(-13.0F, -3.0F, -15.0F, 26.0F, 5.0F, 32.0F, new CubeDeformation(0.5F))
                .texOffs(155, 47).addBox(-13.0F, 2.0F, -11.0F, 26.0F, 2.0F, 21.0F, new CubeDeformation(0.5F))
                .texOffs(155, 71).addBox(11.9F, -9.0F, -18.0F, 0.0F, 9.0F, 15.0F, new CubeDeformation(0.01F))
                .texOffs(155, 71).mirror().addBox(-11.9F, -9.0F, -18.0F, 0.0F, 9.0F, 15.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 1.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition cube_r1 = head.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(117, 0).mirror().addBox(12.5F, -4.0F, -14.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.3F)).mirror(false)
                .texOffs(71, 134).addBox(13.0F, -6.0F, -27.0F, 0.0F, 10.0F, 17.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.4363F, 0.0F));

        PartDefinition cube_r2 = head.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(117, 0).addBox(-13.5F, -4.0F, -14.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.3F))
                .texOffs(71, 134).mirror().addBox(-13.0F, -6.0F, -27.0F, 0.0F, 10.0F, 17.0F, new CubeDeformation(0.05F)).mirror(false), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, -0.4363F, 0.0F));

        PartDefinition left_wing_1 = body.addOrReplaceChild("left_wing_1", CubeListBuilder.create().texOffs(66, 86).addBox(0.0F, -1.0F, -11.0F, 15.0F, 2.0F, 24.0F, new CubeDeformation(0.0F)), PartPose.offset(13.0F, -1.0F, 0.0F));

        PartDefinition left_wing_2 = left_wing_1.addOrReplaceChild("left_wing_2", CubeListBuilder.create().texOffs(94, 63).addBox(0.0F, -1.0F, -8.0F, 14.0F, 2.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(15.0F, 0.0F, -1.0F));

        PartDefinition right_wing_1 = body.addOrReplaceChild("right_wing_1", CubeListBuilder.create().texOffs(66, 86).mirror().addBox(-15.0F, -1.0F, -11.0F, 15.0F, 2.0F, 24.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-13.0F, -1.0F, 0.0F));

        PartDefinition right_wing_2 = right_wing_1.addOrReplaceChild("right_wing_2", CubeListBuilder.create().texOffs(94, 63).mirror().addBox(-14.0F, -1.0F, -8.0F, 14.0F, 2.0F, 16.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-15.0F, 0.0F, -1.0F));

        PartDefinition body2 = body.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(0, 150).addBox(0.0F, -10.0F, 0.0F, 0.0F, 9.0F, 15.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 0.0F, 17.0F));

        PartDefinition cube_r3 = body2.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 37).addBox(-10.0F, -3.0F, -8.0F, 23.0F, 2.0F, 24.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, 2.0F, 1.0F, 0.0F, 0.7854F, 0.0F));

        PartDefinition tail = body2.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(192, -27).addBox(0.0F, -2.0F, -1.0F, 0.0F, 4.0F, 31.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 0.0F, 16.0F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return switch (index) {
            case 1 -> MantaAnimations.ATTACK_STRIKE;
            case 2 -> MantaAnimations.ATTACK_STRIKE_2;
            case 3 -> MantaAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return index == 3 ? 1.1f : 1.0f;
    }

    @Override
    public void setupAnim(T manta, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float pt = Mth.clamp(ageInTicks - manta.tickCount, 0f, 1f);

        float pitch = externalRiderPitch + manta.airPitch(pt);
        if (Math.abs(pitch) > 0.01f) this.ALL2.xRot = pitch * Mth.DEG_TO_RAD;
        if (Math.abs(externalBankRoll) > 0.01f) this.ALL2.zRot = externalBankRoll * Mth.DEG_TO_RAD;

        float sedation = OWSedationAnimator.weight(manta, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(manta, limbSwingAmount, ageInTicks, pt, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, manta, SEDATION, ageInTicks);
        this.drift(manta, pt, 1f - sedation);
        this.head.xRot += manta.getSedatedHeadNod(ageInTicks) * sedation;

        if (manta.isBaby()) {
            float headScale = 1.4f - 0.4f * manta.getMaturationPercentage() / 100f;
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(manta);
    }

    private void setupAwakeAnim(T manta, float limbSwingAmount, float ageInTicks, float pt, float netHeadYaw, float headPitch) {
        long time = (long) (ageInTicks * 50f);

        if (manta.transitionIdleSit.isStarted()) {
            this.animate(manta.transitionIdleSit, MantaAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }
        if (manta.transitionSitIdle.isStarted()) {
            this.animate(manta.transitionSitIdle, MantaAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }
        if (manta.isSitting()) {
            this.animate(manta.sittingAnimationState, MantaAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);

        float figure = smoothStep(manta.spinBlend(pt));
        float moving = smoothStep(Math.min(limbSwingAmount * MOVING_WEIGHT_FACTOR, 1f));
        float fast = smoothStep(manta.runBlend(pt));
        float flap = smoothStep(manta.flapBlend(pt));
        float swim = moving * flap * (1f - figure);
        float glide = moving * (1f - flap) * (1f - figure);
        float idle = (1f - moving * flap) * (1f - figure);

        if (idle > 0.001f) KeyframeAnimations.animate(this, MantaAnimations.MISC_IDLE, time, idle, ANIM_VECTOR);
        if (swim * (1f - fast) > 0.001f) KeyframeAnimations.animate(this, MantaAnimations.MOVE_SWIM, time, swim * (1f - fast), ANIM_VECTOR);
        if (swim * fast > 0.001f) KeyframeAnimations.animate(this, MantaAnimations.MOVE_SWIM_FAST, time, swim * fast, ANIM_VECTOR);

        this.left_wing_1.zRot -= GLIDE_WING_LIFT * glide;
        this.right_wing_1.zRot += GLIDE_WING_LIFT * glide;
        this.left_wing_2.zRot += GLIDE_TIP_CURL * glide;
        this.right_wing_2.zRot -= GLIDE_TIP_CURL * glide;

        animateCombos(manta, ageInTicks, COMBO_ANIMATION_SPEED);

        this.animate(manta.spinRightAnimationState, MantaAnimations.SPIN_RIGHT, ageInTicks, 1.0f);
        this.animate(manta.spinLeftAnimationState, MantaAnimations.SPIN_LEFT, ageInTicks, 1.0f);
        this.animate(manta.spinGlideAnimationState, MantaAnimations.SPIN_GLIDE, ageInTicks, 1.0f);
        this.animate(manta.vortexCastAnimationState, MantaAnimations.VORTEX_CAST, ageInTicks, 1.0f);
    }

    private void drift(T manta, float pt, float strength) {
        if (strength <= 0.001f) return;
        float pitch0 = manta.driftPitch(0, pt) * strength;
        float yaw0 = manta.driftYaw(0, pt) * strength;
        float pitch1 = manta.driftPitch(1, pt) * strength;
        float yaw1 = manta.driftYaw(1, pt) * strength;
        float lag = manta.wingLag(pt) * strength;
        float tip = manta.tipLag(pt) * strength;

        this.body2.xRot += pitch0 * 0.5f;
        this.body2.yRot += yaw0 * 0.5f;
        this.tail.xRot += pitch1 - pitch0 * 0.5f;
        this.tail.yRot += yaw1 - yaw0 * 0.5f;

        this.left_wing_1.yRot += yaw0 * DRIFT_WING_SWEEP;
        this.right_wing_1.yRot += yaw0 * DRIFT_WING_SWEEP;
        this.left_wing_2.yRot += (yaw1 - yaw0) * DRIFT_WING_SWEEP;
        this.right_wing_2.yRot += (yaw1 - yaw0) * DRIFT_WING_SWEEP;
        this.left_wing_1.zRot += pitch0 * DRIFT_WING_FLAP + lag * LAG_WING;
        this.right_wing_1.zRot -= pitch0 * DRIFT_WING_FLAP + lag * LAG_WING;
        this.left_wing_2.zRot += (pitch1 - pitch0) * DRIFT_WING_FLAP + tip * LAG_TIP;
        this.right_wing_2.zRot -= (pitch1 - pitch0) * DRIFT_WING_FLAP + tip * LAG_TIP;
    }

    private static float smoothStep(float t) {
        float u = Mth.clamp(t, 0f, 1f);
        return u * u * (3f - 2f * u);
    }

    private void captureBodyState(MantaEntity manta) {
        if (!manta.level().isClientSide()) return;
        manta.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        manta.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));

        PoseStack bones = new PoseStack();
        this.ALL2.translateAndRotate(bones);
        this.ALL.translateAndRotate(bones);
        this.body.translateAndRotate(bones);
        manta.boneMatrix = new Matrix4f(bones.last().pose());

        captureWing(manta, bones, this.left_wing_1, this.left_wing_2, MantaEntity.BONE_LEFT_WING, false);
        captureWing(manta, bones, this.right_wing_1, this.right_wing_2, MantaEntity.BONE_RIGHT_WING, true);
        manta.liveBoneBoxTick = manta.tickCount;
    }

    private void captureWing(MantaEntity manta, PoseStack bones, ModelPart inner, ModelPart outer, int bone, boolean mirrored) {
        bones.pushPose();
        inner.translateAndRotate(bones);
        captureBoneBox(manta.liveBoneBoxes[bone], bones.last().pose(), WING_1_BOX, mirrored, true);
        outer.translateAndRotate(bones);
        captureBoneBox(manta.liveBoneBoxes[bone], bones.last().pose(), WING_2_BOX, mirrored, false);
        bones.last().pose().transformPosition(manta.wingTips[bone].set(mirrored ? RIGHT_TIP : LEFT_TIP));
        bones.popPose();
    }

    private static void captureBoneBox(float[] out, Matrix4f pose, float[] local, boolean mirrored, boolean reset) {
        if (reset) {
            out[0] = out[1] = out[2] = Float.MAX_VALUE;
            out[3] = out[4] = out[5] = -Float.MAX_VALUE;
        }
        Vector3f corner = new Vector3f();
        for (int i = 0; i < 8; i++) {
            float x = (i & 1) == 0 ? local[0] : local[3];
            corner.set((mirrored ? -x : x) / 16f, ((i & 2) == 0 ? local[1] : local[4]) / 16f, ((i & 4) == 0 ? local[2] : local[5]) / 16f);
            pose.transformPosition(corner);
            out[0] = Math.min(out[0], corner.x);
            out[1] = Math.min(out[1], corner.y);
            out[2] = Math.min(out[2], corner.z);
            out[3] = Math.max(out[3], corner.x);
            out[4] = Math.max(out[4], corner.y);
            out[5] = Math.max(out[5], corner.z);
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        this.head.yRot += Mth.clamp(netHeadYaw, -20f, 20f) * 0.25f * Mth.DEG_TO_RAD;
        this.head.xRot += Mth.clamp(headPitch, -10f, 10f) * 0.25f * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }

    public void copyPoseFrom(MantaModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.head.copyFrom(src.head);
        this.left_wing_1.copyFrom(src.left_wing_1);
        this.left_wing_2.copyFrom(src.left_wing_2);
        this.right_wing_1.copyFrom(src.right_wing_1);
        this.right_wing_2.copyFrom(src.right_wing_2);
        this.body2.copyFrom(src.body2);
        this.tail.copyFrom(src.tail);
    }
}
