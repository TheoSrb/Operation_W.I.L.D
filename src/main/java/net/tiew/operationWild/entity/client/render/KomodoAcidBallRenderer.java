package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.model.KomodoAcidBallModel;
import net.tiew.operationWild.entity.misc.KomodoAcidBallEntity;
import net.tiew.operationWild.entity.client.skin.OWSkinFxTextures;

public class KomodoAcidBallRenderer extends EntityRenderer<KomodoAcidBallEntity> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/komodo_dragon/komodo_acid_ball.png");
    private static final int GLOW_LIGHT = 0xF000F0;
    private static final int SHELL_COLOR = 0xB8FFFFFF;

    private final KomodoAcidBallModel model;

    public KomodoAcidBallRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new KomodoAcidBallModel(context.bakeLayer(KomodoAcidBallModel.LAYER_LOCATION));
        this.shadowRadius = 0.15f;
    }

    @Override
    public void render(KomodoAcidBallEntity entity, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(0.0, entity.getBbHeight() * 0.5, 0.0);
        float wobble = entity.wobble(partialTick);
        poseStack.scale(wobble, 2f - wobble, wobble);
        float spin = entity.spin(partialTick);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        poseStack.mulPose(Axis.XP.rotationDegrees(spin * 0.6f));

        ResourceLocation texture = OWSkinFxTextures.of(entity, TEXTURE);
        this.model.renderCore(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), GLOW_LIGHT, OverlayTexture.NO_OVERLAY, -1);
        this.model.renderShell(poseStack, buffers.getBuffer(RenderType.entityTranslucent(texture)), GLOW_LIGHT, OverlayTexture.NO_OVERLAY, SHELL_COLOR);
        poseStack.popPose();

        super.render(entity, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(KomodoAcidBallEntity entity) {
        return TEXTURE;
    }
}
