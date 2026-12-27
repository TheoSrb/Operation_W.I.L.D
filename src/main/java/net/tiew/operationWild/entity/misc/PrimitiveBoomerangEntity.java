package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.effect.OWStun;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import net.tiew.operationWild.entity.passives.OWAllies;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.item.custom.PrimitiveBoomerangItem;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

public class PrimitiveBoomerangEntity extends Projectile {

    public static final float SPIN_DEGREES_PER_TICK = 62f;

    private static final float BASE_DAMAGE = 3.0f;
    private static final float MIN_DAMAGE_FACTOR = 0.6f;
    private static final int STUN_TICKS = 16;
    private static final double KNOCKBACK = 0.3;
    private static final double MIN_SPEED = 1.1;
    private static final double EXTRA_SPEED = 0.6;
    private static final int MIN_OUT_TICKS = 8;
    private static final int EXTRA_OUT_TICKS = 9;
    private static final double OUT_DRAG = 0.97;
    private static final double WATER_DRAG = 0.8;
    private static final double BOUNCE_RADIUS = 10.0;
    private static final double BOUNCE_SPEED = 1.35;
    private static final int BOUNCE_TIMEOUT = 30;
    private static final double TOUCH_MARGIN = 0.3;
    private static final double RETURN_STEER = 0.22;
    private static final double RETURN_START_SPEED = 0.5;
    private static final double RETURN_MAX_SPEED = 1.7;
    private static final double RETURN_SPEED_GAIN = 0.08;
    private static final double CATCH_DISTANCE = 1.5;
    private static final int MAX_LIFETIME = 400;
    private static final int WHOOSH_INTERVAL = 4;

    private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(PrimitiveBoomerangEntity.class, EntityDataSerializers.ITEM_STACK);

    private enum Phase { OUT, BOUNCE, RETURN }

    private Phase phase = Phase.OUT;
    private float power = 1f;
    private int homeSlot = -1;
    private boolean creative;
    private int age;
    private int phaseAge;
    private int bouncesLeft;
    private int bounceTargetId = -1;
    private int lastStruckId = -1;
    private static final int RICOCHET_TARGETS = 4;

    private final Set<Integer> struck = new HashSet<>();

    public PrimitiveBoomerangEntity(EntityType<? extends PrimitiveBoomerangEntity> type, Level level) {
        super(type, level);
    }

    public PrimitiveBoomerangEntity(Level level, LivingEntity thrower, ItemStack stack, float power, int homeSlot, boolean creative) {
        this(OWEntityRegistry.PRIMITIVE_BOOMERANG.get(), level);
        this.setOwner(thrower);
        this.setPos(thrower.getX(), thrower.getEyeY() - 0.15, thrower.getZ());
        this.setItem(stack);
        this.power = power;
        this.homeSlot = homeSlot;
        this.creative = creative;
        this.bouncesLeft = PrimitiveBoomerangItem.reboundLevel(stack, level);
    }

