package net.tiew.operationWild.entity.misc;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.item.OWItems;

public class PrimitiveJavelinEntity extends PrimitiveSpearProjectileEntity {

    private static final float THROWN_DAMAGE = 6.0f;
    private static final float WATER_INERTIA = 0.98f;
    private static final double WATER_GRAVITY = 0.015;
    private static final float BREAK_CHANCE = 0.25f;
    private static final int VENOM_TICKS = 160;
    private static final int VENOM_AMPLIFIER = 2;

    public PrimitiveJavelinEntity(EntityType<? extends PrimitiveJavelinEntity> type, Level level) {
        super(type, level);
    }

    public PrimitiveJavelinEntity(Level level, LivingEntity thrower, ItemStack stack) {
        super(OWEntityRegistry.PRIMITIVE_JAVELIN.get(), level, thrower, stack);
    }

    @Override
    protected float getThrownDamage() {
        return THROWN_DAMAGE;
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        if (!this.level().isClientSide) {
            target.addEffect(new MobEffectInstance(OWEffects.VENOM_EFFECT.getDelegate(), VENOM_TICKS, VENOM_AMPLIFIER), this.getEffectSource());
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (this.level().isClientSide || this.random.nextFloat() >= BREAK_CHANCE) return;
        this.playSound(SoundEvents.ITEM_BREAK, 0.7f, 1.1f);
        this.discard();
    }

    @Override
    protected float getWaterInertia() {
        return WATER_INERTIA;
    }

    @Override
    protected double getDefaultGravity() {
        return this.isInWater() ? WATER_GRAVITY : super.getDefaultGravity();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(OWItems.PRIMITIVE_JAVELIN.get());
    }
}
