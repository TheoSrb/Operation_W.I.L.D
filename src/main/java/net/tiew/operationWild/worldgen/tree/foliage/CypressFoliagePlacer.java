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

public class CypressFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<CypressFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            foliagePlacerParts(instance)
                    .and(Codec.intRange(1, 8).fieldOf("height").forGetter(placer -> placer.height))
                    .apply(instance, CypressFoliagePlacer::new));

    private final int height;

    public CypressFoliagePlacer(IntProvider radius, IntProvider offset, int height) {
        super(radius, offset);
        this.height = height;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return OWFoliagePlacerType.CYPRESS_FOLIAGE.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        int radius = Math.max(1, foliageRadius + attachment.radiusOffset());
        int layers = attachment.radiusOffset() < 0 ? Math.min(foliageHeight, 2) : foliageHeight;
        int bottom = offset - layers;
        for (int y = offset; y >= bottom; y--) {
            int depth = offset - y;
            int layerRadius;
            if (depth == 0) {
                layerRadius = radius - (radius >= 4 ? 2 : 1);
            } else if (depth == 1 && radius >= 4) {
                layerRadius = radius - 1;
            } else if (y == bottom) {
                layerRadius = radius - 1 - random.nextInt(2);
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
        return distance >= range * range && random.nextInt(5) < 2;
    }
}
