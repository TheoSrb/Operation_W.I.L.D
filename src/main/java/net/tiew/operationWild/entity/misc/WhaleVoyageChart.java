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
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
    public static final byte UNKNOWN = 12;

    public static final int CELL = 16;
    public static final int RANGE = 3000;
    public static final int HALF = (RANGE + CELL - 1) / CELL;
    public static final int SIZE = HALF * 2 + 1;
    public static final int MIN_DEPTH = 4;
    public static final int WHALE_DEPTH = 2;
    public static final int DEEP_DEPTH = 16;
    public static final double MIN_TRIP = 48.0;

    private static final float COAST_PENALTY = 0.75f;
    private static final float FROZEN_COST = 2.5f;
    private static final float SHALLOW_COST = 2.5f;
    public static final int SAMPLES = 4;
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

    private static final ThreadLocal<Search> SEARCH = ThreadLocal.withInitial(Search::new);

    public final int originX;
    public final int originZ;
    public final byte[] cells;
    public int revision;
    private long[] tileKeys = new long[0];
    private int[] tileVersions = new int[0];
    private int[] liveIndex = new int[0];
    private byte[] liveValue = new byte[0];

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
        int centerChunkX = Mth.floor(centerX) >> 4;
        int centerChunkZ = Mth.floor(centerZ) >> 4;
        int originCellX = centerChunkX - HALF;
        int originCellZ = centerChunkZ - HALF;
        byte[] cells = new byte[SIZE * SIZE];
        Arrays.fill(cells, UNKNOWN);
        WhaleVoyageChart chart = new WhaleVoyageChart(originCellX * CELL, originCellZ * CELL, cells);
        WhaleChartAtlas atlas = WhaleChartAtlas.of(level);
        int tile = WhaleChartAtlas.TILE;
        int minTileX = Math.floorDiv(originCellX, tile);
        int minTileZ = Math.floorDiv(originCellZ, tile);
        int maxTileX = Math.floorDiv(originCellX + SIZE - 1, tile);
        int maxTileZ = Math.floorDiv(originCellZ + SIZE - 1, tile);
        double focusX = (double) centerChunkX / tile;
        double focusZ = (double) centerChunkZ / tile;
        int count = (maxTileX - minTileX + 1) * (maxTileZ - minTileZ + 1);
        chart.tileKeys = new long[count];
        chart.tileVersions = new int[count];
        int slot = 0;
        for (int tz = minTileZ; tz <= maxTileZ; tz++) {
            for (int tx = minTileX; tx <= maxTileX; tx++) {
                long key = WhaleChartAtlas.key(tx, tz);
                int version = atlas.version(key);
                byte[] known = atlas.get(key);
                chart.tileKeys[slot] = key;
                chart.tileVersions[slot++] = known == null ? 0 : version;
                if (known != null) chart.copyTile(tx, tz, known);
                atlas.request(level, key, Math.hypot(tx + 0.5 - focusX, tz + 0.5 - focusZ));
            }
        }
        int radius = Math.min(HALF, level.getServer().getPlayerList().getViewDistance() + 1);
        int seaLevel = level.getSeaLevel();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        List<Integer> liveIndex = new ArrayList<>();
        List<Byte> liveValue = new ArrayList<>();
        java.util.Set<Long> visited = new java.util.HashSet<>();
        List<int[]> centers = new ArrayList<>();
        centers.add(new int[]{centerChunkX, centerChunkZ});
        for (net.minecraft.server.level.ServerPlayer player : level.players()) {
            centers.add(new int[]{player.getBlockX() >> 4, player.getBlockZ() >> 4});
        }
        for (int[] center : centers) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    int chunkX = center[0] + dx;
                    int chunkZ = center[1] + dz;
                    int i = chunkX - originCellX;
                    int j = chunkZ - originCellZ;
                    if (i < 0 || j < 0 || i >= SIZE || j >= SIZE || !visited.add(((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL))) continue;
                    LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                    if (chunk == null) continue;
                    int index = j * SIZE + i;
                    byte value = sampleLoaded(chunk, pos, chunkX * CELL, chunkZ * CELL, seaLevel);
                    cells[index] = value;
                    liveIndex.add(index);
                    liveValue.add(value);
                }
            }
        }
        chart.liveIndex = liveIndex.stream().mapToInt(Integer::intValue).toArray();
        chart.liveValue = new byte[liveValue.size()];
        for (int k = 0; k < chart.liveValue.length; k++) chart.liveValue[k] = liveValue.get(k);
        return chart;
    }

    public boolean isSounding() {
        for (int version : this.tileVersions) if (version == 0) return true;
        return false;
    }

    public List<int[]> applyReady(WhaleChartAtlas atlas) {
        List<int[]> regions = new ArrayList<>();
        for (int k = 0; k < this.tileKeys.length; k++) {
            long key = this.tileKeys[k];
            int version = atlas.version(key);
            if (version == this.tileVersions[k]) continue;
            byte[] tile = atlas.get(key);
            if (tile == null) continue;
            this.tileVersions[k] = version;
            int[] region = copyTile(WhaleChartAtlas.tileX(key), WhaleChartAtlas.tileZ(key), tile);
            for (int l = 0; l < this.liveIndex.length; l++) {
                int index = this.liveIndex[l];
                int i = index % SIZE;
                int j = index / SIZE;
                if (i >= region[0] && j >= region[1] && i < region[0] + region[2] && j < region[1] + region[3]) this.cells[index] = this.liveValue[l];
            }
            regions.add(region);
        }
        if (!regions.isEmpty()) this.revision++;
        return regions;
    }

    public List<int[]> knownRegions() {
        List<int[]> regions = new ArrayList<>();
        int tile = WhaleChartAtlas.TILE;
        for (int z = 0; z < SIZE; z += tile) {
            for (int x = 0; x < SIZE; x += tile) {
                int w = Math.min(tile, SIZE - x);
                int h = Math.min(tile, SIZE - z);
                boolean known = false;
                for (int row = z; row < z + h && !known; row++) {
                    for (int col = x; col < x + w; col++) {
                        if (this.cells[row * SIZE + col] != UNKNOWN) {
                            known = true;
                            break;
                        }
                    }
                }
                if (known) regions.add(new int[]{x, z, w, h});
            }
        }
        return regions;
    }

    private int[] copyTile(int tileX, int tileZ, byte[] tile) {
        int size = WhaleChartAtlas.TILE;
        int originCellX = Math.floorDiv(this.originX, CELL);
        int originCellZ = Math.floorDiv(this.originZ, CELL);
        int x0 = Math.max(tileX * size, originCellX);
        int z0 = Math.max(tileZ * size, originCellZ);
        int x1 = Math.min(tileX * size + size, originCellX + SIZE);
        int z1 = Math.min(tileZ * size + size, originCellZ + SIZE);
        for (int z = z0; z < z1; z++) {
            System.arraycopy(tile, (z - tileZ * size) * size + x0 - tileX * size, this.cells, (z - originCellZ) * SIZE + x0 - originCellX, x1 - x0);
        }
        return new int[]{x0 - originCellX, z0 - originCellZ, x1 - x0, z1 - z0};
    }

    public byte[] region(int x0, int z0, int w, int h) {
        byte[] out = new byte[w * h];
        for (int row = 0; row < h; row++) System.arraycopy(this.cells, (z0 + row) * SIZE + x0, out, row * w, w);
        return out;
    }

    public void writeRegion(int x0, int z0, int w, int h, byte[] data) {
        if (x0 < 0 || z0 < 0 || w <= 0 || h <= 0 || x0 + w > SIZE || z0 + h > SIZE || data.length != w * h) return;
        for (int row = 0; row < h; row++) System.arraycopy(data, row * w, this.cells, (z0 + row) * SIZE + x0, w);
    }

    static byte fromDepth(int depth, byte guess) {
        if (depth >= MIN_DEPTH) {
            if (guess == FROZEN || guess == ICE) return FROZEN;
            return depth >= DEEP_DEPTH ? DEEP : OCEAN;
        }
        if (depth >= WHALE_DEPTH) return SHALLOW;
        if (depth >= 1) return SHOAL;
        return isWater(guess) ? SAND : guess;
    }

    static byte guessBiome(Holder<Biome> biome) {
        return classifyBiome(biome, true);
    }

    static boolean doubtfulBiome(Holder<Biome> biome) {
        return biome.is(BiomeTags.IS_BEACH) || biome.is(BiomeTags.IS_RIVER);
    }

    private static byte sampleLoaded(LevelChunk chunk, BlockPos.MutableBlockPos pos, int cellX, int cellZ, int seaLevel) {
        int step = CELL / SAMPLES;
        int[] depths = new int[SAMPLES * SAMPLES];
        for (int a = 0; a < SAMPLES; a++) {
            for (int b = 0; b < SAMPLES; b++) {
                depths[b * SAMPLES + a] = waterDepth(chunk, pos, cellX + step / 2 + a * step, cellZ + step / 2 + b * step);
            }
        }
        int x = cellX + CELL / 2;
        int z = cellZ + CELL / 2;
        int top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        Holder<Biome> biome = chunk.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(Math.max(top, seaLevel)), QuartPos.fromBlock(z));
        return classify(depths, isFrozenSea(biome), classifyBiome(biome, false));
    }

    static byte classify(int[] depths, boolean frozen, byte land) {
        int bestDepth = -1;
        int iced = 0;
        int dry = 0;
        int open = 0;
        boolean[] swim = new boolean[SAMPLES * SAMPLES];
        for (int k = 0; k < SAMPLES * SAMPLES; k++) {
            int depth = depths[k];
            if (depth == ICED) iced++;
            else if (depth < 0) dry++;
            else bestDepth = Math.max(bestDepth, depth);
            if (depth >= WHALE_DEPTH) {
                swim[k] = true;
                open++;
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
        if (bestDepth >= MIN_DEPTH) {
            if (frozen) return (byte) (FROZEN | flags);
            return (byte) ((bestDepth >= DEEP_DEPTH ? DEEP : OCEAN) | flags);
        }
        if (bestDepth >= WHALE_DEPTH) return (byte) (SHALLOW | flags);
        if (iced > 0 && iced >= dry) return ICE;
        if (bestDepth >= 0 && dry < SAMPLES * SAMPLES / 2) return SHOAL;
        return land;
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

    private static boolean isFrozenSea(Holder<Biome> biome) {
        return biome.is(Biomes.FROZEN_OCEAN) || biome.is(Biomes.DEEP_FROZEN_OCEAN) || biome.is(net.tiew.operationWild.worldgen.biome.OWBiomes.ICEBERG_SEA_BIOME);
    }

    private static byte classifyBiome(Holder<Biome> biome, boolean waterFromBiome) {
        if (waterFromBiome) {
            if (isFrozenSea(biome)) return FROZEN;
            if (biome.is(BiomeTags.IS_DEEP_OCEAN) || biome.is(net.tiew.operationWild.worldgen.biome.OWBiomes.SCARLET_OCEAN_BIOME)) return DEEP;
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

    private static final class Search {
        float[] cost = new float[0];
        int[] parent = new int[0];
        int[] mark = new int[0];
        int stamp;
        int[] heapNode = new int[1024];
        float[] heapKey = new float[1024];
        int heapSize;

        void prepare(int total) {
            if (this.mark.length < total) {
                this.cost = new float[total];
                this.parent = new int[total];
                this.mark = new int[total];
                this.stamp = 0;
            }
            if (this.stamp > Integer.MAX_VALUE - 4) {
                Arrays.fill(this.mark, 0);
                this.stamp = 0;
            }
            this.stamp += 2;
            this.heapSize = 0;
        }

        void push(int node, float key) {
            if (this.heapSize == this.heapNode.length) {
                this.heapNode = Arrays.copyOf(this.heapNode, this.heapSize * 2);
                this.heapKey = Arrays.copyOf(this.heapKey, this.heapSize * 2);
            }
            int at = this.heapSize++;
            while (at > 0) {
                int up = (at - 1) >> 1;
                if (this.heapKey[up] <= key) break;
                this.heapNode[at] = this.heapNode[up];
                this.heapKey[at] = this.heapKey[up];
                at = up;
            }
            this.heapNode[at] = node;
            this.heapKey[at] = key;
        }

        int pop() {
            int top = this.heapNode[0];
            int lastNode = this.heapNode[--this.heapSize];
            float lastKey = this.heapKey[this.heapSize];
            int at = 0;
            while (true) {
                int child = at * 2 + 1;
                if (child >= this.heapSize) break;
                if (child + 1 < this.heapSize && this.heapKey[child + 1] < this.heapKey[child]) child++;
                if (this.heapKey[child] >= lastKey) break;
                this.heapNode[at] = this.heapNode[child];
                this.heapKey[at] = this.heapKey[child];
                at = child;
            }
            this.heapNode[at] = lastNode;
            this.heapKey[at] = lastKey;
            return top;
        }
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

        Search search = SEARCH.get();
        search.prepare(SIZE * SIZE);
        float[] cost = search.cost;
        int[] parent = search.parent;
        int[] mark = search.mark;
        int openMark = search.stamp;
        int closedMark = search.stamp + 1;
        int start = sj * SIZE + si;
        int goal = tj * SIZE + ti;
        cost[start] = 0f;
        parent[start] = -1;
        mark[start] = openMark;
        search.push(start, heuristic(si, sj, ti, tj));
        boolean reached = start == goal;
        while (search.heapSize > 0 && !reached) {
            int current = search.pop();
            if (mark[current] == closedMark) continue;
            if (current == goal) {
                reached = true;
                break;
            }
            mark[current] = closedMark;
            int ci = current % SIZE;
            int cj = current / SIZE;
            float base = cost[current];
            for (int dj = -1; dj <= 1; dj++) {
                for (int di = -1; di <= 1; di++) {
                    if (di == 0 && dj == 0) continue;
                    int ni = ci + di;
                    int nj = cj + dj;
                    if (!inside(ni, nj)) continue;
                    int next = nj * SIZE + ni;
                    if (mark[next] == closedMark) continue;
                    byte nextType = (byte) (this.cells[next] & TYPE_MASK);
                    if (!isNavigable(nextType) || !crossable(ci, cj, ni, nj, di, dj, start, goal)) continue;
                    if (di != 0 && dj != 0 && (!passable(ci + di, cj, start) || !passable(ci, cj + dj, start))) continue;
                    float step = (di != 0 && dj != 0 ? DIAGONAL : 1f)
                            * (nextType == FROZEN ? FROZEN_COST : nextType == SHALLOW ? SHALLOW_COST : 1f);
                    if (nearCoast(ni, nj)) step += COAST_PENALTY;
                    if ((this.cells[next] & NARROW) != 0) step += NARROW_COST;
                    float candidate = base + step;
                    if (mark[next] != openMark || candidate < cost[next]) {
                        cost[next] = candidate;
                        parent[next] = current;
                        mark[next] = openMark;
                        search.push(next, candidate + heuristic(ni, nj, ti, tj));
                    }
                }
            }
        }
        if (!reached) return new Plan(List.of(), Failure.NO_ROUTE, 0);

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
