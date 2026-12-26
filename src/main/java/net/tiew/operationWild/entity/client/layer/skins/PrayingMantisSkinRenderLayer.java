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
import net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity;
import net.tiew.operationWild.entity.client.model.PrayingMantisModel;
import net.tiew.operationWild.entity.client.render.PrayingMantisRenderer;
import net.tiew.operationWild.entity.client.skin.PrayingMantisSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class PrayingMantisSkinRenderLayer extends RenderLayer<PrayingMantisEntity, PrayingMantisModel<PrayingMantisEntity>> {

    private final Map<ModelLayerLocation, PrayingMantisModel<PrayingMantisEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public PrayingMantisSkinRenderLayer(PrayingMantisRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       PrayingMantisEntity prayingMantis,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        PrayingMantisSkin skin = SkinRegistry.PrayingMantisSkins.get(prayingMantis.getVariant());

        if (skin.getMode() == PrayingMantisSkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        PrayingMantisModel<PrayingMantisEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(prayingMantis, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, prayingMantis, this.getParentModel());
    }

    private PrayingMantisModel<PrayingMantisEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new PrayingMantisModel<>(context.bakeLayer(l)));
    }
}
