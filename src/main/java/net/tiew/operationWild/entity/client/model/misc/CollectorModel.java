package net.tiew.operationWild.entity.client.model.misc;

import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.CollectorEntity;

public class CollectorModel extends VillagerModel<CollectorEntity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "collector"), "main");

    public CollectorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = VillagerModel.createBodyModel();
        mesh.getRoot().getChild("body").addOrReplaceChild("pack", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-4.0F, 1.0F, 3.5F, 8.0F, 10.0F, 4.0F)
                .texOffs(64, 16).addBox(-5.0F, -2.0F, 3.5F, 10.0F, 3.0F, 3.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }
}
