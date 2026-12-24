package net.tiew.operationWild.screen.manuscript;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.manuscript.OWManuscriptPage;
import net.tiew.operationWild.manuscript.OWManuscriptSpecies;

import java.util.List;

final class OWManuscriptBestiary extends OWManuscriptSpeciesChapter {

    private static final int CENTER = RIGHT + PAGE_W / 2;
    private static final int CHOICES_Y = 154;
    private static final int BADGES_Y = TOP + 20;
    private static final int BADGES_INSET = 11;
    private static final int BADGE_STEP = 14;
    private static final int HABITAT_Y = 193;
    private static final int BUTTON_Y = 212;
    private static final int BUTTON_W = 124;
    private static final int BUTTON_H = 18;
    private static final int TOOLTIP_HABITATS = 12;
    private static final float CELL_YAW = 35.0F;

    private final OWManuscriptShowcase showcase = new OWManuscriptShowcase(RIGHT, TOP + 14, PAGE_W, 114);
    private int variant;

    OWManuscriptBestiary(OWManuscriptScreen book) {
        super(book, OWManuscriptSpecies.all());
        onSelected(book.selected());
    }

    @Override
    protected boolean isNew(OWManuscriptSpecies entry) {
        return OWClientManuscript.isNew(net.tiew.operationWild.manuscript.OWManuscriptLedger.NEWS_SPECIES + entry.id());
    }

    @Override
    protected Component header() {
        return Component.translatable("ow.manuscript.count", OWManuscriptSection.BESTIARY.label(),
                species.stream().filter(OWManuscriptSpeciesChapter::isKnown).count(), species.size());
    }

    @Override
    protected void onSelected(OWManuscriptSpecies entry) {
        OWManuscriptPage page = OWClientManuscript.page(entry.id());
        variant = page.variants() == 0 ? 0 : Integer.numberOfTrailingZeros(page.variants());
        showcase.face();
        OWClientManuscript.markSeenSpecies(entry.id());
    }

    @Override
    protected void renderSheet(OWManuscriptCanvas canvas, OWManuscriptSpecies entry, float seconds) {
        OWManuscriptPage page = OWClientManuscript.page(entry.id());
        canvas.title(name(entry), CENTER, TOP + 3, PAGE_W - 60, OWManuscriptCanvas.INK);
        showcase.render(canvas, book.figures().of(entry, variant, 0), page.knowsVariant(variant), seconds);
        OWManuscriptChoices choices = choices(entry);
        for (int i = 0; i < entry.variants().size(); i++) renderVariant(canvas, entry, page, choices, i);
        renderBadges(canvas, entry);
        renderHabitat(canvas, entry, HABITAT_Y);
        boolean hovered = canvas.over(CENTER - BUTTON_W / 2.0, BUTTON_Y, BUTTON_W, BUTTON_H);
        canvas.button(CENTER - BUTTON_W / 2, BUTTON_Y, BUTTON_W, BUTTON_H, hovered);
        OWManuscriptSection.TAMING.icon().draw(canvas, CENTER - BUTTON_W / 2.0F + 11, BUTTON_Y + BUTTON_H / 2.0F, 12.0F);
        canvas.labelCentered(OWManuscriptSection.TAMING.label(), CENTER + 6, BUTTON_Y + 6, BUTTON_W - 28, OWManuscriptCanvas.INK);
    }

    private static OWManuscriptChoices choices(OWManuscriptSpecies entry) {
        return new OWManuscriptChoices(RIGHT, CHOICES_Y, PAGE_W, entry.variants().size());
    }

    private void renderVariant(OWManuscriptCanvas canvas, OWManuscriptSpecies entry, OWManuscriptPage page, OWManuscriptChoices choices, int index) {
        int x = choices.cellX(index);
        int y = choices.cellY();
        int size = choices.cell();
        boolean known = page.knowsVariant(index);
        boolean hovered = choices.at(canvas.mouseX, canvas.mouseY) == index;
        canvas.cell(x, y, size, size, hovered, index == variant);
        OWManuscriptFigures.Figure figure = book.figures().of(entry, index, 0);
        if (figure != null) canvas.figure(figure, x + size / 2.0F, y + size / 2.0F, size - 5, size - 5, CELL_YAW, false, known);
        if (!known) canvas.question(x + size / 2.0F, y + size / 2.0F, 1.0F);
        if (hovered && known) canvas.tooltip(entry.variantName(index));
    }

    private void renderBadges(OWManuscriptCanvas canvas, OWManuscriptSpecies entry) {
        OWEntity probe = book.figures().probe(entry);
        if (probe == null) return;
        List<OWManuscriptBadge> badges = OWManuscriptBadge.of(probe);
        int x = RIGHT + PAGE_W - BADGES_INSET - badges.size() * BADGE_STEP;
        canvas.overlay(() -> {
            for (int i = 0; i < badges.size(); i++) badges.get(i).drawing().draw(canvas, x + i * BADGE_STEP, BADGES_Y);
        });
        for (int i = 0; i < badges.size(); i++) {
            if (canvas.over(x + i * BADGE_STEP, BADGES_Y, OWManuscriptBadge.SIZE, OWManuscriptBadge.SIZE)) canvas.tooltip(badges.get(i).label());
        }
    }

    static void renderHabitat(OWManuscriptCanvas canvas, OWManuscriptSpecies entry, int y) {
        List<ResourceLocation> biomes = OWClientManuscript.habitats(entry.id());
        if (biomes.isEmpty()) return;
        Component text = biomeName(biomes.getFirst());
        if (biomes.size() > 1) text = Component.empty().append(text).append(" +" + (biomes.size() - 1));
        float width = Math.min(PAGE_W - 30, canvas.labelWidth(text));
        float x = CENTER - (width + 13) / 2.0F;
        canvas.item(new ItemStack(Items.GRASS_BLOCK), x, y - 2, 0.65F);
        canvas.label(text, x + 13, y + 1, PAGE_W - 30, OWManuscriptCanvas.INK_GREEN);
        if (canvas.over(x, y - 3, width + 13, 14)) {
            List<Component> lines = new java.util.ArrayList<>();
            biomes.stream().limit(TOOLTIP_HABITATS).forEach(biome -> lines.add(biomeName(biome)));
            if (biomes.size() > TOOLTIP_HABITATS) {
                lines.add(Component.literal("+" + (biomes.size() - TOOLTIP_HABITATS)).withStyle(ChatFormatting.GRAY));
            }
            canvas.tooltip(lines);
        }
    }

    private static Component biomeName(ResourceLocation biome) {
        return Component.translatable(Util.makeDescriptionId("biome", biome));
    }

    @Override
    boolean click(double mouseX, double mouseY) {
        int choice = choices(book.selected()).at(mouseX, mouseY);
        if (choice >= 0) {
            variant = choice;
            showcase.face();
            book.clickSound();
            return true;
        }
        if (inside(mouseX, mouseY, CENTER - BUTTON_W / 2, BUTTON_Y, BUTTON_W, BUTTON_H)) {
            book.open(OWManuscriptSection.TAMING);
            return true;
        }
        return super.click(mouseX, mouseY);
    }

    @Override
    boolean drag(double mouseX, double mouseY, double deltaX) {
        return showcase.drag(mouseX, mouseY, deltaX);
    }
}
