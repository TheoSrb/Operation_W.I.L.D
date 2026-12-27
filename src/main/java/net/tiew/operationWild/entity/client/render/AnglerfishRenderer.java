package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity;
import net.tiew.operationWild.entity.client.layer.AnglerfishLayer;
import net.tiew.operationWild.entity.client.model.AnglerfishModel;

public class AnglerfishRenderer extends OWEntityRenderer<AnglerfishEntity, AnglerfishModel<AnglerfishEntity>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/anglerfish/anglerfish_default.png");

    public AnglerfishRenderer(EntityRendererProvider.Context context) {
        super(context, new AnglerfishModel<>(context.bakeLayer(AnglerfishModel.LAYER_LOCATION)), 0.45f);
        this.addLayer(new AnglerfishLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(AnglerfishEntity fish) {
        return TEXTURE;
    }

    @Override
    public void render(AnglerfishEntity fish, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        this.model.externalRiderPitch = fish.getRidePitch(partialTicks);
        this.model.externalBankRoll = fish.getBankRoll(partialTicks);
        super.render(fish, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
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
