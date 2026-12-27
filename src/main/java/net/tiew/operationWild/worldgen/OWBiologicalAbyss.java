package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.tiew.operationWild.worldgen.biome.OWBiomes;

public final class OWBiologicalAbyss {
    public static final int LOWEST = OWAbyssCaverns.LOWEST_FLOOR - 2;
    public static final int HIGHEST = OWAbyssCaverns.CEILING + 20;
    public static final double MOSS = 0.16D;
    public static final double VEIL = 0.02D;
    private static final double FLOOR_BONUS = 0.08D;
    private static final double CEILING_MALUS = 0.12D;
    private static final long SALT = 0x6D6F7373L;
    private static volatile Field field;

    private record Field(long seed, SimplexNoise broad, SimplexNoise fine) {
    }

    private OWBiologicalAbyss() {
    }

    public static boolean isInside(WorldGenLevel level, int x, int z) {
        return level.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(OWAbyssCaverns.SAMPLE_Y), QuartPos.fromBlock(z)).is(OWBiomes.BIOLOGICAL_ABYSS_BIOME);
    }

    public static boolean isGround(BlockState state) {
        return state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(Blocks.MUD) || state.is(Blocks.GRAVEL) || state.is(Blocks.CLAY) || state.is(Blocks.DIRT);
    }

    public static double moss(long seed, int x, int y, int z, Direction open) {
        Field noise = noise(seed);
        double value = 0.68D * noise.broad.getValue(x / 26.0D, y / 18.0D, z / 26.0D) + 0.32D * noise.fine.getValue(x / 7.0D, y / 7.0D, z / 7.0D);
        return open == Direction.UP ? value + FLOOR_BONUS : open == Direction.DOWN ? value - CEILING_MALUS : value;
    }

    private static Field noise(long seed) {
        Field current = field;
        if (current == null || current.seed != seed) {
            LegacyRandomSource random = new LegacyRandomSource(seed ^ SALT);
            current = new Field(seed, new SimplexNoise(random), new SimplexNoise(random));
            field = current;
        }
        return current;
    }

    public static boolean isWater(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.WATER);
    }
}
