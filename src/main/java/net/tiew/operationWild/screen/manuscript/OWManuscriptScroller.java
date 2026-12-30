package net.tiew.operationWild.screen.manuscript;

import net.minecraft.util.Mth;

final class OWManuscriptScroller {

    private static final int BAR = 5;
    private static final int GUTTER = 8;
    private static final int MIN_THUMB = 10;

    final int x;
    final int y;
    final int rows;
    final int rowH;
    private final int w;
    private int offset;
    private int total;
    private boolean grabbed;
    private double grip;

    OWManuscriptScroller(int x, int y, int w, int rows, int rowH) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.rows = rows;
        this.rowH = rowH;
    }

    int first(int total) {
        this.total = total;
        offset = Mth.clamp(offset, 0, Math.max(0, total - rows));
        return offset;
    }

    int last(int total) {
        return Math.min(total, first(total) + rows);
    }

    int rowY(int index) {
        return y + (index - offset) * rowH;
    }

    int width(int total) {
        return total > rows ? w - GUTTER : w;
    }

    void reveal(int index) {
        offset = Mth.clamp(offset, Math.max(0, index - rows + 1), index);
    }

    void rest() {
        total = 0;
    }

    private boolean overflows() {
        return total > rows;
    }

    private int track() {
        return rows * rowH - 2;
    }

    private int thumb() {
        return Math.max(MIN_THUMB, track() * rows / total);
    }

    private int thumbY() {
        return y + (track() - thumb()) * offset / (total - rows);
    }

    void bar(OWManuscriptCanvas canvas, int total) {
        first(total);
        if (!overflows()) return;
        canvas.cell(x + w - BAR, y, BAR, track(), false, false);
        canvas.cell(x + w - BAR, thumbY(), BAR, thumb(), true, true);
    }

    boolean scroll(double mouseX, double mouseY, int direction) {
        if (!overflows() || !OWManuscriptChapter.inside(mouseX, mouseY, x, y, w, rows * rowH)) return false;
        offset = Mth.clamp(offset + direction, 0, total - rows);
        return true;
    }

    boolean grab(double mouseX, double mouseY) {
        if (!overflows() || !OWManuscriptChapter.inside(mouseX, mouseY, x + w - GUTTER, y, GUTTER, track())) return false;
        double along = mouseY - thumbY();
        grip = along >= 0 && along < thumb() ? along : thumb() / 2.0D;
        grabbed = true;
        return pull(mouseY);
    }

    boolean pull(double mouseY) {
        if (!grabbed) return false;
        if (overflows()) {
            offset = Mth.clamp((int) Math.round((mouseY - grip - y) * (total - rows) / (track() - thumb())), 0, total - rows);
        }
        return true;
    }

    void letGo() {
        grabbed = false;
    }
}
