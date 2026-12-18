package net.tiew.operationWild.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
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
import net.minecraft.world.entity.AnimationState;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.bosses.MorvethEntity;
import net.tiew.operationWild.entity.client.animation.MorvethAnimations;
import org.joml.Vector3f;

public class MorvethModel<T extends MorvethEntity> extends HierarchicalModel<T> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "morveth"), "main");

	private static final float WALK_ANIM_SPEED = 1.6f;
	private static final float WALK_WEIGHT_FACTOR = 3.0f;
	private static final float FADE_SECONDS = 0.25f;
	private static final Vector3f ANIM_VECTOR = new Vector3f();

	private final ModelPart ALL2;
	private final ModelPart ALL;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart left_eyeBall;
	private final ModelPart right_eyeBall;
	private final ModelPart mouth_Up;
	private final ModelPart mouth_Down;
	private final ModelPart left_chelicerae;
	private final ModelPart left_fang;
	private final ModelPart left_fang_2;
	private final ModelPart right_chelicerae;
	private final ModelPart right_fang;
	private final ModelPart right_fang_2;
	private final ModelPart left_pedipalp;
	private final ModelPart left_pedipalp_2;
	private final ModelPart right_pedipalp;
	private final ModelPart right_pedipalp_2;
	private final ModelPart abdomen;
	private final ModelPart eggs;
	private final ModelPart stinger;
	private final ModelPart cocoon_0;
	private final ModelPart cocoon_1;
	private final ModelPart left_leg_0;
	private final ModelPart left_leg_0_2;
	private final ModelPart left_leg_0_3;
	private final ModelPart left_leg_0_4;
	private final ModelPart right_leg_0;
	private final ModelPart right_leg_0_2;
	private final ModelPart right_leg_0_3;
	private final ModelPart right_leg_0_4;
	private final ModelPart left_leg_1;
	private final ModelPart left_leg_1_2;
	private final ModelPart left_leg_1_3;
	private final ModelPart left_leg_1_4;
	private final ModelPart right_leg_1;
	private final ModelPart right_leg_1_2;
	private final ModelPart right_leg_1_3;
	private final ModelPart right_leg_1_4;
	private final ModelPart left_leg_2;
	private final ModelPart left_leg_2_2;
	private final ModelPart left_leg_2_3;
	private final ModelPart left_leg_2_4;
	private final ModelPart right_leg_2;
	private final ModelPart right_leg_2_2;
	private final ModelPart right_leg_2_3;
	private final ModelPart right_leg_2_4;
	private final ModelPart left_leg_3;
	private final ModelPart left_leg_3_2;
	private final ModelPart left_leg_3_3;
	private final ModelPart left_leg_3_4;
	private final ModelPart right_leg_3;
	private final ModelPart right_leg_3_2;
	private final ModelPart right_leg_3_3;
	private final ModelPart right_leg_3_4;

	public MorvethModel(ModelPart root) {
		this.ALL2 = root.getChild("ALL2");
		this.ALL = this.ALL2.getChild("ALL");
		this.body = this.ALL.getChild("body");
		this.head = this.body.getChild("head");
		this.left_eyeBall = this.head.getChild("left_eyeBall");
		this.right_eyeBall = this.head.getChild("right_eyeBall");
		this.mouth_Up = this.head.getChild("mouth_Up");
		this.mouth_Down = this.head.getChild("mouth_Down");
		this.left_chelicerae = this.head.getChild("left_chelicerae");
		this.left_fang = this.left_chelicerae.getChild("left_fang");
		this.left_fang_2 = this.left_fang.getChild("left_fang_2");
		this.right_chelicerae = this.head.getChild("right_chelicerae");
		this.right_fang = this.right_chelicerae.getChild("right_fang");
		this.right_fang_2 = this.right_fang.getChild("right_fang_2");
		this.left_pedipalp = this.head.getChild("left_pedipalp");
		this.left_pedipalp_2 = this.left_pedipalp.getChild("left_pedipalp_2");
		this.right_pedipalp = this.head.getChild("right_pedipalp");
		this.right_pedipalp_2 = this.right_pedipalp.getChild("right_pedipalp_2");
		this.abdomen = this.body.getChild("abdomen");
		this.eggs = this.abdomen.getChild("eggs");
		this.stinger = this.abdomen.getChild("stinger");
		this.cocoon_0 = this.abdomen.getChild("cocoon_0");
		this.cocoon_1 = this.abdomen.getChild("cocoon_1");
		this.left_leg_0 = this.ALL.getChild("left_leg_0");
		this.left_leg_0_2 = this.left_leg_0.getChild("left_leg_0_2");
		this.left_leg_0_3 = this.left_leg_0_2.getChild("left_leg_0_3");
		this.left_leg_0_4 = this.left_leg_0_3.getChild("left_leg_0_4");
		this.right_leg_0 = this.ALL.getChild("right_leg_0");
		this.right_leg_0_2 = this.right_leg_0.getChild("right_leg_0_2");
		this.right_leg_0_3 = this.right_leg_0_2.getChild("right_leg_0_3");
		this.right_leg_0_4 = this.right_leg_0_3.getChild("right_leg_0_4");
		this.left_leg_1 = this.ALL.getChild("left_leg_1");
		this.left_leg_1_2 = this.left_leg_1.getChild("left_leg_1_2");
		this.left_leg_1_3 = this.left_leg_1_2.getChild("left_leg_1_3");
		this.left_leg_1_4 = this.left_leg_1_3.getChild("left_leg_1_4");
		this.right_leg_1 = this.ALL.getChild("right_leg_1");
		this.right_leg_1_2 = this.right_leg_1.getChild("right_leg_1_2");
		this.right_leg_1_3 = this.right_leg_1_2.getChild("right_leg_1_3");
		this.right_leg_1_4 = this.right_leg_1_3.getChild("right_leg_1_4");
		this.left_leg_2 = this.ALL.getChild("left_leg_2");
		this.left_leg_2_2 = this.left_leg_2.getChild("left_leg_2_2");
		this.left_leg_2_3 = this.left_leg_2_2.getChild("left_leg_2_3");
		this.left_leg_2_4 = this.left_leg_2_3.getChild("left_leg_2_4");
		this.right_leg_2 = this.ALL.getChild("right_leg_2");
		this.right_leg_2_2 = this.right_leg_2.getChild("right_leg_2_2");
		this.right_leg_2_3 = this.right_leg_2_2.getChild("right_leg_2_3");
		this.right_leg_2_4 = this.right_leg_2_3.getChild("right_leg_2_4");
		this.left_leg_3 = this.ALL.getChild("left_leg_3");
		this.left_leg_3_2 = this.left_leg_3.getChild("left_leg_3_2");
		this.left_leg_3_3 = this.left_leg_3_2.getChild("left_leg_3_3");
		this.left_leg_3_4 = this.left_leg_3_3.getChild("left_leg_3_4");
		this.right_leg_3 = this.ALL.getChild("right_leg_3");
		this.right_leg_3_2 = this.right_leg_3.getChild("right_leg_3_2");
		this.right_leg_3_3 = this.right_leg_3_2.getChild("right_leg_3_3");
		this.right_leg_3_4 = this.right_leg_3_3.getChild("right_leg_3_4");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, -6.0F, 0.0F));

		PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(230, 0).addBox(-17.0F, -6.0F, -26.0F, 34.0F, 18.0F, 34.0F, new CubeDeformation(0.0F))
		.texOffs(368, 146).addBox(-13.0F, -9.0F, -23.0F, 26.0F, 3.0F, 27.0F, new CubeDeformation(0.0F))
		.texOffs(498, 136).addBox(8.0F, -17.0F, -18.5F, 5.0F, 8.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(0, 375).addBox(10.5F, -17.0F, -21.0F, 0.0F, 8.0F, 5.0F, new CubeDeformation(0.01F))
		.texOffs(498, 136).mirror().addBox(-13.0F, -17.0F, -18.5F, 5.0F, 8.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(0, 375).mirror().addBox(-10.5F, -17.0F, -21.0F, 0.0F, 8.0F, 5.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(498, 123).addBox(8.5F, -20.0F, -10.5F, 6.0F, 11.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(350, 144).addBox(11.5F, -20.0F, -13.5F, 0.0F, 11.0F, 6.0F, new CubeDeformation(0.01F))
		.texOffs(498, 123).mirror().addBox(-14.5F, -20.0F, -10.5F, 6.0F, 11.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(350, 144).mirror().addBox(-11.5F, -20.0F, -13.5F, 0.0F, 11.0F, 6.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(0, 408).addBox(8.0F, -18.0F, -2.5F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(336, 403).addBox(10.5F, -18.0F, -5.0F, 0.0F, 9.0F, 5.0F, new CubeDeformation(0.01F))
		.texOffs(0, 408).mirror().addBox(-13.0F, -18.0F, -2.5F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(336, 403).mirror().addBox(-10.5F, -18.0F, -5.0F, 0.0F, 9.0F, 5.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(496, 60).addBox(-3.0F, -21.0F, 1.5F, 6.0F, 12.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(498, 103).addBox(0.0F, -21.0F, -1.5F, 0.0F, 12.0F, 6.0F, new CubeDeformation(0.01F))
		.texOffs(226, 150).addBox(-21.0F, 1.0F, -28.0F, 42.0F, 0.0F, 38.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -10.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(368, 0).addBox(-15.0F, -10.0F, -13.0F, 30.0F, 14.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(0, 368).addBox(10.0F, -20.0F, -5.5F, 5.0F, 10.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(498, 386).addBox(12.5F, -20.0F, -8.0F, 0.0F, 10.0F, 5.0F, new CubeDeformation(0.01F))
		.texOffs(0, 368).mirror().addBox(-15.0F, -20.0F, -5.5F, 5.0F, 10.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(498, 386).mirror().addBox(-12.5F, -20.0F, -8.0F, 0.0F, 10.0F, 5.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(504, 0).addBox(5.0F, -17.0F, -2.5F, 4.0F, 7.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(504, 5).addBox(7.0F, -17.0F, -4.5F, 0.0F, 7.0F, 4.0F, new CubeDeformation(0.01F))
		.texOffs(504, 0).mirror().addBox(-9.0F, -17.0F, -2.5F, 4.0F, 7.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(504, 5).mirror().addBox(-7.0F, -17.0F, -4.5F, 0.0F, 7.0F, 4.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(240, 422).addBox(2.0F, -9.0F, -14.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(240, 422).mirror().addBox(-8.0F, -9.0F, -14.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(480, 21).addBox(10.0F, -9.0F, -13.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(480, 21).mirror().addBox(-13.0F, -9.0F, -13.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(235, 435).mirror().addBox(-10.0F, -11.0F, -11.5F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(235, 435).addBox(4.0F, -11.0F, -11.5F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(0, 142).addBox(-10.0F, 9.0F, -11.0F, 20.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -26.0F));

		PartDefinition left_eyeBall = head.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(112, 104).addBox(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)), PartPose.offset(5.0F, -8.5F, -14.0F));

		PartDefinition right_eyeBall = head.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(112, 104).mirror().addBox(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-5.0F, -8.5F, -14.0F));

		PartDefinition mouth_Up = head.addOrReplaceChild("mouth_Up", CubeListBuilder.create().texOffs(420, 55).addBox(-12.0F, 0.0F, -13.0F, 24.0F, 5.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(256, 422).addBox(-11.0F, 5.0F, -13.0F, 22.0F, 6.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(456, 10).addBox(11.5F, 5.0F, -12.5F, 0.0F, 6.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(456, 10).mirror().addBox(-11.5F, 5.0F, -12.5F, 0.0F, 6.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 4.0F, -2.0F));

		PartDefinition mouth_Down = head.addOrReplaceChild("mouth_Down", CubeListBuilder.create().texOffs(420, 75).addBox(-11.0F, 0.0F, -12.0F, 22.0F, 6.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(176, 430).addBox(-10.0F, -5.0F, -11.5F, 20.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(478, 268).addBox(10.5F, -5.0F, -11.0F, 0.0F, 5.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(478, 268).mirror().addBox(-10.5F, -5.0F, -11.0F, 0.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 9.0F, -2.0F));

		PartDefinition left_chelicerae = head.addOrReplaceChild("left_chelicerae", CubeListBuilder.create().texOffs(60, 142).addBox(-4.5F, 0.0F, -7.0F, 9.0F, 17.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(7.5F, -2.0F, -13.0F));

		PartDefinition left_fang = left_chelicerae.addOrReplaceChild("left_fang", CubeListBuilder.create().texOffs(490, 75).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -4.0F, -0.1745F, 0.0F, 0.1396F));

		PartDefinition left_fang_2 = left_fang.addOrReplaceChild("left_fang_2", CubeListBuilder.create().texOffs(496, 46).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.2618F, 0.0F, 0.4538F));

		PartDefinition right_chelicerae = head.addOrReplaceChild("right_chelicerae", CubeListBuilder.create().texOffs(60, 142).mirror().addBox(-4.5F, 0.0F, -7.0F, 9.0F, 17.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-7.5F, -2.0F, -13.0F));

		PartDefinition right_fang = right_chelicerae.addOrReplaceChild("right_fang", CubeListBuilder.create().texOffs(490, 75).mirror().addBox(-2.5F, -1.0F, -2.5F, 5.0F, 11.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 16.0F, -4.0F, -0.1745F, 0.0F, -0.1396F));

		PartDefinition right_fang_2 = right_fang.addOrReplaceChild("right_fang_2", CubeListBuilder.create().texOffs(496, 46).mirror().addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.2618F, 0.0F, -0.4538F));

		PartDefinition left_pedipalp = head.addOrReplaceChild("left_pedipalp", CubeListBuilder.create().texOffs(0, 159).addBox(-3.0F, -2.5F, -2.5F, 15.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(16.0F, 3.0F, -12.0F, -0.5692F, 1.1952F, -0.6025F));

		PartDefinition left_pedipalp_2 = left_pedipalp.addOrReplaceChild("left_pedipalp_2", CubeListBuilder.create().texOffs(176, 420).addBox(-2.0F, -2.0F, -2.0F, 15.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.2915F));

		PartDefinition right_pedipalp = head.addOrReplaceChild("right_pedipalp", CubeListBuilder.create().texOffs(0, 159).mirror().addBox(-12.0F, -2.5F, -2.5F, 15.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-16.0F, 3.0F, -12.0F, -0.5692F, -1.1952F, 0.6025F));

		PartDefinition right_pedipalp_2 = right_pedipalp.addOrReplaceChild("right_pedipalp_2", CubeListBuilder.create().texOffs(176, 420).mirror().addBox(-13.0F, -2.0F, -2.0F, 15.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.2915F));

		PartDefinition abdomen = body.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(456, 0).addBox(-7.0F, -4.0F, -4.0F, 14.0F, 10.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(0, 104).addBox(-22.0F, -20.0F, -3.0F, 44.0F, 30.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-27.0F, -28.0F, 3.0F, 54.0F, 42.0F, 60.0F, new CubeDeformation(0.0F))
		.texOffs(230, 54).addBox(-23.0F, -33.0F, 9.0F, 46.0F, 5.0F, 48.0F, new CubeDeformation(0.0F))
		.texOffs(368, 109).addBox(-16.0F, -36.0F, 17.0F, 32.0F, 3.0F, 32.0F, new CubeDeformation(0.0F))
		.texOffs(102, 109).addBox(-20.0F, 14.0F, 13.0F, 40.0F, 3.0F, 40.0F, new CubeDeformation(0.0F))
		.texOffs(264, 109).addBox(-22.0F, -23.0F, 63.0F, 44.0F, 32.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(420, 29).addBox(-15.0F, -17.0F, 70.0F, 30.0F, 20.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(348, 408).addBox(17.0F, -37.0F, 6.5F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(360, 403).addBox(19.5F, -37.0F, 4.0F, 0.0F, 9.0F, 5.0F, new CubeDeformation(0.01F))
		.texOffs(348, 408).mirror().addBox(-22.0F, -37.0F, 6.5F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(360, 403).mirror().addBox(-19.5F, -37.0F, 4.0F, 0.0F, 9.0F, 5.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(372, 408).addBox(22.0F, -26.0F, 4.0F, 5.0F, 8.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(384, 403).addBox(24.5F, -26.0F, 1.5F, 0.0F, 8.0F, 5.0F, new CubeDeformation(0.01F))
		.texOffs(372, 408).mirror().addBox(-27.0F, -26.0F, 4.0F, 5.0F, 8.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(384, 403).mirror().addBox(-24.5F, -26.0F, 1.5F, 0.0F, 8.0F, 5.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(216, 420).addBox(21.5F, -41.0F, 22.5F, 5.0F, 8.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(228, 415).addBox(24.0F, -41.0F, 20.0F, 0.0F, 8.0F, 5.0F, new CubeDeformation(0.01F))
		.texOffs(216, 420).mirror().addBox(-26.5F, -41.0F, 22.5F, 5.0F, 8.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(228, 415).mirror().addBox(-24.0F, -41.0F, 20.0F, 0.0F, 8.0F, 5.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(42, 159).addBox(-3.0F, -43.0F, 10.5F, 6.0F, 10.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(350, 157).addBox(0.0F, -43.0F, 7.5F, 0.0F, 10.0F, 6.0F, new CubeDeformation(0.01F))
		.texOffs(490, 330).addBox(1.0F, 3.0F, 69.0F, 4.0F, 4.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(490, 330).mirror().addBox(-5.0F, 3.0F, 69.0F, 4.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 171).addBox(-27.0F, -28.0F, 3.0F, 54.0F, 42.0F, 60.0F, new CubeDeformation(0.3F))
		.texOffs(230, 190).addBox(-23.0F, -33.0F, 9.0F, 46.0F, 5.0F, 48.0F, new CubeDeformation(0.3F))
		.texOffs(230, 245).addBox(-16.0F, -36.0F, 17.0F, 32.0F, 3.0F, 32.0F, new CubeDeformation(0.3F))
		.texOffs(490, 12).addBox(0.0F, 7.0F, 71.0F, 0.0F, 23.0F, 9.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 9.0F));

		PartDefinition eggs = abdomen.addOrReplaceChild("eggs", CubeListBuilder.create().texOffs(460, 285).addBox(5.75F, -11.0F, -25.25F, 11.0F, 10.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(368, 29).addBox(-7.25F, -14.5F, -25.25F, 12.0F, 11.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(200, 349).addBox(-19.75F, -9.0F, -20.75F, 10.0F, 9.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(58, 275).addBox(-2.25F, -15.5F, -12.25F, 13.0F, 12.0F, 13.0F, new CubeDeformation(0.0F))
		.texOffs(368, 29).addBox(-15.25F, -14.0F, -9.75F, 12.0F, 11.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(244, 372).addBox(-23.75F, -5.5F, -3.75F, 9.0F, 8.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(368, 29).addBox(5.75F, -14.0F, 3.25F, 12.0F, 11.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(460, 285).addBox(-8.25F, -13.5F, 3.25F, 11.0F, 10.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(460, 285).addBox(-19.75F, -11.0F, 5.75F, 11.0F, 10.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(244, 372).addBox(14.75F, -8.5F, 10.75F, 9.0F, 8.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(368, 29).addBox(-2.25F, -7.0F, 13.75F, 12.0F, 11.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(200, 349).addBox(-14.25F, -5.5F, 17.25F, 10.0F, 9.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(166, 300).addBox(5.75F, -11.0F, -25.25F, 11.0F, 10.0F, 11.0F, new CubeDeformation(0.3F))
		.texOffs(166, 275).addBox(-7.25F, -14.5F, -25.25F, 12.0F, 11.0F, 12.0F, new CubeDeformation(0.3F))
		.texOffs(418, 351).addBox(-19.75F, -9.0F, -20.75F, 10.0F, 9.0F, 10.0F, new CubeDeformation(0.3F))
		.texOffs(112, 275).addBox(-2.25F, -15.5F, -12.25F, 13.0F, 12.0F, 13.0F, new CubeDeformation(0.3F))
		.texOffs(166, 275).addBox(-15.25F, -14.0F, -9.75F, 12.0F, 11.0F, 12.0F, new CubeDeformation(0.3F))
		.texOffs(282, 372).addBox(-23.75F, -5.5F, -3.75F, 9.0F, 8.0F, 9.0F, new CubeDeformation(0.3F))
		.texOffs(166, 275).addBox(5.75F, -14.0F, 3.25F, 12.0F, 11.0F, 12.0F, new CubeDeformation(0.3F))
		.texOffs(166, 300).addBox(-8.25F, -13.5F, 3.25F, 11.0F, 10.0F, 11.0F, new CubeDeformation(0.3F))
		.texOffs(166, 300).addBox(-19.75F, -11.0F, 5.75F, 11.0F, 10.0F, 11.0F, new CubeDeformation(0.3F))
		.texOffs(282, 372).addBox(14.75F, -8.5F, 10.75F, 9.0F, 8.0F, 9.0F, new CubeDeformation(0.3F))
		.texOffs(166, 275).addBox(-2.25F, -7.0F, 13.75F, 12.0F, 11.0F, 12.0F, new CubeDeformation(0.3F))
		.texOffs(418, 351).addBox(-14.25F, -5.5F, 17.25F, 10.0F, 9.0F, 10.0F, new CubeDeformation(0.3F)), PartPose.offset(0.0F, -32.0F, 35.0F));

		PartDefinition stinger = abdomen.addOrReplaceChild("stinger", CubeListBuilder.create().texOffs(420, 223).addBox(0.0F, -7.0F, -1.0F, 0.0F, 32.0F, 28.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -7.0F, 73.0F));

		PartDefinition cocoon_0 = abdomen.addOrReplaceChild("cocoon_0", CubeListBuilder.create().texOffs(350, 178).addBox(-2.75F, -6.0F, -8.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(372, 178).addBox(-2.75F, -6.0F, -8.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.5F))
		.texOffs(198, 154).addBox(-3.75F, -7.0F, -4.0F, 8.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(230, 177).addBox(-3.75F, -7.0F, -4.0F, 8.0F, 7.0F, 4.0F, new CubeDeformation(0.5F))
		.texOffs(0, 308).addBox(-3.75F, -7.0F, 0.0F, 8.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(26, 308).addBox(-3.75F, -7.0F, 0.0F, 8.0F, 7.0F, 4.0F, new CubeDeformation(0.5F))
		.texOffs(394, 178).addBox(-3.0F, -6.0F, 4.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(288, 391).addBox(-3.0F, -6.0F, 4.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.offset(24.75F, -27.5F, 22.25F));

		PartDefinition cocoon_1 = abdomen.addOrReplaceChild("cocoon_1", CubeListBuilder.create().texOffs(486, 405).addBox(-3.0F, -6.0F, -8.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(94, 408).addBox(-3.0F, -6.0F, -8.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.5F))
		.texOffs(384, 352).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(408, 372).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 7.0F, 4.0F, new CubeDeformation(0.5F))
		.texOffs(434, 372).addBox(-3.5F, -7.0F, 0.0F, 8.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(262, 391).addBox(-3.5F, -7.0F, 0.0F, 8.0F, 7.0F, 4.0F, new CubeDeformation(0.5F))
		.texOffs(116, 408).addBox(-3.0F, -6.0F, 4.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(138, 408).addBox(-3.0F, -6.0F, 4.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.offset(-24.75F, -27.5F, 42.25F));

		PartDefinition left_leg_0 = ALL.addOrReplaceChild("left_leg_0", CubeListBuilder.create().texOffs(316, 308).addBox(-6.0F, -5.0F, -5.0F, 40.0F, 10.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(300, 282).addBox(-6.0F, -12.0F, 0.0F, 40.0F, 21.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(162, 327).addBox(-6.0F, 0.0F, -10.0F, 40.0F, 0.0F, 20.0F, new CubeDeformation(0.01F))
		.texOffs(420, 215).addBox(10.0F, 0.0F, 0.5F, 31.0F, 34.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(14.0F, 2.0F, -32.0F, -0.8806F, 0.449F, -1.2267F));

		PartDefinition left_leg_0_2 = left_leg_0.addOrReplaceChild("left_leg_0_2", CubeListBuilder.create().texOffs(460, 351).addBox(-5.0F, -4.5F, -4.5F, 14.0F, 9.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(476, 146).addBox(-5.0F, -12.5F, 0.0F, 14.0F, 21.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(465, 215).addBox(-5.0F, 0.0F, -9.5F, 14.0F, 0.0F, 19.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(34.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8378F));

		PartDefinition left_leg_0_3 = left_leg_0_2.addOrReplaceChild("left_leg_0_3", CubeListBuilder.create().texOffs(0, 390).addBox(-4.0F, -4.0F, -4.0F, 34.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(0, 347).addBox(-4.0F, -11.0F, 0.0F, 34.0F, 19.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(296, 352).addBox(-4.0F, 0.0F, -9.0F, 34.0F, 0.0F, 18.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8378F));

		PartDefinition left_leg_0_4 = left_leg_0_3.addOrReplaceChild("left_leg_0_4", CubeListBuilder.create().texOffs(420, 95).addBox(-3.0F, -3.0F, -3.0F, 40.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(94, 420).addBox(-3.0F, -6.0F, 0.0F, 40.0F, 11.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(0, 408).addBox(-3.0F, 0.0F, -6.0F, 40.0F, 0.0F, 12.0F, new CubeDeformation(0.01F))
		.texOffs(490, 343).addBox(37.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(30.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5934F));

		PartDefinition right_leg_0 = ALL.addOrReplaceChild("right_leg_0", CubeListBuilder.create().texOffs(316, 308).mirror().addBox(-34.0F, -5.0F, -5.0F, 40.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(300, 282).mirror().addBox(-34.0F, -12.0F, 0.0F, 40.0F, 21.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(162, 327).mirror().addBox(-34.0F, 0.0F, -10.0F, 40.0F, 0.0F, 20.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(420, 215).mirror().addBox(-41.0F, 0.0F, 0.5F, 31.0F, 34.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-14.0F, 2.0F, -32.0F, -0.8806F, -0.449F, 1.2267F));

		PartDefinition right_leg_0_2 = right_leg_0.addOrReplaceChild("right_leg_0_2", CubeListBuilder.create().texOffs(460, 351).mirror().addBox(-9.0F, -4.5F, -4.5F, 14.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(476, 146).mirror().addBox(-9.0F, -12.5F, 0.0F, 14.0F, 21.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(465, 215).mirror().addBox(-9.0F, 0.0F, -9.5F, 14.0F, 0.0F, 19.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-34.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8378F));

		PartDefinition right_leg_0_3 = right_leg_0_2.addOrReplaceChild("right_leg_0_3", CubeListBuilder.create().texOffs(0, 390).mirror().addBox(-30.0F, -4.0F, -4.0F, 34.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 347).mirror().addBox(-30.0F, -11.0F, 0.0F, 34.0F, 19.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(296, 352).mirror().addBox(-30.0F, 0.0F, -9.0F, 34.0F, 0.0F, 18.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8378F));

		PartDefinition right_leg_0_4 = right_leg_0_3.addOrReplaceChild("right_leg_0_4", CubeListBuilder.create().texOffs(420, 95).mirror().addBox(-37.0F, -3.0F, -3.0F, 40.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(94, 420).mirror().addBox(-37.0F, -6.0F, 0.0F, 40.0F, 11.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(0, 408).mirror().addBox(-37.0F, 0.0F, -6.0F, 40.0F, 0.0F, 12.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(490, 343).mirror().addBox(-41.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-30.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5934F));

		PartDefinition left_leg_1 = ALL.addOrReplaceChild("left_leg_1", CubeListBuilder.create().texOffs(0, 325).addBox(-6.0F, -5.0F, -5.0F, 38.0F, 10.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(382, 285).addBox(-6.0F, -12.0F, 0.0F, 38.0F, 21.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(244, 330).addBox(-6.0F, 0.0F, -10.0F, 38.0F, 0.0F, 20.0F, new CubeDeformation(0.01F))
		.texOffs(360, 245).addBox(9.0F, 0.0F, 0.5F, 29.0F, 32.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(14.0F, 2.0F, -25.0F, -0.3109F, 0.1613F, -1.1074F));

		PartDefinition left_leg_1_2 = left_leg_1.addOrReplaceChild("left_leg_1_2", CubeListBuilder.create().texOffs(148, 370).addBox(-5.0F, -4.5F, -4.5F, 14.0F, 9.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(230, 154).addBox(-5.0F, -12.5F, 0.0F, 14.0F, 21.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(465, 236).addBox(-5.0F, 0.0F, -9.5F, 14.0F, 0.0F, 19.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(32.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8727F));

		PartDefinition left_leg_1_3 = left_leg_1_2.addOrReplaceChild("left_leg_1_3", CubeListBuilder.create().texOffs(86, 390).addBox(-4.0F, -4.0F, -4.0F, 32.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(70, 347).addBox(-4.0F, -11.0F, 0.0F, 32.0F, 19.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(0, 368).addBox(-4.0F, 0.0F, -9.0F, 32.0F, 0.0F, 18.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8203F));

		PartDefinition left_leg_1_4 = left_leg_1_3.addOrReplaceChild("left_leg_1_4", CubeListBuilder.create().texOffs(100, 154).addBox(-3.0F, -3.0F, -3.0F, 42.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(336, 419).addBox(-3.0F, -6.0F, 0.0F, 42.0F, 11.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(388, 405).addBox(-3.0F, 0.0F, -6.0F, 42.0F, 0.0F, 12.0F, new CubeDeformation(0.01F))
		.texOffs(490, 343).addBox(39.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(28.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6807F));

		PartDefinition right_leg_1 = ALL.addOrReplaceChild("right_leg_1", CubeListBuilder.create().texOffs(0, 325).mirror().addBox(-32.0F, -5.0F, -5.0F, 38.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(382, 285).mirror().addBox(-32.0F, -12.0F, 0.0F, 38.0F, 21.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(244, 330).mirror().addBox(-32.0F, 0.0F, -10.0F, 38.0F, 0.0F, 20.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(360, 245).mirror().addBox(-38.0F, 0.0F, 0.5F, 29.0F, 32.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-14.0F, 2.0F, -25.0F, -0.3109F, -0.1613F, 1.1074F));

		PartDefinition right_leg_1_2 = right_leg_1.addOrReplaceChild("right_leg_1_2", CubeListBuilder.create().texOffs(148, 370).mirror().addBox(-9.0F, -4.5F, -4.5F, 14.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(230, 154).mirror().addBox(-9.0F, -12.5F, 0.0F, 14.0F, 21.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(465, 236).mirror().addBox(-9.0F, 0.0F, -9.5F, 14.0F, 0.0F, 19.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-32.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8727F));

		PartDefinition right_leg_1_3 = right_leg_1_2.addOrReplaceChild("right_leg_1_3", CubeListBuilder.create().texOffs(86, 390).mirror().addBox(-28.0F, -4.0F, -4.0F, 32.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(70, 347).mirror().addBox(-28.0F, -11.0F, 0.0F, 32.0F, 19.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(0, 368).mirror().addBox(-28.0F, 0.0F, -9.0F, 32.0F, 0.0F, 18.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8203F));

		PartDefinition right_leg_1_4 = right_leg_1_3.addOrReplaceChild("right_leg_1_4", CubeListBuilder.create().texOffs(100, 154).mirror().addBox(-39.0F, -3.0F, -3.0F, 42.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(336, 419).mirror().addBox(-39.0F, -6.0F, 0.0F, 42.0F, 11.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(388, 405).mirror().addBox(-39.0F, 0.0F, -6.0F, 42.0F, 0.0F, 12.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(490, 343).mirror().addBox(-43.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-28.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6807F));

		PartDefinition left_leg_2 = ALL.addOrReplaceChild("left_leg_2", CubeListBuilder.create().texOffs(418, 308).addBox(-6.0F, -5.0F, -5.0F, 37.0F, 10.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(58, 302).addBox(-6.0F, -12.0F, 0.0F, 37.0F, 21.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(322, 330).addBox(-6.0F, 0.0F, -10.0F, 37.0F, 0.0F, 20.0F, new CubeDeformation(0.01F))
		.texOffs(0, 275).addBox(9.0F, 0.0F, 0.5F, 28.0F, 31.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(14.0F, 2.0F, -18.0F, 0.2794F, -0.1456F, -1.1026F));

		PartDefinition left_leg_2_2 = left_leg_2.addOrReplaceChild("left_leg_2_2", CubeListBuilder.create().texOffs(460, 371).addBox(-5.0F, -4.5F, -4.5F, 14.0F, 9.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(484, 169).addBox(-5.0F, -12.5F, 0.0F, 14.0F, 21.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(459, 257).addBox(-5.0F, 0.0F, -9.5F, 14.0F, 0.0F, 19.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(31.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8727F));

		PartDefinition left_leg_2_3 = left_leg_2_2.addOrReplaceChild("left_leg_2_3", CubeListBuilder.create().texOffs(320, 390).addBox(-4.0F, -4.0F, -4.0F, 31.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(136, 349).addBox(-4.0F, -11.0F, 0.0F, 31.0F, 19.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(66, 370).addBox(-4.0F, 0.0F, -9.0F, 31.0F, 0.0F, 18.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8203F));

		PartDefinition left_leg_2_4 = left_leg_2_3.addOrReplaceChild("left_leg_2_4", CubeListBuilder.create().texOffs(400, 391).addBox(-3.0F, -3.0F, -3.0F, 42.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(422, 419).addBox(-3.0F, -6.0F, 0.0F, 42.0F, 11.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(156, 406).addBox(-3.0F, 0.0F, -6.0F, 42.0F, 0.0F, 12.0F, new CubeDeformation(0.01F))
		.texOffs(490, 343).addBox(39.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(27.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6807F));

		PartDefinition right_leg_2 = ALL.addOrReplaceChild("right_leg_2", CubeListBuilder.create().texOffs(418, 308).mirror().addBox(-31.0F, -5.0F, -5.0F, 37.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(58, 302).mirror().addBox(-31.0F, -12.0F, 0.0F, 37.0F, 21.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(322, 330).mirror().addBox(-31.0F, 0.0F, -10.0F, 37.0F, 0.0F, 20.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(0, 275).mirror().addBox(-37.0F, 0.0F, 0.5F, 28.0F, 31.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-14.0F, 2.0F, -18.0F, 0.2794F, 0.1456F, 1.1026F));

		PartDefinition right_leg_2_2 = right_leg_2.addOrReplaceChild("right_leg_2_2", CubeListBuilder.create().texOffs(460, 371).mirror().addBox(-9.0F, -4.5F, -4.5F, 14.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(484, 169).mirror().addBox(-9.0F, -12.5F, 0.0F, 14.0F, 21.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(459, 257).mirror().addBox(-9.0F, 0.0F, -9.5F, 14.0F, 0.0F, 19.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-31.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8727F));

		PartDefinition right_leg_2_3 = right_leg_2_2.addOrReplaceChild("right_leg_2_3", CubeListBuilder.create().texOffs(320, 390).mirror().addBox(-27.0F, -4.0F, -4.0F, 31.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(136, 349).mirror().addBox(-27.0F, -11.0F, 0.0F, 31.0F, 19.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(66, 370).mirror().addBox(-27.0F, 0.0F, -9.0F, 31.0F, 0.0F, 18.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8203F));

		PartDefinition right_leg_2_4 = right_leg_2_3.addOrReplaceChild("right_leg_2_4", CubeListBuilder.create().texOffs(400, 391).mirror().addBox(-39.0F, -3.0F, -3.0F, 42.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(422, 419).mirror().addBox(-39.0F, -6.0F, 0.0F, 42.0F, 11.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(156, 406).mirror().addBox(-39.0F, 0.0F, -6.0F, 42.0F, 0.0F, 12.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(490, 343).mirror().addBox(-43.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-27.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.6807F));

		PartDefinition left_leg_3 = ALL.addOrReplaceChild("left_leg_3", CubeListBuilder.create().texOffs(212, 305).addBox(-6.0F, -5.0F, -5.0F, 41.0F, 10.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(216, 282).addBox(-6.0F, -12.0F, 0.0F, 41.0F, 21.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(78, 325).addBox(-6.0F, 0.0F, -10.0F, 41.0F, 0.0F, 20.0F, new CubeDeformation(0.01F))
		.texOffs(420, 178).addBox(10.0F, 0.0F, 0.5F, 31.0F, 35.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(14.0F, 2.0F, -10.0F, 0.8263F, -0.4308F, -1.2035F));

		PartDefinition left_leg_3_2 = left_leg_3.addOrReplaceChild("left_leg_3_2", CubeListBuilder.create().texOffs(196, 372).addBox(-5.0F, -4.5F, -4.5F, 14.0F, 9.0F, 9.0F, new CubeDeformation(0.0F))
		.texOffs(484, 192).addBox(-5.0F, -12.5F, 0.0F, 14.0F, 21.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(115, 302).addBox(-5.0F, 0.0F, -9.5F, 14.0F, 0.0F, 19.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(35.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8727F));

		PartDefinition left_leg_3_3 = left_leg_3_2.addOrReplaceChild("left_leg_3_3", CubeListBuilder.create().texOffs(320, 372).addBox(-4.0F, -4.0F, -4.0F, 35.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(418, 330).addBox(-4.0F, -11.0F, 0.0F, 35.0F, 19.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(224, 352).addBox(-4.0F, 0.0F, -9.0F, 35.0F, 0.0F, 18.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8029F));

		PartDefinition left_leg_3_4 = left_leg_3_3.addOrReplaceChild("left_leg_3_4", CubeListBuilder.create().texOffs(168, 392).addBox(-3.0F, -3.0F, -3.0F, 40.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(0, 422).addBox(-3.0F, -6.0F, 0.0F, 40.0F, 11.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(242, 408).addBox(-3.0F, 0.0F, -6.0F, 40.0F, 0.0F, 12.0F, new CubeDeformation(0.01F))
		.texOffs(490, 343).addBox(37.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(31.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5934F));

		PartDefinition right_leg_3 = ALL.addOrReplaceChild("right_leg_3", CubeListBuilder.create().texOffs(212, 305).mirror().addBox(-35.0F, -5.0F, -5.0F, 41.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(216, 282).mirror().addBox(-35.0F, -12.0F, 0.0F, 41.0F, 21.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(78, 325).mirror().addBox(-35.0F, 0.0F, -10.0F, 41.0F, 0.0F, 20.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(420, 178).mirror().addBox(-41.0F, 0.0F, 0.5F, 31.0F, 35.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-14.0F, 2.0F, -10.0F, 0.8263F, 0.4308F, 1.2035F));

		PartDefinition right_leg_3_2 = right_leg_3.addOrReplaceChild("right_leg_3_2", CubeListBuilder.create().texOffs(196, 372).mirror().addBox(-9.0F, -4.5F, -4.5F, 14.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(484, 192).mirror().addBox(-9.0F, -12.5F, 0.0F, 14.0F, 21.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(115, 302).mirror().addBox(-9.0F, 0.0F, -9.5F, 14.0F, 0.0F, 19.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-35.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8727F));

		PartDefinition right_leg_3_3 = right_leg_3_2.addOrReplaceChild("right_leg_3_3", CubeListBuilder.create().texOffs(320, 372).mirror().addBox(-31.0F, -4.0F, -4.0F, 35.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(418, 330).mirror().addBox(-31.0F, -11.0F, 0.0F, 35.0F, 19.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(224, 352).mirror().addBox(-31.0F, 0.0F, -9.0F, 35.0F, 0.0F, 18.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8029F));

		PartDefinition right_leg_3_4 = right_leg_3_3.addOrReplaceChild("right_leg_3_4", CubeListBuilder.create().texOffs(168, 392).mirror().addBox(-37.0F, -3.0F, -3.0F, 40.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 422).mirror().addBox(-37.0F, -6.0F, 0.0F, 40.0F, 11.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(242, 408).mirror().addBox(-37.0F, 0.0F, -6.0F, 40.0F, 0.0F, 12.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(490, 343).mirror().addBox(-41.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-31.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5934F));

		return LayerDefinition.create(meshdefinition, 512, 512);
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		float remaining = 1f;
		if (entity.deathAnimationState.isStarted()) {
			remaining -= play(entity.deathAnimationState, MorvethAnimations.DEATH, ageInTicks, remaining, true, false);
		}
		if (entity.spawnAnimationState.isStarted()) {
			remaining -= play(entity.spawnAnimationState, MorvethAnimations.SPAWN, ageInTicks, remaining, false, true);
		}
		remaining -= play(entity.hurtAnimationState, MorvethAnimations.HURT, ageInTicks, remaining, true, true);
		remaining -= play(entity.twitchAnimationState, MorvethAnimations.MISC_IDLE_TWITCH, ageInTicks, remaining, true, true);
		remaining -= play(entity.tasteAirAnimationState, MorvethAnimations.MISC_TASTE_AIR, ageInTicks, remaining, true, true);
		remaining -= play(entity.groomAnimationState, MorvethAnimations.MISC_GROOM, ageInTicks, remaining, true, true);
		if (remaining <= 0.001f) return;
		float moving = Math.min(limbSwingAmount * WALK_WEIGHT_FACTOR, 1f) * remaining;
		float idle = remaining - moving;
		if (moving > 0.001f) KeyframeAnimations.animate(this, MorvethAnimations.WALK, (long) (limbSwing * 50f * WALK_ANIM_SPEED), moving, ANIM_VECTOR);
		if (idle > 0.001f) KeyframeAnimations.animate(this, MorvethAnimations.MISC_IDLE, (long) (ageInTicks * 50f), idle, ANIM_VECTOR);
		this.head.yRot += Mth.clamp(netHeadYaw, -35f, 35f) * Mth.DEG_TO_RAD * 0.4f * remaining;
		this.head.xRot += Mth.clamp(headPitch, -20f, 20f) * Mth.DEG_TO_RAD * 0.3f * remaining;
	}

	private float play(AnimationState state, AnimationDefinition definition, float ageInTicks, float available, boolean fadeIn, boolean fadeOut) {
		if (!state.isStarted() || available <= 0.001f) return 0f;
		state.updateTime(ageInTicks, 1f);
		float seconds = state.getAccumulatedTime() / 1000f;
		float length = definition.lengthInSeconds();
		if (fadeOut && seconds >= length) {
			state.stop();
			return 0f;
		}
		float weight = 1f;
		if (fadeIn) weight = Math.min(weight, seconds / FADE_SECONDS);
		if (fadeOut) weight = Math.min(weight, (length - seconds) / FADE_SECONDS);
		weight = Mth.clamp(weight, 0f, 1f) * available;
		if (weight <= 0.001f) return 0f;
		KeyframeAnimations.animate(this, definition, state.getAccumulatedTime(), weight, ANIM_VECTOR);
		return weight;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}

	@Override
	public ModelPart root() {
		return this.ALL2;
	}
}
