package net.tiew.operationWild.quests.story;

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
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.core.OWCurrency;
import net.tiew.operationWild.core.OWTamingXp;
import net.tiew.operationWild.manuscript.OWManuscriptLedger;
import net.tiew.operationWild.manuscript.OWManuscriptNotice;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.SyncExpeditionCrewPacket;
import net.tiew.operationWild.networking.packets.to_client.SyncStoryQuestsPacket;
import net.tiew.operationWild.team.OWTribeManager;
import net.tiew.operationWild.worldgen.dimension.OWDimensions;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class OWExpeditionManager {

    private static final TicketType<ChunkPos> TICKET =
            TicketType.create("ow_expedition", Comparator.comparingLong(ChunkPos::toLong), 200);
    private static final int TICKET_RADIUS = 3;
    private static final int LOADED_RADIUS = 2;
    private static final int LOAD_TIMEOUT = 2400;
    private static final long SEARCH_BUDGET_NANOS = 8_000_000L;
    private static final double SITE_REACHED = 20.0;

    private static final Map<UUID, Job> JOBS = new HashMap<>();
    private static final Set<UUID> TRANSFERS = new HashSet<>();

    private static final class Job {
        private @Nullable OWExpeditionSearch search;
        private int loadTicks;
        private final List<UUID> crew;

        private Job(List<UUID> crew) {
            this.crew = crew;
        }
    }

    private OWExpeditionManager() {
    }

    public static @Nullable ServerLevel level(MinecraftServer server) {
        return server.getLevel(OWDimensions.EXPEDITION);
    }

    public static boolean isExpedition(Level level) {
        return level.dimension().equals(OWDimensions.EXPEDITION);
    }

    public static boolean isTransferring(Entity entity) {
        return TRANSFERS.contains(entity.getUUID());
    }

    public static void depart(ServerPlayer player, OWStoryQuest quest, List<UUID> wanted) {
        if (OWExpeditionCrew.tribeOf(player) == null) {
            notify(player, Component.translatable("owquests.message.need_tribe"), ChatFormatting.RED);
            sync(player);
            return;
        }
        List<UUID> crew = OWExpeditionCrew.validate(player, quest, wanted);
        OWExpedition expedition = OWExpeditionData.get(player.server).active(player.getUUID());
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
        if (level(server) == null || !canDepart(player) || progress.active().isPresent() || !progress.isAccessible(quest)) {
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
        if (expedition != null && !expedition.inside() && canDepart(player) && level(player.server) != null) {
            JOBS.putIfAbsent(player.getUUID(), new Job(crew));
        }
        sync(player);
    }

    public static void backToCheckpoint(ServerPlayer player) {
        OWExpedition expedition = OWExpeditionData.get(player.server).active(player.getUUID());
        if (expedition == null || !expedition.inside() || !isExpedition(player.level()) || !player.isAlive()) return;
        expedition.checkpoint().ifPresent(checkpoint ->
                transfer(player, player.serverLevel(), Vec3.atBottomCenterOf(checkpoint), player.getYRot(), player.getXRot()));
    }

    public static void leave(ServerPlayer player) {
        OWExpeditionData data = OWExpeditionData.get(player.server);
        OWExpedition expedition = data.active(player.getUUID());
        if (expedition == null || !player.isAlive()) return;
        JOBS.remove(player.getUUID());
        if (expedition.inside()) {
            data.setActive(player.getUUID(), expedition.left());
            sendHome(player, expedition);
        }
        sync(player);
    }

    public static void abandon(ServerPlayer player) {
        OWExpeditionData data = OWExpeditionData.get(player.server);
        OWExpedition expedition = data.active(player.getUUID());
        if (expedition == null || !player.isAlive()) return;
        JOBS.remove(player.getUUID());
        data.setActive(player.getUUID(), null);
        if (expedition.inside()) sendHome(player, expedition);
        notify(player, Component.translatable("owquests.message.abandoned", expedition.quest().title()), ChatFormatting.GRAY);
        sync(player);
    }

    public static boolean advance(ServerPlayer player) {
        OWExpeditionData data = OWExpeditionData.get(player.server);
        OWExpedition expedition = data.active(player.getUUID());
        if (expedition == null || !expedition.inside()) return false;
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
            OWStoryQuest next = OWStoryQuest.byIndex(quest.ordinal() + 1);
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
        JOBS.remove(player.getUUID());
        data.setProgress(player.getUUID(), OWExpeditionData.Progress.EMPTY);
        if (expedition != null && expedition.inside()) sendHome(player, expedition);
        sync(player);
    }

    public static void tick(MinecraftServer server) {
        if (!JOBS.isEmpty()) {
            for (UUID id : List.copyOf(JOBS.keySet())) {
                ServerPlayer player = server.getPlayerList().getPlayer(id);
                Job job = JOBS.get(id);
                if (player == null || !player.isAlive()) {
                    JOBS.remove(id);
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
        }
    }

    private static void tickInside(ServerPlayer player, OWExpeditionData data, OWExpedition expedition) {
        if (!player.isAlive()) return;
        if (!isExpedition(player.level())) {
            data.setActive(player.getUUID(), expedition.left());
            OWExpeditionCrew.sendHome(player.server, expedition.crew());
            sync(player);
            return;
        }
        List<OWExpeditionCrew.Member> crew = OWExpeditionCrew.follow(player.serverLevel(), expedition.crew());
        if (crew != expedition.crew()) {
            expedition = expedition.withCrew(crew);
            data.setActive(player.getUUID(), expedition);
        }
        if (expedition.chapter() != OWStoryChapter.TRAIL || expedition.site().isEmpty()) return;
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
        ServerLevel level = level(server);
        if (server.getTickCount() % 20 == 0) OWExpeditionCrew.keepLoaded(server, job.crew);
        OWExpeditionData data = OWExpeditionData.get(server);
        OWExpedition expedition = data.active(player.getUUID());
        if (level == null || expedition == null || expedition.inside() || !canDepart(player)) {
            JOBS.remove(player.getUUID());
            sync(player);
            return;
        }
        if (expedition.site().isEmpty() || expedition.checkpoint().isEmpty()) {
            if (job.search == null) {
                job.search = new OWExpeditionSearch(level, expedition.quest(), mirroredPosition(player, level), data.sites());
            }
            switch (job.search.step(SEARCH_BUDGET_NANOS)) {
                case FOUND -> {
                    data.addSite(job.search.site());
                    data.setActive(player.getUUID(), expedition.located(job.search.site(), job.search.arrival()));
                }
                case FAILED -> {
                    JOBS.remove(player.getUUID());
                    data.setActive(player.getUUID(), null);
                    notify(player, Component.translatable("owquests.message.no_site", expedition.quest().title()), ChatFormatting.RED);
                    sync(player);
                }
                default -> {
                }
            }
            return;
        }
        BlockPos site = expedition.site().get();
        BlockPos checkpoint = expedition.checkpoint().get();
        boolean needsSite = !expedition.built() || expedition.quest().submerged() && !job.crew.isEmpty();
        if (job.loadTicks % 20 == 0) {
            keepLoaded(level, checkpoint);
            if (needsSite) keepLoaded(level, site);
        }
        if (++job.loadTicks > LOAD_TIMEOUT) {
            JOBS.remove(player.getUUID());
            notify(player, Component.translatable("owquests.message.timeout"), ChatFormatting.RED);
            sync(player);
            return;
        }
        if (!isLoaded(level, checkpoint) || needsSite && !isLoaded(level, site)) return;
        JOBS.remove(player.getUUID());
        if (!expedition.built()) {
            BlockPos arrival = OWExpeditionSite.findGround(level, checkpoint, 24);
            expedition = expedition.builtAt(OWExpeditionSite.build(level, expedition.quest(), site));
            expedition = expedition.withCheckpoint(arrival != null ? arrival : BlockPos.containing(settle(level, Vec3.atBottomCenterOf(checkpoint))));
        }
        enter(player, level, data, expedition, job.crew);
    }

    private static void enter(ServerPlayer player, ServerLevel level, OWExpeditionData data, OWExpedition expedition, List<UUID> crew) {
        BlockPos checkpoint = expedition.checkpoint().orElseThrow();
        BlockPos site = expedition.site().orElseThrow();
        OWExpedition.ReturnPoint point = new OWExpedition.ReturnPoint(player.level().dimension(), player.position(), player.getYRot(), player.getXRot());
        OWExpedition entered = expedition.entered(point);
        data.setActive(player.getUUID(), entered);
        float yaw = (float) (Mth.atan2(site.getZ() - checkpoint.getZ(), site.getX() - checkpoint.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        List<OWExpeditionCrew.Member> members = OWExpeditionCrew.bring(player, level, expedition.quest(), checkpoint, site, crew);
        if (!members.isEmpty()) data.setActive(player.getUUID(), entered.withCrew(members));
        transfer(player, level, Vec3.atBottomCenterOf(checkpoint), yaw, 0.0F);
        announceChapter(player, expedition.quest(), expedition.chapter());
        sync(player);
    }

    private static void sendHome(ServerPlayer player, @Nullable OWExpedition expedition) {
        MinecraftServer server = player.server;
        if (expedition != null) OWExpeditionCrew.sendHome(server, expedition.crew());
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
                if (!data.isCrew(entity.getUUID()) && entity instanceof OwnableEntity owned && player.getUUID().equals(owned.getOwnerUUID()) && entity.isAlive()) {
                    companions.add(entity);
                }
            }
        }
        transfer(player, destination, position, yRot, xRot);
        for (Entity companion : companions) transfer(companion, destination, position, companion.getYRot(), companion.getXRot());
        if (!companions.isEmpty()) OWTribeManager.refreshEntitiesOfPlayer(server, player.getUUID());
    }

    public static void rescue(ServerPlayer player) {
        if (!isExpedition(player.level()) || bypasses(player)) return;
        OWExpedition expedition = OWExpeditionData.get(player.server).active(player.getUUID());
        if (expedition != null && expedition.inside()) return;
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

    private static BlockPos mirroredPosition(ServerPlayer player, ServerLevel level) {
        double scale = DimensionType.getTeleportationScale(player.level().dimensionType(), level.dimensionType());
        return level.getWorldBorder().clampToBounds(player.getX() * scale, player.getY(), player.getZ() * scale);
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
                        expedition.inside(), JOBS.containsKey(player.getUUID()), expedition.inside() ? expedition.site() : Optional.empty()))), player);
    }

    public static void forget(UUID player) {
        JOBS.remove(player);
    }

    public static void clear() {
        JOBS.clear();
        TRANSFERS.clear();
        OWExpeditionCrew.clear();
    }
}
