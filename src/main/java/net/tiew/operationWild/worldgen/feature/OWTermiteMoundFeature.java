package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class OWTermiteMoundFeature extends Feature<NoneFeatureConfiguration> {

    public OWTermiteMoundFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!level.getBlockState(origin.below()).is(BlockTags.DIRT)) {
            return false;
        }

        int height = 3 + random.nextInt(4);
        float baseRadius = height >= 5 ? 1.6F : 1.1F;
        this.spire(level, random, origin, height, baseRadius);

        int spurs = random.nextInt(3);
        for (int i = 0; i < spurs; i++) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            BlockPos spur = origin.offset(Math.round(Mth.cos(angle) * (baseRadius + 0.6F)), 0, Math.round(Mth.sin(angle) * (baseRadius + 0.6F)));
            int spurHeight = Math.max(1, height / 2 + random.nextInt(2) - 1);
            this.spire(level, random, spur, spurHeight, 0.5F);
        }
        return true;
    }

    private void spire(WorldGenLevel level, RandomSource random, BlockPos origin, int height, float baseRadius) {
        int reach = Mth.ceil(baseRadius);
        for (int y = -1; y < height; y++) {
            float t = Math.max(0.0F, (float) y / height);
            float radius = baseRadius * (1.0F - t) + 0.45F;
            float limit = radius * radius;
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    if (dx * dx + dz * dz > limit) continue;
                    BlockPos cell = origin.offset(dx, y, dz);
                    BlockState current = level.getBlockState(cell);
                    if (y < 0) {
                        if (current.is(BlockTags.DIRT)) {
                            this.setBlock(level, cell, this.material(random, y, height));
                        }
                        continue;
                    }
                    if (!current.isAir() && !current.canBeReplaced()) continue;
                    this.setBlock(level, cell, this.material(random, y, height));
                    BlockPos below = cell.below();
                    for (int depth = 0; depth < 3 && (level.getBlockState(below).isAir() || level.getBlockState(below).canBeReplaced()); depth++) {
                        this.setBlock(level, below, this.material(random, 0, height));
                        below = below.below();
                    }
                }
            }
        }
    }

    private BlockState material(RandomSource random, int y, int height) {
        float roll = random.nextFloat();
        if (y >= height - 1) {
            return roll < 0.6F ? Blocks.TERRACOTTA.defaultBlockState() : Blocks.PACKED_MUD.defaultBlockState();
        }
        if (roll < 0.45F) return Blocks.TERRACOTTA.defaultBlockState();
        if (roll < 0.8F) return Blocks.PACKED_MUD.defaultBlockState();
        return Blocks.COARSE_DIRT.defaultBlockState();
    }
}
