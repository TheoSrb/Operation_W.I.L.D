package net.tiew.operationWild.quests.story;

import com.mojang.logging.LogUtils;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.cinematic.OWCinematics;
import net.tiew.operationWild.core.OWCurrency;
import net.tiew.operationWild.core.OWTamingXp;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;
import net.tiew.operationWild.manuscript.OWManuscriptNotice;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.SyncExpeditionCrewPacket;
import net.tiew.operationWild.networking.packets.to_client.SyncStoryQuestsPacket;
import net.tiew.operationWild.team.OWTribeManager;
import net.tiew.operationWild.worldgen.dimension.OWDimensions;
import net.tiew.operationWild.block.custom.TempleRevival;
import net.tiew.operationWild.quests.story.temple.OWTempleRun;
import net.tiew.operationWild.quests.story.temple.OWTempleRuns;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class OWExpeditionManager {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final TicketType<ChunkPos> TICKET =
            TicketType.create("ow_expedition", Comparator.comparingLong(ChunkPos::toLong), 200);
    private static final int TICKET_RADIUS = 3;
    private static final int LOADED_RADIUS = 2;
    private static final int LOAD_TIMEOUT = 2400;
    private static final double SITE_REACHED = 20.0;
    private static final double GROUND_PROBE = 0.1;

    private static final Map<UUID, Job> JOBS = new HashMap<>();
    private static final Set<UUID> TRANSFERS = new HashSet<>();

    private static final class Job {
        private @Nullable CompletableFuture<Optional<BlockPos>> search;
        private @Nullable OWExpeditionCopy copy;
        private int loadTicks;
        private final List<UUID> crew;

        private Job(List<UUID> crew) {
            this.crew = crew;
        }
    }

    private OWExpeditionManager() {
    }

    public static boolean isExpedition(Level level) {
        return OWDimensions.isExpedition(level.dimension());
    }

    public static boolean isTransferring(Entity entity) {
        return TRANSFERS.contains(entity.getUUID());
    }

    public static boolean isInside(ServerPlayer player, OWStoryQuest quest) {
        if (!isExpedition(player.level())) return false;
        OWExpedition expedition = OWExpeditionData.get(player.server).active(player.getUUID());
        return expedition != null && expedition.inside() && expedition.quest() == quest;
    }

    public static void depart(ServerPlayer player, OWStoryQuest quest, List<UUID> wanted) {
        if (!quest.isOffered()) return;
        if (OWExpeditionCrew.tribeOf(player) == null) {
            notify(player, Component.translatable("owquests.message.need_tribe"), ChatFormatting.RED);
            sync(player);
            return;
        }
        OWExpedition expedition = OWExpeditionData.get(player.server).active(player.getUUID());
        if ((expedition == null || expedition.world().isEmpty()) && !player.level().dimension().equals(Level.OVERWORLD)) {
            notify(player, Component.translatable("owquests.message.overworld_only"), ChatFormatting.RED);
            sync(player);
            return;
        }
        List<UUID> crew = OWExpeditionCrew.validate(player, quest, wanted);
        if (expedition != null && expedition.quest() == quest) resume(player, crew);
        else start(player, quest, crew);
    }

    public static void sendCrew(ServerPlayer player, OWStoryQuest quest) {
        OWNetworkHandler.sendToClient(new SyncExpeditionCrewPacket(quest, OWExpeditionCrew.candidates(player, quest)), player);
    }

    private static void start(ServerPlayer player, OWStoryQuest quest, List<UUID> crew) {
        MinecraftServer server = player.server;
        OWExpeditionData data = OWExpeditionData.get(server);
        OWExpeditionData.Progress progress = data.progress(player.getUUID());
        if (!canDepart(player) || progress.active().isPresent() || !progress.isAccessible(quest)) {
            sync(player);
            return;
        }
        if (!progress.unlocked().contains(quest)) {
            if (!OWTamingXp.spendTamingXp(player, quest.tamingXpCost())) {
                notify(player, Component.translatable("owquests.message.missing_xp", quest.tamingXpCost()), ChatFormatting.RED);
                sync(player);
                return;
            }
            OWTamingXp.syncTamingXp(player);
            progress = progress.withUnlocked(quest);
        }
        data.setProgress(player.getUUID(), progress.withActive(OWExpedition.begin(quest)));
        JOBS.put(player.getUUID(), new Job(crew));
        sync(player);
    }

    private static void resume(ServerPlayer player, List<UUID> crew) {
        OWExpedition expedition = OWExpeditionData.get(player.server).active(player.getUUID());
        if (expedition != null && !expedition.inside() && canDepart(player)) {
            JOBS.putIfAbsent(player.getUUID(), new Job(crew));
        }
        sync(player);
    }

    public static void backToCheckpoint(ServerPlayer player) {
        OWExpedition expedition = OWExpeditionData.get(player.server).active(player.getUUID());
        if (expedition == null || !expedition.inside() || !expedition.isIn(player.level()) || !player.isAlive()) return;
        if (expedition.checkpoint().isEmpty() || OWCinematics.isWatching(player)) return;
        if (TempleRevival.recall(player)) return;
        ServerLevel level = player.serverLevel();
        transfer(player, level, respawnPosition(level, expedition.checkpoint().get()), player.getYRot(), player.getXRot());
        player.setDeltaMovement(Vec3.ZERO);
    }

    public static void reach(ServerPlayer player, BlockPos checkpoint) {
        OWExpeditionData data = OWExpeditionData.get(player.server);
        OWExpedition expedition = data.active(player.getUUID());
        if (expedition != null && expedition.inside() && expedition.isIn(player.level())) data.setActive(player.getUUID(), expedition.withCheckpoint(checkpoint));
    }

    public static void leave(ServerPlayer player) {
        OWExpeditionData data = OWExpeditionData.get(player.server);
        OWExpedition expedition = data.active(player.getUUID());
        if (expedition == null || !player.isAlive()) return;
        dropJob(player.getUUID());
        if (expedition.inside()) {
            data.setActive(player.getUUID(), expedition.left(pause(player, expedition)));
            sendHome(player, expedition);
        }
        sync(player);
    }

    public static void abandon(ServerPlayer player) {
        OWExpeditionData data = OWExpeditionData.get(player.server);
        OWExpedition expedition = data.active(player.getUUID());
        if (expedition == null || !player.isAlive()) return;
        dropJob(player.getUUID());
        data.setActive(player.getUUID(), null);
        if (expedition.inside()) sendHome(player, expedition);
        OWExpeditionBags.forgetPaused(player);
        notify(player, Component.translatable("owquests.message.abandoned", expedition.quest().title()), ChatFormatting.GRAY);
        sync(player);
    }

    public static void updateChapter(ServerPlayer player, OWStoryChapter chapter) {
        OWExpeditionData data = OWExpeditionData.get(player.server);
        OWExpedition expedition = data.active(player.getUUID());
        if (expedition == null || expedition.chapter() == chapter) return;
        data.setActive(player.getUUID(), expedition.withChapter(chapter));
        announceChapter(player, expedition.quest(), chapter);
    }

    public static void finish(ServerPlayer player) {
        OWExpedition expedition = OWExpeditionData.get(player.server).active(player.getUUID());
        if (expedition != null && expedition.inside()) complete(player, expedition);
    }

    public static boolean advance(ServerPlayer player) {
        OWExpeditionData data = OWExpeditionData.get(player.server);
        OWExpedition expedition = data.active(player.getUUID());
        if (expedition == null || !expedition.inside()) return false;
        OWTempleRun run = OWTempleRuns.of(player);
        if (run != null) {
            run.skip(player);
            return true;
        }
        if (expedition.chapter().isLast()) {
            complete(player, expedition);
            return true;
        }
        OWStoryChapter next = OWStoryChapter.byIndex(expedition.chapter().ordinal() + 1);
        data.setActive(player.getUUID(), expedition.withChapter(next));
        announceChapter(player, expedition.quest(), next);
        sync(player);
        return true;
    }

    public static void complete(ServerPlayer player, OWStoryQuest quest) {
        OWExpeditionData data = OWExpeditionData.get(player.server);
        OWExpeditionData.Progress progress = data.progress(player.getUUID());
        boolean first = !progress.completed().contains(quest);
        data.setProgress(player.getUUID(), progress.withCompleted(quest));
        OWAdvancementAwards.grant(player, OWAdvancements.MISSION_ACCOMPLISHED);
        if (first) {
            OWCurrency.grantWildCoins(player, quest.coinReward());
            OWTamingXp.grantTamingXp(player, quest.tamingXpReward());
            OWStoryQuest next = quest.next();
            if (next != null) OWManuscriptLedger.announce(player, OWManuscriptNotice.QUEST, next.getSerializedName(), next.title());
        }
        sync(player);
    }

    private static void complete(ServerPlayer player, OWExpedition expedition) {
        OWExpeditionData.get(player.server).setActive(player.getUUID(), null);
        sendHome(player, expedition);
        complete(player, expedition.quest());
        title(player, Component.translatable("owquests.title.completed").withStyle(ChatFormatting.GOLD), expedition.quest().title());
        player.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    public static void reset(ServerPlayer player) {
        OWExpeditionData data = OWExpeditionData.get(player.server);
        OWExpedition expedition = data.active(player.getUUID());
        dropJob(player.getUUID());
        data.setProgress(player.getUUID(), OWExpeditionData.Progress.EMPTY);
        if (expedition != null && expedition.inside()) sendHome(player, expedition);
        OWExpeditionBags.forgetPaused(player);
        sync(player);
    }

    public static void tick(MinecraftServer server) {
        if (!JOBS.isEmpty()) {
            for (UUID id : List.copyOf(JOBS.keySet())) {
                ServerPlayer player = server.getPlayerList().getPlayer(id);
                Job job = JOBS.get(id);
                if (player == null || !player.isAlive()) {
                    dropJob(id);
                    if (player != null) sync(player);
                } else {
                    tickJob(player, job);
                }
            }
        }
        if (server.getTickCount() % 20 == 0) OWExpeditionCrew.tickStrays(server);
        if (server.getTickCount() % 10 != 0) return;
        OWExpeditionData data = OWExpeditionData.get(server);
        for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
            OWExpedition expedition = data.active(player.getUUID());
            if (expedition != null && expedition.inside()) tickInside(player, data, expedition);
            returnBag(player);
        }
    }

    private static void tickInside(ServerPlayer player, OWExpeditionData data, OWExpedition expedition) {
        if (!player.isAlive()) return;
        if (!expedition.isIn(player.level())) {
            data.setActive(player.getUUID(), expedition.left(Optional.empty()));
            OWExpeditionCrew.sendHome(player.server, expedition);
            sync(player);
            return;
        }
        List<OWExpeditionCrew.Member> crew = OWExpeditionCrew.follow(player.serverLevel(), expedition.crew());
        if (crew != expedition.crew()) {
            expedition = expedition.withCrew(crew);
            data.setActive(player.getUUID(), expedition);
        }
        if (expedition.quest() == OWStoryQuest.BURIED_TEMPLE || expedition.chapter() != OWStoryChapter.TRAIL || expedition.site().isEmpty()) return;
        BlockPos site = expedition.site().get();
        double dx = player.getX() - site.getX() - 0.5;
        double dz = player.getZ() - site.getZ() - 0.5;
        if (dx * dx + dz * dz > SITE_REACHED * SITE_REACHED) return;
        if (!expedition.quest().submerged()) {
            data.setActive(player.getUUID(), expedition.withCheckpoint(site.offset(2, 0, 0)));
        }
        advance(player);
    }

    private static void tickJob(ServerPlayer player, Job job) {
        MinecraftServer server = player.server;
        if (server.getTickCount() % 20 == 0) OWExpeditionCrew.keepLoaded(server, job.crew);
        OWExpeditionData data = OWExpeditionData.get(server);
        OWExpedition expedition = data.active(player.getUUID());
        if (expedition == null || expedition.inside() || !canDepart(player)) {
            dropJob(player.getUUID());
            sync(player);
            return;
        }
        if (expedition.world().isPresent() && !OWExpeditionWorlds.exists(server, expedition.world().get())) {
            expedition = expedition.restarted();
            data.setActive(player.getUUID(), expedition);
        }
        if (expedition.world().isEmpty() && !player.level().dimension().equals(Level.OVERWORLD)) {
            fail(player, Component.translatable("owquests.message.overworld_only"));
            return;
        }
        if (expedition.site().isEmpty()) {
            tickSearch(player, job, data, expedition);
        } else if (expedition.world().isEmpty()) {
            tickCopy(player, job, data, expedition);
        } else {
            tickArrival(player, job, data, expedition);
        }
    }

    private static void tickSearch(ServerPlayer player, Job job, OWExpeditionData data, OWExpedition expedition) {
        if (job.search == null) {
            OWExpeditionSearch search = new OWExpeditionSearch(player.server.overworld(), expedition.quest(), player.blockPosition());
            job.search = CompletableFuture.supplyAsync(search::run);
        }
        if (!job.search.isDone()) return;
        Optional<BlockPos> site = job.search.exceptionally(exception -> {
            LOGGER.error("Unable to find a site for a story quest", exception);
            return Optional.empty();
        }).join();
        if (site.isPresent()) {
            data.setActive(player.getUUID(), expedition.located(site.get()));
            return;
        }
        data.setActive(player.getUUID(), null);
        fail(player, Component.translatable("owquests.message.no_site", expedition.quest().title()));
    }

    private static void tickCopy(ServerPlayer player, Job job, OWExpeditionData data, OWExpedition expedition) {
        if (job.copy == null) {
            if (OWExpeditionCopy.isBusy()) return;
            try {
                job.copy = OWExpeditionCopy.begin(player.server);
            } catch (OWExpeditionCopy.NoSpaceException exception) {
                fail(player, Component.translatable("owquests.message.no_space"));
            } catch (IOException exception) {
                LOGGER.error("Unable to copy the world for a story quest", exception);
                fail(player, Component.translatable("owquests.message.copy_failed"));
            }
            return;
        }
        OWExpeditionCopy.State state = job.copy.poll();
        if (state == OWExpeditionCopy.State.RUNNING) return;
        String world = job.copy.id();
        job.copy = null;
        if (state == OWExpeditionCopy.State.DONE) data.setActive(player.getUUID(), expedition.restarted().copiedTo(world));
        else fail(player, Component.translatable("owquests.message.copy_failed"));
    }

    private static void tickArrival(ServerPlayer player, Job job, OWExpeditionData data, OWExpedition expedition) {
        ServerLevel level = OWExpeditionWorlds.open(player.server, expedition.world().orElseThrow());
        Vec3 wanted = expedition.pausedAt().map(OWExpedition.ReturnPoint::position)
                .orElseGet(() -> firstPosition(player, expedition));
        BlockPos arrival = BlockPos.containing(wanted);
        BlockPos site = expedition.site().orElseThrow();
        boolean needsSite = !expedition.built() || expedition.quest().submerged() && !job.crew.isEmpty();
        if (job.loadTicks % 20 == 0) {
            keepLoaded(level, arrival);
            if (needsSite) keepLoaded(level, site);
        }
        if (++job.loadTicks > LOAD_TIMEOUT) {
            fail(player, Component.translatable("owquests.message.timeout"));
            return;
        }
        if (!isLoaded(level, arrival) || needsSite && !isLoaded(level, site)) return;
        JOBS.remove(player.getUUID());
        OWExpedition ready = expedition.built() ? expedition : expedition.builtAt(OWExpeditionSite.build(level, expedition.quest(), site));
        enter(player, level, data, ready, standingPosition(player, level, wanted), job.crew);
    }

    private static Vec3 firstPosition(ServerPlayer player, OWExpedition expedition) {
        if (player.level().dimension().equals(Level.OVERWORLD)) return player.position();
        return expedition.checkpoint().map(Vec3::atBottomCenterOf)
                .orElseGet(() -> Vec3.atBottomCenterOf(player.server.overworld().getSharedSpawnPos()));
    }

    private static Vec3 standingPosition(ServerPlayer player, ServerLevel level, Vec3 wanted) {
        level.getChunk(BlockPos.containing(wanted));
        AABB box = player.getDimensions(player.getPose()).makeBoundingBox(wanted);
        boolean free = !collides(player, level, box);
        boolean held = player.getAbilities().flying || level.containsAnyLiquid(box) || collides(player, level, box.move(0.0, -GROUND_PROBE, 0.0));
        return free && held ? wanted : settle(level, wanted);
    }

    private static boolean collides(ServerPlayer player, ServerLevel level, AABB box) {
        return level.getBlockCollisions(player, box.deflate(1.0E-5)).iterator().hasNext();
    }

    private static void enter(ServerPlayer player, ServerLevel level, OWExpeditionData data, OWExpedition expedition, Vec3 position, List<UUID> crew) {
        BlockPos arrival = BlockPos.containing(position);
        BlockPos site = expedition.site().orElseThrow();
        float yRot = expedition.pausedAt().map(OWExpedition.ReturnPoint::yRot).orElse(player.getYRot());
        float xRot = expedition.pausedAt().map(OWExpedition.ReturnPoint::xRot).orElse(player.getXRot());
        OWExpedition.ReturnPoint point = new OWExpedition.ReturnPoint(player.level().dimension(), player.position(), player.getYRot(), player.getXRot());
        OWExpedition entered = expedition.entered(point);
        if (entered.checkpoint().isEmpty()) entered = entered.withCheckpoint(arrival);
        data.setActive(player.getUUID(), entered);
        List<OWExpeditionCrew.Member> members = OWExpeditionCrew.bring(player, level, expedition.quest(), arrival, site, crew);
        members.addAll(entered.fallen());
        if (!members.isEmpty()) data.setActive(player.getUUID(), entered.withCrew(members));
        transfer(player, level, position, yRot, xRot);
        if (player.level() == level) OWExpeditionBags.enter(player, OWDimensions.expeditionId(level.dimension()));
        announceChapter(player, expedition.quest(), expedition.chapter());
        sync(player);
    }

    private static Optional<OWExpedition.ReturnPoint> pause(ServerPlayer player, OWExpedition expedition) {
        if (!expedition.isIn(player.level())) return Optional.empty();
        return Optional.of(new OWExpedition.ReturnPoint(player.level().dimension(), player.position(), player.getYRot(), player.getXRot()));
    }

    private static void fail(ServerPlayer player, Component message) {
        dropJob(player.getUUID());
        notify(player, message, ChatFormatting.RED);
        sync(player);
    }

    static void sendHome(ServerPlayer player, @Nullable OWExpedition expedition) {
        MinecraftServer server = player.server;
        if (expedition != null) OWExpeditionCrew.sendHome(server, expedition);
        Optional<OWExpedition.ReturnPoint> returnPoint = expedition != null ? expedition.returnPoint() : Optional.empty();
        ServerLevel origin = player.serverLevel();
        ServerLevel destination = returnPoint.map(point -> server.getLevel(point.dimension())).orElse(null);
        Vec3 position;
        float yRot = player.getYRot();
        float xRot = player.getXRot();
        if (destination != null && !isExpedition(destination)) {
            position = returnPoint.get().position();
            yRot = returnPoint.get().yRot();
            xRot = returnPoint.get().xRot();
        } else {
            DimensionTransition respawn = player.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING);
            destination = isExpedition(respawn.newLevel()) ? server.overworld() : respawn.newLevel();
            position = isExpedition(respawn.newLevel()) ? Vec3.atBottomCenterOf(destination.getSharedSpawnPos()) : respawn.pos();
        }
        position = settle(destination, position);
        List<Entity> companions = new ArrayList<>();
        if (isExpedition(origin)) {
            OWExpeditionData data = OWExpeditionData.get(server);
            for (Entity entity : origin.getAllEntities()) {
                if (!data.isCrew(entity.getUUID()) && !OWExpeditionDoubles.isDouble(entity) && entity instanceof OwnableEntity owned && player.getUUID().equals(owned.getOwnerUUID()) && entity.isAlive()) {
                    companions.add(entity);
                }
            }
        }
        transfer(player, destination, position, yRot, xRot);
        if (!isExpedition(player.level())) OWExpeditionBags.leave(player);
        for (Entity companion : companions) {
            OWExpeditionBags.empty(companion);
            transfer(companion, destination, position, companion.getYRot(), companion.getXRot());
        }
        if (!companions.isEmpty()) OWTribeManager.refreshEntitiesOfPlayer(server, player.getUUID());
    }

    private static void returnBag(ServerPlayer player) {
        if (!player.isAlive() || isExpedition(player.level()) || !OWExpeditionBags.isWearingQuestBag(player)) return;
        player.closeContainer();
        OWExpeditionBags.leave(player);
    }

    public static void rescue(ServerPlayer player) {
        returnBag(player);
        if (!isExpedition(player.level()) || bypasses(player)) return;
        OWExpedition expedition = OWExpeditionData.get(player.server).active(player.getUUID());
        if (expedition != null && expedition.inside() && expedition.isIn(player.level())) return;
        sendHome(player, expedition);
    }

    static @Nullable Entity transfer(Entity entity, ServerLevel destination, Vec3 position, float yRot, float xRot) {
        entity.stopRiding();
        entity.ejectPassengers();
        if (entity instanceof ServerPlayer player) {
            player.closeContainer();
            if (player.isSleeping()) player.stopSleepInBed(true, true);
        }
        entity.resetFallDistance();
        TRANSFERS.add(entity.getUUID());
        try {
            return entity.changeDimension(new DimensionTransition(destination, position, Vec3.ZERO, yRot, xRot, DimensionTransition.DO_NOTHING));
        } finally {
            TRANSFERS.remove(entity.getUUID());
        }
    }

    public static Vec3 respawnPosition(ServerLevel level, BlockPos checkpoint) {
        return settle(level, Vec3.atBottomCenterOf(checkpoint));
    }

    static Vec3 settle(ServerLevel level, Vec3 wanted) {
        BlockPos.MutableBlockPos cursor = BlockPos.containing(wanted).mutable();
        level.getChunk(cursor);
        int min = level.getMinBuildHeight() + 1;
        int max = level.getMaxBuildHeight() - 2;
        cursor.setY(Mth.clamp(cursor.getY(), min, max));
        if (!isFree(level, cursor)) {
            while (cursor.getY() < max && !isFree(level, cursor)) cursor.move(0, 1, 0);
            return new Vec3(wanted.x, cursor.getY(), wanted.z);
        }
        int start = cursor.getY();
        while (cursor.getY() > min && isFree(level, cursor) && !isSupport(level, cursor.below())) cursor.move(0, -1, 0);
        if (cursor.getY() <= min && !isSupport(level, cursor.below())) {
            return new Vec3(wanted.x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, cursor.getX(), cursor.getZ()), wanted.z);
        }
        return cursor.getY() == start ? new Vec3(wanted.x, Mth.clamp(wanted.y, min, max), wanted.z) : new Vec3(wanted.x, cursor.getY(), wanted.z);
    }

    private static boolean isFree(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty();
    }

    private static boolean isSupport(ServerLevel level, BlockPos pos) {
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() || !level.getFluidState(pos).isEmpty();
    }

    private static boolean canDepart(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator() && !isExpedition(player.level())
                && !player.level().dimension().equals(OWDimensions.ARENA);
    }

    public static boolean bypasses(ServerPlayer player) {
        return player.isSpectator() || player.isCreative() && player.hasPermissions(2);
    }

    static void keepLoaded(ServerLevel level, BlockPos pos) {
        ChunkPos chunk = new ChunkPos(pos);
        level.getChunkSource().addRegionTicket(TICKET, chunk, TICKET_RADIUS, chunk);
    }

    private static boolean isLoaded(ServerLevel level, BlockPos pos) {
        ChunkPos center = new ChunkPos(pos);
        for (int dx = -LOADED_RADIUS; dx <= LOADED_RADIUS; dx++) {
            for (int dz = -LOADED_RADIUS; dz <= LOADED_RADIUS; dz++) {
                if (level.getChunkSource().getChunkNow(center.x + dx, center.z + dz) == null) return false;
            }
        }
        return true;
    }

    private static void announceChapter(ServerPlayer player, OWStoryQuest quest, OWStoryChapter chapter) {
        title(player, quest.title(), Component.translatable("owquests.title.chapter", chapter.ordinal() + 1, chapter.label()));
        player.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    private static void title(ServerPlayer player, Component title, Component subtitle) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(15, 60, 25));
        player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
        player.connection.send(new ClientboundSetTitleTextPacket(title));
    }

    private static void notify(ServerPlayer player, Component message, ChatFormatting color) {
        player.sendSystemMessage(message.copy().withStyle(color));
    }

    public static void sync(ServerPlayer player) {
        OWExpeditionData.Progress progress = OWExpeditionData.get(player.server).progress(player.getUUID());
        OWExpedition active = progress.active().orElse(null);
        OWNetworkHandler.sendToClient(new SyncStoryQuestsPacket(progress.completed(), progress.unlocked(),
                Optional.ofNullable(active).map(expedition -> new SyncStoryQuestsPacket.Active(expedition.quest(), expedition.chapter(),
                        expedition.inside(), JOBS.containsKey(player.getUUID()), expedition.inside() ? expedition.site() : Optional.empty(),
                        OWTempleRuns.objective(player), OWTempleRuns.target(player)))), player);
    }

    public static void forget(UUID player) {
        dropJob(player);
    }

    private static void dropJob(UUID player) {
        Job job = JOBS.remove(player);
        if (job != null && job.copy != null) job.copy.cancel();
    }

    public static void cancelJobs() {
        for (UUID player : List.copyOf(JOBS.keySet())) dropJob(player);
    }

    public static boolean isPreparing(MinecraftServer server, String world) {
        OWExpeditionData data = OWExpeditionData.get(server);
        for (UUID player : JOBS.keySet()) {
            OWExpedition expedition = data.active(player);
            if (expedition != null && expedition.world().filter(world::equals).isPresent()) return true;
        }
        return false;
    }

    public static void clear() {
        cancelJobs();
        TRANSFERS.clear();
        OWExpeditionCrew.clear();
    }
}
