package net.tiew.operationWild.screen.manuscript;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.client.OWClientTribeData;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.team.OWTeamMosaicPattern;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

final class OWManuscriptTribeDesign extends OWManuscriptLeaf {

    private enum Grip { NONE, CANVAS, HUE, SHADE, SIZE }

    private static final int OPAQUE = 0xFF000000;
    private static final int SCALE = 2;
    private static final int BANNER_W = OWManuscriptDraft.W * SCALE;
    private static final int BANNER_H = OWManuscriptDraft.H * SCALE;
    private static final int BANNER_X = (int) LEFT_CENTER - BANNER_W / 2;
    private static final int BANNER_Y = BOTTOM - BANNER_H;
    private static final int TOOL = 18;
    private static final int TOOL_STEP = 21;
    private static final int TOOL_X = LEFT + 8;
    private static final int SIZE_X = LEFT + PAGE_W - 24;
    private static final int SIZE_H = 80;
    private static final int TINT_W = 60;
    private static final int TINT_STEP = 63;
    private static final int HUE_Y = TOP + 22;
    private static final int HUE_H = 10;
    private static final int SHADE_Y = HUE_Y + HUE_H + 4;
    private static final int SHADE_H = 60;
    private static final int HEX_Y = SHADE_Y + SHADE_H + 4;
    private static final int PATTERN_Y = HEX_Y + 19;
    private static final int PATTERN_W = 28;
    private static final int PATTERN_H = 35;
    private static final int PATTERN_COLUMNS = 6;
    private static final float PATTERN_SCALE = 0.33F;
    private static final int SHADE_STEP = 2;
    private static final OWManuscriptIcon BRUSH = OWManuscriptIcon.item(() -> Items.BRUSH);

    private final OWManuscriptDraft draft;
    private final List<OWTeamMosaicPattern> patterns = Arrays.stream(OWTeamMosaicPattern.values()).filter(pattern -> !pattern.isUnlockable()).toList();
    private final OWManuscriptField name;
    private final OWManuscriptField hex;
    private Grip grip = Grip.NONE;

    OWManuscriptTribeDesign(OWManuscriptScreen book, OWManuscriptDraft draft) {
        super(book);
        this.draft = draft;
        this.name = new OWManuscriptField(LEFT, TOP, PAGE_W, 16, OWManuscriptDraft.NAME_LENGTH, draft.name);
        this.name.box().setResponder(text -> draft.name = text);
        this.hex = new OWManuscriptField(RIGHT, HEX_Y, 60, 15, 7, hexText());
        this.hex.box().setFilter(text -> text.matches("#?[0-9a-fA-F]{0,6}"));
        this.hex.box().setResponder(draft::hex);
    }

    private String hexText() {
        return String.format(Locale.ROOT, "#%06X", draft.tints[draft.tint]);
    }

    @Override
    @Nullable OWManuscriptChapter relay() {
        return OWClientTribeData.hasTribe() ? OWManuscriptTribe.front(book) : null;
    }

    @Override
    boolean back() {
        book.leaf(new OWManuscriptTribeShape(book, draft), false);
        return true;
    }

    @Override
    void draw(OWManuscriptCanvas canvas, float seconds) {
        boolean taken = draft.nameTaken();
        name.render(canvas, !taken);
        if (taken) canvas.labelCentered(Component.translatable("owteams.creation.name_taken_hint"), LEFT_CENTER, TOP + 18, PAGE_W, OWManuscriptCanvas.INK_RED);
        canvas.banner(draft.look(), LEFT_CENTER, BANNER_Y, SCALE);
        if (draft.painting()) paintTools(canvas);
        tints(canvas);
        patterns(canvas);
        button(canvas, Component.translatable("gui.back"), RIGHT, BUTTON_Y, HALF, true, this::back);
        button(canvas, Component.translatable("owteams.creation.confirm"), RIGHT + HALF + 4, BUTTON_Y, HALF, !taken, () -> OWNetworkHandler.sendToServer(draft.packet()));
    }

