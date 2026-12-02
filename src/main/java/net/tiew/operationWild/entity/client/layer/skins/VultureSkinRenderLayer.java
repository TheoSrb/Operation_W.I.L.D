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
import net.tiew.operationWild.entity.animals.flying.VultureEntity;
import net.tiew.operationWild.entity.client.model.VultureModel;
import net.tiew.operationWild.entity.client.render.VultureRenderer;
import net.tiew.operationWild.entity.client.skin.VultureSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class VultureSkinRenderLayer extends RenderLayer<VultureEntity, VultureModel<VultureEntity>> {

    private final Map<ModelLayerLocation, VultureModel<VultureEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public VultureSkinRenderLayer(VultureRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       VultureEntity vulture,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        VultureSkin skin = SkinRegistry.VultureSkins.get(vulture.getVariant());

        if (skin.getMode() == VultureSkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        VultureModel<VultureEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(vulture, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, vulture, this.getParentModel());
    }

    private VultureModel<VultureEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new VultureModel<>(context.bakeLayer(l)));
    }
}
