package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.misc.OarfishWaveEntity;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.skin.OWSkinPalettes;

public class OarfishWaveRenderer extends EntityRenderer<OarfishWaveEntity> {

    private static final float[] CREST = {0.93f, 0.97f, 1f};
    private static final float SKIN_BLEND = 0.75f;
    private static final ResourceLocation WATER = ResourceLocation.withDefaultNamespace("block/water_still");
    private static final int COLUMNS = 28;
    private static final float[][] PROFILE = {
            {-4.2f, -0.6f}, {-4.0f, 0.0f}, {-2.7f, 0.22f}, {-1.6f, 0.55f}, {-0.7f, 0.84f}, {0.15f, 1.0f}, {0.9f, 0.99f},
            {1.55f, 0.88f}, {1.95f, 0.7f}, {1.95f, 0.56f}, {1.45f, 0.62f}, {0.95f, 0.55f}, {0.62f, 0.38f}, {0.6f, 0.18f}, {0.95f, 0.0f}, {1.1f, -0.6f}
    };
    private static final float[] FOAM = {0f, 0f, 0f, 0f, 0f, 0.12f, 0.5f, 0.9f, 1f, 0.85f, 0.45f, 0.1f, 0f, 0f, 0.4f, 0f};
    private static final float[] SHADE = {0.5f, 0.55f, 0.62f, 0.72f, 0.85f, 0.95f, 1f, 1f, 1f, 1f, 0.9f, 0.8f, 0.68f, 0.58f, 0.7f, 0.5f};
    private static final float[] GLOW = {0f, 0f, 0f, 0.1f, 0.35f, 0.55f, 0.4f, 0f, 0f, 0f, 0.3f, 0.7f, 0.6f, 0.35f, 0.1f, 0f};

