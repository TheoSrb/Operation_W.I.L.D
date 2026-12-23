package net.tiew.operationWild.cinematic;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.PlayCinematicPacket;
import net.tiew.operationWild.networking.packets.to_client.StopCinematicPacket;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class OWCinematics {

    private static final Map<String, OWCinematic> REGISTRY = new LinkedHashMap<>();

    private OWCinematics() {
    }

    public static OWCinematic register(OWCinematic cinematic) {
        if (REGISTRY.putIfAbsent(cinematic.name(), cinematic) != null) {
            throw new IllegalStateException("Duplicate cinematic name: " + cinematic.name());
        }
        return cinematic;
    }

    public static @Nullable OWCinematic get(String name) {
        return REGISTRY.get(name);
    }

    public static Set<String> names() {
        return Collections.unmodifiableSet(REGISTRY.keySet());
    }

    public static void play(ServerPlayer player, OWCinematic cinematic) {
        start(player, cinematic.settings().relative() ? cinematic.at(player.position(), player.getYRot()) : cinematic);
    }

    public static void play(Collection<ServerPlayer> players, OWCinematic cinematic) {
        players.forEach(player -> play(player, cinematic));
    }

    public static void playAt(ServerPlayer player, OWCinematic cinematic, Vec3 origin, float yaw) {
        start(player, cinematic.at(origin, yaw));
    }

    public static void playAround(ServerPlayer player, OWCinematic cinematic, Entity center) {
        start(player, cinematic.at(center.position(), center.getYRot()));
    }

    public static void playAttached(ServerPlayer player, OWCinematic cinematic, Entity followed) {
        start(player, cinematic.attachedTo(followed));
    }

    public static void stop(ServerPlayer player) {
        if (OWCinematicSessions.end(player)) OWNetworkHandler.sendToClient(new StopCinematicPacket(), player);
    }

    public static boolean isWatching(ServerPlayer player) {
        return OWCinematicSessions.isWatching(player);
    }

    private static void start(ServerPlayer player, OWCinematic cinematic) {
        if (!player.isAlive() || player.hasDisconnected()) return;
        int id = OWCinematicSessions.begin(player, cinematic);
        OWNetworkHandler.sendToClient(new PlayCinematicPacket(id, cinematic), player);
    }
}
