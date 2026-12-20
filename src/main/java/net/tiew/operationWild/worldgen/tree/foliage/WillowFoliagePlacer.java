package net.tiew.operationWild.worldgen.tree.foliage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

public class WillowFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<WillowFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            foliagePlacerParts(instance)
                    .and(Codec.intRange(1, 6).fieldOf("height").forGetter(placer -> placer.height))
                    .apply(instance, WillowFoliagePlacer::new));

    private static final int MAX_LEAF_DISTANCE = 6;

    private final int height;

    public WillowFoliagePlacer(IntProvider radius, IntProvider offset, int height) {
        super(radius, offset);
        this.height = height;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return OWFoliagePlacerType.WILLOW_FOLIAGE.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        int radius = Math.max(1, foliageRadius + attachment.radiusOffset());
        int top = attachment.radiusOffset() < 0 ? Math.min(foliageHeight, 2) : foliageHeight;
        for (int y = top; y >= -1; y--) {
            int layerRadius;
            if (y == top) {
                layerRadius = radius - (top >= 3 ? 1 : 2);
            } else if (y == top - 1 && top >= 2) {
                layerRadius = radius - 1;
            } else if (y == -1) {
                layerRadius = radius - 1;
            } else {
                layerRadius = radius;
            }
            this.placeLeavesRow(level, setter, random, config, attachment.pos(), Math.max(1, layerRadius), y, false);
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return this.height;
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        if (localX + localZ + Math.abs(localY) > MAX_LEAF_DISTANCE) {
            return true;
        }
        if (range <= 1 && localX != 0 && localZ != 0) {
            return true;
        }
        int distance = localX * localX + localZ * localZ;
        if (distance > range * range + range) {
            return true;
        }
        return distance >= range * range && random.nextInt(3) == 0;
    }
}
