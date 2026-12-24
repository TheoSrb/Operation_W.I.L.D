package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

record OWManuscriptNote(Component title, @Nullable Component body, int price, Component accept, Runnable action) {

    private static final int W = 190;
    private static final int X = OWManuscriptVolume.SPINE - W / 2;
    private static final int CENTER = X + W / 2;
    private static final int MARGIN = 12;
    private static final int BUTTON_W = 78;
    private static final int BUTTON_H = 18;
    private static final int MIDDLE = 126;
    private static final int SHADE = 0x783C2410;
    private static final int PAPER = 0xFFF1E8C9;
    private static final int EDGE = 0xFFB89A66;
    private static final Component REFUSE = Component.translatable("owteams.confirm.no");

    static OWManuscriptNote confirm(Component title, @Nullable Component body, Runnable action) {
        return new OWManuscriptNote(title, body, 0, Component.translatable("owteams.confirm.yes"), action);
    }

    static OWManuscriptNote purchase(Component title, int price, Runnable action) {
        return new OWManuscriptNote(title, null, price, Component.translatable("owteams.banner.buy.confirm"), action);
    }

    private int height(OWManuscriptCanvas canvas) {
        int text = body == null ? 0 : canvas.paragraphHeight(body, W - MARGIN * 2) + 6;
        return MARGIN * 2 + 14 + text + (price > 0 ? 16 : 0) + BUTTON_H + 4;
    }

    private int top(OWManuscriptCanvas canvas) {
        return MIDDLE - height(canvas) / 2;
    }

    private int buttonsY(OWManuscriptCanvas canvas) {
        return top(canvas) + height(canvas) - MARGIN - BUTTON_H + 2;
    }

    void render(OWManuscriptCanvas canvas) {
        canvas.overlay(() -> {
            int y = top(canvas);
            int h = height(canvas);
            canvas.graphics().fill(OWManuscriptVolume.SPINE - OWManuscriptVolume.PAGE_W, OWManuscriptVolume.PAGE_TOP,
                    OWManuscriptVolume.SPINE + OWManuscriptVolume.PAGE_W, OWManuscriptVolume.PAGE_TOP + OWManuscriptVolume.PAGE_H, SHADE);
            canvas.graphics().fill(X, y, X + W, y + h, EDGE);
            canvas.graphics().fill(X + 1, y + 1, X + W - 1, y + h - 1, PAPER);
            canvas.frame(X + 3, y + 3, W - 6, h - 6);
            int line = y + MARGIN;
            canvas.title(title, CENTER, line, W - MARGIN * 2, OWManuscriptCanvas.INK);
            line += 14;
            if (body != null) line += canvas.paragraph(body, X + MARGIN, line, W - MARGIN * 2, OWManuscriptCanvas.INK_SOFT, true) + 6;
            if (price > 0) canvas.price(price, CENTER, line + 1);
            int buttons = buttonsY(canvas);
            canvas.press(accept, CENTER - BUTTON_W - 2, buttons, BUTTON_W, BUTTON_H, canvas.affords(price), over(canvas, true));
            canvas.press(REFUSE, CENTER + 2, buttons, BUTTON_W, BUTTON_H, true, over(canvas, false));
        });
    }

    boolean over(OWManuscriptCanvas canvas, boolean accepting) {
        return canvas.over(accepting ? CENTER - BUTTON_W - 2 : CENTER + 2, buttonsY(canvas), BUTTON_W, BUTTON_H);
    }
}
