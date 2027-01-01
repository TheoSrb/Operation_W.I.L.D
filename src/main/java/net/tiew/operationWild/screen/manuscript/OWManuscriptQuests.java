package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientStoryQuests;
import net.tiew.operationWild.client.OWClientStoryQuests.State;
import net.tiew.operationWild.client.OWClientTribeData;
import net.tiew.operationWild.client.OWQuestSynopsis;
import net.tiew.operationWild.networking.ClientTamingData;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.SyncStoryQuestsPacket;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket.Action;
import net.tiew.operationWild.quests.story.OWStoryChapter;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import org.jetbrains.annotations.Nullable;

import java.util.List;

final class OWManuscriptQuests extends OWManuscriptLeaf {

    private static final int CARD_W = 72;
    private static final int CARD_H = 94;
    private static final int CARD_X = LEFT + 14;
    private static final int POSTER_W = 136;
    private static final int POSTER_H = 178;
    private static final int POSTER_X = LEFT + (PAGE_W - POSTER_W) / 2;
    private static final int CARD_STEP_X = CARD_W + 14;
    private static final int CARD_STEP_Y = CARD_H + 4;
    private static final int STAGE_H = 16;
    private static final int STAGES_Y = 104;
    private static final int COST_Y = 186;
    private static final int REASON_Y = 199;
    private static final float LOCKED = 0.35F;
    private static final int TEXT_LINE = 8;
    private static final int TEXT_MARGIN = 6;
    private static final int TEXT_W = PAGE_W - TEXT_MARGIN * 2;

    private final OWManuscriptScroller synopsis = scroller(RIGHT, LIST_Y, PAGE_W, (COST_Y - 6 - LIST_Y) / TEXT_LINE, TEXT_LINE);
    private final OWManuscriptScroller summary = scroller(RIGHT, LIST_Y, PAGE_W, (STAGES_Y - 4 - LIST_Y) / TEXT_LINE, TEXT_LINE);
    private OWStoryQuest selected;
    private Component text;

    OWManuscriptQuests(OWManuscriptScreen book) {
        this(book, current());
    }

    OWManuscriptQuests(OWManuscriptScreen book, OWStoryQuest selected) {
        super(book);
        select(selected);
        send(Action.OPEN);
    }

    private void select(OWStoryQuest quest) {
        selected = quest;
        text = OWQuestSynopsis.of(quest);
        synopsis.reveal(0);
        summary.reveal(0);
    }

    private static OWStoryQuest current() {
        SyncStoryQuestsPacket.Active active = OWClientStoryQuests.active();
        if (active != null) return active.quest();
        for (OWStoryQuest quest : OWStoryQuest.offered()) {
            State state = OWClientStoryQuests.state(quest);
            if (state == State.AVAILABLE || state == State.UNLOCKED) return quest;
        }
        return OWStoryQuest.offered().getFirst();
    }

    private void send(Action action) {
        OWNetworkHandler.sendToServer(new StoryQuestActionPacket(action, selected));
    }

