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
import net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity;
import net.tiew.operationWild.entity.client.model.CentipedeModel;
import net.tiew.operationWild.entity.client.render.CentipedeRenderer;
import net.tiew.operationWild.entity.client.skin.CentipedeSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class CentipedeSkinRenderLayer extends RenderLayer<CentipedeEntity, CentipedeModel<CentipedeEntity>> {

    private final Map<ModelLayerLocation, CentipedeModel<CentipedeEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public CentipedeSkinRenderLayer(CentipedeRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       CentipedeEntity centipede,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        CentipedeSkin skin = SkinRegistry.CentipedeSkins.get(centipede.getVariant());

        if (skin.getMode() == CentipedeSkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        CentipedeModel<CentipedeEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(centipede, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, centipede, this.getParentModel());
    }

    private CentipedeModel<CentipedeEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new CentipedeModel<>(context.bakeLayer(l)));
    }
}