    private void tints(OWManuscriptCanvas canvas) {
        GuiGraphics graphics = canvas.graphics();
        String[] labels = {"primary", "secondary", "tertiary"};
        for (int i = 0; i < OWManuscriptDraft.TINTS; i++) {
            int index = i;
            int x = RIGHT + i * TINT_STEP;
            boolean enabled = i < 2 || draft.tertiary;
            canvas.cell(x, TOP, TINT_W, 17, zone(canvas, x, TOP, TINT_W, 17, () -> draft.chooseTint(index)), enabled && draft.tint == i);
            graphics.fill(x + 4, TOP + 4, x + 13, TOP + 13, OWManuscriptCanvas.INK);
            graphics.fill(x + 5, TOP + 5, x + 12, TOP + 12, enabled ? OPAQUE | draft.tints[i] : 0xFFDACAA2);
            canvas.label(Component.translatable("owteams.creation." + labels[i]), x + 17, TOP + 6, TINT_W - 20, enabled ? OWManuscriptCanvas.INK : OWManuscriptCanvas.INK_FADED);
        }
        float[] tone = draft.tones[draft.tint];
        canvas.outline(RIGHT, HUE_Y, PAGE_W, HUE_H, OWManuscriptCanvas.INK);
        canvas.outline(RIGHT, SHADE_Y, PAGE_W, SHADE_H, OWManuscriptCanvas.INK);
        for (int x = 1; x < PAGE_W - 1; x += SHADE_STEP) {
            float along = x / (float) PAGE_W;
            int right = RIGHT + Math.min(PAGE_W - 1, x + SHADE_STEP);
            graphics.fill(RIGHT + x, HUE_Y + 1, right, HUE_Y + HUE_H - 1, OPAQUE | OWManuscriptDraft.toColor(new float[]{along, 1.0F, 1.0F}));
            graphics.fillGradient(RIGHT + x, SHADE_Y + 1, right, SHADE_Y + SHADE_H - 1, OPAQUE | OWManuscriptDraft.toColor(new float[]{tone[0], along, 1.0F}), OPAQUE);
        }
        int hue = RIGHT + 1 + Math.round(tone[0] * (PAGE_W - 3));
        graphics.fill(hue - 1, HUE_Y - 1, hue + 2, HUE_Y + HUE_H + 1, OWManuscriptCanvas.INK);
        graphics.fill(hue, HUE_Y, hue + 1, HUE_Y + HUE_H, -1);
        int x = RIGHT + 1 + Math.round(tone[1] * (PAGE_W - 3));
        int y = SHADE_Y + 1 + Math.round((1.0F - tone[2]) * (SHADE_H - 3));
        graphics.fill(x - 2, y - 2, x + 3, y + 3, OWManuscriptCanvas.INK);
        graphics.fill(x - 1, y - 1, x + 2, y + 2, -1);
        if (!hex.focused() && !hexText().equalsIgnoreCase(hex.value())) hex.box().setValue(hexText());
        hex.render(canvas, true);
    }

    private void patterns(OWManuscriptCanvas canvas) {
        for (int i = 0; i < patterns.size(); i++) {
            OWTeamMosaicPattern pattern = patterns.get(i);
            int x = RIGHT + i % PATTERN_COLUMNS * (PATTERN_W + 3) + 1;
            int y = PATTERN_Y + i / PATTERN_COLUMNS * (PATTERN_H + 2);
            boolean over = zone(canvas, x, y, PATTERN_W, PATTERN_H, () -> draft.pattern = pattern);
            canvas.cell(x, y, PATTERN_W, PATTERN_H, over, pattern == draft.pattern);
            canvas.banner(draft.look(pattern, draft.shape), x + PATTERN_W / 2.0F, y + 2, PATTERN_SCALE);
            if (pattern == OWTeamMosaicPattern.CUSTOM_PAINT) BRUSH.draw(canvas, x + PATTERN_W / 2.0F, y + 16, 14.0F);
            if (over) canvas.tooltip(Component.translatable(pattern.getDisplayName()));
        }
    }

