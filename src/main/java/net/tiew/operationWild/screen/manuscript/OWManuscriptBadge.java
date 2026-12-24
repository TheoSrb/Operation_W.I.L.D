package net.tiew.operationWild.screen.manuscript;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.screen.entity.OWInventoryScreen;

import java.util.List;
import java.util.Locale;

record OWManuscriptBadge(Drawing drawing, Component label) {

    static final int SIZE = 12;

    private static final int EDGE = 0xFF373737;
    private static final int GLYPH = 0xFFF6EEDA;
    private static final int GREEN = 0x5DA548;
    private static final int YELLOW = 0xD9A43A;
    private static final int RED = 0xC8473A;
    private static final float FOOD_SCALE = 0.875F;
    private static final float FOOD_MARGIN = 1.0F;
    private static final float PAIR_SCALE = 0.625F;
    private static final float PAIR_SHIFT = 3.0F;
    private static final float LIGHTER = 1.3F;
    private static final float DARKER = 0.55F;

    private static final String[] SMILE = {"........", ".##..##.", ".##..##.", "........", "#......#", ".#....#.", "..####..", "........"};
    private static final String[] CALM = {"........", ".##..##.", ".##..##.", "........", "........", ".######.", "........", "........"};
    private static final String[] ANGRY = {"#......#", "##....##", ".##..##.", ".##..##.", "........", "..####..", ".#....#.", "........"};

    @FunctionalInterface
    interface Drawing {
        void draw(OWManuscriptCanvas canvas, int x, int y);
    }

    static List<OWManuscriptBadge> of(OWEntity creature) {
        OWEntityConfig.Category category = creature.getCategory();
        OWEntityConfig.Archetypes archetype = creature.getArchetype();
        OWEntityConfig.Diet diet = creature.getDiet();
        OWEntityConfig.Temperament temperament = creature.getTemperament();
        return List.of(
                new OWManuscriptBadge(plate(category.color(), OWInventoryScreen.CATEGORY_GLYPHS[category.ordinal()]), Component.translatable(category.translationKey())),
                new OWManuscriptBadge((canvas, x, y) -> canvas.archetype(archetype, x, y), label("owteams.arena.archetype.", archetype)),
                new OWManuscriptBadge(switch (diet) {
                    case VEGETARIAN -> food(Items.WHEAT);
                    case CARNIVOROUS -> food(Items.BEEF);
                    case OMNIVOROUS -> food(Items.BEEF, Items.APPLE);
                }, label("ow.manuscript.diet.", diet)),
                new OWManuscriptBadge(switch (temperament) {
                    case PASSIVE -> plate(GREEN, SMILE);
                    case NEUTRAL -> plate(YELLOW, CALM);
                    case AGGRESSIVE -> plate(RED, ANGRY);
                }, label("ow.manuscript.temperament.", temperament)));
    }

    private static Component label(String prefix, Enum<?> value) {
        return Component.translatable(prefix + value.name().toLowerCase(Locale.ROOT));
    }

    private static Drawing food(Item only) {
        return (canvas, x, y) -> canvas.item(new ItemStack(only), x - FOOD_MARGIN, y - FOOD_MARGIN, FOOD_SCALE);
    }

    private static Drawing food(Item behind, Item front) {
        return (canvas, x, y) -> {
            canvas.item(new ItemStack(behind), x - FOOD_MARGIN, y - FOOD_MARGIN, PAIR_SCALE);
            canvas.overlay(() -> canvas.item(new ItemStack(front), x + PAIR_SHIFT, y + PAIR_SHIFT, PAIR_SCALE));
        };
    }

    private static Drawing plate(int color, String[] glyph) {
        return (canvas, x, y) -> {
            GuiGraphics graphics = canvas.graphics();
            graphics.fill(x + 1, y, x + 11, y + 12, EDGE);
            graphics.fill(x, y + 1, x + 12, y + 11, EDGE);
            graphics.fill(x + 1, y + 1, x + 11, y + 11, shade(color, 1.0F));
            graphics.fill(x + 1, y + 1, x + 11, y + 2, shade(color, LIGHTER));
            graphics.fill(x + 1, y + 10, x + 11, y + 11, shade(color, DARKER));
            for (int row = 0; row < glyph.length; row++) {
                for (int column = 0; column < glyph[row].length(); column++) {
                    if (glyph[row].charAt(column) == '#') graphics.fill(x + 2 + column, y + 2 + row, x + 3 + column, y + 3 + row, GLYPH);
                }
            }
        };
    }

    private static int shade(int color, float factor) {
        int red = Math.min(255, Math.round((color >> 16 & 255) * factor));
        int green = Math.min(255, Math.round((color >> 8 & 255) * factor));
        int blue = Math.min(255, Math.round((color & 255) * factor));
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }
}
