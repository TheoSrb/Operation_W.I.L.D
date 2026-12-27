package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.MidnightAlgaeBlock;
import net.tiew.operationWild.worldgen.OWMidnightAbyss;
import net.tiew.operationWild.worldgen.OWDeepCaverns;

public class OWMidnightAlgaeFeature extends Feature<NoneFeatureConfiguration> {
    private static final int PATCHES = 9;
    private static final int LOWEST = OWMidnightAbyss.VAPOR_LEVEL + 8;
    private static final int HIGHEST = -160;
    private static final int STEP = 4;
    private static final int MIN_REACH = 2;
    private static final int REACH_RANGE = 3;
    private static final int LONG = 12;
    private static final int SHORT = 6;
    private static final float LONG_PATCH = 0.3F;
    private static final float DENSITY = 0.55F;
    private static final int CLEARANCE = 4;

    public OWMidnightAlgaeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int minX = context.origin().getX() >> 4 << 4;
        int minZ = context.origin().getZ() >> 4 << 4;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean placed = false;
        for (int i = 0; i < PATCHES; i++) {
            int x = minX + random.nextInt(16);
            int z = minZ + random.nextInt(16);
            int roof = roof(level, cursor, x, z, LOWEST + random.nextInt(HIGHEST - LOWEST), HIGHEST + 4);
            if (roof != Integer.MIN_VALUE && OWMidnightAbyss.isInside(level, x, z)) placed |= patch(level, random, cursor, x, roof, z);
        }
        return placed;
    }

    private static boolean patch(WorldGenLevel level, RandomSource random, BlockPos.MutableBlockPos cursor, int centerX, int roof, int centerZ) {
        int reach = MIN_REACH + random.nextInt(REACH_RANGE);
        int longest = random.nextFloat() < LONG_PATCH ? LONG : SHORT;
        boolean placed = false;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double away = Math.sqrt(dx * dx + dz * dz) / (reach + 0.5D);
                if (away > 1.0D || random.nextFloat() > DENSITY) continue;
                int top = roof(level, cursor, centerX + dx, centerZ + dz, roof - STEP, roof + STEP);
                if (top == Integer.MIN_VALUE) continue;
                int length = 1 + (int) Math.round(longest * (1.0D - 0.65D * away) * (0.45D + 0.55D * random.nextDouble()));
                placed |= hang(level, cursor, centerX + dx, top - 1, centerZ + dz, length);
            }
        }
        return placed;
    }

    private static int roof(WorldGenLevel level, BlockPos.MutableBlockPos cursor, int x, int z, int from, int to) {
        for (int y = from; y < to; y++) {
            if (level.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER) && level.getBlockState(cursor.set(x, y + 1, z)).isFaceSturdy(level, cursor, Direction.DOWN)) {
                return OWMidnightAbyss.isRock(level, cursor) ? y + 1 : Integer.MIN_VALUE;
            }
        }
        return Integer.MIN_VALUE;
    }

    private static boolean hang(WorldGenLevel level, BlockPos.MutableBlockPos cursor, int x, int top, int z, int length) {
        int free = 0;
        while (free < length + CLEARANCE && level.getBlockState(cursor.set(x, top - free, z)).is(Blocks.WATER)) free++;
        int hanging = Math.min(length, free - CLEARANCE);
        if (hanging < 1) return false;
        BlockState algae = OWBlocks.MIDNIGHT_ALGAE.get().defaultBlockState();
        for (int i = 0; i < hanging; i++) level.setBlock(cursor.set(x, top - i, z), algae.setValue(MidnightAlgaeBlock.TIP, i == hanging - 1), 2);
        return true;
    }
}
