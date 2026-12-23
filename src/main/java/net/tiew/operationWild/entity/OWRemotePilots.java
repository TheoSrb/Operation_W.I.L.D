package net.tiew.operationWild.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.cinematic.OWCinematicViews;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Vulture;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class OWRemotePilots {

    private static final int NONE = -1;

    private static final Map<UUID, VultureEntity> SERVER = new ConcurrentHashMap<>();
    private static int clientVultureId = NONE;

    private OWRemotePilots() {
    }

    public static void begin(ServerPlayer player, VultureEntity vulture) {
        SERVER.put(player.getUUID(), vulture);
    }

    public static void end(UUID player, VultureEntity vulture) {
        SERVER.remove(player, vulture);
    }

    public static void clearServer() {
        SERVER.clear();
    }

    public static void setClientVulture(int entityId) {
        clientVultureId = entityId;
    }

    public static void clearClient() {
        clientVultureId = NONE;
    }

    public static boolean isClientPiloting() {
        return clientVultureId != NONE;
    }

    public static @Nullable VultureEntity pilotedBy(@Nullable Player player) {
        if (player == null) return null;
        if (player.level().isClientSide()) {
            if (clientVultureId == NONE || !player.isLocalPlayer()) return null;
            return player.level().getEntity(clientVultureId) instanceof VultureEntity vulture && !vulture.isRemoved() ? vulture : null;
        }
        VultureEntity vulture = SERVER.get(player.getUUID());
        if (vulture == null) return null;
        if (vulture.isRemoved() || vulture.level() != player.level() || vulture.getPilotId() != player.getId()) return null;
        return vulture;
    }

    public static Vec3 viewPosition(Player player) {
        Vec3 cinematic = OWCinematicViews.of(player);
        if (cinematic != null) return cinematic;
        VultureEntity vulture = pilotedBy(player);
        return vulture == null ? player.position() : vulture.position();
    }

    public static BlockPos viewBlock(Player player) {
        Vec3 cinematic = OWCinematicViews.of(player);
        if (cinematic != null) return BlockPos.containing(cinematic);
        VultureEntity vulture = pilotedBy(player);
        return vulture == null ? player.blockPosition() : vulture.blockPosition();
    }

    public static ChunkPos viewCenter(ServerPlayer player, int viewDistance) {
        Vec3 cinematic = OWCinematicViews.of(player);
        if (cinematic != null) return new ChunkPos(BlockPos.containing(cinematic));
        ChunkPos body = player.chunkPosition();
        VultureEntity vulture = pilotedBy(player);
        if (vulture == null) return body;
        ChunkPos wanted = vulture.chunkPosition();
        int slack = Math.max(0, viewDistance - Vulture.LINK_VIEW_ANCHOR);
        return new ChunkPos(Mth.clamp(wanted.x, body.x - slack, body.x + slack), Mth.clamp(wanted.z, body.z - slack, body.z + slack));
    }

    public static double linkRange(VultureEntity vulture, int viewDistance) {
        return Math.min(vulture.linkReach(), Math.max(48.0, (viewDistance * 2 - Vulture.LINK_VIEW_MARGIN) * 16.0));
    }
}
