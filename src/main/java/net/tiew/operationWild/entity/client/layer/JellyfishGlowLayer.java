package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity;
import net.tiew.operationWild.entity.client.model.JellyfishModel;
import net.tiew.operationWild.entity.client.render.JellyfishRenderer;
import net.tiew.operationWild.entity.client.skin.model.OWSkinRenderer;
import net.tiew.operationWild.entity.variants.JellyfishVariant;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class JellyfishGlowLayer extends RenderLayer<JellyfishEntity, JellyfishModel<JellyfishEntity>> {

    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float PULSE_TICKS = 40f;
    private static final float CORE_MIN = 0.22f;
    private static final float CORE_PULSE = 0.2f;
    private static final float CONTRACTION_GLOW = 0.22f;
    private static final float CENTER_Y = -0.0625f;
    private static final float[] AURA_SCALES = {1.05f, 1.11f, 1.18f};
    private static final float[] AURA_WEIGHTS = {0.55f, 0.32f, 0.16f};
    private static final float AURA_MIN = 0.38f;
    private static final float AURA_PULSE = 0.22f;
    private static final float ELECTRIC_CORE = 1f;
    private static final float ELECTRIC_AURA = 0.9f;
    private static final int ELECTRIC_COLOR = 0xD6F6FF;

    public JellyfishGlowLayer(JellyfishRenderer renderer) {
        super(renderer);
    }

    public static int auraColor(JellyfishVariant variant) {
        return switch (variant) {
            case VIOLET -> 0xD98CFF;
            case ORANGE -> 0xFFAE66;
            case GREEN -> 0x7CFFAA;
            case PINK -> 0xFF8CBA;
            case YELLOW -> 0xFFDE73;
            case WHITE -> 0xE0EEFF;
            default -> 0x7AD8FF;
        };
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, JellyfishEntity jellyfish,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (jellyfish.isInvisible()) return;
        float live = JellyfishModel.RENDER_AS_GROUNDED ? 1f : 1f - jellyfish.dryBlend(partialTick);
        if (live <= 0.01f) return;
        JellyfishModel<JellyfishEntity> model = this.getParentModel();

        float pulse = 0.5f + 0.5f * Mth.sin(ageInTicks * Mth.TWO_PI / PULSE_TICKS);
        float electric = JellyfishModel.RENDER_AS_GROUNDED ? 0f : jellyfish.electricGlow(partialTick) * live;
        float flicker = electric > 0.01f && !JellyfishRenderer.isFlashing(jellyfish) ? 0.55f : 1f;
        float contraction = Math.max(0f, model.contraction());
        float core = (CORE_MIN + CORE_PULSE * pulse + CONTRACTION_GLOW * contraction) * live;

        boolean skinned = OWSkinRenderer.replacesBody(jellyfish);
        if (skinned && electric <= 0.01f) return;
        if (!skinned) additive(poseStack, bufferSource, model, JellyfishRenderer.baseTexture(jellyfish), core * (1f - electric * 0.6f), 0xFFFFFF);
        if (electric > 0.01f) {
            additive(poseStack, bufferSource, model, JellyfishRenderer.ELECTRIFIED_TEXTURE, electric * ELECTRIC_CORE * flicker, OWSkinFx.rgb(jellyfish, 0xFFFFFF, true));
        }

        int tint = lerpColor(auraColor(jellyfish.getVariant()), OWSkinFx.rgb(jellyfish, ELECTRIC_COLOR, false), electric);
        float calmAura = skinned ? 0f : AURA_MIN + AURA_PULSE * pulse + 0.15f * contraction;
        float aura = (calmAura + ELECTRIC_AURA * electric * flicker) * live;
        float swell = 1f + 0.03f * pulse + 0.06f * electric * flicker;
        for (int i = 0; i < AURA_SCALES.length; i++) {
            poseStack.pushPose();
            float scale = 1f + (AURA_SCALES[i] - 1f) * swell;
            poseStack.translate(0f, CENTER_Y, 0f);
            poseStack.scale(scale, scale, scale);
            poseStack.translate(0f, -CENTER_Y, 0f);
            additive(poseStack, bufferSource, model, JellyfishRenderer.ELECTRIFIED_TEXTURE, aura * AURA_WEIGHTS[i], tint);
            poseStack.popPose();
        }
    }

    private static int lerpColor(int from, int to, float t) {
        int r = (int) Mth.lerp(t, (from >> 16) & 0xFF, (to >> 16) & 0xFF);
        int g = (int) Mth.lerp(t, (from >> 8) & 0xFF, (to >> 8) & 0xFF);
        int b = (int) Mth.lerp(t, from & 0xFF, to & 0xFF);
        return (r << 16) | (g << 8) | b;
    }

    private static void additive(PoseStack poseStack, MultiBufferSource bufferSource, JellyfishModel<JellyfishEntity> model,
                                 ResourceLocation texture, float strength, int tint) {
        float k = Mth.clamp(strength, 0f, 1f);
        if (k <= 0.01f) return;
        int r = (int) (((tint >> 16) & 0xFF) * k);
        int g = (int) (((tint >> 8) & 0xFF) * k);
        int b = (int) ((tint & 0xFF) * k);
        model.renderGeometry(poseStack, bufferSource.getBuffer(RenderType.eyes(texture)),
                FULL_BRIGHT, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.color(255, r, g, b));
    }
}
