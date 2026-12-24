package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.client.OWClientArenaState;
import net.tiew.operationWild.client.OWClientTribeList;
import net.tiew.operationWild.core.OWArena;
import net.tiew.operationWild.core.OWReputation;
import net.tiew.operationWild.gui.OWArenaChestOpening;
import net.tiew.operationWild.networking.packets.to_client.SyncArenaStatePacket;
import net.tiew.operationWild.networking.packets.to_server.AcceptArenaPacket;
import net.tiew.operationWild.networking.packets.to_server.CancelArenaPacket;
import net.tiew.operationWild.networking.packets.to_server.ConfirmArenaFightersPacket;
import net.tiew.operationWild.networking.packets.to_server.RespondArenaChallengePacket;
import net.tiew.operationWild.networking.packets.to_server.SelectArenaFighterPacket;
import net.tiew.operationWild.team.OWArenaFighter;
import net.tiew.operationWild.team.OWTeam;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

final class OWManuscriptTribeArena extends OWManuscriptTribe {

    private static final int BAR_SEGMENTS = 14;
    private static final int BAR_X = (int) LEFT_CENTER - (BAR_SEGMENTS * 10 + 1) / 2;
    private static final int RIVAL_H = 26;
    private static final int SLOT = 34;
    private static final int SLOT_STEP = 38;
    private static final int CELL = 27;
    private static final int STEP = 29;
    private static final int COLUMNS = 6;
    private static final int GRID_Y = LIST_Y + SLOT + 9;
    private static final float BREATH = 2.6F;

    static final OWManuscriptIcon LAND = OWManuscriptIcon.item(() -> Items.GRASS_BLOCK);
    static final OWManuscriptIcon WATER = OWManuscriptIcon.item(() -> Items.WATER_BUCKET);

    private final OWManuscriptScroller rivals = scroller(RIGHT, LIST_Y, PAGE_W, 7, RIVAL_H);
    private final OWManuscriptScroller grid = scroller(LEFT, GRID_Y, PAGE_W, 5, STEP);
    private final OWManuscriptShowcase showcase = new OWManuscriptShowcase(RIGHT, 96, PAGE_W, 96);
    private @Nullable UUID shown;
    private float time;

    OWManuscriptTribeArena(OWManuscriptScreen book) {
        super(book);
    }

    static OWManuscriptIcon icon(OWArena.Terrain terrain) {
        return terrain == OWArena.Terrain.AQUATIC ? WATER : LAND;
    }

    static int pendingChests() {
        OWTeam team = team();
        return team == null || !team.isArenaAccepted() ? 0 : team.pendingArenaChests(self());
    }

    static int pendingTribeChests() {
        OWTeam team = team();
        return team == null || !OWArena.tribeChestUnlocked(team.getReputation()) ? 0 : team.pendingTribeChests(self());
    }

    @Override
    Tab tab() {
        return Tab.ARENA;
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds, OWTeam team) {
        time += seconds;
        if (!team.isArenaAccepted()) {
            introduction(canvas);
            return;
        }
        if (OWClientArenaState.phase() == OWArena.Phase.SELECTION) {
            lineup(canvas, seconds);
            return;
        }
        rewards(canvas, team);
        SyncArenaStatePacket state = OWClientArenaState.get();
        switch (OWClientArenaState.phase()) {
            case CHALLENGE_SENT -> sent(canvas, state);
            case CHALLENGE_RECEIVED -> received(canvas, state);
            case FIGHTING -> fighting(canvas, state);
            case ENDED -> ended(canvas, state);
            default -> rivals(canvas, team);
        }
    }

    private void introduction(OWManuscriptCanvas canvas) {
        header(canvas, Component.translatable("owteams.arena.intro.headline"), false);
        int y = LIST_Y + 2;
        y = chapter(canvas, LEFT, y, null, "p1");
        y = chapter(canvas, LEFT, y, "s1", "p2");
        chapter(canvas, LEFT, y, "s2", "p3");
        y = chapter(canvas, RIGHT, LIST_Y + 2, "s3", "p4");
        canvas.paragraph(Component.translatable("owteams.arena.intro.warning"), RIGHT + 4, y + 4, PAGE_W - 8, OWManuscriptCanvas.INK_RED, false);
        canvas.teamSprite(0, 56, 16, 16, RIGHT_CENTER, 176, 3.0F);
        if (isChief()) button(canvas, Component.translatable("owteams.arena.intro.accept"), RIGHT + 33, BUTTON_Y, PAGE_W - 66, true, () -> send(new AcceptArenaPacket()));
        else canvas.labelCentered(Component.translatable("owteams.arena.intro.wait"), RIGHT_CENTER, BUTTON_Y + 6, PAGE_W, OWManuscriptCanvas.INK_SOFT);
    }

