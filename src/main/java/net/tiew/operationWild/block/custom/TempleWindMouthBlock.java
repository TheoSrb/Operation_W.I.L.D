package net.tiew.operationWild.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.custom.TempleWaterMouthBlock.Breath;
import net.tiew.operationWild.block.entity.TempleWindMouthBlockEntity;
import org.jetbrains.annotations.Nullable;

public class TempleWindMouthBlock extends BaseEntityBlock {

    public static final MapCodec<TempleWindMouthBlock> CODEC = simpleCodec(TempleWindMouthBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final EnumProperty<Breath> BREATH = TempleWaterMouthBlock.BREATH;
    public static final BooleanProperty EYES = BooleanProperty.create("eyes");

    public TempleWindMouthBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(BREATH, Breath.PULSE).setValue(EYES, false));
    }

    @Override
    protected MapCodec<TempleWindMouthBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BREATH, EYES);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TempleWindMouthBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, OWBlockEntities.TEMPLE_WIND_MOUTH.get(), TempleWindMouthBlockEntity::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isCreative()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            BlockState next = state.cycle(BREATH).setValue(EYES, false);
            level.setBlockAndUpdate(pos, next);
            player.displayClientMessage(Component.translatable("owquests.temple.wind_mouth_" + next.getValue(BREATH).getSerializedName()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
