package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity;
import net.tiew.operationWild.entity.client.layer.OrangutanLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.skins.OrangutanSkinRenderLayer;
import net.tiew.operationWild.entity.client.model.OrangutanModel;
import net.tiew.operationWild.entity.client.skin.OrangutanSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class OrangutanRenderer extends OWEntityRenderer<OrangutanEntity, OrangutanModel<OrangutanEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, OrangutanModel<OrangutanEntity>> modelCache = new HashMap<>();

    public OrangutanRenderer(EntityRendererProvider.Context context) {
        super(context, new OrangutanModel<>(context.bakeLayer(OrangutanModel.LAYER_LOCATION)), 0.95f);
        this.context = context;
        this.addLayer(new OrangutanLayer(this));
        this.addLayer(new OrangutanSkinRenderLayer(this, context));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(OrangutanEntity orangutan) {
        OrangutanSkin skin = SkinRegistry.OrangutanSkins.get(orangutan.getVariant());
        if (skin.getMode() == OrangutanSkin.Mode.OVERLAY) {
            return SkinRegistry.OrangutanSkins.get(orangutan.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(OrangutanEntity orangutan, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        OrangutanSkin skin = SkinRegistry.OrangutanSkins.get(orangutan.getVariant());
        this.model = skin.getMode() == OrangutanSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(OrangutanModel.LAYER_LOCATION))
                : getOrBakeModel(OrangutanModel.LAYER_LOCATION);

        this.model.externalBankRoll = orangutan.getBankRoll(partialTicks);
        this.model.prepareMouthItem(orangutan, bufferSource);

        super.render(orangutan, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private OrangutanModel<OrangutanEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new OrangutanModel<>(context.bakeLayer(l)));
    }

    @Override
    public double distanceToShowRealInfos() {
        return 5;
    }

    @Override
    public double infosUpOffset() {
        return 0.1;
    }
}
