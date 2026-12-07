package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SlothRewind;
import net.tiew.operationWild.entity.misc.SlothRewind.Frame;
import net.tiew.operationWild.entity.misc.SlothStatus;
import net.tiew.operationWild.gui.OWMountAlertOverlay;

import java.util.List;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class SlothRewindClient {

    private static final int TINT = 0xffc83a;
    private static final int VIGNETTE = 0xf2a81c;
    private static final float TINT_ALPHA = 0.16f;
    private static final float VIGNETTE_ALPHA = 0.6f;
    private static final float FADE_IN_TICKS = 6f;
    private static final float FADE_OUT_TICKS = 10f;

    private static final int POSITION_SMOOTHING = 2;
    private static final int ROTATION_SMOOTHING = 7;
    private static final float ROLL_DEGREES = 9f;
    private static final float ROLL_WAVES = 1.25f;
    private static final float FOV_SWELL = 0.14f;

    private static double[][] track;
    private static int duration;
    private static int tick;

    private SlothRewindClient() {}

    public static void start(int replayTicks, List<Frame> frames) {
        if (frames.size() < 2 || replayTicks <= 0) return;
        int n = frames.size();
        double[][] raw = new double[5][n];
        float yaw = frames.get(0).yRot();
        for (int i = 0; i < n; i++) {
            Frame frame = frames.get(i);
            if (i > 0) yaw += Mth.wrapDegrees(frame.yRot() - frames.get(i - 1).yRot());
            raw[0][i] = frame.x();
            raw[1][i] = frame.y();
            raw[2][i] = frame.z();
            raw[3][i] = yaw;
            raw[4][i] = frame.xRot();
        }
        double[][] smooth = new double[5][];
        for (int c = 0; c < 5; c++) smooth[c] = smooth(raw[c], c < 3 ? POSITION_SMOOTHING : ROTATION_SMOOTHING);
        track = smooth;
        duration = replayTicks;
        tick = 0;
    }

    private static double[] smooth(double[] values, int radius) {
        int n = values.length;
        double[] out = new double[n];
        for (int i = 0; i < n; i++) {
            int r = Math.min(radius, Math.min(i, n - 1 - i));
            double sum = 0, weights = 0;
            for (int k = -r; k <= r; k++) {
                double w = r + 1 - Math.abs(k);
                sum += values[i + k] * w;
                weights += w;
            }
            out[i] = sum / weights;
        }
        return out;
    }

    private static float progress(float time) {
        return Mth.clamp(time / duration, 0f, 1f);
    }

    private static double channel(int c, float time) {
        double[] values = track[c];
        int n = values.length;
        double index = SlothRewind.ease(progress(time)) * (n - 1);
        int i1 = Mth.clamp(Mth.floor(index), 0, n - 1);
        int i2 = Math.min(i1 + 1, n - 1);
        int i0 = Math.max(i1 - 1, 0);
        int i3 = Math.min(i2 + 1, n - 1);
        double t = index - i1;
        double p0 = values[i0], p1 = values[i1], p2 = values[i2], p3 = values[i3];
        double t2 = t * t, t3 = t2 * t;
        return 0.5 * ((2 * p1) + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t2 + (-p0 + 3 * p1 - 3 * p2 + p3) * t3);
    }

    private static float envelope(float time) {
        float s = Mth.sin(progress(time) * Mth.PI);
        return s * s;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (track == null) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || !player.isAlive()) {
            track = null;
            return;
        }
        if (mc.isPaused()) return;
        tick++;
        player.setDeltaMovement(Vec3.ZERO);
        player.setPos(channel(0, tick), channel(1, tick), channel(2, tick));
        float yaw = (float) channel(3, tick);
        player.setYRot(yaw);
        player.setXRot((float) channel(4, tick));
        player.setYHeadRot(yaw);
        player.resetFallDistance();
        for (Entity passenger : player.getIndirectPassengers()) {
            Entity vehicle = passenger.getVehicle();
            if (vehicle != null) vehicle.positionRider(passenger);
        }
        if (tick >= duration) track = null;
    }

    private static float cameraTime(double partialTick) {
        return Math.max(0f, tick - 1 + (float) partialTick);
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (track == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || event.getCamera().getEntity() != mc.player) return;
        float time = cameraTime(event.getPartialTick());
        float yaw = (float) channel(3, time);
        float pitch = (float) channel(4, time);
        float roll = ROLL_DEGREES * envelope(time) * Mth.sin(progress(time) * Mth.TWO_PI * ROLL_WAVES);
        if (mc.options.getCameraType().isMirrored()) {
            yaw += 180f;
            pitch = -pitch;
            roll = -roll;
        }
        event.setYaw(yaw);
        event.setPitch(pitch);
        event.setRoll(event.getRoll() + roll);
    }

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (track == null || !event.usedConfiguredFov()) return;
        float time = cameraTime(event.getPartialTick());
        event.setFOV(event.getFOV() * (1.0 + FOV_SWELL * envelope(time)));
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !SlothStatus.isActive(mc.player, SlothStatus.REWIND)) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float elapsed = SlothStatus.elapsed(mc.player, SlothStatus.REWIND, partial);
        float remaining = SlothStatus.remaining(mc.player, SlothStatus.REWIND, partial);
        float level = Math.min(Mth.clamp(elapsed / FADE_IN_TICKS, 0f, 1f), Mth.clamp(remaining / FADE_OUT_TICKS, 0f, 1f));
        level = level * level * (3f - 2f * level);
        if (level <= 0.002f) return;
        float shimmer = 0.85f + 0.15f * Mth.sin((mc.player.tickCount + partial) * 0.45f);
        int alpha = (int) (255 * TINT_ALPHA * level * shimmer);
        event.getGuiGraphics().fill(0, 0, event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight(), (alpha << 24) | TINT);
        OWMountAlertOverlay.drawVignette(event.getGuiGraphics(), VIGNETTE, VIGNETTE_ALPHA * level, Mth.lerp(level, 1.5f, 1.18f));
    }
}
