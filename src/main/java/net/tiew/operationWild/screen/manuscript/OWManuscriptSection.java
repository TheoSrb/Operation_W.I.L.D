package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.client.OWClientManuscript;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public enum OWManuscriptSection {
    HOME(OWManuscriptIcon.EMBLEM, null, OWManuscriptHome::new),
    BESTIARY(OWManuscriptIcon.HEAD, OWManuscriptLedger.NEWS_SPECIES, OWManuscriptBestiary::new),
    TAMING(OWManuscriptIcon.item(OWItems.TRANQUILIZER_ARROW), null, OWManuscriptTaming::new),
    SKINS(OWManuscriptIcon.HANGER, OWManuscriptLedger.NEWS_SKINS, OWManuscriptSkins::new),
    COMPANIONS(OWManuscriptIcon.item(() -> Items.NAME_TAG), null, OWManuscriptCompanions::new),
    VEHICLES(OWManuscriptIcon.item(OWItems.SEABUG), OWManuscriptLedger.NEWS_VEHICLE, OWManuscriptVehiclePage::new),
    BIOMES(OWManuscriptIcon.item(() -> Items.GRASS_BLOCK), OWManuscriptLedger.NEWS_BIOME, OWManuscriptBiomePage::new),
    BOSSES(OWManuscriptIcon.item(OWItems.PREDATOR_TOOTH), OWManuscriptLedger.NEWS_BOSS, OWManuscriptBossPage::new),
    NOTES(OWManuscriptIcon.item(OWItems.ADVENTURER_NOTE), OWManuscriptLedger.NEWS_NOTE, OWManuscriptNotesPage::new),
    TRIBE(OWManuscriptIcon.BANNER, OWManuscriptLedger.NEWS_TRIBE, OWManuscriptTribe::front),
    QUESTS(OWManuscriptIcon.item(() -> Items.MAP), OWManuscriptLedger.NEWS_QUEST, OWManuscriptExpedition::front),
    SETTINGS(OWManuscriptIcon.GEAR, null, null);

    private final OWManuscriptIcon icon;
    private final @Nullable String news;
    private final @Nullable Function<OWManuscriptScreen, OWManuscriptChapter> chapter;

    OWManuscriptSection(OWManuscriptIcon icon, @Nullable String news,
                        @Nullable Function<OWManuscriptScreen, OWManuscriptChapter> chapter) {
        this.icon = icon;
        this.news = news;
        this.chapter = chapter;
    }

    OWManuscriptIcon icon() {
        return icon;
    }

    public Component label() {
        return Component.translatable("ow.manuscript.section." + name().toLowerCase(java.util.Locale.ROOT));
    }

    public boolean hasNews() {
        return news != null && OWClientManuscript.hasNews(news);
    }

    @Nullable OWManuscriptChapter open(OWManuscriptScreen book) {
        return chapter == null ? null : chapter.apply(book);
    }
}
