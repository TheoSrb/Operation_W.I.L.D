package net.tiew.operationWild.gui;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWRemotePilotClient;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

@EventBusSubscriber(modid = OperationWild.MOD_ID, value = Dist.CLIENT)
public final class OWRemotePilotOverlay {

    private static final int NOISE_SIZE = 128;
    private static final ResourceLocation NOISE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "dynamic/remote_pilot_noise");
    private static final int ALERT_RED = 0xc21515;
    private static final int WASH_COLOR = 0xb9b2a0;
    private static final int MARKER_MARGIN = 16;
    private static final int MARKER_BOTTOM_MARGIN = 50;
    private static final int FACE_SIZE = 8;
    private static final float MARKER_FADE_MS = 220f;
    private static final float MARKER_FADE_MAX_MS = 100f;
    private static final double MARKER_MIN_DISTANCE = 4.0;
    private static final double RETURN_PROMPT_DISTANCE = 9.0;
    private static final int BANNER_WIDTH = 196;
    private static final int BANNER_HEIGHT = 34;
    private static final int BANNER_TOP = 30;
    private static final int HINT_BOTTOM = 66;

    private static final Matrix4f PROJECTION = new Matrix4f();
    private static final RandomSource RANDOM = RandomSource.create();

    private static boolean noiseReady;
    private static boolean markerValid;
    private static boolean markerOnScreen;
    private static float markerX;
    private static float markerY;
    private static float markerAlpha;
    private static float labelAlpha;
    private static long markerFadeMs;

    private OWRemotePilotOverlay() {
    }

    @SubscribeEvent
    public static void onLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            PROJECTION.set(RenderSystem.getProjectionMatrix());
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        markerValid = false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || OWRemotePilotClient.vulture() == null) return;

        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        projectMarker(mc, event.getCamera(), mc.player.getPosition(partial).add(0, mc.player.getBbHeight() + 0.45, 0));
    }

    private static void projectMarker(Minecraft mc, Camera camera, Vec3 point) {
        Vec3 relative = point.subtract(camera.getPosition());
        Quaternionf view = new Quaternionf(camera.rotation()).conjugate();
        Vector3f local = view.transform(new Vector3f((float) relative.x, (float) relative.y, (float) relative.z));
        float width = mc.getWindow().getGuiScaledWidth();
        float height = mc.getWindow().getGuiScaledHeight();

        Vector4f clip = new Vector4f((float) relative.x, (float) relative.y, (float) relative.z, 1f);
        new Matrix4f(PROJECTION).rotate(view).transform(clip);
        markerValid = true;
        markerOnScreen = false;
        if (clip.w > 0.05f) {
            markerX = (clip.x / clip.w + 1f) * 0.5f * width;
            markerY = (1f - clip.y / clip.w) * 0.5f * height;
            markerOnScreen = markerX >= MARKER_MARGIN && markerX <= width - MARKER_MARGIN
                    && markerY >= MARKER_MARGIN && markerY <= height - MARKER_BOTTOM_MARGIN;
        }
        if (markerOnScreen) return;

        float dirX = local.x;
        float dirY = -local.y;
        float length = Mth.sqrt(dirX * dirX + dirY * dirY);
        dirX = length < 1.0e-4f ? 0f : dirX / length;
        dirY = length < 1.0e-4f ? 1f : dirY / length;
        float reachX = Math.abs(dirX) < 1.0e-4f ? Float.MAX_VALUE : (width * 0.5f - MARKER_MARGIN) / Math.abs(dirX);
        float roomY = height * 0.5f - (dirY > 0f ? MARKER_BOTTOM_MARGIN : MARKER_MARGIN);
        float reachY = Math.abs(dirY) < 1.0e-4f ? Float.MAX_VALUE : roomY / Math.abs(dirY);
        float reach = Math.min(reachX, reachY);
        markerX = width * 0.5f + dirX * reach;
        markerY = height * 0.5f + dirY * reach;
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        GuiGraphics graphics = event.getGuiGraphics();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);

        VultureEntity vulture = OWRemotePilotClient.vulture();
        if (vulture != null) renderFray(graphics, OWRemotePilotClient.fray(partial), vulture.tickCount + partial);

        float burst = OWRemotePilotClient.staticLevel();
        if (burst > 0.01f) renderBurst(graphics, burst);
    }

    @SubscribeEvent
    public static void onRenderGuiTop(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        GuiGraphics graphics = event.getGuiGraphics();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);

        VultureEntity vulture = OWRemotePilotClient.vulture();
        if (vulture != null && !mc.options.hideGui) {
            renderAim(graphics, mc);
            renderMarker(graphics, mc);
            renderHint(graphics, mc);
            renderHeldItem(graphics, mc, vulture);
            renderBodyAlert(graphics, mc, partial);
        }

        float blackout = OWRemotePilotClient.blackoutLevel();
        if (blackout > 0.002f) {
            graphics.flush();
            graphics.fill(RenderType.guiOverlay(), 0, 0, graphics.guiWidth(), graphics.guiHeight(), argb(0x000000, blackout));
        }
    }

    private static void renderFray(GuiGraphics graphics, float fray, float time) {
        if (fray <= 0.01f) return;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        float pulse = 0.5f + 0.5f * Mth.sin(time * (0.18f + 0.22f * fray));

        graphics.fill(0, 0, width, height, argb(WASH_COLOR, fray * fray * 0.3f));
        OWMountAlertOverlay.drawVignette(graphics, 0x000000, 0.35f + 0.6f * fray, Mth.lerp(fray, 1.6f, 1.08f) - 0.04f * pulse * fray);
        drawNoise(graphics, fray * fray * (0.32f + 0.12f * pulse));

        int lines = Mth.floor(fray * fray * 7f);
        for (int i = 0; i < lines; i++) {
            if (RANDOM.nextFloat() > 0.45f) continue;
            int y = RANDOM.nextInt(Math.max(1, height));
            int thickness = 1 + RANDOM.nextInt(2);
            graphics.fill(0, y, width, y + thickness, argb(RANDOM.nextBoolean() ? 0xffffff : 0x000000, 0.05f + 0.12f * fray * RANDOM.nextFloat()));
        }
    }

    private static void renderBurst(GuiGraphics graphics, float level) {
        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), argb(0xd8d2c4, level * 0.75f));
        drawNoise(graphics, level * 0.85f);
        OWMountAlertOverlay.drawVignette(graphics, 0x000000, level, 1.15f);
    }

    private static void drawNoise(GuiGraphics graphics, float alpha) {
        if (alpha <= 0.004f) return;
        ensureNoise();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(1f, 1f, 1f, Mth.clamp(alpha, 0f, 1f));
        int offsetX = RANDOM.nextInt(NOISE_SIZE);
        int offsetY = RANDOM.nextInt(NOISE_SIZE);
        for (int x = -offsetX; x < width; x += NOISE_SIZE) {
            for (int y = -offsetY; y < height; y += NOISE_SIZE) {
                graphics.blit(NOISE, x, y, 0f, 0f, NOISE_SIZE, NOISE_SIZE, NOISE_SIZE, NOISE_SIZE);
            }
        }
        graphics.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }

    private static void ensureNoise() {
        if (noiseReady) return;
        noiseReady = true;
        NativeImage image = new NativeImage(NOISE_SIZE, NOISE_SIZE, false);
        for (int x = 0; x < NOISE_SIZE; x++) {
            for (int y = 0; y < NOISE_SIZE; y++) {
                int shade = RANDOM.nextInt(256);
                int alpha = 90 + RANDOM.nextInt(150);
                image.setPixelRGBA(x, y, (alpha << 24) | (shade << 16) | (shade << 8) | shade);
            }
        }
        Minecraft.getInstance().getTextureManager().register(NOISE, new DynamicTexture(image));
    }

    private static void renderAim(GuiGraphics graphics, Minecraft mc) {
        if (mc.options.getCameraType().isMirrored()) return;
        int x = graphics.guiWidth() / 2;
        int y = graphics.guiHeight() / 2;
        graphics.fill(x - 1, y - 1, x + 2, y + 2, 0x50000000);
        graphics.fill(x, y, x + 1, y + 1, 0xd0ffffff);
    }

    private static void renderMarker(GuiGraphics graphics, Minecraft mc) {
        double distance = OWRemotePilotClient.bodyDistance();
        boolean wanted = markerValid && distance >= MARKER_MIN_DISTANCE;
        long now = Util.getMillis();
        float elapsed = Math.min(now - markerFadeMs, MARKER_FADE_MAX_MS) / MARKER_FADE_MS;
        markerFadeMs = now;
        markerAlpha = approach(markerAlpha, wanted ? 1f : 0f, elapsed);
        labelAlpha = approach(labelAlpha, wanted && markerOnScreen ? 1f : 0f, elapsed);
        if (markerAlpha <= 0.01f || !markerValid) return;

        LocalPlayer player = mc.player;
        boolean struck = OWRemotePilotClient.bodyAlertTicks() > 0;
        int frame = struck && (System.currentTimeMillis() / 160L) % 2 == 0 ? 0xe03030 : 0x000000;

        int half = FACE_SIZE / 2;
        graphics.pose().pushPose();
        graphics.pose().translate(markerX, markerY, 0f);
        graphics.fill(-half - 1, -half - 1, half + 1, half + 1, argb(frame, (struck ? 1f : 0.75f) * markerAlpha));
        RenderSystem.enableBlend();
        graphics.setColor(1f, 1f, 1f, markerAlpha);
        PlayerFaceRenderer.draw(graphics, player.getSkin(), -half, -half, FACE_SIZE);
        graphics.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
        float shown = labelAlpha * markerAlpha;
        if (shown > 0.05f) {
            Component label = Component.translatable("overlay.ow.vulture.distance", Math.round(distance));
            drawSmall(graphics, mc.font, label, 0, half + 3, argb(struck ? 0xff6b5a : 0xffffff, shown * 0.88f));
        }
        graphics.pose().popPose();
    }

    private static float approach(float value, float target, float step) {
        return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
    }

    private static void renderHint(GuiGraphics graphics, Minecraft mc) {
        if (OWRemotePilotClient.heldHintTicks() > 0) return;
        int ticks = OWRemotePilotClient.hintTicks();
        double distance = OWRemotePilotClient.bodyDistance();
        float alpha = ticks > 0 ? Mth.clamp(ticks / 20f, 0f, 1f) : 0f;
        if (alpha <= 0.05f && (distance > RETURN_PROMPT_DISTANCE || distance < MARKER_MIN_DISTANCE)) return;
        if (alpha <= 0.05f) alpha = 0.85f;
        drawCentered(graphics, mc.font, Component.translatable("overlay.ow.vulture.return_hint"), graphics.guiWidth() / 2,
                graphics.guiHeight() - HINT_BOTTOM, argb(0xffffff, alpha));
    }

    private static void renderHeldItem(GuiGraphics graphics, Minecraft mc, VultureEntity vulture) {
        ItemStack held = vulture.getHeldItem();
        float alpha = Mth.clamp(OWRemotePilotClient.heldHintTicks() / 20f, 0f, 1f);
        if (held.isEmpty() || alpha <= 0.05f) return;
        Component hint = Component.translatable("overlay.ow.vulture.drop_hint",
                mc.options.keyDrop.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.BOLD), held.getHoverName());
        drawCentered(graphics, mc.font, hint, graphics.guiWidth() / 2, graphics.guiHeight() - HINT_BOTTOM, argb(0xffffff, alpha));
    }

    private static void renderBodyAlert(GuiGraphics graphics, Minecraft mc, float partial) {
        int ticks = OWRemotePilotClient.bodyAlertTicks();
        if (ticks <= 0) return;
        float visible = Mth.clamp((ticks - partial) / 14f, 0f, 1f);
        float flash = 0.5f + 0.5f * Mth.sin(System.currentTimeMillis() % 100000L / 95f);

        OWMountAlertOverlay.drawVignette(graphics, ALERT_RED, visible * (0.45f + 0.3f * flash), 1.3f - 0.06f * flash);

        Font font = mc.font;
        int x0 = graphics.guiWidth() / 2 - BANNER_WIDTH / 2;
        int y0 = BANNER_TOP + Math.round((1f - visible) * -10f);
        int x1 = x0 + BANNER_WIDTH;
        int y1 = y0 + BANNER_HEIGHT;
        graphics.fill(x0, y0, x1, y1, argb(0x1a0405, visible * 0.82f));
        graphics.fill(x0, y0, x1, y0 + 1, argb(ALERT_RED, visible));
        graphics.fill(x0, y1 - 1, x1, y1, argb(ALERT_RED, visible));
        graphics.fill(x0, y0, x0 + 2, y1, argb(0xff3a30, visible * (0.4f + 0.6f * flash)));
        graphics.fill(x1 - 2, y0, x1, y1, argb(0xff3a30, visible * (0.4f + 0.6f * flash)));

        if (visible > 0.3f) {
            graphics.fill(x0 + 7, y0 + 6, x0 + 29, y0 + 28, argb(0x000000, visible));
            PlayerFaceRenderer.draw(graphics, mc.player.getSkin(), x0 + 8, y0 + 7, 20);
            float hurt = mc.player.hurtTime > 0 ? 0.5f : 0.15f * flash;
            graphics.fill(x0 + 8, y0 + 7, x0 + 28, y0 + 27, argb(0xff0000, hurt * visible));
        }

        int textX = x0 + 36;
        int textWidth = BANNER_WIDTH - 44;
        drawFitted(graphics, font, Component.translatable("overlay.ow.vulture.body_attacked"), textX, y0 + 7, textWidth, 1.15f,
                argb(lerpColor(0xffffff, 0xff5a4a, flash), visible));
        drawFitted(graphics, font, Component.translatable("overlay.ow.vulture.body_attacked.desc", Mth.ceil(mc.player.getHealth()), Mth.ceil(mc.player.getMaxHealth())),
                textX, y0 + 20, textWidth, 0.85f, argb(0xe8cfcb, visible));
    }

    private static void drawFitted(GuiGraphics graphics, Font font, Component text, int x, int y, int maxWidth, float scale, int color) {
        if ((color >>> 24) < 8) return;
        float fitted = Math.min(scale, maxWidth / (float) Math.max(1, font.width(text)));
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(fitted, fitted, 1f);
        graphics.drawString(font, text, 0, 0, color, true);
        graphics.pose().popPose();
    }

    private static void drawSmall(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(0.75f, 0.75f, 1f);
        graphics.drawString(font, text, -font.width(text) / 2, 0, color, true);
        graphics.pose().popPose();
    }

    private static void drawCentered(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
        if ((color >>> 24) < 8) return;
        graphics.drawString(font, text, x - font.width(text) / 2, y, color, true);
    }

    private static int argb(int rgb, float alpha) {
        return (Mth.clamp(Math.round(alpha * 255f), 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    private static int lerpColor(int from, int to, float t) {
        int r = Mth.lerpInt(t, (from >> 16) & 0xFF, (to >> 16) & 0xFF);
        int g = Mth.lerpInt(t, (from >> 8) & 0xFF, (to >> 8) & 0xFF);
        int b = Mth.lerpInt(t, from & 0xFF, to & 0xFF);
        return (r << 16) | (g << 8) | b;
    }
}
