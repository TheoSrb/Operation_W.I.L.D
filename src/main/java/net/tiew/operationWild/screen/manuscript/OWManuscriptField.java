package net.tiew.operationWild.screen.manuscript;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

final class OWManuscriptField {

    private static final int SELECTION = 0xFFB9CF9A;
    private static final int BLINK_MS = 500;

    private final EditBox box;
    private final int x;
    private final int y;
    private final int w;
    private final int h;

    OWManuscriptField(int x, int y, int w, int h, int maxLength, String value) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.box = new EditBox(Minecraft.getInstance().font, 0, 0, w, h, Component.empty());
        this.box.setMaxLength(maxLength);
        this.box.setValue(value);
    }

    EditBox box() {
        return box;
    }

    String value() {
        return box.getValue();
    }

    boolean focused() {
        return box.isFocused();
    }

    void render(OWManuscriptCanvas canvas, boolean valid) {
        canvas.cell(x, y, w, h, canvas.over(x, y, w, h), focused());
        if (!valid) canvas.outline(x, y, w, h, OWManuscriptCanvas.INK_RED);
        Font font = Minecraft.getInstance().font;
        GuiGraphics graphics = canvas.graphics();
        String value = box.getValue();
        int textY = y + (h - 7) / 2;
        int left = x + 5;
        int cursor = box.getCursorPosition();
        String marked = box.getHighlighted();
        if (focused() && !marked.isEmpty()) {
            int start = value.startsWith(marked, cursor) ? cursor : cursor - marked.length();
            int from = left + font.width(value.substring(0, start));
            graphics.fill(from, textY - 1, from + font.width(marked), textY + 8, SELECTION);
        }
        graphics.drawString(font, value, left, textY, OWManuscriptCanvas.INK, false);
        if (focused() && System.currentTimeMillis() / BLINK_MS % 2 == 0) {
            int at = left + font.width(value.substring(0, cursor));
            graphics.fill(at, textY - 1, at + 1, textY + 8, OWManuscriptCanvas.INK);
        }
    }

    boolean click(double mouseX, double mouseY) {
        boolean over = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        box.setFocused(over);
        if (over) box.moveCursorTo(Minecraft.getInstance().font.plainSubstrByWidth(value(), (int) mouseX - x - 4).length(), false);
        return over;
    }

    boolean key(int key, int scanCode, int modifiers) {
        return focused() && box.keyPressed(key, scanCode, modifiers);
    }

    boolean typed(char character, int modifiers) {
        return focused() && box.charTyped(character, modifiers);
    }
}
