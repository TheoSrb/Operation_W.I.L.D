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
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity;
import net.tiew.operationWild.entity.client.animation.GiantIsopodAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Vector3f;

public class BathynomeModel<T extends BathynomeEntity> extends OWComboModel<T> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "bathynome_default"), "main");

    public static boolean RENDER_AS_GROUNDED = false;

    private static final float MOVING_WEIGHT_FACTOR = 3.0f;
    private static final float WALK_LENGTH = 916.7f;
    private static final float RUN_LENGTH = 458.3f;
    private static final float SWIM_LENGTH = 833.3f;
    private static final long CURLED_TIME = 2000L;
    private static final float HEAD_MAX_YAW = 22f;
    private static final float HEAD_MAX_PITCH = 16f;
    private static final float CARRIED_IDLE_SPEED = 0.7f;
    private static final float CARRIED_ANTENNA_LAG = 0.35f;
    private static final float DIG_PITCH = 0.35f;
    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(GiantIsopodAnimations.SEDATED_FALL, GiantIsopodAnimations.SEDATED_REST, GiantIsopodAnimations.SEDATED_WAKE);

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart telson;
    private final ModelPart head;
    private final ModelPart left_antenna;
    private final ModelPart right_antenna;

    public BathynomeModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.telson = this.body.getChild("telson");
        this.head = this.body.getChild("head");
        this.left_antenna = this.head.getChild("left_antenna");
        this.right_antenna = this.head.getChild("right_antenna");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 21.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -3.2F, -6.0F, 10.0F, 4.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition telson = body.addOrReplaceChild("telson", CubeListBuilder.create().texOffs(30, 25).addBox(-4.0F, 0.0F, 0.3F, 8.0F, 0.0F, 4.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, -0.6F, 8.5F, -0.1396F, 0.0F, 0.0F));

        telson.addOrReplaceChild("left_uropod", CubeListBuilder.create().texOffs(48, 19).addBox(-1.0F, 0.0F, 0.0F, 3.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(3.4F, 0.2F, 0.3F, -0.0698F, 0.5236F, 0.0F));

        telson.addOrReplaceChild("right_uropod", CubeListBuilder.create().texOffs(48, 19).mirror().addBox(-2.0F, 0.0F, 0.0F, 3.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-3.4F, 0.2F, 0.3F, -0.0698F, -0.5236F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(30, 19).addBox(-3.0F, -1.5F, -3.3F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(50, 0).addBox(-1.5F, 1.1F, -2.7F, 3.0F, 2.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -0.8F, -5.5F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(60, 0).addBox(-1.0F, -0.6F, -0.8F, 1.0F, 1.0F, 0.0F, new CubeDeformation(0.03F))
        .texOffs(60, 3).addBox(0.0F, -0.6F, -0.8F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.03F)), PartPose.offset(3.0F, -0.9F, -2.5F));

        PartDefinition left_antenna = head.addOrReplaceChild("left_antenna", CubeListBuilder.create(), PartPose.offsetAndRotation(2.2F, 0.7F, -2.9F, 0.1396F, -0.6632F, 0.0F));

        left_antenna.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(30, 29).addBox(-0.5F, 0.0F, -5.0F, 1.0F, 0.0F, 5.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        PartDefinition left_antenna_2 = left_antenna.addOrReplaceChild("left_antenna_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -4.7F, -0.1745F, -0.8378F, 0.0F));

        left_antenna_2.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(42, 29).addBox(-0.5F, 0.0F, -9.0F, 1.0F, 0.0F, 9.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.1F, 0.0F, 0.0F, 0.6981F));

        PartDefinition left_antennule = head.addOrReplaceChild("left_antennule", CubeListBuilder.create(), PartPose.offsetAndRotation(0.9F, -0.2F, -3.1F, 0.2793F, -0.2793F, 0.0F));

        left_antennule.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(54, 5).addBox(-0.5F, 0.0F, -3.0F, 1.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(60, 0).mirror().addBox(0.0F, -0.6F, -0.8F, 1.0F, 1.0F, 0.0F, new CubeDeformation(0.03F)).mirror(false)
        .texOffs(60, 3).mirror().addBox(0.0F, -0.6F, -0.8F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.03F)).mirror(false), PartPose.offset(-3.0F, -0.9F, -2.5F));

        PartDefinition right_antenna = head.addOrReplaceChild("right_antenna", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.2F, 0.7F, -2.9F, 0.1396F, 0.6632F, 0.0F));

        right_antenna.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(30, 29).mirror().addBox(-0.5F, 0.0F, -5.0F, 1.0F, 0.0F, 5.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        PartDefinition right_antenna_2 = right_antenna.addOrReplaceChild("right_antenna_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -4.7F, -0.1745F, 0.8378F, 0.0F));

        right_antenna_2.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(42, 29).mirror().addBox(-0.5F, 0.0F, -9.0F, 1.0F, 0.0F, 9.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.1F, 0.0F, 0.0F, -0.6981F));

        PartDefinition right_antennule = head.addOrReplaceChild("right_antennule", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.9F, -0.2F, -3.1F, 0.2793F, 0.2793F, 0.0F));

        right_antennule.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(54, 5).mirror().addBox(-0.5F, 0.0F, -3.0F, 1.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        body.addOrReplaceChild("left_flap", CubeListBuilder.create().texOffs(0, 19).addBox(0.0F, 0.0F, -7.5F, 0.0F, 3.0F, 15.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(5.0F, -0.8F, 1.5F, 0.0F, 0.0F, -0.7679F));

        body.addOrReplaceChild("left_leg_0", CubeListBuilder.create().texOffs(0, 40).addBox(0.0F, 0.06F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(4.0F, 0.1F, -4.8F, 0.0F, 0.5585F, 0.4887F));

        body.addOrReplaceChild("left_leg_1", CubeListBuilder.create().texOffs(0, 40).addBox(0.0F, 0.0F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(4.0F, 0.1F, -2.9F, 0.0F, 0.3491F, 0.4887F));

        body.addOrReplaceChild("left_leg_2", CubeListBuilder.create().texOffs(0, 40).addBox(0.0F, 0.06F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(4.0F, 0.1F, -1.0F, 0.0F, 0.1396F, 0.4887F));

        body.addOrReplaceChild("left_leg_3", CubeListBuilder.create().texOffs(0, 44).addBox(0.0F, 0.0F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(4.0F, 0.1F, 0.9F, 0.0F, -0.0349F, 0.4887F));

        body.addOrReplaceChild("left_leg_4", CubeListBuilder.create().texOffs(0, 44).addBox(0.0F, 0.06F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(4.0F, 0.1F, 2.8F, 0.0F, -0.2094F, 0.4887F));

        body.addOrReplaceChild("left_leg_5", CubeListBuilder.create().texOffs(0, 44).addBox(0.0F, 0.0F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(4.0F, 0.1F, 4.7F, 0.0F, -0.4189F, 0.4887F));

        body.addOrReplaceChild("left_leg_6", CubeListBuilder.create().texOffs(0, 44).addBox(0.0F, 0.06F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(4.0F, 0.1F, 6.5F, 0.0F, -0.6283F, 0.4887F));

        body.addOrReplaceChild("right_flap", CubeListBuilder.create().texOffs(0, 19).mirror().addBox(0.0F, 0.0F, -7.5F, 0.0F, 3.0F, 15.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-5.0F, -0.8F, 1.5F, 0.0F, 0.0F, 0.7679F));

        body.addOrReplaceChild("right_leg_0", CubeListBuilder.create().texOffs(0, 40).mirror().addBox(-6.0F, 0.06F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-4.0F, 0.1F, -4.8F, 0.0F, -0.5585F, -0.4887F));

        body.addOrReplaceChild("right_leg_1", CubeListBuilder.create().texOffs(0, 40).mirror().addBox(-6.0F, 0.0F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-4.0F, 0.1F, -2.9F, 0.0F, -0.3491F, -0.4887F));

        body.addOrReplaceChild("right_leg_2", CubeListBuilder.create().texOffs(0, 40).mirror().addBox(-6.0F, 0.06F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-4.0F, 0.1F, -1.0F, 0.0F, -0.1396F, -0.4887F));

        body.addOrReplaceChild("right_leg_3", CubeListBuilder.create().texOffs(0, 44).mirror().addBox(-6.0F, 0.0F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-4.0F, 0.1F, 0.9F, 0.0F, 0.0349F, -0.4887F));

        body.addOrReplaceChild("right_leg_4", CubeListBuilder.create().texOffs(0, 44).mirror().addBox(-6.0F, 0.06F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-4.0F, 0.1F, 2.8F, 0.0F, 0.2094F, -0.4887F));

        body.addOrReplaceChild("right_leg_5", CubeListBuilder.create().texOffs(0, 44).mirror().addBox(-6.0F, 0.0F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-4.0F, 0.1F, 4.7F, 0.0F, 0.4189F, -0.4887F));

        body.addOrReplaceChild("right_leg_6", CubeListBuilder.create().texOffs(0, 44).mirror().addBox(-6.0F, 0.06F, -1.5F, 6.0F, 0.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-4.0F, 0.1F, 6.5F, 0.0F, 0.6283F, -0.4887F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return null;
    }

    @Override
    public void setupAnim(T bathynome, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float pt = Mth.clamp(ageInTicks - bathynome.tickCount, 0f, 1f);
        float sedation = OWSedationAnimator.weight(bathynome, SEDATION, ageInTicks);

        if (sedation < 1f) {
            if (RENDER_AS_GROUNDED) this.setupPreviewAnim(bathynome, ageInTicks, netHeadYaw, headPitch);
            else if (bathynome.isCarried()) this.setupCarriedAnim(bathynome, ageInTicks, pt);
            else this.setupGroundAnim(bathynome, limbSwingAmount, ageInTicks, pt, netHeadYaw, headPitch);
        }

        OWSedationAnimator.apply(this, bathynome, SEDATION, ageInTicks);
        this.head.xRot += bathynome.getSedatedHeadNod(ageInTicks) * sedation;

        if (bathynome.isBaby()) {
            float headScale = 1.4f - 0.4f * bathynome.getMaturationPercentage() / 100f;
            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(bathynome);
    }

    private void setupPreviewAnim(T bathynome, float ageInTicks, float netHeadYaw, float headPitch) {
        this.animate(bathynome.idleAnimationState, GiantIsopodAnimations.MISC_IDLE, ageInTicks, 1.0f);
        this.applyHeadRotation(netHeadYaw, headPitch, 1f);
    }

    private void setupCarriedAnim(T bathynome, float ageInTicks, float pt) {
        this.animate(bathynome.idleAnimationState, GiantIsopodAnimations.MISC_IDLE, ageInTicks, CARRIED_IDLE_SPEED);
        Player carrier = bathynome.getCarrier();
        if (carrier == null) return;
        float stride = carrier.onGround() ? Math.min(carrier.walkAnimation.speed(pt), 1f) * Mth.sin(carrier.walkAnimation.position(pt) * 0.6662f) : 0f;
        this.left_antenna.yRot += stride * CARRIED_ANTENNA_LAG;
        this.right_antenna.yRot += stride * CARRIED_ANTENNA_LAG;
        this.telson.xRot += Math.abs(stride) * 0.12f;
    }

    private void setupGroundAnim(T bathynome, float limbSwingAmount, float ageInTicks, float pt, float netHeadYaw, float headPitch) {
        float dry = smoothStep(bathynome.dryBlend(pt));
        if (dry > 0.001f) KeyframeAnimations.animate(this, GiantIsopodAnimations.MISC_CURL, CURLED_TIME, dry, ANIM_VECTOR);
        if (dry >= 0.999f) return;

        if (bathynome.napInState.isStarted()) {
            this.animate(bathynome.napInState, GiantIsopodAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }
        if (bathynome.napOutState.isStarted()) {
            this.animate(bathynome.napOutState, GiantIsopodAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }
        if (bathynome.isRestPosed()) {
            this.animate(bathynome.restAnimationState, GiantIsopodAnimations.NAP, ageInTicks, 1.0f);
            return;
        }
        if (bathynome.transitionIdleSit.isStarted()) {
            this.animate(bathynome.transitionIdleSit, GiantIsopodAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }
        if (bathynome.transitionSitIdle.isStarted()) {
            this.animate(bathynome.transitionSitIdle, GiantIsopodAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }
        if (bathynome.isSitting()) {
            this.animate(bathynome.sittingAnimationState, GiantIsopodAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float awake = 1f - dry;
        int phase = bathynome.getBurrowPhase();
        boolean digging = phase == BathynomeEntity.BURROW_DIGGING || phase == BathynomeEntity.BURROW_EMERGING;
        float swim = smoothStep(bathynome.swimBlend(pt)) * awake;
        float ground = awake - swim;
        float moving = digging ? 1f : smoothStep(Math.min(limbSwingAmount * MOVING_WEIGHT_FACTOR, 1f));
        float run = digging ? 1f : smoothStep(bathynome.runBlend(pt));
        float cycle = bathynome.gaitCycle(pt);

        this.applyHeadRotation(netHeadYaw, headPitch, awake);
        this.animateWeighted(bathynome.idleAnimationState, GiantIsopodAnimations.MISC_IDLE, ageInTicks, 1.0f, ground * (1f - moving));
        this.animateWeighted(bathynome.feedAnimationState, GiantIsopodAnimations.MISC_FEED, ageInTicks, 1.0f, ground * (1f - moving));
        this.sample(GiantIsopodAnimations.MOVE_WALK, cycle * WALK_LENGTH, ground * moving * (1f - run));
        this.sample(GiantIsopodAnimations.MOVE_RUN, cycle * RUN_LENGTH, ground * moving * run);
        this.sample(GiantIsopodAnimations.MOVE_SWIM, cycle * SWIM_LENGTH, swim);

        float depth = bathynome.burrowDepth(pt);
        if (depth > 0.001f) {
            float tilt = Mth.sin(depth * Mth.PI) * DIG_PITCH;
            this.ALL.xRot += phase == BathynomeEntity.BURROW_EMERGING ? -tilt : tilt;
        }
    }

    private void sample(AnimationDefinition animation, float time, float weight) {
        if (weight > 0.001f) KeyframeAnimations.animate(this, animation, (long) time, weight, ANIM_VECTOR);
    }

    private static float smoothStep(float t) {
        float u = Mth.clamp(t, 0f, 1f);
        return u * u * (3f - 2f * u);
    }

    private void captureBodyState(BathynomeEntity bathynome) {
        if (!bathynome.level().isClientSide()) return;
        bathynome.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        bathynome.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch, float weight) {
        this.head.yRot += Mth.clamp(netHeadYaw, -HEAD_MAX_YAW, HEAD_MAX_YAW) * weight * Mth.DEG_TO_RAD;
        this.head.xRot += Mth.clamp(headPitch, -HEAD_MAX_PITCH, HEAD_MAX_PITCH) * weight * Mth.DEG_TO_RAD;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }
}
