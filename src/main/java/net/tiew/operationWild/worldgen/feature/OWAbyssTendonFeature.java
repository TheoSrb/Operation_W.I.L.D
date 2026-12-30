package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.block.custom.AbyssalTendonBlock;
import net.tiew.operationWild.worldgen.OWBiologicalAbyss;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class OWAbyssTendonFeature extends Feature<NoneFeatureConfiguration> {
    private static final float CHANCE = 0.2F;
    private static final int MIN_ROOM = 16;
    private static final int RAYS = 12;
    private static final double REACH = 21.0D;
    private static final double MIN_LENGTH = 7.0D;
    private static final double OPPOSED = -0.35D;
    private static final double APART = 0.55D;
    private static final int MAX_BRANCHES = 3;
    private static final double ROOT_DEPTH = 1.5D;
    private static final int SMALLEST_PIECE = 24;
    private static final int SPILL = 16;

    public OWAbyssTendonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        if (random.nextFloat() > CHANCE) return false;
        int x = (context.origin().getX() >> 4 << 4) + 6 + random.nextInt(4);
        int z = (context.origin().getZ() >> 4 << 4) + 6 + random.nextInt(4);
        if (!OWBiologicalAbyss.isInside(level, x, z)) return false;
        Vec3 heart = heart(level, random, x, z);
        if (heart == null) return false;

        List<Vec3> roots = roots(level, random, heart);
        if (roots.size() < 2) return false;
        Vec3 first = roots.getFirst();
        Vec3 toFirst = first.subtract(heart).normalize();
        Vec3 second = null;
        for (Vec3 root : roots) {
            if (root.subtract(heart).normalize().dot(toFirst) < OPPOSED) {
                second = root;
                break;
            }
        }
        if (second == null) return false;

        Vec3 bend = heart.scale(2.0D).subtract(first.add(second).scale(0.5D));
        double phase = random.nextDouble() * Mth.TWO_PI;
        Map<BlockPos, Direction.Axis> flesh = new LinkedHashMap<>();
        ChunkPos home = new ChunkPos(context.origin());
        strand(level, flesh, home, first, bend, second, 2.3D, 1.15D, 2.1D, phase);
        List<Vec3> used = new ArrayList<>(List.of(toFirst, second.subtract(heart).normalize()));
        int branches = 1 + random.nextInt(MAX_BRANCHES);
        for (Vec3 root : roots) {
            if (branches == 0) break;
            Vec3 way = root.subtract(heart).normalize();
            if (used.stream().anyMatch(other -> other.dot(way) > APART)) continue;
            used.add(way);
            Vec3 start = curve(first, bend, second, 0.35D + random.nextDouble() * 0.3D);
            Vec3 sag = start.add(root).scale(0.5D).add(0.0D, root.y > start.y ? -2.5D : 2.0D, 0.0D);
            strand(level, flesh, home, start, sag, root, 1.0D, 0.85D, 1.5D, phase + branches);
            branches--;
        }
        return grow(level, flesh);
    }

    private static boolean grow(WorldGenLevel level, Map<BlockPos, Direction.Axis> flesh) {
        Set<BlockPos> seen = new HashSet<>();
        boolean placed = false;
        for (BlockPos start : flesh.keySet()) {
            if (!seen.add(start)) continue;
            List<BlockPos> piece = new ArrayList<>(List.of(start));
            for (int i = 0; i < piece.size(); i++) {
                BlockPos pos = piece.get(i);
                for (BlockPos beside : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                    if (!flesh.containsKey(beside)) continue;
                    BlockPos next = beside.immutable();
                    if (seen.add(next)) piece.add(next);
                }
            }
            if (piece.size() < SMALLEST_PIECE) continue;
            piece.forEach(pos -> level.setBlock(pos, AbyssalTendonBlock.at(pos, flesh.get(pos)), 2));
            placed = true;
        }
        return placed;
    }

    private static @Nullable Vec3 heart(WorldGenLevel level, RandomSource random, int x, int z) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int top = 0;
        int best = 0;
        int run = 0;
        for (int y = OWBiologicalAbyss.LOWEST; y <= OWBiologicalAbyss.HIGHEST; y++) {
            run = OWBiologicalAbyss.isWater(level, cursor.set(x, y, z)) ? run + 1 : 0;
            if (run <= best) continue;
            best = run;
            top = y;
        }
        if (best < MIN_ROOM) return null;
        double height = Math.min(best * (0.4D + random.nextDouble() * 0.3D), 17.0D);
        return new Vec3(x + 0.5D, top - best + 1 + height, z + 0.5D);
    }

    private static List<Vec3> roots(WorldGenLevel level, RandomSource random, Vec3 heart) {
        List<Vec3> roots = new ArrayList<>();
        double turn = random.nextDouble() * Mth.TWO_PI;
        for (int i = 0; i < RAYS; i++) {
            double yaw = turn + (i + random.nextDouble() * 0.6D) * Mth.TWO_PI / RAYS;
            double pitch = Math.toRadians(i % 4 == 3 ? 25.0D + random.nextDouble() * 35.0D : -20.0D - random.nextDouble() * 40.0D);
            Vec3 way = new Vec3(Math.cos(yaw) * Math.cos(pitch), Math.sin(pitch), Math.sin(yaw) * Math.cos(pitch));
            for (double length = 1.0D; length < REACH * 1.6D; length += 0.5D) {
                Vec3 point = heart.add(way.scale(length));
                if (Math.abs(point.x - heart.x) > REACH || Math.abs(point.z - heart.z) > REACH) break;
                if (OWBiologicalAbyss.isWater(level, BlockPos.containing(point))) continue;
                if (length >= MIN_LENGTH) roots.add(heart.add(way.scale(length + ROOT_DEPTH)));
                break;
            }
        }
        roots.sort(Comparator.comparingDouble(root -> -root.distanceToSqr(heart)));
        return roots;
    }

    private static Vec3 curve(Vec3 from, Vec3 bend, Vec3 to, double t) {
        double rest = 1.0D - t;
        return from.scale(rest * rest).add(bend.scale(2.0D * rest * t)).add(to.scale(t * t));
    }

    private static void strand(WorldGenLevel level, Map<BlockPos, Direction.Axis> flesh, ChunkPos home, Vec3 from, Vec3 bend, Vec3 to, double startRadius, double middleRadius, double endRadius, double phase) {
        int steps = Math.max(8, (int) (from.distanceTo(bend) + bend.distanceTo(to)) * 2);
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            Vec3 point = curve(from, bend, to, t).add(Math.sin(t * 7.0D + phase) * 0.8D, 0.0D, Math.cos(t * 6.0D + phase) * 0.8D);
            Vec3 way = curve(from, bend, to, Math.min(1.0D, t + 0.03D)).subtract(curve(from, bend, to, Math.max(0.0D, t - 0.03D)));
            double side = 2.0D * t - 1.0D;
            double radius = middleRadius + ((side < 0.0D ? startRadius : endRadius) - middleRadius) * side * side;
            knot(level, flesh, held(home, point, radius), radius, Direction.getNearest(way.x, way.y, way.z).getAxis());
        }
    }

    private static Vec3 held(ChunkPos home, Vec3 point, double radius) {
        return new Vec3(Mth.clamp(point.x, home.getMinBlockX() - SPILL + radius, home.getMaxBlockX() + 1 + SPILL - radius), point.y,
                Mth.clamp(point.z, home.getMinBlockZ() - SPILL + radius, home.getMaxBlockZ() + 1 + SPILL - radius));
    }

    private static void knot(WorldGenLevel level, Map<BlockPos, Direction.Axis> flesh, Vec3 point, double radius, Direction.Axis axis) {
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(point.subtract(radius, radius, radius)), BlockPos.containing(point.add(radius, radius, radius)))) {
            if (Vec3.atCenterOf(pos).distanceToSqr(point) > radius * radius || !level.ensureCanWrite(pos)) continue;
            if (level.getBlockState(pos).is(Blocks.WATER)) flesh.putIfAbsent(pos.immutable(), axis);
        }
    }
}
