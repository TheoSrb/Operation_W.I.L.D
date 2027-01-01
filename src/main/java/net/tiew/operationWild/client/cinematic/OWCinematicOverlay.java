package net.tiew.operationWild.client.cinematic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.tiew.operationWild.cinematic.OWCinematicEffect;
import net.tiew.operationWild.cinematic.OWEasing;
import org.joml.Matrix4f;

import java.util.List;

final class OWCinematicOverlay {

    private static final float ASPECT = 2.39f;
    private static final float MIN_BAR = 0.075f;
    private static final float TEXT_FADE = 0.35f;
    private static final float TITLE_FADE = 0.7f;
    private static final float TITLE_SCALE = 3f;
    private static final float SUBTITLE_SCALE = 1.25f;
    private static final float HINT_SECONDS = 4f;

    private OWCinematicOverlay() {
    }

    static void render(GuiGraphics graphics, OWCinematicPlayer player, float depth) {
        Minecraft mc = Minecraft.getInstance();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(0, 0, depth);

        double time = player.effectTime();
        if (time >= 0.0) flashes(graphics, player, time, width, height);
        quad(graphics, 0, 0, width, height, argb(player.blackness(), 0x000000));

        float bar = barHeight(width, height);
        float shown = bar * player.barsAmount();
        if (shown > 0f) {
            quad(graphics, 0, 0, width, shown, 0xFF000000);
            quad(graphics, 0, height - shown, width, height, 0xFF000000);
        }
        graphics.flush();

        if (time >= 0.0) texts(graphics, mc.font, player, time, width, height, player.settings().letterbox() ? bar : height * MIN_BAR);
        skipHint(graphics, mc, player, width, height, bar);
        graphics.flush();
        pose.popPose();
    }

    private static float barHeight(int width, int height) {
        return Math.max(height * MIN_BAR, (height - width / ASPECT) / 2f);
    }

    private static void flashes(GuiGraphics graphics, OWCinematicPlayer player, double time, int width, int height) {
        for (OWCinematicEffect effect : player.cinematic().effects()) {
            double elapsed = time - effect.startTime(player.path());
            if (elapsed < 0.0 || elapsed >= effect.duration()) continue;
            double progress = elapsed / effect.duration();
            if (effect.type() == OWCinematicEffect.Type.FLASH) {
                quad(graphics, 0, 0, width, height, argb((float) ((1.0 - progress) * (1.0 - progress)) * Math.min(1f, effect.strength()), effect.color()));
            } else if (effect.type() == OWCinematicEffect.Type.BLACKOUT) {
                quad(graphics, 0, 0, width, height, argb((float) OWEasing.smoother(Math.min(progress, 1.0 - progress) * 4.0), effect.color()));
            }
        }
    }

    private static void texts(GuiGraphics graphics, Font font, OWCinematicPlayer player, double time, int width, int height, float bar) {
        for (OWCinematicEffect effect : player.cinematic().effects()) {
            if (effect.text().isEmpty()) continue;
            double elapsed = time - effect.startTime(player.path());
            if (elapsed < 0.0 || elapsed >= effect.duration()) continue;
            if (effect.type() == OWCinematicEffect.Type.TITLE) title(graphics, font, effect, elapsed, width, height);
            else if (effect.type() == OWCinematicEffect.Type.CAPTION) caption(graphics, font, effect, elapsed, width, height, bar);
        }
    }

    private static void title(GuiGraphics graphics, Font font, OWCinematicEffect effect, double elapsed, int width, int height) {
        float alpha = envelope(elapsed, effect.duration(), TITLE_FADE);
        if (alpha < 0.03f) return;
        float progress = (float) (elapsed / effect.duration());
        String text = effect.text().get().getString();
        float spacing = 1.2f + 1.3f * (float) OWEasing.SOFT_OUT.apply(progress);
        float natural = letteredWidth(font, text, spacing);
        float scale = Math.min(TITLE_SCALE, width * 0.8f / Math.max(1f, letteredWidth(font, text, 2.5f)));
        float centerY = height * (effect.extra() > 0f && effect.extra() < 1f ? effect.extra() : OWCinematicEffect.TITLE_CENTER);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(width / 2f, centerY, 0);
        pose.scale(scale, scale, 1f);
        float x = -natural / 2f;
        int color = argb(alpha, effect.color());
        for (int offset = 0; offset < text.length(); ) {
            int point = text.codePointAt(offset);
            String letter = Character.toString(point);
            graphics.drawString(font, letter, x, -font.lineHeight / 2f, color, true);
            x += font.width(letter) + spacing;
            offset += Character.charCount(point);
        }
        pose.popPose();

        float line = Math.min(width * 0.3f, natural * scale * 0.55f) * (float) OWEasing.smoother(elapsed / 1.2);
        float lineY = centerY + font.lineHeight * scale * 0.5f + 7f;
        graphics.flush();
        fadingLine(graphics, width / 2f, lineY, line, argb(alpha * 0.85f, effect.color()));
        graphics.flush();

        if (effect.subtitle().isEmpty()) return;
        float subtitleAlpha = Math.min(alpha, (float) OWEasing.smoother((elapsed - 0.45) / 0.8));
        if (subtitleAlpha < 0.03f) return;
        Component subtitle = effect.subtitle().get();
        float subtitleScale = Math.min(SUBTITLE_SCALE, width * 0.8f / Math.max(1f, font.width(subtitle)));
        pose.pushPose();
        pose.translate(width / 2f, lineY + 7f, 0);
        pose.scale(subtitleScale, subtitleScale, 1f);
        graphics.drawString(font, subtitle.getVisualOrderText(), -font.width(subtitle) / 2f, 0f, argb(subtitleAlpha, 0xE6E1D6), true);
        pose.popPose();
    }

