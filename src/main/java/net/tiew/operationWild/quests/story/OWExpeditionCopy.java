package net.tiew.operationWild.quests.story;

import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.tiew.operationWild.core.OWPlacedBlocks;
import net.tiew.operationWild.mixin.MinecraftServerAccessor;
import net.tiew.operationWild.worldgen.dimension.OWDimensions;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class OWExpeditionCopy {

    public enum State { RUNNING, DONE, FAILED }

    public static final class NoSpaceException extends IOException {
    }

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Pattern REGION_NAME = Pattern.compile("r\\.(-?\\d+)\\.(-?\\d+)\\.mca");
    private static final String REGION = "region";
    private static final String ENTITIES = "entities";
    private static final String POI = "poi";
    private static final String DATA = "data";
    private static final String RAW_ENTITIES = "entities_raw";
    private static final long SPARE_BYTES = 1L << 30;
    private static final int SECTOR = 4096;

    private static @Nullable OWExpeditionCopy running;

    private final ServerLevel overworld;
    private final String id;
    private final Path source;
    private final Path target;
    private final RegionStorageInfo info;
    private final OWExpeditionDoubles doubles;
    private final boolean wasNoSave;
    private final CompletableFuture<Void> work;
    private volatile boolean cancelled;
    private boolean released;

    private OWExpeditionCopy(MinecraftServer server, String id, Path source, Path target, LevelStorageSource.LevelStorageAccess storage) throws IOException {
        this.overworld = server.overworld();
        this.id = id;
        this.source = source;
        this.target = target;
        this.info = new RegionStorageInfo(storage.getLevelId(), OWDimensions.expedition(id), ENTITIES);
        this.doubles = new OWExpeditionDoubles(id, knownPlayers(server));
        this.wasNoSave = overworld.noSave;
        overworld.save(null, true, false);
        overworld.noSave = true;
        try {
            copyFolder(ENTITIES, RAW_ENTITIES);
            copyFolder(POI, POI);
            copyPlacedBlocks();
        } catch (IOException | RuntimeException exception) {
            overworld.noSave = wasNoSave;
            throw exception;
        }
        this.work = CompletableFuture.runAsync(this::run, Util.ioPool());
    }

    public static boolean isBusy() {
        return running != null;
    }

    public static OWExpeditionCopy begin(MinecraftServer server) throws IOException {
        LevelStorageSource.LevelStorageAccess storage = ((MinecraftServerAccessor) server).ow$getStorage();
        String id = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        Path source = storage.getDimensionPath(Level.OVERWORLD);
        Path target = storage.getDimensionPath(OWDimensions.expedition(id));
        long needed = SPARE_BYTES + size(source.resolve(REGION)) + 2L * size(source.resolve(ENTITIES)) + size(source.resolve(POI));
        if (Files.getFileStore(source).getUsableSpace() < needed) throw new NoSpaceException();
        try {
            Files.createDirectories(target);
            running = new OWExpeditionCopy(server, id, source, target, storage);
            return running;
        } catch (IOException | RuntimeException exception) {
            OWExpeditionWorlds.deleteLater(target);
            throw exception;
        }
    }

    public String id() {
        return id;
    }

    public State poll() {
        if (!work.isDone()) return State.RUNNING;
        release();
        try {
            work.join();
            return State.DONE;
        } catch (CompletionException exception) {
            LOGGER.error("Unable to copy the world for a story quest", exception.getCause());
            OWExpeditionWorlds.deleteLater(target);
            return State.FAILED;
        }
    }

    public void cancel() {
        cancelled = true;
        work.handle((result, error) -> null).join();
        release();
        OWExpeditionWorlds.deleteLater(target);
    }

    private void release() {
        if (released) return;
        released = true;
        overworld.noSave = wasNoSave;
        if (running == this) running = null;
    }

    private void run() {
        try {
            convertEntities();
            copyFolder(REGION, REGION);
            if (cancelled) throw new IOException("Copy cancelled");
        } catch (IOException exception) {
            throw new CompletionException(exception);
        }
    }

    private void copyFolder(String from, String to) throws IOException {
        Path folder = Files.createDirectories(target.resolve(to));
        for (Path file : files(source.resolve(from))) {
            if (cancelled) return;
            Path copy = folder.resolve(file.getFileName().toString());
            Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING);
            if (REGION_NAME.matcher(file.getFileName().toString()).matches()) padToSector(copy);
        }
    }

    private void copyPlacedBlocks() throws IOException {
        String name = OWPlacedBlocks.DATA_NAME + ".dat";
        Path file = source.resolve(DATA).resolve(name);
        if (!Files.exists(file)) return;
        Files.copy(file, Files.createDirectories(target.resolve(DATA)).resolve(name), StandardCopyOption.REPLACE_EXISTING);
    }

    private void convertEntities() throws IOException {
        Path raw = target.resolve(RAW_ENTITIES);
        Path folder = Files.createDirectories(target.resolve(ENTITIES));
        for (Path file : files(raw)) {
            if (cancelled) return;
            Matcher name = REGION_NAME.matcher(file.getFileName().toString());
            if (!name.matches() || Files.size(file) == 0L) continue;
            ChunkPos first = ChunkPos.minFromRegion(Integer.parseInt(name.group(1)), Integer.parseInt(name.group(2)));
            try (RegionFile from = new RegionFile(info, file, raw, false);
                 RegionFile to = new RegionFile(info, folder.resolve(file.getFileName().toString()), folder, false)) {
                for (int i = 0; i < 1024; i++) {
                    ChunkPos chunk = new ChunkPos(first.x + (i & 31), first.z + (i >> 5));
                    if (from.hasChunk(chunk)) convertChunk(from, to, chunk);
                }
            }
        }
        OWExpeditionWorlds.delete(raw);
    }

    private void convertChunk(RegionFile from, RegionFile to, ChunkPos chunk) throws IOException {
        CompoundTag tag;
        try (DataInputStream input = from.getChunkDataInputStream(chunk)) {
            if (input == null) return;
            tag = NbtIo.read(input);
        } catch (IOException | RuntimeException exception) {
            LOGGER.warn("Skipping unreadable entities of chunk {}", chunk, exception);
            return;
        }
        doubles.convert(tag);
        try (DataOutputStream output = to.getChunkDataOutputStream(chunk)) {
            NbtIo.write(tag, output);
        }
    }

    private static void padToSector(Path file) throws IOException {
        long size = Files.size(file);
        int missing = (int) ((SECTOR - size % SECTOR) % SECTOR);
        if (missing == 0) return;
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.WRITE)) {
            channel.write(ByteBuffer.allocate(missing), size);
        }
    }

    private static Set<UUID> knownPlayers(MinecraftServer server) throws IOException {
        Set<UUID> players = new HashSet<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) players.add(player.getUUID());
        for (Path file : files(server.getWorldPath(LevelResource.PLAYER_DATA_DIR))) {
            String name = file.getFileName().toString();
            if (name.length() < 36) continue;
            try {
                players.add(UUID.fromString(name.substring(0, 36)));
            } catch (IllegalArgumentException ignored) {
                LOGGER.debug("Not a player file: {}", name);
            }
        }
        return players;
    }

    private static long size(Path folder) throws IOException {
        long total = 0L;
        for (Path file : files(folder)) total += Files.size(file);
        return total;
    }

    private static List<Path> files(Path folder) throws IOException {
        if (!Files.isDirectory(folder)) return List.of();
        try (Stream<Path> stream = Files.list(folder)) {
            return stream.filter(Files::isRegularFile).toList();
        }
    }
}
