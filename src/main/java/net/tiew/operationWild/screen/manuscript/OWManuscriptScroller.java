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

    OWManuscriptScroller(int x, int y, int w, int rows, int rowH) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.rows = rows;
        this.rowH = rowH;
    }

    int first(int total) {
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

    void bar(OWManuscriptCanvas canvas, int total) {
        if (total <= rows) return;
        int track = rows * rowH - 2;
        int thumb = Math.max(MIN_THUMB, track * rows / total);
        canvas.cell(x + w - BAR, y + (track - thumb) * first(total) / (total - rows), BAR, thumb, true, true);
    }

    boolean scroll(double mouseX, double mouseY, int direction) {
        if (mouseX < x || mouseX >= x + w || mouseY < y || mouseY >= y + rows * rowH) return false;
        offset += direction;
        return true;
    }
}
