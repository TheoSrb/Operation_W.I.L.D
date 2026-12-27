package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.tiew.operationWild.block.OWBlocks;

public class IncandescentRockBlock extends Block {
    public static final IntegerProperty TILE_X = AbyssMistBlock.TILE_X;
    public static final IntegerProperty TILE_Y = IntegerProperty.create("tile_y", 0, AbyssMistBlock.TILES - 1);
    public static final IntegerProperty TILE_Z = AbyssMistBlock.TILE_Z;

    public IncandescentRockBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(TILE_X, 0).setValue(TILE_Y, 0).setValue(TILE_Z, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TILE_X, TILE_Y, TILE_Z);
    }

    public static BlockState at(int x, int y, int z) {
        return OWBlocks.INCANDESCENT_ROCK.get().defaultBlockState().setValue(TILE_X, Math.floorMod(x, AbyssMistBlock.TILES))
                .setValue(TILE_Y, Math.floorMod(y, AbyssMistBlock.TILES)).setValue(TILE_Z, Math.floorMod(z, AbyssMistBlock.TILES));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        return at(pos.getX(), pos.getY(), pos.getZ());
    }
}
