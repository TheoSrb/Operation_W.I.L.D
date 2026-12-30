package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

public class SeaBugWreckBlock extends SeaTitanWreckBlock {

    private final Supplier<Item> part;

    public SeaBugWreckBlock(Properties properties, Supplier<Item> part, double halfWidth, double height, double halfDepth) {
        super(properties, halfWidth, height, halfDepth);
        this.part = part;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            ItemStack stack = new ItemStack(part.get());
            if (!player.getInventory().add(stack)) player.drop(stack, false);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlockAndUpdate(pos, state.getFluidState().createLegacyBlock());
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
