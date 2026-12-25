package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.terrestrial.KomodoDragonEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import org.joml.Vector3f;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class KomodoAcidBallEntity extends Projectile {

    private static final DustParticleOptions TRAIL_ACID = new DustParticleOptions(new Vector3f(0.55f, 0.85f, 0.18f), 0.9f);
    private static final DustParticleOptions TRAIL_BILE = new DustParticleOptions(new Vector3f(0.78f, 0.82f, 0.25f), 0.6f);
    private static final double AIR_DRAG = 0.99;
    private static final int POOL_SEARCH_DEPTH = 4;

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_SKYWARD =
            SynchedEntityData.defineId(KomodoAcidBallEntity.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    private int life = 0;
    private int skywardTicks = 0;
    private boolean leavesPool = true;

    public KomodoAcidBallEntity(EntityType<? extends KomodoAcidBallEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static KomodoAcidBallEntity launch(ServerLevel level, KomodoDragonEntity komodo, Vec3 origin, Vec3 direction) {
        KomodoAcidBallEntity ball = new KomodoAcidBallEntity(OWEntityRegistry.KOMODO_ACID_BALL.get(), level);
        ball.setOwner(komodo);
        ball.setPos(origin.x, origin.y, origin.z);
        Vec3 velocity = direction.normalize().scale(OWAttacksConstants.KomodoDragon.ACID_SPEED)
                .add(0, OWAttacksConstants.KomodoDragon.ACID_UPWARD_BOOST, 0);
        ball.setDeltaMovement(velocity);
        level.addFreshEntity(ball);
        return ball;
    }

    public static KomodoAcidBallEntity launchSkyward(ServerLevel level, KomodoDragonEntity komodo, Vec3 origin, Vec3 velocity, int ticks) {
        KomodoAcidBallEntity ball = new KomodoAcidBallEntity(OWEntityRegistry.KOMODO_ACID_BALL.get(), level);
        ball.setOwner(komodo);
        ball.setPos(origin.x, origin.y, origin.z);
        ball.setDeltaMovement(velocity);
        ball.skywardTicks = Math.max(1, ticks);
        ball.entityData.set(DATA_SKYWARD, true);
        ball.leavesPool = false;
        level.addFreshEntity(ball);
        return ball;
    }

    public static KomodoAcidBallEntity launchRain(ServerLevel level, KomodoDragonEntity komodo, Vec3 origin, Vec3 velocity, boolean leavesPool) {
        KomodoAcidBallEntity ball = new KomodoAcidBallEntity(OWEntityRegistry.KOMODO_ACID_BALL.get(), level);
        ball.setOwner(komodo);
        ball.setPos(origin.x, origin.y, origin.z);
        ball.setDeltaMovement(velocity);
        ball.leavesPool = leavesPool;
        level.addFreshEntity(ball);
        return ball;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_SKYWARD, false);
    }

    @Override
    public void tick() {
        super.tick();
        life++;

        if (this.level().isClientSide() && this.entityData.get(DATA_SKYWARD)) {
            Vec3 velocity = this.getDeltaMovement();
            this.setPos(this.getX() + velocity.x, this.getY() + velocity.y, this.getZ() + velocity.z);
            this.setDeltaMovement(velocity.scale(0.97));
            spawnTrail(velocity);
            return;
        }
        if (skywardTicks > 0 && this.level() instanceof ServerLevel server) {
            Vec3 velocity = this.getDeltaMovement();
            this.setPos(this.getX() + velocity.x, this.getY() + velocity.y, this.getZ() + velocity.z);
            this.setDeltaMovement(velocity.scale(0.97));
            if (--skywardTicks <= 0 || !this.level().noCollision(this, this.getBoundingBox().move(velocity))) {
                server.sendParticles(OWSkinFx.tint(this, TRAIL_ACID), this.getX(), this.getY(), this.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
                server.sendParticles(OWSkinFx.tint(this, ParticleTypes.ITEM_SLIME), this.getX(), this.getY(), this.getZ(), 4, 0.2, 0.2, 0.2, 0.08);
                this.discard();
            }
            return;
        }

        if (!this.level().isClientSide()) {
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) {
                this.onHit(hit);
                if (this.isRemoved()) return;
            }
            if (life >= OWAttacksConstants.KomodoDragon.ACID_LIFETIME_TICKS) {
                splash((ServerLevel) this.level(), this.position(), null);
                return;
            }
        }

        Vec3 velocity = this.getDeltaMovement();
        this.xRotO = this.getXRot();
        this.yRotO = this.getYRot();
        this.setPos(this.getX() + velocity.x, this.getY() + velocity.y, this.getZ() + velocity.z);
        this.setDeltaMovement(velocity.scale(AIR_DRAG).subtract(0, OWAttacksConstants.KomodoDragon.ACID_GRAVITY, 0));

        if (this.isInWater() && !this.level().isClientSide()) {
            fizzle((ServerLevel) this.level());
            return;
        }

        if (this.level().isClientSide()) spawnTrail(velocity);
    }

    private void spawnTrail(Vec3 velocity) {
        Level level = this.level();
        Vec3 back = velocity.lengthSqr() < 1.0E-6 ? Vec3.ZERO : velocity.normalize().scale(-0.25);
        double y = this.getY() + this.getBbHeight() * 0.5;
        level.addParticle(OWSkinFx.tint(this, TRAIL_ACID), this.getX() + back.x, y + back.y, this.getZ() + back.z, 0, 0, 0);
        if (this.random.nextInt(2) == 0) {
            level.addParticle(OWSkinFx.tint(this, TRAIL_BILE), this.getX() + back.x * 2, y + back.y * 2, this.getZ() + back.z * 2, 0, -0.02, 0);
        }
        if (this.random.nextInt(3) == 0) {
            level.addParticle(OWSkinFx.tint(this, ParticleTypes.FALLING_SPORE_BLOSSOM), this.getX(), y, this.getZ(), 0, 0, 0);
        }
    }

    public float spin(float partialTick) {
        return (life + partialTick) * 18f;
    }

    public float wobble(float partialTick) {
        return 1f + Mth.sin((life + partialTick) * 0.9f) * 0.08f;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!target.isAlive() || target.isSpectator() || !target.isPickable()) return false;
        boolean hittable = target instanceof LivingEntity || target instanceof net.neoforged.neoforge.entity.PartEntity<?>;
        if (!hittable) return false;
        if (this.getOwner() instanceof KomodoDragonEntity komodo) return !komodo.isAcidAlly(target);
        return true;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(this.level() instanceof ServerLevel level)) return;
        Entity hit = result.getEntity();
        if (hit instanceof Player player && (player.isCreative() || player.isSpectator())) {
            splash(level, this.position(), null);
            return;
        }

        LivingEntity struck = hit instanceof LivingEntity living ? living
                : hit instanceof net.neoforged.neoforge.entity.PartEntity<?> part && part.getParent() instanceof LivingEntity parent ? parent : null;
        LivingEntity source = this.getOwner() instanceof LivingEntity living ? living : null;

        if (struck != null) struck.invulnerableTime = 0;
        hit.hurt(this.damageSources().mobProjectile(this, source), OWAttacksConstants.KomodoDragon.ACID_HIT_DAMAGE);
        if (struck != null && struck.isAlive()) {
            struck.addEffect(new MobEffectInstance(MobEffects.POISON, OWAttacksConstants.KomodoDragon.ACID_HIT_POISON_TICKS,
                    OWAttacksConstants.KomodoDragon.ACID_HIT_POISON_AMPLIFIER), source);
        }
        level.playSound(null, hit.getX(), hit.getY(), hit.getZ(), SoundEvents.SLIME_ATTACK, SoundSource.NEUTRAL, 0.9f, 0.7f);
        splash(level, new Vec3(hit.getX(), hit.getY(), hit.getZ()), hit);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!(this.level() instanceof ServerLevel level)) return;
        Vec3 at = result.getLocation();
        if (result.getDirection() == Direction.UP) at = new Vec3(at.x, result.getBlockPos().getY() + 1.0, at.z);
        splash(level, at, null);
    }

    private void splash(ServerLevel level, Vec3 at, Entity struck) {
        Vec3 ground = findGround(level, at);
        level.sendParticles(OWSkinFx.tint(this, TRAIL_ACID), at.x, at.y + 0.2, at.z, 18, 0.35, 0.2, 0.35, 0.05);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.ITEM_SLIME), at.x, at.y + 0.2, at.z, 10, 0.3, 0.15, 0.3, 0.12);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.SLIME_SQUISH, SoundSource.NEUTRAL, 1.0f, 0.6f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.35f, 1.6f);

        if (ground != null && leavesPool) {
            KomodoAcidPoolEntity.spawn(level, this.getOwner() instanceof KomodoDragonEntity komodo ? komodo : null, ground);
        }
        this.discard();
    }

    private Vec3 findGround(ServerLevel level, Vec3 at) {
        BlockPos pos = BlockPos.containing(at.x, at.y + 0.1, at.z);
        for (int i = 0; i <= POOL_SEARCH_DEPTH; i++) {
            BlockPos below = pos.below(i);
            if (!level.getFluidState(below).isEmpty()) return null;
            if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                return new Vec3(at.x, below.getY() + 1.0, at.z);
            }
        }
        return null;
    }

    private void fizzle(ServerLevel level) {
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE_POP), this.getX(), this.getY(), this.getZ(), 10, 0.2, 0.2, 0.2, 0.05);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.5f, 1.8f);
        this.discard();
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
