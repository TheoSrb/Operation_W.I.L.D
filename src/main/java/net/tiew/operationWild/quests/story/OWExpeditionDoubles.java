package net.tiew.operationWild.quests.story;

import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

public final class OWExpeditionDoubles {

    private static final String MARK = "ow_expedition_double";
    private static final String PERSISTENT_DATA = "NeoForgeData";
    private static final Pattern RANDOM_UUID =
            Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-4[0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}");

    private final String world;
    private final Set<UUID> players;

    public OWExpeditionDoubles(String world, Set<UUID> players) {
        this.world = world;
        this.players = Set.copyOf(players);
    }

    public static boolean isDouble(Entity entity) {
        return entity.getPersistentData().getBoolean(MARK);
    }

    public static void mark(Entity entity) {
        entity.getPersistentData().putBoolean(MARK, true);
    }

    public static UUID of(String world, UUID original) {
        UUID hash = UUID.nameUUIDFromBytes((world + original).getBytes(StandardCharsets.UTF_8));
        return new UUID(hash.getMostSignificantBits() & ~0xF000L | 0x4000L, hash.getLeastSignificantBits());
    }

    public void convert(CompoundTag chunk) {
        markOwned(chunk.getList("Entities", Tag.TAG_COMPOUND));
        rename(chunk);
    }

    private void markOwned(ListTag entities) {
        for (int i = 0; i < entities.size(); i++) {
            CompoundTag entity = entities.getCompound(i);
            if (entity.hasUUID("Owner") && players.contains(entity.getUUID("Owner"))) {
                CompoundTag data = entity.getCompound(PERSISTENT_DATA);
                data.putBoolean(MARK, true);
                entity.put(PERSISTENT_DATA, data);
            }
            markOwned(entity.getList("Passengers", Tag.TAG_COMPOUND));
        }
    }

    private void rename(CompoundTag tag) {
        for (String key : List.copyOf(tag.getAllKeys())) {
            Tag value = tag.get(key);
            Tag renamed = renamed(value);
            if (renamed != value) tag.put(key, renamed);
        }
    }

    private Tag renamed(Tag value) {
        if (value instanceof CompoundTag compound) {
            rename(compound);
        } else if (value instanceof ListTag list) {
            for (int i = 0; i < list.size(); i++) {
                Tag element = list.get(i);
                Tag renamed = renamed(element);
                if (renamed != element) list.set(i, renamed);
            }
        } else if (value instanceof IntArrayTag array && array.size() == 4) {
            UUID id = UUIDUtil.uuidFromIntArray(array.getAsIntArray());
            if (isRenamed(id)) return new IntArrayTag(UUIDUtil.uuidToIntArray(of(world, id)));
        } else if (value instanceof StringTag text && RANDOM_UUID.matcher(text.getAsString()).matches()) {
            UUID id = UUID.fromString(text.getAsString());
            if (isRenamed(id)) return StringTag.valueOf(of(world, id).toString());
        }
        return value;
    }

    private boolean isRenamed(UUID id) {
        return id.version() == 4 && id.variant() == 2 && !players.contains(id);
    }
}
