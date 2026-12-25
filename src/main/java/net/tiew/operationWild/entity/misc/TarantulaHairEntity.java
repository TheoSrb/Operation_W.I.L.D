package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class TarantulaHairEntity extends Projectile {

    private static final DustParticleOptions HIT_DUST = new DustParticleOptions(new Vector3f(0.85f, 0.62f, 0.3f), 0.7f);
    private static final EntityDataAccessor<Boolean> DATA_LANDED =
            SynchedEntityData.defineId(TarantulaHairEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int LANDED_TICKS = 24;

    private int life = 0;
    private int landedAt = -1;
    private float flutterPhase;
    private float spin;

    public TarantulaHairEntity(EntityType<? extends TarantulaHairEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.flutterPhase = this.random.nextFloat() * Mth.TWO_PI;
        this.spin = (this.random.nextFloat() - 0.5f) * 40f;
    }

    public static TarantulaHairEntity launch(ServerLevel level, TarantulaEntity tarantula, Vec3 origin, Vec3 landing, int flightTicks) {
        TarantulaHairEntity hair = new TarantulaHairEntity(OWEntityRegistry.TARANTULA_HAIR.get(), level);
        hair.setOwner(tarantula);
        hair.setPos(origin.x, origin.y, origin.z);
        double t = Math.max(1, flightTicks);
        double g = OWAttacksConstants.Tarantula.HAIR_GRAVITY;
        Vec3 delta = landing.subtract(origin);
        Vec3 velocity = new Vec3(delta.x / t, (delta.y + 0.5 * g * t * t) / t, delta.z / t);
        hair.setDeltaMovement(velocity);
        hair.alignToMotion(velocity);
        hair.xRotO = hair.getXRot();
        hair.yRotO = hair.getYRot();
        level.addFreshEntity(hair);
        return hair;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_LANDED, false);
    }

    public boolean isLanded() {
        return this.entityData.get(DATA_LANDED);
    }

    private void alignToMotion(Vec3 velocity) {
        double horizontal = velocity.horizontalDistance();
        this.setYRot((float) (Mth.atan2(velocity.x, velocity.z) * Mth.RAD_TO_DEG) + spin * life * 0.1f);
        this.setXRot((float) (Mth.atan2(velocity.y, horizontal) * Mth.RAD_TO_DEG));
    }

    @Override
    public void tick() {
        super.tick();
        life++;
        this.xRotO = this.getXRot();
        this.yRotO = this.getYRot();

        if (isLanded()) {
            if (!this.level().isClientSide() && landedAt >= 0 && life - landedAt > LANDED_TICKS) this.discard();
            if (!this.level().isClientSide() && landedAt < 0) landedAt = life;
            return;
        }

        Vec3 velocity = nextVelocity(this.getDeltaMovement());
        this.setDeltaMovement(velocity);

        if (!this.level().isClientSide()) {
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) {
                this.onHit(hit);
                if (this.isRemoved() || isLanded()) return;
            }
            if (life >= OWAttacksConstants.Tarantula.HAIR_LIFETIME_TICKS) {
                this.discard();
                return;
            }
        }

        this.setPos(this.getX() + velocity.x, this.getY() + velocity.y, this.getZ() + velocity.z);
        alignToMotion(velocity);

        if (this.level().isClientSide() && life % 3 == 0 && velocity.y < 0) {
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.WHITE_ASH), this.getX(), this.getY(), this.getZ(), 0, -0.01, 0);
        }
    }

    private Vec3 nextVelocity(Vec3 velocity) {
        double vy = velocity.y - OWAttacksConstants.Tarantula.HAIR_GRAVITY;
        double vx = velocity.x;
        double vz = velocity.z;
        if (vy < -OWAttacksConstants.Tarantula.HAIR_TERMINAL_FALL) {
            vy = -OWAttacksConstants.Tarantula.HAIR_TERMINAL_FALL;
            vx *= 0.94;
            vz *= 0.94;
            double flutter = OWAttacksConstants.Tarantula.HAIR_FLUTTER;
            vx += Mth.sin(life * 0.45f + flutterPhase) * flutter;
            vz += Mth.cos(life * 0.38f + flutterPhase) * flutter;
        }
        return new Vec3(vx, vy, vz);
    }

    public float fadeScale(float partialTick) {
        float age = life + partialTick;
        float grow = Mth.clamp(age / 3f, 0f, 1f);
        if (isLanded() && landedAt >= 0) {
            return grow * Mth.clamp(1f - (age - landedAt) / LANDED_TICKS, 0f, 1f);
        }
        float remaining = OWAttacksConstants.Tarantula.HAIR_LIFETIME_TICKS - age;
        return grow * Mth.clamp(remaining / 6f, 0f, 1f);
    }

    private @Nullable TarantulaEntity tarantula() {
        return this.getOwner() instanceof TarantulaEntity tarantula ? tarantula : null;
    }

    private @Nullable LivingEntity livingOf(Entity target) {
        if (target instanceof LivingEntity living) return living;
        if (target instanceof net.neoforged.neoforge.entity.PartEntity<?> part && part.getParent() instanceof LivingEntity parent) return parent;
        return null;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!target.isAlive() || target.isSpectator() || !target.isPickable()) return false;
        LivingEntity living = livingOf(target);
        if (living == null) return false;
        TarantulaEntity tarantula = tarantula();
        if (tarantula == null) return false;
        Entity carrier = tarantula.getCarrier();
        if (living == tarantula || living == carrier) return false;
        return tarantula.isUltimateFoe(living);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity living = livingOf(result.getEntity());
        TarantulaEntity tarantula = tarantula();
        if (living == null || tarantula == null) {
            this.discard();
            return;
        }
        if (tarantula.registerHairHit(living)) {
            living.invulnerableTime = 0;
            Entity attacker = tarantula.getCarrier() != null ? tarantula.getCarrier() : tarantula;
            living.hurt(this.damageSources().mobProjectile(this, attacker instanceof LivingEntity source ? source : tarantula),
                    OWAttacksConstants.Tarantula.HAIR_DAMAGE);
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, OWAttacksConstants.Tarantula.HAIR_ITCH_TICKS, 0), tarantula);
            level.sendParticles(OWSkinFx.tint(this, HIT_DUST), this.getX(), this.getY(), this.getZ(), 4, 0.12, 0.12, 0.12, 0.02);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), this.getX(), this.getY(), this.getZ(), 2, 0.1, 0.1, 0.1, 0.1);
            if (this.random.nextInt(3) == 0) {
                level.playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES,
                        SoundSource.NEUTRAL, 0.35f, 1.8f + this.random.nextFloat() * 0.2f);
            }
        }
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        Vec3 at = result.getLocation();
        this.setPos(at.x, at.y, at.z);
        this.setDeltaMovement(Vec3.ZERO);
        this.entityData.set(DATA_LANDED, true);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0;
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
