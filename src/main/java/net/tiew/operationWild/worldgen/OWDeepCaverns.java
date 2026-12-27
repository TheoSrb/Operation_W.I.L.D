package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.worldgen.biome.OWAbyssClimate;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class OWDeepCaverns {
    public static final int BOTTOM = OWWorldDepth.MIN_Y + 4;
    public static final int TOP = -163;
    public static final int SAMPLE_Y = -190;
    private static final int ROCK_TOP = -156;
    private static final int SHAFT_TOP = -122;
    private static final int SHAFT_CLEAR = -188;
    private static final int MOUTH = -160;
    private static final int CELL = 104;
    private static final double JITTER = 12.0D;
    private static final double ROUGHNESS = 0.1D;
    private static final Style STYLE = OWAbyssClimate.DEEPEST == OWAbyssClimate.Kind.MIDNIGHT ? Style.MIDNIGHT : Style.INCANDESCENT;
    private static final int FLOOR_SPIKE_CYCLE = 5;
    private static final double FLOOR_SPIKE = -0.3D;
    private static final double TUNNEL_CLEARANCE = 5.5D;
    private static final double GOLDEN_ANGLE = Math.PI * (3.0D - Math.sqrt(5.0D));
    private static final double OPENING = 1.3D;
    private static final double AIM_SPREAD = 9.0D;
    private static final double FLOOR_BONUS = 7.0D;
    private static final double STOUT_DISTANCE = 42.0D;
    private static final double MIN_STOUT = 0.6D;
    private static final int CREVASSE_ONE_IN = 6;
    private static final double CREVASSE_FLARE = 0.9D;
    private static final double CREVASSE_RIM = 1.45D;
    private static final double TIP = 0.75D;
    private static final int MAX_CELLS = 4000;
    private static final ResourceLocation RANDOM = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "midnight_abyss");
    private static final Map<RandomState, Map<Long, List<Spike>>> SPIKE_CACHE = new WeakHashMap<>();

    private final Chamber[][] chambers = new Chamber[5][5];
    private final List<Spike> spikes = new ArrayList<>();
    private final @Nullable OWIncandescentTerrain terrain;

    private record Chamber(double x, double z, double radius, double reachUp, @Nullable Crevasse crevasse) {
    }

    private record Crevasse(double x, double z, double cos, double sin, double halfLength, double halfWidth) {
        double distance(double px, double pz) {
            double along = ((px - x) * cos + (pz - z) * sin) / halfLength;
            double across = ((pz - z) * cos - (px - x) * sin) / halfWidth;
            across += 0.45D * Math.sin(along * 4.0D + x) + 0.2D * Math.sin(along * 11.0D + z);
            return Math.sqrt(along * along * along * along + across * across);
        }
    }

    interface Noise {
        double at(int lx, int y, int lz);
    }

    private record Spike(double x, double y, double z, double dx, double dy, double dz, double root, double length, double radius) {
        double reach() {
            return Math.max(length, root) + radius + 2.0D;
        }
    }

    private enum Style {
        MIDNIGHT(230, 46, FLOOR_SPIKE_CYCLE, -191.0D, 31.0D, 1.0D, 47.0D, 11.0D, 19.0D, 9.0D, 19.0D, 15.0D),
        INCANDESCENT(64, 0, 1, -207.0D, 49.0D, 0.5D, 62.0D, 8.0D, 39.0D, 6.0D, 35.0D, 34.0D);

        private final int spikes;
        private final int tunnelSpikes;
        private final int floorSpikes;
        private final double centerY;
        private final double reachDown;
        private final double spikeLength;
        private final double radius;
        private final double radiusRange;
        private final double reachUp;
        private final double reachUpRange;
        private final double tunnelWidth;
        private final double tunnelHeight;

        Style(int spikes, int tunnelSpikes, int floorSpikes, double centerY, double reachDown, double spikeLength, double radius, double radiusRange, double reachUp, double reachUpRange, double tunnelWidth, double tunnelHeight) {
            this.spikes = spikes;
            this.tunnelSpikes = tunnelSpikes;
            this.floorSpikes = floorSpikes;
            this.centerY = centerY;
            this.reachDown = reachDown;
            this.spikeLength = spikeLength;
            this.radius = radius;
            this.radiusRange = radiusRange;
            this.reachUp = reachUp;
            this.reachUpRange = reachUpRange;
            this.tunnelWidth = tunnelWidth;
            this.tunnelHeight = tunnelHeight;
        }
    }

    private enum Ground {
        ABYSS, ROCK
    }

    private OWDeepCaverns(PositionalRandomFactory random, int cellX, int cellZ) {
        terrain = STYLE == Style.INCANDESCENT ? new OWIncandescentTerrain(random) : null;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) chambers[i][j] = chamber(random, cellX + i - 2, cellZ + j - 2);
        }
    }

    static OWDeepCaverns create(BiomeSource source, RandomState randomState, ChunkPos pos) {
        PositionalRandomFactory random = randomState.getOrCreateRandomFactory(RANDOM);
        int cellX = Math.floorDiv(pos.getMiddleBlockX(), CELL);
        int cellZ = Math.floorDiv(pos.getMiddleBlockZ(), CELL);
        OWDeepCaverns caverns = new OWDeepCaverns(random, cellX, cellZ);
        Map<Long, List<Spike>> cache;
        synchronized (SPIKE_CACHE) {
            cache = SPIKE_CACHE.computeIfAbsent(randomState, key -> new ConcurrentHashMap<>());
        }
        if (cache.size() > MAX_CELLS) cache.clear();
        for (int i = cellX - 1; i <= cellX + 1; i++) {
            for (int j = cellZ - 1; j <= cellZ + 1; j++) {
                long key = ChunkPos.asLong(i, j);
                List<Spike> grown = cache.get(key);
                if (grown == null) {
                    grown = new OWDeepCaverns(random, i, j).grow(source, randomState, random, i, j);
                    cache.put(key, grown);
                }
                for (Spike spike : grown) {
                    double reach = spike.reach();
                    if (spike.x + reach < pos.getMinBlockX() || spike.x - reach > pos.getMaxBlockX() + 1) continue;
                    if (spike.z + reach < pos.getMinBlockZ() || spike.z - reach > pos.getMaxBlockZ() + 1) continue;
                    caverns.spikes.add(spike);
                }
            }
        }
        return caverns;
    }

    private static Chamber chamber(PositionalRandomFactory factory, int cellX, int cellZ) {
        RandomSource random = factory.at(cellX, 0, cellZ);
        double x = (cellX + 0.5D) * CELL + (random.nextDouble() * 2.0D - 1.0D) * JITTER;
        double z = (cellZ + 0.5D) * CELL + (random.nextDouble() * 2.0D - 1.0D) * JITTER;
        double radius = STYLE.radius + random.nextDouble() * STYLE.radiusRange;
        double reachUp = STYLE.reachUp + random.nextDouble() * STYLE.reachUpRange;
        if (random.nextInt(CREVASSE_ONE_IN) != 0) return new Chamber(x, z, radius, reachUp, null);
        double angle = random.nextDouble() * Math.PI;
        double shift = random.nextDouble() * Math.PI * 2.0D;
        double away = radius * 0.3D * random.nextDouble();
        return new Chamber(x, z, radius, reachUp, new Crevasse(x + Math.cos(shift) * away, z + Math.sin(shift) * away,
                Math.cos(angle), Math.sin(angle), 15.0D + 8.0D * random.nextDouble(), 5.0D + 2.0D * random.nextDouble()));
    }

    public static double crevasse(RandomState randomState, double x, double z) {
        PositionalRandomFactory random = randomState.getOrCreateRandomFactory(RANDOM);
        int cellX = Math.floorDiv(Mth.floor(x), CELL);
        int cellZ = Math.floorDiv(Mth.floor(z), CELL);
        double best = Double.MAX_VALUE;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                Crevasse crevasse = chamber(random, cellX + i, cellZ + j).crevasse;
                if (crevasse != null) best = Math.min(best, crevasse.distance(x, z));
            }
        }
        return best;
    }

    private double crevasse(double x, double z) {
        double best = Double.MAX_VALUE;
        for (int i = 1; i < 4; i++) {
            for (int j = 1; j < 4; j++) {
                if (chambers[i][j].crevasse != null) best = Math.min(best, chambers[i][j].crevasse.distance(x, z));
            }
        }
        return best;
    }

    private static double mouth(int y) {
        return 1.0D + CREVASSE_FLARE * Mth.smoothstep(Mth.clamp((y - MOUTH) / 12.0D, 0.0D, 1.0D));
    }

    void carve(ChunkAccess chunk, double[] open, Noise noise) {
        BlockState water = Blocks.WATER.defaultBlockState();
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        double[] shafts = new double[256];
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int column = lx << 4 | lz;
                if (open[column] < 0.0D) continue;
                int x = minX + lx;
                int z = minZ + lz;
                double shaft = open[column] < 0.9D ? Double.MAX_VALUE : crevasse(x + 0.5D, z + 0.5D);
                shafts[column] = shaft;
                int ground = terrain == null ? BOTTOM : Math.max(BOTTOM, terrain.ground(x, z));
                int top = ROCK_TOP - (int) (Mth.getSeed(x, 0, z) >>> 20 & 3L);
                for (int y = BOTTOM + 1; y <= top; y++) {
                    double rough = noise.at(lx, y, lz);
                    boolean hollow = y > ground && y <= TOP && open[column] * (1.0D + ROUGHNESS * rough) > hollow(x + 0.5D, y, z + 0.5D);
                    boolean pierced = y > SHAFT_CLEAR && shaft < mouth(y) * (1.0D + 0.12D * rough);
                    BlockState state = chunk.getBlockState(cursor.set(x, y, z));
                    if (hollow || pierced) {
                        if (!state.is(Blocks.WATER)) chunk.setBlockState(cursor, water, false);
                    } else if (state.is(Blocks.WATER) || state.isAir() || state.is(Blocks.LAVA) || state.is(Blocks.STONE) || state.is(Blocks.DEEPSLATE) || state.is(Blocks.TUFF)) {
                        chunk.setBlockState(cursor, rock(x, y, z, rough), false);
                    }
                }
                if (shaft < CREVASSE_RIM * (1.0D + CREVASSE_FLARE)) openMouth(chunk, cursor, x, z, top + 1, shaft, noise, lx, lz);
            }
        }
        raiseSpikes(chunk, cursor, open, shafts, noise);
        if (terrain != null) terrain.flood(chunk, cursor, open);
    }

    private BlockState rock(int x, int y, int z, double seam) {
        return terrain == null ? OWBlocks.MIDNIGHT_ROCK.get().defaultBlockState() : terrain.rock(x, y, z, seam);
    }

    public static boolean isDeepRock(BlockState state) {
        return state.is(OWBlocks.MIDNIGHT_ROCK.get()) || state.is(OWBlocks.SCORCHED_ROCK.get()) || state.is(OWBlocks.INCANDESCENT_ROCK.get());
    }

    private void openMouth(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int x, int z, int from, double shaft, Noise noise, int lx, int lz) {
        for (int y = from; y <= SHAFT_TOP; y++) {
            BlockState state = chunk.getBlockState(cursor.set(x, y, z));
            if (state.is(Blocks.WATER)) {
                if (y > OWAbyssCaverns.FLOOR + 12) return;
                continue;
            }
            double wide = mouth(y) * (1.0D + 0.12D * noise.at(lx, y, lz));
            if (shaft < wide) chunk.setBlockState(cursor, Blocks.WATER.defaultBlockState(), false);
            else if (shaft < wide * CREVASSE_RIM) chunk.setBlockState(cursor, rock(x, y, z, 1.0D), false);
        }
    }

    private double hollow(double x, double y, double z) {
        double dy = y - STYLE.centerY;
        double sunk = dy > 0.0D ? 0.0D : -dy / STYLE.reachDown * (dy / STYLE.reachDown * (dy / STYLE.reachDown));
        double tunnel = dy / STYLE.tunnelHeight * (dy / STYLE.tunnelHeight);
        double best = Double.MAX_VALUE;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                Chamber chamber = chambers[i][j];
                double lift = dy > 0.0D ? dy / chamber.reachUp * (dy / chamber.reachUp) : sunk;
                double px = x - chamber.x;
                double pz = z - chamber.z;
                best = Math.min(best, (px * px + pz * pz) / (chamber.radius * chamber.radius) + lift);
                if (tunnel >= best) continue;
                if (i < 4) best = Math.min(best, passage(chamber, chambers[i + 1][j], px, pz) + tunnel);
                if (j < 4) best = Math.min(best, passage(chamber, chambers[i][j + 1], px, pz) + tunnel);
            }
        }
        return Math.sqrt(best);
    }

    private static double passage(Chamber from, Chamber to, double px, double pz) {
        double ax = to.x - from.x;
        double az = to.z - from.z;
        double t = Mth.clamp((px * ax + pz * az) / (ax * ax + az * az), 0.0D, 1.0D);
        double dx = px - ax * t;
        double dz = pz - az * t;
        return (dx * dx + dz * dz) / (STYLE.tunnelWidth * STYLE.tunnelWidth);
    }

    private List<Spike> grow(BiomeSource source, RandomState randomState, PositionalRandomFactory factory, int cellX, int cellZ) {
        RandomSource random = factory.at(cellX, 1, cellZ);
        Chamber center = chambers[2][2];
        Map<Long, Ground> grounds = new HashMap<>();
        List<Spike> grown = new ArrayList<>();
        double turn = random.nextDouble() * Math.PI * 2.0D;
        for (int n = 0; n < STYLE.spikes; n++) {
            double up = Mth.clamp(1.0D - 2.0D * (n + 0.5D) / STYLE.spikes + (random.nextDouble() - 0.5D) * 0.08D, -1.0D, 1.0D);
            double angle = turn + n * GOLDEN_ANGLE + (random.nextDouble() - 0.5D) * 0.35D;
            double size = random.nextDouble();
            double detail = random.nextDouble();
            double aimX = (random.nextDouble() * 2.0D - 1.0D) * AIM_SPREAD;
            double aimY = (random.nextDouble() * 2.0D - 1.0D) * AIM_SPREAD * 0.6D;
            double aimZ = (random.nextDouble() * 2.0D - 1.0D) * AIM_SPREAD;
            if (up < FLOOR_SPIKE && n % FLOOR_SPIKE_CYCLE >= STYLE.floorSpikes) continue;
            double flat = Math.sqrt(1.0D - up * up);
            double dirX = Math.cos(angle) * flat * center.radius;
            double dirY = up * (up > 0.0D ? center.reachUp : STYLE.reachDown);
            double dirZ = Math.sin(angle) * flat * center.radius;
            double norm = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
            dirX /= norm;
            dirY /= norm;
            dirZ /= norm;

            double away = surface(source, randomState, grounds, center.x, center.z, dirX, dirY, dirZ, norm * OPENING);
            if (away < 8.0D) continue;
            double wallX = center.x + dirX * away;
            double wallY = STYLE.centerY + dirY * away;
            double wallZ = center.z + dirZ * away;
            double axisX = center.x + aimX - wallX;
            double axisY = STYLE.centerY + aimY - wallY;
            double axisZ = center.z + aimZ - wallZ;
            double axis = Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
            double length;
            double radius;
            if (size < 0.28D) {
                length = away * (0.64D + 0.22D * detail);
                radius = 4.2D + 2.6D * detail;
            } else if (size < 0.72D) {
                length = away * (0.42D + 0.24D * detail);
                radius = 2.5D + 1.5D * detail;
            } else {
                length = away * (0.2D + 0.16D * detail);
                radius = 1.5D + 1.0D * detail;
            }
            if (up < -0.45D) length += FLOOR_BONUS;
            length *= STYLE.spikeLength;
            radius *= Mth.clamp(away / STOUT_DISTANCE, MIN_STOUT, 1.0D);
            length = Math.min(length, axis - 6.0D);
            if (length < 4.0D) continue;
            grown.add(new Spike(wallX, wallY, wallZ, axisX / axis, axisY / axis, axisZ / axis, away * ROUGHNESS * 1.6D + 3.0D, length, radius));
        }
        line(source, randomState, random, grounds, grown, center, chambers[3][2]);
        line(source, randomState, random, grounds, grown, center, chambers[2][3]);
        return grown;
    }

    private void line(BiomeSource source, RandomState randomState, RandomSource random, Map<Long, Ground> grounds, List<Spike> grown, Chamber from, Chamber to) {
        double alongX = to.x - from.x;
        double alongZ = to.z - from.z;
        double span = Math.sqrt(alongX * alongX + alongZ * alongZ);
        for (int n = 0; n < STYLE.tunnelSpikes; n++) {
            double share = (n + random.nextDouble()) / STYLE.tunnelSpikes;
            double angle = n * GOLDEN_ANGLE + random.nextDouble() * 0.5D;
            double detail = random.nextDouble();
            double x = from.x + alongX * share;
            double z = from.z + alongZ * share;
            double side = Math.cos(angle);
            double dirX = -alongZ / span * side;
            double dirY = Math.sin(angle);
            double dirZ = alongX / span * side;
            double away = surface(source, randomState, grounds, x, z, dirX, dirY, dirZ, STYLE.tunnelWidth * OPENING);
            if (away < TUNNEL_CLEARANCE + 3.0D) continue;
            double length = Math.min(away * (0.35D + 0.35D * detail), away - TUNNEL_CLEARANCE);
            grown.add(new Spike(x + dirX * away, STYLE.centerY + dirY * away, z + dirZ * away, -dirX, -dirY, -dirZ, 4.0D, length, 1.8D + 1.8D * detail));
        }
    }

    private double surface(BiomeSource source, RandomState randomState, Map<Long, Ground> grounds, double fromX, double fromZ, double dx, double dy, double dz, double limit) {
        boolean entered = false;
        for (double away = 0.0D; away <= limit; away += 1.0D) {
            double x = fromX + dx * away;
            double z = fromZ + dz * away;
            Ground ground = ground(source, randomState, grounds, Mth.floor(x), Mth.floor(z));
            if (ground == Ground.ABYSS) entered = true;
            else if (entered) return away - 2.0D;
            if (hollow(x, STYLE.centerY + dy * away, z) >= 1.0D) return entered ? away : -1.0D;
        }
        return -1.0D;
    }

    private static Ground ground(BiomeSource source, RandomState randomState, Map<Long, Ground> grounds, int x, int z) {
        int quartX = QuartPos.fromBlock(x);
        int quartZ = QuartPos.fromBlock(z);
        return grounds.computeIfAbsent(ChunkPos.asLong(quartX, quartZ), key -> {
            Holder<Biome> biome = source.getNoiseBiome(quartX, QuartPos.fromBlock(OWAbyssCaverns.SAMPLE_Y), quartZ, randomState.sampler());
            return OWBiomes.isAbyss(biome) ? Ground.ABYSS : Ground.ROCK;
        });
    }

    private void raiseSpikes(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, double[] open, double[] shafts, Noise noise) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        for (Spike spike : spikes) {
            double endX = spike.x + spike.dx * spike.length;
            double endY = spike.y + spike.dy * spike.length;
            double endZ = spike.z + spike.dz * spike.length;
            double rootX = spike.x - spike.dx * spike.root;
            double rootY = spike.y - spike.dy * spike.root;
            double rootZ = spike.z - spike.dz * spike.root;
            double wide = spike.radius + 2.0D;
            int fromX = Math.max(minX, Mth.floor(Math.min(rootX, endX) - wide));
            int toX = Math.min(minX + 15, Mth.ceil(Math.max(rootX, endX) + wide));
            int fromZ = Math.max(minZ, Mth.floor(Math.min(rootZ, endZ) - wide));
            int toZ = Math.min(minZ + 15, Mth.ceil(Math.max(rootZ, endZ) + wide));
            int fromY = Math.max(BOTTOM + 1, Mth.floor(Math.min(rootY, endY) - wide));
            int toY = Math.min(TOP, Mth.ceil(Math.max(rootY, endY) + wide));
            for (int x = fromX; x <= toX; x++) {
                for (int z = fromZ; z <= toZ; z++) {
                    int column = (x - minX) << 4 | z - minZ;
                    if (open[column] <= 0.0D) continue;
                    int ceiling = shafts[column] < 1.15D ? Math.min(toY, SHAFT_CLEAR) : toY;
                    for (int y = fromY; y <= ceiling; y++) {
                        double px = x + 0.5D - spike.x;
                        double py = y + 0.5D - spike.y;
                        double pz = z + 0.5D - spike.z;
                        double along = px * spike.dx + py * spike.dy + pz * spike.dz;
                        if (along < -spike.root || along > spike.length) continue;
                        double share = Math.max(0.0D, along / spike.length);
                        double thick = Math.max(TIP, spike.radius * Math.pow(1.0D - share, 0.9D) * (0.92D + 0.16D * ridge(px, py, pz, spike)));
                        if (px * px + py * py + pz * pz - along * along > thick * thick) continue;
                        if (chunk.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER)) chunk.setBlockState(cursor, rock(x, y, z, noise.at(x - minX, y, z - minZ)), false);
                    }
                }
            }
        }
    }

    private static double ridge(double px, double py, double pz, Spike spike) {
        return 0.5D + 0.5D * Math.sin(px * 0.9D + spike.x) * Math.cos(pz * 0.9D + spike.z) * Math.sin(py * 0.55D + spike.y);
    }
}
