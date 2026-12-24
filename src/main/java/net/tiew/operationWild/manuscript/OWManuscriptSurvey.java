package net.tiew.operationWild.manuscript;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import org.slf4j.Logger;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class OWManuscriptSurvey {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SECTOR = 4096;
    private static final int CHUNKS = 1024;
    private static final int CHUNK_HEADER = 5;
    private static final int EXTERNAL = 128;
    private static final byte[] INHABITED = "InhabitedTime".getBytes(StandardCharsets.UTF_8);

    private final MinecraftServer server;

    private OWManuscriptSurvey(MinecraftServer server) {
        this.server = server;
    }

    @FunctionalInterface
    private interface ChunkReader {
        void read(InputStream chunk) throws IOException;
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (OWManuscriptLedger.get(event.getServer()).isSurveyed()) return;
        Thread thread = new Thread(new OWManuscriptSurvey(event.getServer())::run, "OW manuscript survey");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    private void run() {
        try {
            for (ServerLevel level : server.getAllLevels()) surveyCreatures(level);
            server.execute(() -> OWManuscriptLedger.get(server).finishSurvey(server));
            surveyBiomes();
        } catch (IOException | RuntimeException exception) {
            LOGGER.warn("Manuscript survey interrupted", exception);
        }
    }

    private Path folder(ServerLevel level, String name) {
        return DimensionType.getStorageFolder(level.dimension(), server.getWorldPath(LevelResource.ROOT)).resolve(name);
    }

    private void surveyCreatures(ServerLevel level) throws IOException {
        for (Path file : regions(folder(level, "entities"))) {
            List<CompoundTag> tamed = new ArrayList<>();
            readChunks(file, chunk -> collect(NbtIo.read(new DataInputStream(chunk)).getList("Entities", Tag.TAG_COMPOUND), tamed));
            if (!tamed.isEmpty()) server.execute(() -> tamed.forEach(tag -> record(level, tag)));
        }
    }

    private static void collect(ListTag entities, List<CompoundTag> tamed) {
        for (int i = 0; i < entities.size(); i++) {
            CompoundTag entity = entities.getCompound(i);
            if (entity.hasUUID("Owner") && entity.getString("id").startsWith(OperationWild.MOD_ID + ":")) tamed.add(entity);
            collect(entity.getList("Passengers", Tag.TAG_COMPOUND), tamed);
        }
    }

    private void record(ServerLevel level, CompoundTag tag) {
        if (EntityType.by(tag).filter(OWManuscriptSurvey::isTracked).isEmpty() || level.getEntity(tag.getUUID("UUID")) != null) return;
        if (EntityType.create(tag, level).orElse(null) instanceof OWEntity creature) OWManuscriptLedger.get(server).record(creature);
    }

    private static boolean isTracked(EntityType<?> type) {
        return OWManuscriptSpecies.of(type) != null || OWManuscriptVehicles.types().contains(type);
    }

    private void surveyBiomes() throws IOException {
        UUID explorer = onlyPlayer();
        if (explorer == null) return;
        Set<ResourceLocation> missing = new HashSet<>(OWManuscriptBiomes.surface());
        for (Path file : regions(folder(server.overworld(), "region"))) {
            if (missing.isEmpty()) return;
            Set<ResourceLocation> found = new HashSet<>();
            readChunks(file, chunk -> {
                byte[] data = chunk.readAllBytes();
                int inhabited = find(data, INHABITED);
                if (inhabited < 0 || ByteBuffer.wrap(data).getLong(inhabited + INHABITED.length) <= 0L) return;
                for (ResourceLocation biome : missing) {
                    if (!found.contains(biome) && find(data, biome.toString().getBytes(StandardCharsets.UTF_8)) >= 0) found.add(biome);
                }
            });
            if (found.isEmpty()) continue;
            missing.removeAll(found);
            server.execute(() -> OWManuscriptLedger.get(server).rememberBiomes(server, explorer, found));
        }
    }

    private UUID onlyPlayer() throws IOException {
        Path players = server.getWorldPath(LevelResource.PLAYER_DATA_DIR);
        if (!Files.isDirectory(players)) return null;
        try (Stream<Path> files = Files.list(players)) {
            List<String> names = files.map(file -> file.getFileName().toString()).filter(name -> name.endsWith(".dat")).toList();
            return names.size() == 1 ? UUID.fromString(names.getFirst().substring(0, names.getFirst().length() - 4)) : null;
        }
    }

    private static List<Path> regions(Path folder) throws IOException {
        if (!Files.isDirectory(folder)) return List.of();
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> file.toString().endsWith(".mca")).toList();
        }
    }

    private void readChunks(Path file, ChunkReader reader) throws IOException {
        byte[] region = Files.readAllBytes(file);
        ByteBuffer header = ByteBuffer.wrap(region);
        for (int i = 0; i < CHUNKS && (i + 1) * Integer.BYTES <= region.length; i++) {
            if (!server.isRunning()) return;
            int start = (header.getInt(i * Integer.BYTES) >>> 8) * SECTOR;
            if (start <= 0 || start + CHUNK_HEADER > region.length) continue;
            int length = header.getInt(start) - 1;
            int version = header.get(start + Integer.BYTES) & 255;
            RegionFileVersion compression = RegionFileVersion.fromId(version);
            if (length <= 0 || start + CHUNK_HEADER + length > region.length || (version & EXTERNAL) != 0 || compression == null) continue;
            try (InputStream chunk = compression.wrap(new ByteArrayInputStream(region, start + CHUNK_HEADER, length))) {
                reader.read(chunk);
            } catch (IOException | RuntimeException exception) {
                LOGGER.debug("Unreadable chunk {} in {}", i, file, exception);
            }
        }
    }

    private static int find(byte[] data, byte[] wanted) {
        int last = data.length - wanted.length;
        for (int i = 0; i <= last; i++) {
            if (data[i] != wanted[0]) continue;
            int matched = 1;
            while (matched < wanted.length && data[i + matched] == wanted[matched]) matched++;
            if (matched == wanted.length) return i;
        }
        return -1;
    }
}
