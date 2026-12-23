package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.OWAlgaeBlock;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

public class OWScarletMeadowFeature extends Feature<NoneFeatureConfiguration> {
    private static final int LOWEST = -30;
    private static final int UNDER_ROCK_SCAN = 34;
    private static final long SALT = 0x626C6F6F64L;
    private static volatile Field field;

    private record Field(long seed, SimplexNoise noise) {
    }

    public OWScarletMeadowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int minX = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(context.origin().getX()));
        int minZ = SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(context.origin().getZ()));
        boolean placed = false;
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                placed |= plant(level, random, x, z);
            }
        }
        return placed;
    }

    static boolean plant(WorldGenLevel level, RandomSource random, int x, int z) {
        SimplexNoise noise = noise(level.getSeed());
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean placed = false;
        int top = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
        if (top < LOWEST || !level.getBiome(cursor.set(x, top, z)).is(OWBiomes.SCARLET_OCEAN_BIOME)) return false;
        double clearing = noise.getValue(x / 34.0D, z / 34.0D) + 0.35D * noise.getValue(x / 9.0D, z / 9.0D + 300.0D);
        double height = noise.getValue(x / 22.0D + 700.0D, z / 22.0D);
        double purple = noise.getValue(x / 11.0D - 900.0D, z / 11.0D);
        float density = clearing > 1.02D ? 0.12F : 0.97F;
        float tallChance = height > 0.35D ? 0.5F : height > -0.2D ? 0.16F : 0.04F;
        for (int y = top; y >= Math.max(LOWEST, top - UNDER_ROCK_SCAN); y--) {
            if (!isWater(level, cursor.set(x, y, z))) continue;
            BlockPos below = cursor.below();
            BlockState ground = level.getBlockState(below);
            if (!ground.isFaceSturdy(level, below, Direction.UP)) continue;
            if (isVentGround(ground)) continue;
            boolean sandy = ground.is(Blocks.SAND);
            if (random.nextFloat() >= (sandy ? density : 0.35F)) continue;
            boolean violet = purple > 0.78D && random.nextFloat() < 0.75F;
            boolean tall = random.nextFloat() < (violet ? 0.6F : sandy ? tallChance : 0.05F) && isWater(level, cursor.above());
            BlockPos pos = cursor.immutable();
            if (tall) {
                Block block = violet ? OWBlocks.TALL_PURPLE_ALGAE.get() : OWBlocks.TALL_RED_ALGAE.get();
                OWAlgaeBlock.placeTall(level, pos, block);
            } else {
                level.setBlock(pos, (violet ? OWBlocks.PURPLE_ALGAE : OWBlocks.RED_ALGAE).get().defaultBlockState(), 2);
            }
            placed = true;
        }
        return placed;
    }

    private static SimplexNoise noise(long seed) {
        Field current = field;
        if (current == null || current.seed() != seed) {
            current = new Field(seed, new SimplexNoise(new WorldgenRandom(new LegacyRandomSource(seed ^ SALT))));
            field = current;
        }
        return current.noise();
    }

    private static boolean isVentGround(BlockState state) {
        return state.is(Blocks.GRAVEL) || state.is(Blocks.SMOOTH_BASALT) || state.is(Blocks.BASALT) || state.is(Blocks.BLACKSTONE);
    }

    private static boolean isWater(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.WATER);
    }
}
