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
import net.tiew.operationWild.entity.animals.terrestrial.PorcupineEntity;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import net.tiew.operationWild.entity.client.animation.PorcupineAnimations;
import org.joml.Vector3f;

public class PorcupineModel<T extends PorcupineEntity> extends OWComboModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "porcupine_default"), "main");

    private static final float MOVE_WEIGHT_FACTOR = 5.0f;
    private static final float HEAD_YAW_LIMIT = 40f;
    private static final float HEAD_PITCH_LIMIT = 20f;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(PorcupineAnimations.SEDATED_FALL, PorcupineAnimations.SEDATED_REST, PorcupineAnimations.SEDATED_WAKE);
    private static final Vector3f ANIM_VECTOR = new Vector3f();

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart head;

    public PorcupineModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.head = this.body.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 17.0F, 0.0F));
        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 43).addBox(-4.0F, -3.0F, -6.0F, 8.0F, 7.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(35, 25).addBox(-5.0F, -4.5F, 0.0F, 10.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(29, 44).addBox(-3.0F, -2.5F, -5.0F, 6.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
            .texOffs(52, 44).addBox(-2.0F, -0.5F, -8.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -6.0F));
        PartDefinition left_eyeBall = head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(28, 27).addBox(0.0F, -0.5F, -1.0F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)), PartPose.offset(3.0F, -1.0F, -3.0F));
        PartDefinition right_eyeBall = head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(28, 27).mirror().addBox(0.0F, -0.5F, -1.0F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-3.0F, -1.0F, -3.0F));
        PartDefinition crest = head.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(74, 24).addBox(0.0F, -4.0F, -1.0F, 0.0F, 5.0F, 12.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, -2.0F, -2.0F, 0.6632F, 0.0F, 0.0F));
        PartDefinition left_crest_side = crest.addOrReplaceChild("left_crest_side", CubeListBuilder.create().texOffs(0, 27).addBox(0.0F, -3.0F, 0.0F, 0.0F, 4.0F, 11.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));
        PartDefinition right_crest_side = crest.addOrReplaceChild("right_crest_side", CubeListBuilder.create().texOffs(0, 27).mirror().addBox(0.0F, -3.0F, 0.0F, 0.0F, 4.0F, 11.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));
        PartDefinition quills = body.addOrReplaceChild("quills", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, 3.0F));
        PartDefinition quills_front = quills.addOrReplaceChild("quills_front", CubeListBuilder.create().texOffs(99, 0).addBox(-0.12F, -5.0F, 0.0F, 0.0F, 7.0F, 14.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.9774F, 0.0F, 0.0F));
        PartDefinition left_quill_front = quills_front.addOrReplaceChild("left_quill_front", CubeListBuilder.create().texOffs(99, 22).addBox(0.0F, -5.0F, 0.0F, 0.0F, 7.0F, 13.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2443F));
        PartDefinition right_quill_front = quills_front.addOrReplaceChild("right_quill_front", CubeListBuilder.create().texOffs(99, 22).mirror().addBox(0.0F, -5.0F, 0.0F, 0.0F, 7.0F, 13.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2443F));
        PartDefinition quills_mid = quills.addOrReplaceChild("quills_mid", CubeListBuilder.create().texOffs(35, 0).addBox(0.12F, -5.0F, 0.0F, 0.0F, 8.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 1.0F, 2.0F, 0.5236F, 0.0F, 0.0F));
        PartDefinition left_quill_mid = quills_mid.addOrReplaceChild("left_quill_mid", CubeListBuilder.create().texOffs(68, 0).addBox(0.0F, -5.0F, -1.0F, 0.0F, 8.0F, 15.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(3.2F, 0.0F, 0.0F, 0.0F, 0.1047F, 0.2094F));
        PartDefinition right_quill_mid = quills_mid.addOrReplaceChild("right_quill_mid", CubeListBuilder.create().texOffs(68, 0).mirror().addBox(0.0F, -5.0F, -1.0F, 0.0F, 8.0F, 15.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-3.2F, 0.0F, 0.0F, 0.0F, -0.1047F, -0.2094F));
        PartDefinition left_quill_side = quills.addOrReplaceChild("left_quill_side", CubeListBuilder.create().texOffs(0, 0).addBox(0.1F, -5.0F, 0.0F, 0.0F, 9.0F, 17.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(5.0F, 2.0F, -2.0F, 0.1571F, 0.2269F, 0.1396F));
        PartDefinition right_quill_side = quills.addOrReplaceChild("right_quill_side", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-0.1F, -5.0F, 0.0F, 0.0F, 9.0F, 17.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-5.0F, 2.0F, -2.0F, 0.1571F, -0.2269F, -0.1396F));
        PartDefinition quill_back = quills.addOrReplaceChild("quill_back", CubeListBuilder.create().texOffs(74, 42).addBox(-6.0F, -11.0F, 0.0F, 12.0F, 11.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, -0.733F, 0.0F, 0.0F));
        PartDefinition quill_rump = quills.addOrReplaceChild("quill_rump", CubeListBuilder.create().texOffs(99, 43).addBox(-6.0F, -11.0F, 0.0F, 12.0F, 11.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 1.0F, 5.0F, -1.2566F, 0.0F, 0.0F));
        PartDefinition left_arm = ALL.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(52, 52).addBox(-1.3F, -0.5F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 3.5F, -3.5F));
        PartDefinition right_arm = ALL.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(52, 52).mirror().addBox(-1.7F, -0.5F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-2.5F, 3.5F, -3.5F));
        PartDefinition left_leg = ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(65, 54).addBox(-1.3F, -0.5F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, 3.5F, 5.5F));
        PartDefinition right_leg = ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(65, 54).mirror().addBox(-1.7F, -0.5F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-3.0F, 3.5F, 5.5F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return switch (index) {
            case 1 -> PorcupineAnimations.ATTACK_STRIKE;
            case 2 -> PorcupineAnimations.ATTACK_STRIKE_2;
            case 3 -> PorcupineAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    public void setupAnim(T porcupine, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(porcupine, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(porcupine, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, porcupine, SEDATION, ageInTicks);
        this.head.xRot += porcupine.getSedatedHeadNod(ageInTicks) * sedation;

        if (porcupine.isBaby()) {
            float maturationPercent = (float) porcupine.getMaturationPercentage() / 100f;
            float headScale = 1.35f - 0.35f * maturationPercent;

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(porcupine);
    }

    private void setupAwakeAnim(T porcupine, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (porcupine.napInState.isStarted()) {
            this.animate(porcupine.napInState, PorcupineAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (porcupine.napOutState.isStarted()) {
            this.animate(porcupine.napOutState, PorcupineAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (porcupine.isRestPosed()) {
            this.animate(porcupine.restAnimationState, PorcupineAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(porcupine, netHeadYaw, headPitch);

        animateCombos(porcupine, ageInTicks);

        if (porcupine.transitionSitIdle.isStarted()) {
            this.animate(porcupine.transitionSitIdle, PorcupineAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (porcupine.transitionIdleSit.isStarted()) {
            this.animate(porcupine.transitionIdleSit, PorcupineAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (porcupine.isSitting()) {
            this.animate(porcupine.sittingAnimationState, PorcupineAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float pt = Mth.clamp(ageInTicks - porcupine.tickCount, 0f, 1f);
        float swim = swimWeight(porcupine, ageInTicks);
        float ground = 1f - swim;
        float moving = Math.min(1f, limbSwingAmount * MOVE_WEIGHT_FACTOR) * ground;

        this.animateWeighted(porcupine.idleAnimationState, PorcupineAnimations.MISC_IDLE, ageInTicks, 1.0f, ground - moving);
        this.animateWeighted(porcupine.forageAnimationState, PorcupineAnimations.MISC_FORAGE, ageInTicks, 1.0f, ground - moving);
        this.animateWeighted(porcupine.threatAnimationState, PorcupineAnimations.MISC_THREAT, ageInTicks, 1.0f, ground - moving);

        float run = smoothStep(porcupine.runBlend(pt));
        double gait = porcupine.gait(pt);
        animateGait(PorcupineAnimations.MOVE_WALK, gait, moving * (1f - run));
        animateGait(PorcupineAnimations.MOVE_RUN, gait, moving * run);

        animateSwim(porcupine, PorcupineAnimations.SWIM, ageInTicks, swim);
    }

    private void animateGait(AnimationDefinition animation, double phaseMs, float weight) {
        if (weight <= 0.001f) return;
        long duration = (long) (animation.lengthInSeconds() * 1000f);
        KeyframeAnimations.animate(this, animation, Math.floorMod((long) Math.floor(phaseMs), duration), weight, ANIM_VECTOR);
    }

    private static float smoothStep(float t) {
        float x = Mth.clamp(t, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    private void captureBodyState(PorcupineEntity porcupine) {
        if (!porcupine.level().isClientSide()) return;
        porcupine.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        porcupine.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    private void applyHeadRotation(T porcupine, float netHeadYaw, float headPitch) {
        if (porcupine.isCombo()) return;
        this.head.yRot += Mth.clamp(netHeadYaw, -HEAD_YAW_LIMIT, HEAD_YAW_LIMIT) * Mth.DEG_TO_RAD;
        this.head.xRot += Mth.clamp(headPitch, -HEAD_PITCH_LIMIT, HEAD_PITCH_LIMIT) * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }
}
