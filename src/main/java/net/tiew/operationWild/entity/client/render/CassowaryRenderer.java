package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity;
import net.tiew.operationWild.entity.client.layer.CassowaryLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.skins.CassowarySkinRenderLayer;
import net.tiew.operationWild.entity.client.model.CassowaryModel;
import net.tiew.operationWild.entity.client.skin.CassowarySkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class CassowaryRenderer extends OWEntityRenderer<CassowaryEntity, CassowaryModel<CassowaryEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, CassowaryModel<CassowaryEntity>> modelCache = new HashMap<>();

    public CassowaryRenderer(EntityRendererProvider.Context context) {
        super(context, new CassowaryModel<>(context.bakeLayer(CassowaryModel.LAYER_LOCATION)), 0.6f);
        this.context = context;
        this.addLayer(new CassowaryLayer(this));
        this.addLayer(new CassowarySkinRenderLayer(this, context));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(CassowaryEntity cassowary) {
        CassowarySkin skin = SkinRegistry.CassowarySkins.get(cassowary.getVariant());
        if (skin.getMode() == CassowarySkin.Mode.OVERLAY) {
            return SkinRegistry.CassowarySkins.get(cassowary.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(CassowaryEntity cassowary, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        CassowarySkin skin = SkinRegistry.CassowarySkins.get(cassowary.getVariant());
        this.model = skin.getMode() == CassowarySkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(CassowaryModel.LAYER_LOCATION))
                : getOrBakeModel(CassowaryModel.LAYER_LOCATION);

        super.render(cassowary, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private CassowaryModel<CassowaryEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new CassowaryModel<>(context.bakeLayer(l)));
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
