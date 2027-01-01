package net.tiew.operationWild.quests.story;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;
import org.jetbrains.annotations.Nullable;

public final class OWExpeditionClock extends SavedData {

    private static final String DATA_NAME = "ow_expedition_clock";
    private static final String KEY = "offset";

    private long offset;

    private static OWExpeditionClock load(CompoundTag tag, HolderLookup.Provider provider) {
        OWExpeditionClock clock = new OWExpeditionClock();
        clock.offset = tag.getLong(KEY);
        return clock;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putLong(KEY, offset);
        return tag;
    }

    public static final class Data extends DerivedLevelData {
        private final ServerLevelData overworld;
        private final GameRules rules = new GameRules();
        private @Nullable OWExpeditionClock clock;

        public Data(WorldData world, ServerLevelData overworld) {
            super(world, overworld);
            this.overworld = overworld;
            this.refresh();
        }

        public void refresh() {
            rules.assignFrom(overworld.getGameRules(), null);
            rules.getRule(GameRules.RULE_DOFIRETICK).set(false, null);
            rules.getRule(GameRules.RULE_DO_VINES_SPREAD).set(false, null);
        }

        @Override
        public GameRules getGameRules() {
            return rules;
        }

        public void bind(ServerLevel level) {
            clock = level.getDataStorage().computeIfAbsent(
                    new SavedData.Factory<>(OWExpeditionClock::new, OWExpeditionClock::load, null), DATA_NAME);
            level.updateSkyBrightness();
        }

        @Override
        public long getDayTime() {
            return overworld.getDayTime() + (clock != null ? clock.offset : 0L);
        }

        @Override
        public void setDayTime(long time) {
            if (clock == null) return;
            clock.offset = time - overworld.getDayTime();
            clock.setDirty();
        }
    }
}
