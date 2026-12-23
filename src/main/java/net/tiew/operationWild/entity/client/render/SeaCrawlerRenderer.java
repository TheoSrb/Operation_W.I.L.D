package net.tiew.operationWild.entity.client.render;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.model.SeaCrawlerModel;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineRenderer;
import net.tiew.operationWild.entity.misc.SeaCrawlerEntity;

public class SeaCrawlerRenderer extends SubmarineRenderer<SeaCrawlerEntity, SeaCrawlerModel<SeaCrawlerEntity>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seacrawler/seacrawler.png");
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seacrawler/seacrawler_light.png");
    private static final Vec3 MODEL_PIVOT = new Vec3(0.0, -0.394, 0.906);

    public SeaCrawlerRenderer(EntityRendererProvider.Context context) {
        super(context, new SeaCrawlerModel<>(context.bakeLayer(SeaCrawlerModel.LAYER_LOCATION)), 2.0f);
    }

    @Override
    protected Vec3 getModelPivot() {
        return MODEL_PIVOT;
    }

    @Override
    protected ResourceLocation getGlowTexture(SeaCrawlerEntity submarine) {
        return GLOW;
    }

    @Override
    public ResourceLocation getTextureLocation(SeaCrawlerEntity submarine) {
        return TEXTURE;
    }
}
