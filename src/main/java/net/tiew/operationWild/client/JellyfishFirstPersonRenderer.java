package net.tiew.operationWild.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity;
import net.tiew.operationWild.entity.client.render.JellyfishRenderer;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.client.skin.model.OWSkinModel;
import net.tiew.operationWild.entity.client.skin.model.OWSkinRenderer;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class JellyfishFirstPersonRenderer {

    private static final float DEPTH = 1.0f;
    private static final float HALF_FOV_TAN = 0.7002f;
    private static final float ROOT_OUTSET = 0.14f;
    private static final float REACH = 0.46f;
    private static final float ROOT_WIDTH = 0.3f;
    private static final float TIP_WIDTH_RATIO = 0.32f;
    private static final int SEGMENTS = 14;
    private static final float TEXTURE_SIZE = 128f;
    private static final float STRIP_WIDTH = 5f;
    private static final float STRIP_TOP = 26f;
    private static final float STRIP_BOTTOM = 46f;
    private static final float[] STRIP_U = {0f, 9f, 2f, 7f};
    private static final float[] CORNER_X = {-1f, 1f, -1f, 1f};
    private static final float[] CORNER_Y = {1f, 1f, -1f, -1f};
    private static final float[] PHASE = {0f, 1.9f, 3.7f, 5.2f};
    private static final float AIM_STIFFNESS = 0.34f;
    private static final float AIM_DAMPING = 0.62f;
    private static final float AIM_TIP_GAP = 0.3f;
    private static final float AIM_ROOT_PULL = 0.06f;
    private static final float AIM_TREMOR = 0.012f;
    private static final float[] BOLT_CORE_COLOR = {0.82f, 0.92f, 1f};
    private static final float[] BOLT_GLOW_COLOR = {0.3f, 0.45f, 0.75f};
    private static final float BOLT_RESEED_MS = 40f;
    private static final float BOLT_CORE = 0.0045f;
    private static final float BOLT_GLOW = 0.011f;
    private static final int BOLT_SEGMENTS = 7;
    private static final float PULSE_TICKS = 40f;
    private static final float WAVE_SPEED = 0.045f;
    private static final float WAVE_AMPLITUDE = 0.042f;
    private static final float PRESENCE_RATE = 0.14f;
    private static final float LAG_STIFFNESS = 0.2f;
    private static final float LAG_DAMPING = 0.76f;
    private static final float LAG_GAIN = 0.013f;
    private static final float LAG_DEAD_ZONE = 0.8f;
    private static final float LAG_MAX = 0.36f;
    private static final int BASE_ALPHA = 150;
    private static final float GLOW_MIN = 0.3f;
    private static final float GLOW_PULSE = 0.22f;
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final int DRIED_ALPHA = 225;
    private static final float DRIED_SHRINK = 0.22f;

    private static float presence;
    private static float presenceO;
    private static ResourceLocation texture;
    private static float textureWidth = TEXTURE_SIZE;
    private static float[] boltCore = {0.82f, 0.92f, 1f};
    private static float[] boltGlow = {0.3f, 0.45f, 0.75f};
    private static final float[] PLAIN_SHADE = {1f, 1f, 1f};
    private static final float[] MENDING_SHADE = {0.45f, 1f, 0.55f};
    private static float[] shade = PLAIN_SHADE;
    private static float glow;
    private static float glowO;
    private static float lagX;
    private static float lagY;
    private static float lagVelocityX;
    private static float lagVelocityY;
    private static float lagXO;
    private static float lagYO;
    private static float lastYaw = Float.NaN;
    private static float lastPitch = Float.NaN;
    private static float lastVertical;
    private static float dry;
    private static float dryO;
    private static float clock;
    private static float clockO;
    private static float aim;
    private static float aimO;
    private static float aimVelocity;
    private static boolean mending;

    private JellyfishFirstPersonRenderer() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) {
            presence = presenceO = 0f;
            aim = aimO = aimVelocity = 0f;
            lastYaw = lastPitch = Float.NaN;
            return;
        }
        if (mc.isPaused()) return;

        JellyfishEntity jellyfish = carried(player);
        presenceO = presence;
        glowO = glow;
        dryO = dry;
        clockO = clock;
        aimO = aim;
        presence = Mth.approach(presence, jellyfish != null ? 1f : 0f, PRESENCE_RATE);
        boolean aiming = jellyfish != null && jellyfish.isArcActive();
        if (aiming) mending = jellyfish.isMending();
        aimVelocity = (aimVelocity + ((aiming ? 1f : 0f) - aim) * AIM_STIFFNESS) * AIM_DAMPING;
        aim = Mth.clamp(aim + aimVelocity, -0.1f, 1.15f);
        if (jellyfish != null) {
            dry = jellyfish.dryBlend(1f);
            OWSkinModel skin = OWSkinRenderer.replacesBody(jellyfish) ? OWSkinRenderer.active(jellyfish) : null;
            texture = skin != null ? skin.texture(clock)
                    : dry > 0.5f ? JellyfishRenderer.driedTexture(JellyfishRenderer.baseTexture(jellyfish)) : JellyfishRenderer.baseTexture(jellyfish);
            textureWidth = skin != null ? skin.width : TEXTURE_SIZE;
            boltCore = OWSkinFx.floats(jellyfish, BOLT_CORE_COLOR, true);
            boltGlow = OWSkinFx.floats(jellyfish, BOLT_GLOW_COLOR, false);
            shade = jellyfish.isMending() ? MENDING_SHADE : OWSkinFx.floats(jellyfish, PLAIN_SHADE, false);
            glow = jellyfish.electricGlow(1f) * (1f - dry);
        } else {
            glow = Mth.approach(glow, 0f, 0.25f);
        }
        clock += 1f - dry;
        if (clock > 24000f) {
            clock -= 24000f;
            clockO -= 24000f;
        }
        tickLag(player);
    }

    private static void tickLag(Player player) {
        lagXO = lagX;
        lagYO = lagY;
        float yaw = player.getYRot();
        float pitch = player.getXRot();
        float yawDelta = Float.isNaN(lastYaw) ? 0f : Mth.wrapDegrees(yaw - lastYaw);
        float pitchDelta = Float.isNaN(lastPitch) ? 0f : pitch - lastPitch;
        lastYaw = yaw;
        lastPitch = pitch;

        float vertical = (float) player.getDeltaMovement().y;
        float verticalKick = (vertical - lastVertical) * 0.4f;
        lastVertical = vertical;

        float targetX = Mth.clamp(-beyondDeadZone(yawDelta) * LAG_GAIN, -LAG_MAX, LAG_MAX);
        float targetY = Mth.clamp(beyondDeadZone(pitchDelta) * LAG_GAIN, -LAG_MAX, LAG_MAX);
        lagVelocityX = (lagVelocityX + (targetX - lagX) * LAG_STIFFNESS) * LAG_DAMPING;
        lagVelocityY = (lagVelocityY + (targetY - lagY) * LAG_STIFFNESS + verticalKick) * LAG_DAMPING;
        lagX = Mth.clamp(lagX + lagVelocityX, -LAG_MAX, LAG_MAX);
        lagY = Mth.clamp(lagY + lagVelocityY, -LAG_MAX, LAG_MAX);
    }

    private static float beyondDeadZone(float delta) {
        return Math.signum(delta) * Math.max(0f, Math.abs(delta) - LAG_DEAD_ZONE);
    }

    private static JellyfishEntity carried(Player player) {
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof JellyfishEntity jellyfish && jellyfish.isCarried()) return jellyfish;
        }
        return null;
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || texture == null) return;
        float partialTick = event.getPartialTick();
        float shown = Mth.lerp(partialTick, presenceO, presence);
        if (shown <= 0.001f) return;

        float eased = shown * shown * (3f - 2f * shown);
        float electric = Mth.lerp(partialTick, glowO, glow);
        float dried = Mth.lerp(partialTick, dryO, dry);
        float live = 1f - dried;
        float age = Mth.lerp(partialTick, clockO, clock);
        float aspect = (float) mc.getWindow().getWidth() / Math.max(1, mc.getWindow().getHeight());
        float halfHeight = HALF_FOV_TAN * DEPTH;
        float halfWidth = halfHeight * aspect;
        boolean flash = electric > 0.05f && ((int) (age * 0.5f) & 1) == 0;
        ResourceLocation skin = flash ? JellyfishRenderer.ELECTRIFIED_TEXTURE : texture;
        float sheetWidth = flash ? TEXTURE_SIZE : textureWidth;
        int light = electric > 0.05f ? FULL_BRIGHT : event.getPackedLight();
        float pulse = Mth.sin(age * Mth.TWO_PI / PULSE_TICKS);
        float swayX = Mth.lerp(partialTick, lagXO, lagX) * live;
        float swayY = Mth.lerp(partialTick, lagYO, lagY) * live;

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        float aiming = Mth.clamp(Mth.lerp(partialTick, aimO, aim), -0.1f, 1.15f) * live;
        Ribbon[] ribbons = new Ribbon[4];
        for (int corner = 0; corner < 4; corner++) {
            ribbons[corner] = buildRibbon(corner, halfWidth, halfHeight, eased * (1f - DRIED_SHRINK * dried), pulse * live, electric, age,
                    swayX * (1f - Mth.clamp(aiming, 0f, 1f) * 0.7f), swayY * (1f - Mth.clamp(aiming, 0f, 1f) * 0.7f), aiming);
        }

        int baseColor = FastColor.ARGB32.color(Mth.clamp((int) (Mth.lerp(dried, BASE_ALPHA, DRIED_ALPHA) * eased), 0, 255), flashTone(0, flash), flashTone(1, flash), flashTone(2, flash));
        VertexConsumer base = buffers.getBuffer(RenderType.entityTranslucent(skin));
        for (int corner = 0; corner < 4; corner++) drawRibbon(poseStack.last(), base, ribbons[corner], corner, light, baseColor, sheetWidth);

        float glowStrength = (GLOW_MIN + GLOW_PULSE * (0.5f + 0.5f * pulse) + electric) * eased * live;
        int level = Mth.clamp((int) (glowStrength * 255f), 0, 255);
        if (level > 2) {
            int glowColor = FastColor.ARGB32.color(255, charged(0, level, electric), charged(1, level, electric), charged(2, level, electric));
            VertexConsumer glowBuffer = buffers.getBuffer(RenderType.eyes(skin));
            for (int corner = 0; corner < 4; corner++) drawRibbon(poseStack.last(), glowBuffer, ribbons[corner], corner, FULL_BRIGHT, glowColor, sheetWidth);
        }

        if (aiming > 0.75f) drawTipBolts(poseStack.last(), buffers.getBuffer(RenderType.lightning()), ribbons,
                player.tickCount + partialTick, Mth.clamp((aiming - 0.75f) / 0.25f, 0f, 1f) * eased);
    }

    private static int flashTone(int channel, boolean flash) {
        return flash ? (int) (255f * Mth.lerp(0.25f, shade[channel], 1f)) : 255;
    }

    private static int charged(int channel, int level, float electric) {
        return (int) (level * Mth.lerp(Mth.clamp(electric * 2f, 0f, 1f), 1f, shade[channel]));
    }

    private static void drawTipBolts(PoseStack.Pose pose, VertexConsumer consumer, Ribbon[] ribbons, float ticks, float strength) {
        long step = (long) (ticks * 50f / BOLT_RESEED_MS);
        net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(step * 341873128712L + 77L);
        float[] core = mending ? new float[]{0.86f, 1f, 0.84f} : boltCore;
        float[] halo = mending ? new float[]{0.28f, 0.7f, 0.36f} : boltGlow;
        for (Ribbon ribbon : ribbons) {
            float tipX = ribbon.x()[SEGMENTS];
            float tipY = ribbon.y()[SEGMENTS];
            float spanX = -tipX;
            float spanY = -tipY;
            float length = Mth.sqrt(spanX * spanX + spanY * spanY);
            if (length < 1.0e-3f) continue;
            float perpX = -spanY / length;
            float perpY = spanX / length;
            float[] xs = new float[BOLT_SEGMENTS + 1];
            float[] ys = new float[BOLT_SEGMENTS + 1];
            for (int i = 0; i <= BOLT_SEGMENTS; i++) {
                float t = i / (float) BOLT_SEGMENTS;
                float kick = i == 0 || i == BOLT_SEGMENTS ? 0f : (random.nextFloat() - 0.5f) * length * 0.22f * Mth.sin(t * Mth.PI);
                xs[i] = tipX + spanX * t + perpX * kick;
                ys[i] = tipY + spanY * t + perpY * kick;
            }
            boltStrip(pose, consumer, xs, ys, BOLT_GLOW, halo, 0.5f * strength);
            boltStrip(pose, consumer, xs, ys, BOLT_CORE, core, strength);
        }
    }

    private static void boltStrip(PoseStack.Pose pose, VertexConsumer consumer, float[] xs, float[] ys, float width, float[] color, float alpha) {
        int a = Mth.clamp((int) (alpha * 255f), 0, 255);
        if (a <= 2) return;
        int r = (int) (color[0] * 255f);
        int g = (int) (color[1] * 255f);
        int b = (int) (color[2] * 255f);
        float z = -DEPTH + 0.002f;
        for (int i = 0; i < xs.length - 1; i++) {
            float dx = xs[i + 1] - xs[i];
            float dy = ys[i + 1] - ys[i];
            float len = Math.max(1.0e-5f, Mth.sqrt(dx * dx + dy * dy));
            float nx = -dy / len * width * 0.5f;
            float ny = dx / len * width * 0.5f;
            consumer.addVertex(pose, xs[i] - nx, ys[i] - ny, z).setColor(r, g, b, a);
            consumer.addVertex(pose, xs[i + 1] - nx, ys[i + 1] - ny, z).setColor(r, g, b, a);
            consumer.addVertex(pose, xs[i + 1] + nx, ys[i + 1] + ny, z).setColor(r, g, b, a);
            consumer.addVertex(pose, xs[i] + nx, ys[i] + ny, z).setColor(r, g, b, a);
        }
    }

    private record Ribbon(float[] x, float[] y, float[] nx, float[] ny, float[] width) {}

    private static Ribbon buildRibbon(int corner, float halfWidth, float halfHeight, float presence, float pulse,
                                      float electric, float age, float swayX, float swayY, float aiming) {
        float settle = Mth.clamp(aiming, 0f, 1f);
        float rootScale = 1f + ROOT_OUTSET - AIM_ROOT_PULL * aiming;
        float cornerX = CORNER_X[corner] * halfWidth * rootScale;
        float cornerY = CORNER_Y[corner] * halfHeight * rootScale;
        float diagonal = Mth.sqrt(halfWidth * halfWidth + halfHeight * halfHeight);
        float dirX = -CORNER_X[corner] * halfWidth / diagonal;
        float dirY = -CORNER_Y[corner] * halfHeight / diagonal;
        float perpX = -dirY;
        float perpY = dirX;

        float flare = electric * (0.6f + 0.4f * Mth.sin(age * 3.7f + PHASE[corner])) * (1f - settle);
        float restLength = diagonal * (ROOT_OUTSET + REACH);
        float aimLength = diagonal * (rootScale - AIM_TIP_GAP);
        float length = Mth.lerp(aiming, restLength, aimLength) * presence * (1f + 0.04f * pulse - 0.14f * flare);
        float amplitude = WAVE_AMPLITUDE * (1f + 0.2f * pulse + 2f * electric) * (1f - 0.8f * settle);
        float speed = WAVE_SPEED * (1f + 4f * electric);

        float[] xs = new float[SEGMENTS + 1];
        float[] ys = new float[SEGMENTS + 1];
        for (int i = 0; i <= SEGMENTS; i++) {
            float s = i / (float) SEGMENTS;
            float wave = Mth.sin(s * Mth.TWO_PI * 1.15f - age * speed * Mth.TWO_PI + PHASE[corner]);
            float jitter = electric > 0f ? Mth.sin(age * 9.1f + s * 23f + PHASE[corner] * 3f) * 0.015f * electric : 0f;
            jitter += Mth.sin(age * 17.3f + s * 31f + PHASE[corner] * 5f) * AIM_TREMOR * settle;
            float lateral = (amplitude * wave + jitter) * (float) Math.pow(s, 1.25);
            float lag = (float) Math.pow(s, 1.5);
            xs[i] = cornerX + dirX * length * s + perpX * lateral + swayX * lag * halfWidth;
            ys[i] = cornerY + dirY * length * s + perpY * lateral + swayY * lag * halfHeight;
        }

        float[] nxs = new float[SEGMENTS + 1];
        float[] nys = new float[SEGMENTS + 1];
        float[] widths = new float[SEGMENTS + 1];
        for (int i = 0; i <= SEGMENTS; i++) {
            int a = Math.max(0, i - 1);
            int b = Math.min(SEGMENTS, i + 1);
            float tx = xs[b] - xs[a];
            float ty = ys[b] - ys[a];
            float len = Math.max(1.0e-5f, Mth.sqrt(tx * tx + ty * ty));
            nxs[i] = -ty / len;
            nys[i] = tx / len;
            float s = i / (float) SEGMENTS;
            float squish = 1f - 0.06f * pulse * (1f - s);
            widths[i] = ROOT_WIDTH * halfHeight * Mth.lerp(s, 1f, TIP_WIDTH_RATIO) * squish;
        }
        return new Ribbon(xs, ys, nxs, nys, widths);
    }

    private static void drawRibbon(PoseStack.Pose pose, VertexConsumer consumer, Ribbon ribbon, int corner, int light, int color, float width) {
        float u0 = STRIP_U[corner] / width;
        float u1 = (STRIP_U[corner] + STRIP_WIDTH) / width;
        for (int i = 0; i < SEGMENTS; i++) {
            float v0 = Mth.lerp(i / (float) SEGMENTS, STRIP_TOP, STRIP_BOTTOM) / TEXTURE_SIZE;
            float v1 = Mth.lerp((i + 1) / (float) SEGMENTS, STRIP_TOP, STRIP_BOTTOM) / TEXTURE_SIZE;
            vertex(pose, consumer, ribbon, i, -0.5f, u0, v0, light, color);
            vertex(pose, consumer, ribbon, i + 1, -0.5f, u0, v1, light, color);
            vertex(pose, consumer, ribbon, i + 1, 0.5f, u1, v1, light, color);
            vertex(pose, consumer, ribbon, i, 0.5f, u1, v0, light, color);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, Ribbon ribbon, int index, float side,
                               float u, float v, int light, int color) {
        float x = ribbon.x()[index] + ribbon.nx()[index] * ribbon.width()[index] * side;
        float y = ribbon.y()[index] + ribbon.ny()[index] * ribbon.width()[index] * side;
        consumer.addVertex(pose, x, y, -DEPTH)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0f, 0f, 1f);
    }
}
