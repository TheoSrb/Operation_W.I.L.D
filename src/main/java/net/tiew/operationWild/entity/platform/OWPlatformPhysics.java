package net.tiew.operationWild.entity.platform;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class OWPlatformPhysics {

    private static final int AIR_GRACE_TICKS = 30;
    private static final double MAX_CARRY_STEP_SQR = 16.0;

    private static final Map<Entity, Contact> CLIENT_CONTACTS = new WeakHashMap<>();
    private static final Map<Entity, Long> CLIENT_SIDE_TOUCH = new WeakHashMap<>();
    private static final Map<Entity, Long> SERVER_SIDE_TOUCH = new WeakHashMap<>();
    private static final Map<Entity, Contact> SERVER_CONTACTS = new WeakHashMap<>();

    private OWPlatformPhysics() {
    }

    private static final class Contact {
        OWPlatform platform;
        Vec3 grid;
        float yaw;
        int lastGround;
        int since;
        long tickedAt = Long.MIN_VALUE;
        long carriedAt = Long.MIN_VALUE;
    }

    private static Map<Entity, Contact> contacts(Entity entity) {
        return entity.level().isClientSide() ? CLIENT_CONTACTS : SERVER_CONTACTS;
    }

    public static boolean isExcluded(Entity entity, OWPlatform platform) {
        Entity carrier = platform.carrier();
        if (entity == carrier || entity.noPhysics || entity.isSpectator()) return true;
        if (entity instanceof net.neoforged.neoforge.entity.PartEntity<?> part && part.getParent() == carrier) return true;
        if (entity.isPassenger()) return true;
        return entity.getRootVehicle() == carrier.getRootVehicle();
    }

    public static Vec3 collide(Entity entity, Vec3 collided) {
        if (OWPlatformRegistry.isEmpty(entity.level())) return collided;
        if (entity instanceof net.minecraft.server.level.ServerPlayer) return collided;
        AABB box = entity.getBoundingBox();
        List<OWPlatform> platforms = OWPlatformRegistry.near(entity.level(), box.expandTowards(collided).inflate(1.0));
        Vec3 result = collided;
        for (OWPlatform platform : platforms) {
            if (isExcluded(entity, platform) || !platform.isCollidable()) continue;
            result = collideWith(entity, platform, box, result);
        }
        Contact contact = contacts(entity).get(entity);
        if (contact != null && contact.platform.isActive()) {
            contact.grid = contact.platform.current().toGrid(entity.position().add(result));
        }
        return result;
    }

    private static Vec3 collideWith(Entity entity, OWPlatform platform, AABB box, Vec3 movement) {
        OWPlatformTransform transform = platform.current();
        Vec3 center = transform.toGrid(box.getCenter());
        double hx = box.getXsize() / 2.0;
        double hy = box.getYsize() / 2.0;
        double hz = box.getZsize() / 2.0;
        AABB gridBox = new AABB(center.x - hx, center.y - hy, center.z - hz, center.x + hx, center.y + hy, center.z + hz);
        Vec3 gridMove = transform.vectorToGrid(movement);
        if (!platform.gridBounds().inflate(0.5).intersects(gridBox.expandTowards(gridMove))) return movement;

        List<VoxelShape> shapes = solidShapes(entity, platform, gridBox);
        double lift = penetration(gridBox, shapes);
        if (lift > 0.0) gridBox = gridBox.move(0.0, lift, 0.0);
        Vec3 result = collideWithShapes(gridMove, gridBox, shapes);
        boolean horizontalBlocked = result.x != gridMove.x || result.z != gridMove.z;
        boolean downBlocked = gridMove.y < 0 && result.y != gridMove.y;

        float step = entity.maxUpStep();
        if (step > 0f && horizontalBlocked && (downBlocked || entity.onGround())) {
            double up = Shapes.collide(Direction.Axis.Y, gridBox, shapes, step);
            AABB raised = gridBox.move(0, up, 0);
            Vec3 horizontal = collideWithShapes(new Vec3(gridMove.x, 0, gridMove.z), raised, shapes);
            AABB moved = raised.move(horizontal.x, 0, horizontal.z);
            double down = Shapes.collide(Direction.Axis.Y, moved, shapes, -up + Math.min(gridMove.y, 0));
            Vec3 stepped = new Vec3(horizontal.x, up + down, horizontal.z);
            if (stepped.horizontalDistanceSqr() > result.horizontalDistanceSqr() + 1.0E-7) {
                result = stepped;
                downBlocked = true;
            }
        }

        if (downBlocked || isRestingOn(gridBox.move(result), shapes)) {
            recordContact(entity, platform, transform);
        }
        if (lift > 0.0) result = result.add(0.0, lift, 0.0);
        if (entity instanceof Player && (result.x != gridMove.x || result.z != gridMove.z) && !isStandingOnPlatform(entity, platform)) {
            (entity.level().isClientSide() ? CLIENT_SIDE_TOUCH : SERVER_SIDE_TOUCH).put(entity, OWPlatformClock.now(entity.level()));
        }

        if (result.equals(gridMove)) return movement;
        boolean horizontalKept = result.x == gridMove.x && result.z == gridMove.z;
        if (horizontalKept && downBlocked) {
            Vec3 intended = transform.vectorToGrid(new Vec3(movement.x, 0.0, movement.z));
            return transform.vectorToWorld(new Vec3(intended.x, result.y, intended.z));
        }
        return transform.vectorToWorld(result);
    }

    private static final double PENETRATION_TOLERANCE = 0.01;
    private static final int SETTLE_TICKS = 20;

    private static List<VoxelShape> solidShapes(Entity entity, OWPlatform platform, AABB gridBox) {
        List<VoxelShape> shapes = platform.collisionShapes();
        double deckBottom = -platform.profile().deckThickness();
        if (gridBox.minY >= deckBottom - 1.0E-3) return shapes;
        List<AABB> decks = platform.deckBoxes();
        boolean player = entity instanceof Player;
        List<VoxelShape> kept = null;
        for (int i = 0; i < decks.size(); i++) {
            AABB deck = decks.get(i);
            boolean under = gridBox.maxX > deck.minX + 1.0E-3 && gridBox.minX < deck.maxX - 1.0E-3
                    && gridBox.maxZ > deck.minZ + 1.0E-3 && gridBox.minZ < deck.maxZ - 1.0E-3;
            if (player && !under) continue;
            if (kept == null) kept = new java.util.ArrayList<>(shapes);
            kept.set(i, Shapes.empty());
        }
        return kept == null ? shapes : kept;
    }

    private static boolean isStandingOnPlatform(Entity entity, OWPlatform platform) {
        Contact contact = contacts(entity).get(entity);
        return contact != null && contact.platform == platform && entity.tickCount - contact.lastGround <= 2;
    }

    public static boolean isSettledOnPlatform(Entity entity) {
        Contact contact = contacts(entity).get(entity);
        return contact != null && contact.platform.isActive() && entity.tickCount - contact.lastGround <= AIR_GRACE_TICKS
                && entity.tickCount - contact.since >= SETTLE_TICKS;
    }

    private static double penetration(AABB gridBox, List<VoxelShape> shapes) {
        double down = Shapes.collide(Direction.Axis.Y, gridBox.move(0.0, PENETRATION_TOLERANCE, 0.0), shapes, -PENETRATION_TOLERANCE);
        double lift = PENETRATION_TOLERANCE + down;
        return lift > 1.0E-9 ? lift : 0.0;
    }

    private static boolean isRestingOn(AABB gridBox, List<VoxelShape> shapes) {
        return Shapes.collide(Direction.Axis.Y, gridBox, shapes, -0.05) > -0.05;
    }

    private static Vec3 collideWithShapes(Vec3 movement, AABB box, List<VoxelShape> shapes) {
        double dx = movement.x;
        double dy = movement.y;
        double dz = movement.z;
        if (dy != 0.0) {
            dy = Shapes.collide(Direction.Axis.Y, box, shapes, dy);
            if (dy != 0.0) box = box.move(0.0, dy, 0.0);
        }
        boolean zFirst = Math.abs(dx) < Math.abs(dz);
        if (zFirst && dz != 0.0) {
            dz = Shapes.collide(Direction.Axis.Z, box, shapes, dz);
            if (dz != 0.0) box = box.move(0.0, 0.0, dz);
        }
        if (dx != 0.0) {
            dx = Shapes.collide(Direction.Axis.X, box, shapes, dx);
            if (!zFirst && dx != 0.0) box = box.move(dx, 0.0, 0.0);
        }
        if (!zFirst && dz != 0.0) {
            dz = Shapes.collide(Direction.Axis.Z, box, shapes, dz);
        }
        return new Vec3(dx, dy, dz);
    }

    private static void recordContact(Entity entity, OWPlatform platform, OWPlatformTransform transform) {
        Map<Entity, Contact> map = contacts(entity);
        Contact contact = map.get(entity);
        if (contact == null || contact.platform != platform) {
            contact = new Contact();
            contact.platform = platform;
            contact.yaw = transform.yaw;
            contact.grid = transform.toGrid(entity.position());
            contact.since = entity.tickCount;
            map.put(entity, contact);
        }
        contact.lastGround = entity.tickCount;
    }

    private static boolean simulatesHere(Entity entity) {
        if (entity.level().isClientSide()) return entity instanceof Player player && player.isLocalPlayer();
        return !(entity instanceof Player);
    }

    public record StandInfo(OWPlatform platform, Vec3 grid) {}

    @Nullable
    public static StandInfo localStand(Player player) {
        Contact contact = CLIENT_CONTACTS.get(player);
        if (contact == null || contact.grid == null || !contact.platform.isActive()
                || player.tickCount - contact.lastGround > AIR_GRACE_TICKS) return null;
        return new StandInfo(contact.platform, contact.grid);
    }

    public static void forEachServerContact(OWPlatform platform, java.util.function.BiConsumer<Entity, Vec3> consumer) {
        if (SERVER_CONTACTS.isEmpty()) return;
        for (Map.Entry<Entity, Contact> entry : SERVER_CONTACTS.entrySet()) {
            Contact contact = entry.getValue();
            Entity entity = entry.getKey();
            if (entity == null || entity.isRemoved() || contact.platform != platform || contact.grid == null) continue;
            if (entity.tickCount - contact.lastGround > AIR_GRACE_TICKS) continue;
            consumer.accept(entity, contact.grid);
        }
    }

    public static void carry(Entity entity) {
        Map<Entity, Contact> map = contacts(entity);
        if (map.isEmpty()) return;
        Contact contact = map.get(entity);
        if (contact == null) return;
        OWPlatform platform = contact.platform;
        if (!platform.isActive() || !platform.isCollidable() || platform.carrier().level() != entity.level() || entity.isPassenger()
                || entity.tickCount - contact.lastGround > AIR_GRACE_TICKS || isExcluded(entity, platform)) {
            map.remove(entity);
            return;
        }
        long now = OWPlatformClock.now(entity.level());
        contact.tickedAt = now;
        if (entity.tickCount - contact.since >= SETTLE_TICKS) holdStill(entity);
        if (!simulatesHere(entity) || contact.grid == null || contact.carriedAt == now) return;
        if (platform.lastTickTime() != now) return;
        if (!apply(entity, contact, platform.current())) map.remove(entity);
        contact.carriedAt = now;
    }

    public static void carryAfterCarrier(OWPlatform platform) {
        Map<Entity, Contact> map = platform.carrier().level().isClientSide() ? CLIENT_CONTACTS : SERVER_CONTACTS;
        if (map.isEmpty()) return;
        long now = OWPlatformClock.now(platform.carrier().level());
        List<Entity> lost = null;
        for (Map.Entry<Entity, Contact> entry : map.entrySet()) {
            Contact contact = entry.getValue();
            Entity entity = entry.getKey();
            if (contact.platform != platform || contact.tickedAt != now || contact.carriedAt == now || contact.grid == null) continue;
            if (entity == null || entity.isRemoved() || !simulatesHere(entity) || !platform.isCollidable()) continue;
            contact.carriedAt = now;
            if (!apply(entity, contact, platform.current())) {
                if (lost == null) lost = new java.util.ArrayList<>();
                lost.add(entity);
            }
        }
        if (lost != null) for (Entity entity : lost) map.remove(entity);
    }

    private static boolean apply(Entity entity, Contact contact, OWPlatformTransform transform) {
        Vec3 target = transform.toWorld(contact.grid);
        Vec3 delta = target.subtract(entity.position());
        if (delta.lengthSqr() > MAX_CARRY_STEP_SQR) return false;
        float yawDelta = Mth.wrapDegrees(transform.yaw - contact.yaw);
        contact.yaw = transform.yaw;
        if (delta.lengthSqr() > 1.0E-10) entity.setPos(target);
        boolean rotatedPerFrame = entity instanceof Player player && player.isLocalPlayer();
        if (yawDelta != 0f && !rotatedPerFrame) {
            entity.setYRot(entity.getYRot() + yawDelta);
            entity.setYHeadRot(entity.getYHeadRot() + yawDelta);
            if (entity instanceof LivingEntity living) living.yBodyRot += yawDelta;
        }
        return true;
    }

    public static void keepSleeperOnBed(LivingEntity sleeper) {
        sleeper.getSleepingPos().filter(pos -> OWPlatformSpace.isVoidY(pos.getY())).ifPresent(pos -> {
            Vec3 world = OWPlatformSpace.toWorld(sleeper.level(), pos.getX() + 0.5, pos.getY() + 0.6875, pos.getZ() + 0.5);
            if (world == null) {
                if (!sleeper.level().isClientSide()) sleeper.stopSleeping();
                return;
            }
            sleeper.setPos(world);
            sleeper.xo = world.x;
            sleeper.yo = world.y;
            sleeper.zo = world.z;
        });
    }

    public static void rescueFromVoid(Entity entity) {
        if (entity instanceof LivingEntity living && living.isSleeping()) {
            keepSleeperOnBed(living);
            return;
        }
        if (!OWPlatformSpace.isVoidY(entity.getY())) return;
        Vec3 world = OWPlatformSpace.toWorld(entity.level(), entity.getX(), entity.getY(), entity.getZ());
        if (world == null) return;
        entity.setPos(world);
        entity.xo = world.x;
        entity.yo = world.y;
        entity.zo = world.z;
    }

    public static boolean isStandingOn(Entity entity, Entity carrier) {
        Contact contact = contacts(entity).get(entity);
        return contact != null && contact.platform.carrier() == carrier
                && entity.tickCount - contact.lastGround <= AIR_GRACE_TICKS;
    }

    public static boolean isOverPlatform(Entity entity, Entity carrier) {
        if (!(carrier instanceof IOWPlatformCarrier platformCarrier)) return false;
        OWPlatform platform = platformCarrier.getPlatform();
        if (platform == null || !platform.isCollidable()) return false;
        Vec3 grid = platform.current().toGrid(entity.position());
        double margin = entity.getBbWidth() / 2.0 + 0.5;
        return grid.x > -margin && grid.x < platform.profile().width() + margin
                && grid.z > -margin && grid.z < platform.profile().length() + margin;
    }

    public static boolean isClimbingPlatform(Entity entity) {
        Map<Entity, Long> map = entity.level().isClientSide() ? CLIENT_SIDE_TOUCH : SERVER_SIDE_TOUCH;
        if (map.isEmpty()) return false;
        Long touched = map.get(entity);
        return touched != null && OWPlatformClock.now(entity.level()) - touched <= 2L;
    }

    public static boolean carriesPlatform(Entity entity) {
        return entity instanceof IOWPlatformCarrier carrier && carrier.getPlatform() != null;
    }

    private static void holdStill(Entity entity) {
        if (entity.level().isClientSide() || !(entity instanceof net.minecraft.world.entity.Mob mob)) return;
        mob.getNavigation().stop();
        mob.setZza(0f);
        mob.setXxa(0f);
        mob.setJumping(false);
        ((net.tiew.operationWild.mixin.MobControlInvoker) mob).ow$updateControlFlags();
    }

    public static boolean isNearPlatform(Entity entity) {
        if (OWPlatformRegistry.isEmpty(entity.level())) return false;
        return !OWPlatformRegistry.near(entity.level(), entity.getBoundingBox().inflate(3.0)).isEmpty();
    }

    public static boolean hasRecentContact(Entity entity) {
        Contact contact = contacts(entity).get(entity);
        return contact != null && contact.platform.isActive() && entity.tickCount - contact.lastGround <= AIR_GRACE_TICKS;
    }

    @Nullable
    public static OWPlatform contactPlatform(Entity entity) {
        Contact contact = contacts(entity).get(entity);
        return contact == null ? null : contact.platform;
    }
}
