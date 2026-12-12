package net.tiew.operationWild.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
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
import net.tiew.operationWild.entity.animals.aquatic.OarfishEntity;
import net.tiew.operationWild.entity.client.animation.OarfishAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class OarfishModel<T extends OarfishEntity> extends OWComboModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "oarfish_default"), "main");

    private static final float MOVING_WEIGHT_FACTOR = 3.0f;
    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(OarfishAnimations.SEDATED_FALL, OarfishAnimations.SEDATED_REST, OarfishAnimations.SEDATED_WAKE);
    private static final OWSedationAnimationSet SEDATION_LAND = new OWSedationAnimationSet(OarfishAnimations.SEDATED_FALL_LAND, OarfishAnimations.SEDATED_REST_LAND, OarfishAnimations.SEDATED_WAKE_LAND);

    public float externalRiderPitch = 0f;
    public float externalBankRoll = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart head;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart left_Fin;
    private final ModelPart right_Fin;
    private final ModelPart body_0;
    private final ModelPart body_1;
    private final ModelPart body_2;
    private final ModelPart body_3;
    private final ModelPart body_4;
    private final ModelPart body_5;
    private final ModelPart left_fin_2;
    private final ModelPart right_fin_2;

    public OarfishModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.head = this.ALL.getChild("head");
        this.left_eyeBall = this.head.getChild("left_eyeBall");
        this.right_eyeBall = this.head.getChild("right_eyeBall");
        this.left_Fin = this.head.getChild("left_Fin");
        this.right_Fin = this.head.getChild("right_Fin");
        this.body_0 = this.head.getChild("body_0");
        this.body_1 = this.body_0.getChild("body_1");
        this.body_2 = this.body_1.getChild("body_2");
        this.body_3 = this.body_2.getChild("body_3");
        this.body_4 = this.body_3.getChild("body_4");
        this.body_5 = this.body_4.getChild("body_5");
        this.left_fin_2 = this.body_0.getChild("left_fin_2");
        this.right_fin_2 = this.body_0.getChild("right_fin_2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 11.0F, 40.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head = ALL.addOrReplaceChild("head", CubeListBuilder.create().texOffs(48, 36).addBox(-4.0F, -7.0F, -12.0F, 8.0F, 13.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(202, 36).addBox(-3.0F, -2.0F, -15.0F, 6.0F, 7.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(90, 16).addBox(0.0F, -29.0F, -12.0F, 0.0F, 22.0F, 20.0F, new CubeDeformation(0.01F))
                .texOffs(60, 114).addBox(-4.0F, -7.0F, -12.0F, 8.0F, 13.0F, 12.0F, new CubeDeformation(0.25F))
                .texOffs(44, 96).addBox(-3.0F, -2.0F, -15.0F, 6.0F, 7.0F, 3.0F, new CubeDeformation(0.25F))
                .texOffs(66, 96).addBox(-6.0F, 1.0F, -14.0F, 12.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(96, 96).addBox(6.1F, 0.0F, -15.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(96, 96).mirror().addBox(-6.1F, 0.0F, -15.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(110, 100).addBox(6.3F, -16.0F, -14.0F, 0.0F, 19.0F, 23.0F, new CubeDeformation(0.01F))
                .texOffs(110, 100).mirror().addBox(-6.3F, -16.0F, -14.0F, 0.0F, 19.0F, 23.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 0.0F, -52.0F));

        PartDefinition left_eyeBall = head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(98, 73).addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)), PartPose.offset(4.0F, -4.5F, -8.5F));

        PartDefinition right_eyeBall = head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(98, 73).mirror().addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-4.0F, -4.5F, -8.5F));

        PartDefinition left_Fin = head.addOrReplaceChild("left_Fin", CubeListBuilder.create().texOffs(35, 76).addBox(0.0F, 0.0F, -1.0F, 3.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(4.0F, 3.0F, -1.0F));

        PartDefinition right_Fin = head.addOrReplaceChild("right_Fin", CubeListBuilder.create().texOffs(35, 76).mirror().addBox(-3.0F, 0.0F, -1.0F, 3.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-4.0F, 3.0F, -1.0F));

        PartDefinition body_0 = head.addOrReplaceChild("body_0", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -7.0F, 0.0F, 7.0F, 14.0F, 20.0F, new CubeDeformation(0.0F))
                .texOffs(70, 45).addBox(0.0F, -12.0F, 0.0F, 0.0F, 5.0F, 20.0F, new CubeDeformation(0.01F))
                .texOffs(0, 96).addBox(-5.5F, -12.0F, 9.0F, 11.0F, 5.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(0, 114).addBox(-3.5F, -7.0F, 0.0F, 7.0F, 14.0F, 20.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body_1 = body_0.addOrReplaceChild("body_1", CubeListBuilder.create().texOffs(56, 0).addBox(-3.5F, -7.0F, 0.0F, 7.0F, 13.0F, 20.0F, new CubeDeformation(0.0F))
                .texOffs(112, 45).addBox(0.0F, -11.0F, 0.0F, 0.0F, 4.0F, 20.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 20.0F));

        PartDefinition body_2 = body_1.addOrReplaceChild("body_2", CubeListBuilder.create().texOffs(112, 0).addBox(-3.0F, -6.5F, 0.0F, 6.0F, 12.0F, 20.0F, new CubeDeformation(0.0F))
                .texOffs(154, 45).addBox(0.0F, -10.5F, 0.0F, 0.0F, 4.0F, 20.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -0.5F, 20.0F));

        PartDefinition body_3 = body_2.addOrReplaceChild("body_3", CubeListBuilder.create().texOffs(166, 0).addBox(-3.0F, -6.0F, 0.0F, 6.0F, 11.0F, 20.0F, new CubeDeformation(0.0F))
                .texOffs(196, 45).addBox(0.0F, -9.0F, 0.0F, 0.0F, 3.0F, 20.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -0.5F, 20.0F));

        PartDefinition body_4 = body_3.addOrReplaceChild("body_4", CubeListBuilder.create().texOffs(0, 36).addBox(-2.5F, -4.5F, 0.0F, 5.0F, 9.0F, 18.0F, new CubeDeformation(0.0F))
                .texOffs(0, 58).addBox(0.0F, -7.5F, 0.0F, 0.0F, 3.0F, 18.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -0.5F, 20.0F));

        PartDefinition body_5 = body_4.addOrReplaceChild("body_5", CubeListBuilder.create().texOffs(132, 36).addBox(-2.5F, -3.5F, 0.0F, 5.0F, 7.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(46, 62).addBox(0.0F, -5.5F, 0.0F, 0.0F, 2.0F, 14.0F, new CubeDeformation(0.01F))
                .texOffs(172, 36).addBox(-2.0F, -1.5F, 14.0F, 4.0F, 4.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(76, 66).addBox(0.0F, -3.5F, 14.0F, 0.0F, 2.0F, 10.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 18.0F));

        PartDefinition left_fin_2 = body_0.addOrReplaceChild("left_fin_2", CubeListBuilder.create().texOffs(0, 31).addBox(0.0F, 0.0F, 0.0F, 0.0F, 9.0F, 34.0F, new CubeDeformation(0.01F)), PartPose.offset(1.5F, 7.0F, 2.0F));

        PartDefinition right_fin_2 = body_0.addOrReplaceChild("right_fin_2", CubeListBuilder.create().texOffs(0, 31).mirror().addBox(0.0F, 0.0F, 0.0F, 0.0F, 9.0F, 34.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-1.5F, 7.0F, 2.0F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return switch (index) {
            case 1 -> OarfishAnimations.ATTACK_1;
            case 2 -> OarfishAnimations.ATTACK_2;
            case 3 -> OarfishAnimations.ATTACK_3;
            default -> null;
        };
    }

    @Override
    public void setupAnim(T oarfish, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float pt = Mth.clamp(ageInTicks - oarfish.tickCount, 0f, 1f);

        float upright = 1f - smoothStep(oarfish.coilBlend(pt));
        if (Math.abs(externalRiderPitch) > 0.01f) this.ALL2.xRot = externalRiderPitch * upright * Mth.DEG_TO_RAD;
        if (Math.abs(externalBankRoll) > 0.01f) this.ALL2.zRot = externalBankRoll * upright * Mth.DEG_TO_RAD;

        OWSedationAnimationSet sedationSet = oarfish.isSedatedOnLand() ? SEDATION_LAND : SEDATION;
        float sedation = OWSedationAnimator.weight(oarfish, sedationSet, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(oarfish, limbSwingAmount, ageInTicks, pt, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, oarfish, sedationSet, ageInTicks);
        this.driftTail(oarfish, pt, 1f - sedation);

        if (oarfish.isBaby()) {
            float headScale = 1.4f - 0.4f * oarfish.getMaturationPercentage() / 100f;
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(oarfish);
    }

    private void setupAwakeAnim(T oarfish, float limbSwingAmount, float ageInTicks, float pt, float netHeadYaw, float headPitch) {
        long time = (long) (ageInTicks * 50f);

        if (oarfish.transitionIdleSit.isStarted()) {
            this.animate(oarfish.transitionIdleSit, OarfishAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }
        if (oarfish.transitionSitIdle.isStarted()) {
            this.animate(oarfish.transitionSitIdle, OarfishAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }
        if (oarfish.isSitting()) {
            this.animate(oarfish.sittingAnimationState, OarfishAnimations.SIT, ageInTicks, 1.0f);
            return;
        }
        if (oarfish.isStranded()) {
            KeyframeAnimations.animate(this, OarfishAnimations.MISC_FLOP, time, 1.0f, ANIM_VECTOR);
            return;
        }

        float coil = smoothStep(oarfish.coilBlend(pt));
        this.animateWeighted(oarfish.coilAnimationState, OarfishAnimations.COIL, ageInTicks, 1.0f, coil);
        this.animateWeighted(oarfish.coilSqueezeAnimationState, OarfishAnimations.COIL_SQUEEZE, ageInTicks, 1.0f, coil);
        float free = 1f - coil;
        if (free <= 0.001f) return;

        this.applyHeadRotation(netHeadYaw * free, headPitch * free);

        float moving = smoothStep(Math.min(limbSwingAmount * MOVING_WEIGHT_FACTOR, 1f));
        float fast = smoothStep(oarfish.runBlend(pt));
        float idle = 1f - moving;

        if (idle * free > 0.001f) KeyframeAnimations.animate(this, OarfishAnimations.MISC_IDLE, time, idle * free, ANIM_VECTOR);
        if (moving * (1f - fast) * free > 0.001f) KeyframeAnimations.animate(this, OarfishAnimations.MOVE_SWIM, time, moving * (1f - fast) * free, ANIM_VECTOR);
        if (moving * fast * free > 0.001f) KeyframeAnimations.animate(this, OarfishAnimations.MOVE_SWIM_FAST, time, moving * fast * free, ANIM_VECTOR);

        this.animateCombos(oarfish, ageInTicks);
        this.animateWeighted(oarfish.tsunamiAnimationState, OarfishAnimations.TSUNAMI, ageInTicks, 1.0f, free);
    }

    private void driftTail(T oarfish, float pt, float strength) {
        if (strength <= 0.001f) return;
        ModelPart[] chain = {this.body_0, this.body_1, this.body_2, this.body_3, this.body_4, this.body_5};
        float parentPitch = 0f;
        float parentYaw = 0f;
        for (int level = 0; level < OarfishEntity.TAIL_DRIFT_LEVELS; level++) {
            float pitch = oarfish.tailDriftPitch(level, pt) * strength;
            float yaw = oarfish.tailDriftYaw(level, pt) * strength;
            chain[level].xRot += pitch - parentPitch;
            chain[level].yRot += yaw - parentYaw;
            parentPitch = pitch;
            parentYaw = yaw;
        }
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        float yaw = Mth.clamp(netHeadYaw, -20f, 20f) * 0.25f * Mth.DEG_TO_RAD;
        float pitch = Mth.clamp(headPitch, -10f, 10f) * 0.25f * Mth.DEG_TO_RAD;
        this.head.yRot += yaw;
        this.head.xRot += pitch;
        this.body_0.yRot -= yaw;
        this.body_0.xRot -= pitch;
    }

    private static float smoothStep(float t) {
        float u = Mth.clamp(t, 0f, 1f);
        return u * u * (3f - 2f * u);
    }

    private void captureBodyState(OarfishEntity oarfish) {
        if (!oarfish.level().isClientSide()) return;
        oarfish.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.head.zRot));
        oarfish.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.head.xRot + this.body_0.xRot));

        PoseStack bones = new PoseStack();
        this.ALL2.translateAndRotate(bones);
        this.ALL.translateAndRotate(bones);
        this.head.translateAndRotate(bones);
        captureSegment(oarfish, 0, bones.last().pose());

        this.body_0.translateAndRotate(bones);
        oarfish.boneMatrix = new Matrix4f(bones.last().pose());

        ModelPart[] chain = {this.body_1, this.body_2, this.body_3, this.body_4, this.body_5};
        for (int segment = 1; segment < OarfishEntity.SEGMENT_COUNT; segment++) {
            chain[segment - 1].translateAndRotate(bones);
            captureSegment(oarfish, segment, bones.last().pose());
        }
        oarfish.liveBoneBoxTick = oarfish.tickCount;
    }

    private static void captureSegment(OarfishEntity oarfish, int segment, Matrix4f pose) {
        for (int part = 0; part < OarfishEntity.BONE_COUNT; part++) {
            if (OarfishEntity.PART_SEGMENTS[part] == segment) captureBoneBox(oarfish.liveBoneBoxes[part], pose, OarfishEntity.PART_BOXES[part], true);
        }
    }

    private static void captureBoneBox(float[] out, Matrix4f pose, float[] local, boolean reset) {
        if (reset) {
            out[0] = out[1] = out[2] = Float.MAX_VALUE;
            out[3] = out[4] = out[5] = -Float.MAX_VALUE;
        }
        Vector3f corner = new Vector3f();
        for (int i = 0; i < 8; i++) {
            corner.set(((i & 1) == 0 ? local[0] : local[3]) / 16f, ((i & 2) == 0 ? local[1] : local[4]) / 16f, ((i & 4) == 0 ? local[2] : local[5]) / 16f);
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

    @Override
    public ModelPart root() {
        return this.ALL2;
    }

    public void copyPoseFrom(OarfishModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.head.copyFrom(src.head);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.left_Fin.copyFrom(src.left_Fin);
        this.right_Fin.copyFrom(src.right_Fin);
        this.body_0.copyFrom(src.body_0);
        this.body_1.copyFrom(src.body_1);
        this.body_2.copyFrom(src.body_2);
        this.body_3.copyFrom(src.body_3);
        this.body_4.copyFrom(src.body_4);
        this.body_5.copyFrom(src.body_5);
        this.left_fin_2.copyFrom(src.left_fin_2);
        this.right_fin_2.copyFrom(src.right_fin_2);
    }
}
