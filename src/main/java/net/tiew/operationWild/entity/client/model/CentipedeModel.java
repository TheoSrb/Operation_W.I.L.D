package net.tiew.operationWild.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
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
import net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity;
import net.tiew.operationWild.entity.client.animation.CentipedeAnimations;
import net.tiew.operationWild.entity.client.animation.OWLoopSampler;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import net.tiew.operationWild.entity.misc.CentipedeTrail;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.LinkedHashMap;
import java.util.Map;

public class CentipedeModel<T extends CentipedeEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "centipede_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/tiger/tiger_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final int SEGMENTS = 11;
    private static final int LEG_PAIRS = 11;
    private static final int FRONT_SEAT_SEGMENT = 2;
    private static final int BACK_SEAT_SEGMENT = 5;
    private static final int FLAG_SEGMENT = 6;
    private static final int FIRST_JOINT_SEGMENT = SEGMENTS - CentipedeTrail.JOINTS;
    private static final float ANCHOR_Z = 21f;
    private static final float LEAN_PIVOT_Y = 5f;
    private static final float LEAN_PIVOT_Z = -ANCHOR_Z;
    private static final float RIDDEN_SWAY = 0.45f;
    private static final float SEAT_FOLLOW = 0.4f;
    private static final float BACK_SEAT_FOLLOW = 0.85f;

    private static final float MOVE_WEIGHT_FACTOR = 5.0f;
    private static final float HEAD_YAW_LIMIT = 55f;
    private static final float HEAD_PITCH_LIMIT = 30f;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(CentipedeAnimations.SEDATED_FALL, CentipedeAnimations.SEDATED_REST, CentipedeAnimations.SEDATED_WAKE);

    private final Map<String, ModelPart> bones = new LinkedHashMap<>();
    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart head;
    private final ModelPart[] spine = new ModelPart[SEGMENTS];
    private final ModelPart mainFlag;
    private final ModelPart flag;

    public CentipedeModel(ModelPart root) {
        this.ALL2 = bone(root, "ALL2");
        this.ALL = bone(this.ALL2, "ALL");
        for (int segment = 0; segment < SEGMENTS; segment++) {
            this.spine[segment] = bone(segment == 0 ? this.ALL : this.spine[segment - 1], segment == 0 ? "body" : "body_" + (segment + 1));
        }
        for (int pair = 0; pair < LEG_PAIRS; pair++) {
            for (String side : new String[]{"left_leg_", "right_leg_"}) {
                String name = side + pair;
                bone(bone(bone(this.spine[pair], name), name + "_femur"), name + "_tibia");
            }
        }
        this.head = bone(this.spine[0], "head");
        for (String side : new String[]{"left_", "right_"}) {
            bone(bone(this.spine[SEGMENTS - 1], side + "tail_leg"), side + "tail_leg_2");
            bone(this.head, side + "eyeBall");
            bone(bone(this.head, side + "forcipule"), side + "fang");
            bone(bone(this.head, side + "antenna"), side + "antenna_2");
        }
        this.mainFlag = this.spine[FLAG_SEGMENT].hasChild("mainFlag") ? this.spine[FLAG_SEGMENT].getChild("mainFlag") : null;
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

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 19.0F, ANCHOR_Z));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 36).addBox(-4.0F, -2.5F, 0.0F, 8.0F, 5.0F, 6.0F, new CubeDeformation(-0.06F)), PartPose.offset(0.0F, 0.0F, -33.0F));

        PartDefinition left_leg_0 = body.addOrReplaceChild("left_leg_0", CubeListBuilder.create(), PartPose.offsetAndRotation(3.7F, 1.0F, 3.0F, 0.0F, 0.4189F, 0.0F));

        PartDefinition left_leg_0_femur = left_leg_0.addOrReplaceChild("left_leg_0_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.708F));

        left_leg_0_femur.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(50, 54).addBox(0.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4887F, 0.0F, 0.0F));

        PartDefinition left_leg_0_tibia = left_leg_0_femur.addOrReplaceChild("left_leg_0_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.734F));

        left_leg_0_tibia.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(92, 46).addBox(0.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4887F, 0.0F, 0.0F));

        PartDefinition right_leg_0 = body.addOrReplaceChild("right_leg_0", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.7F, 1.0F, 3.0F, 0.0F, -0.4189F, 0.0F));

        PartDefinition right_leg_0_femur = right_leg_0.addOrReplaceChild("right_leg_0_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.708F));

        right_leg_0_femur.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(50, 54).mirror().addBox(-7.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4887F, 0.0F, 0.0F));

        PartDefinition right_leg_0_tibia = right_leg_0_femur.addOrReplaceChild("right_leg_0_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.734F));

        right_leg_0_tibia.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(92, 46).mirror().addBox(-10.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4887F, 0.0F, 0.0F));

        PartDefinition body_2 = body.addOrReplaceChild("body_2", CubeListBuilder.create().texOffs(66, 24).addBox(-4.5F, -2.5F, 0.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.28F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        PartDefinition left_leg_1 = body_2.addOrReplaceChild("left_leg_1", CubeListBuilder.create(), PartPose.offsetAndRotation(4.2F, 1.0F, 3.0F, 0.0F, 0.4768F, 0.0F));

        PartDefinition left_leg_1_femur = left_leg_1.addOrReplaceChild("left_leg_1_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.586F));

        left_leg_1_femur.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(69, 55).addBox(0.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4049F, 0.0F, 0.0F));

        PartDefinition left_leg_1_tibia = left_leg_1_femur.addOrReplaceChild("left_leg_1_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4921F));

        left_leg_1_tibia.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(0, 48).addBox(0.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4049F, 0.0F, 0.0F));

        PartDefinition right_leg_1 = body_2.addOrReplaceChild("right_leg_1", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.2F, 1.0F, 3.0F, 0.0F, -0.4768F, 0.0F));

        PartDefinition right_leg_1_femur = right_leg_1.addOrReplaceChild("right_leg_1_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.586F));

        right_leg_1_femur.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(69, 55).mirror().addBox(-7.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4049F, 0.0F, 0.0F));

        PartDefinition right_leg_1_tibia = right_leg_1_femur.addOrReplaceChild("right_leg_1_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4921F));

        right_leg_1_tibia.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(0, 48).mirror().addBox(-10.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4049F, 0.0F, 0.0F));

        PartDefinition body_3 = body_2.addOrReplaceChild("body_3", CubeListBuilder.create().texOffs(35, 12).addBox(-5.0F, -2.5F, 0.0F, 10.0F, 5.0F, 6.0F, new CubeDeformation(-0.06F))
                .texOffs(0, 64).addBox(-4.5F, -4.5F, -1.0F, 9.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 86).addBox(-5.0F, -2.5F, 0.0F, 10.0F, 5.0F, 6.0F, new CubeDeformation(0.3F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        PartDefinition left_leg_2 = body_3.addOrReplaceChild("left_leg_2", CubeListBuilder.create(), PartPose.offsetAndRotation(4.7F, 1.0F, 3.0F, 0.0F, 0.1413F, 0.0F));

        PartDefinition left_leg_2_femur = left_leg_2.addOrReplaceChild("left_leg_2_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.586F));

        left_leg_2_femur.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(88, 55).addBox(0.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3211F, 0.0F, 0.0F));

        PartDefinition left_leg_2_tibia = left_leg_2_femur.addOrReplaceChild("left_leg_2_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4921F));

        left_leg_2_tibia.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(25, 48).addBox(0.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3211F, 0.0F, 0.0F));

        PartDefinition right_leg_2 = body_3.addOrReplaceChild("right_leg_2", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.7F, 1.0F, 3.0F, 0.0F, -0.1413F, 0.0F));

        PartDefinition right_leg_2_femur = right_leg_2.addOrReplaceChild("right_leg_2_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.586F));

        right_leg_2_femur.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(88, 55).mirror().addBox(-7.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3211F, 0.0F, 0.0F));

        PartDefinition right_leg_2_tibia = right_leg_2_femur.addOrReplaceChild("right_leg_2_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4921F));

        right_leg_2_tibia.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(25, 48).mirror().addBox(-10.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3211F, 0.0F, 0.0F));

        PartDefinition body_4 = body_3.addOrReplaceChild("body_4", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -2.5F, 0.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.28F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        PartDefinition left_leg_3 = body_4.addOrReplaceChild("left_leg_3", CubeListBuilder.create(), PartPose.offsetAndRotation(5.2F, 1.0F, 3.0F, 0.0F, 0.0601F, 0.0F));

        PartDefinition left_leg_3_femur = left_leg_3.addOrReplaceChild("left_leg_3_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.586F));

        left_leg_3_femur.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(107, 55).addBox(0.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2374F, 0.0F, 0.0F));

        PartDefinition left_leg_3_tibia = left_leg_3_femur.addOrReplaceChild("left_leg_3_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4921F));

        left_leg_3_tibia.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(50, 48).addBox(0.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2374F, 0.0F, 0.0F));

        PartDefinition right_leg_3 = body_4.addOrReplaceChild("right_leg_3", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.2F, 1.0F, 3.0F, 0.0F, -0.0601F, 0.0F));

        PartDefinition right_leg_3_femur = right_leg_3.addOrReplaceChild("right_leg_3_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.586F));

        right_leg_3_femur.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(107, 55).mirror().addBox(-7.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2374F, 0.0F, 0.0F));

        PartDefinition right_leg_3_tibia = right_leg_3_femur.addOrReplaceChild("right_leg_3_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4921F));

        right_leg_3_tibia.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(50, 48).mirror().addBox(-10.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2374F, 0.0F, 0.0F));

        PartDefinition body_5 = body_4.addOrReplaceChild("body_5", CubeListBuilder.create().texOffs(35, 0).addBox(-5.5F, -2.5F, 0.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(-0.06F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        PartDefinition left_leg_4 = body_5.addOrReplaceChild("left_leg_4", CubeListBuilder.create(), PartPose.offsetAndRotation(5.2F, 1.0F, 3.0F, 0.0F, 0.2079F, 0.0F));

        PartDefinition left_leg_4_femur = left_leg_4.addOrReplaceChild("left_leg_4_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.586F));

        left_leg_4_femur.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(0, 57).addBox(0.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1536F, 0.0F, 0.0F));

        PartDefinition left_leg_4_tibia = left_leg_4_femur.addOrReplaceChild("left_leg_4_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4921F));

        left_leg_4_tibia.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(92, 49).addBox(0.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1536F, 0.0F, 0.0F));

        PartDefinition right_leg_4 = body_5.addOrReplaceChild("right_leg_4", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.2F, 1.0F, 3.0F, 0.0F, -0.2079F, 0.0F));

        PartDefinition right_leg_4_femur = right_leg_4.addOrReplaceChild("right_leg_4_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.586F));

        right_leg_4_femur.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(0, 57).mirror().addBox(-7.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1536F, 0.0F, 0.0F));

        PartDefinition right_leg_4_tibia = right_leg_4_femur.addOrReplaceChild("right_leg_4_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4921F));

        right_leg_4_tibia.addOrReplaceChild("cube_r20", CubeListBuilder.create().texOffs(92, 49).mirror().addBox(-10.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1536F, 0.0F, 0.0F));

        PartDefinition body_6 = body_5.addOrReplaceChild("body_6", CubeListBuilder.create().texOffs(70, 0).addBox(-5.5F, -2.5F, 0.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.28F))
                .texOffs(0, 64).addBox(-4.5F, -4.75F, -1.0F, 9.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 75).addBox(-5.5F, -2.5F, 0.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        PartDefinition left_leg_5 = body_6.addOrReplaceChild("left_leg_5", CubeListBuilder.create(), PartPose.offsetAndRotation(5.2F, 1.0F, 3.0F, 0.0F, -0.0467F, 0.0F));

        PartDefinition left_leg_5_femur = left_leg_5.addOrReplaceChild("left_leg_5_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.586F));

        left_leg_5_femur.addOrReplaceChild("cube_r21", CubeListBuilder.create().texOffs(19, 57).addBox(0.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0698F, 0.0F, 0.0F));

        PartDefinition left_leg_5_tibia = left_leg_5_femur.addOrReplaceChild("left_leg_5_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4921F));

        left_leg_5_tibia.addOrReplaceChild("cube_r22", CubeListBuilder.create().texOffs(0, 51).addBox(0.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0698F, 0.0F, 0.0F));

        PartDefinition right_leg_5 = body_6.addOrReplaceChild("right_leg_5", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.2F, 1.0F, 3.0F, 0.0F, 0.0467F, 0.0F));

        PartDefinition right_leg_5_femur = right_leg_5.addOrReplaceChild("right_leg_5_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.586F));

        right_leg_5_femur.addOrReplaceChild("cube_r23", CubeListBuilder.create().texOffs(19, 57).mirror().addBox(-7.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0698F, 0.0F, 0.0F));

        PartDefinition right_leg_5_tibia = right_leg_5_femur.addOrReplaceChild("right_leg_5_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4921F));

        right_leg_5_tibia.addOrReplaceChild("cube_r24", CubeListBuilder.create().texOffs(0, 51).mirror().addBox(-10.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0698F, 0.0F, 0.0F));

        PartDefinition body_7 = body_6.addOrReplaceChild("body_7", CubeListBuilder.create().texOffs(0, 12).addBox(-5.5F, -2.5F, 0.0F, 11.0F, 5.0F, 6.0F, new CubeDeformation(-0.06F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        PartDefinition left_leg_6 = body_7.addOrReplaceChild("left_leg_6", CubeListBuilder.create(), PartPose.offsetAndRotation(5.2F, 1.0F, 3.0F, 0.0F, -0.2701F, 0.0F));

        PartDefinition left_leg_6_femur = left_leg_6.addOrReplaceChild("left_leg_6_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.586F));

        left_leg_6_femur.addOrReplaceChild("cube_r25", CubeListBuilder.create().texOffs(38, 57).addBox(0.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.014F, 0.0F, 0.0F));

        PartDefinition left_leg_6_tibia = left_leg_6_femur.addOrReplaceChild("left_leg_6_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4921F));

        left_leg_6_tibia.addOrReplaceChild("cube_r26", CubeListBuilder.create().texOffs(25, 51).addBox(0.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.014F, 0.0F, 0.0F));

        PartDefinition right_leg_6 = body_7.addOrReplaceChild("right_leg_6", CubeListBuilder.create(), PartPose.offsetAndRotation(-5.2F, 1.0F, 3.0F, 0.0F, 0.2701F, 0.0F));

        PartDefinition right_leg_6_femur = right_leg_6.addOrReplaceChild("right_leg_6_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.586F));

        right_leg_6_femur.addOrReplaceChild("cube_r27", CubeListBuilder.create().texOffs(38, 57).mirror().addBox(-7.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.014F, 0.0F, 0.0F));

        PartDefinition right_leg_6_tibia = right_leg_6_femur.addOrReplaceChild("right_leg_6_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4921F));

        right_leg_6_tibia.addOrReplaceChild("cube_r28", CubeListBuilder.create().texOffs(25, 51).mirror().addBox(-10.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.014F, 0.0F, 0.0F));

        PartDefinition body_8 = body_7.addOrReplaceChild("body_8", CubeListBuilder.create().texOffs(68, 12).addBox(-5.0F, -2.5F, 0.0F, 10.0F, 5.0F, 6.0F, new CubeDeformation(0.28F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        PartDefinition left_leg_7 = body_8.addOrReplaceChild("left_leg_7", CubeListBuilder.create(), PartPose.offsetAndRotation(4.7F, 1.0F, 3.0F, 0.0F, -0.1112F, 0.0F));

        PartDefinition left_leg_7_femur = left_leg_7.addOrReplaceChild("left_leg_7_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.586F));

        left_leg_7_femur.addOrReplaceChild("cube_r29", CubeListBuilder.create().texOffs(57, 58).addBox(0.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0977F, 0.0F, 0.0F));

        PartDefinition left_leg_7_tibia = left_leg_7_femur.addOrReplaceChild("left_leg_7_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4921F));

        left_leg_7_tibia.addOrReplaceChild("cube_r30", CubeListBuilder.create().texOffs(50, 51).addBox(0.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0977F, 0.0F, 0.0F));

        PartDefinition right_leg_7 = body_8.addOrReplaceChild("right_leg_7", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.7F, 1.0F, 3.0F, 0.0F, 0.1112F, 0.0F));

        PartDefinition right_leg_7_femur = right_leg_7.addOrReplaceChild("right_leg_7_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.586F));

        right_leg_7_femur.addOrReplaceChild("cube_r31", CubeListBuilder.create().texOffs(57, 58).mirror().addBox(-7.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0977F, 0.0F, 0.0F));

        PartDefinition right_leg_7_tibia = right_leg_7_femur.addOrReplaceChild("right_leg_7_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4921F));

        right_leg_7_tibia.addOrReplaceChild("cube_r32", CubeListBuilder.create().texOffs(50, 51).mirror().addBox(-10.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0977F, 0.0F, 0.0F));

        PartDefinition body_9 = body_8.addOrReplaceChild("body_9", CubeListBuilder.create().texOffs(0, 24).addBox(-5.0F, -2.5F, 0.0F, 10.0F, 5.0F, 6.0F, new CubeDeformation(-0.06F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        PartDefinition left_leg_8 = body_9.addOrReplaceChild("left_leg_8", CubeListBuilder.create(), PartPose.offsetAndRotation(4.7F, 1.0F, 3.0F, 0.0F, -0.2308F, 0.0F));

        PartDefinition left_leg_8_femur = left_leg_8.addOrReplaceChild("left_leg_8_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.586F));

        left_leg_8_femur.addOrReplaceChild("cube_r33", CubeListBuilder.create().texOffs(76, 58).addBox(0.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1815F, 0.0F, 0.0F));

        PartDefinition left_leg_8_tibia = left_leg_8_femur.addOrReplaceChild("left_leg_8_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4921F));

        left_leg_8_tibia.addOrReplaceChild("cube_r34", CubeListBuilder.create().texOffs(92, 52).addBox(0.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1815F, 0.0F, 0.0F));

        PartDefinition right_leg_8 = body_9.addOrReplaceChild("right_leg_8", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.7F, 1.0F, 3.0F, 0.0F, 0.2308F, 0.0F));

        PartDefinition right_leg_8_femur = right_leg_8.addOrReplaceChild("right_leg_8_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.586F));

        right_leg_8_femur.addOrReplaceChild("cube_r35", CubeListBuilder.create().texOffs(76, 58).mirror().addBox(-7.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1815F, 0.0F, 0.0F));

        PartDefinition right_leg_8_tibia = right_leg_8_femur.addOrReplaceChild("right_leg_8_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4921F));

        right_leg_8_tibia.addOrReplaceChild("cube_r36", CubeListBuilder.create().texOffs(92, 52).mirror().addBox(-10.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1815F, 0.0F, 0.0F));

        PartDefinition body_10 = body_9.addOrReplaceChild("body_10", CubeListBuilder.create().texOffs(97, 24).addBox(-4.5F, -2.5F, 0.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.28F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        PartDefinition left_leg_9 = body_10.addOrReplaceChild("left_leg_9", CubeListBuilder.create(), PartPose.offsetAndRotation(4.2F, 1.0F, 3.0F, 0.0F, -0.5525F, 0.0F));

        PartDefinition left_leg_9_femur = left_leg_9.addOrReplaceChild("left_leg_9_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.586F));

        left_leg_9_femur.addOrReplaceChild("cube_r37", CubeListBuilder.create().texOffs(95, 58).addBox(0.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2653F, 0.0F, 0.0F));

        PartDefinition left_leg_9_tibia = left_leg_9_femur.addOrReplaceChild("left_leg_9_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4921F));

        left_leg_9_tibia.addOrReplaceChild("cube_r38", CubeListBuilder.create().texOffs(0, 54).addBox(0.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2653F, 0.0F, 0.0F));

        PartDefinition right_leg_9 = body_10.addOrReplaceChild("right_leg_9", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.2F, 1.0F, 3.0F, 0.0F, 0.5525F, 0.0F));

        PartDefinition right_leg_9_femur = right_leg_9.addOrReplaceChild("right_leg_9_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.586F));

        right_leg_9_femur.addOrReplaceChild("cube_r39", CubeListBuilder.create().texOffs(95, 58).mirror().addBox(-7.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2653F, 0.0F, 0.0F));

        PartDefinition right_leg_9_tibia = right_leg_9_femur.addOrReplaceChild("right_leg_9_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4921F));

        right_leg_9_tibia.addOrReplaceChild("cube_r40", CubeListBuilder.create().texOffs(0, 54).mirror().addBox(-10.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2653F, 0.0F, 0.0F));

        PartDefinition body_11 = body_10.addOrReplaceChild("body_11", CubeListBuilder.create().texOffs(101, 12).addBox(-3.5F, -2.5F, 0.0F, 7.0F, 5.0F, 6.0F, new CubeDeformation(-0.06F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        PartDefinition left_leg_10 = body_11.addOrReplaceChild("left_leg_10", CubeListBuilder.create(), PartPose.offsetAndRotation(3.2F, 1.0F, 3.0F, 0.0F, -0.4651F, 0.0F));

        PartDefinition left_leg_10_femur = left_leg_10.addOrReplaceChild("left_leg_10_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.586F));

        left_leg_10_femur.addOrReplaceChild("cube_r41", CubeListBuilder.create().texOffs(0, 60).addBox(0.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3491F, 0.0F, 0.0F));

        PartDefinition left_leg_10_tibia = left_leg_10_femur.addOrReplaceChild("left_leg_10_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4921F));

        left_leg_10_tibia.addOrReplaceChild("cube_r42", CubeListBuilder.create().texOffs(25, 54).addBox(0.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3491F, 0.0F, 0.0F));

        PartDefinition right_leg_10 = body_11.addOrReplaceChild("right_leg_10", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.2F, 1.0F, 3.0F, 0.0F, 0.4651F, 0.0F));

        PartDefinition right_leg_10_femur = right_leg_10.addOrReplaceChild("right_leg_10_femur", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.586F));

        right_leg_10_femur.addOrReplaceChild("cube_r43", CubeListBuilder.create().texOffs(0, 60).mirror().addBox(-7.0F, 0.0F, -1.0F, 7.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3491F, 0.0F, 0.0F));

        PartDefinition right_leg_10_tibia = right_leg_10_femur.addOrReplaceChild("right_leg_10_tibia", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4921F));

        right_leg_10_tibia.addOrReplaceChild("cube_r44", CubeListBuilder.create().texOffs(25, 54).mirror().addBox(-10.0F, 0.0F, -1.0F, 10.0F, 0.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3491F, 0.0F, 0.0F));

        PartDefinition left_tail_leg = body_11.addOrReplaceChild("left_tail_leg", CubeListBuilder.create().texOffs(54, 36).addBox(-1.0F, -1.0F, -0.4F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.2F, 0.2F, 5.4F, 0.2793F, 0.3491F, 0.0F));

        left_tail_leg.addOrReplaceChild("left_tail_leg_2", CubeListBuilder.create().texOffs(105, 0).addBox(-0.5F, -0.5F, -0.2F, 1.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 7.2F, -0.5934F, -0.2443F, 0.0F));

        PartDefinition right_tail_leg = body_11.addOrReplaceChild("right_tail_leg", CubeListBuilder.create().texOffs(54, 36).mirror().addBox(-1.0F, -1.0F, -0.4F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-2.2F, 0.2F, 5.4F, 0.2793F, -0.3491F, 0.0F));

        right_tail_leg.addOrReplaceChild("right_tail_leg_2", CubeListBuilder.create().texOffs(105, 0).mirror().addBox(-0.5F, -0.5F, -0.2F, 1.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 7.2F, -0.5934F, 0.2443F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(33, 24).addBox(-4.5F, -2.2F, -7.0F, 9.0F, 4.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(36, 64).addBox(-4.5F, -2.2F, -7.0F, 9.0F, 4.0F, 7.0F, new CubeDeformation(0.25F))
                .texOffs(70, 64).addBox(-6.5F, 0.0F, -7.5F, 13.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(100, 64).addBox(6.6F, -1.0F, -8.5F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(100, 64).mirror().addBox(-6.6F, -1.0F, -8.5F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(36, 76).addBox(6.8F, -8.0F, -7.5F, 0.0F, 10.0F, 18.0F, new CubeDeformation(0.01F))
                .texOffs(36, 76).mirror().addBox(-6.8F, -8.0F, -7.5F, 0.0F, 10.0F, 18.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(115, 36).addBox(0.0F, -0.5F, -2.5F, 0.0F, 1.0F, 4.0F, new CubeDeformation(0.025F)), PartPose.offset(4.5F, -1.7F, -4.5F));

        head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(115, 36).mirror().addBox(0.0F, -0.5F, -2.5F, 0.0F, 1.0F, 4.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-4.5F, -1.7F, -4.5F));

        PartDefinition left_forcipule = head.addOrReplaceChild("left_forcipule", CubeListBuilder.create().texOffs(96, 36).addBox(-0.6F, -1.3F, -6.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.6F, 2.1F, -0.5F, -0.0349F, -0.3491F, 0.0F));

        left_forcipule.addOrReplaceChild("left_fang", CubeListBuilder.create().texOffs(75, 46).addBox(-1.0F, -1.0F, -5.9F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.9F, 0.2F, -5.6F, -0.0698F, 0.9425F, 0.0F));

        PartDefinition right_forcipule = head.addOrReplaceChild("right_forcipule", CubeListBuilder.create().texOffs(96, 36).mirror().addBox(-2.4F, -1.3F, -6.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-3.6F, 2.1F, -0.5F, -0.0349F, 0.3491F, 0.0F));

        right_forcipule.addOrReplaceChild("right_fang", CubeListBuilder.create().texOffs(75, 46).mirror().addBox(-1.0F, -1.0F, -5.9F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-0.9F, 0.2F, -5.6F, -0.0698F, -0.9425F, 0.0F));

        PartDefinition left_antenna = head.addOrReplaceChild("left_antenna", CubeListBuilder.create(), PartPose.offsetAndRotation(2.5F, -1.4F, -6.6F, 0.2793F, -0.5934F, 0.0F));

        left_antenna.addOrReplaceChild("cube_r45", CubeListBuilder.create().texOffs(75, 36).addBox(-0.5F, 0.0F, -9.0F, 1.0F, 0.0F, 9.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        PartDefinition left_antenna_2 = left_antenna.addOrReplaceChild("left_antenna_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -8.8F, -0.4538F, -0.5236F, 0.0F));

        left_antenna_2.addOrReplaceChild("cube_r46", CubeListBuilder.create().texOffs(29, 36).addBox(-0.5F, 0.0F, -11.0F, 1.0F, 0.0F, 11.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6981F));

        PartDefinition right_antenna = head.addOrReplaceChild("right_antenna", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.5F, -1.4F, -6.6F, 0.2793F, 0.5934F, 0.0F));

        right_antenna.addOrReplaceChild("cube_r47", CubeListBuilder.create().texOffs(75, 36).mirror().addBox(-0.5F, 0.0F, -9.0F, 1.0F, 0.0F, 9.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        PartDefinition right_antenna_2 = right_antenna.addOrReplaceChild("right_antenna_2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -8.8F, -0.4538F, 0.5236F, 0.0F));

        right_antenna_2.addOrReplaceChild("cube_r48", CubeListBuilder.create().texOffs(29, 36).mirror().addBox(-0.5F, 0.0F, -11.0F, 1.0F, 0.0F, 11.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6981F));

        addFlagParts(body_7);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    public static void addFlagParts(PartDefinition segment) {
        PartDefinition mainFlag = segment.addOrReplaceChild("mainFlag", CubeListBuilder.create().texOffs(15, 1).addBox(-0.5F, -18.75F, -0.5F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -18.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(20, 0).addBox(-0.5F, -6.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(7, 15).addBox(-1.0F, -3.725F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(7, 15).addBox(-1.0F, 0.275F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(0, 8).addBox(-1.0F, -2.725F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F))
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, -3.5F, 3.0F));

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
        this.translateToSegment(poseStack, FLAG_SEGMENT);
        this.mainFlag.visible = true;
        this.mainFlag.render(poseStack, buffer, packedLight, packedOverlay, 0xFFFFFFFF);
        this.mainFlag.visible = false;
        poseStack.popPose();
    }

    @Override
    public void translateToTribeFlag(PoseStack poseStack) {
        if (!hasTribeFlag()) return;
        this.translateToSegment(poseStack, FLAG_SEGMENT);
        this.mainFlag.translateAndRotate(poseStack);
        this.flag.translateAndRotate(poseStack);
    }

    private void translateToSegment(PoseStack poseStack, int last) {
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        for (int segment = 0; segment <= last; segment++) this.spine[segment].translateAndRotate(poseStack);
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
            case 1 -> CentipedeAnimations.ATTACK_STRIKE;
            case 2 -> CentipedeAnimations.ATTACK_STRIKE_2;
            case 3 -> CentipedeAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    protected float comboSpeed(int index) {
        return index == 3 ? 1.15f : 1.25f;
    }

    @Override
    public void setupAnim(T centipede, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(centipede, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(centipede, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, centipede, SEDATION, ageInTicks);
        this.head.xRot += centipede.getSedatedHeadNod(ageInTicks) * sedation;
        this.bendSpine(centipede, Mth.clamp(ageInTicks - centipede.tickCount, 0f, 1f));

        if (centipede.isBaby()) {
            float maturationPercent = (float) centipede.getMaturationPercentage() / 100f;
            float headScale = 1.4f - 0.4f * maturationPercent;

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(centipede);
    }

    private void bendSpine(T centipede, float partialTick) {
        this.leanFront(centipede.spineLean(partialTick));
        for (int joint = 0; joint < CentipedeTrail.JOINTS; joint++) {
            ModelPart segment = this.spine[FIRST_JOINT_SEGMENT + joint];
            Quaternionf bend = centipede.spineBend(joint, partialTick);
            Quaternionf turned = new Quaternionf(bend.x, -bend.y, -bend.z, bend.w)
                    .mul(new Quaternionf().rotationZYX(segment.zRot, segment.yRot, segment.xRot));
            Vector3f angles = turned.getEulerAnglesZYX(new Vector3f());
            segment.setRotation(angles.x, angles.y, angles.z);
        }
    }

    private void leanFront(float lean) {
        if (Math.abs(lean) < 1.0E-4f) return;
        ModelPart front = this.spine[0];
        Quaternionf tilt = new Quaternionf().rotationX(lean);
        Vector3f arm = tilt.transform(new Vector3f(front.x, front.y - LEAN_PIVOT_Y, front.z - LEAN_PIVOT_Z));
        front.setPos(arm.x, arm.y + LEAN_PIVOT_Y, arm.z + LEAN_PIVOT_Z);
        Vector3f angles = tilt.mul(new Quaternionf().rotationZYX(front.zRot, front.yRot, front.xRot)).getEulerAnglesZYX(new Vector3f());
        front.setRotation(angles.x, angles.y, angles.z);
    }

    private void setupAwakeAnim(T centipede, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (centipede.napInState.isStarted()) {
            this.animate(centipede.napInState, CentipedeAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (centipede.napOutState.isStarted()) {
            this.animate(centipede.napOutState, CentipedeAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (centipede.isRestPosed()) {
            this.animate(centipede.restAnimationState, CentipedeAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        float pt = Mth.clamp(ageInTicks - centipede.tickCount, 0f, 1f);
        float cling = smoothStep(centipede.clingBlend(pt));
        this.applyHeadRotation(netHeadYaw * (1f - cling), headPitch * (1f - cling));

        animateCombos(centipede, ageInTicks);

        if (centipede.transitionSitIdle.isStarted()) {
            this.animate(centipede.transitionSitIdle, CentipedeAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (centipede.transitionIdleSit.isStarted()) {
            this.animate(centipede.transitionIdleSit, CentipedeAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (centipede.isSitting()) {
            this.animate(centipede.sittingAnimationState, CentipedeAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float swim = swimWeight(centipede, ageInTicks) * (1f - cling);
        float ground = 1f - swim;
        float moving = Math.min(1f, limbSwingAmount * MOVE_WEIGHT_FACTOR) * ground;
        float calm = Mth.lerp(centipede.rideBlend(pt), 1f, RIDDEN_SWAY);

        this.animateWeighted(centipede.idleAnimationState, CentipedeAnimations.MISC_IDLE, ageInTicks, 1.0f, (ground - moving) * calm);
        this.animateWeighted(centipede.groomAnimationState, CentipedeAnimations.MISC_GROOM, ageInTicks, 1.0f, ground);
        this.animateWeighted(centipede.threatAnimationState, CentipedeAnimations.MISC_THREAT, ageInTicks, 1.0f, ground);

        float run = smoothStep(centipede.runBlend(pt));
        float stride = (float) Mth.frac(centipede.stride(pt));
        animateGait(CentipedeAnimations.MOVE_WALK, stride, moving * (1f - run), centipede.rideBlend(pt));
        animateGait(CentipedeAnimations.MOVE_RUN, stride, moving * run, centipede.rideBlend(pt));

        animateSwim(centipede, CentipedeAnimations.SWIM, ageInTicks, swim);
    }

    private void animateGait(AnimationDefinition animation, float cycle, float weight, float ridden) {
        if (weight <= 0.001f) return;
        OWLoopSampler.animate(this.bones, animation, cycle, name -> weight * Mth.lerp(ridden, 1f, waveUnderRiders(name)));
    }

    private static float waveUnderRiders(String bone) {
        return switch (bone) {
            case "body", "body_2", "body_3", "body_4", "head" -> 0.2f;
            case "body_5", "body_6" -> 0.4f;
            case "body_7" -> 0.7f;
            default -> 1f;
        };
    }

    private static float smoothStep(float t) {
        float x = Mth.clamp(t, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    private void captureBodyState(CentipedeEntity centipede) {
        if (!centipede.level().isClientSide()) return;
        centipede.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.spine[0].zRot));
        centipede.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.spine[0].xRot));
        centipede.boneMatrix = this.segmentMatrix(FRONT_SEAT_SEGMENT);
        centipede.backSeatMatrix = this.segmentMatrix(BACK_SEAT_SEGMENT);
        centipede.calmMatrix = calmed(centipede.boneMatrix, SEAT_FOLLOW);
        centipede.backCalmMatrix = calmed(centipede.backSeatMatrix, BACK_SEAT_FOLLOW);
    }

    private static Matrix4f calmed(Matrix4f seat, float follow) {
        return new Matrix4f().rotation(new Quaternionf().slerp(seat.getNormalizedRotation(new Quaternionf()), follow));
    }

    private Matrix4f segmentMatrix(int segment) {
        PoseStack stack = new PoseStack();
        this.translateToSegment(stack, segment);
        return new Matrix4f(stack.last().pose());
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

    public void copyPoseFrom(CentipedeModel<?> source) {
        this.bones.forEach((name, part) -> part.copyFrom(source.bones.get(name)));
    }
}
