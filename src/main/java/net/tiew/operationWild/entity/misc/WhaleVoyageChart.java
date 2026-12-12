package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class WhaleVoyageChart {

    public static final byte PLAINS = 0;
    public static final byte FOREST = 1;
    public static final byte JUNGLE = 2;
    public static final byte SAND = 3;
    public static final byte MOUNTAIN = 4;
    public static final byte SNOW = 5;
    public static final byte SHALLOW = 6;
    public static final byte OCEAN = 7;
    public static final byte DEEP = 8;
    public static final byte FROZEN = 9;
    public static final byte ICE = 10;
    public static final byte SHOAL = 11;
    public static final int TERRAIN_COUNT = 12;

    public static final int CELL = 16;
    public static final int RANGE = 1000;
    public static final int HALF = (RANGE + CELL - 1) / CELL;
    public static final int SIZE = HALF * 2 + 1;
    public static final int MIN_DEPTH = 4;
    public static final int WHALE_DEPTH = 2;
    public static final int DEEP_DEPTH = 16;
    public static final double MIN_TRIP = 48.0;

    private static final float COAST_PENALTY = 0.75f;
    private static final float FROZEN_COST = 2.5f;
    private static final float SHALLOW_COST = 2.5f;
    private static final int SAMPLES = 4;
    private static final int OPEN_SAMPLES = 10;
    private static final int TYPE_MASK = 0x0F;
    private static final int BLOCK_X = 0x10;
    private static final int BLOCK_Z = 0x20;
    private static final int NARROW = 0x40;
    private static final float NARROW_COST = 4f;
    private static final float DIAGONAL = 1.41421356f;

    public enum Failure { NONE, OUT_OF_RANGE, LAND, NO_ROUTE, TOO_CLOSE }

    public record Point(double x, double z) {}

    public record Plan(List<Point> points, Failure failure, double length) {
        public boolean ok() { return failure == Failure.NONE; }
    }

    private static final Map<ServerLevel, Map<Long, Byte>> PREDICTED = Collections.synchronizedMap(new WeakHashMap<>());
    private static final int PREDICTED_LIMIT = 400_000;

    public final int originX;
    public final int originZ;
    public final byte[] cells;
    private int[] pending = new int[0];

    public WhaleVoyageChart(int originX, int originZ, byte[] cells) {
        this.originX = originX;
        this.originZ = originZ;
        this.cells = cells.length == SIZE * SIZE ? cells : Arrays.copyOf(cells, SIZE * SIZE);
    }

    public static boolean isNavigable(byte type) {
        return type == SHALLOW || type == OCEAN || type == DEEP || type == FROZEN;
    }

    public static boolean isWater(byte type) {
        return type == SHALLOW || type == OCEAN || type == DEEP || type == FROZEN || type == ICE || type == SHOAL;
    }

    public static WhaleVoyageChart sample(ServerLevel level, double centerX, double centerZ) {
        int centerChunkX = BlockPos.containing(centerX, 0, centerZ).getX() >> 4;
        int centerChunkZ = BlockPos.containing(centerX, 0, centerZ).getZ() >> 4;
        int originX = (centerChunkX - HALF) * CELL;
        int originZ = (centerChunkZ - HALF) * CELL;
        byte[] cells = new byte[SIZE * SIZE];
        boolean[] guessed = new boolean[SIZE * SIZE];
        Map<Long, Byte> predicted = predictions(level);
        int seaLevel = level.getSeaLevel();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int j = 0; j < SIZE; j++) {
            for (int i = 0; i < SIZE; i++) {
                int cellX = originX + i * CELL;
                int cellZ = originZ + j * CELL;
                int x = cellX + CELL / 2;
                int z = cellZ + CELL / 2;
                LevelChunk chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
                if (chunk != null) {
                    cells[j * SIZE + i] = sampleLoaded(chunk, pos, cellX, cellZ, seaLevel);
                    continue;
                }
                Byte known = predicted.get(chunkKey(x >> 4, z >> 4));
                if (known != null) {
                    cells[j * SIZE + i] = known;
                    continue;
                }
                cells[j * SIZE + i] = classifyBiome(
                        level.getUncachedNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(seaLevel), QuartPos.fromBlock(z)), true);
                guessed[j * SIZE + i] = true;
            }
        }
        WhaleVoyageChart chart = new WhaleVoyageChart(originX, originZ, cells);
        List<Integer> doubtful = new ArrayList<>();
        for (int j = 0; j < SIZE; j++) {
            for (int i = 0; i < SIZE; i++) {
                if (guessed[j * SIZE + i] && chart.nearWater(i, j)) doubtful.add(j * SIZE + i);
            }
        }
        chart.pending = doubtful.stream().mapToInt(Integer::intValue).toArray();
        return chart;
    }

    private boolean nearWater(int i, int j) {
        for (int dj = -1; dj <= 1; dj++) {
            for (int di = -1; di <= 1; di++) {
                byte type = type(i + di, j + dj);
                if (isWater(type) || type == SAND) return true;
            }
        }
        return false;
    }

    public boolean isSounding() {
        return this.pending.length > 0;
    }

    public int[] takePending() {
        int[] taken = this.pending;
        this.pending = new int[0];
        return taken;
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }

    private static Map<Long, Byte> predictions(ServerLevel level) {
        return PREDICTED.computeIfAbsent(level, key -> new ConcurrentHashMap<>());
    }

    public static byte[] predict(ServerLevel level, int originX, int originZ, int[] indices, byte[] guesses) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        RandomState random = level.getChunkSource().randomState();
        int seaLevel = level.getSeaLevel();
        Map<Long, Byte> predicted = predictions(level);
        if (predicted.size() > PREDICTED_LIMIT) predicted.clear();
        byte[] result = new byte[indices.length];
        for (int k = 0; k < indices.length; k++) {
            int index = indices[k];
            int x = originX + (index % SIZE) * CELL + CELL / 2;
            int z = originZ + (index / SIZE) * CELL + CELL / 2;
            int floor = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
            byte type = fromDepth(seaLevel - floor, guesses[k]);
            result[k] = type;
            predicted.put(chunkKey(x >> 4, z >> 4), type);
        }
        return result;
    }

    private static byte fromDepth(int depth, byte guess) {
        if (depth >= MIN_DEPTH) {
            if (guess == FROZEN || guess == ICE) return FROZEN;
            return depth >= DEEP_DEPTH ? DEEP : OCEAN;
        }
        if (depth >= WHALE_DEPTH) return SHALLOW;
        if (depth >= 1) return SHOAL;
        return isWater(guess) ? SAND : guess;
    }

    public byte[] guessesFor(int[] indices) {
        byte[] guesses = new byte[indices.length];
        for (int k = 0; k < indices.length; k++) guesses[k] = (byte) (this.cells[indices[k]] & TYPE_MASK);
        return guesses;
    }

    public void applyPredictions(int[] indices, byte[] types) {
        for (int k = 0; k < indices.length; k++) this.cells[indices[k]] = types[k];
    }

    private static byte sampleLoaded(LevelChunk chunk, BlockPos.MutableBlockPos pos, int cellX, int cellZ, int seaLevel) {
        int step = CELL / SAMPLES;
        int bestDepth = -1;
        int iced = 0;
        int land = 0;
        int open = 0;
        boolean[] swim = new boolean[SAMPLES * SAMPLES];
        for (int a = 0; a < SAMPLES; a++) {
            for (int b = 0; b < SAMPLES; b++) {
                int depth = waterDepth(chunk, pos, cellX + step / 2 + a * step, cellZ + step / 2 + b * step);
                if (depth == ICED) iced++;
                else if (depth < 0) land++;
                else bestDepth = Math.max(bestDepth, depth);
                if (depth >= WHALE_DEPTH) {
                    swim[b * SAMPLES + a] = true;
                    open++;
                }
            }
        }
        int flags = 0;
        if (open < OPEN_SAMPLES) {
            boolean[] rows = new boolean[SAMPLES];
            boolean[] columns = new boolean[SAMPLES];
            for (int k = 0; k < SAMPLES; k++) {
                boolean row = true;
                boolean column = true;
                for (int m = 0; m < SAMPLES; m++) {
                    row &= swim[k * SAMPLES + m];
                    column &= swim[m * SAMPLES + k];
                }
                rows[k] = row;
                columns[k] = column;
            }
            boolean rowAcross = false;
            boolean columnAcross = false;
            boolean wide = false;
            for (int k = 0; k < SAMPLES; k++) {
                rowAcross |= rows[k];
                columnAcross |= columns[k];
                if (k > 0) wide |= (rows[k] && rows[k - 1]) || (columns[k] && columns[k - 1]);
            }
            if (!rowAcross) flags |= BLOCK_X;
            if (!columnAcross) flags |= BLOCK_Z;
            if ((rowAcross || columnAcross) && !wide) flags |= NARROW;
        }
        int x = cellX + CELL / 2;
        int z = cellZ + CELL / 2;
        int top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        Holder<Biome> biome = chunk.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(Math.max(top, seaLevel)), QuartPos.fromBlock(z));
        if (bestDepth >= MIN_DEPTH) {
            if (biome.is(Biomes.FROZEN_OCEAN) || biome.is(Biomes.DEEP_FROZEN_OCEAN)) return (byte) (FROZEN | flags);
            return (byte) ((bestDepth >= DEEP_DEPTH ? DEEP : OCEAN) | flags);
        }
        if (bestDepth >= WHALE_DEPTH) return (byte) (SHALLOW | flags);
        if (iced > 0 && iced >= land) return ICE;
        if (bestDepth >= 0 && land < SAMPLES * SAMPLES / 2) return SHOAL;
        return classifyBiome(biome, false);
    }

    private static final int ICED = -2;

    private static int waterDepth(LevelChunk chunk, BlockPos.MutableBlockPos pos, int x, int z) {
        int top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        pos.set(x, top, z);
        BlockState surface = chunk.getBlockState(pos);
        if (surface.is(Blocks.ICE) || surface.is(Blocks.PACKED_ICE) || surface.is(Blocks.BLUE_ICE)) {
            pos.set(x, top - 1, z);
            return chunk.getFluidState(pos).is(FluidTags.WATER) ? ICED : -1;
        }
        if (!chunk.getFluidState(pos).is(FluidTags.WATER)) return -1;
        return top - chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
    }

    private static byte classifyBiome(Holder<Biome> biome, boolean waterFromBiome) {
        if (waterFromBiome) {
            if (biome.is(Biomes.FROZEN_OCEAN) || biome.is(Biomes.DEEP_FROZEN_OCEAN)) return FROZEN;
            if (biome.is(BiomeTags.IS_DEEP_OCEAN)) return DEEP;
            if (biome.is(BiomeTags.IS_OCEAN)) return OCEAN;
            if (biome.is(BiomeTags.IS_RIVER)) return SHALLOW;
        }
        if (biome.is(BiomeTags.IS_BEACH) || biome.is(BiomeTags.IS_BADLANDS) || biome.is(Biomes.DESERT)) return SAND;
        if (biome.value().getBaseTemperature() < 0.15f) return SNOW;
        if (biome.is(BiomeTags.IS_MOUNTAIN)) return MOUNTAIN;
        if (biome.is(BiomeTags.IS_JUNGLE) || biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) return JUNGLE;
        if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA)) return FOREST;
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER)) return SAND;
        return PLAINS;
    }

    public int cellOf(double world, boolean xAxis) {
        return (int) Math.floor((world - (xAxis ? originX : originZ)) / CELL);
    }

    public boolean inside(int i, int j) {
        return i >= 0 && j >= 0 && i < SIZE && j < SIZE;
    }

    public byte type(int i, int j) {
        return inside(i, j) ? (byte) (cells[j * SIZE + i] & TYPE_MASK) : PLAINS;
    }

    public byte typeAt(double x, double z) {
        return type(cellOf(x, true), cellOf(z, false));
    }

    public boolean navigable(int i, int j) {
        return isNavigable(type(i, j));
    }

    private boolean blockedX(int i, int j) {
        return inside(i, j) && (cells[j * SIZE + i] & BLOCK_X) != 0;
    }

    private boolean blockedZ(int i, int j) {
        return inside(i, j) && (cells[j * SIZE + i] & BLOCK_Z) != 0;
    }

    public int crossingAxis(double x, double z) {
        int i = cellOf(x, true);
        int j = cellOf(z, false);
        if (!inside(i, j) || open(i, j)) return 0;
        if (!blockedX(i, j) && blockedZ(i, j)) return 1;
        if (blockedX(i, j) && !blockedZ(i, j)) return 2;
        return 0;
    }

    public int cellMinX(double x) {
        return originX + cellOf(x, true) * CELL;
    }

    public int cellMinZ(double z) {
        return originZ + cellOf(z, false) * CELL;
    }

    private boolean narrow(int i, int j) {
        return inside(i, j) && (cells[j * SIZE + i] & NARROW) != 0;
    }

    private boolean open(int i, int j) {
        return inside(i, j) && (cells[j * SIZE + i] & (BLOCK_X | BLOCK_Z)) == 0;
    }

    private boolean crossable(int ci, int cj, int ni, int nj, int di, int dj, int start, int goal) {
        boolean fromStart = cj * SIZE + ci == start;
        boolean toGoal = nj * SIZE + ni == goal;
        if (di != 0 && ((!toGoal && blockedX(ni, nj)) || (!fromStart && blockedX(ci, cj)))) return false;
        if (dj != 0 && ((!toGoal && blockedZ(ni, nj)) || (!fromStart && blockedZ(ci, cj)))) return false;
        return true;
    }

    public void block(double x, double z) {
        int i = cellOf(x, true);
        int j = cellOf(z, false);
        if (inside(i, j)) cells[j * SIZE + i] = SHOAL;
    }

    public double centerX(int i) {
        return originX + i * CELL + CELL / 2.0;
    }

    public double centerZ(int j) {
        return originZ + j * CELL + CELL / 2.0;
    }

    public boolean withinRange(double fromX, double fromZ, double x, double z) {
        return Math.abs(x - fromX) <= RANGE + CELL && Math.abs(z - fromZ) <= RANGE + CELL && inside(cellOf(x, true), cellOf(z, false));
    }

    public Plan planOn(Level level, double fromX, double fromZ, double toX, double toZ) {
        BlockPos column = BlockPos.containing(toX, 0, toZ);
        LevelChunk chunk = level.getChunkSource().getChunkNow(column.getX() >> 4, column.getZ() >> 4);
        if (chunk != null && !chunk.isEmpty()) {
            BlockPos surface = new BlockPos(column.getX(), chunk.getHeight(Heightmap.Types.WORLD_SURFACE, column.getX() & 15, column.getZ() & 15), column.getZ());
            if (!chunk.getFluidState(surface).is(FluidTags.WATER) && !chunk.getFluidState(surface.below()).is(FluidTags.WATER)) return new Plan(List.of(), Failure.LAND, 0);
        }
        return plan(fromX, fromZ, toX, toZ);
    }

    public Plan plan(double fromX, double fromZ, double toX, double toZ) {
        int si = cellOf(fromX, true);
        int sj = cellOf(fromZ, false);
        int ti = cellOf(toX, true);
        int tj = cellOf(toZ, false);
        if (!inside(si, sj) || !inside(ti, tj)) return new Plan(List.of(), Failure.OUT_OF_RANGE, 0);
        if (!navigable(ti, tj)) return new Plan(List.of(), Failure.LAND, 0);
        double direct = Math.hypot(toX - fromX, toZ - fromZ);
        if (direct < MIN_TRIP) return new Plan(List.of(), Failure.TOO_CLOSE, 0);

        int total = SIZE * SIZE;
        float[] cost = new float[total];
        int[] parent = new int[total];
        boolean[] closed = new boolean[total];
        Arrays.fill(cost, Float.MAX_VALUE);
        Arrays.fill(parent, -1);
        int start = sj * SIZE + si;
        int goal = tj * SIZE + ti;
        cost[start] = 0f;
        PriorityQueue<float[]> open = new PriorityQueue<>((a, b) -> Float.compare(a[0], b[0]));
        open.add(new float[]{heuristic(si, sj, ti, tj), start});
        while (!open.isEmpty()) {
            int current = (int) open.poll()[1];
            if (closed[current]) continue;
            if (current == goal) break;
            closed[current] = true;
            int ci = current % SIZE;
            int cj = current / SIZE;
            for (int dj = -1; dj <= 1; dj++) {
                for (int di = -1; di <= 1; di++) {
                    if (di == 0 && dj == 0) continue;
                    int ni = ci + di;
                    int nj = cj + dj;
                    if (!inside(ni, nj) || !navigable(ni, nj) || !crossable(ci, cj, ni, nj, di, dj, start, goal)) continue;
                    if (di != 0 && dj != 0 && (!passable(ci + di, cj, start) || !passable(ci, cj + dj, start))) continue;
                    int next = nj * SIZE + ni;
                    if (closed[next]) continue;
                    byte nextType = type(ni, nj);
                    float step = (di != 0 && dj != 0 ? DIAGONAL : 1f)
                            * (nextType == FROZEN ? FROZEN_COST : nextType == SHALLOW ? SHALLOW_COST : 1f);
                    if (nearCoast(ni, nj)) step += COAST_PENALTY;
                    if (narrow(ni, nj)) step += NARROW_COST;
                    float candidate = cost[current] + step;
                    if (candidate < cost[next]) {
                        cost[next] = candidate;
                        parent[next] = current;
                        open.add(new float[]{candidate + heuristic(ni, nj, ti, tj), next});
                    }
                }
            }
        }
        if (parent[goal] == -1 && goal != start) return new Plan(List.of(), Failure.NO_ROUTE, 0);

        List<Integer> chain = new ArrayList<>();
        for (int node = goal; node != -1; node = parent[node]) chain.add(node);
        java.util.Collections.reverse(chain);

        List<Point> points = new ArrayList<>();
        int anchor = 0;
        while (anchor < chain.size() - 1) {
            int furthest = anchor + 1;
            for (int k = chain.size() - 1; k > anchor + 1; k--) {
                if (lineClear(chain.get(anchor), chain.get(k), start)) {
                    furthest = k;
                    break;
                }
            }
            int node = chain.get(furthest);
            if (furthest == chain.size() - 1) points.add(new Point(toX, toZ));
            else points.add(new Point(centerX(node % SIZE), centerZ(node / SIZE)));
            anchor = furthest;
        }
        if (points.isEmpty()) points.add(new Point(toX, toZ));

        double length = 0;
        double px = fromX;
        double pz = fromZ;
        for (Point point : points) {
            length += Math.hypot(point.x() - px, point.z() - pz);
            px = point.x();
            pz = point.z();
        }
        return new Plan(points, Failure.NONE, length);
    }

    private boolean passable(int i, int j, int start) {
        return navigable(i, j) || j * SIZE + i == start;
    }

    private boolean nearCoast(int i, int j) {
        return !navigable(i + 1, j) || !navigable(i - 1, j) || !navigable(i, j + 1) || !navigable(i, j - 1);
    }

    private boolean lineClear(int from, int to, int start) {
        double ax = from % SIZE + 0.5;
        double az = from / SIZE + 0.5;
        double bx = to % SIZE + 0.5;
        double bz = to / SIZE + 0.5;
        double length = Math.hypot(bx - ax, bz - az);
        int steps = Math.max(1, (int) Math.ceil(length * 4));
        for (int s = 0; s <= steps; s++) {
            double t = (double) s / steps;
            double x = ax + (bx - ax) * t;
            double z = az + (bz - az) * t;
            for (int k = 0; k < 4; k++) {
                int ci = (int) Math.floor(x + ((k & 1) == 0 ? -0.3 : 0.3));
                int cj = (int) Math.floor(z + ((k & 2) == 0 ? -0.3 : 0.3));
                int cell = cj * SIZE + ci;
                if (!passable(ci, cj, start) || (cell != from && cell != to && cell != start && (!open(ci, cj) || narrow(ci, cj)))) return false;
            }
        }
        return true;
    }

    private static float heuristic(int i, int j, int ti, int tj) {
        int dx = Math.abs(i - ti);
        int dz = Math.abs(j - tj);
        return Math.max(dx, dz) + (DIAGONAL - 1f) * Math.min(dx, dz);
    }
}
