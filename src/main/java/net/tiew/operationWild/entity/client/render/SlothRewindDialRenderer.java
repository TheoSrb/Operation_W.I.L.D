package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Sloth;
import net.tiew.operationWild.entity.misc.SlothRewindDialEntity;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.client.skin.OWSkinFxTextures;

public class SlothRewindDialRenderer extends EntityRenderer<SlothRewindDialEntity> {

    private static final ResourceLocation DIAL = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/sloth/rewind_dial.png");
    private static final ResourceLocation HANDS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/sloth/rewind_dial_hands.png");
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final int SEGMENTS = 48;
    private static final float[] DIAL_SHINE = {1f, 0.8f, 0.35f};
    private static final float DIAL_Y = 0.03f;
    private static final float HOUR_Y = 0.05f;
    private static final float MINUTE_Y = 0.06f;

    public SlothRewindDialRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0f;
    }

    @Override
    public void render(SlothRewindDialEntity dial, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int light) {
        int state = dial.getState();
        float radius = (float) Sloth.REWIND_DIAL_RADIUS;
        float stateTime = dial.stateTime(partialTick);
        float reveal = state == SlothRewindDialEntity.STATE_TRACE ? dial.traceProgress(partialTick) : 1f;
        float spin = state == SlothRewindDialEntity.STATE_TRACE ? dial.spinProgress(partialTick) : 1f;

        float alpha;
        float shatter = 0f;
        if (state == SlothRewindDialEntity.STATE_STRIKE) {
            shatter = Mth.clamp(stateTime / Sloth.REWIND_STRIKE_TICKS, 0f, 1f);
            alpha = 1f - shatter * shatter;
        } else if (state == SlothRewindDialEntity.STATE_FADE) {
            alpha = 1f - Mth.clamp(stateTime / SlothRewindDialEntity.FADE_TICKS, 0f, 1f);
        } else {
            alpha = 0.92f;
        }
        if (alpha <= 0.01f) return;

        float facing = dial.getYRot() * Mth.DEG_TO_RAD;
        float fx = -Mth.sin(facing), fz = Mth.cos(facing);
        float rx = -Mth.cos(facing), rz = -Mth.sin(facing);

        PoseStack.Pose pose = poseStack.last();
        float pulse = state == SlothRewindDialEntity.STATE_STRIKE ? (1f - shatter)
                : spin * (0.55f + 0.45f * Mth.sin((dial.tickCount + partialTick) * (0.6f + spin * 1.4f)));
        int faceAlpha = (int) (255 * alpha);
        int glowLevel = (int) (150 * pulse * alpha);

        ResourceLocation face = OWSkinFxTextures.of(dial, DIAL);
        float[] shine = OWSkinFx.floats(dial, DIAL_SHINE, true);
        float step = Mth.TWO_PI / SEGMENTS;
        float revealAngle = reveal * Mth.TWO_PI;
        for (int pass = 0; pass < 2; pass++) {
            boolean glowPass = pass == 1;
            if (glowPass && glowLevel <= 0) break;
            VertexConsumer buffer = buffers.getBuffer(glowPass ? RenderType.eyes(face) : RenderType.entityTranslucentEmissive(face));
            for (int i = 0; i < SEGMENTS; i++) {
                float a0 = i * step;
                if (a0 >= revealAngle) break;
                float a1 = Math.min(a0 + step, revealAngle);
                float push = 0f, lift = 0f;
                if (shatter > 0f) {
                    float jitter = ((i * 37) % 11) / 10f;
                    push = shatter * (0.8f + jitter * 0.9f);
                    lift = shatter * shatter * (0.5f + ((i * 53) % 7) / 6f * 1.4f);
                }
                float mid = (a0 + a1) * 0.5f;
                float ox = (fx * Mth.cos(mid) + rx * Mth.sin(mid)) * push;
                float oz = (fz * Mth.cos(mid) + rz * Mth.sin(mid)) * push;
                if (glowPass) {
                    segment(pose, buffer, a0, a1, radius, fx, fz, rx, rz, ox, DIAL_Y + lift + 0.002f, oz, (int) (glowLevel * shine[0]), (int) (glowLevel * shine[1]), (int) (glowLevel * shine[2]), 255, true);
                } else {
                    segment(pose, buffer, a0, a1, radius, fx, fz, rx, rz, ox, DIAL_Y + lift, oz, 255, 255, 255, faceAlpha, false);
                }
            }
        }

        if (reveal >= 1f && state != SlothRewindDialEntity.STATE_FADE) {
            float handAlpha = alpha * Mth.clamp(spin * 4f + (state == SlothRewindDialEntity.STATE_STRIKE ? 1f : 0f), 0f, 1f);
            float seconds = dial.clockSeconds(partialTick);
            float minuteTurns = -(0.5f * seconds + 3.0f * seconds * seconds);
            float minute = minuteTurns * Mth.TWO_PI;
            float hour = minute / 6f - Mth.PI / 3f;
            VertexConsumer hands = buffers.getBuffer(RenderType.entityTranslucentEmissive(OWSkinFxTextures.of(dial, HANDS)));
            int handA = (int) (255 * handAlpha);
            hand(pose, hands, hour, radius * 0.55f, radius * 0.09f, 0.5f, 0.9375f, 44f / 64f, fx, fz, rx, rz, HOUR_Y, handA);
            hand(pose, hands, minute, radius * 0.85f, radius * 0.09f, 0f, 0.4375f, 1f, fx, fz, rx, rz, MINUTE_Y, handA);
        }

        super.render(dial, yaw, partialTick, poseStack, buffers, light);
    }

    private static void segment(PoseStack.Pose pose, VertexConsumer buffer, float a0, float a1, float radius,
                                float fx, float fz, float rx, float rz, float ox, float y, float oz,
                                int r, int g, int b, int a, boolean bothSides) {
        float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
        float x0 = (fx * c0 + rx * s0) * radius + ox, z0 = (fz * c0 + rz * s0) * radius + oz;
        float x1 = (fx * c1 + rx * s1) * radius + ox, z1 = (fz * c1 + rz * s1) * radius + oz;
        float u0 = 0.5f + s0 * 0.5f, v0 = 0.5f - c0 * 0.5f;
        float u1 = 0.5f + s1 * 0.5f, v1 = 0.5f - c1 * 0.5f;
        vertex(pose, buffer, ox, y, oz, 0.5f, 0.5f, r, g, b, a);
        vertex(pose, buffer, x1, y, z1, u1, v1, r, g, b, a);
        vertex(pose, buffer, x0, y, z0, u0, v0, r, g, b, a);
        vertex(pose, buffer, ox, y, oz, 0.5f, 0.5f, r, g, b, a);
        if (!bothSides) return;
        vertex(pose, buffer, ox, y, oz, 0.5f, 0.5f, r, g, b, a);
        vertex(pose, buffer, x0, y, z0, u0, v0, r, g, b, a);
        vertex(pose, buffer, x1, y, z1, u1, v1, r, g, b, a);
        vertex(pose, buffer, ox, y, oz, 0.5f, 0.5f, r, g, b, a);
    }

    private static void hand(PoseStack.Pose pose, VertexConsumer buffer, float angle, float length, float width,
                             float uMin, float uMax, float vTail, float fx, float fz, float rx, float rz, float y, int alpha) {
        float tail = length * 0.12f;
        float dc = Mth.cos(angle), ds = Mth.sin(angle);
        float dx = fx * dc + rx * ds, dz = fz * dc + rz * ds;
        float sx = fx * -ds + rx * dc, sz = fz * -ds + rz * dc;
        float hw = width * 0.5f;
        float tipX = dx * length, tipZ = dz * length;
        float tailX = -dx * tail, tailZ = -dz * tail;
        vertex(pose, buffer, tailX - sx * hw, y, tailZ - sz * hw, uMin, vTail, 255, 255, 255, alpha);
        vertex(pose, buffer, tailX + sx * hw, y, tailZ + sz * hw, uMax, vTail, 255, 255, 255, alpha);
        vertex(pose, buffer, tipX + sx * hw, y, tipZ + sz * hw, uMax, 0f, 255, 255, 255, alpha);
        vertex(pose, buffer, tipX - sx * hw, y, tipZ - sz * hw, uMin, 0f, 255, 255, 255, alpha);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, float u, float v,
                               int r, int g, int b, int a) {
        buffer.addVertex(pose, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT)
                .setNormal(pose, 0f, 1f, 0f);
    }

    @Override
    public ResourceLocation getTextureLocation(SlothRewindDialEntity dial) {
        return DIAL;
    }
}
