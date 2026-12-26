package net.tiew.operationWild.event;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.effect.OWStun;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import net.tiew.operationWild.item.custom.DoubleMantisBladeItem;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class MantisLeapHandler {

    public static final int LEAP_TICKS = 11;
    public static final int HOLD_TICKS = 25;
    public static final int PLAYER_HOLD_TICKS = 10;

    private static final int LANDING_GRACE = 3;
    private static final float MIN_FACTOR = 1.0f;
    private static final float MAX_FACTOR = 1.7f;
    private static final double CLAW_REACH = 0.6;
    private static final double CLAW_HEIGHT = 0.25;

    private static final Map<UUID, Leap> LEAPS = new HashMap<>();

    private MantisLeapHandler() {}

    private static final class Leap {
        final float power;
        Vec3 last;
        int age;

        Leap(float power, Vec3 last) {
            this.power = power;
            this.last = last;
        }
    }

    public static void begin(Player player, float power) {
        LEAPS.put(player.getUUID(), new Leap(power, player.position()));
    }

    public static boolean isLeaping(Player player) {
        return LEAPS.containsKey(player.getUUID());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level() instanceof ServerLevel level) tick(level, event.getEntity());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LEAPS.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        LEAPS.clear();
    }

    public static void tick(ServerLevel level, Player player) {
        Leap leap = LEAPS.get(player.getUUID());
        if (leap == null) return;
        ItemStack blade = player.getMainHandItem();
        if (!player.isAlive() || player.isPassenger() || !(blade.getItem() instanceof DoubleMantisBladeItem)) {
            LEAPS.remove(player.getUUID());
            return;
        }

        leap.age++;
        player.resetFallDistance();
        AABB claws = claws(player, leap.last, CLAW_REACH);
        Vec3 from = leap.last;
        leap.last = player.position();
        LivingEntity prey = level.getEntitiesOfClass(LivingEntity.class, claws, target -> DoubleMantisBladeItem.canStrike(player, target)).stream()
                .min(Comparator.comparingDouble(target -> target.distanceToSqr(from))).orElse(null);
        if (prey != null) {
            LEAPS.remove(player.getUUID());
            snap(level, player, prey, blade, leap.power);
        } else if (leap.age >= LEAP_TICKS || leap.age >= LANDING_GRACE && player.onGround()) {
            LEAPS.remove(player.getUUID());
        }
    }

    public static AABB claws(Player player, Vec3 from, double reach) {
        return player.getBoundingBox().expandTowards(from.subtract(player.position())).inflate(reach, CLAW_HEIGHT, reach);
    }

    private static void snap(ServerLevel level, Player player, LivingEntity prey, ItemStack blade, float power) {
        DamageSource source = level.damageSources().playerAttack(player);
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * Mth.lerp(power, MIN_FACTOR, MAX_FACTOR);
        damage = EnchantmentHelper.modifyDamage(level, blade, prey, source, damage);

        player.swing(InteractionHand.MAIN_HAND, true);
        player.setLastHurtMob(prey);
        prey.invulnerableTime = 0;
        Vec3 motion = prey.getDeltaMovement();
        boolean hurt = prey.hurt(source, damage);

        Vec3 back = player.position().subtract(prey.position()).multiply(1, 0, 1).normalize().scale(0.12);
        player.setDeltaMovement(back.x, 0.12, back.z);
        player.hurtMarked = true;

        if (!hurt) {
            level.playSound(null, prey.getX(), prey.getY(0.5), prey.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, SoundSource.PLAYERS, 1f, 1f);
            return;
        }

        EnchantmentHelper.doPostAttackEffectsWithItemSource(level, prey, source, blade);
        blade.hurtAndBreak(2, player, EquipmentSlot.MAINHAND);
        level.playSound(null, prey.getX(), prey.getY(0.5), prey.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1f, 0.8f);
        level.playSound(null, prey.getX(), prey.getY(0.5), prey.getZ(), SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1f, 0.7f);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, prey.getX(), prey.getY(0.6), prey.getZ(), 1, 0, 0, 0, 0);

        if (!prey.isAlive()) {
            player.getCooldowns().removeCooldown(blade.getItem());
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.8f, 1.7f);
            return;
        }
        if (prey instanceof OWBossEntity || prey.getType().is(Tags.EntityTypes.BOSSES)) return;
        prey.setDeltaMovement(motion.x, Math.min(motion.y, 0), motion.z);
        OWStun.stun(prey, prey instanceof Player ? PLAYER_HOLD_TICKS : HOLD_TICKS, false);
    }
}
