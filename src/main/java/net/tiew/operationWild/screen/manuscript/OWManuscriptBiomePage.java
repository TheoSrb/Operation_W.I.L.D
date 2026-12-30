package net.tiew.operationWild.screen.manuscript;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.manuscript.OWManuscriptBiomes;
import net.tiew.operationWild.manuscript.OWManuscriptSpecies;

import java.util.List;

final class OWManuscriptBiomePage extends OWManuscriptChapter {

    private static final int COLUMNS = 3;
    private static final int ROWS = 5;
    private static final int CELL_W = 60;
    private static final int TIGHT_CELL_W = 58;
    private static final int CELL_H = 35;
    private static final int STEP_Y = 38;
    private static final int GRID_Y = TOP + 18;
    private static final int FRAME_Y = TOP + 14;
    private static final int FRAME_H = OWManuscriptCanvas.VIEW_H + 18;
    private static final int BEASTS_Y = FRAME_Y + FRAME_H + 10;
    private static final int BEAST_COLUMNS = 6;
    private static final int BEAST_CELL = 30;
    private static final int BEAST_STEP = 31;
    private static final float HEAD_BOX = 24.0F;

    private final List<ResourceLocation> biomes = OWManuscriptBiomes.all();
    private final int lines = (biomes.size() + COLUMNS - 1) / COLUMNS;
    private final int cellW = lines > ROWS ? TIGHT_CELL_W : CELL_W;
    private final OWManuscriptScroller grid = scroller(LEFT, GRID_Y, PAGE_W, ROWS, STEP_Y);
    private int selected;

    OWManuscriptBiomePage(OWManuscriptScreen book) {
        super(book);
        select(Math.max(0, first()));
    }

    private int first() {
        for (int i = 0; i < biomes.size(); i++) {
            if (OWClientManuscript.isBiomeFound(biomes.get(i))) return i;
        }
        return 0;
    }

    static int found() {
        return (int) OWManuscriptBiomes.all().stream().filter(OWClientManuscript::isBiomeFound).count();
    }

    private void select(int index) {
        selected = index;
        grid.reveal(index / COLUMNS);
        OWClientManuscript.markSeenBiome(biomes.get(index));
    }

    private List<OWManuscriptSpecies> beasts() {
        ResourceLocation biome = biomes.get(selected);
        if (!OWClientManuscript.isBiomeFound(biome)) return List.of();
        return OWManuscriptSpecies.all().stream().filter(species -> OWClientManuscript.habitats(species.id()).contains(biome)).toList();
    }

    @Override
    void render(OWManuscriptCanvas canvas, float seconds) {
        canvas.title(Component.translatable("ow.manuscript.count", OWManuscriptSection.BIOMES.label(), found(), biomes.size()),
                LEFT + PAGE_W / 2.0F, TOP + 3, PAGE_W - 60, OWManuscriptCanvas.INK);
        for (int i = grid.first(lines) * COLUMNS; i < Math.min(biomes.size(), grid.last(lines) * COLUMNS); i++) renderCell(canvas, i);
        grid.bar(canvas, lines);
        ResourceLocation biome = biomes.get(selected);
        boolean known = OWClientManuscript.isBiomeFound(biome);
        canvas.title(known ? Component.translatable(Util.makeDescriptionId("biome", biome)) : Component.literal("???"),
                RIGHT + PAGE_W / 2.0F, TOP + 3, PAGE_W - 40, OWManuscriptCanvas.INK);
        canvas.frame(RIGHT, FRAME_Y, PAGE_W, FRAME_H);
        canvas.view(selected, RIGHT + (PAGE_W - OWManuscriptCanvas.VIEW_W) / 2, FRAME_Y + (FRAME_H - OWManuscriptCanvas.VIEW_H) / 2, known);
        if (!known) canvas.question(RIGHT + PAGE_W / 2.0F, FRAME_Y + FRAME_H / 2.0F, 3.0F);
        List<OWManuscriptSpecies> beasts = beasts();
        for (int i = 0; i < beasts.size(); i++) renderBeast(canvas, beasts.get(i), beastX(beasts.size(), i), beastY(i));
    }

    private void renderCell(OWManuscriptCanvas canvas, int index) {
        int x = cellX(index);
        int y = grid.rowY(index / COLUMNS);
        ResourceLocation biome = biomes.get(index);
        boolean known = OWClientManuscript.isBiomeFound(biome);
        boolean hovered = canvas.over(x, y, cellW, CELL_H);
        canvas.cell(x, y, cellW, CELL_H, hovered, index == selected);
        canvas.thumbnail(index, x + (cellW - OWManuscriptCanvas.THUMB_W) / 2, y + 2, known);
        if (!known) canvas.question(x + cellW / 2.0F, y + CELL_H / 2.0F, 1.0F);
        if (OWClientManuscript.isNewBiome(biome)) canvas.alert(x + cellW - 6, y + 2);
        if (hovered && known) canvas.tooltip(Component.translatable(Util.makeDescriptionId("biome", biome)));
    }

    private int cellX(int index) {
        return LEFT + index % COLUMNS * (grid.width(lines) + COLUMNS) / COLUMNS;
    }

    private void renderBeast(OWManuscriptCanvas canvas, OWManuscriptSpecies species, int x, int y) {
        boolean known = OWClientManuscript.isKnown(species.id());
        boolean hovered = canvas.over(x, y, BEAST_CELL, BEAST_CELL);
        canvas.cell(x, y, BEAST_CELL, BEAST_CELL, hovered, false);
        canvas.head(species.type(), x + BEAST_CELL / 2.0F, y + BEAST_CELL / 2.0F, HEAD_BOX, known);
        if (!known) canvas.question(x + BEAST_CELL / 2.0F, y + BEAST_CELL / 2.0F, 1.0F);
        if (hovered && known) canvas.tooltip(species.displayName());
    }

    private static int beastX(int count, int index) {
        int row = Math.min(BEAST_COLUMNS, count - index / BEAST_COLUMNS * BEAST_COLUMNS);
        return RIGHT + (PAGE_W - row * BEAST_STEP + 1) / 2 + index % BEAST_COLUMNS * BEAST_STEP;
    }

    private static int beastY(int index) {
        return BEASTS_Y + index / BEAST_COLUMNS * BEAST_STEP;
    }

    private void choose(int index) {
        if (index == selected) return;
        select(index);
        book.clickSound();
    }

    @Override
    boolean click(double mouseX, double mouseY) {
        for (int i = grid.first(lines) * COLUMNS; i < Math.min(biomes.size(), grid.last(lines) * COLUMNS); i++) {
            if (!inside(mouseX, mouseY, cellX(i), grid.rowY(i / COLUMNS), cellW, CELL_H)) continue;
            choose(i);
            return true;
        }
        List<OWManuscriptSpecies> beasts = beasts();
        for (int i = 0; i < beasts.size(); i++) {
            if (!inside(mouseX, mouseY, beastX(beasts.size(), i), beastY(i), BEAST_CELL, BEAST_CELL)) continue;
            book.select(beasts.get(i));
            book.open(OWManuscriptSection.BESTIARY);
            return true;
        }
        return false;
    }

    @Override
    boolean arrow(int horizontal, int vertical) {
        int index = selected + horizontal + vertical * COLUMNS;
        if (index < 0 || index >= biomes.size()) return false;
        choose(index);
        return true;
    }

    @Override
    boolean scroll(double mouseX, double mouseY, int direction) {
        return super.scroll(mouseX, mouseY, direction) || arrow(direction, 0);
    }
}
