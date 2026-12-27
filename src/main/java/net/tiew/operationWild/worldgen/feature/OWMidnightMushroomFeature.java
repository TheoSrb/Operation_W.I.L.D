package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.worldgen.OWMidnightAbyss;
import net.tiew.operationWild.worldgen.OWDeepCaverns;
import net.tiew.operationWild.worldgen.OWWorldDepth;

public class OWMidnightMushroomFeature extends Feature<NoneFeatureConfiguration> {
    private static final int TRIES = 2;
    private static final int HIGHEST = -170;
    private static final int LOWEST = OWMidnightAbyss.VAPOR_LEVEL - 4;
    private static final int WALL_REACH = 9;
    private static final float SHELF_CHANCE = 0.4F;
    private static final float GIANT_CHANCE = 0.25F;
    private static final float COMPANION_CHANCE = 0.3F;
    private static final float DROWNED_CHANCE = 0.5F;
    private static final double FREE_SHARE = 0.97D;

    public OWMidnightMushroomFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int minX = context.origin().getX() >> 4 << 4;
        int minZ = context.origin().getZ() >> 4 << 4;
        boolean placed = false;
        for (int i = 0; i < TRIES; i++) {
            BlockPos start = new BlockPos(minX + random.nextInt(16), LOWEST + random.nextInt(HIGHEST - LOWEST), minZ + random.nextInt(16));
            if (!OWMidnightAbyss.isOpen(level.getBlockState(start)) || !OWMidnightAbyss.isInside(level, start.getX(), start.getZ())) continue;
            placed |= random.nextFloat() < SHELF_CHANCE ? shelves(level, random, start) : standing(level, random, start);
        }
        return placed;
    }

    private static BlockState cap(RandomSource random) {
        return (random.nextBoolean() ? OWBlocks.VIOLET_MIDNIGHT_MUSHROOM_BLOCK : OWBlocks.PINK_MIDNIGHT_MUSHROOM_BLOCK).get().defaultBlockState();
    }

    private static boolean standing(WorldGenLevel level, RandomSource random, BlockPos start) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        while (cursor.getY() > OWWorldDepth.MIN_Y + 1 && OWMidnightAbyss.isOpen(level.getBlockState(cursor))) cursor.move(0, -1, 0);
        if (!OWMidnightAbyss.isRock(level, cursor)) return false;
        BlockPos root = cursor.immutable();
        boolean drowned = root.getY() < OWMidnightAbyss.VAPOR_LEVEL;
        if (drowned && random.nextFloat() > DROWNED_CHANCE) return false;
        boolean giant = drowned || random.nextFloat() < GIANT_CHANCE;
        double radius = giant ? 4.4D + random.nextDouble() * 3.0D : 2.2D + random.nextDouble() * 2.2D;
        int height = giant ? 9 + random.nextInt(8) : 4 + random.nextInt(5);
        if (drowned) height += OWMidnightAbyss.VAPOR_LEVEL - root.getY() - 3;
        BlockState cap = cap(random);
        if (!grow(level, random, root, height, radius, cap)) return false;
        if (random.nextFloat() < COMPANION_CHANCE) companions(level, random, root, cap, radius);
        return true;
    }

    private static void companions(WorldGenLevel level, RandomSource random, BlockPos root, BlockState cap, double radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int count = 1 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            double away = 2.0D + random.nextDouble() * radius;
            cursor.set(root.getX() + (int) Math.round(Math.cos(angle) * away), root.getY() + 4, root.getZ() + (int) Math.round(Math.sin(angle) * away));
            for (int step = 0; step < 9 && OWMidnightAbyss.isOpen(level.getBlockState(cursor)); step++) cursor.move(0, -1, 0);
            if (!OWMidnightAbyss.isRock(level, cursor) || cursor.getY() < OWMidnightAbyss.VAPOR_LEVEL) continue;
            grow(level, random, cursor.immutable(), 2 + random.nextInt(3), 1.3D + random.nextDouble() * 1.2D, cap);
        }
    }

    private static boolean grow(WorldGenLevel level, RandomSource random, BlockPos root, int height, double radius, BlockState cap) {
        double angle = random.nextDouble() * Mth.TWO_PI;
        double lean = Math.min(radius * 0.55D, height * 0.3D) * random.nextDouble();
        double leanX = Math.cos(angle) * lean;
        double leanZ = Math.sin(angle) * lean;
        BlockPos crown = root.offset((int) Math.round(leanX), height, (int) Math.round(leanZ));
        if (!fits(level, crown, radius, null)) return false;
        double trunk = radius < 3.0D ? 0.4D : radius < 5.0D ? 1.1D : 1.6D;
        BlockState stem = OWBlocks.MIDNIGHT_MUSHROOM_STEM.get().defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = 1; y < height; y++) {
            double share = (double) y / height;
            double bend = share * share;
            double thick = trunk * (1.25D - 0.45D * share);
            double centerX = root.getX() + leanX * bend;
            double centerZ = root.getZ() + leanZ * bend;
            int span = Mth.ceil(thick);
            for (int dx = -span; dx <= span + 1; dx++) {
                for (int dz = -span; dz <= span + 1; dz++) {
                    int x = Mth.floor(centerX) + dx;
                    int z = Mth.floor(centerZ) + dz;
                    boolean core = x == (int) Math.round(centerX) && z == (int) Math.round(centerZ);
                    if (!core && Mth.square(x - centerX) + Mth.square(z - centerZ) > thick * thick) continue;
                    fill(level, cursor.set(x, root.getY() + y, z), stem);
                    if (y == 1) anchor(level, cursor, stem);
                }
            }
        }
        disc(level, crown, radius, cap, null);
        return true;
    }

    private static void anchor(WorldGenLevel level, BlockPos.MutableBlockPos cursor, BlockState stem) {
        for (int i = 0; i < 4; i++) {
            if (!OWMidnightAbyss.isOpen(level.getBlockState(cursor.move(0, -1, 0)))) return;
            fill(level, cursor, stem);
        }
    }

    private static boolean shelves(WorldGenLevel level, RandomSource random, BlockPos start) {
        Direction toWall = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos.MutableBlockPos cursor = start.mutable();
        BlockState cap = cap(random);
        double radius = 3.0D + random.nextDouble() * 4.0D;
        int count = 1 + random.nextInt(3);
        boolean placed = false;
        for (int i = 0; i < count; i++) {
            int y = start.getY() + i * (3 + (int) (radius * 0.4D));
            if (y <= OWMidnightAbyss.VAPOR_LEVEL + 2 || y > HIGHEST) return placed;
            cursor.set(start.getX(), y, start.getZ());
            int steps = 0;
            while (steps < WALL_REACH && OWMidnightAbyss.isOpen(level.getBlockState(cursor))) {
                cursor.move(toWall);
                steps++;
            }
            if (steps == 0 || steps == WALL_REACH || !OWMidnightAbyss.isRock(level, cursor)) return placed;
            BlockPos center = cursor.immutable();
            double size = radius * (1.0D - 0.25D * i) * (0.85D + 0.3D * random.nextDouble());
            if (!fits(level, center, size, toWall.getOpposite())) return placed;
            disc(level, center, size, cap, toWall.getOpposite());
            placed = true;
        }
        return placed;
    }

    private static boolean outside(int dx, int dz, Direction outward) {
        return outward != null && dx * outward.getStepX() + dz * outward.getStepZ() < 0;
    }

    private static boolean fits(WorldGenLevel level, BlockPos center, double radius, Direction outward) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int span = Mth.ceil(radius);
        int open = 0;
        int total = 0;
        for (int dx = -span; dx <= span; dx++) {
            for (int dz = -span; dz <= span; dz++) {
                if (dx * dx + dz * dz > radius * radius || outside(dx, dz, outward)) continue;
                if (outward != null && dx * outward.getStepX() + dz * outward.getStepZ() == 0) continue;
                for (int dy = -1; dy <= 2; dy++) {
                    total++;
                    if (OWMidnightAbyss.isOpen(level.getBlockState(cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz)))) open++;
                }
            }
        }
        return open >= total * (outward == null ? FREE_SHARE : FREE_SHARE * 0.75D);
    }

    private static void disc(WorldGenLevel level, BlockPos center, double radius, BlockState cap, Direction outward) {
        BlockState gills = OWBlocks.MIDNIGHT_MUSHROOM_GILLS.get().defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        double dome = Math.max(1.0D, radius * (outward == null ? 0.42D : 0.3D));
        double lip = radius >= 3.0D ? radius - 1.1D : radius + 1.0D;
        int span = Mth.ceil(radius);
        for (int dx = -span; dx <= span; dx++) {
            for (int dz = -span; dz <= span; dz++) {
                double away = Math.sqrt(dx * dx + dz * dz);
                if (away > radius || outside(dx, dz, outward)) continue;
                int top = (int) Math.round(dome * Math.sqrt(1.0D - Mth.square(away / (radius + 0.5D))) - 0.35D);
                for (int dy = 0; dy <= top; dy++) fill(level, cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz), cap);
                fill(level, cursor.set(center.getX() + dx, center.getY() - 1, center.getZ() + dz), away > lip ? cap : gills);
            }
        }
    }

    private static void fill(WorldGenLevel level, BlockPos.MutableBlockPos cursor, BlockState state) {
        BlockState current = level.getBlockState(cursor);
        if (current.is(OWBlocks.MIDNIGHT_ALGAE.get())) {
            BlockPos below = cursor.below();
            while (level.getBlockState(below).is(OWBlocks.MIDNIGHT_ALGAE.get())) {
                level.setBlock(below, Blocks.WATER.defaultBlockState(), 2);
                below = below.below();
            }
        }
        if (current.is(OWBlocks.TALL_MIDNIGHT_ALGAE.get())) {
            boolean upper = current.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER;
            level.setBlock(upper ? cursor.below() : cursor.above(), Blocks.WATER.defaultBlockState(), 2);
        }
        if (OWMidnightAbyss.isOpen(current)) level.setBlock(cursor, state, 2);
    }
}
