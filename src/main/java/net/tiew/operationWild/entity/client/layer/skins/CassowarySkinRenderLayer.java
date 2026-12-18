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
import net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity;
import net.tiew.operationWild.entity.client.model.CassowaryModel;
import net.tiew.operationWild.entity.client.render.CassowaryRenderer;
import net.tiew.operationWild.entity.client.skin.CassowarySkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class CassowarySkinRenderLayer extends RenderLayer<CassowaryEntity, CassowaryModel<CassowaryEntity>> {

    private final Map<ModelLayerLocation, CassowaryModel<CassowaryEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public CassowarySkinRenderLayer(CassowaryRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       CassowaryEntity cassowary,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        CassowarySkin skin = SkinRegistry.CassowarySkins.get(cassowary.getVariant());

        if (skin.getMode() == CassowarySkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        CassowaryModel<CassowaryEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(cassowary, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, cassowary, this.getParentModel());
    }

    private CassowaryModel<CassowaryEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new CassowaryModel<>(context.bakeLayer(l)));
    }
}
