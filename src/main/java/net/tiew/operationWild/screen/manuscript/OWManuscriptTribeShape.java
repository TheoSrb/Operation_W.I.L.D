package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.tiew.operationWild.client.OWClientBannerUnlocks;
import net.tiew.operationWild.client.OWClientTribeData;
import net.tiew.operationWild.networking.ClientCoinData;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.BuyBannerShapePacket;
import net.tiew.operationWild.team.OWTeamBannerShape;
import org.jetbrains.annotations.Nullable;

final class OWManuscriptTribeShape extends OWManuscriptLeaf {

    private static final int COLUMNS = 4;
    private static final int CELL_W = 44;
    private static final int CELL_H = 78;
    private static final int GAP = 3;
    private static final float THUMBNAIL = 0.7F;

    private final OWManuscriptDraft draft;

    OWManuscriptTribeShape(OWManuscriptScreen book, OWManuscriptDraft draft) {
        super(book);
        this.draft = draft;
    }

    @Override
    @Nullable OWManuscriptChapter relay() {
        return OWClientTribeData.hasTribe() ? OWManuscriptTribe.front(book) : null;
    }

    @Override
    boolean back() {
        book.leaf(OWManuscriptTribe.front(book), false);
        return true;
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds) {
        header(canvas, Component.translatable("owteams.banner.select.title"), false);
        canvas.banner(draft.look(), LEFT_CENTER, LIST_Y + 4, 1.5F);
        canvas.labelCentered(draft.shape.getLabel(), LEFT_CENTER, 191, PAGE_W, OWManuscriptCanvas.INK);
        canvas.labelCentered(Component.translatable("owteams.banner.select.warning"), LEFT_CENTER, 202, PAGE_W, OWManuscriptCanvas.INK_RED);
        button(canvas, Component.translatable("gui.back"), LEFT + HALF / 2 + 2, BUTTON_Y, HALF, true, this::back);
        for (OWTeamBannerShape shape : OWTeamBannerShape.values()) {
            int index = shape.ordinal();
            int x = RIGHT + index % COLUMNS * (CELL_W + GAP);
            int y = LIST_Y + index / COLUMNS * (CELL_H + GAP);
            boolean unlocked = OWClientBannerUnlocks.isUnlocked(shape);
            boolean over = zone(canvas, x, y, CELL_W, CELL_H, () -> draft.shape = shape);
            canvas.cell(x, y, CELL_W, CELL_H, over, shape == draft.shape);
            canvas.banner(draft.look(draft.pattern, shape), x + CELL_W / 2.0F, y + 6, THUMBNAIL);
            if (!unlocked) canvas.lock(x + CELL_W / 2 - 6, y + CELL_H / 2 - 7, 0);
            if (over) canvas.tooltip(shape.getLabel());
        }
        boolean unlocked = OWClientBannerUnlocks.isUnlocked(draft.shape);
        if (unlocked) canvas.coins(ClientCoinData.wildCoins, RIGHT_CENTER, 202, OWManuscriptCanvas.INK_SOFT);
        else canvas.price(draft.shape.getPrice(), RIGHT_CENTER, 202);
        OWTeamBannerShape chosen = draft.shape;
        button(canvas, Component.translatable(unlocked ? "owteams.banner.select.next" : "owteams.banner.buy.confirm"), RIGHT + 33, BUTTON_Y, PAGE_W - 66,
                unlocked || canvas.affords(chosen.getPrice()), () -> {
                    if (unlocked) book.leaf(new OWManuscriptTribeDesign(book, draft), true);
                    else book.ask(OWManuscriptNote.purchase(Component.translatable("owteams.banner.buy.question", chosen.getLabel()), chosen.getPrice(),
                            () -> OWNetworkHandler.sendToServer(new BuyBannerShapePacket(chosen.getId()))));
                });
    }
}
