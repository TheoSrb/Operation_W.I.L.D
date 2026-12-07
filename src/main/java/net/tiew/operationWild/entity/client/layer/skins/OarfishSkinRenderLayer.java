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
import net.tiew.operationWild.entity.animals.aquatic.OarfishEntity;
import net.tiew.operationWild.entity.client.model.OarfishModel;
import net.tiew.operationWild.entity.client.render.OarfishRenderer;
import net.tiew.operationWild.entity.client.skin.OarfishSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class OarfishSkinRenderLayer extends RenderLayer<OarfishEntity, OarfishModel<OarfishEntity>> {

    private final Map<ModelLayerLocation, OarfishModel<OarfishEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public OarfishSkinRenderLayer(OarfishRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       OarfishEntity oarfish,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        OarfishSkin skin = SkinRegistry.OarfishSkins.get(oarfish.getVariant());

        if (skin.getMode() == OarfishSkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        OarfishModel<OarfishEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(oarfish, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, oarfish, this.getParentModel());
    }

    private OarfishModel<OarfishEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new OarfishModel<>(context.bakeLayer(l)));
    }
}
