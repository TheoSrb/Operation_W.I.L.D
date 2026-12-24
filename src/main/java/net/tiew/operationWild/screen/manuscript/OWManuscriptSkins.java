package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;
import net.tiew.operationWild.manuscript.OWManuscriptSpecies;
import net.tiew.operationWild.screen.entity.OWSkinScreens;
import net.tiew.operationWild.screen.entity.OWSkinsInterface;

import java.util.List;

final class OWManuscriptSkins extends OWManuscriptSpeciesChapter {

    private static final int CENTER = RIGHT + PAGE_W / 2;
    private static final int CHOICES_Y = 162;
    private static final int UNLOCK_Y = 202;
    private static final int OPAQUE = 0xFF000000;
    private static final float CELL_YAW = 35.0F;

    private final OWManuscriptShowcase showcase = new OWManuscriptShowcase(RIGHT, TOP + 14, PAGE_W, 120);
    private int choice;

    OWManuscriptSkins(OWManuscriptScreen book) {
        super(book, OWManuscriptSpecies.all().stream().filter(entry -> !skins(entry).isEmpty()).toList());
        onSelected(book.selected());
    }

    private static List<OWSkinsInterface.SkinEntry> skins(OWManuscriptSpecies entry) {
        return OWSkinScreens.catalogue(entry.type());
    }

    @Override
    protected boolean isNew(OWManuscriptSpecies entry) {
        return OWClientManuscript.isNew(OWManuscriptLedger.NEWS_SKINS + entry.id());
    }

    @Override
    protected Component header() {
        return Component.translatable("ow.manuscript.count", OWManuscriptSection.SKINS.label(),
                species.stream().mapToInt(OWManuscriptProgress::unlockedSkins).sum(),
                species.stream().mapToInt(entry -> skins(entry).size()).sum());
    }

    @Override
    protected void onSelected(OWManuscriptSpecies entry) {
        choice = 0;
        List<OWSkinsInterface.SkinEntry> skins = skins(entry);
        for (int i = 0; i < skins.size(); i++) {
            if (OWManuscriptProgress.isUnlocked(entry, skins.get(i))) choice = i;
        }
        showcase.face();
        OWClientManuscript.markSeenSkins(entry.id());
    }

    @Override
    protected void renderSheet(OWManuscriptCanvas canvas, OWManuscriptSpecies entry, float seconds) {
        List<OWSkinsInterface.SkinEntry> skins = skins(entry);
        OWSkinsInterface.SkinEntry shown = skins.get(choice);
        canvas.title(isKnown(entry) ? Component.translatable(shown.info().nameKey) : UNKNOWN, CENTER, TOP + 3, PAGE_W - 60, OWManuscriptCanvas.INK);
        showcase.render(canvas, book.figures().of(entry, 0, shown.index()), isKnown(entry), seconds);
        OWManuscriptChoices choices = choices(entry);
        for (int i = 0; i < skins.size(); i++) renderSkin(canvas, entry, skins.get(i), choices, i);
        boolean unlocked = OWManuscriptProgress.isUnlocked(entry, shown);
        Component condition = isKnown(entry) ? OWSkinsInterface.getUnlockDescription(shown.info()) : Component.translatable("ow.manuscript.tame_first");
        float width = Math.min(PAGE_W - 24, canvas.labelWidth(condition));
        int x = Math.round(CENTER - (width + 16) / 2.0F);
        if (unlocked) canvas.tick(x, UNLOCK_Y - 3);
        else canvas.lock(x, UNLOCK_Y - 5, shown.rarityRow());
        canvas.label(condition, x + 16, UNLOCK_Y, PAGE_W - 24, unlocked ? OWManuscriptCanvas.INK_GREEN : OWManuscriptCanvas.INK_SOFT);
    }

    private static OWManuscriptChoices choices(OWManuscriptSpecies entry) {
        return new OWManuscriptChoices(RIGHT, CHOICES_Y, PAGE_W, skins(entry).size());
    }

    private void renderSkin(OWManuscriptCanvas canvas, OWManuscriptSpecies entry, OWSkinsInterface.SkinEntry skin, OWManuscriptChoices choices, int index) {
        int x = choices.cellX(index);
        int y = choices.cellY();
        int size = choices.cell();
        boolean unlocked = OWManuscriptProgress.isUnlocked(entry, skin);
        boolean hovered = choices.at(canvas.mouseX, canvas.mouseY) == index;
        canvas.cell(x, y, size, size, hovered, index == choice);
        canvas.outline(x, y, size, size, OPAQUE | skin.rarityColor());
        OWManuscriptFigures.Figure figure = book.figures().of(entry, 0, skin.index());
        if (figure != null) canvas.figure(figure, x + size / 2.0F, y + size / 2.0F, size - 6, size - 6, CELL_YAW, false, unlocked);
        if (!unlocked) canvas.lock(x + size / 2 - 6, y + size / 2 - 7, skin.rarityRow());
        if (hovered && isKnown(entry)) canvas.tooltip(Component.translatable(skin.info().nameKey));
    }

    @Override
    boolean click(double mouseX, double mouseY) {
        int picked = choices(book.selected()).at(mouseX, mouseY);
        if (picked < 0) return super.click(mouseX, mouseY);
        choice = picked;
        showcase.face();
        book.clickSound();
        return true;
    }

    @Override
    boolean drag(double mouseX, double mouseY, double deltaX) {
        return showcase.drag(mouseX, mouseY, deltaX);
    }
}
