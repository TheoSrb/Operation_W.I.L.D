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
import net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity;
import net.tiew.operationWild.entity.client.model.SpiderCrabModel;
import net.tiew.operationWild.entity.client.render.SpiderCrabRenderer;
import net.tiew.operationWild.entity.client.skin.SpiderCrabSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class SpiderCrabSkinRenderLayer extends RenderLayer<SpiderCrabEntity, SpiderCrabModel<SpiderCrabEntity>> {

    private final Map<ModelLayerLocation, SpiderCrabModel<SpiderCrabEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public SpiderCrabSkinRenderLayer(SpiderCrabRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       SpiderCrabEntity spiderCrab,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        SpiderCrabSkin skin = SkinRegistry.SpiderCrabSkins.get(spiderCrab.getVariant());

        if (skin.getMode() == SpiderCrabSkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        SpiderCrabModel<SpiderCrabEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(spiderCrab, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, spiderCrab, this.getParentModel());
    }

    private SpiderCrabModel<SpiderCrabEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new SpiderCrabModel<>(context.bakeLayer(l)));
    }
}
