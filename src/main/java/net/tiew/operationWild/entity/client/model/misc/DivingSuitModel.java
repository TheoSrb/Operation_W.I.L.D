package net.tiew.operationWild.entity.client.model.misc;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.tiew.operationWild.OperationWild;

public class DivingSuitModel extends HumanoidModel<LivingEntity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "primitive_diving_suit"), "main");

    private final ModelPart helmet;
    private final ModelPart chestplate;
    private final ModelPart belt;
    private final ModelPart rightArmSleeve;
    private final ModelPart leftArmSleeve;
    private final ModelPart rightLegging;
    private final ModelPart rightBoot;
    private final ModelPart leftLegging;
    private final ModelPart leftBoot;

    public DivingSuitModel(ModelPart root) {
        super(root);
        this.helmet = this.head.getChild("helmet");
        this.chestplate = this.body.getChild("chestplate");
        this.belt = this.body.getChild("belt");
        this.rightArmSleeve = this.rightArm.getChild("right_arm_sleeve");
        this.leftArmSleeve = this.leftArm.getChild("left_arm_sleeve");
        this.rightLegging = this.rightLeg.getChild("right_legging");
        this.rightBoot = this.rightLeg.getChild("right_boot");
        this.leftLegging = this.leftLeg.getChild("left_legging");
        this.leftBoot = this.leftLeg.getChild("left_boot");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);

        head.addOrReplaceChild("helmet", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -11.0F, -6.0F, 12.0F, 10.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(0, 22).addBox(-5.0F, -1.0F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(-0.03F))
                .texOffs(48, 0).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(80, 0).addBox(-4.0F, -10.0F, -7.0F, 8.0F, 8.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(98, 0).addBox(-4.0F, -10.0F, -7.6F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.01F))
                .texOffs(48, 9).addBox(6.0F, -9.0F, -3.0F, 1.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(48, 9).mirror().addBox(-7.0F, -9.0F, -3.0F, 1.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(62, 9).addBox(2.0F, -6.0F, 6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(62, 9).mirror().addBox(-4.0F, -6.0F, 6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.ZERO);

        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);

        body.addOrReplaceChild("chestplate", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 12.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(32, 34).addBox(-7.0F, -1.0F, -4.0F, 14.0F, 4.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(76, 34).addBox(-4.0F, 3.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(40, 22).addBox(-4.0F, 5.0F, -5.0F, 8.0F, 6.0F, 2.0F, new CubeDeformation(0.03F))
                .texOffs(60, 18).addBox(-4.0F, 4.0F, 3.0F, 8.0F, 8.0F, 4.0F, new CubeDeformation(0.03F))
                .texOffs(84, 18).addBox(2.0F, -2.0F, 5.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(84, 18).mirror().addBox(-4.0F, -2.0F, 5.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.ZERO);

        body.addOrReplaceChild("belt", CubeListBuilder.create()
                .texOffs(76, 45).addBox(-5.5F, 10.0F, -3.5F, 11.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));

        rightArm.addOrReplaceChild("right_arm_sleeve", CubeListBuilder.create()
                .texOffs(0, 52).mirror().addBox(-3.5F, -2.5F, -2.5F, 5.0F, 13.0F, 5.0F, new CubeDeformation(0.03F)).mirror(false)
                .texOffs(20, 52).mirror().addBox(-4.0F, 5.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.05F)).mirror(false), PartPose.ZERO);

        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));

        leftArm.addOrReplaceChild("left_arm_sleeve", CubeListBuilder.create()
                .texOffs(0, 52).addBox(-1.5F, -2.5F, -2.5F, 5.0F, 13.0F, 5.0F, new CubeDeformation(0.03F))
                .texOffs(20, 52).addBox(-2.0F, 5.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.05F)), PartPose.ZERO);

        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));

        rightLeg.addOrReplaceChild("right_legging", CubeListBuilder.create()
                .texOffs(44, 52).mirror().addBox(-2.6F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F, new CubeDeformation(0.02F)).mirror(false), PartPose.ZERO);

        rightLeg.addOrReplaceChild("right_boot", CubeListBuilder.create()
                .texOffs(64, 55).mirror().addBox(-3.6F, 5.5F, -3.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.06F)).mirror(false)
                .texOffs(88, 55).mirror().addBox(-3.6F, 9.5F, -5.5F, 6.0F, 3.0F, 9.0F, new CubeDeformation(0.07F)).mirror(false), PartPose.ZERO);

        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));

        leftLeg.addOrReplaceChild("left_legging", CubeListBuilder.create()
                .texOffs(44, 52).addBox(-2.4F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        leftLeg.addOrReplaceChild("left_boot", CubeListBuilder.create()
                .texOffs(64, 55).addBox(-2.4F, 5.5F, -3.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.04F))
                .texOffs(88, 55).addBox(-2.4F, 9.5F, -5.5F, 6.0F, 3.0F, 9.0F, new CubeDeformation(0.05F)), PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }

    public void showOnly(EquipmentSlot slot) {
        this.helmet.visible = slot == EquipmentSlot.HEAD;
        this.chestplate.visible = slot == EquipmentSlot.CHEST;
        this.belt.visible = slot == EquipmentSlot.LEGS;
        this.rightArmSleeve.visible = slot == EquipmentSlot.CHEST;
        this.leftArmSleeve.visible = slot == EquipmentSlot.CHEST;
        this.rightLegging.visible = slot == EquipmentSlot.LEGS;
        this.rightBoot.visible = slot == EquipmentSlot.FEET;
        this.leftLegging.visible = slot == EquipmentSlot.LEGS;
        this.leftBoot.visible = slot == EquipmentSlot.FEET;
    }
}
