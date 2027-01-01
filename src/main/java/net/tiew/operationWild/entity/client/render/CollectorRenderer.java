package net.tiew.operationWild.entity.client.render;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.model.misc.CollectorModel;
import net.tiew.operationWild.entity.misc.CollectorEntity;

public class CollectorRenderer extends MobRenderer<CollectorEntity, CollectorModel> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/collector/collector.png");

    public CollectorRenderer(EntityRendererProvider.Context context) {
        super(context, new CollectorModel(context.bakeLayer(CollectorModel.LAYER_LOCATION)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(CollectorEntity collector) {
        return TEXTURE;
    }
}