    static ResourceLocation picture(OWStoryQuest quest) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/story_quests/" + quest.getSerializedName() + ".png");
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds) {
        header(canvas, Component.translatable("key.ow.story_quests"), false);
        if (OWStoryQuest.COUNT == 1) card(canvas, selected, POSTER_X, LIST_Y - 2, POSTER_W, POSTER_H);
        else for (OWStoryQuest quest : OWStoryQuest.offered()) card(canvas, quest);
        sheet(canvas);
    }

    private void card(OWManuscriptCanvas canvas, OWStoryQuest quest) {
        card(canvas, quest, CARD_X + quest.index() % 2 * CARD_STEP_X, LIST_Y - 2 + quest.index() / 2 * CARD_STEP_Y, CARD_W, CARD_H);
    }

    private void card(OWManuscriptCanvas canvas, OWStoryQuest quest, int x, int y, int w, int h) {
        State state = OWClientStoryQuests.state(quest);
        canvas.cell(x, y, w, h, zone(canvas, x, y, w, h, () -> select(quest)), quest == selected);
        canvas.image(picture(quest), x + 4, y + 5, w - 8, h - 10, state == State.LOCKED ? LOCKED : 1.0F);
        if (state == State.LOCKED) canvas.lock(x + w / 2 - 6, y + h / 2 - 7, 0);
        if (state == State.COMPLETED) {
            canvas.button(x + w - 20, y + h - 19, 17, 15, false);
            canvas.tick(x + w - 18, y + h - 18);
        }
    }

    private void sheet(OWManuscriptCanvas canvas) {
        State state = OWClientStoryQuests.state(selected);
        SyncStoryQuestsPacket.Active active = OWClientStoryQuests.active();
        header(canvas, selected.title(), true);
        if (state == State.ACTIVE && active != null) {
            story(canvas, summary);
            stages(canvas, RIGHT, STAGES_Y, STAGE_H, active.chapter().ordinal(), true);
            ongoing(canvas, active);
        } else {
            story(canvas, synopsis);
            departure(canvas, state, active);
        }
    }

    private void story(OWManuscriptCanvas canvas, OWManuscriptScroller scroller) {
        List<FormattedCharSequence> lines = canvas.lines(text, TEXT_W);
        for (int i = scroller.first(lines.size()); i < scroller.last(lines.size()); i++) {
            canvas.line(lines.get(i), RIGHT + TEXT_MARGIN, scroller.rowY(i), OWManuscriptCanvas.INK);
        }
        scroller.bar(canvas, lines.size());
    }

    static void stages(OWManuscriptCanvas canvas, int x, int top, int step, int reached, boolean active) {
        for (OWStoryChapter chapter : OWStoryChapter.values()) {
            int y = top + chapter.ordinal() * step;
            boolean done = chapter.ordinal() < reached;
            boolean ongoing = active && chapter.ordinal() == reached;
            canvas.checkbox(x + 30, y, done, ongoing);
            canvas.label(chapter.label(), x + 48, y + 3, PAGE_W - 52,
                    done ? OWManuscriptCanvas.INK_GREEN : ongoing ? OWManuscriptCanvas.INK : OWManuscriptCanvas.INK_FADED);
        }
    }

    private void ongoing(OWManuscriptCanvas canvas, SyncStoryQuestsPacket.Active active) {
        Runnable abandon = () -> book.ask(OWManuscriptNote.confirm(Component.translatable("owquests.confirm.title", selected.title()),
                Component.translatable("owquests.confirm.text"), this::abandon));
        boolean tribe = OWClientTribeData.hasTribe();
        if (!tribe) reason(canvas, Component.translatable("owquests.message.need_tribe"));
        button(canvas, Component.translatable(active.preparing() ? "owquests.button.preparing" : "owquests.button.resume"), RIGHT, BUTTON_Y, HALF,
                tribe && !active.preparing(), this::gather);
        button(canvas, Component.translatable("owquests.button.abandon"), RIGHT + HALF + 4, BUTTON_Y, HALF, true, abandon);
    }

    private void departure(OWManuscriptCanvas canvas, State state, @Nullable SyncStoryQuestsPacket.Active active) {
        Component blocked = blocked(state, active);
        if (state == State.AVAILABLE) {
            boolean affordable = ClientTamingData.tamingXp >= selected.tamingXpCost();
            Component cost = Component.literal(Integer.toString(selected.tamingXpCost()));
            float x = RIGHT_CENTER - (canvas.labelWidth(cost) + 15.0F) / 2.0F;
            canvas.tamingIcon((int) x, COST_Y - 3);
            canvas.label(cost, x + 15, COST_Y, 60, affordable ? OWManuscriptCanvas.INK_GREEN : OWManuscriptCanvas.INK_RED);
        }
        if (blocked != null) reason(canvas, blocked);
        String key = switch (state) {
            case LOCKED -> "locked";
            case AVAILABLE -> "unlock";
            case COMPLETED -> "replay";
            default -> "start";
        };
        button(canvas, Component.translatable("owquests.button." + key), RIGHT + 33, BUTTON_Y, PAGE_W - 66, blocked == null, this::gather);
    }

    private void reason(OWManuscriptCanvas canvas, Component text) {
        canvas.paragraph(text, RIGHT + 2, REASON_Y - 3, PAGE_W - 4, OWManuscriptCanvas.INK_RED, true);
    }

    private @Nullable Component blocked(State state, @Nullable SyncStoryQuestsPacket.Active active) {
        OWStoryQuest previous = selected.previous();
        if (state == State.LOCKED && previous != null) return Component.translatable("owquests.menu.locked_hint", previous.title());
        if (active != null) return Component.translatable("owquests.menu.other_active", active.quest().title());
        if (!OWClientTribeData.hasTribe()) return Component.translatable("owquests.message.need_tribe");
        if (state == State.AVAILABLE && ClientTamingData.tamingXp < selected.tamingXpCost()) {
            return Component.translatable("owquests.message.missing_xp", selected.tamingXpCost());
        }
        return null;
    }

    private void gather() {
        book.leaf(new OWManuscriptCrew(book, selected), true);
    }

    private void abandon() {
        send(Action.ABANDON);
        book.shut();
    }

    @Override
    @Nullable OWManuscriptChapter relay() {
        return OWClientStoryQuests.isInside() ? OWManuscriptExpedition.front(book) : null;
    }

    @Override
    boolean arrow(int horizontal, int vertical) {
        OWStoryQuest next = OWStoryQuest.byIndex(selected.index() + horizontal + vertical * 2);
        if (next != null) select(next);
        return true;
    }
}
