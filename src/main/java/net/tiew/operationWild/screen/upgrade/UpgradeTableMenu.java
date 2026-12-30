package net.tiew.operationWild.screen.upgrade;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.misc.SubmarineModule;
import net.tiew.operationWild.item.custom.SubmarineModuleItem;
import net.tiew.operationWild.item.custom.UpgradeSchematicItem;
import net.tiew.operationWild.screen.OWMenuRegister;
import org.jetbrains.annotations.Nullable;

public class UpgradeTableMenu extends AbstractContainerMenu {

    public static final int SCHEMATIC_X = 9;
    public static final int SCHEMATIC_Y = 20;
    public static final int INVENTORY_X = 8;
    public static final int INVENTORY_Y = 106;
    public static final int HOTBAR_Y = 164;
    public static final int CRAFT_BUTTON = 0;
    private static final int SCHEMATIC_SLOT = 36;

    private final ContainerLevelAccess access;
    private final Container schematic = new SimpleContainer(1);

    public UpgradeTableMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public UpgradeTableMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(OWMenuRegister.UPGRADE_TABLE_MENU.get(), containerId);
        this.access = access;
        for (int slot = 0; slot < 27; slot++) {
            this.addSlot(new Slot(inventory, slot + 9, INVENTORY_X + slot % 9 * 18, INVENTORY_Y + slot / 9 * 18));
        }
        for (int slot = 0; slot < 9; slot++) {
            this.addSlot(new Slot(inventory, slot, INVENTORY_X + slot * 18, HOTBAR_Y));
        }
        this.addSlot(new Slot(schematic, 0, SCHEMATIC_X, SCHEMATIC_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return UpgradeSchematicItem.moduleOf(stack) != null;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
    }

    @Nullable
    public SubmarineModule module() {
        return UpgradeSchematicItem.moduleOf(schematic.getItem(0));
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        SubmarineModule module = module();
        if (id != CRAFT_BUTTON || module == null) return false;
        if (!player.isCreative() && !UpgradeRecipes.isAffordable(module, player.getInventory())) return false;
        access.execute((level, pos) -> {
            if (!player.isCreative()) UpgradeRecipes.consume(module, player.getInventory());
            player.getInventory().placeItemBackInInventory(SubmarineModuleItem.iconOf(module));
            OWAdvancementAwards.grant(player, OWAdvancements.DEEP_TINKERER);
            level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
        });
        return true;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> this.clearContainer(player, schematic));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;
        if (index == SCHEMATIC_SLOT) moved = this.moveItemStackTo(stack, 0, SCHEMATIC_SLOT, false);
        else moved = this.moveItemStackTo(stack, SCHEMATIC_SLOT, SCHEMATIC_SLOT + 1, false)
                || (index < 27 ? this.moveItemStackTo(stack, 27, SCHEMATIC_SLOT, false) : this.moveItemStackTo(stack, 0, 27, false));
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return AbstractContainerMenu.stillValid(access, player, OWBlocks.SUBMARINE_UPGRADE_TABLE.get());
    }
}
