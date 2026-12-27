package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.AbyssalLavaBlock;
import net.tiew.operationWild.worldgen.OWIncandescentAbyss;

public class OWBasaltMonumentFeature extends Feature<NoneFeatureConfiguration> {
    private static final float CHANCE = 0.24F;
    private static final int TRIES = 4;
    private static final int SCAN_TOP = -212;
    private static final int ROOT = 12;
    private static final int HEADROOM = 5;
    private static final int MIN_HEIGHT = 14;
    private static final double CELL = 3.1D;

    public OWBasaltMonumentFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        if (random.nextFloat() >= CHANCE) return false;
        int minX = context.origin().getX() >> 4 << 4;
        int minZ = context.origin().getZ() >> 4 << 4;
        for (int i = 0; i < TRIES; i++) {
            int x = minX + 5 + random.nextInt(6);
            int z = minZ + 5 + random.nextInt(6);
            int floor = OWIncandescentAbyss.floor(level, x, z, SCAN_TOP, OWIncandescentAbyss.LAVA_LEVEL);
            if (floor == OWIncandescentAbyss.NONE || !OWIncandescentAbyss.isInside(level, x, z)) continue;
            int ceiling = OWIncandescentAbyss.ceiling(level, x, z, SCAN_TOP);
            int room = (ceiling == OWIncandescentAbyss.NONE ? OWIncandescentAbyss.HIGHEST : ceiling) - floor - HEADROOM;
            if (room < MIN_HEIGHT) continue;
            boolean lava = OWIncandescentAbyss.isLava(level.getBlockState(new BlockPos(x, floor, z)));
            BlockPos base = new BlockPos(x, floor, z);
            float pick = random.nextFloat();
            if (lava) {
                if (pick < 0.5F) arch(level, random, base, room);
                else organ(level, random, base, room);
            } else if (pick < 0.32F) organ(level, random, base, room);
            else if (pick < 0.56F) arch(level, random, base, room);
            else if (pick < 0.8F) monolith(level, random, base, room);
            else crown(level, random, base, room);
            return true;
        }
        return false;
    }

    private static BlockState basalt() {
        return Blocks.BASALT.defaultBlockState();
    }

    private static BlockState ember() {
        return OWBlocks.INCANDESCENT_ROCK.get().defaultBlockState();
    }

    private static BlockState rock(RandomSource random, float hot) {
        return random.nextFloat() < hot ? ember() : OWBlocks.SCORCHED_ROCK.get().defaultBlockState();
    }

    private static double hash(int a, int b, long salt) {
        return (Mth.getSeed(a, (int) salt, b) >>> 20 & 1023L) / 1023.0D;
    }

    private static void organ(WorldGenLevel level, RandomSource random, BlockPos base, int room) {
        double radius = 7.0D + random.nextDouble() * 4.5D;
        double height = Math.min(room, 18 + random.nextInt(24));
        double stretch = 1.0D + random.nextDouble() * 0.7D;
        double angle = random.nextDouble() * Math.PI;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        long salt = random.nextInt(1 << 20);
        int span = Mth.ceil(radius * stretch);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -span; dx <= span; dx++) {
            for (int dz = -span; dz <= span; dz++) {
                int row = 0;
                int line = 0;
                double nearest = Double.MAX_VALUE;
                double centerX = 0.0D;
                double centerZ = 0.0D;
                int guessRow = Mth.floor(dz / (CELL * 0.87D));
                for (int r = guessRow - 1; r <= guessRow + 2; r++) {
                    double shift = (r & 1) * 0.5D;
                    int guess = Mth.floor(dx / CELL - shift);
                    for (int c = guess - 1; c <= guess + 2; c++) {
                        double cx = (c + shift + (hash(c, r, salt) - 0.5D) * 0.3D) * CELL;
                        double cz = (r + (hash(r, c, salt + 1) - 0.5D) * 0.3D) * CELL * 0.87D;
                        double away = Mth.square(dx - cx) + Mth.square(dz - cz);
                        if (away >= nearest) continue;
                        nearest = away;
                        row = r;
                        line = c;
                        centerX = cx;
                        centerZ = cz;
                    }
                }
                double along = (centerX * cos + centerZ * sin) / stretch;
                double across = centerZ * cos - centerX * sin;
                double edge = Math.sqrt(along * along + across * across) / radius;
                if (edge >= 1.0D) continue;
                double jump = 0.72D + 0.4D * hash(line, row, salt + 2);
                int top = (int) Math.round(Math.min(room, height * (1.0D - Math.pow(edge, 1.35D)) * jump));
                if (top < 1) continue;
                boolean hot = hash(line, row, salt + 3) < 0.05D;
                for (int y = 1; y <= top; y++) {
                    OWIncandescentAbyss.fill(level, cursor.set(base.getX() + dx, base.getY() + y, base.getZ() + dz), hot && y == top ? ember() : basalt());
                }
                OWIncandescentAbyss.root(level, cursor.set(base.getX() + dx, base.getY() + 1, base.getZ() + dz), basalt(), ROOT);
            }
        }
    }

    private static void arch(WorldGenLevel level, RandomSource random, BlockPos base, int room) {
        double half = 10.0D + random.nextDouble() * 5.0D;
        double height = Math.min(room - 2, 18 + random.nextInt(14));
        double angle = random.nextDouble() * Math.PI;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double bend = (random.nextDouble() - 0.5D) * 6.0D;
        double skew = (random.nextDouble() - 0.5D) * 0.35D;
        double wave = random.nextDouble() * Mth.TWO_PI;
        int steps = 130;
        for (int i = 0; i <= steps; i++) {
            double t = 2.0D * i / steps - 1.0D;
            double lift = height * Math.pow(1.0D - Math.pow(Math.abs(t), 2.6D), 0.75D) * (1.0D + skew * t);
            double off = bend * (1.0D - t * t);
            double x = base.getX() + t * half * cos - off * sin;
            double z = base.getZ() + t * half * sin + off * cos;
            double thick = 1.9D + 1.7D * t * t + 0.45D * Math.sin(t * 7.0D + wave);
            ball(level, random, x, base.getY() + lift, z, thick, Math.abs(t) > 0.85D);
        }
        for (int i = 0; i < 7; i++) {
            double t = (random.nextDouble() * 2.0D - 1.0D) * 0.65D;
            double lift = height * Math.pow(1.0D - Math.pow(Math.abs(t), 2.6D), 0.75D) * (1.0D + skew * t);
            double off = bend * (1.0D - t * t);
            BlockPos.MutableBlockPos cursor = BlockPos.containing(base.getX() + t * half * cos - off * sin, base.getY() + lift - 1.5D, base.getZ() + t * half * sin + off * cos).mutable();
            int length = 2 + random.nextInt(4);
            for (int y = 0; y < length + 2; y++) OWIncandescentAbyss.fill(level, cursor.move(0, -1, 0), y == length + 1 ? ember() : basalt());
        }
    }

    private static void ball(WorldGenLevel level, RandomSource random, double x, double y, double z, double radius, boolean foot) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int span = Mth.ceil(radius);
        for (int dx = -span; dx <= span; dx++) {
            for (int dz = -span; dz <= span; dz++) {
                boolean rooted = false;
                for (int dy = -span; dy <= span; dy++) {
                    int px = Mth.floor(x) + dx;
                    int py = Mth.floor(y) + dy;
                    int pz = Mth.floor(z) + dz;
                    if (Mth.square(px + 0.5D - x) + Mth.square(py + 0.5D - y) + Mth.square(pz + 0.5D - z) > radius * radius) continue;
                    OWIncandescentAbyss.fill(level, cursor.set(px, py, pz), rock(random, 0.015F));
                    if (!foot || rooted) continue;
                    rooted = true;
                    OWIncandescentAbyss.root(level, cursor, rock(random, 0.0F), ROOT);
                }
            }
        }
    }

    private static void monolith(WorldGenLevel level, RandomSource random, BlockPos base, int room) {
        double height = Math.min(room, 22 + random.nextInt(22));
        double wide = 3.8D + random.nextDouble() * 2.0D;
        double deep = 2.2D + random.nextDouble() * 1.0D;
        double angle = random.nextDouble() * Math.PI;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double tilt = height * 0.16D * (random.nextDouble() * 2.0D - 1.0D);
        double slope = (random.nextBoolean() ? 1.0D : -1.0D) * (0.5D + random.nextDouble() * 0.6D);
        double wave = random.nextDouble() * Mth.TWO_PI;
        int span = Mth.ceil(wide + Math.abs(tilt)) + 1;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -span; dx <= span; dx++) {
            for (int dz = -span; dz <= span; dz++) {
                boolean rooted = false;
                for (int y = 1; y <= height; y++) {
                    double share = y / height;
                    double taper = 1.0D - 0.38D * share;
                    double along = dx * cos + dz * sin - tilt * share * share;
                    double across = dz * cos - dx * sin;
                    if (Math.abs(along) > wide * taper || Math.abs(across) > deep * taper) continue;
                    if (Math.abs(along) / (wide * taper) + Math.abs(across) / (deep * taper) > 1.55D) continue;
                    if (y > height - 4.0D + slope * along) continue;
                    double crack = along - 0.9D * Math.sin(y * 0.45D + wave);
                    BlockState state = basalt();
                    if (Math.abs(crack) < 0.75D) {
                        if (Math.abs(across) > deep * taper - 1.1D) continue;
                        state = ember();
                    }
                    OWIncandescentAbyss.fill(level, cursor.set(base.getX() + dx, base.getY() + y, base.getZ() + dz), state);
                    if (rooted) continue;
                    rooted = true;
                    if (y < 3) OWIncandescentAbyss.root(level, cursor, basalt(), ROOT);
                }
            }
        }
        for (int i = 0; i < 9; i++) {
            double turn = random.nextDouble() * Mth.TWO_PI;
            double away = wide + random.nextDouble() * 5.0D;
            int x = base.getX() + (int) Math.round(Math.cos(turn) * away);
            int z = base.getZ() + (int) Math.round(Math.sin(turn) * away);
            int floor = OWIncandescentAbyss.floor(level, x, z, base.getY() + 7, base.getY() - 6);
            if (floor == OWIncandescentAbyss.NONE || OWIncandescentAbyss.isLava(level.getBlockState(cursor.set(x, floor, z)))) continue;
            ball(level, random, x + 0.5D, floor + 1.0D, z + 0.5D, 0.9D + random.nextDouble() * 1.1D, false);
        }
    }

    private static void crown(WorldGenLevel level, RandomSource random, BlockPos base, int room) {
        double radius = 7.5D + random.nextDouble() * 3.0D;
        int fangs = 7 + random.nextInt(4);
        double turn = random.nextDouble() * Mth.TWO_PI;
        pool(level, random, base, radius - 2.5D);
        for (int i = 0; i < fangs; i++) {
            double angle = turn + Mth.TWO_PI * (i + (random.nextDouble() - 0.5D) * 0.4D) / fangs;
            double height = Math.min(room, 10 + random.nextInt(14));
            double thick = 1.7D + random.nextDouble() * 0.9D;
            int steps = (int) (height * 2.0D);
            for (int s = 0; s <= steps; s++) {
                double share = (double) s / steps;
                double away = radius + 1.4D * Math.sin(share * Math.PI) - 4.2D * share * share;
                ball(level, random, base.getX() + 0.5D + Math.cos(angle) * away, base.getY() + share * height, base.getZ() + 0.5D + Math.sin(angle) * away,
                        Math.max(0.65D, thick * (1.0D - 0.85D * share)), s < 2);
            }
        }
    }

    private static void pool(WorldGenLevel level, RandomSource random, BlockPos base, double radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        double shore = radius + 1.8D;
        int span = Mth.ceil(shore);
        for (int dx = -span; dx <= span; dx++) {
            for (int dz = -span; dz <= span; dz++) {
                double away = Math.sqrt(dx * dx + dz * dz) + 0.6D * Math.sin(dx * 1.3D + dz * 0.8D);
                if (away > shore) continue;
                int x = base.getX() + dx;
                int z = base.getZ() + dz;
                for (int y = 1; y <= 7; y++) {
                    if (OWIncandescentAbyss.isRock(level.getBlockState(cursor.set(x, base.getY() + y, z)))) OWIncandescentAbyss.set(level, cursor, Blocks.WATER.defaultBlockState());
                }
                OWIncandescentAbyss.root(level, cursor.set(x, base.getY() + 1, z), rock(random, 0.25F), ROOT);
                if (away > radius - 0.8D) continue;
                OWIncandescentAbyss.set(level, cursor.set(x, base.getY(), z), AbyssalLavaBlock.at(cursor, true, false));
                OWIncandescentAbyss.set(level, cursor.set(x, base.getY() - 1, z), AbyssalLavaBlock.at(cursor, false, false));
            }
        }
    }
}