    private void paintTools(OWManuscriptCanvas canvas) {
        int y = BANNER_Y + 6;
        for (OWManuscriptDraft.Brush brush : OWManuscriptDraft.Brush.values()) {
            boolean over = tool(canvas, y, draft.brush == brush, true, Component.translatable("owteams.paint.brush." + brush.name().toLowerCase(Locale.ROOT)), () -> draft.brush = brush);
            for (int dy = -4; dy <= 4; dy++) {
                for (int dx = -4; dx <= 4; dx++) if (brush.covers(dx, dy, 4)) dot(canvas, TOOL_X + 9 + dx, y + 9 + dy);
            }
            y += TOOL_STEP;
        }
        tool(canvas, y, draft.mirrorX, true, Component.translatable("ow.manuscript.paint.mirror_x"), () -> draft.mirrorX = !draft.mirrorX);
        arrows(canvas, TOOL_X + 9, y + 9, true);
        y += TOOL_STEP;
        tool(canvas, y, draft.mirrorY, true, Component.translatable("ow.manuscript.paint.mirror_y"), () -> draft.mirrorY = !draft.mirrorY);
        arrows(canvas, TOOL_X + 9, y + 9, false);
        y += TOOL_STEP;
        tool(canvas, y, draft.gridSize() > 1, true, Component.translatable("ow.manuscript.paint.grid", draft.gridSize()), draft::nextGrid);
        for (int i = 0; i < 3; i++) {
            canvas.graphics().fill(TOOL_X + 5 + i * 4, y + 5, TOOL_X + 6 + i * 4, y + 14, OWManuscriptCanvas.INK);
            canvas.graphics().fill(TOOL_X + 5, y + 5 + i * 4, TOOL_X + 14, y + 6 + i * 4, OWManuscriptCanvas.INK);
        }
        y += TOOL_STEP;
        tool(canvas, y, false, draft.canUndo(), Component.translatable("ow.manuscript.paint.undo"), draft::undo);
        returning(canvas, TOOL_X + 4, y + 5, draft.canUndo() ? OWManuscriptCanvas.INK : OWManuscriptCanvas.INK_FADED);
        y += TOOL_STEP;
        tool(canvas, y, false, true, Component.translatable("owteams.paint.clear"), draft::clear);
        canvas.cross(TOOL_X + 5, y + 6);
        sizes(canvas);
        guides(canvas);
    }

    private boolean tool(OWManuscriptCanvas canvas, int y, boolean on, boolean active, Component label, Runnable action) {
        boolean over = active && zone(canvas, TOOL_X, y, TOOL, TOOL, action);
        canvas.cell(TOOL_X, y, TOOL, TOOL, over, on);
        if (over) canvas.tooltip(label);
        return over;
    }

    private static void dot(OWManuscriptCanvas canvas, int x, int y) {
        canvas.graphics().fill(x, y, x + 1, y + 1, OWManuscriptCanvas.INK);
    }

    private static void arrows(OWManuscriptCanvas canvas, int x, int y, boolean horizontal) {
        for (int i = -5; i <= 5; i++) {
            int spread = Math.abs(i) >= 3 ? 5 - Math.abs(i) : 0;
            if (Math.abs(i) < 2) continue;
            for (int s = -spread; s <= spread; s++) dot(canvas, horizontal ? x + i : x + s, horizontal ? y + s : y + i);
        }
        for (int i = -5; i <= 5; i += 2) dot(canvas, horizontal ? x : x + i, horizontal ? y + i : y);
    }

    private static void returning(OWManuscriptCanvas canvas, int x, int y, int color) {
        GuiGraphics graphics = canvas.graphics();
        graphics.fill(x + 1, y + 2, x + 9, y + 3, color);
        graphics.fill(x + 9, y + 3, x + 10, y + 7, color);
        graphics.fill(x + 3, y + 7, x + 9, y + 8, color);
        graphics.fill(x + 2, y + 1, x + 3, y + 4, color);
        graphics.fill(x + 3, y, x + 4, y + 5, color);
    }

    private void sizes(OWManuscriptCanvas canvas) {
        int y = BANNER_Y + 6;
        canvas.cell(SIZE_X, y, TOOL, SIZE_H, canvas.over(SIZE_X, y, TOOL, SIZE_H), false);
        int step = SIZE_H / OWManuscriptDraft.MAX_BRUSH;
        for (int i = 0; i < OWManuscriptDraft.MAX_BRUSH; i++) {
            int size = OWManuscriptDraft.MAX_BRUSH - i;
            int half = 1 + size * 6 / OWManuscriptDraft.MAX_BRUSH;
            canvas.graphics().fill(SIZE_X + 9 - half, y + i * step + 3, SIZE_X + 9 + half, y + i * step + 7,
                    size <= draft.brushSize ? OWManuscriptCanvas.INK_GREEN : 0xFFDACAA2);
        }
        if (canvas.over(SIZE_X, y, TOOL, SIZE_H)) canvas.tooltip(Component.translatable("owteams.paint.brush_size", draft.brushSize));
    }

