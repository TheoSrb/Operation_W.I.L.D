package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.MidnightVaporBlock;
import net.tiew.operationWild.worldgen.OWMidnightAbyss;
import net.tiew.operationWild.worldgen.OWDeepCaverns;
import net.tiew.operationWild.worldgen.OWWorldDepth;

public class OWMidnightVaporFeature extends Feature<NoneFeatureConfiguration> {

    public OWMidnightVaporFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        MidnightVaporBlock vapor = (MidnightVaporBlock) OWBlocks.MIDNIGHT_VAPOR.get();
        int minX = context.origin().getX() >> 4 << 4;
        int minZ = context.origin().getZ() >> 4 << 4;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean placed = false;
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                if (!OWMidnightAbyss.isInside(level, x, z)) continue;
                for (int y = OWWorldDepth.MIN_Y + 1; y <= OWMidnightAbyss.VAPOR_LEVEL; y++) {
                    if (!level.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER)) continue;
                    boolean surface = y == OWMidnightAbyss.VAPOR_LEVEL || !level.getBlockState(cursor.set(x, y + 1, z)).is(Blocks.WATER);
                    level.setBlock(cursor.set(x, y, z), vapor.at(cursor, surface), 2);
                    placed = true;
                }
            }
        }
        return placed;
    }
}
