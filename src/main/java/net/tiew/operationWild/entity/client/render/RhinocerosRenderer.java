package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity;
import net.tiew.operationWild.entity.client.layer.RhinocerosLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.skins.RhinocerosSkinRenderLayer;
import net.tiew.operationWild.entity.client.model.RhinocerosModel;
import net.tiew.operationWild.entity.client.skin.RhinocerosSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class RhinocerosRenderer extends OWEntityRenderer<RhinocerosEntity, RhinocerosModel<RhinocerosEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, RhinocerosModel<RhinocerosEntity>> modelCache = new HashMap<>();

    public RhinocerosRenderer(EntityRendererProvider.Context context) {
        super(context, new RhinocerosModel<>(context.bakeLayer(RhinocerosModel.LAYER_LOCATION)), 1.1f);
        this.context = context;
        this.addLayer(new RhinocerosLayer(this));
        this.addLayer(new RhinocerosSkinRenderLayer(this, context));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(RhinocerosEntity rhinoceros) {
        RhinocerosSkin skin = SkinRegistry.RhinocerosSkins.get(rhinoceros.getVariant());
        if (skin.getMode() == RhinocerosSkin.Mode.OVERLAY) {
            return SkinRegistry.RhinocerosSkins.get(rhinoceros.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(RhinocerosEntity rhinoceros, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        RhinocerosSkin skin = SkinRegistry.RhinocerosSkins.get(rhinoceros.getVariant());
        this.model = skin.getMode() == RhinocerosSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(RhinocerosModel.LAYER_LOCATION))
                : getOrBakeModel(RhinocerosModel.LAYER_LOCATION);

        this.model.externalBankRoll = rhinoceros.getBankRoll(partialTicks);

        super.render(rhinoceros, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private RhinocerosModel<RhinocerosEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new RhinocerosModel<>(context.bakeLayer(l)));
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
