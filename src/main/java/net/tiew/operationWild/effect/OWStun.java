package net.tiew.operationWild.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.networking.packets.to_client.StunSyncPacket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class OWStun {

    private static final Map<Integer, long[]> CLIENT_STUNS = new ConcurrentHashMap<>();

    private OWStun() {}

    public static boolean isStunned(Entity entity) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) return false;
        if (living.hasEffect(OWEffects.STUNNED)) return true;
        if (!entity.level().isClientSide()) return false;
        long[] window = CLIENT_STUNS.get(entity.getId());
        return window != null && entity.level().getGameTime() < window[1];
    }

    public static void stun(LivingEntity target, int ticks) {
        stun(target, ticks, true);
    }

    public static void stun(LivingEntity target, int ticks, boolean withSound) {
        if (target.level().isClientSide() || ticks <= 0 || !target.isAlive()) return;
        MobEffectInstance current = target.getEffect(OWEffects.STUNNED);
        if (current != null && current.getDuration() >= ticks) return;
        target.addEffect(new MobEffectInstance(OWEffects.STUNNED, ticks, 0, false, false, true));
        freeze(target);
        if (withSound) target.level().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.RAVAGER_STUNNED, SoundSource.HOSTILE, 0.9f, 1.15f + target.getRandom().nextFloat() * 0.2f);
        sync(target, ticks);
    }

    public static void freeze(LivingEntity target) {
        if (target instanceof net.minecraft.world.entity.player.Player) return;
        if (target instanceof net.tiew.operationWild.entity.OWEntity owEntity) owEntity.onStunned();
        if (target instanceof net.minecraft.world.entity.Mob mob) {
            stopGoals(mob);
            mob.getNavigation().stop();
            mob.setJumping(false);
        }
        Vec3 motion = target.getDeltaMovement();
        target.setDeltaMovement(0, Math.min(motion.y, 0), 0);
        target.hurtMarked = true;
    }

    public static void stopGoals(net.minecraft.world.entity.Mob mob) {
        mob.goalSelector.getAvailableGoals().stream()
                .filter(net.minecraft.world.entity.ai.goal.WrappedGoal::isRunning)
                .toList()
                .forEach(net.minecraft.world.entity.ai.goal.WrappedGoal::stop);
    }

    public static void sync(LivingEntity target, int ticks) {
        if (!(target.level() instanceof ServerLevel)) return;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target, new StunSyncPacket(target.getId(), Math.max(0, ticks)));
    }

    public static void receive(Entity entity, int ticks) {
        if (ticks <= 0) {
            CLIENT_STUNS.remove(entity.getId());
            return;
        }
        long now = entity.level().getGameTime();
        CLIENT_STUNS.put(entity.getId(), new long[]{now, now + ticks});
    }

    public static long clientStunStart(Entity entity) {
        long[] window = CLIENT_STUNS.get(entity.getId());
        return window == null ? -1L : window[0];
    }

    public static Map<Integer, long[]> clientStuns() {
        return CLIENT_STUNS;
    }

    public static Vec3 headTop(Entity entity) {
        return new Vec3(entity.getX(), entity.getY() + entity.getBbHeight(), entity.getZ());
    }
}
