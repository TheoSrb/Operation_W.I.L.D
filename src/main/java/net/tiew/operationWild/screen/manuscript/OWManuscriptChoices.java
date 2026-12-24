package net.tiew.operationWild.screen.manuscript;

final class OWManuscriptChoices {

    private static final int MAX_CELL = 30;
    private static final int GAP = 3;

    private final int x;
    private final int y;
    private final int width;
    private final int count;
    private final int cell;

    OWManuscriptChoices(int x, int y, int width, int count) {
        this.y = y;
        this.count = count;
        this.cell = count == 0 ? 0 : Math.min(MAX_CELL, (width - (count - 1) * GAP) / count);
        this.width = count * (cell + GAP) - GAP;
        this.x = x + (width - this.width) / 2;
    }

    int cell() {
        return cell;
    }

    int cellX(int index) {
        return x + index * (cell + GAP);
    }

    int cellY() {
        return y + (MAX_CELL - cell) / 2;
    }

    int at(double mouseX, double mouseY) {
        if (count == 0 || mouseX < x || mouseX >= x + width || mouseY < cellY() || mouseY >= cellY() + cell) return -1;
        int index = (int) (mouseX - x) / (cell + GAP);
        return (mouseX - x) % (cell + GAP) < cell ? index : -1;
    }
}
