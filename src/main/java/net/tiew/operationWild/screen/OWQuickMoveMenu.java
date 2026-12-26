package net.tiew.operationWild.screen;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public abstract class OWQuickMoveMenu extends AbstractContainerMenu {

    private static final int SLOT_SIZE = 18;
    private static final int COLUMNS = 9;
    private static final int BACKPACK_SLOTS = 27;
    private static final int HOTBAR_OFFSET = 58;
    private static final int PLAYER_X = 8;

    private int ownSlots;

    protected OWQuickMoveMenu(MenuType<?> type, int containerId) {
        super(type, containerId);
    }

    protected void addPlayerSlots(Inventory inventory, int y) {
        this.ownSlots = this.slots.size();
        for (int slot = 0; slot < BACKPACK_SLOTS; slot++) {
            this.addSlot(new Slot(inventory, slot + COLUMNS, PLAYER_X + slot % COLUMNS * SLOT_SIZE, y + slot / COLUMNS * SLOT_SIZE));
        }
        for (int slot = 0; slot < COLUMNS; slot++) {
            this.addSlot(new Slot(inventory, slot, PLAYER_X + slot * SLOT_SIZE, y + HOTBAR_OFFSET));
        }
    }

    protected final int ownSlotCount() {
        return ownSlots;
    }

    protected void storeFromPlayer(ItemStack stack) {
        fillSlots(stack, 0, ownSlots);
    }

    protected final void fillSlots(ItemStack stack, int from, int to) {
        for (int slot = from; slot < to && !stack.isEmpty(); slot++) {
            if (this.slots.get(slot).hasItem()) this.slots.get(slot).safeInsert(stack);
        }
        for (int slot = from; slot < to && !stack.isEmpty(); slot++) {
            if (!this.slots.get(slot).hasItem()) this.slots.get(slot).safeInsert(stack);
        }
    }

    private boolean hasPlaceFor(ItemStack stack) {
        return this.slots.subList(0, ownSlots).stream().anyMatch(slot -> slot.mayPlace(stack));
    }

    private void swapPlayerRow(ItemStack stack, int index) {
        int hotbar = ownSlots + BACKPACK_SLOTS;
        if (index < hotbar) this.moveItemStackTo(stack, hotbar, this.slots.size(), false);
        else this.moveItemStackTo(stack, ownSlots, hotbar, false);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < ownSlots) this.moveItemStackTo(stack, ownSlots, this.slots.size(), true);
        else if (hasPlaceFor(stack)) storeFromPlayer(stack);
        else swapPlayerRow(stack, index);
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }
}
