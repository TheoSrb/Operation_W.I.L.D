package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.block.custom.TempleEmblemBlock.Symbol;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public final class TempleGates {

    private static final int SEAL_ACROSS = 48;
    private static final int SEAL_HIGH = 16;

    private TempleGates() {
    }

    public static boolean plays(Player player) {
        return player.isAlive() && !player.isCreative() && !player.isSpectator();
    }

    public static List<BlockPos> find(ServerLevel level, BlockPos center, int across, int high, Predicate<BlockPos> wanted) {
        List<BlockPos> doors = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-across, -high, -across), center.offset(across, high, across))) {
            if (!isDoor(level.getBlockState(pos)) || seen.contains(pos)) continue;
            BlockPos door = pos.immutable();
            seen.addAll(TempleDoorBlock.connected(level, door));
            if (wanted.test(door)) doors.add(door);
        }
        doors.sort(Comparator.comparingDouble(door -> door.distSqr(center)));
        return doors;
    }

    public static List<BlockPos> shut(ServerLevel level, BlockPos center, int across, int high) {
        return find(level, center, across, high, door -> TempleDoorBlock.isShut(level, door));
    }

    public static List<BlockPos> raised(ServerLevel level, BlockPos center, int across, int high) {
        return find(level, center, across, high, door -> !TempleDoorBlock.isShut(level, door) && level.getBlockState(door.below()).canBeReplaced());
    }

    public static void lower(ServerLevel level, BlockPos door) {
        TempleDoorBlock.lower(level, door);
    }

    public static void raise(ServerLevel level, BlockPos door) {
        TempleDoorBlock.raise(level, door);
    }

    public static boolean openNearest(ServerLevel level, BlockPos center, int across, int high) {
        List<BlockPos> doors = shut(level, center, across, high);
        doors.removeIf(door -> answersToFire(level, door));
        if (doors.isEmpty()) return false;
        open(level, center, doors.get(0));
        return true;
    }

    public static void open(ServerLevel level, BlockPos center, BlockPos door) {
        List<ServerPlayer> audience = TempleScenes.audience(level, center);
        if (audience.isEmpty()) TempleDoorBlock.raise(level, door);
        else TempleScenes.gate(level, door, audience);
    }

    static List<BlockPos> sealedBy(ServerLevel level, BlockPos center, Symbol flame) {
        return find(level, center, SEAL_ACROSS, SEAL_HIGH, door -> TempleDoorBlock.isShut(level, door) && seal(level, door) == flame);
    }

    static @Nullable Symbol seal(ServerLevel level, BlockPos door) {
        for (BlockPos pos : TempleDoorBlock.connected(level, door)) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockState state = level.getBlockState(pos.relative(direction).above());
                if (state.getBlock() instanceof TempleEmblemBlock && state.getValue(TempleEmblemBlock.FACING) == direction) return state.getValue(TempleEmblemBlock.SYMBOL);
            }
        }
        return null;
    }

    private static boolean answersToFire(ServerLevel level, BlockPos door) {
        return seal(level, door) != null || TempleDoorBlock.connected(level, door).stream().anyMatch(pos -> level.getBlockState(pos.below()).getBlock() instanceof TempleChannelBlock);
    }

    private static boolean isDoor(BlockState state) {
        return state.getBlock() instanceof TempleDoorBlock;
    }
}
