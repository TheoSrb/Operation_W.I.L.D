package net.tiew.operationWild.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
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
import net.tiew.operationWild.block.entity.TempleDenBlockEntity;
import org.jetbrains.annotations.Nullable;

public class TempleDenBlock extends BaseEntityBlock {

    public static final MapCodec<TempleDenBlock> CODEC = simpleCodec(TempleDenBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Beast> BEAST = EnumProperty.create("beast", Beast.class);
    public static final EnumProperty<Sleep> SLEEP = EnumProperty.create("sleep", Sleep.class);
    public static final BooleanProperty ARENA = BooleanProperty.create("arena");

    public enum Beast implements StringRepresentable {
        CENTIPEDE("centipede"),
        PRAYING_MANTIS("praying_mantis"),
        KOMODO_DRAGON("komodo_dragon"),
        CROCODILE("crocodile"),
        EMPEROR_SCORPION("emperor_scorpion");

        private final String id;

        Beast(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    public enum Sleep implements StringRepresentable {
        DEEP("deep"),
        LIGHT("light"),
        EMPTY("empty");

        private final String id;

        Sleep(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    public TempleDenBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(BEAST, Beast.CENTIPEDE).setValue(SLEEP, Sleep.DEEP).setValue(ARENA, false));
    }

    @Override
    protected MapCodec<TempleDenBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BEAST, SLEEP, ARENA);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TempleDenBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, OWBlockEntities.TEMPLE_DEN.get(), TempleDenBlockEntity::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isCreative()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            BlockState next = (player.isShiftKeyDown() ? state.cycle(ARENA) : state.cycle(BEAST)).setValue(SLEEP, Sleep.DEEP);
            level.setBlockAndUpdate(pos, next);
            if (level.getBlockEntity(pos) instanceof TempleDenBlockEntity den) den.forget();
            player.displayClientMessage(Component.translatable(next.getValue(ARENA) ? "owquests.temple.den_arena" : "owquests.temple.den_sleeper", Component.translatable("entity.ow." + next.getValue(BEAST).getSerializedName())), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
