package net.tiew.operationWild.screen.entity.submarine;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.screen.OWMenuRegister;
import net.tiew.operationWild.screen.OWQuickMoveMenu;
import net.tiew.operationWild.sound.OWSounds;

public class SubmarineInventoryMenu extends OWQuickMoveMenu {

    public static final int SLOT_SIZE = 18;
    public static final int BATTERY_AREA_X = 61;
    public static final int BATTERY_AREA_WIDTH = 108;
    public static final int BATTERY_SLOT_Y = 53;
    public static final int HOLD_Y = 75;
    public static final int MODULE_PANEL_X = 178;
    public static final int MODULE_PANEL_SIZE = 50;
    public static final int ARM_PANEL_X = -52;
    public static final int ARM_PANEL_WIDTH = 50;
    public static final int ARM_PANEL_HEIGHT = 32;
    private static final int MODULE_COLUMNS = 2;
    private static final int PLAYER_INVENTORY_GAP = 13;
    public static final int HOLD_PAGES = 2;

    private final Submarine submarine;
    private int holdPage = 0;

    public SubmarineInventoryMenu(int containerId, Inventory playerInventory, Submarine submarine) {
        super(OWMenuRegister.SUBMARINE_INVENTORY_MENU.get(), containerId);
        this.submarine = submarine;

        int batteries = submarine.getBatteryCount();
        for (int slot = 0; slot < batteries; slot++) {
            this.addSlot(new BatterySlot(submarine, slot, batterySlotX(slot, batteries) + 1, BATTERY_SLOT_Y + 1));
        }
        for (int slot = batteries; slot < submarine.getFirstModuleSlot(); slot++) {
            int cell = slot - batteries;
            this.addSlot(new HoldSlot(slot, cell, 0));
        }

        for (int slot = submarine.getFirstModuleSlot(); slot < submarine.getFirstExtraHoldSlot(); slot++) {
            int cell = slot - submarine.getFirstModuleSlot();
            this.addSlot(new ModuleSlot(submarine, slot,
                    MODULE_PANEL_X + 8 + cell % MODULE_COLUMNS * SLOT_SIZE, 8 + cell / MODULE_COLUMNS * SLOT_SIZE));
        }

        for (int slot = submarine.getFirstExtraHoldSlot(); slot < submarine.getFirstArmSlot(); slot++) {
            this.addSlot(new HoldSlot(slot, slot - submarine.getFirstExtraHoldSlot(), 1));
        }

        for (int arm = 0; arm < submarine.getArmSlots(); arm++) {
            this.addSlot(new ModuleSlot(submarine, submarine.getFirstArmSlot() + arm, ARM_PANEL_X + 8 + arm * SLOT_SIZE, 8));
        }

        this.addPlayerSlots(playerInventory, holdBottom() + PLAYER_INVENTORY_GAP + 1);
    }

    public static SubmarineInventoryMenu fromNetwork(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        return new SubmarineInventoryMenu(containerId, playerInventory, (Submarine) playerInventory.player.level().getEntity(buffer.readVarInt()));
    }

    public static int batteryCellX(int slot, int batteries) {
        return BATTERY_AREA_X + slot * BATTERY_AREA_WIDTH / batteries;
    }

    public static int batterySlotX(int slot, int batteries) {
        return batteryCellX(slot, batteries) + (BATTERY_AREA_WIDTH / batteries - SLOT_SIZE) / 2;
    }

    public Submarine getSubmarine() {
        return submarine;
    }

    public int getHoldPage() {
        return submarine.hasExtraHold() ? holdPage : 0;
    }

    public void setHoldPage(int page) {
        this.holdPage = page;
    }

    public int holdBottom() {
        return HOLD_Y + submarine.getHoldRows() * SLOT_SIZE;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id < 0 || id >= HOLD_PAGES || !submarine.hasExtraHold()) return false;
        setHoldPage(id);
        return true;
    }

    @Override
    protected void storeFromPlayer(ItemStack stack) {
        fillSlots(stack, submarine.getFirstArmSlot(), submarine.getFirstArmSlot() + submarine.getArmSlots());
        fillSlots(stack, submarine.getFirstModuleSlot(), submarine.getFirstExtraHoldSlot());
        fillSlots(stack, 0, submarine.getBatteryCount());
        storeInHold(stack, getHoldPage());
        storeInHold(stack, HOLD_PAGES - 1 - getHoldPage());
    }

    private void storeInHold(ItemStack stack, int page) {
        if (page == 0) fillSlots(stack, submarine.getBatteryCount(), submarine.getFirstModuleSlot());
        else fillSlots(stack, submarine.getFirstExtraHoldSlot(), submarine.getFirstArmSlot());
    }

    @Override
    public boolean stillValid(Player player) {
        return submarine.isAlive() && submarine.hasPassenger(player);
    }

    private class HoldSlot extends SlotItemHandler {

        private final int page;

        HoldSlot(int index, int cell, int page) {
            super(submarine.getInventory(), index, 8 + cell % Submarine.HOLD_COLUMNS * SLOT_SIZE, HOLD_Y + 1 + cell / Submarine.HOLD_COLUMNS * SLOT_SIZE);
            this.page = page;
        }

        @Override
        public boolean isActive() {
            return getHoldPage() == page;
        }
    }

    private static class ModuleSlot extends SlotItemHandler {

        private final Submarine submarine;

        ModuleSlot(Submarine submarine, int index, int x, int y) {
            super(submarine.getInventory(), index, x, y);
            this.submarine = submarine;
        }

        @Override
        public boolean mayPickup(Player player) {
            return submarine.canRemoveModule(this.getSlotIndex()) && super.mayPickup(player);
        }

        @Override
        public void setByPlayer(ItemStack stack) {
            super.setByPlayer(stack);
            if (!stack.isEmpty()) submarine.playSound(OWSounds.SUBMARINE_AMELIORATION.get(), 1.0f, 2.0f);
        }
    }

    private static class BatterySlot extends SlotItemHandler {

        private final Submarine submarine;

        BatterySlot(Submarine submarine, int index, int x, int y) {
            super(submarine.getInventory(), index, x, y);
            this.submarine = submarine;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            submarine.playSound(SoundEvents.HORSE_SADDLE, 1.0f, 2.0f);
        }
    }
}
