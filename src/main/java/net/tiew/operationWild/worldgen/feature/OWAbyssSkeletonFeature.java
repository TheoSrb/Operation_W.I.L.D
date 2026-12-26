package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.worldgen.OWOilAbyss;

public class OWAbyssSkeletonFeature extends Feature<NoneFeatureConfiguration> {
    private static final double TAIL = -14.0D;
    private static final double FIRST_RIB = -5.0D;
    private static final double LAST_RIB = 6.5D;
    private static final double SKULL = 8.0D;
    private static final double SNOUT = 14.0D;
    private static final double GIANT = 1.38D;
    private static final int SEARCH_TOP = OWOilAbyss.LAKE_LEVEL + 20;
    private static final int UNEVEN = 3;
    private static final int REACH = 23;
    private static final int CLEARANCE = 12;
    private static final int RIB_STEPS = 18;

    private record Frame(WorldGenLevel level, BlockPos center, double cos, double sin, double bend, double scale) {
        BlockPos at(double along, double side, double height) {
            double s = along * scale;
            double l = side * scale + bend * along * along / 100.0D;
            return new BlockPos(center.getX() + (int) Math.round(cos * s - sin * l), (int) Math.round(ground(along) + height * scale),
                    center.getZ() + (int) Math.round(sin * s + cos * l));
        }

        private double ground(double along) {
            double sum = 0.0D;
            for (int offset = -4; offset <= 4; offset += 2) {
                double s = Mth.clamp(along + offset, TAIL, SNOUT) * scale;
                int floor = OWOilAbyss.floor(level, center.getX() + (int) Math.round(cos * s), center.getZ() + (int) Math.round(sin * s), center.getY() + 6, center.getY() - 8);
                sum += floor == OWOilAbyss.NO_FLOOR ? center.getY() : Mth.clamp(floor, center.getY() - UNEVEN, center.getY() + UNEVEN);
            }
            return sum / 5.0D;
        }

        Direction.Axis axis() {
            return Math.abs(cos) >= Math.abs(sin) ? Direction.Axis.X : Direction.Axis.Z;
        }

        void bone(BlockPos pos, Direction.Axis axis) {
            if (Math.abs(pos.getX() - center.getX()) > REACH || Math.abs(pos.getZ() - center.getZ()) > REACH) return;
            if (level.getBlockState(pos).is(Blocks.BEDROCK)) return;
            OWOilAbyss.uproot(level, pos.getX(), pos.getY(), pos.getZ());
            level.setBlock(pos, Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis), 2);
        }

