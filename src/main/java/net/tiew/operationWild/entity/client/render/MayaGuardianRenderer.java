package net.tiew.operationWild.entity.client.render;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.bosses.MayaGuardianEntity;
import net.tiew.operationWild.entity.client.model.MayaGuardianModel;

public class MayaGuardianRenderer extends MobRenderer<MayaGuardianEntity, MayaGuardianModel<MayaGuardianEntity>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/maya_guardian/maya_guardian.png");

    public MayaGuardianRenderer(EntityRendererProvider.Context context) {
        super(context, new MayaGuardianModel<>(context.bakeLayer(MayaGuardianModel.LAYER_LOCATION)), 3.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(MayaGuardianEntity entity) {
        return TEXTURE;
    }

    @Override
    public boolean shouldRender(MayaGuardianEntity entity, Frustum frustum, double x, double y, double z) {
        return entity.shouldRender(x, y, z) && frustum.isVisible(entity.getBoundingBox().inflate(5.0, 4.0, 5.0));
    }

    @Override
    protected float getFlipDegrees(MayaGuardianEntity entity) {
        return 0f;
    }

    @Override
    protected boolean shouldShowName(MayaGuardianEntity entity) {
        return false;
    }
}
