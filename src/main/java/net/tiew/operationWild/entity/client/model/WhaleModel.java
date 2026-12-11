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
import net.minecraft.world.entity.AnimationState;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.WhaleEntity;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import net.tiew.operationWild.entity.client.animation.WhaleAnimations;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class WhaleModel<T extends WhaleEntity> extends OWComboModel<T> implements OWFlagModel, IOWPlatformModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "whale_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/orca/orca_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float COMBO_ANIMATION_SPEED = 1.0f;
    private static final float MOVING_WEIGHT_FACTOR = 3.0f;
    private static final float GESTURE_FADE_MS = 600f;
    private static final float FIN_DRIFT_SWEEP = 0.7f;
    private static final float FIN_DRIFT_FLAP = 0.5f;
    private static final float DECK_TOP_Y = -20f;
    private static final float DECK_CENTER_Z = 4f;
    private static final float[] BODY_BOX = {-17f, -19f, -23f, 17f, 19f, 23f};
    private static final float[] MOUTH_UP_BOX = {-14f, -14f, -44f, 14f, 1f, 0f};
    private static final float[] MOUTH_DOWN_BOX = {-16f, 0f, -46f, 16f, 19f, 0f};
    private static final float[] TAIL_BOX = {-14f, -20f, 0f, 14f, 16f, 36f};
    private static final float[] TAIL2_BOX = {-9f, -10f, 0f, 9f, 10f, 28f};
    private static final float[] FLUKE_BOX = {-30f, -1.5f, -2f, 30f, 1.5f, 19f};
    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(WhaleAnimations.SEDATED_FALL, WhaleAnimations.SEDATED_REST, WhaleAnimations.SEDATED_WAKE);

    public float externalRiderPitch = 0f;
    public float externalBankRoll = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart tail2;
    private final ModelPart fluke;
    private final ModelPart head;
    private final ModelPart mouth_Up;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart mouth_Down;
    private final ModelPart left_Fin;
    private final ModelPart left_fin_2;
    private final ModelPart right_Fin;
    private final ModelPart right_fin_2;
    private final ModelPart mainFlag;
    private final ModelPart flag;

    public WhaleModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.fluke = this.tail2.getChild("fluke");
        this.head = this.body.getChild("head");
        this.mouth_Up = this.head.getChild("mouth_Up");
        this.left_eyeBall = this.mouth_Up.getChild("left_eyeBall");
        this.right_eyeBall = this.mouth_Up.getChild("right_eyeBall");
        this.mouth_Down = this.head.getChild("mouth_Down");
        this.left_Fin = this.body.getChild("left_Fin");
        this.left_fin_2 = this.left_Fin.getChild("left_fin_2");
        this.right_Fin = this.body.getChild("right_Fin");
        this.right_fin_2 = this.right_Fin.getChild("right_fin_2");
        this.mainFlag = this.body.getChild("mainFlag");
        this.flag = this.mainFlag.getChild("flag");
        this.mainFlag.visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 3.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-17.0F, -19.0F, -23.0F, 34.0F, 38.0F, 46.0F, new CubeDeformation(0.0F))
                .texOffs(288, 446).addBox(-24.0F, -20.0F, -28.0F, 48.0F, 2.0F, 64.0F, new CubeDeformation(0.0F))
                .texOffs(225, 85).addBox(-7.0F, -21.0F, -22.0F, 14.0F, 2.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(467, 0).addBox(-7.0F, -33.0F, -10.0F, 14.0F, 14.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(278, 85).addBox(-14.0F, -21.0F, -6.0F, 12.0F, 2.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(278, 85).mirror().addBox(2.0F, -21.0F, -6.0F, 12.0F, 2.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(467, 17).addBox(-14.0F, -33.0F, 6.0F, 12.0F, 14.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(467, 17).mirror().addBox(2.0F, -33.0F, 6.0F, 12.0F, 14.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(278, 85).addBox(-14.0F, -21.0F, 9.0F, 12.0F, 2.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(278, 85).mirror().addBox(2.0F, -21.0F, 9.0F, 12.0F, 2.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(467, 17).addBox(-14.0F, -33.0F, 21.0F, 12.0F, 14.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(467, 17).mirror().addBox(2.0F, -33.0F, 21.0F, 12.0F, 14.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(177, 0).addBox(-17.0F, -19.0F, -23.0F, 34.0F, 38.0F, 46.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 88).addBox(-14.0F, -15.0F, 0.0F, 28.0F, 31.0F, 36.0F, new CubeDeformation(0.0F))
                .texOffs(230, 136).addBox(-2.0F, -20.0F, 11.0F, 4.0F, 5.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(338, 0).addBox(-14.0F, -15.0F, 0.0F, 28.0F, 31.0F, 36.0F, new CubeDeformation(0.5F))
                .texOffs(467, 34).addBox(-2.0F, -17.0F, 11.0F, 4.0F, 2.0F, 11.0F, new CubeDeformation(0.3F)), PartPose.offset(0.0F, -1.0F, 23.0F));

        PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(132, 88).addBox(-9.0F, -10.0F, 0.0F, 18.0F, 20.0F, 28.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 36.0F));

        PartDefinition fluke = tail2.addOrReplaceChild("fluke", CubeListBuilder.create().texOffs(96, 224).addBox(-7.0F, -1.5F, -2.0F, 14.0F, 3.0F, 15.0F, new CubeDeformation(0.0F))
                .texOffs(0, 224).addBox(2.0F, -1.0F, 1.0F, 28.0F, 2.0F, 18.0F, new CubeDeformation(0.0F))
                .texOffs(0, 224).mirror().addBox(-30.0F, -1.0F, 1.0F, 28.0F, 2.0F, 18.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 28.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 85).addBox(-18.0F, -0.5F, -22.0F, 36.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(161, 0).addBox(18.1F, -1.5F, -23.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(161, 0).mirror().addBox(-18.1F, -1.5F, -23.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(305, 128).addBox(18.3F, -26.5F, -22.0F, 0.0F, 28.0F, 28.0F, new CubeDeformation(0.01F))
                .texOffs(305, 128).mirror().addBox(-18.3F, -26.5F, -22.0F, 0.0F, 28.0F, 28.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 1.5F, -23.0F));

        PartDefinition mouth_Up = head.addOrReplaceChild("mouth_Up", CubeListBuilder.create().texOffs(160, 156).addBox(-14.0F, -14.0F, -44.0F, 28.0F, 15.0F, 44.0F, new CubeDeformation(0.0F))
                .texOffs(0, 256).addBox(11.5F, 1.0F, -42.0F, 0.0F, 6.0F, 38.0F, new CubeDeformation(0.05F))
                .texOffs(0, 256).mirror().addBox(-11.5F, 1.0F, -42.0F, 0.0F, 6.0F, 38.0F, new CubeDeformation(0.05F)).mirror(false)
                .texOffs(0, 304).addBox(-11.5F, 1.0F, -42.0F, 23.0F, 6.0F, 0.0F, new CubeDeformation(0.05F))
                .texOffs(338, 68).addBox(-14.0F, -14.0F, -44.0F, 28.0F, 15.0F, 44.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, -0.5F, 0.0F));

        PartDefinition left_eyeBall = mouth_Up.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(170, 0).addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)), PartPose.offset(14.0F, -4.5F, -7.5F));

        PartDefinition right_eyeBall = mouth_Up.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(170, 0).mirror().addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-14.0F, -4.5F, -7.5F));

        PartDefinition mouth_Down = head.addOrReplaceChild("mouth_Down", CubeListBuilder.create().texOffs(0, 156).addBox(-16.0F, 0.0F, -46.0F, 32.0F, 19.0F, 46.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.5F, 0.0F));

        PartDefinition left_Fin = body.addOrReplaceChild("left_Fin", CubeListBuilder.create().texOffs(230, 100).addBox(-1.0F, -1.0F, -7.0F, 27.0F, 2.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offset(17.0F, 11.0F, -12.0F));

        PartDefinition left_fin_2 = left_Fin.addOrReplaceChild("left_fin_2", CubeListBuilder.create().texOffs(230, 120).addBox(0.0F, -1.0F, -5.5F, 24.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(26.0F, 0.0F, 0.0F));

        PartDefinition right_Fin = body.addOrReplaceChild("right_Fin", CubeListBuilder.create().texOffs(230, 100).mirror().addBox(-26.0F, -1.0F, -7.0F, 27.0F, 2.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-17.0F, 11.0F, -12.0F));

        PartDefinition right_fin_2 = right_Fin.addOrReplaceChild("right_fin_2", CubeListBuilder.create().texOffs(230, 120).mirror().addBox(-24.0F, -1.0F, -5.5F, 24.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-26.0F, 0.0F, 0.0F));

        addFlagParts(body);

        return LayerDefinition.create(meshdefinition, 512, 512);
    }

    public static void addFlagParts(PartDefinition body) {
        PartDefinition mainFlag = body.addOrReplaceChild("mainFlag", CubeListBuilder.create().texOffs(55, 288).addBox(-0.5F, -18.75F, -0.5F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(60, 287).addBox(-0.5F, -18.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(60, 287).addBox(-0.5F, -6.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(47, 302).addBox(-1.0F, -3.725F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(47, 302).addBox(-1.0F, 0.275F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(40, 295).addBox(-1.0F, -2.725F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F))
                .texOffs(40, 287).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(18.0F, -21.25F, 30.0F));

        mainFlag.addOrReplaceChild("flag", CubeListBuilder.create().texOffs(7, 240).addBox(0.0F, -5.75F, 0.5F, 0.0F, 11.0F, 19.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -12.0F, 0.0F));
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
    public void translateToPlatformDeck(PoseStack poseStack) {
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        poseStack.translate(0.0, DECK_TOP_Y / 16.0, DECK_CENTER_Z / 16.0);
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
            case 1 -> WhaleAnimations.ATTACK_STRIKE;
            case 2 -> WhaleAnimations.ATTACK_STRIKE_2;
            case 3 -> WhaleAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return switch (index) {
            case 1 -> 0.9f;
            case 2 -> 1.0f;
            case 3 -> 1.1f;
            default -> 1.0f;
        };
    }

    @Override
    public void setupAnim(T whale, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.mainFlag.visible = false;

        if (Math.abs(externalRiderPitch) > 0.01f) this.ALL2.xRot = externalRiderPitch * Mth.DEG_TO_RAD;
        if (Math.abs(externalBankRoll) > 0.01f) this.ALL2.zRot = externalBankRoll * Mth.DEG_TO_RAD;

        float sedation = OWSedationAnimator.weight(whale, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(whale, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, whale, SEDATION, ageInTicks);
        this.driftTail(whale, Mth.clamp(ageInTicks - whale.tickCount, 0f, 1f), 1f - sedation);
        this.head.xRot += whale.getSedatedHeadNod(ageInTicks) * sedation;

        if (whale.isBaby()) {
            float maturationPercent = (float) whale.getMaturationPercentage() / 100f;
            float headScale = 1.4f - 0.4f * maturationPercent;
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(whale);
    }

    private void setupAwakeAnim(T whale, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float pt = Mth.clamp(ageInTicks - whale.tickCount, 0f, 1f);
        long time = (long) (ageInTicks * 50f);

        if (whale.transitionIdleSit.isStarted()) {
            this.animate(whale.transitionIdleSit, WhaleAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }
        if (whale.transitionSitIdle.isStarted()) {
            this.animate(whale.transitionSitIdle, WhaleAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }
        if (whale.isSitting()) {
            this.animate(whale.sittingAnimationState, WhaleAnimations.SIT, ageInTicks, 1.0f);
            return;
        }
        if (whale.napInState.isStarted()) {
            this.animate(whale.napInState, WhaleAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }
        if (whale.isRestPosed() || (whale.isSleeping() && !whale.hasSedationAnimations())) {
            KeyframeAnimations.animate(this, WhaleAnimations.NAP, time, 1.0f, ANIM_VECTOR);
            return;
        }
        if (whale.napOutState.isStarted()) {
            this.animate(whale.napOutState, WhaleAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);

        float moving = smoothStep(Math.min(limbSwingAmount * MOVING_WEIGHT_FACTOR, 1f));
        float fast = smoothStep(whale.runBlend(pt));
        float idle = 1f - moving;

        if (idle > 0.001f) {
            KeyframeAnimations.animate(this, WhaleAnimations.MISC_IDLE, time, idle, ANIM_VECTOR);
            animateGesture(whale.idleGestureAnimationState, WhaleAnimations.MISC_IDLE_2, ageInTicks, idle);
            animateGesture(whale.feedGestureAnimationState, WhaleAnimations.MISC_FEED, ageInTicks, idle);
        }
        if (moving * (1f - fast) > 0.001f) {
            KeyframeAnimations.animate(this, WhaleAnimations.MOVE_SWIM, time, moving * (1f - fast), ANIM_VECTOR);
        }
        if (moving * fast > 0.001f) {
            KeyframeAnimations.animate(this, WhaleAnimations.MOVE_SWIM_FAST, time, moving * fast, ANIM_VECTOR);
        }

        animateCombos(whale, ageInTicks, COMBO_ANIMATION_SPEED);
        applySiphon(whale, pt, ageInTicks);
    }

    private void applySiphon(T whale, float pt, float ageInTicks) {
        float open = whale.getSiphonOpen(pt);
        float pouch = whale.getSiphonPouch(pt);
        if (open <= 0.001f && pouch <= 0.001f) return;
        float flutter = open * 0.035f * Mth.sin(ageInTicks * 0.9f);
        this.mouth_Down.xRot += open * 34f * Mth.DEG_TO_RAD + flutter;
        this.mouth_Up.xRot -= open * 12f * Mth.DEG_TO_RAD;
        this.head.xRot -= open * 5f * Mth.DEG_TO_RAD;
        this.mouth_Down.yScale *= 1f + pouch;
        this.mouth_Down.xScale *= 1f + pouch * 0.18f;
        this.left_Fin.zRot += open * 0.14f;
        this.right_Fin.zRot -= open * 0.14f;
    }

    private void driftTail(T whale, float pt, float strength) {
        if (strength <= 0.001f) return;
        float pitch0 = whale.tailDriftPitch(0, pt) * strength;
        float yaw0 = whale.tailDriftYaw(0, pt) * strength;
        float pitch1 = whale.tailDriftPitch(1, pt) * strength;
        float yaw1 = whale.tailDriftYaw(1, pt) * strength;
        float pitch2 = whale.tailDriftPitch(2, pt) * strength;
        float yaw2 = whale.tailDriftYaw(2, pt) * strength;

        this.tail.xRot += pitch0;
        this.tail.yRot += yaw0;
        this.tail2.xRot += pitch1 - pitch0;
        this.tail2.yRot += yaw1 - yaw0;
        this.fluke.xRot += pitch2 - pitch1;
        this.fluke.yRot += yaw2 - yaw1;

        this.left_Fin.yRot += yaw0 * FIN_DRIFT_SWEEP;
        this.right_Fin.yRot += yaw0 * FIN_DRIFT_SWEEP;
        this.left_fin_2.yRot += (yaw1 - yaw0) * FIN_DRIFT_SWEEP;
        this.right_fin_2.yRot += (yaw1 - yaw0) * FIN_DRIFT_SWEEP;
        this.left_Fin.zRot += pitch0 * FIN_DRIFT_FLAP;
        this.right_Fin.zRot -= pitch0 * FIN_DRIFT_FLAP;
        this.left_fin_2.zRot += (pitch1 - pitch0) * FIN_DRIFT_FLAP;
        this.right_fin_2.zRot -= (pitch1 - pitch0) * FIN_DRIFT_FLAP;
    }

    private void animateGesture(AnimationState state, AnimationDefinition animation, float ageInTicks, float weight) {
        if (!state.isStarted()) return;
        state.updateTime(ageInTicks, 1f);
        long ms = state.getAccumulatedTime();
        long length = (long) (animation.lengthInSeconds() * 1000f);
        if (ms >= length) return;
        float in = Mth.clamp(ms / GESTURE_FADE_MS, 0f, 1f);
        float out = Mth.clamp((length - ms) / GESTURE_FADE_MS, 0f, 1f);
        KeyframeAnimations.animate(this, animation, ms, weight * smoothStep(Math.min(in, out)), ANIM_VECTOR);
    }

    private static float smoothStep(float t) {
        float u = Mth.clamp(t, 0f, 1f);
        return u * u * (3f - 2f * u);
    }

    private void captureBodyState(WhaleEntity whale) {
        if (!whale.level().isClientSide()) return;
        whale.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        whale.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));

        PoseStack bones = new PoseStack();
        this.ALL2.translateAndRotate(bones);
        this.ALL.translateAndRotate(bones);
        this.body.translateAndRotate(bones);
        whale.boneMatrix = new Matrix4f(bones.last().pose());

        captureBoneBox(whale.liveBoneBoxes[WhaleEntity.BONE_BODY], bones.last().pose(), BODY_BOX, true);

        bones.pushPose();
        this.head.translateAndRotate(bones);
        bones.pushPose();
        this.mouth_Up.translateAndRotate(bones);
        captureBoneBox(whale.liveBoneBoxes[WhaleEntity.BONE_HEAD], bones.last().pose(), MOUTH_UP_BOX, true);
        bones.popPose();
        this.mouth_Down.translateAndRotate(bones);
        captureBoneBox(whale.liveBoneBoxes[WhaleEntity.BONE_HEAD], bones.last().pose(), MOUTH_DOWN_BOX, false);
        bones.popPose();

        this.tail.translateAndRotate(bones);
        captureBoneBox(whale.liveBoneBoxes[WhaleEntity.BONE_TAIL], bones.last().pose(), TAIL_BOX, true);
        this.tail2.translateAndRotate(bones);
        captureBoneBox(whale.liveBoneBoxes[WhaleEntity.BONE_TAIL2], bones.last().pose(), TAIL2_BOX, true);
        this.fluke.translateAndRotate(bones);
        captureBoneBox(whale.liveBoneBoxes[WhaleEntity.BONE_FLUKE], bones.last().pose(), FLUKE_BOX, true);

        whale.liveBoneBoxTick = whale.tickCount;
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

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        netHeadYaw = Mth.clamp(netHeadYaw, -20.0F, 20.0F);
        headPitch = Mth.clamp(headPitch, -10.0F, 10.0F);
        this.head.yRot += netHeadYaw * 0.4f * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * 0.4f * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }

    public void copyPoseFrom(WhaleModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.tail.copyFrom(src.tail);
        this.tail2.copyFrom(src.tail2);
        this.fluke.copyFrom(src.fluke);
        this.head.copyFrom(src.head);
        this.mouth_Up.copyFrom(src.mouth_Up);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.mouth_Down.copyFrom(src.mouth_Down);
        this.left_Fin.copyFrom(src.left_Fin);
        this.left_fin_2.copyFrom(src.left_fin_2);
        this.right_Fin.copyFrom(src.right_Fin);
        this.right_fin_2.copyFrom(src.right_fin_2);
    }
}
