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
import net.tiew.operationWild.entity.bosses.MayaGuardianEntity;
import net.tiew.operationWild.entity.client.animation.MayaGuardianAnimations;
import org.joml.Vector3f;

public class MayaGuardianModel<T extends MayaGuardianEntity> extends HierarchicalModel<T> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "maya_guardian"), "main");

	private static final float WALK_ANIM_SPEED = 3.3f;
	private static final float RUN_ANIM_SPEED = 1.6f;
	private static final float WALK_WEIGHT_FACTOR = 3.0f;
	private static final float RUN_WEIGHT_FACTOR = 2.0f;
	private static final float FADE_SECONDS = 0.25f;
	private static final Vector3f ANIM_VECTOR = new Vector3f();

	private final ModelPart ALL2;
	private final ModelPart ALL;
	private final ModelPart body;
	private final ModelPart left_arm;
	private final ModelPart left_forearm;
	private final ModelPart left_hand;
	private final ModelPart left_bracer_vines;
	private final ModelPart left_bracer_drape;
	private final ModelPart left_vines;
	private final ModelPart right_arm;
	private final ModelPart right_forearm;
	private final ModelPart right_hand;
	private final ModelPart right_bracer_vines;
	private final ModelPart right_bracer_drape;
	private final ModelPart right_vines;
	private final ModelPart head;
	private final ModelPart mouth_Up;
	private final ModelPart left_crest_step;
	private final ModelPart right_crest_step;
	private final ModelPart left_earflare;
	private final ModelPart right_earflare;
	private final ModelPart left_eyeBall;
	private final ModelPart right_eyeBall;
	private final ModelPart feathers;
	private final ModelPart mouth_Down;
	private final ModelPart banner;
	private final ModelPart left_banner;
	private final ModelPart right_banner;
	private final ModelPart left_skirt;
	private final ModelPart right_skirt;
	private final ModelPart back_skirt;
	private final ModelPart back_temple;
	private final ModelPart left_leg;
	private final ModelPart right_leg;

	public MayaGuardianModel(ModelPart root) {
		this.ALL2 = root.getChild("ALL2");
		this.ALL = this.ALL2.getChild("ALL");
		this.body = this.ALL.getChild("body");
		this.left_arm = this.body.getChild("left_arm");
		this.left_forearm = this.left_arm.getChild("left_forearm");
		this.left_hand = this.left_forearm.getChild("left_hand");
		this.left_bracer_vines = this.left_forearm.getChild("left_bracer_vines");
		this.left_bracer_drape = this.left_forearm.getChild("left_bracer_drape");
		this.left_vines = this.left_arm.getChild("left_vines");
		this.right_arm = this.body.getChild("right_arm");
		this.right_forearm = this.right_arm.getChild("right_forearm");
		this.right_hand = this.right_forearm.getChild("right_hand");
		this.right_bracer_vines = this.right_forearm.getChild("right_bracer_vines");
		this.right_bracer_drape = this.right_forearm.getChild("right_bracer_drape");
		this.right_vines = this.right_arm.getChild("right_vines");
		this.head = this.body.getChild("head");
		this.mouth_Up = this.head.getChild("mouth_Up");
		this.left_crest_step = this.mouth_Up.getChild("left_crest_step");
		this.right_crest_step = this.mouth_Up.getChild("right_crest_step");
		this.left_earflare = this.mouth_Up.getChild("left_earflare");
		this.right_earflare = this.mouth_Up.getChild("right_earflare");
		this.left_eyeBall = this.mouth_Up.getChild("left_eyeBall");
		this.right_eyeBall = this.mouth_Up.getChild("right_eyeBall");
		this.feathers = this.mouth_Up.getChild("feathers");
		this.mouth_Down = this.head.getChild("mouth_Down");
		this.banner = this.body.getChild("banner");
		this.left_banner = this.body.getChild("left_banner");
		this.right_banner = this.body.getChild("right_banner");
		this.left_skirt = this.body.getChild("left_skirt");
		this.right_skirt = this.body.getChild("right_skirt");
		this.back_skirt = this.body.getChild("back_skirt");
		this.back_temple = this.body.getChild("back_temple");
		this.left_leg = this.ALL.getChild("left_leg");
		this.right_leg = this.ALL.getChild("right_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, -16.0F, 0.0F));

		PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(178, 92).addBox(-24.0F, -4.0F, -4.0F, 48.0F, 26.0F, 32.0F, new CubeDeformation(0.0F))
		.texOffs(234, 0).addBox(-32.0F, -48.0F, -36.0F, 64.0F, 48.0F, 42.0F, new CubeDeformation(0.0F))
		.texOffs(308, 236).addBox(-26.0F, -2.0F, -30.0F, 52.0F, 14.0F, 26.0F, new CubeDeformation(0.0F))
		.texOffs(134, 220).addBox(-30.0F, -56.0F, -34.0F, 60.0F, 10.0F, 26.0F, new CubeDeformation(0.0F))
		.texOffs(268, 378).addBox(-25.0F, 12.0F, -5.0F, 50.0F, 5.0F, 34.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, 0.0F));

		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(386, 170).addBox(-6.0F, -2.0F, -11.0F, 22.0F, 42.0F, 22.0F, new CubeDeformation(0.0F))
		.texOffs(0, 214).addBox(-10.0F, -12.0F, -17.0F, 32.0F, 14.0F, 34.0F, new CubeDeformation(0.0F))
		.texOffs(76, 291).addBox(6.0F, -21.0F, -7.0F, 12.0F, 9.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(102, 279).addBox(12.0F, -21.0F, -13.0F, 0.0F, 9.0F, 12.0F, new CubeDeformation(0.01F))
		.texOffs(318, 152).addBox(-7.0F, -19.0F, 9.0F, 10.0F, 7.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(318, 151).addBox(-2.0F, -19.0F, 4.0F, 0.0F, 7.0F, 10.0F, new CubeDeformation(0.01F))
		.texOffs(210, 309).addBox(-6.0F, -2.0F, -11.0F, 22.0F, 42.0F, 22.0F, new CubeDeformation(0.5F)), PartPose.offset(40.0F, -46.0F, -17.0F));

		PartDefinition left_forearm = left_arm.addOrReplaceChild("left_forearm", CubeListBuilder.create().texOffs(340, 92).addBox(-15.0F, -2.0F, -15.0F, 30.0F, 46.0F, 30.0F, new CubeDeformation(0.0F))
		.texOffs(0, 128).addBox(-16.0F, 8.0F, -16.0F, 32.0F, 24.0F, 32.0F, new CubeDeformation(0.0F))
		.texOffs(334, 300).addBox(-15.0F, -2.0F, -15.0F, 30.0F, 46.0F, 30.0F, new CubeDeformation(0.5F)), PartPose.offset(5.0F, 38.0F, 0.0F));

		PartDefinition left_hand = left_forearm.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(252, 170).addBox(-17.0F, 0.0F, -19.0F, 34.0F, 16.0F, 32.0F, new CubeDeformation(0.0F))
		.texOffs(462, 144).addBox(7.0F, 2.0F, -29.0F, 10.0F, 14.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(462, 116).addBox(-5.0F, 1.0F, -30.0F, 10.0F, 15.0F, 11.0F, new CubeDeformation(0.0F))
		.texOffs(466, 236).addBox(-17.0F, 2.0F, -29.0F, 10.0F, 14.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(130, 128).addBox(-24.0F, 6.0F, -17.0F, 7.0F, 10.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(76, 302).addBox(-17.0F, 0.0F, -19.0F, 34.0F, 16.0F, 32.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 42.0F, 0.0F));

		PartDefinition left_bracer_vines = left_forearm.addOrReplaceChild("left_bracer_vines", CubeListBuilder.create(), PartPose.offset(0.0F, 32.0F, 0.0F));

		PartDefinition left_bracer_drape = left_forearm.addOrReplaceChild("left_bracer_drape", CubeListBuilder.create(), PartPose.offset(16.0F, 32.0F, -3.0F));

		PartDefinition left_vines = left_arm.addOrReplaceChild("left_vines", CubeListBuilder.create(), PartPose.offset(6.0F, 2.0F, 0.0F));

		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(386, 170).mirror().addBox(-16.0F, -2.0F, -11.0F, 22.0F, 42.0F, 22.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 214).mirror().addBox(-22.0F, -12.0F, -17.0F, 32.0F, 14.0F, 34.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(76, 291).mirror().addBox(-18.0F, -21.0F, -7.0F, 12.0F, 9.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(102, 279).mirror().addBox(-12.0F, -21.0F, -13.0F, 0.0F, 9.0F, 12.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(318, 152).mirror().addBox(-3.0F, -19.0F, 9.0F, 10.0F, 7.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(318, 151).mirror().addBox(2.0F, -19.0F, 4.0F, 0.0F, 7.0F, 10.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(210, 309).mirror().addBox(-16.0F, -2.0F, -11.0F, 22.0F, 42.0F, 22.0F, new CubeDeformation(0.5F)).mirror(false), PartPose.offset(-40.0F, -46.0F, -17.0F));

		PartDefinition right_forearm = right_arm.addOrReplaceChild("right_forearm", CubeListBuilder.create().texOffs(340, 92).mirror().addBox(-15.0F, -2.0F, -15.0F, 30.0F, 46.0F, 30.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 128).mirror().addBox(-16.0F, 8.0F, -16.0F, 32.0F, 24.0F, 32.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(334, 300).mirror().addBox(-15.0F, -2.0F, -15.0F, 30.0F, 46.0F, 30.0F, new CubeDeformation(0.5F)).mirror(false), PartPose.offset(-5.0F, 38.0F, 0.0F));

		PartDefinition right_hand = right_forearm.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(252, 170).mirror().addBox(-17.0F, 0.0F, -19.0F, 34.0F, 16.0F, 32.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(462, 144).mirror().addBox(-17.0F, 2.0F, -29.0F, 10.0F, 14.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(462, 116).mirror().addBox(-5.0F, 1.0F, -30.0F, 10.0F, 15.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(466, 236).mirror().addBox(7.0F, 2.0F, -29.0F, 10.0F, 14.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(130, 128).mirror().addBox(17.0F, 6.0F, -17.0F, 7.0F, 10.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(76, 302).mirror().addBox(-17.0F, 0.0F, -19.0F, 34.0F, 16.0F, 32.0F, new CubeDeformation(0.5F)).mirror(false), PartPose.offset(0.0F, 42.0F, 0.0F));

		PartDefinition right_bracer_vines = right_forearm.addOrReplaceChild("right_bracer_vines", CubeListBuilder.create(), PartPose.offset(0.0F, 32.0F, 0.0F));

		PartDefinition right_bracer_drape = right_forearm.addOrReplaceChild("right_bracer_drape", CubeListBuilder.create(), PartPose.offset(-16.0F, 32.0F, -3.0F));

		PartDefinition right_vines = right_arm.addOrReplaceChild("right_vines", CubeListBuilder.create(), PartPose.offset(-6.0F, 2.0F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(130, 152).addBox(-17.0F, -14.0F, -18.0F, 34.0F, 34.0F, 26.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -40.0F, -34.0F));

		PartDefinition mouth_Up = head.addOrReplaceChild("mouth_Up", CubeListBuilder.create().texOffs(134, 258).addBox(-24.0F, -28.0F, -6.0F, 48.0F, 36.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(244, 258).addBox(-3.0F, -20.0F, -9.0F, 6.0F, 14.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(300, 309).addBox(-6.0F, -6.0F, -9.0F, 12.0F, 4.0F, 3.0F, new CubeDeformation(0.0F))
		.texOffs(0, 186).addBox(-26.0F, -34.0F, -8.0F, 52.0F, 8.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(76, 278).addBox(-9.0F, -40.0F, -5.0F, 18.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(476, 222).addBox(-6.0F, -48.0F, -4.0F, 12.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(212, 76).addBox(-3.0F, -56.0F, -3.0F, 6.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.0F, -18.0F));

		PartDefinition left_crest_step = mouth_Up.addOrReplaceChild("left_crest_step", CubeListBuilder.create().texOffs(104, 264).addBox(-3.0F, -5.0F, -3.0F, 8.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(16.0F, -34.0F, -3.0F));

		PartDefinition right_crest_step = mouth_Up.addOrReplaceChild("right_crest_step", CubeListBuilder.create().texOffs(104, 264).mirror().addBox(-5.0F, -5.0F, -3.0F, 8.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-16.0F, -34.0F, -3.0F));

		PartDefinition left_earflare = mouth_Up.addOrReplaceChild("left_earflare", CubeListBuilder.create().texOffs(448, 48).addBox(-3.0F, -16.0F, -3.0F, 7.0F, 30.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(27.0F, -4.0F, -2.0F));

		PartDefinition right_earflare = mouth_Up.addOrReplaceChild("right_earflare", CubeListBuilder.create().texOffs(448, 48).mirror().addBox(-4.0F, -16.0F, -3.0F, 7.0F, 30.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-27.0F, -4.0F, -2.0F));

		PartDefinition left_eyeBall = mouth_Up.addOrReplaceChild("left_eyeBall", CubeListBuilder.create().texOffs(0, 206).addBox(-5.0F, -1.0F, 0.0F, 10.0F, 2.0F, 0.0F, new CubeDeformation(0.025F)), PartPose.offset(12.0F, -23.0F, -6.0F));

		PartDefinition right_eyeBall = mouth_Up.addOrReplaceChild("right_eyeBall", CubeListBuilder.create().texOffs(0, 206).mirror().addBox(-5.0F, -1.0F, 0.0F, 10.0F, 2.0F, 0.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-12.0F, -23.0F, -6.0F));

		PartDefinition feathers = mouth_Up.addOrReplaceChild("feathers", CubeListBuilder.create().texOffs(0, 0).addBox(-58.0F, -44.0F, 3.0F, 116.0F, 74.0F, 0.0F, new CubeDeformation(0.01F))
		.texOffs(0, 76).addBox(-44.0F, -36.0F, -1.0F, 88.0F, 50.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -22.0F, 4.0F));

		PartDefinition mouth_Down = head.addOrReplaceChild("mouth_Down", CubeListBuilder.create().texOffs(334, 278).addBox(-19.0F, 0.0F, -7.0F, 38.0F, 14.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(264, 258).addBox(-5.0F, 14.0F, -6.0F, 10.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 10.0F, -17.0F));

		PartDefinition banner = body.addOrReplaceChild("banner", CubeListBuilder.create().texOffs(448, 0).addBox(-12.0F, 0.0F, -1.0F, 24.0F, 46.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -6.0F, -36.0F));

		PartDefinition left_banner = body.addOrReplaceChild("left_banner", CubeListBuilder.create().texOffs(476, 48).addBox(-5.0F, 0.0F, -0.5F, 11.0F, 34.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(19.0F, 0.0F, -36.0F));

		PartDefinition right_banner = body.addOrReplaceChild("right_banner", CubeListBuilder.create().texOffs(476, 48).mirror().addBox(-6.0F, 0.0F, -0.5F, 11.0F, 34.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-19.0F, 0.0F, -36.0F));

		PartDefinition left_skirt = body.addOrReplaceChild("left_skirt", CubeListBuilder.create().texOffs(462, 62).addBox(0.5F, 0.0F, -12.0F, 0.0F, 28.0F, 24.0F, new CubeDeformation(0.01F)), PartPose.offset(24.0F, 14.0F, 9.0F));

		PartDefinition right_skirt = body.addOrReplaceChild("right_skirt", CubeListBuilder.create().texOffs(462, 62).mirror().addBox(-0.5F, 0.0F, -12.0F, 0.0F, 28.0F, 24.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(-24.0F, 14.0F, 9.0F));

		PartDefinition back_skirt = body.addOrReplaceChild("back_skirt", CubeListBuilder.create().texOffs(438, 378).addBox(-15.0F, 0.0F, 0.5F, 30.0F, 30.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 14.0F, 28.0F));

		PartDefinition back_temple = body.addOrReplaceChild("back_temple", CubeListBuilder.create().texOffs(0, 356).addBox(-22.0F, -9.0F, -17.0F, 44.0F, 9.0F, 34.0F, new CubeDeformation(0.0F))
		.texOffs(158, 375).addBox(-16.0F, -15.0F, -11.0F, 32.0F, 7.0F, 22.0F, new CubeDeformation(0.0F))
		.texOffs(424, 278).addBox(-10.0F, -21.0F, -6.0F, 20.0F, 6.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(178, 76).addBox(-5.0F, -29.0F, -3.0F, 10.0F, 8.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(456, 298).addBox(-6.0F, -31.0F, -4.0F, 12.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -48.0F, -11.0F));

		PartDefinition left_leg = ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 264).addBox(-10.0F, 0.0F, -9.0F, 19.0F, 26.0F, 18.0F, new CubeDeformation(0.0F))
		.texOffs(244, 278).addBox(-11.0F, 25.0F, -12.0F, 22.0F, 7.0F, 22.0F, new CubeDeformation(0.0F))
		.texOffs(76, 264).addBox(4.0F, 26.0F, -18.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(466, 262).addBox(-4.0F, 26.0F, -19.0F, 7.0F, 6.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(490, 277).addBox(-11.0F, 27.0F, -17.0F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
		.texOffs(0, 310).addBox(-10.0F, 0.0F, -9.0F, 19.0F, 26.0F, 18.0F, new CubeDeformation(0.5F)), PartPose.offset(14.0F, 8.0F, 14.0F));

		PartDefinition right_leg = ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 264).mirror().addBox(-9.0F, 0.0F, -9.0F, 19.0F, 26.0F, 18.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(244, 278).mirror().addBox(-11.0F, 25.0F, -12.0F, 22.0F, 7.0F, 22.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(76, 264).mirror().addBox(-11.0F, 26.0F, -18.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(466, 262).mirror().addBox(-3.0F, 26.0F, -19.0F, 7.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(490, 277).mirror().addBox(5.0F, 27.0F, -17.0F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 310).mirror().addBox(-9.0F, 0.0F, -9.0F, 19.0F, 26.0F, 18.0F, new CubeDeformation(0.5F)).mirror(false), PartPose.offset(-14.0F, 8.0F, 14.0F));

		return LayerDefinition.create(meshdefinition, 512, 512);
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		float remaining = 1f;
		if (entity.deathAnimationState.isStarted()) {
			remaining -= play(entity.deathAnimationState, MayaGuardianAnimations.DEATH, ageInTicks, remaining, true, false);
		}
		if (entity.spawnAnimationState.isStarted()) {
			remaining -= play(entity.spawnAnimationState, MayaGuardianAnimations.SPAWN, ageInTicks, remaining, false, true);
		}
		remaining -= play(entity.hurtAnimationState, MayaGuardianAnimations.HURT, ageInTicks, remaining, true, true);
		if (remaining <= 0.001f) return;
		float partialTick = ageInTicks - entity.tickCount;
		float run = smoothStep(entity.runBlend(partialTick));
		float moving = Mth.lerp(run, Math.min(limbSwingAmount * WALK_WEIGHT_FACTOR, 1f), Math.min(limbSwingAmount * RUN_WEIGHT_FACTOR, 1f)) * remaining;
		float walkWeight = moving * (1f - run);
		float runWeight = moving * run;
		float idle = remaining - moving;
		if (walkWeight > 0.001f) KeyframeAnimations.animate(this, MayaGuardianAnimations.WALK, (long) (limbSwing * 50f * WALK_ANIM_SPEED), walkWeight, ANIM_VECTOR);
		if (runWeight > 0.001f) KeyframeAnimations.animate(this, MayaGuardianAnimations.RUN, (long) (limbSwing * 50f * RUN_ANIM_SPEED), runWeight, ANIM_VECTOR);
		if (idle > 0.001f) KeyframeAnimations.animate(this, MayaGuardianAnimations.MISC_IDLE, (long) (ageInTicks * 50f), idle, ANIM_VECTOR);
		this.head.yRot += Mth.clamp(netHeadYaw, -30f, 30f) * Mth.DEG_TO_RAD * 0.5f * remaining;
		this.head.xRot += Mth.clamp(headPitch, -20f, 20f) * Mth.DEG_TO_RAD * 0.4f * remaining;
	}

	private static float smoothStep(float x) {
		float t = Mth.clamp(x, 0f, 1f);
		return t * t * (3f - 2f * t);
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
