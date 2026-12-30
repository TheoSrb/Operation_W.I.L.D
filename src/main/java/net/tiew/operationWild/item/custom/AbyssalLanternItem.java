package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class AbyssalLanternItem extends Item {

    public AbyssalLanternItem(Properties properties) {
        super(properties);
    }

    public static boolean isLit(LivingEntity living) {
        return living.getMainHandItem().getItem() instanceof AbyssalLanternItem || living.getOffhandItem().getItem() instanceof AbyssalLanternItem;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ow.abyssal_lantern").withStyle(ChatFormatting.GRAY));
    }
}
