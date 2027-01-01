package net.tiew.operationWild.quests.story.temple;

import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.block.custom.TempleAltarBlock;
import net.tiew.operationWild.block.custom.TempleRevival;
import net.tiew.operationWild.block.custom.TempleRuneSocketBlock;
import net.tiew.operationWild.entity.misc.GrapplingHookEntity;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.quests.story.OWExpedition;
import net.tiew.operationWild.quests.story.OWExpeditionCrew;
import net.tiew.operationWild.quests.story.OWExpeditionData;
import net.tiew.operationWild.quests.story.OWExpeditionManager;
import net.tiew.operationWild.quests.story.temple.build.TempleBlueprint;
import net.tiew.operationWild.quests.story.temple.build.TempleFrame;
import net.tiew.operationWild.quests.story.temple.build.TempleWorks;
import net.tiew.operationWild.quests.story.temple.outside.TempleOutdoors;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.IntBinaryOperator;

public final class OWTempleRun {

    public static final int FLAMES = 4;
    static final BlockPos LANDING = new BlockPos(-9, 0, 0);
    static final BlockPos HALL = new BlockPos(100, -19, 6);
    static final BlockPos FIFTH_DOOR = new BlockPos(137, -19, 6);
    static final BlockPos ALTAR = new BlockPos(334, -41, -5);
    static final List<BlockPos> SOCKETS = List.of(new BlockPos(9, 3, -4), new BlockPos(9, 3, 4));
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String TEMPLE = "temple";
    private static final int SURFACE = 2;
    private static final int DOORSTEP = 12;
    private static final int UNDERGROUND = -5;
    private static final double SEEN = 34.0;
    private static final double TOUCHED = 13.0;
    private static final double CREW_LEASH = 14.0;
    private static final int TOOL_REST = 40;
    private static final int SWEEP_TICKS = 20;
    private static final double SWEEP_REACH = 96.0;
    private static final AABB BOUNDS = new AABB(-78.0, -70.0, -125.0, 384.0, 48.0, 120.0);

    private record Task(long due, Runnable action) {
    }

    private final ServerLevel level;
    private final BlockPos site;
    private final BlockPos origin;
    private final OWTempleState state;
    private final TempleWorks works;
    private final TempleOutdoors outdoors;
    private final OWTempleScenes scenes;
    private final CompletableFuture<TempleBlueprint> blueprint;
    private final List<Task> tasks = new ArrayList<>();
    private String shown = "";

    OWTempleRun(ServerLevel level, BlockPos site) {
        this.level = level;
        this.site = site;
        this.origin = site.above(SURFACE);
        this.state = OWTempleState.get(level);
        this.works = new TempleWorks(level, state);
        this.outdoors = new TempleOutdoors(this, new TempleFrame(site, Direction.EAST));
        this.scenes = new OWTempleScenes(this);
        this.blueprint = CompletableFuture.supplyAsync(() -> read(origin, this::naturalHeight));
    }

