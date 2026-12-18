package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.entity.resurrection.OWRitualRules;

import java.util.List;
import java.util.function.Consumer;

public class ResurrectionAmuletItem extends OWArmorItem {

    public ResurrectionAmuletItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    private static boolean ritualWear;

    public static void wearOut(ItemStack stack, LivingEntity wearer) {
        ritualWear = true;
        try {
            stack.hurtAndBreak(OWRitualRules.AMULET_WEAR, wearer, EquipmentSlot.CHEST);
        } finally {
            ritualWear = false;
        }
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<Item> onBroken) {
        return ritualWear ? amount : 0;
    }

    public static int ritualsLeft(ItemStack stack) {
        if (!stack.isDamageableItem()) return Integer.MAX_VALUE;
        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        return Math.max(0, (remaining + OWRitualRules.AMULET_WEAR - 1) / OWRitualRules.AMULET_WEAR);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (level.isClientSide) net.tiew.operationWild.client.OWClientHooks.openResurrectionAmulet(null);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int left = ritualsLeft(stack);
        if (left != Integer.MAX_VALUE) {
            tooltip.add(Component.translatable("tooltip.ow.amulet_uses", left).withStyle(left <= 1 ? ChatFormatting.GOLD : ChatFormatting.AQUA));
        }
        tooltip.add(Component.translatable("tooltip.ow.amulet_hint").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