    private static int chapter(OWManuscriptCanvas canvas, int x, int y, @Nullable String title, String text) {
        if (title != null) {
            canvas.label(Component.translatable("owteams.arena.intro." + title), x + 4, y, PAGE_W - 8, OWManuscriptCanvas.INK);
            y += 11;
        }
        return y + canvas.paragraph(Component.translatable("owteams.arena.intro." + text), x + 4, y, PAGE_W - 8, OWManuscriptCanvas.INK_SOFT, false) + 7;
    }

    private void rewards(OWManuscriptCanvas canvas, OWTeam team) {
        header(canvas, tab().title(), false);
        OWArena.Chest chest = OWArena.chestFor(OWReputation.badgeFor(team.getReputation()));
        chest(canvas, chest, 72, 2.0F, pendingChests(), false);
        canvas.labelCentered(Component.translatable(chest.translationKey()), LEFT_CENTER, 109, PAGE_W, OWManuscriptCanvas.INK);
        canvas.bar(BAR_X, 122, BAR_SEGMENTS, OWArena.barProgress(team.getArenaPrestige()));
        canvas.label(Component.translatable("owteams.arena.intro.s1"), BAR_X, 131, 90, OWManuscriptCanvas.INK_SOFT);
        canvas.labelRight(Component.literal(OWArena.prestigeInTier(team.getArenaPrestige()) + " / " + OWArena.PRESTIGE_PER_CHEST), BAR_X + BAR_SEGMENTS * 10, 131, OWManuscriptCanvas.INK_SOFT);
        boolean unlocked = OWArena.tribeChestUnlocked(team.getReputation());
        chest(canvas, OWArena.Chest.TRIBE, 174, 1.5F, pendingTribeChests(), true);
        canvas.labelCentered(Component.translatable(OWArena.Chest.TRIBE.translationKey()), LEFT_CENTER, 201, PAGE_W, OWManuscriptCanvas.INK);
        if (unlocked) {
            int opened = team.getArenaChestsClaimed(self()) % OWArena.CHESTS_PER_TRIBE_CHEST;
            canvas.labelCentered(Component.translatable("owteams.arena.tribe_chest.progress", opened, OWArena.CHESTS_PER_TRIBE_CHEST), LEFT_CENTER, 212, PAGE_W, OWManuscriptCanvas.INK_SOFT);
        } else {
            canvas.badge(OWArena.TRIBE_CHEST_MIN_BADGE, LEFT_CENTER + 44, 174, 1.0F, true);
            canvas.labelCentered(Component.translatable("owteams.arena.tribe_chest.locked", Component.translatable(OWArena.TRIBE_CHEST_MIN_BADGE.translationKey())),
                    LEFT_CENTER, 212, PAGE_W, OWManuscriptCanvas.INK_SOFT);
        }
    }

    private void chest(OWManuscriptCanvas canvas, OWArena.Chest chest, int centerY, float scale, int pending, boolean tribe) {
        int width = Math.round(OWArenaChestOpening.CHEST_W * scale);
        int height = Math.round(OWArenaChestOpening.CHEST_H * scale);
        int x = Math.round(LEFT_CENTER) - width / 2;
        int y = centerY - height / 2;
        boolean ready = pending > 0;
        boolean over = ready ? zone(canvas, x, y, width, height, () -> book.openChest(tribe, chest)) : canvas.over(x, y, width, height);
        float hop = ready ? Math.abs(Mth.sin(time * BREATH)) * 3.0F : 0.0F;
        canvas.graphics().flush();
        canvas.graphics().pose().pushPose();
        canvas.graphics().pose().translate(x, y - hop, 0.0F);
        canvas.graphics().pose().scale(scale, scale, 1.0F);
        OWArenaChestOpening.drawChest(canvas.graphics(), 0, 0, chest, ready, over, 0.0F, 1.0F);
        canvas.graphics().pose().popPose();
        if (pending > 1) canvas.overlay(() -> canvas.title(Component.literal("x" + pending), x + width + 4, y + height - 8, 40, OWManuscriptCanvas.INK));
        if (over) canvas.tooltip(Component.translatable(ready ? "owteams.arena.chest_ready" : "owteams.arena.chest_locked"));
    }

