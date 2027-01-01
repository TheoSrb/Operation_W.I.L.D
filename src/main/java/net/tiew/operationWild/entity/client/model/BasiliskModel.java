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
import net.tiew.operationWild.entity.bosses.BasiliskEntity;
import net.tiew.operationWild.entity.client.animation.BasiliskAnimations;
import net.tiew.operationWild.entity.client.animation.BasiliskSceneAnimations;
import org.joml.Vector3f;

public class BasiliskModel<T extends BasiliskEntity> extends HierarchicalModel<T> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "basilisk"), "main");

	private static final float WALK_WEIGHT_FACTOR = 3.0f;
	private static final float WALK_ANIM_SPEED = 1.6f;
	private static final float FADE_SECONDS = 0.3f;
	private static final Vector3f ANIM_VECTOR = new Vector3f();

	private final ModelPart ALL2;
	private final ModelPart head;

	public BasiliskModel(ModelPart root) {
		this.ALL2 = root.getChild("ALL2");
		this.head = this.ALL2.getChild("ALL").getChild("body").getChild("neck").getChild("neck2").getChild("neck3").getChild("head");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, 13.0F, 0.0F));
		PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-10.0F, -5.0F, -12.0F, 20.0F, 16.0F, 24.0F, new CubeDeformation(0.0F))
				.texOffs(0, 79).addBox(-7.0F, -7.0F, -12.0F, 14.0F, 2.0F, 24.0F, new CubeDeformation(0.0F))
				.texOffs(210, 79).addBox(0.0F, -13.0F, -8.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-10.0F, -8.0F, -20.0F, 20.0F, 16.0F, 24.0F, new CubeDeformation(-0.04F))
				.texOffs(0, 79).addBox(-7.0F, -10.0F, -20.0F, 14.0F, 2.0F, 24.0F, new CubeDeformation(-0.04F))
				.texOffs(210, 79).addBox(0.0F, -16.0F, -16.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 3.0F, -8.0F));
		PartDefinition neck2 = neck.addOrReplaceChild("neck2", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-10.0F, -8.0F, -20.0F, 20.0F, 16.0F, 24.0F, new CubeDeformation(-0.08F))
				.texOffs(0, 79).addBox(-7.0F, -10.0F, -20.0F, 14.0F, 2.0F, 24.0F, new CubeDeformation(-0.08F))
				.texOffs(210, 79).addBox(0.0F, -16.0F, -16.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -16.0F));
		PartDefinition neck3 = neck2.addOrReplaceChild("neck3", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-10.0F, -8.0F, -20.0F, 20.0F, 16.0F, 24.0F, new CubeDeformation(-0.12F))
				.texOffs(0, 79).addBox(-7.0F, -10.0F, -20.0F, 14.0F, 2.0F, 24.0F, new CubeDeformation(-0.12F))
				.texOffs(210, 79).addBox(0.0F, -16.0F, -16.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, -16.0F));
		PartDefinition head = neck3.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 1.0F, -16.0F));
		PartDefinition mouth_Up = head.addOrReplaceChild("mouth_Up", CubeListBuilder.create()
				.texOffs(78, 42).addBox(-11.0F, -14.0F, -18.0F, 22.0F, 14.0F, 20.0F, new CubeDeformation(0.0F))
				.texOffs(148, 79).addBox(-8.0F, -11.0F, -32.0F, 16.0F, 11.0F, 14.0F, new CubeDeformation(0.0F))
				.texOffs(250, 42).addBox(4.0F, 0.0F, -31.0F, 3.0F, 5.0F, 0.0F, new CubeDeformation(0.01F))
				.texOffs(248, 0).addBox(5.5F, 0.0F, -32.5F, 0.0F, 5.0F, 3.0F, new CubeDeformation(0.01F))
				.texOffs(132, 107).addBox(7.6F, 0.0F, -28.0F, 0.0F, 2.0F, 18.0F, new CubeDeformation(0.01F))
				.texOffs(250, 42).mirror().addBox(-7.0F, 0.0F, -31.0F, 3.0F, 5.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
				.texOffs(248, 0).mirror().addBox(-5.5F, 0.0F, -32.5F, 0.0F, 5.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false)
				.texOffs(132, 107).mirror().addBox(-7.6F, 0.0F, -28.0F, 0.0F, 2.0F, 18.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition head_crest = mouth_Up.addOrReplaceChild("head_crest", CubeListBuilder.create()
				.texOffs(196, 42).addBox(0.0F, -9.0F, -14.0F, 0.0F, 9.0F, 18.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -14.0F, -2.0F));
		PartDefinition left_horn = mouth_Up.addOrReplaceChild("left_horn", CubeListBuilder.create(), PartPose.offset(8.0F, -13.0F, -7.0F));
		left_horn.addOrReplaceChild("left_horn_r1", CubeListBuilder.create().texOffs(90, 107).addBox(-1.5F, -1.6F, -1.0F, 3.0F, 3.0F, 17.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4189F, 0.2443F, 0.0F));
		PartDefinition left_frill = mouth_Up.addOrReplaceChild("left_frill", CubeListBuilder.create(), PartPose.offset(11.0F, -6.0F, -3.0F));
		left_frill.addOrReplaceChild("left_frill_r2", CubeListBuilder.create().texOffs(164, 42).addBox(0.0F, -7.5F, 0.0F, 0.0F, 15.0F, 15.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 0.0F, 0.6632F, 0.0F));
		PartDefinition left_eyeBall = mouth_Up.addOrReplaceChild("left_eyeBall", CubeListBuilder.create()
				.texOffs(234, 42).addBox(-1.0F, -2.0F, -2.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.03F)), PartPose.offset(10.0F, -11.0F, -16.0F));
		PartDefinition right_horn = mouth_Up.addOrReplaceChild("right_horn", CubeListBuilder.create(), PartPose.offset(-8.0F, -13.0F, -7.0F));
		right_horn.addOrReplaceChild("right_horn_r3", CubeListBuilder.create().texOffs(90, 107).mirror().addBox(-1.5F, -1.6F, -1.0F, 3.0F, 3.0F, 17.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4189F, -0.2443F, 0.0F));
		PartDefinition right_frill = mouth_Up.addOrReplaceChild("right_frill", CubeListBuilder.create(), PartPose.offset(-11.0F, -6.0F, -3.0F));
		right_frill.addOrReplaceChild("right_frill_r4", CubeListBuilder.create().texOffs(164, 42).mirror().addBox(0.0F, -7.5F, 0.0F, 0.0F, 15.0F, 15.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 0.0F, -0.6632F, 0.0F));
		PartDefinition right_eyeBall = mouth_Up.addOrReplaceChild("right_eyeBall", CubeListBuilder.create()
				.texOffs(234, 42).mirror().addBox(-1.0F, -2.0F, -2.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.03F)).mirror(false), PartPose.offset(-10.0F, -11.0F, -16.0F));
		PartDefinition mouth_Down = head.addOrReplaceChild("mouth_Down", CubeListBuilder.create()
				.texOffs(90, 0).addBox(-7.0F, -1.0F, -30.0F, 14.0F, 5.0F, 31.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.0F, 0.0F));
		PartDefinition tongue = mouth_Down.addOrReplaceChild("tongue", CubeListBuilder.create()
				.texOffs(0, 107).addBox(-2.5F, -0.05F, -18.0F, 5.0F, 0.0F, 22.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -1.0F, -20.0F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-10.0F, -8.0F, -4.0F, 20.0F, 16.0F, 24.0F, new CubeDeformation(-0.04F))
				.texOffs(0, 79).addBox(-7.0F, -10.0F, -4.0F, 14.0F, 2.0F, 24.0F, new CubeDeformation(-0.04F))
				.texOffs(210, 79).addBox(0.0F, -16.0F, 0.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 3.0F, 8.0F));
		PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-10.0F, -8.0F, -4.0F, 20.0F, 16.0F, 24.0F, new CubeDeformation(-0.08F))
				.texOffs(0, 79).addBox(-7.0F, -10.0F, -4.0F, 14.0F, 2.0F, 24.0F, new CubeDeformation(-0.08F))
				.texOffs(210, 79).addBox(0.0F, -16.0F, 0.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 16.0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-10.0F, -8.0F, -4.0F, 20.0F, 16.0F, 24.0F, new CubeDeformation(-0.12F))
				.texOffs(0, 79).addBox(-7.0F, -10.0F, -4.0F, 14.0F, 2.0F, 24.0F, new CubeDeformation(-0.12F))
				.texOffs(210, 79).addBox(0.0F, -16.0F, 0.0F, 0.0F, 6.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 16.0F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create()
				.texOffs(0, 42).addBox(-7.0F, -5.5F, -4.0F, 14.0F, 11.0F, 24.0F, new CubeDeformation(-0.04F))
				.texOffs(78, 79).addBox(-5.0F, -6.5F, -4.0F, 10.0F, 1.0F, 24.0F, new CubeDeformation(-0.04F))
				.texOffs(56, 107).addBox(0.0F, -11.5F, 0.0F, 0.0F, 5.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.5F, 16.0F));
		PartDefinition tail5 = tail4.addOrReplaceChild("tail5", CubeListBuilder.create()
				.texOffs(0, 42).addBox(-7.0F, -5.5F, -4.0F, 14.0F, 11.0F, 24.0F, new CubeDeformation(-0.08F))
				.texOffs(78, 79).addBox(-5.0F, -6.5F, -4.0F, 10.0F, 1.0F, 24.0F, new CubeDeformation(-0.08F))
				.texOffs(56, 107).addBox(0.0F, -11.5F, 0.0F, 0.0F, 5.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 16.0F));
		PartDefinition tail6 = tail5.addOrReplaceChild("tail6", CubeListBuilder.create()
				.texOffs(0, 42).addBox(-7.0F, -5.5F, -4.0F, 14.0F, 11.0F, 24.0F, new CubeDeformation(-0.12F))
				.texOffs(78, 79).addBox(-5.0F, -6.5F, -4.0F, 10.0F, 1.0F, 24.0F, new CubeDeformation(-0.12F))
				.texOffs(56, 107).addBox(0.0F, -11.5F, 0.0F, 0.0F, 5.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 16.0F));
		PartDefinition tail7 = tail6.addOrReplaceChild("tail7", CubeListBuilder.create()
				.texOffs(182, 0).addBox(-4.0F, -3.0F, -4.0F, 8.0F, 6.0F, 24.0F, new CubeDeformation(-0.02F))
				.texOffs(170, 107).addBox(0.0F, -7.0F, 0.0F, 0.0F, 4.0F, 16.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.5F, 16.0F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		float remaining = 1f;
		remaining -= play(entity.deathAnimationState, BasiliskAnimations.DEATH, ageInTicks, remaining, true, false);
		remaining -= play(entity.emergeAnimationState, BasiliskSceneAnimations.EMERGE, ageInTicks, remaining, false, true);
		if (remaining <= 0.001f) return;
		float moving = Math.min(limbSwingAmount * WALK_WEIGHT_FACTOR, 1f) * remaining;
		float idle = remaining - moving;
		if (moving > 0.001f) KeyframeAnimations.animate(this, BasiliskAnimations.WALK, (long) (limbSwing * 50f * WALK_ANIM_SPEED), moving, ANIM_VECTOR);
		if (idle > 0.001f) KeyframeAnimations.animate(this, BasiliskAnimations.MISC_IDLE, (long) (ageInTicks * 50f), idle, ANIM_VECTOR);
		this.head.yRot += Mth.clamp(netHeadYaw, -40f, 40f) * Mth.DEG_TO_RAD * 0.5f * remaining;
		this.head.xRot += Mth.clamp(headPitch, -20f, 20f) * Mth.DEG_TO_RAD * 0.4f * remaining;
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
