package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class OWScarletSkeletonFeature extends Feature<NoneFeatureConfiguration> {
    private static final int TAIL = -14;
    private static final int FIRST_RIB = -5;
    private static final int LAST_RIB = 7;
    private static final int SKULL = 8;
    private static final int SNOUT = 14;

    private record Frame(WorldGenLevel level, BlockPos origin, Direction forward, double bend) {
        BlockPos at(double along, double side, double height) {
            Direction right = forward.getClockWise();
            double lateral = side + bend * along * along / 100.0D;
            int s = (int) Math.round(along);
            int l = (int) Math.round(lateral);
            return new BlockPos(origin.getX() + forward.getStepX() * s + right.getStepX() * l,
                    (int) Math.round(ground(along) + height),
                    origin.getZ() + forward.getStepZ() * s + right.getStepZ() * l);
        }

        private double ground(double along) {
            double sum = 0.0D;
            for (int offset = -3; offset <= 3; offset += 3) {
                double s = Mth.clamp(along + offset, TAIL, SNOUT);
                int x = origin.getX() + (int) Math.round(forward.getStepX() * s);
                int z = origin.getZ() + (int) Math.round(forward.getStepZ() * s);
                sum += Mth.clamp(level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z), origin.getY() - 3, origin.getY() + 3);
            }
            return sum / 3.0D - 1.0D;
        }
    }

    public OWScarletSkeletonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!OWScarletRockFeature.suits(level, origin) || !OWScarletRockFeature.clear(level, origin)) return false;
        int[][] before = OWScarletRockFeature.heights(level, origin);
        Direction forward = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Frame frame = new Frame(level, origin, forward, (random.nextDouble() - 0.5D) * 3.0D);

        line(level, frame.at(TAIL, 0.0D, -0.4D), frame.at(TAIL + 3, 0.0D, 0.0D));
        for (int s = TAIL + 3; s < SKULL; s++) {
            line(level, frame.at(s, 0.0D, 0.2D), frame.at(s + 1, 0.0D, 0.2D));
            if (s % 2 == 0 && s < FIRST_RIB) bone(level, frame.at(s, 0.0D, 1.2D), Direction.Axis.Y);
        }
        for (int side = -1; side <= 1; side += 2) {
            line(level, frame.at(TAIL + 1, 0.0D, 0.0D), frame.at(TAIL, side * 3.0D, 0.6D));
        }
        double size = 0.85D + random.nextDouble() * 0.3D;
        for (int s = FIRST_RIB; s <= LAST_RIB; s += 2) {
            double swell = Math.sin(Math.PI * (s - FIRST_RIB + 2.5D) / (LAST_RIB - FIRST_RIB + 4.0D));
            for (int side = -1; side <= 1; side += 2) {
                if (random.nextFloat() < 0.08F) continue;
                double kept = random.nextFloat() < 0.25F ? 0.45D + random.nextDouble() * 0.3D : 1.0D;
                rib(level, frame, s, side, (2.6D + 2.9D * swell) * size, (3.6D + 5.0D * swell) * size, kept);
            }
        }
        skull(level, frame);
        OWScarletRockFeature.replant(level, random, origin, before);
        return true;
    }

    private static void rib(WorldGenLevel level, Frame frame, int along, int side, double width, double height, double kept) {
        BlockPos previous = frame.at(along, 0.0D, 0.2D);
        for (int i = 1; i <= 12; i++) {
            double t = i / 12.0D;
            if (t > kept) return;
            double angle = t * Math.PI * 0.8D;
            BlockPos next = frame.at(along - 1.2D * t, side * width * Math.sin(angle), 0.2D + height * (1.0D - Math.cos(angle)) / 1.81D);
            line(level, previous, next);
            previous = next;
        }
    }

    private static void skull(WorldGenLevel level, Frame frame) {
        Direction.Axis axis = frame.forward().getAxis();
        for (int s = SKULL; s <= SNOUT; s++) {
            double t = (s - SKULL) / (double) (SNOUT - SKULL);
            int half = t < 0.4D ? 2 : t < 0.8D ? 1 : 0;
            int top = t < 0.4D ? 3 : t < 0.7D ? 2 : 1;
            for (int side = -half; side <= half; side++) {
                for (int y = 0; y <= top; y++) {
                    boolean socket = s == SKULL + 1 && Math.abs(side) == 2 && y == 2;
                    boolean corner = Math.abs(side) == 2 && y == top;
                    if (!socket && !corner) bone(level, frame.at(s, side, y), axis);
                }
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            BlockPos previous = frame.at(SKULL, side * 2.0D, 0.0D);
            for (int s = SKULL + 1; s <= SNOUT; s++) {
                double t = (s - SKULL) / (double) (SNOUT - SKULL);
                BlockPos next = frame.at(s, side * (2.0D + 1.6D * Math.sin(Math.PI * t * 0.9D)), 0.0D);
                line(level, previous, next);
                previous = next;
            }
        }
    }

    private static void line(WorldGenLevel level, BlockPos from, BlockPos to) {
        int x = from.getX();
        int y = from.getY();
        int z = from.getZ();
        Direction.Axis main = dominant(to.getX() - x, to.getY() - y, to.getZ() - z);
        bone(level, from, main);
        while (x != to.getX() || y != to.getY() || z != to.getZ()) {
            Direction.Axis step = dominant(to.getX() - x, to.getY() - y, to.getZ() - z);
            if (step == Direction.Axis.X) x += Integer.signum(to.getX() - x);
            else if (step == Direction.Axis.Y) y += Integer.signum(to.getY() - y);
            else z += Integer.signum(to.getZ() - z);
            bone(level, new BlockPos(x, y, z), step);
        }
    }

    private static Direction.Axis dominant(int dx, int dy, int dz) {
        int ax = Math.abs(dx);
        int ay = Math.abs(dy);
        int az = Math.abs(dz);
        if (ay >= ax && ay >= az) return Direction.Axis.Y;
        return ax >= az ? Direction.Axis.X : Direction.Axis.Z;
    }

    private static void bone(WorldGenLevel level, BlockPos pos, Direction.Axis axis) {
        OWScarletRockFeature.set(level, pos, Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis));
    }
}
