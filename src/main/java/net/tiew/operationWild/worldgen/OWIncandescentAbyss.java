package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.AbyssalLavaBlock;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

public final class OWIncandescentAbyss {
    public static final int LAVA_LEVEL = -243;
    public static final int HIGHEST = OWDeepCaverns.TOP;
    public static final int NONE = Integer.MIN_VALUE;

    private OWIncandescentAbyss() {
    }

    public static boolean isInside(WorldGenLevel level, int x, int z) {
        return level.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(OWDeepCaverns.SAMPLE_Y), QuartPos.fromBlock(z)).is(OWBiomes.INCANDESCENT_ABYSS_BIOME);
    }

    public static boolean isLava(BlockState state) {
        return state.getBlock() instanceof AbyssalLavaBlock;
    }

    public static boolean isRock(BlockState state) {
        return state.is(OWBlocks.SCORCHED_ROCK.get()) || state.is(OWBlocks.INCANDESCENT_ROCK.get()) || state.is(Blocks.BASALT);
    }

    public static int floor(WorldGenLevel level, int x, int z, int from, int to) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, from, z);
        if (!level.getBlockState(cursor).is(Blocks.WATER)) return NONE;
        for (int y = from - 1; y >= to; y--) {
            if (!level.getBlockState(cursor.setY(y)).is(Blocks.WATER)) return y;
        }
        return NONE;
    }

    public static int ceiling(WorldGenLevel level, int x, int z, int from) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, from, z);
        for (int y = from; y <= HIGHEST + 1; y++) {
            if (!level.getBlockState(cursor.setY(y)).is(Blocks.WATER)) return y;
        }
        return NONE;
    }

    public static boolean set(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (pos.getY() <= OWDeepCaverns.BOTTOM || pos.getY() > HIGHEST || !level.ensureCanWrite(pos)) return false;
        BlockState placed = state.is(OWBlocks.INCANDESCENT_ROCK.get()) ? net.tiew.operationWild.block.custom.IncandescentRockBlock.at(pos.getX(), pos.getY(), pos.getZ()) : state;
        return level.setBlock(pos, placed, 2);
    }

    public static boolean fill(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState current = level.getBlockState(pos);
        return (current.is(Blocks.WATER) || isLava(current)) && set(level, pos, state);
    }

    public static void root(WorldGenLevel level, BlockPos.MutableBlockPos cursor, BlockState state, int depth) {
        for (int i = 0; i < depth; i++) {
            if (!fill(level, cursor.move(0, -1, 0), state)) return;
        }
    }
}
