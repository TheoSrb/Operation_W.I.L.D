package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.terrestrial.BuffaloEntity;
import net.tiew.operationWild.entity.client.layer.BuffaloLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.skins.BuffaloSkinRenderLayer;
import net.tiew.operationWild.entity.client.model.BuffaloModel;
import net.tiew.operationWild.entity.client.skin.BuffaloSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class BuffaloRenderer extends OWEntityRenderer<BuffaloEntity, BuffaloModel<BuffaloEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, BuffaloModel<BuffaloEntity>> modelCache = new HashMap<>();

    public BuffaloRenderer(EntityRendererProvider.Context context) {
        super(context, new BuffaloModel<>(context.bakeLayer(BuffaloModel.LAYER_LOCATION)), 1.0f);
        this.context = context;
        this.addLayer(new BuffaloLayer(this));
        this.addLayer(new BuffaloSkinRenderLayer(this, context));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(BuffaloEntity buffalo) {
        BuffaloSkin skin = SkinRegistry.BuffaloSkins.get(buffalo.getVariant());
        if (skin.getMode() == BuffaloSkin.Mode.OVERLAY) {
            return SkinRegistry.BuffaloSkins.get(buffalo.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(BuffaloEntity buffalo, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        BuffaloSkin skin = SkinRegistry.BuffaloSkins.get(buffalo.getVariant());
        this.model = skin.getMode() == BuffaloSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(BuffaloModel.LAYER_LOCATION))
                : getOrBakeModel(BuffaloModel.LAYER_LOCATION);

        super.render(buffalo, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private BuffaloModel<BuffaloEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new BuffaloModel<>(context.bakeLayer(l)));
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
