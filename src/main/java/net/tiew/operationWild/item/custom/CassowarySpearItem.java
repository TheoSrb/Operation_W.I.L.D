package net.tiew.operationWild.item.custom;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.misc.CassowarySpearProjectileEntity;
import net.tiew.operationWild.entity.misc.PrimitiveSpearProjectileEntity;
import org.jetbrains.annotations.Nullable;

public class CassowarySpearItem extends PrimitiveSpearItem {

    private static final int BLEED_TICKS = 160;
    private static final int BLEED_AMPLIFIER = 3;

    public CassowarySpearItem(Properties properties) {
        super(properties);
    }

    public static void bleed(LivingEntity target, @Nullable Entity source) {
        target.addEffect(new MobEffectInstance(OWEffects.BLEEDING_EFFECT.getDelegate(), BLEED_TICKS, BLEED_AMPLIFIER), source);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide && target.isAlive()) bleed(target, attacker);
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    protected PrimitiveSpearProjectileEntity createSpear(Level level, Player player, ItemStack stack) {
        return new CassowarySpearProjectileEntity(level, player, stack);
    }
}
