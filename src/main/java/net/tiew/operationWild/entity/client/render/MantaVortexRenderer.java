package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.model.MantaVortexModel;
import net.tiew.operationWild.entity.misc.MantaVortexEntity;
import net.tiew.operationWild.entity.client.skin.OWSkinFxTextures;

public class MantaVortexRenderer extends EntityRenderer<MantaVortexEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/manta/manta_vortex.png");

    private static final float SCROLL = 0.03f;

    private final MantaVortexModel model;

    public MantaVortexRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new MantaVortexModel(context.bakeLayer(MantaVortexModel.LAYER_LOCATION));
        this.shadowRadius = 0f;
    }

    @Override
    public void render(MantaVortexEntity vortex, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (vortex.getPhase() == MantaVortexEntity.PHASE_BURST) return;
        float height = vortex.getVortexHeight() / MantaVortexEntity.MODEL_HEIGHT;
        float reach = (float) MantaVortexEntity.reachScale(vortex.getVortexHeight());

        poseStack.pushPose();
        poseStack.scale(reach * MantaVortexModel.SCALE, -height * MantaVortexModel.SCALE, reach * MantaVortexModel.SCALE);
        float age = vortex.tickCount + partialTick;
        this.model.setupAnim(vortex, 0f, 0f, age, 0f, 0f);
        this.model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.breezeWind(OWSkinFxTextures.of(vortex, TEXTURE), age * SCROLL % 1f, 0f)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        poseStack.popPose();
        super.render(vortex, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(MantaVortexEntity vortex) {
        return TEXTURE;
    }
}
