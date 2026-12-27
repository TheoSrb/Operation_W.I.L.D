package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.item.custom.OWVehicleUpgrade;
import net.tiew.operationWild.manuscript.OWManuscriptUpgrades;
import net.tiew.operationWild.manuscript.OWManuscriptVehicles;

import java.util.ArrayList;
import java.util.List;

final class OWManuscriptUpgradePage extends OWManuscriptLeaf {

    static final Component LABEL = Component.translatable("ow.manuscript.vehicle_upgrades");

    private static final Component UNKNOWN = Component.literal("???");
    private static final int SHELF_STEP = 44;
    private static final int SHELF_LABEL = 10;
    private static final int CELL = 22;
    private static final int CELL_STEP = 23;
    private static final int WIDE_SHELF = 8;
    private static final int TITAN_SHELF = 6;
    private static final int HALF_PAGE = CELL_STEP * 4 + 1;
    private static final int FRAME_Y = TOP + 14;
    private static final int FRAME_H = 92;
    private static final float ICON = 64.0F;
    private static final int EFFECT_Y = FRAME_Y + FRAME_H + 8;
    private static final int EFFECT_INDENT = 6;
    private static final int THUMB_W = 44;
    private static final int THUMB_H = 34;
    private static final int THUMB_STEP = 47;
    private static final int THUMB_Y = BOTTOM - THUMB_H;
    private static final float THUMB_YAW = 25.0F;

    private record Shelf(Component label, int x, int y) {
    }

    private record Slot(Item upgrade, int x, int y) {
        boolean isKnown() {
            return OWClientManuscript.isUpgradeKnown(OWManuscriptUpgrades.id(upgrade));
        }

        boolean isNew() {
            return OWClientManuscript.isNewUpgrade(OWManuscriptUpgrades.id(upgrade));
        }

        Component name() {
            return isKnown() ? upgrade.getDescription() : UNKNOWN;
        }
    }

    private final List<Shelf> shelves = new ArrayList<>();
    private final List<Slot> slots = new ArrayList<>();
    private Slot selected;

    OWManuscriptUpgradePage(OWManuscriptScreen book) {
        super(book);
        List<EntityType<? extends Submarine>> vehicles = OWManuscriptVehicles.types();
        stock(Component.translatable("ow.manuscript.all_vehicles"), OWManuscriptUpgrades.shared(), LEFT, 0, WIDE_SHELF);
        stock(vehicles.get(0), LEFT, 1, WIDE_SHELF);
        stock(vehicles.get(1), LEFT + HALF_PAGE, 1, WIDE_SHELF);
        stock(vehicles.get(2), LEFT, 2, WIDE_SHELF);
        stockSharedBySome(vehicles, LEFT + HALF_PAGE, 2);
        stock(vehicles.get(3), LEFT, 3, TITAN_SHELF);
        select(slots.stream().filter(Slot::isNew).findFirst()
                .or(() -> slots.stream().filter(Slot::isKnown).findFirst())
                .orElse(slots.getFirst()));
    }

    private void stock(EntityType<? extends Submarine> vehicle, int x, int row, int columns) {
        stock(OWManuscriptVehiclePage.name(vehicle), OWManuscriptUpgrades.exclusiveTo(OWManuscriptVehicles.id(vehicle)), x, row, columns);
    }

    private void stockSharedBySome(List<EntityType<? extends Submarine>> vehicles, int x, int row) {
        List<Item> upgrades = OWManuscriptUpgrades.sharedBySome();
        if (upgrades.isEmpty()) return;
        List<String> fitted = OWManuscriptUpgrades.vehicles(upgrades.getFirst());
        MutableComponent label = Component.empty();
        for (EntityType<? extends Submarine> vehicle : vehicles) {
            if (!fitted.contains(OWManuscriptVehicles.id(vehicle))) continue;
            if (!label.getSiblings().isEmpty()) label.append(", ");
            label.append(OWManuscriptVehiclePage.name(vehicle));
        }
        stock(label, upgrades, x, row, WIDE_SHELF / 2);
    }

    private void stock(Component label, List<Item> upgrades, int x, int row, int columns) {
        int y = LIST_Y + row * SHELF_STEP;
        shelves.add(new Shelf(label, x, y));
        for (int i = 0; i < upgrades.size(); i++) {
            slots.add(new Slot(upgrades.get(i), x + i % columns * CELL_STEP, y + SHELF_LABEL + i / columns * CELL_STEP));
        }
    }

