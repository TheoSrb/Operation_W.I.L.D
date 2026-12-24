package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.OWClientStoryQuests;
import net.tiew.operationWild.client.OWClientStoryQuests.State;
import net.tiew.operationWild.client.OWClientTribeData;
import net.tiew.operationWild.networking.ClientTamingData;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.SyncStoryQuestsPacket;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket.Action;
import net.tiew.operationWild.quests.story.OWStoryChapter;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import org.jetbrains.annotations.Nullable;

final class OWManuscriptQuests extends OWManuscriptLeaf {

    private static final int CARD_W = 72;
    private static final int CARD_H = 94;
    private static final int CARD_X = LEFT + 14;
    private static final int CARD_STEP_X = CARD_W + 14;
    private static final int CARD_STEP_Y = CARD_H + 4;
    private static final int STAGE_H = 16;
    private static final int STAGES_Y = 104;
    private static final int COST_Y = 186;
    private static final int REASON_Y = 199;
    private static final int UPPER_BUTTON_Y = BUTTON_Y - BUTTON_H - 4;
    private static final float LOCKED = 0.35F;

    private OWStoryQuest selected;

    OWManuscriptQuests(OWManuscriptScreen book) {
        this(book, current());
    }

    OWManuscriptQuests(OWManuscriptScreen book, OWStoryQuest selected) {
        super(book);
        this.selected = selected;
        send(Action.OPEN);
    }

    private static OWStoryQuest current() {
        SyncStoryQuestsPacket.Active active = OWClientStoryQuests.active();
        if (active != null) return active.quest();
        for (OWStoryQuest quest : OWStoryQuest.values()) {
            State state = OWClientStoryQuests.state(quest);
            if (state == State.AVAILABLE || state == State.UNLOCKED) return quest;
        }
        return OWStoryQuest.values()[0];
    }

    private void send(Action action) {
        OWNetworkHandler.sendToServer(new StoryQuestActionPacket(action, selected));
    }

    private static ResourceLocation picture(OWStoryQuest quest) {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/story_quests/" + quest.getSerializedName() + ".png");
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds) {
        header(canvas, Component.translatable("key.ow.story_quests"), false);
        for (OWStoryQuest quest : OWStoryQuest.values()) card(canvas, quest);
        sheet(canvas);
    }

    private void card(OWManuscriptCanvas canvas, OWStoryQuest quest) {
        int x = CARD_X + quest.ordinal() % 2 * CARD_STEP_X;
        int y = LIST_Y - 2 + quest.ordinal() / 2 * CARD_STEP_Y;
        State state = OWClientStoryQuests.state(quest);
        canvas.cell(x, y, CARD_W, CARD_H, zone(canvas, x, y, CARD_W, CARD_H, () -> selected = quest), quest == selected);
        canvas.image(picture(quest), x + 4, y + 5, CARD_W - 8, CARD_H - 10, state == State.LOCKED ? LOCKED : 1.0F);
        if (state == State.LOCKED) canvas.lock(x + CARD_W / 2 - 6, y + CARD_H / 2 - 7, 0);
        if (state == State.COMPLETED) {
            canvas.button(x + CARD_W - 20, y + CARD_H - 19, 17, 15, false);
            canvas.tick(x + CARD_W - 18, y + CARD_H - 18);
        }
    }

    private void sheet(OWManuscriptCanvas canvas) {
        State state = OWClientStoryQuests.state(selected);
        SyncStoryQuestsPacket.Active active = OWClientStoryQuests.active();
        header(canvas, selected.title(), true);
        canvas.paragraph(selected.description(), RIGHT + 4, LIST_Y, PAGE_W - 8, OWManuscriptCanvas.INK_SOFT, true);
        int reached = state == State.COMPLETED ? OWStoryChapter.COUNT : state == State.ACTIVE && active != null ? active.chapter().ordinal() : 0;
        for (OWStoryChapter chapter : OWStoryChapter.values()) {
            int y = STAGES_Y + chapter.ordinal() * STAGE_H;
            boolean done = chapter.ordinal() < reached;
            boolean ongoing = state == State.ACTIVE && chapter.ordinal() == reached;
            canvas.checkbox(RIGHT + 30, y, done, ongoing);
            canvas.label(chapter.label(), RIGHT + 48, y + 3, PAGE_W - 52,
                    done ? OWManuscriptCanvas.INK_GREEN : ongoing ? OWManuscriptCanvas.INK : OWManuscriptCanvas.INK_FADED);
        }
        if (state == State.ACTIVE && active != null) ongoing(canvas, active);
        else departure(canvas, state, active);
    }

    private void ongoing(OWManuscriptCanvas canvas, SyncStoryQuestsPacket.Active active) {
        Runnable abandon = () -> book.ask(OWManuscriptNote.confirm(Component.translatable("owquests.confirm.title", selected.title()),
                Component.translatable("owquests.confirm.text"), () -> leaveWith(Action.ABANDON)));
        if (active.inside()) {
            button(canvas, Component.translatable("owquests.button.checkpoint"), RIGHT, UPPER_BUTTON_Y, HALF, true, () -> leaveWith(Action.CHECKPOINT));
            button(canvas, Component.translatable("owquests.button.leave"), RIGHT + HALF + 4, UPPER_BUTTON_Y, HALF, true, () -> leaveWith(Action.LEAVE));
            button(canvas, Component.translatable("owquests.button.abandon"), RIGHT + HALF / 2 + 2, BUTTON_Y, HALF, true, abandon);
            return;
        }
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

    private void leaveWith(Action action) {
        send(action);
        book.shut();
    }

    @Override
    boolean arrow(int horizontal, int vertical) {
        OWStoryQuest next = OWStoryQuest.byIndex(selected.ordinal() + horizontal + vertical * 2);
        if (next != null) selected = next;
        return true;
    }
}
