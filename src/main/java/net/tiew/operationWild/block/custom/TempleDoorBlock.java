package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

import net.tiew.operationWild.block.custom.TempleEmblemBlock.Symbol;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public class TempleDoorBlock extends Block {

    public static final EnumProperty<Motion> MOTION = EnumProperty.create("motion", Motion.class);
    private static final int LARGEST_DOOR = 600;
    static final int FIRST_STEP_TICKS = 16;
    static final int STEP_TICKS = 9;

    public enum Motion implements StringRepresentable {
        STILL("still"),
        RISING("rising"),
        LOWERING("lowering");

        private final String id;

        Motion(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    public TempleDoorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(MOTION, Motion.STILL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MOTION);
    }

    public static void raise(ServerLevel level, BlockPos pos) {
        move(level, pos, Motion.RISING);
    }

    static void lower(ServerLevel level, BlockPos pos) {
        move(level, pos, Motion.LOWERING);
    }

    static boolean isShut(ServerLevel level, BlockPos pos) {
        BlockState door = level.getBlockState(pos);
        if (!(door.getBlock() instanceof TempleDoorBlock)) return false;
        Set<BlockPos> blocks = connected(level, pos);
        return blocks.stream().allMatch(block -> level.getBlockState(block).getValue(MOTION) == Motion.STILL)
                && blocks.stream().anyMatch(block -> blocks.contains(block.above()));
    }

    static Set<BlockPos> connected(ServerLevel level, BlockPos start) {
        BlockState door = level.getBlockState(start);
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(start.immutable());
        seen.add(start.immutable());
        while (!open.isEmpty() && seen.size() < LARGEST_DOOR) {
            BlockPos pos = open.poll();
            for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if (!level.getBlockState(near).is(door.getBlock())) continue;
                BlockPos next = near.immutable();
                if (seen.add(next)) open.add(next);
            }
        }
        return seen;
    }

    private static void move(ServerLevel level, BlockPos start, Motion motion) {
        BlockState door = level.getBlockState(start);
        if (!(door.getBlock() instanceof TempleDoorBlock)) return;
        Set<BlockPos> seen = connected(level, start);
        boolean moved = false;
        for (BlockPos pos : seen) {
            BlockState state = level.getBlockState(pos);
            if (level.getBlockState(pos.below()).is(door.getBlock()) && state.getValue(MOTION) == Motion.STILL) continue;
            if (state.getValue(MOTION) != Motion.STILL) {
                if (state.getValue(MOTION) == motion) continue;
                level.setBlock(pos, state.setValue(MOTION, motion), Block.UPDATE_CLIENTS);
                if (!level.getBlockTicks().hasScheduledTick(pos, door.getBlock())) level.scheduleTick(pos, door.getBlock(), STEP_TICKS);
                moved = true;
                continue;
            }
            if (motion == Motion.RISING && !level.getBlockState(pos.above()).is(door.getBlock())) continue;
            if (motion == Motion.LOWERING && !level.getBlockState(pos.below()).canBeReplaced()) continue;
            level.setBlock(pos, state.setValue(MOTION, motion), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, door.getBlock(), FIRST_STEP_TICKS);
            moved = true;
        }
        if (moved) level.playSound(null, start, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.6F, 0.5F);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState still = state.setValue(MOTION, Motion.STILL);
        switch (state.getValue(MOTION)) {
            case RISING -> {
                BlockPos above = pos.above();
                if (!level.getBlockState(above).is(this)) {
                    level.setBlock(pos, still, Block.UPDATE_CLIENTS);
                    return;
                }
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                level.setBlock(above, state, Block.UPDATE_CLIENTS);
                level.scheduleTick(above, this, STEP_TICKS);
                grind(level, above, still);
            }
            case LOWERING -> {
                BlockPos below = pos.below();
                level.setBlock(pos, still, Block.UPDATE_CLIENTS);
                if (!level.getBlockState(below).canBeReplaced()) return;
                level.setBlock(below, state, Block.UPDATE_ALL);
                level.scheduleTick(below, this, STEP_TICKS);
                grind(level, below, still);
            }
            default -> {
            }
        }
    }

    private void grind(ServerLevel level, BlockPos pos, BlockState still) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, still), pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 6, 0.3, 0.05, 0.3, 0.02);
        if (Math.floorMod(pos.getX() + pos.getZ(), 3) == 0) level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.9F, 0.5F);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isCreative()) {
            if (level instanceof ServerLevel server) {
                Symbol seal = isShut(server, pos) ? TempleGates.seal(server, pos) : null;
                player.displayClientMessage(seal == null ? Component.translatable("owquests.temple.door_by_hand") : Component.translatable("owquests.temple.door_sealed", Component.translatable("owquests.temple.wing_" + seal.getSerializedName())), true);
            }
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            BlockPos lowest = pos;
            while (level.getBlockState(lowest.below()).is(this)) lowest = lowest.below();
            move(server, pos, level.getBlockState(lowest.below()).canBeReplaced() ? Motion.LOWERING : Motion.RISING);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
