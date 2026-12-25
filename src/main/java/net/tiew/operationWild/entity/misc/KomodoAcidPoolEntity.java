package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.particle.EmpressFx;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.UUID;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.skin.OWSkinFxSource;

public class KomodoAcidPoolEntity extends Entity implements OWSkinFxSource {

    @Override
    public Entity skinFxSource() {
        return owner();
    }

    private static final DustParticleOptions POOL_ACID = new DustParticleOptions(new Vector3f(0.55f, 0.85f, 0.18f), 1.1f);
    private static final DustParticleOptions POOL_FUME = new DustParticleOptions(new Vector3f(0.70f, 0.78f, 0.30f), 0.8f);
    private static final double POOL_HEIGHT = 1.0;

    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(KomodoAcidPoolEntity.class, EntityDataSerializers.FLOAT);

    private int life = 0;
    private @Nullable UUID ownerUuid;
    private @Nullable KomodoDragonEntity cachedOwner;

    public KomodoAcidPoolEntity(EntityType<? extends KomodoAcidPoolEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static KomodoAcidPoolEntity spawn(ServerLevel level, @Nullable KomodoDragonEntity owner, Vec3 at) {
        KomodoAcidPoolEntity pool = new KomodoAcidPoolEntity(OWEntityRegistry.KOMODO_ACID_POOL.get(), level);
        pool.setPos(at.x, at.y, at.z);
        pool.entityData.set(RADIUS, OWAttacksConstants.KomodoDragon.POOL_RADIUS);
        if (owner != null) {
            pool.ownerUuid = owner.getUUID();
            pool.cachedOwner = owner;
        }
        level.addFreshEntity(pool);
        EmpressFx.decal(level, EmpressFx.SPORE, OWSkinFx.rgb(owner, EmpressFx.TOXIC, false), at.add(0, 0.02, 0), OWAttacksConstants.KomodoDragon.POOL_RADIUS,
                OWAttacksConstants.KomodoDragon.POOL_DURATION_TICKS, level.random.nextFloat() * 360f);
        return pool;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(RADIUS, OWAttacksConstants.KomodoDragon.POOL_RADIUS);
    }

    public float getRadius() {
        return this.entityData.get(RADIUS);
    }

    private @Nullable KomodoDragonEntity owner() {
        if (cachedOwner != null && !cachedOwner.isRemoved()) return cachedOwner;
        if (ownerUuid != null && this.level() instanceof ServerLevel level && level.getEntity(ownerUuid) instanceof KomodoDragonEntity komodo) {
            cachedOwner = komodo;
            return komodo;
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;

        life++;
        if (life >= OWAttacksConstants.KomodoDragon.POOL_DURATION_TICKS) {
            this.discard();
            return;
        }

        float radius = getRadius();
        if (life % 4 == 0) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double distance = Math.sqrt(this.random.nextDouble()) * radius;
            double x = this.getX() + Math.cos(angle) * distance;
            double z = this.getZ() + Math.sin(angle) * distance;
            level.sendParticles(OWSkinFx.tint(this, POOL_ACID), x, this.getY() + 0.08, z, 1, 0.05, 0.0, 0.05, 0.0);
            level.sendParticles(OWSkinFx.tint(this, POOL_FUME), x, this.getY() + 0.25, z, 1, 0.1, 0.15, 0.1, 0.01);
        }
        if (life % 12 == 0) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE_POP), this.getX(), this.getY() + 0.1, this.getZ(), 3, radius * 0.5, 0.02, radius * 0.5, 0.0);
        }
        if (life % 30 == 0) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.NEUTRAL, 0.4f, 0.6f);
        }

        if (life % OWAttacksConstants.KomodoDragon.POOL_TICK_INTERVAL == 0) poisonOccupants(level, radius);
    }

    private void poisonOccupants(ServerLevel level, float radius) {
        AABB area = new AABB(this.getX() - radius, this.getY() - 0.25, this.getZ() - radius,
                this.getX() + radius, this.getY() + POOL_HEIGHT, this.getZ() + radius);
        KomodoDragonEntity komodo = owner();
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (!living.isAlive() || living.isSpectator()) continue;
            if (living instanceof Player player && player.isCreative()) continue;
            if (komodo != null && komodo.isAcidAlly(living)) continue;
            double dx = living.getX() - this.getX();
            double dz = living.getZ() - this.getZ();
            if (dx * dx + dz * dz > radius * radius) continue;
            living.addEffect(new MobEffectInstance(MobEffects.POISON, OWAttacksConstants.KomodoDragon.POOL_POISON_TICKS,
                    OWAttacksConstants.KomodoDragon.POOL_POISON_AMPLIFIER), komodo);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.life = tag.getInt("life");
        if (tag.hasUUID("owner")) this.ownerUuid = tag.getUUID("owner");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("life", this.life);
        if (this.ownerUuid != null) tag.putUUID("owner", this.ownerUuid);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
