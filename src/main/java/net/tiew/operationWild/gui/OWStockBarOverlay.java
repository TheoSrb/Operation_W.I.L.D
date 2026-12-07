package net.tiew.operationWild.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWStockBarOverlay {

    public record Palette(int lit, int highlight, int unlit, int background, int glow, int flash) {
    }

    public static final Palette FEATHERS = new Palette(0x2FB4C4, 0x9CF2EA, 0x103238, 0x061416, 0x6FE8F0, 0xC8FFF6);
    public static final Palette ACID = new Palette(0x86CF2C, 0xD8FF7A, 0x23361A, 0x0A1206, 0xB4F048, 0xEEFFB0);
    public static final Palette BLUBBER = new Palette(0xD9A85A, 0xFFE6AE, 0x3A2C1A, 0x140E06, 0xF0C47A, 0xFFF2D0);
    public static final Palette SPIN = new Palette(0x5AA4FF, 0xC6E4FF, 0x15283E, 0x060E18, 0x8CC4FF, 0xE4F2FF);
    public static final Palette CLAN = new Palette(0xE39A2E, 0xFFDE96, 0x3A2610, 0x140C04, 0xFFC25A, 0xFFF0C8);
    public static final Palette DISTRESS = new Palette(0xD9542E, 0xFFAA86, 0x3A1A12, 0x140604, 0xFF7A4A, 0xFFE0D0);
    public static final Palette SILK = new Palette(0xD8D4E6, 0xFFFFFF, 0x2E2C36, 0x0E0D12, 0xEAE6FF, 0xFFFFFF);
    public static final Palette MOSS = new Palette(0x6E9E34, 0xB8E070, 0x24321A, 0x0A1006, 0x9CCB52, 0xE4FFC0);

    private static final int CARD_SIZE = OWAttackCards.CARD_SIZE;
    private static final int MAX_PER_ROW = 10;
    private static final long FLIGHT_MS = 700L;
    private static final long BORN_MS = 140L;
    private static final long STAGGER_MS = 110L;
    private static final long FLASH_MS = 700L;
    private static final long DRAIN_MS = 320L;
    private static final long FORGET_MS = 2000L;
    private static final int TRAIL = 5;

    private static final Matrix4f PROJECTION = new Matrix4f();
    private static final Matrix4f VIEW = new Matrix4f();
    private static Vec3 cameraPos = Vec3.ZERO;
    private static boolean cameraReady = false;

    private static final Map<Long, Bar> BARS = new HashMap<>();

    private static final class Orb {
        final int index;
        final long startMs;
        final float fromX;
        final float fromY;

        Orb(int index, long startMs, float fromX, float fromY) {
            this.index = index;
            this.startMs = startMs;
            this.fromX = fromX;
            this.fromY = fromY;
        }
    }

    private record Spark(int index, long startMs) {
    }

    private static final class Bar {
        int count;
        int lit;
        long seenMs;
        final List<Orb> orbs = new ArrayList<>();
        final List<Spark> flashes = new ArrayList<>();
        final List<Spark> drains = new ArrayList<>();
    }

    private OWStockBarOverlay() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            PROJECTION.set(RenderSystem.getProjectionMatrix());
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Camera camera = event.getCamera();
        VIEW.identity().rotate(new Quaternionf(camera.rotation()).conjugate());
        cameraPos = camera.getPosition();
        cameraReady = true;
    }

    public static void draw(GuiGraphics g, OWEntity entity, int attackId, int cardX, int cardY,
                            int count, int max, Palette palette, @Nullable Supplier<Vec3> source) {
        long now = System.currentTimeMillis();
        prune(now);
        count = Mth.clamp(count, 0, max);
        long key = ((long) entity.getId() << 32) | (attackId & 0xFFFFFFFFL);
        Bar bar = BARS.get(key);
        if (bar == null) {
            bar = new Bar();
            bar.count = count;
            bar.lit = count;
            BARS.put(key, bar);
        }
        bar.seenMs = now;

        Layout layout = layout(max);
        if (count > bar.count) {
            if (source == null) {
                bar.lit = count;
            } else {
                float[] from = project(source.get(), g.guiWidth(), g.guiHeight());
                long queueEnd = now;
                for (Orb orb : bar.orbs) queueEnd = Math.max(queueEnd, orb.startMs + STAGGER_MS);
                for (int i = bar.count; i < count; i++) {
                    bar.orbs.add(new Orb(i, queueEnd + (long) (i - bar.count) * STAGGER_MS, from[0], from[1]));
                }
            }
        } else if (count < bar.count) {
            final int kept = count;
            bar.orbs.removeIf(orb -> orb.index >= kept);
            for (int i = count; i < bar.lit; i++) bar.drains.add(new Spark(i, now));
            bar.lit = Math.min(bar.lit, count);
        }
        bar.count = count;

        Iterator<Orb> arriving = bar.orbs.iterator();
        while (arriving.hasNext()) {
            Orb orb = arriving.next();
            if (now < orb.startMs + FLIGHT_MS) continue;
            arriving.remove();
            bar.lit = Math.max(bar.lit, Math.min(bar.count, orb.index + 1));
            bar.flashes.add(new Spark(orb.index, now));
            play(SoundEvents.NOTE_BLOCK_BELL.value(), 0.45f, 0.8f + 0.6f * orb.index / Math.max(1, max - 1));
            play(SoundEvents.AMETHYST_BLOCK_CHIME, 0.5f, 1.2f + 0.4f * orb.index / Math.max(1, max - 1));
            OWAttackLogic.recordAttackClick(attackId, false);
        }
        bar.flashes.removeIf(spark -> now - spark.startMs >= FLASH_MS);
        bar.drains.removeIf(spark -> now - spark.startMs >= DRAIN_MS);

        int left = cardX + (CARD_SIZE - layout.width) / 2;
        int top = cardY - 3 - layout.height;
        g.fill(left, top - 1, left + layout.width, top + layout.height + 1, (0xC0 << 24) | palette.background);
        for (int i = 0; i < max; i++) {
            int x = notchX(layout, left, i);
            int y = notchY(layout, top, i);
            boolean on = i < bar.lit;
            g.fill(x, y, x + layout.notchWidth, y + layout.notchHeight, 0xFF000000 | (on ? palette.lit : palette.unlit));
            if (on) g.fill(x, y, x + layout.notchWidth, y + 1, 0xFF000000 | palette.highlight);
        }

        g.pose().pushPose();
        g.pose().translate(0f, 0f, 350f);
        for (Spark drain : bar.drains) {
            float life = (now - drain.startMs) / (float) DRAIN_MS;
            int x = notchX(layout, left, drain.index);
            int y = notchY(layout, top, drain.index) - Math.round(life * 4f);
            g.fill(x, y, x + layout.notchWidth, y + layout.notchHeight, argb((1f - life) * 0.85f, palette.flash));
        }
        for (Spark flash : bar.flashes) {
            float fade = 1f - (now - flash.startMs) / (float) FLASH_MS;
            int x = notchX(layout, left, flash.index);
            int y = notchY(layout, top, flash.index);
            int grow = Math.round(3 * (1f - fade));
            g.fill(x - grow, y - grow, x + layout.notchWidth + grow, y + layout.notchHeight + grow, argb(fade * 0.8f, palette.glow));
        }
        for (Orb orb : bar.orbs) {
            if (now < orb.startMs) continue;
            float goalX = notchX(layout, left, orb.index) + layout.notchWidth / 2f;
            float goalY = notchY(layout, top, orb.index) + layout.notchHeight / 2f;
            drawOrb(g, orb, goalX, goalY, now, palette);
        }
        g.pose().popPose();
    }

    private static void drawOrb(GuiGraphics g, Orb orb, float goalX, float goalY, long now, Palette palette) {
        long age = now - orb.startMs;
        float fly = easeInOut(age / (float) FLIGHT_MS);
        float born = easeOutBack(age / (float) BORN_MS);
        float controlX = Mth.lerp(0.3f, orb.fromX, goalX) + (orb.fromX < goalX ? -50f : 50f);
        float controlY = Math.min(orb.fromY, goalY) - 80f;
        for (int trail = TRAIL; trail >= 0; trail--) {
            float t = Math.max(0f, fly - trail * 0.035f);
            if (trail > 0 && fly <= 0f) continue;
            float x = bezier(orb.fromX, controlX, goalX, t);
            float y = bezier(orb.fromY, controlY, goalY, t);
            float size = Mth.lerp(t, 1.6f, 0.9f) * Math.max(0.02f, born) * (trail == 0 ? 1f : 0.85f - trail * 0.1f);
            float alpha = trail == 0 ? 1f : 0.3f;
            fillCentered(g, x, y, 5f * size, argb(alpha * 0.35f, palette.glow));
            fillCentered(g, x, y, 3f * size, argb(alpha, palette.lit));
            if (trail == 0) fillCentered(g, x, y, 1.2f * size, argb(alpha, palette.flash));
        }
    }

    private static void fillCentered(GuiGraphics g, float x, float y, float size, int color) {
        float half = size / 2f;
        g.pose().pushPose();
        g.pose().translate(x - half, y - half, 0f);
        g.pose().scale(size, size, 1f);
        g.fill(0, 0, 1, 1, color);
        g.pose().popPose();
    }

    private record Layout(int rows, int perRow, int pitch, int notchWidth, int notchHeight, int width, int height) {
    }

    private static Layout layout(int max) {
        int rows = Math.max(1, Mth.ceil(max / (float) MAX_PER_ROW));
        int perRow = Mth.ceil(max / (float) rows);
        int pitch = Math.max(2, (CARD_SIZE - 1) / perRow);
        int notchWidth = pitch - 1;
        int notchHeight = rows > 1 ? 2 : 3;
        int width = perRow * pitch + 1;
        int height = rows * notchHeight + (rows - 1);
        return new Layout(rows, perRow, pitch, notchWidth, notchHeight, width, height);
    }

    private static int notchX(Layout layout, int left, int index) {
        return left + 1 + (index % layout.perRow) * layout.pitch;
    }

    private static int notchY(Layout layout, int top, int index) {
        int row = layout.rows - 1 - index / layout.perRow;
        return top + row * (layout.notchHeight + 1);
    }

    private static float[] project(Vec3 world, int width, int height) {
        float[] fallback = {width / 2f, height + 8f};
        if (!cameraReady) return fallback;
        Vec3 relative = world.subtract(cameraPos);
        Vector4f local = new Matrix4f(VIEW).transform(new Vector4f((float) relative.x, (float) relative.y, (float) relative.z, 1f));
        Vector4f clip = new Matrix4f(PROJECTION).transform(new Vector4f(local));
        if (clip.w <= 0.05f) return fallback;
        float x = (clip.x / clip.w + 1f) * 0.5f * width;
        float y = (1f - clip.y / clip.w) * 0.5f * height;
        return new float[]{Mth.clamp(x, 4f, width - 4f), Mth.clamp(y, 4f, height + 8f)};
    }

    private static void prune(long now) {
        BARS.values().removeIf(bar -> now - bar.seenMs > FORGET_MS);
    }

    private static void play(SoundEvent sound, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    private static int argb(float alpha, int rgb) {
        return (Mth.clamp(Math.round(alpha * 255f), 5, 255) << 24) | (rgb & 0xFFFFFF);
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
