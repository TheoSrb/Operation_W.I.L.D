package net.tiew.operationWild.note.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.note.OWNote;
import net.tiew.operationWild.screen.manuscript.OWManuscriptCanvas;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class OWNoteScreen extends Screen {

    private static final ResourceLocation PAPER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/note.png");
    private static final int PAPER_W = 152;
    private static final int PAPER_H = 192;
    private static final int TEXT_X = 19;
    private static final int TEXT_Y = 16;
    private static final int TEXT_W = 114;
    private static final int TEXT_BOTTOM = 174;
    private static final int LINE = 9;
    private static final int BYLINE_GAP = 2;
    private static final int RULE_GAP = 4;
    private static final int BAR_X = 136;
    private static final int BAR_W = 5;
    private static final int BAR_REACH = 3;
    private static final int MIN_THUMB = 12;
    private static final int BAR_EDGE = 0xFFC7AC82;
    private static final int BAR_FILL = 0xFFE2D1A6;
    private static final int THUMB_EDGE = 0xFF7A5236;
    private static final int THUMB_FILL = 0xFFD1A565;
    private static final int WHEEL_LINES = 2;
    private static final int DONE_W = 120;
    private static final int DONE_GAP = 4;

    private final OWNote note;
    private List<FormattedCharSequence> heading = List.of();
    private List<FormattedCharSequence> byline = List.of();
    private List<FormattedCharSequence> body = List.of();
    private int bodyY;
    private int rows;
    private int offset;
    private boolean grabbed;
    private double grip;

    public OWNoteScreen(OWNote note) {
        super(note.heading());
        this.note = note;
    }

    private int left() {
        return (width - PAPER_W) / 2;
    }

    private int top() {
        return Math.max(2, (height - PAPER_H - DONE_GAP - Button.DEFAULT_HEIGHT) / 2);
    }

    @Override
    protected void init() {
        heading = font.split(note.heading(), TEXT_W);
        byline = font.split(note.byline(), TEXT_W);
        body = font.split(note.body(), TEXT_W);
        bodyY = TEXT_Y + (heading.size() + byline.size()) * LINE + BYLINE_GAP + RULE_GAP * 2;
        rows = Math.max(1, (TEXT_BOTTOM - bodyY) / LINE);
        scrollTo(offset);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds((width - DONE_W) / 2, top() + PAPER_H + DONE_GAP, DONE_W, Button.DEFAULT_HEIGHT).build());
    }

    private int hiddenLines() {
        return Math.max(0, body.size() - rows);
    }

    private void scrollTo(int line) {
        offset = Mth.clamp(line, 0, hiddenLines());
    }

    private int track() {
        return rows * LINE;
    }

    private int thumb() {
        return Math.max(MIN_THUMB, track() * rows / body.size());
    }

    private int thumbY() {
        return top() + bodyY + (track() - thumb()) * offset / hiddenLines();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(graphics);
        graphics.blit(PAPER, left(), top(), 0, 0, PAPER_W, PAPER_H);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int y = centered(graphics, heading, top() + TEXT_Y, OWManuscriptCanvas.INK);
        centered(graphics, byline, y + BYLINE_GAP, OWManuscriptCanvas.INK_SOFT);
        int x = left() + TEXT_X;
        int start = top() + bodyY;
        graphics.fill(x, start - RULE_GAP, x + TEXT_W, start - RULE_GAP + 1, BAR_EDGE);
        for (int i = offset; i < Math.min(body.size(), offset + rows); i++) {
            graphics.drawString(font, body.get(i), x, start + (i - offset) * LINE, OWManuscriptCanvas.INK, false);
        }
        if (hiddenLines() == 0) return;
        bar(graphics, start, track(), BAR_EDGE, BAR_FILL);
        bar(graphics, thumbY(), thumb(), THUMB_EDGE, THUMB_FILL);
    }

    private int centered(GuiGraphics graphics, List<FormattedCharSequence> lines, int y, int color) {
        for (FormattedCharSequence line : lines) {
            graphics.drawString(font, line, left() + TEXT_X + (TEXT_W - font.width(line)) / 2, y, color, false);
            y += LINE;
        }
        return y;
    }

    private void bar(GuiGraphics graphics, int y, int h, int edge, int fill) {
        int x = left() + BAR_X;
        graphics.fill(x, y, x + BAR_W, y + h, edge);
        graphics.fill(x + 1, y + 1, x + BAR_W - 1, y + h - 1, fill);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = left() + BAR_X;
        int y = top() + bodyY;
        boolean onBar = hiddenLines() > 0 && mouseX >= x - BAR_REACH && mouseX < x + BAR_W + BAR_REACH && mouseY >= y && mouseY < y + track();
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT || !onBar) return super.mouseClicked(mouseX, mouseY, button);
        double along = mouseY - thumbY();
        grip = along >= 0 && along < thumb() ? along : thumb() / 2.0D;
        grabbed = true;
        pull(mouseY);
        return true;
    }

    private void pull(double mouseY) {
        double travel = mouseY - grip - top() - bodyY;
        scrollTo((int) Math.round(travel * hiddenLines() / Math.max(1, track() - thumb())));
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (!grabbed) return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        if (hiddenLines() > 0) pull(mouseY);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        grabbed = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        scrollTo(offset - (int) Math.signum(deltaY) * WHEEL_LINES);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        switch (key) {
            case GLFW.GLFW_KEY_UP -> scrollTo(offset - 1);
            case GLFW.GLFW_KEY_DOWN -> scrollTo(offset + 1);
            case GLFW.GLFW_KEY_PAGE_UP -> scrollTo(offset - rows);
            case GLFW.GLFW_KEY_PAGE_DOWN -> scrollTo(offset + rows);
            default -> {
                if (!minecraft.options.keyInventory.matches(key, scanCode)) return super.keyPressed(key, scanCode, modifiers);
                onClose();
            }
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
