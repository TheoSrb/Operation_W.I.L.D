package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity;
import net.tiew.operationWild.entity.client.layer.SpiderCrabLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.skins.SpiderCrabSkinRenderLayer;
import net.tiew.operationWild.entity.client.model.SpiderCrabModel;
import net.tiew.operationWild.entity.client.skin.SpiderCrabSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class SpiderCrabRenderer extends OWEntityRenderer<SpiderCrabEntity, SpiderCrabModel<SpiderCrabEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, SpiderCrabModel<SpiderCrabEntity>> modelCache = new HashMap<>();

    public SpiderCrabRenderer(EntityRendererProvider.Context context) {
        super(context, new SpiderCrabModel<>(context.bakeLayer(SpiderCrabModel.LAYER_LOCATION)), 0.95f);
        this.context = context;
        this.addLayer(new SpiderCrabLayer(this));
        this.addLayer(new SpiderCrabSkinRenderLayer(this, context));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(SpiderCrabEntity spiderCrab) {
        SpiderCrabSkin skin = SkinRegistry.SpiderCrabSkins.get(spiderCrab.getVariant());
        if (skin.getMode() == SpiderCrabSkin.Mode.OVERLAY) {
            return SkinRegistry.SpiderCrabSkins.get(spiderCrab.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(SpiderCrabEntity spiderCrab, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        SpiderCrabSkin skin = SkinRegistry.SpiderCrabSkins.get(spiderCrab.getVariant());
        this.model = skin.getMode() == SpiderCrabSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(SpiderCrabModel.LAYER_LOCATION))
                : getOrBakeModel(SpiderCrabModel.LAYER_LOCATION);

        super.render(spiderCrab, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private SpiderCrabModel<SpiderCrabEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new SpiderCrabModel<>(context.bakeLayer(l)));
    }

    @Override
    public double distanceToShowRealInfos() {
        return 3;
    }

    @Override
    public double infosUpOffset() {
        return 0.1;
    }
}
