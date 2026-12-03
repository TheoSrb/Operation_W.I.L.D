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
import net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity;
import net.tiew.operationWild.entity.client.model.HammerheadSharkModel;
import net.tiew.operationWild.entity.client.render.HammerheadSharkRenderer;
import net.tiew.operationWild.entity.client.skin.HammerheadSharkSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class HammerheadSharkSkinRenderLayer extends RenderLayer<HammerheadSharkEntity, HammerheadSharkModel<HammerheadSharkEntity>> {

    private final Map<ModelLayerLocation, HammerheadSharkModel<HammerheadSharkEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public HammerheadSharkSkinRenderLayer(HammerheadSharkRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       HammerheadSharkEntity shark,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        HammerheadSharkSkin skin = SkinRegistry.HammerheadSharkSkins.get(shark.getVariant());

        if (skin.getMode() == HammerheadSharkSkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        HammerheadSharkModel<HammerheadSharkEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(shark, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, shark, this.getParentModel());
    }

    private HammerheadSharkModel<HammerheadSharkEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new HammerheadSharkModel<>(context.bakeLayer(l)));
    }
}
