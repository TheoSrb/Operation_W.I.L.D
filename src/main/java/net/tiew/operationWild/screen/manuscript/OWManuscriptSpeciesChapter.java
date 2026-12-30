package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.manuscript.OWManuscriptSpecies;

import java.util.List;

abstract class OWManuscriptSpeciesChapter extends OWManuscriptChapter {

    private static final int COLUMNS = 6;
    private static final int ROWS = 6;
    private static final int CELL = 28;
    private static final int STEP = 29;
    private static final int GRID_Y = TOP + 18;
    private static final float HEAD_BOX = 24.0F;

    protected final List<OWManuscriptSpecies> species;
    private final OWManuscriptScroller grid = scroller(LEFT, GRID_Y, PAGE_W, ROWS, STEP);

    protected OWManuscriptSpeciesChapter(OWManuscriptScreen book, List<OWManuscriptSpecies> species) {
        super(book);
        this.species = species;
        if (!species.contains(book.selected())) book.select(species.getFirst());
        grid.reveal(species.indexOf(book.selected()) / COLUMNS);
    }

    protected static final Component UNKNOWN = Component.literal("???");

    protected static boolean isKnown(OWManuscriptSpecies entry) {
        return OWClientManuscript.isKnown(entry.id());
    }

    protected static Component name(OWManuscriptSpecies entry) {
        return isKnown(entry) ? entry.displayName() : UNKNOWN;
    }

    protected abstract boolean isNew(OWManuscriptSpecies entry);

    protected abstract Component header();

    protected abstract void renderSheet(OWManuscriptCanvas canvas, OWManuscriptSpecies entry, float seconds);

    protected abstract void onSelected(OWManuscriptSpecies entry);

    @Override
    void render(OWManuscriptCanvas canvas, float seconds) {
        canvas.title(header(), LEFT + PAGE_W / 2.0F, TOP + 3, PAGE_W - 60, OWManuscriptCanvas.INK);
        int lines = lines();
        for (int i = grid.first(lines) * COLUMNS; i < Math.min(species.size(), grid.last(lines) * COLUMNS); i++) {
            OWManuscriptSpecies entry = species.get(i);
            int x = LEFT + i % COLUMNS * STEP;
            int y = grid.rowY(i / COLUMNS);
            boolean known = isKnown(entry);
            boolean hovered = canvas.over(x, y, CELL, CELL);
            canvas.cell(x, y, CELL, CELL, hovered, entry == book.selected());
            canvas.head(entry.type(), x + CELL / 2.0F, y + CELL / 2.0F, HEAD_BOX, known);
            if (!known) canvas.question(x + CELL / 2.0F, y + CELL / 2.0F, 1.0F);
            if (isNew(entry)) canvas.alert(x + CELL - 5, y + 2);
            if (hovered && known) canvas.tooltip(entry.displayName());
        }
        grid.bar(canvas, lines);
        renderSheet(canvas, book.selected(), seconds);
    }

    private int lines() {
        return (species.size() + COLUMNS - 1) / COLUMNS;
    }

    protected void choose(OWManuscriptSpecies entry) {
        if (entry == book.selected()) return;
        book.select(entry);
        grid.reveal(species.indexOf(entry) / COLUMNS);
        book.clickSound();
        onSelected(entry);
    }

    @Override
    boolean click(double mouseX, double mouseY) {
        if (!inside(mouseX, mouseY, LEFT, GRID_Y, COLUMNS * STEP, ROWS * STEP)) return false;
        int index = (int) (mouseX - LEFT) / STEP + ((int) (mouseY - GRID_Y) / STEP + grid.first(lines())) * COLUMNS;
        if (index >= species.size()) return false;
        choose(species.get(index));
        return true;
    }

    @Override
    boolean arrow(int horizontal, int vertical) {
        int index = species.indexOf(book.selected()) + horizontal + vertical * COLUMNS;
        if (index < 0 || index >= species.size()) return false;
        choose(species.get(index));
        return true;
    }

    @Override
    boolean scroll(double mouseX, double mouseY, int direction) {
        return super.scroll(mouseX, mouseY, direction) || arrow(direction, 0);
    }
}
