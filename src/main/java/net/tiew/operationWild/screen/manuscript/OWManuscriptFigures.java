package net.tiew.operationWild.screen.manuscript;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.bosses.PlantEmpressEntity;
import net.tiew.operationWild.manuscript.OWManuscriptCompanion;
import net.tiew.operationWild.manuscript.OWManuscriptSpecies;
import net.tiew.operationWild.screen.quests.OWPreviewFrame;
import net.tiew.operationWild.team.OWArenaFighter;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

final class OWManuscriptFigures {

    private static final int MALE = 1;
    private static final int FEMALE = 0;

    record Figure(LivingEntity entity, OWPreviewFrame frame) {
    }

    private record Key(EntityType<?> type, int variant, int skin, boolean male) {
    }

    private final Map<Key, @Nullable Figure> figures = new HashMap<>();
    private final Map<String, OWEntity> probes = new HashMap<>();

    @Nullable Figure of(OWManuscriptSpecies species, int form, int skin) {
        return figure(new Key(species.type(), species.variantOf(form), skin, species.isMale(form)));
    }

    @Nullable Figure of(OWManuscriptSpecies species, OWManuscriptCompanion.Looks looks) {
        return figure(new Key(species.type(), looks.variant(), looks.skin(), looks.male()));
    }

    @Nullable Figure of(EntityType<?> type) {
        return figure(new Key(type, 0, 0, true));
    }

    @Nullable Figure of(OWArenaFighter fighter) {
        return figure(new Key(OWManuscriptFighters.type(fighter), fighter.typeVariant(), fighter.skinIndex(), fighter.male()));
    }

    @Nullable OWEntity probe(OWManuscriptSpecies species) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level == null ? null : probes.computeIfAbsent(species.id(), id -> species.type().create(minecraft.level));
    }

    private @Nullable Figure figure(Key key) {
        return figures.computeIfAbsent(key, OWManuscriptFigures::create);
    }

    private static @Nullable Figure create(Key key) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !(key.type.create(minecraft.level) instanceof LivingEntity entity)) return null;
        if (entity instanceof OWEntity creature) {
            creature.setGender(key.male ? MALE : FEMALE);
            creature.setVariant(creature, key.variant);
            creature.changeSkinSilent(key.skin);
        }
        if (entity instanceof PlantEmpressEntity empress) empress.standForPortrait();
        return OWManuscriptCanvas.fullBodied(() -> new Figure(entity, OWPreviewFrame.measure(entity)));
    }
}
