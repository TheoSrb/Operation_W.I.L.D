package net.tiew.operationWild.screen.manuscript;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.tiew.operationWild.client.OWClientTribeList;
import net.tiew.operationWild.networking.packets.to_server.CreateTribePacket;
import net.tiew.operationWild.team.OWBannerLook;
import net.tiew.operationWild.team.OWTeamBannerShape;
import net.tiew.operationWild.team.OWTeamMosaicPattern;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

final class OWManuscriptDraft {

    enum Brush {
        ROUND, SQUARE, DIAMOND;

        boolean covers(int dx, int dy, int radius) {
            return switch (this) {
                case ROUND -> dx * dx + dy * dy <= radius * radius;
                case SQUARE -> true;
                case DIAMOND -> Math.abs(dx) + Math.abs(dy) <= radius;
            };
        }
    }

    static final int W = OWTeamBannerShape.BASE_W;
    static final int H = OWTeamBannerShape.BASE_H;
    static final int NAME_LENGTH = 15;
    static final int MAX_BRUSH = 8;
    static final int TINTS = 3;
    private static final int[] GRIDS = {1, 2, 4, 8, 16};
    private static final int MAX_UNDO = 30;
    private static final int NO_POINT = Integer.MIN_VALUE;

    final int[] tints = {OWBannerLook.DEFAULT.primary(), OWBannerLook.DEFAULT.secondary(), OWBannerLook.DEFAULT.tertiary()};
    final float[][] tones = new float[TINTS][];
    OWTeamBannerShape shape = OWTeamBannerShape.CLASSIC;
    OWTeamMosaicPattern pattern = OWTeamMosaicPattern.GRADIENT_DOWN;
    Brush brush = Brush.ROUND;
    String name;
    boolean tertiary;
    boolean mirrorX;
    boolean mirrorY;
    int tint;
    int brushSize = 3;
    private int grid;
    private byte[] pixels = new byte[W * H];
    private final Deque<byte[]> history = new ArrayDeque<>();
    private int lastX = NO_POINT;
    private int lastY = NO_POINT;

    OWManuscriptDraft() {
        for (int i = 0; i < TINTS; i++) tones[i] = toTone(tints[i]);
        name = defaultName();
    }

    private static String defaultName() {
        Minecraft minecraft = Minecraft.getInstance();
        String owner = minecraft.player == null ? "" : minecraft.player.getName().getString();
        return cut(Component.translatable("owteams.creation.default_name", owner).getString());
    }

    private static String cut(String text) {
        return text.length() > NAME_LENGTH ? text.substring(0, NAME_LENGTH) : text;
    }

    boolean nameTaken() {
        String chosen = name.isBlank() ? defaultName() : name.trim();
        for (OWClientTribeList.Entry entry : OWClientTribeList.get()) {
            if (chosen.equalsIgnoreCase(entry.name())) return true;
        }
        return false;
    }

    boolean painting() {
        return pattern == OWTeamMosaicPattern.CUSTOM_PAINT;
    }

    OWBannerLook look() {
        return look(pattern, shape);
    }

    OWBannerLook look(OWTeamMosaicPattern pattern, OWTeamBannerShape shape) {
        return new OWBannerLook(tints[0], tints[1], tints[2], tertiary, pattern.getId(), shape.getId(), pixels);
    }

    CreateTribePacket packet() {
        return new CreateTribePacket(name.trim(), tints[0], tints[1], pattern.getId(), shape.getId(),
                painting() ? OWTeamMosaicPattern.packPixels3(pixels) : new byte[0], tints[2], tertiary);
    }

    void chooseTint(int index) {
        if (index == 2 && tertiary && tint == 2) {
            tertiary = false;
            tint = 0;
            return;
        }
        if (index == 2) tertiary = true;
        tint = index;
    }

    void hue(double value) {
        tones[tint][0] = (float) Mth.clamp(value, 0.0D, 0.999D);
        tints[tint] = toColor(tones[tint]);
    }

    void shade(double saturation, double brightness) {
        tones[tint][1] = (float) Mth.clamp(saturation, 0.0D, 1.0D);
        tones[tint][2] = (float) Mth.clamp(brightness, 0.0D, 1.0D);
        tints[tint] = toColor(tones[tint]);
    }

    void hex(String text) {
        String digits = text.startsWith("#") ? text.substring(1) : text;
        if (digits.length() != 6) return;
        int color = Integer.parseInt(digits, 16);
        if (color == tints[tint]) return;
        tints[tint] = color;
        tones[tint] = toTone(color);
    }

    static int toColor(float[] tone) {
        return Mth.hsvToRgb(tone[0], tone[1], tone[2]) & 0xFFFFFF;
    }

    private static float[] toTone(int color) {
        return java.awt.Color.RGBtoHSB(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, null);
    }

    int gridSize() {
        return GRIDS[grid];
    }

    void nextGrid() {
        grid = (grid + 1) % GRIDS.length;
    }

    boolean canUndo() {
        return !history.isEmpty();
    }

    void undo() {
        if (!history.isEmpty()) pixels = history.pop();
    }

    void remember() {
        if (history.size() >= MAX_UNDO) history.pollLast();
        history.push(pixels.clone());
    }

    void clear() {
        remember();
        Arrays.fill(pixels, (byte) 0);
    }

    void lift() {
        lastX = NO_POINT;
        lastY = NO_POINT;
    }

    void paint(int x, int y) {
        int size = gridSize();
        int cellX = Math.floorDiv(x, size);
        int cellY = Math.floorDiv(y, size);
        int fromX = lastX == NO_POINT ? cellX : Math.floorDiv(lastX, size);
        int fromY = lastY == NO_POINT ? cellY : Math.floorDiv(lastY, size);
        int steps = Math.max(1, Math.max(Math.abs(cellX - fromX), Math.abs(cellY - fromY)));
        for (int i = 0; i <= steps; i++) {
            float along = i / (float) steps;
            int px = Math.round(Mth.lerp(along, fromX, cellX)) * size + size / 2;
            int py = Math.round(Mth.lerp(along, fromY, cellY)) * size + size / 2;
            stamp(px, py);
            if (mirrorX) stamp(W - 1 - px, py);
            if (mirrorY) stamp(px, H - 1 - py);
            if (mirrorX && mirrorY) stamp(W - 1 - px, H - 1 - py);
        }
        lastX = x;
        lastY = y;
    }

    private void stamp(int centerX, int centerY) {
        int size = gridSize();
        for (int dy = -brushSize; dy <= brushSize; dy++) {
            for (int dx = -brushSize; dx <= brushSize; dx++) {
                if (brush.covers(dx, dy, brushSize)) fill(centerX + dx * size, centerY + dy * size, size);
            }
        }
    }

    private void fill(int x, int y, int size) {
        int left = Math.floorDiv(x, size) * size;
        int top = Math.floorDiv(y, size) * size;
        for (int py = Math.max(0, top); py < Math.min(H, top + size); py++) {
            for (int px = Math.max(0, left); px < Math.min(W, left + size); px++) pixels[py * W + px] = (byte) tint;
        }
    }
}
