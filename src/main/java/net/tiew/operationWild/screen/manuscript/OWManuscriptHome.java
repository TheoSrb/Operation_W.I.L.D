package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.networking.ClientTamingData;

import java.util.List;
import java.util.function.Supplier;

final class OWManuscriptHome extends OWManuscriptChapter {

    private static final int CENTER = LEFT + PAGE_W / 2;
    private static final int TITLE_Y = 60;
    private static final int OVERALL_Y = 75;
    private static final int OVERALL_SEGMENTS = 15;
    private static final int ROWS_Y = 91;
    private static final int ROW_H = 14;
    private static final int MEDALS_Y = 206;
    private static final int MEDAL_STEP = 34;
    private static final int TILE_COLUMNS = 2;
    private static final int TILE_W = 92;
    private static final int TILE_H = 32;
    private static final int TILE_GAP = 4;

    private record Rank(String id, int experience, Supplier<Item> medal) {
        Component title() {
            return Component.translatable("ow.advancements." + id + ".title");
        }
    }

    private static final List<Rank> RANKS = List.of(
            new Rank("novice_tamer", 300, OWItems.MEDAL_3),
            new Rank("renowned_tamer", 1500, OWItems.MEDAL_2),
            new Rank("professional_tamer", 2700, OWItems.MEDAL_1),
            new Rank("legendary_adventurer", 4000, OWItems.MEDAL_0));

    private List<OWManuscriptProgress> progress = List.of();
    private int revision = -1;

    OWManuscriptHome(OWManuscriptScreen book) {
        super(book);
    }

    @Override
    void render(OWManuscriptCanvas canvas, float seconds) {
        if (revision != OWClientManuscript.revision()) {
            revision = OWClientManuscript.revision();
            progress = OWManuscriptProgress.all();
        }
        canvas.emblem(CENTER, TOP + 18, 2);
        canvas.title(Component.translatable("ow.manuscript.title"), CENTER, TITLE_Y, PAGE_W - 8, OWManuscriptCanvas.INK);
        float overall = OWManuscriptProgress.overall(progress);
        canvas.bar(LEFT + 4, OVERALL_Y, OVERALL_SEGMENTS, overall);
        canvas.labelRight(Component.literal((int) (overall * 100.0F) + " %"), LEFT + PAGE_W - 2, OVERALL_Y, OWManuscriptCanvas.INK);
        for (int i = 0; i < progress.size(); i++) renderRow(canvas, progress.get(i), ROWS_Y + i * ROW_H);
        renderRanks(canvas);
        for (int i = 0; i < tiles(); i++) renderTile(canvas, tile(i), tileX(i), tileY(i), tileW(i));
    }

    private void renderRow(OWManuscriptCanvas canvas, OWManuscriptProgress entry, int y) {
        boolean hovered = entry.section() != null && canvas.over(LEFT, y, PAGE_W, ROW_H);
        if (hovered) canvas.cell(LEFT, y, PAGE_W, ROW_H - 1, true, true);
        entry.icon().draw(canvas, LEFT + 11, y + 6.5F, 12.0F);
        canvas.label(entry.label(), LEFT + 22, y + 4, 50, OWManuscriptCanvas.INK);
        canvas.bar(LEFT + 76, y + 4, 7, entry.fraction());
        canvas.labelRight(Component.literal(entry.done() + "/" + entry.total()), LEFT + PAGE_W - 4, y + 4,
                entry.done() >= entry.total() ? OWManuscriptCanvas.INK_GREEN : OWManuscriptCanvas.INK_SOFT);
    }

    private void renderRanks(OWManuscriptCanvas canvas) {
        int experience = (int) ClientTamingData.tamingXp;
        int start = CENTER - RANKS.size() * MEDAL_STEP / 2;
        for (int i = 0; i < RANKS.size(); i++) {
            Rank rank = RANKS.get(i);
            boolean earned = experience >= rank.experience();
            int x = start + i * MEDAL_STEP + (MEDAL_STEP - 20) / 2;
            if (!earned) canvas.graphics().setColor(0.05F, 0.05F, 0.05F, 1.0F);
            canvas.item(new ItemStack(rank.medal().get()), x, MEDALS_Y, 1.25F);
            canvas.graphics().setColor(1.0F, 1.0F, 1.0F, 1.0F);
            if (canvas.over(x, MEDALS_Y, 20, 20)) {
                canvas.tooltip(rank.title(), Component.translatable("ow.manuscript.experience", experience, rank.experience())
                        .withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        }
    }

    private static int tiles() {
        return OWManuscriptSection.values().length - 1;
    }

    private static OWManuscriptSection tile(int index) {
        return OWManuscriptSection.values()[index + 1];
    }

    private static int tileX(int index) {
        return RIGHT + index % TILE_COLUMNS * (TILE_W + TILE_GAP);
    }

    private static int tileY(int index) {
        return TOP + index / TILE_COLUMNS * (TILE_H + TILE_GAP);
    }

    private static int tileW(int index) {
        return index == tiles() - 1 && index % TILE_COLUMNS == 0 ? PAGE_W + 2 : TILE_W;
    }

    private void renderTile(OWManuscriptCanvas canvas, OWManuscriptSection section, int x, int y, int w) {
        boolean hovered = canvas.over(x, y, w, TILE_H);
        canvas.button(x, y, w, TILE_H, hovered);
        int lift = hovered ? 1 : 0;
        section.icon().draw(canvas, x + w / 2.0F - 26.0F, y + TILE_H / 2.0F - lift, 24.0F);
        canvas.title(section.label(), x + w / 2.0F + 14.0F, y + (TILE_H - 8) / 2.0F, 54, OWManuscriptCanvas.INK);
        if (section.hasNews()) canvas.alert(x + w - 9, y + 5);
    }

    @Override
    boolean click(double mouseX, double mouseY) {
        for (int i = 0; i < tiles(); i++) {
            if (inside(mouseX, mouseY, tileX(i), tileY(i), tileW(i), TILE_H)) {
                book.open(tile(i));
                return true;
            }
        }
        for (int i = 0; i < progress.size(); i++) {
            if (progress.get(i).section() != null && inside(mouseX, mouseY, LEFT, ROWS_Y + i * ROW_H, PAGE_W, ROW_H)) {
                book.open(progress.get(i).section());
                return true;
            }
        }
        return false;
    }
}
