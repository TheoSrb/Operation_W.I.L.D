package net.tiew.operationWild.entity.client.model;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;

public final class SeaTitanDartModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "seatitan_dart"), "main");

    private SeaTitanDartModel() {
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("ALL", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -4.0F, 3.0F, 3.0F, 7.0F, new CubeDeformation(0.0F))
        .texOffs(20, 0).addBox(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
        .texOffs(20, 6).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
        .texOffs(0, 11).addBox(-1.0F, -1.0F, 3.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
        .texOffs(8, 11).addBox(-3.5F, 0.0F, 3.0F, 7.0F, 0.0F, 5.0F, new CubeDeformation(0.01F))
        .texOffs(0, 18).addBox(0.0F, -3.5F, 3.0F, 0.0F, 7.0F, 5.0F, new CubeDeformation(0.01F)), PartPose.ZERO);

        return LayerDefinition.create(meshdefinition, 32, 32);
    }
}
