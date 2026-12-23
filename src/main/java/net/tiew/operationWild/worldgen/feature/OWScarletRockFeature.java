package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class OWScarletRockFeature extends Feature<NoneFeatureConfiguration> {
    private static final int LOWEST = -18;
    private static final int HIGHEST = 24;
    private static final int FOOT_REACH = 10;
    private static final int MAX_REACH = 15;

    private record Outline(double a1, double p1, double a2, double p2, double a3, double p3) {
        static Outline random(RandomSource random, double strength) {
            return new Outline((0.08D + random.nextDouble() * 0.10D) * strength, random.nextDouble() * Mth.TWO_PI,
                    (0.05D + random.nextDouble() * 0.09D) * strength, random.nextDouble() * Mth.TWO_PI,
                    (0.03D + random.nextDouble() * 0.05D) * strength, random.nextDouble() * Mth.TWO_PI);
        }

        double at(double angle) {
            return 1.0D + a1 * Math.sin(angle + p1) + a2 * Math.sin(2.0D * angle + p2) + a3 * Math.sin(5.0D * angle + p3);
        }
    }

    public OWScarletRockFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!suits(level, origin) || landmark(level, origin)) return false;
        int[][] before = heights(level, origin);
        float roll = random.nextFloat();
        if (roll < 0.20F) {
            int base = origin.getY() - 1;
            if (random.nextFloat() < 0.65F) base = terrace(level, random, origin, 6.0D + random.nextDouble() * 3.0D, 2 + random.nextInt(2));
            mushroom(level, random, origin.atY(base));
        } else if (roll < 0.42F) {
            arch(level, random, origin);
        } else if (roll < 0.74F) {
            terrace(level, random, origin, 7.0D + random.nextDouble() * 4.0D, 2 + random.nextInt(4));
            if (random.nextFloat() < 0.5F) boulder(level, random, origin.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4));
        } else {
            int count = 1 + random.nextInt(3);
            for (int i = 0; i < count; i++) {
                boulder(level, random, origin.offset(random.nextInt(13) - 6, 0, random.nextInt(13) - 6));
            }
        }
        replant(level, random, origin, before);
        return true;
    }

    static boolean suits(WorldGenLevel level, BlockPos origin) {
        return origin.getY() >= LOWEST && origin.getY() <= HIGHEST && level.getBlockState(origin).is(Blocks.WATER) && flat(level, origin);
    }

    private static boolean landmark(WorldGenLevel level, BlockPos origin) {
        for (int dx = -12; dx <= 12; dx += 2) {
            for (int dz = -12; dz <= 12; dz += 2) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                BlockState top = level.getBlockState(new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) - 1, z));
                if (top.is(Blocks.BONE_BLOCK) || top.is(Blocks.GRAVEL) || top.is(Blocks.BLACKSTONE)) return true;
            }
        }
        return false;
    }

    static boolean clear(WorldGenLevel level, BlockPos origin) {
        int occupied = 0;
        for (int dx = -12; dx <= 12; dx += 4) {
            for (int dz = -12; dz <= 12; dz += 4) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                if (level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) > floor(level, x, z)) occupied++;
            }
        }
        return occupied <= 5;
    }

    static int[][] heights(WorldGenLevel level, BlockPos origin) {
        int[][] before = new int[MAX_REACH * 2 + 1][MAX_REACH * 2 + 1];
        for (int dx = -MAX_REACH; dx <= MAX_REACH; dx++) {
            for (int dz = -MAX_REACH; dz <= MAX_REACH; dz++) {
                before[dx + MAX_REACH][dz + MAX_REACH] = level.getHeight(Heightmap.Types.OCEAN_FLOOR, origin.getX() + dx, origin.getZ() + dz);
            }
        }
        return before;
    }

    static void replant(WorldGenLevel level, RandomSource random, BlockPos origin, int[][] before) {
        for (int dx = -MAX_REACH; dx <= MAX_REACH; dx++) {
            for (int dz = -MAX_REACH; dz <= MAX_REACH; dz++) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                if (level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) != before[dx + MAX_REACH][dz + MAX_REACH]) {
                    OWScarletMeadowFeature.plant(level, random, x, z);
                }
            }
        }
    }

    private static void arch(WorldGenLevel level, RandomSource random, BlockPos origin) {
        double half = 5.5D + random.nextDouble() * 3.5D;
        double height = 7.0D + random.nextDouble() * 6.0D;
        double foot = 2.3D + random.nextDouble() * 1.0D;
        double keystone = 1.5D + random.nextDouble() * 0.7D;
        double turn = random.nextDouble() * Math.PI;
        double skew = (random.nextDouble() - 0.5D) * 4.0D;
        double phase = random.nextDouble() * Mth.TWO_PI;
        int strata = random.nextInt(16);
        int base = origin.getY() - 2;
        double cos = Math.cos(turn);
        double sin = Math.sin(turn);
        int steps = 24;
        int tall = Mth.ceil(height + foot) + 1;
        for (int dx = -MAX_REACH; dx <= MAX_REACH; dx++) {
            for (int dz = -MAX_REACH; dz <= MAX_REACH; dz++) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int highest = Integer.MIN_VALUE;
                for (int dy = 0; dy <= tall; dy++) {
                    boolean inside = false;
                    for (int i = 0; i <= steps && !inside; i++) {
                        double a = Math.PI * i / steps;
                        double along = -half * Math.cos(a);
                        double across = skew * Math.sin(a) * Math.cos(a);
                        double rise = height * Math.pow(Math.sin(a), 0.8D);
                        double radius = Mth.lerp(Math.sin(a), foot, keystone) * (1.0D + 0.16D * Math.sin(5.0D * a + phase) + 0.08D * Math.sin(dy * 1.3D + phase));
                        double px = dx - (along * cos - across * sin);
                        double pz = dz - (along * sin + across * cos);
                        inside = px * px + pz * pz + Mth.square(dy - rise) < radius * radius;
                    }
                    if (!inside) continue;
                    int y = base + dy;
                    if (dy == 0) fill(level, x, z, y, y, strata, true);
                    else set(level, new BlockPos(x, y, z), rock(x, y, z, strata, true));
                    highest = y;
                }
                if (highest > base + 3 && random.nextFloat() < 0.6F) {
                    BlockPos crest = new BlockPos(x, highest, z);
                    if (level.getBlockState(crest.below()).isFaceSturdy(level, crest.below(), Direction.UP)) set(level, crest, Blocks.SAND.defaultBlockState());
                }
            }
        }
    }

    private static boolean flat(WorldGenLevel level, BlockPos origin) {
        for (int dx = -8; dx <= 8; dx += 8) {
            for (int dz = -8; dz <= 8; dz += 8) {
                if (Math.abs(floor(level, origin.getX() + dx, origin.getZ() + dz) - origin.getY()) > 5) return false;
            }
        }
        return true;
    }

    static int floor(WorldGenLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
    }

    private static int terrace(WorldGenLevel level, RandomSource random, BlockPos origin, double radius, int height) {
        Outline outline = Outline.random(random, 1.3D);
        double stretch = 0.75D + random.nextDouble() * 0.25D;
        double turn = random.nextDouble() * Math.PI;
        int strata = random.nextInt(16);
        int reach = Math.min(MAX_REACH, Mth.ceil(radius * 1.4D));
        int base = origin.getY() - 1;
        double cos = Math.cos(turn);
        double sin = Math.sin(turn);
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double u = dx * cos + dz * sin;
                double v = (dz * cos - dx * sin) / stretch;
                double t = Math.sqrt(u * u + v * v) / (radius * outline.at(Math.atan2(v, u)));
                if (t >= 1.0D) continue;
                int rise = Mth.ceil(height * Math.min(1.0D, (1.0D - t) * 2.6D));
                int top = base + rise;
                fill(level, origin.getX() + dx, origin.getZ() + dz, base, top, strata, false);
                boolean ledge = rise < height || t > 0.55D;
                if (random.nextFloat() < (ledge ? 0.45F : 0.85F)) {
                    set(level, new BlockPos(origin.getX() + dx, top, origin.getZ() + dz), Blocks.SAND.defaultBlockState());
                }
            }
        }
        return base + height;
    }

    private static void mushroom(WorldGenLevel level, RandomSource random, BlockPos base) {
        double radius = 3.6D + random.nextDouble() * 3.4D;
        int height = Mth.ceil(radius * (1.7D + random.nextDouble() * 0.7D)) + 1;
        double waist = 0.36D + random.nextDouble() * 0.12D;
        double leanX = (random.nextDouble() - 0.5D) * 2.0D;
        double leanZ = (random.nextDouble() - 0.5D) * 2.0D;
        BlockPos top = stem(level, random, base, radius, height, waist, leanX, leanZ);
        if (radius > 4.6D && random.nextFloat() < 0.2F) {
            double upper = radius * (0.55D + random.nextDouble() * 0.12D);
            stem(level, random, top, upper, Mth.ceil(upper * 2.0D), waist + 0.06D, 0.0D, 0.0D);
        }
    }

    private static BlockPos stem(WorldGenLevel level, RandomSource random, BlockPos base, double radius, int height, double waist, double leanX, double leanZ) {
        Outline outline = Outline.random(random, 0.8D);
        int strata = random.nextInt(16);
        int reach = Math.min(MAX_REACH, Mth.ceil(radius * 1.25D) + 1);
        for (int i = 1; i <= height; i++) {
            double t = i / (double) height;
            double layer = Math.max(1.5D, radius * profile(t, waist));
            double cx = leanX * t;
            double cz = leanZ * t;
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    double px = dx - cx;
                    double pz = dz - cz;
                    double edge = layer * outline.at(Math.atan2(pz, px));
                    if (px * px + pz * pz > edge * edge) continue;
                    int x = base.getX() + dx;
                    int z = base.getZ() + dz;
                    int y = base.getY() + i;
                    if (i == 1) fill(level, x, z, y, y, strata, true);
                    boolean crown = i == height && random.nextFloat() < 0.8F;
                    set(level, new BlockPos(x, y, z), crown ? Blocks.SAND.defaultBlockState() : rock(x, y, z, strata, true));
                }
            }
        }
        return base.offset((int) Math.round(leanX), height, (int) Math.round(leanZ));
    }

    private static double profile(double t, double waist) {
        if (t < 0.38D) return Mth.lerp(smooth(t / 0.38D), Math.min(0.85D, waist * 1.9D), waist);
        if (t < 0.84D) return Mth.lerp(smooth((t - 0.38D) / 0.46D), waist, 1.0D);
        return 1.0D - 0.14D * Mth.square((t - 0.84D) / 0.16D);
    }

    private static void boulder(WorldGenLevel level, RandomSource random, BlockPos near) {
        int ground = floor(level, near.getX(), near.getZ()) - 1;
        if (ground < LOWEST || ground > HIGHEST) return;
        double radius = 1.4D + random.nextDouble() * 1.7D;
        double squash = 0.65D + random.nextDouble() * 0.3D;
        int strata = random.nextInt(16);
        int reach = Mth.ceil(radius) + 1;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                for (int dy = -1; dy <= reach; dy++) {
                    double distance = dx * dx + dz * dz + Mth.square(dy / squash);
                    if (distance > Mth.square(radius + (random.nextDouble() - 0.5D) * 0.4D)) continue;
                    int x = near.getX() + dx;
                    int z = near.getZ() + dz;
                    if (dy == -1) fill(level, x, z, ground + dy, ground + dy, strata, false);
                    else set(level, new BlockPos(x, ground + dy, z), rock(x, ground + dy, z, strata, false));
                }
            }
        }
    }

    private static void fill(WorldGenLevel level, int x, int z, int from, int to, int strata, boolean dark) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = from; y <= to; y++) {
            set(level, cursor.set(x, y, z), rock(x, y, z, strata, dark));
        }
        for (int y = from - 1; y >= from - FOOT_REACH; y--) {
            if (level.getBlockState(cursor.set(x, y, z)).isFaceSturdy(level, cursor, Direction.UP)) return;
            set(level, cursor, rock(x, y, z, strata, dark));
        }
    }

    static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState above = level.getBlockState(pos.above());
        if (above.getBlock() instanceof TallSeagrassBlock && above.getValue(TallSeagrassBlock.HALF) == DoubleBlockHalf.UPPER) {
            level.setBlock(pos.above(), Blocks.WATER.defaultBlockState(), 2);
        }
        BlockState below = level.getBlockState(pos.below());
        if (below.getBlock() instanceof TallSeagrassBlock && below.getValue(TallSeagrassBlock.HALF) == DoubleBlockHalf.LOWER) {
            level.setBlock(pos.below(), Blocks.WATER.defaultBlockState(), 2);
        }
        level.setBlock(pos, state, 2);
    }

    private static BlockState rock(int x, int y, int z, int strata, boolean dark) {
        int wave = (int) Math.round(1.2D * Math.sin(x * 0.35D + strata) + 1.2D * Math.sin(z * 0.31D - strata));
        long hash = Mth.getSeed(x, y, z) >>> 16 & 15L;
        int band = Math.floorMod(y * 2 + wave + strata, 12);
        if (dark) {
            if (band < 5) return (hash < 3L ? Blocks.STONE : Blocks.TUFF).defaultBlockState();
            if (band < 8) return Blocks.ANDESITE.defaultBlockState();
            return (hash < 4L ? Blocks.ANDESITE : Blocks.STONE).defaultBlockState();
        }
        if (band < 2) return Blocks.CALCITE.defaultBlockState();
        if (band < 6) return Blocks.ANDESITE.defaultBlockState();
        return (hash < 3L ? Blocks.TUFF : Blocks.STONE).defaultBlockState();
    }

    private static double smooth(double t) {
        double c = Mth.clamp(t, 0.0D, 1.0D);
        return c * c * (3.0D - 2.0D * c);
    }
}
