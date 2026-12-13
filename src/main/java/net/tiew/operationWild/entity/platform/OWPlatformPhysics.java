package net.tiew.operationWild.entity.platform;

import net.minecraft.core.BlockPos;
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
    private static final Map<Entity, Contact> SERVER_CONTACTS = new WeakHashMap<>();

    private OWPlatformPhysics() {
    }

    private static final class Contact {
        OWPlatform platform;
        Vec3 grid;
        Vec3 gridO;
        float yaw;
        Vec3 wanderTarget;
        int wanderUntil;
        int nextWander;
        int lastGround;
        int since;
        long tickedAt = Long.MIN_VALUE;
        long carriedAt = Long.MIN_VALUE;
    }

    private static Map<Entity, Contact> contacts(Entity entity) {
        return entity.level().isClientSide() ? CLIENT_CONTACTS : SERVER_CONTACTS;
    }

    public static void seedDismount(Entity entity, OWPlatform platform, Vec3 grid) {
        Contact contact = new Contact();
        contact.platform = platform;
        contact.yaw = platform.current().yaw;
        contact.grid = grid;
        contact.gridO = grid;
        contact.since = entity.tickCount;
        contact.lastGround = entity.tickCount;
        contact.nextWander = entity.tickCount + SETTLE_TICKS + entity.getRandom().nextInt(WANDER_PAUSE_MAX);
        contacts(entity).put(entity, contact);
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

        boolean fresh = entity.tickCount < LOAD_GRACE_TICKS && gridBox.minY > -ANCHORED_RECOVERY;
        boolean anchored = gridMove.y <= 0.0 && (fresh || isAnchoredTo(entity, platform));
        List<VoxelShape> shapes = withContextual(entity, platform, gridBox,
                anchored ? platform.collisionShapes() : solidShapes(entity, platform, gridBox));
        AABB startBox = gridBox;
        Vec3 escape = escapeWalls(gridBox, shapes);
        if (escape != Vec3.ZERO) gridBox = gridBox.move(escape);
        double lift = penetration(gridBox, shapes, anchored ? ANCHORED_RECOVERY : PENETRATION_TOLERANCE);
        if (gridMove.y > 0.0) lift = Math.max(0.0, lift - gridMove.y);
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
        if (entity instanceof net.minecraft.world.entity.Mob && !entity.level().isClientSide() && hasRecentContact(entity)
                && !(entity.getControllingPassenger() instanceof Player)
                && (result.x != 0.0 || result.z != 0.0)) {
            int needed = Math.min(SUPPORT_PROBES, support(gridBox, shapes));
            if (!keepsFooting(entity, transform, gridBox, result, shapes, needed)) {
                Vec3 onlyX = collideWithShapes(new Vec3(gridMove.x, gridMove.y, 0.0), gridBox, shapes);
                Vec3 onlyZ = collideWithShapes(new Vec3(0.0, gridMove.y, gridMove.z), gridBox, shapes);
                if (keepsFooting(entity, transform, gridBox, onlyX, shapes, needed)) result = onlyX;
                else if (keepsFooting(entity, transform, gridBox, onlyZ, shapes, needed)) result = onlyZ;
                else result = collideWithShapes(new Vec3(0.0, gridMove.y, 0.0), gridBox, shapes);
            }
        }
        if (lift > 0.0) result = result.add(0.0, lift, 0.0);
        if (escape != Vec3.ZERO) result = result.add(escape);

        if (result.equals(gridMove)) return movement;
        if (result.x == gridMove.x && result.z == gridMove.z) {
            double slope = transform.vectorToGrid(new Vec3(0.0, 1.0, 0.0)).y;
            double base = transform.vectorToGrid(new Vec3(movement.x, 0.0, movement.z)).y;
            if (Math.abs(slope) > 1.0E-3) {
                Vec3 exact = new Vec3(movement.x, (result.y - base) / slope, movement.z);
                if (!entersShape(startBox, transform.vectorToGrid(exact), result, shapes)) return exact;
            }
        }
        Vec3 world = transform.vectorToWorld(result);
        if (result.y == gridMove.y && world.y != movement.y && Math.abs(world.y - movement.y) <= VERTICAL_KEEP) {
            Vec3 kept = keepWorldY(transform, result, movement.y);
            if (kept != null && !entersShape(startBox, transform.vectorToGrid(kept), result, shapes)) return kept;
        }
        return world;
    }

    private static List<VoxelShape> withContextual(Entity entity, OWPlatform platform, AABB gridBox, List<VoxelShape> shapes) {
        List<BlockPos> cells = platform.contextualCells();
        if (cells.isEmpty()) return shapes;
        AABB reach = gridBox.inflate(2.0);
        net.minecraft.world.phys.shapes.CollisionContext context = null;
        List<VoxelShape> extended = null;
        for (BlockPos cell : cells) {
            if (!reach.contains(cell.getX() + 0.5, cell.getY() + 0.5, cell.getZ() + 0.5)) continue;
            if (context == null) context = OWPlatformBlockRules.gridContext(entity, gridBox.minY);
            VoxelShape shape = OWPlatformBlockRules.contextualShape(platform, cell, context);
            if (shape.isEmpty()) continue;
            if (extended == null) extended = new java.util.ArrayList<>(shapes);
            extended.add(shape);
        }
        return extended == null ? shapes : extended;
    }

    private static Vec3 escapeWalls(AABB box, List<VoxelShape> shapes) {
        AABB probe = box.deflate(1.0E-4);
        double best = 0.0;
        Vec3 push = Vec3.ZERO;
        for (VoxelShape shape : shapes) {
            if (shape.isEmpty() || !shape.bounds().intersects(probe)) continue;
            for (AABB part : shape.toAabbs()) {
                if (!part.intersects(probe)) continue;
                double px = part.maxX - box.minX;
                double nx = box.maxX - part.minX;
                double pz = part.maxZ - box.minZ;
                double nz = box.maxZ - part.minZ;
                double least = Math.min(Math.min(px, nx), Math.min(pz, nz));
                if (least >= Math.min(part.maxY - box.minY, box.maxY - part.minY) || least <= best) continue;
                best = least;
                push = least == px ? new Vec3(px, 0, 0) : least == nx ? new Vec3(-nx, 0, 0) : least == pz ? new Vec3(0, 0, pz) : new Vec3(0, 0, -nz);
            }
        }
        if (best <= 1.0E-4) return Vec3.ZERO;
        if (best > MAX_ESCAPE_STEP) push = push.scale(MAX_ESCAPE_STEP / best);
        return push.add(Math.signum(push.x) * 1.0E-4, 0.0, Math.signum(push.z) * 1.0E-4);
    }

    @Nullable
    private static Vec3 keepWorldY(OWPlatformTransform transform, Vec3 gridResult, double worldY) {
        Vec3 ex = transform.vectorToGrid(new Vec3(1.0, 0.0, 0.0));
        Vec3 ey = transform.vectorToGrid(new Vec3(0.0, 1.0, 0.0));
        Vec3 ez = transform.vectorToGrid(new Vec3(0.0, 0.0, 1.0));
        double det = ex.x * ez.z - ez.x * ex.z;
        if (Math.abs(det) < 1.0E-6) return null;
        double rx = gridResult.x - ey.x * worldY;
        double rz = gridResult.z - ey.z * worldY;
        return new Vec3((rx * ez.z - ez.x * rz) / det, worldY, (ex.x * rz - rx * ex.z) / det);
    }

    private static boolean entersShape(AABB startBox, Vec3 candidate, Vec3 result, List<VoxelShape> shapes) {
        AABB wanted = startBox.move(candidate).deflate(1.0E-7);
        AABB safe = startBox.move(result).deflate(1.0E-7);
        for (VoxelShape shape : shapes) {
            if (shape.isEmpty() || !shape.bounds().intersects(wanted)) continue;
            for (AABB part : shape.toAabbs()) {
                if (part.intersects(wanted) && !part.intersects(safe)) return true;
            }
        }
        return false;
    }

    private static final double MAX_ESCAPE_STEP = 0.2;
    private static final double VERTICAL_KEEP = 0.05;
    private static final double SUPPORT_PROBE = 1.0E-3;
    private static final double SUPPORT_TOLERANCE = 0.02;
    private static final double CELL_EPSILON = 1.0E-4;
    private static final double PENETRATION_TOLERANCE = 0.01;
    private static final double ANCHORED_RECOVERY = 0.6;
    private static final int LOAD_GRACE_TICKS = 40;
    private static final double DRY_DECK_DEPTH = 0.5;
    private static final int SETTLE_TICKS = 20;
    private static final int WANDER_PAUSE_MIN = 60;
    private static final int WANDER_PAUSE_MAX = 200;
    private static final int WANDER_TIMEOUT_TICKS = 140;
    private static final int WANDER_TRIES = 10;
    private static final double WANDER_SPEED = 0.8;
    private static final double WANDER_ARRIVED_SQR = 0.09;
    private static final double EDGE_FLOOR_DEPTH = 1.1;
    private static final double EDGE_PROBE_HALF = 0.01;
    private static final double EDGE_PROBE_INSET = 0.06;
    private static final int SUPPORT_PROBES = 5;
    private static final double WORLD_GROUND_DEPTH = 1.2;

    private static List<VoxelShape> solidShapes(Entity entity, OWPlatform platform, AABB gridBox) {
        List<VoxelShape> shapes = platform.collisionShapes();
        double deckBottom = -platform.profile().deckThickness();
        if (gridBox.minY >= deckBottom - 1.0E-3) return shapes;
        List<AABB> decks = platform.floorBoxes();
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

    public static boolean isSettledOnPlatform(Entity entity) {
        Contact contact = contacts(entity).get(entity);
        return contact != null && contact.platform.isActive() && entity.tickCount - contact.lastGround <= AIR_GRACE_TICKS
                && entity.tickCount - contact.since >= SETTLE_TICKS;
    }

    private static double penetration(AABB gridBox, List<VoxelShape> shapes, double tolerance) {
        double down = Shapes.collide(Direction.Axis.Y, gridBox.move(0.0, tolerance, 0.0), shapes, -tolerance);
        double lift = tolerance + down;
        return lift > 1.0E-9 ? lift : 0.0;
    }

    private static boolean isAnchoredTo(Entity entity, OWPlatform platform) {
        Contact contact = contacts(entity).get(entity);
        return contact != null && contact.platform == platform && entity.tickCount - contact.lastGround <= AIR_GRACE_TICKS;
    }

    private static boolean keepsFooting(Entity entity, OWPlatformTransform transform, AABB gridBox, Vec3 move, List<VoxelShape> shapes, int needed) {
        if (support(gridBox.move(move), shapes) >= needed) return true;
        AABB destination = entity.getBoundingBox().move(transform.vectorToWorld(move));
        AABB below = new AABB(destination.minX, destination.minY - WORLD_GROUND_DEPTH, destination.minZ, destination.maxX, destination.minY,
                destination.maxZ).deflate(1.0E-3, 0.0, 1.0E-3);
        for (VoxelShape ignored : entity.level().getBlockCollisions(entity, below)) return true;
        return false;
    }

    private static int support(AABB gridBox, List<VoxelShape> shapes) {
        double depth = EDGE_FLOOR_DEPTH + Math.max(0.0, gridBox.minY);
        double cx = (gridBox.minX + gridBox.maxX) / 2.0;
        double cz = (gridBox.minZ + gridBox.maxZ) / 2.0;
        double ix = Math.max(0.0, gridBox.getXsize() / 2.0 - EDGE_PROBE_INSET);
        double iz = Math.max(0.0, gridBox.getZsize() / 2.0 - EDGE_PROBE_INSET);
        int count = 0;
        if (floorAt(cx, cz, gridBox, depth, shapes)) count++;
        if (floorAt(cx - ix, cz - iz, gridBox, depth, shapes)) count++;
        if (floorAt(cx + ix, cz - iz, gridBox, depth, shapes)) count++;
        if (floorAt(cx - ix, cz + iz, gridBox, depth, shapes)) count++;
        if (floorAt(cx + ix, cz + iz, gridBox, depth, shapes)) count++;
        return count;
    }

    private static boolean floorAt(double x, double z, AABB box, double depth, List<VoxelShape> shapes) {
        AABB probe = new AABB(x - EDGE_PROBE_HALF, box.minY, z - EDGE_PROBE_HALF, x + EDGE_PROBE_HALF, box.maxY, z + EDGE_PROBE_HALF);
        return Shapes.collide(Direction.Axis.Y, probe, shapes, -depth) > -depth + 1.0E-7;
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
            contact.gridO = contact.grid;
            contact.since = entity.tickCount;
            contact.nextWander = entity.tickCount + SETTLE_TICKS + entity.getRandom().nextInt(WANDER_PAUSE_MAX);
            map.put(entity, contact);
        }
        contact.lastGround = entity.tickCount;
    }

    private static boolean simulatesHere(Entity entity) {
        if (entity.level().isClientSide()) return entity instanceof Player player ? player.isLocalPlayer() : entity.isControlledByLocalInstance();
        return !(entity instanceof Player) && !(entity.getControllingPassenger() instanceof Player);
    }

    @Nullable
    public static Entity localMover(Player player) {
        if (!player.isPassenger()) return player;
        Entity root = player.getRootVehicle();
        return root.isControlledByLocalInstance() ? root : null;
    }

    @Nullable
    public static StandInfo localMoverStand(Player player) {
        Entity mover = localMover(player);
        if (mover == null) return null;
        Contact contact = CLIENT_CONTACTS.get(mover);
        if (contact == null || contact.grid == null || !contact.platform.isActive()
                || mover.tickCount - contact.lastGround > AIR_GRACE_TICKS) return null;
        return new StandInfo(contact.platform, contact.grid);
    }

    @Nullable
    private static OWPlatform platformAround(Entity entity) {
        if (OWPlatformRegistry.isEmpty(entity.level()) || entity.isPassenger()) return null;
        OWPlatform known = deckUnder(entity);
        if (known != null && known.isActive() && known.isCollidable() && known.carrier().level() == entity.level()) return known;
        AABB box = entity.getBoundingBox();
        for (OWPlatform platform : OWPlatformRegistry.near(entity.level(), box.inflate(0.5))) {
            if (!platform.isActive() || !platform.isCollidable() || isExcluded(entity, platform)) continue;
            if (platform.gridBounds().inflate(0.5).intersects(gridBoxOf(platform, box))) return platform;
        }
        return null;
    }

    private static AABB gridBoxOf(OWPlatform platform, AABB box) {
        Vec3 center = platform.current().toGrid(box.getCenter());
        double hx = box.getXsize() / 2.0;
        double hy = box.getYsize() / 2.0;
        double hz = box.getZsize() / 2.0;
        return new AABB(center.x - hx, center.y - hy, center.z - hz, center.x + hx, center.y + hy, center.z + hz);
    }

    @Nullable
    private static BlockPos supportCell(Entity entity, OWPlatform platform, Vec3 feet) {
        if (!entity.onGround()) return null;
        double half = entity.getBbWidth() / 2.0;
        double[][] probes = {{0, 0}, {-half, -half}, {half, -half}, {-half, half}, {half, half}};
        for (double[] probe : probes) {
            BlockPos cell = BlockPos.containing(feet.x + probe[0], feet.y - SUPPORT_PROBE, feet.z + probe[1]);
            for (BlockPos candidate : new BlockPos[]{cell, cell.below()}) {
                net.minecraft.world.level.block.state.BlockState state = platform.stateAt(candidate);
                if (state.isAir()) continue;
                VoxelShape shape = state.getCollisionShape(platform.level(), candidate);
                if (shape.isEmpty()) continue;
                double top = candidate.getY() + shape.max(Direction.Axis.Y);
                if (Math.abs(top - feet.y) <= SUPPORT_TOLERANCE) return candidate;
            }
        }
        return null;
    }

    @Nullable
    public static BlockPos platformOnPos(Entity entity, float yOffset) {
        OWPlatform platform = platformAround(entity);
        if (platform == null) return null;
        Vec3 feet = platform.current().toGrid(entity.position());
        BlockPos support = supportCell(entity, platform, feet);
        BlockPos cell;
        if (support == null) {
            cell = BlockPos.containing(feet.x, feet.y - yOffset, feet.z);
        } else if (yOffset <= 1.0E-5F || (yOffset <= 0.5F
                && platform.stateAt(support).collisionExtendsVertically(platform.level(), support, entity))) {
            cell = support;
        } else {
            cell = new BlockPos(support.getX(), Mth.floor(feet.y - yOffset), support.getZ());
        }
        if (platform.stateAt(cell).isAir() && deckUnder(entity) != platform) return null;
        return OWPlatformSpace.toVoid(platform, cell);
    }

    @Nullable
    public static net.minecraft.world.level.block.state.BlockState platformInBlockState(Entity entity) {
        OWPlatform platform = platformAround(entity);
        if (platform == null) return null;
        Vec3 feet = platform.current().toGrid(entity.position());
        net.minecraft.world.level.block.state.BlockState state = platform.stateAt(BlockPos.containing(feet.x, feet.y + CELL_EPSILON, feet.z));
        return state.isAir() ? null : state;
    }

    public static void forEachPlatformCellInside(Entity entity, java.util.function.BiConsumer<BlockPos, net.minecraft.world.level.block.state.BlockState> visitor) {
        OWPlatform platform = platformAround(entity);
        if (platform == null || !platform.hasBlocks()) return;
        AABB box = gridBoxOf(platform, entity.getBoundingBox());
        BlockPos min = BlockPos.containing(box.minX + 1.0E-7, box.minY + 1.0E-7, box.minZ + 1.0E-7);
        BlockPos max = BlockPos.containing(box.maxX - 1.0E-7, box.maxY - 1.0E-7, box.maxZ - 1.0E-7);
        for (BlockPos cell : BlockPos.betweenClosed(min, max)) {
            if (!entity.isAlive()) return;
            if (!platform.contains(cell)) continue;
            net.minecraft.world.level.block.state.BlockState state = platform.get(cell);
            if (state.isAir()) continue;
            visitor.accept(OWPlatformSpace.toVoid(platform, cell), state);
        }
    }

    public static java.util.Optional<BlockPos> platformLadder(LivingEntity entity) {
        OWPlatform platform = platformAround(entity);
        if (platform == null || !platform.hasBlocks()) return java.util.Optional.empty();
        Vec3 feet = platform.current().toGrid(entity.position());
        BlockPos cell = BlockPos.containing(feet.x, feet.y + CELL_EPSILON, feet.z);
        if (!platform.contains(cell)) return java.util.Optional.empty();
        net.minecraft.world.level.block.state.BlockState state = platform.get(cell);
        if (state.isAir()) return java.util.Optional.empty();
        BlockPos voidPos = OWPlatformSpace.toVoid(platform, cell);
        java.util.Optional<BlockPos> ladder = net.neoforged.neoforge.common.CommonHooks.isLivingOnLadder(state, entity.level(), voidPos, entity);
        if (ladder.isPresent() && simulatesHere(entity)) recordContact(entity, platform, platform.current());
        return ladder;
    }

    public static boolean standsOnDryDeck(Entity entity) {
        if (entity.isPassenger() || OWPlatformRegistry.isEmpty(entity.level())) return false;
        OWPlatform platform = deckUnder(entity);
        if (platform == null || !platform.isActive() || !platform.isCollidable()) return false;
        Vec3 grid = platform.current().toGrid(entity.position());
        if (grid.y < -DRY_DECK_DEPTH) return false;
        double half = entity.getBbWidth() / 2.0;
        boolean over = false;
        for (AABB floor : platform.floorBoxes()) {
            if (grid.x + half > floor.minX && grid.x - half < floor.maxX && grid.z + half > floor.minZ && grid.z - half < floor.maxZ) {
                over = true;
                break;
            }
        }
        if (!over) return false;
        Vec3 eye = entity.getEyePosition();
        net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(eye);
        net.minecraft.world.level.material.FluidState fluid = entity.level().getFluidState(pos);
        return fluid.isEmpty() || eye.y >= pos.getY() + fluid.getHeight(entity.level(), pos);
    }

    @Nullable
    private static OWPlatform deckUnder(Entity entity) {
        Contact contact = contacts(entity).get(entity);
        if (contact != null && entity.tickCount - contact.lastGround <= AIR_GRACE_TICKS) return contact.platform;
        int carrierId = entity instanceof net.minecraft.server.level.ServerPlayer player ? OWPlatformOccupants.reportedCarrierId(player)
                : entity.level().isClientSide() ? OWPlatformOccupants.trackedCarrierId(entity) : -1;
        if (carrierId < 0) return null;
        Entity carrier = entity.level().getEntity(carrierId);
        return carrier instanceof IOWPlatformCarrier platformCarrier ? platformCarrier.getPlatform() : null;
    }

    public static boolean relaxesVehicleChecks(Entity vehicle) {
        return hasRecentContact(vehicle) || isNearPlatform(vehicle);
    }

    public static boolean vehicleRidesOutCarrierJump(Entity vehicle) {
        Contact contact = SERVER_CONTACTS.get(vehicle);
        return contact != null && contact.platform.isActive() && vehicle.tickCount - contact.lastGround <= AIR_GRACE_TICKS
                && contact.platform.jumpedWithin(40);
    }

    public record StandInfo(OWPlatform platform, Vec3 grid) {}

    public record AnchorInfo(OWPlatform platform, Vec3 gridO, Vec3 grid) {}

    @Nullable
    public static AnchorInfo localAnchor(Entity player) {
        Contact contact = CLIENT_CONTACTS.get(player);
        if (contact == null || contact.grid == null || contact.gridO == null || !contact.platform.isActive() || !contact.platform.isCollidable()
                || player.isPassenger() || player.tickCount - contact.lastGround > AIR_GRACE_TICKS) return null;
        return new AnchorInfo(contact.platform, contact.gridO, contact.grid);
    }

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
        contact.gridO = contact.grid;
        OWPlatform platform = contact.platform;
        if (!platform.isActive() || !platform.isCollidable() || platform.carrier().level() != entity.level() || entity.isPassenger()
                || entity.tickCount - contact.lastGround > AIR_GRACE_TICKS || isExcluded(entity, platform)) {
            map.remove(entity);
            return;
        }
        long now = OWPlatformClock.now(entity.level());
        contact.tickedAt = now;
        if (entity.tickCount - contact.since >= SETTLE_TICKS) steerOnDeck(entity, contact, platform);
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
        boolean jump = delta.lengthSqr() > MAX_CARRY_STEP_SQR;
        if (jump && contact.platform.previous().toWorld(contact.grid).distanceToSqr(entity.position()) > MAX_CARRY_STEP_SQR) return false;
        float yawDelta = Mth.wrapDegrees(transform.yaw - contact.yaw);
        contact.yaw = transform.yaw;
        if (jump) entity.fallDistance = 0f;
        if (delta.lengthSqr() > 1.0E-10) entity.setPos(clearOfWorld(entity, target));
        boolean rotatedPerFrame = entity instanceof Player player && player.isLocalPlayer();
        if (yawDelta != 0f && !rotatedPerFrame) {
            entity.setYRot(entity.getYRot() + yawDelta);
            entity.setYHeadRot(entity.getYHeadRot() + yawDelta);
            if (entity instanceof LivingEntity living) living.yBodyRot += yawDelta;
        }
        return true;
    }

    private static final double WORLD_ESCAPE_STEP = 0.0625;
    private static final double WORLD_ESCAPE_MAX = 1.25;

    private static Vec3 clearOfWorld(Entity entity, Vec3 target) {
        if (entity.noPhysics || entity.isSpectator()) return target;
        net.minecraft.world.phys.AABB box = entity.getDimensions(entity.getPose()).makeBoundingBox(target).deflate(1.0E-4);
        if (entity.level().noBlockCollision(entity, box)) return target;
        for (double up = WORLD_ESCAPE_STEP; up <= WORLD_ESCAPE_MAX; up += WORLD_ESCAPE_STEP) {
            if (entity.level().noBlockCollision(entity, box.move(0, up, 0))) return target.add(0, up, 0);
        }
        if (entity.level().noBlockCollision(entity, entity.getBoundingBox().deflate(1.0E-4))) return entity.position();
        return target;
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

    public static boolean relaxesServerMovementChecks(net.minecraft.server.level.ServerPlayer player) {
        return hasRecentContact(player) || OWPlatformOccupants.isReportedStanding(player) || isNearPlatform(player);
    }

    public static boolean isStandingOnPlatformServer(net.minecraft.server.level.ServerPlayer player) {
        return hasRecentContact(player) || OWPlatformOccupants.isReportedStanding(player);
    }

    public static boolean ignoresPush(Entity pushed, Entity pusher) {
        if (OWPlatformRegistry.isEmpty(pushed.level())) return false;
        OWPlatform pushedOn = standingPlatform(pushed);
        OWPlatform pusherOn = standingPlatform(pusher);
        if (pushedOn != null && (pushedOn == pusherOn || ridingPlatform(pusher) == pushedOn)) return true;
        return pusherOn != null && ridingPlatform(pushed) == pusherOn;
    }

    @Nullable
    private static OWPlatform standingPlatform(Entity entity) {
        Contact contact = contacts(entity).get(entity);
        if (contact != null && contact.platform.isActive() && entity.tickCount - contact.lastGround <= AIR_GRACE_TICKS) return contact.platform;
        if (!entity.level().isClientSide()) return null;
        int carrierId = OWPlatformOccupants.trackedCarrierId(entity);
        if (carrierId < 0) return null;
        Entity carrier = entity.level().getEntity(carrierId);
        return carrier instanceof IOWPlatformCarrier platformCarrier ? platformCarrier.getPlatform() : null;
    }

    @Nullable
    private static OWPlatform ridingPlatform(Entity entity) {
        if (!entity.isPassenger()) return null;
        Entity root = entity.getRootVehicle();
        if (root instanceof IOWPlatformCarrier platformCarrier) return platformCarrier.getPlatform();
        Entity vehicle = entity.getVehicle();
        return vehicle instanceof IOWPlatformCarrier platformCarrier ? platformCarrier.getPlatform() : null;
    }

    public static boolean carriesPlatform(Entity entity) {
        return entity instanceof IOWPlatformCarrier carrier && carrier.getPlatform() != null;
    }

    private static void steerOnDeck(Entity entity, Contact contact, OWPlatform platform) {
        if (entity.level().isClientSide() || !(entity instanceof net.minecraft.world.entity.Mob mob) || mob.isVehicle()) return;
        mob.getNavigation().stop();
        mob.setJumping(false);
        ((net.tiew.operationWild.mixin.MobControlInvoker) mob).ow$updateControlFlags();
        if (contact.grid == null) return;
        boolean resting = mob instanceof net.minecraft.world.entity.TamableAnimal tamable && tamable.isOrderedToSit();
        if (resting || mob.isLeashed() || mob.isNoAi()) {
            contact.wanderTarget = null;
            return;
        }
        if (contact.wanderTarget != null) {
            double dx = contact.wanderTarget.x - contact.grid.x;
            double dz = contact.wanderTarget.z - contact.grid.z;
            if (dx * dx + dz * dz < WANDER_ARRIVED_SQR || mob.tickCount > contact.wanderUntil) {
                contact.wanderTarget = null;
                contact.nextWander = mob.tickCount + WANDER_PAUSE_MIN + mob.getRandom().nextInt(WANDER_PAUSE_MAX);
                return;
            }
            Vec3 world = platform.current().toWorld(contact.wanderTarget);
            mob.getMoveControl().setWantedPosition(world.x, world.y, world.z, WANDER_SPEED);
            return;
        }
        if (mob.tickCount < contact.nextWander) return;
        contact.wanderTarget = pickWanderTarget(mob, platform, contact.grid);
        if (contact.wanderTarget != null) contact.wanderUntil = mob.tickCount + WANDER_TIMEOUT_TICKS;
        else contact.nextWander = mob.tickCount + WANDER_PAUSE_MIN;
    }

    @Nullable
    private static Vec3 pickWanderTarget(net.minecraft.world.entity.Mob mob, OWPlatform platform, Vec3 grid) {
        List<VoxelShape> shapes = platform.collisionShapes();
        AABB bounds = platform.gridBounds();
        double half = mob.getBbWidth() / 2.0;
        double height = mob.getBbHeight();
        if (bounds.getXsize() <= half * 2.0 || bounds.getZsize() <= half * 2.0) return null;
        net.minecraft.util.RandomSource random = mob.getRandom();
        AABB here = new AABB(grid.x - half, grid.y, grid.z - half, grid.x + half, grid.y + height, grid.z + half);
        boolean onBack = overBack(here, platform);
        double maxStep = onBack ? platform.backHeight() + 0.2 : 1.0;
        for (int i = 0; i < WANDER_TRIES; i++) {
            double x = bounds.minX + half + random.nextDouble() * (bounds.getXsize() - half * 2.0);
            double z = bounds.minZ + half + random.nextDouble() * (bounds.getZsize() - half * 2.0);
            AABB probe = new AABB(x - half, grid.y + 1.0, z - half, x + half, grid.y + 1.0 + height, z + half);
            double drop = Shapes.collide(Direction.Axis.Y, probe, shapes, -3.0);
            if (drop <= -3.0 + 1.0E-7) continue;
            double floor = grid.y + 1.0 + drop;
            if (Math.abs(floor - grid.y) > maxStep) continue;
            AABB standing = new AABB(x - half, floor, z - half, x + half, floor + height, z + half);
            if (collidesAny(standing.deflate(1.0E-3), shapes) || support(standing, shapes) < SUPPORT_PROBES
                    || overBack(onBack ? standing : standing.minmax(here), platform)) continue;
            return new Vec3(x, floor, z);
        }
        return null;
    }

    private static boolean overBack(AABB box, OWPlatform platform) {
        for (AABB back : platform.backBoxes()) {
            if (box.maxX > back.minX && box.minX < back.maxX && box.maxZ > back.minZ && box.minZ < back.maxZ) return true;
        }
        return false;
    }

    private static boolean collidesAny(AABB box, List<VoxelShape> shapes) {
        VoxelShape probe = Shapes.create(box);
        for (VoxelShape shape : shapes) {
            if (Shapes.joinIsNotEmpty(shape, probe, net.minecraft.world.phys.shapes.BooleanOp.AND)) return true;
        }
        return false;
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
