package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.tiew.operationWild.client.OWClientStoryQuests;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket.Action;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestDepartPacket;
import net.tiew.operationWild.quests.story.OWExpeditionCrew;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import net.tiew.operationWild.team.OWArenaFighter;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

final class OWManuscriptCrew extends OWManuscriptLeaf {

    private static final int COLUMNS = 6;
    private static final int CELL = 27;
    private static final int STEP = 29;
    private static final int SEAT = 58;
    private static final int SEAT_STEP = 64;

    private final OWManuscriptScroller grid = scroller(LEFT, LIST_Y, PAGE_W, 6, STEP);
    private final OWStoryQuest quest;
    private final Set<UUID> chosen = new LinkedHashSet<>();

    OWManuscriptCrew(OWManuscriptScreen book, OWStoryQuest quest) {
        super(book);
        this.quest = quest;
        OWClientStoryQuests.forgetCrew();
        OWNetworkHandler.sendToServer(new StoryQuestActionPacket(Action.CREW, quest));
    }

    @Override
    boolean back() {
        book.leaf(new OWManuscriptQuests(book, quest), false);
        return true;
    }

    private void toggle(UUID fighter) {
        if (!chosen.remove(fighter) && chosen.size() < OWExpeditionCrew.MAX) chosen.add(fighter);
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds) {
        header(canvas, Component.translatable("owquests.menu.crew", chosen.size(), OWExpeditionCrew.MAX), false);
        header(canvas, quest.title(), true);
        List<OWArenaFighter> candidates = OWClientStoryQuests.crewFor(quest);
        if (candidates != null) {
            candidates(canvas, candidates);
            seats(canvas, candidates);
        }
        button(canvas, Component.translatable("gui.back"), RIGHT, BUTTON_Y, HALF, true, this::back);
        button(canvas, Component.translatable("owquests.button.depart"), RIGHT + HALF + 4, BUTTON_Y, HALF, true, () -> {
            OWNetworkHandler.sendToServer(new StoryQuestDepartPacket(quest, List.copyOf(chosen)));
            back();
        });
    }

    private void candidates(OWManuscriptCanvas canvas, List<OWArenaFighter> candidates) {
        if (candidates.isEmpty()) {
            canvas.paragraph(Component.translatable("owquests.menu.crew_empty"), LEFT + 10, 120, PAGE_W - 20, OWManuscriptCanvas.INK_SOFT, true);
            return;
        }
        int lines = (candidates.size() + COLUMNS - 1) / COLUMNS;
        for (int i = grid.first(lines) * COLUMNS; i < Math.min(candidates.size(), grid.last(lines) * COLUMNS); i++) {
            OWArenaFighter fighter = candidates.get(i);
            int x = LEFT + i % COLUMNS * STEP;
            int y = grid.rowY(i / COLUMNS);
            boolean over = zone(canvas, x, y, CELL, CELL, () -> toggle(fighter.entityUuid()));
            OWManuscriptFighters.cell(book, canvas, fighter, x, y, CELL, over, chosen.contains(fighter.entityUuid()));
        }
        grid.bar(canvas, lines);
    }

    private void seats(OWManuscriptCanvas canvas, List<OWArenaFighter> candidates) {
        List<OWArenaFighter> crew = candidates.stream().filter(fighter -> chosen.contains(fighter.entityUuid())).toList();
        for (int i = 0; i < OWExpeditionCrew.MAX; i++) {
            boolean upper = i < 3;
            int x = upper ? RIGHT + i * SEAT_STEP : RIGHT + SEAT_STEP / 2 + (i - 3) * SEAT_STEP;
            int y = LIST_Y + 24 + (upper ? 0 : SEAT_STEP);
            OWArenaFighter fighter = i < crew.size() ? crew.get(i) : null;
            boolean over = fighter != null && zone(canvas, x, y, SEAT, SEAT, () -> toggle(fighter.entityUuid()));
            OWManuscriptFighters.slot(book, canvas, fighter, x, y, SEAT, fighter != null, over);
        }
    }
}
