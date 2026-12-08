package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.entity.misc.MoleHillEntity;

public class MoleHillRenderer extends EntityRenderer<MoleHillEntity> {

    private static final float[][] MOUNDS = {
            {0f, 0f, 0.62f, 0.26f, 0f},
            {0.04f, -0.03f, 0.42f, 0.42f, 28f},
            {-0.02f, 0.05f, 0.24f, 0.55f, 61f}
    };

    private final BlockRenderDispatcher blockRenderer;

    public MoleHillRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.shadowRadius = 0f;
    }

    @Override
    public void render(MoleHillEntity hill, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        BlockState soil = hill.getSoil();
        if (soil.getRenderShape() != RenderShape.MODEL) return;
        float height = hill.heightScale(partialTicks);
        if (height <= 0.01f) return;
        float size = hill.getSize();

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-hill.getYRot()));
        for (float[] mound : MOUNDS) {
            float width = mound[2] * size;
            float tall = mound[3] * size * 0.55f * height;
            poseStack.pushPose();
            poseStack.translate(mound[0] * size, -0.02f, mound[1] * size);
            poseStack.mulPose(Axis.YP.rotationDegrees(mound[4]));
            poseStack.scale(width, tall, width);
            poseStack.translate(-0.5f, 0f, -0.5f);
            this.blockRenderer.renderSingleBlock(soil, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
        poseStack.popPose();
        super.render(hill, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(MoleHillEntity hill) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
