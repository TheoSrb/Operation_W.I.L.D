package net.tiew.operationWild.worldgen.tree.foliage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.DateClusterBlock;

public class PalmFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<PalmFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            foliagePlacerParts(instance)
                    .and(Codec.floatRange(0.0F, 1.0F).fieldOf("fruit_chance").forGetter(placer -> placer.fruitChance))
                    .and(Codec.floatRange(0.0F, 1.0F).fieldOf("diagonal_chance").forGetter(placer -> placer.diagonalChance))
                    .apply(instance, PalmFoliagePlacer::new));

    private static final int[][][] CARDINAL = {
            {},
            {{1, 0}, {1, -1}},
            {{1, 0}, {2, 0}, {2, -1}},
            {{1, 0}, {2, 0}, {2, 1}, {3, 0}, {3, -1}},
            {{1, 0}, {2, 0}, {2, 1}, {3, 0}, {3, -1}, {4, -1}, {4, -2}}
    };

    private final float fruitChance;
    private final float diagonalChance;

    public PalmFoliagePlacer(IntProvider radius, IntProvider offset, float fruitChance, float diagonalChance) {
        super(radius, offset);
        this.fruitChance = fruitChance;
        this.diagonalChance = diagonalChance;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return OWFoliagePlacerType.PALM_FOLIAGE.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        BlockPos crown = attachment.pos();
        int reach = Mth.clamp(foliageRadius, 1, 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        tryPlaceLeaf(level, setter, random, config, cursor.setWithOffset(crown, 0, 1, 0));
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            tryPlaceLeaf(level, setter, random, config, cursor.setWithOffset(crown, direction.getStepX(), 1, direction.getStepZ()));
            int length = Mth.clamp(reach - (random.nextInt(4) == 0 ? 1 : 0), 1, 4);
            for (int[] step : CARDINAL[length]) {
                tryPlaceLeaf(level, setter, random, config,
                        cursor.setWithOffset(crown, direction.getStepX() * step[0], step[1], direction.getStepZ() * step[0]));
            }
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() >= this.diagonalChance) {
                continue;
            }
            Direction side = direction.getClockWise();
            int dx = direction.getStepX() + side.getStepX();
            int dz = direction.getStepZ() + side.getStepZ();
            this.placeDiagonal(level, setter, random, config, crown, dx, dz, random.nextBoolean(), Mth.clamp(reach - 1, 1, 3), cursor);
        }

        if (this.fruitChance > 0.0F) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (random.nextFloat() >= this.fruitChance) {
                    continue;
                }
                BlockPos fruit = crown.offset(direction.getStepX(), -1, direction.getStepZ());
                if (setter.isSet(fruit.above()) && TreeFeature.validTreePos(level, fruit)) {
                    setter.set(fruit, OWBlocks.DATE_CLUSTER.get().defaultBlockState()
                            .setValue(DateClusterBlock.AGE, random.nextInt(DateClusterBlock.MAX_AGE + 1)));
                }
            }
        }
    }

    private void placeDiagonal(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos crown,
                               int dx, int dz, boolean alongX, int length, BlockPos.MutableBlockPos cursor) {
        tryPlaceLeaf(level, setter, random, config, cursor.setWithOffset(crown, dx, 0, dz));
        if (length == 1) {
            tryPlaceLeaf(level, setter, random, config, cursor.setWithOffset(crown, dx, -1, dz));
            return;
        }
        int connectorX = alongX ? dx * 2 : dx;
        int connectorZ = alongX ? dz : dz * 2;
        tryPlaceLeaf(level, setter, random, config, cursor.setWithOffset(crown, connectorX, 0, connectorZ));
        tryPlaceLeaf(level, setter, random, config, cursor.setWithOffset(crown, dx * 2, 0, dz * 2));
        tryPlaceLeaf(level, setter, random, config, cursor.setWithOffset(crown, dx * 2, -1, dz * 2));
        if (length >= 3) {
            int tipX = alongX ? dx * 3 : dx * 2;
            int tipZ = alongX ? dz * 2 : dz * 3;
            tryPlaceLeaf(level, setter, random, config, cursor.setWithOffset(crown, tipX, -1, tipZ));
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return 0;
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return false;
    }
}
