package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.KelpBlock;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

public class OWGlacialSeabedFeature extends Feature<NoneFeatureConfiguration> {
    private static final long SALT = 0x676C6163L;
    private static final int LIGHT_REACH = 48;
    private static volatile Field field;

    private record Field(long seed, SimplexNoise noise) {
    }

    public OWGlacialSeabedFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        SimplexNoise noise = noise(level.getSeed());
        int minX = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(context.origin().getX()));
        int minZ = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(context.origin().getZ()));
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean placed = false;
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
                if (!level.getBlockState(cursor.set(x, y, z)).is(Blocks.WATER) || !level.getBiome(cursor).is(OWBiomes.ICEBERG_SEA_BIOME)) continue;
                if (!level.getBlockState(cursor.below()).isFaceSturdy(level, cursor.below(), Direction.UP)) continue;
                int room = room(level, cursor, x, y, z);
                double forest = noise.getValue(x / 46.0D, z / 46.0D) + 0.3D * noise.getValue(x / 12.0D, z / 12.0D + 200.0D);
                if (forest > 0.48D && room > 10 && random.nextFloat() < 0.2F) {
                    kelp(level, random, cursor, x, y, z, Math.min(room - 3, 8 + random.nextInt(22)));
                    placed = true;
                } else if (random.nextFloat() < (forest > 0.2D ? 0.16F : 0.025F)) {
                    if (room > 2 && random.nextFloat() < 0.2F) {
                        level.setBlock(cursor.set(x, y, z), Blocks.TALL_SEAGRASS.defaultBlockState(), 2);
                        level.setBlock(cursor.set(x, y + 1, z), Blocks.TALL_SEAGRASS.defaultBlockState().setValue(TallSeagrassBlock.HALF, DoubleBlockHalf.UPPER), 2);
                    } else {
                        level.setBlock(cursor.set(x, y, z), Blocks.SEAGRASS.defaultBlockState(), 2);
                    }
                    placed = true;
                }
            }
        }
        return placed;
    }

    private static int room(WorldGenLevel level, BlockPos.MutableBlockPos cursor, int x, int y, int z) {
        int room = 0;
        while (room < LIGHT_REACH && level.getBlockState(cursor.set(x, y + room, z)).is(Blocks.WATER)) room++;
        cursor.set(x, y, z);
        return room;
    }

    private static void kelp(WorldGenLevel level, RandomSource random, BlockPos.MutableBlockPos cursor, int x, int y, int z, int height) {
        for (int i = 0; i < height; i++) {
            level.setBlock(cursor.set(x, y + i, z), i == height - 1
                    ? Blocks.KELP.defaultBlockState().setValue(KelpBlock.AGE, 20 + random.nextInt(4)) : Blocks.KELP_PLANT.defaultBlockState(), 2);
        }
    }

    private static SimplexNoise noise(long seed) {
        Field current = field;
        if (current == null || current.seed() != seed) {
            current = new Field(seed, new SimplexNoise(new LegacyRandomSource(seed ^ SALT)));
            field = current;
        }
        return current.noise();
    }
}
