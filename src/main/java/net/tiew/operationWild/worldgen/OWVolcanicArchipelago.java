package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.worldgen.biome.OWBiomeUtils;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import net.tiew.operationWild.worldgen.biome.OWSamplerFingerprint;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class OWVolcanicArchipelago {
    public static final int CELL = 96;
    public static final int LAGOON_FLOOR = 47;
    private static final int BOX = 4;
    private static final int MARGIN = BOX + 1;
    private static final int SIZE = 4 + MARGIN * 2;
    private static final double SHORE = 62.5D;
    private static final double CONE_UNDER_SLOPE = 0.6D;
    private static final double PINNACLE_UNDER_SLOPE = 1.5D;
    private static final double MAX_SHAPE = 1.4D;
    private static final double WARP = 7.0D;
    private static final int MAX_CACHE = 200_000;
    private static final ResourceLocation RANDOM_ID = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "volcanic_archipelago");

    private static final BlockState[] STRATA = {
            Blocks.TERRACOTTA.defaultBlockState(),
            Blocks.BROWN_TERRACOTTA.defaultBlockState(),
            Blocks.TUFF.defaultBlockState(),
            Blocks.ORANGE_TERRACOTTA.defaultBlockState(),
            Blocks.BROWN_TERRACOTTA.defaultBlockState(),
            Blocks.RED_TERRACOTTA.defaultBlockState()
    };

    private static final OWSamplerFingerprint FINGERPRINT = new OWSamplerFingerprint();
    private static volatile long boundPrint = Long.MIN_VALUE;

    private OWVolcanicArchipelago() {
    }

    public enum Kind {CONE, ISLET, PINNACLE}

    public record Part(Kind kind, double x, double z, double radius, double height, boolean green,
                       double a1, double p1, double a2, double p2, double a3, double p3,
                       int ridges, double ridgePhase, double breachAngle, double breachDepth) {

        public double reach() {
            double under = kind == Kind.PINNACLE ? PINNACLE_UNDER_SLOPE : CONE_UNDER_SLOPE;
            return radius * MAX_SHAPE + (SHORE - (LAGOON_FLOOR - 4)) / (under * 0.6D) + WARP + 2.0D;
        }

        public double shoreRadius(double angle) {
            return radius * (1.0D + a1 * Math.sin(angle + p1) + a2 * Math.sin(2.0D * angle + p2) + a3 * Math.sin(3.0D * angle + p3));
        }

        public double elevation(double px, double pz, double detail, double rough) {
            double dx = px - x;
            double dz = pz - z;
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d > reach()) return Double.NEGATIVE_INFINITY;
            double angle = Math.atan2(dz, dx);
            double r = shoreRadius(angle);
            double t = d / r;
            if (kind == Kind.PINNACLE) {
                if (t >= 1.0D) return SHORE - 1.5D - (d - r) * PINNACLE_UNDER_SLOPE + rough;
                return SHORE - 1.5D + (height + 1.5D) * (1.0D - Math.pow(t, 2.5D));
            }
            if (t >= 1.0D) {
                double slope = CONE_UNDER_SLOPE * (1.0D + 0.28D * Math.sin(2.0D * angle + p1 + p3) + 0.12D * Math.sin(5.0D * angle + p2));
                return SHORE - (d - r) * slope + rough * smooth(0.0D, 6.0D, d - r);
            }
            double exponent = kind == Kind.ISLET ? 1.0D + 0.4D * Math.sin(2.0D * angle + p2 + p3) : 1.2D + 0.45D * Math.sin(2.0D * angle + p2 + p3);
            double above = height * Math.pow(1.0D - t, exponent);
            if (kind == Kind.CONE) {
                double ravine = Math.pow(0.5D + 0.5D * Math.sin(ridges * angle + ridgePhase), 6.0D);
                above *= 1.0D - 0.16D * ravine * smooth(0.12D, 0.45D, t) * (1.0D - smooth(0.8D, 1.0D, t));
                if (breachDepth > 0.0D) {
                    double delta = Math.abs(Mth.wrapDegrees(Math.toDegrees(angle - breachAngle))) / 40.0D;
                    double sector = Math.max(0.0D, 1.0D - delta);
                    above *= 1.0D - breachDepth * sector * sector * smooth(0.08D, 0.4D, t);
                }
            }
            return SHORE + above + detail * Math.min(1.0D, above / 4.0D);
        }

        public double sampleT(double px, double pz) {
            double dx = px - x;
            double dz = pz - z;
            return Math.sqrt(dx * dx + dz * dz) / shoreRadius(Math.atan2(dz, dx));
        }
    }

    public record Group(int cellX, int cellZ, double x, double z, List<Part> parts) {
        public double landRadius() {
            double max = 0.0D;
            for (Part part : parts) {
                max = Math.max(max, Math.hypot(part.x() - x, part.z() - z) + part.radius() * MAX_SHAPE);
            }
            return max + 6.0D + WARP;
        }

        public Group scaled(double factor) {
            if (factor >= 1.0D) return this;
            List<Part> shrunk = new ArrayList<>();
            for (Part part : parts) {
                if (factor < 0.45D && part.kind() != Kind.PINNACLE && part != parts.get(0)) continue;
                shrunk.add(new Part(part.kind(), x + (part.x() - x) * factor, z + (part.z() - z) * factor,
                        part.kind() == Kind.PINNACLE ? part.radius() : part.radius() * factor,
                        part.kind() == Kind.PINNACLE ? part.height() * Math.max(0.6D, factor) : Math.max(4.0D, part.height() * (0.4D + 0.6D * factor)),
                        part.green(), part.a1(), part.p1(), part.a2(), part.p2(), part.a3(), part.p3(),
                        part.ridges(), part.ridgePhase(), part.breachAngle(), part.breachDepth()));
            }
            return new Group(cellX, cellZ, x, z, shrunk);
        }

        public boolean overlaps(int minX, int minZ, int maxX, int maxZ) {
            for (Part part : parts) {
                double reach = part.reach();
                if (part.x() + reach >= minX && part.x() - reach <= maxX && part.z() + reach >= minZ && part.z() - reach <= maxZ) {
                    return true;
                }
            }
            return false;
        }
    }

    public static Group group(PositionalRandomFactory factory, int cellX, int cellZ) {
        RandomSource random = factory.at(cellX, 0, cellZ);
        double roll = random.nextDouble();
        List<Part> parts = new ArrayList<>();
        double cx = cellX * CELL + 20 + random.nextDouble() * (CELL - 40);
        double cz = cellZ * CELL + 20 + random.nextDouble() * (CELL - 40);
        if (roll < 0.1D) return new Group(cellX, cellZ, cx, cz, parts);
        if (roll < 0.66D) {
            double radius = 24.0D + random.nextDouble() * 22.0D;
            double height = Mth.clamp(radius * (0.5D + random.nextDouble() * 0.25D), 12.0D, 32.0D);
            boolean green = random.nextFloat() < 0.3F;
            parts.add(part(random, Kind.CONE, cx, cz, radius, height, green, random.nextFloat() < 0.5F));
            if (random.nextFloat() < 0.45F) {
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double distance = radius * 0.75D;
                parts.add(part(random, Kind.CONE, cx + Math.cos(angle) * distance, cz + Math.sin(angle) * distance,
                        radius * (0.35D + random.nextDouble() * 0.2D), height * (0.45D + random.nextDouble() * 0.25D), green, false));
            }
            if (random.nextFloat() < 0.4F) {
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double distance = radius * (1.0D + random.nextDouble() * 0.15D);
                parts.add(part(random, Kind.PINNACLE, cx + Math.cos(angle) * distance, cz + Math.sin(angle) * distance,
                        2.5D + random.nextDouble() * 2.0D, 14.0D + random.nextDouble() * 12.0D, false, false));
            }
        } else if (roll < 0.82D) {
            double radius = 40.0D + random.nextDouble() * 10.0D;
            double height = 24.0D + random.nextDouble() * 10.0D;
            boolean green = random.nextFloat() < 0.75F;
            parts.add(part(random, Kind.CONE, cx, cz, radius, height, green, false));
            int summits = 1 + random.nextInt(2);
            for (int i = 0; i < summits; i++) {
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double distance = radius * (0.25D + random.nextDouble() * 0.2D);
                parts.add(part(random, Kind.CONE, cx + Math.cos(angle) * distance, cz + Math.sin(angle) * distance,
                        radius * (0.3D + random.nextDouble() * 0.1D), height * (0.85D + random.nextDouble() * 0.2D), green, false));
            }
        } else {
            int islets = 3 + random.nextInt(3);
            for (int i = 0; i < islets; i++) {
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double distance = random.nextDouble() * 40.0D;
                parts.add(part(random, Kind.ISLET, cx + Math.cos(angle) * distance, cz + Math.sin(angle) * distance,
                        7.0D + random.nextDouble() * 7.0D, 3.0D + random.nextDouble() * 4.0D, random.nextFloat() < 0.2F, false));
            }
            int pinnacles = 1 + random.nextInt(2);
            for (int i = 0; i < pinnacles; i++) {
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double distance = 8.0D + random.nextDouble() * 28.0D;
                parts.add(part(random, Kind.PINNACLE, cx + Math.cos(angle) * distance, cz + Math.sin(angle) * distance,
                        2.5D + random.nextDouble() * 1.5D, 12.0D + random.nextDouble() * 12.0D, false, false));
            }
        }
        if (roll < 0.82D && random.nextFloat() < 0.6F) {
            double main = parts.get(0).radius();
            int extra = 1 + random.nextInt(2);
            for (int i = 0; i < extra; i++) {
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double distance = main * 1.25D + 6.0D + random.nextDouble() * 12.0D;
                parts.add(part(random, Kind.ISLET, cx + Math.cos(angle) * distance, cz + Math.sin(angle) * distance,
                        6.0D + random.nextDouble() * 5.0D, 3.0D + random.nextDouble() * 3.0D, parts.get(0).green(), false));
            }
        }
        return new Group(cellX, cellZ, cx, cz, parts);
    }

    private static Part part(RandomSource random, Kind kind, double x, double z, double radius, double height, boolean green, boolean breach) {
        double tau = Math.PI * 2.0D;
        double jag = kind == Kind.PINNACLE ? 1.6D : kind == Kind.ISLET ? 1.5D : 1.0D;
        return new Part(kind, x, z, radius, height, green,
                (0.10D + random.nextDouble() * 0.08D) * jag, random.nextDouble() * tau,
                (0.05D + random.nextDouble() * 0.07D) * jag, random.nextDouble() * tau,
                (0.03D + random.nextDouble() * 0.05D) * jag, random.nextDouble() * tau,
                7 + random.nextInt(6), random.nextDouble() * tau,
                random.nextDouble() * tau, breach ? 0.35D + random.nextDouble() * 0.25D : 0.0D);
    }

    public static List<Part> partsAround(NoiseBasedChunkGenerator generator, RandomState randomState, int minX, int minZ, int maxX, int maxZ) {
        PositionalRandomFactory factory = randomState.getOrCreateRandomFactory(RANDOM_ID);
        BiomeSource source = generator.getBiomeSource();
        int quartY = QuartPos.fromBlock(generator.getSeaLevel());
        bind(randomState);
        List<Part> parts = new ArrayList<>();
        int fromX = Math.floorDiv(minX - CELL * 2, CELL);
        int toX = Math.floorDiv(maxX + CELL * 2, CELL);
        int fromZ = Math.floorDiv(minZ - CELL * 2, CELL);
        int toZ = Math.floorDiv(maxZ + CELL * 2, CELL);
        for (int cellX = fromX; cellX <= toX; cellX++) {
            for (int cellZ = fromZ; cellZ <= toZ; cellZ++) {
                Group group = group(factory, cellX, cellZ);
                if (group.parts().isEmpty() || !group.overlaps(minX, minZ, maxX, maxZ)) continue;
                Group fitted = fitted(group, source, randomState, quartY);
                if (fitted == null) continue;
                for (Part part : fitted.parts()) {
                    double reach = part.reach();
                    if (part.x() + reach >= minX && part.x() - reach <= maxX && part.z() + reach >= minZ && part.z() - reach <= maxZ) parts.add(part);
                }
            }
        }
        return parts;
    }

    private static final double[] RING_FACTORS = {1.0D, 0.8D, 0.6D, 0.45D, 0.3D};
    private static final Map<Long, Double> SCALES = new ConcurrentHashMap<>();

    private static Group fitted(Group group, BiomeSource source, RandomState randomState, int quartY) {
        long key = ((long) group.cellX() << 32) ^ (group.cellZ() & 0xFFFFFFFFL);
        Double cached = SCALES.get(key);
        if (cached == null) {
            cached = scale(group, source, randomState, quartY);
            SCALES.put(key, cached);
        }
        return cached <= 0.0D ? null : group.scaled(cached);
    }

    private static double scale(Group group, BiomeSource source, RandomState randomState, int quartY) {
        if (!archipelago(source, randomState, group.x(), group.z(), quartY)) return 0.0D;
        double radius = group.landRadius() + 10.0D;
        double inside = 0.0D;
        for (int r = RING_FACTORS.length - 1; r >= 0; r--) {
            double ring = radius * RING_FACTORS[r];
            boolean ok = true;
            for (int i = 0; ok && i < 8; i++) {
                double angle = i * Math.PI / 4.0D;
                ok = archipelago(source, randomState, group.x() + Math.cos(angle) * ring, group.z() + Math.sin(angle) * ring, quartY);
            }
            if (!ok) break;
            inside = RING_FACTORS[r];
        }
        return inside;
    }

    private static boolean archipelago(BiomeSource source, RandomState randomState, double x, double z, int quartY) {
        return source.getNoiseBiome(QuartPos.fromBlock(Mth.floor(x)), quartY, QuartPos.fromBlock(Mth.floor(z)), randomState.sampler())
                .is(OWBiomes.VOLCANIC_ARCHIPELAGO_BIOME);
    }

    private static void bind(RandomState randomState) {
        long print = FINGERPRINT.of(randomState.sampler());
        if (boundPrint == print && SCALES.size() < MAX_CACHE) return;
        synchronized (OWVolcanicArchipelago.class) {
            if (boundPrint == print && SCALES.size() < MAX_CACHE) return;
            SCALES.clear();
            boundPrint = print;
        }
    }

    public static double surface(List<Part> parts, double x, double z, double detail, double rough) {
        double best = Double.NEGATIVE_INFINITY;
        for (Part part : parts) {
            best = Math.max(best, part.elevation(x, z, part.kind() == Kind.PINNACLE ? 0.0D : detail, rough));
        }
        return best;
    }

    public static void apply(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk) {
        if (!generator.generatorSettings().is(NoiseGeneratorSettings.OVERWORLD)) return;
        int seaLevel = generator.getSeaLevel();
        int quartY = QuartPos.fromBlock(seaLevel);
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BiomeSource source = generator.getBiomeSource();
        boolean wet = false;
        for (int i = 0; i < 4 && !wet; i++) {
            for (int j = 0; j < 4 && !wet; j++) {
                net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biome = chunk.getNoiseBiome(QuartPos.fromBlock(minX) + i, quartY, QuartPos.fromBlock(minZ) + j);
                wet = biome.is(OWBiomes.VOLCANIC_ARCHIPELAGO_BIOME) || biome.is(net.minecraft.tags.BiomeTags.IS_OCEAN)
                        || biome.is(net.minecraft.tags.BiomeTags.IS_RIVER) || biome.is(net.minecraft.tags.BiomeTags.IS_BEACH);
            }
        }
        boolean near = false;
        for (int i = 0; i < 3 && wet && !near; i++) {
            for (int j = 0; j < 3 && !near; j++) {
                near = archipelago(source, randomState, minX - 20 + i * 28, minZ - 20 + j * 28, quartY);
            }
        }
        List<Part> parts = partsAround(generator, randomState, minX - 1, minZ - 1, minX + 16, minZ + 16);
        if (!near && parts.isEmpty()) return;

        double[][] weights = new double[16][16];
        if (near) lagoonWeights(source, randomState, quartY, minX, minZ, weights);

        NormalNoise detailNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.ROOTED_PATCH);
        NormalNoise patchNoise = randomState.getOrCreateNoise(OWBiomeUtils.OWNoises.PODZOL_PATCH);
        NormalNoise floorNoise = randomState.getOrCreateNoise(Noises.SWAMP);

        double[][] shape = new double[18][18];
        double[][][] samples = new double[18][18][];
        for (int i = 0; i < 18; i++) {
            for (int j = 0; j < 18; j++) {
                int x = minX + i - 1;
                int z = minZ + j - 1;
                double[] sample = sample(detailNoise, patchNoise, x, z);
                samples[i][j] = sample;
                shape[i][j] = surface(parts, sample[0], sample[1], sample[2], sample[3]);
            }
        }

        BlockState stone = generator.generatorSettings().value().defaultBlock();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = minX + lx;
                int z = minZ + lz;
                int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                double island = shape[lx + 1][lz + 1];
                double weight = weights[lx][lz];
                int newTop = top;
                if (top < seaLevel - 1 && weight > 0.0D) {
                    double floor = LAGOON_FLOOR + 3.0D * floorNoise.getValue(x, 0.0D, z);
                    newTop = (int) Math.round(top + (floor - top) * weight);
                }
                if (island > newTop + 0.5D) newTop = (int) Math.floor(island + 0.5D);
                if (newTop > top) {
                    for (int y = top + 1; y <= newTop; y++) {
                        BlockState state = chunk.getBlockState(cursor.set(x, y, z));
                        if (state.isAir() || !state.getFluidState().isEmpty()) chunk.setBlockState(cursor, stone, false);
                    }
                } else if (newTop < top) {
                    for (int y = top; y > newTop; y--) {
                        chunk.setBlockState(cursor.set(x, y, z), y < seaLevel ? water : air, false);
                    }
                }
                if (island < newTop - 0.5D || island == Double.NEGATIVE_INFINITY) continue;
                double[] sample = samples[lx + 1][lz + 1];
                Part owner = owner(parts, sample[0], sample[1], sample[2], sample[3]);
                if (owner == null) continue;
                if (owner.kind() == Kind.PINNACLE) {
                    paintPinnacle(chunk, cursor, x, z, newTop, Math.min(top, newTop - 6), patchNoise);
                } else if (newTop >= seaLevel) {
                    paintLand(chunk, cursor, x, z, newTop, seaLevel, slope(shape, lx + 1, lz + 1), owner,
                            detailNoise.getValue(x * 1.7D, 0.0D, z * 1.7D), patchNoise.getValue(x, 0.0D, z));
                }
            }
        }
    }

    private static void lagoonWeights(BiomeSource source, RandomState randomState, int quartY, int minX, int minZ, double[][] weights) {
        int quartX0 = QuartPos.fromBlock(minX) - MARGIN;
        int quartZ0 = QuartPos.fromBlock(minZ) - MARGIN;
        int[][] sums = new int[SIZE + 1][SIZE + 1];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                int inside = source.getNoiseBiome(quartX0 + i, quartY, quartZ0 + j, randomState.sampler()).is(OWBiomes.VOLCANIC_ARCHIPELAGO_BIOME) ? 1 : 0;
                sums[i + 1][j + 1] = inside + sums[i][j + 1] + sums[i + 1][j] - sums[i][j];
            }
        }
        double area = (BOX * 2 + 1) * (BOX * 2 + 1);
        double[][] fractions = new double[6][6];
        for (int a = 0; a < 6; a++) {
            for (int b = 0; b < 6; b++) {
                int ci = MARGIN - 1 + a;
                int cj = MARGIN - 1 + b;
                int i0 = ci - BOX;
                int j0 = cj - BOX;
                int i1 = ci + BOX + 1;
                int j1 = cj + BOX + 1;
                double count = sums[i1][j1] - sums[i0][j1] - sums[i1][j0] + sums[i0][j0];
                fractions[a][b] = count / area;
            }
        }
        for (int lx = 0; lx < 16; lx++) {
            double fx = (lx - 2) / 4.0D + 1.0D;
            int a = Mth.floor(fx);
            double tx = fx - a;
            for (int lz = 0; lz < 16; lz++) {
                double fz = (lz - 2) / 4.0D + 1.0D;
                int b = Mth.floor(fz);
                double tz = fz - b;
                double fraction = Mth.lerp2(tx, tz, fractions[a][b], fractions[a + 1][b], fractions[a][b + 1], fractions[a + 1][b + 1]);
                weights[lx][lz] = smooth(0.12D, 0.75D, fraction);
            }
        }
    }

    private static double[] sample(NormalNoise detailNoise, NormalNoise patchNoise, int x, int z) {
        double wx = x + WARP * detailNoise.getValue(x * 0.18D, 100.0D, z * 0.18D);
        double wz = z + WARP * detailNoise.getValue(x * 0.18D, 200.0D, z * 0.18D);
        double detail = detailNoise.getValue(x, 0.0D, z) * 1.5D;
        double rough = 2.2D * patchNoise.getValue(x * 0.5D, 50.0D, z * 0.5D) + 0.8D * detailNoise.getValue(x, 70.0D, z);
        return new double[]{wx, wz, detail, rough};
    }

    private static Part owner(List<Part> parts, double x, double z, double detail, double rough) {
        Part best = null;
        double height = Double.NEGATIVE_INFINITY;
        for (Part part : parts) {
            double h = part.elevation(x, z, part.kind() == Kind.PINNACLE ? 0.0D : detail, rough);
            if (h > height) {
                height = h;
                best = part;
            }
        }
        return best;
    }

    private static int slope(double[][] shape, int i, int j) {
        double center = shape[i][j];
        double max = 0.0D;
        max = Math.max(max, Math.abs(shape[i + 1][j] - center));
        max = Math.max(max, Math.abs(shape[i - 1][j] - center));
        max = Math.max(max, Math.abs(shape[i][j + 1] - center));
        max = Math.max(max, Math.abs(shape[i][j - 1] - center));
        return (int) Math.round(max);
    }

    private static void paintPinnacle(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int x, int z, int top, int bottom, NormalNoise patchNoise) {
        for (int y = top; y > bottom; y--) {
            double n = patchNoise.getValue(x, y * 2.0D, z);
            BlockState state;
            if (Math.floorMod(y + (int) Math.floor(n * 3.0D), 7) == 0) state = Blocks.BLACKSTONE.defaultBlockState();
            else if (n > 0.3D) state = Blocks.SMOOTH_BASALT.defaultBlockState();
            else state = Blocks.BASALT.defaultBlockState();
            chunk.setBlockState(cursor.set(x, y, z), state, false);
        }
    }

    private static void paintLand(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int x, int z, int top, int seaLevel,
                                  int slope, Part owner, double n1, double n2) {
        int above = top - seaLevel;
        int depth = Math.max(4, slope + 3);
        boolean beach = above <= 2 && slope <= 1;
        boolean summit = owner.kind() == Kind.CONE && owner.height() >= 20.0D && above > owner.height() * 0.72D;
        for (int k = 0; k < depth; k++) {
            int y = top - k;
            BlockState current = chunk.getBlockState(cursor.set(x, y, z));
            if (current.isAir() || !current.getFluidState().isEmpty()) break;
            chunk.setBlockState(cursor, material(owner, y, k, above, slope, beach, summit, n1, n2), false);
        }
    }

    private static BlockState material(Part owner, int y, int k, int above, int slope, boolean beach, boolean summit, double n1, double n2) {
        if (beach) return k < 2 ? Blocks.SAND.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
        if (owner.green()) {
            if (slope >= 4) return n1 > 0.0D ? Blocks.STONE.defaultBlockState() : Blocks.TUFF.defaultBlockState();
            if (slope >= 3) return k == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.DIRT.defaultBlockState();
            if (summit) return n1 > 0.0D ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.TUFF.defaultBlockState();
            if (k > 0) return Blocks.DIRT.defaultBlockState();
            return n2 > 0.45D ? Blocks.MOSS_BLOCK.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
        }
        if (slope >= 3) return STRATA[Math.floorMod(Math.floorDiv(y + (int) Math.floor(n1 * 2.0D), 2), STRATA.length)];
        if (above < 9 && n2 > 0.25D) return k == 0 ? Blocks.MOSS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState();
        if (n1 > 0.35D) return Blocks.TERRACOTTA.defaultBlockState();
        if (n1 < -0.4D) return k == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.DIRT.defaultBlockState();
        if (summit && n2 < -0.3D) return Blocks.GRAVEL.defaultBlockState();
        return k == 0 ? Blocks.RED_SAND.defaultBlockState() : Blocks.RED_SANDSTONE.defaultBlockState();
    }

    private static double smooth(double from, double to, double value) {
        double t = Mth.clamp((value - from) / (to - from), 0.0D, 1.0D);
        return t * t * (3.0D - 2.0D * t);
    }
}
