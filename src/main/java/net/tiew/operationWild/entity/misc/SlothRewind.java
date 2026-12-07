package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.networking.packets.to_client.SlothRewindPathPacket;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.SlothEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Sloth;
import net.tiew.operationWild.sound.OWSounds;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class SlothRewind {

    private static final net.minecraft.core.particles.DustParticleOptions REWIND_END_DUST =
            new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1.0f, 0.84f, 0.22f), 1.0f);
    private static final Map<LivingEntity, History> HISTORY = new WeakHashMap<>();
    private static final Map<LivingEntity, Replay> REPLAYS = new WeakHashMap<>();

    private SlothRewind() {}

    public record Frame(double x, double y, double z, float yRot, float xRot, float headRot, float bodyRot) {

        public static Frame of(LivingEntity entity) {
            return new Frame(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot(), entity.getYHeadRot(), entity.yBodyRot);
        }
    }

    private static final class History {
        private final ArrayDeque<Frame> frames = new ArrayDeque<>();
        private long lastTick = Long.MIN_VALUE;
    }

    private static final class Replay {
        private final List<Frame> path;
        private final boolean hadNoAi;
        private final boolean hadNoGravity;
        private final int duration;
        private int tick = 0;

        private Replay(List<Frame> path, boolean hadNoAi, boolean hadNoGravity, int duration) {
            this.path = path;
            this.hadNoAi = hadNoAi;
            this.hadNoGravity = hadNoGravity;
            this.duration = duration;
        }
    }

    public static void record(SlothEntity sloth) {
        if (!(sloth.level() instanceof ServerLevel level) || !sloth.isCarried()) return;
        long now = level.getGameTime();
        AABB area = sloth.getBoundingBox().inflate(Sloth.REWIND_TRACK_RADIUS);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && !e.isSpectator())) {
            if (REPLAYS.containsKey(entity)) continue;
            History history = HISTORY.computeIfAbsent(entity, e -> new History());
            if (history.lastTick == now) continue;
            if (history.lastTick != Long.MIN_VALUE && now - history.lastTick > 2) history.frames.clear();
            history.lastTick = now;
            history.frames.addFirst(Frame.of(entity));
            while (history.frames.size() > Sloth.REWIND_HISTORY_TICKS + 1) history.frames.removeLast();
        }
    }

    public static boolean start(LivingEntity victim, SlothEntity sloth) {
        if (!(victim.level() instanceof ServerLevel level)) return false;
        if (!victim.isAlive() || victim.isSpectator() || victim.isPassenger()) return false;
        if (victim instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        if (sloth.isAlly(victim) || SlothEntity.isBoss(victim) || REPLAYS.containsKey(victim)) return false;

        SlothMossFreeze.release(victim);
        return begin(level, victim, Sloth.REWIND_REPLAY_TICKS);
    }

    public static boolean startSelf(Player carrier) {
        if (!(carrier.level() instanceof ServerLevel level)) return false;
        if (!carrier.isAlive() || carrier.isSpectator() || carrier.isPassenger() || REPLAYS.containsKey(carrier)) return false;
        if (!begin(level, carrier, Sloth.REWIND_SELF_REPLAY_TICKS)) return false;
        for (net.minecraft.world.entity.Entity passenger : carrier.getIndirectPassengers()) {
            if (!(passenger instanceof LivingEntity living)) continue;
            HISTORY.remove(living);
            SlothStatus.mark(living, SlothStatus.REWIND, Sloth.REWIND_SELF_REPLAY_TICKS + 2);
        }
        double y = carrier.getY() + carrier.getBbHeight() * 0.5;
        level.sendParticles(REWIND_END_DUST, carrier.getX(), y, carrier.getZ(), 24, 0.5, 0.6, 0.5, 0.0);
        level.sendParticles(ParticleTypes.ENCHANT, carrier.getX(), y + 0.6, carrier.getZ(), 30, 0.6, 0.6, 0.6, 0.8);
        level.playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(), net.minecraft.sounds.SoundEvents.BELL_BLOCK,
                SoundSource.PLAYERS, 1.2f, 0.6f);
        return true;
    }

    private static boolean begin(ServerLevel level, LivingEntity victim, int duration) {
        History history = HISTORY.get(victim);
        List<Frame> path = new ArrayList<>();
        path.add(Frame.of(victim));
        if (history != null) path.addAll(history.frames);
        if (path.size() < 3) return false;

        boolean hadNoAi = victim instanceof Mob mob && mob.isNoAi();
        if (victim instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setNoAi(true);
        }
        boolean hadNoGravity = victim.isNoGravity();
        victim.setNoGravity(true);
        REPLAYS.put(victim, new Replay(path, hadNoAi, hadNoGravity, duration));
        if (victim instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new SlothRewindPathPacket(duration, List.copyOf(path)));
        }
        HISTORY.remove(victim);

        SlothStatus.mark(victim, SlothStatus.REWIND, duration + 2);
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), OWSounds.SLOTH_REWIND_VICTIM.get(), SoundSource.NEUTRAL, 1.0f,
                0.9f + level.random.nextFloat() * 0.2f);
        return true;
    }

    public static boolean isReplaying(LivingEntity entity) {
        return REPLAYS.containsKey(entity);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (REPLAYS.isEmpty()) return;
        Iterator<Map.Entry<LivingEntity, Replay>> iterator = REPLAYS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<LivingEntity, Replay> entry = iterator.next();
            LivingEntity victim = entry.getKey();
            Replay replay = entry.getValue();
            if (victim == null || victim.isRemoved() || !victim.isAlive()) {
                if (victim != null) restore(victim, replay);
                iterator.remove();
                continue;
            }
            replay.tick++;
            float progress = Mth.clamp(replay.tick / (float) replay.duration, 0f, 1f);
            if (!(victim instanceof ServerPlayer)) apply(victim, sample(replay.path, ease(progress)));
            else holdPlayer((ServerPlayer) victim);
            if (progress >= 1f) {
                finish(victim, replay);
                iterator.remove();
            }
        }
    }

    public static boolean isShielded(net.minecraft.world.entity.Entity entity) {
        if (entity instanceof LivingEntity living && REPLAYS.containsKey(living)) return true;
        return entity.getRootVehicle() instanceof LivingEntity root && root != entity && REPLAYS.containsKey(root);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (isShielded(event.getEntity()) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onKnockBack(LivingKnockBackEvent event) {
        if (isShielded(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (isShielded(event.getTarget())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        REPLAYS.forEach((victim, replay) -> {
            if (victim != null) restore(victim, replay);
        });
        REPLAYS.clear();
        HISTORY.clear();
    }

    public static float ease(float t) {
        return t < 0.5f ? 4f * t * t * t : 1f - (float) Math.pow(-2f * t + 2f, 3) / 2f;
    }

    public static Frame sample(List<Frame> path, float t) {
        float index = t * (path.size() - 1);
        int from = Mth.clamp(Mth.floor(index), 0, path.size() - 1);
        int to = Math.min(from + 1, path.size() - 1);
        float f = index - from;
        Frame a = path.get(from);
        Frame b = path.get(to);
        return new Frame(Mth.lerp(f, a.x, b.x), Mth.lerp(f, a.y, b.y), Mth.lerp(f, a.z, b.z),
                Mth.rotLerp(f, a.yRot, b.yRot), Mth.lerp(f, a.xRot, b.xRot),
                Mth.rotLerp(f, a.headRot, b.headRot), Mth.rotLerp(f, a.bodyRot, b.bodyRot));
    }

    private static void apply(LivingEntity victim, Frame frame) {
        victim.setDeltaMovement(Vec3.ZERO);
        victim.fallDistance = 0f;
        if (victim instanceof ServerPlayer player) {
            player.connection.teleport(frame.x, frame.y, frame.z, frame.yRot, frame.xRot);
            return;
        }
        victim.setPos(frame.x, frame.y, frame.z);
        victim.setYRot(frame.yRot);
        victim.setXRot(frame.xRot);
        victim.setYHeadRot(frame.headRot);
        victim.yBodyRot = frame.bodyRot;
        victim.hurtMarked = true;
    }

    private static void holdPlayer(ServerPlayer player) {
        player.resetFallDistance();
    }

    private static void finish(LivingEntity victim, Replay replay) {
        if (victim instanceof ServerPlayer player) {
            Frame end = replay.path.get(replay.path.size() - 1);
            if (player.distanceToSqr(end.x, end.y, end.z) > 1.0) {
                player.connection.teleport(end.x, end.y, end.z, end.yRot, end.xRot);
            }
        }
        restore(victim, replay);
        if (!(victim.level() instanceof ServerLevel level)) return;
        double y = victim.getY() + victim.getBbHeight() * 0.5;
        level.sendParticles(REWIND_END_DUST, victim.getX(), y, victim.getZ(), 30, victim.getBbWidth() * 0.6,
                victim.getBbHeight() * 0.4, victim.getBbWidth() * 0.6, 0.0);
        level.sendParticles(ParticleTypes.WAX_ON, victim.getX(), y, victim.getZ(), 10, 0.3, 0.4, 0.3, 0.5);
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), OWSounds.SLOTH_REWIND_END.get(), SoundSource.NEUTRAL, 0.9f, 1.0f);
        SlothStatus.mark(victim, SlothStatus.REWIND, 0);
    }

    private static void restore(LivingEntity victim, Replay replay) {
        if (victim instanceof Mob mob) mob.setNoAi(replay.hadNoAi);
        victim.setNoGravity(replay.hadNoGravity);
        victim.setDeltaMovement(Vec3.ZERO);
        victim.fallDistance = 0f;
        victim.hurtMarked = true;
        HISTORY.remove(victim);
    }
}
