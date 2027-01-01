package net.tiew.operationWild.item.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class AdventurerTorchItem extends Item {

    public AdventurerTorchItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public boolean onDroppedByPlayer(ItemStack stack, Player player) {
        if (player instanceof ServerPlayer server) server.containerMenu.sendAllDataToRemote();
        return false;
    }
}
