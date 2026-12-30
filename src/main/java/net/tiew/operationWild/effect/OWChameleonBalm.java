package net.tiew.operationWild.effect;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import net.tiew.operationWild.networking.packets.to_client.ChameleonBalmSyncPacket;
import net.tiew.operationWild.sound.OWSounds;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OWChameleonBalm {

    private static final int STILL_TICKS = 20;
    private static final double MOVE_TOLERANCE_SQR = 0.0009;
    private static final double TOUCH_DISTANCE = 2.5;
    private static final double FORGET_RADIUS = 48.0;
    private static final int FORGET_INTERVAL = 10;

    private static final Map<ServerPlayer, Watch> WATCHES = new WeakHashMap<>();

    private OWChameleonBalm() {}

    private static final class Watch {
        Vec3 last;
        int still;
        boolean hidden;
    }

    public static boolean isHidden(LivingEntity living) {
        if (!(living instanceof ServerPlayer player)) return false;
        Watch watch = WATCHES.get(player);
        return watch != null && watch.hidden;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Watch watch = WATCHES.get(player);
        if (!player.hasEffect(OWEffects.CHAMELEON_BALM) || !player.isAlive()) {
            if (watch == null) return;
            if (watch.hidden) reveal(player, watch);
            WATCHES.remove(player);
            return;
        }
        if (watch == null) {
            watch = new Watch();
            watch.last = player.position();
            WATCHES.put(player, watch);
        }

        boolean moved = player.position().distanceToSqr(watch.last) > MOVE_TOLERANCE_SQR;
        watch.last = player.position();
        boolean busy = moved || player.swinging || player.isUsingItem() || player.hurtTime > 0 || player.isPassenger() || player.isVehicle();
        watch.still = busy ? 0 : watch.still + 1;
        if (busy && watch.hidden) {
            reveal(player, watch);
        } else if (!watch.hidden && watch.still >= STILL_TICKS) {
            watch.hidden = true;
            announce(player, true, OWSounds.CHAMELEON_CAMOUFLAGE.get());
            loseTrack(player);
        } else if (watch.hidden && watch.still % FORGET_INTERVAL == 0) {
            loseTrack(player);
        }
    }

    private static void reveal(ServerPlayer player, Watch watch) {
        watch.hidden = false;
        announce(player, false, OWSounds.CHAMELEON_CAMOUFLAGE_BREAK.get());
    }

    private static void announce(ServerPlayer player, boolean hidden, SoundEvent sound) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ChameleonBalmSyncPacket(player.getId(), hidden));
        player.level().playSound(null, player.getX(), player.getY(0.5), player.getZ(), sound, SoundSource.PLAYERS, 0.4f, 1.1f);
    }

    private static void loseTrack(ServerPlayer player) {
        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(FORGET_RADIUS), mob -> isFooled(mob, player))) {
            if (mob.getTarget() == player) mob.setTarget(null);
            if (mob.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                    && mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).filter(target -> target == player).isPresent()) {
                mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            }
        }
    }

    private static boolean isFooled(LivingEntity seeker, LivingEntity hidden) {
        return !(seeker instanceof OWBossEntity) && !seeker.getType().is(Tags.EntityTypes.BOSSES) && seeker.distanceTo(hidden) > TOUCH_DISTANCE;
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewAboutToBeSetTarget();
        if (target != null && isHidden(target) && isFooled(event.getEntity(), target)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (!isHidden(event.getEntity())) return;
        if (event.getLookingEntity() instanceof LivingEntity seeker && !isFooled(seeker, event.getEntity())) return;
        event.modifyVisibility(0.0);
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && isHidden(target) && event.getEntity() instanceof ServerPlayer watcher) {
            PacketDistributor.sendToPlayer(watcher, new ChameleonBalmSyncPacket(target.getId(), true));
        }
    }
}
