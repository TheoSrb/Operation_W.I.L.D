package net.tiew.operationWild.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.tiew.operationWild.block.custom.TempleEmblemBlock.Symbol;

public class TempleLeverBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<TempleLeverBlock> CODEC = simpleCodec(TempleLeverBlock::new);
    public static final EnumProperty<Symbol> SYMBOL = TempleEmblemBlock.SYMBOL;
    public static final BooleanProperty PULLED = BooleanProperty.create("pulled");
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public TempleLeverBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SYMBOL, Symbol.WATER).setValue(PULLED, false));
    }

    @Override
    protected MapCodec<TempleLeverBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SYMBOL, PULLED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        boolean tuning = player.isCreative() && (player.isShiftKeyDown() || state.getValue(PULLED));
        if (!tuning && state.getValue(PULLED)) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            BlockState next = !tuning ? state.setValue(PULLED, true) : state.getValue(PULLED) ? state.setValue(PULLED, false) : state.cycle(SYMBOL);
            level.setBlockAndUpdate(pos, next);
            level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.9F, 0.5F);
            if (tuning) player.displayClientMessage(Component.translatable("owquests.temple.wing_" + next.getValue(SYMBOL).getSerializedName()), true);
            else TempleAwakening.start(server, pos, next.getValue(SYMBOL));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
