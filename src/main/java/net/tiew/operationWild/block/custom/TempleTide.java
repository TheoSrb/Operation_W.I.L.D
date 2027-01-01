package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.tiew.operationWild.OperationWild;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class TempleTide {

    private static final int SEARCH = 24;
    private static final int LARGEST_BASIN = 24000;
    private static final int LAYER_TICKS = 7;
    private static final int SEAL_REACH = 14;
    private static final double LIFT = 0.32;
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private static final List<Tide> TIDES = new ArrayList<>();

    private TempleTide() {
    }

    private record Basin(Map<Integer, List<BlockPos>> layers, int bottom, int surface) {
    }

    private static final class Tide {
        private final ServerLevel level;
        private final BlockPos sluice;
        private final Basin basin;
        private final int goal;
        private final List<BlockPos> seals;
        private int surface;
        private int wait = LAYER_TICKS;

        private Tide(ServerLevel level, BlockPos sluice, Basin basin, int goal, List<BlockPos> seals) {
            this.level = level;
            this.sluice = sluice;
            this.basin = basin;
            this.goal = goal;
            this.seals = seals;
            this.surface = basin.surface();
        }

        private boolean tick() {
            if (goal > basin.surface()) carry();
            if (--wait > 0) return false;
            wait = LAYER_TICKS;
            if (surface != goal) step();
            if (surface != goal) return false;
            finish(true);
            return true;
        }

        private void carry() {
            for (ServerPlayer player : level.players()) {
                BlockPos eyes = BlockPos.containing(player.getEyePosition());
                if (player.getAbilities().flying || eyes.getY() > surface || !basin.layers().getOrDefault(eyes.getY(), List.of()).contains(eyes)) continue;
                Vec3 motion = player.getDeltaMovement();
                player.setDeltaMovement(motion.x, Math.max(motion.y, LIFT), motion.z);
                player.hurtMarked = true;
            }
        }

        private void finish(boolean shown) {
            seals.forEach(seal -> TempleDoorBlock.raise(level, seal));
            settle(level, basin, goal, shown);
        }

        private void step() {
            boolean rising = surface < goal;
            if (rising) surface++;
            List<BlockPos> layer = basin.layers().getOrDefault(surface, List.of());
            for (BlockPos pos : layer) soak(level, pos, rising);
            if (!rising) surface--;
            foam(level, basin.layers().getOrDefault(surface, List.of()), rising);
        }
    }

    static boolean turn(ServerLevel level, BlockPos sluice, int goal, boolean sealing) {
        if (TIDES.stream().anyMatch(tide -> tide.level == level && tide.sluice.closerThan(sluice, SEARCH * 2))) return false;
        BlockPos water = nearestWater(level, sluice);
        if (water == null) return false;
        Set<BlockPos> shut = new HashSet<>();
        List<BlockPos> seals = sealing ? openGates(level, sluice, shut) : List.of();
        Basin basin = basin(level, water, goal, shut);
        if (basin.surface() == goal || goal < basin.bottom()) return false;
        seals.forEach(seal -> TempleDoorBlock.lower(level, seal));
        TIDES.add(new Tide(level, sluice, basin, goal, seals));
        level.playSound(null, water, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, SoundSource.BLOCKS, 2.0F, 0.6F);
        return true;
    }

    private static List<BlockPos> openGates(ServerLevel level, BlockPos sluice, Set<BlockPos> shut) {
        List<BlockPos> gates = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(sluice.offset(-SEAL_REACH, -SEAL_REACH, -SEAL_REACH), sluice.offset(SEAL_REACH, SEAL_REACH, SEAL_REACH))) {
            if (!(level.getBlockState(pos).getBlock() instanceof TempleDoorBlock) || !level.getBlockState(pos.below()).canBeReplaced()) continue;
            if (!shut.contains(pos)) gates.add(pos.immutable());
            shut.addAll(TempleDoorBlock.connected(level, pos));
            for (BlockPos below = pos.below(); level.getBlockState(below).canBeReplaced(); below = below.below()) shut.add(below);
        }
        return gates;
    }

    private static @Nullable BlockPos nearestWater(ServerLevel level, BlockPos from) {
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(from.offset(-SEARCH, -SEARCH, -SEARCH), from.offset(SEARCH, SEARCH, SEARCH))) {
            double distance = pos.distSqr(from);
            if (distance >= nearest || !level.getBlockState(pos).is(Blocks.WATER) || !level.getFluidState(pos).isSource()) continue;
            nearest = distance;
            best = pos.immutable();
        }
        return best;
    }

    private static Basin basin(ServerLevel level, BlockPos water, int goal, Set<BlockPos> shut) {
        Set<BlockPos> pool = fill(level, water, Integer.MAX_VALUE, shut, true);
        int surface = pool.stream().mapToInt(BlockPos::getY).max().orElse(water.getY());
        int bottom = pool.stream().mapToInt(BlockPos::getY).min().orElse(water.getY());
        Set<BlockPos> cells = goal > surface ? fill(level, water, goal, shut, false) : pool;
        Map<Integer, List<BlockPos>> layers = new HashMap<>();
        for (BlockPos pos : cells) layers.computeIfAbsent(pos.getY(), y -> new ArrayList<>()).add(pos);
        return new Basin(layers, bottom, surface);
    }

    private static Set<BlockPos> fill(ServerLevel level, BlockPos start, int highest, Set<BlockPos> shut, boolean waterOnly) {
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        seen.add(start);
        open.add(start);
        while (!open.isEmpty() && seen.size() < LARGEST_BASIN) {
            BlockPos pos = open.poll();
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (next.getY() > highest || seen.contains(next) || shut.contains(next)) continue;
                if (!holds(level.getBlockState(next), waterOnly)) continue;
                seen.add(next);
                open.add(next);
            }
        }
        return seen;
    }

    private static boolean holds(BlockState state, boolean waterOnly) {
        if (!state.getFluidState().isEmpty()) return true;
        return !waterOnly && (state.isAir() || state.hasProperty(BlockStateProperties.WATERLOGGED));
    }

    private static void soak(ServerLevel level, BlockPos pos, boolean wet) {
        BlockState state = level.getBlockState(pos);
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) level.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, wet), QUIET);
        else if (wet && state.isAir()) level.setBlock(pos, Blocks.WATER.defaultBlockState(), QUIET);
        else if (!wet && !state.getFluidState().isEmpty()) level.setBlock(pos, Blocks.AIR.defaultBlockState(), QUIET);
    }

    private static void foam(ServerLevel level, List<BlockPos> layer, boolean rising) {
        if (layer.isEmpty()) return;
        RandomSource random = level.random;
        for (int i = 0; i < 14; i++) {
            BlockPos pos = layer.get(random.nextInt(layer.size()));
            level.sendParticles(rising ? ParticleTypes.SPLASH : ParticleTypes.FALLING_WATER, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 4, 0.4, 0.05, 0.4, 0.1);
        }
        BlockPos middle = layer.get(random.nextInt(layer.size()));
        level.playSound(null, middle, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 1.6F, rising ? 1.1F : 0.7F);
    }

    private static void settle(ServerLevel level, Basin basin, int surface, boolean shown) {
        for (BlockPos pos : basin.layers().getOrDefault(surface, List.of())) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                for (int away = 1; away <= 4; away++) {
                    BlockPos sill = pos.relative(direction, away).above();
                    BlockState state = level.getBlockState(sill);
                    if (state.getBlock() instanceof TempleDoorBlock && TempleDoorBlock.isShut(level, sill) && !(level.getBlockState(sill.below()).getBlock() instanceof TempleDoorBlock)) {
                        openGate(level, sill, shown);
                        return;
                    }
                    if (state.blocksMotion()) break;
                }
            }
        }
    }

    private static void openGate(ServerLevel level, BlockPos door, boolean shown) {
        List<ServerPlayer> audience = shown ? TempleScenes.audience(level, door) : List.of();
        if (audience.isEmpty()) TempleDoorBlock.raise(level, door);
        else TempleScenes.tide(level, door, audience);
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (TIDES.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        for (Iterator<Tide> tides = TIDES.iterator(); tides.hasNext(); ) {
            Tide tide = tides.next();
            if (tide.level == level && tide.tick()) tides.remove();
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        for (Tide tide : TIDES) {
            while (tide.surface != tide.goal) tide.step();
            tide.finish(false);
        }
        TIDES.clear();
    }
}
