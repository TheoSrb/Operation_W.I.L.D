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
import net.tiew.operationWild.entity.animals.terrestrial.MooseEntity;
import net.tiew.operationWild.entity.client.model.MooseModel;
import net.tiew.operationWild.entity.client.render.MooseRenderer;
import net.tiew.operationWild.entity.client.skin.MooseSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class MooseSkinRenderLayer extends RenderLayer<MooseEntity, MooseModel<MooseEntity>> {

    private final Map<ModelLayerLocation, MooseModel<MooseEntity>> modelCache = new HashMap<>();
    private final EntityRendererProvider.Context context;

    public MooseSkinRenderLayer(MooseRenderer renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.context = context;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       MooseEntity moose,
                       float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {

        MooseSkin skin = SkinRegistry.MooseSkins.get(moose.getVariant());

        if (skin.getMode() == MooseSkin.Mode.OVERLAY) {
            skin.getModelLayer().ifPresent(layer ->
                    skin.getOverlayTexture().ifPresent(overlayTex -> {
                        MooseModel<MooseEntity> overlayModel = getOrBakeModel(layer);
                        overlayModel.copyPoseFrom(this.getParentModel());

                        RenderType renderType = RenderType.entityTranslucent(overlayTex);
                        VertexConsumer vc = bufferSource.getBuffer(renderType);
                        overlayModel.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
                    })
            );
        }

        int packedOverlay = LivingEntityRenderer.getOverlayCoords(moose, 0.0f);
        skin.renderExtraLayers(poseStack, bufferSource, packedLight, packedOverlay, moose, this.getParentModel());
    }

    private MooseModel<MooseEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new MooseModel<>(context.bakeLayer(l)));
    }
}
