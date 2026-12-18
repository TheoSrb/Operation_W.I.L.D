package net.tiew.operationWild.entity.misc;

import com.mojang.logging.LogUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.QuartPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.visitors.CollectFields;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.storage.ChunkScanAccess;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

public final class WhaleChartAtlas extends SavedData {

    public static final int TILE = 64;
    public static final int TILE_CELLS = TILE * TILE;
    private static final int REGIONS = TILE / 32;
    private static final byte NONE = (byte) 0x80;
    private static final int FORMAT = 3;
    private static final long RECHECK_MS = 20_000L;
    private static final String NAME = "ow_whale_chart";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final PriorityBlockingQueue<Job> QUEUE = new PriorityBlockingQueue<>();
    private static final AtomicLong SEQUENCE = new AtomicLong();
    private static final int WORKERS = Math.max(1, Math.min(2, Runtime.getRuntime().availableProcessors() / 4));

    static {
        for (int k = 0; k < WORKERS; k++) {
            Thread worker = new Thread(WhaleChartAtlas::work, "OW Whale Chart " + k);
            worker.setDaemon(true);
            worker.setPriority(Thread.MIN_PRIORITY);
            worker.start();
        }
    }

    private record Guess(byte[] types, boolean[] doubtful) {}

    private static final class Tile {
        volatile byte[] predicted;
        volatile byte[] surveyed;
        volatile long[] stamps = new long[REGIONS * REGIONS];
        volatile byte[] merged;
        volatile int version;
        volatile long checkedAt;
    }

    private final Map<Long, Tile> tiles = new ConcurrentHashMap<>();
    private final Map<Long, Double> queued = new ConcurrentHashMap<>();
    private volatile boolean changed;

    private record Job(double priority, long sequence, long key, WeakReference<ServerLevel> level, WhaleChartAtlas atlas) implements Comparable<Job> {
        @Override
        public int compareTo(Job other) {
            int order = Double.compare(this.priority, other.priority);
            return order != 0 ? order : Long.compare(this.sequence, other.sequence);
        }
    }

