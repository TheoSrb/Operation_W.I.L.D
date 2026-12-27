package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraft.world.level.material.Fluids;

public final class OWOilAbyss {
    public static final int LAKE_LEVEL = -148;
    public static final int LOWEST_FLOOR = OWAbyssCaverns.LOWEST_FLOOR - 2;
    public static final int NO_FLOOR = Integer.MIN_VALUE;
    private static final long SALT = 0x0117A8E5L;
    private static final double LAKE_START = 0.42D;
    private static final double LAKE_FULL = 0.78D;
    private static volatile Field field;

    private record Field(long seed, SimplexNoise noise) {
    }

    private OWOilAbyss() {
    }

    public static double lake(long seed, double x, double z, double inside) {
        SimplexNoise noise = noise(seed);
        double value = noise.getValue(x / 95.0D, z / 95.0D) + 0.22D * noise.getValue(x / 24.0D + 400.0D, z / 24.0D);
        return (value - (1.0D - inside) * 1.4D - LAKE_START) / (LAKE_FULL - LAKE_START);
    }

    public static boolean isShore(long seed, BlockPos pos) {
        double lake = lake(seed, pos.getX(), pos.getZ(), 1.0D);
        return lake > -0.7D && lake < 0.5D;
    }

    public static int floor(LevelReader level, int x, int z, int from, int to) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        if (level.getBlockState(cursor.set(x, from, z)).isSolid()) return NO_FLOOR;
        for (int y = from - 1; y >= Math.max(to, OWWorldDepth.MIN_Y + 1); y--) {
            if (!level.getBlockState(cursor.set(x, y, z)).isSolid()) continue;
            return level.getBlockState(cursor.set(x, y + 1, z)).getFluidState().is(Fluids.WATER) ? y : NO_FLOOR;
        }
        return NO_FLOOR;
    }

    public static boolean isFlat(LevelReader level, BlockPos center, double radius, int spread) {
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (int i = 0; i < 16; i++) {
            double angle = Mth.TWO_PI * i / 8.0D;
            double away = i < 8 ? radius : radius * 0.5D;
            int floor = floor(level, center.getX() + (int) Math.round(Math.cos(angle) * away), center.getZ() + (int) Math.round(Math.sin(angle) * away), center.getY() + 8, center.getY() - 10);
            if (floor == NO_FLOOR) return false;
            low = Math.min(low, floor);
            high = Math.max(high, floor);
        }
        return high - low <= spread;
    }

    public static void uproot(LevelAccessor level, int x, int y, int z) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, y, z);
        if (!(level.getBlockState(cursor).getBlock() instanceof BushBlock)) return;
        while (level.getBlockState(cursor.move(0, -1, 0)).getBlock() instanceof BushBlock) {
        }
        while (level.getBlockState(cursor.move(0, 1, 0)).getBlock() instanceof BushBlock) {
            level.setBlock(cursor, Blocks.WATER.defaultBlockState(), 2);
        }
    }

    public static BlockState rock(int x, int y, int z) {
        long hash = Mth.getSeed(x, y, z) >>> 18 & 15L;
        if (hash < 6L) return Blocks.TUFF.defaultBlockState();
        if (hash < 11L) return Blocks.SMOOTH_BASALT.defaultBlockState();
        return Blocks.DEEPSLATE.defaultBlockState();
    }

    private static SimplexNoise noise(long seed) {
        Field current = field;
        if (current == null || current.seed() != seed) {
            current = new Field(seed, new SimplexNoise(new LegacyRandomSource(seed ^ SALT)));
            field = current;
        }
        return current.noise();
    }
}
