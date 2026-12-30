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
import net.tiew.operationWild.entity.animals.terrestrial.MooseEntity;
import net.tiew.operationWild.entity.client.animation.MooseAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class MooseModel<T extends MooseEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "moose_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/elephant/elephant_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float MOVE_WEIGHT_FACTOR = 4.0f;
    private static final float COMBO_SPEED = 1.1f;
    private static final float HEAD_YAW_LIMIT = 45f;
    private static final float HEAD_PITCH_LIMIT = 30f;
    private static final float NECK_SHARE = 0.4f;
    private static final float BABY_HEAD_SCALE = 1.35f;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(MooseAnimations.SEDATED_FALL, MooseAnimations.SEDATED_REST, MooseAnimations.SEDATED_WAKE);
    private static final Vector3f ANIM_VECTOR = new Vector3f();

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart mouth_Down;
    private final ModelPart dewlap;
    private final ModelPart left_ear;
    private final ModelPart right_ear;
    private final ModelPart left_antler;
    private final ModelPart right_antler;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart tail;
    private final ModelPart left_arm;
    private final ModelPart right_arm;
    private final ModelPart left_leg;
    private final ModelPart right_leg;
    private final ModelPart mainFlag;
    private final ModelPart flag;

    public MooseModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.mouth_Down = this.head.getChild("mouth_Down");
        this.dewlap = this.head.getChild("dewlap");
        this.left_ear = this.head.getChild("left_ear");
        this.right_ear = this.head.getChild("right_ear");
        this.left_antler = this.head.getChild("left_antler");
        this.right_antler = this.head.getChild("right_antler");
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

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -10.0F, -15.0F, 16.0F, 20.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(64, 0).addBox(-7.0F, -7.0F, 1.0F, 14.0F, 16.0F, 15.0F, new CubeDeformation(0.0F))
                .texOffs(0, 70).addBox(-5.0F, -13.0F, -13.0F, 10.0F, 3.0F, 13.0F, new CubeDeformation(0.0F))
                .texOffs(0, 90).addBox(-8.0F, -10.0F, -15.0F, 16.0F, 20.0F, 16.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, -20.0F, 1.0F));

        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(122, 0).addBox(-5.0F, -6.0F, -8.0F, 10.0F, 13.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, -14.0F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(158, 0).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 9.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(192, 0).addBox(-3.5F, -1.0F, -20.0F, 7.0F, 8.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(70, 90).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 9.0F, 9.0F, new CubeDeformation(0.25F))
                .texOffs(110, 90).addBox(-3.5F, -1.0F, -20.0F, 7.0F, 8.0F, 11.0F, new CubeDeformation(0.25F))
                .texOffs(50, 70).addBox(-5.5F, 6.0F, -12.0F, 11.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(80, 70).addBox(5.6F, 5.0F, -13.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(80, 70).mirror().addBox(-5.6F, 5.0F, -13.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(150, 90).addBox(5.8F, -12.0F, -12.0F, 0.0F, 20.0F, 20.0F, new CubeDeformation(0.01F))
                .texOffs(150, 90).mirror().addBox(-5.8F, -12.0F, -12.0F, 0.0F, 20.0F, 20.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, -1.0F, -7.0F));

        head.addOrReplaceChild("mouth_Down", CubeListBuilder.create().texOffs(0, 36).addBox(-2.5F, 1.0F, -10.0F, 5.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 6.0F, -8.0F));

        head.addOrReplaceChild("dewlap", CubeListBuilder.create().texOffs(30, 36).addBox(0.0F, 0.0F, -3.0F, 0.0F, 10.0F, 6.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 5.0F, -3.0F));

        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(42, 36).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, -2.0F, -1.5F, 0.0F, 0.0F, 0.6632F));

        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(42, 36).mirror().addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-3.5F, -2.0F, -1.5F, 0.0F, 0.0F, -0.6632F));

        head.addOrReplaceChild("left_antler", CubeListBuilder.create().texOffs(50, 36).addBox(0.0F, -0.5F, -7.0F, 17.0F, 0.0F, 17.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(2.5F, -3.5F, -4.0F, 0.6981F, 0.1396F, -0.5236F));

        head.addOrReplaceChild("right_antler", CubeListBuilder.create().texOffs(50, 36).mirror().addBox(-17.0F, -0.5F, -7.0F, 17.0F, 0.0F, 17.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-2.5F, -3.5F, -4.0F, 0.6981F, -0.1396F, 0.5236F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(166, 36).addBox(0.0F, -0.5F, -1.0F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)), PartPose.offset(4.0F, -1.5F, -7.0F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(166, 36).mirror().addBox(0.0F, -0.5F, -1.0F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-4.0F, -1.5F, -7.0F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(158, 36).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -5.0F, 16.0F));

        ALL.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(118, 36).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 20.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, -12.0F, -9.0F));

        ALL.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(118, 36).mirror().addBox(-2.5F, 0.0F, -3.0F, 5.0F, 20.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-5.0F, -12.0F, -9.0F));

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(138, 36).addBox(-2.5F, 0.0F, -2.0F, 5.0F, 21.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, -13.0F, 12.0F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(138, 36).mirror().addBox(-2.5F, 0.0F, -2.0F, 5.0F, 21.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-4.0F, -13.0F, 12.0F));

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
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(4.5F, -7.3F, 9.0F));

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
            case 1 -> MooseAnimations.ATTACK_STRIKE;
            case 2 -> MooseAnimations.ATTACK_STRIKE_2;
            case 3 -> MooseAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return COMBO_SPEED;
    }

    @Override
    public void setupAnim(T moose, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(moose, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(moose, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, moose, SEDATION, ageInTicks);
        this.head.xRot += moose.getSedatedHeadNod(ageInTicks) * sedation;

        if (moose.isBaby()) {
            float maturationPercent = (float) moose.getMaturationPercentage() / 100f;
            float headScale = Mth.lerp(maturationPercent, BABY_HEAD_SCALE, 1f);

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(moose);
    }

    private void setupAwakeAnim(T moose, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (moose.napInState.isStarted()) {
            this.animate(moose.napInState, MooseAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (moose.napOutState.isStarted()) {
            this.animate(moose.napOutState, MooseAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (moose.isRestPosed()) {
            this.animate(moose.restAnimationState, MooseAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);

        animateCombos(moose, ageInTicks);

        if (moose.transitionSitIdle.isStarted()) {
            this.animate(moose.transitionSitIdle, MooseAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (moose.transitionIdleSit.isStarted()) {
            this.animate(moose.transitionIdleSit, MooseAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (moose.isSitting()) {
            this.animate(moose.sittingAnimationState, MooseAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float swim = swimWeight(moose, ageInTicks);
        float ground = 1f - swim;
        float moving = Math.min(1f, limbSwingAmount * MOVE_WEIGHT_FACTOR) * ground;

        this.animateWeighted(moose.idleAnimationState, MooseAnimations.MISC_IDLE, ageInTicks, 1.0f, ground - moving);
        this.animateWeighted(moose.idleGestureAnimationState, MooseAnimations.MISC_IDLE_2, ageInTicks, 1.0f, ground);
        this.animateWeighted(moose.bellowAnimationState, MooseAnimations.MISC_BELLOW, ageInTicks, 1.0f, ground);

        float pt = Mth.clamp(ageInTicks - moose.tickCount, 0f, 1f);
        float run = smoothStep(moose.runBlend(pt));
        double gait = moose.gait(pt);
        animateGait(MooseAnimations.MOVE_WALK, gait * MooseEntity.WALK_MS_PER_BLOCK, moving * (1f - run));
        animateGait(MooseAnimations.MOVE_RUN, gait * MooseEntity.RUN_MS_PER_BLOCK, moving * run);

        animateSwim(moose, MooseAnimations.SWIM, ageInTicks, swim);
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

    private void captureBodyState(MooseEntity moose) {
        if (!moose.level().isClientSide()) return;
        moose.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        moose.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));

        PoseStack bones = new PoseStack();
        this.ALL2.translateAndRotate(bones);
        this.ALL.translateAndRotate(bones);
        this.body.translateAndRotate(bones);
        moose.boneMatrix = new Matrix4f(bones.last().pose());
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        float yaw = Mth.clamp(netHeadYaw, -HEAD_YAW_LIMIT, HEAD_YAW_LIMIT) * Mth.DEG_TO_RAD;
        float pitch = Mth.clamp(headPitch, -HEAD_PITCH_LIMIT, HEAD_PITCH_LIMIT) * Mth.DEG_TO_RAD;
        this.neck.yRot += yaw * NECK_SHARE;
        this.neck.xRot += pitch * NECK_SHARE;
        this.head.yRot += yaw * (1f - NECK_SHARE);
        this.head.xRot += pitch * (1f - NECK_SHARE);
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }

    public void copyPoseFrom(MooseModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.neck.copyFrom(src.neck);
        this.head.copyFrom(src.head);
        this.mouth_Down.copyFrom(src.mouth_Down);
        this.dewlap.copyFrom(src.dewlap);
        this.left_ear.copyFrom(src.left_ear);
        this.right_ear.copyFrom(src.right_ear);
        this.left_antler.copyFrom(src.left_antler);
        this.right_antler.copyFrom(src.right_antler);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.tail.copyFrom(src.tail);
        this.left_arm.copyFrom(src.left_arm);
        this.right_arm.copyFrom(src.right_arm);
        this.left_leg.copyFrom(src.left_leg);
        this.right_leg.copyFrom(src.right_leg);
    }
}
