package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.quests.story.temple.OWTempleRuns;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public final class TempleEmbers {

    static final int FLOW_TICKS = 4;
    private static final int LONGEST_FALL = 10;
    private static final int BRAZIER_HEIGHT = 3;
    private static final int LARGEST_NETWORK = 2048;
    private static final int BURN_RADIUS = 6;

    private TempleEmbers() {
    }

    static boolean isChannel(BlockState state) {
        return state.getBlock() instanceof TempleChannelBlock;
    }

    static boolean isBrazier(BlockState state) {
        return state.getBlock() instanceof TempleBrazierBlock;
    }

    static boolean isHeart(BlockGetter level, BlockPos pos) {
        return Direction.Plane.HORIZONTAL.stream().allMatch(direction -> isBrazier(level.getBlockState(pos.relative(direction))));
    }

    static boolean joins(BlockGetter level, BlockPos pos, Direction direction) {
        BlockPos side = pos.relative(direction);
        return joins(level.getBlockState(side)) || joins(level.getBlockState(side.above())) || joins(level.getBlockState(side.below()));
    }

    static boolean joins(BlockState state) {
        return isChannel(state) || state.getBlock() instanceof TempleChannelGapBlock;
    }

    static @Nullable BlockPos reach(BlockGetter level, BlockPos pos, Direction direction) {
        BlockPos side = pos.relative(direction);
        if (isChannel(level.getBlockState(side))) return side;
        if (isChannel(level.getBlockState(side.above()))) return side.above();
        BlockPos fall = side;
        for (int i = 0; i < LONGEST_FALL && !level.getBlockState(fall).blocksMotion(); i++) {
            fall = fall.below();
            if (isChannel(level.getBlockState(fall))) return fall;
        }
        return isChannel(level.getBlockState(side.below())) ? side.below() : null;
    }

    static void light(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!isChannel(state) || state.getValue(TempleChannelBlock.LIT)) return;
        level.setBlock(pos, state.setValue(TempleChannelBlock.LIT, true), Block.UPDATE_ALL);
        level.scheduleTick(pos, state.getBlock(), FLOW_TICKS);
        level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 3, 0.2, 0.05, 0.2, 0.01);
        level.playSound(null, pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.5F, 1.2F);
    }

    static void flow(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos next = reach(level, pos, direction);
            if (next != null) light(level, next);
            touch(level, pos.relative(direction));
            touch(level, pos.relative(direction).above());
        }
        touch(level, pos.above());
        for (BlockPos column : columns(pos)) {
            for (int i = 0; i <= BRAZIER_HEIGHT; i++) {
                BlockPos above = column.above(i);
                if (isBrazier(level.getBlockState(above))) kindle(level, above, false);
            }
        }
    }

    private static void touch(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof TempleDoorBlock) TempleDoorBlock.raise(level, pos);
        else if (isPlant(state)) burn(level, pos);
    }

    static boolean isPlant(BlockState state) {
        return state.getBlock() instanceof LeavesBlock || state.getBlock() instanceof VineBlock;
    }

    private static void burn(ServerLevel level, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(start.immutable());
        seen.add(start.immutable());
        while (!open.isEmpty()) {
            BlockPos pos = open.poll();
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (next.closerThan(start, BURN_RADIUS) && isPlant(level.getBlockState(next)) && seen.add(next)) open.add(next);
            }
        }
        TempleBlaze.ignite(level, start.immutable(), seen);
    }

    static boolean kindle(ServerLevel level, BlockPos start, boolean byHand) {
        Set<BlockPos> hearth = hearth(level, start);
        if (level.getBlockState(start).getValue(TempleBrazierBlock.LIT)) return false;
        Set<BlockPos> touching = touching(level, hearth);
        if (!byHand && !isFed(level, touching, null)) return false;
        List<BlockPos> dark = touching.stream().filter(pos -> !level.getBlockState(pos).getValue(TempleChannelBlock.LIT)).toList();
        for (BlockPos pos : hearth) {
            level.setBlock(pos, level.getBlockState(pos).setValue(TempleBrazierBlock.LIT, true), Block.UPDATE_ALL);
            level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 18, 0.3, 0.3, 0.3, 0.06);
        }
        level.playSound(null, start, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, hearth.size() > 1 ? 2.0F : 1.0F, hearth.size() > 1 ? 0.5F : 0.8F);
        if (level.getBlockState(start.below()).getBlock() instanceof TempleEmblemBlock) show(level, start, dark);
        else if (byHand) TempleWelcome.kindled(level, start, touching);
        touching.forEach(pos -> light(level, pos));
        return true;
    }

    private static boolean isFed(BlockGetter level, Set<BlockPos> touching, @Nullable BlockPos coming) {
        int arms = 0;
        int burning = 0;
        Set<BlockPos> counted = new HashSet<>();
        for (BlockPos pos : touching) {
            if (counted.contains(pos)) continue;
            Set<BlockPos> arm = arm(level, pos);
            counted.addAll(arm);
            arms++;
            if (touching.stream().anyMatch(other -> arm.contains(other) && (other.equals(coming) || level.getBlockState(other).getValue(TempleChannelBlock.LIT)))) burning++;
        }
        return burning >= Math.max(1, arms - 1);
    }

    private static void show(ServerLevel level, BlockPos brazier, List<BlockPos> dark) {
        List<BlockPos> way = way(level, dark, pos -> {
            BlockPos bowl = bowlOver(level, pos);
            return bowl != null && hearth(level, bowl).size() > 1;
        });
        boolean last = false;
        List<BlockPos> wayOut = List.of();
        if (!way.isEmpty()) {
            BlockPos end = way.get(way.size() - 1);
            Set<BlockPos> hearth = hearth(level, bowlOver(level, end));
            Set<BlockPos> touching = touching(level, hearth);
            last = hearth.stream().noneMatch(pos -> level.getBlockState(pos).getValue(TempleBrazierBlock.LIT)) && isFed(level, touching, end);
            if (last) wayOut = way(level, touching, pos -> beside(level, pos, state -> state.getBlock() instanceof TempleDoorBlock) != null);
        }
        BlockState emblem = level.getBlockState(brazier.below());
        if (!way.isEmpty()) OWTempleRuns.flame(level, emblem.getValue(TempleEmblemBlock.SYMBOL).ordinal());
        List<BlockPos> sealed = TempleGates.sealedBy(level, brazier, emblem.getValue(TempleEmblemBlock.SYMBOL));
        if (!TempleScenes.fire(level, brazier, way, last, wayOut, sealed)) sealed.forEach(door -> TempleGates.raise(level, door));
    }

    static @Nullable BlockPos bowlOver(BlockGetter level, BlockPos channel) {
        for (BlockPos column : columns(channel)) {
            for (int i = 0; i <= BRAZIER_HEIGHT; i++) if (isBrazier(level.getBlockState(column.above(i)))) return column.above(i);
        }
        return null;
    }

    static @Nullable BlockPos beside(BlockGetter level, BlockPos channel, Predicate<BlockState> wanted) {
        if (wanted.test(level.getBlockState(channel.above()))) return channel.above();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos side = channel.relative(direction);
            if (wanted.test(level.getBlockState(side))) return side;
            if (wanted.test(level.getBlockState(side.above()))) return side.above();
        }
        return null;
    }

    static List<BlockPos> way(BlockGetter level, Collection<BlockPos> starts, Predicate<BlockPos> goal) {
        Map<BlockPos, BlockPos> from = new HashMap<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        for (BlockPos start : starts) {
            from.put(start, start);
            open.add(start);
        }
        while (!open.isEmpty() && from.size() < LARGEST_NETWORK) {
            BlockPos pos = open.poll();
            if (goal.test(pos)) {
                LinkedList<BlockPos> way = new LinkedList<>();
                for (BlockPos step = pos; ; step = from.get(step)) {
                    way.addFirst(step);
                    if (from.get(step).equals(step)) return way;
                }
            }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = reach(level, pos, direction);
                if (next != null && from.putIfAbsent(next, pos) == null) open.add(next);
            }
        }
        return List.of();
    }

    static boolean answersToHand(BlockGetter level, BlockPos pos) {
        return hearth(level, pos).size() == 1 && !(level.getBlockState(pos.below()).getBlock() instanceof TempleEmblemBlock);
    }

    static void smother(ServerLevel level, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(start.immutable());
        seen.add(start.immutable());
        while (!open.isEmpty() && seen.size() < LARGEST_NETWORK) {
            BlockPos pos = open.poll();
            BlockState state = level.getBlockState(pos);
            Set<BlockPos> next = new HashSet<>();
            if (isBrazier(state)) {
                level.setBlock(pos, state.setValue(TempleBrazierBlock.LIT, false), Block.UPDATE_ALL);
                next.addAll(hearth(level, pos));
                next.addAll(touching(level, Set.of(pos)));
            } else {
                level.setBlock(pos, state.setValue(TempleChannelBlock.LIT, false), Block.UPDATE_ALL);
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockPos side = reach(level, pos, direction);
                    if (side != null) next.add(side);
                }
                for (BlockPos column : columns(pos)) {
                    for (int i = 0; i <= BRAZIER_HEIGHT; i++) if (isBrazier(level.getBlockState(column.above(i)))) next.add(column.above(i));
                }
            }
            for (BlockPos other : next) if (seen.add(other.immutable())) open.add(other.immutable());
        }
        level.playSound(null, start, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 0.8F);
    }

    private static BlockPos[] columns(BlockPos pos) {
        return new BlockPos[]{pos, pos.north(), pos.south(), pos.east(), pos.west()};
    }

    static Set<BlockPos> hearth(BlockGetter level, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(start.immutable());
        seen.add(start.immutable());
        while (!open.isEmpty()) {
            BlockPos pos = open.poll();
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = pos.relative(direction);
                if (isBrazier(level.getBlockState(next)) && seen.add(next)) open.add(next);
            }
        }
        return seen;
    }

    static Set<BlockPos> touching(BlockGetter level, Collection<BlockPos> hearth) {
        Set<BlockPos> result = new HashSet<>();
        for (BlockPos pos : hearth) {
            for (BlockPos column : columns(pos)) {
                for (int i = 0; i <= BRAZIER_HEIGHT; i++) if (isChannel(level.getBlockState(column.below(i)))) result.add(column.below(i));
            }
        }
        return result;
    }

    private static Set<BlockPos> arm(BlockGetter level, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(start);
        seen.add(start);
        while (!open.isEmpty() && seen.size() < LARGEST_NETWORK) {
            BlockPos pos = open.poll();
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = reach(level, pos, direction);
                if (next != null && seen.add(next)) open.add(next);
            }
        }
        return seen;
    }
}
