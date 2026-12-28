package net.tiew.operationWild.entity.misc;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.item.custom.CassowarySpearItem;

public class CassowarySpearProjectileEntity extends PrimitiveSpearProjectileEntity {

    private static final float THROWN_DAMAGE = 7.0f;

    public CassowarySpearProjectileEntity(EntityType<? extends CassowarySpearProjectileEntity> type, Level level) {
        super(type, level);
    }

    public CassowarySpearProjectileEntity(Level level, LivingEntity thrower, ItemStack stack) {
        super(OWEntityRegistry.CASSOWARY_SPEAR_PROJECTILE.get(), level, thrower, stack);
    }

    @Override
    protected float getThrownDamage() {
        return THROWN_DAMAGE;
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        if (!this.level().isClientSide) CassowarySpearItem.bleed(target, this.getEffectSource());
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(OWItems.CASSOWARY_SPEAR.get());
    }
}
