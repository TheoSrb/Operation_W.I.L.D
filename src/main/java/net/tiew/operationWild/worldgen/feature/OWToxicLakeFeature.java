package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.ToxicMistBlock;
import net.tiew.operationWild.worldgen.OWAbyssCaverns;
import net.tiew.operationWild.worldgen.OWDeepCaverns;
import net.tiew.operationWild.worldgen.OWOilAbyss;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

public class OWToxicLakeFeature extends Feature<NoneFeatureConfiguration> {
    private static final int CELLS = 4;
    private static final int[] EDGE_REACH = {6, 12};
    private static final int SEARCH_TOP = OWOilAbyss.LAKE_LEVEL + 20;
    private static final int SPIKE_HEIGHT = OWOilAbyss.LAKE_LEVEL + 13;
    private static final double SHORE = 0.5D;
    private static final double CREVASSE_EDGE = 5.0D;
    private static final double CREVASSE_SHORE = 3.0D;
    private static final double BANK = 0.35D;
    private static final double SLOPE_TOP = 8.0D;
    private static final double SLOPE_DEPTH = 9.0D;

    public OWToxicLakeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        int minX = context.origin().getX() >> 4 << 4;
        int minZ = context.origin().getZ() >> 4 << 4;
        double[][] inside = new double[CELLS + 1][CELLS + 1];
        boolean any = false;
        for (int i = 0; i <= CELLS; i++) {
            for (int j = 0; j <= CELLS; j++) {
                inside[i][j] = inside(level, minX + i * 4, minZ + j * 4);
                any |= inside[i][j] > 0.0D;
            }
        }
        if (!any) return false;
        RandomState randomState = level.getLevel().getChunkSource().randomState();
        boolean placed = false;
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int i = lx >> 2;
                int j = lz >> 2;
                double share = Mth.lerp2((lx & 3) / 4.0D, (lz & 3) / 4.0D, inside[i][j], inside[i + 1][j], inside[i][j + 1], inside[i + 1][j + 1]);
                double lake = OWOilAbyss.lake(level.getSeed(), minX + lx, minZ + lz, share) - crevasse(randomState, minX + lx, minZ + lz);
                if (lake > 0.0D) placed |= shape(level, minX + lx, minZ + lz, Math.min(1.0D, lake));
            }
        }
        return placed;
    }

    private static double crevasse(RandomState randomState, int x, int z) {
        return CREVASSE_SHORE * Mth.clamp((CREVASSE_EDGE - OWDeepCaverns.crevasse(randomState, x + 0.5D, z + 0.5D)) / 2.0D, 0.0D, 1.0D);
    }

    private static double inside(WorldGenLevel level, int x, int z) {
        if (!isOil(level, x, z)) return 0.0D;
        int found = 0;
        for (int reach : EDGE_REACH) {
            for (int side = -1; side <= 1; side += 2) {
                if (isOil(level, x + side * reach, z)) found++;
                if (isOil(level, x, z + side * reach)) found++;
            }
        }
        return found / 8.0D;
    }

    private static boolean isOil(WorldGenLevel level, int x, int z) {
        return level.getBiome(new BlockPos(x, OWAbyssCaverns.SAMPLE_Y, z)).is(OWBiomes.OIL_ABYSS_BIOME);
    }

    private static boolean shape(WorldGenLevel level, int x, int z, double lake) {
        int surface = OWOilAbyss.LAKE_LEVEL;
        int floor = OWOilAbyss.floor(level, x, z, SEARCH_TOP, OWOilAbyss.LOWEST_FLOOR);
        if (floor == OWOilAbyss.NO_FLOOR || floor > SPIKE_HEIGHT) return false;
        OWOilAbyss.uproot(level, x, floor + 1, z);
        int bed;
        if (lake < SHORE) {
            double lowest = Mth.lerp(Math.min(1.0D, lake / BANK), Math.min(floor, surface + 1), surface + 1);
            double slope = surface + 1 + SLOPE_TOP * (1.0D - lake / SHORE);
            bed = (int) Math.round(Math.max(Math.min(floor, slope), lowest));
        } else {
            double depth = Mth.smoothstep((lake - SHORE) / (1.0D - SHORE) * 0.75D + 0.25D);
            bed = Math.max(OWOilAbyss.LOWEST_FLOOR, (int) Math.round(surface - SLOPE_DEPTH * depth));
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockState water = Blocks.WATER.defaultBlockState();
        for (int y = floor + 1; y <= bed; y++) level.setBlock(cursor.set(x, y, z), OWOilAbyss.rock(x, y, z), 2);
        for (int y = floor; y > bed; y--) level.setBlock(cursor.set(x, y, z), water, 2);
        if (bed >= surface) return true;
        level.setBlock(cursor.set(x, bed, z), OWOilAbyss.rock(x, bed, z), 2);
        ToxicMistBlock mist = (ToxicMistBlock) OWBlocks.TOXIC_MIST.get();
        for (int y = bed + 1; y <= surface; y++) {
            cursor.set(x, y, z);
            if (!level.getBlockState(cursor).isSolid()) level.setBlock(cursor, mist.at(cursor, y == surface), 2);
        }
        return true;
    }
}
