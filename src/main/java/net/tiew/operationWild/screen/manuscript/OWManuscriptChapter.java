package net.tiew.operationWild.screen.manuscript;

import org.jetbrains.annotations.Nullable;

import java.util.List;

abstract class OWManuscriptChapter {

    protected static final int LEFT = 36;
    protected static final int RIGHT = 244;
    protected static final int PAGE_W = 186;
    protected static final int TOP = 22;
    protected static final int BOTTOM = 232;

    protected final OWManuscriptScreen book;

    protected OWManuscriptChapter(OWManuscriptScreen book) {
        this.book = book;
    }

    abstract void render(OWManuscriptCanvas canvas, float seconds);

    boolean click(double mouseX, double mouseY) {
        return false;
    }

    boolean drag(double mouseX, double mouseY, double deltaX) {
        return false;
    }

    boolean scroll(double mouseX, double mouseY, int direction) {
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
