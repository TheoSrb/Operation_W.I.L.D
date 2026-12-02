package net.tiew.operationWild.entity.blubber;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.entity.animals.aquatic.WalrusEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.networking.packets.to_client.WalrusBlubberPacket;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class WalrusBlubber {

    private static final String RETURNED_BY = "owWalrusReturnedBy";
    private static final String NBT_KEY = "BlubberProjectiles";
    private static final String[] DROPPED_TAGS = {"UUID", "inGround", "life", "shake", "LeftOwner", "Target", "DealtDamage"};
    private static final AABB CHEST_BOX = new AABB(-11, -12, -11, 11, 12, 6);
    private static final AABB RUMP_BOX = new AABB(-9, -4, 6, 9, 12, 19);
    private static final double RAY_LENGTH = 160.0;
    private static final double RAY_BACKTRACK = 48.0;
    private static final double SINK_DEPTH = 1.0;
    private static final double SCAN_REACH = 6.0;
    private static final double MIN_MOTION_SQR = 1.0e-3;

    private final WalrusEntity walrus;
    private final List<Held> held = new ArrayList<>();
    private boolean spillPending = false;

    private record Held(EntityType<?> type, CompoundTag tag, Vec3 direction, float speed, @Nullable UUID shooter, Vector3f modelPoint) {
    }

    public WalrusBlubber(WalrusEntity walrus) {
        this.walrus = walrus;
    }

    public int size() {
        return held.size();
    }

    public boolean isFull() {
        return held.size() >= OWAttacksConstants.Walrus.BLUBBER_CAPACITY;
    }

    public static boolean isCatchable(WalrusEntity walrus, Projectile projectile) {
        if (projectile.isRemoved()) return false;
        if (projectile instanceof FishingHook || projectile instanceof ThrownEnderpearl) return false;
        if (projectile instanceof FireworkRocketEntity rocket && !rocket.isShotAtAngle()) return false;
        Entity owner = projectile.getOwner();
        return owner == null || !walrus.isWallAlly(owner);
    }

    public boolean canCatch(Projectile projectile) {
        if (isFull() || !isCatchable(walrus, projectile)) return false;
        CompoundTag data = projectile.getPersistentData();
        return !data.hasUUID(RETURNED_BY) || !data.getUUID(RETURNED_BY).equals(walrus.getUUID());
    }

    public void scan(ServerLevel level) {
        if (isFull()) return;
        AABB catchBox = catchBox();
        for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, catchBox.inflate(SCAN_REACH))) {
            Vec3 motion = projectile.getDeltaMovement();
            if (motion.lengthSqr() < MIN_MOTION_SQR) continue;
            Vec3 from = projectile.position();
            if (!catchBox.contains(from) && catchBox.clip(from, from.add(motion)).isEmpty()) continue;
            if (isStoppedByBlock(level, projectile, from, motion)) continue;
            capture(level, projectile);
        }
    }

    private boolean isStoppedByBlock(ServerLevel level, Projectile projectile, Vec3 from, Vec3 motion) {
        Vec3 toward = walrus.getBoundingBox().getCenter().subtract(from);
        Vec3 end = from.add(motion.normalize().scale(Math.min(motion.length(), toward.length())));
        return level.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile))
                .getType() != HitResult.Type.MISS;
    }

    private AABB catchBox() {
        AABB box = walrus.getBoundingBox();
        for (Entity passenger : walrus.getPassengers()) box = box.minmax(passenger.getBoundingBox());
        return box.inflate(OWAttacksConstants.Walrus.BLUBBER_REACH);
    }

    public boolean capture(ServerLevel level, Projectile projectile) {
        if (!canCatch(projectile)) return false;

        Vec3 motion = projectile.getDeltaMovement();
        Vec3 direction = motion.lengthSqr() < MIN_MOTION_SQR
                ? walrus.getBoundingBox().getCenter().subtract(projectile.position()).normalize()
                : motion.normalize();
        CompoundTag tag = projectile.saveWithoutId(new CompoundTag());
        Entity shooter = projectile.getOwner();

        Vector3f modelFrom = walrus.worldToModel(projectile.position());
        Vector3f modelDirection = walrus.worldToModelDirection(direction);
        Vector3f point = skinPoint(modelFrom, modelDirection);
        boolean chest = point.z <= (float) CHEST_BOX.maxZ;

        held.add(new Held(projectile.getType(), tag, direction, (float) motion.length(),
                shooter == null ? null : shooter.getUUID(), point));

        List<SynchedEntityData.DataValue<?>> data = projectile.getEntityData().getNonDefaultValues();
        PacketDistributor.sendToPlayersTrackingEntity(walrus, new WalrusBlubberPacket(walrus.getId(),
                new WalrusStuckProjectile(projectile.getType(), data == null ? List.of() : data, chest,
                        new Vector3f(point).div(16f), modelDirection)));

        projectile.discard();
        walrus.onBlubberCatch(held.size());
        playCatchEffects(level, walrus.modelToWorld(point));
        return true;
    }

    private void playCatchEffects(ServerLevel level, Vec3 at) {
        float pitch = 0.65f + walrus.getRandom().nextFloat() * 0.25f;
        level.playSound(null, at.x, at.y, at.z, SoundEvents.SLIME_BLOCK_HIT, SoundSource.NEUTRAL, 1.2f, pitch);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ARROW_HIT, SoundSource.NEUTRAL, 0.5f, 0.6f);
        level.sendParticles(ParticleTypes.POOF, at.x, at.y, at.z, 3, 0.08, 0.08, 0.08, 0.02);
        if (isFull()) {
            level.playSound(null, walrus.getX(), walrus.getY(), walrus.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.NEUTRAL, 1.4f, 0.5f);
        }
    }

    private static Vector3f skinPoint(Vector3f from, Vector3f direction) {
        Vec3 ray = new Vec3(direction.x, direction.y, direction.z);
        Vec3 origin = new Vec3(from.x, from.y, from.z);
        Vec3 start = origin.subtract(ray.scale(RAY_BACKTRACK));
        Vec3 end = start.add(ray.scale(RAY_LENGTH));
        Vec3 chest = CHEST_BOX.clip(start, end).orElse(null);
        Vec3 rump = RUMP_BOX.clip(start, end).orElse(null);

        Vec3 hit = chest == null ? rump : chest;
        if (chest != null && rump != null && rump.distanceToSqr(start) < chest.distanceToSqr(start)) hit = rump;
        if (hit == null) hit = closestSkin(origin, ray);

        Vec3 sunk = hit.add(ray.scale(SINK_DEPTH));
        return new Vector3f((float) sunk.x, (float) sunk.y, (float) sunk.z);
    }

    private static Vec3 closestSkin(Vec3 origin, Vec3 ray) {
        Vec3 centre = CHEST_BOX.getCenter();
        Vec3 nearest = origin.add(ray.scale(centre.subtract(origin).dot(ray)));
        return new Vec3(Mth.clamp(nearest.x, CHEST_BOX.minX, CHEST_BOX.maxX),
                Mth.clamp(nearest.y, CHEST_BOX.minY, CHEST_BOX.maxY),
                Mth.clamp(nearest.z, CHEST_BOX.minZ, CHEST_BOX.maxZ));
    }

    public int release(ServerLevel level) {
        int released = 0;
        for (Held entry : held) {
            if (launch(level, entry)) released++;
        }
        clear();
        return released;
    }

    private boolean launch(ServerLevel level, Held entry) {
        Projectile projectile = restore(level, entry, false);
        if (projectile == null) return false;

        Vec3 reverse = entry.direction().scale(-1);
        Vec3 from = walrus.modelToWorld(entry.modelPoint()).add(reverse.scale(OWAttacksConstants.Walrus.RETURN_OFFSET));
        float speed = Mth.clamp(entry.speed() * OWAttacksConstants.Walrus.RETURN_SPEED_FACTOR,
                OWAttacksConstants.Walrus.RETURN_SPEED_MIN, OWAttacksConstants.Walrus.RETURN_SPEED_MAX);
        Vec3 aim = aim(level, entry, projectile, from, reverse, speed);

        projectile.moveTo(from.x, from.y, from.z, 0f, 0f);
        if (!returnsToOwner(level, projectile)) projectile.setOwner(walrus);
        projectile.getPersistentData().putUUID(RETURNED_BY, walrus.getUUID());
        projectile.shoot(aim.x, aim.y, aim.z, speed, OWAttacksConstants.Walrus.RETURN_INACCURACY);
        if (projectile instanceof AbstractArrow arrow) {
            arrow.setBaseDamage(arrow.getBaseDamage() * OWAttacksConstants.Walrus.RETURN_DAMAGE_FACTOR);
            arrow.setCritArrow(true);
        }
        level.addFreshEntity(projectile);
        level.sendParticles(ParticleTypes.CRIT, from.x, from.y, from.z, 4, 0.1, 0.1, 0.1, 0.35);
        return true;
    }

    private static boolean returnsToOwner(ServerLevel level, Projectile projectile) {
        return projectile instanceof ThrownTrident trident
                && EnchantmentHelper.getTridentReturnToOwnerAcceleration(level, trident.getPickupItemStackOrigin(), trident) > 0;
    }

    private Vec3 aim(ServerLevel level, Held entry, Projectile projectile, Vec3 from, Vec3 reverse, float speed) {
        if (entry.shooter() == null || !(level.getEntity(entry.shooter()) instanceof LivingEntity shooter) || !shooter.isAlive()) return reverse;

        Vec3 target = shooter.getBoundingBox().getCenter();
        Vec3 to = target.subtract(from);
        double distance = to.length();
        if (distance < 1.0e-3 || distance > OWAttacksConstants.Walrus.RETURN_GUIDE_RANGE) return reverse;

        HitResult sight = level.clip(new ClipContext(from, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, walrus));
        if (sight.getType() != HitResult.Type.MISS) return reverse;

        double flight = distance / speed;
        Vec3 aimed = to.add(0, 0.5 * projectile.getGravity() * flight * flight, 0).normalize();
        double cos = Math.cos(Math.toRadians(OWAttacksConstants.Walrus.RETURN_GUIDE_ANGLE));
        return aimed.dot(reverse) >= cos ? aimed : reverse;
    }

    private static @Nullable Projectile restore(ServerLevel level, Held entry, boolean keepOwner) {
        if (!(entry.type().create(level) instanceof Projectile projectile)) return null;
        CompoundTag tag = entry.tag().copy();
        for (String key : DROPPED_TAGS) tag.remove(key);
        if (!keepOwner) tag.remove("Owner");
        projectile.load(tag);
        return projectile;
    }

    public void spill(ServerLevel level) {
        if (held.isEmpty()) return;
        for (Held entry : held) {
            Projectile projectile = restore(level, entry, true);
            if (projectile == null) continue;
            Vec3 at = walrus.modelToWorld(entry.modelPoint()).add(entry.direction().scale(-OWAttacksConstants.Walrus.RETURN_OFFSET));
            projectile.moveTo(at.x, at.y, at.z, 0f, 0f);
            projectile.getPersistentData().putUUID(RETURNED_BY, walrus.getUUID());
            projectile.setDeltaMovement(entry.direction().x * -0.12, 0.1, entry.direction().z * -0.12);
            level.addFreshEntity(projectile);
        }
        clear();
    }

    private void clear() {
        held.clear();
        walrus.setBlubberCount(0);
        PacketDistributor.sendToPlayersTrackingEntity(walrus, new WalrusBlubberPacket(walrus.getId(), null));
    }

    public void tickSpill(ServerLevel level) {
        if (!spillPending) return;
        spillPending = false;
        spill(level);
    }

    public void save(CompoundTag tag) {
        if (held.isEmpty()) return;
        ListTag list = new ListTag();
        for (Held entry : held) {
            CompoundTag saved = new CompoundTag();
            saved.putString("type", BuiltInRegistries.ENTITY_TYPE.getKey(entry.type()).toString());
            saved.put("data", entry.tag());
            saved.putDouble("dx", entry.direction().x);
            saved.putDouble("dy", entry.direction().y);
            saved.putDouble("dz", entry.direction().z);
            saved.putFloat("px", entry.modelPoint().x);
            saved.putFloat("py", entry.modelPoint().y);
            saved.putFloat("pz", entry.modelPoint().z);
            list.add(saved);
        }
        tag.put(NBT_KEY, list);
    }

    public void load(CompoundTag tag) {
        held.clear();
        ListTag list = tag.getList(NBT_KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag saved = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(saved.getString("type"));
            EntityType<?> type = id == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
            if (type == null) continue;
            held.add(new Held(type, saved.getCompound("data"),
                    new Vec3(saved.getDouble("dx"), saved.getDouble("dy"), saved.getDouble("dz")), 0f, null,
                    new Vector3f(saved.getFloat("px"), saved.getFloat("py"), saved.getFloat("pz"))));
        }
        spillPending = !held.isEmpty();
    }

    public static @Nullable WalrusEntity returnedBy(Level level, Projectile projectile) {
        if (!(level instanceof ServerLevel server) || !projectile.getPersistentData().hasUUID(RETURNED_BY)) return null;
        return server.getEntity(projectile.getPersistentData().getUUID(RETURNED_BY)) instanceof WalrusEntity walrus ? walrus : null;
    }
}