    private static float letteredWidth(Font font, String text, float spacing) {
        float total = 0f;
        int letters = 0;
        for (int offset = 0; offset < text.length(); ) {
            int point = text.codePointAt(offset);
            total += font.width(Character.toString(point));
            offset += Character.charCount(point);
            letters++;
        }
        return total + Math.max(0, letters - 1) * spacing;
    }

    private static void caption(GuiGraphics graphics, Font font, OWCinematicEffect effect, double elapsed, int width, int height, float bar) {
        float alpha = envelope(elapsed, effect.duration(), TEXT_FADE);
        if (alpha < 0.03f) return;
        List<FormattedCharSequence> lines = font.split(effect.text().get(), (int) (width * 0.7f));
        float lineHeight = font.lineHeight + 2f;
        float block = lines.size() * lineHeight - 2f;
        float y = block <= bar - 6f ? height - bar + (bar - block) / 2f : height - 4f - block;
        for (FormattedCharSequence line : lines) {
            graphics.drawString(font, line, (width - font.width(line)) / 2f, y, argb(alpha, effect.color()), true);
            y += lineHeight;
        }
    }

    private static void skipHint(GuiGraphics graphics, Minecraft mc, OWCinematicPlayer player, int width, int height, float bar) {
        if (!player.isShowing() || (!player.settings().skippable() && player.skipProgress() <= 0f)) return;
        float progress = player.skipProgress();
        double played = player.playedSeconds();
        float alpha = Math.max(progress > 0f ? 0.9f : 0f, 0.55f * envelope(played - 1.0, HINT_SECONDS, 0.6f));
        if (played < 1.0) alpha = progress > 0f ? 0.9f : 0f;
        if (alpha < 0.03f) return;

        Component text = Component.translatable("cinematic.ow.skip", mc.options.keyJump.getTranslatedKeyMessage());
        float scale = 0.75f;
        float textWidth = mc.font.width(text) * scale;
        float x = width - textWidth - 12f;
        float y = (Math.min(bar, 40f) - mc.font.lineHeight * scale) / 2f;
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(scale, scale, 1f);
        graphics.drawString(mc.font, text, 0, 0, argb(alpha, 0xFFFFFF), true);
        pose.popPose();
        graphics.flush();
        if (progress > 0f) {
            float lineY = y + mc.font.lineHeight * scale + 2f;
            quad(graphics, x, lineY, x + textWidth, lineY + 1f, argb(0.25f, 0xFFFFFF));
            quad(graphics, x, lineY, x + textWidth * progress, lineY + 1f, argb(0.95f, 0xFFFFFF));
        }
    }

    private static float envelope(double elapsed, double duration, double fade) {
        double edge = Math.min(fade, duration / 2.0);
        return (float) OWEasing.smoother(Math.min(elapsed, duration - elapsed) / Math.max(1.0E-3, edge));
    }

    private static int argb(float alpha, int rgb) {
        return Mth.clamp(Math.round(alpha * 255f), 0, 255) << 24 | rgb & 0xFFFFFF;
    }

    private static void quad(GuiGraphics graphics, float x0, float y0, float x1, float y1, int color) {
        if (color >>> 24 == 0 || x1 <= x0 || y1 <= y0) return;
        Matrix4f matrix = graphics.pose().last().pose();
        VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        buffer.addVertex(matrix, x0, y0, 0f).setColor(color);
        buffer.addVertex(matrix, x0, y1, 0f).setColor(color);
        buffer.addVertex(matrix, x1, y1, 0f).setColor(color);
        buffer.addVertex(matrix, x1, y0, 0f).setColor(color);
    }

    private static void fadingLine(GuiGraphics graphics, float centerX, float y, float half, int color) {
        if (color >>> 24 == 0 || half <= 0f) return;
        int clear = color & 0xFFFFFF;
        Matrix4f matrix = graphics.pose().last().pose();
        VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        buffer.addVertex(matrix, centerX - half, y, 0f).setColor(clear);
        buffer.addVertex(matrix, centerX - half, y + 1f, 0f).setColor(clear);
        buffer.addVertex(matrix, centerX, y + 1f, 0f).setColor(color);
        buffer.addVertex(matrix, centerX, y, 0f).setColor(color);
        buffer.addVertex(matrix, centerX, y, 0f).setColor(color);
        buffer.addVertex(matrix, centerX, y + 1f, 0f).setColor(color);
        buffer.addVertex(matrix, centerX + half, y + 1f, 0f).setColor(clear);
        buffer.addVertex(matrix, centerX + half, y, 0f).setColor(clear);
    }
}
