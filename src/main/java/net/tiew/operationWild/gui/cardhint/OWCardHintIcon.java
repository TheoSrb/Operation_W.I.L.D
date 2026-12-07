package net.tiew.operationWild.gui.cardhint;

import net.minecraft.client.gui.GuiGraphics;

import java.util.HashMap;
import java.util.Map;

public final class OWCardHintIcon {

    public static final OWCardHintIcon WATER_DROP = OWCardHintIcon.of(new String[]{
            "...#...",
            "..#o#..",
            "..#o#..",
            ".#oho#.",
            "#oohoo#",
            "#ooooo#",
            "#oooob#",
            ".#obb#.",
            "..###.."
    }, '#', 0xFF0C1C33, 'o', 0xFF3F8CF0, 'h', 0xFFD6ECFF, 'b', 0xFF2357A8);

    public static final OWCardHintIcon MOSS_TUFT = OWCardHintIcon.of(new String[]{
            "....###.",
            "...#ggl#",
            "..#gglg#",
            ".#gglgg#",
            ".#glggd#",
            "#lggdd#.",
            "#gddd#..",
            ".###....",
            "#......."
    }, '#', 0xFF14200C, 'g', 0xFF5E8C2E, 'l', 0xFFB4E06A, 'd', 0xFF3A5A1C);

    private final String[] rows;
    private final Map<Character, Integer> palette;
    private final int width;

    private OWCardHintIcon(String[] rows, Map<Character, Integer> palette) {
        this.rows = rows;
        this.palette = palette;
        int w = 0;
        for (String row : rows) w = Math.max(w, row.length());
        this.width = w;
    }

    public static OWCardHintIcon of(String[] rows, Object... charThenColor) {
        if (charThenColor.length % 2 != 0) throw new IllegalArgumentException("palette must be char/color pairs");
        Map<Character, Integer> palette = new HashMap<>();
        for (int i = 0; i < charThenColor.length; i += 2) {
            palette.put((Character) charThenColor[i], (Integer) charThenColor[i + 1]);
        }
        return new OWCardHintIcon(rows.clone(), palette);
    }

    public int width() {
        return width;
    }

    public int height() {
        return rows.length;
    }

    void draw(GuiGraphics g, int x, int y, float alpha) {
        int a = Math.round(Math.max(0f, Math.min(1f, alpha)) * 255f);
        if (a <= 0) return;
        for (int row = 0; row < rows.length; row++) {
            String line = rows[row];
            for (int col = 0; col < line.length(); col++) {
                Integer color = palette.get(line.charAt(col));
                if (color == null) continue;
                int argb = ((((color >>> 24) * a) / 255) << 24) | (color & 0xFFFFFF);
                g.fill(x + col, y + row, x + col + 1, y + row + 1, argb);
            }
        }
    }
}
