package net.tiew.operationWild.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.entity.TempleHearthBlockEntity;
import org.jetbrains.annotations.Nullable;

public class TempleHearthBlock extends BaseEntityBlock {

    public static final MapCodec<TempleHearthBlock> CODEC = simpleCodec(TempleHearthBlock::new);
    public static final BooleanProperty PASSING = BooleanProperty.create("passing");
    private static final int FIRST_TICKS = 22;
    private static final double TICKS_PER_BLOCK = 1.3;
    private static final int HIGH = 14;
    private static final int BURST = 22;

    public TempleHearthBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PASSING, true));
    }

    public static boolean isLit(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos.above()).getBlock() instanceof BaseFireBlock;
    }

    public static void kindle(ServerLevel level, BlockPos pos) {
        BlockPos above = pos.above();
        if (!level.getBlockState(above).canBeReplaced() || isLit(level, pos)) return;
        level.setBlock(above, BaseFireBlock.getState(level, above), Block.UPDATE_ALL);
        level.sendParticles(ParticleTypes.FLAME, above.getX() + 0.5, above.getY() + 0.3, above.getZ() + 0.5, BURST, 0.3, 0.3, 0.3, 0.05);
        level.sendParticles(ParticleTypes.LAVA, above.getX() + 0.5, above.getY() + 0.3, above.getZ() + 0.5, 3, 0.2, 0.1, 0.2, 0.0);
        level.playSound(null, above, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.8F, 0.6F + level.random.nextFloat() * 0.2F);
    }

    static void spread(ServerLevel level, BlockPos start, int across) {
        for (BlockPos pos : BlockPos.betweenClosed(start.offset(-across, -HIGH, -across), start.offset(across, HIGH, across))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof TempleHearthBlock && !state.getValue(PASSING)) level.scheduleTick(pos.immutable(), state.getBlock(), FIRST_TICKS + (int) (Math.sqrt(pos.distSqr(start)) * TICKS_PER_BLOCK));
        }
    }

    @Override
    protected MapCodec<TempleHearthBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PASSING);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        kindle(level, pos);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TempleHearthBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() || !state.getValue(PASSING) ? null : createTickerHelper(type, OWBlockEntities.TEMPLE_HEARTH.get(), TempleHearthBlockEntity::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isCreative()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            if (isLit(level, pos)) level.removeBlock(pos.above(), false);
            else kindle(server, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
