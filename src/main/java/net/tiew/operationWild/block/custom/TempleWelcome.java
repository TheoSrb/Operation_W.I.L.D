package net.tiew.operationWild.block.custom;

import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.tiew.operationWild.item.custom.AdventurerTorchEvents;
import org.jetbrains.annotations.Nullable;

final class TempleWelcome {

    private static final String TAG = "owTempleFlambeau";
    private static final int ACROSS = 14;
    private static final int HIGH = 5;
    private static final int HALL = 44;

    private TempleWelcome() {
    }

    static void enter(ServerPlayer player, BlockPos at) {
        if (AdventurerTorchEvents.carries(player)) return;
        ServerLevel level = player.serverLevel();
        BlockPos sconce = near(level, at, false);
        if (sconce == null) return;
        CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (kept.getLong(TAG) == sconce.asLong()) return;
        kept.putLong(TAG, sconce.asLong());
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        TempleScenes.flambeau(sconce, facing(level, sconce), player);
    }

    static void taken(ServerPlayer player, BlockPos sconce) {
        ServerLevel level = player.serverLevel();
        BlockPos brazier = near(level, sconce, true);
        if (brazier == null || level.getBlockState(brazier).getValue(TempleBrazierBlock.LIT)) return;
        TempleScenes.lesson(level, brazier, facing(level, sconce), way(level, TempleEmbers.touching(level, List.of(brazier))), player);
    }

    static void kindled(ServerLevel level, BlockPos brazier, Collection<BlockPos> channels) {
        BlockPos sconce = near(level, brazier, false);
        if (sconce == null) return;
        TempleHearthBlock.spread(level, brazier, HALL);
        TempleScenes.dawn(level, brazier, sconce, facing(level, sconce), way(level, channels));
    }

    private static List<BlockPos> way(BlockGetter level, Collection<BlockPos> channels) {
        return TempleEmbers.way(level, channels, pos -> TempleEmbers.beside(level, pos, state -> state.getBlock() instanceof TempleDoorBlock) != null);
    }

    private static Direction facing(BlockGetter level, BlockPos sconce) {
        return level.getBlockState(sconce).getValue(TempleSconceBlock.FACING);
    }

    private static @Nullable BlockPos near(BlockGetter level, BlockPos center, boolean brazier) {
        return BlockPos.findClosestMatch(center, ACROSS, HIGH, pos -> brazier
                ? TempleEmbers.isBrazier(level.getBlockState(pos)) && TempleEmbers.answersToHand(level, pos)
                : level.getBlockState(pos).getBlock() instanceof TempleSconceBlock).orElse(null);
    }
}