    private void rivals(OWManuscriptCanvas canvas, OWTeam team) {
        List<OWClientTribeList.Entry> tribes = OWClientTribeList.get().stream().filter(entry -> entry.teamId() != team.getTeamId()).toList();
        if (!isChief() || tribes.isEmpty()) {
            canvas.teamSprite(0, 56, 16, 16, RIGHT_CENTER, 100, 3.0F);
            canvas.labelCentered(Component.translatable(isChief() ? "owteams.arena.combat.no_target" : "owteams.arena.combat.chief_only"), RIGHT_CENTER, 134, PAGE_W, OWManuscriptCanvas.INK_SOFT);
            return;
        }
        header(canvas, Component.translatable("owteams.arena.combat.pick_target"), true);
        int width = rivals.width(tribes.size());
        for (int i = rivals.first(tribes.size()); i < rivals.last(tribes.size()); i++) {
            OWClientTribeList.Entry tribe = tribes.get(i);
            int y = rivals.rowY(i);
            canvas.cell(RIGHT, y, width, RIVAL_H - 2, zone(canvas, RIGHT, y, width, RIVAL_H - 2, () -> book.leaf(new OWManuscriptTribeDuel(book, tribe), true)), false);
            canvas.banner(look(tribe), RIGHT + 12, y + 2, 0.215F);
            canvas.label(Component.literal(tribe.name()), RIGHT + 25, y + 5, width - 52, OWManuscriptCanvas.INK);
            canvas.label(Component.translatable("owteams.reputation.score", grouped(tribe.reputation())), RIGHT + 25, y + 14, width - 52, OWManuscriptCanvas.INK_SOFT);
            canvas.badge(OWReputation.badgeFor(tribe.reputation()), RIGHT + width - 14, y + 12, 0.75F, true);
        }
        rivals.bar(canvas, tribes.size());
    }

    private void opponent(OWManuscriptCanvas canvas, String name) {
        OWClientTribeList.Entry tribe = tribe(name);
        if (tribe != null) canvas.banner(look(tribe), RIGHT_CENTER, LIST_Y + 2, 1.0F);
        canvas.title(Component.literal(name), RIGHT_CENTER, 141, PAGE_W, OWManuscriptCanvas.INK);
    }

    private static void terrain(OWManuscriptCanvas canvas, int y) {
        OWArena.Terrain terrain = OWClientArenaState.terrain();
        Component text = Component.translatable("owteams.arena.terrain.imposed", Component.translatable(terrain.translationKey()));
        float x = RIGHT_CENTER - (canvas.labelWidth(text) + 15) / 2.0F;
        icon(terrain).draw(canvas, x + 6, y + 3, 12);
        canvas.label(text, x + 15, y, PAGE_W, OWManuscriptCanvas.INK_SOFT);
    }

    private void sent(OWManuscriptCanvas canvas, SyncArenaStatePacket state) {
        header(canvas, Component.translatable("owteams.arena.challenge.waiting"), true);
        opponent(canvas, state.outgoingTargetName());
        terrain(canvas, 158);
        if (isChief()) button(canvas, Component.translatable("owteams.arena.cancel"), RIGHT + 33, BUTTON_Y, PAGE_W - 66, true, () -> send(new CancelArenaPacket()));
    }

    private void received(OWManuscriptCanvas canvas, SyncArenaStatePacket state) {
        header(canvas, Component.translatable("owteams.arena.challenge.incoming"), true);
        opponent(canvas, state.incomingChallengerName());
        terrain(canvas, 156);
        String[] lines = {"their_rep", "your_rep", "potential_gain", "potential_prestige"};
        int[] values = {state.opponentReputation(), state.myReputation(), OWArena.reputationGain(state.myReputation(), state.opponentReputation()),
                OWArena.prestigeGain(state.myReputation(), state.opponentReputation())};
        for (int i = 0; i < lines.length; i++) {
            canvas.labelCentered(Component.translatable("owteams.arena.challenge." + lines[i], grouped(values[i])), RIGHT_CENTER, 171 + i * 10, PAGE_W,
                    i < 2 ? OWManuscriptCanvas.INK_SOFT : OWManuscriptCanvas.INK_GREEN);
        }
        if (!isChief()) return;
        button(canvas, Component.translatable("owteams.arena.challenge.accept"), RIGHT, BUTTON_Y, HALF, true, () -> send(new RespondArenaChallengePacket(true)));
        button(canvas, Component.translatable("owteams.arena.challenge.decline"), RIGHT + HALF + 4, BUTTON_Y, HALF, true, () -> send(new RespondArenaChallengePacket(false)));
    }

