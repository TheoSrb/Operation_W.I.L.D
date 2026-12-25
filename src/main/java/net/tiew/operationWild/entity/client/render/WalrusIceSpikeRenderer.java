package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.model.WalrusIceSpikeModel;
import net.tiew.operationWild.entity.misc.WalrusIceSpikeEntity;
import net.tiew.operationWild.entity.client.skin.OWSkinFxTextures;

public class WalrusIceSpikeRenderer extends EntityRenderer<WalrusIceSpikeEntity> {

    private static final ResourceLocation TEXTURE = tex("walrus_ice_spike.png");
    private static final ResourceLocation[] CRACKS = {tex("walrus_ice_spike_crack_1.png"), tex("walrus_ice_spike_crack_2.png"), tex("walrus_ice_spike_crack_3.png")};
    private static final int MIN_BLOCK_LIGHT = 7;
    private static final int PRIMED_BLOCK_LIGHT = 15;
    private static final float LEAN_DEGREES = 9f;
    private static final float SHAKE_DEGREES = 5f;
    private static final float PRIMED_SHAKE_DEGREES = 3f;
    private static final float FROST_RISE_FACTOR = 2.4f;

    private final WalrusIceSpikeModel model;

    public WalrusIceSpikeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new WalrusIceSpikeModel(context.bakeLayer(WalrusIceSpikeModel.LAYER_LOCATION));
        this.shadowRadius = 0.6f;
    }

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/walrus/" + path);
    }

    @Override
    public void render(WalrusIceSpikeEntity spike, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        float age = spike.tickCount + partialTick;
        float rise = Math.max(0.02f, spike.riseProgress(partialTick));
        float melt = spike.meltProgress(partialTick);
        float stretch = 1f + spike.birthFlash(partialTick) * 0.22f;
        float height = spike.getSpikeHeight() / WalrusIceSpikeEntity.MODEL_HEIGHT;
        int glow = iceLight(spike, partialTick, light);
        int alpha = Mth.clamp((int) (255 * (1f - melt)), 0, 255);
        int color = FastColor.ARGB32.color(alpha, 255, 255, 255);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180f - spike.getYRot()));
        renderFrost(spike, poseStack, buffers, light, age, melt, alpha);

        poseStack.mulPose(Axis.XP.rotationDegrees(-LEAN_DEGREES * Math.min(1f, rise)));
        applyShake(spike, poseStack, age, partialTick);
        poseStack.scale(height * (2f - stretch), height * rise * stretch * (1f - 0.85f * melt), height * (2f - stretch));
        poseStack.scale(1f + 0.35f * melt, 1f, 1f + 0.35f * melt);
        poseStack.mulPose(Axis.YP.rotationDegrees(spike.getVariant() * 120f));
        poseStack.scale(-1f, -1f, 1f);

        this.model.setup(spike.getVariant(), shardRise(age));
        if (melt <= 0f) {
            this.model.renderCore(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(OWSkinFxTextures.of(spike, TEXTURE))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        }
        this.model.renderShell(poseStack, buffers.getBuffer(RenderType.entityTranslucent(OWSkinFxTextures.of(spike, TEXTURE))), glow, OverlayTexture.NO_OVERLAY, color);

        int crack = spike.isPrimed() ? CRACKS.length : spike.crackStage();
        if (crack > 0) {
            this.model.renderShell(poseStack, buffers.getBuffer(RenderType.entityTranslucent(CRACKS[crack - 1])), glow, OverlayTexture.NO_OVERLAY, color);
        }
        poseStack.popPose();

        super.render(spike, yaw, partialTick, poseStack, buffers, light);
    }

    private void renderFrost(WalrusIceSpikeEntity spike, PoseStack poseStack, MultiBufferSource buffers, int light, float age, float melt, int alpha) {
        float spread = Math.min(1f, age / (WalrusIceSpikeEntity.RISE_TICKS * FROST_RISE_FACTOR));
        float size = (0.4f + 0.85f * Mth.sin(spread * Mth.HALF_PI)) * (1f - 0.4f * melt);
        poseStack.pushPose();
        poseStack.scale(-size, -1f, size);
        this.model.renderFrost(poseStack, buffers.getBuffer(RenderType.entityTranslucent(OWSkinFxTextures.of(spike, TEXTURE))), light, OverlayTexture.NO_OVERLAY,
                FastColor.ARGB32.color(alpha * 3 / 4, 255, 255, 255));
        poseStack.popPose();
    }

    private static void applyShake(WalrusIceSpikeEntity spike, PoseStack poseStack, float age, float partialTick) {
        float shake = spike.shake(partialTick) * SHAKE_DEGREES + (spike.isPrimed() ? PRIMED_SHAKE_DEGREES : 0f);
        if (shake <= 0f) return;
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(age * 2.7f) * shake));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.cos(age * 3.3f) * shake * 0.6f));
    }

    private static float shardRise(float age) {
        float t = Mth.clamp((age - 2f) / WalrusIceSpikeEntity.RISE_TICKS, 0f, 1f);
        float u = t - 1f;
        return Math.max(0.02f, 1f + 3.2f * u * u * u + 2.2f * u * u);
    }

    private static int iceLight(WalrusIceSpikeEntity spike, float partialTick, int light) {
        int floor = spike.isPrimed() ? PRIMED_BLOCK_LIGHT : MIN_BLOCK_LIGHT;
        floor = Math.max(floor, (int) (PRIMED_BLOCK_LIGHT * spike.birthFlash(partialTick)));
        return LightTexture.pack(Math.max(LightTexture.block(light), floor), LightTexture.sky(light));
    }

    @Override
    public ResourceLocation getTextureLocation(WalrusIceSpikeEntity spike) {
        return TEXTURE;
    }
}
