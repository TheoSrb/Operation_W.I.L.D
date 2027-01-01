package net.tiew.operationWild.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class TempleTotemBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<TempleTotemBlock> CODEC = simpleCodec(TempleTotemBlock::new);
    public static final EnumProperty<Beast> BEAST = EnumProperty.create("beast", Beast.class);
    public static final DirectionProperty PREY = DirectionProperty.create("prey", Direction.Plane.HORIZONTAL);
    private static final int CIRCLE_ACROSS = 14;
    private static final int CIRCLE_HIGH = 4;
    private static final int GATE_ACROSS = 30;
    private static final int GATE_HIGH = 8;

    public enum Beast implements StringRepresentable {
        JAGUAR("jaguar"),
        SERPENT("serpent"),
        CONDOR("condor"),
        CAIMAN("caiman");

        private final String id;

        Beast(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    public TempleTotemBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(BEAST, Beast.JAGUAR).setValue(PREY, Direction.NORTH));
    }

    @Override
    protected MapCodec<TempleTotemBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BEAST, PREY);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (player.isCreative() && player.isShiftKeyDown()) {
            level.setBlockAndUpdate(pos, state.cycle(BEAST).setValue(PREY, state.getValue(FACING)));
            player.displayClientMessage(Component.translatable("owquests.temple.totem_set"), true);
            return InteractionResult.CONSUME;
        }
        if (isSolved(server, pos)) return InteractionResult.CONSUME;
        level.setBlockAndUpdate(pos, state.setValue(FACING, state.getValue(FACING).getClockWise()));
        level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F, 0.6F);
        server.sendParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 20, 0.5, 0.1, 0.5, 0.02);
        if (isSolved(server, pos)) TempleGates.openNearest(server, pos, GATE_ACROSS, GATE_HIGH);
        return InteractionResult.CONSUME;
    }

    private static boolean isSolved(ServerLevel level, BlockPos pos) {
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-CIRCLE_ACROSS, -CIRCLE_HIGH, -CIRCLE_ACROSS), pos.offset(CIRCLE_ACROSS, CIRCLE_HIGH, CIRCLE_ACROSS))) {
            BlockState other = level.getBlockState(near);
            if (other.getBlock() instanceof TempleTotemBlock && other.getValue(FACING) != other.getValue(PREY)) return false;
        }
        return true;
    }
}
