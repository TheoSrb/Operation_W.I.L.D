package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.worldgen.OWAbyssCaverns;

public class OWAbyssDetachedRockFeature extends Feature<NoneFeatureConfiguration> {

    public OWAbyssDetachedRockFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockState water = Blocks.WATER.defaultBlockState();
        OWAbyssCaverns.clearDetached(new OWAbyssCaverns.Voxels() {
            @Override
            public boolean isAir(int x, int y, int z) {
                return level.getBlockState(cursor.set(x, y, z)).isAir();
            }

            @Override
            public boolean isWater(int x, int y, int z) {
                return level.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER);
            }

            @Override
            public void flood(int x, int y, int z) {
                level.setBlock(cursor.set(x, y, z), water, 2);
            }
        }, (origin.getX() >> 4) << 4, (origin.getZ() >> 4) << 4);
        return true;
    }
}
