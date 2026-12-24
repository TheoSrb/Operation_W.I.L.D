package net.tiew.operationWild.screen.manuscript;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.manuscript.OWManuscriptCompanion;
import net.tiew.operationWild.manuscript.OWManuscriptSpecies;

import java.util.List;

final class OWManuscriptCompanions extends OWManuscriptChapter {

    private static final int CENTER = RIGHT + PAGE_W / 2;
    private static final int ROWS = 7;
    private static final int ROW_H = 26;
    private static final int LIST_Y = TOP + 18;
    private static final int SPECIES_Y = 194;
    private static final int PLACE_Y = 208;

    private final OWManuscriptShowcase showcase = new OWManuscriptShowcase(RIGHT, TOP + 14, PAGE_W, 150);
    private int selected;
    private int scroll;

    OWManuscriptCompanions(OWManuscriptScreen book) {
        super(book);
    }

    private static Component name(OWManuscriptCompanion companion, OWManuscriptSpecies species) {
        return companion.name().isEmpty() ? species.displayName() : Component.literal(companion.name());
    }

    @Override
    void render(OWManuscriptCanvas canvas, float seconds) {
        List<OWManuscriptCompanion> companions = OWClientManuscript.companions();
        canvas.title(Component.translatable("ow.manuscript.total", OWManuscriptSection.COMPANIONS.label(), companions.size()),
                LEFT + PAGE_W / 2.0F, TOP + 3, PAGE_W - 60, OWManuscriptCanvas.INK);
        if (companions.isEmpty()) {
            canvas.frame(RIGHT, TOP + 14, PAGE_W, 150);
            canvas.question(CENTER, TOP + 89, 3.0F);
            return;
        }
        selected = Mth.clamp(selected, 0, companions.size() - 1);
        scroll = Mth.clamp(scroll, 0, Math.max(0, companions.size() - ROWS));
        for (int row = 0; row < ROWS && scroll + row < companions.size(); row++) {
            renderRow(canvas, companions.get(scroll + row), LIST_Y + row * ROW_H, scroll + row == selected);
        }
        if (companions.size() > ROWS) {
            int track = ROWS * ROW_H - 2;
            int thumb = Math.max(10, track * ROWS / companions.size());
            int y = LIST_Y + (track - thumb) * scroll / (companions.size() - ROWS);
            canvas.cell(LEFT + PAGE_W - 5, y, 5, thumb, true, true);
        }
        renderSheet(canvas, companions.get(selected), seconds);
    }

    private void renderRow(OWManuscriptCanvas canvas, OWManuscriptCompanion companion, int y, boolean chosen) {
        OWManuscriptSpecies species = OWManuscriptSpecies.byId(companion.species());
        if (species == null) return;
        int width = PAGE_W - 8;
        canvas.cell(LEFT, y, width, ROW_H - 2, canvas.over(LEFT, y, width, ROW_H), chosen);
        canvas.head(species.type(), LEFT + 15, y + ROW_H / 2.0F - 1, 20.0F, true);
        canvas.label(name(companion, species), LEFT + 32, y + 9, width - 74, OWManuscriptCanvas.INK);
        canvas.labelRight(Component.translatable("tooltip.lvl", companion.looks().level()), LEFT + width - 5, y + 9, OWManuscriptCanvas.INK_SOFT);
    }

    private void renderSheet(OWManuscriptCanvas canvas, OWManuscriptCompanion companion, float seconds) {
        OWManuscriptSpecies species = OWManuscriptSpecies.byId(companion.species());
        if (species == null) return;
        canvas.title(name(companion, species), CENTER, TOP + 3, PAGE_W - 60, OWManuscriptCanvas.INK);
        showcase.render(canvas, book.figures().of(species, companion.looks()), true, seconds);
        Component details = Component.empty().append(species.displayName()).append("   ")
                .append(Component.translatable("tooltip.lvl", companion.looks().level()));
        canvas.labelCentered(details, CENTER, SPECIES_Y, PAGE_W - 8, OWManuscriptCanvas.INK_SOFT);
        BlockPos pos = companion.pos();
        Component place = Component.literal(pos.getX() + "  " + pos.getY() + "  " + pos.getZ());
        float x = CENTER - (canvas.labelWidth(place) + 15) / 2.0F;
        canvas.item(dimensionIcon(companion), x, PLACE_Y - 2, 0.75F);
        canvas.label(place, x + 15, PLACE_Y + 1, PAGE_W - 24, OWManuscriptCanvas.INK_GREEN);
    }

    private static ItemStack dimensionIcon(OWManuscriptCompanion companion) {
        if (companion.dimension().equals(Level.NETHER.location())) return new ItemStack(Items.NETHERRACK);
        if (companion.dimension().equals(Level.END.location())) return new ItemStack(Items.END_STONE);
        return new ItemStack(Items.GRASS_BLOCK);
    }

    private boolean choose(int index) {
        if (index < 0 || index >= OWClientManuscript.companions().size() || index == selected) return false;
        selected = index;
        scroll = Mth.clamp(scroll, selected - ROWS + 1, selected);
        showcase.face();
        book.clickSound();
        return true;
    }

    @Override
    boolean click(double mouseX, double mouseY) {
        if (!inside(mouseX, mouseY, LEFT, LIST_Y, PAGE_W - 8, ROWS * ROW_H)) return false;
        choose(scroll + (int) (mouseY - LIST_Y) / ROW_H);
        return true;
    }

    @Override
    boolean arrow(int horizontal, int vertical) {
        return choose(selected + horizontal + vertical);
    }

    @Override
    boolean scroll(double mouseX, double mouseY, int direction) {
        scroll += direction;
        return true;
    }

    @Override
    boolean drag(double mouseX, double mouseY, double deltaX) {
        return showcase.drag(mouseX, mouseY, deltaX);
    }
}
