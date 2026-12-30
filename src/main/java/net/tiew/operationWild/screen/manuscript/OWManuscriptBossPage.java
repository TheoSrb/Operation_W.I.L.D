package net.tiew.operationWild.screen.manuscript;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import net.tiew.operationWild.manuscript.OWManuscriptBosses;

import java.util.List;

final class OWManuscriptBossPage extends OWManuscriptChapter {

    private static final int LIST_Y = TOP + 18;
    private static final int ROWS = 3;
    private static final int ROW_H = 63;
    private static final int THUMB = 56;
    private static final float THUMB_YAW = 25.0F;

    private final OWManuscriptShowcase showcase = new OWManuscriptShowcase(RIGHT, TOP + 14, PAGE_W, 190);
    private final List<EntityType<? extends OWBossEntity>> bosses = OWManuscriptBosses.types();
    private final OWManuscriptScroller rows = scroller(LEFT, LIST_Y, PAGE_W, ROWS, ROW_H);
    private int selected = -1;

    OWManuscriptBossPage(OWManuscriptScreen book) {
        super(book);
        select(0);
    }

    private static String id(EntityType<?> boss) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(boss).getPath();
    }

    private static Component name(EntityType<?> boss) {
        return OWClientManuscript.isBossDefeated(id(boss)) ? boss.getDescription() : Component.literal("???");
    }

    private void select(int index) {
        selected = index;
        rows.reveal(index);
        showcase.face();
        OWClientManuscript.markSeenBoss(id(bosses.get(index)));
    }

    @Override
    void render(OWManuscriptCanvas canvas, float seconds) {
        canvas.title(OWManuscriptSection.BOSSES.label(), LEFT + PAGE_W / 2.0F, TOP + 3, PAGE_W - 60, OWManuscriptCanvas.INK);
        int width = rows.width(bosses.size());
        for (int i = rows.first(bosses.size()); i < rows.last(bosses.size()); i++) {
            EntityType<? extends OWBossEntity> boss = bosses.get(i);
            int y = rows.rowY(i);
            boolean defeated = OWClientManuscript.isBossDefeated(id(boss));
            canvas.cell(LEFT, y, width, ROW_H - 4, canvas.over(LEFT, y, width, ROW_H), i == selected);
            OWManuscriptFigures.Figure figure = book.figures().of(boss);
            if (figure != null) {
                canvas.figure(figure, LEFT + THUMB / 2.0F + 4, y + (ROW_H - 4) / 2.0F, THUMB, ROW_H - 12, THUMB_YAW, false, defeated);
            }
            if (!defeated) canvas.question(LEFT + THUMB / 2.0F + 4, y + (ROW_H - 4) / 2.0F, 2.0F);
            canvas.label(name(boss), LEFT + THUMB + 14, y + ROW_H / 2.0F - 6, width - THUMB - 34, OWManuscriptCanvas.INK);
            if (!OWManuscriptBosses.playable().contains(boss)) {
                canvas.label(Component.translatable("ow.manuscript.soon"), LEFT + THUMB + 14, y + ROW_H / 2.0F + 4, width - THUMB - 34, OWManuscriptCanvas.INK_FADED);
            }
            if (defeated) canvas.tick(LEFT + width - 17, y + ROW_H / 2 - 8);
        }
        rows.bar(canvas, bosses.size());
        EntityType<? extends OWBossEntity> boss = bosses.get(selected);
        canvas.title(name(boss), RIGHT + PAGE_W / 2.0F, TOP + 3, PAGE_W - 60, OWManuscriptCanvas.INK);
        showcase.render(canvas, book.figures().of(boss), OWClientManuscript.isBossDefeated(id(boss)), seconds);
    }

    @Override
    boolean click(double mouseX, double mouseY) {
        if (!inside(mouseX, mouseY, LEFT, LIST_Y, rows.width(bosses.size()), ROWS * ROW_H)) return false;
        return arrow(0, rows.first(bosses.size()) + (int) (mouseY - LIST_Y) / ROW_H - selected);
    }

    @Override
    boolean arrow(int horizontal, int vertical) {
        int index = selected + horizontal + vertical;
        if (index < 0 || index >= bosses.size() || index == selected) return false;
        select(index);
        book.clickSound();
        return true;
    }

    @Override
    boolean scroll(double mouseX, double mouseY, int direction) {
        return super.scroll(mouseX, mouseY, direction) || arrow(0, direction);
    }

    @Override
    boolean drag(double mouseX, double mouseY, double deltaX) {
        return showcase.drag(mouseX, mouseY, deltaX);
    }
}
