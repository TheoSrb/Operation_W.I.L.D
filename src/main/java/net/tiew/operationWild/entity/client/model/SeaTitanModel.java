package net.tiew.operationWild.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.animation.SeaTitanAnimations;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;
import net.tiew.operationWild.entity.misc.SeaTitanMotion;
import org.joml.Vector3f;

public class SeaTitanModel<T extends SeaTitanEntity> extends HierarchicalModel<T> implements SubmarineModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "seatitan"), "main");

    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final float LOOK_FOLLOW = 0.3f;
    private static final float SEATED_DROP = 3.2f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart torso;
    private final ModelPart right_arm;
    private final ModelPart left_arm;
    private final ModelPart right_fan;
    private final ModelPart left_fan;
    private float propeller;

    public SeaTitanModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.torso = this.ALL.getChild("torso");
        this.right_arm = this.torso.getChild("right_arm");
        this.left_arm = this.torso.getChild("left_arm");
        this.right_fan = this.torso.getChild("right_fan");
        this.left_fan = this.torso.getChild("left_fan");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, -8.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition pelvis = ALL.addOrReplaceChild("pelvis", CubeListBuilder.create().texOffs(136, 90).addBox(-7.0F, -3.0F, -5.0F, 14.0F, 7.0F, 10.0F, new CubeDeformation(0.0F))
        .texOffs(210, 112).addBox(-4.0F, -2.0F, -7.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.0F, 1.0F));

        PartDefinition torso = ALL.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-13.0F, -33.0F, 3.0F, 26.0F, 32.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(0, 72).addBox(-11.0F, -9.0F, -13.0F, 22.0F, 6.0F, 16.0F, new CubeDeformation(0.0F))
        .texOffs(77, 90).addBox(-8.0F, -3.0F, -10.0F, 16.0F, 5.0F, 13.0F, new CubeDeformation(0.0F))
        .texOffs(162, 0).addBox(13.0F, -35.0F, -11.0F, 14.0F, 13.0F, 24.0F, new CubeDeformation(0.0F))
        .texOffs(162, 0).mirror().addBox(-27.0F, -35.0F, -11.0F, 14.0F, 13.0F, 24.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(188, 66).addBox(14.0F, -37.0F, -8.0F, 10.0F, 2.0F, 18.0F, new CubeDeformation(0.0F))
        .texOffs(188, 66).mirror().addBox(-24.0F, -37.0F, -8.0F, 10.0F, 2.0F, 18.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(231, 112).addBox(16.0F, -32.0F, -13.0F, 8.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(231, 112).mirror().addBox(-24.0F, -32.0F, -13.0F, 8.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(159, 66).addBox(3.0F, -25.0F, 15.0F, 7.0F, 16.0F, 7.0F, new CubeDeformation(0.0F))
        .texOffs(159, 66).mirror().addBox(-10.0F, -25.0F, 15.0F, 7.0F, 16.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(0, 113).addBox(4.0F, -9.0F, 16.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(0, 113).mirror().addBox(-9.0F, -9.0F, 16.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(77, 0).addBox(-12.0F, -33.0F, -15.0F, 24.0F, 24.0F, 18.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.0F, 1.0F));

        PartDefinition chair = torso.addOrReplaceChild("chair", CubeListBuilder.create().texOffs(124, 43).addBox(-7.0F, -21.0F, 0.0F, 14.0F, 21.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(167, 108).addBox(-6.0F, -3.0F, -9.0F, 12.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
        .texOffs(0, 95).addBox(7.0F, -6.0F, -11.0F, 4.0F, 6.0F, 11.0F, new CubeDeformation(0.0F))
        .texOffs(0, 95).mirror().addBox(-11.0F, -6.0F, -11.0F, 4.0F, 6.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(116, 109).addBox(8.0F, -11.0F, -9.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(116, 109).mirror().addBox(-10.0F, -11.0F, -9.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(79, 119).addBox(-5.0F, -4.0F, -14.0F, 10.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -9.0F, 0.0F));

        PartDefinition right_fan = torso.addOrReplaceChild("right_fan", CubeListBuilder.create().texOffs(79, 109).mirror().addBox(-4.5F, 0.0F, -4.5F, 9.0F, 0.0F, 9.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-6.5F, -5.5F, 18.5F));

        PartDefinition left_fan = torso.addOrReplaceChild("left_fan", CubeListBuilder.create().texOffs(79, 109).addBox(-4.5F, 0.0F, -4.5F, 9.0F, 0.0F, 9.0F, new CubeDeformation(0.01F)), PartPose.offset(6.5F, -5.5F, 18.5F));

        PartDefinition right_arm = torso.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(89, 43).mirror().addBox(-4.0F, 1.0F, -4.5F, 8.0F, 16.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(31, 109).mirror().addBox(-3.0F, 17.0F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-22.0F, -25.0F, 1.5F));

        PartDefinition right_forearm = right_arm.addOrReplaceChild("right_forearm", CubeListBuilder.create().texOffs(162, 38).mirror().addBox(-5.5F, 1.5F, -6.0F, 11.0F, 15.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(227, 100).mirror().addBox(-3.5F, 16.5F, -3.5F, 7.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(31, 95).mirror().addBox(-4.5F, 20.5F, -4.5F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 19.5F, 0.0F));

        PartDefinition right_claw_outer = right_forearm.addOrReplaceChild("right_claw_outer", CubeListBuilder.create().texOffs(242, 87).mirror().addBox(-1.5F, 0.0F, -2.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-2.5F, 23.5F, -3.0F));

        PartDefinition right_claw_inner = right_forearm.addOrReplaceChild("right_claw_inner", CubeListBuilder.create().texOffs(242, 87).mirror().addBox(-1.5F, 0.0F, -2.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.5F, 23.5F, -3.0F));

        PartDefinition right_claw_thumb = right_forearm.addOrReplaceChild("right_claw_thumb", CubeListBuilder.create().texOffs(227, 87).mirror().addBox(-2.0F, 0.0F, -0.5F, 4.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 23.5F, 3.0F));

        PartDefinition left_arm = torso.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(89, 43).addBox(-4.0F, 1.0F, -4.5F, 8.0F, 16.0F, 9.0F, new CubeDeformation(0.0F))
        .texOffs(31, 109).addBox(-3.0F, 17.0F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(22.0F, -25.0F, 1.5F));

        PartDefinition left_forearm = left_arm.addOrReplaceChild("left_forearm", CubeListBuilder.create().texOffs(162, 38).addBox(-5.5F, 1.5F, -6.0F, 11.0F, 15.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(227, 100).addBox(-3.5F, 16.5F, -3.5F, 7.0F, 4.0F, 7.0F, new CubeDeformation(0.0F))
        .texOffs(31, 95).addBox(-4.5F, 20.5F, -4.5F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 19.5F, 0.0F));

        PartDefinition left_claw_outer = left_forearm.addOrReplaceChild("left_claw_outer", CubeListBuilder.create().texOffs(242, 87).addBox(-1.5F, 0.0F, -2.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 23.5F, -3.0F));

        PartDefinition left_claw_inner = left_forearm.addOrReplaceChild("left_claw_inner", CubeListBuilder.create().texOffs(242, 87).addBox(-1.5F, 0.0F, -2.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 23.5F, -3.0F));

        PartDefinition left_claw_thumb = left_forearm.addOrReplaceChild("left_claw_thumb", CubeListBuilder.create().texOffs(227, 87).addBox(-2.0F, 0.0F, -0.5F, 4.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 23.5F, 3.0F));

        PartDefinition right_leg = ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(209, 38).mirror().addBox(-5.0F, -1.0F, -6.0F, 10.0F, 15.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-11.0F, 2.0F, 1.0F));

        PartDefinition right_shin = right_leg.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(136, 108).mirror().addBox(-3.5F, -2.0F, -4.0F, 7.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(56, 109).mirror().addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(188, 87).mirror().addBox(-4.5F, 2.0F, -5.0F, 9.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 15.0F, 0.0F));

        PartDefinition right_foot = right_shin.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(89, 69).mirror().addBox(-5.0F, 0.0F, -10.0F, 10.0F, 4.0F, 16.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 11.0F, 0.0F));

        PartDefinition left_leg = ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(209, 38).addBox(-5.0F, -1.0F, -6.0F, 10.0F, 15.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(11.0F, 2.0F, 1.0F));

        PartDefinition left_shin = left_leg.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(136, 108).addBox(-3.5F, -2.0F, -4.0F, 7.0F, 5.0F, 8.0F, new CubeDeformation(0.0F))
        .texOffs(56, 109).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(188, 87).addBox(-4.5F, 2.0F, -5.0F, 9.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 0.0F));

        PartDefinition left_foot = left_shin.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(89, 69).addBox(-5.0F, 0.0F, -10.0F, 10.0F, 4.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 11.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    @Override
    public void setPropeller(float angle) {
        this.propeller = angle;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.right_fan.yRot += this.propeller;
        this.left_fan.yRot -= this.propeller;

        float partial = Mth.clamp(ageInTicks - entity.tickCount, 0.0f, 1.0f);
        SeaTitanMotion motion = entity.motion;
        long clock = (long) (motion.clock(partial) * 50.0f);
        float air = smoothStep(motion.air(partial));
        float ascent = smoothStep(motion.ascent(partial));
        float moving = smoothStep(motion.moving(partial)) * (1.0f - air);
        float strafing = motion.strafing(partial);

        play(SeaTitanAnimations.MISC_IDLE, clock, (1.0f - air) - moving);
        play(SeaTitanAnimations.MOVE_WALK, cycleTime(SeaTitanAnimations.MOVE_WALK, motion.walkCycle(partial)), moving * (1.0f - strafing));
        play(SeaTitanAnimations.MOVE_STRAFE, cycleTime(SeaTitanAnimations.MOVE_STRAFE, motion.strafeCycle(partial)), moving * strafing);
        play(SeaTitanAnimations.MOVE_THRUST, clock, air * ascent);
        play(SeaTitanAnimations.MOVE_FALL, clock, air * (1.0f - ascent));

        motion.landing.updateTime(ageInTicks, 1.0f);
        motion.landing.ifStarted(state -> play(SeaTitanAnimations.MISC_LANDING, state.getAccumulatedTime(), motion.landingStrength * (1.0f - air)));
        this.animate(motion.rightPunch, SeaTitanAnimations.ATTACK_PUNCH, ageInTicks, 1.0f);
        this.animate(motion.leftPunch, SeaTitanAnimations.ATTACK_PUNCH_2, ageInTicks, 1.0f);

        motion.boost.updateTime(ageInTicks, 1.0f);
        motion.boost.ifStarted(state -> playBoost(state.getAccumulatedTime(), motion.boostForward, motion.boostSide));

        float look = entity.getViewXRot(partial) * Mth.DEG_TO_RAD * motion.power(partial);
        this.right_arm.xRot += look * aim(this.right_arm);
        this.left_arm.xRot += look * aim(this.left_arm);
    }

    private void playBoost(long time, float forward, float side) {
        play(SeaTitanAnimations.MOVE_BOOST, time, forward);
        play(SeaTitanAnimations.MOVE_BOOST_BACK, time, -forward);
        play(SeaTitanAnimations.MOVE_BOOST_SIDE, time, -side);
        play(SeaTitanAnimations.MOVE_BOOST_SIDE_2, time, side);
    }

    private void play(AnimationDefinition animation, long time, float weight) {
        if (weight > 0.001f) KeyframeAnimations.animate(this, animation, time, weight, ANIM_VECTOR);
    }

    private static long cycleTime(AnimationDefinition animation, float cycle) {
        return (long) ((cycle - Mth.floor(cycle)) * animation.lengthInSeconds() * 1000.0f);
    }

    private static float aim(ModelPart arm) {
        return Mth.lerp(smoothStep(-arm.xRot / Mth.HALF_PI), LOOK_FOLLOW, 1.0f);
    }

    private static float smoothStep(float value) {
        float k = Mth.clamp(value, 0.0f, 1.0f);
        return k * k * (3.0f - 2.0f * k);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    public void moveToCockpit(PoseStack poseStack) {
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        this.torso.translateAndRotate(poseStack);
    }

    public Vector3f cockpitRestOrigin() {
        Vector3f origin = new Vector3f(0.0f, SEATED_DROP, 0.0f);
        for (ModelPart part : new ModelPart[]{this.ALL2, this.ALL, this.torso}) {
            PartPose rest = part.getInitialPose();
            origin.add(rest.x, rest.y, rest.z);
        }
        return origin.div(16.0f);
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }
}
