package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

public final class OWMidnightAbyss {
    public static final int VAPOR_LEVEL = -209;

    private OWMidnightAbyss() {
    }

    public static boolean isInside(WorldGenLevel level, int x, int z) {
        return level.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(OWDeepCaverns.SAMPLE_Y), QuartPos.fromBlock(z)).is(OWBiomes.MIDNIGHT_ABYSS_BIOME);
    }

    public static boolean isOpen(BlockState state) {
        return state.is(Blocks.WATER) || state.is(OWBlocks.MIDNIGHT_VAPOR.get()) || state.is(OWBlocks.MIDNIGHT_ALGAE.get())
                || state.is(OWBlocks.TALL_MIDNIGHT_ALGAE.get()) || state.is(OWBlocks.MIDNIGHT_ANEMONE.get()) || state.is(OWBlocks.MIDNIGHT_FLOWER.get());
    }

    public static boolean isRock(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isSolid() && !isMushroom(state);
    }

    public static boolean isMushroom(BlockState state) {
        return state.is(OWBlocks.VIOLET_MIDNIGHT_MUSHROOM_BLOCK.get()) || state.is(OWBlocks.PINK_MIDNIGHT_MUSHROOM_BLOCK.get())
                || state.is(OWBlocks.MIDNIGHT_MUSHROOM_GILLS.get()) || state.is(OWBlocks.MIDNIGHT_MUSHROOM_STEM.get());
    }
}