    private void guides(OWManuscriptCanvas canvas) {
        GuiGraphics graphics = canvas.graphics();
        int grid = draft.gridSize();
        if (grid > 1) {
            for (int x = 0; x <= OWManuscriptDraft.W; x += grid) graphics.fill(BANNER_X + x * SCALE, BANNER_Y, BANNER_X + x * SCALE + 1, BANNER_Y + BANNER_H, 0x30FFFFFF);
            for (int y = 0; y <= OWManuscriptDraft.H; y += grid) graphics.fill(BANNER_X, BANNER_Y + y * SCALE, BANNER_X + BANNER_W, BANNER_Y + y * SCALE + 1, 0x30FFFFFF);
        }
        int middleX = BANNER_X + BANNER_W / 2;
        int middleY = BANNER_Y + BANNER_H / 2;
        if (draft.mirrorX) for (int y = 0; y < BANNER_H; y += 6) graphics.fill(middleX, BANNER_Y + y, middleX + 1, BANNER_Y + y + 3, 0xD0FFFFFF);
        if (draft.mirrorY) for (int x = 0; x < BANNER_W; x += 6) graphics.fill(BANNER_X + x, middleY, BANNER_X + x + 3, middleY + 1, 0xD0FFFFFF);
        if (!canvas.over(BANNER_X, BANNER_Y, BANNER_W, BANNER_H)) return;
        int size = grid * SCALE;
        int left = BANNER_X + Mth.floor((canvas.mouseX - BANNER_X) / size) * size;
        int top = BANNER_Y + Mth.floor((canvas.mouseY - BANNER_Y) / size) * size;
        int radius = draft.brushSize;
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                if (!draft.brush.covers(dx, dy, radius)) continue;
                boolean edge = Math.abs(dx) == radius || Math.abs(dy) == radius || !draft.brush.covers(dx + 1, dy, radius) || !draft.brush.covers(dx - 1, dy, radius)
                        || !draft.brush.covers(dx, dy + 1, radius) || !draft.brush.covers(dx, dy - 1, radius);
                int x = left + dx * size;
                int y = top + dy * size;
                if (edge && inside(x, y, BANNER_X, BANNER_Y, BANNER_W, BANNER_H)) graphics.fill(x, y, x + size, y + size, 0x90FFFFFF);
            }
        }
    }

    private void apply(double mouseX, double mouseY) {
        switch (grip) {
            case CANVAS -> draft.paint(Mth.floor((mouseX - BANNER_X) / SCALE), Mth.floor((mouseY - BANNER_Y) / SCALE));
            case HUE -> draft.hue((mouseX - RIGHT) / PAGE_W);
            case SHADE -> draft.shade((mouseX - RIGHT) / PAGE_W, 1.0D - (mouseY - SHADE_Y) / SHADE_H);
            case SIZE -> draft.brushSize = Mth.clamp(OWManuscriptDraft.MAX_BRUSH - Mth.floor((mouseY - BANNER_Y - 6) * OWManuscriptDraft.MAX_BRUSH / SIZE_H), 1, OWManuscriptDraft.MAX_BRUSH);
            default -> {
            }
        }
    }

    @Override
    boolean click(double mouseX, double mouseY) {
        boolean typing = name.click(mouseX, mouseY) | hex.click(mouseX, mouseY);
        if (typing) return true;
        grip = Grip.NONE;
        if (inside(mouseX, mouseY, RIGHT, HUE_Y, PAGE_W, HUE_H)) grip = Grip.HUE;
        else if (inside(mouseX, mouseY, RIGHT, SHADE_Y, PAGE_W, SHADE_H)) grip = Grip.SHADE;
        else if (draft.painting() && inside(mouseX, mouseY, SIZE_X, BANNER_Y + 6, TOOL, SIZE_H)) grip = Grip.SIZE;
        else if (draft.painting() && inside(mouseX, mouseY, BANNER_X, BANNER_Y, BANNER_W, BANNER_H)) {
            grip = Grip.CANVAS;
            draft.remember();
            draft.lift();
        }
        if (grip == Grip.NONE) return super.click(mouseX, mouseY);
        apply(mouseX, mouseY);
        return true;
    }

    @Override
    boolean drag(double mouseX, double mouseY, double deltaX) {
        apply(mouseX, mouseY);
        return grip != Grip.NONE;
    }

    @Override
    boolean release() {
        grip = Grip.NONE;
        draft.lift();
        return false;
    }

    @Override
    boolean scroll(double mouseX, double mouseY, int direction) {
        if (!draft.painting()) return false;
        draft.brushSize = Mth.clamp(draft.brushSize - direction, 1, OWManuscriptDraft.MAX_BRUSH);
        return true;
    }

    @Override
    boolean key(int key, int scanCode, int modifiers) {
        if (name.key(key, scanCode, modifiers) || hex.key(key, scanCode, modifiers)) return true;
        String letter = GLFW.glfwGetKeyName(key, scanCode);
        if (typing() || !Screen.hasControlDown() || !"z".equalsIgnoreCase(letter)) return false;
        draft.undo();
        return true;
    }

    @Override
    boolean typed(char character, int modifiers) {
        return name.typed(character, modifiers) || hex.typed(character, modifiers);
    }

    @Override
    boolean typing() {
        return name.focused() || hex.focused();
    }
}
