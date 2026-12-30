package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class OWDropstoneFeature extends Feature<NoneFeatureConfiguration> {
    private static final int HIGHEST = 30;
    private static final Block[][] ROCKS = {
            {Blocks.ANDESITE, Blocks.STONE}, {Blocks.TUFF, Blocks.COBBLED_DEEPSLATE}, {Blocks.GRANITE, Blocks.STONE}, {Blocks.DIORITE, Blocks.ANDESITE}
    };

    public OWDropstoneFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (origin.getY() > HIGHEST || !level.getBlockState(origin).is(Blocks.WATER)) return false;
        int count = 1 + random.nextInt(4);
        for (int i = 0; i < count; i++) {
            int spread = i == 0 ? 0 : 6;
            boulder(level, random, origin.getX() + random.nextInt(spread * 2 + 1) - spread, origin.getZ() + random.nextInt(spread * 2 + 1) - spread,
                    i == 0 ? 1.6D + random.nextDouble() * 2.6D : 0.8D + random.nextDouble() * 1.2D);
        }
        return true;
    }

    private static void boulder(WorldGenLevel level, RandomSource random, int x, int z, double radius) {
        double ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) + radius * 0.35D;
        Block[] rock = ROCKS[random.nextInt(ROCKS.length)];
        double squash = 0.7D + random.nextDouble() * 0.25D;
        double phase = random.nextDouble() * Mth.TWO_PI;
        int reach = Mth.ceil(radius) + 1;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double edge = radius * (1.0D + 0.14D * Math.sin(3.0D * Mth.atan2(dz, dx) + phase));
                for (int y = Mth.floor(ground) - reach; y <= Mth.floor(ground) + reach; y++) {
                    double dy = (y + 0.5D - ground) / squash;
                    if (dx * dx + dz * dz + dy * dy > edge * edge) continue;
                    if (!level.getBlockState(cursor.set(x + dx, y, z + dz)).is(Blocks.WATER)) continue;
                    level.setBlock(cursor, rock[random.nextFloat() < 0.75F ? 0 : 1].defaultBlockState(), 2);
                }
            }
        }
    }
}