    private int naturalHeight(int x, int z) {
        ServerChunkCache chunks = level.getChunkSource();
        return chunks.getGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, chunks.randomState());
    }

    private static TempleBlueprint read(BlockPos origin, IntBinaryOperator heights) {
        try {
            return TempleBlueprint.load(origin, heights);
        } catch (IOException | RuntimeException exception) {
            LOGGER.error("Unable to read the buried temple", exception);
            throw exception instanceof IOException missing ? new UncheckedIOException(missing) : (RuntimeException) exception;
        }
    }

    public ServerLevel level() {
        return level;
    }

    BlockPos site() {
        return site;
    }

    public TempleFrame frame() {
        return new TempleFrame(origin.above(), Direction.EAST);
    }

    public OWTempleState state() {
        return state;
    }

    public TempleWorks works() {
        return works;
    }

    public OWTempleScenes scenes() {
        return scenes;
    }

    public TempleOutdoors outdoors() {
        return outdoors;
    }

    public AABB bounds() {
        return BOUNDS.move(origin);
    }

    BlockPos at(BlockPos relative) {
        return origin.offset(relative);
    }

    public long time() {
        return level.getGameTime();
    }

    public int value(String key) {
        return state.value(key);
    }

    public void value(String key, int value) {
        state.value(key, value);
    }

    public OWTempleStage stage() {
        return state.stage();
    }

    public boolean isReady() {
        return works.isDone(TEMPLE);
    }

    private int flames() {
        return value("flames");
    }

    void flame(int flame) {
        if ((flames() & 1 << flame) != 0) return;
        value("flames", flames() | 1 << flame);
    }

    public void later(int ticks, Runnable action) {
        tasks.add(new Task(time() + ticks, action));
    }

    public void advanceTo(ServerPlayer player, OWTempleStage next) {
        if (stage().before(next)) enter(player, next);
    }

    private void enter(ServerPlayer player, OWTempleStage next) {
        state.stage(next);
        OWExpeditionManager.updateChapter(player, next.chapter());
        player.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.9F, 1.1F);
        refresh(player);
    }

    private void refresh(ServerPlayer player) {
        String signature = objective().getString() + target().map(BlockPos::toShortString).orElse("") + stage();
        if (signature.equals(shown)) return;
        shown = signature;
        OWExpeditionManager.sync(player);
    }

    public Component objective() {
        return switch (stage()) {
            case TRACK_TIGER -> Component.translatable(stage().key(), outdoors.cluesFound(), TempleOutdoors.CLUES);
            case LIGHT_TORCHES -> Component.translatable(stage().key(), Integer.bitCount(flames()), FLAMES);
            case OPEN_DOOR -> isReady() ? Component.translatable(stage().key())
                    : Component.translatable("owquests.temple.objective.digging", Math.round(works.progress(TEMPLE) * 100.0F));
            default -> Component.translatable(stage().key());
        };
    }

    public Optional<BlockPos> target() {
        return switch (stage()) {
            case REACH_TEMPLE, INSPECT_DOOR, OPEN_DOOR, ESCAPE -> Optional.of(at(LANDING));
            case FIND_CAMP, MEET_COLLECTOR, RETURN_TO_COLLECTOR, TRACK_TIGER, SLAY_TIGER -> outdoors.target();
            case CROSS_CORRIDOR, LIGHT_TORCHES -> Optional.of(at(HALL));
            case ENTER_SANCTUM -> Optional.of(at(FIFTH_DOOR));
            case TAKE_TEAR -> Optional.of(at(ALTAR));
            case ENDING -> Optional.empty();
        };
    }

    public void tick(ServerPlayer player) {
        if (blueprint.isDone() && !blueprint.isCompletedExceptionally() && !isReady()) works.add(TEMPLE, blueprint.join());
        works.tick();
        outdoors.tick(player);
        runTasks();
        if (!player.isAlive()) return;
        if (time() % 10 == 0) {
            follow(player);
            refresh(player);
        }
        if (!isInside(player.position())) return;
        if (time() % SWEEP_TICKS == 0) sweep(player);
        if (player.isCreative() || player.isSpectator()) return;
        if (stage().before(OWTempleStage.CROSS_CORRIDOR)) {
            sendTo(player, at(LANDING), Direction.EAST);
            return;
        }
        keepOnFoot(player);
    }

    private void follow(ServerPlayer player) {
        Vec3 place = player.position().subtract(origin.getX(), origin.getY(), origin.getZ());
        double away = Math.sqrt(place.x * place.x + place.z * place.z);
        switch (stage()) {
            case REACH_TEMPLE -> {
                if (away > SEEN || works.progress(TEMPLE) == 0.0F) return;
                advanceTo(player, OWTempleStage.INSPECT_DOOR);
                scenes.discovery(player);
            }
            case INSPECT_DOOR -> {
                if (away < TOUCHED && !scenes.isPlaying(player)) inspect(player);
            }
            case OPEN_DOOR -> {
                if (isReady() && isAnswered()) advanceTo(player, OWTempleStage.CROSS_CORRIDOR);
            }
            case CROSS_CORRIDOR -> {
                if (place.x > HALL.getX() - 6 && place.y < UNDERGROUND) advanceTo(player, OWTempleStage.LIGHT_TORCHES);
            }
            case LIGHT_TORCHES -> {
                if (Integer.bitCount(flames()) == FLAMES || isBeyond(place)) advanceTo(player, OWTempleStage.ENTER_SANCTUM);
            }
            case ENTER_SANCTUM -> {
                if (isBeyond(place)) advanceTo(player, OWTempleStage.TAKE_TEAR);
            }
            case TAKE_TEAR -> {
                if (isRobbed()) enter(player, OWTempleStage.ESCAPE);
            }
            case ESCAPE -> {
                if (level.isLoaded(at(ALTAR)) && !isRobbed()) enter(player, OWTempleStage.TAKE_TEAR);
            }
            default -> {
            }
        }
    }

    private static boolean isBeyond(Vec3 place) {
        return place.x > FIFTH_DOOR.getX() + 2 && place.y < UNDERGROUND && Math.abs(place.z - FIFTH_DOOR.getZ()) < 30.0;
    }

    private boolean isRobbed() {
        BlockState altar = level.isLoaded(at(ALTAR)) ? level.getBlockState(at(ALTAR)) : null;
        return altar != null && altar.getBlock() instanceof TempleAltarBlock && !altar.getValue(TempleAltarBlock.TEAR);
    }

    private boolean isAnswered() {
        return SOCKETS.stream().map(this::at).allMatch(socket -> level.isLoaded(socket) && level.getBlockState(socket).getBlock() instanceof TempleRuneSocketBlock
                && level.getBlockState(socket).getValue(TempleRuneSocketBlock.RUNE) == level.getBlockState(socket).getValue(TempleRuneSocketBlock.WANTS));
    }

    private void inspect(ServerPlayer player) {
        if (value("inspected") == 1) {
            if (tasks.isEmpty()) advanceTo(player, OWTempleStage.FIND_CAMP);
            return;
        }
        value("inspected", 1);
        hint(player, "owquests.temple.hint.door_sealed");
        later(70, () -> hint(player, "owquests.temple.hint.door_sockets"));
        later(150, () -> {
            hint(player, "owquests.temple.hint.smoke");
            advanceTo(player, OWTempleStage.FIND_CAMP);
        });
    }

    private void keepOnFoot(ServerPlayer player) {
        if (player.isFallFlying()) player.stopFallFlying();
        if (player.isPassenger()) {
            player.stopRiding();
            hint(player, "owquests.temple.hint.no_mount");
        }
        for (Entity passenger : List.copyOf(player.getPassengers())) passenger.stopRiding();
        for (Item tool : List.of(OWItems.GRAPPLING_HOOK.get(), OWItems.CONDOR_GLIDER.get())) player.getCooldowns().addCooldown(tool, TOOL_REST);
        GrapplingHookEntity hook = GrapplingHookEntity.activeOf(player);
        if (hook != null && hook.isAnchored()) hook.letGo();
    }

    private void runTasks() {
        if (tasks.isEmpty()) return;
        List<Task> due = new ArrayList<>();
        tasks.removeIf(task -> task.due() <= time() && due.add(task));
        for (Task task : due) task.action().run();
    }

    public void checkpoint(ServerPlayer player, BlockPos pos) {
        TempleRevival.forget(player);
        OWExpeditionManager.reach(player, pos);
        player.displayClientMessage(Component.translatable("owquests.temple.checkpoint").withStyle(ChatFormatting.GOLD), true);
        player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2F, 0.8F);
        level.sendParticles(ParticleTypes.WAX_ON, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 20, 0.5, 0.7, 0.5, 0.0);
        gather(player);
    }

    private void gather(ServerPlayer player) {
        OWExpedition expedition = OWExpeditionData.get(level.getServer()).active(player.getUUID());
        if (expedition == null) return;
        for (OWExpeditionCrew.Member member : expedition.crew()) {
            Entity beast = level.getEntity(member.id());
            if (beast == null || !beast.isAlive() || beast.hasPassenger(player) || beast.distanceTo(player) < CREW_LEASH) continue;
            beast.teleportTo(player.getX(), player.getY(), player.getZ());
            beast.resetFallDistance();
        }
    }

    void sendTo(ServerPlayer player, BlockPos pos, Direction facing) {
        player.stopRiding();
        player.resetFallDistance();
        player.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, facing.toYRot(), 0.0F);
        player.setDeltaMovement(Vec3.ZERO);
    }

    public void hint(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), true);
    }

    boolean waits(ServerPlayer player, BlockState block) {
        if (isReady() || !(block.getBlock() instanceof TempleRuneSocketBlock)) return false;
        hint(player, "owquests.temple.objective.digging", Math.round(works.progress(TEMPLE) * 100.0F));
        return true;
    }

    public boolean isProtected(BlockPos pos) {
        boolean temple = blueprint.isDone() && !blueprint.isCompletedExceptionally() ? blueprint.join().covers(pos) : bounds().contains(Vec3.atCenterOf(pos));
        return temple || outdoors.isProtected(pos);
    }

    public boolean isInside(Vec3 position) {
        Vec3 place = position.subtract(origin.getX(), origin.getY(), origin.getZ());
        return (place.y < UNDERGROUND || place.x > DOORSTEP && place.x < 45.0 && place.y < 6.0 && Math.abs(place.z) < 5.0) && isProtected(BlockPos.containing(position))
                && bounds().contains(position);
    }

    public void skip(ServerPlayer player) {
        OWTempleShortcut.take(this, player);
    }

    private void sweep(ServerPlayer player) {
        level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(SWEEP_REACH), this::isIntruder).forEach(Entity::discard);
    }

    boolean isIntruder(Mob mob) {
        MobCategory category = mob.getType().getCategory();
        if (category == MobCategory.MISC || category == MobCategory.CREATURE || isSummoned(mob.getSpawnType())) return false;
        if (!BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)) return false;
        return !mob.hasCustomName() && !mob.isLeashed() && isInside(mob.position());
    }

    static boolean isSummoned(@Nullable MobSpawnType type) {
        return type == MobSpawnType.SPAWN_EGG || type == MobSpawnType.COMMAND || type == MobSpawnType.BUCKET || type == MobSpawnType.DISPENSER;
    }

    void close() {
        tasks.clear();
    }
}
