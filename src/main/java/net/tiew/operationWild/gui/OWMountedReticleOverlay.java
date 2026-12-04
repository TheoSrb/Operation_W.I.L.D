package net.tiew.operationWild.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.ClientConfig;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWMountedReticleOverlay {

    private static final double AIM_REACH = 64.0;
    private static final int COLOR_IDLE = 0xF2F2EC;
    private static final int COLOR_TARGET = 0xF0563C;
    private static final int OUTLINE = 0x000000;
    private static final float FADE_SPEED = 10f;
    private static final float DEPTH_SPEED = 12f;

    private static final Matrix4f PROJECTION = new Matrix4f();
    private static boolean visible;
    private static boolean onTarget;
    private static float targetX;
    private static float targetY;
    private static double smoothedDepth = Double.NaN;
    private static long lastDepthMs;
    private static float alpha;
    private static float targetBlend;
    private static long lastFrameMs;

    private OWMountedReticleOverlay() {
    }

    private static boolean shouldShow(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return false;
        if (!ClientConfig.get(ClientConfig.MOUNTED_RETICLE)) return false;
        if (!(player.getVehicle() instanceof OWEntity)) return false;
        if (mc.options.getCameraType().isFirstPerson() || mc.options.getCameraType().isMirrored()) return false;
        if (mc.getCameraEntity() != player || mc.options.hideGui) return false;
        return mc.screen == null;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            PROJECTION.set(RenderSystem.getProjectionMatrix());
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;

        Minecraft mc = Minecraft.getInstance();
        visible = false;
        if (!shouldShow(mc)) {
            smoothedDepth = Double.NaN;
            return;
        }

        LocalPlayer player = mc.player;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 eye = player.getEyePosition(partial);
        Vec3 look = player.getViewVector(partial);
        Vec3 end = eye.add(look.scale(AIM_REACH));

        BlockHitResult blockHit = mc.level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        Vec3 aim = blockHit.getType() == HitResult.Type.MISS ? end : blockHit.getLocation();

        Entity mount = player.getRootVehicle();
        AABB sweep = player.getBoundingBox().expandTowards(look.scale(AIM_REACH)).inflate(1.0);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(mc.level, player, eye, aim, sweep,
                e -> e.isPickable() && !e.isSpectator() && e != mount && e.getRootVehicle() != mount, 0f);
        onTarget = entityHit != null;
        if (entityHit != null) aim = entityHit.getLocation();

        long now = net.minecraft.Util.getMillis();
        float depthDt = lastDepthMs == 0L ? 0f : Math.min(0.1f, (now - lastDepthMs) / 1000f);
        lastDepthMs = now;
        double depth = eye.distanceTo(aim);
        if (Double.isNaN(smoothedDepth)) smoothedDepth = depth;
        else smoothedDepth += (depth - smoothedDepth) * Math.min(1.0, depthDt * DEPTH_SPEED);
        aim = eye.add(look.scale(smoothedDepth));

        Camera camera = event.getCamera();
        Matrix4f view = new Matrix4f().rotate(new Quaternionf(camera.rotation()).conjugate());
        Vec3 relative = aim.subtract(camera.getPosition());
        Vector4f local = view.transform(new Vector4f((float) relative.x, (float) relative.y, (float) relative.z, 1f));
        Vector4f clip = new Matrix4f(PROJECTION).transform(new Vector4f(local));
        if (clip.w <= 0.05f) return;

        float width = mc.getWindow().getGuiScaledWidth();
        float height = mc.getWindow().getGuiScaledHeight();
        targetX = (clip.x / clip.w + 1f) * 0.5f * width;
        targetY = (1f - clip.y / clip.w) * 0.5f * height;
        visible = targetX >= 0f && targetY >= 0f && targetX <= width && targetY <= height;
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        long now = net.minecraft.Util.getMillis();
        float dt = lastFrameMs == 0L ? 0f : Math.min(0.1f, (now - lastFrameMs) / 1000f);
        lastFrameMs = now;

        boolean show = visible && shouldShow(mc);
        alpha = Mth.clamp(alpha + (show ? dt : -dt) * FADE_SPEED, 0f, 1f);
        targetBlend = Mth.clamp(targetBlend + (onTarget && show ? dt : -dt) * FADE_SPEED, 0f, 1f);
        if (alpha <= 0f) return;

        GuiGraphics graphics = event.getGuiGraphics();
        int cx = 0;
        int cy = 0;
        int color = lerpColor(COLOR_IDLE, COLOR_TARGET, targetBlend);
        int a = (int) (alpha * 230f);
        int outline = ((int) (alpha * 140f) << 24) | OUTLINE;
        int fill = (a << 24) | color;
        int gap = 2 + Math.round(targetBlend);

        RenderSystem.enableBlend();
        graphics.pose().pushPose();
        graphics.pose().translate(targetX - 0.5f, targetY - 0.5f, 0f);
        graphics.drawManaged(() -> {
            drawArms(graphics, cx, cy, gap, 3, outline, 1);
            graphics.fill(cx - 1, cy - 1, cx + 2, cy + 2, outline);
            drawArms(graphics, cx, cy, gap, 3, fill, 0);
            graphics.fill(cx, cy, cx + 1, cy + 1, fill);
        });
        graphics.pose().popPose();
        RenderSystem.disableBlend();
    }

    private static void drawArms(GuiGraphics graphics, int cx, int cy, int gap, int length, int color, int pad) {
        graphics.fill(cx - gap - length - pad, cy - pad, cx - gap + pad, cy + 1 + pad, color);
        graphics.fill(cx + 1 + gap - pad, cy - pad, cx + 1 + gap + length + pad, cy + 1 + pad, color);
        graphics.fill(cx - pad, cy - gap - length - pad, cx + 1 + pad, cy - gap + pad, color);
        graphics.fill(cx - pad, cy + 1 + gap - pad, cx + 1 + pad, cy + 1 + gap + length + pad, color);
    }

    private static int lerpColor(int from, int to, float t) {
        int r = (int) Mth.lerp(t, (from >> 16) & 0xFF, (to >> 16) & 0xFF);
        int g = (int) Mth.lerp(t, (from >> 8) & 0xFF, (to >> 8) & 0xFF);
        int b = (int) Mth.lerp(t, from & 0xFF, to & 0xFF);
        return (r << 16) | (g << 8) | b;
    }
}