        void line(BlockPos from, BlockPos to) {
            int x = from.getX();
            int y = from.getY();
            int z = from.getZ();
            bone(from, dominant(to.getX() - x, to.getY() - y, to.getZ() - z));
            while (x != to.getX() || y != to.getY() || z != to.getZ()) {
                Direction.Axis step = dominant(to.getX() - x, to.getY() - y, to.getZ() - z);
                if (step == Direction.Axis.X) x += Integer.signum(to.getX() - x);
                else if (step == Direction.Axis.Y) y += Integer.signum(to.getY() - y);
                else z += Integer.signum(to.getZ() - z);
                bone(new BlockPos(x, y, z), step);
            }
        }
    }

    public OWAbyssSkeletonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int x = (context.origin().getX() >> 4 << 4) + 8;
        int z = (context.origin().getZ() >> 4 << 4) + 8;
        int floor = OWOilAbyss.floor(level, x, z, SEARCH_TOP, OWOilAbyss.LOWEST_FLOOR);
        if (floor == OWOilAbyss.NO_FLOOR) return false;
        BlockPos center = new BlockPos(x, floor, z);
        for (int y = 1; y <= CLEARANCE; y++) {
            if (!level.getBlockState(center.above(y)).is(Blocks.WATER)) return false;
        }
        if (!OWOilAbyss.isFlat(level, center, 14.0D, 6)) return false;
        return place(level, random, center, random.nextFloat() < (OWOilAbyss.isShore(level.getSeed(), center) ? 0.6F : 0.18F));
    }

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos center, boolean giant) {
        double heading = random.nextDouble() * Mth.TWO_PI;
        Frame frame = new Frame(level, center, Math.cos(heading), Math.sin(heading), (random.nextDouble() - 0.5D) * 2.4D, giant ? GIANT : 0.8D + random.nextDouble() * 0.2D);
        double step = 0.5D;
        for (double s = TAIL; s < SKULL; s += step) {
            double lift = s < TAIL + 3.0D ? -0.4D : 0.3D;
            frame.line(frame.at(s, 0.0D, lift), frame.at(s + step, 0.0D, lift));
        }
        for (double s = TAIL + 4.0D; s < SKULL - 1.0D; s += 2.0D) frame.bone(frame.at(s, 0.0D, 0.3D).above(), Direction.Axis.Y);
        for (int side = -1; side <= 1; side += 2) frame.line(frame.at(TAIL + 1.0D, 0.0D, 0.0D), frame.at(TAIL - 0.5D, side * 3.4D, 0.5D));

        for (double s = FIRST_RIB; s <= LAST_RIB; s += giant ? 2.3D : 2.6D) {
            double swell = Math.sin(Math.PI * (s - FIRST_RIB + 2.5D) / (LAST_RIB - FIRST_RIB + 4.0D));
            for (int side = -1; side <= 1; side += 2) {
                if (random.nextFloat() < 0.1F) continue;
                double kept = random.nextFloat() < 0.25F ? 0.4D + random.nextDouble() * 0.35D : 1.0D;
                rib(frame, s, side, 2.6D + 2.9D * swell, 3.8D + 4.8D * swell, kept);
            }
        }
        skull(frame);
        if (giant) OWOilDepositFeature.place(level, random, frame.at(1.0D, 3.0D, 1.0D), OWOilDepositFeature.Size.MEDIUM);
        return true;
    }

    private static void rib(Frame frame, double along, int side, double width, double height, double kept) {
        BlockPos previous = frame.at(along, 0.0D, 0.3D);
        for (int i = 1; i <= RIB_STEPS; i++) {
            double t = i / (double) RIB_STEPS;
            if (t > kept) return;
            double angle = t * Math.PI * 0.8D;
            BlockPos next = frame.at(along - 1.2D * t, side * width * Math.sin(angle), 0.3D + height * (1.0D - Math.cos(angle)) / 1.81D);
            frame.line(previous, next);
            previous = next;
        }
    }

    private static void skull(Frame frame) {
        double grain = 0.5D / frame.scale();
        for (double s = SKULL; s <= SNOUT; s += grain) {
            double t = (s - SKULL) / (SNOUT - SKULL);
            double half = t < 0.4D ? 2.0D : t < 0.8D ? 1.1D : 0.4D;
            double top = t < 0.4D ? 3.0D : t < 0.7D ? 2.0D : 1.0D;
            for (double side = -half; side <= half + 1.0E-3D; side += grain) {
                for (double y = 0.0D; y <= top; y += grain) {
                    boolean socket = t > 0.12D && t < 0.34D && Math.abs(side) > 0.9D && y > 1.2D && y < 2.4D;
                    boolean corner = Math.abs(side) > half - 0.4D && y > top - 0.6D;
                    if (!socket && !corner) frame.bone(frame.at(s, side, y), frame.axis());
                }
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            BlockPos previous = frame.at(SKULL, side * 2.0D, 0.0D);
            for (double s = SKULL + 0.5D; s <= SNOUT; s += 0.5D) {
                double t = (s - SKULL) / (SNOUT - SKULL);
                BlockPos next = frame.at(s, side * (2.0D + 1.6D * Math.sin(Math.PI * t * 0.9D)), 0.0D);
                frame.line(previous, next);
                previous = next;
            }
        }
    }

    private static Direction.Axis dominant(int dx, int dy, int dz) {
        int ax = Math.abs(dx);
        int ay = Math.abs(dy);
        int az = Math.abs(dz);
        if (ay >= ax && ay >= az) return Direction.Axis.Y;
        return ax >= az ? Direction.Axis.X : Direction.Axis.Z;
    }
}
