package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity;
import net.tiew.operationWild.entity.client.model.PrayingMantisModel;
import net.tiew.operationWild.entity.client.render.PrayingMantisRenderer;

import java.util.HashMap;
import java.util.Map;

public class PrayingMantisLayer extends RenderLayer<PrayingMantisEntity, PrayingMantisModel<PrayingMantisEntity>> {

    private static final ResourceLocation SADDLE_TEXTURE = tex("praying_mantis_saddle.png");
    private static final ResourceLocation FLAG_SADDLE_TEXTURE = tex("praying_mantis_flag_saddle.png");
    private static final ResourceLocation NECKLACE_TEXTURE = tex("praying_mantis_necklace.png");
    private static final ResourceLocation BLOODY_STAGE_0_TEXTURE = tex("praying_mantis_bloody_stage_0.png");
    private static final ResourceLocation BLOODY_STAGE_1_TEXTURE = tex("praying_mantis_bloody_stage_1.png");
    private static final ResourceLocation BLOODY_STAGE_2_TEXTURE = tex("praying_mantis_bloody_stage_2.png");

    private static final Map<ResourceLocation, Boolean> AVAILABLE = new HashMap<>();

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/praying_mantis/" + path);
    }

    public PrayingMantisLayer(PrayingMantisRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, PrayingMantisEntity prayingMantis,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (prayingMantis.isTame() && !prayingMantis.isInResurrection()) {
            renderOverlayWithColor(poseStack, bufferSource, NECKLACE_TEXTURE, packedLight, prayingMantis.getNecklaceColor());
        }

        if (prayingMantis.carriesTribeFlag() && isAvailable(FLAG_SADDLE_TEXTURE)) {
            renderOverlay(poseStack, bufferSource, FLAG_SADDLE_TEXTURE, packedLight);
        } else if (prayingMantis.isSaddled()) {
            renderOverlay(poseStack, bufferSource, SADDLE_TEXTURE, packedLight);
        }

        double healthTier = prayingMantis.getMaxHealth() / 4;
        if (prayingMantis.getHealth() < healthTier) renderOverlay(poseStack, bufferSource, BLOODY_STAGE_2_TEXTURE, packedLight);
        else if (prayingMantis.getHealth() < healthTier * 2) renderOverlay(poseStack, bufferSource, BLOODY_STAGE_1_TEXTURE, packedLight);
        else if (prayingMantis.getHealth() < healthTier * 3) renderOverlay(poseStack, bufferSource, BLOODY_STAGE_0_TEXTURE, packedLight);
    }

    private void renderOverlay(PoseStack poseStack, MultiBufferSource bufferSource, ResourceLocation texture, int packedLight) {
        if (!isAvailable(texture)) return;
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutout(texture));
        this.getParentModel().renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
    }

    private void renderOverlayWithColor(PoseStack poseStack, MultiBufferSource bufferSource, ResourceLocation texture,
                                        int packedLight, int color) {
        if (!isAvailable(texture)) return;
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture));
        this.getParentModel().renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY,
                (color & 0x00FFFFFF) | 0xFF000000);
    }

    private static boolean isAvailable(ResourceLocation texture) {
        return AVAILABLE.computeIfAbsent(texture,
                location -> Minecraft.getInstance().getResourceManager().getResource(location).isPresent());
    }
}
