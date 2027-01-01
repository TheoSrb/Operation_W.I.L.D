package net.tiew.operationWild.item.custom;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.item.OWItems;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class AdventurerTorchEvents {

    private static final String OWED = "owAdventurerTorch";

    private AdventurerTorchEvents() {
    }

    public static boolean isTorch(ItemStack stack) {
        return stack.is(OWItems.ADVENTURER_TORCH.get());
    }

    public static boolean carries(Player player) {
        return player.getInventory().contains(AdventurerTorchEvents::isTorch) || isTorch(player.containerMenu.getCarried());
    }

    public static void give(Player player) {
        if (!carries(player) && !player.getInventory().add(new ItemStack(OWItems.ADVENTURER_TORCH.get()))) {
            player.drop(new ItemStack(OWItems.ADVENTURER_TORCH.get()), false);
        }
    }

    private static void keep(Player player, ItemStack torch) {
        Inventory inventory = player.getInventory();
        if (inventory.contains(AdventurerTorchEvents::isTorch) || inventory.getFreeSlot() >= 0 && inventory.add(torch)) return;
        ItemStack displaced = inventory.getSelected();
        inventory.setItem(inventory.selected, torch);
        player.drop(displaced, true);
    }

    @SubscribeEvent
    public static void onToss(ItemTossEvent event) {
        ItemStack stack = event.getEntity().getItem();
        Player player = event.getPlayer();
        if (!isTorch(stack)) return;
        event.setCanceled(true);
        keep(player, stack.copy());
        if (player instanceof ServerPlayer server) server.containerMenu.sendAllDataToRemote();
    }

    @SubscribeEvent
    public static void onClose(PlayerContainerEvent.Close event) {
        Player player = event.getEntity();
        if (player.isCreative()) return;
        for (Slot slot : event.getContainer().slots) {
            if (slot.container instanceof Inventory || !isTorch(slot.getItem())) continue;
            if (player.getInventory().add(slot.getItem().copy())) slot.set(ItemStack.EMPTY);
        }
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        for (ItemEntity drop : event.getDrops().stream().filter(drop -> isTorch(drop.getItem())).toList()) {
            event.getDrops().remove(drop);
            CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            kept.putBoolean(OWED, true);
            player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player player = event.getEntity();
        CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!kept.getBoolean(OWED)) return;
        kept.remove(OWED);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        give(player);
    }
}
