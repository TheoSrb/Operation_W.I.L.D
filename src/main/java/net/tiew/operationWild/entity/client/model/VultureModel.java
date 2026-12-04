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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.AnimationState;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import net.tiew.operationWild.entity.client.animation.VultureAnimations;
import org.joml.Vector3f;

public class VultureModel<T extends VultureEntity> extends OWComboModel<T> implements OWFlagModel {

    public static boolean RENDER_AS_GROUNDED = false;

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "vulture_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/elephant/elephant_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float WALK_ANIM_SPEED = 1.6f;
    private static final float RUN_ANIM_SPEED = 0.7f;
    private static final float WALK_WEIGHT_FACTOR = 4.0f;
    private static final float RUN_WEIGHT_FACTOR = 1.4f;
    private static final float STEP_WEIGHT_MIN = 0.3f;
    private static final float GESTURE_FADE_MS = 300f;
    private static final float ONE_SHOT_FADE_MS = 160f;
    private static final float GUST_FADE_MS = 90f;
    private static final float TAKEOFF_SPEED = 1.35f;
    private static final float LANDING_SPEED = 1.2f;
    private static final float PERCH_SIT_SHARE = 0.55f;
    private static final float COMBO_WING_SHARE_IN_AIR = 0.25f;
    private static final float COMBO_RISE_SHARE_IN_AIR = 0.35f;
    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(VultureAnimations.SEDATED_FALL, VultureAnimations.SEDATED_REST, VultureAnimations.SEDATED_WAKE);

    public float externalRiderPitch = 0f;
    public float externalBankRoll = 0f;

    private static final float TALON_DROP = 6.2f;
    private static final float TALON_FORWARD = -1.6f;
    private static final float GROUND_ITEM_Y = 23.4f;
    private static final float GROUND_ITEM_Z = -8f;
    private static final float PERCH_RESET_TICKS = 5f;
    private static final float PERCH_FOOT_HEIGHT = 8f;
    private static final float PERCH_LEG_LENGTH = 5.5f;
    private static final float PERCH_LEG_SINK = 1.8f;
    private static final float PERCH_BODY_SINK = 1.1f;
    private static final float PERCH_STRIDE_RATE = 1.3324f;
    private static final float PERCH_STRIDE_SQUASH = 0.13f;
    private static final float PERCH_TURN_SMOOTHING = 0.55f;
    private static final float PERCH_ROLL_REFERENCE = 11f;
    private static final float PERCH_ROLL_SHARPNESS = 0.7f;
    private static final float PERCH_ROLL_MAX = 15f;
    private static final float PERCH_ROLL_RISE = 0.35f;
    private static final float PERCH_ROLL_FALL = 0.14f;
    private static final float PERCH_TAIL_GAIN = 5f;
    private static final float PERCH_TAIL_MAX = 40f;
    private static final float PERCH_TAIL_STIFFNESS = 0.26f;
    private static final float PERCH_TAIL_DAMPING = 0.86f;
    private static final float PERCH_PITCH_GAIN = 34f;
    private static final float PERCH_PITCH_MAX = 22f;
    private static final float PERCH_PITCH_STIFFNESS = 0.30f;
    private static final float PERCH_PITCH_DAMPING = 0.80f;
    private static final float PERCH_SQUASH_IMPULSE = 0.68f;
    private static final float PERCH_SQUASH_STIFFNESS = 0.45f;
    private static final float PERCH_SQUASH_DAMPING = 0.68f;
    private static final float PERCH_IMPACT_REFERENCE = 0.7f;
    private static final float PERCH_LEAP_IMPULSE = 0.34f;
    private static final float PERCH_LAUNCH_IMPULSE = 0.42f;
    private static final float PERCH_STRETCH_LIMIT = -0.4f;
    private static final double PERCH_LEAP_SPEED = 0.08;

    private float prevLimbSwing = 0f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart left_wing;
    private final ModelPart right_wing;
    private final ModelPart tail;
    private final ModelPart mainFlag;
    private final ModelPart flag;
    private final ModelPart left_leg;
    private final ModelPart right_leg;

