package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.misc.SeaCrawlerEntity;
import net.tiew.operationWild.worldgen.OWBiologicalAbyss;
import net.tiew.operationWild.worldgen.OWOilAbyss;

public class OWSeaCrawlerWreckFeature extends Feature<NoneFeatureConfiguration> {

    private static final int DEEPEST = OWBiologicalAbyss.LOWEST;
    private static final int ATTEMPTS = 32;
    private static final int HALF_WIDTH = 2;
    private static final int CLEARANCE = 7;
    private static final int UNEVEN = 3;

    public OWSeaCrawlerWreckFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int chunkX = context.origin().getX() >> 4 << 4;
        int chunkZ = context.origin().getZ() >> 4 << 4;
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            int x = chunkX + random.nextInt(16);
            int z = chunkZ + random.nextInt(16);
            int from = Mth.randomBetweenInclusive(random, DEEPEST + CLEARANCE, OWBiologicalAbyss.HIGHEST);
            int floor = OWOilAbyss.floor(level, x, z, from, DEEPEST);
            if (floor != OWOilAbyss.NO_FLOOR && settle(level, new BlockPos(x, floor, z), random.nextFloat() * 360.0F)) return true;
        }
        return false;
    }

    private static boolean settle(WorldGenLevel level, BlockPos center, float yaw) {
        if (!OWBiologicalAbyss.isInside(level, center.getX(), center.getZ())) return false;
        IntArrayList floors = new IntArrayList();
        for (int dx = -HALF_WIDTH; dx <= HALF_WIDTH; dx++) {
            for (int dz = -HALF_WIDTH; dz <= HALF_WIDTH; dz++) {
                int floor = OWOilAbyss.floor(level, center.getX() + dx, center.getZ() + dz, center.getY() + CLEARANCE, center.getY() - UNEVEN - 1);
                if (floor == OWOilAbyss.NO_FLOOR || Math.abs(floor - center.getY()) > UNEVEN) return false;
                floors.add(floor);
            }
        }
        floors.sort(null);
        int bed = floors.getInt(floors.size() / 3);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -HALF_WIDTH; dx <= HALF_WIDTH; dx++) {
            for (int dz = -HALF_WIDTH; dz <= HALF_WIDTH; dz++) {
                for (int y = bed + CLEARANCE; y > bed; y--) {
                    OWOilAbyss.uproot(level, center.getX() + dx, y, center.getZ() + dz);
                    if (!level.getBlockState(cursor.set(center.getX() + dx, y, center.getZ() + dz)).is(Blocks.WATER)) level.setBlock(cursor, Blocks.WATER.defaultBlockState(), 2);
                }
            }
        }
        SeaCrawlerEntity wreck = OWEntityRegistry.SEACRAWLER.get().create(level.getLevel());
        if (wreck == null) return false;
        wreck.setWrecked(true);
        wreck.moveTo(center.getX() + 0.5, bed + 1, center.getZ() + 0.5, Mth.wrapDegrees(yaw), 0.0F);
        wreck.setYBodyRot(wreck.getYRot());
        wreck.setYHeadRot(wreck.getYRot());
        return level.addFreshEntity(wreck);
    }
}
