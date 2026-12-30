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
import net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;
import net.tiew.operationWild.entity.client.animation.SpiderCrabAnimations;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.LinkedHashMap;
import java.util.Map;

public class SpiderCrabModel<T extends SpiderCrabEntity> extends OWComboModel<T> implements OWFlagModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "spider_crab_default"), "main");

    private static final ResourceLocation FLAG_POLE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/tiger/tiger_flag.png");

    private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

    private static final int LEG_PAIRS = 4;
    private static final float HEAD_YAW_LIMIT = 18f;
    private static final float HEAD_PITCH_LIMIT = 12f;
    private static final float DRIFT_WALK_WEIGHT = 0.55f;
    private static final float TICK_MS = 50f;
    private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(SpiderCrabAnimations.SEDATED_FALL, SpiderCrabAnimations.SEDATED_REST, SpiderCrabAnimations.SEDATED_WAKE);
    private static final Vector3f ANIM_VECTOR = new Vector3f();

    private final Map<String, ModelPart> bones = new LinkedHashMap<>();
    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart mainFlag;
    private final ModelPart flag;

    public SpiderCrabModel(ModelPart root) {
        this.ALL2 = bone(root, "ALL2");
        this.ALL = bone(this.ALL2, "ALL");
        this.body = bone(this.ALL, "body");
        this.head = bone(this.body, "head");
        for (String side : new String[]{"left_", "right_"}) {
            bone(bone(this.head, side + "eye"), side + "eyeBall");
            for (int pair = 0; pair < LEG_PAIRS; pair++) {
                bone(bone(bone(bone(this.ALL, side + "leg_" + pair), side + "femur_" + pair), side + "tibia_" + pair), side + "tip_" + pair);
            }
            bone(bone(bone(bone(bone(this.ALL, side + "arm"), side + "upper_arm"), side + "forearm"), side + "claw"), side + "pincer");
        }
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

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 0.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -4.0F, -8.0F, 18.0F, 7.0F, 18.0F, new CubeDeformation(0.0F))
                .texOffs(72, 0).addBox(-7.0F, -6.0F, -6.0F, 14.0F, 2.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(0, 26).addBox(-6.0F, 3.0F, -7.0F, 12.0F, 2.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(0, 96).addBox(-5.0F, -9.0F, -3.0F, 10.0F, 3.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(0, 110).addBox(-7.0F, -6.0F, -6.0F, 14.0F, 2.0F, 14.0F, new CubeDeformation(0.3F))
                .texOffs(56, 96).addBox(-9.0F, -4.0F, -8.0F, 18.0F, 7.0F, 18.0F, new CubeDeformation(0.3F))
                .texOffs(56, 121).addBox(-6.0F, 3.0F, 1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.3F))
                .texOffs(56, 121).addBox(-6.0F, 3.0F, 6.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.3F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(56, 26).addBox(-6.0F, -3.0F, -5.0F, 12.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(94, 80).addBox(-6.0F, -3.0F, -5.0F, 12.0F, 6.0F, 5.0F, new CubeDeformation(0.25F))
                .texOffs(42, 96).addBox(6.45F, -4.0F, -4.5F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F))
                .texOffs(42, 96).mirror().addBox(-6.45F, -4.0F, -4.5F, 0.0F, 3.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
                .texOffs(68, 73).addBox(6.65F, -11.0F, -3.5F, 0.0F, 10.0F, 13.0F, new CubeDeformation(0.01F))
                .texOffs(68, 73).mirror().addBox(-6.65F, -11.0F, -3.5F, 0.0F, 10.0F, 13.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 0.0F, -8.0F));

        PartDefinition left_eye = head.addOrReplaceChild("left_eye", CubeListBuilder.create().texOffs(108, 26).addBox(-1.0F, -4.0F, -2.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(3.5F, -2.0F, -3.0F));

        left_eye.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(120, 26).addBox(-1.0F, -1.0F, 0.0F, 3.0F, 2.0F, 0.0F, new CubeDeformation(0.03F))
                .texOffs(120, 29).addBox(2.0F, -1.0F, 0.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.03F)), PartPose.offset(0.0F, -3.0F, -2.5F));

        PartDefinition right_eye = head.addOrReplaceChild("right_eye", CubeListBuilder.create().texOffs(108, 26).mirror().addBox(-2.0F, -4.0F, -2.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-3.5F, -2.0F, -3.0F));

        right_eye.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(120, 26).mirror().addBox(-2.0F, -1.0F, 0.0F, 3.0F, 2.0F, 0.0F, new CubeDeformation(0.03F)).mirror(false)
                .texOffs(120, 29).mirror().addBox(-2.0F, -1.0F, 0.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.03F)).mirror(false), PartPose.offset(0.0F, -3.0F, -2.5F));

        PartDefinition left_leg_0 = ALL.addOrReplaceChild("left_leg_0", CubeListBuilder.create(), PartPose.offsetAndRotation(7.5F, 1.0F, -5.0F, 0.0F, 0.5934F, 0.0F));

        PartDefinition left_femur_0 = left_leg_0.addOrReplaceChild("left_femur_0", CubeListBuilder.create().texOffs(0, 44).addBox(-1.5F, -26.0F, -1.5F, 3.0F, 26.0F, 3.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8727F));

        PartDefinition left_tibia_0 = left_femur_0.addOrReplaceChild("left_tibia_0", CubeListBuilder.create().texOffs(48, 44).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 32.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.0F, 0.0F, -1.2915F));

        left_tibia_0.addOrReplaceChild("left_tip_0", CubeListBuilder.create().texOffs(0, 80).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 30.0F, 0.0F, 0.0F, 0.0F, 0.2793F));

        PartDefinition left_leg_1 = ALL.addOrReplaceChild("left_leg_1", CubeListBuilder.create(), PartPose.offsetAndRotation(7.5F, 1.0F, -0.5F, 0.0F, 0.192F, 0.0F));

        PartDefinition left_femur_1 = left_leg_1.addOrReplaceChild("left_femur_1", CubeListBuilder.create().texOffs(12, 44).addBox(-1.5F, -27.0F, -1.5F, 3.0F, 27.0F, 3.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8203F));

        PartDefinition left_tibia_1 = left_femur_1.addOrReplaceChild("left_tibia_1", CubeListBuilder.create().texOffs(60, 44).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 33.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -25.0F, 0.0F, 0.0F, 0.0F, -1.1868F));

        left_tibia_1.addOrReplaceChild("left_tip_1", CubeListBuilder.create().texOffs(8, 80).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 31.0F, 0.0F, 0.0F, 0.0F, 0.2269F));

        PartDefinition left_leg_2 = ALL.addOrReplaceChild("left_leg_2", CubeListBuilder.create(), PartPose.offsetAndRotation(7.5F, 1.0F, 4.0F, 0.0F, -0.2269F, 0.0F));

        PartDefinition left_femur_2 = left_leg_2.addOrReplaceChild("left_femur_2", CubeListBuilder.create().texOffs(24, 44).addBox(-1.5F, -26.0F, -1.5F, 3.0F, 26.0F, 3.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8203F));

        PartDefinition left_tibia_2 = left_femur_2.addOrReplaceChild("left_tibia_2", CubeListBuilder.create().texOffs(72, 44).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 32.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.0F, 0.0F, -1.1606F));

        left_tibia_2.addOrReplaceChild("left_tip_2", CubeListBuilder.create().texOffs(16, 80).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 30.0F, 0.0F, 0.0F, 0.0F, 0.2007F));

        PartDefinition left_leg_3 = ALL.addOrReplaceChild("left_leg_3", CubeListBuilder.create(), PartPose.offsetAndRotation(7.5F, 1.0F, 8.0F, 0.0F, -0.6458F, 0.0F));

        PartDefinition left_femur_3 = left_leg_3.addOrReplaceChild("left_femur_3", CubeListBuilder.create().texOffs(36, 44).addBox(-1.5F, -24.0F, -1.5F, 3.0F, 24.0F, 3.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8727F));

        PartDefinition left_tibia_3 = left_femur_3.addOrReplaceChild("left_tibia_3", CubeListBuilder.create().texOffs(84, 44).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 30.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -22.0F, 0.0F, 0.0F, 0.0F, -1.2479F));

        left_tibia_3.addOrReplaceChild("left_tip_3", CubeListBuilder.create().texOffs(24, 80).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 28.0F, 0.0F, 0.0F, 0.0F, 0.2356F));

        PartDefinition left_arm = ALL.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(6.0F, 0.0F, -6.5F, 0.0F, 1.0472F, 0.0F));

        PartDefinition left_upper_arm = left_arm.addOrReplaceChild("left_upper_arm", CubeListBuilder.create().texOffs(96, 44).addBox(-1.5F, -30.0F, -1.5F, 3.0F, 30.0F, 3.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0821F));

        PartDefinition left_forearm = left_upper_arm.addOrReplaceChild("left_forearm", CubeListBuilder.create().texOffs(108, 44).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 27.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -28.0F, 0.0F, 0.0F, 0.0F, -1.8326F));

        PartDefinition left_claw = left_forearm.addOrReplaceChild("left_claw", CubeListBuilder.create().texOffs(32, 80).addBox(-2.5F, -1.0F, -2.0F, 5.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(50, 80).addBox(0.5F, 6.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 25.0F, 0.0F, 0.0F, 0.0F, 0.2967F));

        left_claw.addOrReplaceChild("left_pincer", CubeListBuilder.create().texOffs(58, 80).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5F, 6.0F, 0.0F, 0.0F, 0.0F, -0.1222F));

        PartDefinition right_leg_0 = ALL.addOrReplaceChild("right_leg_0", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.5F, 1.0F, -5.0F, 0.0F, -0.5934F, 0.0F));

        PartDefinition right_femur_0 = right_leg_0.addOrReplaceChild("right_femur_0", CubeListBuilder.create().texOffs(0, 44).mirror().addBox(-1.5F, -26.0F, -1.5F, 3.0F, 26.0F, 3.0F, new CubeDeformation(0.2F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8727F));

        PartDefinition right_tibia_0 = right_femur_0.addOrReplaceChild("right_tibia_0", CubeListBuilder.create().texOffs(48, 44).mirror().addBox(-1.5F, -1.0F, -1.5F, 3.0F, 32.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.0F, 0.0F, 1.2915F));

        right_tibia_0.addOrReplaceChild("right_tip_0", CubeListBuilder.create().texOffs(0, 80).mirror().addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 30.0F, 0.0F, 0.0F, 0.0F, -0.2793F));

        PartDefinition right_leg_1 = ALL.addOrReplaceChild("right_leg_1", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.5F, 1.0F, -0.5F, 0.0F, -0.192F, 0.0F));

        PartDefinition right_femur_1 = right_leg_1.addOrReplaceChild("right_femur_1", CubeListBuilder.create().texOffs(12, 44).mirror().addBox(-1.5F, -27.0F, -1.5F, 3.0F, 27.0F, 3.0F, new CubeDeformation(0.2F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8203F));

        PartDefinition right_tibia_1 = right_femur_1.addOrReplaceChild("right_tibia_1", CubeListBuilder.create().texOffs(60, 44).mirror().addBox(-1.5F, -1.0F, -1.5F, 3.0F, 33.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -25.0F, 0.0F, 0.0F, 0.0F, 1.1868F));

        right_tibia_1.addOrReplaceChild("right_tip_1", CubeListBuilder.create().texOffs(8, 80).mirror().addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 31.0F, 0.0F, 0.0F, 0.0F, -0.2269F));

        PartDefinition right_leg_2 = ALL.addOrReplaceChild("right_leg_2", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.5F, 1.0F, 4.0F, 0.0F, 0.2269F, 0.0F));

        PartDefinition right_femur_2 = right_leg_2.addOrReplaceChild("right_femur_2", CubeListBuilder.create().texOffs(24, 44).mirror().addBox(-1.5F, -26.0F, -1.5F, 3.0F, 26.0F, 3.0F, new CubeDeformation(0.2F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8203F));

        PartDefinition right_tibia_2 = right_femur_2.addOrReplaceChild("right_tibia_2", CubeListBuilder.create().texOffs(72, 44).mirror().addBox(-1.5F, -1.0F, -1.5F, 3.0F, 32.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.0F, 0.0F, 1.1606F));

        right_tibia_2.addOrReplaceChild("right_tip_2", CubeListBuilder.create().texOffs(16, 80).mirror().addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 30.0F, 0.0F, 0.0F, 0.0F, -0.2007F));

        PartDefinition right_leg_3 = ALL.addOrReplaceChild("right_leg_3", CubeListBuilder.create(), PartPose.offsetAndRotation(-7.5F, 1.0F, 8.0F, 0.0F, 0.6458F, 0.0F));

        PartDefinition right_femur_3 = right_leg_3.addOrReplaceChild("right_femur_3", CubeListBuilder.create().texOffs(36, 44).mirror().addBox(-1.5F, -24.0F, -1.5F, 3.0F, 24.0F, 3.0F, new CubeDeformation(0.2F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8727F));

        PartDefinition right_tibia_3 = right_femur_3.addOrReplaceChild("right_tibia_3", CubeListBuilder.create().texOffs(84, 44).mirror().addBox(-1.5F, -1.0F, -1.5F, 3.0F, 30.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -22.0F, 0.0F, 0.0F, 0.0F, 1.2479F));

        right_tibia_3.addOrReplaceChild("right_tip_3", CubeListBuilder.create().texOffs(24, 80).mirror().addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 28.0F, 0.0F, 0.0F, 0.0F, -0.2356F));

        PartDefinition right_arm = ALL.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-6.0F, 0.0F, -6.5F, 0.0F, -1.0472F, 0.0F));

        PartDefinition right_upper_arm = right_arm.addOrReplaceChild("right_upper_arm", CubeListBuilder.create().texOffs(96, 44).mirror().addBox(-1.5F, -30.0F, -1.5F, 3.0F, 30.0F, 3.0F, new CubeDeformation(0.25F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0821F));

        PartDefinition right_forearm = right_upper_arm.addOrReplaceChild("right_forearm", CubeListBuilder.create().texOffs(108, 44).mirror().addBox(-1.5F, -1.0F, -1.5F, 3.0F, 27.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -28.0F, 0.0F, 0.0F, 0.0F, 1.8326F));

        PartDefinition right_claw = right_forearm.addOrReplaceChild("right_claw", CubeListBuilder.create().texOffs(32, 80).mirror().addBox(-2.5F, -1.0F, -2.0F, 5.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(50, 80).mirror().addBox(-2.5F, 6.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 25.0F, 0.0F, 0.0F, 0.0F, -0.2967F));

        right_claw.addOrReplaceChild("right_pincer", CubeListBuilder.create().texOffs(58, 80).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(1.5F, 6.0F, 0.0F, 0.0F, 0.0F, 0.1222F));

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
                .texOffs(0, 0).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(5.0F, -7.2F, 6.0F));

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
        this.translateToBody(poseStack);
        this.mainFlag.visible = true;
        this.mainFlag.render(poseStack, buffer, packedLight, packedOverlay, 0xFFFFFFFF);
        this.mainFlag.visible = false;
        poseStack.popPose();
    }

    @Override
    public void translateToTribeFlag(PoseStack poseStack) {
        if (!hasTribeFlag()) return;
        this.translateToBody(poseStack);
        this.mainFlag.translateAndRotate(poseStack);
        this.flag.translateAndRotate(poseStack);
    }

    private void translateToBody(PoseStack poseStack) {
        this.ALL2.translateAndRotate(poseStack);
        this.ALL.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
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
            case 1 -> SpiderCrabAnimations.ATTACK_STRIKE;
            case 2 -> SpiderCrabAnimations.ATTACK_STRIKE_2;
            case 3 -> SpiderCrabAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    @Override
    public void setupAnim(T spiderCrab, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float sedation = OWSedationAnimator.weight(spiderCrab, SEDATION, ageInTicks);
        if (sedation < 1f) this.setupAwakeAnim(spiderCrab, ageInTicks, netHeadYaw, headPitch);

        OWSedationAnimator.apply(this, spiderCrab, SEDATION, ageInTicks);
        this.head.xRot += spiderCrab.getSedatedHeadNod(ageInTicks) * sedation;

        if (spiderCrab.isBaby()) {
            float maturationPercent = (float) spiderCrab.getMaturationPercentage() / 100f;
            float headScale = 1.4f - 0.4f * maturationPercent;

            this.head.xScale *= headScale;
            this.head.yScale *= headScale;
            this.head.zScale *= headScale;
        }

        captureBodyState(spiderCrab);
    }

    private void setupAwakeAnim(T spiderCrab, float ageInTicks, float netHeadYaw, float headPitch) {
        if (spiderCrab.napInState.isStarted()) {
            this.animate(spiderCrab.napInState, SpiderCrabAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
            return;
        }

        if (spiderCrab.napOutState.isStarted()) {
            this.animate(spiderCrab.napOutState, SpiderCrabAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (spiderCrab.isRestPosed()) {
            this.animate(spiderCrab.restAnimationState, SpiderCrabAnimations.NAP, ageInTicks, 1.0f);
            return;
        }

        this.applyHeadRotation(netHeadYaw, headPitch);
        animateCombos(spiderCrab, ageInTicks);

        if (spiderCrab.transitionSitIdle.isStarted()) {
            this.animate(spiderCrab.transitionSitIdle, SpiderCrabAnimations.TRANSITION_SIT_IDLE, ageInTicks, 1.0f);
            return;
        }

        if (spiderCrab.transitionIdleSit.isStarted()) {
            this.animate(spiderCrab.transitionIdleSit, SpiderCrabAnimations.TRANSITION_IDLE_SIT, ageInTicks, 1.0f);
            return;
        }

        if (spiderCrab.isSitting()) {
            this.animate(spiderCrab.sittingAnimationState, SpiderCrabAnimations.SIT, ageInTicks, 1.0f);
            return;
        }

        float pt = Mth.clamp(ageInTicks - spiderCrab.tickCount, 0f, 1f);
        float moving = Math.max(smoothStep(spiderCrab.moveBlend(pt)), DRIFT_WALK_WEIGHT * smoothStep(spiderCrab.driftBlend(pt)));
        float side = smoothStep(spiderCrab.sideBlend(pt));
        float run = smoothStep(spiderCrab.runBlend(pt));
        float air = smoothStep(spiderCrab.airBlend(pt));
        float ground = 1f - air;
        float still = (1f - moving) * ground;
        moving *= ground;
        float forward = moving * (1f - side);

        this.animateWeighted(spiderCrab.idleAnimationState, SpiderCrabAnimations.MISC_IDLE, ageInTicks, 1.0f, still);
        this.animateWeighted(spiderCrab.feedAnimationState, SpiderCrabAnimations.MISC_FEED, ageInTicks, 1.0f, still);
        this.animateWeighted(spiderCrab.threatAnimationState, SpiderCrabAnimations.MISC_THREAT, ageInTicks, 1.0f, still);

        animateGait(SpiderCrabAnimations.MOVE_WALK, spiderCrab.gait(pt), forward * (1f - run));
        animateGait(SpiderCrabAnimations.MOVE_RUN, spiderCrab.gait(pt), forward * run);
        animateGait(SpiderCrabAnimations.MOVE_SIDE, spiderCrab.sideGait(pt), moving * side);

        float fall = smoothStep(spiderCrab.fallBlend(pt));
        animateJump(SpiderCrabAnimations.MOVE_JUMP, spiderCrab.riseAnimTime(pt), air * (1f - fall));
        animateJump(SpiderCrabAnimations.MOVE_JUMP_FALL, spiderCrab.fallAnimTime(pt), air * fall);
        if (spiderCrab.isLandingJump()) animateJump(SpiderCrabAnimations.MOVE_JUMP_LAND, spiderCrab.landAnimTime(pt), ground);
    }

    private void animateJump(AnimationDefinition animation, float ticks, float weight) {
        if (weight <= 0.001f) return;
        KeyframeAnimations.animate(this, animation, (long) (ticks * TICK_MS), weight, ANIM_VECTOR);
    }

    private void animateGait(AnimationDefinition animation, float cycle, float weight) {
        if (weight <= 0.001f) return;
        long time = (long) (Mth.positiveModulo(cycle, 1f) * animation.lengthInSeconds() * 1000f);
        KeyframeAnimations.animate(this, animation, time, weight, ANIM_VECTOR);
    }

    private static float smoothStep(float t) {
        float x = Mth.clamp(t, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    private void captureBodyState(SpiderCrabEntity spiderCrab) {
        if (!spiderCrab.level().isClientSide()) return;
        spiderCrab.setBodyZRot((float) Math.toDegrees(this.ALL.zRot + this.body.zRot));
        spiderCrab.setBodyXRot((float) -Math.toDegrees(this.ALL.xRot + this.body.xRot));
        PoseStack stack = new PoseStack();
        this.translateToBody(stack);
        spiderCrab.boneMatrix = new Matrix4f(stack.last().pose());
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

    public void copyPoseFrom(SpiderCrabModel<?> source) {
        this.bones.forEach((name, part) -> part.copyFrom(source.bones.get(name)));
    }
}
