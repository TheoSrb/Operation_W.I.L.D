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
import net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity;
import net.tiew.operationWild.entity.client.animation.BuffaloAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class BuffaloModel<T extends BuffaloEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "buffalo_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/elephant/elephant_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float MOVE_WEIGHT_FACTOR = 4.0f;
    private static final float COMBO_SPEED = 1.1f;
    private static final float HEAD_YAW_LIMIT = 35f;
    private static final float HEAD_PITCH_LIMIT = 25f;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(BuffaloAnimations.SEDATED_FALL, BuffaloAnimations.SEDATED_REST, BuffaloAnimations.SEDATED_WAKE);
    private static final Vector3f ANIM_VECTOR = new Vector3f();

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart mouth_Down;
    private final ModelPart left_ear;
    private final ModelPart right_ear;
    private final ModelPart left_horn;
    private final ModelPart right_horn;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart tail;
    private final ModelPart left_arm;
    private final ModelPart right_arm;
    private final ModelPart left_leg;
    private final ModelPart right_leg;
    private final ModelPart mainFlag;
    private final ModelPart flag;

    public BuffaloModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.head = this.body.getChild("head");
        this.mouth_Down = this.head.getChild("mouth_Down");
        this.left_ear = this.head.getChild("left_ear");
        this.right_ear = this.head.getChild("right_ear");
        this.left_horn = this.head.getChild("left_horn");
        this.right_horn = this.head.getChild("right_horn");
        this.left_eyeBall = this.head.getChild("left_eyeBall");
        this.right_eyeBall = this.head.getChild("right_eyeBall");
        this.tail = this.body.getChild("tail");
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

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -12.0F, -16.0F, 20.0F, 22.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(72, 0).addBox(-9.0F, -9.0F, 0.0F, 18.0F, 18.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(0, 70).addBox(-6.0F, -15.0F, -13.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(0, 70).addBox(-6.0F, -12.0F, 1.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(0, 88).addBox(-10.0F, -12.0F, -16.0F, 20.0F, 22.0F, 16.0F, new CubeDeformation(0.5F))
                .texOffs(0, 128).addBox(-9.0F, -9.0F, 0.0F, 18.0F, 18.0F, 16.0F, new CubeDeformation(0.5F))
                .texOffs(80, 88).addBox(10.75F, -7.0F, -14.0F, 1.0F, 12.0F, 22.0F, new CubeDeformation(0.0F))
                .texOffs(80, 88).mirror().addBox(-11.75F, -7.0F, -14.0F, 1.0F, 12.0F, 22.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, -12.0F, 1.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(140, 0).addBox(-7.0F, -7.0F, -5.0F, 14.0F, 16.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(178, 0).addBox(-5.5F, -3.0F, -15.0F, 11.0F, 13.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(220, 0).addBox(-4.5F, 2.0F, -21.0F, 9.0F, 8.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(32, 38).addBox(-7.0F, -5.0F, -14.0F, 14.0F, 4.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(130, 88).addBox(-7.0F, -7.0F, -5.0F, 14.0F, 16.0F, 5.0F, new CubeDeformation(0.25F))
                .texOffs(130, 112).addBox(-5.5F, -3.0F, -15.0F, 11.0F, 13.0F, 10.0F, new CubeDeformation(0.25F))
                .texOffs(130, 138).addBox(-4.5F, 2.0F, -21.0F, 9.0F, 8.0F, 6.0F, new CubeDeformation(0.25F))
                .texOffs(50, 70).addBox(-7.0F, 9.0F, -17.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(84, 70).addBox(7.1F, 8.0F, -18.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(84, 70).mirror().addBox(-7.1F, 8.0F, -18.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(180, 88).addBox(7.35F, -16.0F, -17.0F, 0.0F, 27.0F, 20.0F, new CubeDeformation(0.01F))
                .texOffs(180, 88).mirror().addBox(-7.35F, -16.0F, -17.0F, 0.0F, 27.0F, 20.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, -1.0F, -16.0F));

        head.addOrReplaceChild("mouth_Down", CubeListBuilder.create().texOffs(0, 38).addBox(-3.5F, 0.0F, -7.0F, 7.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 10.0F, -13.0F));

        head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(74, 38).addBox(0.0F, -1.5F, -2.0F, 7.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(96, 38).addBox(6.0F, -7.5F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.0F, -3.0F, -10.5F, 0.0F, 0.0F, 0.2094F));

        head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(74, 38).mirror().addBox(-7.0F, -1.5F, -2.0F, 7.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(96, 38).mirror().addBox(-9.0F, -7.5F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-7.0F, -3.0F, -10.5F, 0.0F, 0.0F, -0.2094F));

        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(108, 38).addBox(0.0F, 0.0F, -2.0F, 8.0F, 0.0F, 4.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(5.5F, 1.0F, -6.5F, 0.0F, 0.2443F, 0.4189F));

        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(108, 38).mirror().addBox(-8.0F, 0.0F, -2.0F, 8.0F, 0.0F, 4.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-5.5F, 1.0F, -6.5F, 0.0F, -0.2443F, -0.4189F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(204, 38).addBox(0.0F, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.025F)), PartPose.offset(5.5F, 0.0F, -13.0F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(204, 38).mirror().addBox(0.0F, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-5.5F, 0.0F, -13.0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(188, 38).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(192, 38).addBox(-1.5F, 12.0F, 0.5F, 3.0F, 6.0F, 0.0F, new CubeDeformation(0.01F))
                .texOffs(198, 38).addBox(0.0F, 12.0F, -1.0F, 0.0F, 6.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -7.0F, 16.0F));

        ALL.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(132, 38).addBox(-3.5F, 0.0F, -4.0F, 7.0F, 12.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(5.5F, -4.0F, -9.0F));

        ALL.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(132, 38).mirror().addBox(-3.5F, 0.0F, -4.0F, 7.0F, 12.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-5.5F, -4.0F, -9.0F));

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(160, 38).addBox(-4.0F, 0.0F, -3.5F, 7.0F, 13.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, -5.0F, 11.5F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(160, 38).mirror().addBox(-3.0F, 0.0F, -3.5F, 7.0F, 13.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-5.0F, -5.0F, 11.5F));

        addFlagParts(body);

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    public static void addFlagParts(PartDefinition body) {
        PartDefinition mainFlag = body.addOrReplaceChild("mainFlag", CubeListBuilder.create().texOffs(15, 1).addBox(-0.5F, -18.75F, -0.5F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -18.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -6.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(7, 15).addBox(-1.0F, -3.725F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(7, 15).addBox(-1.0F, 0.275F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(0, 8).addBox(-1.0F, -2.725F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F))
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(7.0F, -9.3F, 14.0F));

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
            case 1 -> BuffaloAnimations.ATTACK_STRIKE;
            case 2 -> BuffaloAnimations.ATTACK_STRIKE_2;
            case 3 -> BuffaloAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return COMBO_SPEED;
    }

    @Override
    public void setupAnim(T buffalo, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(buffalo, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(buffalo, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, buffalo, SEDATION, ageInTicks);
        this.head.xRot += buffalo.getSedatedHeadNod(ageInTicks) * sedation;

        captureBodyState(buffalo);
    }

    private void setupAwakeAnim(T buffalo, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (buffalo.napInState.isStarted()) {
            this.animate(buffalo.napInState, BuffaloAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (buffalo.napOutState.isStarted()) {
            this.animate(buffalo.napOutState, BuffaloAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (buffalo.isRestPosed()) {
            this.animate(buffalo.restAnimationState, BuffaloAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);

        animateCombos(buffalo, ageInTicks);

        if (buffalo.transitionSitIdle.isStarted()) {
            this.animate(buffalo.transitionSitIdle, BuffaloAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (buffalo.transitionIdleSit.isStarted()) {
            this.animate(buffalo.transitionIdleSit, BuffaloAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (buffalo.isSitting()) {
            this.animate(buffalo.sittingAnimationState, BuffaloAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float swim = swimWeight(buffalo, ageInTicks);
        float ground = 1f - swim;
        float moving = Math.min(1f, limbSwingAmount * MOVE_WEIGHT_FACTOR) * ground;

        this.animateWeighted(buffalo.idleAnimationState, BuffaloAnimations.MISC_IDLE, ageInTicks, 1.0f, ground - moving);
        this.animateWeighted(buffalo.idleGestureAnimationState, BuffaloAnimations.MISC_IDLE_2, ageInTicks, 1.0f, ground);
        this.animateWeighted(buffalo.bellowAnimationState, BuffaloAnimations.MISC_BELLOW, ageInTicks, 1.0f, ground);

        float pt = Mth.clamp(ageInTicks - buffalo.tickCount, 0f, 1f);
        float run = smoothStep(buffalo.runBlend(pt));
        double gait = buffalo.gait(pt);
        animateGait(BuffaloAnimations.MOVE_WALK, gait * BuffaloEntity.WALK_MS_PER_BLOCK, moving * (1f - run));
        animateGait(BuffaloAnimations.MOVE_RUN, gait * BuffaloEntity.RUN_MS_PER_BLOCK, moving * run);

        animateSwim(buffalo, BuffaloAnimations.SWIM, ageInTicks, swim);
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

    private void captureBodyState(BuffaloEntity buffalo) {
        if (!buffalo.level().isClientSide()) return;
        buffalo.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        buffalo.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));

        PoseStack bones = new PoseStack();
        this.ALL2.translateAndRotate(bones);
        this.ALL.translateAndRotate(bones);
        this.body.translateAndRotate(bones);
        buffalo.boneMatrix = new Matrix4f(bones.last().pose());
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        float yaw = Mth.clamp(netHeadYaw, -HEAD_YAW_LIMIT, HEAD_YAW_LIMIT) * Mth.DEG_TO_RAD;
        float pitch = Mth.clamp(headPitch, -HEAD_PITCH_LIMIT, HEAD_PITCH_LIMIT) * Mth.DEG_TO_RAD;
        this.head.yRot += yaw;
        this.head.xRot += pitch;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }

    public void copyPoseFrom(BuffaloModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.head.copyFrom(src.head);
        this.mouth_Down.copyFrom(src.mouth_Down);
        this.left_ear.copyFrom(src.left_ear);
        this.right_ear.copyFrom(src.right_ear);
        this.left_horn.copyFrom(src.left_horn);
        this.right_horn.copyFrom(src.right_horn);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.tail.copyFrom(src.tail);
        this.left_arm.copyFrom(src.left_arm);
        this.right_arm.copyFrom(src.right_arm);
        this.left_leg.copyFrom(src.left_leg);
        this.right_leg.copyFrom(src.right_leg);
    }
}
