package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.AbyssalLavaBlock;
import net.tiew.operationWild.worldgen.OWIncandescentAbyss;

public class OWAbyssalLavaFallFeature extends Feature<NoneFeatureConfiguration> {
    private static final float CHANCE = 0.2F;
    private static final int TRIES = 6;
    private static final int LOWEST_SOURCE = -224;
    private static final int SOURCE_RANGE = 54;
    private static final int WALL_REACH = 7;
    private static final int MIN_DROP = 9;

    public OWAbyssalLavaFallFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        if (random.nextFloat() >= CHANCE) return false;
        int minX = context.origin().getX() >> 4 << 4;
        int minZ = context.origin().getZ() >> 4 << 4;
        for (int i = 0; i < TRIES; i++) {
            BlockPos start = new BlockPos(minX + random.nextInt(16), LOWEST_SOURCE + random.nextInt(SOURCE_RANGE), minZ + random.nextInt(16));
            if (!level.getBlockState(start).is(Blocks.WATER) || !OWIncandescentAbyss.isInside(level, start.getX(), start.getZ())) continue;
            BlockPos spring = random.nextInt(3) == 0 ? roof(level, start) : wall(level, random, start);
            if (spring == null) continue;
            int floor = OWIncandescentAbyss.floor(level, spring.getX(), spring.getZ(), spring.getY(), OWIncandescentAbyss.LAVA_LEVEL);
            if (floor == OWIncandescentAbyss.NONE || spring.getY() - floor < MIN_DROP) continue;
            pour(level, random, spring);
            return true;
        }
        return false;
    }

    private static BlockPos roof(WorldGenLevel level, BlockPos start) {
        int ceiling = OWIncandescentAbyss.ceiling(level, start.getX(), start.getZ(), start.getY());
        if (ceiling == OWIncandescentAbyss.NONE || !OWIncandescentAbyss.isRock(level.getBlockState(start.atY(ceiling)))) return null;
        return start.atY(ceiling - 1);
    }

    private static BlockPos wall(WorldGenLevel level, RandomSource random, BlockPos start) {
        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int i = 0; i < WALL_REACH; i++) {
            BlockState state = level.getBlockState(cursor.move(side));
            if (state.is(Blocks.WATER)) continue;
            return OWIncandescentAbyss.isRock(state) ? cursor.relative(side.getOpposite()) : null;
        }
        return null;
    }

    private static void pour(WorldGenLevel level, RandomSource random, BlockPos spring) {
        int width = random.nextInt(3);
        for (Direction side : Direction.values()) glow(level, spring.relative(side));
        stream(level, spring, true);
        int streams = width == 0 ? 0 : width == 1 ? 2 : 4;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (streams-- <= 0) break;
            stream(level, spring.relative(side).below(random.nextInt(3)), false);
        }
    }

    private static void glow(WorldGenLevel level, BlockPos pos) {
        if (OWIncandescentAbyss.isRock(level.getBlockState(pos))) OWIncandescentAbyss.set(level, pos, OWBlocks.INCANDESCENT_ROCK.get().defaultBlockState());
    }

    private static void stream(WorldGenLevel level, BlockPos from, boolean splash) {
        BlockPos.MutableBlockPos cursor = from.mutable();
        boolean first = true;
        while (level.getBlockState(cursor).is(Blocks.WATER)) {
            if (!OWIncandescentAbyss.set(level, cursor, first ? AbyssalLavaBlock.spring(cursor, level.getBlockState(cursor.above()).is(Blocks.WATER)) : AbyssalLavaBlock.at(cursor, false, true))) return;
            first = false;
            cursor.move(0, -1, 0);
        }
        if (first) return;
        BlockState landing = level.getBlockState(cursor);
        if (OWIncandescentAbyss.isLava(landing)) {
            if (landing.getValue(AbyssalLavaBlock.SURFACE)) OWIncandescentAbyss.set(level, cursor, landing.setValue(AbyssalLavaBlock.SURFACE, false));
            return;
        }
        if (!OWIncandescentAbyss.isRock(landing)) return;
        glow(level, cursor.immutable());
        if (!splash) return;
        BlockPos center = cursor.immutable();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int away = dx * dx + dz * dz;
                if (away > 10) continue;
                BlockPos spot = center.offset(dx, 0, dz);
                glow(level, spot);
                if (away > 4 || !OWIncandescentAbyss.isRock(level.getBlockState(spot)) || !isBasin(level, spot) || level.getBlockState(spot.above()).isSolid()) continue;
                boolean open = level.getBlockState(spot.above()).is(Blocks.WATER);
                OWIncandescentAbyss.set(level, spot, AbyssalLavaBlock.at(spot, open, false));
            }
        }
    }

    private static boolean isBasin(WorldGenLevel level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (side == Direction.UP) continue;
            if (level.getBlockState(pos.relative(side)).is(Blocks.WATER)) return false;
        }
        return true;
    }
}
