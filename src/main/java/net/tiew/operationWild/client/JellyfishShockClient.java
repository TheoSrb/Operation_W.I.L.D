package net.tiew.operationWild.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class JellyfishShockClient {

    private static final float JOLT_INTENSITY = 1f;
    private static final float PULSE_INTENSITY = 0.42f;
    private static final float DECAY = 0.8f;
    private static final float SHAKE_DEGREES = 3.2f;
    private static final float CARRIER_GLOW_INTENSITY = 0.22f;
    private static final int EDGE_BANDS = 7;
    private static final int BOLTS_PER_JOLT = 5;
    private static final int BOLT_LIFETIME = 3;
    private static final RandomSource RANDOM = RandomSource.create();

    private static float intensity;
    private static float intensityO;
    private static int boltTicks;
    private static long boltSeed;

    private JellyfishShockClient() {}

    public static void receive(int jellyfishId, boolean jolt) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) return;
        Entity source = level.getEntity(jellyfishId);
        if (source != null && !(source instanceof JellyfishEntity)) return;

        intensity = Math.max(intensity, jolt ? JOLT_INTENSITY : PULSE_INTENSITY);
        if (jolt) {
            boltTicks = BOLT_LIFETIME;
            boltSeed = RANDOM.nextLong();
        } else if (RANDOM.nextFloat() < 0.5f) {
            boltTicks = 2;
            boltSeed = RANDOM.nextLong();
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            intensity = intensityO = 0f;
            boltTicks = 0;
            return;
        }
        if (mc.isPaused()) return;

        intensityO = intensity;
        intensity *= DECAY;
        if (intensity < 0.01f) intensity = 0f;

        float carrierGlow = carriedGlow(mc.player);
        if (carrierGlow > 0f) intensity = Math.max(intensity, carrierGlow * CARRIER_GLOW_INTENSITY);

        if (boltTicks > 0 && --boltTicks % 2 == 0) boltSeed = RANDOM.nextLong();
    }

    private static float carriedGlow(Player player) {
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof JellyfishEntity jellyfish && jellyfish.isCarried()) return jellyfish.electricGlow(1f);
        }
        return 0f;
    }

    private static float current(float partialTick) {
        return Mth.lerp(partialTick, intensityO, intensity);
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        float shake = current((float) event.getPartialTick());
        if (shake <= 0.02f) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float time = (mc.player.tickCount + (float) event.getPartialTick()) * 2.7f;
        float amount = shake * shake * SHAKE_DEGREES;
        event.setPitch(event.getPitch() + Mth.sin(time * 3.1f) * amount * 0.6f);
        event.setYaw(event.getYaw() + Mth.sin(time * 2.3f + 1.7f) * amount * 0.5f);
        event.setRoll(event.getRoll() + Mth.sin(time * 4.3f + 0.4f) * amount);
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        DeltaTracker delta = event.getPartialTick();
        float shock = current(delta.getGameTimeDeltaPartialTick(false));
        if (shock <= 0.01f) return;

        GuiGraphics graphics = event.getGuiGraphics();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        float flicker = 0.75f + 0.25f * Mth.sin((mc.player.tickCount + delta.getGameTimeDeltaPartialTick(false)) * 5.3f);
        renderEdges(graphics, width, height, shock * flicker);
        if (boltTicks > 0) renderBolts(graphics, width, height, shock);
    }

    private static void renderEdges(GuiGraphics graphics, int width, int height, float strength) {
        int depth = Math.max(8, Math.min(width, height) / 5);
        for (int band = 0; band < EDGE_BANDS; band++) {
            float t = band / (float) EDGE_BANDS;
            int inset = (int) (depth * t);
            int next = (int) (depth * (band + 1) / (float) EDGE_BANDS);
            float fade = (1f - t) * (1f - t);
            int alpha = (int) (strength * fade * 150f);
            if (alpha <= 0) continue;
            int color = (alpha << 24) | mixColor(t);
            graphics.fill(0, inset, width, next, color);
            graphics.fill(0, height - next, width, height - inset, color);
            graphics.fill(inset, next, next, height - next, color);
            graphics.fill(width - next, next, width - inset, height - next, color);
        }
    }

    private static int mixColor(float t) {
        int r = (int) Mth.lerp(t, 0xB8, 0x4A);
        int g = (int) Mth.lerp(t, 0xF4, 0x9E);
        int b = (int) Mth.lerp(t, 0xFF, 0xF0);
        return (r << 16) | (g << 8) | b;
    }

    private static void renderBolts(GuiGraphics graphics, int width, int height, float strength) {
        RandomSource random = RandomSource.create(boltSeed);
        int bolts = Math.max(2, Math.round(BOLTS_PER_JOLT * strength));
        int alpha = (int) (Mth.clamp(strength, 0f, 1f) * 230f);
        int core = (alpha << 24) | 0xF2FDFF;
        int halo = ((alpha / 3) << 24) | 0x7FD8FF;
        for (int i = 0; i < bolts; i++) {
            int side = random.nextInt(4);
            float along = 0.08f + random.nextFloat() * 0.84f;
            float x = side < 2 ? along * width : (side == 2 ? 0 : width);
            float y = side < 2 ? (side == 0 ? 0 : height) : along * height;
            float inwardX = side == 2 ? 1 : side == 3 ? -1 : 0;
            float inwardY = side == 0 ? 1 : side == 1 ? -1 : 0;
            float reach = Math.min(width, height) * (0.12f + random.nextFloat() * 0.14f);
            int segments = 5 + random.nextInt(3);
            for (int s = 0; s < segments; s++) {
                float step = reach / segments;
                float jitter = (random.nextFloat() - 0.5f) * step * 1.6f;
                float nx = x + inwardX * step + (inwardX == 0 ? jitter : 0);
                float ny = y + inwardY * step + (inwardY == 0 ? jitter : 0);
                drawSegment(graphics, x, y, nx, ny, halo, 3);
                drawSegment(graphics, x, y, nx, ny, core, 1);
                x = nx;
                y = ny;
            }
        }
    }

    private static void drawSegment(GuiGraphics graphics, float x0, float y0, float x1, float y1, int color, int thickness) {
        int steps = (int) Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        int half = thickness / 2;
        for (int i = 0; i <= steps; i++) {
            float t = steps == 0 ? 0f : i / (float) steps;
            int px = (int) Mth.lerp(t, x0, x1);
            int py = (int) Mth.lerp(t, y0, y1);
            graphics.fill(px - half, py - half, px - half + thickness, py - half + thickness, color);
        }
    }
}
