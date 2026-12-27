package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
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
import net.tiew.operationWild.worldgen.OWIncandescentAbyss;

public class OWIncandescentMeadowFeature extends Feature<NoneFeatureConfiguration> {
    private static final int PATCHES = 4;
    private static final int TRIES = 12;
    private static final int SPREAD = 4;
    private static final int STEP = 4;
    private static final int DROP = 24;
    private static final int LOWEST = -240;
    private static final int RANGE = 34;
    private static final float CORAL_SHARE = 0.28F;
    private static final float SPONGE_SHARE = 0.6F;

    public OWIncandescentMeadowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int minX = context.origin().getX() >> 4 << 4;
        int minZ = context.origin().getZ() >> 4 << 4;
        boolean placed = false;
        for (int i = 0; i < PATCHES; i++) {
            int x = minX + random.nextInt(16);
            int z = minZ + random.nextInt(16);
            int from = LOWEST + random.nextInt(RANGE);
            int floor = OWIncandescentAbyss.floor(level, x, z, from, Math.max(OWIncandescentAbyss.LAVA_LEVEL, from - DROP));
            if (floor == OWIncandescentAbyss.NONE || !OWIncandescentAbyss.isInside(level, x, z)) continue;
            float pick = random.nextFloat();
            BlockState plant = (pick < CORAL_SHARE ? OWBlocks.BLAZING_CORAL : pick < SPONGE_SHARE ? OWBlocks.SULFUR_SPONGE : OWBlocks.GIANT_TUBE_WORMS).get().defaultBlockState();
            for (int n = 0; n < TRIES; n++) {
                int px = x + random.nextInt(SPREAD) - random.nextInt(SPREAD);
                int pz = z + random.nextInt(SPREAD) - random.nextInt(SPREAD);
                int ground = OWIncandescentAbyss.floor(level, px, pz, floor + STEP, Math.max(OWIncandescentAbyss.LAVA_LEVEL, floor - STEP));
                if (ground != OWIncandescentAbyss.NONE) placed |= plant(level, new BlockPos(px, ground + 1, pz), plant);
            }
        }
        return placed;
    }

    static boolean plant(WorldGenLevel level, BlockPos pos, BlockState plant) {
        if (!OWIncandescentAbyss.isRock(level.getBlockState(pos.below())) || !level.getBlockState(pos).is(Blocks.WATER)) return false;
        if (!plant.hasProperty(DoublePlantBlock.HALF)) return OWIncandescentAbyss.set(level, pos, plant);
        if (!level.getBlockState(pos.above()).is(Blocks.WATER)) return false;
        return OWIncandescentAbyss.set(level, pos.above(), plant.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER))
                && OWIncandescentAbyss.set(level, pos, plant.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
    }
}
