package net.tiew.operationWild.quests.story;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.entity.OWEntity;

import java.util.List;

public final class OWExpeditionBags {

    private static final String KEY = "ow_expedition_bags";
    private static final String WORLD = "World";
    private static final String HOME = "Home";
    private static final String QUEST = "Quest";
    private static final String GIFTS = "Gifts";

    private static final String INVENTORY = "Inventory";
    private static final String ENDER_CHEST = "EnderItems";
    private static final String LEVEL = "XpLevel";
    private static final String PROGRESS = "XpP";
    private static final String TOTAL = "XpTotal";

    private static final String HANDLER = "ItemStackHandler";
    private static final List<String> CARRIED = List.of(HANDLER, "isSaddled", "isFed", "getFoodCount", "ItemFood",
            "HandItems", "ArmorItems", "body_armor_item", "heldItem", "mouthItem", "tossLoot");
    private static final int HAND_SLOTS = 2;
    private static final int ARMOR_SLOTS = 4;
    private static final int ENTITY_SLOTS = 600;

    private OWExpeditionBags() {
    }

    public static boolean isWearingQuestBag(Player player) {
        return stored(player).contains(HOME, Tag.TAG_COMPOUND);
    }

    static void enter(ServerPlayer player, String world) {
        CompoundTag stored = stored(player);
        if (stored.contains(HOME, Tag.TAG_COMPOUND)) return;
        CompoundTag quest = stored.getCompound(QUEST);
        boolean resumed = stored.contains(QUEST, Tag.TAG_COMPOUND) && stored.getString(WORLD).equals(world);
        CompoundTag next = new CompoundTag();
        next.putString(WORLD, world);
        next.put(HOME, pack(player));
        store(player, next);
        if (resumed) unpack(player, quest);
    }

    static void leave(ServerPlayer player) {
        CompoundTag stored = stored(player);
        if (!stored.contains(HOME, Tag.TAG_COMPOUND)) return;
        String world = stored.getString(WORLD);
        OWExpedition active = OWExpeditionData.get(player.server).active(player.getUUID());
        boolean paused = active != null && active.world().filter(world::equals).isPresent();
        CompoundTag next = new CompoundTag();
        if (paused) {
            next.putString(WORLD, world);
            next.put(QUEST, pack(player));
        }
        store(player, next);
        unpack(player, stored.getCompound(HOME));
        ListTag gifts = stored.getList(GIFTS, Tag.TAG_COMPOUND);
        for (int i = 0; i < gifts.size(); i++) {
            hand(player, ItemStack.parseOptional(player.registryAccess(), gifts.getCompound(i)));
        }
    }

    static void forgetPaused(ServerPlayer player) {
        if (!isWearingQuestBag(player)) store(player, new CompoundTag());
    }

    public static void giveAtHome(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        CompoundTag stored = stored(player);
        if (!stored.contains(HOME, Tag.TAG_COMPOUND)) {
            hand(player, stack.copy());
            return;
        }
        ListTag gifts = stored.getList(GIFTS, Tag.TAG_COMPOUND);
        gifts.add(stack.save(player.registryAccess()));
        stored.put(GIFTS, gifts);
        store(player, stored);
    }

    private static void hand(ServerPlayer player, ItemStack stack) {
        if (!stack.isEmpty() && !player.getInventory().add(stack)) player.drop(stack, false);
    }

    private static CompoundTag pack(ServerPlayer player) {
        CompoundTag bag = new CompoundTag();
        bag.put(INVENTORY, player.getInventory().save(new ListTag()));
        bag.put(ENDER_CHEST, player.getEnderChestInventory().createTag(player.registryAccess()));
        bag.putInt(LEVEL, player.experienceLevel);
        bag.putFloat(PROGRESS, player.experienceProgress);
        bag.putInt(TOTAL, player.totalExperience);
        return bag;
    }

    private static void unpack(ServerPlayer player, CompoundTag bag) {
        player.getInventory().load(bag.getList(INVENTORY, Tag.TAG_COMPOUND));
        player.getInventory().setChanged();
        player.getEnderChestInventory().fromTag(bag.getList(ENDER_CHEST, Tag.TAG_COMPOUND), player.registryAccess());
        player.experienceProgress = bag.getFloat(PROGRESS);
        player.totalExperience = bag.getInt(TOTAL);
        player.setExperienceLevels(bag.getInt(LEVEL));
        player.inventoryMenu.sendAllDataToRemote();
    }

    private static CompoundTag stored(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(KEY);
    }

    private static void store(ServerPlayer player, CompoundTag value) {
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        if (value.isEmpty()) persisted.remove(KEY);
        else persisted.put(KEY, value);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    static CompoundTag carriedBy(OWEntity creature) {
        CompoundTag full = creature.saveWithoutId(new CompoundTag());
        CompoundTag carried = new CompoundTag();
        for (String key : CARRIED) {
            Tag value = full.get(key);
            if (value != null) carried.put(key, value);
        }
        return carried;
    }

    static void load(OWEntity creature, CompoundTag carried) {
        creature.setItemFood(ItemStack.EMPTY);
        CompoundTag full = creature.saveWithoutId(new CompoundTag());
        for (String key : CARRIED) {
            full.remove(key);
            Tag value = carried.get(key);
            if (value != null) full.put(key, value.copy());
        }
        if (!full.contains(HANDLER)) full.put(HANDLER, emptyHandler(creature));
        if (!full.contains("HandItems")) full.put("HandItems", emptySlots(HAND_SLOTS));
        if (!full.contains("ArmorItems")) full.put("ArmorItems", emptySlots(ARMOR_SLOTS));
        creature.load(full);
    }

    static void empty(Entity entity) {
        if (entity instanceof OWEntity creature) {
            load(creature, new CompoundTag());
            return;
        }
        for (int slot = ENTITY_SLOTS; slot >= 0; slot--) {
            SlotAccess access = entity.getSlot(slot);
            if (access != SlotAccess.NULL && !access.get().isEmpty()) access.set(ItemStack.EMPTY);
        }
    }

    private static CompoundTag emptyHandler(OWEntity creature) {
        CompoundTag handler = new CompoundTag();
        handler.putInt("Size", creature.getInventory().getSlots());
        handler.put("Items", new ListTag());
        return handler;
    }

    private static ListTag emptySlots(int count) {
        ListTag slots = new ListTag();
        for (int i = 0; i < count; i++) slots.add(new CompoundTag());
        return slots;
    }
}
