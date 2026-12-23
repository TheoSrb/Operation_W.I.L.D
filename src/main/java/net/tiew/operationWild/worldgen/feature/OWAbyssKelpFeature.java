package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.KelpBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.GlowingKelpBlock;

public class OWAbyssKelpFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MIN_FREE = 6;
    private static final int MAX_SCAN = 40;
    private static final long SALT = 0x6B656C70L;
    private static volatile Field field;

    private record Field(long seed, SimplexNoise noise) {
    }

    public OWAbyssKelpFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        SimplexNoise grove = noise(level.getSeed());
        double forest = grove.getValue(origin.getX() / 120.0D, origin.getZ() / 120.0D);
        if (forest < -0.2D && random.nextFloat() < 0.8F) return false;
        double glowZone = grove.getValue(origin.getX() / 90.0D + 400.0D, origin.getZ() / 90.0D - 400.0D);
        float glowChance = glowZone > 0.45D ? 0.3F : 0.04F;

        int stalks = 3 + random.nextInt(6);
        boolean placed = false;
        for (int s = 0; s < stalks; s++) {
            BlockPos base = s == 0 ? origin : origin.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            base = settle(level, base);
            if (base == null) continue;
            int height = 6 + random.nextInt(14) + (forest > 0.3D ? random.nextInt(8) : 0);
            placed |= column(level, random, base, height, random.nextFloat() < glowChance);
        }
        return placed;
    }

    private static BlockPos settle(WorldGenLevel level, BlockPos start) {
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int i = 0; i < 6 && isWater(level, cursor.below()); i++) cursor.move(Direction.DOWN);
        for (int i = 0; i < 6 && !isWater(level, cursor); i++) cursor.move(Direction.UP);
        if (!isWater(level, cursor)) return null;
        BlockPos below = cursor.below();
        BlockState ground = level.getBlockState(below);
        if (ground.is(Blocks.KELP) || ground.is(Blocks.KELP_PLANT) || ground.is(OWBlocks.GLOWING_KELP.get())) return null;
        if (!ground.isFaceSturdy(level, below, Direction.UP)) return null;
        return cursor.immutable();
    }

    private static boolean column(WorldGenLevel level, RandomSource random, BlockPos base, int wanted, boolean glowing) {
        int free = 0;
        while (free < MAX_SCAN && isWater(level, base.above(free))) free++;
        if (free < MIN_FREE) return false;
        int height = Math.min(wanted, free - 3);
        if (glowing) {
            BlockState glow = OWBlocks.GLOWING_KELP.get().defaultBlockState();
            int spacing = 3 + random.nextInt(4);
            int phase = random.nextInt(spacing);
            for (int i = 0; i < height - 1; i++) {
                boolean bulbs = i >= 1 && (i + phase) % spacing == 0;
                level.setBlock(base.above(i), glow.setValue(GlowingKelpBlock.BULBS, bulbs), 2);
            }
            level.setBlock(base.above(height - 1), glow.setValue(GlowingKelpBlock.BULBS, false).setValue(GlowingKelpBlock.TIP, true), 2);
            return true;
        }
        BlockState plant = Blocks.KELP_PLANT.defaultBlockState();
        for (int i = 0; i < height - 1; i++) {
            level.setBlock(base.above(i), plant, 2);
        }
        level.setBlock(base.above(height - 1), Blocks.KELP.defaultBlockState().setValue(KelpBlock.AGE, 25), 2);
        return true;
    }

    private static SimplexNoise noise(long seed) {
        Field current = field;
        if (current == null || current.seed() != seed) {
            current = new Field(seed, new SimplexNoise(new WorldgenRandom(new LegacyRandomSource(seed ^ SALT))));
            field = current;
        }
        return current.noise();
    }

    private static boolean isWater(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(Blocks.WATER) && state.getFluidState().isSource();
    }
}
