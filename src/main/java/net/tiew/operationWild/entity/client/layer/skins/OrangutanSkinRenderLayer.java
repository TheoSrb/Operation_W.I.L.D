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
import net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity;
import net.tiew.operationWild.entity.client.model.OrangutanModel;
import net.tiew.operationWild.entity.client.render.OrangutanRenderer;
import net.tiew.operationWild.entity.client.skin.OrangutanSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class OrangutanSkinRenderLayer extends RenderLayer<OrangutanEntity, OrangutanModel<OrangutanEntity>> {

    private final Map<ModelLayerLocation, OrangutanModel<OrangutanEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public OrangutanSkinRenderLayer(OrangutanRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       OrangutanEntity orangutan,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        OrangutanSkin skin = SkinRegistry.OrangutanSkins.get(orangutan.getVariant());

        if (skin.getMode() == OrangutanSkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        OrangutanModel<OrangutanEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(orangutan, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, orangutan, this.getParentModel());
    }

    private OrangutanModel<OrangutanEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new OrangutanModel<>(context.bakeLayer(l)));
    }
}
