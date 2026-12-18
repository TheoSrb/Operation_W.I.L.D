package net.tiew.operationWild.entity.client.render;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.bosses.MorvethEntity;
import net.tiew.operationWild.entity.client.model.MorvethModel;

public class MorvethRenderer extends MobRenderer<MorvethEntity, MorvethModel<MorvethEntity>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/morveth/morveth.png");

    public MorvethRenderer(EntityRendererProvider.Context context) {
        super(context, new MorvethModel<>(context.bakeLayer(MorvethModel.LAYER_LOCATION)), 3.0f);
    }

    @Override
    public ResourceLocation getTextureLocation(MorvethEntity entity) {
        return TEXTURE;
    }

    @Override
    public boolean shouldRender(MorvethEntity entity, Frustum frustum, double x, double y, double z) {
        return entity.shouldRender(x, y, z) && frustum.isVisible(entity.getBoundingBox().inflate(6.0, 3.0, 6.0));
    }

    @Override
    protected float getFlipDegrees(MorvethEntity entity) {
        return 0f;
    }

    @Override
    protected boolean shouldShowName(MorvethEntity entity) {
        return false;
    }
}
