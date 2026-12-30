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
import net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity;
import net.tiew.operationWild.entity.client.animation.EmperorScorpionAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.LinkedHashMap;
import java.util.Map;

public class EmperorScorpionModel<T extends EmperorScorpionEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "emperor_scorpion_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/tiger/tiger_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final int LEG_PAIRS = 4;
    private static final String[] TAIL_CHAIN = {"tail", "tail_2", "tail_3", "sting"};
    private static final float[] RIDDEN_TAIL_LIFT = {8f, 14f, 22f, 8f};

    private static final float MOVE_WEIGHT_FACTOR = 5.0f;
    private static final float HEAD_YAW_LIMIT = 12f;
    private static final float HEAD_PITCH_LIMIT = 8f;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(EmperorScorpionAnimations.SEDATED_FALL, EmperorScorpionAnimations.SEDATED_REST, EmperorScorpionAnimations.SEDATED_WAKE);
    private static final Vector3f ANIM_VECTOR = new Vector3f();

    private final Map<String, ModelPart> bones = new LinkedHashMap<>();
    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart mainFlag;
    private final ModelPart flag;

    public EmperorScorpionModel(ModelPart root) {
        this.ALL2 = bone(root, "ALL2");
        this.ALL = bone(this.ALL2, "ALL");
        this.body = bone(this.ALL, "body");
        this.head = bone(this.body, "head");
        for (String side : new String[]{"left_", "right_"}) {
            bone(this.head, side + "eyeBall");
            bone(this.head, side + "chelicera");
            ModelPart claw = bone(bone(bone(this.head, side + "arm"), side + "forearm"), side + "claw");
            bone(bone(claw, side + "claw_finger"), side + "claw_tip");
            bone(bone(claw, side + "pincer"), side + "pincer_tip");
            for (int pair = 0; pair < LEG_PAIRS; pair++) {
                String leg = side + "leg_" + pair;
                bone(bone(bone(this.body, leg), leg + "_femur"), leg + "_tibia");
            }
        }
        ModelPart segment = this.body;
        for (String name : TAIL_CHAIN) segment = bone(segment, name);
        this.mainFlag = this.body.hasChild("mainFlag") ? this.body.getChild("mainFlag") : null;
        this.flag = this.mainFlag != null ? this.mainFlag.getChild("flag") : null;

        if (hasTribeFlag()) this.mainFlag.visible = false;
    }

    private ModelPart bone(ModelPart parent, String name) {
        ModelPart part = parent.getChild(name);
        this.bones.put(name, part);
        return part;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -3.0F, -6.0F, 13.0F, 6.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(50, 47).addBox(-4.5F, -2.5F, 9.8F, 9.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(0, 82).addBox(-4.5F, -5.0F, -2.5F, 9.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 94).addBox(-6.5F, -3.0F, -2.0F, 13.0F, 6.0F, 6.0F, new CubeDeformation(0.3F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(59, 19).addBox(-5.5F, -2.0F, -9.0F, 11.0F, 5.0F, 9.0F, new CubeDeformation(0.3F))
                .texOffs(113, 55).addBox(-2.0F, -4.2F, -6.5F, 4.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(40, 82).addBox(-5.5F, -2.0F, -9.0F, 11.0F, 5.0F, 9.0F, new CubeDeformation(0.55F))
                .texOffs(84, 82).addBox(-5.5F, -1.0F, -11.5F, 11.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(110, 82).addBox(5.6F, -2.0F, -12.5F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(110, 82).mirror().addBox(-5.6F, -2.0F, -12.5F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(84, 90).addBox(5.8F, -9.0F, -11.5F, 0.0F, 10.0F, 15.0F, new CubeDeformation(0.01F))
                .texOffs(84, 90).mirror().addBox(-5.8F, -9.0F, -11.5F, 0.0F, 10.0F, 15.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 0.0F, -6.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(52, 23).addBox(0.0F, -0.2F, -1.0F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.02F))
                .texOffs(52, 28).addBox(-1.0F, -0.2F, -1.0F, 1.0F, 1.0F, 0.0F, new CubeDeformation(0.02F)), PartPose.offset(2.0F, -4.0F, -5.5F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(52, 23).mirror().addBox(0.0F, -0.2F, -1.0F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)).mirror(false)
                .texOffs(52, 28).mirror().addBox(0.0F, -0.2F, -1.0F, 1.0F, 1.0F, 0.0F, new CubeDeformation(0.02F)).mirror(false), PartPose.offset(-2.0F, -4.0F, -5.5F));

        head.addOrReplaceChild("left_chelicera", CubeListBuilder.create().texOffs(17, 50).addBox(-1.4F, -1.0F, -4.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.8F, 0.0F, -8.6F, -0.1396F, 0.0524F, 0.0F));

        head.addOrReplaceChild("right_chelicera", CubeListBuilder.create().texOffs(17, 50).mirror().addBox(-1.6F, -1.0F, -4.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.8F, 0.0F, -8.6F, -0.1396F, -0.0524F, 0.0F));

        PartDefinition left_arm = head.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(100, 14).addBox(-2.0F, -2.0F, -9.0F, 4.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.5F, 0.0F, -6.5F, 0.0F, -0.9774F, 0.0F));

        PartDefinition left_forearm = left_arm.addOrReplaceChild("left_forearm", CubeListBuilder.create().texOffs(0, 23).addBox(-2.5F, -2.5F, -8.0F, 5.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0698F, 0.9425F, 0.0F));

        PartDefinition left_claw = left_forearm.addOrReplaceChild("left_claw", CubeListBuilder.create().texOffs(59, 0).addBox(-4.5F, -3.5F, -10.7F, 9.0F, 7.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -7.3F, -0.0698F, 0.1745F, 0.1047F));

        PartDefinition left_claw_finger = left_claw.addOrReplaceChild("left_claw_finger", CubeListBuilder.create().texOffs(100, 28).addBox(-2.0F, -2.2F, -8.0F, 4.0F, 5.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(79, 34).addBox(-3.8F, 0.4F, -7.5F, 2.0F, 0.0F, 7.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(2.5F, 0.0F, -10.2F, 0.0F, -0.0524F, 0.0F));

        left_claw_finger.addOrReplaceChild("left_claw_tip", CubeListBuilder.create().texOffs(0, 50).addBox(-0.8F, -1.5F, -5.6F, 2.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.2F, 0.2F, -7.4F, 0.0F, 0.5934F, 0.0F));

        PartDefinition left_pincer = left_claw.addOrReplaceChild("left_pincer", CubeListBuilder.create().texOffs(104, 42).addBox(-1.6F, -2.0F, -8.0F, 3.0F, 4.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(79, 55).addBox(1.4F, -0.1F, -7.5F, 2.0F, 0.0F, 7.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-2.9F, 0.4F, -10.2F, 0.0F, 0.2618F, 0.0F));

        left_pincer.addOrReplaceChild("left_pincer_tip", CubeListBuilder.create().texOffs(33, 50).addBox(-1.0F, -1.0F, -4.6F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.4F, 0.2F, -7.4F, 0.0F, -0.6632F, 0.0F));

        PartDefinition right_arm = head.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(100, 14).mirror().addBox(-2.0F, -2.0F, -9.0F, 4.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-4.5F, 0.0F, -6.5F, 0.0F, 0.9774F, 0.0F));

        PartDefinition right_forearm = right_arm.addOrReplaceChild("right_forearm", CubeListBuilder.create().texOffs(0, 23).mirror().addBox(-2.5F, -2.5F, -8.0F, 5.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0698F, -0.9425F, 0.0F));

        PartDefinition right_claw = right_forearm.addOrReplaceChild("right_claw", CubeListBuilder.create().texOffs(59, 0).mirror().addBox(-4.5F, -3.5F, -10.7F, 9.0F, 7.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, -7.3F, -0.0698F, -0.1745F, -0.1047F));

        PartDefinition right_claw_finger = right_claw.addOrReplaceChild("right_claw_finger", CubeListBuilder.create().texOffs(100, 28).mirror().addBox(-2.0F, -2.2F, -8.0F, 4.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(79, 34).mirror().addBox(1.8F, 0.4F, -7.5F, 2.0F, 0.0F, 7.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-2.5F, 0.0F, -10.2F, 0.0F, 0.0524F, 0.0F));

        right_claw_finger.addOrReplaceChild("right_claw_tip", CubeListBuilder.create().texOffs(0, 50).mirror().addBox(-1.2F, -1.5F, -5.6F, 2.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-0.2F, 0.2F, -7.4F, 0.0F, -0.5934F, 0.0F));

        PartDefinition right_pincer = right_claw.addOrReplaceChild("right_pincer", CubeListBuilder.create().texOffs(104, 42).mirror().addBox(-1.4F, -2.0F, -8.0F, 3.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(79, 55).mirror().addBox(-3.4F, -0.1F, -7.5F, 2.0F, 0.0F, 7.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(2.9F, 0.4F, -10.2F, 0.0F, -0.2618F, 0.0F));

        right_pincer.addOrReplaceChild("right_pincer_tip", CubeListBuilder.create().texOffs(33, 50).mirror().addBox(-1.0F, -1.0F, -4.6F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.4F, 0.2F, -7.4F, 0.0F, 0.6632F, 0.0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 107).addBox(-3.5F, -3.0F, -0.5F, 7.0F, 6.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 14.0F, 0.5061F, 0.0F, 0.0F));

        PartDefinition tail_2 = tail.addOrReplaceChild("tail_2", CubeListBuilder.create().texOffs(42, 104).addBox(-3.0F, -3.0F, -2.5F, 6.0F, 6.0F, 18.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 11.0F, 1.117F, 0.0F, 0.0F));

        PartDefinition tail_3 = tail_2.addOrReplaceChild("tail_3", CubeListBuilder.create().texOffs(14, 29).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 13.0F, 1.4661F, 0.0F, 0.0F));

        tail_3.addOrReplaceChild("sting", CubeListBuilder.create().texOffs(100, 0).addBox(-3.0F, -3.0F, -1.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(60, 37).addBox(-1.0F, -1.0F, 5.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 11.0F, 0.6109F, 0.0F, 0.0F));

        PartDefinition left_leg_0 = body.addOrReplaceChild("left_leg_0", CubeListBuilder.create(), PartPose.offsetAndRotation(4.6F, 0.2F, -12.0F, 0.0F, 0.733F, 0.0F));

        PartDefinition left_leg_0_femur = left_leg_0.addOrReplaceChild("left_leg_0_femur", CubeListBuilder.create().texOffs(33, 58).addBox(0.0F, -1.5F, -1.5F, 10.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5084F));

        left_leg_0_femur.addOrReplaceChild("left_leg_0_tibia", CubeListBuilder.create().texOffs(0, 68).addBox(-1.0F, -1.0F, -1.0F, 15.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5336F));

        PartDefinition right_leg_0 = body.addOrReplaceChild("right_leg_0", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.6F, 0.2F, -12.0F, 0.0F, -0.733F, 0.0F));

        PartDefinition right_leg_0_femur = right_leg_0.addOrReplaceChild("right_leg_0_femur", CubeListBuilder.create().texOffs(33, 58).mirror().addBox(-10.0F, -1.5F, -1.5F, 10.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5084F));

        right_leg_0_femur.addOrReplaceChild("right_leg_0_tibia", CubeListBuilder.create().texOffs(0, 68).mirror().addBox(-14.0F, -1.0F, -1.0F, 15.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)).mirror(false), PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5336F));

        PartDefinition left_leg_1 = body.addOrReplaceChild("left_leg_1", CubeListBuilder.create(), PartPose.offsetAndRotation(5.0F, 0.2F, -7.2F, 0.0F, 0.2618F, 0.0F));

        PartDefinition left_leg_1_femur = left_leg_1.addOrReplaceChild("left_leg_1_femur", CubeListBuilder.create().texOffs(87, 63).addBox(0.0F, -1.5F, -1.5F, 10.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3921F));

        left_leg_1_femur.addOrReplaceChild("left_leg_1_tibia", CubeListBuilder.create().texOffs(0, 74).addBox(-1.0F, -1.0F, -1.0F, 15.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.287F));

        PartDefinition right_leg_1 = body.addOrReplaceChild("right_leg_1", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.0F, 0.2F, -7.2F, 0.0F, -0.2618F, 0.0F));

        PartDefinition right_leg_1_femur = right_leg_1.addOrReplaceChild("right_leg_1_femur", CubeListBuilder.create().texOffs(87, 63).mirror().addBox(-10.0F, -1.5F, -1.5F, 10.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3921F));

        right_leg_1_femur.addOrReplaceChild("right_leg_1_tibia", CubeListBuilder.create().texOffs(0, 74).mirror().addBox(-14.0F, -1.0F, -1.0F, 15.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)).mirror(false), PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.287F));

        PartDefinition left_leg_2 = body.addOrReplaceChild("left_leg_2", CubeListBuilder.create(), PartPose.offsetAndRotation(5.6F, 0.2F, -1.0F, 0.0F, -0.2443F, 0.0F));

        PartDefinition left_leg_2_femur = left_leg_2.addOrReplaceChild("left_leg_2_femur", CubeListBuilder.create().texOffs(0, 60).addBox(0.0F, -1.5F, -1.5F, 10.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3225F));

        left_leg_2_femur.addOrReplaceChild("left_leg_2_tibia", CubeListBuilder.create().texOffs(87, 70).addBox(-1.0F, -1.0F, -1.0F, 15.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.146F));

        PartDefinition right_leg_2 = body.addOrReplaceChild("right_leg_2", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.6F, 0.2F, -1.0F, 0.0F, 0.2443F, 0.0F));

        PartDefinition right_leg_2_femur = right_leg_2.addOrReplaceChild("right_leg_2_femur", CubeListBuilder.create().texOffs(0, 60).mirror().addBox(-10.0F, -1.5F, -1.5F, 10.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3225F));

        right_leg_2_femur.addOrReplaceChild("right_leg_2_tibia", CubeListBuilder.create().texOffs(87, 70).mirror().addBox(-14.0F, -1.0F, -1.0F, 15.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)).mirror(false), PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.146F));

        PartDefinition left_leg_3 = body.addOrReplaceChild("left_leg_3", CubeListBuilder.create(), PartPose.offsetAndRotation(5.6F, 0.2F, 5.0F, 0.0F, -0.6981F, 0.0F));

        PartDefinition left_leg_3_femur = left_leg_3.addOrReplaceChild("left_leg_3_femur", CubeListBuilder.create().texOffs(60, 63).addBox(0.0F, -1.5F, -1.5F, 10.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2416F));

        left_leg_3_femur.addOrReplaceChild("left_leg_3_tibia", CubeListBuilder.create().texOffs(35, 71).addBox(-1.0F, -1.0F, -1.0F, 15.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.9867F));

        PartDefinition right_leg_3 = body.addOrReplaceChild("right_leg_3", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.6F, 0.2F, 5.0F, 0.0F, 0.6981F, 0.0F));

        PartDefinition right_leg_3_femur = right_leg_3.addOrReplaceChild("right_leg_3_femur", CubeListBuilder.create().texOffs(60, 63).mirror().addBox(-10.0F, -1.5F, -1.5F, 10.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2416F));

        right_leg_3_femur.addOrReplaceChild("right_leg_3_tibia", CubeListBuilder.create().texOffs(35, 71).mirror().addBox(-14.0F, -1.0F, -1.0F, 15.0F, 2.0F, 2.0F, new CubeDeformation(0.05F)).mirror(false), PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.9867F));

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
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(4.5F, -3.0F, 8.0F));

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
            case 1 -> EmperorScorpionAnimations.ATTACK_STRIKE;
            case 2 -> EmperorScorpionAnimations.ATTACK_STRIKE_2;
            case 3 -> EmperorScorpionAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return 1.0f;
    }

    @Override
    public void setupAnim(T emperorScorpion, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(emperorScorpion, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(emperorScorpion, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, emperorScorpion, SEDATION, ageInTicks);
        this.head.xRot += emperorScorpion.getSedatedHeadNod(ageInTicks) * sedation;

        float lift = smoothStep(emperorScorpion.tailLift(Mth.clamp(ageInTicks - emperorScorpion.tickCount, 0f, 1f)));
        for (int i = 0; i < RIDDEN_TAIL_LIFT.length; i++) this.bones.get(TAIL_CHAIN[i]).xRot -= RIDDEN_TAIL_LIFT[i] * Mth.DEG_TO_RAD * lift;

        if (emperorScorpion.isBaby()) {
            float maturationPercent = (float) emperorScorpion.getMaturationPercentage() / 100f;
            float headScale = 1.2f - 0.2f * maturationPercent;

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(emperorScorpion);
    }

    private void setupAwakeAnim(T emperorScorpion, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (emperorScorpion.napInState.isStarted()) {
            this.animate(emperorScorpion.napInState, EmperorScorpionAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (emperorScorpion.napOutState.isStarted()) {
            this.animate(emperorScorpion.napOutState, EmperorScorpionAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (emperorScorpion.isRestPosed()) {
            this.animate(emperorScorpion.restAnimationState, EmperorScorpionAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        float pt = Mth.clamp(ageInTicks - emperorScorpion.tickCount, 0f, 1f);
        this.applyHeadRotation(netHeadYaw, headPitch);

        animateCombos(emperorScorpion, ageInTicks);

        if (emperorScorpion.transitionSitIdle.isStarted()) {
            this.animate(emperorScorpion.transitionSitIdle, EmperorScorpionAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (emperorScorpion.transitionIdleSit.isStarted()) {
            this.animate(emperorScorpion.transitionIdleSit, EmperorScorpionAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (emperorScorpion.isSitting()) {
            this.animate(emperorScorpion.sittingAnimationState, EmperorScorpionAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float swim = swimWeight(emperorScorpion, ageInTicks);
        float ground = 1f - swim;
        float moving = Math.min(1f, limbSwingAmount * MOVE_WEIGHT_FACTOR) * ground;

        this.animateWeighted(emperorScorpion.idleAnimationState, EmperorScorpionAnimations.MISC_IDLE, ageInTicks, 1.0f, ground - moving);
        this.animateWeighted(emperorScorpion.groomAnimationState, EmperorScorpionAnimations.MISC_FEED, ageInTicks, 1.0f, ground);
        this.animateWeighted(emperorScorpion.threatAnimationState, EmperorScorpionAnimations.MISC_THREAT, ageInTicks, 1.0f, ground);

        float run = smoothStep(emperorScorpion.runBlend(pt));
        double gait = emperorScorpion.gait(pt);
        animateGait(EmperorScorpionAnimations.MOVE_WALK, gait * EmperorScorpionEntity.WALK_MS_PER_BLOCK, moving * (1f - run));
        animateGait(EmperorScorpionAnimations.MOVE_RUN, gait * EmperorScorpionEntity.RUN_MS_PER_BLOCK, moving * run);

        animateSwim(emperorScorpion, EmperorScorpionAnimations.SWIM, ageInTicks, swim);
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

    private void captureBodyState(EmperorScorpionEntity emperorScorpion) {
        if (!emperorScorpion.level().isClientSide()) return;
        emperorScorpion.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        emperorScorpion.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));

        PoseStack bones = new PoseStack();
        this.ALL2.translateAndRotate(bones);
        this.ALL.translateAndRotate(bones);
        this.body.translateAndRotate(bones);
        emperorScorpion.boneMatrix = new Matrix4f(bones.last().pose());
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

    public void copyPoseFrom(EmperorScorpionModel<?> source) {
        this.bones.forEach((name, part) -> part.copyFrom(source.bones.get(name)));
    }
}
