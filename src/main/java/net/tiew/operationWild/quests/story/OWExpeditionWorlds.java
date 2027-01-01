package net.tiew.operationWild.quests.story;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.border.BorderChangeListener;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.mixin.MinecraftServerAccessor;
import net.tiew.operationWild.worldgen.dimension.OWDimensions;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class OWExpeditionWorlds {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int CHECK_INTERVAL = 10;
    private static final int CLOSE_TIMEOUT = 400;
    private static final long CLOSE_BUDGET_NANOS = 10_000_000L;

    private static final Map<String, Opened> OPENED = new HashMap<>();

    private static final class Opened {
        private final ServerLevel level;
        private final BorderChangeListener border;
        private int closingTicks;

        private Opened(ServerLevel level, BorderChangeListener border) {
            this.level = level;
            this.border = border;
        }
    }

    private static final ChunkProgressListener SILENT = new ChunkProgressListener() {
        @Override
        public void updateSpawnPos(ChunkPos center) {
        }

        @Override
        public void onStatusChange(ChunkPos pos, @Nullable ChunkStatus status) {
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }
    };

    private OWExpeditionWorlds() {
    }

    public static @Nullable ServerLevel get(MinecraftServer server, String id) {
        return server.getLevel(OWDimensions.expedition(id));
    }

    public static boolean exists(MinecraftServer server, String id) {
        return Files.isDirectory(folder(server, id).resolve("region"));
    }

    public static ServerLevel open(MinecraftServer server, String id) {
        Opened opened = OPENED.get(id);
        if (opened != null) {
            opened.closingTicks = 0;
            return opened.level;
        }
        MinecraftServerAccessor access = (MinecraftServerAccessor) server;
        ServerLevel overworld = server.overworld();
        ResourceKey<Level> key = OWDimensions.expedition(id);
        LevelStem stem = server.registryAccess().registryOrThrow(Registries.LEVEL_STEM).getOrThrow(LevelStem.OVERWORLD);
        OWExpeditionClock.Data data = new OWExpeditionClock.Data(server.getWorldData(), server.getWorldData().overworldData());
        ServerLevel level = new ServerLevel(server, access.ow$getExecutor(), access.ow$getStorage(), data, key, stem, SILENT,
                server.getWorldData().isDebugWorld(), BiomeManager.obfuscateSeed(server.getWorldData().worldGenOptions().seed()),
                ImmutableList.of(new PhantomSpawner(), new PatrolSpawner(), new CatSpawner()), false, overworld.getRandomSequences());
        data.bind(level);
        level.getWorldBorder().applySettings(overworld.getWorldBorder().createSettings());
        BorderChangeListener border = new BorderChangeListener.DelegateBorderChangeListener(level.getWorldBorder());
        overworld.getWorldBorder().addListener(border);
        server.forgeGetWorldMap().put(key, level);
        server.markWorldsDirty();
        OPENED.put(id, new Opened(level, border));
        NeoForge.EVENT_BUS.post(new LevelEvent.Load(level));
        return level;
    }

    public static void tick(MinecraftServer server) {
        if (OPENED.isEmpty()) return;
        boolean check = server.getTickCount() % CHECK_INTERVAL == 0;
        OWExpeditionData data = OWExpeditionData.get(server);
        for (String id : List.copyOf(OPENED.keySet())) {
            Opened opened = OPENED.get(id);
            if (!check && opened.closingTicks == 0) continue;
            if (opened.level.getLevelData() instanceof OWExpeditionClock.Data clock) clock.refresh();
            boolean owned = data.ownsWorld(id);
            if (!owned && !data.hasStrays(id)) {
                for (ServerPlayer player : List.copyOf(opened.level.players())) OWExpeditionManager.sendHome(player, null);
            }
            if (data.needsWorld(id) || OWExpeditionManager.isPreparing(server, id) || !opened.level.players().isEmpty()) {
                opened.closingTicks = 0;
                continue;
            }
            opened.closingTicks++;
            if (drain(opened.level) || opened.closingTicks > CLOSE_TIMEOUT) {
                close(server, id, opened);
                if (!owned) deleteLater(folder(server, id));
            }
        }
    }

    private static boolean drain(ServerLevel level) {
        long deadline = System.nanoTime() + CLOSE_BUDGET_NANOS;
        level.getChunkSource().removeTicketsOnClosing();
        level.getChunkSource().tick(() -> System.nanoTime() < deadline, false);
        while (System.nanoTime() < deadline && level.getChunkSource().pollTask()) {
            Thread.onSpinWait();
        }
        return !level.getChunkSource().chunkMap.hasWork();
    }

    private static void close(MinecraftServer server, String id, Opened opened) {
        OPENED.remove(id);
        server.overworld().getWorldBorder().removeListener(opened.border);
        try {
            opened.level.save(null, true, false);
            NeoForge.EVENT_BUS.post(new LevelEvent.Unload(opened.level));
            opened.level.close();
        } catch (IOException exception) {
            LOGGER.error("Unable to close story quest world {}", id, exception);
        } finally {
            server.forgeGetWorldMap().remove(opened.level.dimension());
            server.markWorldsDirty();
        }
    }

    public static void onServerStarting(MinecraftServer server) {
        OWExpeditionData data = OWExpeditionData.get(server);
        Path parent = folder(server, "").getParent();
        String prefix = OWDimensions.expedition("").location().getPath();
        for (Path folder : folders(parent)) {
            String name = folder.getFileName().toString();
            if (!name.startsWith(prefix)) continue;
            String id = name.substring(prefix.length());
            if (data.needsWorld(id)) open(server, id);
            else if (!data.ownsWorld(id)) deleteLater(folder);
        }
    }

    public static void clear() {
        OPENED.clear();
    }

    static void deleteLater(Path folder) {
        Util.ioPool().execute(() -> {
            try {
                delete(folder);
            } catch (IOException exception) {
                LOGGER.warn("Story quest folder {} will be deleted at the next start", folder, exception);
            }
        });
    }

    static void delete(Path folder) throws IOException {
        if (!Files.exists(folder)) return;
        List<Path> paths;
        try (Stream<Path> stream = Files.walk(folder)) {
            paths = stream.sorted(Comparator.reverseOrder()).toList();
        }
        for (Path path : paths) Files.deleteIfExists(path);
    }

    private static Path folder(MinecraftServer server, String id) {
        LevelStorageSource.LevelStorageAccess storage = ((MinecraftServerAccessor) server).ow$getStorage();
        return storage.getDimensionPath(OWDimensions.expedition(id));
    }

    private static List<Path> folders(Path parent) {
        if (!Files.isDirectory(parent)) return List.of();
        try (Stream<Path> stream = Files.list(parent)) {
            return stream.filter(Files::isDirectory).toList();
        } catch (IOException exception) {
            LOGGER.warn("Unable to list the story quest worlds of {}", OperationWild.MOD_ID, exception);
            return List.of();
        }
    }
}
