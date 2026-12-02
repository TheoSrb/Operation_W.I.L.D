package net.tiew.operationWild.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;

public class WalrusIceSpikeModel {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "walrus_ice_spike"), "main");

    private static final int SHARD_COUNT = 5;

    private final ModelPart shell;
    private final ModelPart core;
    private final ModelPart frost;
    private final ModelPart[] shards = new ModelPart[SHARD_COUNT];

    public WalrusIceSpikeModel(ModelPart root) {
        this.shell = root.getChild("shell");
        this.core = root.getChild("core");
        this.frost = root.getChild("frost");
        for (int i = 0; i < SHARD_COUNT; i++) this.shards[i] = this.shell.getChild("shard_" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition shell = root.addOrReplaceChild("shell", CubeListBuilder.create(), PartPose.ZERO);

        shell.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -16.0F, -6.5F, 13.0F, 18.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.03F, 0.3F, 0.02F));
        shell.addOrReplaceChild("mid", CubeListBuilder.create().texOffs(52, 0).addBox(-5.0F, -17.0F, -5.0F, 10.0F, 17.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.4F, -14.0F, -0.4F, -0.06F, 0.75F, 0.03F));
        shell.addOrReplaceChild("top", CubeListBuilder.create().texOffs(92, 0).addBox(-3.5F, -15.0F, -3.5F, 7.0F, 15.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.2F, -28.5F, -1.2F, -0.1F, 0.2F, 0.02F));
        shell.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(92, 24).addBox(-2.0F, -13.0F, -2.0F, 4.0F, 13.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.4F, -41.5F, -2.4F, -0.12F, 0.8F, 0.04F));

        shell.addOrReplaceChild("point", CubeListBuilder.create().texOffs(56, 58).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.9F, -53.6F, -0.9F, -0.14F, 0.3F, 0.05F));

        addFlank(shell, "left_flank", 5.5F, -1.5F, 0.06F, 0.35F, 0.15F);
        addFlank(shell, "right_flank", -5.0F, 2.5F, -0.12F, -0.2F, -0.19F);

        addShard(shell, 0, true, 6.0F, 2.0F, -0.1F, 0.2F, 0.52F);
        addShard(shell, 1, false, -6.5F, -1.5F, -0.15F, -0.3F, -0.5F);
        addShard(shell, 2, true, -1.5F, -6.0F, 0.5F, 0.5F, -0.12F);
        addShard(shell, 3, false, 3.0F, 6.0F, -0.42F, 0.1F, 0.2F);
        addShard(shell, 4, false, 6.0F, -5.0F, 0.34F, 0.4F, 0.4F);

        root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(108, 46).addBox(-2.5F, -40.0F, -2.5F, 5.0F, 40.0F, 5.0F, new CubeDeformation(-0.4F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.04F, 0.5F, 0.01F));

        root.addOrReplaceChild("frost", CubeListBuilder.create().texOffs(0, 100).addBox(-14.0F, 0.0F, -14.0F, 28.0F, 0.0F, 28.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.3F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addFlank(PartDefinition shell, String name, float x, float z, float xRot, float yRot, float zRot) {
        shell.addOrReplaceChild(name, CubeListBuilder.create().texOffs(0, 58).addBox(-3.0F, -22.0F, -3.0F, 6.0F, 24.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(26, 58).addBox(-2.0F, -32.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(44, 58).addBox(-1.0F, -38.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(x, 0.0F, z, xRot, yRot, zRot));
    }

    private static void addShard(PartDefinition shell, int index, boolean large, float x, float z, float xRot, float yRot, float zRot) {
        CubeListBuilder cubes = large
                ? CubeListBuilder.create().texOffs(0, 34).addBox(-2.5F, -14.0F, -2.5F, 5.0F, 16.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(22, 34).addBox(-1.5F, -22.0F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(68, 58).addBox(-0.5F, -27.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
                : CubeListBuilder.create().texOffs(36, 34).addBox(-2.0F, -11.0F, -2.0F, 4.0F, 13.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(54, 34).addBox(-1.0F, -18.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(68, 58).addBox(-0.5F, -22.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F));
        shell.addOrReplaceChild("shard_" + index, cubes, PartPose.offsetAndRotation(x, 0.0F, z, xRot, yRot, zRot));
    }

    public void setup(int variant, float shardRise) {
        for (int i = 0; i < SHARD_COUNT; i++) {
            ModelPart shard = this.shards[i];
            shard.resetPose();
            shard.visible = (i + variant) % SHARD_COUNT != 0;
            shard.xScale = shardRise;
            shard.yScale = shardRise;
            shard.zScale = shardRise;
        }
    }

    public void renderCore(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        this.core.render(poseStack, buffer, light, overlay, color);
    }

    public void renderShell(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        this.shell.render(poseStack, buffer, light, overlay, color);
    }

    public void renderFrost(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        this.frost.render(poseStack, buffer, light, overlay, color);
    }
}
