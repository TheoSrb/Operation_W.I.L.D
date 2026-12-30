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
import net.tiew.operationWild.entity.animals.terrestrial.EmperorScorpionEntity;
import net.tiew.operationWild.entity.client.model.EmperorScorpionModel;
import net.tiew.operationWild.entity.client.render.EmperorScorpionRenderer;

import java.util.HashMap;
import java.util.Map;

public class EmperorScorpionLayer extends RenderLayer<EmperorScorpionEntity, EmperorScorpionModel<EmperorScorpionEntity>> {

    private static final ResourceLocation SADDLE_TEXTURE = tex("emperor_scorpion_saddle.png");
    private static final ResourceLocation FLAG_SADDLE_TEXTURE = tex("emperor_scorpion_flag_saddle.png");
    private static final ResourceLocation NECKLACE_TEXTURE = tex("emperor_scorpion_necklace.png");
    private static final ResourceLocation BLOODY_STAGE_0_TEXTURE = tex("emperor_scorpion_bloody_stage_0.png");
    private static final ResourceLocation BLOODY_STAGE_1_TEXTURE = tex("emperor_scorpion_bloody_stage_1.png");
    private static final ResourceLocation BLOODY_STAGE_2_TEXTURE = tex("emperor_scorpion_bloody_stage_2.png");

    private static final Map<ResourceLocation, Boolean> AVAILABLE = new HashMap<>();

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/emperor_scorpion/" + path);
    }

    public EmperorScorpionLayer(EmperorScorpionRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, EmperorScorpionEntity emperorScorpion,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (emperorScorpion.isTame() && !emperorScorpion.isInResurrection()) {
            renderOverlayWithColor(poseStack, bufferSource, NECKLACE_TEXTURE, packedLight, emperorScorpion.getNecklaceColor());
        }

        if (emperorScorpion.carriesTribeFlag() && isAvailable(FLAG_SADDLE_TEXTURE)) {
            renderOverlay(poseStack, bufferSource, FLAG_SADDLE_TEXTURE, packedLight);
        } else if (emperorScorpion.isSaddled()) {
            renderOverlay(poseStack, bufferSource, SADDLE_TEXTURE, packedLight);
        }

        double healthTier = emperorScorpion.getMaxHealth() / 4;
        if (emperorScorpion.getHealth() < healthTier) renderOverlay(poseStack, bufferSource, BLOODY_STAGE_2_TEXTURE, packedLight);
        else if (emperorScorpion.getHealth() < healthTier * 2) renderOverlay(poseStack, bufferSource, BLOODY_STAGE_1_TEXTURE, packedLight);
        else if (emperorScorpion.getHealth() < healthTier * 3) renderOverlay(poseStack, bufferSource, BLOODY_STAGE_0_TEXTURE, packedLight);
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
