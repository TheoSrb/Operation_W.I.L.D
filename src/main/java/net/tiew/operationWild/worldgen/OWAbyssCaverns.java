package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.tiew.operationWild.worldgen.biome.OWAbyssClimate;
import net.tiew.operationWild.worldgen.biome.OWBiomeUtils;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.function.Supplier;

public final class OWAbyssCaverns {
    public static final int CEILING = -80;
    public static final int FLOOR = -152;
    public static final int LOWEST_FLOOR = -155;
    public static final int SAMPLE_Y = -120;
    private static final int WINDOW = 5;
    private static final int MARGIN = WINDOW + 1;
    private static final int SIZE = 4 + MARGIN * 2;
    private static final int ROCK_UNDER_SEAFLOOR = 14;
    private static final int GRID_BOTTOM = OWWorldDepth.MIN_Y;
    private static final int GRID_LAYERS = 54;
    private static final double SEABED_DENSITY = -0.5D;
    private static final int SEABED_TOP = 66;
    private static final int SEABED_HOLE = 4;
    private static final int SEABED_THICKNESS = 14;
    private static final int PARTITION_REACH = 4;
    private static final int THIN_SHEET = 2;
    private static final int ROOF_MIN = 4;
    private static final int SETTLE_TOP = 64;
    private static final int SETTLE_BOTTOM = FLOOR - 8;
    private static final int MAX_FRAGMENT = 600;
    private static final int WINDOW_SIZE = 48;
    private static final double SEAL = 0.3D;
    private static final int RIM = 3;
    private static final int WATER_CAP = 60;
    private static final int LAND_CAP = CEILING + 18;
    private static final int KIND_WINDOW = 2;
    private static final OWAbyssClimate.Kind[] KINDS = OWAbyssClimate.Kind.values();
    private static final SpikeProfile[] PROFILES = {
            new SpikeProfile(0.30D, 0.32D, 18.0D, 12.0D),
            new SpikeProfile(0.42D, 0.30D, 15.0D, 15.0D),
            new SpikeProfile(1.0D, 1.0D, 0.0D, 0.0D),
            new SpikeProfile(1.0D, 1.0D, 0.0D, 0.0D)
    };
    private static final double OIL_FLOOR_RISE = 7.0D;

    private record SpikeProfile(double threshold, double range, double floor, double roof) {
    }

    public interface Voxels {
        boolean isAir(int x, int y, int z);

        boolean isWater(int x, int y, int z);

        void flood(int x, int y, int z);
    }

    private OWAbyssCaverns() {
    }

    public static boolean isAbyss(ChunkAccess chunk, int quartX, int quartZ) {
        return OWBiomes.isAbyss(chunk.getNoiseBiome(quartX, QuartPos.fromBlock(SAMPLE_Y), quartZ));
    }

    public interface Trench {
        boolean contains(int lx, int y, int lz);
    }

