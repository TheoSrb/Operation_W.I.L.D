package net.tiew.operationWild.cinematic;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerTickRateManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.networking.packets.to_server.CinematicStatePacket;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OWCinematicSessions {

    private static final TicketType<ChunkPos> TICKET = TicketType.create("ow_cinematic", Comparator.comparingLong(ChunkPos::toLong), 60);
    private static final double MAX_STEP = 0.25;
    private static final double ACCEPT_TIMEOUT = 180.0;
    private static final double START_TIMEOUT = 15.0;
    private static final double END_GRACE = 10.0;
    private static final double SLOW_RAMP = 0.35;
    private static final int CHUNK_INTERVAL = 10;
    private static final int TRACK_INTERVAL = 4;
    private static final double[] LOOK_AHEAD = {0.0, 2.0, 4.0};
    private static final double NEARBY = 24.0;

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static final AtomicInteger IDS = new AtomicInteger();

    private static @Nullable Float savedTickRate;
    private static boolean frozenByUs;

    private OWCinematicSessions() {
    }

    static int begin(ServerPlayer player, OWCinematic cinematic) {
        end(player);
        Session session = new Session(IDS.incrementAndGet(), player, cinematic);
        SESSIONS.put(player.getUUID(), session);
        return session.id;
    }

    static boolean end(ServerPlayer player) {
        Session session = SESSIONS.remove(player.getUUID());
        if (session == null) return false;
        OWCinematicViews.clearServer(player.getUUID());
        updateWorldSpeed(player.server);
        session.fireRemaining();
        return true;
    }

    public static boolean isWatching(ServerPlayer player) {
        return SESSIONS.containsKey(player.getUUID());
    }

    public static void onClientState(ServerPlayer player, int id, int state) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || session.id != id) return;
        switch (state) {
            case CinematicStatePacket.LOADING -> session.accepted = true;
            case CinematicStatePacket.PLAYING -> {
                session.accepted = true;
                session.started = true;
            }
            default -> {
                if (!session.started || session.mayEnd()) end(player);
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (SESSIONS.isEmpty()) return;
        for (Session session : new ArrayList<>(SESSIONS.values())) {
            if (SESSIONS.get(session.player.getUUID()) == session && !session.tick()) OWCinematics.stop(session.player);
        }
        updateWorldSpeed(event.getServer());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (SESSIONS.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) return;
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || !session.accepted || !session.cinematic.settings().protectPlayer()) return;
        if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) end(player);
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) OWCinematics.stop(player);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        SESSIONS.clear();
        OWCinematicViews.clearServer();
        savedTickRate = null;
        frozenByUs = false;
    }

    private static void updateWorldSpeed(MinecraftServer server) {
        ServerTickRateManager ticks = server.tickRateManager();
        float factor = 1f;
        if (!SESSIONS.isEmpty() && SESSIONS.size() >= server.getPlayerCount()) {
            for (Session session : SESSIONS.values()) factor = Math.min(factor, session.worldSpeed());
        }

        if (factor >= 1f) {
            if (frozenByUs) ticks.setFrozen(false);
            if (savedTickRate != null) ticks.setTickRate(savedTickRate);
            frozenByUs = false;
            savedTickRate = null;
            return;
        }
        if (savedTickRate == null) {
            if (ticks.isFrozen() || ticks.isSprinting()) return;
            savedTickRate = ticks.tickrate();
        }
        boolean freeze = factor <= 0f;
        if (freeze != frozenByUs) {
            ticks.setFrozen(freeze);
            frozenByUs = freeze;
        }
        float wanted = freeze ? savedTickRate : Math.max(1f, savedTickRate * factor);
        if (Math.abs(wanted - ticks.tickrate()) > 0.05f) ticks.setTickRate(wanted);
    }

    private static final class Session {
        private final int id;
        private final ServerPlayer player;
        private final OWCinematic cinematic;
        private final OWCinematicPath path;
        private final List<OWCinematic.Trigger> pending;
        private boolean accepted;
        private boolean started;
        private double waited;
        private double clock;
        private long lastNanos = System.nanoTime();
        private int age;

        private Session(int id, ServerPlayer player, OWCinematic cinematic) {
            this.id = id;
            this.player = player;
            this.cinematic = cinematic;
            this.path = cinematic.path(OWCinematicPath.Defaults.SERVER);
            this.pending = new ArrayList<>(cinematic.triggers());
            this.pending.sort(Comparator.comparingDouble(trigger -> trigger.time(path)));
        }

        private double pathTime() {
            return Math.max(0.0, clock - cinematic.settings().flyIn()) * cinematic.settings().speed();
        }

        private double totalTime() {
            return cinematic.settings().flyIn() + path.duration() / cinematic.settings().speed() + cinematic.settings().flyOut();
        }

        private boolean mayEnd() {
            return cinematic.settings().skippable() || cinematic.settings().loop() || clock >= totalTime() - 1.5;
        }

        private boolean tick() {
            long now = System.nanoTime();
            double step = Math.min(MAX_STEP, (now - lastNanos) / 1.0E9);
            lastNanos = now;
            age++;
            if (player.hasDisconnected() || !player.isAlive()) return false;
            if (!accepted) {
                waited += step;
                if (waited > ACCEPT_TIMEOUT) return false;
                age = 0;
                return true;
            }
            if (!started) {
                if (age == 1) waited = 0.0;
                waited += step;
                if (waited > START_TIMEOUT) return false;
            } else {
                clock += step;
                fire();
                if (SESSIONS.get(player.getUUID()) != this) return true;
                if (!path.isLooping() && clock > totalTime() + END_GRACE) return false;
            }
            updateView(age - 1);
            return true;
        }

        private void fire() {
            double time = pathTime();
            while (!pending.isEmpty() && pending.get(0).time(path) <= time) pending.remove(0).action().accept(player);
        }

        private void fireRemaining() {
            List<OWCinematic.Trigger> left = new ArrayList<>(pending);
            pending.clear();
            if (player.hasDisconnected()) return;
            left.forEach(trigger -> trigger.action().accept(player));
        }

        private float worldSpeed() {
            if (!started) return 1f;
            double time = pathTime();
            float slowest = 1f;
            for (OWCinematicEffect effect : cinematic.effects()) {
                if (effect.type() != OWCinematicEffect.Type.SLOW_MOTION) continue;
                double start = effect.startTime(path);
                double elapsed = time - start;
                if (elapsed < 0.0 || elapsed >= effect.duration()) continue;
                double ramp = Math.min(SLOW_RAMP, effect.duration() / 3.0);
                double weight = OWEasing.smoother(Math.min(elapsed, effect.duration() - elapsed) / ramp);
                slowest = Math.min(slowest, weight >= 0.999 ? effect.strength() : Math.max(0.05f, (float) Mth.lerp(weight, 1.0, effect.strength())));
            }
            return slowest;
        }

        private Vec3 anchor() {
            if (cinematic.attachedTo().isEmpty()) return Vec3.ZERO;
            Entity followed = player.serverLevel().getEntity(cinematic.attachedTo().get());
            return followed == null ? player.position() : followed.position();
        }

        private void updateView(int age) {
            double time = pathTime();
            boolean returning = !path.isLooping() && time >= path.duration();
            Vec3 anchor = anchor();
            Vec3 view = returning ? player.position() : path.position(time).add(anchor);
            OWCinematicViews.setServer(player.getUUID(), view);

            ServerLevel level = player.serverLevel();
            if (age % TRACK_INTERVAL == 0) level.getChunkSource().move(player);
            if (age % CHUNK_INTERVAL != 0) return;
            int radius = Math.min(player.server.getPlayerList().getViewDistance(), Math.max(2, player.requestedViewDistance())) + 1;
            for (double ahead : LOOK_AHEAD) {
                Vec3 position = path.position(time + ahead * cinematic.settings().speed()).add(anchor);
                if (position.subtract(player.position()).horizontalDistance() < NEARBY) continue;
                ChunkPos chunk = new ChunkPos(Mth.floor(position.x) >> 4, Mth.floor(position.z) >> 4);
                level.getChunkSource().addRegionTicket(TICKET, chunk, ahead == 0.0 ? radius : Math.max(3, radius / 2), chunk);
            }
        }
    }
}
