package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.terrestrial.SlothEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Sloth;
import net.tiew.operationWild.entity.attacks.OWPistePassives;
import net.tiew.operationWild.sound.OWSounds;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.List;

public class SlothMossBallEntity extends Projectile {

    private static final DustParticleOptions TRAIL_MOSS = new DustParticleOptions(new Vector3f(0.36f, 0.55f, 0.2f), 1.0f);
    private static final DustParticleOptions TRAIL_LEAF = new DustParticleOptions(new Vector3f(0.52f, 0.68f, 0.28f), 0.7f);
    private static final BlockParticleOption MOSS_CHUNK = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState());

    private int life = 0;
    private int carrierId = -1;
    private boolean burst = false;

    public SlothMossBallEntity(EntityType<? extends SlothMossBallEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static SlothMossBallEntity launch(ServerLevel level, SlothEntity sloth, Player carrier, Vec3 origin, Vec3 target) {
        SlothMossBallEntity ball = new SlothMossBallEntity(OWEntityRegistry.SLOTH_MOSS_BALL.get(), level);
        ball.setOwner(sloth);
        ball.carrierId = carrier.getId();
        ball.setPos(origin.x, origin.y, origin.z);
        ball.setDeltaMovement(lobVelocity(origin, target));
        level.addFreshEntity(ball);
        return ball;
    }

    public static Vec3 lobVelocity(Vec3 origin, Vec3 target) {
        Vec3 delta = target.subtract(origin);
        double flat = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        int ticks = Mth.clamp((int) Math.round(6 + flat * 0.9), Sloth.MOSS_FLIGHT_MIN_TICKS, Sloth.MOSS_FLIGHT_MAX_TICKS);
        double vy = (delta.y + Sloth.MOSS_GRAVITY * ticks * (ticks - 1) / 2.0) / ticks;
        return new Vec3(delta.x / ticks, vy, delta.z / ticks);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        life++;

        if (!this.level().isClientSide()) {
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) {
                this.onHit(hit);
                if (this.isRemoved()) return;
            }
            if (life >= Sloth.MOSS_MAX_LIFE_TICKS) {
                burst((ServerLevel) this.level(), this.position(), null);
                return;
            }
        }

        Vec3 velocity = this.getDeltaMovement();
        this.xRotO = this.getXRot();
        this.yRotO = this.getYRot();
        this.setPos(this.getX() + velocity.x, this.getY() + velocity.y, this.getZ() + velocity.z);
        this.setDeltaMovement(velocity.subtract(0, Sloth.MOSS_GRAVITY, 0));

        if (this.isInWater() && !this.level().isClientSide()) {
            burst((ServerLevel) this.level(), this.position(), null);
            return;
        }

        if (this.level().isClientSide()) spawnTrail(velocity);
    }

    private void spawnTrail(Vec3 velocity) {
        Level level = this.level();
        Vec3 back = velocity.lengthSqr() < 1.0E-6 ? Vec3.ZERO : velocity.normalize().scale(-0.2);
        double y = this.getY() + this.getBbHeight() * 0.5;
        level.addParticle(TRAIL_MOSS, this.getX() + back.x, y + back.y, this.getZ() + back.z, 0, 0, 0);
        if (this.random.nextInt(3) == 0) {
            level.addParticle(TRAIL_LEAF, this.getX() + back.x * 2, y + back.y * 2, this.getZ() + back.z * 2, 0, -0.03, 0);
        }
        if (this.random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.FALLING_SPORE_BLOSSOM, this.getX(), y, this.getZ(), 0, 0, 0);
        }
    }

    public float spin(float partialTick) {
        return (life + partialTick) * 14f;
    }

    public float wobble(float partialTick) {
        return 1f + Mth.sin((life + partialTick) * 0.8f) * 0.1f;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!target.isAlive() || target.isSpectator() || !target.isPickable()) return false;
        if (target.getId() == carrierId) return false;
        boolean hittable = target instanceof LivingEntity || target instanceof PartEntity<?>;
        if (!hittable) return false;
        Entity body = target instanceof PartEntity<?> part ? part.getParent() : target;
        if (body instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        return !(this.getOwner() instanceof SlothEntity sloth) || !sloth.isAlly(body);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(this.level() instanceof ServerLevel level)) return;
        Entity hit = result.getEntity();
        burst(level, new Vec3(hit.getX(), hit.getY() + hit.getBbHeight() * 0.5, hit.getZ()), hit);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!(this.level() instanceof ServerLevel level)) return;
        Vec3 at = result.getLocation().add(Vec3.atLowerCornerOf(result.getDirection().getNormal()).scale(0.15));
        burst(level, at, null);
    }

    private void burst(ServerLevel level, Vec3 at, @Nullable Entity direct) {
        if (burst) return;
        burst = true;

        SlothEntity sloth = this.getOwner() instanceof SlothEntity owner ? owner : null;
        boolean wide = sloth != null && OWPistePassives.has(sloth, OWPistePassives.WIDE_MOSS);
        double radius = Sloth.MOSS_BURST_RADIUS * (wide ? OWPistePassives.WIDE_MOSS_RADIUS_FACTOR : 1.0);
        int duration = wide ? OWPistePassives.WIDE_MOSS_TICKS : Sloth.MOSS_ENTANGLE_TICKS;

        level.sendParticles(MOSS_CHUNK, at.x, at.y, at.z, 34, 0.45, 0.35, 0.45, 0.18);
        level.sendParticles(TRAIL_MOSS, at.x, at.y, at.z, 22, radius * 0.35, 0.4, radius * 0.35, 0.02);
        level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, at.x, at.y + 0.3, at.z, 18, radius * 0.4, 0.5,
                radius * 0.4, 0.0);
        level.playSound(null, at.x, at.y, at.z, OWSounds.SLOTH_MOSS_SPLAT.get(), SoundSource.NEUTRAL, 1.0f,
                0.9f + this.random.nextFloat() * 0.2f);

        AABB area = new AABB(at, at).inflate(radius, radius * 0.8, radius);
        List<LivingEntity> victims = level.getEntitiesOfClass(LivingEntity.class, area, e -> isValidVictim(e, sloth, at, radius));
        if (direct != null) {
            Entity body = direct instanceof PartEntity<?> part ? part.getParent() : direct;
            if (body instanceof LivingEntity living && !victims.contains(living) && isValidVictim(living, sloth, at, radius * 4)) {
                victims.add(living);
            }
        }

        for (LivingEntity victim : victims) {
            boolean boss = SlothEntity.isBoss(victim);
            int amplifier = boss ? Sloth.MOSS_BOSS_SLOW_AMPLIFIER : Sloth.MOSS_SLOW_AMPLIFIER;
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, amplifier, false, false, true), sloth);
            if (!boss) {
                victim.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, duration, 2, false, false, false), sloth);
                SlothMossFreeze.freeze(victim, duration);
            }
            SlothStatus.mark(victim, SlothStatus.MOSS, duration);
        }

        if (sloth != null) sloth.onMossBallHit(victims.size());
        this.discard();
    }

    private boolean isValidVictim(LivingEntity entity, @Nullable SlothEntity sloth, Vec3 at, double radius) {
        if (!entity.isAlive() || entity.isSpectator()) return false;
        if (entity.getId() == carrierId) return false;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        if (sloth != null && sloth.isAlly(entity)) return false;
        return entity.getBoundingBox().inflate(0.3).distanceToSqr(at) <= radius * radius;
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
