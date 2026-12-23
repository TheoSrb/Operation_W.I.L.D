package net.tiew.operationWild.worldgen.tree.foliage;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

public class ParasolFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<ParasolFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            foliagePlacerParts(instance).apply(instance, ParasolFoliagePlacer::new));

    public ParasolFoliagePlacer(IntProvider radius, IntProvider offset) {
        super(radius, offset);
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return OWFoliagePlacerType.PARASOL_FOLIAGE.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        int radius = Math.max(2, Math.min(4, foliageRadius + attachment.radiusOffset()));
        this.placeLeavesRow(level, setter, random, config, attachment.pos(), radius, -1, attachment.doubleTrunk());
        this.placeLeavesRow(level, setter, random, config, attachment.pos(), radius - 1, 0, attachment.doubleTrunk());
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return 2;
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        int distance = localX * localX + localZ * localZ;
        if (distance > range * range + range) {
            return true;
        }
        return distance >= range * range && random.nextInt(4) == 0;
    }
}
