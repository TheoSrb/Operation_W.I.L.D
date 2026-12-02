package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.entity.animals.aquatic.WalrusEntity;
import net.tiew.operationWild.entity.client.layer.WalrusBlubberLayer;
import net.tiew.operationWild.entity.client.layer.WalrusLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.skins.WalrusSkinRenderLayer;
import net.tiew.operationWild.entity.client.model.WalrusModel;
import net.tiew.operationWild.entity.client.skin.WalrusSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;

import java.util.HashMap;
import java.util.Map;

public class WalrusRenderer extends OWEntityRenderer<WalrusEntity, WalrusModel<WalrusEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, WalrusModel<WalrusEntity>> modelCache = new HashMap<>();

    public WalrusRenderer(EntityRendererProvider.Context context) {
        super(context, new WalrusModel<>(context.bakeLayer(WalrusModel.LAYER_LOCATION)), 1.1f);
        this.context = context;
        this.addLayer(new WalrusLayer(this));
        this.addLayer(new WalrusSkinRenderLayer(this, context));
        this.addLayer(new WalrusBlubberLayer(this, context.getEntityRenderDispatcher()));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(WalrusEntity walrus) {
        WalrusSkin skin = SkinRegistry.WalrusSkins.get(walrus.getVariant());
        if (skin.getMode() == WalrusSkin.Mode.OVERLAY) {
            return SkinRegistry.WalrusSkins.get(walrus.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(WalrusEntity walrus, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        WalrusSkin skin = SkinRegistry.WalrusSkins.get(walrus.getVariant());
        this.model = skin.getMode() == WalrusSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(WalrusModel.LAYER_LOCATION))
                : getOrBakeModel(WalrusModel.LAYER_LOCATION);

        this.model.externalSwimPitch = walrus.getSwimPitch(partialTicks);
        this.model.externalBankRoll = walrus.getBankRoll(partialTicks);

        super.render(walrus, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    private WalrusModel<WalrusEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new WalrusModel<>(context.bakeLayer(l)));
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