    private void fighting(OWManuscriptCanvas canvas, SyncArenaStatePacket state) {
        header(canvas, Component.translatable("owteams.arena.fight.ongoing"), true);
        side(canvas, Component.translatable("owteams.arena.selection.you"), state.myFighters(), state.aliveMine(), LIST_Y + 6);
        canvas.teamSprite(0, 56, 16, 16, RIGHT_CENTER, 126, 1.5F);
        side(canvas, Component.literal(state.opponentName()), state.opponentFighters(), state.aliveOpponent(), 146);
        canvas.paragraph(Component.translatable("owteams.arena.fight.hint"), RIGHT + 26, 210, PAGE_W - 52, OWManuscriptCanvas.INK_FADED, true);
    }

    private void side(OWManuscriptCanvas canvas, Component name, List<OWArenaFighter> fighters, int alive, int y) {
        canvas.label(name, RIGHT + 4, y, PAGE_W - 50, OWManuscriptCanvas.INK);
        canvas.labelRight(Component.literal(alive + " / " + OWArena.MAX_FIGHTERS), RIGHT + PAGE_W - 4, y, OWManuscriptCanvas.INK_SOFT);
        for (int i = 0; i < OWArena.MAX_FIGHTERS; i++) {
            int x = RIGHT + i * SLOT_STEP;
            boolean filled = i < fighters.size();
            OWManuscriptFighters.slot(book, canvas, filled ? fighters.get(i) : null, x, y + 11, SLOT, filled, filled && canvas.over(x, y + 11, SLOT, SLOT));
        }
        canvas.bar(RIGHT + 2, y + 50, 18, alive / (float) OWArena.MAX_FIGHTERS);
    }

    private void ended(OWManuscriptCanvas canvas, SyncArenaStatePacket state) {
        OWArena.Result result = OWClientArenaState.result();
        String key = switch (result) {
            case WIN -> "win_title";
            case LOSS -> "loss_title";
            default -> "draw_title";
        };
        canvas.title(Component.translatable("owteams.arena.result." + key), RIGHT_CENTER, TOP + 3, PAGE_W,
                result == OWArena.Result.WIN ? OWManuscriptCanvas.INK_GREEN : result == OWArena.Result.LOSS ? OWManuscriptCanvas.INK_RED : OWManuscriptCanvas.INK);
        if (!state.opponentName().isEmpty()) opponent(canvas, state.opponentName());
        int prestige = OWArena.prestigeGain(state.myReputation(), state.opponentReputation());
        if (result == OWArena.Result.WIN) {
            canvas.labelCentered(Component.translatable("owteams.arena.result.gains", grouped(OWArena.reputationGain(state.myReputation(), state.opponentReputation())), prestige),
                    RIGHT_CENTER, 160, PAGE_W, OWManuscriptCanvas.INK_GREEN);
        } else if (result == OWArena.Result.LOSS) {
            canvas.labelCentered(Component.translatable("owteams.arena.result.consolation", OWArena.prestigeConsolation(prestige)), RIGHT_CENTER, 160, PAGE_W, OWManuscriptCanvas.INK_SOFT);
        }
        canvas.labelCentered(Component.translatable("owteams.arena.result.returning"), RIGHT_CENTER, 220, PAGE_W, OWManuscriptCanvas.INK_FADED);
    }

