package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;

public class OWFallenLogFeature extends Feature<SimpleBlockConfiguration> {
    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 7;

    public OWFallenLogFeature(Codec<SimpleBlockConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SimpleBlockConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int length = MIN_LENGTH + random.nextInt(MAX_LENGTH - MIN_LENGTH + 1);
        boolean inWater = level.getBlockState(context.origin().below()).is(Blocks.WATER);
        BlockPos start = inWater ? context.origin().below() : context.origin();

        int supported = 0;
        for (int i = 0; i < length; i++) {
            BlockPos cell = start.relative(direction, i);
            BlockState state = level.getBlockState(cell);
            if (inWater) {
                if (!state.is(Blocks.WATER) || !level.getBlockState(cell.above()).isAir()) {
                    return false;
                }
                supported++;
            } else {
                if (!isOpen(state)) {
                    return false;
                }
                BlockState below = level.getBlockState(cell.below());
                if (!isOpen(below) && !below.is(BlockTags.LOGS)) {
                    supported++;
                }
            }
        }
        if (supported * 2 < length) {
            return false;
        }

        BlockState log = context.config().toPlace().getState(random, start);
        BlockState lying = log.hasProperty(RotatedPillarBlock.AXIS) ? log.setValue(RotatedPillarBlock.AXIS, direction.getAxis()) : log;
        for (int i = 0; i < length; i++) {
            BlockPos cell = start.relative(direction, i);
            this.setBlock(level, cell, lying);
            BlockPos above = cell.above();
            if (random.nextFloat() < 0.3F && level.getBlockState(above).isAir()) {
                this.setBlock(level, above, Blocks.MOSS_CARPET.defaultBlockState());
            }
        }
        return true;
    }

    private static boolean isOpen(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) || state.is(BlockTags.REPLACEABLE_BY_TREES) && !state.is(BlockTags.LEAVES);
    }
}
