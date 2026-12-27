package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.AbyssalLavaBlock;

final class OWIncandescentTerrain {
    private static final int LAVA = OWIncandescentAbyss.LAVA_LEVEL;
    private static final double BASIN_SCALE = 40.0D;
    private static final double DETAIL_SCALE = 14.0D;
    private static final double LAND_BIAS = 0.27D;
    private static final double LAND_HEIGHT = 9.0D;
    private static final double LAKE_DEPTH = 16.0D;
    private static final double RIVER_SCALE = 58.0D;
    private static final double RIVER_WIDTH = 0.05D;
    private static final double RIVER_BANK = 0.15D;
    private static final double SEAM_WIDTH = 0.007D;
    private static final int SEAM_FADE = 24;

    private final SimplexNoise basin;
    private final SimplexNoise river;

    OWIncandescentTerrain(PositionalRandomFactory random) {
        this.basin = new SimplexNoise(random.at(0, 7, 0));
        this.river = new SimplexNoise(random.at(0, 11, 0));
    }

    int ground(int x, int z) {
        double land = 0.78D * basin.getValue(x / BASIN_SCALE, z / BASIN_SCALE) + 0.22D * basin.getValue(x / DETAIL_SCALE + 300.0D, z / DETAIL_SCALE - 300.0D) + LAND_BIAS;
        double height = land > 0.0D ? 1.0D + LAND_HEIGHT * Math.pow(land, 1.15D) : -1.0D + LAKE_DEPTH * land;
        double flow = Math.abs(river.getValue(x / RIVER_SCALE, z / RIVER_SCALE));
        if (flow < RIVER_WIDTH) height = Math.min(height, -1.0D - 3.0D * (1.0D - flow / RIVER_WIDTH));
        else if (flow < RIVER_BANK) height = Math.min(height, 1.0D + 7.0D * (flow - RIVER_WIDTH) / (RIVER_BANK - RIVER_WIDTH));
        return LAVA + Mth.floor(height);
    }

    BlockState rock(int x, int y, int z, double seam) {
        double share = (Mth.getSeed(x, y, z) >>> 18 & 255L) / 255.0D;
        double glow = y < LAVA ? 0.12D : 0.0D;
        double fade = 1.0D - Mth.clamp((y - LAVA) / (double) SEAM_FADE, 0.0D, 1.0D);
        boolean hot = share < glow || Math.abs(seam) < SEAM_WIDTH * fade;
        return hot ? net.tiew.operationWild.block.custom.IncandescentRockBlock.at(x, y, z) : OWBlocks.SCORCHED_ROCK.get().defaultBlockState();
    }

    void flood(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, double[] open) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                if (open[lx << 4 | lz] < 0.0D) continue;
                int x = chunk.getPos().getMinBlockX() + lx;
                int z = chunk.getPos().getMinBlockZ() + lz;
                for (int y = OWDeepCaverns.BOTTOM + 1; y <= LAVA; y++) {
                    if (!chunk.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER)) continue;
                    chunk.setBlockState(cursor, AbyssalLavaBlock.at(cursor, y == LAVA, false), false);
                }
            }
        }
    }
}
