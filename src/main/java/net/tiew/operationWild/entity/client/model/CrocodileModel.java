package net.tiew.operationWild.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.attacks.OWAttacksHandler;
import net.tiew.operationWild.entity.client.animation.CrocodileAnimations;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimationSet;
import net.tiew.operationWild.entity.client.animation.OWSedationAnimator;

public class CrocodileModel<T extends CrocodileEntity> extends OWComboModel<T> implements OWFlagModel {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "crocodile_default"), "main");

	/** Texture ne contenant que la hampe du drapeau de tribu (tout le reste est transparent). */
	private static final ResourceLocation FLAG_POLE_TEXTURE =
			ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/crocodile/crocodile_flag.png");

	/**
	 * Rectangle de la toile dans l'espace local de l'os {@code flag}, en pixels modele.
	 * Recopie la boite declaree par {@code addFlagParts} : Y dans [-5.75, 5.25], Z dans [0.5, 19.5].
	 */
	private static final Anchor FLAG_ANCHOR = new Anchor(-5.75f, 11f, 0.5f, 19f);

	private static final OWSedationAnimationSet SEDATION = new OWSedationAnimationSet(
			CrocodileAnimations.SEDATED_FALL, CrocodileAnimations.SEDATED_REST, CrocodileAnimations.SEDATED_WAKE);
	private static final float REST_BODY_Y = 12.5453f;

	private float prevLimbSwing = 0f;
	private final float[] awakeTail = new float[9];
	private float awakeBodyY = REST_BODY_Y;

	public float externalRiderPitch = 0f;
	public float externalBankRoll = 0f;

	private final ModelPart ALL2;
	private final ModelPart ALL;
	private final ModelPart body;
	private final ModelPart neck;
	private final ModelPart head;
	private final ModelPart right_eyeball;
	private final ModelPart left_eyeball;
	private final ModelPart mouth;
	private final ModelPart mouth_down;
	private final ModelPart mouth_up;
	private final ModelPart tail1;
	private final ModelPart tail2;
	private final ModelPart tail3;
	/** Nuls sur les definitions de skin qui ne declarent pas le porte-drapeau. */
	private final ModelPart mainFlag;
	private final ModelPart flag;
	private final ModelPart left_arm;
	private final ModelPart left_leg;
	private final ModelPart right_leg;
	private final ModelPart right_arm;

	public static boolean RENDER_FULL_BODY = false;

	public CrocodileModel(ModelPart root) {
		this.ALL2 = root.getChild("ALL2");
		this.ALL = this.ALL2.getChild("ALL");
		this.body = this.ALL.getChild("body");
		this.neck = this.body.getChild("neck");
		this.head = this.neck.getChild("head");
		this.right_eyeball = this.head.getChild("right_eyeball");
		this.left_eyeball = this.head.getChild("left_eyeball");
		this.mouth = this.head.getChild("mouth");
		this.mouth_down = this.mouth.getChild("mouth_down");
		this.mouth_up = this.mouth.getChild("mouth_up");
		this.tail1 = this.body.getChild("tail1");
		this.tail2 = this.tail1.getChild("tail2");
		this.tail3 = this.tail2.getChild("tail3");
		this.mainFlag = this.body.hasChild("mainFlag") ? this.body.getChild("mainFlag") : null;
		this.flag = this.mainFlag != null ? this.mainFlag.getChild("flag") : null;
		this.left_arm = this.ALL.getChild("left_arm");
		this.left_leg = this.ALL.getChild("left_leg");
		this.right_leg = this.ALL.getChild("right_leg");
		this.right_arm = this.ALL.getChild("right_arm");

		// Le porte-drapeau n'est dessine que par renderTribeFlagPole : masque d'entree, il ne risque
		// pas de l'etre avec la texture de la peau (ou ses UV tombent sur les ecailles) par le modele
		// de base ni par un modele d'overlay de skin, qui ne rejoue pas setupAnim.
		if (this.mainFlag != null) this.mainFlag.visible = false;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.9F, 14.0F, 3.0F));

		PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(-0.9F, 0.0F, -3.0F));

		PartDefinition body = ALL.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.5F, -5.0F, -14.0F, 17.0F, 12.0F, 26.0F, new CubeDeformation(0.0F))
				.texOffs(170, 218).addBox(-8.5F, -5.0F, -14.0F, 17.0F, 12.0F, 26.0F, new CubeDeformation(0.5F))
				.texOffs(0, 239).addBox(-6.5F, -7.0F, -11.0F, 13.0F, 2.0F, 15.0F, new CubeDeformation(0.0F))
				.texOffs(0, 67).addBox(-5.5F, -8.0F, -14.0F, 0.0F, 3.0F, 26.0F, new CubeDeformation(0.01F))
				.texOffs(0, 67).mirror().addBox(5.5F, -8.0F, -14.0F, 0.0F, 3.0F, 26.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0617F, -1.4547F, 6.0F));

		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(116, 23).addBox(-6.5F, -6.0F, -7.0F, 13.0F, 10.0F, 7.0F, new CubeDeformation(0.0F))
				.texOffs(75, 219).addBox(-6.5F, -6.0F, -7.0F, 13.0F, 10.0F, 7.0F, new CubeDeformation(0.5F))
				.texOffs(190, 29).addBox(-7.5F, -7.0F, -1.5F, 15.0F, 12.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(220, 170).addBox(7.5F, -7.0F, -1.0F, 4.0F, 12.0F, 0.0F, new CubeDeformation(0.01F))
				.texOffs(220, 170).mirror().addBox(-11.5F, -7.0F, -1.0F, 4.0F, 12.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false)
				.texOffs(184, 171).addBox(-7.5F, -11.0F, -1.0F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.01F))
				.texOffs(184, 178).addBox(-7.5F, 5.0F, -1.0F, 15.0F, 4.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, -14.0F));

		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(114, 65).addBox(-5.5F, -5.0F, -9.0F, 11.0F, 9.0F, 9.0F, new CubeDeformation(0.0F))
				.texOffs(144, 168).addBox(-5.5F, -5.0F, -9.0F, 11.0F, 9.0F, 9.0F, new CubeDeformation(0.25F))
				.texOffs(40, 97).addBox(1.5F, -7.0F, -7.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(40, 97).mirror().addBox(-3.5F, -7.0F, -7.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, -7.0F));

		PartDefinition right_eyeball = head.addOrReplaceChild("right_eyeball", CubeListBuilder.create().texOffs(44, 100).mirror().addBox(0.0F, 0.0F, -2.0F, 2.0F, 1.0F, 0.0F, new CubeDeformation(0.025F)).mirror(false)
				.texOffs(42, 96).mirror().addBox(0.0F, 0.0F, -2.0F, 0.0F, 1.0F, 4.0F, new CubeDeformation(0.025F)).mirror(false), PartPose.offset(-3.5F, -7.0F, -5.0F));

		PartDefinition left_eyeball = head.addOrReplaceChild("left_eyeball", CubeListBuilder.create().texOffs(44, 100).addBox(-2.0F, 0.0F, -2.0F, 2.0F, 1.0F, 0.0F, new CubeDeformation(0.025F))
				.texOffs(42, 96).addBox(0.0F, 0.0F, -2.0F, 0.0F, 1.0F, 4.0F, new CubeDeformation(0.025F)), PartPose.offset(3.5F, -7.0F, -5.0F));

		PartDefinition mouth = head.addOrReplaceChild("mouth", CubeListBuilder.create(), PartPose.offset(0.0F, 1.0F, -9.0F));

		PartDefinition mouth_down = mouth.addOrReplaceChild("mouth_down", CubeListBuilder.create().texOffs(40, 117).addBox(-3.5F, -2.0F, -10.0F, 7.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(59, 181).addBox(-3.5F, -2.0F, -10.0F, 7.0F, 3.0F, 10.0F, new CubeDeformation(0.25F))
				.texOffs(91, -10).addBox(-3.4F, -5.0F, -10.0F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.05F))
				.texOffs(91, -10).mirror().addBox(3.4F, -5.0F, -10.0F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.05F)).mirror(false)
				.texOffs(94, 13).addBox(-3.5F, -5.0F, -9.5F, 7.0F, 3.0F, 0.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 2.0F, 0.0F));

		PartDefinition mouth_up = mouth.addOrReplaceChild("mouth_up", CubeListBuilder.create().texOffs(116, 40).addBox(-3.5F, -2.0F, -10.0F, 7.0F, 4.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(0, 170).addBox(-3.5F, -2.0F, -10.0F, 7.0F, 4.0F, 10.0F, new CubeDeformation(0.25F))
				.texOffs(123, 252).addBox(-7.5F, 1.0F, -2.0F, 15.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(97, 128).addBox(-3.5F, -2.0F, -10.5F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.5F))
				.texOffs(94, 9).addBox(-3.5F, 2.0F, -10.5F, 7.0F, 3.0F, 0.0F, new CubeDeformation(0.025F))
				.texOffs(91, -6).addBox(-3.4F, 2.0F, -10.0F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.05F))
				.texOffs(91, -6).mirror().addBox(3.4F, 2.0F, -10.0F, 0.0F, 3.0F, 10.0F, new CubeDeformation(0.05F)).mirror(false), PartPose.offset(0.0F, -2.0F, 0.0F));

		PartDefinition cube_r1 = mouth_up.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(205, 123).mirror().addBox(0.0F, -14.0F, -1.0F, 0.0F, 15.0F, 22.0F, new CubeDeformation(0.05F)).mirror(false), PartPose.offsetAndRotation(-6.5F, 2.0F, -1.0F, -0.1262F, -0.3435F, 0.4134F));

		PartDefinition cube_r2 = mouth_up.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(205, 123).addBox(0.0F, -14.0F, -1.0F, 0.0F, 15.0F, 22.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(6.5F, 2.0F, -1.0F, -0.1262F, 0.3435F, -0.4134F));

		PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 38).addBox(-5.5F, -4.0F, 0.0F, 11.0F, 9.0F, 20.0F, new CubeDeformation(0.0F))
				.texOffs(67, 84).addBox(-3.5F, -7.0F, 0.0F, 0.0F, 3.0F, 20.0F, new CubeDeformation(0.01F))
				.texOffs(67, 84).mirror().addBox(3.5F, -7.0F, 0.0F, 0.0F, 3.0F, 20.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 2.0F, 12.0F));

		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(62, 38).addBox(-3.5F, -2.0F, 0.0F, 7.0F, 7.0F, 20.0F, new CubeDeformation(0.0F))
				.texOffs(67, 84).addBox(-2.5F, -5.0F, 0.0F, 0.0F, 3.0F, 20.0F, new CubeDeformation(0.01F))
				.texOffs(67, 84).mirror().addBox(2.5F, -5.0F, 0.0F, 0.0F, 3.0F, 20.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(0.0F, 0.0F, 20.0F));

		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(153, 32).addBox(0.0F, -6.0F, 0.0F, 0.0F, 9.0F, 22.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 2.0F, 20.0F));

		addFlagParts(body);

		PartDefinition left_arm = ALL.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(86, 23).addBox(-2.5F, -2.0F, -3.0F, 5.0F, 7.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(114, 83).addBox(-2.5F, 4.9F, -7.0F, 8.0F, 0.0F, 10.0F, new CubeDeformation(0.05F)), PartPose.offset(9.0617F, 4.5453F, -4.0F));

		PartDefinition left_leg = ALL.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 119).addBox(-2.5F, -3.0F, -3.0F, 6.0F, 9.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(114, 83).addBox(-2.5F, 5.9F, -7.0F, 8.0F, 0.0F, 10.0F, new CubeDeformation(0.05F)), PartPose.offset(9.0617F, 3.5453F, 12.0F));

		PartDefinition right_leg = ALL.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(114, 83).mirror().addBox(-5.5F, 5.9F, -7.0F, 8.0F, 0.0F, 10.0F, new CubeDeformation(0.05F)).mirror(false)
				.texOffs(0, 119).mirror().addBox(-3.5F, -3.0F, -3.0F, 6.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-8.9383F, 3.5453F, 12.0F));

		PartDefinition right_arm = ALL.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(114, 83).mirror().addBox(-5.5F, 4.9F, -7.0F, 8.0F, 0.0F, 10.0F, new CubeDeformation(0.05F)).mirror(false)
				.texOffs(86, 23).mirror().addBox(-2.5F, -2.0F, -3.0F, 5.0F, 7.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-8.9383F, 4.5453F, -4.0F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	/**
	 * Greffe le porte-drapeau de tribu sur le dos du crocodile : la hampe ({@code mainFlag}) et sa
	 * toile ({@code flag}, quad d'epaisseur nulle de 11 x 19 px).
	 *
	 * <p>A appeler depuis <b>chaque</b> definition de calque du crocodile, skins compris, pour que
	 * le drapeau suive l'entite quelle que soit son apparence. Ces os ne sont jamais dessines avec
	 * la texture du crocodile : {@link net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer}
	 * les affiche le temps de sa passe, avec la texture de hampe dediee.</p>
	 */
	public static void addFlagParts(PartDefinition body) {
		PartDefinition mainFlag = body.addOrReplaceChild("mainFlag", CubeListBuilder.create().texOffs(229, 51).addBox(-0.5F, -18.75F, -0.5F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(234, 50).addBox(-0.5F, -18.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(234, 50).addBox(-0.5F, -6.75F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(221, 65).addBox(-1.0F, -3.725F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
				.texOffs(221, 65).addBox(-1.0F, 0.275F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.1F))
				.texOffs(214, 58).addBox(-1.0F, -2.725F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F))
				.texOffs(214, 50).addBox(-1.0F, -20.75F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(8.4383F, -3.5453F, 4.5F));

		mainFlag.addOrReplaceChild("flag", CubeListBuilder.create().texOffs(218, 56).addBox(0.0F, -5.75F, 0.5F, 0.0F, 11.0F, 19.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -12.0F, 0.0F));
	}

	// -- Drapeau de tribu (OWFlagModel) ------------------------------------------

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
		// Visible le temps de ce seul appel : le reste du pipeline doit continuer a l'ignorer.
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
            case 1 -> CrocodileAnimations.ATTACK_STRIKE;
            case 2 -> CrocodileAnimations.ATTACK_STRIKE_2;
            case 3 -> CrocodileAnimations.ATTACK_STRIKE_3;
            default -> null;
        };
    }

    /**
     * Allure d'ensemble du combo pour cette espèce, appliquée aux trois frappes à la fois.
     * C'est la molette à tourner quand l'enchaînement paraît trop lent ou trop vif ; le
     * rapport entre les frappes, lui, se règle dans comboSpeed(int) juste en dessous.
     */
    private static final float COMBO_ANIMATION_SPEED = 1.0f;

    @Override
    protected float comboSpeed(int index) {
        return switch (index) {
            case 1 -> 1.35f;
            case 2 -> 1.35f;
            case 3 -> 1.35f;
            default -> 1.0f;
        };
    }

    @Override
	public void setupAnim(CrocodileEntity crocodile, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.prevLimbSwing = OWStepTracker.begin(crocodile, limbSwing, ageInTicks);
		this.root().getAllParts().forEach(ModelPart::resetPose);

		// En jeu, la queue du modèle n'est visible que dans l'eau (les entités CrocodileTailPart
		// la remplacent sur terre). En GUI, ces entités n'existent pas : RENDER_FULL_BODY force
		// l'affichage de la queue du modèle pour montrer le crocodile entier.
		boolean inWater = crocodile.isVisuallyInWater() || RENDER_FULL_BODY;
		this.tail1.visible = inWater;
		this.tail2.visible = inWater;
		this.tail3.visible = inWater;

		if (Math.abs(externalRiderPitch) > 0.01f) {
			this.ALL2.xRot = (float) Math.toRadians(externalRiderPitch);
		}

		if (Math.abs(externalBankRoll) > 0.01f) {
			this.ALL2.zRot = (float) Math.toRadians(externalBankRoll);
		}

		spawnFootstepParticles(crocodile, limbSwing);

		float headScale = babyHeadScale(crocodile);
		float sedation = OWSedationAnimator.weight(crocodile, SEDATION, ageInTicks);

		if (sedation < 1f) {
			this.head.xScale *= headScale;
			this.head.yScale *= headScale;
			this.head.zScale *= headScale;
			this.setupAwakeAnim(crocodile, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
		} else {
			OWStepTracker.end(crocodile, limbSwing);
		}

		this.storeAwakeTail();
		OWSedationAnimator.apply(this, crocodile, SEDATION, ageInTicks);
		this.head.xRot += crocodile.getSedatedHeadNod(ageInTicks) * sedation;

		if (sedation > 0f) {
			float babyOffset = sedation * (headScale - 1f);
			this.head.xScale += babyOffset;
			this.head.yScale += babyOffset;
			this.head.zScale += babyOffset;
		}

		captureTailState(crocodile, sedation);
		captureBodyState(crocodile, REST_BODY_Y, 1.0f, this.ALL2, this.ALL, this.body);
	}

	private static float babyHeadScale(CrocodileEntity crocodile) {
		if (!crocodile.isBaby()) return 1f;
		float maturationPercent = (float) crocodile.getMaturationPercentage() / 100f;
		return 1.5f - (1.6f - 1.0f) * maturationPercent;
	}

	private void storeAwakeTail() {
		ModelPart[] tail = {this.tail1, this.tail2, this.tail3};
		for (int i = 0; i < 3; i++) {
			this.awakeTail[i * 3] = tail[i].xRot;
			this.awakeTail[i * 3 + 1] = tail[i].yRot;
			this.awakeTail[i * 3 + 2] = tail[i].zRot;
		}
		this.awakeBodyY = this.ALL2.y + this.ALL.y + this.body.y;
	}

	private void captureTailState(CrocodileEntity crocodile, float sedation) {
		float keep = 1f - sedation;
		ModelPart[] tail = {this.tail1, this.tail2, this.tail3};
		float x = 0f, y = 0f, z = 0f;
		for (int i = 0; i < 3; i++) {
			x += tail[i].xRot - keep * this.awakeTail[i * 3];
			y += tail[i].yRot - keep * this.awakeTail[i * 3 + 1];
			z += tail[i].zRot - keep * this.awakeTail[i * 3 + 2];
			switch (i) {
				case 0 -> { crocodile.tail1AnimXRot = x; crocodile.tail1AnimYRot = y; crocodile.tail1AnimZRot = z; }
				case 1 -> { crocodile.tail2AnimXRot = x; crocodile.tail2AnimYRot = y; crocodile.tail2AnimZRot = z; }
				default -> { crocodile.tail3AnimXRot = x; crocodile.tail3AnimYRot = y; crocodile.tail3AnimZRot = z; }
			}
		}
		float bodyY = this.ALL2.y + this.ALL.y + this.body.y;
		crocodile.tailSedationDrop = bodyY - keep * this.awakeBodyY - sedation * REST_BODY_Y;
	}

	private void setupAwakeAnim(CrocodileEntity crocodile, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		if (crocodile.transitionIdleSleep.isStarted()) {
			this.animate(crocodile.transitionIdleSleep, CrocodileAnimations.TRANSITION_IDLE_NAP, ageInTicks, 1.0f);
			return;
		}

		if (crocodile.transitionSleepIdle.isStarted()) {
			this.animate(crocodile.transitionSleepIdle, CrocodileAnimations.TRANSITION_NAP_IDLE, ageInTicks, 1.0f);
			return;
		}

		if (crocodile.isRestPosed()) {
			this.animate(crocodile.restAnimationState, CrocodileAnimations.NAP, ageInTicks, 1.0f);
			return;
		}

		this.applyHeadRotation(netHeadYaw, headPitch);

		if (crocodile.isMouthSlamming()) {
			this.animate(crocodile.mouthSlamAnimState, CrocodileAnimations.MOUTH_SLAM_HIT, ageInTicks, 1.0f);
		}

		animateCombos(crocodile, ageInTicks, COMBO_ANIMATION_SPEED);

		if (!net.tiew.operationWild.effect.OWTrance.isEntranced(crocodile) && crocodile.isMad()) {
			this.left_eyeball.xScale = 0;
			this.left_eyeball.yScale = 0;
			this.left_eyeball.zScale = 0;

			this.right_eyeball.xScale = 0;
			this.right_eyeball.yScale = 0;
			this.right_eyeball.zScale = 0;
		}

		// Prise et roulade. L'ancienne version conditionnait la rotation à limbSwingAmount > 0.01,
		// c'est-à-dire à un crocodile EN MOUVEMENT — or il fait justement du surplace pendant qu'il
		// noie sa proie. La vraie roulade ne se jouait donc quasiment jamais, remplacée par le
		// frémissement de l'animation d'attente. C'est l'état serveur qui décide maintenant.
		boolean rolling = crocodile.isDeathRolling();
		boolean holding = crocodile.hasGrabSomething();

		if (holding && !rolling) {
			// Gueule refermée sur la victime : ni béante ni fermée, juste serrée.
			this.mouth_down.xRot = (float) Math.toRadians(9);
			this.mouth_up.xRot = (float) Math.toRadians(-9);
			this.animate(crocodile.grabHoldAnimState, CrocodileAnimations.GRAB_HOLD, ageInTicks, 1.0f);
			this.animate(crocodile.grabThrashAnimState, CrocodileAnimations.GRAB_THRASH, ageInTicks, 1.0f);
		}

		if (rolling) {
			this.mouth_down.xRot = (float) Math.toRadians(6);
			this.mouth_up.xRot = (float) Math.toRadians(-6);
			this.animate(crocodile.deathRollWindupAnimState, CrocodileAnimations.DEATH_ROLL_WINDUP, ageInTicks,
					phaseSpeed(CrocodileAnimations.DEATH_ROLL_WINDUP, CrocodileEntity.DEATH_ROLL_WINDUP_TICKS));
			this.animate(crocodile.deathRollAnimationState, CrocodileAnimations.ATTACK_DEATH_ROLL, ageInTicks,
					phaseSpeed(CrocodileAnimations.ATTACK_DEATH_ROLL, CrocodileEntity.DEATH_ROLL_SPIN_TICKS));

			// La nage par-dessus la roulade brouillait la lecture du tonneau : on garde le tonneau seul.
			crocodile.idleWaterMountedAnimState.stop();
			OWStepTracker.end(crocodile, limbSwing);
			return;
		}

		if (crocodile.transitionIdleSit.isStarted()) {
			this.animate(crocodile.transitionIdleSit, CrocodileAnimations.TRANSITION_IDLE_SIT, ageInTicks, 2.0f);
			return;
		}

		if (crocodile.transitionSitIdle.isStarted()) {
			this.animate(crocodile.transitionSitIdle, CrocodileAnimations.TRANSITION_SIT_IDLE, ageInTicks, 2.0f);
			return;
		}

		if (crocodile.growlsAnimationState.isStarted()) {
			this.animate(crocodile.growlsAnimationState, CrocodileAnimations.MISC_IDLE_2, ageInTicks, 1.0f);
		}

		if (crocodile.gruntAnimationState.isStarted()) {
			this.animate(crocodile.gruntAnimationState, CrocodileAnimations.MISC_IDLE_3, ageInTicks, 1.0f);
		}

		if (crocodile.isSitting()) {
			this.animate(crocodile.sittingAnimationState, CrocodileAnimations.SIT, ageInTicks, 1.0f);
			float bask = crocodile.baskBlend(Mth.clamp(ageInTicks - crocodile.tickCount, 0f, 1f));
			this.animateWeighted(crocodile.baskAnimState, CrocodileAnimations.BASK, ageInTicks, 1.0f, bask);
			return;
		}

		float swim = crocodile.waterBlend(Mth.clamp(ageInTicks - crocodile.tickCount, 0f, 1f));
		float land = 1f - swim;
		if (land > 0.001f) {
			this.animateWeighted(crocodile.idleAnimationState, CrocodileAnimations.MISC_IDLE, ageInTicks, 1.0f, land);

			// Une proie en gueule n'empêche PAS la course : le crocodile qui traîne sa prise vers
			// l'eau file au contraire à toute allure. Le garde-fou sur hasGrabSomething() ne se
			// voyait pas tant que cette méthode renvoyait toujours faux côté client ; maintenant
			// qu'elle dit vrai, il collait l'animation de marche sur toute la traînée.
			if ((crocodile.isRunning() || crocodile.getState() == 2) && !crocodile.isChargingMouth()) {
				float speed = crocodile.getControllingPassenger() != null ? 1.5f : 1.8f;

				this.animateWalkWeighted(CrocodileAnimations.MOVE_RUN, limbSwing, limbSwingAmount, speed, 1.25f, land);

				if (land > 0.5f && walkAnimCrossed(CrocodileAnimations.MOVE_RUN, limbSwing, speed, 10L)) crocodile.onRightFootDown();
				if (land > 0.5f && walkAnimCrossed(CrocodileAnimations.MOVE_RUN, limbSwing, speed, 427L)) crocodile.onLeftFootDown();

			} else {
				float speed = crocodile.getControllingPassenger() != null ? 8.5f : 6.5f;
				this.animateWalkWeighted(CrocodileAnimations.MOVE_WALK, limbSwing, limbSwingAmount, speed, speed, land);

				if (land > 0.5f && walkAnimCrossed(CrocodileAnimations.MOVE_WALK, limbSwing, speed, 300L)) crocodile.onRightFootDown();
				if (land > 0.5f && walkAnimCrossed(CrocodileAnimations.MOVE_WALK, limbSwing, speed, 1000L)) crocodile.onLeftFootDown();
			}
		}
		if (swim > 0.001f) {
			// Idle aquatique monté : croco apprivoisé + monté + immobile dans l'eau
			if (crocodile.isTame() && crocodile.isVehicle() && limbSwingAmount < 0.01f) {
				crocodile.idleWaterMountedAnimState.startIfStopped((int) ageInTicks);
				this.animateWeighted(crocodile.idleWaterMountedAnimState, CrocodileAnimations.IDLE_WATER_MOUNTED, ageInTicks, 1.0f, swim);
			} else {
				crocodile.idleWaterMountedAnimState.stop();
				this.animateWalkWeighted(CrocodileAnimations.MOVE_SWIM, limbSwing, limbSwingAmount, 3f, 15f, swim);
			}
		} else {
			crocodile.idleWaterMountedAnimState.stop();
		}

		float ambush = crocodile.ambushBlend(Mth.clamp(ageInTicks - crocodile.tickCount, 0f, 1f));
		this.animateWeighted(crocodile.ambushAnimState, CrocodileAnimations.AMBUSH, ageInTicks, 1.0f, ambush);

		if (crocodile.isPlayerMouthCharging()) {
			Minecraft mc = Minecraft.getInstance();
			// Seul le pilote juge de sa propre charge (prédiction client, sans latence) ; tous les
			// autres spectateurs — y compris un passager assis derrière lui — s'en remettent à
			// l'état répliqué par le serveur.
			boolean isLocalDriver = mc.player != null && crocodile.getControllingPassenger() == mc.player;

			if (!isLocalDriver || OWAttackLogic.isCharging) {
				float progress = isLocalDriver
						? OWAttackLogic.getChargeProgress()
						: Math.min(crocodile.getChargingMouthTimer() / 60f, 1.0f);
				applyMouthSlamAnimation(progress, ageInTicks);
			}
		}

		handleChargingMouth(crocodile, ageInTicks);

		OWStepTracker.end(crocodile, limbSwing);

		/*if (crocodile.level().isClientSide() && crocodile.isGrabbing()) {
			if (!crocodile.isInWater()) {
				crocodile.setBodyZRot((float) ((float) Math.toDegrees(this.head.zRot) + Math.toDegrees(this.neck.zRot)));
				crocodile.setBodyXRot((float) ((float) Math.toDegrees(this.head.xRot) + Math.toDegrees(this.neck.xRot)));
				crocodile.setBodyYRot((float) ((float) Math.toDegrees(this.head.yRot) + Math.toDegrees(this.neck.yRot)));
			} else {
				crocodile.setBodyZRot(0);
				crocodile.setBodyYRot(0);
				crocodile.setBodyXRot(0);
			}
		}*/
	}

	private void handleChargingMouth(CrocodileEntity crocodile, float ageInTicks) {
		if (crocodile.isChargingMouth()) {
			float mouthOpeningRadius = Math.min(40, Math.max(15, crocodile.getChargingMouthTimer() / 1.2f));

			this.head.y = -Math.min(5, Math.max(0.5f, 5 * (crocodile.getChargingMouthTimer() / 40)));

			this.mouth_up.xRot = (float) Math.toRadians(-mouthOpeningRadius);
			this.mouth_up.y = -Math.min(3, Math.max(0.5f, 3 * (crocodile.getChargingMouthTimer() / 40)));

			this.mouth_down.xRot = (float) Math.toRadians(mouthOpeningRadius / 2);
			this.mouth_down.z = Math.min(2, Math.max(0.3f, 2 * (crocodile.getChargingMouthTimer() / 40)));
			this.mouth_down.y = Math.min(3, Math.max(0.5f, 3 * (crocodile.getChargingMouthTimer() / 40)));


			this.mouth_up.xRot -= Math.toRadians(Math.sin(ageInTicks * 2f) * 2.5);
			this.mouth_down.xRot += Math.toRadians(Math.sin(ageInTicks * 2f) * 2.5);
		}
	}

	private void spawnFootstepParticles(CrocodileEntity crocodile, float limbSwing) {
		float leftArmRightLegImpact = 0.28f;
		float rightArmLeftLegImpact = 0.72f;

		float animLength = 1.69412f;
		float normalizedTime = (limbSwing % animLength) / animLength;

		float tolerance = 0.02f;

		if (crocodile.level().isClientSide()) {
			if (Math.abs(normalizedTime - leftArmRightLegImpact) < tolerance) {
				spawnParticleAtLimb(crocodile, this.left_arm);
				spawnParticleAtLimb(crocodile, this.right_leg);
			}

			if (Math.abs(normalizedTime - rightArmLeftLegImpact) < tolerance) {
				spawnParticleAtLimb(crocodile, this.right_arm);
				spawnParticleAtLimb(crocodile, this.left_leg);
			}
		}
	}

	private void spawnParticleAtLimb(CrocodileEntity crocodile, ModelPart limb) {
		if (crocodile.getBlockStateOn().is(Blocks.MUD)) {
			BlockParticleOption particleOption = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState());

			double entityX = crocodile.getX();
			double entityY = crocodile.getY();
			double entityZ = crocodile.getZ();

			double particleX = entityX + limb.x / 16.0;
			double particleY = entityY + 0.1;
			double particleZ = entityZ + limb.z / 16.0;

			Minecraft.getInstance().level.addParticle(particleOption,
					particleX, particleY, particleZ,
					0.0, 0.0, 0.0
			);
		}
	}

	/**
	 * Ouvre progressivement la gueule en fonction de la progression de charge [0..1].
	 * Angles réalistes : la mâchoire inférieure descend davantage que la supérieure ne monte.
	 */
	private void applyMouthSlamAnimation(float charge, float ageInTicks) {
		// Mâchoire supérieure : légère élévation
		this.mouth_up.xRot = (float) Math.toRadians(-5f - charge * 20f);
		this.mouth_up.y    = -(charge * 2.5f);

		// Mâchoire inférieure : descend plus franchement
		this.mouth_down.xRot = (float) Math.toRadians(5f + charge * 22f);
		this.mouth_down.y    =  charge * 2.5f;
		this.mouth_down.z    =  charge * 1.5f;

		// Tête qui recule légèrement pour l'élan
		this.head.xRot = (float) Math.toRadians(-charge * 8f);
		this.head.y    = -(charge * 3f);

		// Tremblement quand la charge est au maximum
		if (charge >= 1.0f) {
			float tremble = (float) Math.sin(ageInTicks * 3.0) * 0.05f;
			this.mouth_up.xRot   += tremble;
			this.mouth_down.xRot -= tremble;
			this.head.xRot       += tremble * 0.5f;
		}
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}

	/**
	 * Repère des mâchoires, relevé <b>avant</b> toute neutralisation : la proie doit suivre la
	 * gueule en tout, roulade comprise — c'est précisément elle qu'on fait tournoyer.
	 */
	private void captureMouthState(CrocodileEntity crocodile) {
		PoseStack jaws = new PoseStack();
		this.ALL2.translateAndRotate(jaws);
		this.ALL.translateAndRotate(jaws);
		this.body.translateAndRotate(jaws);
		this.neck.translateAndRotate(jaws);
		this.head.translateAndRotate(jaws);
		this.mouth.translateAndRotate(jaws);
		crocodile.mouthMatrix = new org.joml.Matrix4f(jaws.last().pose());

		// Mêmes conventions de signe que bodyXRot / bodyZRot, pour que le rendu de la victime
		// puisse les consommer sans traitement particulier.
		crocodile.mouthXRotDeg = (float) -Math.toDegrees(
				this.ALL2.xRot + this.ALL.xRot + this.body.xRot + this.neck.xRot + this.head.xRot + this.mouth.xRot);
		crocodile.mouthYRotDeg = (float) Math.toDegrees(
				this.ALL2.yRot + this.ALL.yRot + this.body.yRot + this.neck.yRot + this.head.yRot + this.mouth.yRot);
		crocodile.mouthZRotDeg = (float) Math.toDegrees(
				this.ALL2.zRot + this.ALL.zRot + this.body.zRot + this.neck.zRot + this.head.zRot + this.mouth.zRot);
	}

	private void captureBodyState(CrocodileEntity crocodile, float restPoseYSum, float riderRotIntensity, ModelPart... boneChain) {
		if (!crocodile.level().isClientSide()) return;

		captureMouthState(crocodile);

		// Le tonneau de la roulade (jusqu'a trois tours sur l'os ALL) ne doit PAS entrer dans le
		// repere du cavalier : le siege se deduit d'un point situe sous le pivot, qu'une rotation
		// pareille ferait tourner en cercle — le joueur serait projete autour de la bete et la
		// camera partirait a la renverse. La bete tournoie a l'ecran, le cavalier reste d'aplomb ;
		// la secousse ressentie est ajoutee separement cote camera.
		float savedAllZ = this.ALL.zRot;
		float savedAll2Z = this.ALL2.zRot;
		boolean neutralizeRoll = crocodile.isDeathRolling();
		if (neutralizeRoll) {
			this.ALL.zRot = 0f;
			this.ALL2.zRot = 0f;
		}

		crocodile.setBodyZRot((float) Math.toDegrees((this.ALL2.zRot + this.ALL.zRot + this.body.zRot) * riderRotIntensity));
		crocodile.setBodyXRot((float) -Math.toDegrees((this.ALL2.xRot + this.ALL.xRot + this.body.xRot) * riderRotIntensity));

		// Matrice REELLE de la chaine ALL2 -> ALL -> body, telle que le renderer la compose. Pivots,
		// ordre des rotations et translations d'animation y sont deja : le siege s'en deduit au lieu
		// d'etre reconstruit en trigonometrie, ou la hauteur du pivot est impossible a deviner juste.
		PoseStack bones = new PoseStack();
		this.ALL2.translateAndRotate(bones);
		this.ALL.translateAndRotate(bones);
		this.body.translateAndRotate(bones);
		crocodile.boneMatrix = new org.joml.Matrix4f(bones.last().pose());

		if (neutralizeRoll) {
			this.ALL.zRot = savedAllZ;
			this.ALL2.zRot = savedAll2Z;
		}

		float ySum = 0f;
		float xSum = 0f;
		for (ModelPart bone : boneChain) { ySum += bone.y; xSum += bone.x; }
		crocodile.bodyAnimY = ySum - restPoseYSum;
		crocodile.bodyAnimX = xSum - 0.0617f;
	}

	private void applyHeadRotation(float pNetHeadYaw, float pHeadPitch) {
		pNetHeadYaw = Mth.clamp(pNetHeadYaw, -30.0F, 30.0F);
		pHeadPitch = Mth.clamp(pHeadPitch, -30.0F, 30.0F);

		this.head.yRot = pNetHeadYaw * ((float)Math.PI / 180F);
		this.head.xRot = pHeadPitch * ((float)Math.PI / 180F);
	}

	@Override
	public ModelPart root() {
		return this.ALL2;
	}

	/**
	 * Cadence à donner à une animation pour qu'elle tienne exactement dans sa phase serveur.
	 *
	 * <p>L'armement et la rotation de la roulade durent ce que les constantes de l'entité disent,
	 * pas ce que dure le fichier d'animation. Les recaler à la main invitait la dérive : raccourcir
	 * la phase sans toucher aux images laissait la pose inachevée, l'allonger la figeait sur sa
	 * dernière image en attendant la suite. Le rapport est donc calculé, une bonne fois.</p>
	 */
	private static float phaseSpeed(AnimationDefinition animation, int phaseTicks) {
		if (phaseTicks <= 0) return 1.0f;
		return (animation.lengthInSeconds() * 20f) / phaseTicks;
	}

	/**
	 * Copie la pose résolue (translation + rotation + échelle) de chaque os depuis un autre
	 * CrocodileModel déjà animé (le modèle de base). Utilisé par les skins en mode OVERLAY pour
	 * que le modèle d'overlay suive parfaitement la base sans désynchronisation ni z-fighting.
	 */
	public void copyPoseFrom(CrocodileModel<?> src) {
		this.ALL2.copyFrom(src.ALL2);
		this.ALL.copyFrom(src.ALL);
		this.body.copyFrom(src.body);
		this.neck.copyFrom(src.neck);
		this.head.copyFrom(src.head);
		this.right_eyeball.copyFrom(src.right_eyeball);
		this.left_eyeball.copyFrom(src.left_eyeball);
		this.mouth.copyFrom(src.mouth);
		this.mouth_down.copyFrom(src.mouth_down);
		this.mouth_up.copyFrom(src.mouth_up);
		this.tail1.copyFrom(src.tail1);
		this.tail2.copyFrom(src.tail2);
		this.tail3.copyFrom(src.tail3);
		this.left_arm.copyFrom(src.left_arm);
		this.left_leg.copyFrom(src.left_leg);
		this.right_leg.copyFrom(src.right_leg);
		this.right_arm.copyFrom(src.right_arm);
	}

	/**
	 * Returns {@code true} on the <em>exact frame</em> a looping walk animation crosses a keyframe time.
	 * Use this to fire one-shot events (sounds, particles) at precise moments of a walk cycle.
	 *
	 * <p>How to find {@code triggerTimeMs}: open Blockbench, look at the keyframe timestamp of the
	 * moment you want (e.g. foot hits the ground), multiply seconds × 1000.</p>
	 *
	 * @param animation     the AnimationDefinition played via {@code animateWalk()}
	 * @param limbSwing     current limbSwing value (first param of setupAnim)
	 * @param speedScale    the {@code maxAnimationCycles} value passed to {@code animateWalk()}
	 * @param triggerTimeMs keyframe time in <strong>milliseconds</strong> to fire at
	 */
	private boolean walkAnimCrossed(AnimationDefinition animation, float limbSwing, float speedScale, long triggerTimeMs) {
		long durationMs = (long)(animation.lengthInSeconds() * 1000f);
		if (durationMs <= 0) return false;

		long cur  = ((long)(limbSwing     * 50f * speedScale)) % durationMs;
		long prev = ((long)(prevLimbSwing * 50f * speedScale)) % durationMs;

		// Normal case: no wrap-around in this frame
		if (prev <= cur) return prev < triggerTimeMs && cur >= triggerTimeMs;
		// Wrap-around: the cycle looped between prev and cur → target in [0, cur] OR in (prev, duration)
		return triggerTimeMs <= cur || triggerTimeMs > prev;
	}
}