    private void lineup(OWManuscriptCanvas canvas, float seconds) {
        SyncArenaStatePacket state = OWClientArenaState.get();
        List<OWArenaFighter> mine = state.myFighters();
        boolean chief = isChief();
        header(canvas, Component.translatable("owteams.arena.selection.count", mine.size(), OWArena.MAX_FIGHTERS), false);
        for (int i = 0; i < OWArena.MAX_FIGHTERS; i++) {
            int x = LEFT + i * SLOT_STEP;
            OWArenaFighter fighter = i < mine.size() ? mine.get(i) : null;
            boolean over = fighter != null && (chief ? zone(canvas, x, LIST_Y, SLOT, SLOT, () -> pick(fighter, false)) : canvas.over(x, LIST_Y, SLOT, SLOT));
            OWManuscriptFighters.slot(book, canvas, fighter, x, LIST_Y, SLOT, fighter != null, over);
        }
        candidates(canvas, state.candidates(), chief);
        header(canvas, Component.literal(state.opponentName()), true);
        for (int i = 0; i < OWArena.MAX_FIGHTERS; i++) {
            OWManuscriptFighters.slot(book, canvas, null, RIGHT + i * SLOT_STEP, LIST_Y, SLOT, i < state.opponentFighterCount(), false);
        }
        canvas.labelCentered(Component.translatable(state.opponentReady() ? "owteams.arena.selection.opponent_ready" : "owteams.arena.selection.opponent_waiting"),
                RIGHT_CENTER, LIST_Y + SLOT + 7, PAGE_W, state.opponentReady() ? OWManuscriptCanvas.INK_GREEN : OWManuscriptCanvas.INK_SOFT);
        OWArenaFighter preview = preview(state);
        if (preview != null) {
            showcase.render(canvas, book.figures().of(preview), true, seconds);
            canvas.archetype(preview.archetype(), RIGHT + PAGE_W - 22, 106);
            canvas.labelCentered(OWManuscriptFighters.name(preview).copy().append("   ").append(Component.translatable("tooltip.lvl", preview.level())), RIGHT_CENTER, 198, PAGE_W, OWManuscriptCanvas.INK);
        }
        if (chief) button(canvas, Component.translatable(state.myReady() ? "owteams.arena.selection.cancel_ready" : "owteams.arena.selection.start"),
                RIGHT + 33, BUTTON_Y, PAGE_W - 66, state.myReady() || !mine.isEmpty(), () -> send(new ConfirmArenaFightersPacket(!OWClientArenaState.get().myReady())));
    }

    private @Nullable OWArenaFighter preview(SyncArenaStatePacket state) {
        for (OWArenaFighter fighter : state.candidates()) if (fighter.entityUuid().equals(shown)) return fighter;
        return state.candidates().isEmpty() ? null : state.candidates().getFirst();
    }

    private void candidates(OWManuscriptCanvas canvas, List<OWArenaFighter> candidates, boolean chief) {
        if (candidates.isEmpty()) {
            canvas.paragraph(Component.translatable("owteams.arena.selection.no_candidate"), LEFT + 10, 132, PAGE_W - 20, OWManuscriptCanvas.INK_SOFT, true);
            return;
        }
        int lines = (candidates.size() + COLUMNS - 1) / COLUMNS;
        for (int i = grid.first(lines) * COLUMNS; i < Math.min(candidates.size(), grid.last(lines) * COLUMNS); i++) {
            OWArenaFighter fighter = candidates.get(i);
            int x = LEFT + i % COLUMNS * STEP;
            int y = grid.rowY(i / COLUMNS);
            boolean chosen = OWClientArenaState.isSelected(fighter.entityUuid());
            boolean fits = OWClientArenaState.fitsTerrain(fighter);
            boolean allowed = chosen || fits && !OWClientArenaState.archetypeTaken(fighter.archetypeOrdinal(), fighter.entityUuid());
            boolean over = zone(canvas, x, y, CELL, CELL, () -> {
                shown = fighter.entityUuid();
                showcase.face();
                if (!chief) return;
                if (allowed) pick(fighter, !chosen);
                else book.playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6F);
            });
            OWManuscriptFighters.cell(book, canvas, fighter, x, y, CELL, over, chosen);
            if (!allowed) canvas.overlay(() -> canvas.graphics().fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, 0xB0E9DDBA));
            if (over && !fits) canvas.tooltip(Component.translatable(OWClientArenaState.terrain().unfitKey(), OWManuscriptFighters.name(fighter)));
            if (team() != null && team().isChampion(fighter.entityUuid())) canvas.overlay(() -> canvas.teamSprite(8, 0, 8, 5, x + CELL - 6, y + 5, 1.0F));
        }
        grid.bar(canvas, lines);
    }

    private void pick(OWArenaFighter fighter, boolean add) {
        send(new SelectArenaFighterPacket(fighter.entityUuid().toString(), add));
        book.playSound(SoundEvents.ITEM_PICKUP, add ? 1.4F : 0.7F);
    }

    @Override
    boolean drag(double mouseX, double mouseY, double deltaX) {
        return OWClientArenaState.phase() == OWArena.Phase.SELECTION && showcase.drag(mouseX, mouseY, deltaX);
    }
}
