package net.tiew.operationWild.entity.client.render;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.bosses.BasiliskEntity;
import net.tiew.operationWild.entity.client.model.BasiliskModel;

public class BasiliskRenderer extends MobRenderer<BasiliskEntity, BasiliskModel<BasiliskEntity>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/basilisk/basilisk.png");

    public BasiliskRenderer(EntityRendererProvider.Context context) {
        super(context, new BasiliskModel<>(context.bakeLayer(BasiliskModel.LAYER_LOCATION)), 1.2f);
    }

    @Override
    public ResourceLocation getTextureLocation(BasiliskEntity entity) {
        return TEXTURE;
    }

    @Override
    public boolean shouldRender(BasiliskEntity entity, Frustum frustum, double x, double y, double z) {
        return !entity.isWaitingToEmerge() && entity.shouldRender(x, y, z) && frustum.isVisible(entity.getBoundingBox().inflate(17.0, 5.0, 17.0));
    }

    @Override
    protected float getFlipDegrees(BasiliskEntity entity) {
        return 0f;
    }

    @Override
    protected boolean shouldShowName(BasiliskEntity entity) {
        return false;
    }
}
