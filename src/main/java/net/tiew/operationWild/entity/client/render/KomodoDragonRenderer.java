package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity;
import net.tiew.operationWild.entity.client.layer.KomodoDragonLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.skins.KomodoDragonSkinRenderLayer;
import net.tiew.operationWild.entity.client.model.KomodoDragonModel;
import net.tiew.operationWild.entity.client.skin.KomodoDragonSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class KomodoDragonRenderer extends OWEntityRenderer<KomodoDragonEntity, KomodoDragonModel<KomodoDragonEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, KomodoDragonModel<KomodoDragonEntity>> modelCache = new HashMap<>();

    public KomodoDragonRenderer(EntityRendererProvider.Context context) {
        super(context, new KomodoDragonModel<>(context.bakeLayer(KomodoDragonModel.LAYER_LOCATION)), 0.8f);
        this.context = context;
        this.addLayer(new KomodoDragonLayer(this));
        this.addLayer(new KomodoDragonSkinRenderLayer(this, context));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(KomodoDragonEntity komodo) {
        KomodoDragonSkin skin = SkinRegistry.KomodoDragonSkins.get(komodo.getVariant());
        if (skin.getMode() == KomodoDragonSkin.Mode.OVERLAY) {
            return SkinRegistry.KomodoDragonSkins.get(komodo.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(KomodoDragonEntity komodo, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        KomodoDragonSkin skin = SkinRegistry.KomodoDragonSkins.get(komodo.getVariant());
        this.model = skin.getMode() == KomodoDragonSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(KomodoDragonModel.LAYER_LOCATION))
                : getOrBakeModel(KomodoDragonModel.LAYER_LOCATION);

        super.render(komodo, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private KomodoDragonModel<KomodoDragonEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new KomodoDragonModel<>(context.bakeLayer(l)));
    }

    @Override
    public double distanceToShowRealInfos() {
        return 3;
    }

    @Override
    public double infosUpOffset() {
        return -0.45;
    }
}
