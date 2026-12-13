package net.tiew.operationWild.entity.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class OWPlatform {

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final int FLUSH_INTERVAL_TICKS = 100;
    private static final double POSE_DROP_SPEED = 0.07;
    private static final double DISMOUNT_LIFT = 0.4;
    private static final long ANIMATED_POSE_MAX_AGE_MS = 3000L;
    private static final boolean ANIMATED_PHYSICS = true;

    private final Entity carrier;
    private final OWPlatformProfile profile;
    private final Map<Long, BlockState> cells = new HashMap<>();
    private final OWPlatformLevel level;
    private final Map<Long, BlockEntity> blockEntities = new HashMap<>();
    private final Map<Long, BlockEntityTicker<BlockEntity>> tickers = new HashMap<>();
    private final Set<BlockPos> pendingSettle = new LinkedHashSet<>();
    private final List<ScheduledBlockTick> scheduledTicks = new ArrayList<>();

    private record ScheduledBlockTick(BlockPos pos, net.minecraft.world.level.block.Block block, long dueTick) {}
    private int blockCount;
    private int revision;
    private boolean active = true;
    private boolean dirty;
    private int age;
    private long lastTickTime = Long.MIN_VALUE;
    private long lastJumpTime = Long.MIN_VALUE;
    private static final double JUMP_DISTANCE_SQR = 16.0;
    private double poseDrop;
    private double poseDropO;
    private OWPlatformTransform previous;
    private OWPlatformTransform current;
    @Nullable
    private OWPlatformTransform.BonePose animatedPose;
    private long animatedPoseTime;
    private OWPlatformTransform lighting;
    private List<VoxelShape> shapes = List.of();
    private List<BlockPos> contextualCells = List.of();
    private int shapesRevision = -1;

    public OWPlatform(Entity carrier, OWPlatformProfile profile) {
        this.carrier = carrier;
        this.profile = profile;
        this.level = new OWPlatformLevel(this);
        OWPlatformRegistry.track(this);
    }

    public Entity carrier() {
        return carrier;
    }

    public OWPlatformProfile profile() {
        return profile;
    }

    public OWPlatformLevel level() {
        return level;
    }

    public int revision() {
        return revision;
    }

    public int blockCount() {
        return blockCount;
    }

    public boolean isActive() {
        return active && !carrier.isRemoved();
    }

    public void deactivate() {
        active = false;
        OWPlatformRegistry.untrack(this);
    }

    public void activate() {
        active = true;
        OWPlatformRegistry.track(this);
    }

    public void scheduleBlockTick(BlockPos grid, net.minecraft.world.level.block.Block block, long dueTick) {
        if (!contains(grid)) return;
        BlockPos pos = grid.immutable();
        for (ScheduledBlockTick existing : scheduledTicks) {
            if (existing.pos().equals(pos) && existing.block() == block) return;
        }
        scheduledTicks.add(new ScheduledBlockTick(pos, block, dueTick));
    }

    private void runScheduledTicks(net.minecraft.server.level.ServerLevel serverLevel) {
        if (scheduledTicks.isEmpty()) return;
        long now = serverLevel.getGameTime();
        List<ScheduledBlockTick> due = new ArrayList<>();
        scheduledTicks.removeIf(tick -> {
            if (tick.dueTick() > now) return false;
            due.add(tick);
            return true;
        });
        for (ScheduledBlockTick tick : due) {
            BlockState state = get(tick.pos());
            if (state.is(tick.block())) state.tick(serverLevel, OWPlatformSpace.toVoid(this, tick.pos()), serverLevel.getRandom());
        }
    }

    public void markDirty() {
        dirty = true;
    }

    public float scale() {
        if (carrier instanceof IOWPlatformCarrier platformCarrier) return platformCarrier.platformScale();
        return carrier instanceof LivingEntity living ? living.getScale() : 1f;
    }

    public boolean isCollidable() {
        return !(carrier instanceof IOWPlatformCarrier platformCarrier) || platformCarrier.platformCollidable();
    }

    private void tickPose() {
        poseDropO = poseDrop;
        double target = carrier instanceof IOWPlatformCarrier platformCarrier ? platformCarrier.platformPoseDrop() : 0.0;
        double step = POSE_DROP_SPEED;
        poseDrop += Math.max(-step, Math.min(step, target - poseDrop));
    }

    public long lastTickTime() {
        return lastTickTime;
    }

    public boolean jumpedWithin(int ticks) {
        return lastJumpTime != Long.MIN_VALUE && OWPlatformClock.now(carrier.level()) - lastJumpTime <= ticks;
    }

    public void tick() {
        lastTickTime = OWPlatformClock.now(carrier.level());
        tickPose();
        OWPlatformTransform next = OWPlatformTransform.of(carrier, profile, scale(), poseDrop, animatedPose());
        previous = current == null ? next : current;
        current = next;
        Vec3 deckCenter = new Vec3(profile.centerX(), 0.0, profile.centerZ());
        if (current.toWorld(deckCenter).distanceToSqr(previous.toWorld(deckCenter)) > JUMP_DISTANCE_SQR) lastJumpTime = lastTickTime;
        if (!active) return;
        OWPlatformRegistry.track(this);
        age++;
        tickBlockEntities();
        Level world = carrier.level();
        if (world.isClientSide() || !(carrier instanceof IOWPlatformCarrier platformCarrier)) return;
        if (world instanceof net.minecraft.server.level.ServerLevel ticking) runScheduledTicks(ticking);
        if (!pendingSettle.isEmpty() && world instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            OWPlatformBuilding.settle(this, serverLevel, new ArrayList<>(pendingSettle));
            pendingSettle.clear();
        }
        if (dirty) {
            dirty = false;
            platformCarrier.onPlatformChanged();
        } else if (!blockEntities.isEmpty() && age % FLUSH_INTERVAL_TICKS == 0) {
            platformCarrier.flushPlatform();
        }
    }

    private void tickBlockEntities() {
        if (tickers.isEmpty()) return;
        Level world = carrier.level();
        for (Map.Entry<Long, BlockEntityTicker<BlockEntity>> entry : new ArrayList<>(tickers.entrySet())) {
            BlockEntity blockEntity = blockEntities.get(entry.getKey());
            if (blockEntity == null || blockEntity.isRemoved()) continue;
            entry.getValue().tick(world, blockEntity.getBlockPos(), blockEntity.getBlockState(), blockEntity);
        }
    }

    public OWPlatformTransform current() {
        if (current == null) {
            poseDrop = carrier instanceof IOWPlatformCarrier platformCarrier ? platformCarrier.platformPoseDrop() : 0.0;
            poseDropO = poseDrop;
            current = OWPlatformTransform.of(carrier, profile, scale(), poseDrop, animatedPose());
            previous = current;
        }
        return current;
    }

    public OWPlatformTransform previous() {
        current();
        return previous;
    }

    public OWPlatformTransform interpolated(float partialTick) {
        return OWPlatformTransform.interpolated(carrier, profile, scale(), poseDropO + (poseDrop - poseDropO) * partialTick, partialTick,
                animatedPose());
    }

    public void setAnimatedPose(OWPlatformTransform.BonePose pose) {
        animatedPose = pose;
        animatedPoseTime = net.minecraft.Util.getMillis();
    }

    @Nullable
    public OWPlatformTransform.BonePose animatedPose() {
        if (!ANIMATED_PHYSICS || animatedPose == null) return null;
        if (net.minecraft.Util.getMillis() - animatedPoseTime > ANIMATED_POSE_MAX_AGE_MS) return null;
        return animatedPose;
    }

    public boolean isAnimated() {
        return animatedPose() != null;
    }

    public OWPlatformTransform lightingTransform() {
        return lighting != null ? lighting : current();
    }

    public void setLightingTransform(@Nullable OWPlatformTransform transform) {
        this.lighting = transform;
    }

    private static long key(int x, int y, int z) {
        return (long) x << 40 | ((long) z & 0xFFFFFL) << 20 | ((long) y & 0xFFFFFL);
    }

    private static int keyX(long key) {
        return (int) (key >> 40);
    }

    private static int keyZ(long key) {
        return (int) (key << 24 >> 44);
    }

    private static int keyY(long key) {
        return (int) (key << 44 >> 44);
    }

    public BlockState get(int x, int y, int z) {
        if (!profile.contains(x, y, z)) return AIR;
        return cells.getOrDefault(key(x, y, z), AIR);
    }

    public BlockState get(BlockPos pos) {
        return get(pos.getX(), pos.getY(), pos.getZ());
    }

    public BlockState stateAt(int x, int y, int z) {
        if (profile.contains(x, y, z)) return cells.getOrDefault(key(x, y, z), AIR);
        if (y == -1 && profile.onDeck(x, z)) return OWPlatformLevel.DECK_STATE;
        return AIR;
    }

    public BlockState stateAt(BlockPos pos) {
        return stateAt(pos.getX(), pos.getY(), pos.getZ());
    }

    public boolean hasBlocks() {
        return !cells.isEmpty();
    }

    public boolean contains(BlockPos pos) {
        return profile.contains(pos.getX(), pos.getY(), pos.getZ());
    }

    @Nullable
    public BlockEntity blockEntity(BlockPos pos) {
        if (!contains(pos)) return null;
        return blockEntities.get(key(pos.getX(), pos.getY(), pos.getZ()));
    }

    public Iterable<BlockEntity> blockEntities() {
        return blockEntities.values();
    }

    public boolean hasBlockEntities() {
        return !blockEntities.isEmpty();
    }

    public void set(int x, int y, int z, BlockState state) {
        if (!profile.contains(x, y, z)) return;
        long index = key(x, y, z);
        BlockState old = cells.getOrDefault(index, AIR);
        if (old == state) return;
        if (!old.isAir()) blockCount--;
        if (!state.isAir()) blockCount++;
        if (state.isAir()) cells.remove(index);
        else cells.put(index, state);
        revision++;
        BlockEntity existing = blockEntities.get(index);
        if (existing != null && (!state.hasBlockEntity() || !old.is(state.getBlock()))) {
            existing.setRemoved();
            blockEntities.remove(index);
            tickers.remove(index);
            existing = null;
        }
        if (state.hasBlockEntity()) {
            if (existing != null) {
                existing.setBlockState(state);
                refreshTicker(index, existing);
            } else {
                createBlockEntity(index, x, y, z, state);
            }
        }
    }

    public void set(BlockPos pos, BlockState state) {
        set(pos.getX(), pos.getY(), pos.getZ(), state);
    }

    public void installBlockEntity(BlockPos pos, BlockEntity blockEntity) {
        if (!contains(pos)) return;
        long index = key(pos.getX(), pos.getY(), pos.getZ());
        BlockEntity existing = blockEntities.remove(index);
        if (existing != null && existing != blockEntity) existing.setRemoved();
        blockEntity.setLevel(carrier.level());
        blockEntity.setBlockState(cells.getOrDefault(index, AIR));
        blockEntities.put(index, blockEntity);
        refreshTicker(index, blockEntity);
    }

    @Nullable
    private BlockEntity createBlockEntity(long index, int x, int y, int z, BlockState state) {
        if (!(state.getBlock() instanceof EntityBlock entityBlock)) return null;
        BlockEntity created = entityBlock.newBlockEntity(OWPlatformSpace.toVoid(this, x, y, z), state);
        if (created == null) return null;
        created.setLevel(carrier.level());
        blockEntities.put(index, created);
        refreshTicker(index, created);
        return created;
    }

    @SuppressWarnings("unchecked")
    private void refreshTicker(long index, BlockEntity blockEntity) {
        BlockState state = blockEntity.getBlockState();
        BlockEntityTicker<BlockEntity> ticker = state.getBlock() instanceof EntityBlock entityBlock
                ? (BlockEntityTicker<BlockEntity>) entityBlock.getTicker(carrier.level(), state, (net.minecraft.world.level.block.entity.BlockEntityType<BlockEntity>) blockEntity.getType())
                : null;
        if (ticker == null) tickers.remove(index);
        else tickers.put(index, ticker);
    }

    public void applyWorldWrite(Level world, BlockPos grid, BlockState state) {
        if (!contains(grid)) return;
        if (!state.isAir() && profile.isReserved(grid.getX(), grid.getY(), grid.getZ())) return;
        BlockState old = get(grid);
        if (old == state) return;
        if (!old.isAir() && !old.is(state.getBlock())) {
            replaceVanilla(world, grid, state);
        } else {
            set(grid, state);
        }
        pendingSettle.add(grid.immutable());
        dirty = true;
    }

    public void replaceVanilla(Level world, BlockPos grid, BlockState state) {
        if (!contains(grid)) return;
        long index = key(grid.getX(), grid.getY(), grid.getZ());
        BlockState old = cells.getOrDefault(index, AIR);
        if (old == state) return;
        if (!old.isAir()) blockCount--;
        if (!state.isAir()) blockCount++;
        if (state.isAir()) cells.remove(index);
        else cells.put(index, state);
        revision++;
        old.onRemove(world, OWPlatformSpace.toVoid(this, grid), state, false);
        BlockEntity existing = blockEntities.get(index);
        if (existing != null && (!state.hasBlockEntity() || !old.is(state.getBlock()))) {
            existing.setRemoved();
            blockEntities.remove(index);
            tickers.remove(index);
        }
        if (state.hasBlockEntity() && !blockEntities.containsKey(index)) {
            createBlockEntity(index, grid.getX(), grid.getY(), grid.getZ(), state);
        }
    }

    public void clear() {
        scheduledTicks.clear();
        for (BlockEntity blockEntity : blockEntities.values()) blockEntity.setRemoved();
        blockEntities.clear();
        tickers.clear();
        cells.clear();
        blockCount = 0;
        revision++;
    }

    public void load(OWPlatformBlocks blocks) {
        HolderLookup.Provider registries = carrier.level().registryAccess();
        Map<Long, BlockEntity> previousEntities = new HashMap<>(blockEntities);
        blockEntities.clear();
        tickers.clear();
        cells.clear();
        blockCount = 0;
        for (OWPlatformBlocks.Entry entry : blocks.entries()) {
            if (!profile.contains(entry.x(), entry.y(), entry.z()) || entry.state().isAir()) continue;
            long index = key(entry.x(), entry.y(), entry.z());
            cells.put(index, entry.state());
            blockCount++;
            if (!entry.state().hasBlockEntity()) continue;
            BlockEntity reused = previousEntities.remove(index);
            BlockEntity blockEntity;
            if (reused != null && reused.getBlockState().is(entry.state().getBlock())) {
                reused.setBlockState(entry.state());
                blockEntities.put(index, reused);
                refreshTicker(index, reused);
                blockEntity = reused;
            } else {
                if (reused != null) reused.setRemoved();
                blockEntity = createBlockEntity(index, entry.x(), entry.y(), entry.z(), entry.state());
            }
            if (blockEntity != null && entry.data().isPresent()) {
                blockEntity.loadWithComponents(entry.data().get(), registries);
            }
        }
        for (BlockEntity stale : previousEntities.values()) stale.setRemoved();
        revision++;
    }

    public OWPlatformBlocks snapshot(boolean full) {
        HolderLookup.Provider registries = carrier.level().registryAccess();
        List<OWPlatformBlocks.Entry> entries = new ArrayList<>(blockCount);
        forEachBlock((pos, state) -> {
            Optional<CompoundTag> data = Optional.empty();
            BlockEntity blockEntity = blockEntities.get(key(pos.getX(), pos.getY(), pos.getZ()));
            if (blockEntity != null) {
                CompoundTag tag = full ? blockEntity.saveWithoutMetadata(registries) : blockEntity.getUpdateTag(registries);
                if (!tag.isEmpty()) data = Optional.of(tag);
            }
            entries.add(new OWPlatformBlocks.Entry(pos.getX(), pos.getY(), pos.getZ(), state, data));
        });
        return entries.isEmpty() ? OWPlatformBlocks.EMPTY : new OWPlatformBlocks(List.copyOf(entries));
    }

    public interface BlockVisitor {
        void visit(BlockPos pos, BlockState state);
    }

    public void forEachBlock(BlockVisitor visitor) {
        if (cells.isEmpty()) return;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (Map.Entry<Long, BlockState> entry : new ArrayList<>(cells.entrySet())) {
            long index = entry.getKey();
            visitor.visit(pos.set(keyX(index), keyY(index), keyZ(index)), entry.getValue());
        }
    }

    @Nullable
    public Vec3 dismountPoint(Entity passenger) {
        Vec3 grid = dismountGrid(passenger);
        return grid == null ? null : current().toWorld(grid);
    }

    @Nullable
    public Vec3 dismountGrid(Entity passenger) {
        Vec3 grid = current().toGrid(passenger.position());
        int bestX = Integer.MIN_VALUE;
        int bestZ = 0;
        double bestDistance = Double.MAX_VALUE;
        for (int x = profile.deckX(); x < profile.deckX() + profile.deckWidth(); x++) {
            for (int z = profile.deckZ(); z < profile.deckZ() + profile.deckLength(); z++) {
                double dx = x + 0.5 - grid.x;
                double dz = z + 0.5 - grid.z;
                double distance = dx * dx + dz * dz;
                if (distance < bestDistance) {
                    bestDistance = distance;
                    bestX = x;
                    bestZ = z;
                }
            }
        }
        if (bestX == Integer.MIN_VALUE) return null;
        if (profile.gapColumns().contains(bestX)) return new Vec3(bestX + 0.5, backHeight() + DISMOUNT_LIFT, bestZ + 0.5);
        int top = (int) Math.ceil(gridBounds().maxY) + 1;
        for (int y = 0; y <= top; y++) {
            BlockPos feet = new BlockPos(bestX, y, bestZ);
            if (!get(feet).getCollisionShape(level, feet).isEmpty()) continue;
            BlockPos head = feet.above();
            if (!get(head).getCollisionShape(level, head).isEmpty()) continue;
            double floor = y == 0 ? 0.0 : Math.max(0.0, get(feet.below()).getCollisionShape(level, feet.below()).max(net.minecraft.core.Direction.Axis.Y) - 1.0);
            return new Vec3(bestX + 0.5, y + floor + DISMOUNT_LIFT, bestZ + 0.5);
        }
        return null;
    }

    public float loadSpeedFactor() {
        if (!(carrier instanceof IOWPlatformCarrier platformCarrier)) return 1f;
        int excess = blockCount - platformCarrier.platformBlockLimit();
        if (excess <= 0) return 1f;
        return Math.max(0f, 1f - excess * platformCarrier.platformOverloadPenalty());
    }

    public List<AABB> deckBoxes() {
        List<AABB> boxes = new ArrayList<>(2);
        int start = -1;
        for (int x = 0; x <= profile.width(); x++) {
            boolean deck = x < profile.width() && profile.onDeck(x, profile.deckZ());
            if (deck && start < 0) start = x;
            if (!deck && start >= 0) {
                boxes.add(new AABB(start, -profile.deckThickness(), profile.deckZ(), x, 0, profile.deckZ() + profile.deckLength()));
                start = -1;
            }
        }
        return boxes;
    }

    public double backHeight() {
        return carrier instanceof IOWPlatformCarrier platformCarrier ? Math.max(0.0, platformCarrier.platformBackHeight()) : 0.0;
    }

    public List<AABB> backBoxes() {
        List<AABB> boxes = new ArrayList<>(1);
        double top = backHeight();
        for (int x : profile.gapColumns()) {
            if (x < profile.deckX() || x >= profile.deckX() + profile.deckWidth()) continue;
            boxes.add(new AABB(x, -profile.deckThickness(), profile.deckZ(), x + 1, top, profile.deckZ() + profile.deckLength()));
        }
        return boxes;
    }

    public List<AABB> floorBoxes() {
        List<AABB> backs = backBoxes();
        if (backs.isEmpty()) return deckBoxes();
        List<AABB> boxes = new ArrayList<>(deckBoxes());
        boxes.addAll(backs);
        return boxes;
    }

    private AABB bounds;
    private int boundsRevision = -1;

    public AABB gridBounds() {
        if (boundsRevision == revision && bounds != null) return bounds;
        double minX = 0, minZ = 0, maxX = profile.width(), maxZ = profile.length();
        double minY = -profile.deckThickness();
        double maxY = profile.height();
        for (long index : cells.keySet()) {
            minY = Math.min(minY, keyY(index));
            maxY = Math.max(maxY, keyY(index) + 1);
            minX = Math.min(minX, keyX(index));
            minZ = Math.min(minZ, keyZ(index));
            maxX = Math.max(maxX, keyX(index) + 1);
            maxZ = Math.max(maxZ, keyZ(index) + 1);
        }
        bounds = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
        boundsRevision = revision;
        return bounds;
    }

    public List<VoxelShape> collisionShapes() {
        if (shapesRevision == revision) return shapes;
        List<VoxelShape> list = new ArrayList<>();
        List<BlockPos> contextual = new ArrayList<>();
        for (AABB floor : floorBoxes()) list.add(Shapes.create(floor));
        forEachBlock((pos, state) -> {
            if (OWPlatformBlockRules.hasContextualCollision(state)) {
                contextual.add(pos.immutable());
                return;
            }
            VoxelShape shape = state.getCollisionShape(level, pos);
            if (!shape.isEmpty()) list.add(shape.move(pos.getX(), pos.getY(), pos.getZ()));
        });
        shapes = List.copyOf(list);
        contextualCells = List.copyOf(contextual);
        shapesRevision = revision;
        return shapes;
    }

    public List<BlockPos> contextualCells() {
        collisionShapes();
        return contextualCells;
    }

    public AABB worldBounds() {
        AABB grid = gridBounds();
        double dx = Math.max(profile.centerX() - grid.minX, grid.maxX - profile.centerX());
        double dz = Math.max(profile.centerZ() - grid.minZ, grid.maxZ - profile.centerZ());
        return current().worldBounds(Math.sqrt(dx * dx + dz * dz) + 0.5, -grid.minY + 0.5, grid.maxY + 2.5);
    }

    @Nullable
    public BlockHitResult raycastGrid(Vec3 from, Vec3 to) {
        return raycastGrid(from, to, false);
    }

    @Nullable
    public BlockHitResult raycastGrid(Vec3 from, Vec3 to, boolean collision) {
        BlockHitResult[] best = new BlockHitResult[1];
        double[] bestDistance = {Double.MAX_VALUE};
        forEachBlock((pos, state) -> {
            VoxelShape shape = collision ? state.getCollisionShape(level, pos) : state.getShape(level, pos);
            if (shape.isEmpty()) return;
            BlockHitResult hit = shape.clip(from, to, pos.immutable());
            if (hit == null) return;
            double distance = hit.getLocation().distanceToSqr(from);
            if (distance < bestDistance[0]) {
                bestDistance[0] = distance;
                best[0] = hit;
            }
        });
        for (AABB deck : deckBoxes()) {
            Optional<Vec3> deckHit = deck.clip(from, to);
            if (deckHit.isEmpty()) continue;
            Vec3 location = deckHit.get();
            double distance = location.distanceToSqr(from);
            if (distance >= bestDistance[0]) continue;
            Direction face = deckFace(location, deck);
            int cx = Math.min((int) deck.maxX - 1, Math.max((int) deck.minX, (int) Math.floor(location.x)));
            int cz = Math.min((int) deck.maxZ - 1, Math.max((int) deck.minZ, (int) Math.floor(location.z)));
            bestDistance[0] = distance;
            best[0] = new BlockHitResult(location, face, new BlockPos(cx, -1, cz), false);
        }
        return best[0];
    }

    private static Direction deckFace(Vec3 hit, AABB deck) {
        double eps = 1.0E-4;
        if (Math.abs(hit.y - deck.maxY) < eps) return Direction.UP;
        if (Math.abs(hit.y - deck.minY) < eps) return Direction.DOWN;
        if (Math.abs(hit.x - deck.minX) < eps) return Direction.WEST;
        if (Math.abs(hit.x - deck.maxX) < eps) return Direction.EAST;
        if (Math.abs(hit.z - deck.minZ) < eps) return Direction.NORTH;
        return Direction.SOUTH;
    }
}
