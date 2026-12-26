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
import net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity;
import net.tiew.operationWild.entity.client.animation.PrayingMantisAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class PrayingMantisModel<T extends PrayingMantisEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "praying_mantis_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/tiger/tiger_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float MOVE_WEIGHT_FACTOR = 5.0f;
    private static final float HEAD_YAW_LIMIT = 60f;
    private static final float HEAD_PITCH_LIMIT = 35f;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(PrayingMantisAnimations.SEDATED_FALL, PrayingMantisAnimations.SEDATED_REST, PrayingMantisAnimations.SEDATED_WAKE);
    private static final Vector3f ANIM_VECTOR = new Vector3f();

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart tail_2;
    private final ModelPart left_wing;
    private final ModelPart right_wing;
    private final ModelPart thorax;
    private final ModelPart head;
    private final ModelPart left_eye;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eye;
    private final ModelPart right_eyeBall;
    private final ModelPart left_mandible;
    private final ModelPart right_mandible;
    private final ModelPart left_antenna;
    private final ModelPart right_antenna;
    private final ModelPart left_arm;
    private final ModelPart left_arm_femur;
    private final ModelPart left_arm_tibia;
    private final ModelPart left_arm_claw;
    private final ModelPart right_arm;
    private final ModelPart right_arm_femur;
    private final ModelPart right_arm_tibia;
    private final ModelPart right_arm_claw;
    private final ModelPart left_leg_0;
    private final ModelPart left_leg_0_femur;
    private final ModelPart left_leg_0_tibia;
    private final ModelPart right_leg_0;
    private final ModelPart right_leg_0_femur;
    private final ModelPart right_leg_0_tibia;
    private final ModelPart left_leg_1;
    private final ModelPart left_leg_1_femur;
    private final ModelPart left_leg_1_tibia;
    private final ModelPart right_leg_1;
    private final ModelPart right_leg_1_femur;
    private final ModelPart right_leg_1_tibia;
    private final ModelPart mainFlag;
    private final ModelPart flag;

    public PrayingMantisModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.body = this.ALL.getChild("body");
        this.tail = this.body.getChild("tail");
        this.tail_2 = this.tail.getChild("tail_2");
        this.left_wing = this.body.getChild("left_wing");
        this.right_wing = this.body.getChild("right_wing");
        this.thorax = this.body.getChild("thorax");
        this.head = this.thorax.getChild("head");
        this.left_eye = this.head.getChild("left_eye");
        this.left_eyeBall = this.left_eye.getChild("left_eyeBall");
        this.right_eye = this.head.getChild("right_eye");
        this.right_eyeBall = this.right_eye.getChild("right_eyeBall");
        this.left_mandible = this.head.getChild("left_mandible");
        this.right_mandible = this.head.getChild("right_mandible");
        this.left_antenna = this.head.getChild("left_antenna");
        this.right_antenna = this.head.getChild("right_antenna");
        this.left_arm = this.thorax.getChild("left_arm");
        this.left_arm_femur = this.left_arm.getChild("left_arm_femur");
        this.left_arm_tibia = this.left_arm_femur.getChild("left_arm_tibia");
        this.left_arm_claw = this.left_arm_tibia.getChild("left_arm_claw");
        this.right_arm = this.thorax.getChild("right_arm");
        this.right_arm_femur = this.right_arm.getChild("right_arm_femur");
        this.right_arm_tibia = this.right_arm_femur.getChild("right_arm_tibia");
        this.right_arm_claw = this.right_arm_tibia.getChild("right_arm_claw");
        this.left_leg_0 = this.body.getChild("left_leg_0");
        this.left_leg_0_femur = this.left_leg_0.getChild("left_leg_0_femur");
        this.left_leg_0_tibia = this.left_leg_0_femur.getChild("left_leg_0_tibia");
        this.right_leg_0 = this.body.getChild("right_leg_0");
        this.right_leg_0_femur = this.right_leg_0.getChild("right_leg_0_femur");
        this.right_leg_0_tibia = this.right_leg_0_femur.getChild("right_leg_0_tibia");
        this.left_leg_1 = this.body.getChild("left_leg_1");
        this.left_leg_1_femur = this.left_leg_1.getChild("left_leg_1_femur");
        this.left_leg_1_tibia = this.left_leg_1_femur.getChild("left_leg_1_tibia");
        this.right_leg_1 = this.body.getChild("right_leg_1");
        this.right_leg_1_femur = this.right_leg_1.getChild("right_leg_1_femur");
        this.right_leg_1_tibia = this.right_leg_1_femur.getChild("right_leg_1_tibia");
        this.mainFlag = this.body.hasChild("mainFlag") ? this.body.getChild("mainFlag") : null;
        this.flag = this.mainFlag != null ? this.mainFlag.getChild("flag") : null;

        if (this.mainFlag != null) this.mainFlag.visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(19, 49).addBox(-3.5F, -3.0F, -5.0F, 7.0F, 6.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 82).addBox(-4.0F, -5.25F, -4.0F, 8.0F, 1.0F, 9.0F, new CubeDeformation(0.5F))
                .texOffs(36, 82).addBox(-3.5F, -3.0F, -5.0F, 7.0F, 6.0F, 8.0F, new CubeDeformation(0.35F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(71, 27).addBox(-4.5F, -3.5F, 0.0F, 9.0F, 7.0F, 18.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.1047F, 0.0F, 0.0F));

        tail.addOrReplaceChild("tail_2", CubeListBuilder.create().texOffs(50, 53).addBox(-3.5F, -2.5F, -0.5F, 7.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.5F, 18.0F, 0.0698F, 0.0F, 0.0F));

        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -1.0F, -1.0F, 5.0F, 1.0F, 30.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.1047F, -0.0175F, 0.0873F));

        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-5.0F, -1.0F, -1.0F, 5.0F, 1.0F, 30.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.1047F, 0.0175F, -0.0873F));

        PartDefinition thorax = body.addOrReplaceChild("thorax", CubeListBuilder.create().texOffs(98, 0).addBox(-2.5F, -18.0F, -2.5F, 5.0F, 20.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(106, 53).addBox(-3.5F, -17.0F, 1.0F, 7.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.5F, -3.0F, 0.8727F, 0.0F, 0.0F));

        PartDefinition head = thorax.addOrReplaceChild("head", CubeListBuilder.create().texOffs(79, 53).addBox(-4.0F, -4.5F, -5.5F, 8.0F, 7.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(0, 64).addBox(-2.5F, 2.5F, -5.1F, 5.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(68, 82).addBox(-2.5F, 2.5F, -5.1F, 5.0F, 3.0F, 4.0F, new CubeDeformation(0.25F))
                .texOffs(0, 94).addBox(-6.5F, 4.0F, -3.6F, 13.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(0, 97).addBox(-6.55F, -4.5F, -4.5F, 0.0F, 10.0F, 15.0F, new CubeDeformation(0.01F))
                .texOffs(0, 97).mirror().addBox(6.55F, -4.5F, -4.5F, 0.0F, 10.0F, 15.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, -17.0F, -0.5F, -0.8727F, 0.0F, 0.0F));

        PartDefinition left_eye = head.addOrReplaceChild("left_eye", CubeListBuilder.create().texOffs(47, 32).addBox(-1.0F, -6.5F, -3.2F, 3.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, 1.5F, -3.0F, 0.0F, 0.0F, 0.2094F));

        left_eye.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(117, 15).addBox(-1.5F, -0.5F, -3.2F, 3.0F, 2.0F, 0.0F, new CubeDeformation(0.02F))
                .texOffs(0, 55).addBox(1.5F, -0.5F, -3.2F, 0.0F, 2.0F, 6.0F, new CubeDeformation(0.02F)), PartPose.offset(0.5F, -6.0F, 0.0F));

        PartDefinition right_eye = head.addOrReplaceChild("right_eye", CubeListBuilder.create().texOffs(47, 32).mirror().addBox(-2.0F, -6.5F, -3.2F, 3.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-4.0F, 1.5F, -3.0F, 0.0F, 0.0F, -0.2094F));

        right_eye.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(117, 15).mirror().addBox(-1.5F, -0.5F, -3.2F, 3.0F, 2.0F, 0.0F, new CubeDeformation(0.02F)).mirror(false)
                .texOffs(0, 55).mirror().addBox(-1.5F, -0.5F, -3.2F, 0.0F, 2.0F, 6.0F, new CubeDeformation(0.02F)).mirror(false), PartPose.offset(-0.5F, -6.0F, 0.0F));

        head.addOrReplaceChild("left_mandible", CubeListBuilder.create().texOffs(50, 47).addBox(-0.9F, -0.1F, -1.2F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.2F, 5.0F, -3.5F, 0.0F, 0.0F, -0.0873F));

        head.addOrReplaceChild("right_mandible", CubeListBuilder.create().texOffs(50, 47).mirror().addBox(-1.1F, -0.1F, -1.2F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.2F, 5.0F, -3.5F, 0.0F, 0.0F, 0.0873F));

        head.addOrReplaceChild("left_antenna", CubeListBuilder.create().texOffs(71, 0).addBox(0.0F, -13.0F, -0.5F, 0.0F, 13.0F, 13.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(2.0F, -4.5F, -4.5F, 0.1396F, 0.4189F, 0.2443F));

        head.addOrReplaceChild("right_antenna", CubeListBuilder.create().texOffs(71, 0).mirror().addBox(0.0F, -13.0F, -0.5F, 0.0F, 13.0F, 13.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-2.0F, -4.5F, -4.5F, 0.1396F, -0.4189F, -0.2443F));

        PartDefinition left_arm = thorax.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(19, 32).addBox(-1.5F, -0.5F, -2.0F, 3.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.8F, -11.5F, -1.5F, -1.1345F, -0.3491F, 0.0F));

        PartDefinition left_arm_femur = left_arm.addOrReplaceChild("left_arm_femur", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, -15.5F, -2.5F, 4.0F, 17.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(117, 0).addBox(0.0F, -10.5F, -5.5F, 0.0F, 11.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 10.5F, 0.0F, 1.309F, 0.0F, 0.0F));

        PartDefinition left_arm_tibia = left_arm_femur.addOrReplaceChild("left_arm_tibia", CubeListBuilder.create().texOffs(34, 32).addBox(-1.5F, -0.7F, -2.0F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(124, 0).addBox(-0.3F, 2.3F, 1.0F, 0.0F, 11.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, -14.3F, -1.5F, -0.733F, 0.0F, 0.0F));

        left_arm_tibia.addOrReplaceChild("left_arm_claw", CubeListBuilder.create().texOffs(124, 14).addBox(-0.5F, -0.5F, -0.6F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 11.8F, -1.0F, 0.2443F, 0.0F, 0.0F));

        PartDefinition right_arm = thorax.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(19, 32).mirror().addBox(-1.5F, -0.5F, -2.0F, 3.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-2.8F, -11.5F, -1.5F, -1.1345F, 0.3491F, 0.0F));

        PartDefinition right_arm_femur = right_arm.addOrReplaceChild("right_arm_femur", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(-2.0F, -15.5F, -2.5F, 4.0F, 17.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(117, 0).mirror().addBox(0.0F, -10.5F, -5.5F, 0.0F, 11.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 10.5F, 0.0F, 1.309F, 0.0F, 0.0F));

        PartDefinition right_arm_tibia = right_arm_femur.addOrReplaceChild("right_arm_tibia", CubeListBuilder.create().texOffs(34, 32).mirror().addBox(-1.5F, -0.7F, -2.0F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(124, 0).mirror().addBox(0.3F, 2.3F, 1.0F, 0.0F, 11.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, -14.3F, -1.5F, -0.733F, 0.0F, 0.0F));

        right_arm_tibia.addOrReplaceChild("right_arm_claw", CubeListBuilder.create().texOffs(124, 14).mirror().addBox(-0.5F, -0.5F, -0.6F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 11.8F, -1.0F, 0.2443F, 0.0F, 0.0F));

        PartDefinition left_leg_0 = body.addOrReplaceChild("left_leg_0", CubeListBuilder.create(), PartPose.offsetAndRotation(2.6F, 1.0F, -3.4F, 0.0F, 0.6283F, 0.0F));

        PartDefinition left_leg_0_femur = left_leg_0.addOrReplaceChild("left_leg_0_femur", CubeListBuilder.create().texOffs(19, 66).addBox(0.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.151F));

        left_leg_0_femur.addOrReplaceChild("left_leg_0_tibia", CubeListBuilder.create().texOffs(0, 73).addBox(-1.0F, -1.0F, -1.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(13.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.3233F));

        PartDefinition right_leg_0 = body.addOrReplaceChild("right_leg_0", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.6F, 1.0F, -3.4F, 0.0F, -0.6283F, 0.0F));

        PartDefinition right_leg_0_femur = right_leg_0.addOrReplaceChild("right_leg_0_femur", CubeListBuilder.create().texOffs(19, 66).mirror().addBox(-13.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.151F));

        right_leg_0_femur.addOrReplaceChild("right_leg_0_tibia", CubeListBuilder.create().texOffs(0, 73).mirror().addBox(-21.0F, -1.0F, -1.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.1F)).mirror(false), PartPose.offsetAndRotation(-13.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3233F));

        PartDefinition left_leg_1 = body.addOrReplaceChild("left_leg_1", CubeListBuilder.create(), PartPose.offsetAndRotation(2.6F, 1.0F, 1.0F, 0.0F, -0.6632F, 0.0F));

        PartDefinition left_leg_1_femur = left_leg_1.addOrReplaceChild("left_leg_1_femur", CubeListBuilder.create().texOffs(52, 66).addBox(0.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.0803F));

        left_leg_1_femur.addOrReplaceChild("left_leg_1_tibia", CubeListBuilder.create().texOffs(49, 73).addBox(-1.0F, -1.0F, -1.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(13.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.1526F));

        PartDefinition right_leg_1 = body.addOrReplaceChild("right_leg_1", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.6F, 1.0F, 1.0F, 0.0F, 0.6632F, 0.0F));

        PartDefinition right_leg_1_femur = right_leg_1.addOrReplaceChild("right_leg_1_femur", CubeListBuilder.create().texOffs(52, 66).mirror().addBox(-13.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0803F));

        right_leg_1_femur.addOrReplaceChild("right_leg_1_tibia", CubeListBuilder.create().texOffs(49, 73).mirror().addBox(-21.0F, -1.0F, -1.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.1F)).mirror(false), PartPose.offsetAndRotation(-13.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.1526F));

        addFlagParts(body);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    public static void addFlagParts(PartDefinition body) {
        PartDefinition mainFlag = body.addOrReplaceChild("mainFlag", CubeListBuilder.create().texOffs(15, 1).addBox(-0.5F, -18.75F, -0.5F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -18.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -6.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(7, 15).addBox(-1.0F, -3.725F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(7, 15).addBox(-1.0F, 0.275F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(0, 8).addBox(-1.0F, -2.725F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F))
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, -5.0F, 4.5F));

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
            case 1 -> PrayingMantisAnimations.ATTACK_STRIKE;
            case 2 -> PrayingMantisAnimations.ATTACK_STRIKE_2;
            case 3 -> PrayingMantisAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return index == 3 ? 1.23f : 1.25f;
    }

    @Override
    public void setupAnim(T prayingMantis, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(prayingMantis, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(prayingMantis, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, prayingMantis, SEDATION, ageInTicks);
        this.head.xRot += prayingMantis.getSedatedHeadNod(ageInTicks) * sedation;

        if (prayingMantis.isBaby()) {
            float maturationPercent = (float) prayingMantis.getMaturationPercentage() / 100f;
            float headScale = 1.5f - 0.5f * maturationPercent;

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(prayingMantis);
    }

    private void setupAwakeAnim(T prayingMantis, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (prayingMantis.napInState.isStarted()) {
            this.animate(prayingMantis.napInState, PrayingMantisAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (prayingMantis.napOutState.isStarted()) {
            this.animate(prayingMantis.napOutState, PrayingMantisAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (prayingMantis.isRestPosed()) {
            this.animate(prayingMantis.restAnimationState, PrayingMantisAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        float pt = Mth.clamp(ageInTicks - prayingMantis.tickCount, 0f, 1f);
        float cling = smoothStep(prayingMantis.clingBlend(pt));
        this.applyHeadRotation(netHeadYaw * (1f - cling), headPitch * (1f - cling));

        animateCombos(prayingMantis, ageInTicks);

        if (prayingMantis.transitionSitIdle.isStarted()) {
            this.animate(prayingMantis.transitionSitIdle, PrayingMantisAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (prayingMantis.transitionIdleSit.isStarted()) {
            this.animate(prayingMantis.transitionIdleSit, PrayingMantisAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (prayingMantis.isSitting()) {
            this.animate(prayingMantis.sittingAnimationState, PrayingMantisAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float swim = swimWeight(prayingMantis, ageInTicks) * (1f - cling);
        float fly = smoothStep(prayingMantis.flyBlend(pt)) * (1f - swim);
        float ground = (1f - swim) * (1f - fly);

        this.animateWeighted(prayingMantis.idleAnimationState, PrayingMantisAnimations.MISC_IDLE, ageInTicks, 1.0f, ground);
        this.animateWeighted(prayingMantis.groomAnimationState, PrayingMantisAnimations.MISC_GROOM, ageInTicks, 1.0f, ground);
        this.animateWeighted(prayingMantis.threatAnimationState, PrayingMantisAnimations.MISC_THREAT, ageInTicks, 1.0f, ground);

        float moving = Math.min(1f, limbSwingAmount * MOVE_WEIGHT_FACTOR) * ground;
        float run = smoothStep(prayingMantis.runBlend(pt));
        double gait = prayingMantis.gait(pt);
        animateGait(PrayingMantisAnimations.MOVE_WALK, gait * PrayingMantisEntity.WALK_MS_PER_BLOCK, moving * (1f - run));
        animateGait(PrayingMantisAnimations.MOVE_RUN, gait * PrayingMantisEntity.RUN_MS_PER_BLOCK, moving * run);

        animateSwim(prayingMantis, PrayingMantisAnimations.SWIM, ageInTicks, swim);
        if (fly > 0.001f) {
            KeyframeAnimations.animate(this, PrayingMantisAnimations.FLY, (long) (ageInTicks * 50f), fly, ANIM_VECTOR);
            float glide = smoothStep(prayingMantis.glideBlend(pt)) * fly;
            this.ALL.xRot += prayingMantis.glideTilt(pt) * glide * Mth.DEG_TO_RAD;
            this.ALL.zRot -= prayingMantis.glideRoll(pt) * glide * Mth.DEG_TO_RAD;
        }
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

    private void captureBodyState(PrayingMantisEntity prayingMantis) {
        if (!prayingMantis.level().isClientSide()) return;
        prayingMantis.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        prayingMantis.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));

        PoseStack bones = new PoseStack();
        this.ALL2.translateAndRotate(bones);
        this.ALL.translateAndRotate(bones);
        this.body.translateAndRotate(bones);
        prayingMantis.boneMatrix = new Matrix4f(bones.last().pose());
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

    public void copyPoseFrom(PrayingMantisModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.body.copyFrom(src.body);
        this.tail.copyFrom(src.tail);
        this.tail_2.copyFrom(src.tail_2);
        this.left_wing.copyFrom(src.left_wing);
        this.right_wing.copyFrom(src.right_wing);
        this.thorax.copyFrom(src.thorax);
        this.head.copyFrom(src.head);
        this.left_eye.copyFrom(src.left_eye);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eye.copyFrom(src.right_eye);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.left_mandible.copyFrom(src.left_mandible);
        this.right_mandible.copyFrom(src.right_mandible);
        this.left_antenna.copyFrom(src.left_antenna);
        this.right_antenna.copyFrom(src.right_antenna);
        this.left_arm.copyFrom(src.left_arm);
        this.left_arm_femur.copyFrom(src.left_arm_femur);
        this.left_arm_tibia.copyFrom(src.left_arm_tibia);
        this.left_arm_claw.copyFrom(src.left_arm_claw);
        this.right_arm.copyFrom(src.right_arm);
        this.right_arm_femur.copyFrom(src.right_arm_femur);
        this.right_arm_tibia.copyFrom(src.right_arm_tibia);
        this.right_arm_claw.copyFrom(src.right_arm_claw);
        this.left_leg_0.copyFrom(src.left_leg_0);
        this.left_leg_0_femur.copyFrom(src.left_leg_0_femur);
        this.left_leg_0_tibia.copyFrom(src.left_leg_0_tibia);
        this.right_leg_0.copyFrom(src.right_leg_0);
        this.right_leg_0_femur.copyFrom(src.right_leg_0_femur);
        this.right_leg_0_tibia.copyFrom(src.right_leg_0_tibia);
        this.left_leg_1.copyFrom(src.left_leg_1);
        this.left_leg_1_femur.copyFrom(src.left_leg_1_femur);
        this.left_leg_1_tibia.copyFrom(src.left_leg_1_tibia);
        this.right_leg_1.copyFrom(src.right_leg_1);
        this.right_leg_1_femur.copyFrom(src.right_leg_1_femur);
        this.right_leg_1_tibia.copyFrom(src.right_leg_1_tibia);
    }
}
