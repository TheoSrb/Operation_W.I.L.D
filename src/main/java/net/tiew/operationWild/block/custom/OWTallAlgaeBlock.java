package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;

import java.util.function.Supplier;

public class OWTallAlgaeBlock extends TallSeagrassBlock {
    private final Supplier<? extends Block> small;

    public OWTallAlgaeBlock(Supplier<? extends Block> small, Properties properties) {
        super(properties);
        this.small = small;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Vec3 offset = state.getOffset(level, pos);
        return super.getShape(state, level, pos, context).move(offset.x, offset.y, offset.z);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(this.small.get());
    }
}
