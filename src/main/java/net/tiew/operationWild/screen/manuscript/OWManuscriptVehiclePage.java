package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;
import net.tiew.operationWild.manuscript.OWManuscriptVehicles;

import java.util.List;

final class OWManuscriptVehiclePage extends OWManuscriptChapter {

    private static final int LIST_Y = TOP + 18;
    private static final int ROWS = 4;
    private static final int ROW_H = 47;
    private static final int THUMB = 56;
    private static final float THUMB_YAW = 25.0F;
    private static final int FRAME_H = 160;
    private static final int FACTS_Y = TOP + 14 + FRAME_H + 8;
    private static final int FACT_W = 91;
    private static final int FACT_H = 14;
    private static final int FACT_STEP = 95;

    private final OWManuscriptShowcase showcase = new OWManuscriptShowcase(RIGHT, TOP + 14, PAGE_W, FRAME_H);
    private final List<EntityType<? extends Submarine>> vehicles = OWManuscriptVehicles.types();
    private final OWManuscriptScroller rows = scroller(LEFT, LIST_Y, PAGE_W, ROWS, ROW_H);
    private int selected;

    OWManuscriptVehiclePage(OWManuscriptScreen book) {
        super(book);
        select(0);
    }

    static int found() {
        return (int) OWManuscriptVehicles.types().stream().filter(OWManuscriptVehiclePage::isOwned).count();
    }

    static List<OWManuscriptMark> marks(OWManuscriptScreen book, boolean upgrades) {
        boolean newVehicle = OWManuscriptVehicles.types().stream().anyMatch(type -> OWClientManuscript.isNewVehicle(OWManuscriptVehicles.id(type)));
        return List.of(
                new OWManuscriptMark(OWManuscriptSection.VEHICLES.icon(), OWManuscriptSection.VEHICLES.label(), !upgrades,
                        upgrades && newVehicle, () -> book.leaf(new OWManuscriptVehiclePage(book), false)),
                new OWManuscriptMark(OWManuscriptIcon.item(OWItems.HULL_REINFORCEMENT_MODULE_1), OWManuscriptUpgradePage.LABEL, upgrades,
                        !upgrades && OWClientManuscript.hasNews(OWManuscriptLedger.NEWS_UPGRADE), () -> book.leaf(new OWManuscriptUpgradePage(book), true)));
    }

    @Override
    List<OWManuscriptMark> marks() {
        return marks(book, false);
    }

    static boolean isOwned(EntityType<?> vehicle) {
        return OWClientManuscript.isVehicleOwned(OWManuscriptVehicles.id(vehicle));
    }

    static Component name(EntityType<?> vehicle) {
        return isOwned(vehicle) ? vehicle.getDescription() : Component.literal("???");
    }

    private void select(int index) {
        selected = index;
        rows.reveal(index);
        showcase.face();
        OWClientManuscript.markSeenVehicle(OWManuscriptVehicles.id(vehicles.get(index)));
    }

    @Override
    void render(OWManuscriptCanvas canvas, float seconds) {
        canvas.title(Component.translatable("ow.manuscript.count", OWManuscriptSection.VEHICLES.label(), found(), vehicles.size()),
                LEFT + PAGE_W / 2.0F, TOP + 3, PAGE_W - 60, OWManuscriptCanvas.INK);
        int width = rows.width(vehicles.size());
        for (int i = rows.first(vehicles.size()); i < rows.last(vehicles.size()); i++) renderRow(canvas, vehicles.get(i), rows.rowY(i), width, i == selected);
        rows.bar(canvas, vehicles.size());
        EntityType<? extends Submarine> vehicle = vehicles.get(selected);
        boolean owned = isOwned(vehicle);
        OWManuscriptFigures.Figure figure = book.figures().of(vehicle);
        canvas.title(name(vehicle), RIGHT + PAGE_W / 2.0F, TOP + 3, PAGE_W - 60, OWManuscriptCanvas.INK);
        showcase.render(canvas, figure, owned, seconds);
        if (!owned || figure == null || !(figure.entity() instanceof Submarine submarine)) return;
        renderFact(canvas, 0, Component.translatable("submarine.tooltip.depth", submarine.getMaxDepth()));
        renderFact(canvas, 1, Component.translatable("submarine.tooltip.hull", (int) submarine.getMaxHealth()));
    }

    private void renderRow(OWManuscriptCanvas canvas, EntityType<? extends Submarine> vehicle, int y, int width, boolean chosen) {
        boolean owned = isOwned(vehicle);
        float centerX = LEFT + THUMB / 2.0F + 4;
        float centerY = y + (ROW_H - 4) / 2.0F;
        canvas.cell(LEFT, y, width, ROW_H - 4, canvas.over(LEFT, y, width, ROW_H), chosen);
        OWManuscriptFigures.Figure figure = book.figures().of(vehicle);
        if (figure != null) canvas.figure(figure, centerX, centerY, THUMB, ROW_H - 10, THUMB_YAW, false, owned);
        if (!owned) canvas.question(centerX, centerY, 2.0F);
        canvas.label(name(vehicle), LEFT + THUMB + 14, centerY - 4, width - THUMB - 34, OWManuscriptCanvas.INK);
        if (OWClientManuscript.isNewVehicle(OWManuscriptVehicles.id(vehicle))) canvas.alert(LEFT + width - 8, y + 3);
    }

    private void renderFact(OWManuscriptCanvas canvas, int index, Component fact) {
        int x = RIGHT + index * FACT_STEP;
        canvas.cell(x, FACTS_Y, FACT_W, FACT_H, false, false);
        canvas.labelCentered(fact, x + FACT_W / 2.0F, FACTS_Y + 4, FACT_W - 6, OWManuscriptCanvas.INK_SOFT);
    }

    @Override
    boolean click(double mouseX, double mouseY) {
        if (!inside(mouseX, mouseY, LEFT, LIST_Y, rows.width(vehicles.size()), ROWS * ROW_H)) return false;
        return arrow(0, rows.first(vehicles.size()) + (int) (mouseY - LIST_Y) / ROW_H - selected);
    }

    @Override
    boolean arrow(int horizontal, int vertical) {
        int index = selected + horizontal + vertical;
        if (index < 0 || index >= vehicles.size() || index == selected) return false;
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
