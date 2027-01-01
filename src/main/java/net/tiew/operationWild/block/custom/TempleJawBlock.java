package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public class TempleJawBlock extends Block {

    public static final IntegerProperty LOOK = IntegerProperty.create("look", 0, 3);
    private static final int STEP_TICKS = 9;
    private static final int LIMIT = 512;

    public TempleJawBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LOOK, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LOOK);
    }

    public static void open(ServerLevel level, BlockPos pos) {
        Set<BlockPos> jaw = jaw(level, pos);
        int lowest = jaw.stream().mapToInt(BlockPos::getY).min().orElse(pos.getY());
        int highest = jaw.stream().mapToInt(BlockPos::getY).max().orElse(pos.getY());
        level.playSound(null, pos, SoundEvents.WARDEN_DIG, SoundSource.BLOCKS, 4.0F, 0.4F);
        for (BlockPos part : jaw) level.scheduleTick(part, level.getBlockState(part).getBlock(), 1 + (highest - part.getY()) * STEP_TICKS);
        if (lowest == highest) level.playSound(null, pos, SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 2.0F, 0.4F);
    }

    private static Set<BlockPos> jaw(ServerLevel level, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>(Set.of(start));
        Deque<BlockPos> next = new ArrayDeque<>(seen);
        while (!next.isEmpty() && seen.size() < LIMIT) {
            BlockPos pos = next.poll();
            for (Direction direction : Direction.values()) {
                BlockPos near = pos.relative(direction);
                if (level.getBlockState(near).getBlock() instanceof TempleJawBlock && seen.add(near)) next.add(near);
            }
        }
        return seen;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, 8, 0.4, 0.2, 0.4, 0.05);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isCreative()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) open(server, pos);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
