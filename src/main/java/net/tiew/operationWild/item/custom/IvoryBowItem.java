package net.tiew.operationWild.item.custom;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.misc.TranquilizerArrow;
import net.tiew.operationWild.item.OWItems;

import java.util.function.Predicate;

public class IvoryBowItem extends BowItem {

    public static final int DRAW_TICKS = 32;
    public static final double DAMAGE_FACTOR = 1.5;
    public static final int FRACTURE_TICKS = 60;
    public static final int FRACTURE_REST_TICKS = 200;

    public IvoryBowItem(Properties properties) {
        super(properties);
    }

    public static float drawProgress(ItemStack stack, LivingEntity entity) {
        return (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / (float) DRAW_TICKS;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        int duration = this.getUseDuration(stack, entity);
        int drawn = (duration - timeLeft) * MAX_DRAW_DURATION / DRAW_TICKS;
        super.releaseUsing(stack, level, entity, duration - drawn);
    }

    @Override
    public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectileStack, ItemStack weaponStack) {
        if (!(arrow instanceof TranquilizerArrow)) arrow.setBaseDamage(arrow.getBaseDamage() * DAMAGE_FACTOR);
        return arrow;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return ARROW_ONLY.or(stack -> stack.is(OWTags.Items.IVORY_BOW_ARROWS));
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(OWItems.TUSK.get()) || super.isValidRepairItem(toRepair, repair);
    }
}
