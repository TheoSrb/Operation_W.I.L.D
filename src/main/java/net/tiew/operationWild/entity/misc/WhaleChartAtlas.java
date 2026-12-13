package net.tiew.operationWild.entity.misc;

import com.mojang.logging.LogUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.QuartPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

public final class WhaleChartAtlas extends SavedData {

    public static final int TILE = 64;
    public static final int TILE_CELLS = TILE * TILE;
    private static final int VERSION = 2;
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

    private final Map<Long, byte[]> tiles = new ConcurrentHashMap<>();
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
        return this.tiles.get(key);
    }

    public void request(ServerLevel level, long key, double priority) {
        if (this.tiles.containsKey(key)) return;
        Double previous = this.queued.get(key);
        if (previous != null && previous <= priority) return;
        this.queued.put(key, priority);
        QUEUE.add(new Job(priority, SEQUENCE.incrementAndGet(), key, new WeakReference<>(level), this));
    }

    public void flush() {
        if (this.changed) {
            this.changed = false;
            this.setDirty();
        }
    }

    private static void work() {
        while (true) {
            try {
                Job job = QUEUE.take();
                ServerLevel level = job.level().get();
                if (level == null || job.atlas().tiles.containsKey(job.key())) continue;
                if (!level.getServer().isRunning()) {
                    job.atlas().queued.remove(job.key());
                    continue;
                }
                byte[] tile = compute(level, tileX(job.key()), tileZ(job.key()));
                job.atlas().tiles.put(job.key(), tile);
                job.atlas().queued.remove(job.key());
                job.atlas().changed = true;
            } catch (InterruptedException interrupted) {
                return;
            } catch (Throwable error) {
                LOGGER.warn("Whale chart tile failed", error);
            }
        }
    }

    private static byte[] compute(ServerLevel level, int tileX, int tileZ) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState random = level.getChunkSource().randomState();
        BiomeSource biomes = generator.getBiomeSource();
        Climate.Sampler sampler = random.sampler();
        int seaLevel = level.getSeaLevel();
        int quartY = QuartPos.fromBlock(seaLevel);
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
        byte[] tile = new byte[TILE_CELLS];
        for (int b = 0; b < TILE; b++) {
            for (int a = 0; a < TILE; a++) {
                int index = (b + 1) * span + a + 1;
                byte guess = guesses[index];
                boolean water = false;
                boolean land = false;
                for (int db = -1; db <= 1; db++) {
                    for (int da = -1; da <= 1; da++) {
                        if (WhaleVoyageChart.isWater(guesses[index + db * span + da])) water = true;
                        else land = true;
                    }
                }
                byte type = guess;
                if (doubtful[index] || (water && land)) {
                    int x = (tileX * TILE + a) * WhaleVoyageChart.CELL + half;
                    int z = (tileZ * TILE + b) * WhaleVoyageChart.CELL + half;
                    int floor = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
                    type = WhaleVoyageChart.fromDepth(seaLevel - floor, guess);
                }
                tile[b * TILE + a] = type;
            }
        }
        return tile;
    }

    public static WhaleChartAtlas load(CompoundTag tag, HolderLookup.Provider provider) {
        WhaleChartAtlas atlas = new WhaleChartAtlas();
        if (tag.getInt("Version") != VERSION) return atlas;
        ListTag list = tag.getList("Tiles", Tag.TAG_COMPOUND);
        for (int k = 0; k < list.size(); k++) {
            CompoundTag entry = list.getCompound(k);
            byte[] cells = entry.getByteArray("Cells");
            if (cells.length == TILE_CELLS) atlas.tiles.put(entry.getLong("Key"), cells);
        }
        return atlas;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putInt("Version", VERSION);
        ListTag list = new ListTag();
        for (Map.Entry<Long, byte[]> entry : this.tiles.entrySet()) {
            CompoundTag item = new CompoundTag();
            item.putLong("Key", entry.getKey());
            item.putByteArray("Cells", entry.getValue());
            list.add(item);
        }
        tag.put("Tiles", list);
        return tag;
    }
}
