package net.tiew.operationWild.manuscript;

import com.mojang.serialization.Codec;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.saveddata.SavedData;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWSaddlerUnlocks;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.BookNotificationPacket;
import net.tiew.operationWild.networking.packets.to_client.SyncManuscriptPacket;
import net.tiew.operationWild.networking.packets.to_client.SyncPickedNotesPacket;
import net.tiew.operationWild.note.OWNote;
import net.tiew.operationWild.note.OWNotes;
import net.tiew.operationWild.team.OWArenaManager;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class OWManuscriptLedger extends SavedData {

    public static final String NEWS_SPECIES = "species/";
    public static final String NEWS_SKINS = "skins/";
    public static final String NEWS_BOSS = "boss/";
    public static final String NEWS_BIOME = "biome/";
    public static final String NEWS_VEHICLE = "vehicle/";
    public static final String NEWS_UPGRADE = NEWS_VEHICLE + "upgrade/";
    public static final String NEWS_NOTE = "note/";
    public static final String NEWS_QUEST = "quest/";
    public static final String NEWS_TRIBE = "tribe/";

    private static final long DAY_TICKS = 24000L;
    private static final String NAME = "ow_manuscript";
    private static final Codec<Map<UUID, OWManuscriptBook>> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, OWManuscriptBook.CODEC);

    private final Map<UUID, OWManuscriptBook> books = new HashMap<>();
    private final Map<UUID, UUID> owners = new HashMap<>();
    private @Nullable Map<String, List<ResourceLocation>> habitats;
    private boolean surveyed;

    public static OWManuscriptLedger get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(OWManuscriptLedger::new, OWManuscriptLedger::load, null), NAME);
    }

    private OWManuscriptBook book(UUID player) {
        return books.computeIfAbsent(player, id -> new OWManuscriptBook());
    }

    public void record(OWEntity entity) {
        if (entity instanceof Submarine vehicle) {
            recordVehicle(vehicle);
            return;
        }
        OWManuscriptSpecies species = OWManuscriptSpecies.of(entity.getType());
        if (species == null) return;
        UUID owner = entity.getOwnerUUID();
        if (!entity.isTame() || owner == null || !entity.isAlive() || entity.isRitualThrall() || OWArenaManager.SPARRING_CHIEF.equals(owner)) {
            forget(entity.getUUID());
            return;
        }
        if (!owner.equals(owners.get(entity.getUUID()))) {
            forget(entity.getUUID());
            owners.put(entity.getUUID(), owner);
        }
        OWManuscriptBook book = book(owner);
        OWManuscriptCompanion companion = OWManuscriptCompanion.of(entity, species);
        OWManuscriptCompanion previous = book.companions.get(companion.uuid());
        if (previous == null || !previous.sameAs(companion)) {
            book.companions.put(companion.uuid(), companion);
            setDirty();
        }
        writePage(entity, species, owner, book);
    }

    private void writePage(OWEntity entity, OWManuscriptSpecies species, UUID owner, OWManuscriptBook book) {
        OWManuscriptPage page = book.pages.getOrDefault(species.id(), OWManuscriptPage.EMPTY);
        int variant = species.form(entity.getInitialTypeVariant(), entity.isFemale());
        int variants = variant >= 0 && variant < species.variants().size() ? page.variants() | 1 << variant : page.variants();
        long skins = page.skins();
        long earned = 0L;
        for (int skin : entity.getUnlockedSkins()) {
            skins |= OWManuscriptPage.skinBit(skin);
            if (!entity.isDefaultSkin(skin)) earned |= OWManuscriptPage.skinBit(skin);
        }
        skins |= OWManuscriptPage.skinBit(entity.getSkinIndex());
        if (!entity.isDefaultSkin(entity.getSkinIndex())) earned |= OWManuscriptPage.skinBit(entity.getSkinIndex());
        int tamed = page.tamed() + (book.tamed.add(entity.getUUID()) ? 1 : 0);
        OWManuscriptPage written = new OWManuscriptPage(variants, skins, Math.max(page.level(), entity.getLevel()), tamed);
        if (written.equals(page)) return;
        book.pages.put(species.id(), written);
        setDirty();
        if (!surveyed) return;
        if (variants != page.variants()) {
            announce(entity.getServer(), owner, page.tamed() == 0 ? OWManuscriptNotice.SPECIES : OWManuscriptNotice.VARIANT, species.id(), entity.getType().getDescription());
        }
        if ((earned & ~page.skins()) != 0) {
            announce(entity.getServer(), owner, OWManuscriptNotice.SKIN, species.id(), entity.getType().getDescription());
        }
    }

    private void announce(@Nullable MinecraftServer server, UUID owner, OWManuscriptNotice notice, String key, Component subject) {
        if (notice.news() != null && book(owner).news.add(notice.news() + key)) setDirty();
        ServerPlayer player = server == null ? null : server.getPlayerList().getPlayer(owner);
        if (player != null) OWNetworkHandler.sendToClient(new BookNotificationPacket(notice, key, subject), player);
    }

    public static void announce(ServerPlayer player, OWManuscriptNotice notice, String key, Component subject) {
        get(player.server).announce(player.server, player.getUUID(), notice, key, subject);
    }

    public static void announceTribe(ServerPlayer player, OWManuscriptNotice notice, String name) {
        announce(player, notice, notice.name(), Component.literal(name));
    }

    public void forget(UUID entity) {
        UUID owner = owners.remove(entity);
        OWManuscriptBook book = owner == null ? null : books.get(owner);
        if (book != null && book.companions.remove(entity) != null) setDirty();
    }

    public void recordBoss(ServerPlayer player, EntityType<?> type) {
        String boss = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
        if (!book(player.getUUID()).bosses.add(boss)) return;
        setDirty();
        announce(player.server, player.getUUID(), OWManuscriptNotice.BOSS, boss, type.getDescription());
    }

    private void recordVehicle(Submarine vehicle) {
        if (vehicle.getOwnerUUID() != null) ownVehicle(vehicle.getServer(), vehicle.getOwnerUUID(), vehicle.getType());
        if (vehicle.getFirstPassenger() instanceof ServerPlayer pilot) ownVehicle(pilot.server, pilot.getUUID(), vehicle.getType());
    }

    private void ownVehicle(@Nullable MinecraftServer server, UUID owner, EntityType<?> type) {
        String vehicle = OWManuscriptVehicles.id(type);
        if (!book(owner).vehicles.add(vehicle)) return;
        setDirty();
        if (surveyed) announce(server, owner, OWManuscriptNotice.VEHICLE, vehicle, type.getDescription());
    }

    public void recordNote(ServerPlayer player, String id) {
        OWNote note = OWNotes.get(id, player.clientInformation().language());
        if (note == null) return;
        OWAdvancementAwards.grant(player, OWAdvancements.BEDTIME_READING);
        if (!addNote(player, id)) return;
        syncPickedNotes(player);
        announce(player.server, player.getUUID(), OWManuscriptNotice.NOTE, id, note.heading());
    }

    private boolean addNote(ServerPlayer player, String id) {
        int day = (int) (player.server.overworld().getDayTime() / DAY_TICKS) + 1;
        if (book(player.getUUID()).notes.putIfAbsent(id, new OWFoundNote(id, System.currentTimeMillis(), day)) != null) return false;
        book(player.getUUID()).pickedNotes.add(id);
        setDirty();
        return true;
    }

    public boolean pickNote(ServerPlayer player, String id) {
        if (!book(player.getUUID()).pickedNotes.add(id)) return false;
        setDirty();
        syncPickedNotes(player);
        return true;
    }

    public boolean hasPickedNote(UUID player, String id) {
        OWManuscriptBook book = books.get(player);
        return book != null && book.pickedNotes.contains(id);
    }

    public void syncPickedNotes(ServerPlayer player) {
        OWNetworkHandler.sendToClient(new SyncPickedNotesPacket(List.copyOf(book(player.getUUID()).pickedNotes)), player);
    }

    public void discoverUpgrade(ServerPlayer player, Item upgrade) {
        ResourceLocation id = OWManuscriptUpgrades.id(upgrade);
        if (!book(player.getUUID()).upgrades.add(id)) return;
        setDirty();
        announce(player.server, player.getUUID(), OWManuscriptNotice.UPGRADE, id.toString(), upgrade.getDescription());
    }

    public void setUpgrades(ServerPlayer player, Collection<Item> upgrades, boolean known) {
        OWManuscriptBook book = book(player.getUUID());
        for (Item upgrade : upgrades) {
            ResourceLocation id = OWManuscriptUpgrades.id(upgrade);
            if (known) book.upgrades.add(id);
            else book.upgrades.remove(id);
            if (!known) book.news.remove(NEWS_UPGRADE + id);
        }
        setDirty();
        sync(player);
    }

    public void unlockAll(ServerPlayer player) {
        OWManuscriptBook book = book(player.getUUID());
        for (OWManuscriptSpecies species : OWManuscriptSpecies.all()) {
            OWManuscriptPage page = book.pages.getOrDefault(species.id(), OWManuscriptPage.EMPTY);
            int variants = page.variants() | (1 << species.variants().size()) - 1;
            book.pages.put(species.id(), new OWManuscriptPage(variants, OWManuscriptPage.ALL_SKINS, Math.max(1, page.level()), Math.max(1, page.tamed())));
        }
        OWManuscriptBosses.types().forEach(boss -> book.bosses.add(BuiltInRegistries.ENTITY_TYPE.getKey(boss).getPath()));
        book.biomes.addAll(OWManuscriptBiomes.all());
        OWManuscriptVehicles.types().forEach(vehicle -> book.vehicles.add(OWManuscriptVehicles.id(vehicle)));
        OWManuscriptUpgrades.all().forEach(upgrade -> book.upgrades.add(OWManuscriptUpgrades.id(upgrade)));
        OWNotes.all().forEach(note -> addNote(player, note.id()));
        syncPickedNotes(player);
        OWSaddlerUnlocks.unlockAll(player);
        setDirty();
        sync(player);
    }

    public boolean unlockPlan(UUID player, EntityType<?> vehicle) {
        if (!book(player).plans.add(BuiltInRegistries.ENTITY_TYPE.getKey(vehicle))) return false;
        setDirty();
        return true;
    }

    public boolean hasPlan(UUID player, EntityType<?> vehicle) {
        return book(player).plans.contains(BuiltInRegistries.ENTITY_TYPE.getKey(vehicle));
    }

    public boolean isSurveyed() {
        return surveyed;
    }

    void finishSurvey(MinecraftServer server) {
        surveyed = true;
        setDirty();
        server.getPlayerList().getPlayers().forEach(this::sync);
    }

    void discoverBiome(ServerPlayer player, ResourceLocation biome) {
        if (!book(player.getUUID()).biomes.add(biome)) return;
        setDirty();
        announce(player.server, player.getUUID(), OWManuscriptNotice.BIOME, biome.toString(), Component.translatable(Util.makeDescriptionId("biome", biome)));
    }

    void rememberBiomes(MinecraftServer server, UUID explorer, Collection<ResourceLocation> biomes) {
        if (!book(explorer).biomes.addAll(biomes)) return;
        setDirty();
        ServerPlayer player = server.getPlayerList().getPlayer(explorer);
        if (player != null) sync(player);
    }

    public void markSeen(ServerPlayer player, String news) {
        if (book(player.getUUID()).news.remove(news)) setDirty();
    }

    public void sync(ServerPlayer player) {
        for (EntityType<?> boss : OWManuscriptBosses.types()) {
            if (player.getStats().getValue(Stats.ENTITY_KILLED.get(boss)) > 0) recordBoss(player, boss);
        }
        OWManuscriptBook book = book(player.getUUID());
        OWNetworkHandler.sendToClient(new SyncManuscriptPacket(Map.copyOf(book.pages), book.companionList(),
                new SyncManuscriptPacket.Finds(List.copyOf(book.bosses), List.copyOf(book.biomes), List.copyOf(book.vehicles), List.copyOf(book.upgrades), List.copyOf(book.notes.values())),
                List.copyOf(book.news), habitats(player.server), OWSaddlerUnlocks.refresh(player)), player);
    }

    private Map<String, List<ResourceLocation>> habitats(MinecraftServer server) {
        if (habitats != null) return habitats;
        Map<String, List<ResourceLocation>> found = new HashMap<>();
        server.registryAccess().registryOrThrow(Registries.BIOME).holders().forEach(biome -> {
            MobSpawnSettings settings = biome.value().getMobSettings();
            for (MobCategory category : MobCategory.values()) {
                for (MobSpawnSettings.SpawnerData spawner : settings.getMobs(category).unwrap()) {
                    OWManuscriptSpecies species = OWManuscriptSpecies.of(spawner.type);
                    if (species == null) continue;
                    List<ResourceLocation> biomes = found.computeIfAbsent(species.id(), id -> new ArrayList<>());
                    ResourceLocation id = biome.key().location();
                    if (!biomes.contains(id)) biomes.add(id);
                }
            }
        });
        habitats = found;
        return found;
    }

    private static OWManuscriptLedger load(CompoundTag tag, HolderLookup.Provider provider) {
        OWManuscriptLedger ledger = new OWManuscriptLedger();
        ledger.surveyed = tag.getBoolean("surveyed");
        CODEC.parse(NbtOps.INSTANCE, tag.getCompound("books")).ifSuccess(ledger.books::putAll);
        ledger.books.forEach((owner, book) -> book.companions.keySet().forEach(entity -> ledger.owners.put(entity, owner)));
        return ledger;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putBoolean("surveyed", surveyed);
        CODEC.encodeStart(NbtOps.INSTANCE, books).ifSuccess(encoded -> tag.put("books", encoded));
        return tag;
    }
}
