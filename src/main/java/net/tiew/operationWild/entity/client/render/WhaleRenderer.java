package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.WhaleEntity;
import net.tiew.operationWild.entity.client.layer.OWPlatformLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.WhaleLayer;
import net.tiew.operationWild.entity.client.model.WhaleModel;
import net.tiew.operationWild.entity.variants.WhaleVariant;

import java.util.EnumMap;
import java.util.Map;

public class WhaleRenderer extends OWEntityRenderer<WhaleEntity, WhaleModel<WhaleEntity>> {

    private static final Map<WhaleVariant, ResourceLocation> TEXTURES = new EnumMap<>(WhaleVariant.class);

    static {
        TEXTURES.put(WhaleVariant.DEFAULT, tex("whale_default.png"));
        TEXTURES.put(WhaleVariant.GREY, tex("whale_grey.png"));
        TEXTURES.put(WhaleVariant.BLUE, tex("whale_blue.png"));
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/whale/" + name);
    }

    public WhaleRenderer(EntityRendererProvider.Context context) {
        super(context, new WhaleModel<>(context.bakeLayer(WhaleModel.LAYER_LOCATION)), 3.5f);
        this.addLayer(new WhaleLayer(this));
        this.addLayer(new OWTribeFlagLayer<>(this));
        this.addLayer(new OWPlatformLayer<>(this));
    }

    @Override
    public void render(WhaleEntity whale, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        this.model.externalRiderPitch = whale.getRidePitch(partialTicks);
        this.model.externalBankRoll = whale.getBankRoll(partialTicks);
        super.render(whale, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(WhaleEntity whale) {
        return TEXTURES.get(whale.getVariant());
    }

    @Override
    public double distanceToShowRealInfos() {
        return 14;
    }

    @Override
    public double infosUpOffset() {
        return 3.2;
    }
}
