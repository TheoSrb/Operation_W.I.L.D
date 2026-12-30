package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.entity.misc.GrapplingHookEntity;
import net.tiew.operationWild.item.OWItems;

import java.util.List;

public class GrapplingHookItem extends Item {

    private static final int COOLDOWN_TICKS = 12;

    public GrapplingHookItem(Properties properties) {
        super(properties);
    }

    public static boolean isCarried(Player player) {
        return player.getMainHandItem().getItem() instanceof GrapplingHookItem || player.getOffhandItem().getItem() instanceof GrapplingHookItem;
    }

    public static InteractionHand carryingHand(Player player) {
        return player.getMainHandItem().getItem() instanceof GrapplingHookItem ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isPassenger()) return InteractionResultHolder.fail(stack);
        GrapplingHookEntity hook = GrapplingHookEntity.activeOf(player);
        if (hook != null) {
            if (!hook.isAnchored()) return InteractionResultHolder.fail(stack);
            hook.letGo();
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!level.isClientSide) {
            level.addFreshEntity(new GrapplingHookEntity(level, player));
            level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 0.8f, 0.7f);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack material) {
        return material.is(OWItems.HOOKED_TENTACLE.get());
    }

    @Override
    public int getEnchantmentValue() {
        return 6;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ow.grappling_hook").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.ow.grappling_hook.release").withStyle(ChatFormatting.GRAY));
    }
}
