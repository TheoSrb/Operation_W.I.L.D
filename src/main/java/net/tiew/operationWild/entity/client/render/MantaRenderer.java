package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.aquatic.MantaEntity;
import net.tiew.operationWild.entity.client.layer.MantaLayer;
import net.tiew.operationWild.entity.client.layer.skins.MantaSkinRenderLayer;
import net.tiew.operationWild.entity.client.layer.OWInjuryLayer;
import net.tiew.operationWild.entity.client.model.MantaModel;
import net.tiew.operationWild.entity.client.skin.MantaSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class MantaRenderer extends OWEntityRenderer<MantaEntity, MantaModel<MantaEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, MantaModel<MantaEntity>> modelCache = new HashMap<>();

    public MantaRenderer(EntityRendererProvider.Context context) {
        super(context, new MantaModel<>(context.bakeLayer(MantaModel.LAYER_LOCATION)), 0.9f);
        this.context = context;
        this.addLayer(new MantaLayer(this));
        this.addLayer(new OWInjuryLayer<>(this, "manta"));
        this.addLayer(new MantaSkinRenderLayer(this, context));
    }

    @Override
    public ResourceLocation getTextureLocation(MantaEntity manta) {
        MantaSkin skin = SkinRegistry.MantaSkins.get(manta.getVariant());
        if (skin.getMode() == MantaSkin.Mode.OVERLAY) {
            return SkinRegistry.MantaSkins.get(manta.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(MantaEntity manta, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        MantaSkin skin = SkinRegistry.MantaSkins.get(manta.getVariant());
        this.model = skin.getMode() == MantaSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(MantaModel.LAYER_LOCATION))
                : getOrBakeModel(MantaModel.LAYER_LOCATION);

        this.model.externalRiderPitch = manta.getRidePitch(partialTicks);
        this.model.externalBankRoll = manta.getBankRoll(partialTicks);

        super.render(manta, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private MantaModel<MantaEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new MantaModel<>(context.bakeLayer(l)));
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
