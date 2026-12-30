package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.terrestrial.CentipedeEntity;
import net.tiew.operationWild.entity.client.layer.CentipedeLayer;
import net.tiew.operationWild.entity.client.layer.OWTribeFlagLayer;
import net.tiew.operationWild.entity.client.layer.skins.CentipedeSkinRenderLayer;
import net.tiew.operationWild.entity.client.model.CentipedeModel;
import net.tiew.operationWild.entity.client.skin.CentipedeSkin;
import net.tiew.operationWild.entity.client.skin.SkinRegistry;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Map;

public class CentipedeRenderer extends OWEntityRenderer<CentipedeEntity, CentipedeModel<CentipedeEntity>> {

    private final EntityRendererProvider.Context context;
    private final Map<ModelLayerLocation, CentipedeModel<CentipedeEntity>> modelCache = new HashMap<>();

    public CentipedeRenderer(EntityRendererProvider.Context context) {
        super(context, new CentipedeModel<>(context.bakeLayer(CentipedeModel.LAYER_LOCATION)), 0.6f);
        this.context = context;
        this.addLayer(new CentipedeLayer(this));
        this.addLayer(new CentipedeSkinRenderLayer(this, context));
        this.addLayer(new OWTribeFlagLayer<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(CentipedeEntity centipede) {
        CentipedeSkin skin = SkinRegistry.CentipedeSkins.get(centipede.getVariant());
        if (skin.getMode() == CentipedeSkin.Mode.OVERLAY) {
            return SkinRegistry.CentipedeSkins.get(centipede.getInitialVariant()).getTexture();
        }
        return skin.getTexture();
    }

    @Override
    public void render(CentipedeEntity centipede, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        CentipedeSkin skin = SkinRegistry.CentipedeSkins.get(centipede.getVariant());
        this.model = skin.getMode() == CentipedeSkin.Mode.REPLACEMENT
                ? skin.getModelLayer().map(this::getOrBakeModel).orElse(getOrBakeModel(CentipedeModel.LAYER_LOCATION))
                : getOrBakeModel(CentipedeModel.LAYER_LOCATION);

        super.render(centipede, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    protected void setupRotations(CentipedeEntity centipede, PoseStack poseStack, float bob, float yBodyRot, float partialTicks, float scale) {
        Quaternionf surface = centipede.riderSurfaceRotation(partialTicks);
        Vec3 origin = centipede.surfaceOffset(partialTicks);
        poseStack.translate(origin.x / scale, origin.y / scale, origin.z / scale);
        if (surface != null) poseStack.mulPose(surface);
        super.setupRotations(centipede, poseStack, bob, yBodyRot, partialTicks, scale);
    }

    private CentipedeModel<CentipedeEntity> getOrBakeModel(ModelLayerLocation layer) {
        return modelCache.computeIfAbsent(layer, l -> new CentipedeModel<>(context.bakeLayer(l)));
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