    public static WhaleChartAtlas of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(WhaleChartAtlas::new, WhaleChartAtlas::load, null), NAME);
    }

    public static long key(int tileX, int tileZ) {
        return ((long) tileX << 32) | (tileZ & 0xFFFFFFFFL);
    }

    public static int tileX(long key) {
        return (int) (key >> 32);
    }

    public static int tileZ(long key) {
        return (int) key;
    }

    public byte[] get(long key) {
        Tile tile = this.tiles.get(key);
        return tile == null ? null : tile.merged;
    }

    public int version(long key) {
        Tile tile = this.tiles.get(key);
        return tile == null ? 0 : tile.version;
    }

    public void request(ServerLevel level, long key, double priority) {
        Tile tile = this.tiles.get(key);
        if (tile != null && tile.merged != null && System.currentTimeMillis() - tile.checkedAt < RECHECK_MS) return;
        double urgency = tile != null && tile.merged != null ? priority + 1000.0 : priority;
        Double previous = this.queued.get(key);
        if (previous != null && previous <= urgency) return;
        this.queued.put(key, urgency);
        QUEUE.add(new Job(urgency, SEQUENCE.incrementAndGet(), key, new WeakReference<>(level), this));
    }

    public void flush() {
        if (this.changed) {
            this.changed = false;
            this.setDirty();
        }
    }

    private static void work() {
        while (true) {
            Job job;
            try {
                job = QUEUE.take();
            } catch (InterruptedException interrupted) {
                return;
            }
            ServerLevel level = job.level().get();
            WhaleChartAtlas atlas = job.atlas();
            try {
                if (level == null || !level.getServer().isRunning()) continue;
                atlas.update(level, job.key());
            } catch (Throwable error) {
                LOGGER.warn("Whale chart tile failed", error);
            } finally {
                atlas.queued.remove(job.key());
            }
        }
    }

    private void update(ServerLevel level, long key) {
        Tile tile = this.tiles.computeIfAbsent(key, k -> new Tile());
        synchronized (tile) {
            refresh(level, key, tile);
        }
    }

    private void refresh(ServerLevel level, long key, Tile tile) {
        int tileX = tileX(key);
        int tileZ = tileZ(key);
        tile.checkedAt = System.currentTimeMillis();
        long[] stamps = regionStamps(level, tileX, tileZ);
        boolean resurvey = tile.surveyed == null || !Arrays.equals(stamps, tile.stamps);
        if (!resurvey && tile.predicted != null && tile.merged != null) return;
        byte[] surveyed;
        if (tile.predicted == null) {
            Guess guess = guesses(level, tileX, tileZ);
            byte[] inner = new byte[TILE_CELLS];
            for (int b = 0; b < TILE; b++) System.arraycopy(guess.types(), (b + 1) * (TILE + 2) + 1, inner, b * TILE, TILE);
            surveyed = survey(level, tileX, tileZ, stamps, null, null, inner);
            tile.predicted = sound(level, tileX, tileZ, guess, surveyed);
        } else {
            surveyed = resurvey ? survey(level, tileX, tileZ, stamps, tile.stamps, tile.surveyed, tile.predicted) : tile.surveyed;
        }
        byte[] merged = new byte[TILE_CELLS];
        for (int k = 0; k < TILE_CELLS; k++) merged[k] = surveyed[k] != NONE ? surveyed[k] : tile.predicted[k];
        tile.surveyed = surveyed;
        tile.stamps = stamps;
        if (tile.merged != null && Arrays.equals(tile.merged, merged)) return;
        tile.merged = merged;
        tile.version++;
        this.changed = true;
    }

    private static Path regionFolder(ServerLevel level) {
        return DimensionType.getStorageFolder(level.dimension(), level.getServer().getWorldPath(LevelResource.ROOT)).resolve("region");
    }

    private static long[] regionStamps(ServerLevel level, int tileX, int tileZ) {
        Path folder = regionFolder(level);
        long[] stamps = new long[REGIONS * REGIONS];
        for (int k = 0; k < stamps.length; k++) {
            Path file = folder.resolve("r." + (tileX * REGIONS + k % REGIONS) + "." + (tileZ * REGIONS + k / REGIONS) + ".mca");
            try {
                stamps[k] = Files.exists(file) ? Files.getLastModifiedTime(file).toMillis() ^ Files.size(file) : 0L;
            } catch (IOException e) {
                stamps[k] = 0L;
            }
        }
        return stamps;
    }

    private static byte[] survey(ServerLevel level, int tileX, int tileZ, long[] stamps, long[] previousStamps, byte[] previous, byte[] predicted) {
        byte[] surveyed = new byte[TILE_CELLS];
        Arrays.fill(surveyed, NONE);
        ChunkScanAccess scanner = level.getChunkSource().chunkMap.chunkScanner();
        int bits = Mth.ceillog2(level.getHeight() + 1);
        int[] depths = new int[WhaleVoyageChart.SAMPLES * WhaleVoyageChart.SAMPLES];
        for (int k = 0; k < stamps.length; k++) {
            if (stamps[k] == 0L) continue;
            if (previous != null && previousStamps[k] == stamps[k]) {
                int offset = (k / REGIONS) * 32 * TILE + (k % REGIONS) * 32;
                for (int row = 0; row < 32; row++) System.arraycopy(previous, offset + row * TILE, surveyed, offset + row * TILE, 32);
                continue;
            }
            int regionX = tileX * REGIONS + k % REGIONS;
            int regionZ = tileZ * REGIONS + k / REGIONS;
            for (int dz = 0; dz < 32; dz++) {
                for (int dx = 0; dx < 32; dx++) {
                    if (!level.getServer().isRunning()) return surveyed;
                    ChunkPos pos = new ChunkPos(regionX * 32 + dx, regionZ * 32 + dz);
                    CollectFields fields = new CollectFields(new FieldSelector(StringTag.TYPE, "Status"), new FieldSelector(CompoundTag.TYPE, "Heightmaps"));
                    try {
                        scanner.scanChunk(pos, fields).join();
                    } catch (Exception e) {
                        continue;
                    }
                    if (!(fields.getResult() instanceof CompoundTag tag) || !tag.getString("Status").endsWith("full")) continue;
                    int index = (pos.z - tileZ * TILE) * TILE + pos.x - tileX * TILE;
                    byte guess = (byte) (predicted[index] & 0x0F);
                    byte cell = surveyCell(tag.getCompound("Heightmaps"), bits, guess, depths);
                    if (cell != NONE) surveyed[index] = cell;
                }
            }
        }
        return surveyed;
    }

    private static byte surveyCell(CompoundTag heightmaps, int bits, byte guess, int[] depths) {
        long[] top = heightmaps.getLongArray("MOTION_BLOCKING");
        long[] floor = heightmaps.getLongArray("OCEAN_FLOOR");
        SimpleBitStorage topStorage;
        SimpleBitStorage floorStorage;
        try {
            topStorage = new SimpleBitStorage(bits, 256, top);
            floorStorage = new SimpleBitStorage(bits, 256, floor);
        } catch (RuntimeException e) {
            return NONE;
        }
        int samples = WhaleVoyageChart.SAMPLES;
        int step = WhaleVoyageChart.CELL / samples;
        for (int b = 0; b < samples; b++) {
            for (int a = 0; a < samples; a++) {
                int column = (step / 2 + a * step) + (step / 2 + b * step) * 16;
                int depth = topStorage.get(column) - floorStorage.get(column);
                depths[b * samples + a] = depth > 0 ? depth : -1;
            }
        }
        boolean frozen = guess == WhaleVoyageChart.FROZEN || guess == WhaleVoyageChart.ICE;
        byte land = WhaleVoyageChart.isWater(guess) || guess == WhaleVoyageChart.UNKNOWN ? WhaleVoyageChart.SAND : guess;
        return WhaleVoyageChart.classify(depths, frozen, land);
    }

    private static Guess guesses(ServerLevel level, int tileX, int tileZ) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState random = level.getChunkSource().randomState();
        BiomeSource biomes = generator.getBiomeSource();
        Climate.Sampler sampler = random.sampler();
        int quartY = QuartPos.fromBlock(level.getSeaLevel());
        int span = TILE + 2;
        byte[] guesses = new byte[span * span];
        boolean[] doubtful = new boolean[span * span];
        int baseCellX = tileX * TILE - 1;
        int baseCellZ = tileZ * TILE - 1;
        int half = WhaleVoyageChart.CELL / 2;
        for (int b = 0; b < span; b++) {
            for (int a = 0; a < span; a++) {
                int x = (baseCellX + a) * WhaleVoyageChart.CELL + half;
                int z = (baseCellZ + b) * WhaleVoyageChart.CELL + half;
                var biome = biomes.getNoiseBiome(QuartPos.fromBlock(x), quartY, QuartPos.fromBlock(z), sampler);
                guesses[b * span + a] = WhaleVoyageChart.guessBiome(biome);
                doubtful[b * span + a] = WhaleVoyageChart.doubtfulBiome(biome);
            }
        }
        return new Guess(guesses, doubtful);
    }

    private static byte[] sound(ServerLevel level, int tileX, int tileZ, Guess guess, byte[] surveyed) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState random = level.getChunkSource().randomState();
        int seaLevel = level.getSeaLevel();
        int span = TILE + 2;
        int half = WhaleVoyageChart.CELL / 2;
        byte[] guesses = guess.types();
        boolean[] doubtful = guess.doubtful();
        byte[] tile = new byte[TILE_CELLS];
        for (int b = 0; b < TILE; b++) {
            for (int a = 0; a < TILE; a++) {
                int index = (b + 1) * span + a + 1;
                byte type = guesses[index];
                if (surveyed[b * TILE + a] == NONE) {
                    boolean water = false;
                    boolean land = false;
                    for (int db = -1; db <= 1; db++) {
                        for (int da = -1; da <= 1; da++) {
                            if (WhaleVoyageChart.isWater(guesses[index + db * span + da])) water = true;
                            else land = true;
                        }
                    }
                    if (doubtful[index] || (water && land)) {
                        int x = (tileX * TILE + a) * WhaleVoyageChart.CELL + half;
                        int z = (tileZ * TILE + b) * WhaleVoyageChart.CELL + half;
                        int floor = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
                        type = WhaleVoyageChart.fromDepth(seaLevel - floor, guesses[index]);
                    }
                }
                tile[b * TILE + a] = type;
            }
        }
        return tile;
    }

    public static WhaleChartAtlas load(CompoundTag tag, HolderLookup.Provider provider) {
        WhaleChartAtlas atlas = new WhaleChartAtlas();
        if (tag.getInt("Format") != FORMAT) return atlas;
        ListTag list = tag.getList("Tiles", Tag.TAG_COMPOUND);
        for (int k = 0; k < list.size(); k++) {
            CompoundTag entry = list.getCompound(k);
            byte[] predicted = entry.getByteArray("Predicted");
            byte[] surveyed = entry.getByteArray("Surveyed");
            long[] stamps = entry.getLongArray("Stamps");
            if (predicted.length != TILE_CELLS) continue;
            Tile tile = new Tile();
            tile.predicted = predicted;
            if (surveyed.length == TILE_CELLS && stamps.length == REGIONS * REGIONS) {
                tile.surveyed = surveyed;
                tile.stamps = stamps;
            }
            byte[] merged = new byte[TILE_CELLS];
            for (int c = 0; c < TILE_CELLS; c++) merged[c] = tile.surveyed != null && tile.surveyed[c] != NONE ? tile.surveyed[c] : predicted[c];
            tile.merged = merged;
            tile.version = 1;
            atlas.tiles.put(entry.getLong("Key"), tile);
        }
        return atlas;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putInt("Format", FORMAT);
        ListTag list = new ListTag();
        for (Map.Entry<Long, Tile> entry : this.tiles.entrySet()) {
            Tile tile = entry.getValue();
            if (tile.predicted == null) continue;
            CompoundTag item = new CompoundTag();
            item.putLong("Key", entry.getKey());
            item.putByteArray("Predicted", tile.predicted);
            if (tile.surveyed != null) {
                item.putByteArray("Surveyed", tile.surveyed);
                item.putLongArray("Stamps", tile.stamps);
            }
            list.add(item);
        }
        tag.put("Tiles", list);
        return tag;
    }
}
