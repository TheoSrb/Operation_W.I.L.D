package net.tiew.operationWild.entity.resurrection;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.component.SoulData;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.RitualSyncPacket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OWResurrectionManager {

    private OWResurrectionManager() {}

    public static final double NO_NATURAL_SPAWN_RADIUS = 36.0;
    public static final double NO_BUILD_RADIUS = OWRitualRules.ARENA_RADIUS + 2.0;
    private static final int SYNC_KEEPALIVE_TICKS = 40;

    private static final Map<UUID, OWResurrectionRitual> ACTIVE = new LinkedHashMap<>();
    private static final Map<UUID, RitualSyncPacket> LAST_SYNC = new HashMap<>();

    public static OWResurrectionRitual byPlayer(UUID playerUuid) {
        for (OWResurrectionRitual r : ACTIVE.values()) {
            if (r.getPlayerUuid().equals(playerUuid)) return r;
        }
        return null;
    }

    public static boolean hasActiveRitual(UUID playerUuid) {
        return byPlayer(playerUuid) != null;
    }

    public static String tryStart(ServerPlayer player, UUID soulId) {
        if (hasActiveRitual(player.getUUID())) return "ritual.ow.deny.busy";
        if (!(player.level() instanceof ServerLevel level)) return "ritual.ow.deny.no_space";
        int slot = OWRitualRules.findSoulSlot(player, soulId);
        if (slot < 0) return "ritual.ow.deny.no_soul";
        SoulData data = player.getInventory().getItem(slot).get(net.tiew.operationWild.component.OWDataComponentTypes.SOUL_DATA.get());
        if (data == null || data.isEmpty()) return "ritual.ow.deny.no_soul";
        OWRitualRules.Check failure = OWRitualRules.firstFailure(player, data);
        if (failure != null) return OWRitualRules.denyKey(failure);

        Vec3 anchor = OWRitualRules.anchorFor(level, player);
        for (OWResurrectionRitual other : ACTIVE.values()) {
            if (other.isProtecting() && other.isNear(anchor.x, anchor.y, anchor.z, OWRitualRules.MIN_RITUAL_SPACING)) {
                return "ritual.ow.deny.nearby";
            }
        }
        OWResurrectionRitual ritual = new OWResurrectionRitual(level, player, data, anchor);
        if (!ritual.start(player)) return "ritual.ow.deny.no_space";
        ACTIVE.put(ritual.getRitualId(), ritual);
        sync(player, ritual);
        return null;
    }

    public static void abandon(ServerPlayer player) {
        OWResurrectionRitual ritual = byPlayer(player.getUUID());
        if (ritual != null && ritual.isProtecting()) ritual.fail(player, OWResurrectionRitual.FailReason.ABANDONED);
    }

    private static OWResurrectionRitual ritualOf(Entity entity) {
        if (!entity.getPersistentData().hasUUID(OWResurrectionRitual.TAG_RITUAL)) return null;
        return ACTIVE.get(entity.getPersistentData().getUUID(OWResurrectionRitual.TAG_RITUAL));
    }

    private static boolean isRitualMob(Entity entity) {
        return entity != null && entity.getPersistentData().hasUUID(OWResurrectionRitual.TAG_RITUAL);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (ACTIVE.isEmpty()) return;
        Iterator<OWResurrectionRitual> it = ACTIVE.values().iterator();
        while (it.hasNext()) {
            OWResurrectionRitual ritual = it.next();
            ritual.tick();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(ritual.getPlayerUuid());
            if (ritual.isFinished()) {
                if (player != null) sendSync(player, new RitualSyncPacket(false, 0, 0, 0, 0), true);
                LAST_SYNC.remove(ritual.getPlayerUuid());
                it.remove();
            } else if (player != null) {
                sync(player, ritual);
            }
        }
    }

    private static void sync(ServerPlayer player, OWResurrectionRitual ritual) {
        sendSync(player, new RitualSyncPacket(true, ritual.getMusicPhase(), ritual.getDisplayedWave(),
                ritual.getTotalWaves(), ritual.getRemaining()), false);
    }

    private static void sendSync(ServerPlayer player, RitualSyncPacket packet, boolean force) {
        RitualSyncPacket last = LAST_SYNC.get(player.getUUID());
        if (force || !packet.equals(last) || player.tickCount % SYNC_KEEPALIVE_TICKS == 0) {
            OWNetworkHandler.sendToClient(packet, player);
            LAST_SYNC.put(player.getUUID(), packet);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        OWResurrectionRitual ritual = byPlayer(player.getUUID());
        if (ritual != null) {
            ritual.fail(player, OWResurrectionRitual.FailReason.DISCONNECTED);
            ACTIVE.remove(ritual.getRitualId());
        }
        LAST_SYNC.remove(player.getUUID());
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            OWNetworkHandler.sendToClient(new RitualSyncPacket(false, 0, 0, 0, 0), player);
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        for (OWResurrectionRitual ritual : new ArrayList<>(ACTIVE.values())) {
            ritual.fail(event.getServer().getPlayerList().getPlayer(ritual.getPlayerUuid()), OWResurrectionRitual.FailReason.SERVER);
        }
        ACTIVE.clear();
        LAST_SYNC.clear();
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        OWResurrectionRitual ritual = byPlayer(player.getUUID());
        if (ritual != null && ritual.isProtecting()) ritual.fail(player, OWResurrectionRitual.FailReason.DIED);
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        Entity entity = event.getEntity();
        if (isRitualMob(entity)) {
            OWResurrectionRitual ritual = ritualOf(entity);
            if (ritual == null || !ritual.isProtecting()) event.setCanceled(true);
            return;
        }
        if (ACTIVE.isEmpty()) return;
        Entity owner = null;
        if (entity instanceof Vex vex) owner = vex.getOwner();
        else if (entity instanceof OwnableEntity ownable) owner = ownable.getOwner();
        else if (entity instanceof TraceableEntity traceable) owner = traceable.getOwner();
        if (owner != null && entity instanceof Mob mob) {
            OWResurrectionRitual ritual = ritualOf(owner);
            if (ritual != null && ritual.isProtecting()) ritual.adoptMinion(mob);
        }
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (ACTIVE.isEmpty()) return;
        MobSpawnType type = event.getSpawnType();
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION
                && type != MobSpawnType.PATROL && type != MobSpawnType.REINFORCEMENT
                && type != MobSpawnType.JOCKEY) {
            return;
        }
        for (OWResurrectionRitual ritual : ACTIVE.values()) {
            if (ritual.isProtecting() && ritual.isNear(event.getX(), event.getY(), event.getZ(), NO_NATURAL_SPAWN_RADIUS)) {
                event.setSpawnCancelled(true);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) return;
        OWResurrectionRitual ritual = ritualOf(mob);
        if (ritual == null || !ritual.isProtecting()) return;
        LivingEntity proposed = event.getNewAboutToBeSetTarget();
        LivingEntity redirected = ritual.redirectTarget(mob, proposed);
        if (redirected != proposed) event.setNewAboutToBeSetTarget(redirected);
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        Entity source = event.getSource().getEntity();
        if (source == null || !source.getPersistentData().getBoolean(OWRitualElite.VENOM_TAG)) return;
        if (event.getNewDamage() <= 0f) return;
        LivingEntity victim = event.getEntity();
        if (victim instanceof net.tiew.operationWild.entity.misc.SoulGhostEntity) return;
        victim.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), source);
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (ACTIVE.isEmpty()) return;
        Entity direct = event.getExplosion().getDirectSourceEntity();
        Entity indirect = event.getExplosion().getIndirectSourceEntity();
        if (isRitualMob(direct) || isRitualMob(indirect)) event.getAffectedBlocks().clear();
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (ACTIVE.isEmpty() || !(event.getEntity() instanceof Player)) return;
        if (insideProtectedZone(event.getPos())) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer sp) denyBuild(sp);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (ACTIVE.isEmpty()) return;
        if (insideProtectedZone(event.getPos())) {
            event.setCanceled(true);
            if (event.getPlayer() instanceof ServerPlayer sp) denyBuild(sp);
        }
    }

    private static boolean insideProtectedZone(BlockPos pos) {
        for (OWResurrectionRitual ritual : ACTIVE.values()) {
            if (ritual.isProtecting() && ritual.isNear(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, NO_BUILD_RADIUS)) {
                return true;
            }
        }
        return false;
    }

    private static void denyBuild(ServerPlayer player) {
        player.displayClientMessage(Component.translatable("ritual.ow.deny.no_build").withStyle(ChatFormatting.RED), true);
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (isRitualMob(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onXpDrop(LivingExperienceDropEvent event) {
        if (isRitualMob(event.getEntity())) event.setCanceled(true);
    }
}
