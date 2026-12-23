package net.tiew.operationWild.entity.client.render;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.layer.SeaBugLayer;
import net.tiew.operationWild.entity.client.model.SeaBugModel;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineRenderer;
import net.tiew.operationWild.entity.misc.SeaBugEntity;
import net.tiew.operationWild.entity.variants.SeaBugVariant;

import java.util.Map;

public class SeaBugRenderer extends SubmarineRenderer<SeaBugEntity, SeaBugModel<SeaBugEntity>> {

    private static final Map<SeaBugVariant, ResourceLocation> LOCATION_BY_VARIANT = Util.make(Maps.newEnumMap(SeaBugVariant.class), map -> {
        map.put(SeaBugVariant.DEFAULT, ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seabug/seabug.png"));
    });

    public SeaBugRenderer(EntityRendererProvider.Context context) {
        super(context, new SeaBugModel<>(context.bakeLayer(SeaBugModel.LAYER_LOCATION)), 0.4f);
        this.addLayer(new SeaBugLayer(this));
    }

    @Override
    protected Vec3 getModelPivot() {
        return Vec3.ZERO;
    }

    @Override
    public ResourceLocation getTextureLocation(SeaBugEntity seabug) {
        return LOCATION_BY_VARIANT.get(seabug.getVariant());
    }

    @Override
    protected void renderNameTag(SeaBugEntity seabug, Component component, PoseStack poseStack, MultiBufferSource bufferSource, int i, float v) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.65D, 0.0D);
        super.renderNameTag(seabug, component, poseStack, bufferSource, i, v);
        poseStack.popPose();
    }
}
