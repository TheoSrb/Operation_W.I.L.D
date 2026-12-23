package net.tiew.operationWild.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SeaWraithEntity;

public class SeaWraithModel<T extends SeaWraithEntity> extends HierarchicalModel<T> implements SubmarineModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "seawraith"), "main");

    private final ModelPart ALL;
    private final ModelPart main_cage;
    private final ModelPart back_screw;
    private final ModelPart back_screw2;
    private float propeller;

    public SeaWraithModel(ModelPart root) {
        this.ALL = root.getChild("ALL");
        this.main_cage = this.ALL.getChild("main_cage");
        this.back_screw = this.main_cage.getChild("back_screw");
        this.back_screw2 = this.main_cage.getChild("back_screw2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL = partdefinition.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, -8.0F, -4.0F));

        PartDefinition main_cage = ALL.addOrReplaceChild("main_cage", CubeListBuilder.create().texOffs(0, 0).addBox(-18.0F, -25.0F, -25.0F, 36.0F, 36.0F, 36.0F, new CubeDeformation(0.0F))
        .texOffs(0, 72).addBox(-15.0F, 6.0F, -13.0F, 30.0F, 26.0F, 36.0F, new CubeDeformation(0.0F))
        .texOffs(41, 163).addBox(-2.0F, 30.0F, -17.0F, 4.0F, 5.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(148, 198).addBox(-14.0F, 6.025F, -11.975F, 28.0F, 7.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(222, 131).addBox(-4.0F, 5.025F, -11.975F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
        .texOffs(216, 167).addBox(-12.0F, 6.025F, -7.975F, 3.0F, 7.0F, 17.0F, new CubeDeformation(0.0F))
        .texOffs(216, 167).mirror().addBox(9.0F, 6.025F, -7.975F, 3.0F, 7.0F, 17.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(40, 204).addBox(-14.0F, 6.0F, -12.025F, 28.0F, 7.0F, 21.0F, new CubeDeformation(0.0F))
        .texOffs(179, 238).addBox(-6.0F, -7.0F, 6.975F, 12.0F, 15.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(2, 242).addBox(-6.0F, 8.0F, -0.025F, 12.0F, 5.0F, 9.0F, new CubeDeformation(0.0F))
        .texOffs(0, 177).addBox(6.0F, 0.0F, -4.025F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(0, 177).mirror().addBox(-8.0F, 0.0F, -4.025F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(144, 26).addBox(-3.0F, 23.0F, 23.0F, 6.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(132, 123).addBox(15.0F, 15.0F, -24.0F, 8.0F, 8.0F, 31.0F, new CubeDeformation(0.0F))
        .texOffs(132, 123).mirror().addBox(-23.0F, 15.0F, -24.0F, 8.0F, 8.0F, 31.0F, new CubeDeformation(0.0F)).mirror(false)
        .texOffs(144, 12).addBox(-4.0F, -1.0F, 34.0F, 8.0F, 8.0F, 5.0F, new CubeDeformation(0.0F))
        .texOffs(132, 72).addBox(-13.0F, -11.0F, 9.0F, 26.0F, 26.0F, 25.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition back_screw = main_cage.addOrReplaceChild("back_screw", CubeListBuilder.create().texOffs(118, 134).addBox(-2.0F, -21.0F, -3.0F, 4.0F, 17.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.0F, 39.0F));

        PartDefinition cube_r1 = back_screw.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(118, 134).addBox(-2.0F, -26.0F, 48.0F, 4.0F, 17.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 0.0F, -51.0F, 0.0F, 0.0F, 1.5708F));

        PartDefinition cube_r2 = back_screw.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(118, 134).addBox(-2.0F, -26.0F, 48.0F, 4.0F, 17.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.0F, -51.0F, 0.0F, 0.0F, -3.1416F));

        PartDefinition cube_r3 = back_screw.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(118, 134).addBox(-2.0F, -26.0F, 48.0F, 4.0F, 17.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, 0.0F, -51.0F, 0.0F, 0.0F, -1.5708F));

        PartDefinition back_screw2 = main_cage.addOrReplaceChild("back_screw2", CubeListBuilder.create().texOffs(216, 236).addBox(-10.0F, -10.0F, 0.0F, 20.0F, 20.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 26.0F, 27.0F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    @Override
    public void setPropeller(float angle) {
        this.propeller = angle;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.back_screw.zRot += this.propeller;
        this.back_screw2.zRot -= this.propeller * 1.3f;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    @Override
    public ModelPart root() {
        return this.ALL;
    }
}
