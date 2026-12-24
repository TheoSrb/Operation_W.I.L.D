package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.tiew.operationWild.client.OWClientChampions;
import net.tiew.operationWild.core.OWChampions;
import net.tiew.operationWild.networking.packets.to_server.SelectChampionPacket;
import net.tiew.operationWild.team.OWArenaFighter;
import net.tiew.operationWild.team.OWTeam;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

final class OWManuscriptTribeChampions extends OWManuscriptTribe {

    private static final int SLOT = 34;
    private static final int SLOT_STEP = 38;
    private static final int CELL = 27;
    private static final int STEP = 29;
    private static final int COLUMNS = 6;
    private static final int GRID_Y = LIST_Y + SLOT + 9;

    private final OWManuscriptScroller grid = scroller(LEFT, GRID_Y, PAGE_W, 5, STEP);
    private final OWManuscriptShowcase showcase = new OWManuscriptShowcase(RIGHT, TOP + 14, PAGE_W, 142);
    private @Nullable UUID selected;

    OWManuscriptTribeChampions(OWManuscriptScreen book) {
        super(book);
    }

    @Override
    Tab tab() {
        return Tab.CHAMPIONS;
    }

    private void show(UUID fighter) {
        selected = fighter;
        showcase.face();
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds, OWTeam team) {
        List<UUID> champions = OWClientChampions.championUuids();
        List<OWArenaFighter> known = OWClientChampions.championFighters();
        header(canvas, Component.translatable("ow.manuscript.count", tab().title(), champions.size(), OWChampions.MAX_CHAMPIONS), false);
        for (int i = 0; i < OWChampions.MAX_CHAMPIONS; i++) {
            int x = LEFT + i * SLOT_STEP;
            boolean filled = i < champions.size();
            UUID champion = filled ? champions.get(i) : null;
            boolean over = filled && zone(canvas, x, LIST_Y, SLOT, SLOT, () -> show(champion));
            OWManuscriptFighters.slot(book, canvas, filled ? known.get(i) : null, x, LIST_Y, SLOT, filled, over);
        }
        List<OWArenaFighter> candidates = OWClientChampions.candidates();
        if (candidates.isEmpty()) {
            canvas.labelCentered(Component.translatable("owteams.champions.no_candidate"), LEFT_CENTER, 140, PAGE_W, OWManuscriptCanvas.INK_SOFT);
            return;
        }
        int lines = (candidates.size() + COLUMNS - 1) / COLUMNS;
        OWArenaFighter shown = candidates.getFirst();
        for (OWArenaFighter fighter : candidates) if (fighter.entityUuid().equals(selected)) shown = fighter;
        for (int i = grid.first(lines) * COLUMNS; i < Math.min(candidates.size(), grid.last(lines) * COLUMNS); i++) {
            OWArenaFighter fighter = candidates.get(i);
            int x = LEFT + i % COLUMNS * STEP;
            int y = grid.rowY(i / COLUMNS);
            boolean over = zone(canvas, x, y, CELL, CELL, () -> show(fighter.entityUuid()));
            OWManuscriptFighters.cell(book, canvas, fighter, x, y, CELL, over, fighter == shown);
            if (champions.contains(fighter.entityUuid())) canvas.overlay(() -> canvas.teamSprite(8, 0, 8, 5, x + CELL - 6, y + 5, 1.0F));
        }
        grid.bar(canvas, lines);
        sheet(canvas, shown, champions, seconds);
    }

    private void sheet(OWManuscriptCanvas canvas, OWArenaFighter fighter, List<UUID> champions, float seconds) {
        header(canvas, OWManuscriptFighters.name(fighter), true);
        showcase.render(canvas, book.figures().of(fighter), true, seconds);
        canvas.archetype(fighter.archetype(), RIGHT + PAGE_W - 22, TOP + 24);
        if (canvas.over(RIGHT + PAGE_W - 22, TOP + 24, 12, 12)) canvas.tooltip(Component.translatable(fighter.archetypeKey()));
        OWManuscriptFighters.sheet(canvas, fighter, RIGHT_CENTER, 185, PAGE_W);
        boolean champion = champions.contains(fighter.entityUuid());
        if (!isChief()) {
            canvas.labelCentered(Component.translatable("owteams.champions.hint_readonly"), RIGHT_CENTER, BUTTON_Y + 6, PAGE_W, OWManuscriptCanvas.INK_FADED);
            return;
        }
        button(canvas, Component.translatable(champion ? "ow.manuscript.champion.remove" : "ow.manuscript.champion.add"), RIGHT + 33, BUTTON_Y, PAGE_W - 66,
                champion || champions.size() < OWChampions.MAX_CHAMPIONS, () -> send(new SelectChampionPacket(fighter.entityUuid(), !champion)));
    }

    @Override
    boolean drag(double mouseX, double mouseY, double deltaX) {
        return showcase.drag(mouseX, mouseY, deltaX);
    }
}
