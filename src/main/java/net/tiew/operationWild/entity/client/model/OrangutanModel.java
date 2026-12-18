package net.tiew.operationWild.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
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
import net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity;
import net.tiew.operationWild.entity.client.animation.OrangutanAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class OrangutanModel<T extends OrangutanEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "orangutan_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/elephant/elephant_flag.png");
    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float WALK_ANIM_SPEED = 3.0f;
    private static final float RUN_ANIM_SPEED = 1.15f;
    private static final float WALK_WEIGHT_FACTOR = 4.0f;
    private static final float RUN_WEIGHT_FACTOR = 1.25f;
    private static final long WALK_STEP_LEFT_MS = 1167L;
    private static final long WALK_STEP_RIGHT_MS = 167L;
    private static final long RUN_STEP_LEFT_MS = 375L;
    private static final long RUN_STEP_RIGHT_MS = 333L;
    private static final float GESTURE_FADE_MS = 220f;
    private static final float COMBO_SPEED = 1.2f;
    private static final float MANTLE_FADE_MS = 100f;
    private static final float LEAP_CHARGE_FADE_MS = 150f;
    private static final double MOUTH_ITEM_DROP = 0.30D;
    private static final double MOUTH_ITEM_FORWARD = -0.50D;
    private static final float MOUTH_ITEM_SCALE = 0.9f;
    private static final float RIDER_UPRIGHT_FACTOR = 0.75f;
    private static final float SLIDE_DROP = 4.0f;
    private static final float SLIDE_LEAN_BACK = -0.26f;
    private static final float SLIDE_BANK = 0.28f;
    private static final float SLIDE_DRIFT = 0.18f;
    private static final float SLIDE_ARM_LIFT = -1.15f;
    private static final float SLIDE_ARM_DRAG = -0.55f;
    private static final float SLIDE_LEG_FORWARD = -1.05f;
    private static final float SLIDE_SWAY_RATE = 0.28f;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(OrangutanAnimations.SEDATED_FALL, OrangutanAnimations.SEDATED_REST, OrangutanAnimations.SEDATED_WAKE);
    private static final Vector3f ANIM_VECTOR = new Vector3f();

    public float externalBankRoll = 0f;

    private float prevLimbSwing = 0f;
    private float flipXRot = 0f;
    private float flipZRot = 0f;
    private float riderUpright = 0f;
    private OrangutanEntity mouthCarrier;
    private MultiBufferSource mouthBuffers;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart left_arm;
    private final ModelPart right_arm;
    private final ModelPart left_leg;
    private final ModelPart right_leg;
    private final ModelPart mainFlag;
    private final ModelPart flag;

    public OrangutanModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.head = this.body.getChild("head");
        this.left_eyeBall = this.head.getChild("left_eyeBall");
        this.right_eyeBall = this.head.getChild("right_eyeBall");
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

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 9.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-9.5F, -9.0F, -12.0F, 19.0F, 15.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(0, 28).addBox(-7.5F, -5.0F, 0.0F, 15.0F, 12.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(40, 64).addBox(-7.5F, -5.0F, 10.3F, 15.0F, 16.0F, 0.0F, new CubeDeformation(0.01F))
                .texOffs(72, 64).addBox(7.8F, -5.0F, 0.0F, 0.0F, 9.0F, 10.0F, new CubeDeformation(0.01F))
                .texOffs(72, 64).mirror().addBox(-7.8F, -5.0F, 0.0F, 0.0F, 9.0F, 10.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(83, 74).addBox(-5.0F, -11.0F, -10.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(21, 82).addBox(-9.5F, -9.0F, -12.0F, 19.0F, 15.0F, 12.0F, new CubeDeformation(0.5F))
                .texOffs(74, 100).addBox(-7.5F, -5.0F, 0.0F, 15.0F, 12.0F, 10.0F, new CubeDeformation(0.5F))
                .texOffs(104, 35).addBox(8.25F, -8.0F, 0.5F, 1.0F, 12.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(104, 35).mirror().addBox(-9.25F, -8.0F, 0.5F, 1.0F, 12.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 1.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(52, 30).addBox(-4.5F, -7.0F, -6.0F, 9.0F, 11.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 50).addBox(-8.0F, -6.0F, -7.0F, 16.0F, 11.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(36, 50).addBox(-4.0F, 0.0F, -10.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(58, 50).addBox(-4.0F, 3.5F, -5.0F, 8.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(90, 50).addBox(-3.0F, 6.0F, -9.8F, 6.0F, 2.0F, 0.0F, new CubeDeformation(0.01F))
                .texOffs(77, 53).addBox(-4.5F, -7.0F, -6.0F, 9.0F, 11.0F, 8.0F, new CubeDeformation(0.25F))
                .texOffs(0, 110).addBox(-8.0F, -6.0F, -7.0F, 16.0F, 11.0F, 2.0F, new CubeDeformation(0.25F))
                .texOffs(87, 35).addBox(-4.0F, 0.0F, -10.0F, 8.0F, 6.0F, 3.0F, new CubeDeformation(0.25F))
                .texOffs(37, 61).addBox(-8.5F, 5.0F, -9.0F, 17.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(0, 0).addBox(8.6F, 4.0F, -10.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(0, 0).mirror().addBox(-8.6F, 4.0F, -10.0F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(95, 3).addBox(8.8F, -10.0F, -9.0F, 0.0F, 17.0F, 14.0F, new CubeDeformation(0.01F))
                .texOffs(95, 3).mirror().addBox(-8.8F, -10.0F, -9.0F, 0.0F, 17.0F, 14.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, -5.0F, -12.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(84, 50).addBox(-1.0F, -1.5F, 0.0F, 2.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)), PartPose.offset(2.0F, -1.5F, -7.0F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(84, 50).mirror().addBox(-1.0F, -1.5F, 0.0F, 2.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-2.0F, -1.5F, -7.0F));

        addFlagParts(body);

        ALL.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(64, 0).addBox(-4.0F, -1.0F, -3.5F, 8.0F, 22.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(0, 64).addBox(4.3F, -2.0F, -4.0F, 0.0F, 20.0F, 10.0F, new CubeDeformation(0.01F)), PartPose.offset(9.5F, -6.0F, -6.0F));

        ALL.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(64, 0).mirror().addBox(-4.0F, -1.0F, -3.5F, 8.0F, 22.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(0, 64).mirror().addBox(-4.3F, -2.0F, -4.0F, 0.0F, 20.0F, 10.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-9.5F, -6.0F, -6.0F));

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(94, 0).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(22, 64).addBox(3.3F, 0.0F, -3.0F, 0.0F, 9.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.offset(7.0F, 5.0F, 6.0F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(94, 0).mirror().addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(22, 64).mirror().addBox(-3.3F, 0.0F, -3.0F, 0.0F, 9.0F, 8.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-7.0F, 5.0F, 6.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    public static void addFlagParts(PartDefinition body) {
        PartDefinition mainFlag = body.addOrReplaceChild("mainFlag", CubeListBuilder.create().texOffs(15, 1).addBox(-0.5F, -18.75F, -0.5F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -18.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -6.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(7, 15).addBox(-1.0F, -3.725F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(7, 15).addBox(-1.0F, 0.275F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(0, 8).addBox(-1.0F, -2.725F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F))
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(4.5F, -6.3F, 6.5F));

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
            case 1 -> OrangutanAnimations.ATTACK_STRIKE;
            case 2 -> OrangutanAnimations.ATTACK_STRIKE_2;
            case 3 -> OrangutanAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return COMBO_SPEED;
    }

    @Override
    public void setupAnim(T orangutan, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.prevLimbSwing = OWStepTracker.begin(orangutan, limbSwing, ageInTicks);
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.flipXRot = 0f;
        this.flipZRot = 0f;
        this.riderUpright = 0f;

        float sedation = OWSedationAnimator.weight(orangutan, SEDATION, ageInTicks);
        if (sedation < 1f) {
            this.setupAwakeAnim(orangutan, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (Math.abs(externalBankRoll) > 0.01f) this.body.zRot += externalBankRoll * Mth.DEG_TO_RAD * (1f - sedation);
        }

        OWSedationAnimator.apply(this, orangutan, SEDATION, ageInTicks);
        this.head.xRot += orangutan.getSedatedHeadNod(ageInTicks) * sedation;

        if (orangutan.isBaby()) {
            float maturationPercent = (float) orangutan.getMaturationPercentage() / 100f;
            float headScale = 1.5f - (1.5f - 1.0f) * maturationPercent;

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        OWStepTracker.end(orangutan, limbSwing);

        captureBodyState(orangutan);
    }

    private void setupAwakeAnim(T orangutan, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (orangutan.napInState.isStarted()) {
            this.animate(orangutan.napInState, OrangutanAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (orangutan.napOutState.isStarted()) {
            this.animate(orangutan.napOutState, OrangutanAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (orangutan.isRestPosed()) {
            this.animate(orangutan.restAnimationState, OrangutanAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);

        animateCombos(orangutan, ageInTicks);

        if (orangutan.transitionSitIdle.isStarted()) {
            this.animate(orangutan.transitionSitIdle, OrangutanAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (orangutan.transitionIdleSit.isStarted()) {
            this.animate(orangutan.transitionIdleSit, OrangutanAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (orangutan.isSitting()) {
            this.animate(orangutan.sittingAnimationState, OrangutanAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float partialTick = Mth.clamp(ageInTicks - orangutan.tickCount, 0f, 1f);
        float climb = orangutan.climbBlend(partialTick);
        float hang = orangutan.hangBlend(partialTick);
        float leap = orangutan.leapBlend(partialTick);
        long mantleMs = oneShotMs(orangutan.canopyMantleState, OrangutanAnimations.CANOPY_MANTLE, ageInTicks);
        float mantle = mantleMs < 0 ? 0f : Mth.clamp((OrangutanAnimations.CANOPY_MANTLE.lengthInSeconds() * 1000f - mantleMs) / MANTLE_FADE_MS, 0f, 1f);
        float canopyWeight = Mth.clamp(climb + hang + leap + mantle, 0f, 1f);
        this.riderUpright = Mth.clamp(climb + hang + mantle, 0f, 1f) * RIDER_UPRIGHT_FACTOR;

        float slideWeight = slideSmooth(orangutan.slideBlend(partialTick)) * (1f - canopyWeight);
        limbSwingAmount *= 1f - slideWeight;

        float swim = swimWeight(orangutan, ageInTicks) * (1f - canopyWeight);
        float land = (1f - swimWeight(orangutan, ageInTicks)) * (1f - canopyWeight);
        this.animateWeighted(orangutan.idleAnimationState, OrangutanAnimations.MISC_IDLE, ageInTicks, 1.0f, land);
        animateGesture(orangutan.idleGestureAnimationState, OrangutanAnimations.MISC_IDLE_2, ageInTicks, land);
        animateGesture(orangutan.eatGestureAnimationState, OrangutanAnimations.MISC_EAT, ageInTicks, land);
        animateGesture(orangutan.standUpAnimationState, OrangutanAnimations.TRANSITION_IDLE_STAND_UP, ageInTicks, land);
        this.animateWeighted(orangutan.standingAnimationState, OrangutanAnimations.STANDING_UP_IDLE, ageInTicks, 1.0f, land);
        animateGesture(orangutan.standDownAnimationState, OrangutanAnimations.TRANSITION_STAND_UP_IDLE, ageInTicks, land);

        if (orangutan.isRunning() || orangutan.getState() == 2) {
            this.animateWalkWeighted(OrangutanAnimations.MOVE_RUN, limbSwing, limbSwingAmount, RUN_ANIM_SPEED, RUN_WEIGHT_FACTOR, land);

            if (land > 0.5f && walkAnimCrossed(OrangutanAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, RUN_STEP_LEFT_MS)) orangutan.onLeftFootDown();
            if (land > 0.5f && walkAnimCrossed(OrangutanAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, RUN_STEP_RIGHT_MS)) orangutan.onRightFootDown();
        } else {
            this.animateWalkWeighted(OrangutanAnimations.MOVE_WALK, limbSwing, limbSwingAmount, WALK_ANIM_SPEED, WALK_WEIGHT_FACTOR, land);

            if (land > 0.5f && walkAnimCrossed(OrangutanAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, WALK_STEP_LEFT_MS)) orangutan.onLeftFootDown();
            if (land > 0.5f && walkAnimCrossed(OrangutanAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, WALK_STEP_RIGHT_MS)) orangutan.onRightFootDown();
        }

        animateSwim(orangutan, OrangutanAnimations.SWIM, ageInTicks, swim);
        animateCanopy(orangutan, ageInTicks, partialTick, climb, hang, leap, mantle, mantleMs);
        applySlide(orangutan, ageInTicks, partialTick, slideWeight);
        animateAttacks(orangutan, ageInTicks);
    }

    private void applySlide(T orangutan, float ageInTicks, float pt, float weight) {
        if (weight <= 0.001f) return;

        float speed = orangutan.slideSpeedFactor(pt);
        float steer = Mth.clamp(orangutan.slideSteer(pt), -1f, 1f);
        float impact = orangutan.slideImpact(pt);
        float sway = (float) Math.sin(ageInTicks * SLIDE_SWAY_RATE) * (0.4f + 0.6f * speed);
        float drift = (float) Math.sin(ageInTicks * SLIDE_SWAY_RATE * 0.6f + 1.1f) * speed;

        this.ALL.y += (SLIDE_DROP + impact * 1.6f) * weight;
        this.ALL.xRot += (SLIDE_LEAN_BACK - impact * 0.08f - speed * 0.04f) * weight;
        this.ALL.zRot += (-steer * SLIDE_BANK + sway * 0.03f) * weight;
        this.ALL.yRot += (steer * SLIDE_DRIFT + drift * 0.04f) * weight;

        this.body.xRot += (-0.10f + impact * 0.10f) * weight;
        this.body.zRot += (-steer * 0.08f + sway * 0.02f) * weight;

        this.head.xRot += (0.38f + speed * 0.04f - impact * 0.10f) * weight;
        this.head.yRot -= (steer * 0.14f + drift * 0.05f) * weight;

        float rightInner = Mth.clamp(0.5f + 0.5f * steer, 0f, 1f);
        float leftInner = 1f - rightInner;

        this.right_arm.xRot += (Mth.lerp(rightInner, SLIDE_ARM_LIFT, SLIDE_ARM_DRAG) - sway * 0.06f + impact * 0.3f) * weight;
        this.left_arm.xRot += (Mth.lerp(leftInner, SLIDE_ARM_LIFT, SLIDE_ARM_DRAG) + sway * 0.06f + impact * 0.3f) * weight;
        this.right_arm.zRot += (0.18f + 0.55f * (1f - rightInner)) * weight;
        this.left_arm.zRot -= (0.18f + 0.55f * (1f - leftInner)) * weight;

        this.left_leg.xRot += (SLIDE_LEG_FORWARD + sway * 0.04f) * weight;
        this.right_leg.xRot += (SLIDE_LEG_FORWARD - sway * 0.04f) * weight;
        this.left_leg.zRot -= (0.22f + steer * 0.06f) * weight;
        this.right_leg.zRot += (0.22f - steer * 0.06f) * weight;
    }

    private static float slideSmooth(float t) {
        t = Mth.clamp(t, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    private void animateAttacks(T orangutan, float ageInTicks) {
        long reachMs = oneShotMs(orangutan.grabReachState, OrangutanAnimations.GRAB_REACH, ageInTicks);
        if (reachMs >= 0) {
            KeyframeAnimations.animate(this, OrangutanAnimations.GRAB_REACH, reachMs, 1f, ANIM_VECTOR);
        } else if (orangutan.grabHoldState.isStarted() && orangutan.getGrabPhase() != OrangutanEntity.GRAB_THROW) {
            this.animate(orangutan.grabHoldState, OrangutanAnimations.GRAB_HOLD, ageInTicks, 1f);
        }
        animateOneShot(orangutan.grabSlamLeftState, OrangutanAnimations.GRAB_SLAM_LEFT, ageInTicks);
        animateOneShot(orangutan.grabSlamRightState, OrangutanAnimations.GRAB_SLAM_RIGHT, ageInTicks);
        animateOneShot(orangutan.grabThrowState, OrangutanAnimations.GRAB_THROW, ageInTicks);

        if (orangutan.leapChargeState.isStarted()) {
            orangutan.leapChargeState.updateTime(ageInTicks, 1f);
            long ms = orangutan.leapChargeState.getAccumulatedTime();
            float in = Mth.clamp(ms / LEAP_CHARGE_FADE_MS, 0f, 1f);
            KeyframeAnimations.animate(this, OrangutanAnimations.LEAP_CHARGE, ms, in * in * (3f - 2f * in), ANIM_VECTOR);
        }

        float xBefore = this.ALL.xRot;
        if (orangutan.heelDiveState.isStarted()) {
            orangutan.heelDiveState.updateTime(ageInTicks, 1f);
            long length = (long) (OrangutanAnimations.HEEL_DIVE.lengthInSeconds() * 1000f);
            long ms = Math.min(orangutan.heelDiveState.getAccumulatedTime(), length);
            KeyframeAnimations.animate(this, OrangutanAnimations.HEEL_DIVE, ms, 1f, ANIM_VECTOR);
        }
        if (isFirstPersonRider(orangutan)) this.ALL.xRot = xBefore;
        else this.flipXRot += this.ALL.xRot - xBefore;
        animateOneShot(orangutan.heelImpactState, OrangutanAnimations.HEEL_IMPACT, ageInTicks);
    }

    private void animateCanopy(T orangutan, float ageInTicks, float partialTick, float climb, float hang, float leap, float mantle, long mantleMs) {
        long age = (long) (ageInTicks * 50f);
        float move = orangutan.canopyMoveBlend(partialTick);
        if (climb > 0.001f) {
            if (move < 0.999f) KeyframeAnimations.animate(this, OrangutanAnimations.CLIMB_IDLE, age, climb * (1f - move), ANIM_VECTOR);
            if (move > 0.001f) {
                float right = orangutan.climbSideRight(partialTick);
                float left = orangutan.climbSideLeft(partialTick);
                float vertical = Math.max(0f, 1f - right - left);
                long sideMs = orangutan.climbSideMs(partialTick);
                if (vertical > 0.001f) KeyframeAnimations.animate(this, OrangutanAnimations.CLIMB, orangutan.climbRiseMs(partialTick), climb * move * vertical, ANIM_VECTOR);
                if (right > 0.001f) KeyframeAnimations.animate(this, OrangutanAnimations.CLIMB_SIDE, sideMs, climb * move * right, ANIM_VECTOR);
                if (left > 0.001f) KeyframeAnimations.animate(this, OrangutanAnimations.CLIMB_SIDE_LEFT, sideMs, climb * move * left, ANIM_VECTOR);
            }
        }
        if (hang > 0.001f) {
            if (move < 0.999f) KeyframeAnimations.animate(this, OrangutanAnimations.HANG_IDLE, age, hang * (1f - move), ANIM_VECTOR);
            if (move > 0.001f) KeyframeAnimations.animate(this, OrangutanAnimations.HANG_MOVE, orangutan.canopyPhaseMs(partialTick, true), hang * move, ANIM_VECTOR);
        }
        if (leap > 0.001f) KeyframeAnimations.animate(this, OrangutanAnimations.CANOPY_LEAP, age, leap, ANIM_VECTOR);
        if (mantle > 0.001f) KeyframeAnimations.animate(this, OrangutanAnimations.CANOPY_MANTLE, mantleMs, mantle, ANIM_VECTOR);

        float xBefore = this.ALL.xRot;
        float zBefore = this.ALL.zRot;
        animateOneShot(orangutan.canopyFlipState, OrangutanAnimations.CANOPY_FLIP, ageInTicks);
        animateOneShot(orangutan.canopySideFlipState, OrangutanAnimations.CANOPY_SIDE_FLIP, ageInTicks);
        this.flipXRot = this.ALL.xRot - xBefore;
        this.flipZRot = this.ALL.zRot - zBefore;
        if (isFirstPersonRider(orangutan)) {
            this.ALL.xRot = xBefore;
            this.ALL.zRot = zBefore;
            this.flipXRot = 0f;
            this.flipZRot = 0f;
        }
        animateOneShot(orangutan.canopyLandState, OrangutanAnimations.CANOPY_LAND, ageInTicks);
    }

    private static boolean isFirstPersonRider(OrangutanEntity orangutan) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && minecraft.player.getVehicle() == orangutan && minecraft.options.getCameraType().isFirstPerson();
    }

    private long oneShotMs(AnimationState state, AnimationDefinition animation, float ageInTicks) {
        if (!state.isStarted()) return -1L;
        state.updateTime(ageInTicks, 1f);
        long ms = state.getAccumulatedTime();
        return ms >= (long) (animation.lengthInSeconds() * 1000f) ? -1L : ms;
    }

    private void animateOneShot(AnimationState state, AnimationDefinition animation, float ageInTicks) {
        long ms = oneShotMs(state, animation, ageInTicks);
        if (ms >= 0) KeyframeAnimations.animate(this, animation, ms, 1f, ANIM_VECTOR);
    }

    private void animateGesture(AnimationState state, AnimationDefinition animation, float ageInTicks, float weight) {
        if (!state.isStarted() || weight <= 0.001f) return;
        state.updateTime(ageInTicks, 1f);
        long ms = state.getAccumulatedTime();
        long length = (long) (animation.lengthInSeconds() * 1000f);
        if (ms >= length) return;
        float in = Mth.clamp(ms / GESTURE_FADE_MS, 0f, 1f);
        float out = Mth.clamp((length - ms) / GESTURE_FADE_MS, 0f, 1f);
        float fade = Math.min(in, out);
        KeyframeAnimations.animate(this, animation, ms, weight * fade * fade * (3f - 2f * fade), ANIM_VECTOR);
    }

    private void captureBodyState(OrangutanEntity orangutan) {
        if (!orangutan.level().isClientSide()) return;
        float steady = 1f - this.riderUpright;
        orangutan.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot - this.flipZRot) * steady);
        orangutan.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot - this.flipXRot) * steady);

        PoseStack bones = new PoseStack();
        this.ALL2.translateAndRotate(bones);
        this.ALL.translateAndRotate(bones);
        this.body.translateAndRotate(bones);
        Matrix4f pose = new Matrix4f(bones.last().pose());
        if (this.riderUpright > 0.001f) {
            Vector3f feet = OrangutanEntity.RIDER_FEET_IN_BODY;
            Vector3f seat = pose.transformPosition(new Vector3f(feet));
            Quaternionf rotation = pose.getNormalizedRotation(new Quaternionf()).slerp(new Quaternionf(), this.riderUpright);
            pose = new Matrix4f().translation(seat).rotate(rotation).translate(-feet.x, -feet.y, -feet.z);
        }
        orangutan.boneMatrix = pose;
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
        OrangutanEntity carrier = this.mouthCarrier;
        MultiBufferSource buffers = this.mouthBuffers;
        this.mouthCarrier = null;
        this.mouthBuffers = null;
        if (carrier == null || buffers == null || !carrier.hasMouthItem()) return;

        poseStack.pushPose();
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.head.translateAndRotate(poseStack);
        poseStack.translate(0.0D, MOUTH_ITEM_DROP, MOUTH_ITEM_FORWARD);
        poseStack.mulPose(Axis.XP.rotationDegrees(90f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180f));
        poseStack.scale(MOUTH_ITEM_SCALE, MOUTH_ITEM_SCALE, MOUTH_ITEM_SCALE);
        Minecraft.getInstance().getItemRenderer().renderStatic(carrier.getMouthItem(), ItemDisplayContext.GROUND, packedLight,
                OverlayTexture.NO_OVERLAY, poseStack, buffers, carrier.level(), 0);
        poseStack.popPose();
    }

    public void prepareMouthItem(OrangutanEntity carrier, MultiBufferSource buffers) {
        this.mouthCarrier = carrier;
        this.mouthBuffers = buffers;
    }

    private void applyHeadRotation(float pNetHeadYaw, float pHeadPitch) {
        pNetHeadYaw = Mth.clamp(pNetHeadYaw, -35.0F, 35.0F);
        pHeadPitch = Mth.clamp(pHeadPitch, -25.0F, 25.0F);

        this.head.yRot = pNetHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = pHeadPitch * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }

    public void copyPoseFrom(OrangutanModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.head.copyFrom(src.head);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.left_arm.copyFrom(src.left_arm);
        this.right_arm.copyFrom(src.right_arm);
        this.left_leg.copyFrom(src.left_leg);
        this.right_leg.copyFrom(src.right_leg);
    }
}
