package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.tiew.operationWild.entity.misc.SeaTitanArm;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SeaTitanArmItem extends Item {

    private final SeaTitanArm arm;

    public SeaTitanArmItem(SeaTitanArm arm, Properties properties) {
        super(properties);
        this.arm = arm;
    }

    @Nullable
    public static SeaTitanArm armOf(ItemStack stack) {
        return stack.getItem() instanceof SeaTitanArmItem item ? item.arm : null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("submarine.arm." + arm.id()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("entity.ow.seatitan").withStyle(ChatFormatting.GRAY));
    }
}
