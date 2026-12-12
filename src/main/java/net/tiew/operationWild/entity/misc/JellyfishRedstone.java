package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.tiew.operationWild.OperationWild;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class JellyfishRedstone {

    public static final int HOLD_TICKS = 3;

    private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> ENERGIZED = new HashMap<>();

    private JellyfishRedstone() {}

    public static boolean isEnergized(Level level, BlockPos pos) {
        if (ENERGIZED.isEmpty() || level.isClientSide()) return false;
        Map<BlockPos, Long> positions = ENERGIZED.get(level.dimension());
        return positions != null && positions.containsKey(pos);
    }

    public static void energize(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return;
        Map<BlockPos, Long> positions = ENERGIZED.computeIfAbsent(level.dimension(), key -> new HashMap<>());
        BlockPos key = pos.immutable();
        boolean fresh = !positions.containsKey(key);
        positions.put(key, level.getGameTime() + HOLD_TICKS);
        if (fresh) notifyAround(level, key);
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Map<BlockPos, Long> positions = ENERGIZED.get(level.dimension());
        if (positions == null) return;
        long now = level.getGameTime();
        Iterator<Map.Entry<BlockPos, Long>> it = positions.entrySet().iterator();
        java.util.List<BlockPos> released = new java.util.ArrayList<>();
        while (it.hasNext()) {
            Map.Entry<BlockPos, Long> entry = it.next();
            if (entry.getValue() < now) {
                released.add(entry.getKey());
                it.remove();
            }
        }
        if (positions.isEmpty()) ENERGIZED.remove(level.dimension());
        for (BlockPos pos : released) {
            if (level.isLoaded(pos)) notifyAround(level, pos);
        }
    }

    private static void notifyAround(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        level.neighborChanged(pos, state.getBlock(), pos);
        level.updateNeighborsAt(pos, state.getBlock());
    }
}