    public VultureModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.left_eyeBall = this.head.getChild("left_eyeBall");
        this.right_eyeBall = this.head.getChild("right_eyeBall");
        this.left_wing = this.body.getChild("left_wing");
        this.right_wing = this.body.getChild("right_wing");
        this.tail = this.body.getChild("tail");
        this.mainFlag = this.body.hasChild("mainFlag") ? this.body.getChild("mainFlag") : null;
        this.flag = this.mainFlag != null ? this.mainFlag.getChild("flag") : null;
        this.left_leg = this.ALL.getChild("left_leg");
        this.right_leg = this.ALL.getChild("right_leg");

        if (this.mainFlag != null) this.mainFlag.visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.5F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -4.5F, 6.0F, 7.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(32, 0).addBox(-3.5F, -5.0F, -6.5F, 7.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(32, 10).addBox(-3.5F, -5.0F, -2.5F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F))
                .texOffs(52, 10).addBox(3.5F, -5.0F, -2.5F, 0.0F, 5.0F, 2.0F, new CubeDeformation(0.01F))
                .texOffs(52, 10).mirror().addBox(-3.5F, -5.0F, -2.5F, 0.0F, 5.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, -1.0F, 0.0F));

        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(96, 0).addBox(-1.5F, -2.5F, -6.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, -5.5F, 0.4363F, 0.0F, 0.0F));

        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(58, 0).addBox(-2.5F, -3.0F, -3.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(80, 0).addBox(-2.0F, -1.0F, -6.5F, 4.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.5F, -4.5F, -0.4363F, 0.0F, 0.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(116, 0).addBox(0.0F, -0.5F, -0.5F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)), PartPose.offset(2.5F, -1.5F, -2.0F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(116, 0).mirror().addBox(0.0F, -0.5F, -0.5F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-2.5F, -1.5F, -2.0F));

        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 18).addBox(0.0F, 0.0F, 0.0F, 2.0F, 6.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(24, 18).addBox(1.0F, -2.0F, 5.0F, 0.0F, 7.0F, 9.0F, new CubeDeformation(0.01F)), PartPose.offset(3.0F, -3.0F, -3.5F));

        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 18).mirror().addBox(-2.0F, 0.0F, 0.0F, 2.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(24, 18).mirror().addBox(-1.0F, -2.0F, 5.0F, 0.0F, 7.0F, 9.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-3.0F, -3.0F, -3.5F));

        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(44, 18).addBox(-2.5F, 0.0F, 0.0F, 5.0F, 0.0F, 5.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 1.0F, 4.5F));

        addFlagParts(body);

        ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 36).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.5F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(6, 36).addBox(-2.0F, 5.5F, -3.5F, 4.0F, 0.0F, 4.0F, new CubeDeformation(0.01F)), PartPose.offset(2.0F, 2.5F, 0.0F));

        ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 36).mirror().addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.5F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(6, 36).mirror().addBox(-2.0F, 5.5F, -3.5F, 4.0F, 0.0F, 4.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-2.0F, 2.5F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    public static void addFlagParts(PartDefinition body) {
        PartDefinition mainFlag = body.addOrReplaceChild("mainFlag", CubeListBuilder.create().texOffs(15, 1).addBox(-0.5F, -18.75F, -0.5F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -18.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -6.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(7, 15).addBox(-1.0F, -3.725F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(7, 15).addBox(-1.0F, 0.275F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(0, 8).addBox(-1.0F, -2.725F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F))
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, -2.5F, 3.0F));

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
            case 1 -> VultureAnimations.ATTACK_STRIKE;
            case 2 -> VultureAnimations.ATTACK_STRIKE_2;
            case 3 -> VultureAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    public void setupAnim(T vulture, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.prevLimbSwing = OWStepTracker.begin(vulture, limbSwing, ageInTicks);
        this.root().getAllParts().forEach(ModelPart::resetPose);

        if (Math.abs(externalRiderPitch) > 0.01f) this.ALL2.xRot = externalRiderPitch * Mth.DEG_TO_RAD;
        if (Math.abs(externalBankRoll) > 0.01f) this.ALL2.zRot = externalBankRoll * Mth.DEG_TO_RAD;

        float sedation = OWSedationAnimator.weight(vulture, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(vulture, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, vulture, SEDATION, ageInTicks);
        this.head.xRot += vulture.getSedatedHeadNod(ageInTicks) * sedation;

        if (vulture.isBaby()) {
            float maturationPercent = (float) vulture.getMaturationPercentage() / 100f;
            float headScale = 1.6f - 0.6f * maturationPercent;
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        OWStepTracker.end(vulture, limbSwing);

        captureBodyState(vulture);
    }

    private void setupAwakeAnim(T vulture, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float pt = Mth.clamp(ageInTicks - vulture.tickCount, 0f, 1f);
        long time = (long) (ageInTicks * 50f);

        float takeoff = fullPoseWeight(VultureAnimations.TAKEOFF, vulture.takeoffSeconds(pt), TAKEOFF_SPEED);
        float landing = fullPoseWeight(VultureAnimations.LANDING, vulture.landingSeconds(pt), LANDING_SPEED) * (1f - takeoff);
        float free = 1f - takeoff - landing;

        float flying = smoothStep(vulture.airBlend(pt));
        float perch = RENDER_AS_GROUNDED ? 0f : smoothStep(vulture.perchBlend(pt)) * (1f - flying) * free;
        float ground = (1f - flying) * free - perch;
        float air = flying * free;

        float rest = smoothStep(vulture.restBlend(pt)) * ground;
        float sit = smoothStep(vulture.sitBlend(pt)) * Math.max(0f, ground - rest);
        float stance = Math.max(0f, ground - rest - sit);

        float look = (1f - rest) * (1f - 0.4f * sit) * (1f - 0.5f * air);
        this.applyHeadRotation(netHeadYaw * look, headPitch * look);

        if (sit > 0.001f) KeyframeAnimations.animate(this, VultureAnimations.SIT, time, sit, ANIM_VECTOR);
        if (rest > 0.001f) KeyframeAnimations.animate(this, VultureAnimations.NAP, time, rest, ANIM_VECTOR);
        if (perch > 0.001f) animatePerch(vulture, time, ageInTicks, pt, perch);

        float swim = swimWeight(vulture, ageInTicks);
        float land = stance * (1f - swim);
        if (land > 0.001f) {
            float moving = animateLocomotion(vulture, limbSwing, limbSwingAmount, pt, land);
            float idle = land * (1f - moving);
            if (idle > 0.001f) {
                KeyframeAnimations.animate(this, VultureAnimations.MISC_IDLE, time, idle, ANIM_VECTOR);
                animateGesture(vulture.eatAnimationState, VultureAnimations.MISC_EAT, ageInTicks, idle);
                animateGesture(vulture.threatAnimationState, VultureAnimations.MISC_THREAT, ageInTicks, idle);
            }
        }
        animateSwim(vulture, VultureAnimations.SWIM, ageInTicks, stance * swim);

        float gust = gustWeight(vulture.gustSeconds(pt)) * air;
        if (gust > 0.001f) {
            KeyframeAnimations.animate(this, VultureAnimations.ATTACK_GUST, (long) (vulture.gustSeconds(pt) * 1000f), gust, ANIM_VECTOR);
        }
        float flight = air - gust;
        if (flight > 0.001f) animateFlight(vulture, pt, time, flight);

        playFullPose(VultureAnimations.TAKEOFF, vulture.takeoffSeconds(pt), TAKEOFF_SPEED, takeoff);
        playFullPose(VultureAnimations.LANDING, vulture.landingSeconds(pt), LANDING_SPEED, landing);

        animateStrikes(vulture, ageInTicks, flying);
    }

    private void animatePerch(T vulture, long time, float ageInTicks, float pt, float weight) {
        KeyframeAnimations.animate(this, VultureAnimations.SIT, time, weight * PERCH_SIT_SHARE, ANIM_VECTOR);
        KeyframeAnimations.animate(this, VultureAnimations.MISC_IDLE, time, weight * (1f - PERCH_SIT_SHARE), ANIM_VECTOR);

        float balance = Math.max(smoothStep(vulture.perchBalance(pt)), smoothStep(vulture.launchBlend(pt) * 1.6f - 0.6f)) * weight;
        if (balance > 0.001f) {
            float spread = balance * (0.5f + 0.22f * Mth.sin(ageInTicks * 0.9f));
            this.left_wing.xRot += 1.1f * spread;
            this.left_wing.zRot += 1.2f * spread;
            this.right_wing.xRot += 1.1f * spread;
            this.right_wing.zRot -= 1.2f * spread;
            this.left_wing.zScale += 0.25f * balance;
            this.right_wing.zScale += 0.25f * balance;
            this.tail.xRot -= 0.25f * balance;
        }
        animatePerchPhysics(vulture, ageInTicks, pt, weight);
    }

    private void animatePerchPhysics(T vulture, float ageInTicks, float pt, float weight) {
        Player carrier = vulture.getCarrier();
        float dt = Float.isNaN(vulture.perchLastAge) ? 0f : Mth.clamp(ageInTicks - vulture.perchLastAge, 0f, 2f);
        if (Math.abs(ageInTicks - vulture.perchLastAge) > PERCH_RESET_TICKS) vulture.perchLastCarrierYaw = Float.NaN;
        vulture.perchLastAge = ageInTicks;

        float carrierYaw = Mth.rotLerp(pt, vulture.yBodyRotO, vulture.yBodyRot);
        float yawDelta = Float.isNaN(vulture.perchLastCarrierYaw) ? 0f : Mth.wrapDegrees(carrierYaw - vulture.perchLastCarrierYaw);
        vulture.perchLastCarrierYaw = carrierYaw;
        if (dt > 1.0e-4f) stepPerchPhysics(vulture, carrier, yawDelta / dt, dt);

        float stride = 0f;
        if (carrier != null && carrier.onGround() && !carrier.isPassenger()) {
            stride = Math.min(carrier.walkAnimation.speed(pt), 1f) * Mth.cos(carrier.walkAnimation.position(pt) * PERCH_STRIDE_RATE);
        }

        float squash = (vulture.perchSquash + PERCH_STRIDE_SQUASH * stride) * weight;
        float air = Mth.clamp(vulture.perchPitch / PERCH_PITCH_MAX, 0f, 1f) * weight;
        float pitch = vulture.perchPitch * Mth.DEG_TO_RAD * weight;
        float roll = vulture.perchRoll * Mth.DEG_TO_RAD * weight;
        float swing = vulture.perchTailSwing * Mth.DEG_TO_RAD * weight;

        this.ALL.xRot -= pitch;
        this.ALL.zRot += roll;
        this.ALL.x += PERCH_FOOT_HEIGHT * Mth.sin(roll);
        this.ALL.z += PERCH_FOOT_HEIGHT * Mth.sin(pitch);
        this.ALL.y += PERCH_FOOT_HEIGHT * (2f - Mth.cos(roll) - Mth.cos(pitch));

        float sink = PERCH_LEG_SINK * squash;
        for (ModelPart leg : new ModelPart[]{this.left_leg, this.right_leg}) {
            leg.y += sink;
            leg.yScale *= (PERCH_LEG_LENGTH - sink) / PERCH_LEG_LENGTH;
        }

        this.body.y += sink + PERCH_BODY_SINK * squash;
        this.body.yScale *= 1f - 0.34f * squash + 0.18f * air;
        this.body.xScale *= 1f + 0.23f * squash - 0.09f * air;
        this.body.zScale *= 1f + 0.23f * squash - 0.09f * air;

        this.head.yScale *= 1f - 0.12f * squash + 0.08f * air;
        this.head.xScale *= 1f + 0.09f * squash - 0.04f * air;
        this.head.zScale *= 1f + 0.09f * squash - 0.04f * air;

        this.neck.xRot += pitch * 0.5f + 0.5f * squash;
        this.neck.zRot -= roll * 0.6f;
        this.head.xRot += pitch * 0.3f - 0.45f * squash;

        this.tail.xRot += 0.6f * squash - pitch * 0.6f;
        this.tail.yRot += swing;

        float flare = Math.max(0f, squash);
        float lift = Math.max(0f, -squash);
        float sway = Mth.abs(roll);
        this.left_wing.zRot -= 0.5f * flare + 0.35f * lift + 0.5f * sway;
        this.right_wing.zRot += 0.5f * flare + 0.35f * lift + 0.5f * sway;
        this.left_wing.yRot += 0.25f * flare + 0.4f * swing;
        this.right_wing.yRot -= 0.25f * flare - 0.4f * swing;
    }

    private void stepPerchPhysics(T vulture, Player carrier, float turnRate, float dt) {
        vulture.perchTurnRate += (turnRate - vulture.perchTurnRate) * Math.min(1f, dt * PERCH_TURN_SMOOTHING);
        float smoothed = vulture.perchTurnRate;

        float shaped = (float) Math.pow(Mth.clamp(Math.abs(smoothed) / PERCH_ROLL_REFERENCE, 0f, 1f), PERCH_ROLL_SHARPNESS);
        float rollTarget = -Math.signum(smoothed) * shaped * PERCH_ROLL_MAX;
        float response = Math.abs(rollTarget) > Math.abs(vulture.perchRoll) ? PERCH_ROLL_RISE : PERCH_ROLL_FALL;
        vulture.perchRoll += (rollTarget - vulture.perchRoll) * Math.min(1f, response * dt);

        float swingTarget = Mth.clamp(-smoothed * PERCH_TAIL_GAIN, -PERCH_TAIL_MAX, PERCH_TAIL_MAX);
        vulture.perchTailSwingVelocity += (swingTarget - vulture.perchTailSwing) * PERCH_TAIL_STIFFNESS * dt;
        vulture.perchTailSwingVelocity *= (float) Math.pow(PERCH_TAIL_DAMPING, dt);
        vulture.perchTailSwing += vulture.perchTailSwingVelocity * dt;

        boolean airborne = carrier != null && !carrier.onGround() && !carrier.isPassenger();
        double verticalSpeed = carrier == null ? 0 : carrier.getDeltaMovement().y;
        float pitchTarget = airborne ? Mth.clamp((float) Math.abs(verticalSpeed) * PERCH_PITCH_GAIN, 0f, PERCH_PITCH_MAX) : 0f;
        vulture.perchPitchVelocity += (pitchTarget - vulture.perchPitch) * PERCH_PITCH_STIFFNESS * dt;
        vulture.perchPitchVelocity *= (float) Math.pow(PERCH_PITCH_DAMPING, dt);
        vulture.perchPitch += vulture.perchPitchVelocity * dt;

        if (vulture.perchWasAirborne && !airborne) {
            vulture.perchSquashVelocity += PERCH_SQUASH_IMPULSE * Mth.clamp(Math.abs(vulture.perchLastVerticalSpeed) / PERCH_IMPACT_REFERENCE, 0f, 1f);
        }
        if (!vulture.perchWasAirborne && airborne && verticalSpeed > PERCH_LEAP_SPEED) vulture.perchSquashVelocity -= PERCH_LEAP_IMPULSE;
        vulture.perchWasAirborne = airborne;
        if (airborne) vulture.perchLastVerticalSpeed = (float) verticalSpeed;

        boolean launching = vulture.isLaunching();
        if (launching && !vulture.perchWasLaunching) vulture.perchSquashVelocity += PERCH_LAUNCH_IMPULSE;
        vulture.perchWasLaunching = launching;

        vulture.perchSquashVelocity -= vulture.perchSquash * PERCH_SQUASH_STIFFNESS * dt;
        vulture.perchSquashVelocity *= (float) Math.pow(PERCH_SQUASH_DAMPING, dt);
        vulture.perchSquash = Mth.clamp(vulture.perchSquash + vulture.perchSquashVelocity * dt, PERCH_STRETCH_LIMIT, 1f);
    }

    private void animateFlight(T vulture, float pt, long time, float air) {
        float soar = smoothStep(vulture.soarBlend(pt));
        float dash = smoothStep(vulture.dashBlend(pt));
        float flap = air * (1f - soar);

        if (flap > 0.001f) {
            long ms = (long) (vulture.flapPhase(pt) * VultureAnimations.FLY.lengthInSeconds() * 1000f);
            KeyframeAnimations.animate(this, VultureAnimations.FLY, ms, flap, ANIM_VECTOR);
        }
        if (air * soar > 0.001f) {
            KeyframeAnimations.animate(this, VultureAnimations.FLY_GLIDE, time, air * soar, ANIM_VECTOR);
        }

        float lean = dash * flap;
        if (lean > 0.001f) {
            this.ALL.xRot += 9f * lean * Mth.DEG_TO_RAD;
            this.neck.xRot -= 10f * lean * Mth.DEG_TO_RAD;
            this.tail.xRot -= 8f * lean * Mth.DEG_TO_RAD;
        }

        float hover = smoothStep(vulture.hoverBlend(pt)) * flap;
        if (hover > 0.001f) {
            this.ALL.xRot -= 18f * hover * Mth.DEG_TO_RAD;
            this.neck.xRot += 14f * hover * Mth.DEG_TO_RAD;
            this.tail.xRot += 24f * hover * Mth.DEG_TO_RAD;
            this.left_leg.xRot -= 22f * hover * Mth.DEG_TO_RAD;
            this.right_leg.xRot -= 22f * hover * Mth.DEG_TO_RAD;
        }

        float climb = vulture.climbBlend(pt) * flap;
        if (climb > 0.001f) {
            this.ALL.xRot -= 12f * climb * Mth.DEG_TO_RAD;
            this.neck.xRot += 8f * climb * Mth.DEG_TO_RAD;
            this.tail.xRot += 16f * climb * Mth.DEG_TO_RAD;
        }

        float dive = vulture.diveBlend(pt) * air * soar;
        if (dive > 0.001f) {
            this.left_wing.xRot -= 34f * dive * Mth.DEG_TO_RAD;
            this.right_wing.xRot -= 34f * dive * Mth.DEG_TO_RAD;
            this.left_wing.zScale -= 0.22f * dive;
            this.right_wing.zScale -= 0.22f * dive;
        }

        float roll = Mth.clamp(externalBankRoll / 50f, -1f, 1f) * air;
        this.tail.yRot += roll * 14f * Mth.DEG_TO_RAD;
        this.neck.zRot -= roll * 10f * Mth.DEG_TO_RAD;
        this.left_wing.xRot -= Math.max(0f, roll) * 8f * Mth.DEG_TO_RAD * soar;
        this.right_wing.xRot -= Math.max(0f, -roll) * 8f * Mth.DEG_TO_RAD * soar;
    }

    private void animateStrikes(T vulture, float ageInTicks, float air) {
        if (air < 0.001f) {
            animateCombos(vulture, ageInTicks, 1.0f);
            return;
        }
        PartPose left = this.left_wing.storePose();
        PartPose right = this.right_wing.storePose();
        float leftScale = this.left_wing.zScale;
        float rightScale = this.right_wing.zScale;
        float rise = this.ALL.y;

        animateCombos(vulture, ageInTicks, 1.0f);

        float wings = Mth.lerp(air, 1f, COMBO_WING_SHARE_IN_AIR);
        blendFrom(this.left_wing, left, wings);
        blendFrom(this.right_wing, right, wings);
        this.left_wing.zScale = Mth.lerp(wings, leftScale, this.left_wing.zScale);
        this.right_wing.zScale = Mth.lerp(wings, rightScale, this.right_wing.zScale);
        this.ALL.y = Mth.lerp(Mth.lerp(air, 1f, COMBO_RISE_SHARE_IN_AIR), rise, this.ALL.y);
    }

    private static void blendFrom(ModelPart part, PartPose from, float weight) {
        part.x = Mth.lerp(weight, from.x, part.x);
        part.y = Mth.lerp(weight, from.y, part.y);
        part.z = Mth.lerp(weight, from.z, part.z);
        part.xRot = Mth.lerp(weight, from.xRot, part.xRot);
        part.yRot = Mth.lerp(weight, from.yRot, part.yRot);
        part.zRot = Mth.lerp(weight, from.zRot, part.zRot);
    }

    private static float gustWeight(float seconds) {
        if (seconds < 0f) return 0f;
        float ms = seconds * 1000f;
        float total = VultureAnimations.ATTACK_GUST.lengthInSeconds() * 1000f;
        if (ms >= total) return 0f;
        return smoothStep(Math.min(ms / GUST_FADE_MS, (total - ms) / ONE_SHOT_FADE_MS));
    }

    private static float fullPoseWeight(AnimationDefinition animation, float seconds, float speed) {
        if (seconds < 0f) return 0f;
        float ms = seconds * speed * 1000f;
        float total = animation.lengthInSeconds() * 1000f;
        if (ms >= total) return 0f;
        return smoothStep(Math.min(ms / ONE_SHOT_FADE_MS, (total - ms) / ONE_SHOT_FADE_MS));
    }

    private void playFullPose(AnimationDefinition animation, float seconds, float speed, float weight) {
        if (weight <= 0.001f) return;
        KeyframeAnimations.animate(this, animation, (long) (seconds * speed * 1000f), weight, ANIM_VECTOR);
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

    private float animateLocomotion(T vulture, float limbSwing, float limbSwingAmount, float pt, float stance) {
        float run = smoothStep(vulture.runBlend(pt));
        float moving = Mth.lerp(run, Math.min(limbSwingAmount * WALK_WEIGHT_FACTOR, 1f), Math.min(limbSwingAmount * RUN_WEIGHT_FACTOR, 1f));
        float walkWeight = moving * (1f - run) * stance;
        float runWeight = moving * run * stance;

        if (walkWeight > 0.001f) {
            KeyframeAnimations.animate(this, VultureAnimations.MOVE_WALK, (long) (limbSwing * 50f * WALK_ANIM_SPEED), walkWeight, ANIM_VECTOR);
        }
        if (runWeight > 0.001f) {
            KeyframeAnimations.animate(this, VultureAnimations.MOVE_RUN, (long) (limbSwing * 50f * RUN_ANIM_SPEED), runWeight, ANIM_VECTOR);
        }

        if (run >= 0.5f && runWeight > STEP_WEIGHT_MIN) {
            if (walkAnimCrossed(VultureAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, 417L)) vulture.onLeftFootDown();
            if (walkAnimCrossed(VultureAnimations.MOVE_RUN, limbSwing, RUN_ANIM_SPEED, 167L)) vulture.onRightFootDown();
        } else if (run < 0.5f && walkWeight > STEP_WEIGHT_MIN) {
            if (walkAnimCrossed(VultureAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, 750L)) vulture.onLeftFootDown();
            if (walkAnimCrossed(VultureAnimations.MOVE_WALK, limbSwing, WALK_ANIM_SPEED, 250L)) vulture.onRightFootDown();
        }
        return moving;
    }

    private static float smoothStep(float t) {
        float u = Mth.clamp(t, 0f, 1f);
        return u * u * (3f - 2f * u);
    }

    private void captureBodyState(VultureEntity vulture) {
        if (!vulture.level().isClientSide()) return;
        vulture.setBodyZRot((float) Math.toDegrees(this.ALL2.zRot + this.ALL.zRot + this.body.zRot));
        vulture.setBodyXRot((float) -Math.toDegrees(this.ALL2.xRot + this.ALL.xRot + this.body.xRot));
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
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        netHeadYaw = Mth.clamp(netHeadYaw, -60.0F, 60.0F);
        headPitch = Mth.clamp(headPitch, -35.0F, 35.0F);

        this.neck.yRot += netHeadYaw * 0.4f * Mth.DEG_TO_RAD;
        this.head.yRot += netHeadYaw * 0.6f * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }

    public void translateToTalons(PoseStack poseStack) {
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        this.left_leg.translateAndRotate(poseStack);
        poseStack.translate(-2f / 16f, TALON_DROP / 16f, TALON_FORWARD / 16f);
    }

    public static void translateToGroundBeforeTalons(PoseStack poseStack) {
        poseStack.translate(0f, GROUND_ITEM_Y / 16f, GROUND_ITEM_Z / 16f);
    }

    public void copyPoseFrom(VultureModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.neck.copyFrom(src.neck);
        this.head.copyFrom(src.head);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.left_wing.copyFrom(src.left_wing);
        this.right_wing.copyFrom(src.right_wing);
        this.tail.copyFrom(src.tail);
        this.left_leg.copyFrom(src.left_leg);
        this.right_leg.copyFrom(src.right_leg);
    }
}
