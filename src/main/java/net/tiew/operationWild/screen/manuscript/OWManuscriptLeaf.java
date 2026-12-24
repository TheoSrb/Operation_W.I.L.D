package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

abstract class OWManuscriptLeaf extends OWManuscriptChapter {

    protected static final int LIST_Y = TOP + 18;
    protected static final int BUTTON_H = 18;
    protected static final int BUTTON_Y = BOTTOM - BUTTON_H;
    protected static final int HALF = (PAGE_W - 4) / 2;
    protected static final float LEFT_CENTER = LEFT + PAGE_W / 2.0F;
    protected static final float RIGHT_CENTER = RIGHT + PAGE_W / 2.0F;

    private record Zone(int x, int y, int w, int h, Runnable action) {
    }

    private final List<Zone> zones = new ArrayList<>();
    private final List<OWManuscriptScroller> scrollers = new ArrayList<>();

    protected OWManuscriptLeaf(OWManuscriptScreen book) {
        super(book);
    }

    abstract void draw(OWManuscriptCanvas canvas, float seconds);

    @Override
    final void render(OWManuscriptCanvas canvas, float seconds) {
        zones.clear();
        draw(canvas, seconds);
    }

    protected final OWManuscriptScroller scroller(int x, int y, int w, int rows, int rowH) {
        OWManuscriptScroller scroller = new OWManuscriptScroller(x, y, w, rows, rowH);
        scrollers.add(scroller);
        return scroller;
    }

    protected final boolean zone(OWManuscriptCanvas canvas, int x, int y, int w, int h, Runnable action) {
        zones.add(new Zone(x, y, w, h, action));
        return canvas.over(x, y, w, h);
    }

    protected final void button(OWManuscriptCanvas canvas, Component label, int x, int y, int w, boolean active, Runnable action) {
        boolean hovered = active && zone(canvas, x, y, w, BUTTON_H, action);
        canvas.press(label, x, y, w, BUTTON_H, active, hovered);
    }

    protected final void header(OWManuscriptCanvas canvas, Component text, boolean right) {
        canvas.title(text, right ? RIGHT_CENTER : LEFT_CENTER, TOP + 3, PAGE_W - 50, OWManuscriptCanvas.INK);
    }

    @Override
    boolean click(double mouseX, double mouseY) {
        for (int i = zones.size() - 1; i >= 0; i--) {
            Zone zone = zones.get(i);
            if (!inside(mouseX, mouseY, zone.x, zone.y, zone.w, zone.h)) continue;
            book.clickSound();
            zone.action.run();
            return true;
        }
        return false;
    }

    @Override
    boolean scroll(double mouseX, double mouseY, int direction) {
        for (OWManuscriptScroller scroller : scrollers) {
            if (scroller.scroll(mouseX, mouseY, direction)) return true;
        }
        return false;
    }
}
