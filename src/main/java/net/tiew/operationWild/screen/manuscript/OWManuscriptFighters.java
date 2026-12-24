package net.tiew.operationWild.screen.manuscript;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.tiew.operationWild.gui.OWEntityHud;
import net.tiew.operationWild.team.OWArenaFighter;
import org.jetbrains.annotations.Nullable;

final class OWManuscriptFighters {

    private static final float YAW = 35.0F;

    private OWManuscriptFighters() {
    }

    static EntityType<?> type(OWArenaFighter fighter) {
        return BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(fighter.entityTypeId()));
    }

    static Component name(OWArenaFighter fighter) {
        return fighter.name().isBlank() ? type(fighter).getDescription() : Component.literal(fighter.name());
    }

    static void tooltip(OWManuscriptCanvas canvas, OWArenaFighter fighter) {
        canvas.tooltip(name(fighter), Component.translatable("tooltip.lvl", fighter.level()),
                Component.translatable(fighter.archetypeKey()), Component.translatable("owteams.arena.fighter.owner", fighter.ownerName()));
    }

    static void cell(OWManuscriptScreen book, OWManuscriptCanvas canvas, OWArenaFighter fighter, int x, int y, int size, boolean hovered, boolean selected) {
        canvas.cell(x, y, size, size, hovered, selected);
        OWManuscriptFigures.Figure figure = OWEntityHud.getEntityIconData(type(fighter)) == null ? book.figures().of(fighter) : null;
        if (figure == null) canvas.head(type(fighter), x + size / 2.0F, y + size / 2.0F, size - 7, true);
        else canvas.figure(figure, x + size / 2.0F, y + size / 2.0F, size - 6, size - 6, YAW, false, true);
        if (hovered) tooltip(canvas, fighter);
    }

    static void slot(OWManuscriptScreen book, OWManuscriptCanvas canvas, @Nullable OWArenaFighter fighter, int x, int y, int size, boolean filled, boolean hovered) {
        canvas.cell(x, y, size, size, hovered, false);
        if (!filled) return;
        OWManuscriptFigures.Figure figure = fighter == null ? null : book.figures().of(fighter);
        if (figure == null) {
            canvas.question(x + size / 2.0F, y + size / 2.0F, 1.0F);
            return;
        }
        canvas.figure(figure, x + size / 2.0F, y + size / 2.0F, size - 6, size - 6, YAW, false, true);
        if (hovered) tooltip(canvas, fighter);
    }

    static void sheet(OWManuscriptCanvas canvas, OWArenaFighter fighter, float centerX, int y, float width) {
        Component species = type(fighter).getDescription();
        MutableComponent details = Component.empty();
        if (!species.getString().equals(name(fighter).getString())) details.append(species).append("   ");
        details.append(Component.translatable("tooltip.lvl", fighter.level())).append("   ").append(Component.translatable(fighter.genderKey()));
        canvas.labelCentered(details, centerX, y, width, OWManuscriptCanvas.INK_SOFT);
        canvas.labelCentered(Component.translatable("owteams.arena.fighter.owner", fighter.ownerName()), centerX, y + 11, width, OWManuscriptCanvas.INK_SOFT);
    }
}
