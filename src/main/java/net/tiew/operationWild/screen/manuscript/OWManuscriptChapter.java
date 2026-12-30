package net.tiew.operationWild.screen.manuscript;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

abstract class OWManuscriptChapter {

    protected static final int LEFT = 36;
    protected static final int RIGHT = 244;
    protected static final int PAGE_W = 186;
    protected static final int TOP = 22;
    protected static final int BOTTOM = 232;

    protected final OWManuscriptScreen book;
    private final List<OWManuscriptScroller> scrollers = new ArrayList<>();

    protected OWManuscriptChapter(OWManuscriptScreen book) {
        this.book = book;
    }

    abstract void render(OWManuscriptCanvas canvas, float seconds);

    protected final OWManuscriptScroller scroller(int x, int y, int w, int rows, int rowH) {
        OWManuscriptScroller scroller = new OWManuscriptScroller(x, y, w, rows, rowH);
        scrollers.add(scroller);
        return scroller;
    }

    protected final void restScrollers() {
        scrollers.forEach(OWManuscriptScroller::rest);
    }

    final boolean grabBar(double mouseX, double mouseY) {
        for (OWManuscriptScroller scroller : scrollers) {
            if (scroller.grab(mouseX, mouseY)) return true;
        }
        return false;
    }

    final boolean pullBar(double mouseY) {
        for (OWManuscriptScroller scroller : scrollers) {
            if (scroller.pull(mouseY)) return true;
        }
        return false;
    }

    final void letGoBar() {
        scrollers.forEach(OWManuscriptScroller::letGo);
    }

    boolean click(double mouseX, double mouseY) {
        return false;
    }

    boolean drag(double mouseX, double mouseY, double deltaX) {
        return false;
    }

    boolean scroll(double mouseX, double mouseY, int direction) {
        for (OWManuscriptScroller scroller : scrollers) {
            if (scroller.scroll(mouseX, mouseY, direction)) return true;
        }
        return false;
    }

    boolean arrow(int horizontal, int vertical) {
        return false;
    }

    boolean release() {
        return false;
    }

    boolean key(int key, int scanCode, int modifiers) {
        return false;
    }

    boolean typed(char character, int modifiers) {
        return false;
    }

    boolean typing() {
        return false;
    }

    boolean back() {
        return false;
    }

    List<OWManuscriptMark> marks() {
        return List.of();
    }

    @Nullable OWManuscriptChapter relay() {
        return null;
    }

    protected static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }
}
