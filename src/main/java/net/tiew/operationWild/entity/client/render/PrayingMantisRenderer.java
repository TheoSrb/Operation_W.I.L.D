package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity;
import net.tiew.operationWild.entity.client.layer.PrayingMantisLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.skins.PrayingMantisSkinRenderLayer;
import net.tiew.operationWild.entity.client.model.PrayingMantisModel;
import net.tiew.operationWild.entity.client.skin.PrayingMantisSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Map;

public class PrayingMantisRenderer extends OWEntityRenderer<PrayingMantisEntity, PrayingMantisModel<PrayingMantisEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, PrayingMantisModel<PrayingMantisEntity>> modelCache = new HashMap<>();

    public PrayingMantisRenderer(EntityRendererProvider.Context context) {
        super(context, new PrayingMantisModel<>(context.bakeLayer(PrayingMantisModel.LAYER_LOCATION)), 0.6f);
        this.context = context;
        this.addLayer(new PrayingMantisLayer(this));
        this.addLayer(new PrayingMantisSkinRenderLayer(this, context));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(PrayingMantisEntity prayingMantis) {
        PrayingMantisSkin skin = SkinRegistry.PrayingMantisSkins.get(prayingMantis.getVariant());
        if (skin.getMode() == PrayingMantisSkin.Mode.OVERLAY) {
            return SkinRegistry.PrayingMantisSkins.get(prayingMantis.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(PrayingMantisEntity prayingMantis, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        PrayingMantisSkin skin = SkinRegistry.PrayingMantisSkins.get(prayingMantis.getVariant());
        this.model = skin.getMode() == PrayingMantisSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(PrayingMantisModel.LAYER_LOCATION))
                : getOrBakeModel(PrayingMantisModel.LAYER_LOCATION);

        super.render(prayingMantis, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    protected void setupRotations(PrayingMantisEntity prayingMantis, PoseStack poseStack, float bob, float yBodyRot, float partialTicks, float scale) {
        Quaternionf surface = prayingMantis.riderSurfaceRotation(partialTicks);
        Vec3 origin = prayingMantis.surfaceOffset(partialTicks);
        poseStack.translate(origin.x / scale, origin.y / scale, origin.z / scale);
        if (surface != null) poseStack.mulPose(surface);
        super.setupRotations(prayingMantis, poseStack, bob, yBodyRot, partialTicks, scale);
    }

    private PrayingMantisModel<PrayingMantisEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new PrayingMantisModel<>(context.bakeLayer(l)));
    }

    @Override
    public double distanceToShowRealInfos() {
        return 3;
    }

    @Override
    public double infosUpOffset() {
        return 0.1;
    }
}
