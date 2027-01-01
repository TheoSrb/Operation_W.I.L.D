package net.tiew.operationWild.screen.manuscript;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.client.OWClientStoryQuests;
import net.tiew.operationWild.core.OWSaddleRecipes;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.manuscript.OWManuscriptBiomes;
import net.tiew.operationWild.manuscript.OWManuscriptBosses;
import net.tiew.operationWild.manuscript.OWManuscriptVehicles;
import net.tiew.operationWild.manuscript.OWManuscriptCompanion;
import net.tiew.operationWild.manuscript.OWManuscriptPage;
import net.tiew.operationWild.manuscript.OWManuscriptSpecies;
import net.tiew.operationWild.quests.CosmeticsQuestsRegistry;
import net.tiew.operationWild.quests.story.OWStoryQuest;
import net.tiew.operationWild.screen.entity.OWSkinScreens;
import net.tiew.operationWild.screen.entity.OWSkinsInterface;
import org.jetbrains.annotations.Nullable;

import java.util.List;

record OWManuscriptProgress(String key, OWManuscriptIcon icon, @Nullable OWManuscriptSection section, int done, int total) {

    float fraction() {
        return total == 0 ? 0.0F : Math.min(1.0F, done / (float) total);
    }

    Component label() {
        return Component.translatable("ow.manuscript.progress." + key);
    }

    static float overall(List<OWManuscriptProgress> entries) {
        float sum = 0.0F;
        for (OWManuscriptProgress entry : entries) sum += entry.fraction();
        return entries.isEmpty() ? 0.0F : sum / entries.size();
    }

    static List<OWManuscriptProgress> all() {
        int species = 0;
        int variants = 0;
        int variantTotal = 0;
        int skins = 0;
        int skinTotal = 0;
        for (OWManuscriptSpecies entry : OWManuscriptSpecies.all()) {
            if (OWClientManuscript.isKnown(entry.id())) species++;
            variants += OWClientManuscript.page(entry.id()).variantCount();
            variantTotal += entry.variants().size();
            skins += unlockedSkins(entry);
            skinTotal += OWSkinScreens.catalogue(entry.type()).size();
        }
        int quests = 0;
        for (OWStoryQuest quest : OWStoryQuest.offered()) {
            if (OWClientStoryQuests.isCompleted(quest)) quests++;
        }
        int bosses = (int) OWManuscriptBosses.playable().stream()
                .filter(type -> OWClientManuscript.isBossDefeated(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath())).count();
        return List.of(
                new OWManuscriptProgress("species", OWManuscriptSection.BESTIARY.icon(), OWManuscriptSection.BESTIARY, species, OWManuscriptSpecies.all().size()),
                new OWManuscriptProgress("variants", OWManuscriptIcon.item(() -> Items.PURPLE_DYE), OWManuscriptSection.BESTIARY, variants, variantTotal),
                new OWManuscriptProgress("skins", OWManuscriptSection.SKINS.icon(), OWManuscriptSection.SKINS, skins, skinTotal),
                new OWManuscriptProgress("saddles", OWManuscriptIcon.item(OWItems.TIGER_SADDLE), null, Integer.bitCount(OWClientManuscript.saddles()), OWSaddleRecipes.size()),
                new OWManuscriptProgress("vehicles", OWManuscriptSection.VEHICLES.icon(), OWManuscriptSection.VEHICLES, OWManuscriptVehiclePage.found(), OWManuscriptVehicles.types().size()),
                new OWManuscriptProgress("biomes", OWManuscriptSection.BIOMES.icon(), OWManuscriptSection.BIOMES, OWManuscriptBiomePage.found(), OWManuscriptBiomes.all().size()),
                new OWManuscriptProgress("quests", OWManuscriptSection.QUESTS.icon(), OWManuscriptSection.QUESTS, quests, OWStoryQuest.COUNT),
                new OWManuscriptProgress("bosses", OWManuscriptSection.BOSSES.icon(), OWManuscriptSection.BOSSES, bosses, OWManuscriptBosses.playable().size()));
    }

    static int unlockedSkins(OWManuscriptSpecies species) {
        int count = 0;
        for (OWSkinsInterface.SkinEntry skin : OWSkinScreens.catalogue(species.type())) {
            if (isUnlocked(species, skin)) count++;
        }
        return count;
    }

    static boolean isUnlocked(OWManuscriptSpecies species, OWSkinsInterface.SkinEntry skin) {
        OWManuscriptPage page = OWClientManuscript.page(species.id());
        if (page.tamed() == 0) return false;
        if (page.knowsSkin(skin.index())) return true;
        return switch (skin.info().unlockType) {
            case FREE -> true;
            case LEVEL -> page.level() >= skin.info().unlockValue;
            case PRESTIGE -> false;
            case QUEST -> OWClientManuscript.companions().stream()
                    .filter(companion -> companion.species().equals(species.id()))
                    .map(OWManuscriptCompanion::uuid)
                    .anyMatch(uuid -> CosmeticsQuestsRegistry.isCompleted(skin.info().questId, uuid));
        };
    }
}
