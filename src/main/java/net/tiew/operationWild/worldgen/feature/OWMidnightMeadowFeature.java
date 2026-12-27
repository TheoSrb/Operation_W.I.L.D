package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.worldgen.OWMidnightAbyss;
import net.tiew.operationWild.worldgen.OWDeepCaverns;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class OWMidnightMeadowFeature extends Feature<NoneFeatureConfiguration> {
    private static final int PATCHES = 6;
    private static final int LOWEST = OWMidnightAbyss.VAPOR_LEVEL + 2;
    private static final int HIGHEST = -164;
    private static final int DROP = 24;
    private static final int STEP = 4;
    private static final int TRIES = 14;
    private static final int SPREAD = 4;
    private static final float ALGAE_SHARE = 0.5F;
    private static final float ANEMONE_SHARE = 0.9F;

    public OWMidnightMeadowFeature(Codec<NoneFeatureConfiguration> codec) {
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
            int from = LOWEST + random.nextInt(HIGHEST - LOWEST);
            int ground = ground(level, cursor, x, z, from, from - DROP);
            if (ground == Integer.MIN_VALUE || !OWMidnightAbyss.isInside(level, x, z)) continue;
            placed |= patch(level, random, cursor, x, ground, z);
        }
        return placed;
    }

    private static BlockState plant(RandomSource random) {
        float pick = random.nextFloat();
        if (pick < ALGAE_SHARE) return OWBlocks.TALL_MIDNIGHT_ALGAE.get().defaultBlockState();
        return (pick < ANEMONE_SHARE ? OWBlocks.MIDNIGHT_ANEMONE : OWBlocks.MIDNIGHT_FLOWER).get().defaultBlockState();
    }

    private static boolean patch(WorldGenLevel level, RandomSource random, BlockPos.MutableBlockPos cursor, int centerX, int ground, int centerZ) {
        BlockState plant = plant(random);
        boolean tall = plant.hasProperty(DoublePlantBlock.HALF);
        boolean placed = false;
        for (int i = 0; i < TRIES; i++) {
            int x = centerX + random.nextInt(SPREAD) - random.nextInt(SPREAD);
            int z = centerZ + random.nextInt(SPREAD) - random.nextInt(SPREAD);
            int y = ground(level, cursor, x, z, ground + STEP, ground - STEP);
            if (y == Integer.MIN_VALUE) continue;
            if (tall) {
                if (!level.getBlockState(cursor.set(x, y + 2, z)).is(Blocks.WATER)) continue;
                level.setBlock(cursor, plant.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 2);
            }
            level.setBlock(cursor.set(x, y + 1, z), plant, 2);
            placed = true;
        }
        return placed;
    }

    private static int ground(WorldGenLevel level, BlockPos.MutableBlockPos cursor, int x, int z, int from, int to) {
        for (int y = from; y > Math.max(to, OWMidnightAbyss.VAPOR_LEVEL); y--) {
            if (!level.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER)) continue;
            BlockState below = level.getBlockState(cursor.set(x, y - 1, z));
            if (below.is(OWBlocks.MIDNIGHT_ROCK.get())) return y - 1;
        }
        return Integer.MIN_VALUE;
    }
}
