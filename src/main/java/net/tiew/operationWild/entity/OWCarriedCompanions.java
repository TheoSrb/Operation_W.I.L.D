package net.tiew.operationWild.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class OWCarriedCompanions {

    private static final Map<UUID, Integer> SELECTED_SLOT = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> AWAY_CLIENT = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> AWAY_SERVER = new ConcurrentHashMap<>();

    private OWCarriedCompanions() {
    }

    public static int selectedSlot(Player player) {
        return SELECTED_SLOT.getOrDefault(player.getUUID(), 0);
    }

    public static void selectSlot(Player player, int slot) {
        SELECTED_SLOT.put(player.getUUID(), slot);
    }

    public static @Nullable OWEntity getCarried(@Nullable Player player) {
        if (player == null) return null;
        OWEntity fallback = null;
        int selected = selectedSlot(player);
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof IOWCarriedCompanion companion && passenger instanceof OWEntity owEntity) {
                if (companion.carrySlot() == selected) return owEntity;
                if (fallback == null) fallback = owEntity;
            }
        }
        return fallback != null ? fallback : getAway(player);
    }

    public static void markAway(Player player, Entity companion) {
        awayMap(player).put(player.getUUID(), companion.getId());
    }

    public static void clearAway(Player player, Entity companion) {
        awayMap(player).remove(player.getUUID(), companion.getId());
    }

    public static @Nullable OWEntity getAway(@Nullable Player player) {
        if (player == null) return null;
        Map<UUID, Integer> map = awayMap(player);
        Integer id = map.get(player.getUUID());
        if (id == null) return null;
        Entity entity = player.level().getEntity(id);
        if (entity instanceof OWEntity owEntity && entity.isAlive() && isAwayFrom(entity, player)) return owEntity;
        map.remove(player.getUUID(), id);
        return null;
    }

    public static boolean isAwayFrom(@Nullable Entity entity, @Nullable Player player) {
        return entity instanceof IOWCarriedCompanion companion && player != null && companion.awayCarrierId() == player.getId();
    }

    public static boolean isAway(@Nullable Entity entity) {
        return entity instanceof IOWCarriedCompanion companion && companion.awayCarrierId() >= 0;
    }

    private static Map<UUID, Integer> awayMap(Player player) {
        return player.level().isClientSide() ? AWAY_CLIENT : AWAY_SERVER;
    }

    public static @Nullable OWEntity getCarried(@Nullable Player player, int slot) {
        if (player == null) return null;
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof IOWCarriedCompanion companion && passenger instanceof OWEntity owEntity
                    && companion.carrySlot() == slot) return owEntity;
        }
        return null;
    }

    public static @Nullable OWEntity resolveControlledEntity(@Nullable Player player) {
        if (player == null) return null;
        OWEntity piloted = OWRemotePilots.pilotedBy(player);
        if (piloted != null) return piloted;
        if (player.getRootVehicle() instanceof OWEntity mount) return mount;
        return getCarried(player);
    }

    public static boolean isDrivenBy(@Nullable Entity entity, @Nullable Player player) {
        if (entity == null || player == null) return false;
        return isCarried(entity) || isAwayFrom(entity, player) || OWRemotePilots.pilotedBy(player) == entity || entity.getPassengers().indexOf(player) == 0;
    }

    public static boolean isCarried(@Nullable Entity entity) {
        return entity instanceof IOWCarriedCompanion companion && companion.isCarried();
    }
}
