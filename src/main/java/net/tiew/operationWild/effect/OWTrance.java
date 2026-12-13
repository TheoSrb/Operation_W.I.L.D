package net.tiew.operationWild.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import net.tiew.operationWild.networking.packets.to_client.TranceSyncPacket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class OWTrance {

    private static final Map<Integer, long[]> CLIENT_TRANCES = new ConcurrentHashMap<>();

    private OWTrance() {}

    public static boolean isEntranced(Entity entity) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) return false;
        if (living.hasEffect(OWEffects.TRANCE)) return true;
        if (!entity.level().isClientSide()) return false;
        long[] window = CLIENT_TRANCES.get(entity.getId());
        return window != null && entity.level().getGameTime() < window[1];
    }

    public static boolean canBeEntranced(LivingEntity target) {
        return target instanceof Mob && target.isAlive() && !(target instanceof OWBossEntity) && !(target instanceof Player);
    }

    public static boolean entrance(LivingEntity target, int ticks) {
        if (target.level().isClientSide() || ticks <= 0 || !canBeEntranced(target)) return false;
        MobEffectInstance current = target.getEffect(OWEffects.TRANCE);
        if (current != null && current.getDuration() >= ticks) return false;
        target.addEffect(new MobEffectInstance(OWEffects.TRANCE, ticks, 0, false, false, true));
        if (target instanceof Mob mob) {
            OWStun.stopGoals(mob);
            mob.getNavigation().stop();
            mob.setTarget(null);
            mob.setAggressive(false);
        }
        sync(target, ticks);
        return true;
    }

    public static void breakTrance(LivingEntity target) {
        if (target.level().isClientSide() || !target.hasEffect(OWEffects.TRANCE)) return;
        target.removeEffect(OWEffects.TRANCE);
    }

    public static void sync(LivingEntity target, int ticks) {
        if (!(target.level() instanceof ServerLevel)) return;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target, new TranceSyncPacket(target.getId(), Math.max(0, ticks)));
    }

    public static void receive(Entity entity, int ticks) {
        if (ticks <= 0) {
            CLIENT_TRANCES.remove(entity.getId());
            return;
        }
        long now = entity.level().getGameTime();
        long[] window = CLIENT_TRANCES.get(entity.getId());
        long start = window != null && now < window[1] ? window[0] : now;
        CLIENT_TRANCES.put(entity.getId(), new long[]{start, now + ticks});
    }

    public static long clientTranceStart(Entity entity) {
        long[] window = CLIENT_TRANCES.get(entity.getId());
        return window == null ? -1L : window[0];
    }

    public static Map<Integer, long[]> clientTrances() {
        return CLIENT_TRANCES;
    }
}
