package net.tiew.operationWild.item.custom;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.entity.animals.flying.ToucanEntity;
import net.tiew.operationWild.item.OWItems;

public class CondorGliderItem extends Item {

    public static final float OPENING_FALL = 1.6f;
    public static final double SINK = 0.11;
    public static final double DRIFT_SPEED = 0.1;
    public static final double FORWARD_SPEED = 0.34;
    public static final double SIDE_SPEED = 0.16;
    public static final double STEERING = 0.12;
    public static final double SINK_RESPONSE = 0.25;
    public static final int WEAR_INTERVAL_TICKS = 20;

    public CondorGliderItem(Properties properties) {
        super(properties);
    }

    public static ItemStack held(Player player) {
        if (player.getMainHandItem().getItem() instanceof CondorGliderItem) return player.getMainHandItem();
        if (player.getOffhandItem().getItem() instanceof CondorGliderItem) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    public static boolean isOpen(ItemStack stack) {
        return Boolean.TRUE.equals(stack.get(OWDataComponentTypes.GLIDER_OPEN.get()));
    }

    public static boolean canGlide(Player player) {
        return player.isAlive() && !player.onGround() && !player.isInWater() && !player.isInLava() && !player.isPassenger()
                && !player.isFallFlying() && !player.getAbilities().flying && !player.onClimbable() && !player.isSpectator()
                && !player.isShiftKeyDown() && !player.isSleeping() && !held(player).isEmpty() && !player.getCooldowns().isOnCooldown(held(player).getItem()) && ToucanEntity.carriedOn(player) == null;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide() || !isOpen(stack)) return;
        if (entity instanceof Player player && held(player) == stack && canGlide(player)) return;
        stack.remove(OWDataComponentTypes.GLIDER_OPEN.get());
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (!entity.level().isClientSide() && isOpen(stack)) stack.remove(OWDataComponentTypes.GLIDER_OPEN.get());
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(OWItems.CONDOR_FEATHER.get());
    }
}
