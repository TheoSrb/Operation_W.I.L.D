package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.cinematic.OWCinematics;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class TempleThreshold {

    private static final int CHECK_TICKS = 4;
    private static final double INSIDE = 2.0;
    private static final double DEEPEST = 44.0;
    private static final double ASIDE = 14.0;
    private static final int SOCKET_REACH = 12;
    private static final int DOOR_ACROSS = 5;
    private static final int DOOR_HIGH = 9;
    private static final int CHUNKS_AROUND = 6;
    private static final List<Threshold> OPEN = new ArrayList<>();
    private static final List<Threshold> SPENT = new ArrayList<>();

    private record Threshold(ServerLevel level, BlockPos door, Direction inward) {

        private double depth(Vec3 position) {
            Vec3 way = position.subtract(Vec3.atCenterOf(door));
            return way.x * inward.getStepX() + way.z * inward.getStepZ();
        }

        private boolean near(ServerPlayer player) {
            Vec3 way = player.position().subtract(Vec3.atCenterOf(door));
            return Math.abs(way.y) < ASIDE && Math.abs(way.x * inward.getStepZ() + way.z * inward.getStepX()) < ASIDE && Math.abs(depth(player.position())) < DEEPEST;
        }

        private boolean closes() {
            List<ServerPlayer> party = level.players().stream().filter(TempleGates::plays).filter(this::near).toList();
            return !party.isEmpty() && party.stream().allMatch(player -> depth(player.position()) > INSIDE && !OWCinematics.isWatching(player));
        }
    }

    private TempleThreshold() {
    }

    static void watch(ServerLevel level, BlockPos door, Direction inward) {
        OPEN.removeIf(open -> open.level == level && open.door.closerThan(door, SOCKET_REACH));
        OPEN.add(new Threshold(level, door, inward));
    }

    static boolean isSpent(ServerLevel level, BlockPos door) {
        return SPENT.stream().anyMatch(spent -> spent.level == level && spent.door.closerThan(door, SOCKET_REACH));
    }

    static void reopen(ServerLevel level, BlockPos socket) {
        List<BlockPos> doors = TempleGates.shut(level, socket, SOCKET_REACH, SOCKET_REACH);
        if (doors.isEmpty()) return;
        SPENT.removeIf(spent -> spent.level == level && spent.door.closerThan(doors.getFirst(), SOCKET_REACH));
        TempleDoorBlock.raise(level, doors.getFirst());
        watch(level, doors.getFirst(), level.getBlockState(socket).getValue(TempleRuneSocketBlock.FACING).getOpposite());
    }

    static @Nullable BlockPos release(ServerLevel level, BlockPos around) {
        BlockPos socket = socket(level, around);
        if (socket == null) return null;
        OPEN.removeIf(open -> open.level == level);
        for (BlockPos door : TempleGates.shut(level, socket, SOCKET_REACH, SOCKET_REACH)) TempleDoorBlock.raise(level, door);
        return socket;
    }

    private static @Nullable BlockPos socket(ServerLevel level, BlockPos around) {
        for (int x = (around.getX() >> 4) - CHUNKS_AROUND; x <= (around.getX() >> 4) + CHUNKS_AROUND; x++) {
            for (int z = (around.getZ() >> 4) - CHUNKS_AROUND; z <= (around.getZ() >> 4) + CHUNKS_AROUND; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (int i = 0; i < chunk.getSectionsCount(); i++) {
                    LevelChunkSection section = chunk.getSection(i);
                    if (section.hasOnlyAir() || !section.maybeHas(TempleThreshold::isSocket)) continue;
                    BlockPos corner = SectionPos.of(chunk.getPos(), chunk.getSectionYFromSectionIndex(i)).origin();
                    for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(15, 15, 15))) {
                        if (isSocket(level.getBlockState(pos))) return pos.immutable();
                    }
                }
            }
        }
        return null;
    }

    private static boolean isSocket(BlockState state) {
        return state.getBlock() instanceof TempleRuneSocketBlock;
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (OPEN.isEmpty() || !(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % CHECK_TICKS != 0) return;
        List<Threshold> closing = OPEN.stream().filter(open -> open.level == level && open.closes()).toList();
        for (Threshold threshold : closing) {
            TempleGates.raised(level, threshold.door, DOOR_ACROSS, DOOR_HIGH).forEach(door -> TempleDoorBlock.lower(level, door));
            OPEN.remove(threshold);
            SPENT.add(threshold);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        OPEN.clear();
        SPENT.clear();
    }
}
