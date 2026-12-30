package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity;
import net.tiew.operationWild.entity.client.model.AnglerfishModel;
import net.tiew.operationWild.entity.client.render.AnglerfishRenderer;
import net.tiew.operationWild.entity.client.skin.model.OWSkinRenderer;

public class AnglerfishLayer extends RenderLayer<AnglerfishEntity, AnglerfishModel<AnglerfishEntity>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/anglerfish/anglerfish_default.png");
    private static final int FULL_BRIGHT = 15728640;

    public AnglerfishLayer(AnglerfishRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, AnglerfishEntity fish,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (fish.isInvisible() || OWSkinRenderer.replacesBody(fish)) return;
        float power = fish.lightPower(partialTick);
        if (power <= 0.01f) return;
        int color = FastColor.ARGB32.colorFromFloat(1f, power, power, power);
        this.getParentModel().renderLight(poseStack, bufferSource.getBuffer(RenderType.eyes(TEXTURE)), FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color);
    }
}
