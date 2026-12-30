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
import net.tiew.operationWild.entity.misc.SeaCrawlerEntity;

public class SeaCrawlerModel<T extends SeaCrawlerEntity> extends HierarchicalModel<T> implements SubmarineModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "seacrawler"), "main");

    private final ModelPart ALL2;
    private final ModelPart ALL;
    private final ModelPart cabin;
    private final ModelPart back_screw_3;
    private final ModelPart chair;
    private final ModelPart back_screw_1;
    private final ModelPart back_screw_2;
    private final ModelPart back_screw_4;
    private float propeller;

    public SeaCrawlerModel(ModelPart root) {
        this.ALL2 = root.getChild("ALL2");
        this.ALL = this.ALL2.getChild("ALL");
        this.cabin = this.ALL.getChild("cabin");
        this.back_screw_3 = this.cabin.getChild("back_screw_3");
        this.chair = this.cabin.getChild("chair");
        this.back_screw_1 = this.ALL.getChild("back_screw_1");
        this.back_screw_2 = this.ALL.getChild("back_screw_2");
        this.back_screw_4 = this.ALL.getChild("back_screw_4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition ALL2 = partdefinition.addOrReplaceChild("ALL2", CubeListBuilder.create(), PartPose.offset(0.0F, -33.5F, 54.0F));

        PartDefinition ALL = ALL2.addOrReplaceChild("ALL", CubeListBuilder.create(), PartPose.offset(0.0F, 57.5F, -54.0F));

        PartDefinition cabin = ALL.addOrReplaceChild("cabin", CubeListBuilder.create().texOffs(38, 38).addBox(-22.0F, -51.0F, -1.0F, 51.0F, 51.0F, 67.0F, new CubeDeformation(0.0F))
        .texOffs(337, 433).addBox(-19.0F, -48.0F, 66.025F, 33.0F, 33.0F, 28.0F, new CubeDeformation(0.0F))
        .texOffs(466, 489).addBox(-9.5F, -38.5F, 94.025F, 13.0F, 13.0F, 10.0F, new CubeDeformation(0.0F))
        .texOffs(380, 214).addBox(38.0F, -28.0F, 61.0F, 7.0F, 7.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(380, 214).addBox(19.0F, -10.0F, 66.0F, 7.0F, 7.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(380, 214).addBox(1.0F, 10.0F, 61.0F, 7.0F, 7.0F, 6.0F, new CubeDeformation(0.0F))
        .texOffs(116, 297).addBox(-9.0F, -54.0F, 18.0F, 21.0F, 3.0F, 20.0F, new CubeDeformation(0.0F))
        .texOffs(412, 0).addBox(-8.0F, 0.025F, 18.0F, 24.0F, 26.0F, 26.0F, new CubeDeformation(0.0F))
        .texOffs(73, 416).addBox(-5.0F, 4.025F, -14.0F, 18.0F, 18.0F, 75.0F, new CubeDeformation(0.0F))
        .texOffs(412, 0).addBox(29.025F, -38.0F, 18.0F, 24.0F, 26.0F, 26.0F, new CubeDeformation(0.0F))
        .texOffs(73, 416).addBox(32.0F, -34.0F, -14.0F, 18.0F, 18.0F, 75.0F, new CubeDeformation(0.0F))
        .texOffs(0, 156).addBox(-19.0F, -48.0F, -21.0F, 45.0F, 45.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-20.5F, -20.0F, -27.0F, 0.0F, 0.0F, 0.7854F));

        PartDefinition cube_r1 = cabin.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(116, 297).addBox(-10.0F, -54.0F, 18.0F, 21.0F, 3.0F, 20.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(29.0F, -26.0F, 0.0F, 0.0F, 0.0F, -1.5708F));

        PartDefinition cube_r2 = cabin.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(292, 399).addBox(-23.0F, -63.0F, -7.0F, 5.0F, 5.0F, 12.0F, new CubeDeformation(0.0F))
        .texOffs(344, 405).addBox(-23.0F, -63.0F, 5.0F, 5.0F, 13.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(30.0F, -28.0F, 6.0F, 0.0F, 0.0F, -0.7854F));

        PartDefinition back_screw_3 = cabin.addOrReplaceChild("back_screw_3", CubeListBuilder.create().texOffs(494, 243).addBox(-3.0F, -32.0F, -2.0F, 5.0F, 25.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, -31.5F, 99.025F));

        PartDefinition cube_r3 = back_screw_3.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(494, 243).addBox(-11.0F, -68.0F, 102.0F, 5.0F, 25.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-37.0F, 8.0F, -104.0F, 0.0F, 0.0F, 1.5708F));

        PartDefinition cube_r4 = back_screw_3.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(494, 243).addBox(-11.0F, -68.0F, 102.0F, 5.0F, 25.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.0F, -37.0F, -104.0F, 0.0F, 0.0F, -3.1416F));

        PartDefinition cube_r5 = back_screw_3.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(494, 243).addBox(-11.0F, -68.0F, 102.0F, 5.0F, 25.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(36.0F, -9.0F, -104.0F, 0.0F, 0.0F, -1.5708F));

        PartDefinition chair = cabin.addOrReplaceChild("chair", CubeListBuilder.create().texOffs(353, 314).addBox(6.0F, -22.0F, -1.0F, 19.0F, 19.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, 0.0F, 0.025F));

        PartDefinition cube_r6 = chair.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(0, 261).addBox(-25.0F, -29.0F, 11.0F, 24.0F, 20.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(0, 363).addBox(-1.0F, -29.0F, -1.0F, 4.0F, 20.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, -0.025F, 0.0F, 0.0F, 0.7854F));

        PartDefinition cube_r7 = chair.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(269, 344).addBox(23.0F, -22.0F, -1.0F, 2.0F, 17.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.0F, 16.0F, 3.0F, 0.0F, 0.0F, -0.7854F));

        PartDefinition cube_r8 = chair.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(261, 344).addBox(23.0F, -22.0F, -1.0F, 2.0F, 17.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(10.0F, 0.0F, 3.0F, 0.0F, 0.0F, -0.7854F));

        PartDefinition back_screw_1 = ALL.addOrReplaceChild("back_screw_1", CubeListBuilder.create(), PartPose.offset(-26.5F, -7.0F, 38.0F));

        PartDefinition cube_r9 = back_screw_1.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(350, 64).addBox(-23.0F, -51.0F, 81.0F, 20.0F, 20.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-19.8F, 38.2F, -81.0F, 0.0F, 0.0F, 0.7854F));

        PartDefinition back_screw_2 = ALL.addOrReplaceChild("back_screw_2", CubeListBuilder.create(), PartPose.offset(26.0F, -7.5F, 38.0F));

        PartDefinition cube_r10 = back_screw_2.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(350, 64).addBox(-23.0F, -51.0F, 81.0F, 20.0F, 20.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-19.8F, 38.2F, -81.0F, 0.0F, 0.0F, 0.7854F));

        PartDefinition back_screw_4 = ALL.addOrReplaceChild("back_screw_4", CubeListBuilder.create(), PartPose.offset(0.0F, -8.0F, 43.0F));

        PartDefinition cube_r11 = back_screw_4.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(350, 64).addBox(-23.0F, -51.0F, 81.0F, 20.0F, 20.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-19.8F, 38.2F, -81.0F, 0.0F, 0.0F, 0.7854F));

        return LayerDefinition.create(meshdefinition, 512, 512);
    }

    @Override
    public void setPropeller(float angle) {
        this.propeller = angle;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.back_screw_3.zRot += this.propeller * 0.6f;
        this.back_screw_1.zRot += this.propeller;
        this.back_screw_2.zRot -= this.propeller;
        this.back_screw_4.zRot += this.propeller * 0.85f;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.ALL2.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }

    public void setRepair(float progress) {
        this.back_screw_1.visible = progress >= 0.4F;
        this.back_screw_3.visible = progress >= 0.8F;
    }

    @Override
    public ModelPart root() {
        return this.ALL2;
    }
}
