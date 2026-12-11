package net.tiew.operationWild.entity.passives;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity;
import net.tiew.operationWild.entity.animals.aquatic.MantaEntity;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.entity.animals.flying.CondorEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.animals.terrestrial.LionEntity;
import net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity;
import net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import net.tiew.operationWild.entity.misc.TranquilizerDart;
import net.tiew.operationWild.networking.packets.to_client.OrcaSonarChasersPacket;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OWSpeciesPassives {

    public static final float CHAMELEON_VISIBILITY = 0.7f;

    public static final double HAMMERHEAD_RADIUS = 16.0;
    public static final float HAMMERHEAD_DAMAGE_BONUS = 0.25f;

    public static final double LION_RADIUS = 10.0;
    private static final double LION_CALM_SCAN = 24.0;

    public static final double MANTA_RADIUS = 24.0;
    public static final double MANTA_SPEED_BONUS = 0.25;
    public static final float MANTA_ENERGY_SAVING = 0.4f;

    public static final int CONDOR_FALL_GRACE_TICKS = 60;

    public static final double TARANTULA_SLIDE_SPEED = 0.12;

    public static final double GIRAFFE_RADIUS = 64.0;
    public static final double KOMODO_RADIUS = 48.0;
    public static final double ORCA_SONAR_RADIUS = 40.0;
    public static final int ORCA_SONAR_PERIOD_TICKS = 60;
    public static final double VULTURE_SCENT_RADIUS = 64.0;

    private static final int REFRESH_TICKS = 10;
    private static final int AURA_LINGER_TICKS = 15;

    private static final ResourceLocation MANTA_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "manta_hydrodynamics_speed");
    private static final ResourceLocation MANTA_SWIM_ID =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "manta_hydrodynamics_swim");

    private static final Map<UUID, Long> ROYAL_PRESENCE = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> HYDRODYNAMIC = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> CONDOR_GRACE = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> WALL_SLIDE = new ConcurrentHashMap<>();
    private static final Map<UUID, Double> LAST_Y = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> POTION_SHIELDED = new ConcurrentHashMap<>();

    private OWSpeciesPassives() {}

    public static boolean carries(Player player, Class<? extends OWEntity> species) {
        for (Entity passenger : player.getPassengers()) {
            if (species.isInstance(passenger) && passenger instanceof OWEntity companion && companion.isTame() && companion.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private static boolean carriesChameleon(Entity entity) {
        if (entity instanceof Player player && carries(player, ChameleonEntity.class)) return true;
        for (Entity passenger : entity.getPassengers()) {
            if (passenger instanceof Player rider && carries(rider, ChameleonEntity.class)) return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
        Entity looking = event.getLookingEntity();
        if (!(looking instanceof Mob)) return;
        LivingEntity seen = event.getEntity();
        if (!carriesChameleon(seen)) return;
        if (OWAllies.areAllies(looking, seen)) return;
        event.modifyVisibility(CHAMELEON_VISIBILITY);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        DamageSource source = event.getSource();

        if (victim instanceof RhinocerosEntity rhino && rhino.isTame() && isProjectileHit(source)) {
            deflect(rhino, source);
            event.setCanceled(true);
            return;
        }

        if (source.is(DamageTypeTags.IS_FALL)) {
            UUID id = victim.getUUID();
            if (isActive(CONDOR_GRACE, id, victim) || isActive(WALL_SLIDE, id, victim)) {
                event.setCanceled(true);
                return;
            }
        }

        if (source.getEntity() instanceof LivingEntity attacker && victim instanceof Mob mob
                && targetsSideOf(mob, attacker) && hasHammerheadNearby(attacker)) {
            event.setAmount(event.getAmount() * (1f + HAMMERHEAD_DAMAGE_BONUS));
            if (victim.level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.ENCHANTED_HIT, victim.getX(), victim.getY(0.6), victim.getZ(),
                        6, victim.getBbWidth() * 0.3, victim.getBbHeight() * 0.25, victim.getBbWidth() * 0.3, 0.15);
            }
        }
    }

    private static boolean isProjectileHit(DamageSource source) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof TranquilizerDart) return false;
        if (source.is(DamageTypeTags.IS_PROJECTILE)) return true;
        return direct instanceof Projectile && !source.is(DamageTypeTags.IS_EXPLOSION);
    }

    private static void deflect(RhinocerosEntity rhino, DamageSource source) {
        if (!(rhino.level() instanceof ServerLevel server)) return;
        Entity direct = source.getDirectEntity();
        Vec3 at = direct != null ? direct.position() : rhino.position().add(0, rhino.getBbHeight() * 0.6, 0);
        server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 8, 0.15, 0.15, 0.15, 0.25);
        server.playSound(null, at.x, at.y, at.z, SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL,
                0.7f, 0.75f + rhino.getRandom().nextFloat() * 0.2f);
    }

    private static boolean targetsSideOf(Mob mob, LivingEntity attacker) {
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive()) return false;
        if (target == attacker || target == attacker.getRootVehicle() || target.getRootVehicle() == attacker) return true;
        return OWAllies.areAllies(target, attacker);
    }

    private static boolean hasHammerheadNearby(LivingEntity attacker) {
        UUID side = OWAllies.sideOf(attacker);
        if (side == null) return false;
        AABB box = attacker.getBoundingBox().inflate(HAMMERHEAD_RADIUS);
        double radiusSqr = HAMMERHEAD_RADIUS * HAMMERHEAD_RADIUS;
        for (HammerheadSharkEntity shark : attacker.level().getEntitiesOfClass(HammerheadSharkEntity.class, box,
                s -> s.isTame() && s.isAlive() && !s.isBaby())) {
            if (shark.distanceToSqr(attacker) <= radiusSqr && OWAllies.sameSide(attacker.level(), side, shark.getOwnerUUID())) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()) return;
        LivingEntity next = event.getNewAboutToBeSetTarget();
        if (next == null || !isRoyalProtected(next)) return;
        if (!isCalmedByLion(mob) || isRetaliating(mob, next)) return;
        event.setCanceled(true);
    }

    private static boolean isCalmedByLion(Mob mob) {
        return mob instanceof Enemy && !(mob instanceof OWBossEntity) && !(mob instanceof OWEntity);
    }

    private static boolean isRetaliating(Mob mob, LivingEntity target) {
        LivingEntity hurtBy = mob.getLastHurtByMob();
        if (hurtBy == null) return false;
        return hurtBy == target || hurtBy.getRootVehicle() == target || target.getRootVehicle() == hurtBy
                || hurtBy.getRootVehicle() == target.getRootVehicle();
    }

    private static boolean isRoyalProtected(LivingEntity entity) {
        if (entity instanceof Player player) return isActive(ROYAL_PRESENCE, player.getUUID(), player);
        for (Entity passenger : entity.getPassengers()) {
            if (passenger instanceof Player rider && isActive(ROYAL_PRESENCE, rider.getUUID(), rider)) return true;
        }
        return false;
    }

    private static boolean isActive(Map<UUID, Long> map, UUID id, Entity entity) {
        Long until = map.get(id);
        if (until == null) return false;
        if (until >= entity.level().getGameTime()) return true;
        map.remove(id, until);
        return false;
    }

    private static boolean nearAlliedLion(Player player) {
        if (player.getRootVehicle() instanceof LionEntity mount && mount.isTame()) return true;
        AABB box = player.getBoundingBox().inflate(LION_RADIUS);
        double radiusSqr = LION_RADIUS * LION_RADIUS;
        for (LionEntity lion : player.level().getEntitiesOfClass(LionEntity.class, box, l -> l.isTame() && l.isAlive())) {
            if (lion.distanceToSqr(player) <= radiusSqr && OWAllies.isOnSideOf(player, lion.getOwnerUUID())) return true;
        }
        return false;
    }

    private static void calmHostiles(Player player) {
        Entity mount = player.getRootVehicle();
        AABB box = player.getBoundingBox().inflate(LION_CALM_SCAN);
        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, box, OWSpeciesPassives::isCalmedByLion)) {
            LivingEntity target = mob.getTarget();
            if (target == null) continue;
            if (target != player && target != mount) continue;
            if (isRetaliating(mob, target)) continue;
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level level = player.level();

        tickWallSlide(player);

        if (level.isClientSide()) return;
        long now = level.getGameTime();

        if (player.tickCount % REFRESH_TICKS == 0 && nearAlliedLion(player)) {
            boolean wasProtected = isActive(ROYAL_PRESENCE, player.getUUID(), player);
            ROYAL_PRESENCE.put(player.getUUID(), now + AURA_LINGER_TICKS);
            if (!wasProtected || player.tickCount % 20 == 0) calmHostiles(player);
        }

        if (player instanceof ServerPlayer serverPlayer && player.tickCount % REFRESH_TICKS == 0
                && player.getRootVehicle() instanceof OrcaEntity orca && orca.isTame()) {
            sendOrcaChasers(serverPlayer, orca);
        }

        if (isActive(CONDOR_GRACE, player.getUUID(), player)) {
            player.resetFallDistance();
        }

        if (isActive(HYDRODYNAMIC, player.getUUID(), player) && player.isUnderWater()
                && player.getAirSupply() < player.getMaxAirSupply() && player.tickCount % 5 < 2) {
            player.setAirSupply(player.getAirSupply() + 1);
        }
    }

    private static void sendOrcaChasers(ServerPlayer player, OrcaEntity orca) {
        List<Integer> ids = new ArrayList<>();
        AABB box = orca.getBoundingBox().inflate(ORCA_SONAR_RADIUS);
        for (Mob mob : orca.level().getEntitiesOfClass(Mob.class, box, m -> m.isAlive() && m != orca)) {
            LivingEntity target = mob.getTarget();
            if (target == null) continue;
            if (target != player && target != orca && target.getRootVehicle() != orca) continue;
            ids.add(mob.getId());
            if (ids.size() >= 64) break;
        }
        PacketDistributor.sendToPlayer(player, new OrcaSonarChasersPacket(ids));
    }

    private static void tickWallSlide(Player player) {
        if (!player.level().isClientSide()) {
            tickWallSlideServer(player);
            return;
        }
        if (!canWallSlide(player)) return;
        Vec3 motion = player.getDeltaMovement();
        if (motion.y >= -TARANTULA_SLIDE_SPEED) return;
        player.setDeltaMovement(motion.x, -TARANTULA_SLIDE_SPEED, motion.z);
        player.resetFallDistance();

        Level level = player.level();
        if (player.tickCount % 3 != 0) return;
        BlockPos wall = findWall(player);
        if (wall == null) return;
        BlockState state = level.getBlockState(wall);
        Vec3 look = Vec3.atCenterOf(wall).subtract(player.position()).multiply(1, 0, 1).normalize();
        double x = player.getX() + look.x * player.getBbWidth() * 0.55;
        double z = player.getZ() + look.z * player.getBbWidth() * 0.55;
        level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, state), x, player.getY() + 0.4, z, 0, 0.05, 0);
        if (player.tickCount % 9 == 0) {
            level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.SPIDER_STEP, SoundSource.PLAYERS,
                    0.18f, 1.3f + player.getRandom().nextFloat() * 0.2f, false);
        }
    }

    private static void tickWallSlideServer(Player player) {
        UUID id = player.getUUID();
        Double previous = LAST_Y.put(id, player.getY());
        if (previous == null || player.onGround()) return;
        if (player.getAbilities().flying || player.isFallFlying() || player.isInWater() || player.isInLava()) return;
        if (player.onClimbable() || player.isPassenger() || player.isSpectator()) return;
        if (!carries(player, TarantulaEntity.class)) return;
        double descent = previous - player.getY();
        if (descent <= 0 || descent > TARANTULA_SLIDE_SPEED + 0.1) return;
        if (!touchesWall(player)) return;
        player.resetFallDistance();
        WALL_SLIDE.put(id, player.level().getGameTime() + 6);
    }

    private static boolean touchesWall(Player player) {
        net.minecraft.world.phys.AABB box = player.getBoundingBox();
        net.minecraft.world.phys.AABB probe = box.inflate(0.12, -0.05, 0.12);
        return !player.level().noCollision(player, probe);
    }

    private static boolean canWallSlide(Player player) {
        if (player.onGround() || !player.horizontalCollision) return false;
        if (player.getAbilities().flying || player.isFallFlying() || player.isInWater() || player.isInLava()) return false;
        if (player.onClimbable() || player.isPassenger() || player.isSpectator()) return false;
        return carries(player, TarantulaEntity.class);
    }

    private static BlockPos findWall(Player player) {
        BlockPos feet = BlockPos.containing(player.getX(), player.getY() + 0.5, player.getZ());
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : new BlockPos[]{feet.north(), feet.south(), feet.east(), feet.west()}) {
            BlockState state = player.level().getBlockState(pos);
            if (state.isAir() || state.getCollisionShape(player.level(), pos).isEmpty()) continue;
            double dist = Vec3.atCenterOf(pos).distanceToSqr(player.position());
            if (dist < bestDist) {
                bestDist = dist;
                best = pos;
            }
        }
        return best;
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        UUID id = entity.getUUID();
        if (isActive(CONDOR_GRACE, id, entity) || isActive(WALL_SLIDE, id, entity)) {
            event.setDamageMultiplier(0f);
        }
    }

    @SubscribeEvent
    public static void onMount(EntityMountEvent event) {
        if (!event.isDismounting() || event.getLevel().isClientSide()) return;
        if (!(event.getEntityMounting() instanceof Player player)) return;
        if (!(event.getEntityBeingMounted() instanceof CondorEntity condor) || !condor.isTame()) return;
        CONDOR_GRACE.put(player.getUUID(), event.getLevel().getGameTime() + CONDOR_FALL_GRACE_TICKS);
        player.resetFallDistance();
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        if (entity instanceof MantaEntity manta && manta.tickCount % REFRESH_TICKS == 0) refreshMantaAura(manta);
        if (entity instanceof LivingEntity living) applyHydrodynamics(living);
    }

    private static void refreshMantaAura(MantaEntity manta) {
        if (!manta.isTame() || !manta.isAlive() || manta.isBaby()) return;
        UUID side = manta.getOwnerUUID();
        if (side == null) return;
        long until = manta.level().getGameTime() + AURA_LINGER_TICKS;
        double radiusSqr = MANTA_RADIUS * MANTA_RADIUS;
        AABB box = manta.getBoundingBox().inflate(MANTA_RADIUS);
        for (LivingEntity ally : manta.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != manta && e.isAlive())) {
            if (ally.distanceToSqr(manta) > radiusSqr) continue;
            if (!OWAllies.isOnSideOf(ally, side)) continue;
            HYDRODYNAMIC.put(ally.getUUID(), until);
        }
    }

    private static void applyHydrodynamics(LivingEntity living) {
        UUID id = living.getUUID();
        Long until = HYDRODYNAMIC.get(id);
        if (until == null) return;
        boolean active = until >= living.level().getGameTime();
        if (!active) HYDRODYNAMIC.remove(id, until);
        boolean boosted = active && living.isInWater();
        setModifier(living.getAttribute(Attributes.MOVEMENT_SPEED), MANTA_SPEED_ID, boosted);
        setModifier(living.getAttribute(NeoForgeMod.SWIM_SPEED), MANTA_SWIM_ID, boosted);
        if (!boosted || living.tickCount % 6 != 0) return;
        Vec3 motion = living.getDeltaMovement();
        if (motion.horizontalDistanceSqr() < 0.01 || !(living.level() instanceof ServerLevel server)) return;
        Vec3 back = living.position().subtract(motion.normalize().scale(living.getBbWidth() * 0.6));
        server.sendParticles(ParticleTypes.BUBBLE, back.x, back.y + living.getBbHeight() * 0.4, back.z,
                2, 0.1, 0.1, 0.1, 0.02);
    }

    public static boolean isHydrodynamic(LivingEntity living) {
        if (!living.isInWater()) return false;
        Long until = HYDRODYNAMIC.get(living.getUUID());
        if (until == null) return false;
        if (until >= living.level().getGameTime()) return true;
        HYDRODYNAMIC.remove(living.getUUID(), until);
        return false;
    }

    public static float scaleEnergyGain(OWEntity entity, float current, float next) {
        if (next <= current || entity.level().isClientSide() || !isHydrodynamic(entity)) return next;
        return current + (next - current) * (1f - MANTA_ENERGY_SAVING);
    }

    private static void setModifier(AttributeInstance attribute, ResourceLocation id, boolean active) {
        if (attribute == null) return;
        boolean present = attribute.hasModifier(id);
        if (active && !present) {
            attribute.addTransientModifier(new AttributeModifier(id, MANTA_SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if (!active && present) {
            attribute.removeModifier(id);
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof ThrownPotion potion) || potion.level().isClientSide()) return;
        long now = potion.level().getGameTime();
        AABB splash = potion.getBoundingBox().inflate(4.0, 2.0, 4.0);
        for (RhinocerosEntity rhino : potion.level().getEntitiesOfClass(RhinocerosEntity.class, splash, RhinocerosEntity::isTame)) {
            POTION_SHIELDED.put(rhino.getUUID(), now + 1);
            deflect(rhino, potion.damageSources().thrown(potion, potion.getOwner()));
        }
        if (event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof RhinocerosEntity rhino && rhino.isTame()) {
            POTION_SHIELDED.put(rhino.getUUID(), now + 1);
        }
    }

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof RhinocerosEntity) || entity.level().isClientSide()) return;
        if (isActive(POTION_SHIELDED, entity.getUUID(), entity)) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        ROYAL_PRESENCE.remove(id);
        HYDRODYNAMIC.remove(id);
        CONDOR_GRACE.remove(id);
        WALL_SLIDE.remove(id);
        LAST_Y.remove(id);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ROYAL_PRESENCE.clear();
        HYDRODYNAMIC.clear();
        CONDOR_GRACE.clear();
        WALL_SLIDE.clear();
        LAST_Y.clear();
        POTION_SHIELDED.clear();
    }
}
