package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.tiew.operationWild.block.OWBlocks;

public class AbyssalTendonBlock extends RotatedPillarBlock {
    public static final IntegerProperty TILE_X = IncandescentRockBlock.TILE_X;
    public static final IntegerProperty TILE_Y = IncandescentRockBlock.TILE_Y;
    public static final IntegerProperty TILE_Z = IncandescentRockBlock.TILE_Z;
    private static final int HEARTBEAT_CHANCE = 1600;

    public AbyssalTendonBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(TILE_X, 0).setValue(TILE_Y, 0).setValue(TILE_Z, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TILE_X, TILE_Y, TILE_Z);
    }

    public static BlockState at(BlockPos pos, Direction.Axis axis) {
        return OWBlocks.ABYSSAL_TENDON.get().defaultBlockState().setValue(AXIS, axis).setValue(TILE_X, Math.floorMod(pos.getX(), AbyssMistBlock.TILES))
                .setValue(TILE_Y, Math.floorMod(pos.getY(), AbyssMistBlock.TILES)).setValue(TILE_Z, Math.floorMod(pos.getZ(), AbyssMistBlock.TILES));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return at(context.getClickedPos(), context.getClickedFace().getAxis());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(HEARTBEAT_CHANCE) != 0) return;
        level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 0.6F, 0.6F + random.nextFloat() * 0.15F, false);
    }
}
