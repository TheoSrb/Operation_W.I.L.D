package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.client.OWClientStoryQuests;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.SyncStoryQuestsPacket;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket;
import net.tiew.operationWild.networking.packets.to_server.StoryQuestActionPacket.Action;
import org.jetbrains.annotations.Nullable;

final class OWManuscriptExpedition extends OWManuscriptLeaf {

    private static final int PICTURE_W = 72;
    private static final int PICTURE_H = 94;
    private static final int OBJECTIVE_Y = LIST_Y + PICTURE_H + 7;
    private static final int STAGES_Y = 160;
    private static final int STAGE_H = 15;
    private static final int CHOICE_H = 42;
    private static final int CHOICE_STEP = CHOICE_H + 6;
    private static final int ICON_X = 20;
    private static final int TEXT_X = 38;
    private static final int TEXT_W = PAGE_W - TEXT_X - 8;
    private static final int LINE_H = 10;

    private SyncStoryQuestsPacket.Active active;

    OWManuscriptExpedition(OWManuscriptScreen book, SyncStoryQuestsPacket.Active active) {
        super(book);
        this.active = active;
    }

    static OWManuscriptChapter front(OWManuscriptScreen book) {
        return OWClientStoryQuests.isInside() ? new OWManuscriptExpedition(book, OWClientStoryQuests.active()) : new OWManuscriptQuests(book);
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds) {
        if (OWClientStoryQuests.isInside()) active = OWClientStoryQuests.active();
        progress(canvas);
        header(canvas, Component.translatable("owquests.pause.title"), true);
        choice(canvas, 0, Items.COMPASS, "continue", false, book::shut);
        choice(canvas, 1, Items.CAMPFIRE, "checkpoint", true, () -> leaveWith(Action.CHECKPOINT));
        choice(canvas, 2, Items.RED_BED, "leave", true, () -> leaveWith(Action.LEAVE));
        choice(canvas, 3, Items.BARRIER, "abandon", true, () -> book.ask(OWManuscriptNote.confirm(
                Component.translatable("owquests.confirm.title", active.quest().title()),
                Component.translatable("owquests.confirm.text"), () -> leaveWith(Action.ABANDON))));
    }

    private void progress(OWManuscriptCanvas canvas) {
        header(canvas, active.quest().title(), false);
        int x = Math.round(LEFT_CENTER) - PICTURE_W / 2;
        canvas.cell(x, LIST_Y, PICTURE_W, PICTURE_H, false, false);
        canvas.image(OWManuscriptQuests.picture(active.quest()), x + 4, LIST_Y + 5, PICTURE_W - 8, PICTURE_H - 10, 1.0F);
        active.objective().ifPresent(objective -> canvas.paragraph(objective, LEFT + 6, OBJECTIVE_Y, PAGE_W - 12, OWManuscriptCanvas.INK, true));
        OWManuscriptQuests.stages(canvas, LEFT, STAGES_Y, STAGE_H, active.chapter().ordinal(), true);
    }

    private void choice(OWManuscriptCanvas canvas, int row, Item icon, String key, boolean explained, Runnable action) {
        int y = LIST_Y + row * CHOICE_STEP;
        canvas.button(RIGHT, y, PAGE_W, CHOICE_H, zone(canvas, RIGHT, y, PAGE_W, CHOICE_H, action));
        canvas.itemCentered(new ItemStack(icon), RIGHT + ICON_X, y + CHOICE_H / 2.0F, 16.0F);
        Component hint = Component.translatable("owquests.pause." + key + "_hint");
        int hintH = explained ? canvas.paragraphHeight(hint, TEXT_W) : 0;
        int top = y + (CHOICE_H - LINE_H - hintH) / 2 + 1;
        canvas.label(Component.translatable("owquests.pause." + key), RIGHT + TEXT_X, top + 1, TEXT_W, OWManuscriptCanvas.INK);
        if (explained) canvas.paragraph(hint, RIGHT + TEXT_X, top + LINE_H + 1, TEXT_W, OWManuscriptCanvas.INK_SOFT, false);
    }

    private void leaveWith(Action action) {
        OWNetworkHandler.sendToServer(new StoryQuestActionPacket(action, active.quest()));
        book.shut();
    }

    @Override
    @Nullable OWManuscriptChapter relay() {
        return OWClientStoryQuests.isInside() ? null : new OWManuscriptQuests(book);
    }
}
