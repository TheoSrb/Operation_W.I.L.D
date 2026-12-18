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

public class EbonyFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<EbonyFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            foliagePlacerParts(instance)
                    .and(Codec.intRange(1, 12).fieldOf("height").forGetter(placer -> placer.height))
                    .apply(instance, EbonyFoliagePlacer::new));

    private final int height;

    public EbonyFoliagePlacer(IntProvider radius, IntProvider offset, int height) {
        super(radius, offset);
        this.height = height;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return OWFoliagePlacerType.EBONY_FOLIAGE.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        int radius = Math.max(1, foliageRadius + attachment.radiusOffset());
        int bottom = offset - foliageHeight;
        for (int y = offset; y >= bottom; y--) {
            int depth = offset - y;
            int layerRadius;
            if (depth == 0) {
                layerRadius = radius - 2;
            } else if (depth == 1 || y == bottom) {
                layerRadius = radius - 1;
            } else {
                layerRadius = radius;
            }
            this.placeLeavesRow(level, setter, random, config, attachment.pos(), Math.max(1, layerRadius), y, attachment.doubleTrunk());
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return this.height;
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        int distance = localX * localX + localZ * localZ;
        if (range <= 1 && localX != 0 && localZ != 0) {
            return true;
        }
        if (distance > range * range + range) {
            return true;
        }
        return distance >= range * range && random.nextInt(3) == 0;
    }
}
