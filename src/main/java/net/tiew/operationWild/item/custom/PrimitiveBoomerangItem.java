package net.tiew.operationWild.item.custom;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.enchantment.OWEnchantments;
import net.tiew.operationWild.entity.misc.PrimitiveBoomerangEntity;

public class PrimitiveBoomerangItem extends Item {

    public static final int MIN_CHARGE_TICKS = 6;
    public static final int FULL_CHARGE_TICKS = 20;

    public PrimitiveBoomerangItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 8;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity living) {
        return 72000;
    }

    public static float power(int chargeTicks) {
        return Mth.clamp((float) (chargeTicks - MIN_CHARGE_TICKS) / (FULL_CHARGE_TICKS - MIN_CHARGE_TICKS), 0f, 1f);
    }

    public static int reboundLevel(ItemStack stack, Level level) {
        return level.registryAccess().registry(Registries.ENCHANTMENT)
                .flatMap(registry -> registry.getHolder(OWEnchantments.REBOUND))
                .map(holder -> stack.getEnchantments().getLevel(holder))
                .orElse(0);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isTooDamagedToUse(stack)) return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (!(living instanceof Player player)) return;
        int charge = this.getUseDuration(stack, living) - timeLeft;
        if (charge < MIN_CHARGE_TICKS || isTooDamagedToUse(stack)) return;

        if (!level.isClientSide) {
            InteractionHand hand = player.getUsedItemHand();
            int slot = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : Inventory.SLOT_OFFHAND;
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            if (stack.isEmpty()) return;

            float power = power(charge);
            PrimitiveBoomerangEntity boomerang = new PrimitiveBoomerangEntity(level, player, stack.copyWithCount(1), power, slot, player.hasInfiniteMaterials());
            boomerang.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, PrimitiveBoomerangEntity.speedFor(power), 0.5f);
            level.addFreshEntity(boomerang);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.7f, 0.75f + power * 0.15f);
            if (!player.hasInfiniteMaterials()) player.getInventory().removeItem(stack);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    private static boolean isTooDamagedToUse(ItemStack stack) {
        return stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }
}
