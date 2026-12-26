package net.tiew.operationWild.screen.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.item.custom.ElephantSaddle;
import net.tiew.operationWild.screen.OWMenuRegister;

import java.util.ArrayList;
import java.util.List;

public class OWInventoryMenu extends AbstractContainerMenu {

    private OWEntity entity;

    private boolean itemIsMeat(ItemStack item) {
        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.SlothEntity) return item.is(net.tiew.operationWild.core.OWTags.Items.SLOTH_FOOD);
        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity) return item.is(net.tiew.operationWild.core.OWTags.Items.ORANGUTAN_FOOD);
        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.FennecEntity) return item.is(net.tiew.operationWild.core.OWTags.Items.FENNEC_FOOD);
        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.MoleEntity) return item.is(net.tiew.operationWild.core.OWTags.Items.MOLE_FOOD) || item.is(ItemTags.MEAT);
        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity) return item.is(net.tiew.operationWild.core.OWTags.Items.PRAYING_MANTIS_FOOD) || item.is(ItemTags.MEAT);
        if (entity.isOmnivorous()) {
            return item.is(ItemTags.MEAT) || item.is(ItemTags.FISHES) || item.is(Tags.Items.FOODS_VEGETABLE) || item.is(Tags.Items.FOODS_FRUIT);
        }
        return entity.isCarnivorous() ? (item.is(ItemTags.MEAT) || item.is(ItemTags.FISHES)) : (item.is(Tags.Items.FOODS_VEGETABLE) || item.is(Tags.Items.FOODS_FRUIT));
    }

    public OWInventoryMenu(int containerId, Inventory playerInventory, IItemHandler dataInventory) {
        super(OWMenuRegister.OW_INVENTORY_MENU.get(), containerId);
        entity = net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity.resolveControlledEntity(playerInventory.player);
        if (entity == null) return;


        this.addSlot(new SlotItemHandler(dataInventory, 0, 6, 18) {
            public boolean mayPlace(ItemStack itemStack) {
                return entity.requiresSaddleToRide() && (itemStack.is(chooseSaddleWithEntity(entity)) || entity.isPlatformItem(itemStack)) && !this.hasItem();
            }
            public boolean isActive() {
                return entity.requiresSaddleToRide();
            }

            public boolean mayPickup(Player player) {
                entity.flushPlatform();
                return super.mayPickup(player);
            }

            public void setChanged() {
                super.setChanged();
                boolean platform = entity.isPlatformItem(this.getItem());
                boolean saddled = !this.getItem().isEmpty() && (this.getItem().is(chooseSaddleWithEntity(entity)) || platform);
                entity.setSaddle(saddled);
                if (platform != entity.hasPlatform()) entity.setPlatformEquipped(platform, this.getItem());
                entity.onSaddleEquipped(saddled ? this.getItem() : ItemStack.EMPTY);
                entity.playSound(SoundEvents.HORSE_ARMOR, 0.5F, 1.0F);
            }
        });

        this.addSlot(new SlotItemHandler(dataInventory, 1, 6, entity.requiresSaddleToRide() ? 36 : 18) {
            public boolean mayPlace(ItemStack itemStack) {
                return itemIsMeat(itemStack);
            }
            public boolean isActive() {
                return true;
            }

            public void setChanged() {
                super.setChanged();
                if (itemIsMeat(this.getItem())) {
                    entity.setFed(true);
                    entity.setItemFood(this.getItem());
                } else {
                    entity.setFed(false);
                    entity.setItemFood(ItemStack.EMPTY);
                }
            }
        });

        // 3e slot (sous le slot nourriture) — gants de boxe, kangourou uniquement.
        if (entity instanceof KangarooEntity kangaroo) {
            this.addSlot(new SlotItemHandler(dataInventory, 2, 6, 54) {
                public boolean mayPlace(ItemStack itemStack) {
                    return itemStack.is(OWItems.BOXING_GLOVES.get()) && !this.hasItem();
                }
                public boolean isActive() {
                    return true;
                }

                public void setChanged() {
                    super.setChanged();
                    kangaroo.setWearingBoxingGloves(this.getItem().is(OWItems.BOXING_GLOVES.get()));
                    entity.playSound(SoundEvents.HORSE_ARMOR, 0.5F, 1.0F);
                }
            });
        }

        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.SlothEntity) {
            this.addSlot(new SlotItemHandler(dataInventory, net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.AMMO_SLOT, 6, 36) {
                public boolean mayPlace(ItemStack itemStack) {
                    return net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.isMossAmmo(itemStack);
                }
                public boolean isActive() {
                    return true;
                }
            });
        }

        for(int i1 = 0; i1 < 3; ++i1) {
            for(int k1 = 0; k1 < 9; ++k1) {
                this.addSlot(new Slot(playerInventory, k1 + i1 * 9 + 9, 8 + k1 * 18, 102 + i1 * 18 + -18));
            }
        }

        for(int j1 = 0; j1 < 9; ++j1) {
            this.addSlot(new Slot(playerInventory, j1, 8 + j1 * 18, 142));
        }
    }

    public OWInventoryMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new ItemStackHandler(3));
    }

    public Item chooseSaddleWithEntity(OWEntity entity) {
        return entity.acceptSaddle();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int id) {
        return ItemStack.EMPTY;
    }


    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}