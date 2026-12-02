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
import net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity;
import net.tiew.operationWild.entity.client.model.RhinocerosModel;
import net.tiew.operationWild.entity.client.render.RhinocerosRenderer;
import net.tiew.operationWild.entity.client.skin.RhinocerosSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class RhinocerosSkinRenderLayer extends RenderLayer<RhinocerosEntity, RhinocerosModel<RhinocerosEntity>> {

    private final Map<ModelLayerLocation, RhinocerosModel<RhinocerosEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public RhinocerosSkinRenderLayer(RhinocerosRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       RhinocerosEntity rhinoceros,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        RhinocerosSkin skin = SkinRegistry.RhinocerosSkins.get(rhinoceros.getVariant());

        if (skin.getMode() == RhinocerosSkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        RhinocerosModel<RhinocerosEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(rhinoceros, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, rhinoceros, this.getParentModel());
    }

    private RhinocerosModel<RhinocerosEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new RhinocerosModel<>(context.bakeLayer(l)));
    }
}
