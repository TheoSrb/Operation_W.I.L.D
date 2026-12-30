package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.effect.OWEffects;

import java.util.List;

public class ChameleonBalmItem extends Item {

    public static final int DURATION_TICKS = 3600;
    private static final int RUB_TICKS = 32;
    private static final int RUB_SOUND_INTERVAL = 8;

    public ChameleonBalmItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remaining) {
        if (level.isClientSide || remaining % RUB_SOUND_INTERVAL != 4) return;
        level.playSound(null, living.getX(), living.getY(0.6), living.getZ(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 0.5f, 1.3f);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (!level.isClientSide) living.addEffect(new MobEffectInstance(OWEffects.CHAMELEON_BALM, DURATION_TICKS, 0, false, false, true));
        if (living instanceof Player player) player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, living);
        return stack;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BRUSH;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity living) {
        return RUB_TICKS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ow.chameleon_balm").withStyle(ChatFormatting.GRAY));
    }
}
