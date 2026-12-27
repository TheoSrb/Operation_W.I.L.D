package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity;
import net.tiew.operationWild.entity.client.model.GoblinSharkModel;
import net.tiew.operationWild.entity.client.render.GoblinSharkRenderer;

public class GoblinSharkLayer extends RenderLayer<GoblinSharkEntity, GoblinSharkModel<GoblinSharkEntity>> {

    private static final ResourceLocation SADDLE_TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/goblin_shark/goblin_shark_saddle.png");

    public GoblinSharkLayer(GoblinSharkRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, GoblinSharkEntity shark,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (!shark.isSaddled()) return;
        this.getParentModel().renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutout(SADDLE_TEXTURE)), packedLight, OverlayTexture.NO_OVERLAY, -1);
    }
}
