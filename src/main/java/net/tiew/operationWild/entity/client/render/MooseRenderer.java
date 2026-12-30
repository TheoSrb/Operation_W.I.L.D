package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.terrestrial.MooseEntity;
import net.tiew.operationWild.entity.client.layer.MooseLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.skins.MooseSkinRenderLayer;
import net.tiew.operationWild.entity.client.model.MooseModel;
import net.tiew.operationWild.entity.client.skin.MooseSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class MooseRenderer extends OWEntityRenderer<MooseEntity, MooseModel<MooseEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, MooseModel<MooseEntity>> modelCache = new HashMap<>();

    public MooseRenderer(EntityRendererProvider.Context context) {
        super(context, new MooseModel<>(context.bakeLayer(MooseModel.LAYER_LOCATION)), 1.0f);
        this.context = context;
        this.addLayer(new MooseLayer(this));
        this.addLayer(new MooseSkinRenderLayer(this, context));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(MooseEntity moose) {
        MooseSkin skin = SkinRegistry.MooseSkins.get(moose.getVariant());
        if (skin.getMode() == MooseSkin.Mode.OVERLAY) {
            return SkinRegistry.MooseSkins.get(moose.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(MooseEntity moose, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        MooseSkin skin = SkinRegistry.MooseSkins.get(moose.getVariant());
        this.model = skin.getMode() == MooseSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(MooseModel.LAYER_LOCATION))
                : getOrBakeModel(MooseModel.LAYER_LOCATION);

        super.render(moose, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private MooseModel<MooseEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new MooseModel<>(context.bakeLayer(l)));
    }

    @Override
    public double distanceToShowRealInfos() {
        return 4;
    }

    @Override
    public double infosUpOffset() {
        return 0.6;
    }
}