    public static @Nullable Trench trench(net.minecraft.server.level.ServerLevel level, net.minecraft.world.level.ChunkPos pos) {
        if (!(level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator generator)) return null;
        RandomState randomState = level.getChunkSource().randomState();
        OWAbyssRifts rifts = OWAbyssRifts.create(generator.getBiomeSource(), randomState, pos.x, pos.z);
        if (rifts == null) return null;
        NormalNoise shape = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_SHAPE);
        return (lx, y, lz) -> rifts.open(lx, y, lz, WATER_CAP, shape, pos.getMinBlockX() + lx, pos.getMinBlockZ() + lz);
    }

    public static void apply(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk, @Nullable boolean[][] shapedSeabed) {
        int minY = chunk.getMinBuildHeight();
        if (minY > FLOOR - 4) {
            OWWorldDepth.warnIfShallow(generator, minY);
            return;
        }
        int chunkQuartX = QuartPos.fromBlock(chunk.getPos().getMinBlockX());
        int chunkQuartZ = QuartPos.fromBlock(chunk.getPos().getMinBlockZ());
        boolean[][] own = new boolean[4][4];
        boolean any = false;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                own[i][j] = isAbyss(chunk, chunkQuartX + i, chunkQuartZ + j);
                any |= own[i][j];
            }
        }
        if (!any) return;

        Field field = field(generator.getBiomeSource(), randomState, chunkQuartX, chunkQuartZ);
        int[][] caps = caps(randomState, chunkQuartX, chunkQuartZ);
        NormalNoise ceilingNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_CEILING);
        NormalNoise floorNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_FLOOR);
        NormalNoise shapeNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_SHAPE);
        NormalNoise pillarNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_PILLAR);
        NormalNoise chamberNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ABYSS_CHAMBER);
        OWAbyssRifts rifts = OWAbyssRifts.create(generator.getBiomeSource(), randomState, chunk.getPos().x, chunk.getPos().z);
        NormalNoise clayNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ROOTED_PATCH);
        NormalNoise sandNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.PODZOL_PATCH);

        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        double[][][] shape = new double[5][GRID_LAYERS][5];
        for (int i = 0; i < 5; i++) {
            for (int k = 0; k < GRID_LAYERS; k++) {
                for (int j = 0; j < 5; j++) {
                    shape[i][k][j] = shapeNoise.getValue(minX + i * 4, GRID_BOTTOM + k * 4, minZ + j * 4);
                }
            }
        }

        OWDeepCaverns deep = minY <= OWWorldDepth.MIN_Y ? OWDeepCaverns.create(generator.getBiomeSource(), randomState, chunk.getPos()) : null;
        double[] deepOpen = new double[256];
        Arrays.fill(deepOpen, -1.0D);

        clearPartitions(chunk, randomState, own, caps, minX, minZ);
        double[][] seabed = seabed(randomState, minX, minZ);
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (!own[lx >> 2][lz >> 2]) continue;
                int x = minX + lx;
                int z = minZ + lz;
                double weight = interpolate(field.weights(), lx, lz);
                double[] kinds = field.kinds(lx, lz);
                boolean rim = field.rim(lx, lz, weight);
                double open = Mth.clamp((weight - SEAL) / (1.0D - SEAL), 0.0D, 1.0D);
                deepOpen[lx << 4 | lz] = rim ? 0.0D : open;
                boolean shaped = shapedSeabed != null && shapedSeabed[lx][lz];
                if (!shaped && caps[lx >> 2][lz >> 2] >= WATER_CAP) closeSeabed(chunk, cursor, x, z, seabedAt(seabed, lx, lz));
                int seafloor = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                double chamber = chamberNoise.getValue(x, 0.0D, z);
                double ceiling = CEILING + 12.0D * ceilingNoise.getValue(x, 0.0D, z) - 14.0D * Math.max(0.0D, chamber - 0.3D);
                double floor = FLOOR + 3.0D * floorNoise.getValue(x, 0.0D, z) + 10.0D * Math.max(0.0D, -chamber - 0.4D)
                        + OIL_FLOOR_RISE * kinds[OWAbyssClimate.Kind.OIL.ordinal()];
                ceiling = Math.min(Math.min(ceiling, seafloor - ROCK_UNDER_SEAFLOOR), LAND_CAP - 2);
                floor = Math.max(floor, LOWEST_FLOOR);
                double middle = (ceiling + floor) * 0.5D;
                double half = (ceiling - floor) * 0.5D;
                double pillar = pillarNoise.getValue(x, 0.0D, z);

                if (!rim && open > 0.05D && half > 2.0D) {
                    int bottom = Mth.floor(floor) - 4;
                    int top = Mth.ceil(ceiling) + 4;
                    for (int y = Math.max(LOWEST_FLOOR - 4, bottom); y <= top; y++) {
                        double t = (y - middle) / half;
                        double n = shape(shape, lx, y, lz);
                        if (Math.abs(t) >= open * (0.9D + 0.3D * n) - 0.05D) continue;
                        double t2 = t * t;
                        if (pillar > 0.55D - 0.3D * t2 * t2 + 0.12D * n) continue;
                        setWater(chunk, cursor.set(x, y, z), water);
                    }
                }

                int highest = Integer.MIN_VALUE;
                if (rifts != null && !rim) {
                    int top = Math.min(seafloor, WATER_CAP - 2);
                    for (int y = Mth.floor(Math.min(ceiling - 4.0D, middle)); y <= top; y++) {
                        if (!rifts.open(lx, y, lz, seafloor, shapeNoise, x, z)) continue;
                        setWater(chunk, cursor.set(x, y, z), water);
                        highest = Math.max(highest, y);
                    }
                }

                if (highest != Integer.MIN_VALUE && highest < seafloor && highest >= seafloor - ROOF_MIN) {
                    for (int y = highest + 1; y <= seafloor; y++) setWater(chunk, cursor.set(x, y, z), water);
                }

                int floodTop = Math.min(seafloor - 1, WATER_CAP);
                fill(chunk, cursor, x, z, minY + 1, caps[lx >> 2][lz >> 2], rim);
                if (rim) continue;

                OWAbyssClimate.Kind ground = dominant(kinds, x, z);
                BlockState sediment = sediment(ground, clayNoise.getValue(x, 0.0D, z), sandNoise.getValue(x, 0.0D, z));
                for (int y = LOWEST_FLOOR - 2; sediment != null && y < Math.min(floodTop, seafloor - 2); y++) {
                    if (!chunk.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER)) continue;
                    if (!chunk.getBlockState(cursor.set(x, y - 1, z)).is(BlockTags.BASE_STONE_OVERWORLD)) continue;
                    chunk.setBlockState(cursor, sediment, false);
                    if (chunk.getBlockState(cursor.set(x, y - 2, z)).is(BlockTags.BASE_STONE_OVERWORLD)
                            && chunk.getBlockState(cursor.set(x, y - 3, z)).isSolid()) {
                        chunk.setBlockState(cursor.set(x, y - 2, z), sediment, false);
                    }
                }

                if (open > 0.05D) {
                    double scale = 0.55D + 0.45D * Math.abs(pillarNoise.getValue(x * 0.25D, 9000.0D, z * 0.25D));
                    double riseValue = pillarNoise.getValue(x * 2.0D, 3000.0D, z * 2.0D);
                    double dropValue = pillarNoise.getValue(x * 2.0D, 6000.0D, z * 2.0D);
                    double rise = 0.0D;
                    double drop = 0.0D;
                    for (OWAbyssClimate.Kind kind : KINDS) {
                        double w = kinds[kind.ordinal()];
                        if (w <= 0.0D) continue;
                        SpikeProfile profile = PROFILES[kind.ordinal()];
                        rise += w * spike(riseValue, profile, profile.floor() * scale);
                        drop += w * spike(dropValue, profile, profile.roof() * scale);
                    }
                    int low = Math.max(LOWEST_FLOOR - 3, Mth.floor(floor) - 6);
                    int high = Mth.ceil(ceiling) + 6;
                    if ((int) rise > 0) growSpike(chunk, cursor, x, z, low, high, (int) rise, true);
                    if ((int) drop > 0 && highest == Integer.MIN_VALUE) growSpike(chunk, cursor, x, z, low, high, (int) drop, false);
                }
            }
        }
        if (deep != null) deep.carve(chunk, deepOpen, (lx, y, lz) -> shape(shape, lx, y, lz));
    }

    public static BiomeGenerationSettings carverSettings(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkPos pos, Supplier<BiomeGenerationSettings> fallback) {
        if (!OWWorldDepth.isOverworld(generator)) return fallback.get();
        Holder<Biome> biome = generator.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(pos.getMinBlockX()), QuartPos.fromBlock(SAMPLE_Y),
                QuartPos.fromBlock(pos.getMinBlockZ()), randomState.sampler());
        return OWBiomes.isAbyss(biome) ? generator.getBiomeGenerationSettings(biome) : fallback.get();
    }

    public static void refill(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk) {
        int minY = chunk.getMinBuildHeight();
        if (minY > FLOOR - 4) return;
        int chunkQuartX = QuartPos.fromBlock(chunk.getPos().getMinBlockX());
        int chunkQuartZ = QuartPos.fromBlock(chunk.getPos().getMinBlockZ());
        boolean any = false;
        for (int qx = 0; qx < 4 && !any; qx++) {
            for (int qz = 0; qz < 4 && !any; qz++) {
                any = isAbyss(chunk, chunkQuartX + qx, chunkQuartZ + qz);
            }
        }
        if (!any) return;
        Field field = field(generator.getBiomeSource(), randomState, chunkQuartX, chunkQuartZ);
        int[][] caps = caps(randomState, chunkQuartX, chunkQuartZ);
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (!isAbyss(chunk, chunkQuartX + (lx >> 2), chunkQuartZ + (lz >> 2))) continue;
                boolean rim = field.rim(lx, lz, interpolate(field.weights(), lx, lz));
                fill(chunk, cursor, minX + lx, minZ + lz, minY + 1, caps[lx >> 2][lz >> 2], rim);
            }
        }
    }

    public static void settle(ChunkAccess chunk) {
        int minY = chunk.getMinBuildHeight();
        if (minY > FLOOR - 4) return;
        int chunkQuartX = QuartPos.fromBlock(chunk.getPos().getMinBlockX());
        int chunkQuartZ = QuartPos.fromBlock(chunk.getPos().getMinBlockZ());
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        boolean[][] abyss = new boolean[16][16];
        boolean any = false;
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                abyss[lx][lz] = isAbyss(chunk, chunkQuartX + (lx >> 2), chunkQuartZ + (lz >> 2));
                any |= abyss[lx][lz];
            }
        }
        if (!any) return;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        clearSheets(chunk, abyss, minX, minZ, cursor);
        clearFragments(chunk, abyss, minX, minZ, cursor);
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (!abyss[lx][lz]) continue;
                int x = minX + lx;
                int z = minZ + lz;
                BlockState below = chunk.getBlockState(cursor.set(x, FLOOR - 8, z));
                for (int y = FLOOR - 7; y <= SETTLE_TOP; y++) {
                    BlockState state = chunk.getBlockState(cursor.set(x, y, z));
                    if (state.getBlock() instanceof FallingBlock && (below.isAir() || !below.getFluidState().isEmpty() && !below.isSolid())) {
                        state = settled(state);
                        chunk.setBlockState(cursor, state, false);
                    }
                    below = state;
                }
            }
        }
    }

    private static void clearSheets(ChunkAccess chunk, boolean[][] abyss, int minX, int minZ, BlockPos.MutableBlockPos cursor) {
        BlockState water = Blocks.WATER.defaultBlockState();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (!abyss[lx][lz]) continue;
                int x = minX + lx;
                int z = minZ + lz;
                int run = 0;
                boolean waterBelow = false;
                for (int y = SETTLE_BOTTOM; y <= SETTLE_TOP; y++) {
                    BlockState state = chunk.getBlockState(cursor.set(x, y, z));
                    if (state.is(Blocks.WATER)) {
                        if (waterBelow && run > 0 && run <= THIN_SHEET) {
                            for (int k = 1; k <= run; k++) chunk.setBlockState(cursor.set(x, y - k, z), water, false);
                        }
                        waterBelow = true;
                        run = 0;
                    } else if (state.isAir() || state.is(Blocks.BEDROCK)) {
                        waterBelow = false;
                        run = 0;
                    } else {
                        run++;
                    }
                }
            }
        }
    }

    private static void clearFragments(ChunkAccess chunk, boolean[][] abyss, int minX, int minZ, BlockPos.MutableBlockPos cursor) {
        int layers = SETTLE_TOP - SETTLE_BOTTOM + 1;
        int volume = 256 * layers;
        byte[] kind = new byte[volume];
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int k = 0; k < layers; k++) {
                    BlockState state = chunk.getBlockState(cursor.set(minX + lx, SETTLE_BOTTOM + k, minZ + lz));
                    kind[(k << 8) | (lx << 4) | lz] = state.isAir() ? (byte) 1 : state.is(Blocks.WATER) ? (byte) 0 : (byte) 2;
                }
            }
        }
        boolean[] seen = new boolean[volume];
        int[] queue = new int[volume];
        for (int start = 0; start < volume; start++) {
            if (seen[start] || kind[start] != 2) continue;
            int head = 0;
            int tail = 0;
            queue[tail++] = start;
            seen[start] = true;
            boolean anchored = false;
            while (head < tail) {
                int cell = queue[head++];
                int k = cell >> 8;
                int lx = (cell >> 4) & 15;
                int lz = cell & 15;
                if (k == 0 || k == layers - 1 || lx == 0 || lx == 15 || lz == 0 || lz == 15 || !abyss[lx][lz]) anchored = true;
                for (int d = 0; d < 6; d++) {
                    int nk = k + (d == 0 ? 1 : d == 1 ? -1 : 0);
                    int nx = lx + (d == 2 ? 1 : d == 3 ? -1 : 0);
                    int nz = lz + (d == 4 ? 1 : d == 5 ? -1 : 0);
                    if (nk < 0 || nk >= layers || nx < 0 || nx > 15 || nz < 0 || nz > 15) continue;
                    int next = (nk << 8) | (nx << 4) | nz;
                    if (kind[next] == 1) anchored = true;
                    if (seen[next] || kind[next] != 2) continue;
                    seen[next] = true;
                    queue[tail++] = next;
                }
            }
            if (anchored || tail > MAX_FRAGMENT) continue;
            BlockState water = Blocks.WATER.defaultBlockState();
            for (int i = 0; i < tail; i++) {
                int cell = queue[i];
                chunk.setBlockState(cursor.set(minX + ((cell >> 4) & 15), SETTLE_BOTTOM + (cell >> 8), minZ + (cell & 15)), water, false);
            }
        }
    }

    public static void clearDetached(Voxels voxels, int chunkMinX, int chunkMinZ) {
        int layers = SETTLE_TOP - SETTLE_BOTTOM + 1;
        int baseX = chunkMinX - 16;
        int baseZ = chunkMinZ - 16;
        int volume = WINDOW_SIZE * WINDOW_SIZE * layers;
        byte[] kind = new byte[volume];
        int[] owner = new int[volume];
        int[] queue = new int[volume];
        int search = 0;
        for (int sx = 16; sx < 32; sx++) {
            for (int sz = 16; sz < 32; sz++) {
                for (int sk = 0; sk < layers; sk++) {
                    int start = (sk * WINDOW_SIZE + sx) * WINDOW_SIZE + sz;
                    if (owner[start] != 0 || kindAt(voxels, kind, start, baseX, baseZ, layers) != 2) continue;
                    search++;
                    int head = 0;
                    int tail = 0;
                    queue[tail++] = start;
                    owner[start] = search;
                    boolean anchored = false;
                    while (head < tail && !anchored) {
                        int cell = queue[head++];
                        int k = cell / (WINDOW_SIZE * WINDOW_SIZE);
                        int wx = (cell / WINDOW_SIZE) % WINDOW_SIZE;
                        int wz = cell % WINDOW_SIZE;
                        if (k == 0 || k == layers - 1 || wx == 0 || wx == WINDOW_SIZE - 1 || wz == 0 || wz == WINDOW_SIZE - 1) {
                            anchored = true;
                            break;
                        }
                        for (int d = 0; d < 6 && !anchored; d++) {
                            int next = cell + (d == 0 ? WINDOW_SIZE * WINDOW_SIZE : d == 1 ? -WINDOW_SIZE * WINDOW_SIZE : d == 2 ? WINDOW_SIZE : d == 3 ? -WINDOW_SIZE : d == 4 ? 1 : -1);
                            byte type = kindAt(voxels, kind, next, baseX, baseZ, layers);
                            if (type == 1) anchored = true;
                            else if (type == 2 && owner[next] == 0) {
                                owner[next] = search;
                                queue[tail++] = next;
                            } else if (type == 2 && owner[next] != search) anchored = true;
                        }
                    }
                    if (anchored) continue;
                    for (int i = 0; i < tail; i++) {
                        int cell = queue[i];
                        kind[cell] = 3;
                        voxels.flood(baseX + (cell / WINDOW_SIZE) % WINDOW_SIZE, SETTLE_BOTTOM + cell / (WINDOW_SIZE * WINDOW_SIZE), baseZ + cell % WINDOW_SIZE);
                    }
                }
            }
        }
    }

    private static byte kindAt(Voxels voxels, byte[] kind, int cell, int baseX, int baseZ, int layers) {
        byte type = kind[cell];
        if (type != 0) return type;
        int x = baseX + (cell / WINDOW_SIZE) % WINDOW_SIZE;
        int y = SETTLE_BOTTOM + cell / (WINDOW_SIZE * WINDOW_SIZE);
        int z = baseZ + cell % WINDOW_SIZE;
        type = voxels.isAir(x, y, z) ? (byte) 1 : voxels.isWater(x, y, z) ? (byte) 3 : (byte) 2;
        kind[cell] = type;
        return type;
    }

    private static BlockState settled(BlockState state) {
        if (state.is(Blocks.SAND)) return Blocks.SANDSTONE.defaultBlockState();
        if (state.is(Blocks.RED_SAND)) return Blocks.RED_SANDSTONE.defaultBlockState();
        return Blocks.STONE.defaultBlockState();
    }

    private static double spike(double value, SpikeProfile profile, double height) {
        if (value <= profile.threshold()) return 0.0D;
        double t = Math.min(1.0D, (value - profile.threshold()) / profile.range());
        return height * Math.pow(t, 1.6D);
    }

    private static OWAbyssClimate.Kind dominant(double[] kinds, int x, int z) {
        long hash = Mth.getSeed(x, 0, z);
        OWAbyssClimate.Kind best = OWAbyssClimate.Kind.BIOLOGICAL;
        double bestScore = -1.0D;
        for (OWAbyssClimate.Kind kind : KINDS) {
            double jitter = ((hash >>> (12 + 10 * kind.ordinal())) & 1023L) / 1023.0D - 0.5D;
            double score = kinds[kind.ordinal()] + 0.35D * jitter;
            if (score > bestScore) {
                bestScore = score;
                best = kind;
            }
        }
        return best;
    }

    private static void growSpike(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int x, int z, int low, int high, int length, boolean up) {
        int start = Integer.MIN_VALUE;
        if (up) {
            for (int y = low + 1; y <= high; y++) {
                if (chunk.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER) && chunk.getBlockState(cursor.set(x, y - 1, z)).isSolid()) {
                    start = y;
                    break;
                }
            }
        } else {
            for (int y = high - 1; y >= low; y--) {
                if (chunk.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER) && chunk.getBlockState(cursor.set(x, y + 1, z)).isSolid()) {
                    start = y;
                    break;
                }
            }
        }
        if (start == Integer.MIN_VALUE) return;
        BlockState stone = Blocks.STONE.defaultBlockState();
        for (int i = 0; i < length; i++) {
            int y = up ? start + i : start - i;
            if (!chunk.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER)) return;
            chunk.setBlockState(cursor, stone, false);
        }
    }

    private static int[][] caps(RandomState randomState, int chunkQuartX, int chunkQuartZ) {
        int[][] caps = new int[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                boolean ocean = OWAbyssClimate.oceanic(randomState.sampler().sample(chunkQuartX + i, OWAbyssClimate.SURFACE_QUART_Y, chunkQuartZ + j));
                caps[i][j] = ocean ? WATER_CAP : LAND_CAP;
            }
        }
        return caps;
    }

    private static void fill(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int x, int z, int bottom, int top, boolean rim) {
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        for (int y = bottom; y <= top; y++) {
            BlockState state = chunk.getBlockState(cursor.set(x, y, z));
            if (!state.isAir() && !state.is(Blocks.LAVA)) continue;
            chunk.setBlockState(cursor, rim ? (y < 0 ? deepslate : stone) : water, false);
        }
    }

    private static @Nullable BlockState sediment(OWAbyssClimate.Kind kind, double clay, double sand) {
        return switch (kind) {
            case BIOLOGICAL -> clay > 0.45D ? Blocks.CLAY.defaultBlockState() : sand > 0.35D ? Blocks.GRAVEL.defaultBlockState() : Blocks.MUD.defaultBlockState();
            case MIDNIGHT, INCANDESCENT -> null;
            case OIL -> sand > 0.3D ? Blocks.GRAVEL.defaultBlockState() : clay > 0.35D ? Blocks.TUFF.defaultBlockState() : Blocks.MUD.defaultBlockState();
        };
    }

    private static void setWater(ChunkAccess chunk, BlockPos pos, BlockState water) {
        BlockState state = chunk.getBlockState(pos);
        if (state.is(Blocks.BEDROCK) || state.is(Blocks.WATER)) return;
        chunk.setBlockState(pos, water, false);
    }

    private static double[][] seabed(RandomState randomState, int minX, int minZ) {
        DensityFunction terrain = randomState.router().initialDensityWithoutJaggedness();
        double[][] seabed = new double[5][5];
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                int y = SEABED_TOP;
                while (y > CEILING && terrain.compute(new DensityFunction.SinglePointContext(minX + i * 4, y, minZ + j * 4)) <= SEABED_DENSITY) y--;
                seabed[i][j] = y;
            }
        }
        return seabed;
    }

    private static int seabedAt(double[][] seabed, int lx, int lz) {
        int i = lx >> 2;
        int j = lz >> 2;
        return Mth.floor(Mth.lerp2((lx & 3) / 4.0D, (lz & 3) / 4.0D, seabed[i][j], seabed[i + 1][j], seabed[i][j + 1], seabed[i + 1][j + 1]));
    }

    private static void closeSeabed(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int x, int z, int seabed) {
        int actual = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x & 15, z & 15);
        int top = actual < seabed - SEABED_HOLE ? seabed : Math.min(actual, seabed);
        for (int y = seabed - SEABED_THICKNESS; y <= top; y++) {
            BlockState state = chunk.getBlockState(cursor.set(x, y, z));
            if (!state.isAir() && state.getFluidState().isEmpty()) continue;
            chunk.setBlockState(cursor, y < 0 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState(), false);
        }
    }

    private static void clearPartitions(ChunkAccess chunk, RandomState randomState, boolean[][] own, int[][] caps, int minX, int minZ) {
        int bottom = CEILING - PARTITION_REACH;
        int layers = WATER_CAP - bottom + 1;
        boolean[] open = new boolean[256 * layers];
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int k = 0; k < layers; k++) {
                    BlockState state = chunk.getBlockState(cursor.set(minX + lx, bottom + k, minZ + lz));
                    open[(k << 8) | (lx << 4) | lz] = state.isAir() || !state.getFluidState().isEmpty();
                }
            }
        }
        DensityFunction density = randomState.router().finalDensity();
        BlockState water = Blocks.WATER.defaultBlockState();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (!own[lx >> 2][lz >> 2] || caps[lx >> 2][lz >> 2] < WATER_CAP) continue;
                for (int k = PARTITION_REACH; k < layers - PARTITION_REACH; k++) {
                    if (open[(k << 8) | (lx << 4) | lz] || !partition(open, lx, k, lz)) continue;
                    if (density.compute(new DensityFunction.SinglePointContext(minX + lx, bottom + k, minZ + lz)) > 0.0D) continue;
                    chunk.setBlockState(cursor.set(minX + lx, bottom + k, minZ + lz), water, false);
                }
            }
        }
    }

    private static boolean partition(boolean[] open, int lx, int k, int lz) {
        return faces(open, lx, k, lz, 0, 1, 0) && faces(open, lx, k, lz, 0, -1, 0)
                || faces(open, lx, k, lz, 1, 0, 0) && faces(open, lx, k, lz, -1, 0, 0)
                || faces(open, lx, k, lz, 0, 0, 1) && faces(open, lx, k, lz, 0, 0, -1);
    }

    private static boolean faces(boolean[] open, int lx, int k, int lz, int dx, int dy, int dz) {
        for (int step = 1; step <= PARTITION_REACH; step++) {
            int x = lx + dx * step;
            int z = lz + dz * step;
            if (x < 0 || x > 15 || z < 0 || z > 15) return true;
            if (open[((k + dy * step) << 8) | (x << 4) | z]) return true;
        }
        return false;
    }

    private static double shape(double[][][] grid, int lx, int y, int lz) {
        return grid(grid, lx, y, lz, GRID_BOTTOM, GRID_LAYERS);
    }

    private static double grid(double[][][] grid, int lx, int y, int lz, int bottom, int layers) {
        double u = lx / 4.0D;
        double v = (y - bottom) / 4.0D;
        double w = lz / 4.0D;
        int i = Mth.clamp(Mth.floor(u), 0, 3);
        int k = Mth.clamp(Mth.floor(v), 0, layers - 2);
        int j = Mth.clamp(Mth.floor(w), 0, 3);
        return Mth.lerp3(u - i, Mth.clamp(v - k, 0.0D, 1.0D), w - j,
                grid[i][k][j], grid[i + 1][k][j], grid[i][k + 1][j], grid[i + 1][k + 1][j],
                grid[i][k][j + 1], grid[i + 1][k][j + 1], grid[i][k + 1][j + 1], grid[i + 1][k + 1][j + 1]);
    }

    private record Field(boolean[][] grid, double[][] weights, double[][][] kindWeights) {
        double[] kinds(int lx, int lz) {
            double[] result = new double[KINDS.length];
            double total = 0.0D;
            for (int k = 0; k < KINDS.length; k++) {
                result[k] = Math.max(0.0D, interpolate(kindWeights[k], lx, lz));
                total += result[k];
            }
            if (total <= 0.0D) {
                result[OWAbyssClimate.Kind.BIOLOGICAL.ordinal()] = 1.0D;
                return result;
            }
            for (int k = 0; k < KINDS.length; k++) result[k] /= total;
            return result;
        }

        boolean rim(int lx, int lz, double weight) {
            if (weight < SEAL) return true;
            for (int qx = Math.floorDiv(lx - RIM, 4); qx <= Math.floorDiv(lx + RIM, 4); qx++) {
                for (int qz = Math.floorDiv(lz - RIM, 4); qz <= Math.floorDiv(lz + RIM, 4); qz++) {
                    if (!grid[qx + MARGIN][qz + MARGIN]) return true;
                }
            }
            return false;
        }
    }

    private static Field field(BiomeSource source, RandomState randomState, int chunkQuartX, int chunkQuartZ) {
        int quartY = QuartPos.fromBlock(SAMPLE_Y);
        boolean[][] grid = new boolean[SIZE][SIZE];
        int[][] kindGrid = new int[SIZE][SIZE];
        int[][] sums = new int[SIZE + 1][SIZE + 1];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                Holder<Biome> biome = source.getNoiseBiome(chunkQuartX - MARGIN + i, quartY, chunkQuartZ - MARGIN + j, randomState.sampler());
                boolean abyss = OWBiomes.isAbyss(biome);
                grid[i][j] = abyss;
                kindGrid[i][j] = abyss ? OWAbyssClimate.kindOf(biome).ordinal() : -1;
                sums[i + 1][j + 1] = sums[i][j + 1] + sums[i + 1][j] - sums[i][j] + (abyss ? 1 : 0);
            }
        }
        double[][] weights = new double[6][6];
        int window = (WINDOW * 2 + 1) * (WINDOW * 2 + 1);
        for (int a = 0; a < 6; a++) {
            for (int b = 0; b < 6; b++) {
                int ci = a - 1 + MARGIN;
                int cj = b - 1 + MARGIN;
                int count = sums[ci + WINDOW + 1][cj + WINDOW + 1] - sums[ci - WINDOW][cj + WINDOW + 1]
                        - sums[ci + WINDOW + 1][cj - WINDOW] + sums[ci - WINDOW][cj - WINDOW];
                double w = Mth.clamp((count / (double) window - 0.45D) * 2.2D, 0.0D, 1.0D);
                weights[a][b] = w * w * (3.0D - 2.0D * w);
            }
        }
        double[][][] kindWeights = new double[KINDS.length][6][6];
        for (int a = 0; a < 6; a++) {
            for (int b = 0; b < 6; b++) {
                int ci = a - 1 + MARGIN;
                int cj = b - 1 + MARGIN;
                int[] counts = new int[KINDS.length];
                int total = 0;
                for (int i = ci - KIND_WINDOW; i <= ci + KIND_WINDOW; i++) {
                    for (int j = cj - KIND_WINDOW; j <= cj + KIND_WINDOW; j++) {
                        if (kindGrid[i][j] < 0) continue;
                        counts[kindGrid[i][j]]++;
                        total++;
                    }
                }
                for (int k = 0; k < KINDS.length; k++) {
                    kindWeights[k][a][b] = total == 0 ? (k == 0 ? 1.0D : 0.0D) : counts[k] / (double) total;
                }
            }
        }
        return new Field(grid, weights, kindWeights);
    }

    private static double interpolate(double[][] weights, int lx, int lz) {
        double u = (lx - 1.5D) / 4.0D + 1.0D;
        double v = (lz - 1.5D) / 4.0D + 1.0D;
        int a = Mth.clamp(Mth.floor(u), 0, 4);
        int b = Mth.clamp(Mth.floor(v), 0, 4);
        return Mth.lerp2(u - a, v - b, weights[a][b], weights[a + 1][b], weights[a][b + 1], weights[a + 1][b + 1]);
    }
}
