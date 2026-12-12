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
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity;
import net.tiew.operationWild.entity.client.animation.JellyfishAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Vector3f;

public class JellyfishModel<T extends JellyfishEntity> extends OWComboModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "jellyfish"), "main");

    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(JellyfishAnimations.SEDATED_FALL, JellyfishAnimations.SEDATED_REST, JellyfishAnimations.SEDATED_WAKE);
    private static final Vector3f LOOP_VECTOR = new Vector3f();
    private static final float PERCH_RESET_TICKS = 5f;
    private static final float PERCH_SWAY_GAIN = 2.4f;
    private static final float PERCH_SWAY_MAX = 22f;
    private static final float PERCH_SWAY_STIFFNESS = 0.2f;
    private static final float PERCH_SWAY_DAMPING = 0.8f;
    private static final float PERCH_BOB_GAIN = 2.6f;
    private static final float PERCH_BOB_STIFFNESS = 0.32f;
    private static final float PERCH_BOB_DAMPING = 0.7f;
    private static final float PERCH_BOB_MAX = 0.6f;
    private static final float PERCH_STRIDE_RATE = 1.3324f;
    private static final float PERCH_STRIDE_SQUASH = 0.06f;
    private static final float PERCH_ROLL = 0.25f;
    private static final float CARRIED_TWIST = 45f * Mth.DEG_TO_RAD;

    public static boolean RENDER_AS_GROUNDED = false;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart skirt;
    private final ModelPart front_tentacles;
    private final ModelPart back_tentacles;
    private final ModelPart left_tentacles;
    private final ModelPart right_tentacles;
    private final ModelPart oral_arm_front;
    private final ModelPart oral_arm_back;
    private final ModelPart oral_arm_left;
    private final ModelPart oral_arm_right;

    private int alpha = 255;

    public JellyfishModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.skirt = this.body.getChild("skirt");
        this.front_tentacles = this.body.getChild("front_tentacles");
        this.back_tentacles = this.body.getChild("back_tentacles");
        this.left_tentacles = this.body.getChild("left_tentacles");
        this.right_tentacles = this.body.getChild("right_tentacles");
        this.oral_arm_front = this.body.getChild("oral_arm_front");
        this.oral_arm_back = this.body.getChild("oral_arm_back");
        this.oral_arm_left = this.body.getChild("oral_arm_left");
        this.oral_arm_right = this.body.getChild("oral_arm_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, -1.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -3.0F, -8.0F, 16.0F, 6.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(64, 0).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(64, 16).addBox(-3.0F, 3.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(90, 16).addBox(-8.0F, 0.0F, -8.0F, 16.0F, 3.0F, 0.0F, new CubeDeformation(0.01F))
                .texOffs(90, 16).mirror().addBox(-8.0F, 0.0F, 8.0F, 16.0F, 3.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(90, 4).addBox(8.0F, 0.0F, -8.0F, 0.0F, 3.0F, 16.0F, new CubeDeformation(0.01F))
                .texOffs(90, 4).mirror().addBox(-8.0F, 0.0F, -8.0F, 0.0F, 3.0F, 16.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 3.0F, 0.0F));

        body.addOrReplaceChild("front_tentacles", CubeListBuilder.create().texOffs(0, 26).addBox(-7.0F, 0.0F, 0.0F, 14.0F, 20.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 3.0F, -7.0F));

        body.addOrReplaceChild("back_tentacles", CubeListBuilder.create().texOffs(0, 26).mirror().addBox(-7.0F, 0.0F, 0.0F, 14.0F, 20.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 3.0F, 7.0F));

        body.addOrReplaceChild("left_tentacles", CubeListBuilder.create().texOffs(28, 12).addBox(0.0F, 0.0F, -7.0F, 0.0F, 20.0F, 14.0F, new CubeDeformation(0.01F)), PartPose.offset(7.0F, 3.0F, 0.0F));

        body.addOrReplaceChild("right_tentacles", CubeListBuilder.create().texOffs(28, 12).mirror().addBox(0.0F, 0.0F, -7.0F, 0.0F, 20.0F, 14.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-7.0F, 3.0F, 0.0F));

        PartDefinition oral_arm_front = body.addOrReplaceChild("oral_arm_front", CubeListBuilder.create().texOffs(64, 22).addBox(0.0F, 0.0F, -5.5F, 0.0F, 10.0F, 5.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 6.0F, 0.0F));

        oral_arm_front.addOrReplaceChild("oral_arm_front_2", CubeListBuilder.create().texOffs(76, 21).addBox(0.0F, 0.0F, -6.5F, 0.0F, 9.0F, 6.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 10.0F, 0.0F));

        PartDefinition oral_arm_back = body.addOrReplaceChild("oral_arm_back", CubeListBuilder.create().texOffs(0, 48).addBox(0.0F, 0.0F, 0.5F, 0.0F, 10.0F, 5.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 6.0F, 0.0F));

        oral_arm_back.addOrReplaceChild("oral_arm_back_2", CubeListBuilder.create().texOffs(12, 48).addBox(0.0F, 0.0F, 0.5F, 0.0F, 9.0F, 6.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 10.0F, 0.0F));

        PartDefinition oral_arm_left = body.addOrReplaceChild("oral_arm_left", CubeListBuilder.create().texOffs(90, 27).addBox(0.5F, 0.0F, 0.0F, 5.0F, 10.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 6.0F, 0.0F));

        oral_arm_left.addOrReplaceChild("oral_arm_left_2", CubeListBuilder.create().texOffs(102, 27).addBox(0.5F, 0.0F, 0.0F, 6.0F, 9.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 10.0F, 0.0F));

        PartDefinition oral_arm_right = body.addOrReplaceChild("oral_arm_right", CubeListBuilder.create().texOffs(90, 27).mirror().addBox(-5.5F, 0.0F, 0.0F, 5.0F, 10.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 6.0F, 0.0F));

        oral_arm_right.addOrReplaceChild("oral_arm_right_2", CubeListBuilder.create().texOffs(102, 27).mirror().addBox(-6.5F, 0.0F, 0.0F, 6.0F, 9.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 10.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    protected AnimationDefinition comboAnimation(int index) {
        return null;
    }

    @Override
    public void setupAnim(T jellyfish, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        float pt = Mth.clamp(ageInTicks - jellyfish.tickCount, 0f, 1f);

        float sedation = OWSedationAnimator.weight(jellyfish, SEDATION, ageInTicks);
        boolean carried = !RENDER_AS_GROUNDED && jellyfish.isCarried();

        if (sedation < 1f) {
            if (carried) setupCarriedAnim(jellyfish, ageInTicks, pt);
            else setupFreeAnim(jellyfish, ageInTicks, pt);
        }

        OWSedationAnimator.apply(this, jellyfish, SEDATION, ageInTicks);
        captureBodyState(jellyfish);
    }

    private void setupFreeAnim(T jellyfish, float ageInTicks, float pt) {
        float back = RENDER_AS_GROUNDED ? 0f : jellyfish.climbScaleBlend(pt);
        float free = 1f - back;
        float land = RENDER_AS_GROUNDED ? 0f : jellyfish.landBlend(pt);
        float swim = RENDER_AS_GROUNDED ? 0f : jellyfish.swimBlend(pt);

        float dry = RENDER_AS_GROUNDED ? 0f : jellyfish.dryBlend(pt);
        float live = 1f - dry;

        float landWeight = free * land;
        float swimWeight = free * (1f - land) * swim;
        float idleWeight = free - landWeight - swimWeight;
        long loopMs = (long) (ageInTicks * 50f);

        this.animateWeighted(jellyfish.idleAnimationState, JellyfishAnimations.MISC_IDLE, ageInTicks, 1.0f, idleWeight * live);
        animateLoop(JellyfishAnimations.SWIM, loopMs, swimWeight * live);
        animateLoop(JellyfishAnimations.BEACHED, loopMs, landWeight * live);
        animateLoop(JellyfishAnimations.DRIED, 0L, free * dry);
        animateLoop(JellyfishAnimations.BACK_IDLE, loopMs, back * live);
        animateLoop(JellyfishAnimations.BACK_DRIED, 0L, back * dry);

        float spin = jellyfish.spinDegrees(pt);
        this.body.yRot += (spin - Mth.wrapDegrees(spin) * back) * Mth.DEG_TO_RAD + CARRIED_TWIST * back;

        animateLoop(JellyfishAnimations.ELECTRIFIED, loopMs, jellyfish.electricGlow(pt) * live);
        if (RENDER_AS_GROUNDED) return;
        this.animate(jellyfish.shockAnimationState, JellyfishAnimations.SHOCK, ageInTicks, 1.0f);
        this.animate(jellyfish.climbOnAnimationState, JellyfishAnimations.CLIMB_ON, ageInTicks, 1.0f);
        this.animate(jellyfish.jumpOffAnimationState, JellyfishAnimations.JUMP_OFF, ageInTicks, 1.0f);
        animateMoisture(jellyfish, ageInTicks);
    }

    private void animateMoisture(T jellyfish, float ageInTicks) {
        this.animate(jellyfish.dryOutAnimationState, JellyfishAnimations.DRY_OUT, ageInTicks, 1.0f);
        this.animate(jellyfish.rehydrateAnimationState, JellyfishAnimations.REHYDRATE, ageInTicks, 1.0f);
    }

    private void setupCarriedAnim(T jellyfish, float ageInTicks, float pt) {
        long loopMs = (long) (ageInTicks * 50f);
        float dry = jellyfish.dryBlend(pt);
        animateLoop(JellyfishAnimations.BACK_IDLE, loopMs, 1f - dry);
        animateLoop(JellyfishAnimations.BACK_DRIED, 0L, dry);
        this.body.yRot += CARRIED_TWIST;
        animateLoop(JellyfishAnimations.ELECTRIFIED, loopMs, jellyfish.electricGlow(pt) * (1f - dry));
        this.animate(jellyfish.backShockAnimationState, JellyfishAnimations.BACK_SHOCK, ageInTicks, 1.0f);
        this.animate(jellyfish.climbOnAnimationState, JellyfishAnimations.CLIMB_ON, ageInTicks, 1.0f);
        animateMoisture(jellyfish, ageInTicks);
        animatePerchWobble(jellyfish, ageInTicks, pt, 1f - dry);
    }

    private void animatePerchWobble(T jellyfish, float ageInTicks, float pt, float strength) {
        Player carrier = jellyfish.getCarrier();
        if (carrier == null) return;

        float dt = Float.isNaN(jellyfish.perchLastAge) ? 0f : Mth.clamp(ageInTicks - jellyfish.perchLastAge, 0f, 2f);
        if (Float.isNaN(jellyfish.perchLastAge) || Math.abs(ageInTicks - jellyfish.perchLastAge) > PERCH_RESET_TICKS) jellyfish.perchLastCarrierYaw = Float.NaN;
        jellyfish.perchLastAge = ageInTicks;

        float carrierYaw = Mth.rotLerp(pt, carrier.yBodyRotO, carrier.yBodyRot);
        float yawDelta = Float.isNaN(jellyfish.perchLastCarrierYaw) ? 0f : Mth.wrapDegrees(carrierYaw - jellyfish.perchLastCarrierYaw);
        jellyfish.perchLastCarrierYaw = carrierYaw;

        if (dt > 1.0e-4f) {
            float swayTarget = Mth.clamp(-yawDelta / dt * PERCH_SWAY_GAIN, -PERCH_SWAY_MAX, PERCH_SWAY_MAX);
            jellyfish.perchSwayVelocity += (swayTarget - jellyfish.perchSway) * PERCH_SWAY_STIFFNESS * dt;
            jellyfish.perchSwayVelocity *= (float) Math.pow(PERCH_SWAY_DAMPING, dt);
            jellyfish.perchSway += jellyfish.perchSwayVelocity * dt;

            float vertical = (float) carrier.getDeltaMovement().y;
            float kick = (vertical - jellyfish.perchLastVerticalSpeed) * PERCH_BOB_GAIN;
            jellyfish.perchLastVerticalSpeed = vertical;
            jellyfish.perchBobVelocity += kick - jellyfish.perchBob * PERCH_BOB_STIFFNESS * dt;
            jellyfish.perchBobVelocity *= (float) Math.pow(PERCH_BOB_DAMPING, dt);
            jellyfish.perchBob = Mth.clamp(jellyfish.perchBob + jellyfish.perchBobVelocity * dt, -PERCH_BOB_MAX, PERCH_BOB_MAX);
        }

        float stride = 0f;
        float pace = 0f;
        if (carrier.onGround() && !carrier.isPassenger()) {
            pace = Math.min(carrier.walkAnimation.speed(pt), 1f);
            stride = pace * Mth.cos(carrier.walkAnimation.position(pt) * PERCH_STRIDE_RATE);
        }

        float sway = jellyfish.perchSway * Mth.DEG_TO_RAD * strength;
        float squash = (jellyfish.perchBob + PERCH_STRIDE_SQUASH * stride) * strength * 0.5f;
        this.body.yRot += sway * PERCH_ROLL;
        this.body.xScale *= 1f + 0.35f * squash;
        this.body.zScale *= 1f + 0.35f * squash;
        this.body.yScale *= 1f - 0.4f * squash;
    }

    private void animateLoop(AnimationDefinition animation, long ms, float weight) {
        if (weight <= 0.001f) return;
        KeyframeAnimations.animate(this, animation, ms, weight, LOOP_VECTOR);
    }

    private void captureBodyState(JellyfishEntity jellyfish) {
        if (!jellyfish.level().isClientSide()) return;
        jellyfish.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        jellyfish.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));
    }

    public float contraction() {
        return Mth.clamp((1f - this.body.xScale) * 2.5f, -0.5f, 1f);
    }

    public void setAlpha(int alpha) {
        this.alpha = Mth.clamp(alpha, 0, 255);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        int a = FastColor.ARGB32.alpha(color) * this.alpha / 255;
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, FastColor.ARGB32.color(a, color));
    }

    public void renderGeometry(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }
}
