package net.tiew.operationWild.entity.misc;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.effect.OWStun;
import net.tiew.operationWild.entity.animals.aquatic.JellyfishEntity;
import net.tiew.operationWild.networking.packets.to_client.JellyfishShockPacket;
import net.tiew.operationWild.sound.OWSounds;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class JellyfishShock {

    public static final ResourceKey<DamageType> STING = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "jellyfish_sting"));

    public static final int STUN_TICKS = 60;
    public static final int REARM_TICKS = 100;
    public static final int DAMAGE_INTERVAL = 10;
    public static final int SLOWNESS_TICKS = 25;
    public static final int SUBMARINE_JAM_TICKS = 12;
    public static final int ELECTRIFY_HOLD = 8;
    public static final double CONTACT_MARGIN = 0.5;
    public static final int ITEM_FRY_TICKS = 60;
    private static final int ITEM_CONTACT_GAP = 10;
    private static final Map<UUID, long[]> ITEM_CONTACTS = new HashMap<>();

    private static final int PURGE_INTERVAL = 200;
    private static final Map<UUID, Episode> EPISODES = new HashMap<>();
    private static long lastPurge = 0L;

    private JellyfishShock() {
    }

    private static final class Episode {
        long lastContact = Long.MIN_VALUE / 2;
        long lastDamage = Long.MIN_VALUE / 2;
        boolean stunned = false;
    }

    public static boolean canTouch(JellyfishEntity jellyfish, Entity entity) {
        if (entity == jellyfish || !entity.isAlive() || entity.isSpectator()) return false;
        if (entity instanceof JellyfishEntity) return false;
        if (entity instanceof Player player && player.isCreative()) return false;
        if (jellyfish.hasPassenger(entity) || entity == jellyfish.getVehicle()) return false;
        if (entity instanceof net.minecraft.world.entity.decoration.ArmorStand) return false;
        if (entity.getVehicle() instanceof Submarine) return false;
        return entity instanceof LivingEntity || entity instanceof Submarine;
    }

    public static void zap(JellyfishEntity jellyfish, Entity target) {
        zap(jellyfish, target, 1f);
    }

    public static void zap(JellyfishEntity jellyfish, Entity target, float damageFactor) {
        zap(jellyfish, target, damageFactor, 1f);
    }

    public static void zap(JellyfishEntity jellyfish, Entity target, float damageFactor, float effectFactor) {
        if (!(jellyfish.level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        purge(now);

        if (target instanceof Submarine submarine) {
            boolean wasJammed = submarine.isJammed();
            submarine.jam(SUBMARINE_JAM_TICKS);
            Episode episode = EPISODES.computeIfAbsent(target.getUUID(), id -> new Episode());
            boolean pulse = now - episode.lastDamage >= DAMAGE_INTERVAL;
            episode.lastContact = now;
            if (pulse) episode.lastDamage = now;
            jellyfish.onDischarge(target, !wasJammed, pulse);
            if (pulse) playCrackle(jellyfish, target, !wasJammed);
            return;
        }

        if (!(target instanceof LivingEntity living)) return;

        Episode episode = EPISODES.computeIfAbsent(target.getUUID(), id -> new Episode());
        if (now - episode.lastContact > REARM_TICKS) episode.stunned = false;
        episode.lastContact = now;

        boolean jolt = false;
        if (!episode.stunned) {
            episode.stunned = true;
            jolt = true;
            int stunTicks = Math.round(STUN_TICKS * effectFactor);
            if (stunTicks > 0) OWStun.stun(living, stunTicks, false);
        }

        int slowTicks = Math.round(SLOWNESS_TICKS * effectFactor);
        if (slowTicks > 0) living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowTicks, 0, false, false, true));

        boolean pulse = now - episode.lastDamage >= DAMAGE_INTERVAL;
        if (pulse) {
            episode.lastDamage = now;
            living.hurt(sting(level, jellyfish), jellyfish.getShockDamage() * damageFactor);
            playCrackle(jellyfish, target, jolt);
            if (!living.isAlive()) jellyfish.onShockKill(living);
        }

        jellyfish.onDischarge(target, jolt, pulse);

        if ((jolt || pulse) && living instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new JellyfishShockPacket(jellyfish.getId(), jolt));
        }
    }

    public static void zapItem(JellyfishEntity jellyfish, ItemEntity item) {
        if (!(jellyfish.level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        purge(now);

        long[] contact = ITEM_CONTACTS.computeIfAbsent(item.getUUID(), id -> new long[]{now, now});
        if (now - contact[1] > ITEM_CONTACT_GAP) contact[0] = now;
        contact[1] = now;
        long elapsed = now - contact[0];
        boolean jolt = elapsed == 0;
        boolean pulse = elapsed % DAMAGE_INTERVAL == 0;

        jellyfish.onDischarge(item, jolt, pulse);
        RandomSource random = jellyfish.getRandom();
        item.setDeltaMovement(item.getDeltaMovement().add((random.nextDouble() - 0.5) * 0.04, random.nextDouble() * 0.02, (random.nextDouble() - 0.5) * 0.04));
        if (pulse) {
            playCrackle(jellyfish, item, jolt);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, item.getX(), item.getY() + 0.2, item.getZ(), 4, 0.12, 0.12, 0.12, 0.08);
        }

        if (elapsed < ITEM_FRY_TICKS) return;
        ITEM_CONTACTS.remove(item.getUUID());
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, item.getX(), item.getY() + 0.2, item.getZ(), 16, 0.2, 0.2, 0.2, 0.2);
        level.sendParticles(item.isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.LARGE_SMOKE, item.getX(), item.getY() + 0.2, item.getZ(), 10, 0.15, 0.15, 0.15, 0.04);
        level.playSound(null, item.getX(), item.getY(), item.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.6f, 1.6f + random.nextFloat() * 0.3f);
        item.discard();
    }

    public static boolean isEpisodeActive(Entity target) {
        Episode episode = EPISODES.get(target.getUUID());
        return episode != null && target.level().getGameTime() - episode.lastContact <= DAMAGE_INTERVAL;
    }

    public static DamageSource sting(ServerLevel level, JellyfishEntity jellyfish) {
        Holder<DamageType> type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(STING);
        Player carrier = jellyfish.getCarrier();
        return new DamageSource(type, jellyfish, carrier != null ? carrier : jellyfish);
    }

    private static void playCrackle(JellyfishEntity jellyfish, Entity target, boolean jolt) {
        jellyfish.level().playSound(null, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                OWSounds.JELLYFISH_ELECTRIFIED.get(), SoundSource.HOSTILE, jolt ? 1.0f : 0.55f,
                (jolt ? 0.9f : 1.15f) + jellyfish.getRandom().nextFloat() * 0.2f);
    }

    private static void purge(long now) {
        if (now - lastPurge < PURGE_INTERVAL) return;
        lastPurge = now;
        Iterator<Episode> it = EPISODES.values().iterator();
        while (it.hasNext()) {
            Episode episode = it.next();
            if (now - episode.lastContact > REARM_TICKS * 2L) it.remove();
        }
        ITEM_CONTACTS.values().removeIf(contact -> now - contact[1] > ITEM_CONTACT_GAP * 4L);
    }
}
