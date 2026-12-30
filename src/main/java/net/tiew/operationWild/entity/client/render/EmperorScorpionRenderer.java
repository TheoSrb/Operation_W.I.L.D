package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity;
import net.tiew.operationWild.entity.client.layer.EmperorScorpionLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.skins.EmperorScorpionSkinRenderLayer;
import net.tiew.operationWild.entity.client.model.EmperorScorpionModel;
import net.tiew.operationWild.entity.client.skin.EmperorScorpionSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class EmperorScorpionRenderer extends OWEntityRenderer<EmperorScorpionEntity, EmperorScorpionModel<EmperorScorpionEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, EmperorScorpionModel<EmperorScorpionEntity>> modelCache = new HashMap<>();

    public EmperorScorpionRenderer(EntityRendererProvider.Context context) {
        super(context, new EmperorScorpionModel<>(context.bakeLayer(EmperorScorpionModel.LAYER_LOCATION)), 0.9f);
        this.context = context;
        this.addLayer(new EmperorScorpionLayer(this));
        this.addLayer(new EmperorScorpionSkinRenderLayer(this, context));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(EmperorScorpionEntity emperorScorpion) {
        EmperorScorpionSkin skin = SkinRegistry.EmperorScorpionSkins.get(emperorScorpion.getVariant());
        if (skin.getMode() == EmperorScorpionSkin.Mode.OVERLAY) {
            return SkinRegistry.EmperorScorpionSkins.get(emperorScorpion.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(EmperorScorpionEntity emperorScorpion, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        EmperorScorpionSkin skin = SkinRegistry.EmperorScorpionSkins.get(emperorScorpion.getVariant());
        this.model = skin.getMode() == EmperorScorpionSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(EmperorScorpionModel.LAYER_LOCATION))
                : getOrBakeModel(EmperorScorpionModel.LAYER_LOCATION);

        super.render(emperorScorpion, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private EmperorScorpionModel<EmperorScorpionEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new EmperorScorpionModel<>(context.bakeLayer(l)));
    }

    @Override
    public double distanceToShowRealInfos() {
        return 3;
    }

    @Override
    public double infosUpOffset() {
        return 0.9;
    }
}
