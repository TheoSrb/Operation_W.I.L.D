package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity;
import net.tiew.operationWild.entity.client.layer.HammerheadSharkLayer;
import net.tiew.operationWild.entity.client.layer.skins.HammerheadSharkSkinRenderLayer;
import net.tiew.operationWild.entity.client.layer.OWInjuryLayer;
import net.tiew.operationWild.entity.client.model.HammerheadSharkModel;
import net.tiew.operationWild.entity.client.skin.HammerheadSharkSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class HammerheadSharkRenderer extends OWEntityRenderer<HammerheadSharkEntity, HammerheadSharkModel<HammerheadSharkEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, HammerheadSharkModel<HammerheadSharkEntity>> modelCache = new HashMap<>();

    public HammerheadSharkRenderer(EntityRendererProvider.Context context) {
        super(context, new HammerheadSharkModel<>(context.bakeLayer(HammerheadSharkModel.LAYER_LOCATION)), 0.9f);
        this.context = context;
        this.addLayer(new HammerheadSharkLayer(this));
        this.addLayer(new OWInjuryLayer<>(this, "hammerhead_shark"));
        this.addLayer(new HammerheadSharkSkinRenderLayer(this, context));
    }

    @Override
    public ResourceLocation getTextureLocation(HammerheadSharkEntity shark) {
        HammerheadSharkSkin skin = SkinRegistry.HammerheadSharkSkins.get(shark.getVariant());
        if (skin.getMode() == HammerheadSharkSkin.Mode.OVERLAY) {
            return SkinRegistry.HammerheadSharkSkins.get(shark.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(HammerheadSharkEntity shark, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        HammerheadSharkSkin skin = SkinRegistry.HammerheadSharkSkins.get(shark.getVariant());
        this.model = skin.getMode() == HammerheadSharkSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(HammerheadSharkModel.LAYER_LOCATION))
                : getOrBakeModel(HammerheadSharkModel.LAYER_LOCATION);

        this.model.externalRiderPitch = shark.getRidePitch(partialTicks);
        this.model.externalBankRoll = shark.getBankRoll(partialTicks);

        super.render(shark, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private HammerheadSharkModel<HammerheadSharkEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new HammerheadSharkModel<>(context.bakeLayer(l)));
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
