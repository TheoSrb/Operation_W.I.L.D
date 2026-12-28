package net.tiew.operationWild.item.custom;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.entity.misc.PrimitiveLassoEntity;
import net.tiew.operationWild.sound.OWSounds;

public class PrimitiveLassoItem extends Item {

    public static final int MIN_WHIRL_TICKS = 8;
    public static final int FULL_WHIRL_TICKS = 24;
    private static final int WHOOSH_INTERVAL = 9;
    private static final int COOLDOWN_TICKS = 10;

    public PrimitiveLassoItem(Properties properties) {
        super(properties);
    }

    public static float power(float ticks) {
        return Mth.clamp((ticks - MIN_WHIRL_TICKS) / (FULL_WHIRL_TICKS - MIN_WHIRL_TICKS), 0f, 1f);
    }

    public static boolean isUsing(LivingEntity living) {
        return living.isUsingItem() && living.getUseItem().getItem() instanceof PrimitiveLassoItem;
    }

    public static boolean isWhirling(Player player) {
        return isUsing(player) && PrimitiveLassoEntity.activeOf(player) == null;
    }

    public static boolean isCarried(Player player) {
        return player.getMainHandItem().getItem() instanceof PrimitiveLassoItem || player.getOffhandItem().getItem() instanceof PrimitiveLassoItem;
    }

    public static InteractionHand carryingHand(Player player) {
        return player.getMainHandItem().getItem() instanceof PrimitiveLassoItem ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        PrimitiveLassoEntity lasso = PrimitiveLassoEntity.activeOf(player);
        if (lasso != null) {
            if (!lasso.isHolding()) return InteractionResultHolder.fail(stack);
            if (player.isSecondaryUseActive()) {
                if (!level.isClientSide) lasso.letGo();
                player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remaining) {
        if (level.isClientSide || !(living instanceof Player player) || PrimitiveLassoEntity.activeOf(player) != null) return;
        int ticks = this.getUseDuration(stack, living) - remaining;
        if (ticks % WHOOSH_INTERVAL != 2) return;
        level.playSound(null, player.getX(), player.getEyeY() + 0.8, player.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, SoundSource.PLAYERS,
                0.45f, 0.75f + 0.35f * power(ticks));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (level.isClientSide || !(living instanceof Player player) || PrimitiveLassoEntity.activeOf(player) != null) return;
        int ticks = this.getUseDuration(stack, living) - timeLeft;
        if (ticks < MIN_WHIRL_TICKS) return;

        level.addFreshEntity(new PrimitiveLassoEntity(level, player, power(ticks)));
        level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), OWSounds.CHAMELEON_TONGUE_SHOT.get(), SoundSource.PLAYERS, 0.8f, 0.9f);
        player.awardStat(Stats.ITEM_USED.get(this));
        player.swing(player.getUsedItemHand(), true);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity living) {
        return 72000;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}
