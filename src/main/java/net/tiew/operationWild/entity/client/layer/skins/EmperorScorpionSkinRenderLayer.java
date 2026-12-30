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
import net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity;
import net.tiew.operationWild.entity.client.model.EmperorScorpionModel;
import net.tiew.operationWild.entity.client.render.EmperorScorpionRenderer;
import net.tiew.operationWild.entity.client.skin.EmperorScorpionSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class EmperorScorpionSkinRenderLayer extends RenderLayer<EmperorScorpionEntity, EmperorScorpionModel<EmperorScorpionEntity>> {

    private final Map<ModelLayerLocation, EmperorScorpionModel<EmperorScorpionEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public EmperorScorpionSkinRenderLayer(EmperorScorpionRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       EmperorScorpionEntity emperorScorpion,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        EmperorScorpionSkin skin = SkinRegistry.EmperorScorpionSkins.get(emperorScorpion.getVariant());

        if (skin.getMode() == EmperorScorpionSkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        EmperorScorpionModel<EmperorScorpionEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(emperorScorpion, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, emperorScorpion, this.getParentModel());
    }

    private EmperorScorpionModel<EmperorScorpionEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new EmperorScorpionModel<>(context.bakeLayer(l)));
    }
}
