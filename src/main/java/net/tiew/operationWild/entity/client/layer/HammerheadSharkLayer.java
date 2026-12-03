package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.client.model.HammerheadSharkModel;
import net.tiew.operationWild.entity.client.render.HammerheadSharkRenderer;

public class HammerheadSharkLayer extends RenderLayer<HammerheadSharkEntity, HammerheadSharkModel<HammerheadSharkEntity>> {

    private static final ResourceLocation SADDLE_TEXTURE = tex("hammerhead_shark_saddle.png");
    private static final ResourceLocation EYES_TEXTURE = tex("hammerhead_shark_frenzy_eyes.png");
    private static final int FULL_BRIGHT = 15728640;

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/hammerhead_shark/" + path);
    }

    public HammerheadSharkLayer(HammerheadSharkRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, HammerheadSharkEntity shark,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (shark.isSaddled()) renderOverlay(poseStack, bufferSource.getBuffer(RenderType.entityCutout(SADDLE_TEXTURE)), packedLight, -1);

        float frenzy = shark.frenzyBlend(partialTick);
        if (frenzy <= 0.01f || shark.isInvisible()) return;

        float strength = (float) Math.max(1, shark.getFrenzyPoints()) / OWAttacksConstants.HammerheadShark.FRENZY_MAX_POINTS;
        float pulse = frenzy * (0.75f + 0.25f * Mth.sin(ageInTicks * (0.25f + 0.2f * strength)));
        renderOverlay(poseStack, bufferSource.getBuffer(RenderType.eyes(EYES_TEXTURE)), FULL_BRIGHT, FastColor.ARGB32.colorFromFloat(1f, pulse, pulse, pulse));
    }

    private void renderOverlay(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int color) {
        this.getParentModel().renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, color);
    }
}
