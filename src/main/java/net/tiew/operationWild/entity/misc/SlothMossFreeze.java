package net.tiew.operationWild.entity.misc;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.tiew.operationWild.OperationWild;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class SlothMossFreeze {

    private static final ResourceLocation SPEED_ID = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sloth_moss_speed");
    private static final ResourceLocation FLYING_ID = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sloth_moss_flying_speed");
    private static final ResourceLocation JUMP_ID = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sloth_moss_jump");
    private static final ResourceLocation KNOCKBACK_ID = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sloth_moss_knockback");
    private static final ResourceLocation BLAST_ID = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sloth_moss_blast_knockback");

    private static final Map<LivingEntity, Freeze> FROZEN = new WeakHashMap<>();

    private static final class Freeze {
        private int ticks;
        private final float yRot;
        private final float xRot;
        private final float headRot;
        private final float bodyRot;

        private Freeze(LivingEntity victim, int ticks) {
            this.ticks = ticks;
            this.yRot = victim.getYRot();
            this.xRot = victim.getXRot();
            this.headRot = victim.getYHeadRot();
            this.bodyRot = victim.yBodyRot;
        }
    }

    private SlothMossFreeze() {}

    public static void freeze(LivingEntity victim, int ticks) {
        if (!(victim.level() instanceof ServerLevel) || ticks <= 0 || !victim.isAlive()) return;
        Freeze current = FROZEN.get(victim);
        boolean fresh = current == null;
        if (fresh) FROZEN.put(victim, new Freeze(victim, ticks));
        else current.ticks = Math.max(current.ticks, ticks);
        if (fresh) {
            victim.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 1.0f, 1.4f);
            victim.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.NEUTRAL, 0.7f, 0.6f);
        }
        lock(victim, Attributes.MOVEMENT_SPEED, SPEED_ID);
        lock(victim, Attributes.FLYING_SPEED, FLYING_ID);
        lock(victim, Attributes.JUMP_STRENGTH, JUMP_ID);
        lock(victim, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_ID, 1.0, AttributeModifier.Operation.ADD_VALUE);
        lock(victim, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, BLAST_ID, 1.0, AttributeModifier.Operation.ADD_VALUE);
        halt(victim, FROZEN.get(victim));
        victim.hurtMarked = true;
    }

    public static boolean isFrozen(Entity entity) {
        return entity instanceof LivingEntity living && !living.level().isClientSide() && FROZEN.containsKey(living);
    }

    public static void release(LivingEntity victim) {
        if (FROZEN.remove(victim) == null) return;
        unlock(victim);
        SlothStatus.mark(victim, SlothStatus.MOSS, 0);
    }

    public static void haltMob(Mob mob) {
        mob.getNavigation().stop();
        mob.setJumping(false);
        mob.setSpeed(0f);
        mob.setZza(0f);
        mob.setXxa(0f);
        mob.setYya(0f);
        if (mob instanceof Creeper creeper) creeper.setSwellDir(-1);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (FROZEN.isEmpty()) return;
        List<LivingEntity> expired = new ArrayList<>();
        Iterator<Map.Entry<LivingEntity, Freeze>> iterator = FROZEN.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<LivingEntity, Freeze> entry = iterator.next();
            LivingEntity victim = entry.getKey();
            if (victim == null) {
                iterator.remove();
                continue;
            }
            Freeze freeze = entry.getValue();
            int left = --freeze.ticks;
            if (left <= 0 || victim.isRemoved() || !victim.isAlive()) {
                iterator.remove();
                expired.add(victim);
                continue;
            }
            if (!(victim instanceof Player)) halt(victim, freeze);
        }
        expired.forEach(victim -> {
            unlock(victim);
            if (victim.isAlive()) {
                victim.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.2f, 0.8f);
                victim.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.BELL_RESONATE, SoundSource.NEUTRAL, 0.35f, 1.8f);
            }
        });
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (isFrozen(event.getEntity()) && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setCanceled(true);
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker && attacker != event.getEntity() && isFrozen(attacker)
                && event.getSource().getDirectEntity() == attacker) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onKnockBack(LivingKnockBackEvent event) {
        if (isFrozen(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event) {
        if (isFrozen(event.getEntity()) || isFrozen(event.getTarget())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        new ArrayList<>(FROZEN.keySet()).forEach(victim -> {
            if (victim != null) unlock(victim);
        });
        FROZEN.clear();
    }

    private static void halt(LivingEntity victim, Freeze freeze) {
        if (freeze != null && !(victim instanceof Player)) {
            victim.setYRot(freeze.yRot);
            victim.yRotO = freeze.yRot;
            victim.setXRot(freeze.xRot);
            victim.xRotO = freeze.xRot;
            victim.setYHeadRot(freeze.headRot);
            victim.yHeadRotO = freeze.headRot;
            victim.yBodyRot = freeze.bodyRot;
            victim.yBodyRotO = freeze.bodyRot;
        }
        Vec3 motion = victim.getDeltaMovement();
        victim.setDeltaMovement(0.0, Math.min(motion.y, 0.0), 0.0);
        if (victim instanceof Mob mob) haltMob(mob);
        if (victim instanceof net.tiew.operationWild.entity.OWEntity beast && beast.isCombo()) beast.resetCombo(0);
    }

    private static void lock(LivingEntity victim, Holder<Attribute> attribute, ResourceLocation id) {
        lock(victim, attribute, id, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void lock(LivingEntity victim, Holder<Attribute> attribute, ResourceLocation id, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = victim.getAttribute(attribute);
        if (instance == null || instance.hasModifier(id)) return;
        instance.addTransientModifier(new AttributeModifier(id, amount, operation));
    }

    private static void unlock(LivingEntity victim) {
        unlock(victim, Attributes.MOVEMENT_SPEED, SPEED_ID);
        unlock(victim, Attributes.FLYING_SPEED, FLYING_ID);
        unlock(victim, Attributes.JUMP_STRENGTH, JUMP_ID);
        unlock(victim, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_ID);
        unlock(victim, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, BLAST_ID);
    }

    private static void unlock(LivingEntity victim, Holder<Attribute> attribute, ResourceLocation id) {
        AttributeInstance instance = victim.getAttribute(attribute);
        if (instance != null) instance.removeModifier(id);
    }
}
