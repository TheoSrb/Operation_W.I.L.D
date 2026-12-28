package net.tiew.operationWild.item.custom;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.entity.misc.PrimitiveJavelinEntity;

public class PrimitiveJavelinItem extends PrimitiveSpearItem {

    private static final float THROW_SPEED = 2.2f;
    private static final float INACCURACY = 0.4f;

    public PrimitiveJavelinItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public int getEnchantmentValue() {
        return 0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (!(living instanceof Player player)) return;
        if (this.getUseDuration(stack, living) - timeLeft < minChargeTicks(stack, level)) return;

        if (!level.isClientSide) {
            PrimitiveJavelinEntity javelin = new PrimitiveJavelinEntity(level, player, stack.copyWithCount(1));
            javelin.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, THROW_SPEED, INACCURACY);
            if (player.hasInfiniteMaterials()) javelin.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            level.addFreshEntity(javelin);
            level.playSound(null, javelin, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.8f, 1.35f);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
    }
}
