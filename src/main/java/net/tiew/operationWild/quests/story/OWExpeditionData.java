package net.tiew.operationWild.quests.story;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class OWExpeditionData extends SavedData {

    public record Progress(List<OWStoryQuest> completed, List<OWStoryQuest> unlocked, Optional<OWExpedition> active) {
        public static final Progress EMPTY = new Progress(List.of(), List.of(), Optional.empty());

        public static final Codec<Progress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                OWStoryQuest.CODEC.listOf().fieldOf("completed").forGetter(Progress::completed),
                OWStoryQuest.CODEC.listOf().fieldOf("unlocked").forGetter(Progress::unlocked),
                OWExpedition.CODEC.optionalFieldOf("active").forGetter(Progress::active)
        ).apply(instance, Progress::new));

        public boolean isAccessible(OWStoryQuest quest) {
            OWStoryQuest previous = quest.previous();
            return previous == null || completed.contains(previous);
        }

        public Progress withActive(@Nullable OWExpedition expedition) {
            return new Progress(completed, unlocked, Optional.ofNullable(expedition));
        }

        public Progress withUnlocked(OWStoryQuest quest) {
            return new Progress(completed, plus(unlocked, quest), active);
        }

        public Progress withCompleted(OWStoryQuest quest) {
            return new Progress(plus(completed, quest), plus(unlocked, quest), active);
        }

        private static List<OWStoryQuest> plus(List<OWStoryQuest> list, OWStoryQuest quest) {
            if (list.contains(quest)) return list;
            List<OWStoryQuest> copy = new ArrayList<>(list);
            copy.add(quest);
            return List.copyOf(copy);
        }
    }

    public record Stray(String world, OWExpeditionCrew.Member member) {
        public static final Codec<Stray> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("world").forGetter(Stray::world),
                OWExpeditionCrew.Member.CODEC.fieldOf("member").forGetter(Stray::member)
        ).apply(instance, Stray::new));
    }

    private record Stored(Map<UUID, Progress> players, List<Stray> strays, Map<String, Map<UUID, CompoundTag>> crewBags) {
        static final Codec<Stored> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.unboundedMap(UUIDUtil.STRING_CODEC, Progress.CODEC).fieldOf("players").forGetter(Stored::players),
                Stray.CODEC.listOf().optionalFieldOf("lost_crew", List.of()).forGetter(Stored::strays),
                Codec.unboundedMap(Codec.STRING, Codec.unboundedMap(UUIDUtil.STRING_CODEC, CompoundTag.CODEC)).optionalFieldOf("crew_bags", Map.of()).forGetter(Stored::crewBags)
        ).apply(instance, Stored::new));
    }

    public static final String DATA_NAME = "ow_expeditions";
    private static final String KEY = "expeditions";
    private static final Logger LOGGER = LogUtils.getLogger();

    private final Map<UUID, Progress> players = new HashMap<>();
    private final List<Stray> strays = new ArrayList<>();
    private final Map<String, Map<UUID, CompoundTag>> crewBags = new HashMap<>();

    public static OWExpeditionData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(OWExpeditionData::new, OWExpeditionData::load, null), DATA_NAME);
    }

    public Progress progress(UUID player) {
        return players.getOrDefault(player, Progress.EMPTY);
    }

    public void setProgress(UUID player, Progress progress) {
        players.put(player, progress);
        crewBags.keySet().removeIf(world -> !ownsWorld(world));
        setDirty();
    }

    public @Nullable OWExpedition active(UUID player) {
        return progress(player).active().orElse(null);
    }

    public void setActive(UUID player, @Nullable OWExpedition expedition) {
        setProgress(player, progress(player).withActive(expedition));
    }

    public List<OWExpedition> in(Level level) {
        List<OWExpedition> result = new ArrayList<>();
        for (Progress progress : players.values()) {
            progress.active().filter(expedition -> expedition.isIn(level)).ifPresent(result::add);
        }
        return result;
    }

    public boolean ownsWorld(String world) {
        for (Progress progress : players.values()) {
            if (progress.active().flatMap(OWExpedition::world).filter(world::equals).isPresent()) return true;
        }
        return false;
    }

    public boolean needsWorld(String world) {
        for (Progress progress : players.values()) {
            OWExpedition expedition = progress.active().orElse(null);
            if (expedition != null && expedition.inside() && expedition.world().filter(world::equals).isPresent()) return true;
        }
        return hasStrays(world);
    }

    public boolean hasStrays(String world) {
        for (Stray stray : strays) {
            if (stray.world().equals(world)) return true;
        }
        return false;
    }

    public boolean isCrew(UUID creature) {
        for (Progress progress : players.values()) {
            for (OWExpeditionCrew.Member member : progress.active().map(OWExpedition::crew).orElse(List.of())) {
                if (member.id().equals(creature)) return true;
            }
        }
        for (Stray stray : strays) {
            if (stray.member().id().equals(creature)) return true;
        }
        return false;
    }

    public @Nullable CompoundTag crewBag(String world, UUID creature) {
        return crewBags.getOrDefault(world, Map.of()).get(creature);
    }

    public void keepCrewBag(String world, UUID creature, CompoundTag bag) {
        if (!ownsWorld(world)) return;
        crewBags.computeIfAbsent(world, id -> new HashMap<>()).put(creature, bag);
        setDirty();
    }

    public List<Stray> strays() {
        return strays;
    }

    public void addStray(String world, OWExpeditionCrew.Member member) {
        strays.add(new Stray(world, member));
        setDirty();
    }

    private static OWExpeditionData load(CompoundTag tag, HolderLookup.Provider provider) {
        OWExpeditionData data = new OWExpeditionData();
        Stored.CODEC.parse(NbtOps.INSTANCE, tag.get(KEY))
                .resultOrPartial(error -> LOGGER.error("Unable to read story expeditions: {}", error))
                .ifPresent(stored -> {
                    data.players.putAll(stored.players());
                    data.strays.addAll(stored.strays());
                    stored.crewBags().forEach((world, bags) -> data.crewBags.put(world, new HashMap<>(bags)));
                });
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.put(KEY, Stored.CODEC.encodeStart(NbtOps.INSTANCE, new Stored(players, strays, crewBags)).getOrThrow());
        return tag;
    }
}