    private void select(Slot slot) {
        selected = slot;
        OWClientManuscript.markSeenUpgrade(OWManuscriptUpgrades.id(slot.upgrade()));
    }

    @Override
    List<OWManuscriptMark> marks() {
        return OWManuscriptVehiclePage.marks(book, true);
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds) {
        header(canvas, Component.translatable("ow.manuscript.count", LABEL, slots.stream().filter(Slot::isKnown).count(), slots.size()), false);
        for (Shelf shelf : shelves) canvas.label(shelf.label(), shelf.x(), shelf.y() + 1, LEFT + PAGE_W - shelf.x(), OWManuscriptCanvas.INK_SOFT);
        for (Slot slot : slots) drawSlot(canvas, slot);
        header(canvas, selected.name(), true);
        canvas.frame(RIGHT, FRAME_Y, PAGE_W, FRAME_H);
        canvas.relic(new ItemStack(selected.upgrade()), RIGHT_CENTER, FRAME_Y + FRAME_H / 2.0F, ICON, selected.isKnown());
        if (selected.isKnown()) drawEffects(canvas);
        else canvas.labelCentered(Component.translatable("ow.manuscript.upgrade_hidden"), RIGHT_CENTER, EFFECT_Y, PAGE_W, OWManuscriptCanvas.INK_SOFT);
        drawVehicles(canvas);
    }

    private void drawSlot(OWManuscriptCanvas canvas, Slot slot) {
        boolean hovered = zone(canvas, slot.x(), slot.y(), CELL, CELL, () -> select(slot));
        canvas.cell(slot.x(), slot.y(), CELL, CELL, hovered, slot == selected);
        canvas.relic(new ItemStack(slot.upgrade()), slot.x() + CELL / 2.0F, slot.y() + CELL / 2.0F, 16.0F, slot.isKnown());
        if (slot.isNew()) canvas.alert(slot.x() + CELL - 5, slot.y() + 1);
        if (hovered) canvas.tooltip(slot.name());
    }

    private void drawEffects(OWManuscriptCanvas canvas) {
        if (!(selected.upgrade() instanceof OWVehicleUpgrade upgrade)) return;
        int y = EFFECT_Y;
        for (MutableComponent effect : upgrade.effects()) {
            y += canvas.paragraph(effect.setStyle(Style.EMPTY), RIGHT + EFFECT_INDENT, y, PAGE_W - EFFECT_INDENT * 2,
                    y == EFFECT_Y ? OWManuscriptCanvas.INK : OWManuscriptCanvas.INK_SOFT, true);
        }
    }

    private void drawVehicles(OWManuscriptCanvas canvas) {
        List<String> fitted = OWManuscriptUpgrades.vehicles(selected.upgrade());
        int x = Math.round(RIGHT_CENTER - (fitted.size() * THUMB_STEP - (THUMB_STEP - THUMB_W)) / 2.0F);
        for (EntityType<? extends Submarine> vehicle : OWManuscriptVehicles.types()) {
            if (!fitted.contains(OWManuscriptVehicles.id(vehicle))) continue;
            boolean owned = OWManuscriptVehiclePage.isOwned(vehicle);
            float centerX = x + THUMB_W / 2.0F;
            float centerY = THUMB_Y + THUMB_H / 2.0F;
            canvas.cell(x, THUMB_Y, THUMB_W, THUMB_H, false, false);
            OWManuscriptFigures.Figure figure = book.figures().of(vehicle);
            if (figure != null) canvas.figure(figure, centerX, centerY, THUMB_W - 6, THUMB_H - 6, THUMB_YAW, false, owned);
            if (!owned) canvas.question(centerX, centerY, 1.0F);
            if (canvas.over(x, THUMB_Y, THUMB_W, THUMB_H)) canvas.tooltip(OWManuscriptVehiclePage.name(vehicle));
            x += THUMB_STEP;
        }
    }

    @Override
    boolean arrow(int horizontal, int vertical) {
        Slot target = null;
        int nearest = Integer.MAX_VALUE;
        for (Slot slot : slots) {
            int across = slot.x() - selected.x();
            int down = slot.y() - selected.y();
            int ahead = across * horizontal + down * vertical;
            int aside = Math.abs(across * vertical) + Math.abs(down * horizontal);
            if (ahead <= 0 || horizontal != 0 && aside > 0) continue;
            int distance = ahead * PAGE_W + aside;
            if (distance >= nearest) continue;
            nearest = distance;
            target = slot;
        }
        if (target == null) return false;
        select(target);
        book.clickSound();
        return true;
    }
}
