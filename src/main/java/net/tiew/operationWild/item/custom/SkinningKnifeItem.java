package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class SkinningKnifeItem extends SwordItem {

    public SkinningKnifeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    public static int bonus(int dropped) {
        return (dropped + 1) / 2;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ow.skinning_knife").withStyle(ChatFormatting.GRAY));
    }
}
