package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.TempleEmblemBlock.Symbol;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class TempleAwakening {

    static final int STONE_TICKS = 3;
    private static final int REACH_CHUNKS = 8;
    private static final int CLUSTER_GAP_SQR = 8;
    private static final int FLAME_REACH = 16;
    private static final int LONGEST_WAIT = 700;

    private static final List<Work> WORKS = new ArrayList<>();

    private TempleAwakening() {
    }

    static final class Work {
        final ServerLevel level;
        final List<BlockPos> stones;
        final BlockPos door;
        final Direction front;
        final Vec3 center;
        private int placed;
        private int age;
        private boolean started;

        private Work(ServerLevel level, List<BlockPos> stones, BlockPos door, Direction front) {
            this.level = level;
            this.stones = stones;
            this.door = door;
            this.front = front;
            this.center = door != null ? Vec3.atCenterOf(door) : stones.stream().map(Vec3::atCenterOf).reduce(Vec3.ZERO, Vec3::add).scale(1.0 / stones.size());
        }

        boolean isDoor() {
            return door != null;
        }

        double seconds() {
            return stones.size() * STONE_TICKS / 20.0;
        }

        void begin() {
            if (started) return;
            started = true;
            if (isDoor()) TempleGates.raise(level, door);
        }

        private boolean tick() {
            if (++age > LONGEST_WAIT) begin();
            if (!started) return false;
            if (isDoor()) return true;
            if (age % STONE_TICKS == 0 && placed < stones.size()) wake(level, stones.get(placed++), true);
            return placed >= stones.size();
        }

        private void finish() {
            begin();
            while (placed < stones.size()) wake(level, stones.get(placed++), false);
        }
    }

    static void start(ServerLevel level, BlockPos lever, Symbol symbol) {
        List<BlockPos> stones = new ArrayList<>();
        Set<BlockPos> doorBlocks = new HashSet<>();
        List<Work> works = new ArrayList<>();
        scan(level, lever, (pos, state) -> {
            if (state.getBlock() instanceof TempleDormantBlock && state.getValue(TempleDormantBlock.SYMBOL) == symbol) stones.add(pos);
            if (!(state.getBlock() instanceof TempleEmblemBlock) || state.getValue(TempleEmblemBlock.SYMBOL) != symbol) return;
            BlockPos door = pos.below();
            if (!(level.getBlockState(door).getBlock() instanceof TempleDoorBlock) || doorBlocks.contains(door) || !TempleDoorBlock.isShut(level, door)) return;
            doorBlocks.addAll(TempleDoorBlock.connected(level, door));
            works.add(new Work(level, List.of(), door, state.getValue(TempleEmblemBlock.FACING)));
        });
        for (List<BlockPos> cluster : clusters(stones)) {
            BlockPos flame = flame(level, cluster.get(0));
            boolean near = cluster.stream().anyMatch(pos -> pos.closerThan(lever, FLAME_REACH));
            BlockPos origin = near || flame == null ? lever : flame;
            cluster.sort(Comparator.comparingDouble(pos -> pos.distSqr(origin)));
            works.add(new Work(level, cluster, null, null));
        }
        works.sort(Comparator.comparingDouble(work -> work.center.distanceToSqr(Vec3.atCenterOf(lever))));
        if (works.isEmpty()) return;
        WORKS.addAll(works);
        List<ServerPlayer> audience = TempleScenes.audience(level, lever);
        if (audience.isEmpty()) works.forEach(Work::begin);
        else TempleScenes.awakening(level, lever, symbol, works, audience);
    }

    static Symbol partner(ServerLevel level, BlockPos center, Symbol fallback) {
        BlockPos nearest = null;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-FLAME_REACH, -8, -FLAME_REACH), center.offset(FLAME_REACH, 8, FLAME_REACH))) {
            if (level.getBlockState(pos).getBlock() instanceof TempleLeverBlock && (nearest == null || pos.distSqr(center) < nearest.distSqr(center))) nearest = pos.immutable();
        }
        return nearest == null ? fallback : level.getBlockState(nearest).getValue(TempleLeverBlock.SYMBOL);
    }

    private static BlockPos flame(ServerLevel level, BlockPos center) {
        BlockPos nearest = null;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-FLAME_REACH, -6, -FLAME_REACH), center.offset(FLAME_REACH, 6, FLAME_REACH))) {
            if (level.getBlockState(pos).getBlock() instanceof TempleBrazierBlock && (nearest == null || pos.distSqr(center) < nearest.distSqr(center))) nearest = pos.immutable();
        }
        return nearest;
    }

    private static List<List<BlockPos>> clusters(List<BlockPos> stones) {
        List<List<BlockPos>> clusters = new ArrayList<>();
        Set<BlockPos> left = new HashSet<>(stones);
        while (!left.isEmpty()) {
            BlockPos first = left.iterator().next();
            left.remove(first);
            List<BlockPos> cluster = new ArrayList<>();
            Deque<BlockPos> open = new ArrayDeque<>(List.of(first));
            while (!open.isEmpty()) {
                BlockPos pos = open.poll();
                cluster.add(pos);
                List<BlockPos> near = left.stream().filter(other -> other.distSqr(pos) <= CLUSTER_GAP_SQR).toList();
                near.forEach(left::remove);
                open.addAll(near);
            }
            clusters.add(cluster);
        }
        return clusters;
    }

    private static void scan(ServerLevel level, BlockPos center, BiConsumer<BlockPos, BlockState> visitor) {
        int chunkX = SectionPos.blockToSectionCoord(center.getX());
        int chunkZ = SectionPos.blockToSectionCoord(center.getZ());
        for (int x = chunkX - REACH_CHUNKS; x <= chunkX + REACH_CHUNKS; x++) {
            for (int z = chunkZ - REACH_CHUNKS; z <= chunkZ + REACH_CHUNKS; z++) {
                LevelChunk chunk = level.getChunk(x, z);
                for (int i = 0; i < chunk.getSections().length; i++) {
                    LevelChunkSection section = chunk.getSections()[i];
                    if (section.hasOnlyAir() || !section.maybeHas(TempleAwakening::matters)) continue;
                    BlockPos corner = SectionPos.of(chunk.getPos(), chunk.getSectionYFromSectionIndex(i)).origin();
                    for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(15, 15, 15))) {
                        BlockState state = section.getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
                        if (matters(state)) visitor.accept(pos.immutable(), state);
                    }
                }
            }
        }
    }

    private static boolean matters(BlockState state) {
        return state.getBlock() instanceof TempleDormantBlock || state.getBlock() instanceof TempleEmblemBlock;
    }

    private static void wake(ServerLevel level, BlockPos pos, boolean loud) {
        BlockState dormant = level.getBlockState(pos);
        if (!(dormant.getBlock() instanceof TempleDormantBlock)) return;
        boolean channel = dormant.getValue(TempleDormantBlock.CHANNEL);
        BlockState stone = channel ? ((TempleChannelBlock) OWBlocks.TEMPLE_CHANNEL.get()).joined(level, pos) : (pos.hashCode() & 3) == 0 ? OWBlocks.MOSSY_TEMPLE_BRICKS.get().defaultBlockState() : OWBlocks.TEMPLE_BRICKS.get().defaultBlockState();
        level.setBlock(pos, stone, Block.UPDATE_ALL);
        if (channel) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                for (int rise = -1; rise <= 1; rise++) rejoin(level, pos.relative(direction).above(rise));
            }
        }
        if (!loud) return;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, stone), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 10, 0.4, 0.4, 0.4, 0.05);
        level.playSound(null, pos, SoundEvents.DEEPSLATE_BRICKS_PLACE, SoundSource.BLOCKS, 1.6F, 0.6F + level.random.nextFloat() * 0.2F);
    }

    private static void rejoin(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof TempleChannelBlock channel)) return;
        BlockState joined = channel.joined(level, pos).setValue(TempleChannelBlock.LIT, state.getValue(TempleChannelBlock.LIT));
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            var side = PipeBlock.PROPERTY_BY_DIRECTION.get(direction);
            if (state.getValue(side)) joined = joined.setValue(side, true);
        }
        if (joined != state) level.setBlock(pos, joined, Block.UPDATE_CLIENTS);
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!WORKS.isEmpty()) WORKS.removeIf(work -> work.level == event.getLevel() && work.tick());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        WORKS.forEach(Work::finish);
        WORKS.clear();
    }
}
