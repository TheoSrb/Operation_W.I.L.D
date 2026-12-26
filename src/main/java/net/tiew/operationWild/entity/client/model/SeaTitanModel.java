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
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.animation.SeaTitanAnimations;
import net.tiew.operationWild.entity.misc.SeaTitanArm;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;
import net.tiew.operationWild.entity.misc.SeaTitanMotion;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

public class SeaTitanModel<T extends SeaTitanEntity> extends HierarchicalModel<T> implements SubmarineModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "seatitan"), "main");

    private static final Vector3f ANIM_VECTOR = new Vector3f();
    private static final float LOOK_FOLLOW = 0.3f;
    private static final float SEATED_DROP = 3.2f;
    private static final double MODEL_TOP = 1.5;
    private static final float FIST_LENGTH = 28.0f;
    private static final float REACH_START = 0.33f;
    private static final float REACH_FULL = 0.44f;
    private static final float REACH_RELEASE = 0.62f;
    private static final float REACH_END = 0.95f;
    private static final float ANCHOR_DOCK = 21.5f;
    private static final float RECOIL_PIXELS = 3.5f;
    private static final float EMITTER_PIXELS = 2.0f;
    private static final float PULSE_DRAW_PIXELS = 4.0f;
    private static final float PULSE_POP_PIXELS = 3.0f;
    private static final float SHUDDER = 0.012f;
    private static final float SHUDDER_SPEED = 2.6f;

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart torso;
    private final Limb right_limb;
    private final Limb left_limb;
    private final ModelPart right_fan;
    private final ModelPart left_fan;
    private float propeller;

    public SeaTitanModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.torso = this.ALL.getChild("torso");
        this.right_limb = Limb.of(this.torso, "right");
        this.left_limb = Limb.of(this.torso, "left");
        this.right_fan = this.torso.getChild("right_fan");
        this.left_fan = this.torso.getChild("left_fan");
    }

    private record Limb(ModelPart arm, ModelPart forearm, List<ModelPart> claws, ModelPart anchor, ModelPart anchorHead,
                        ModelPart dartGun, ModelPart drill, ModelPart drillBit,
                        ModelPart shield, ModelPart shieldEmitter, ModelPart pulse, ModelPart pulseHead,
                        ModelPart riveter, ModelPart barrels) {

        static Limb of(ModelPart torso, String side) {
            ModelPart arm = torso.getChild(side + "_arm");
            ModelPart forearm = arm.getChild(side + "_forearm");
            ModelPart anchor = forearm.getChild(side + "_anchor");
            ModelPart drill = forearm.getChild(side + "_drill");
            ModelPart shield = forearm.getChild(side + "_shield");
            ModelPart pulse = forearm.getChild(side + "_pulse");
            ModelPart riveter = forearm.getChild(side + "_riveter");
            return new Limb(arm, forearm,
                    List.of(forearm.getChild(side + "_claw_outer"), forearm.getChild(side + "_claw_inner"), forearm.getChild(side + "_claw_thumb")),
                    anchor, anchor.getChild(side + "_anchor_head"), forearm.getChild(side + "_dart_gun"), drill, drill.getChild(side + "_drill_bit"),
                    shield, shield.getChild(side + "_shield_emitter"), pulse, pulse.getChild(side + "_pulse_head"),
                    riveter, riveter.getChild(side + "_riveter_barrels"));
        }

        void fit(@Nullable SeaTitanArm type, boolean anchorOut) {
            arm.visible = type != null;
            forearm.skipDraw = type != SeaTitanArm.BASIC;
            claws.forEach(claw -> claw.visible = type == SeaTitanArm.BASIC);
            anchor.visible = type == SeaTitanArm.ANCHOR;
            anchorHead.visible = !anchorOut;
            dartGun.visible = type == SeaTitanArm.TRANQUILIZER;
            drill.visible = type == SeaTitanArm.DRILL;
            shield.visible = type == SeaTitanArm.SHIELD;
            pulse.visible = type == SeaTitanArm.PULSE;
            riveter.visible = type == SeaTitanArm.RIVETER;
        }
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

        PartDefinition right_anchor = right_forearm.addOrReplaceChild("right_anchor", CubeListBuilder.create().texOffs(0, 130).mirror().addBox(-5.5F, 1.5F, -6.0F, 11.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(50, 130).mirror().addBox(-7.5F, 5.0F, -2.5F, 15.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(227, 100).mirror().addBox(-3.5F, 13.5F, -3.5F, 7.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(94, 130).mirror().addBox(-4.5F, 17.5F, -4.5F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_anchor_head = right_anchor.addOrReplaceChild("right_anchor_head", CubeListBuilder.create().texOffs(0, 158).mirror().addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(14, 158).mirror().addBox(-5.5F, 1.0F, -1.0F, 11.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(14, 164).mirror().addBox(-3.0F, 8.0F, -2.0F, 6.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(36, 164).mirror().addBox(-7.0F, 7.0F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(36, 164).addBox(3.0F, 7.0F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(52, 158).mirror().addBox(-9.0F, 2.0F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(52, 158).addBox(6.0F, 2.0F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 21.5F, 0.0F));

        PartDefinition right_dart_gun = right_forearm.addOrReplaceChild("right_dart_gun", CubeListBuilder.create().texOffs(0, 180).mirror().addBox(-5.0F, 1.5F, -5.5F, 10.0F, 9.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(44, 180).mirror().addBox(-2.0F, 2.5F, -8.5F, 4.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(60, 180).mirror().addBox(-4.5F, 10.5F, -4.5F, 9.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(98, 180).mirror().addBox(-3.0F, 16.5F, -3.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(124, 180).mirror().addBox(-2.0F, 20.5F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(142, 180).mirror().addBox(-2.5F, 29.5F, -2.5F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_drill = right_forearm.addOrReplaceChild("right_drill", CubeListBuilder.create().texOffs(0, 206).mirror().addBox(-5.5F, 1.5F, -6.0F, 11.0F, 9.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(48, 206).mirror().addBox(-2.0F, 3.0F, -8.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(62, 206).mirror().addBox(-4.5F, 10.5F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(100, 206).mirror().addBox(-5.0F, 13.5F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_drill_bit = right_drill.addOrReplaceChild("right_drill_bit", CubeListBuilder.create().texOffs(0, 230).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(34, 230).mirror().addBox(-3.0F, 5.0F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(60, 230).mirror().addBox(-2.0F, 10.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(78, 230).mirror().addBox(-1.0F, 14.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 15.5F, 0.0F));

        PartDefinition right_shield = right_forearm.addOrReplaceChild("right_shield", CubeListBuilder.create().texOffs(164, 128).mirror().addBox(-5.5F, 1.5F, -6.0F, 11.0F, 9.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(212, 128).mirror().addBox(-7.5F, 1.0F, -4.0F, 2.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(212, 128).addBox(5.5F, 1.0F, -4.0F, 2.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
        .texOffs(164, 150).mirror().addBox(-4.5F, 10.5F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_shield_emitter = right_shield.addOrReplaceChild("right_shield_emitter", CubeListBuilder.create().texOffs(164, 163).mirror().addBox(-6.0F, 0.0F, -6.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(202, 150).mirror().addBox(-2.0F, 3.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(220, 150).mirror().addBox(-1.0F, 3.0F, -6.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(220, 150).mirror().addBox(-1.0F, 3.0F, 4.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(220, 150).mirror().addBox(-6.0F, 3.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(220, 150).addBox(4.0F, 3.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.5F, 0.0F));

        PartDefinition right_pulse = right_forearm.addOrReplaceChild("right_pulse", CubeListBuilder.create().texOffs(164, 180).mirror().addBox(-5.0F, 1.5F, -5.5F, 10.0F, 8.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(226, 200).mirror().addBox(-8.0F, 2.0F, -2.0F, 3.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(226, 200).addBox(5.0F, 2.0F, -2.0F, 3.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(208, 180).mirror().addBox(-3.5F, 9.5F, -3.5F, 7.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_pulse_head = right_pulse.addOrReplaceChild("right_pulse_head", CubeListBuilder.create().texOffs(164, 200).mirror().addBox(-4.5F, 0.0F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(164, 213).mirror().addBox(-6.5F, 3.0F, -6.5F, 13.0F, 3.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(202, 200).mirror().addBox(-2.5F, 5.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 15.5F, 0.0F));

        PartDefinition right_riveter = right_forearm.addOrReplaceChild("right_riveter", CubeListBuilder.create().texOffs(164, 230).mirror().addBox(-5.5F, 1.5F, -6.0F, 11.0F, 9.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(86, 230).mirror().addBox(-4.0F, 2.0F, 6.0F, 8.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(114, 243).mirror().addBox(-8.5F, 3.0F, -2.5F, 3.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(114, 230).mirror().addBox(-4.5F, 10.5F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_riveter_barrels = right_riveter.addOrReplaceChild("right_riveter_barrels", CubeListBuilder.create().texOffs(222, 230).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(212, 230).mirror().addBox(1.0F, 2.0F, -3.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(212, 230).mirror().addBox(1.0F, 2.0F, 1.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(212, 230).mirror().addBox(-3.0F, 2.0F, -3.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(212, 230).mirror().addBox(-3.0F, 2.0F, 1.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(222, 230).mirror().addBox(-4.0F, 10.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 13.5F, 0.0F));

        PartDefinition left_arm = torso.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(89, 43).addBox(-4.0F, 1.0F, -4.5F, 8.0F, 16.0F, 9.0F, new CubeDeformation(0.0F))
        .texOffs(31, 109).addBox(-3.0F, 17.0F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(22.0F, -25.0F, 1.5F));

        PartDefinition left_forearm = left_arm.addOrReplaceChild("left_forearm", CubeListBuilder.create().texOffs(162, 38).addBox(-5.5F, 1.5F, -6.0F, 11.0F, 15.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(227, 100).addBox(-3.5F, 16.5F, -3.5F, 7.0F, 4.0F, 7.0F, new CubeDeformation(0.0F))
        .texOffs(31, 95).addBox(-4.5F, 20.5F, -4.5F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 19.5F, 0.0F));

        PartDefinition left_claw_outer = left_forearm.addOrReplaceChild("left_claw_outer", CubeListBuilder.create().texOffs(242, 87).addBox(-1.5F, 0.0F, -2.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 23.5F, -3.0F));

        PartDefinition left_claw_inner = left_forearm.addOrReplaceChild("left_claw_inner", CubeListBuilder.create().texOffs(242, 87).addBox(-1.5F, 0.0F, -2.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 23.5F, -3.0F));

        PartDefinition left_claw_thumb = left_forearm.addOrReplaceChild("left_claw_thumb", CubeListBuilder.create().texOffs(227, 87).addBox(-2.0F, 0.0F, -0.5F, 4.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 23.5F, 3.0F));

        PartDefinition left_anchor = left_forearm.addOrReplaceChild("left_anchor", CubeListBuilder.create().texOffs(0, 130).addBox(-5.5F, 1.5F, -6.0F, 11.0F, 12.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(50, 130).addBox(-7.5F, 5.0F, -2.5F, 15.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(227, 100).addBox(-3.5F, 13.5F, -3.5F, 7.0F, 4.0F, 7.0F, new CubeDeformation(0.0F))
        .texOffs(94, 130).addBox(-4.5F, 17.5F, -4.5F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_anchor_head = left_anchor.addOrReplaceChild("left_anchor_head", CubeListBuilder.create().texOffs(0, 158).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(14, 158).addBox(-5.5F, 1.0F, -1.0F, 11.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(14, 164).addBox(-3.0F, 8.0F, -2.0F, 6.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(36, 164).addBox(3.0F, 7.0F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(36, 164).mirror().addBox(-7.0F, 7.0F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(52, 158).addBox(6.0F, 2.0F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(52, 158).mirror().addBox(-9.0F, 2.0F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 21.5F, 0.0F));

        PartDefinition left_dart_gun = left_forearm.addOrReplaceChild("left_dart_gun", CubeListBuilder.create().texOffs(0, 180).addBox(-5.0F, 1.5F, -5.5F, 10.0F, 9.0F, 11.0F, new CubeDeformation(0.0F))
        .texOffs(44, 180).addBox(-2.0F, 2.5F, -8.5F, 4.0F, 7.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(60, 180).addBox(-4.5F, 10.5F, -4.5F, 9.0F, 6.0F, 9.0F, new CubeDeformation(0.0F))
        .texOffs(98, 180).addBox(-3.0F, 16.5F, -3.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(124, 180).addBox(-2.0F, 20.5F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(142, 180).addBox(-2.5F, 29.5F, -2.5F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_drill = left_forearm.addOrReplaceChild("left_drill", CubeListBuilder.create().texOffs(0, 206).addBox(-5.5F, 1.5F, -6.0F, 11.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(48, 206).addBox(-2.0F, 3.0F, -8.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(62, 206).addBox(-4.5F, 10.5F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
        .texOffs(100, 206).addBox(-5.0F, 13.5F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_drill_bit = left_drill.addOrReplaceChild("left_drill_bit", CubeListBuilder.create().texOffs(0, 230).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.0F))
        .texOffs(34, 230).addBox(-3.0F, 5.0F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(60, 230).addBox(-2.0F, 10.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(78, 230).addBox(-1.0F, 14.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.5F, 0.0F));

        PartDefinition left_shield = left_forearm.addOrReplaceChild("left_shield", CubeListBuilder.create().texOffs(164, 128).addBox(-5.5F, 1.5F, -6.0F, 11.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(212, 128).addBox(5.5F, 1.0F, -4.0F, 2.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
        .texOffs(212, 128).mirror().addBox(-7.5F, 1.0F, -4.0F, 2.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(164, 150).addBox(-4.5F, 10.5F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_shield_emitter = left_shield.addOrReplaceChild("left_shield_emitter", CubeListBuilder.create().texOffs(164, 163).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(202, 150).addBox(-2.0F, 3.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(220, 150).addBox(-1.0F, 3.0F, -6.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(220, 150).addBox(-1.0F, 3.0F, 4.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(220, 150).addBox(4.0F, 3.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(220, 150).mirror().addBox(-6.0F, 3.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 13.5F, 0.0F));

        PartDefinition left_pulse = left_forearm.addOrReplaceChild("left_pulse", CubeListBuilder.create().texOffs(164, 180).addBox(-5.0F, 1.5F, -5.5F, 10.0F, 8.0F, 11.0F, new CubeDeformation(0.0F))
        .texOffs(226, 200).addBox(5.0F, 2.0F, -2.0F, 3.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(226, 200).mirror().addBox(-8.0F, 2.0F, -2.0F, 3.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(208, 180).addBox(-3.5F, 9.5F, -3.5F, 7.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_pulse_head = left_pulse.addOrReplaceChild("left_pulse_head", CubeListBuilder.create().texOffs(164, 200).addBox(-4.5F, 0.0F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
        .texOffs(164, 213).addBox(-6.5F, 3.0F, -6.5F, 13.0F, 3.0F, 13.0F, new CubeDeformation(0.0F))
        .texOffs(202, 200).addBox(-2.5F, 5.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.5F, 0.0F));

        PartDefinition left_riveter = left_forearm.addOrReplaceChild("left_riveter", CubeListBuilder.create().texOffs(164, 230).addBox(-5.5F, 1.5F, -6.0F, 11.0F, 9.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(86, 230).addBox(-4.0F, 2.0F, 6.0F, 8.0F, 8.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(114, 243).addBox(5.5F, 3.0F, -2.5F, 3.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(114, 230).addBox(-4.5F, 10.5F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_riveter_barrels = left_riveter.addOrReplaceChild("left_riveter_barrels", CubeListBuilder.create().texOffs(222, 230).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
        .texOffs(212, 230).addBox(-3.0F, 2.0F, -3.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(212, 230).addBox(-3.0F, 2.0F, 1.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(212, 230).addBox(1.0F, 2.0F, -3.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(212, 230).addBox(1.0F, 2.0F, 1.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(222, 230).addBox(-4.0F, 10.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.5F, 0.0F));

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
        this.right_limb.fit(entity.getArm(true), entity.isAnchorOut(true));
        this.left_limb.fit(entity.getArm(false), entity.isAnchorOut(false));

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

        this.animate(motion.overheat, SeaTitanAnimations.MISC_OVERHEAT, ageInTicks, 1.0f);

        float look = entity.getViewXRot(partial) * Mth.DEG_TO_RAD * motion.power(partial) * (1.0f - smoothStep(motion.stalled(partial)));
        poseLimb(this.right_limb, entity, true, partial, look, motion.rightPunch);
        poseLimb(this.left_limb, entity, false, partial, look, motion.leftPunch);
    }

    private void poseLimb(Limb limb, T entity, boolean right, float partial, float look, AnimationState punch) {
        SeaTitanMotion motion = entity.motion;
        ModelPart arm = limb.arm();
        ModelPart forearm = limb.forearm();
        arm.xRot += look * aim(arm);

        float hold = smoothStep(motion.hold(right, partial));
        forearm.xRot *= 1.0f - hold;
        forearm.yRot *= 1.0f - hold;
        forearm.zRot *= 1.0f - hold;
        reachFor(arm, forearm, motion.punchTarget(right, partial), Math.max(punchReach(punch), hold));

        float charge = motion.charge(right, partial);
        float recoil = motion.recoil(right, partial);
        limb.drillBit().yRot = motion.spin(right, partial);
        limb.barrels().yRot = motion.spin(right, partial);
        limb.shieldEmitter().y += hold * EMITTER_PIXELS;
        limb.pulseHead().y += recoil * PULSE_POP_PIXELS - smoothStep(charge) * PULSE_DRAW_PIXELS;
        forearm.y -= recoil * RECOIL_PIXELS;
        float tremor = entity.isDrilling(right) ? hold : charge * charge;
        if (tremor > 0.0f) {
            float shudder = (entity.tickCount + partial) * SHUDDER_SPEED;
            arm.xRot += Mth.sin(shudder) * SHUDDER * tremor;
            arm.zRot += Mth.cos(shudder * 1.3f) * SHUDDER * tremor;
        }
    }

    public void moveToAnchorDock(PoseStack poseStack, boolean right) {
        Limb limb = right ? this.right_limb : this.left_limb;
        moveToCockpit(poseStack);
        limb.arm().translateAndRotate(poseStack);
        limb.forearm().translateAndRotate(poseStack);
        poseStack.translate(0.0f, ANCHOR_DOCK / 16.0f, 0.0f);
    }

    public void renderAnchorHead(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay) {
        ModelPart head = this.right_limb.anchorHead();
        boolean docked = head.visible;
        head.visible = true;
        poseStack.pushPose();
        poseStack.translate(0.0f, -ANCHOR_DOCK / 16.0f, 0.0f);
        head.render(poseStack, vertexConsumer, packedLight, packedOverlay);
        poseStack.popPose();
        head.visible = docked;
    }

    private static float punchReach(AnimationState punch) {
        if (!punch.isStarted()) return 0.0f;
        float time = punch.getAccumulatedTime() / 1000.0f;
        return smoothStep((time - REACH_START) / (REACH_FULL - REACH_START)) * (1.0f - smoothStep((time - REACH_RELEASE) / (REACH_END - REACH_RELEASE)));
    }

    private void reachFor(ModelPart arm, ModelPart forearm, Vec3 target, float weight) {
        if (weight <= 0.0f || target.lengthSqr() == 0.0) return;
        Matrix4f torsoFrame = new Matrix4f();
        for (ModelPart part : new ModelPart[]{this.ALL2, this.ALL, this.torso}) {
            torsoFrame.translate(part.x, part.y, part.z).rotateZYX(part.zRot, part.yRot, part.xRot);
        }
        Vector3f wanted = new Vector3f((float) target.x, (float) (MODEL_TOP - target.y), (float) -target.z).mul(16.0f);
        torsoFrame.invert().transformPosition(wanted).sub(arm.x, arm.y, arm.z);
        Quaternionf pose = new Quaternionf().rotationZYX(arm.zRot, arm.yRot, arm.xRot);
        Vector3f fist = new Vector3f(0.0f, FIST_LENGTH, 0.0f)
                .rotate(new Quaternionf().rotationZYX(forearm.zRot, forearm.yRot, forearm.xRot))
                .add(forearm.x, forearm.y, forearm.z)
                .mul(arm.xScale, arm.yScale, arm.zScale)
                .rotate(pose);
        if (wanted.lengthSquared() < 1.0f || fist.lengthSquared() < 1.0f) return;

        Vector3f angles = new Quaternionf().slerp(new Quaternionf().rotationTo(fist, wanted), weight).mul(pose).get(new Matrix3f()).getEulerAnglesZYX(new Vector3f());
        arm.setRotation(angles.x, angles.y, angles.z);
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
