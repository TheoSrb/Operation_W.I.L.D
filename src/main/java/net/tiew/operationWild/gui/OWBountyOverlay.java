package net.tiew.operationWild.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWBountyClient;
import net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWBountyOverlay {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/hud/bounty.png");
    private static final ResourceLocation VIGNETTE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/hud/mount_alert_vignette.png");

    private static final int POSTER_W = 96;
    private static final int POSTER_H = 128;
    private static final int PORTRAIT_X = 18;
    private static final int PORTRAIT_Y = 33;
    private static final int PORTRAIT_W = 60;
    private static final int PORTRAIT_H = 52;
    private static final int NOTICE_W = 112;
    private static final int NOTICE_H = 34;
    private static final int NOTICE_X = 8;
    private static final float NOTICE_Y = 0.3f;
    private static final int STAMP_W = 76;
    private static final int STAMP_H = 26;
    private static final int SEAL = 25;

    private static final int INK = 0x38251B;
    private static final int INK_SOFT = 0x7C5A38;
    private static final int STAMP_RED = 0x96161A;
    private static final int PREY = 0xE6D6B4;
    private static final int AIM = 0xE8402E;
    private static final int BLOOD = 0xC21515;
    private static final int TRACK_VIGNETTE = 0x031018;

    private static final long TRACK_FADE_MS = 220L;
    private static final float TRACK_ALPHA = 0.5f;
    private static final float ECHO_MS_PER_BLOCK = 11f;
    private static final float MARKER_APPEAR_MS = 200f;
    private static final long AIM_MS = 160L;
    private static final long UNROLL_MS = 300L;
    private static final int MARKER_MARGIN = 22;
    private static final int MARKER_BOTTOM_MARGIN = 58;
    private static final int URGENT_TICKS = 300;

    private static final Matrix4f PROJECTION = new Matrix4f();
    private static final Map<Integer, Marker> MARKERS = new HashMap<>();
    private static @Nullable Marker contractMarker;

    private record Marker(float x, float y, float radius, boolean visible, float angle, float distance) {
    }

    private OWBountyOverlay() {
    }

    // ==================================================
    //                    PROJECTION
    // ==================================================

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            PROJECTION.set(RenderSystem.getProjectionMatrix());
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        MARKERS.clear();
        contractMarker = null;
        HammerheadSharkEntity shark = OWBountyClient.riddenShark();
        if (shark == null) return;

        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Camera camera = event.getCamera();
        Matrix4f view = new Matrix4f().rotate(new Quaternionf(camera.rotation()).conjugate());
        if (OWBountyClient.isHeld()) {
            for (LivingEntity candidate : OWBountyClient.candidates()) {
                MARKERS.put(candidate.getId(), marker(view, camera, candidate.getPosition(partial), candidate.getBbWidth(), candidate.getBbHeight(), shark, partial));
            }
        }
        if (shark.hasContract()) {
            LivingEntity target = shark.getContractTargetEntity();
            contractMarker = marker(view, camera, shark.getContractPosition(partial),
                    target == null ? 1f : target.getBbWidth(), target == null ? 1f : target.getBbHeight(), shark, partial);
        }
    }

    private static Marker marker(Matrix4f view, Camera camera, Vec3 feet, float width, float height, HammerheadSharkEntity shark, float partial) {
        Vec3 center = feet.add(0, height * 0.5, 0);
        Vec3 relative = center.subtract(camera.getPosition());
        Vector4f local = view.transform(new Vector4f((float) relative.x, (float) relative.y, (float) relative.z, 1f));
        float distance = (float) center.distanceTo(shark.getPosition(partial));
        float angle = (float) Math.atan2(-local.y, local.x);
        Vector4f clip = new Matrix4f(PROJECTION).transform(new Vector4f(local));
        if (clip.w <= 0.05f) return new Marker(0f, 0f, 0f, false, angle, distance);
        Minecraft mc = Minecraft.getInstance();
        float screenWidth = mc.getWindow().getGuiScaledWidth();
        float screenHeight = mc.getWindow().getGuiScaledHeight();
        float x = (clip.x / clip.w + 1f) * 0.5f * screenWidth;
        float y = (1f - clip.y / clip.w) * 0.5f * screenHeight;
        float extent = Math.max(width, height) * 0.5f;
        float radius = Mth.clamp(PROJECTION.m11() * extent / clip.w * 0.5f * screenHeight, 8f, 54f);
        boolean visible = x >= 0f && y >= 0f && x <= screenWidth && y <= screenHeight;
        return new Marker(x, y, radius, visible, angle, distance);
    }

    // ==================================================
    //                      RENDU
    // ==================================================

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Pre event) {
        HammerheadSharkEntity shark = OWBountyClient.riddenShark();
        if (shark == null) return;
        GuiGraphics g = event.getGuiGraphics();
        renderFrenzyVignette(g, shark, g.guiWidth(), g.guiHeight(), event.getPartialTick().getGameTimeDeltaPartialTick(true));
        float fade = trackFade();
        if (fade > 0.01f) drawVignette(g, g.guiWidth(), g.guiHeight(), TRACK_VIGNETTE, fade * TRACK_ALPHA);
    }

    @SubscribeEvent
    public static void onRenderGuiPost(RenderGuiEvent.Post event) {
        HammerheadSharkEntity shark = OWBountyClient.riddenShark();
        if (shark == null) return;
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = event.getGuiGraphics();
        int width = g.guiWidth();
        int height = g.guiHeight();
        renderTracking(g, mc.font, shark, width, height);

        long poster = OWBountyClient.posterMs();
        long end = OWBountyClient.endMs();
        if (shark.hasContract()) {
            float shown = poster < 0L ? 1f : smooth((poster - OWBountyClient.POSTER_SHRINK_MS - 120L) / 260f);
            if (shown > 0f) {
                renderContractMarker(g, mc.font, shown, width, height);
                renderNotice(g, mc.font, shark, shown, height);
            }
            renderBreakPrompt(g, mc.font, width, height);
        }
        if (poster >= 0L) renderWanted(g, mc.font, poster, width, height);
        if (end >= 0L) {
            if (OWBountyClient.endResult() == HammerheadSharkEntity.RESULT_FULFILLED) renderFulfilled(g, mc.font, end, width, height);
            else renderTorn(g, mc.font, end, width, height);
        }
    }

    // ==================================================
    //                     TRAQUE
    // ==================================================

    private static void renderTracking(GuiGraphics g, Font font, HammerheadSharkEntity shark, int width, int height) {
        if (!OWBountyClient.isHeld()) return;
        float fade = trackFade();

        LivingEntity aimed = null;
        for (LivingEntity candidate : OWBountyClient.candidates()) {
            if (candidate.getId() == OWBountyClient.aimedId()) {
                aimed = candidate;
                continue;
            }
            Marker marker = MARKERS.get(candidate.getId());
            if (marker == null || !marker.visible) continue;
            float appear = Mth.clamp((OWBountyClient.heldMs() - marker.distance * ECHO_MS_PER_BLOCK) / MARKER_APPEAR_MS, 0f, 1f);
            if (appear > 0f) drawPreyMarker(g, marker, smooth(appear));
        }
        if (aimed != null) {
            Marker marker = MARKERS.get(aimed.getId());
            if (marker != null && marker.visible) drawAimMarker(g, marker);
            drawAimBanner(g, font, aimed, shark.distanceTo(aimed), width);
        }
        String hint = OWBountyClient.candidates().isEmpty() ? "ow.bounty.hint_none"
                : aimed == null ? "ow.bounty.hint_aim" : "ow.bounty.hint_sign";
        int color = aimed != null ? 0xFFD9C0 : 0xC8C2B4;
        Component text = Component.translatable(hint);
        float pulse = aimed != null ? 0.8f + 0.2f * Mth.sin(System.currentTimeMillis() / 160f) : 0.85f;
        g.drawCenteredString(font, text, width / 2, height - 90, argb(fade * pulse, color));
    }

    private static float trackFade() {
        return OWBountyClient.isHeld()
                ? smooth(OWBountyClient.heldMs() / (float) TRACK_FADE_MS)
                : 1f - smooth(OWBountyClient.sinceReleaseMs() / (float) TRACK_FADE_MS);
    }

    private static void drawPreyMarker(GuiGraphics g, Marker marker, float appear) {
        float radius = marker.radius * Mth.lerp(appear, 1.5f, 1f);
        int color = argb(appear * 0.75f, PREY);
        int shadow = argb(appear * 0.35f, 0);
        g.pose().pushPose();
        g.pose().translate(marker.x, marker.y, 0f);
        g.pose().mulPose(Axis.ZP.rotationDegrees((System.currentTimeMillis() % 36000L) / 100f));
        int dashes = Math.max(8, Math.round(radius * 0.7f));
        for (int i = 0; i < dashes; i++) {
            g.pose().pushPose();
            g.pose().mulPose(Axis.ZP.rotationDegrees(i * 360f / dashes));
            int offset = Math.round(radius);
            g.fill(-2, -offset - 1, 2, -offset + 2, shadow);
            g.fill(-1, -offset, 1, -offset + 1, color);
            g.pose().popPose();
        }
        g.pose().popPose();
    }

    private static void drawAimMarker(GuiGraphics g, Marker marker) {
        float lock = smooth(OWBountyClient.aimedMs() / (float) AIM_MS);
        float pulse = 1f + 0.04f * Mth.sin(System.currentTimeMillis() / 110f);
        int radius = Math.round((marker.radius + 4f) * Mth.lerp(lock, 1.7f, 1f) * pulse);
        int arm = Math.max(5, Math.round(radius * 0.5f));
        int color = argb(Mth.lerp(lock, 0.4f, 1f), AIM);
        int shadow = argb(0.5f * lock, 0x1A0204);
        g.pose().pushPose();
        g.pose().translate(marker.x, marker.y, 0f);
        g.pose().mulPose(Axis.ZP.rotationDegrees((1f - lock) * 60f));
        for (int i = 0; i < 4; i++) {
            g.pose().pushPose();
            g.pose().mulPose(Axis.ZP.rotationDegrees(i * 90f));
            g.fill(-radius - 1, -radius - 1, -radius + arm + 1, -radius + 3, shadow);
            g.fill(-radius - 1, -radius - 1, -radius + 3, -radius + arm + 1, shadow);
            g.fill(-radius, -radius, -radius + arm, -radius + 2, color);
            g.fill(-radius, -radius, -radius + 2, -radius + arm, color);
            g.fill(-1, -radius - 6, 1, -radius - 2, color);
            g.pose().popPose();
        }
        g.pose().popPose();
    }

    private static void drawAimBanner(GuiGraphics g, Font font, LivingEntity aimed, float distance, int width) {
        float lock = smooth(OWBountyClient.aimedMs() / (float) AIM_MS);
        int x = width / 2 - NOTICE_W / 2;
        int y = Math.round(Mth.lerp(lock, 34f, 42f));
        drawTexture(g, x, y, 100, 0, NOTICE_W, NOTICE_H, lock);
        drawPortrait(g, aimed, x + 6, y + 6, 22, 22, x + 17f, y + 17f, 1f, 1.35f);
        drawFit(g, font, aimed.getDisplayName(), x + 33, y + 6, 70, 1f, argb(lock, INK), false);
        drawHealth(g, aimed, x, y, lock);
        Component health = Component.literal(Mth.ceil(aimed.getHealth()) + " / " + Mth.ceil(aimed.getMaxHealth()));
        drawFit(g, font, health, x + 33, y + 24, 40, 0.75f, argb(lock, INK_SOFT), false);
        Component blocks = Component.translatable("ow.bounty.distance", Math.round(distance));
        drawRight(g, font, blocks, x + 101, y + 24, 0.75f, argb(lock, INK_SOFT));
    }

    // ==================================================
    //                     AFFICHE
    // ==================================================

    private static void renderWanted(GuiGraphics g, Font font, long time, int width, int height) {
        float fly = easeInOut((time - OWBountyClient.POSTER_SHRINK_MS) / (float) (OWBountyClient.POSTER_END_MS - OWBountyClient.POSTER_SHRINK_MS));
        float unroll = easeOutBack(time / (float) UNROLL_MS);
        float scale = posterScale(height);
        float cx = Mth.lerp(fly, width / 2f, NOTICE_X + NOTICE_W / 2f);
        float cy = Mth.lerp(fly, height * 0.45f, height * NOTICE_Y + NOTICE_H / 2f);
        float size = scale * Mth.lerp(fly, 1f, 0.32f);
        float alpha = 1f - smooth((fly - 0.7f) / 0.3f);
        long sinceStamp = time - OWBountyClient.POSTER_STAMP_MS;
        float shake = sinceStamp >= 0 && sinceStamp < 220 ? (1f - sinceStamp / 220f) * 2.5f : 0f;
        cx += shake * Mth.sin(time * 0.11f);
        cy += shake * Mth.cos(time * 0.14f);

        if (fly < 1f && alpha > 0.02f) {
            drawPoster(g, font, OWBountyClient.portrait(), cx, cy, size, Math.max(0.02f, unroll), Mth.lerp(fly, -2f, 0f), alpha);
            if (sinceStamp >= 0) {
                drawStamp(g, font, Component.translatable("ow.bounty.signed"), cx + 15f * size, cy + 9f * size, size * 0.74f, -14f, sinceStamp, alpha);
            }
        }
    }

    private static void renderFulfilled(GuiGraphics g, Font font, long time, int width, int height) {
        float scale = posterScale(height);
        float appear = easeOutBack(time / 220f);
        float leave = smooth((time - OWBountyClient.FULFILLED_SEAL_MS) / 420f);
        float cx = width / 2f;
        float cy = height * 0.45f + leave * 26f;
        long sinceStamp = time - OWBountyClient.FULFILLED_STAMP_MS;
        float shake = sinceStamp >= 0 && sinceStamp < 260 ? (1f - sinceStamp / 260f) * 3.5f : 0f;
        cx += shake * Mth.sin(time * 0.11f);
        cy += shake * Mth.cos(time * 0.14f);
        float alpha = 1f - leave;

        if (alpha > 0.02f) {
            drawPoster(g, font, OWBountyClient.portrait(), cx, cy, scale * Math.max(0.02f, appear), 1f, 2f, alpha);
            if (sinceStamp >= 0) {
                drawStamp(g, font, Component.translatable("ow.bounty.fulfilled"), cx, cy - 3f * scale, scale * 1.2f, -16f, sinceStamp, alpha);
            }
        }
        if (sinceStamp < 120L || time > OWBountyClient.FULFILLED_ARRIVAL_MS) return;

        float born = easeOutBack((sinceStamp - 120L) / 240f);
        float fly = easeInOut((time - OWBountyClient.FULFILLED_SEAL_MS) / (float) (OWBountyClient.FULFILLED_ARRIVAL_MS - OWBountyClient.FULFILLED_SEAL_MS));
        float startX = width / 2f + 30f * scale;
        float startY = height * 0.45f + 48f * scale;
        float goalX = width / 2f + 96 + 2 * 25 + 10;
        float goalY = height - 12f;
        for (int trail = 5; trail >= 0; trail--) {
            float t = Math.max(0f, fly - trail * 0.035f);
            if (trail > 0 && fly <= 0f) continue;
            float x = bezier(startX, startX + 70f, goalX, t);
            float y = bezier(startY, startY - 90f, goalY, t);
            float size = Mth.lerp(t, scale * 1.1f, 0.55f) * Math.max(0.02f, born) * (trail == 0 ? 1f : 0.85f - trail * 0.1f);
            drawSprite(g, 200, 40, SEAL, SEAL, x, y, size, fly * 360f, trail == 0 ? 1f : 0.28f, 420f - trail);
        }
    }

    private static void renderTorn(GuiGraphics g, Font font, long time, int width, int height) {
        float scale = posterScale(height) * 0.8f;
        float appear = easeOutBack(time / 160f);
        float cx = width / 2f;
        float cy = height * 0.42f;
        float torn = Math.max(0f, (time - OWBountyClient.TORN_TEAR_MS) / 1000f);
        if (torn <= 0f) {
            float strain = time / (float) OWBountyClient.TORN_TEAR_MS;
            drawPoster(g, font, OWBountyClient.portrait(), cx + strain * 2f * Mth.sin(time * 0.2f), cy, scale * Math.max(0.02f, appear), 1f, strain * 3f, 1f);
            return;
        }
        float alpha = 1f - smooth((torn - 0.55f) / 0.6f);
        if (alpha > 0.02f) {
            float jump = Math.min(1f, torn * 6f) * 4f;
            float fall = torn * torn * 70f;
            drawSprite(g, 0, 128, POSTER_W, POSTER_H, cx - jump - torn * 12f, cy - jump + fall * 0.55f, scale, -torn * 16f, alpha, 300f);
            drawSprite(g, 96, 128, POSTER_W, POSTER_H, cx + jump + torn * 14f, cy + jump + fall, scale, torn * 22f, alpha, 301f);
        }
        float textAlpha = smooth(torn * 5f) * (1f - smooth((time - OWBountyClient.TORN_END_MS + 350L) / 350f));
        if (textAlpha <= 0.02f) return;
        String reason = switch (OWBountyClient.endResult()) {
            case HammerheadSharkEntity.RESULT_EXPIRED -> "ow.bounty.expired";
            case HammerheadSharkEntity.RESULT_ESCAPED -> "ow.bounty.escaped";
            case HammerheadSharkEntity.RESULT_STOLEN -> "ow.bounty.stolen";
            default -> "ow.bounty.broken";
        };
        g.pose().pushPose();
        g.pose().translate(0f, 0f, 430f);
        g.drawCenteredString(font, Component.translatable(reason).withStyle(ChatFormatting.BOLD), width / 2, Math.round(height * 0.42f + POSTER_H / 2f * scale) + 12, argb(textAlpha, 0xE8604A));
        g.pose().popPose();
    }

    private static void drawPoster(GuiGraphics g, Font font, @Nullable LivingEntity target, float cx, float cy, float scale, float unroll, float tilt, float alpha) {
        g.pose().pushPose();
        g.pose().translate(cx, cy, 100f);
        g.pose().mulPose(Axis.ZP.rotationDegrees(tilt));
        g.pose().scale(scale, scale * unroll, 1f);
        g.pose().translate(-POSTER_W / 2f, -POSTER_H / 2f, 0f);
        drawTexture(g, 3, 3, 0, 0, POSTER_W, POSTER_H, alpha * 0.35f, 0f);
        drawTexture(g, 0, 0, 0, 0, POSTER_W, POSTER_H, alpha, 1f);
        Component wanted = Component.translatable("ow.bounty.wanted").withStyle(ChatFormatting.BOLD);
        drawFitCentered(g, font, wanted, 48, 10, 70, 2f, argb(alpha, INK), 14);
        Component name = target == null ? Component.literal("???") : target.getDisplayName();
        drawFitCentered(g, font, name, 48, 90, 72, 1f, argb(alpha, INK), 9);
        drawFitCentered(g, font, Component.translatable("ow.bounty.reward"), 48, 104, 70, 0.75f, argb(alpha, INK_SOFT), 7);
        drawFitCentered(g, font, Component.translatable("ow.bounty.dead"), 48, 112, 66, 0.75f, argb(alpha, STAMP_RED), 7);
        g.pose().popPose();

        if (target == null || alpha < 0.45f || unroll < 0.85f) return;
        int left = Math.round(cx + (PORTRAIT_X + 2 - POSTER_W / 2f) * scale);
        int top = Math.round(cy + (PORTRAIT_Y + 2 - POSTER_H / 2f) * scale);
        int w = Math.round((PORTRAIT_W - 4) * scale);
        int h = Math.round((PORTRAIT_H - 4) * scale);
        drawPortrait(g, target, left, top, w, h, left + w / 2f, top + h / 2f, 1f, 1f);
    }

    private static void drawPortrait(GuiGraphics g, LivingEntity target, int x, int y, int w, int h, float cx, float cy, float alpha, float zoom) {
        if (w < 4 || h < 4) return;
        float bodyRot = target.yBodyRot;
        float yRot = target.getYRot();
        float xRot = target.getXRot();
        float headRot = target.yHeadRot;
        float headRotO = target.yHeadRotO;
        int deathTime = target.deathTime;
        int hurtTime = target.hurtTime;
        float turn = 180f + 32f;
        target.yBodyRot = turn;
        target.setYRot(turn);
        target.setXRot(0f);
        target.yHeadRot = turn;
        target.yHeadRotO = turn;
        target.deathTime = 0;
        target.hurtTime = 0;

        float bulk = Math.max(target.getBbWidth() * 1.15f, target.getBbHeight());
        float scale = Math.min(w, h) * 0.78f * zoom / Math.max(0.35f, bulk);
        Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).rotateX(0.12f);
        g.enableScissor(x, y, x + w, y + h);
        g.pose().pushPose();
        g.pose().translate(0f, 0f, 120f);
        InventoryScreen.renderEntityInInventory(g, cx, cy, scale / target.getScale(), new Vector3f(0f, target.getBbHeight() / 2f * 1.0f, 0f), pose, null, target);
        g.pose().popPose();
        g.disableScissor();

        target.yBodyRot = bodyRot;
        target.setYRot(yRot);
        target.setXRot(xRot);
        target.yHeadRot = headRot;
        target.yHeadRotO = headRotO;
        target.deathTime = deathTime;
        target.hurtTime = hurtTime;
    }

    private static void drawStamp(GuiGraphics g, Font font, Component label, float cx, float cy, float scale, float tilt, long time, float alpha) {
        float slam = Mth.clamp(time / 110f, 0f, 1f);
        float size = scale * Mth.lerp(slam * slam, 2.6f, 1f);
        float opacity = alpha * Mth.lerp(slam, 0.25f, 1f);
        g.pose().pushPose();
        g.pose().translate(cx, cy, 400f);
        g.pose().mulPose(Axis.ZP.rotationDegrees(tilt));
        g.pose().scale(size, size, 1f);
        drawTexture(g, -STAMP_W / 2, -STAMP_H / 2, 100, 40, STAMP_W, STAMP_H, opacity);
        g.pose().translate(0f, 0f, 1f);
        drawFitCentered(g, font, label.copy().withStyle(ChatFormatting.BOLD), 0, -STAMP_H / 2 + 6, STAMP_W - 14, 1.6f, argb(opacity, STAMP_RED), 14);
        g.pose().popPose();
    }

    // ==================================================
    //                 AVIS ET MARQUEUR
    // ==================================================

    private static void renderNotice(GuiGraphics g, Font font, HammerheadSharkEntity shark, float shown, int height) {
        LivingEntity target = OWBountyClient.portrait();
        int x = Math.round(Mth.lerp(shown, -NOTICE_W, NOTICE_X));
        int y = Math.round(height * NOTICE_Y);
        int remaining = shark.getContractRemaining();
        boolean urgent = remaining < URGENT_TICKS;
        drawTexture(g, x, y, 100, 0, NOTICE_W, NOTICE_H, 1f);
        if (target != null) drawPortrait(g, target, x + 6, y + 6, 22, 22, x + 17f, y + 17f, 1f, 1.35f);
        Component name = target == null ? Component.literal("???") : target.getDisplayName();
        drawFit(g, font, name, x + 33, y + 6, 68, 1f, argb(1f, INK), false);
        if (target != null) drawHealth(g, target, x, y, 1f);

        int seconds = Mth.ceil(remaining / 20f);
        boolean blink = urgent && (System.currentTimeMillis() / 260L) % 2L == 0L;
        Component timer = Component.literal(String.format("%d:%02d", seconds / 60, seconds % 60));
        drawFit(g, font, timer, x + 33, y + 24, 40, 0.75f, argb(1f, urgent ? (blink ? 0xD42A20 : STAMP_RED) : INK_SOFT), false);
        if (contractMarker != null) {
            drawRight(g, font, Component.translatable("ow.bounty.distance", Math.round(contractMarker.distance)), x + 99, y + 24, 0.75f, argb(1f, INK_SOFT));
        }
    }

    private static void drawHealth(GuiGraphics g, LivingEntity target, int x, int y, float alpha) {
        float ratio = Mth.clamp(target.getHealth() / Math.max(1f, target.getMaxHealth()), 0f, 1f);
        int fill = Math.round(72 * ratio);
        if (fill <= 0) return;
        g.fill(x + 34, y + 18, x + 34 + fill, y + 22, argb(alpha, 0x96161A));
        g.fill(x + 34, y + 18, x + 34 + fill, y + 19, argb(alpha, 0xD8443A));
        g.fill(x + 34, y + 21, x + 34 + fill, y + 22, argb(alpha, 0x640C12));
    }

    private static void renderContractMarker(GuiGraphics g, Font font, float shown, int width, int height) {
        Marker marker = contractMarker;
        if (marker == null) return;
        float pulse = 1f + 0.06f * Mth.sin(System.currentTimeMillis() / 200f);
        boolean near = marker.distance < 5f;
        if (marker.visible && marker.y < height - MARKER_BOTTOM_MARGIN + 10) {
            float alpha = shown * (near ? 0.4f : 0.95f);
            drawSprite(g, 100, 72, 13, 13, marker.x, marker.y, pulse, 0f, alpha, 0f);
            if (near) return;
            Component distance = Component.translatable("ow.bounty.distance", Math.round(marker.distance));
            g.pose().pushPose();
            g.pose().translate(marker.x, marker.y + 9f, 0f);
            g.pose().scale(0.75f, 0.75f, 1f);
            g.drawCenteredString(font, distance, 0, 0, argb(alpha, 0xFFD9C0));
            g.pose().popPose();
            return;
        }
        float halfW = width / 2f - MARKER_MARGIN;
        float halfH = height / 2f - MARKER_BOTTOM_MARGIN;
        float x = width / 2f + Mth.cos(marker.angle) * halfW;
        float y = height / 2f + Mth.sin(marker.angle) * halfH;
        drawSprite(g, 118, 72, 11, 9, x, y, 1.3f * pulse, (float) Math.toDegrees(marker.angle) + 90f, shown, 0f);
        Component distance = Component.literal(Integer.toString(Math.round(marker.distance)));
        float inX = x - Mth.cos(marker.angle) * 13f;
        float inY = y - Mth.sin(marker.angle) * 13f;
        g.pose().pushPose();
        g.pose().translate(inX, inY - 3f, 0f);
        g.pose().scale(0.75f, 0.75f, 1f);
        g.drawCenteredString(font, distance, 0, 0, argb(shown, 0xFFD9C0));
        g.pose().popPose();
    }

    private static void renderBreakPrompt(GuiGraphics g, Font font, int width, int height) {
        if (!OWBountyClient.isBreakPromptActive()) return;
        float ratio = OWBountyClient.breakPromptRatio();
        float alpha = Math.min(1f, ratio * 5f);
        int y = height - 94;
        g.drawCenteredString(font, Component.translatable("ow.bounty.confirm_break"), width / 2, y, argb(alpha, 0xFFB8A0));
        int half = Math.round(40 * ratio);
        g.fill(width / 2 - 41, y + 11, width / 2 + 41, y + 14, argb(alpha * 0.6f, 0x140405));
        g.fill(width / 2 - half, y + 12, width / 2 + half, y + 13, argb(alpha, AIM));
    }

    // ==================================================
    //                    FRÉNÉSIE
    // ==================================================

    private static void renderFrenzyVignette(GuiGraphics g, HammerheadSharkEntity shark, int width, int height, float partialTick) {
        float blend = shark.frenzyBlend(partialTick);
        if (blend <= 0.01f) return;
        float strength = (float) Math.max(1, shark.getFrenzyPoints()) / OWAttacksConstants.HammerheadShark.FRENZY_MAX_POINTS;
        float beat = (float) Math.exp(-OWBountyClient.heartbeatMs() / 190f);
        float alpha = blend * (Mth.lerp(strength, 0.14f, 0.3f) + Mth.lerp(strength, 0.12f, 0.24f) * beat);
        drawVignette(g, width, height, BLOOD, Math.min(0.9f, alpha));
    }

    public static void drawBloodNotches(GuiGraphics g, HammerheadSharkEntity shark, int cardX, int cardY) {
        int max = OWAttacksConstants.HammerheadShark.FRENZY_MAX_POINTS;
        boolean frenzied = shark.isFrenzied();
        float lit = frenzied ? shark.getFrenzyPoints() * shark.getFrenzyRatio() : OWBountyClient.shownPoints();
        long gain = OWBountyClient.pointGainMs();
        int top = cardY - 6;
        g.fill(cardX, top - 1, cardX + max * 2 + 1, top + 4, 0xC0140608);
        for (int i = 0; i < max; i++) {
            int x = cardX + 1 + i * 2;
            boolean on = i < Mth.ceil(lit);
            g.fill(x, top, x + 1, top + 3, on ? (frenzied ? 0xFFFF4A30 : 0xFFC01A1E) : 0xFF3A1A1C);
            if (on && !frenzied) g.fill(x, top, x + 1, top + 1, 0xFFE8604A);
        }
        if (!frenzied && gain < 700L && OWBountyClient.shownPoints() > 0) {
            float fade = 1f - gain / 700f;
            int x = cardX + 1 + (OWBountyClient.shownPoints() - 1) * 2;
            int grow = Math.round(3 * (1f - fade));
            g.fill(x - grow, top - grow, x + 1 + grow, top + 3 + grow, argb(fade * 0.8f, 0xFF6A4A));
        }
    }

    // ==================================================
    //                     OUTILS
    // ==================================================

    private static float posterScale(int height) {
        return Mth.clamp(height * 0.56f / POSTER_H, 0.7f, 1.6f);
    }

    private static void drawVignette(GuiGraphics g, int width, int height, int rgb, float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f, alpha);
        g.blit(VIGNETTE, 0, 0, width, height, 0f, 0f, 256, 256, 256, 256);
        g.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }

    private static void drawTexture(GuiGraphics g, int x, int y, int u, int v, int w, int h, float alpha) {
        drawTexture(g, x, y, u, v, w, h, alpha, 1f);
    }

    private static void drawTexture(GuiGraphics g, int x, int y, int u, int v, int w, int h, float alpha, float shade) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(shade, shade, shade, alpha);
        g.blit(TEXTURE, x, y, u, v, w, h);
        g.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }

    private static void drawSprite(GuiGraphics g, int u, int v, int w, int h, float cx, float cy, float scale, float rotation, float alpha, float z) {
        g.pose().pushPose();
        g.pose().translate(cx, cy, z);
        g.pose().mulPose(Axis.ZP.rotationDegrees(rotation));
        g.pose().scale(scale, scale, 1f);
        g.pose().translate(-w / 2f, -h / 2f, 0f);
        drawTexture(g, 0, 0, u, v, w, h, alpha);
        g.pose().popPose();
    }

    private static void drawFit(GuiGraphics g, Font font, Component text, float x, float y, int maxWidth, float maxScale, int color, boolean shadow) {
        float scale = Math.min(maxScale, (float) maxWidth / Math.max(1, font.width(text)));
        g.pose().pushPose();
        g.pose().translate(x, y + (maxScale - scale) * 4f, 0f);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, text, 0, 0, color, shadow);
        g.pose().popPose();
    }

    private static void drawFitCentered(GuiGraphics g, Font font, Component text, float cx, float y, int maxWidth, float maxScale, int color, int boxHeight) {
        float scale = Math.min(maxScale, (float) maxWidth / Math.max(1, font.width(text)));
        g.pose().pushPose();
        g.pose().translate(cx, y + (boxHeight - 8f * scale) / 2f, 0f);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, text, -font.width(text) / 2, 0, color, false);
        g.pose().popPose();
    }

    private static void drawRight(GuiGraphics g, Font font, Component text, float right, float y, float scale, int color) {
        g.pose().pushPose();
        g.pose().translate(right - font.width(text) * scale, y, 0f);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, text, 0, 0, color, false);
        g.pose().popPose();
    }

    private static int argb(float alpha, int rgb) {
        return (Mth.clamp(Math.round(alpha * 255f), 5, 255) << 24) | (rgb & 0xFFFFFF);
    }

    private static float smooth(float t) {
        t = Mth.clamp(t, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    private static float easeInOut(float t) {
        t = Mth.clamp(t, 0f, 1f);
        return t < 0.5f ? 4f * t * t * t : 1f - (float) Math.pow(-2f * t + 2f, 3) / 2f;
    }

    private static float easeOutBack(float t) {
        t = Mth.clamp(t, 0f, 1f);
        float c = 1.4f;
        return 1f + (c + 1f) * (float) Math.pow(t - 1f, 3) + c * (float) Math.pow(t - 1f, 2);
    }

    private static float bezier(float from, float control, float to, float t) {
        float u = 1f - t;
        return u * u * from + 2f * u * t * control + t * t * to;
    }
}