    public OarfishWaveRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0f;
    }

    @Override
    public ResourceLocation getTextureLocation(OarfishWaveEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(OarfishWaveEntity wave, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        float rise = wave.rise(partialTick);
        float collapse = wave.collapse(partialTick);
        float strength = rise * (1f - collapse * 0.85f);
        if (strength <= 0.01f) return;

        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(WATER);
        int water = BiomeColors.getAverageWaterColor(wave.level(), wave.blockPosition());
        float red = ((water >> 16) & 255) / 255f;
        float green = ((water >> 8) & 255) / 255f;
        float blue = (water & 255) / 255f;
        OWSkinPalettes.Palette palette = OWSkinFx.palette(wave);
        float[] crest = palette == null ? CREST : OWSkinFx.floats(palette.light());
        if (palette != null) {
            float[] body = OWSkinFx.floats(palette.main());
            red = Mth.lerp(SKIN_BLEND, red, body[0]);
            green = Mth.lerp(SKIN_BLEND, green, body[1]);
            blue = Mth.lerp(SKIN_BLEND, blue, body[2]);
        }
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));
        int light = Math.max(packedLight, LightTexture.pack(12, 12));

        poseStack.pushPose();
        poseStack.translate(0f, -0.05f, 0f);
        poseStack.mulPose(Axis.YP.rotationDegrees(-wave.waveYaw()));
        PoseStack.Pose pose = poseStack.last();

        float time = wave.tickCount + partialTick;
        float halfWidth = (float) OWAttacksConstants.Oarfish.WAVE_WIDTH * 0.5f * (0.7f + 0.3f * rise);
        float height = (float) OWAttacksConstants.Oarfish.WAVE_HEIGHT * strength;
        float lean = collapse * 2.2f;
        float alpha = Mth.clamp(rise * 1.6f, 0f, 1f) * (1f - collapse * 0.7f);

        float[][][] grid = new float[COLUMNS + 1][PROFILE.length][3];
        for (int i = 0; i <= COLUMNS; i++) {
            float across = (float) i / COLUMNS * 2f - 1f;
            float edge = Math.abs(across);
            float shape = 1f - (float) Math.pow(edge, 2.6);
            float lag = across * across * 1.6f;
            float swell = 1f + 0.1f * Mth.sin(time * 0.21f + across * 3.1f) + 0.06f * Mth.sin(time * 0.47f - across * 5.3f);
            for (int j = 0; j < PROFILE.length; j++) {
                float profileUp = PROFILE[j][1];
                float up = profileUp <= 0f ? profileUp : profileUp * height * shape * swell * (1f - collapse * 0.55f * profileUp);
                float forward = PROFILE[j][0] * (0.55f + 0.45f * strength) * (0.6f + 0.4f * shape) - lag + lean * Math.max(0f, profileUp);
                grid[i][j][0] = across * halfWidth;
                grid[i][j][1] = up;
                grid[i][j][2] = forward + 0.08f * Mth.sin(time * 0.35f + across * 6f + j);
            }
        }

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        for (int i = 0; i < COLUMNS; i++) {
            float edgeA = 1f - Math.abs((float) i / COLUMNS * 2f - 1f);
            float edgeB = 1f - Math.abs((float) (i + 1) / COLUMNS * 2f - 1f);
            float fadeA = Mth.clamp(edgeA * 4f, 0f, 1f);
            float fadeB = Mth.clamp(edgeB * 4f, 0f, 1f);
            for (int j = 0; j < PROFILE.length - 1; j++) {
                int[] colorA = color(j, red, green, blue, alpha * fadeA, time, i, crest);
                int[] colorB = color(j + 1, red, green, blue, alpha * fadeA, time, i, crest);
                int[] colorC = color(j + 1, red, green, blue, alpha * fadeB, time, i + 1, crest);
                int[] colorD = color(j, red, green, blue, alpha * fadeB, time, i + 1, crest);
                float va = Mth.lerp((float) j / (PROFILE.length - 1), v0, v1);
                float vb = Mth.lerp((float) (j + 1) / (PROFILE.length - 1), v0, v1);
                float ua = Mth.lerp((i % 4) / 4f, u0, u1);
                float ub = Mth.lerp((i % 4 + 1) / 4f, u0, u1);
                quad(consumer, pose, grid[i][j], grid[i][j + 1], grid[i + 1][j + 1], grid[i + 1][j],
                        colorA, colorB, colorC, colorD, ua, ub, va, vb, light);
            }
        }
        poseStack.popPose();
        super.render(wave, entityYaw, partialTick, poseStack, buffers, packedLight);
    }

    private static int[] color(int j, float red, float green, float blue, float alpha, float time, int column, float[] crest) {
        float foam = FOAM[j];
        if (foam > 0.3f) foam = Mth.clamp(foam + 0.15f * Mth.sin(time * 0.6f + column * 1.7f), 0f, 1f);
        float shade = SHADE[j];
        float glow = GLOW[j];
        float waterRed = red * shade * (1f - 0.35f * glow) + 0.04f * glow;
        float waterGreen = green * shade * (1f + 0.55f * glow) + 0.12f * glow;
        float waterBlue = blue * shade * (1f - 0.05f * glow);
        float r = Mth.lerp(foam, waterRed, crest[0]);
        float g = Mth.lerp(foam, Math.min(1f, waterGreen), crest[1]);
        float b = Mth.lerp(foam, Math.min(1f, waterBlue), crest[2]);
        float a = alpha * Mth.lerp(foam, 0.86f - 0.14f * glow, 0.97f);
        return new int[]{(int) (r * 255), (int) (g * 255), (int) (b * 255), (int) (Mth.clamp(a, 0f, 1f) * 255)};
    }

    private static void quad(VertexConsumer consumer, PoseStack.Pose pose, float[] a, float[] b, float[] c, float[] d,
                             int[] ca, int[] cb, int[] cc, int[] cd, float ua, float ub, float va, float vb, int light) {
        vertex(consumer, pose, a, ca, ua, va, light);
        vertex(consumer, pose, b, cb, ua, vb, light);
        vertex(consumer, pose, c, cc, ub, vb, light);
        vertex(consumer, pose, d, cd, ub, va, light);
        vertex(consumer, pose, d, cd, ub, va, light);
        vertex(consumer, pose, c, cc, ub, vb, light);
        vertex(consumer, pose, b, cb, ua, vb, light);
        vertex(consumer, pose, a, ca, ua, va, light);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float[] p, int[] color, float u, float v, int light) {
        consumer.addVertex(pose, p[0], p[1], p[2]).setColor(color[0], color[1], color[2], color[3]).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0f, 1f, 0f);
    }
}
