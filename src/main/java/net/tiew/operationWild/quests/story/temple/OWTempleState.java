package net.tiew.operationWild.quests.story.temple;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class OWTempleState extends SavedData {

    private static final String DATA_NAME = "ow_temple";

    private final Map<String, Integer> values = new HashMap<>();
    private final Map<String, BlockPos> places = new HashMap<>();
    private OWTempleStage stage = OWTempleStage.REACH_TEMPLE;

    public static OWTempleState get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(OWTempleState::new, OWTempleState::load, null), DATA_NAME);
    }

    public OWTempleStage stage() {
        return stage;
    }

    public void stage(OWTempleStage next) {
        stage = next;
        setDirty();
    }

    public int value(String key) {
        return values.getOrDefault(key, 0);
    }

    public void value(String key, int value) {
        if (value(key) == value) return;
        values.put(key, value);
        setDirty();
    }

    public @Nullable BlockPos place(String key) {
        return places.get(key);
    }

    public void place(String key, BlockPos pos) {
        places.put(key, pos.immutable());
        setDirty();
    }

    private static OWTempleState load(CompoundTag tag, HolderLookup.Provider provider) {
        OWTempleState state = new OWTempleState();
        state.stage = OWTempleStage.byName(tag.getString("Stage"));
        CompoundTag values = tag.getCompound("Values");
        for (String key : values.getAllKeys()) state.values.put(key, values.getInt(key));
        CompoundTag places = tag.getCompound("Places");
        for (String key : places.getAllKeys()) NbtUtils.readBlockPos(places, key).ifPresent(pos -> state.places.put(key, pos));
        return state;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putString("Stage", stage.name());
        CompoundTag stored = new CompoundTag();
        values.forEach(stored::putInt);
        tag.put("Values", stored);
        CompoundTag positions = new CompoundTag();
        places.forEach((key, pos) -> positions.put(key, NbtUtils.writeBlockPos(pos)));
        tag.put("Places", positions);
        return tag;
    }
}
