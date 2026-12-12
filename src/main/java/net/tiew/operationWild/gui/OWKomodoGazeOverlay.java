package net.tiew.operationWild.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWKomodoGazeOverlay {

    private OWKomodoGazeOverlay() {}

    private static final int COLOR_GAZE = 0x9BE03A;
    private static final int COLOR_PUPIL = 0x1E2A10;
    private static final int COLOR_SHADOW = 0x000000;
    private static final long ACQUIRE_MS = 220L;

    private static final Matrix4f projection = new Matrix4f();
    private static boolean markerVisible = false;
    private static float markerX, markerY, markerRadius;
    private static double markerDistance;
    private static int markerTargetId = -1;
    private static long markerAcquiredMs = 0L;

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            projection.set(RenderSystem.getProjectionMatrix());
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;

        markerVisible = false;
        KomodoDragonEntity komodo = ridingKomodo();
        LivingEntity target = komodo == null ? null : komodo.getGazeTarget();
        if (target == null) {
            markerTargetId = -1;
            return;
        }
        if (target.getId() != markerTargetId) {
            markerTargetId = target.getId();
            markerAcquiredMs = System.currentTimeMillis();
        }

        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 base = target.getPosition(partial);
        Vec3 center = base.add(0, target.getBbHeight() * 0.5, 0);
        Vec3 top = base.add(0, target.getBbHeight(), 0);

        Camera camera = event.getCamera();
        Matrix4f projView = new Matrix4f(projection).rotate(new Quaternionf(camera.rotation()).conjugate());
        float[] centerScreen = project(projView, camera, center);
        float[] topScreen = project(projView, camera, top);
        if (centerScreen == null || topScreen == null) return;

        markerX = centerScreen[0];
        markerY = centerScreen[1];
        markerRadius = Mth.clamp(Math.abs(centerScreen[1] - topScreen[1]) * 1.05f, 9f, 48f);
        markerDistance = camera.getPosition().distanceTo(center);
        markerVisible = true;
    }

    private static float[] project(Matrix4f projView, Camera camera, Vec3 point) {
        Vec3 relative = point.subtract(camera.getPosition());
        Vector4f clip = new Vector4f((float) relative.x, (float) relative.y, (float) relative.z, 1f);
        projView.transform(clip);
        if (clip.w <= 0.001f) return null;
        Minecraft mc = Minecraft.getInstance();
        float width = mc.getWindow().getGuiScaledWidth();
        float height = mc.getWindow().getGuiScaledHeight();
        return new float[]{(clip.x / clip.w + 1f) * 0.5f * width, (1f - clip.y / clip.w) * 0.5f * height};
    }

    private static KomodoDragonEntity ridingKomodo() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return null;
        if (!(mc.player.getVehicle() instanceof KomodoDragonEntity komodo)) return null;
        if (komodo.getControllingPassenger() != mc.player) return null;
        return komodo;
    }

    public static void render(GuiGraphics g, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || !markerVisible) return;
        KomodoDragonEntity komodo = ridingKomodo();
        if (komodo == null || !komodo.hasGazeLock()) return;
        drawEye(g, markerX, markerY, markerRadius);
    }

    private static void drawEye(GuiGraphics g, float x, float y, float radius) {
        long now = System.currentTimeMillis();
        float appear = Mth.clamp((now - markerAcquiredMs) / (float) ACQUIRE_MS, 0f, 1f);
        float eased = 1f - (1f - appear) * (1f - appear) * (1f - appear);
        float pulse = 1f + 0.05f * (float) Math.sin(now / 180.0);
        float r = radius * Mth.lerp(eased, 2.1f, 1f) * pulse;
        int alpha = (int) (eased * 230f);
        int color = (alpha << 24) | COLOR_GAZE;
        int shadow = ((alpha / 2) << 24) | COLOR_SHADOW;
        int arm = Math.max(4, Math.round(r * 0.4f));

        g.pose().pushPose();
        g.pose().translate(x, y, 0f);
        for (int i = 0; i < 4; i++) {
            g.pose().pushPose();
            g.pose().mulPose(Axis.ZP.rotationDegrees(45f + i * 90f));
            int corner = Math.round(r);
            g.fill(-corner - 1, -corner - 1, -corner + arm + 1, -corner + 2, shadow);
            g.fill(-corner - 1, -corner - 1, -corner + 2, -corner + arm + 1, shadow);
            g.fill(-corner, -corner, -corner + arm, -corner + 1, color);
            g.fill(-corner, -corner, -corner + 1, -corner + arm, color);
            g.pose().popPose();
        }
        g.pose().popPose();

        float blink = (now % 4200L) < 140L ? 0.15f : 1f;
        int eyeW = 5;
        int eyeH = Math.max(1, Math.round(3 * blink));
        int slit = Math.max(1, Math.round(4 * blink));
        int ix = Math.round(x);
        int iy = Math.round(y);
        g.fill(ix - eyeW - 1, iy - eyeH - 1, ix + eyeW + 1, iy + eyeH + 1, shadow);
        g.fill(ix - eyeW, iy - eyeH, ix + eyeW, iy + eyeH, color);
        g.fill(ix - 1, iy - Math.min(slit, eyeH), ix + 1, iy + Math.min(slit, eyeH), (alpha << 24) | COLOR_PUPIL);

        Font font = Minecraft.getInstance().font;
        String text = Math.round(markerDistance) + " m";
        float scale = 0.7f;
        g.pose().pushPose();
        g.pose().translate(x - font.width(text) * scale / 2f, y + r + 4f, 0f);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, text, 0, 0, color, true);
        g.pose().popPose();
    }
}
