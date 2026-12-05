package net.tiew.operationWild.gui.cardhint;

import net.minecraft.client.gui.GuiGraphics;

public record OWCardHint(OWCardHintIcon icon, Corner corner, Motion motion, boolean greysCard) {

    public enum Corner { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, CENTER }

    public enum Motion { NONE, BOB, BLINK, PULSE }

    private static final int OVERHANG = 2;
    private static final float HINT_Z = 300f;

    public static OWCardHint blocking(OWCardHintIcon icon) {
        return new OWCardHint(icon, Corner.BOTTOM_RIGHT, Motion.BOB, true);
    }

    public static OWCardHint info(OWCardHintIcon icon) {
        return new OWCardHint(icon, Corner.BOTTOM_RIGHT, Motion.BOB, false);
    }

    public OWCardHint at(Corner corner) {
        return new OWCardHint(icon, corner, motion, greysCard);
    }

    public OWCardHint moving(Motion motion) {
        return new OWCardHint(icon, corner, motion, greysCard);
    }

    public void draw(GuiGraphics g, int cardX, int cardY, int cardSize) {
        long t = System.currentTimeMillis();
        int w = icon.width();
        int h = icon.height();
        int x = switch (corner) {
            case TOP_LEFT, BOTTOM_LEFT -> cardX - OVERHANG;
            case TOP_RIGHT, BOTTOM_RIGHT -> cardX + cardSize - w + OVERHANG;
            case CENTER -> cardX + (cardSize - w) / 2;
        };
        int y = switch (corner) {
            case TOP_LEFT, TOP_RIGHT -> cardY - OVERHANG;
            case BOTTOM_LEFT, BOTTOM_RIGHT -> cardY + cardSize - h + OVERHANG;
            case CENTER -> cardY + (cardSize - h) / 2;
        };

        float alpha = 1f;
        float scale = 1f;
        switch (motion) {
            case BOB -> y -= Math.round((float) Math.sin(t / 260.0) * 0.5f + 0.5f);
            case BLINK -> alpha = 0.55f + 0.45f * (float) (Math.sin(t / 180.0) * 0.5 + 0.5);
            case PULSE -> scale = 1f + 0.12f * (float) (Math.sin(t / 220.0) * 0.5 + 0.5);
            default -> { }
        }

        g.pose().pushPose();
        g.pose().translate(0, 0, HINT_Z);
        if (scale != 1f) {
            float cx = x + w / 2f;
            float cy = y + h / 2f;
            g.pose().translate(cx, cy, 0);
            g.pose().scale(scale, scale, 1f);
            g.pose().translate(-cx, -cy, 0);
        }
        icon.draw(g, x, y, alpha);
        g.pose().popPose();
    }
}
