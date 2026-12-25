package net.tiew.operationWild.entity.misc;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.networking.packets.to_client.SlothStatusPacket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.skin.OWCosmeticSkin;
import org.jetbrains.annotations.Nullable;

public final class SlothStatus {

    public static final int MOSS = 0;
    public static final int REWIND = 1;
    private static final int KINDS = 2;

    private static final Map<Integer, long[]> CLIENT_START = new ConcurrentHashMap<>();
    private static final Map<Integer, long[]> CLIENT_END = new ConcurrentHashMap<>();

    private static final Map<Integer, OWCosmeticSkin> CLIENT_SKIN = new ConcurrentHashMap<>();

    private static volatile boolean renderingRewind = false;
    private static volatile boolean renderingFrozen = false;
    private static final ThreadLocal<Boolean> TICKING_FROZEN = ThreadLocal.withInitial(() -> false);

    private SlothStatus() {}

    public static void mark(LivingEntity target, int kind, int ticks) {
        mark(target, kind, ticks, null);
    }

    public static void mark(LivingEntity target, int kind, int ticks, @Nullable Entity source) {
        if (!(target.level() instanceof ServerLevel)) return;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target, new SlothStatusPacket(target.getId(), kind, Math.max(0, ticks), OWSkinFx.key(source)));
    }

    public static void receive(Entity entity, int kind, int ticks, String skin) {
        if (kind < 0 || kind >= KINDS) return;
        long now = entity.level().getGameTime();
        long[] starts = CLIENT_START.computeIfAbsent(entity.getId(), id -> new long[KINDS]);
        long[] ends = CLIENT_END.computeIfAbsent(entity.getId(), id -> new long[KINDS]);
        if (ticks <= 0) {
            ends[kind] = 0L;
            return;
        }
        OWCosmeticSkin cosmetic = OWSkinFx.byKey(skin);
        if (cosmetic == null) CLIENT_SKIN.remove(entity.getId());
        else CLIENT_SKIN.put(entity.getId(), cosmetic);
        if (ends[kind] <= now) starts[kind] = now;
        ends[kind] = now + ticks;
    }

    public static @Nullable OWCosmeticSkin skin(Entity entity) {
        return CLIENT_SKIN.get(entity.getId());
    }

    public static boolean isActive(Entity entity, int kind) {
        long[] ends = CLIENT_END.get(entity.getId());
        return ends != null && entity.level().getGameTime() < ends[kind];
    }

    public static float elapsed(Entity entity, int kind, float partialTicks) {
        long[] starts = CLIENT_START.get(entity.getId());
        if (starts == null || !isActive(entity, kind)) return -1f;
        return entity.level().getGameTime() - starts[kind] + partialTicks;
    }

    public static float remaining(Entity entity, int kind, float partialTicks) {
        long[] ends = CLIENT_END.get(entity.getId());
        if (ends == null) return 0f;
        return Math.max(0f, ends[kind] - entity.level().getGameTime() - partialTicks);
    }

    public static void forget(int entityId) {
        CLIENT_START.remove(entityId);
        CLIENT_END.remove(entityId);
        CLIENT_SKIN.remove(entityId);
    }

    public static void clear() {
        CLIENT_START.clear();
        CLIENT_END.clear();
        CLIENT_SKIN.clear();
    }

    public static Iterable<Integer> trackedIds() {
        return CLIENT_END.keySet();
    }

    public static void setRenderingRewind(boolean rewinding) {
        renderingRewind = rewinding;
    }

    public static boolean isRenderingRewind() {
        return renderingRewind;
    }

    public static void setTickingFrozen(boolean frozen) {
        TICKING_FROZEN.set(frozen);
    }

    public static boolean isTickingFrozen() {
        return TICKING_FROZEN.get();
    }

    public static void setRenderingFrozen(boolean frozen) {
        renderingFrozen = frozen;
    }

    public static boolean isRenderingFrozen() {
        return renderingFrozen;
    }

    public static boolean isOutOfTime(Entity entity) {
        return entity.level().isClientSide() ? isFrozenOnClient(entity) : SlothMossFreeze.isFrozen(entity);
    }

    public static boolean isFrozenOnClient(Entity entity) {
        return entity.level().isClientSide() && isActive(entity, MOSS) && !isActive(entity, REWIND);
    }

    public static float frozenBob(Entity entity) {
        long[] starts = CLIENT_START.get(entity.getId());
        long frozenFor = starts == null ? 0L : entity.level().getGameTime() - starts[MOSS];
        return entity.tickCount - frozenFor;
    }
}
