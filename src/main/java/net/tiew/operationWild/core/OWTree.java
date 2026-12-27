package net.tiew.operationWild.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public final class OWTree {

    public static final int MAX_LOGS = 1024;

    private static final int RADIUS = 12;
    private static final int MIN_CROWN = 3;
    private static final int LEAF_REACH = 7;
    private static final int MAX_LEAVES = 6000;

    private static final Map<Block, String> WOODS = new ConcurrentHashMap<>();

    private OWTree() {}

    public static List<BlockPos> logs(BlockGetter level, BlockPos origin, Predicate<BlockPos> excluded) {
        BlockState cut = level.getBlockState(origin);
        if (!cut.is(BlockTags.LOGS) || excluded.test(origin)) return List.of();

        List<BlockPos> logs = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        BlockPos start = origin.immutable();
        visited.add(start);
        queue.add(start);
        int crown = 0;

        while (!queue.isEmpty() && logs.size() < MAX_LOGS) {
            BlockPos pos = queue.poll();
            logs.add(pos);
            if (crown < MIN_CROWN) crown += crownAround(level, pos);

            for (BlockPos next : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if (next.getY() < origin.getY()) continue;
                if (Math.abs(next.getX() - origin.getX()) > RADIUS || Math.abs(next.getZ() - origin.getZ()) > RADIUS) continue;
                if (visited.contains(next)) continue;
                BlockPos log = next.immutable();
                visited.add(log);
                if (isSameWood(cut, level.getBlockState(log)) && !excluded.test(log)) queue.add(log);
            }
        }
        return crown >= MIN_CROWN ? logs : List.of();
    }

    public static List<BlockPos> leaves(BlockGetter level, Collection<BlockPos> logs) {
        List<BlockPos> leaves = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>(logs);
        List<BlockPos> edge = new ArrayList<>(logs);
        for (int step = 0; step < LEAF_REACH && !edge.isEmpty(); step++) {
            List<BlockPos> next = new ArrayList<>();
            for (BlockPos pos : edge) {
                for (Direction direction : Direction.values()) {
                    BlockPos leaf = pos.relative(direction);
                    if (!visited.add(leaf) || !isWildLeaf(level.getBlockState(leaf))) continue;
                    leaves.add(leaf);
                    if (leaves.size() >= MAX_LEAVES) return leaves;
                    next.add(leaf);
                }
            }
            edge = next;
        }
        return leaves;
    }

    public static boolean isSameWood(BlockState cut, BlockState other) {
        if (!other.is(BlockTags.LOGS)) return false;
        return cut.is(other.getBlock()) || woodOf(cut.getBlock()).equals(woodOf(other.getBlock()));
    }

    private static int crownAround(BlockGetter level, BlockPos log) {
        int crown = 0;
        for (Direction direction : Direction.values()) {
            BlockState state = level.getBlockState(log.relative(direction));
            if (isWildLeaf(state) || state.is(BlockTags.WART_BLOCKS) || state.is(Blocks.SHROOMLIGHT)) crown++;
        }
        return crown;
    }

    private static boolean isWildLeaf(BlockState state) {
        return state.is(BlockTags.LEAVES) && state.hasProperty(BlockStateProperties.PERSISTENT) && !state.getValue(BlockStateProperties.PERSISTENT);
    }

    private static String woodOf(Block block) {
        return WOODS.computeIfAbsent(block, key -> {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(key);
            return id.getNamespace() + ":" + id.getPath().replace("stripped_", "").replaceAll("_(log|wood|stem|hyphae)$", "");
        });
    }
}
