package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.tiew.operationWild.item.OWItems;

import java.util.List;

public class FuelCanItem extends Item {
    public static final int CHARGE = 50;

    public FuelCanItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack can, Slot slot, ClickAction action, Player player) {
        ItemStack battery = slot.getItem();
        if (action != ClickAction.SECONDARY || !battery.is(OWItems.BATTERY.get()) || battery.getDamageValue() <= 0 || !slot.allowModification(player)) return false;
        ItemStack charged = battery.copy();
        charged.setDamageValue(Math.max(0, battery.getDamageValue() - CHARGE));
        slot.set(charged);
        can.shrink(1);
        player.playSound(SoundEvents.BUCKET_EMPTY, 0.7F, 0.8F);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ow.fuel_can", CHARGE).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.ow.fuel_can.use").withStyle(ChatFormatting.DARK_GRAY));
    }
}
