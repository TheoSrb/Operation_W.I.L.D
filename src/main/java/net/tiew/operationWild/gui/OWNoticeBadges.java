package net.tiew.operationWild.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.entity.OWEntity;

public final class OWNoticeBadges {

    public static final long NOTICE_MS = 6000L;
    private static final long POP_MS = 220L;
    private static final int SIZE = 9;
    private static final int SPACING = 8;
    private static final int OUTLINE = 0x000000;
    private static final int GLYPH = 0x3B2410;

    private static final int[] GOLD = {0xFFE9A0, 0xF2C14E, 0xC98A26};
    private static final int[] GREEN = {0xDDF59A, 0xA6D84C, 0x6E9E2C};

    private static final String[] MARK_QUEST = {
            "....#....",
            "....#....",
            "....#....",
            ".........",
            "....#...."
    };
    private static final String[] MARK_LEVEL = {
            "....#....",
            "....#....",
            "..#####..",
            "....#....",
            "....#...."
    };

    private static int levelEntityId = -1;
    private static int levelPoints;
    private static long levelNoticeStart;
    private static long levelSealSince = -1L;
    private static long questSealSince = -1L;

    private OWNoticeBadges() {
    }

    public static boolean shouldAnnounceLevelPoints(OWEntity entity, int points) {
        long now = Util.getMillis();
        if (entity.getId() != levelEntityId || points > levelPoints) {
            levelEntityId = entity.getId();
            levelNoticeStart = now;
        }
        levelPoints = points;
        return now - levelNoticeStart < NOTICE_MS;
    }

    public static void clearLevelPoints() {
        levelEntityId = -1;
        levelPoints = 0;
    }

    public static void renderSeals(GuiGraphics g, OWEntity entity, int sealX, int sealY) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        long now = Util.getMillis();
        boolean riding = player != null && player.getVehicle() == entity;

        boolean levelSeal = riding && levelEntityId == entity.getId() && levelPoints > 0 && now - levelNoticeStart >= NOTICE_MS;
        boolean questSeal = riding && OWUtilsOverlay.isCollapsed();

        levelSealSince = levelSeal ? (levelSealSince < 0 ? now : levelSealSince) : -1L;
        questSealSince = questSeal ? (questSealSince < 0 ? now : questSealSince) : -1L;
        if (!levelSeal && !questSeal) return;

        int x = sealX;
        int y = sealY;
        RenderSystem.enableBlend();
        if (questSeal) {
            drawSeal(g, x, y, GOLD, MARK_QUEST, now - questSealSince, now);
            x += SPACING;
        }
        if (levelSeal) drawSeal(g, x, y, GREEN, MARK_LEVEL, now - levelSealSince, now + 700L);
    }

    private static void drawSeal(GuiGraphics g, int x, int y, int[] ramp, String[] mark, long age, long clock) {
        float pop = Mth.clamp(age / (float) POP_MS, 0f, 1f);
        int a = (int) (pop * 255f) << 24;
        int lift = pop < 1f ? Math.round((1f - pop) * 3f) : 0;
        int sy = y + lift;

        float breathe = 0.5f + 0.5f * Mth.sin(clock / 1000f * 2.4f);
        int glow = ((int) (pop * breathe * 110f) << 24) | ramp[1];
        g.fill(x + 2, sy - 1, x + SIZE - 2, sy, glow);
        g.fill(x + 2, sy + SIZE, x + SIZE - 2, sy + SIZE + 1, glow);
        g.fill(x - 1, sy + 2, x, sy + SIZE - 2, glow);
        g.fill(x + SIZE, sy + 2, x + SIZE + 1, sy + SIZE - 2, glow);

        g.fill(x + 2, sy, x + SIZE - 2, sy + 1, a | OUTLINE);
        g.fill(x + 2, sy + SIZE - 1, x + SIZE - 2, sy + SIZE, a | OUTLINE);
        g.fill(x, sy + 2, x + 1, sy + SIZE - 2, a | OUTLINE);
        g.fill(x + SIZE - 1, sy + 2, x + SIZE, sy + SIZE - 2, a | OUTLINE);
        g.fill(x + 1, sy + 1, x + 2, sy + 2, a | OUTLINE);
        g.fill(x + SIZE - 2, sy + 1, x + SIZE - 1, sy + 2, a | OUTLINE);
        g.fill(x + 1, sy + SIZE - 2, x + 2, sy + SIZE - 1, a | OUTLINE);
        g.fill(x + SIZE - 2, sy + SIZE - 2, x + SIZE - 1, sy + SIZE - 1, a | OUTLINE);

        g.fill(x + 2, sy + 1, x + SIZE - 2, sy + SIZE - 1, a | ramp[1]);
        g.fill(x + 1, sy + 2, x + SIZE - 1, sy + SIZE - 2, a | ramp[1]);
        g.fill(x + 2, sy + 1, x + SIZE - 2, sy + 2, a | ramp[0]);
        g.fill(x + 1, sy + 2, x + 2, sy + 4, a | ramp[0]);
        g.fill(x + 2, sy + SIZE - 2, x + SIZE - 2, sy + SIZE - 1, a | ramp[2]);
        g.fill(x + SIZE - 2, sy + SIZE - 4, x + SIZE - 1, sy + SIZE - 2, a | ramp[2]);

        for (int row = 0; row < mark.length; row++) {
            String line = mark[row];
            for (int col = 0; col < line.length(); col++) {
                if (line.charAt(col) != '#') continue;
                int px = x + col;
                int py = sy + 2 + row;
                g.fill(px, py, px + 1, py + 1, a | GLYPH);
            }
        }
    }
}
