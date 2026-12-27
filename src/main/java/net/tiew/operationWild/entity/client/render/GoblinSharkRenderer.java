package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.GoblinSharkEntity;
import net.tiew.operationWild.entity.client.layer.GoblinSharkLayer;
import net.tiew.operationWild.entity.client.model.GoblinSharkModel;

public class GoblinSharkRenderer extends OWEntityRenderer<GoblinSharkEntity, GoblinSharkModel<GoblinSharkEntity>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/goblin_shark/goblin_shark_default.png");

    public GoblinSharkRenderer(EntityRendererProvider.Context context) {
        super(context, new GoblinSharkModel<>(context.bakeLayer(GoblinSharkModel.LAYER_LOCATION)), 0.9f);
        this.addLayer(new GoblinSharkLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(GoblinSharkEntity shark) {
        return TEXTURE;
    }

    @Override
    public void render(GoblinSharkEntity shark, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        this.model.externalRiderPitch = shark.getRidePitch(partialTicks);
        this.model.externalBankRoll = shark.getBankRoll(partialTicks);
        super.render(shark, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    public double distanceToShowRealInfos() {
        return 5;
    }

    @Override
    public double infosUpOffset() {
        return 0.1;
    }
}
