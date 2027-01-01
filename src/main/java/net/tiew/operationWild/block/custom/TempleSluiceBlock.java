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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class TempleSluiceBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<TempleSluiceBlock> CODEC = simpleCodec(TempleSluiceBlock::new);
    public static final IntegerProperty MARK = IntegerProperty.create("mark", 0, 31);
    public static final BooleanProperty TURNED = BooleanProperty.create("turned");
    public static final BooleanProperty SEALING = BooleanProperty.create("sealing");
    private static final int DEEPEST = 14;
    private static final int FOOT = DEEPEST - 2;

    public TempleSluiceBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(MARK, FOOT).setValue(TURNED, false).setValue(SEALING, false));
    }

    @Override
    protected MapCodec<TempleSluiceBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MARK, TURNED, SEALING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    public static int waterLine(BlockPos pos, BlockState state) {
        return pos.getY() + state.getValue(MARK) - DEEPEST;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            if (player.isCreative() && player.isSecondaryUseActive()) {
                BlockState next = state.cycle(MARK);
                level.setBlockAndUpdate(pos, next);
                player.displayClientMessage(Component.translatable("owquests.temple.sluice_mark", waterLine(pos, next) - pos.getY()), true);
            } else if (TempleTide.turn(server, pos, waterLine(pos, state), state.getValue(SEALING))) {
                level.setBlock(pos, state.cycle(TURNED), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.4F, 0.5F);
            } else {
                level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.8F, 0.6F);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
