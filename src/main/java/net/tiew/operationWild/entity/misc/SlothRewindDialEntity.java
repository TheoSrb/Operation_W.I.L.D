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
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.terrestrial.SlothEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Sloth;
import net.tiew.operationWild.sound.OWSounds;
import org.joml.Vector3f;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.skin.OWSkinFxSource;

public class SlothRewindDialEntity extends Entity implements OWSkinFxSource {

    @Override
    public Entity skinFxSource() {
        return this.level().getEntity(this.entityData.get(SLOTH_ID));
    }

    public static final int STATE_TRACE = 0;
    public static final int STATE_STRIKE = 1;
    public static final int STATE_FADE = 2;
    public static final int FADE_TICKS = 10;

    private static final DustParticleOptions PEN = new DustParticleOptions(new Vector3f(1.0f, 0.88f, 0.5f), 1.2f);
    private static final DustParticleOptions SAND = new DustParticleOptions(new Vector3f(0.95f, 0.75f, 0.32f), 0.8f);
    private static final DustParticleOptions MOSS = new DustParticleOptions(new Vector3f(0.55f, 0.8f, 0.3f), 0.9f);

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(SlothRewindDialEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SLOTH_ID = SynchedEntityData.defineId(SlothRewindDialEntity.class, EntityDataSerializers.INT);

    private int lastState = STATE_TRACE;
    private int stateAge = 0;
    private int age = 0;

    public SlothRewindDialEntity(EntityType<? extends SlothRewindDialEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static SlothRewindDialEntity spawn(ServerLevel level, SlothEntity sloth, Player carrier) {
        SlothRewindDialEntity dial = new SlothRewindDialEntity(OWEntityRegistry.SLOTH_REWIND_DIAL.get(), level);
        dial.entityData.set(SLOTH_ID, sloth.getId());
        dial.moveTo(carrier.getX(), carrier.getY(), carrier.getZ(), carrier.getYRot(), 0f);
        level.addFreshEntity(dial);
        return dial;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(STATE, STATE_TRACE);
        builder.define(SLOTH_ID, -1);
    }

    public void strike() {
        if (getState() != STATE_TRACE || !(this.level() instanceof ServerLevel level)) return;
        this.entityData.set(STATE, STATE_STRIKE);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BELL_BLOCK, SoundSource.NEUTRAL, 2.0f, 0.55f);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.NEUTRAL, 1.4f, 0.7f);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.SLOTH_REWIND_PUSH.get(), SoundSource.NEUTRAL, 1.0f, 0.85f);
        SlothEntity sloth = findSloth();
        if (sloth == null) return;
        double radius = Sloth.REWIND_DIAL_RADIUS;
        AABB area = new AABB(this.position(), this.position()).inflate(radius, Sloth.REWIND_DIAL_REACH_DOWN, radius)
                .expandTowards(0, Sloth.REWIND_DIAL_REACH_UP, 0);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && !e.isSpectator())) {
            double dx = entity.getX() - this.getX();
            double dz = entity.getZ() - this.getZ();
            if (dx * dx + dz * dz > radius * radius) continue;
            if (entity == sloth || entity == sloth.getVehicle()) continue;
            SlothRewind.start(entity, sloth);
        }
    }

    public void fade() {
        if (getState() == STATE_FADE) return;
        this.entityData.set(STATE, STATE_FADE);
    }

    @Override
    public void tick() {
        super.tick();
        age++;
        int state = getState();
        if (state != lastState) {
            lastState = state;
            stateAge = 0;
            if (this.level().isClientSide() && state == STATE_STRIKE) shatterParticles();
        } else {
            stateAge++;
        }

        if (!this.level().isClientSide()) {
            if (state == STATE_TRACE) {
                if (findSloth() == null || stateAge > Sloth.REWIND_DRAW_TICKS + 20) fade();
                else tickClock();
            } else if (state == STATE_STRIKE && stateAge >= Sloth.REWIND_STRIKE_TICKS) {
                this.discard();
            } else if (state == STATE_FADE && stateAge >= FADE_TICKS) {
                this.discard();
            }
        } else {
            clientParticles(state);
        }
    }

    private void tickClock() {
        int spin = age - Sloth.REWIND_TRACE_TICKS;
        if (spin < 0) return;
        int interval = Math.max(2, 7 - spin / 3);
        if (spin % interval != 0) return;
        float pitch = 1.3f + Math.min(0.6f, spin * 0.04f);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.NEUTRAL, 0.7f, pitch);
    }

    private void clientParticles(int state) {
        if (state != STATE_TRACE) return;
        RandomSource random = this.random;
        double radius = Sloth.REWIND_DIAL_RADIUS;
        double y = this.getY() + 0.08;
        float trace = traceProgress(1f);
        if (trace < 1f) {
            double angle = trace * Mth.TWO_PI;
            double x = this.getX() + Math.sin(angle) * radius;
            double z = this.getZ() - Math.cos(angle) * radius;
            this.level().addParticle(OWSkinFx.tint(this, PEN), x, y + 0.05, z, 0, 0.02, 0);
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.END_ROD), x, y + 0.1, z, 0, 0.03, 0);
            return;
        }
        float spin = spinProgress(1f);
        int count = 1 + (int) (spin * 2.5f);
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            double r = Math.sqrt(random.nextDouble()) * radius;
            this.level().addParticle(OWSkinFx.tint(this, SAND), this.getX() + Math.sin(angle) * r, y, this.getZ() - Math.cos(angle) * r, 0, 0.06 + spin * 0.08, 0);
        }
        if (random.nextInt(3) == 0) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            this.level().addParticle(OWSkinFx.tint(this, MOSS), this.getX() + Math.sin(angle) * radius, y + 0.1, this.getZ() - Math.cos(angle) * radius, 0, 0.03, 0);
        }
    }

    private void shatterParticles() {
        RandomSource random = this.random;
        double radius = Sloth.REWIND_DIAL_RADIUS;
        double y = this.getY() + 0.1;
        for (int i = 0; i < 44; i++) {
            double angle = i * (Mth.TWO_PI / 44);
            double x = this.getX() + Math.sin(angle) * radius;
            double z = this.getZ() - Math.cos(angle) * radius;
            this.level().addParticle(OWSkinFx.tint(this, PEN), x, y, z, 0, 0.1, 0);
            if (i % 2 == 0) this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.END_ROD), x, y, z, Math.sin(angle) * 0.05, 0.12 + random.nextDouble() * 0.1, -Math.cos(angle) * 0.05);
        }
        for (int i = 0; i < 24; i++) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            double r = Math.sqrt(random.nextDouble()) * radius;
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.ENCHANT), this.getX() + Math.sin(angle) * r, y + 1.5, this.getZ() - Math.cos(angle) * r, 0, -1.2, 0);
        }
    }

    public float traceProgress(float partialTicks) {
        return Mth.clamp((age + partialTicks) / Sloth.REWIND_TRACE_TICKS, 0f, 1f);
    }

    public float spinProgress(float partialTicks) {
        float spinTicks = Sloth.REWIND_DRAW_TICKS - Sloth.REWIND_TRACE_TICKS;
        return Mth.clamp((age + partialTicks - Sloth.REWIND_TRACE_TICKS) / spinTicks, 0f, 1f);
    }

    public float clockSeconds(float partialTicks) {
        return Math.max(0f, age + partialTicks - Sloth.REWIND_TRACE_TICKS) / 20f;
    }

    public float stateTime(float partialTicks) {
        return stateAge + partialTicks;
    }

    public int getState() {
        return this.entityData.get(STATE);
    }

    private SlothEntity findSloth() {
        return this.level().getEntity(this.entityData.get(SLOTH_ID)) instanceof SlothEntity sloth && sloth.isAlive() ? sloth : null;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        double radius = Sloth.REWIND_DIAL_RADIUS + 1.0;
        return new AABB(this.getX() - radius, this.getY() - 1.0, this.getZ() - radius, this.getX() + radius, this.getY() + 3.0, this.getZ() + radius);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
