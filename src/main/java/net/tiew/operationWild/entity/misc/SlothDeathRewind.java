package net.tiew.operationWild.entity.misc;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.SlothEntity;
import net.tiew.operationWild.networking.packets.to_client.SlothDeathRewindPacket;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class SlothDeathRewind {


    public static final int WINDOW_TICKS = 100;

    private static final Map<UUID, Pending> PENDING = new HashMap<>();
    private static final Set<UUID> DYING = new HashSet<>();

    private SlothDeathRewind() {}

    private static final class Pending {
        private final DamageSource source;
        private final Vec3 position;
        private final float yRot;
        private final float xRot;
        private int ticks = WINDOW_TICKS;

        private Pending(DamageSource source, Vec3 position, float yRot, float xRot) {
            this.source = source;
            this.position = position;
            this.yRot = yRot;
            this.xRot = xRot;
        }
    }

    public static boolean isPending(Entity entity) {
        return entity instanceof Player && PENDING.containsKey(entity.getUUID());
    }

    @Nullable
    private static SlothEntity rewindSloth(ServerPlayer player) {
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof SlothEntity sloth && sloth.canRewindCarrierDeath()) return sloth;
        }
        return null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        UUID id = player.getUUID();
        if (DYING.contains(id) || PENDING.containsKey(id)) return;
        if (player.isCreative() || player.isSpectator()) return;
        if (event.getSource().is(DamageTypes.GENERIC_KILL)) return;
        if (rewindSloth(player) == null || !SlothRewind.hasHistory(player)) return;

        event.setCanceled(true);
        Component message = player.getCombatTracker().getDeathMessage();
        player.setHealth(1f);
        if (player.isPassenger()) player.stopRiding();
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        PENDING.put(id, new Pending(event.getSource(), player.position(), player.getYRot(), player.getXRot()));
        PacketDistributor.sendToPlayer(player, new SlothDeathRewindPacket(WINDOW_TICKS, message));

        ServerLevel level = player.serverLevel();
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.7f, 0.6f);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) return;
        Iterator<Map.Entry<UUID, Pending>> iterator = PENDING.entrySet().iterator();
        Map<ServerPlayer, Pending> expired = new HashMap<>();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Pending> entry = iterator.next();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            Pending pending = entry.getValue();
            if (player == null || player.isRemoved()) {
                iterator.remove();
                continue;
            }
            hold(player, pending);
            if (--pending.ticks <= 0) expired.put(player, pending);
        }
        expired.forEach((player, pending) -> {
            PENDING.remove(player.getUUID());
            die(player, pending.source);
        });
    }

    public static void trigger(ServerPlayer player) {
        Pending pending = PENDING.get(player.getUUID());
        if (pending != null) resolve(player, pending);
    }

    private static void hold(ServerPlayer player, Pending pending) {
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        if (player.getHealth() < 1f) player.setHealth(1f);
        player.setAirSupply(Math.max(player.getAirSupply(), 0));
        if (player.position().distanceToSqr(pending.position) > 0.0025) {
            player.connection.teleport(pending.position.x, pending.position.y, pending.position.z, pending.yRot, pending.xRot);
        }
        if (player.tickCount % 4 == 0) {
            player.serverLevel().sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1.0f, 0.84f, 0.22f), 0.8f),
                    player.getX(), player.getY() + 0.9, player.getZ(), 3, 0.35, 0.5, 0.35, 0.0);
        }
    }

    private static void resolve(ServerPlayer player, Pending pending) {
        SlothEntity sloth = rewindSloth(player);
        PENDING.remove(player.getUUID());
        if (sloth != null && SlothRewind.startSelf(player, sloth)) {
            sloth.consumeDeathRewind();
            OWAdvancementAwards.grant(player, OWAdvancements.NOT_TODAY);
            PacketDistributor.sendToPlayer(player, new SlothDeathRewindPacket(0, Component.empty()));
            return;
        }
        die(player, pending.source);
    }

    public static void giveUp(ServerPlayer player) {
        Pending pending = PENDING.remove(player.getUUID());
        if (pending != null) die(player, pending.source);
    }

    private static void die(ServerPlayer player, DamageSource source) {
        UUID id = player.getUUID();
        DYING.add(id);
        try {
            player.setHealth(0f);
            player.die(source);
        } finally {
            DYING.remove(id);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (isPending(entity) && !DYING.contains(entity.getUUID())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onKnockBack(LivingKnockBackEvent event) {
        if (isPending(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) giveUp(player);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        PENDING.clear();
        DYING.clear();
    }
}
