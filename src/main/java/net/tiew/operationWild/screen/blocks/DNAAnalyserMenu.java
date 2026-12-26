package net.tiew.operationWild.screen.blocks;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.screen.OWMenuRegister;
import net.tiew.operationWild.screen.OWQuickMoveMenu;

public class DNAAnalyserMenu extends OWQuickMoveMenu {

    private final IItemHandler dataInventory;
    private final Player player;

    // Slot index constants
    public static final int SYRINGE_SLOT = 0;

    public DNAAnalyserMenu(int containerId, Inventory playerInventory, IItemHandler dataInventory) {
        super(OWMenuRegister.DNA_ANALYSER_MENU.get(), containerId);
        this.dataInventory = dataInventory;
        this.player = playerInventory.player;

        // Syringe slot — bottom-left of the content area
        this.addSlot(new SlotItemHandler(dataInventory, 0, 8, 62) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(OWItems.BLOODY_SYRINGE.get());
            }
        });

        this.addPlayerSlots(playerInventory, 84);
    }

    public DNAAnalyserMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new ItemStackHandler(1));
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) {
            // Return syringe to player inventory when the menu is closed
            ItemStack syringe = dataInventory.getStackInSlot(0);
            if (!syringe.isEmpty()) {
                if (!player.addItem(syringe.copy())) {
                    player.drop(syringe.copy(), false);
                }
                if (dataInventory instanceof ItemStackHandler handler) {
                    handler.setStackInSlot(0, ItemStack.EMPTY);
                }
            }
        }
    }
}
