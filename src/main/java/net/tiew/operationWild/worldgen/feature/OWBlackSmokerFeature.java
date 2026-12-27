package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.worldgen.OWIncandescentAbyss;

public class OWBlackSmokerFeature extends Feature<NoneFeatureConfiguration> {
    private static final float CHANCE = 0.3F;
    private static final int SCAN_TOP = -216;
    private static final int ROOT = 8;
    private static final int SPREAD = 7;
    private static final int WORMS = 46;

    public OWBlackSmokerFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        if (random.nextFloat() >= CHANCE) return false;
        int x = (context.origin().getX() >> 4 << 4) + 4 + random.nextInt(8);
        int z = (context.origin().getZ() >> 4 << 4) + 4 + random.nextInt(8);
        int floor = ground(level, x, z, SCAN_TOP);
        if (floor == OWIncandescentAbyss.NONE || !OWIncandescentAbyss.isInside(level, x, z)) return false;
        int chimneys = 2 + random.nextInt(4);
        boolean placed = chimney(level, random, x, floor, z, 10 + random.nextInt(13));
        for (int i = 1; i < chimneys; i++) {
            int cx = x + random.nextInt(SPREAD * 2 + 1) - SPREAD;
            int cz = z + random.nextInt(SPREAD * 2 + 1) - SPREAD;
            int ground = ground(level, cx, cz, floor + 6);
            if (ground != OWIncandescentAbyss.NONE) placed |= chimney(level, random, cx, ground, cz, 3 + random.nextInt(8));
        }
        if (!placed) return false;
        for (int i = 0; i < WORMS; i++) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            double away = 2.0D + 7.0D * random.nextDouble();
            int px = x + (int) Math.round(Math.cos(angle) * away);
            int pz = z + (int) Math.round(Math.sin(angle) * away);
            int ground = ground(level, px, pz, floor + 6);
            if (ground == OWIncandescentAbyss.NONE) continue;
            if (random.nextInt(5) == 0) OWIncandescentMeadowFeature.plant(level, new BlockPos(px, ground + 1, pz), OWBlocks.SULFUR_SPONGE.get().defaultBlockState());
            else OWIncandescentMeadowFeature.plant(level, new BlockPos(px, ground + 1, pz), OWBlocks.GIANT_TUBE_WORMS.get().defaultBlockState());
        }
        return true;
    }

    private static int ground(WorldGenLevel level, int x, int z, int from) {
        int floor = OWIncandescentAbyss.floor(level, x, z, from, OWIncandescentAbyss.LAVA_LEVEL);
        return floor == OWIncandescentAbyss.NONE || !OWIncandescentAbyss.isRock(level.getBlockState(new BlockPos(x, floor, z))) ? OWIncandescentAbyss.NONE : floor;
    }

    private static boolean chimney(WorldGenLevel level, RandomSource random, int x, int floor, int z, int height) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = 1; y <= height + 4; y++) {
            if (!level.getBlockState(cursor.set(x, floor + y, z)).is(Blocks.WATER)) return false;
        }
        double foot = 1.4D + height * 0.1D;
        double leanX = (random.nextDouble() - 0.5D) * height * 0.22D;
        double leanZ = (random.nextDouble() - 0.5D) * height * 0.22D;
        int topX = x;
        int topZ = z;
        for (int y = 0; y < height; y++) {
            double share = (double) y / height;
            double thick = Math.max(0.6D, foot * Math.pow(1.0D - share, 0.8D) + 0.35D * Math.sin(y * 1.7D + x));
            double cx = x + leanX * share * share;
            double cz = z + leanZ * share * share;
            topX = (int) Math.round(cx);
            topZ = (int) Math.round(cz);
            int span = Mth.ceil(thick);
            for (int dx = -span; dx <= span; dx++) {
                for (int dz = -span; dz <= span; dz++) {
                    if ((dx != 0 || dz != 0) && Mth.square(topX + dx - cx) + Mth.square(topZ + dz - cz) > thick * thick) continue;
                    BlockState state = (random.nextFloat() < 0.03F ? OWBlocks.INCANDESCENT_ROCK : OWBlocks.SCORCHED_ROCK).get().defaultBlockState();
                    OWIncandescentAbyss.fill(level, cursor.set(topX + dx, floor + 1 + y, topZ + dz), state);
                    if (y == 0) OWIncandescentAbyss.root(level, cursor, state, ROOT);
                }
            }
        }
        return OWIncandescentAbyss.set(level, cursor.set(topX, floor + 1 + height, topZ), OWBlocks.BLACK_SMOKER.get().defaultBlockState());
    }
}
