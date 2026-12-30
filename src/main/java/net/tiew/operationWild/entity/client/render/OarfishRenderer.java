package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.aquatic.OarfishEntity;
import net.tiew.operationWild.entity.client.layer.OarfishLayer;
import net.tiew.operationWild.entity.client.layer.skins.OarfishSkinRenderLayer;
import net.tiew.operationWild.entity.client.layer.OWInjuryLayer;
import net.tiew.operationWild.entity.client.model.OarfishModel;
import net.tiew.operationWild.entity.client.skin.OarfishSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class OarfishRenderer extends OWEntityRenderer<OarfishEntity, OarfishModel<OarfishEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, OarfishModel<OarfishEntity>> modelCache = new HashMap<>();

    public OarfishRenderer(EntityRendererProvider.Context context) {
        super(context, new OarfishModel<>(context.bakeLayer(OarfishModel.LAYER_LOCATION)), 0.7f);
        this.context = context;
        this.addLayer(new OarfishLayer(this));
        this.addLayer(new OWInjuryLayer<>(this, "oarfish"));
        this.addLayer(new OarfishSkinRenderLayer(this, context));
    }

    @Override
    public ResourceLocation getTextureLocation(OarfishEntity oarfish) {
        OarfishSkin skin = SkinRegistry.OarfishSkins.get(oarfish.getVariant());
        if (skin.getMode() == OarfishSkin.Mode.OVERLAY) {
            return SkinRegistry.OarfishSkins.get(oarfish.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(OarfishEntity oarfish, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        OarfishSkin skin = SkinRegistry.OarfishSkins.get(oarfish.getVariant());
        this.model = skin.getMode() == OarfishSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(OarfishModel.LAYER_LOCATION))
                : getOrBakeModel(OarfishModel.LAYER_LOCATION);

        this.model.externalRiderPitch = oarfish.getRidePitch(partialTicks);
        this.model.externalBankRoll = oarfish.getBankRoll(partialTicks);

        super.render(oarfish, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private OarfishModel<OarfishEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new OarfishModel<>(context.bakeLayer(l)));
    }

    @Override
    public double distanceToShowRealInfos() {
        return 6;
    }

    @Override
    public double infosUpOffset() {
        return 0.4;
    }
}
