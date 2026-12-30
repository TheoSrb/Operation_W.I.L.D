package net.tiew.operationWild.entity.client.layer.skins;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity;
import net.tiew.operationWild.entity.client.model.BuffaloModel;
import net.tiew.operationWild.entity.client.render.BuffaloRenderer;
import net.tiew.operationWild.entity.client.skin.BuffaloSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class BuffaloSkinRenderLayer extends RenderLayer<BuffaloEntity, BuffaloModel<BuffaloEntity>> {

    private final Map<ModelLayerLocation, BuffaloModel<BuffaloEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public BuffaloSkinRenderLayer(BuffaloRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       BuffaloEntity buffalo,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        BuffaloSkin skin = SkinRegistry.BuffaloSkins.get(buffalo.getVariant());

        if (skin.getMode() == BuffaloSkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        BuffaloModel<BuffaloEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(buffalo, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, buffalo, this.getParentModel());
    }

    private BuffaloModel<BuffaloEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new BuffaloModel<>(context.bakeLayer(l)));
    }
}
