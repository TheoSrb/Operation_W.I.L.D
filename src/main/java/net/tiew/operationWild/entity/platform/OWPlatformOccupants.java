package net.tiew.operationWild.entity.platform;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.networking.packets.to_client.PlatformOccupantsPacket;
import net.tiew.operationWild.networking.packets.to_server.PlatformStandPacket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class OWPlatformOccupants {

    public record Occupant(int entityId, float x, float y, float z, float yaw, float headYaw) {}

    private record Reported(int carrierId, Vec3 grid, float yaw, float headYaw, long time) {}

    private static final class Tracked {
        int carrierId;
        Vec3 target;
        Vec3 current;
        Vec3 previous;
        float walkSpeed;
        float yaw;
        float headYaw;
        float currentYaw;
        float currentHeadYaw;
        float previousYaw;
        float previousHeadYaw;
        long lastUpdate;
    }

    private static final int REPORT_TIMEOUT_TICKS = 5;
    private static final int CLIENT_TIMEOUT_TICKS = 10;
    private static final double SMOOTHING = 0.5;
    private static final double SNAP_DISTANCE_SQR = 4.0;
    private static final int STANDING_RELAX_TICKS = 40;
    private static final int CARRIER_JUMP_RELAX_TICKS = 40;

    private static final Map<UUID, Reported> REPORTED = new HashMap<>();
    private static final Set<Integer> NON_EMPTY = new HashSet<>();
    private static final Map<Integer, Tracked> TRACKED = new HashMap<>();

    private OWPlatformOccupants() {
    }

    private static float bodyYaw(Entity entity) {
        return entity instanceof LivingEntity living ? living.yBodyRot : entity.getYRot();
    }

    private static float headYaw(Entity entity) {
        return entity instanceof LivingEntity living ? living.getYHeadRot() : entity.getYRot();
    }

    public static void reportStand(ServerPlayer player, PlatformStandPacket packet) {
        REPORTED.put(player.getUUID(), new Reported(packet.carrierId(), new Vec3(packet.x(), packet.y(), packet.z()),
                packet.yaw(), packet.headYaw(), player.serverLevel().getGameTime()));
    }

    public static boolean isReportedStanding(ServerPlayer player) {
        Reported reported = REPORTED.get(player.getUUID());
        return reported != null && player.serverLevel().getGameTime() - reported.time() <= STANDING_RELAX_TICKS;
    }

    public static int reportedCarrierId(ServerPlayer player) {
        Reported reported = REPORTED.get(player.getUUID());
        return reported == null || player.serverLevel().getGameTime() - reported.time() > STANDING_RELAX_TICKS ? -1 : reported.carrierId();
    }

    public static boolean rideOutCarrierJump(ServerPlayer player) {
        Reported reported = REPORTED.get(player.getUUID());
        if (reported == null || player.serverLevel().getGameTime() - reported.time() > STANDING_RELAX_TICKS) return false;
        Entity carrier = player.serverLevel().getEntity(reported.carrierId());
        if (!(carrier instanceof net.tiew.operationWild.entity.platform.IOWPlatformCarrier platformCarrier)) return false;
        OWPlatform platform = platformCarrier.getPlatform();
        return platform != null && platform.jumpedWithin(CARRIER_JUMP_RELAX_TICKS);
    }

    public static int trackedCarrierId(Entity entity) {
        Tracked tracked = TRACKED.get(entity.getId());
        return tracked == null ? -1 : tracked.carrierId;
    }

    public static void broadcast(OWPlatform platform) {
        Entity carrier = platform.carrier();
        Level level = carrier.level();
        MinecraftServer server = level.getServer();
        if (level.isClientSide() || server == null) return;
        OWPlatformTransform transform = platform.current();
        long now = level.getGameTime();
        List<Occupant> occupants = new ArrayList<>();
        OWPlatformPhysics.forEachServerContact(platform, (entity, grid) -> {
            if (entity instanceof Player) return;
            occupants.add(new Occupant(entity.getId(), (float) grid.x, (float) grid.y, (float) grid.z,
                    Mth.wrapDegrees(bodyYaw(entity) - transform.yaw), Mth.wrapDegrees(headYaw(entity) - transform.yaw)));
        });
        Iterator<Map.Entry<UUID, Reported>> iterator = REPORTED.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Reported> entry = iterator.next();
            Reported reported = entry.getValue();
            if (now - reported.time() > REPORT_TIMEOUT_TICKS * 20L) {
                iterator.remove();
                continue;
            }
            if (reported.carrierId() != carrier.getId() || now - reported.time() > REPORT_TIMEOUT_TICKS) continue;
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null || player.level() != level) continue;
            occupants.add(new Occupant(player.getId(), (float) reported.grid().x, (float) reported.grid().y, (float) reported.grid().z,
                    reported.yaw(), reported.headYaw()));
        }
        boolean hadOccupants = NON_EMPTY.contains(carrier.getId());
        if (occupants.isEmpty() && !hadOccupants) return;
        if (occupants.isEmpty()) NON_EMPTY.remove(carrier.getId());
        else NON_EMPTY.add(carrier.getId());
        PacketDistributor.sendToPlayersTrackingEntity(carrier, new PlatformOccupantsPacket(carrier.getId(), occupants));
    }

    public static void receive(Level level, int carrierId, List<Occupant> occupants) {
        long now = OWPlatformClock.now(level);
        Set<Integer> present = new HashSet<>();
        for (Occupant occupant : occupants) {
            present.add(occupant.entityId());
            Vec3 target = new Vec3(occupant.x(), occupant.y(), occupant.z());
            Tracked tracked = TRACKED.get(occupant.entityId());
            if (tracked == null || tracked.carrierId != carrierId) {
                tracked = new Tracked();
                tracked.current = target;
                tracked.previous = target;
                tracked.currentYaw = occupant.yaw();
                tracked.currentHeadYaw = occupant.headYaw();
                tracked.previousYaw = occupant.yaw();
                tracked.previousHeadYaw = occupant.headYaw();
                TRACKED.put(occupant.entityId(), tracked);
            }
            tracked.carrierId = carrierId;
            tracked.target = target;
            tracked.yaw = occupant.yaw();
            tracked.headYaw = occupant.headYaw();
            tracked.lastUpdate = now;
        }
        TRACKED.entrySet().removeIf(entry -> entry.getValue().carrierId == carrierId && !present.contains(entry.getKey()));
    }

    public static void applyClient(Level level) {
        if (TRACKED.isEmpty()) return;
        long now = OWPlatformClock.now(level);
        Iterator<Map.Entry<Integer, Tracked>> iterator = TRACKED.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, Tracked> entry = iterator.next();
            Tracked tracked = entry.getValue();
            Entity entity = level.getEntity(entry.getKey());
            Entity carrier = level.getEntity(tracked.carrierId);
            OWPlatform platform = carrier instanceof IOWPlatformCarrier platformCarrier ? platformCarrier.getPlatform() : null;
            if (entity == null || entity.isRemoved() || platform == null || !platform.isCollidable()
                    || now - tracked.lastUpdate > CLIENT_TIMEOUT_TICKS || entity.isPassenger() || entity.isControlledByLocalInstance()
                    || (entity instanceof Player player && player.isLocalPlayer())) {
                iterator.remove();
                continue;
            }
            boolean snap = tracked.current.distanceToSqr(tracked.target) > SNAP_DISTANCE_SQR;
            tracked.previous = snap ? tracked.target : tracked.current;
            tracked.current = snap ? tracked.target : tracked.current.lerp(tracked.target, SMOOTHING);
            tracked.previousYaw = tracked.currentYaw;
            tracked.previousHeadYaw = tracked.currentHeadYaw;
            tracked.currentYaw = tracked.previousYaw + Mth.wrapDegrees(tracked.yaw - tracked.previousYaw) * (float) SMOOTHING;
            tracked.currentHeadYaw = tracked.previousHeadYaw + Mth.wrapDegrees(tracked.headYaw - tracked.previousHeadYaw) * (float) SMOOTHING;
            if (snap) {
                tracked.previousYaw = tracked.currentYaw = tracked.yaw;
                tracked.previousHeadYaw = tracked.currentHeadYaw = tracked.headYaw;
            }
            double stride = Math.sqrt((tracked.current.x - tracked.previous.x) * (tracked.current.x - tracked.previous.x)
                    + (tracked.current.z - tracked.previous.z) * (tracked.current.z - tracked.previous.z));
            tracked.walkSpeed += (Math.min((float) stride * 4.0f, 1.0f) - tracked.walkSpeed) * 0.4f;
            OWPlatformTransform transform = platform.current();
            OWPlatformTransform before = platform.previous();
            Vec3 old = before.toWorld(tracked.previous);
            entity.setPos(transform.toWorld(tracked.current));
            entity.xo = entity.xOld = old.x;
            entity.yo = entity.yOld = old.y;
            entity.zo = entity.zOld = old.z;
            float yaw = transform.yaw + tracked.currentYaw;
            float yawO = before.yaw + tracked.previousYaw;
            entity.setYRot(yaw);
            entity.yRotO = yawO;
            if (entity instanceof LivingEntity living) {
                living.yBodyRot = yaw;
                living.yBodyRotO = yawO;
                living.setYHeadRot(transform.yaw + tracked.currentHeadYaw);
                living.yHeadRotO = before.yaw + tracked.previousHeadYaw;
                living.walkAnimation.setSpeed(tracked.walkSpeed);
            }
        }
    }

    public record RenderAnchor(OWPlatform platform, Vec3 previous, Vec3 current) {}

    @javax.annotation.Nullable
    public static RenderAnchor renderAnchor(Entity entity) {
        if (TRACKED.isEmpty()) return null;
        Tracked tracked = TRACKED.get(entity.getId());
        if (tracked == null || tracked.previous == null || entity.isPassenger() || entity.isControlledByLocalInstance()) return null;
        Entity carrier = entity.level().getEntity(tracked.carrierId);
        OWPlatform platform = carrier instanceof IOWPlatformCarrier platformCarrier ? platformCarrier.getPlatform() : null;
        if (platform == null || !platform.isCollidable()) return null;
        return new RenderAnchor(platform, tracked.previous, tracked.current);
    }

    public static void sendLocalStand(Player player) {
        OWPlatformPhysics.StandInfo stand = OWPlatformPhysics.localStand(player);
        if (stand == null) return;
        OWPlatformTransform transform = stand.platform().current();
        PacketDistributor.sendToServer(new PlatformStandPacket(stand.platform().carrier().getId(),
                (float) stand.grid().x, (float) stand.grid().y, (float) stand.grid().z,
                Mth.wrapDegrees(bodyYaw(player) - transform.yaw), Mth.wrapDegrees(headYaw(player) - transform.yaw)));
    }
}
