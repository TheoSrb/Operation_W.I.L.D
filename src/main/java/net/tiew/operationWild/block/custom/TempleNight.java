package net.tiew.operationWild.block.custom;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.tiew.operationWild.item.custom.AdventurerTorchEvents;

public final class TempleNight {

    private static final int BRIGHT_ENOUGH = 7;

    private TempleNight() {
    }

    public static boolean carriesLight(LivingEntity entity) {
        return shines(entity.getItemInHand(InteractionHand.MAIN_HAND)) || shines(entity.getItemInHand(InteractionHand.OFF_HAND));
    }

    static boolean kindles(ItemStack stack) {
        return stack.is(Items.TORCH) || stack.is(Items.SOUL_TORCH) || stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE) || AdventurerTorchEvents.isTorch(stack);
    }

    private static boolean shines(ItemStack stack) {
        return stack.is(Items.LAVA_BUCKET) || AdventurerTorchEvents.isTorch(stack) || stack.getItem() instanceof BlockItem item && item.getBlock().defaultBlockState().getLightEmission() >= BRIGHT_ENOUGH;
    }
}
