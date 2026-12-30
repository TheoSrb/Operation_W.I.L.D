package net.tiew.operationWild.client;

import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.manuscript.OWFoundNote;
import net.tiew.operationWild.manuscript.OWManuscriptCompanion;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;
import net.tiew.operationWild.manuscript.OWManuscriptPage;
import net.tiew.operationWild.manuscript.OWManuscriptSpecies;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.SyncManuscriptPacket;
import net.tiew.operationWild.networking.packets.to_server.ManuscriptActionPacket;
import net.tiew.operationWild.screen.entity.OWSkinScreens;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class OWClientManuscript {

    private static Map<String, OWManuscriptPage> pages = Map.of();
    private static Map<String, List<ResourceLocation>> habitats = Map.of();
    private static List<OWManuscriptCompanion> companions = List.of();
    private static Set<String> bosses = Set.of();
    private static Set<ResourceLocation> biomes = Set.of();
    private static Set<String> vehicles = Set.of();
    private static Set<ResourceLocation> upgrades = Set.of();
    private static List<OWFoundNote> notes = List.of();
    private static Set<String> news = new HashSet<>();
    private static int saddles;
    private static int revision;

    private OWClientManuscript() {
    }

    public static void receive(SyncManuscriptPacket packet) {
        pages = packet.pages();
        habitats = packet.habitats();
        companions = packet.companions().stream()
                .sorted(Comparator.comparingInt((OWManuscriptCompanion companion) -> -companion.looks().level())
                        .thenComparing(OWManuscriptCompanion::species).thenComparing(OWManuscriptCompanion::uuid))
                .toList();
        bosses = Set.copyOf(packet.finds().bosses());
        biomes = Set.copyOf(packet.finds().biomes());
        vehicles = Set.copyOf(packet.finds().vehicles());
        upgrades = Set.copyOf(packet.finds().upgrades());
        notes = packet.finds().notes().stream().sorted(Comparator.comparingLong(OWFoundNote::foundAt)).toList();
        news = new HashSet<>(packet.news());
        saddles = packet.saddles();
        revision++;
        forgetUnreachableSkins();
    }

    private static void forgetUnreachableSkins() {
        news.stream().filter(entry -> entry.startsWith(OWManuscriptLedger.NEWS_SKINS)).toList().forEach(entry -> {
            OWManuscriptSpecies species = OWManuscriptSpecies.byId(entry.substring(OWManuscriptLedger.NEWS_SKINS.length()));
            if (species == null || OWSkinScreens.catalogue(species.type()).isEmpty()) markSeen(entry);
        });
    }

    public static void clear() {
        pages = Map.of();
        habitats = Map.of();
        companions = List.of();
        bosses = Set.of();
        biomes = Set.of();
        vehicles = Set.of();
        upgrades = Set.of();
        notes = List.of();
        net.tiew.operationWild.note.OWPickedNotes.receive(List.of());
        news = new HashSet<>();
        saddles = 0;
        revision++;
    }

    public static int revision() {
        return revision;
    }

    public static OWManuscriptPage page(String species) {
        return pages.getOrDefault(species, OWManuscriptPage.EMPTY);
    }

    public static boolean isKnown(String species) {
        return page(species).tamed() > 0;
    }

    public static List<ResourceLocation> habitats(String species) {
        return habitats.getOrDefault(species, List.of());
    }

    public static List<OWManuscriptCompanion> companions() {
        return companions;
    }

    public static boolean isBossDefeated(String boss) {
        return bosses.contains(boss);
    }

    public static boolean isBiomeFound(ResourceLocation biome) {
        return biomes.contains(biome);
    }

    public static boolean isNewBiome(ResourceLocation biome) {
        return isNew(OWManuscriptLedger.NEWS_BIOME + biome);
    }

    public static void markSeenBiome(ResourceLocation biome) {
        markSeen(OWManuscriptLedger.NEWS_BIOME + biome);
    }

    public static boolean isVehicleOwned(String vehicle) {
        return vehicles.contains(vehicle);
    }

    public static boolean isNewVehicle(String vehicle) {
        return isNew(OWManuscriptLedger.NEWS_VEHICLE + vehicle);
    }

    public static void markSeenVehicle(String vehicle) {
        markSeen(OWManuscriptLedger.NEWS_VEHICLE + vehicle);
    }

    public static boolean isUpgradeKnown(ResourceLocation upgrade) {
        return upgrades.contains(upgrade);
    }

    public static boolean isNewUpgrade(ResourceLocation upgrade) {
        return isNew(OWManuscriptLedger.NEWS_UPGRADE + upgrade);
    }

    public static void markSeenUpgrade(ResourceLocation upgrade) {
        markSeen(OWManuscriptLedger.NEWS_UPGRADE + upgrade);
    }

    public static List<OWFoundNote> notes() {
        return notes;
    }

    public static boolean isNewNote(String note) {
        return isNew(OWManuscriptLedger.NEWS_NOTE + note);
    }

    public static void markSeenNote(String note) {
        markSeen(OWManuscriptLedger.NEWS_NOTE + note);
    }

    public static int saddles() {
        return saddles;
    }

    public static boolean isNew(String entry) {
        return news.contains(entry);
    }

    public static boolean hasNews(String prefix) {
        return news.stream().anyMatch(entry -> entry.startsWith(prefix));
    }

    public static void markSeen(String entry) {
        if (news.remove(entry)) OWNetworkHandler.sendToServer(new ManuscriptActionPacket(entry));
    }

    public static void markAllSeen(String prefix) {
        news.stream().filter(entry -> entry.startsWith(prefix)).toList().forEach(OWClientManuscript::markSeen);
    }

    public static void markSeenSpecies(String species) {
        markSeen(OWManuscriptLedger.NEWS_SPECIES + species);
    }

    public static void markSeenSkins(String species) {
        markSeen(OWManuscriptLedger.NEWS_SKINS + species);
    }

    public static void markSeenBoss(String boss) {
        markSeen(OWManuscriptLedger.NEWS_BOSS + boss);
    }
}
