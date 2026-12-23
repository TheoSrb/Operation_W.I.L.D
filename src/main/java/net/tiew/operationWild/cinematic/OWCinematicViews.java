package net.tiew.operationWild.cinematic;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class OWCinematicViews {

    private static final Map<UUID, Vec3> SERVER = new ConcurrentHashMap<>();
    private static volatile @Nullable Vec3 client;

    private OWCinematicViews() {
    }

    public static @Nullable Vec3 of(Player player) {
        if (player.level().isClientSide()) return player.isLocalPlayer() ? client : null;
        return SERVER.isEmpty() ? null : SERVER.get(player.getUUID());
    }

    public static void setClient(@Nullable Vec3 position) {
        client = position;
    }

    static void setServer(UUID player, Vec3 position) {
        SERVER.put(player, position);
    }

    static void clearServer(UUID player) {
        SERVER.remove(player);
    }

    static void clearServer() {
        SERVER.clear();
    }
}
