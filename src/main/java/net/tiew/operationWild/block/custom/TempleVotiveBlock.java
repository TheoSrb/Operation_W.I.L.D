package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TempleVotiveBlock extends Block {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final int LIGHT = 12;
    private static final int SISTERS_ACROSS = 56;
    private static final int SISTERS_HIGH = 10;
    private static final int GATE_ACROSS = 56;
    private static final int GATE_HIGH = 20;
    private static final VoxelShape SHAPE = Shapes.or(Block.box(6.0, 0.0, 6.0, 10.0, 8.0, 10.0), Block.box(4.0, 0.0, 4.0, 12.0, 2.0, 12.0), Block.box(3.0, 8.0, 3.0, 13.0, 13.0, 13.0));

    public TempleVotiveBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        level.addParticle(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 0.0, 0.01, 0.0);
        level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 0.0, 0.03, 0.0);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        boolean flame = TempleNight.kindles(stack);
        if (!flame || state.getValue(LIT)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level instanceof ServerLevel server) kindle(server, pos, state, player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    private static void kindle(ServerLevel level, BlockPos pos, BlockState state, Player player) {
        level.setBlockAndUpdate(pos, state.setValue(LIT, true));
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, 1.1F);
        level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 16, 0.15, 0.2, 0.15, 0.04);
        int all = 0;
        int burning = 0;
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-SISTERS_ACROSS, -SISTERS_HIGH, -SISTERS_ACROSS), pos.offset(SISTERS_ACROSS, SISTERS_HIGH, SISTERS_ACROSS))) {
            BlockState other = level.getBlockState(near);
            if (!(other.getBlock() instanceof TempleVotiveBlock)) continue;
            all++;
            if (other.getValue(LIT)) burning++;
        }
        if (burning < all) player.displayClientMessage(Component.translatable("owquests.temple.votives", burning, all), true);
        else TempleGates.openNearest(level, pos, GATE_ACROSS, GATE_HIGH);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isCreative() || !state.getValue(LIT)) return InteractionResult.PASS;
        if (!level.isClientSide()) level.setBlockAndUpdate(pos, state.setValue(LIT, false));
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
