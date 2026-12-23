package net.tiew.operationWild.worldgen.tree.foliage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

public class LarchFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<LarchFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            foliagePlacerParts(instance)
                    .and(Codec.intRange(0, 16).fieldOf("bare_trunk").forGetter(placer -> placer.bareTrunk))
                    .apply(instance, LarchFoliagePlacer::new));

    private static final int TIER = 3;
    private static final double TAPER = 0.8D;

    private final int bareTrunk;

    public LarchFoliagePlacer(IntProvider radius, IntProvider offset, int bareTrunk) {
        super(radius, offset);
        this.bareTrunk = bareTrunk;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return OWFoliagePlacerType.LARCH_FOLIAGE.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        boolean large = attachment.doubleTrunk();
        BlockPos top = attachment.pos();
        BlockPos spire = large ? top.offset(random.nextInt(2), 0, random.nextInt(2)) : top;
        for (int y = 1; y <= offset; y++) {
            tryPlaceLeaf(level, setter, random, config, spire.above(y));
        }

        int phase = random.nextInt(TIER);
        for (int depth = 0; depth < foliageHeight; depth++) {
            double envelope = foliageRadius * Math.pow((depth + 1.0D) / foliageHeight, TAPER) + 0.6D;
            double tier = ((depth + phase) % TIER) / (double) (TIER - 1);
            int radius = Mth.clamp((int) Math.round(envelope * (0.6D + 0.4D * tier)), depth == 0 ? 0 : 1, foliageRadius);
            if (depth == foliageHeight - 1) radius = Math.max(1, radius - 1);
            this.placeLeavesRow(level, setter, random, config, top, radius, -depth, large);
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return Math.max(4, height - this.bareTrunk - random.nextInt(3));
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        if (range == 0) return false;
        int reach = localX + localZ;
        int limit = range == 1 ? 1 : range + 1;
        if (reach > limit) return true;
        return range > 1 && reach == limit && random.nextInt(3) == 0;
    }
}
