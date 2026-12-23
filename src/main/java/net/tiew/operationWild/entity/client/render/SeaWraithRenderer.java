package net.tiew.operationWild.entity.client.render;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.model.SeaWraithModel;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineRenderer;
import net.tiew.operationWild.entity.misc.SeaWraithEntity;

public class SeaWraithRenderer extends SubmarineRenderer<SeaWraithEntity, SeaWraithModel<SeaWraithEntity>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seawraith/seawraith.png");
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/seawraith/seawraith_light.png");
    private static final Vec3 MODEL_PIVOT = new Vec3(0.0, -1.0, 0.1875);

    public SeaWraithRenderer(EntityRendererProvider.Context context) {
        super(context, new SeaWraithModel<>(context.bakeLayer(SeaWraithModel.LAYER_LOCATION)), 1.3f);
    }

    @Override
    protected Vec3 getModelPivot() {
        return MODEL_PIVOT;
    }

    @Override
    protected ResourceLocation getGlowTexture(SeaWraithEntity submarine) {
        return GLOW;
    }

    @Override
    public ResourceLocation getTextureLocation(SeaWraithEntity submarine) {
        return TEXTURE;
    }
}
