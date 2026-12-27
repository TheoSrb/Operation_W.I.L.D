package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.worldgen.OWBiologicalAbyss;

public class OWAbyssMossFeature extends Feature<NoneFeatureConfiguration> {
    private static final float VEIL_CHANCE = 0.8F;
    private final boolean veil;

    public OWAbyssMossFeature(Codec<NoneFeatureConfiguration> codec, boolean veil) {
        super(codec);
        this.veil = veil;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        int minX = context.origin().getX() >> 4 << 4;
        int minZ = context.origin().getZ() >> 4 << 4;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos beside = new BlockPos.MutableBlockPos();
        boolean placed = false;
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                if (!OWBiologicalAbyss.isInside(level, x, z)) continue;
                for (int y = OWBiologicalAbyss.LOWEST; y <= OWBiologicalAbyss.HIGHEST; y++) {
                    cursor.set(x, y, z);
                    placed |= this.veil ? this.drape(level, context.random(), cursor, beside) : carpet(level, cursor, beside);
                }
            }
        }
        return placed;
    }

    private static boolean carpet(WorldGenLevel level, BlockPos.MutableBlockPos cursor, BlockPos.MutableBlockPos beside) {
        if (!OWBiologicalAbyss.isGround(level.getBlockState(cursor))) return false;
        Direction open = null;
        for (Direction side : Direction.values()) {
            if (!OWBiologicalAbyss.isWater(level, beside.setWithOffset(cursor, side))) continue;
            open = side;
            if (side == Direction.UP) break;
        }
        if (open == null || OWBiologicalAbyss.moss(level.getSeed(), cursor.getX(), cursor.getY(), cursor.getZ(), open) < OWBiologicalAbyss.MOSS) return false;
        return level.setBlock(cursor, OWBlocks.ABYSSAL_MOSS.get().defaultBlockState(), 2);
    }

    private boolean drape(WorldGenLevel level, RandomSource random, BlockPos.MutableBlockPos cursor, BlockPos.MutableBlockPos beside) {
        if (!OWBiologicalAbyss.isWater(level, cursor)) return false;
        BlockState veiled = null;
        for (Direction side : Direction.values()) {
            BlockState ground = level.getBlockState(beside.setWithOffset(cursor, side));
            if (!OWBiologicalAbyss.isGround(ground)) continue;
            if (OWBiologicalAbyss.moss(level.getSeed(), beside.getX(), beside.getY(), beside.getZ(), side.getOpposite()) < OWBiologicalAbyss.VEIL || random.nextFloat() > VEIL_CHANCE) continue;
            if (veiled == null) veiled = OWBlocks.ABYSSAL_MOSS_VEIL.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
            veiled = veiled.setValue(MultifaceBlock.getFaceProperty(side), true);
        }
        return veiled != null && level.setBlock(cursor, veiled, 2);
    }
}
