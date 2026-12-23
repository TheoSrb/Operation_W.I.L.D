package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;
import net.tiew.operationWild.block.OWBlocks;
import org.jetbrains.annotations.Nullable;

public class OWFlammableRotatedPillarBlock extends RotatedPillarBlock {

    public OWFlammableRotatedPillarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return true;
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 5;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 5;
    }

    @Override
    public @Nullable BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility itemAbility, boolean simulate) {
        if (context.getItemInHand().getItem() instanceof AxeItem) {
            if (state.is(OWBlocks.REDWOOD_LOG.get())) {
                return OWBlocks.STRIPPED_REDWOOD_LOG.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.REDWOOD_WOOD.get())) {
                return OWBlocks.STRIPPED_REDWOOD_WOOD.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.EBONY_LOG.get())) {
                return OWBlocks.STRIPPED_EBONY_LOG.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.EBONY_WOOD.get())) {
                return OWBlocks.STRIPPED_EBONY_WOOD.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.CYPRESS_LOG.get())) {
                return OWBlocks.STRIPPED_CYPRESS_LOG.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.CYPRESS_WOOD.get())) {
                return OWBlocks.STRIPPED_CYPRESS_WOOD.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.BAOBAB_LOG.get())) {
                return OWBlocks.STRIPPED_BAOBAB_LOG.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.BAOBAB_WOOD.get())) {
                return OWBlocks.STRIPPED_BAOBAB_WOOD.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.PINE_LOG.get())) {
                return OWBlocks.STRIPPED_PINE_LOG.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.PINE_WOOD.get())) {
                return OWBlocks.STRIPPED_PINE_WOOD.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.LARCH_LOG.get())) {
                return OWBlocks.STRIPPED_LARCH_LOG.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.LARCH_WOOD.get())) {
                return OWBlocks.STRIPPED_LARCH_WOOD.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.PALM_LOG.get())) {
                return OWBlocks.STRIPPED_PALM_LOG.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.PALM_WOOD.get())) {
                return OWBlocks.STRIPPED_PALM_WOOD.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.WILLOW_LOG.get())) {
                return OWBlocks.STRIPPED_WILLOW_LOG.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            } else if (state.is(OWBlocks.WILLOW_WOOD.get())) {
                return OWBlocks.STRIPPED_WILLOW_WOOD.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS));
            }
        }
        return super.getToolModifiedState(state, context, itemAbility, simulate);
    }
}