    public static float speedFor(float power) {
        return (float) (MIN_SPEED + EXTRA_SPEED * power);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ITEM, new ItemStack(OWItems.PRIMITIVE_BOOMERANG.get()));
    }

    public ItemStack getItem() {
        return this.entityData.get(DATA_ITEM);
    }

    private void setItem(ItemStack stack) {
        this.entityData.set(DATA_ITEM, stack.copy());
    }

    public float getSpin(float partialTick) {
        return (this.tickCount + partialTick) * SPIN_DEGREES_PER_TICK;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;

        this.age++;
        this.phaseAge++;
        Entity owner = this.getOwner();
        if (owner == null || !owner.isAlive() || owner.isSpectator() || owner.level() != this.level() || this.age > MAX_LIFETIME) {
            this.dropAndDiscard();
            return;
        }

        switch (this.phase) {
            case OUT -> this.tickOut();
            case BOUNCE -> this.tickBounce();
            case RETURN -> {
                if (this.tickReturn(owner)) return;
            }
        }

        Entity touching = this.phase == Phase.RETURN ? null : this.touchingEntity();
        if (touching != null) {
            this.onHit(new EntityHitResult(touching));
        } else if (this.phase == Phase.OUT) {
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity, ClipContext.Block.COLLIDER);
            if (hit.getType() != HitResult.Type.MISS) this.onHit(hit);
        } else if (this.phase == Phase.BOUNCE) {
            Vec3 start = this.position();
            Vec3 end = start.add(this.getDeltaMovement());
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(this.level(), this, start, end,
                    this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0), this::canHitEntity);
            if (hit != null) this.onHit(hit);
        }

        if (this.isRemoved()) return;
        this.setPos(this.position().add(this.getDeltaMovement()));
        if (this.age % WHOOSH_INTERVAL == 0) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, SoundSource.PLAYERS, 0.35f, 1.15f + this.random.nextFloat() * 0.15f);
        }
    }

    private Entity touchingEntity() {
        AABB self = this.getBoundingBox();
        if (this.phase == Phase.BOUNCE) {
            Entity target = this.level().getEntity(this.bounceTargetId);
            if (target != null && this.canHitEntity(target) && target.getBoundingBox().inflate(TOUCH_MARGIN).intersects(self)) return target;
        }
        return this.level().getEntities(this, self.inflate(TOUCH_MARGIN), this::canHitEntity).stream()
                .filter(entity -> entity.getBoundingBox().inflate(TOUCH_MARGIN).intersects(self))
                .min(java.util.Comparator.comparingDouble(entity -> entity.getBoundingBox().getCenter().distanceToSqr(this.position())))
                .orElse(null);
    }

    private void tickOut() {
        int outTicks = MIN_OUT_TICKS + Math.round(EXTRA_OUT_TICKS * this.power);
        if (this.phaseAge >= outTicks) {
            this.startReturn();
            return;
        }
        double drag = this.isInWater() ? WATER_DRAG : OUT_DRAG;
        this.setDeltaMovement(this.getDeltaMovement().scale(drag));
    }

    private void tickBounce() {
        Entity target = this.level().getEntity(this.bounceTargetId);
        if (!(target instanceof LivingEntity living) || !living.isAlive()) {
            Entity from = this.level().getEntity(this.lastStruckId);
            LivingEntity next = this.findBounceTarget(from != null ? from : this, this.getOwner());
            if (next == null || this.phaseAge > BOUNCE_TIMEOUT) {
                this.startReturn();
                return;
            }
            this.bounceTargetId = next.getId();
            target = next;
        } else if (this.phaseAge > BOUNCE_TIMEOUT) {
            this.startReturn();
            return;
        }
        Vec3 aim = target.getBoundingBox().getCenter().subtract(this.position());
        double speed = Math.min(BOUNCE_SPEED, aim.length());
        this.setDeltaMovement(aim.normalize().scale(Math.max(speed, 0.4)));
    }

    private boolean tickReturn(Entity owner) {
        Vec3 aim = owner.getEyePosition().subtract(0, 0.3, 0).subtract(this.position());
        if (aim.length() < CATCH_DISTANCE) {
            this.catchBy(owner);
            return true;
        }
        double speed = Math.min(RETURN_MAX_SPEED, RETURN_START_SPEED + this.phaseAge * RETURN_SPEED_GAIN);
        Vec3 wanted = aim.normalize().scale(speed);
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(motion.add(wanted.subtract(motion).scale(RETURN_STEER + Math.min(0.6, this.phaseAge * 0.02))));
        return false;
    }

    private void startReturn() {
        this.phase = Phase.RETURN;
        this.phaseAge = 0;
        this.bounceTargetId = -1;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) return false;
        Entity root = target instanceof PartEntity<?> part ? part.getParent() : target;
        if (this.struck.contains(root.getId())) return false;
        Entity owner = this.getOwner();
        return root != owner && !OWAllies.areAllies(owner, root);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        Entity root = target instanceof PartEntity<?> part ? part.getParent() : target;
        this.struck.add(root.getId());
        this.lastStruckId = root.getId();

        Entity owner = this.getOwner();
        DamageSource source = this.damageSources().thrown(this, owner == null ? this : owner);
        ItemStack weapon = this.getItem();
        float damage = BASE_DAMAGE * Mth.lerp(this.power, MIN_DAMAGE_FACTOR, 1f);
        if (this.level() instanceof ServerLevel serverLevel) {
            damage = EnchantmentHelper.modifyDamage(serverLevel, weapon, target, source, damage);
        }

        if (target.hurt(source, damage) && root instanceof LivingEntity living) {
            if (this.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, living, source, weapon);
            }
            Vec3 push = this.getDeltaMovement().multiply(1, 0, 1).normalize();
            if (push.lengthSqr() > 1.0E-4) living.knockback(KNOCKBACK, -push.x, -push.z);
            if (!(living instanceof OWBossEntity)) OWStun.stun(living, STUN_TICKS, false);
        }
        this.level().playSound(null, target.getX(), target.getY(0.5), target.getZ(), SoundEvents.ARMOR_STAND_HIT, SoundSource.PLAYERS, 0.8f, 1.1f + this.random.nextFloat() * 0.2f);

        if (this.bouncesLeft > 0) {
            LivingEntity next = this.findBounceTarget(root, owner);
            if (next != null) {
                this.bouncesLeft--;
                this.phase = Phase.BOUNCE;
                this.phaseAge = 0;
                this.bounceTargetId = next.getId();
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 6, 0.15, 0.15, 0.15, 0.2);
                }
                return;
            }
        }
        this.startReturn();
    }

    private LivingEntity findBounceTarget(Entity struckEntity, Entity owner) {
        AABB area = struckEntity.getBoundingBox().inflate(BOUNCE_RADIUS);
        Vec3 from = struckEntity.getBoundingBox().getCenter();
        return this.level().getEntitiesOfClass(LivingEntity.class, area, candidate -> this.bounceTier(candidate, struckEntity, owner) >= 0)
                .stream()
                .filter(candidate -> candidate.getBoundingBox().getCenter().distanceToSqr(from) <= BOUNCE_RADIUS * BOUNCE_RADIUS)
                .filter(candidate -> this.canSee(from, candidate) || this.canSee(this.position(), candidate))
                .min(Comparator.<LivingEntity>comparingInt(candidate -> this.bounceTier(candidate, struckEntity, owner))
                        .thenComparingDouble(candidate -> candidate.getBoundingBox().getCenter().distanceToSqr(from)))
                .orElse(null);
    }

    private boolean canSee(Vec3 from, LivingEntity candidate) {
        for (Vec3 to : new Vec3[]{candidate.getBoundingBox().getCenter(), candidate.getEyePosition()}) {
            if (this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS) return true;
        }
        return false;
    }

    private int bounceTier(LivingEntity candidate, Entity struckEntity, Entity owner) {
        if (!candidate.isAlive() || candidate == owner || candidate == struckEntity || candidate.isSpectator()) return -1;
        if (candidate instanceof ArmorStand || this.struck.contains(candidate.getId())) return -1;
        if (!candidate.canBeHitByProjectile() || OWAllies.areAllies(owner, candidate)) return -1;
        if (candidate instanceof Player) return struckEntity instanceof Player ? 0 : -1;
        if (candidate instanceof Enemy || candidate.getType() == struckEntity.getType()) return 0;
        if (candidate instanceof Mob mob && (mob.getTarget() == owner || mob.getTarget() == struckEntity && struckEntity instanceof Player)) return 0;
        if (!(candidate instanceof Mob)) return -1;
        if (candidate instanceof AbstractVillager || candidate instanceof AbstractGolem) return -1;
        if (candidate instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null) return -1;
        return 1;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ARMOR_STAND_HIT, SoundSource.PLAYERS, 0.7f, 0.9f);
        this.setDeltaMovement(this.getDeltaMovement().scale(-0.35));
        this.startReturn();
    }

    private void catchBy(Entity owner) {
        if (!(owner instanceof Player player)) {
            this.dropAndDiscard();
            return;
        }
        if (!this.creative) {
            ItemStack stack = this.getItem().copy();
            Inventory inventory = player.getInventory();
            boolean slotFree = this.homeSlot >= 0 && this.homeSlot < inventory.getContainerSize() && inventory.getItem(this.homeSlot).isEmpty();
            if (slotFree) {
                inventory.setItem(this.homeSlot, stack);
            } else if (!inventory.add(stack)) {
                player.drop(stack, false);
            }
        }
        player.take(this, 1);
        if (this.struck.size() >= RICOCHET_TARGETS) OWAdvancementAwards.grant(player, OWAdvancements.RICOCHET);
        this.discard();
    }

    private void dropAndDiscard() {
        if (!this.creative) this.spawnAtLocation(this.getItem().copy(), 0.1f);
        this.discard();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0;
    }

    @Override
    public ItemStack getPickResult() {
        return this.getItem().copy();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!this.getItem().isEmpty()) tag.put("Item", this.getItem().save(this.registryAccess()));
        tag.putString("Phase", this.phase.name());
        tag.putFloat("Power", this.power);
        tag.putInt("HomeSlot", this.homeSlot);
        tag.putBoolean("Creative", this.creative);
        tag.putInt("Age", this.age);
        tag.putInt("BouncesLeft", this.bouncesLeft);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Item", Tag.TAG_COMPOUND)) {
            this.setItem(ItemStack.parse(this.registryAccess(), tag.getCompound("Item")).orElse(new ItemStack(OWItems.PRIMITIVE_BOOMERANG.get())));
        }
        try {
            this.phase = Phase.valueOf(tag.getString("Phase"));
        } catch (IllegalArgumentException ignored) {
            this.phase = Phase.RETURN;
        }
        if (this.phase == Phase.BOUNCE) this.phase = Phase.RETURN;
        this.power = tag.getFloat("Power");
        this.homeSlot = tag.getInt("HomeSlot");
        this.creative = tag.getBoolean("Creative");
        this.age = tag.getInt("Age");
        this.bouncesLeft = tag.getInt("BouncesLeft");
    }
}
