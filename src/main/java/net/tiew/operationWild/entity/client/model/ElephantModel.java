package net.tiew.operationWild.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.client.animation.ElephantAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import net.tiew.operationWild.entity.variants.ElephantVariant;
import net.tiew.operationWild.event.ClientEvents;

public class ElephantModel<T extends ElephantEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "elephant_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/elephant/elephant_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final float REST_POSE_Y_SUM = -9f;

    private static final org.joml.Vector3f WALK_ANIM_VECTOR = new org.joml.Vector3f();

    private static final org.joml.Vector3f BLEND_ANIM_VECTOR = new org.joml.Vector3f();

    private static final float ALARM_BLEND_IN_MS = 250f;
    private static final float ALARM_BLEND_OUT_MS = 300f;
    private static final float SHOULDER_BASH_BLEND_IN_MS = 100f;
    private static final float SHOULDER_BASH_BLEND_OUT_MS = 150f;
    private static final long SHOULDER_BASH_LENGTH_MS = OWAttacksConstants.Elephant.SHOULDER_BASH_DURATION_TICKS * 50L;

    public float externalChargeHeadPitch = 0f;

    public double externalWalkTimeMs = 0;

    public float externalBankRoll = 0f;


    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart right_arm;
    private final ModelPart right_leg;
    private final ModelPart left_leg;
    private final ModelPart left_arm;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart left_ear;
    private final ModelPart right_ear;
    private final ModelPart trunk;
    private final ModelPart trunk2;
    private final ModelPart left_eyeBall;
    private final ModelPart right_eyeBall;
    private final ModelPart tail;
    private final ModelPart tail2;
    private final ModelPart demon_left_wing;
    private final ModelPart demon_right_wing;
    private final ModelPart mainFlag;
    private final ModelPart flag;

    public ElephantModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.right_arm = this.ALL.getChild("right_arm");
        this.right_leg = this.ALL.getChild("right_leg");
        this.left_leg = this.ALL.getChild("left_leg");
        this.left_arm = this.ALL.getChild("left_arm");
        this.body = this.ALL.getChild("body");
        this.head = this.body.getChild("head");
        this.left_ear = this.head.getChild("left_ear");
        this.right_ear = this.head.getChild("right_ear");
        this.trunk = this.head.getChild("trunk");
        this.trunk2 = this.trunk.getChild("trunk2");
        this.left_eyeBall = this.head.getChild("left_eyeBall");
        this.right_eyeBall = this.head.getChild("right_eyeBall");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.demon_left_wing = this.body.getChild("demon_left_wing");
        this.demon_right_wing = this.body.getChild("demon_right_wing");

        this.mainFlag = this.body.hasChild("mainFlag") ? this.body.getChild("mainFlag") : null;
        this.flag = this.mainFlag != null ? this.mainFlag.getChild("flag") : null;
        if (this.mainFlag != null) this.mainFlag.visible = false;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, -7.0F, 2.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_arm = ALL.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(60, 70).mirror().addBox(-4.5F, 0.0F, -6.0F, 9.0F, 20.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-6.0F, 11.0F, -14.0F));

        PartDefinition right_leg = ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(60, 70).mirror().addBox(-4.5F, 0.0F, -6.0F, 9.0F, 20.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-8.0F, 11.0F, 14.0F));

        PartDefinition left_leg = ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(60, 70).addBox(-4.5F, 0.0F, -6.0F, 9.0F, 20.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(8.0F, 11.0F, 14.0F));

        PartDefinition left_arm = ALL.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(60, 70).addBox(-4.5F, 0.0F, -6.0F, 9.0F, 20.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, 11.0F, -14.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-13.5F, -13.0F, -21.0F, 27.0F, 26.0F, 44.0F, new CubeDeformation(0.0F))
        .texOffs(114, 186).addBox(-13.5F, -13.0F, -21.0F, 27.0F, 26.0F, 44.0F, new CubeDeformation(0.5F))
        .texOffs(242, 108).addBox(9.5F, -43.0F, -15.0F, 2.0F, 30.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(0, 220).addBox(-11.5F, -45.0F, -15.0F, 23.0F, 2.0F, 34.0F, new CubeDeformation(0.0F))
        .texOffs(121, 132).addBox(-13.5F, -47.0F, -18.0F, 27.0F, 2.0F, 40.0F, new CubeDeformation(0.0F))
        .texOffs(160, 111).addBox(-13.5F, -45.0F, 22.0F, 27.0F, 11.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(160, 111).addBox(-13.5F, -45.0F, -18.0F, 27.0F, 11.0F, 0.0F, new CubeDeformation(0.0F))
        .texOffs(242, 108).mirror().addBox(-11.5F, -43.0F, -15.0F, 2.0F, 30.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(242, 108).mirror().addBox(-11.5F, -43.0F, 17.0F, 2.0F, 30.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(242, 108).addBox(9.5F, -43.0F, 17.0F, 2.0F, 30.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(176, 0).addBox(-12.5F, -15.0F, -6.0F, 25.0F, 2.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, -1.0F));

        PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(160, 96).mirror().addBox(-11.0F, 13.0F, -28.0F, 27.0F, 11.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-14.5F, -58.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

        PartDefinition cube_r2 = body.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(160, 96).addBox(-16.0F, 13.0F, -28.0F, 27.0F, 11.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(14.5F, -58.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition cube_r3 = body.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(222, 47).mirror().addBox(0.0F, -5.0102F, -3.29F, 0.0F, 23.0F, 8.0F, new CubeDeformation(0.1F)).mirror(false), PartPose.offsetAndRotation(0.6F, 7.75F, -22.25F, 0.0F, 1.5708F, -1.8326F));

        PartDefinition cube_r4 = body.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(204, 41).mirror().addBox(0.1881F, -11.6264F, -0.2154F, 0.0F, 14.0F, 8.0F, new CubeDeformation(0.1F)).mirror(false), PartPose.offsetAndRotation(16.65F, -1.0F, -22.25F, -0.0918F, -0.3457F, 0.0316F));

        PartDefinition cube_r5 = body.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(120, -11).mirror().addBox(0.1158F, -8.8537F, -5.3647F, 0.0F, 9.0F, 30.0F, new CubeDeformation(0.1F)).mirror(false), PartPose.offsetAndRotation(15.7F, -11.0F, -18.3F, 0.3752F, -0.3683F, -0.5972F));

        PartDefinition cube_r6 = body.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(222, 47).addBox(0.0F, -5.0102F, -3.29F, 0.0F, 23.0F, 8.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(-0.6F, 7.75F, -22.25F, 0.0F, -1.5708F, 1.8326F));

        PartDefinition cube_r7 = body.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(204, 41).addBox(-0.1881F, -11.6264F, -0.2154F, 0.0F, 14.0F, 8.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(-16.65F, -1.0F, -22.25F, -0.0918F, 0.3457F, -0.0316F));

        PartDefinition cube_r8 = body.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(120, -11).addBox(-0.1158F, -8.8537F, -5.3647F, 0.0F, 9.0F, 30.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(-15.7F, -11.0F, -18.3F, 0.3752F, 0.3683F, 0.5972F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 70).addBox(-7.5F, -9.0F, -15.0F, 15.0F, 18.0F, 15.0F, new CubeDeformation(0.0F))
        .texOffs(52, 108).addBox(-7.5F, -7.0F, -0.5F, 15.0F, 17.0F, 1.0F, new CubeDeformation(0.4F))
        .texOffs(98, 108).addBox(-7.5F, -12.9F, 0.0F, 15.0F, 6.0F, 0.0F, new CubeDeformation(0.05F))
        .texOffs(98, 114).addBox(-7.5F, 10.5F, -0.1F, 15.0F, 6.0F, 0.0F, new CubeDeformation(0.05F))
        .texOffs(99, 127).addBox(-13.4F, -9.0F, -0.1F, 6.0F, 20.0F, 0.0F, new CubeDeformation(0.05F))
        .texOffs(99, 127).mirror().addBox(7.4F, -9.0F, -0.1F, 6.0F, 20.0F, 0.0F, new CubeDeformation(0.05F)).mirror(false)
        .texOffs(142, 37).addBox(-7.5F, -9.0F, -15.0F, 15.0F, 18.0F, 15.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, -7.0F, -21.0F));

        PartDefinition cube_r9 = head.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(140, 83).mirror().addBox(-9.0F, -5.0F, -9.0F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(116, 132).mirror().addBox(-8.0F, 17.0F, -17.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(140, 110).mirror().addBox(-8.0F, 3.0F, -8.0F, 3.0F, 17.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 12.0F, -9.0F, -0.3442F, 0.0594F, 0.1642F));

        PartDefinition cube_r10 = head.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(223, 211).mirror().addBox(-8.0F, 3.0F, -8.0F, 3.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(223, 184).mirror().addBox(-9.0F, -5.0F, -9.0F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(61, 163).mirror().addBox(-8.0F, 11.0F, -17.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-3.0F, 11.0F, -6.0F, -0.2898F, 0.1975F, 0.582F));

        PartDefinition cube_r11 = head.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(61, 163).addBox(5.0F, 11.0F, -17.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
        .texOffs(223, 211).addBox(5.0F, 3.0F, -8.0F, 3.0F, 11.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(223, 184).addBox(4.0F, -5.0F, -9.0F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 11.0F, -6.0F, -0.2898F, -0.1975F, -0.582F));

        PartDefinition cube_r12 = head.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(116, 132).addBox(5.0F, 17.0F, -17.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
        .texOffs(140, 110).addBox(5.0F, 3.0F, -8.0F, 3.0F, 17.0F, 3.0F, new CubeDeformation(0.0F))
        .texOffs(140, 83).addBox(4.0F, -5.0F, -9.0F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 12.0F, -9.0F, -0.3442F, -0.0594F, -0.1642F));

        PartDefinition cube_r13 = head.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(144, 187).addBox(6.0F, -10.5F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.5F, -5.5F, -11.5F, 0.1666F, -0.0859F, -0.3564F));

        PartDefinition cube_r14 = head.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(144, 187).mirror().addBox(-9.0F, -10.5F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-7.5F, -5.5F, -11.5F, 0.1666F, 0.0859F, 0.3564F));

        PartDefinition cube_r15 = head.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(24, 166).mirror().addBox(-9.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-6.5F, -7.5F, -11.5F, 0.139F, 0.126F, 0.0962F));

        PartDefinition cube_r16 = head.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(24, 166).addBox(0.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.5F, -7.5F, -11.5F, 0.139F, -0.126F, -0.0962F));

        PartDefinition left_ear = head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(0, 129).addBox(-1.0F, -12.0F, -1.0F, 19.0F, 24.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(7.5F, -1.0F, -7.0F));

        PartDefinition right_ear = head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(0, 103).mirror().addBox(-18.0F, -12.0F, -1.0F, 19.0F, 24.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-7.5F, -1.0F, -7.0F));

        PartDefinition trunk = head.addOrReplaceChild("trunk", CubeListBuilder.create().texOffs(42, 132).addBox(-3.5F, -3.0F, -4.0F, 7.0F, 16.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.0F, -16.0F));

        PartDefinition trunk2 = trunk.addOrReplaceChild("trunk2", CubeListBuilder.create().texOffs(70, 132).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 16.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.0F, 0.0F));

        PartDefinition left_eyeBall = head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(44, 105).addBox(-2.5F, -0.5F, 0.0F, 5.0F, 1.0F, 0.0F, new CubeDeformation(0.1F)), PartPose.offset(5.0F, -1.5F, -15.0F));

        PartDefinition right_eyeBall = head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(44, 105).mirror().addBox(-2.5F, -0.5F, 0.0F, 5.0F, 1.0F, 0.0F, new CubeDeformation(0.1F)).mirror(false), PartPose.offset(-5.0F, -1.5F, -15.0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 185).addBox(-1.5F, -1.0F, 0.05F, 3.0F, 22.0F, 0.0F, new CubeDeformation(0.1F))
        .texOffs(0, 182).addBox(0.05F, -1.0F, -1.5F, 0.0F, 22.0F, 3.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, 23.0F, 0.0873F, 0.0F, 0.0F));

        PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(45, 190).addBox(-3.5F, -1.0F, 0.05F, 7.0F, 28.0F, 0.0F, new CubeDeformation(0.1F))
        .texOffs(45, 183).addBox(0.05F, -1.0F, -3.5F, 0.0F, 28.0F, 7.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 15.0F, 0.0F));

        PartDefinition demon_left_wing = body.addOrReplaceChild("demon_left_wing", CubeListBuilder.create().texOffs(44, 191).addBox(-30.0F, 0.0F, -16.0F, 30.0F, 0.0F, 36.0F, new CubeDeformation(0.01F)), PartPose.offset(-13.5F, -8.0F, -10.0F));

        PartDefinition demon_right_wing = body.addOrReplaceChild("demon_right_wing", CubeListBuilder.create().texOffs(44, 191).mirror().addBox(0.0F, 0.0F, -16.0F, 30.0F, 0.0F, 36.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(13.5F, -8.0F, -10.0F));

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
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(8.0F, -47.0F, 12.0F));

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
            case 1 -> ElephantAnimations.ATTACK_STRIKE;
            case 2 -> ElephantAnimations.ATTACK_STRIKE_2;
            case 3 -> ElephantAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    private static final float COMBO_ANIMATION_SPEED = 1.0f;

    @Override
    protected float comboSpeed(int index) {
        return switch (index) {
            case 1 -> 1.0f;
            case 2 -> 1.05f;
            case 3 -> 1.30f;
            default -> 1.0f;
        };
    }

    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(
            ElephantAnimations.SEDATED_FALL, ElephantAnimations.SEDATED_REST, ElephantAnimations.SEDATED_WAKE);

    @Override
    public void setupAnim(ElephantEntity elephant, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        boolean demon = elephant.getVariant() == ElephantVariant.Cosmetics.DEMON.variant;
        this.demon_left_wing.visible = demon;
        this.demon_right_wing.visible = demon;

        float headScale = 1f;
        if (elephant.isBaby()) {
            float maturationPercent = (float) elephant.getMaturationPercentage() / 100f;
            headScale = 1.6f - (1.6f - 1.0f) * maturationPercent;

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        float sedation = OWSedationAnimator.weight(elephant, SEDATION, ageInTicks);
        if (sedation < 1f) {
            this.setupAwakeAnim(elephant, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        }

        OWSedationAnimator.apply(this, elephant, SEDATION, ageInTicks);
        if (sedation > 0f) {
            float babyFix = headScale / Mth.lerp(sedation, headScale, 1f);
            this.head.xScale *= babyFix;
            this.head.yScale *= babyFix;
            this.head.zScale *= babyFix;
        }

        float nod = elephant.getSedatedHeadNod(ageInTicks) * sedation;
        float roll = this.ALL.zRot + this.body.zRot + this.head.zRot;
        this.head.xRot += nod * Mth.cos(roll);
        this.head.yRot -= nod * Mth.sin(roll);

        captureBodyState(elephant, REST_POSE_Y_SUM, this.ALL2, this.ALL, this.body);
    }

    private void setupAwakeAnim(ElephantEntity elephant, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (elephant.isRestPosed()) {
            this.animate(elephant.restAnimationState, ElephantAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);

        if (Math.abs(externalBankRoll) > 0.01f) {
            this.body.zRot += (float) Math.toRadians(externalBankRoll);
        }

        animateCombos(elephant, ageInTicks, COMBO_ANIMATION_SPEED);

        double walkTimeMs = externalWalkTimeMs;

        if (!net.tiew.operationWild.effect.OWTrance.isEntranced(elephant) && elephant.isMad()) {
            this.left_eyeBall.xScale = 0;
            this.left_eyeBall.yScale = 0;
            this.left_eyeBall.zScale = 0;

            this.right_eyeBall.xScale = 0;
            this.right_eyeBall.yScale = 0;
            this.right_eyeBall.zScale = 0;
        }

        if (elephant.isEarthquakeGesture()) {
            this.animate(elephant.earthquakeAnimationState, ElephantAnimations.EARTHQUAKE, ageInTicks, 1.0f);
            return;
        }

        if (elephant.transitionSitIdle.isStarted()) {
            this.animate(elephant.transitionSitIdle, ElephantAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (elephant.transitionIdleSit.isStarted()) {
            this.animate(elephant.transitionIdleSit, ElephantAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (elephant.isSitting()) {
            this.animate(elephant.sittingAnimationState, ElephantAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        long alarmMs = alarmTimeMs(elephant, ageInTicks);
        float alarm = alarmMs < 0 ? 0f : alarmWeight(alarmMs);
        long bashMs = shoulderBashTimeMs(elephant, ageInTicks);
        float bash = bashMs < 0 ? 0f : shoulderBashWeight(bashMs);
        float stance = (1f - alarm) * (1f - bash);
        float swim = swimWeight(elephant, ageInTicks);
        float land = stance * (1f - swim);
        float snorkel = smoothStep(elephant.getSnorkelBlend(Mth.clamp(ageInTicks - elephant.tickCount, 0f, 1f)));

        elephant.idleAnimationState.updateTime(ageInTicks, 1.0f);
        if (elephant.idleAnimationState.isStarted() && land > 0f) {
            KeyframeAnimations.animate(this, ElephantAnimations.MISC_IDLE,
                    elephant.idleAnimationState.getAccumulatedTime(), land, BLEND_ANIM_VECTOR);
        }

        KeyframeAnimations.animate(this, ElephantAnimations.MOVE_WALK, (long) walkTimeMs,
                Math.min(limbSwingAmount * 7.5f, 1.0f) * land, WALK_ANIM_VECTOR);

        animateSwim(elephant, ElephantAnimations.SWIM, ageInTicks, stance * swim * (1f - snorkel));
        animateSwim(elephant, ElephantAnimations.SWIM_SNORKEL, ageInTicks, stance * swim * snorkel);
        if (land * snorkel > 0.001f) {
            KeyframeAnimations.animate(this, ElephantAnimations.SNORKEL, (long) (ageInTicks * 50f), land * snorkel, BLEND_ANIM_VECTOR);
        }

        if (alarm > 0f) {
            KeyframeAnimations.animate(this, ElephantAnimations.ALARM, alarmMs, alarm, BLEND_ANIM_VECTOR);
        }

        if (bash > 0f) {
            KeyframeAnimations.animate(this, elephant.getShoulderBashSide() > 0
                            ? ElephantAnimations.SHOULDER_BASH_RIGHT : ElephantAnimations.SHOULDER_BASH_LEFT,
                    bashMs, bash, BLEND_ANIM_VECTOR);
        }

        float partial = Mth.clamp(ageInTicks - elephant.tickCount, 0f, 1f);

        applyTrunkAim(elephant, ageInTicks);
        applyTrunkSwell(elephant, ageInTicks);
        applyThreatDisplay(elephant, partial, ageInTicks);
        applyListening(elephant, partial);

        if (externalChargeHeadPitch > 0.01f) {
            this.head.xRot += (float) Math.toRadians(externalChargeHeadPitch);
        }
    }

    private static final float HALF_PI = (float) (Math.PI / 2.0);

    private static long alarmTimeMs(ElephantEntity elephant, float ageInTicks) {
        if (!elephant.alarmAnimationState.isStarted()) return -1L;
        elephant.alarmAnimationState.updateTime(ageInTicks, 1.0f);
        return Math.min(elephant.alarmAnimationState.getAccumulatedTime(), ElephantEntity.ALARM_LENGTH_MS);
    }

    private static float alarmWeight(long ms) {
        float in = smoothStep(ms / ALARM_BLEND_IN_MS);
        float out = smoothStep((ElephantEntity.ALARM_LENGTH_MS - ms) / ALARM_BLEND_OUT_MS);
        return Math.min(in, out);
    }

    private void applyThreatDisplay(ElephantEntity elephant, float partial, float ageInTicks) {
        float display = smoothStep(elephant.getDisplayBlend(partial));
        if (display <= 0.001f) return;

        this.left_ear.yRot -= 0.62f * display;
        this.left_ear.zRot += 0.28f * display;
        this.right_ear.yRot += 0.62f * display;
        this.right_ear.zRot -= 0.28f * display;
        this.body.y -= 0.6f * display;
        this.head.xRot -= 0.30f * display;
        this.trunk.xRot -= 0.40f * display;
        this.trunk2.xRot -= 0.50f * display;
        this.tail.xRot += 0.35f * display;

        float toss = smoothStep(elephant.getTossBlend(partial));
        if (toss <= 0.001f) return;

        this.head.yRot += Mth.sin(ageInTicks * 0.75f) * 0.24f * toss;
        this.head.zRot += Mth.sin(ageInTicks * 0.75f - 0.6f) * 0.08f * toss;
        this.trunk.zRot += Mth.sin(ageInTicks * 0.75f - 0.9f) * 0.35f * toss;
        this.trunk2.zRot += Mth.sin(ageInTicks * 0.75f - 1.5f) * 0.30f * toss;
        float flap = Mth.sin(ageInTicks * 1.3f) * 0.18f * toss;
        this.left_ear.yRot += flap;
        this.right_ear.yRot -= flap;
    }

    private void applyListening(ElephantEntity elephant, float partial) {
        float listen = smoothStep(elephant.getListenBlend(partial));
        if (listen <= 0.001f) return;

        this.right_arm.xRot -= 0.42f * listen;
        this.right_arm.y -= 2.2f * listen;
        this.head.xRot += 0.12f * listen;
        this.trunk.xRot += 0.08f * listen;
        this.trunk2.xRot -= 0.35f * listen;
        this.left_ear.yRot -= 0.38f * listen;
        this.right_ear.yRot += 0.38f * listen;
    }

    private static float shoulderBashTime(ElephantEntity elephant, float ageInTicks) {
        float partial = Mth.clamp(ageInTicks - elephant.tickCount, 0f, 1f);
        int elapsed = elephant.clientBashElapsed >= 0
                ? elephant.clientBashElapsed
                : OWAttacksConstants.Elephant.SHOULDER_BASH_DURATION_TICKS - elephant.getShoulderBashTimer();
        return elapsed + partial;
    }

    private static long shoulderBashTimeMs(ElephantEntity elephant, float ageInTicks) {
        if (elephant.getShoulderBashTimer() <= 0) return -1L;
        return Math.min((long) (shoulderBashTime(elephant, ageInTicks) * 50f), SHOULDER_BASH_LENGTH_MS);
    }

    private static float shoulderBashWeight(long ms) {
        float in = smoothStep(ms / SHOULDER_BASH_BLEND_IN_MS);
        float out = smoothStep((SHOULDER_BASH_LENGTH_MS - ms) / SHOULDER_BASH_BLEND_OUT_MS);
        return Math.min(in, out);
    }

    private static float smoothStep(float t) {
        float u = Mth.clamp(t, 0f, 1f);
        return u * u * (3f - 2f * u);
    }

    /**
     * Pose de trompe pilotée à la visée, superposée aux animations clés.
     *
     * <p>Le poids monte et descend progressivement ({@code trunkAimWeight}), de sorte que la trompe
     * quitte et retrouve son animation de repos sans à-coup quand on change de carte secondaire.
     * Le second segment traîne sur le premier : c'est ce retard qui fait le fouet plutôt que la
     * barre rigide.</p>
     */
    private void applyTrunkAim(ElephantEntity elephant, float ageInTicks) {
        float partial = Mth.clamp(ageInTicks - elephant.tickCount, 0f, 1f);
        float weight = elephant.getTrunkAimWeight(partial);
        if (weight <= 0.01f) return;

        // L'encolure descend AVANT que la trompe ne se calcule : celle-ci retranche ensuite la
        // rotation de la tête, si bien qu'elle continue de pointer où il faut tout en partant de
        // plus bas. C'est ce gain d'allonge qui lui fait atteindre une eau trop profonde pour elle.
        float dip = (float) Math.toRadians(elephant.getTrunkHeadDip(partial));
        if (Math.abs(dip) > 0.001f) this.head.xRot += dip;

        float yaw = (float) Math.toRadians(elephant.getTrunkAimYaw(partial));
        float pitch = (float) Math.toRadians(elephant.getTrunkAimPitch(partial));

        // La trompe PEND au repos : son orientation naturelle est déjà un quart de tour sous
        // l'horizontale. Sans retrancher ce quart de tour, viser droit devant obligeait à lever les
        // yeux au ciel. On retranche aussi la rotation de la tête, dont la trompe est fille, pour
        // que l'angle final soit bien celui du regard et non sa somme avec celui du crâne.
        float targetX = pitch - HALF_PI - this.head.xRot;
        float targetY = yaw - this.head.yRot;

        // La rotation se RÉPARTIT sur les deux segments au lieu de se concentrer sur le premier.
        // Tout mettre à la base donnait une barre rigide qu'on pivote ; en la partageant, la trompe
        // s'incurve, et c'est cette courbe qui la fait lire comme un muscle. Comme les os sont
        // chaînés, la somme des deux angles vaut toujours la direction visée : la pointe désigne
        // exactement le curseur malgré la courbure.
        float baseShare = 0.60f;
        float tipShare = 1f - baseShare;

        // Le segment du bas traîne sur celui du haut : le retard fait le fouet quand on balaie du
        // regard, et évite que les deux moitiés ne pivotent d'un seul bloc.
        float whipYaw = (float) Math.toRadians(elephant.trunkAimYaw - elephant.trunkAimYawO) * 1.4f;
        float whipPitch = (float) Math.toRadians(elephant.trunkAimPitch - elephant.trunkAimPitchO) * 1.4f;

        // Enroulement lent et permanent : une trompe au repos n'est jamais parfaitement droite.
        float breath = Mth.sin((elephant.tickCount + partial) * 0.045f) * 0.10f;
        float sway = Mth.sin((elephant.tickCount + partial) * 0.031f) * 0.08f;

        this.trunk.xRot = Mth.lerp(weight, this.trunk.xRot, targetX * baseShare - breath);
        this.trunk.yRot = Mth.lerp(weight, this.trunk.yRot, targetY * baseShare - sway);
        this.trunk.zRot = Mth.lerp(weight, this.trunk.zRot, sway * 0.5f);

        float curl = (float) Math.toRadians(elephant.getTrunkCurl(partial));
        this.trunk2.xRot = Mth.lerp(weight, this.trunk2.xRot, targetX * tipShare - whipPitch + breath * 2f + curl);
        this.trunk2.yRot = Mth.lerp(weight, this.trunk2.yRot, targetY * tipShare - whipYaw + sway * 2f);
        this.trunk2.zRot = Mth.lerp(weight, this.trunk2.zRot, -sway * 0.4f);

    }

    /**
     * Gonflement de la trompe, à la mesure de ce qu'elle contient.
     *
     * <p>Appliqué hors de la pose de visée, et c'est tout l'intérêt : celle-ci ne pèse que pendant
     * le jet ou l'aspiration, si bien que le volume retombait dès qu'on relâchait le clic. Une
     * trompe pleine reste désormais gonflée en marchant, et ne dégonfle qu'au fil de ce qu'elle
     * dépense.</p>
     */
    private void applyTrunkSwell(ElephantEntity elephant, float ageInTicks) {
        float partial = Mth.clamp(ageInTicks - elephant.tickCount, 0f, 1f);
        float swell = elephant.getTrunkSwell(partial);
        if (swell <= 0.001f) return;

        float grow = 1f + swell * 0.28f;
        this.trunk.xScale *= grow;
        this.trunk.zScale *= grow;
        this.trunk2.xScale *= 1f + swell * 0.36f;
        this.trunk2.zScale *= 1f + swell * 0.36f;
    }

    /**
     * Empile les transformations jusqu'à la <b>pointe</b> de la trompe, telle qu'elle est
     * réellement dessinée cette image-ci.
     *
     * <p>C'est le seul moyen d'ancrer les gouttes sur une trompe qui ondule : recalculer la pointe
     * à partir des angles synchronisés donnerait une position juste au tick près, donc fausse entre
     * deux ticks et décalée de tout ce que les animations clés ajoutent par-dessus.</p>
     */
    public void translateToTrunkTip(PoseStack poseStack) {
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.head.translateAndRotate(poseStack);
        this.trunk.translateAndRotate(poseStack);
        this.trunk2.translateAndRotate(poseStack);
    }

    /** Longueur du second segment de trompe, en unités de modèle : la pointe est à son extrémité. */
    public static final float TRUNK_TIP_LENGTH = 16.0f;

    private void captureBodyState(ElephantEntity elephant, float restPoseYSum, ModelPart... boneChain) {
        if (!elephant.level().isClientSide()) return;
        elephant.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        elephant.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));
        float ySum = 0f;
        for (ModelPart bone : boneChain) ySum += bone.y;
        elephant.bodyAnimY = ySum - restPoseYSum;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    private void applyHeadRotation(float pNetHeadYaw, float pHeadPitch) {
        pNetHeadYaw = Mth.clamp(pNetHeadYaw, -22.0F, 22.0F);
        pHeadPitch = Mth.clamp(pHeadPitch, -22.0F, 22.0F);

        this.head.yRot = pNetHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = pHeadPitch * ((float) Math.PI / 180F);
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }

    public void copyPoseFrom(ElephantModel<?> src) {
        this.ALL2.copyFrom(src.ALL2);
        this.ALL.copyFrom(src.ALL);
        this.right_arm.copyFrom(src.right_arm);
        this.right_leg.copyFrom(src.right_leg);
        this.left_leg.copyFrom(src.left_leg);
        this.left_arm.copyFrom(src.left_arm);
        this.body.copyFrom(src.body);
        this.head.copyFrom(src.head);
        this.left_ear.copyFrom(src.left_ear);
        this.right_ear.copyFrom(src.right_ear);
        this.trunk.copyFrom(src.trunk);
        this.trunk2.copyFrom(src.trunk2);
        this.left_eyeBall.copyFrom(src.left_eyeBall);
        this.right_eyeBall.copyFrom(src.right_eyeBall);
        this.tail.copyFrom(src.tail);
        this.tail2.copyFrom(src.tail2);
        this.demon_left_wing.copyFrom(src.demon_left_wing);
        this.demon_right_wing.copyFrom(src.demon_right_wing);
    }
}
