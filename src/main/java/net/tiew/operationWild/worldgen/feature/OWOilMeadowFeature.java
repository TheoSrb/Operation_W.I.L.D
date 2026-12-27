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
import net.tiew.operationWild.worldgen.OWDeepCaverns;
import net.tiew.operationWild.worldgen.OWOilAbyss;

public class OWOilMeadowFeature extends Feature<NoneFeatureConfiguration> {
    private static final int TRIES = 22;
    private static final int SPREAD = 6;
    private static final int HEIGHT = 4;
    private static final float FERN_PATCH = 0.35F;
    private static final float MIXED = 0.15F;

    public OWOilMeadowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        boolean ferns = random.nextFloat() < FERN_PATCH;
        boolean placed = false;
        for (int i = 0; i < TRIES; i++) {
            int x = origin.getX() + random.nextInt(SPREAD) - random.nextInt(SPREAD);
            int z = origin.getZ() + random.nextInt(SPREAD) - random.nextInt(SPREAD);
            int floor = OWOilAbyss.floor(level, x, z, origin.getY() + HEIGHT, origin.getY() - HEIGHT);
            if (floor == OWOilAbyss.NO_FLOOR) continue;
            BlockPos lower = new BlockPos(x, floor + 1, z);
            boolean fern = random.nextFloat() < MIXED != ferns;
            BlockState plant = (fern ? OWBlocks.TALL_ABYSSAL_FERN : OWBlocks.TALL_ABYSSAL_ALGAE).get().defaultBlockState();
            if (level.getBlockState(lower.below()).is(OWBlocks.OIL_DEPOSIT.get()) || OWDeepCaverns.isDeepRock(level.getBlockState(lower.below())) || !level.getBlockState(lower).is(Blocks.WATER) || !level.getBlockState(lower.above()).is(Blocks.WATER) || !plant.canSurvive(level, lower)) continue;
            level.setBlock(lower, plant, 2);
            level.setBlock(lower.above(), plant.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 2);
            placed = true;
        }
        return placed;
    }
}
