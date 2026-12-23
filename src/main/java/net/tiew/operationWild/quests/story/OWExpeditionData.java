package net.tiew.operationWild.quests.story;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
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

    private record Stored(Map<UUID, Progress> players, List<BlockPos> sites, List<OWExpeditionCrew.Member> strays) {
        static final Codec<Stored> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.unboundedMap(UUIDUtil.STRING_CODEC, Progress.CODEC).fieldOf("players").forGetter(Stored::players),
                BlockPos.CODEC.listOf().fieldOf("sites").forGetter(Stored::sites),
                OWExpeditionCrew.Member.CODEC.listOf().optionalFieldOf("strays", List.of()).forGetter(Stored::strays)
        ).apply(instance, Stored::new));
    }

    public static final String DATA_NAME = "ow_expeditions";
    private static final String KEY = "expeditions";
    private static final Logger LOGGER = LogUtils.getLogger();

    private final Map<UUID, Progress> players = new HashMap<>();
    private final List<BlockPos> sites = new ArrayList<>();
    private final List<OWExpeditionCrew.Member> strays = new ArrayList<>();

    public static OWExpeditionData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(OWExpeditionData::new, OWExpeditionData::load, null), DATA_NAME);
    }

    public Progress progress(UUID player) {
        return players.getOrDefault(player, Progress.EMPTY);
    }

    public void setProgress(UUID player, Progress progress) {
        players.put(player, progress);
        setDirty();
    }

    public @Nullable OWExpedition active(UUID player) {
        return progress(player).active().orElse(null);
    }

    public void setActive(UUID player, @Nullable OWExpedition expedition) {
        setProgress(player, progress(player).withActive(expedition));
    }

    public List<BlockPos> sites() {
        return sites;
    }

    public void addSite(BlockPos site) {
        sites.add(site.immutable());
        setDirty();
    }

    public boolean isCrew(UUID creature) {
        for (Progress progress : players.values()) {
            for (OWExpeditionCrew.Member member : progress.active().map(OWExpedition::crew).orElse(List.of())) {
                if (member.id().equals(creature)) return true;
            }
        }
        for (OWExpeditionCrew.Member member : strays) {
            if (member.id().equals(creature)) return true;
        }
        return false;
    }

    public List<OWExpeditionCrew.Member> strays() {
        return strays;
    }

    public void addStray(OWExpeditionCrew.Member member) {
        strays.add(member);
        setDirty();
    }

    private static OWExpeditionData load(CompoundTag tag, HolderLookup.Provider provider) {
        OWExpeditionData data = new OWExpeditionData();
        Stored.CODEC.parse(NbtOps.INSTANCE, tag.get(KEY))
                .resultOrPartial(error -> LOGGER.error("Unable to read story expeditions: {}", error))
                .ifPresent(stored -> {
                    data.players.putAll(stored.players());
                    data.sites.addAll(stored.sites());
                    data.strays.addAll(stored.strays());
                });
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.put(KEY, Stored.CODEC.encodeStart(NbtOps.INSTANCE, new Stored(players, sites, strays)).getOrThrow());
        return tag;
    }
}
