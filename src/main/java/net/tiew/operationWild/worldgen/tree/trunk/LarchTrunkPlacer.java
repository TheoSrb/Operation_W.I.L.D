package net.tiew.operationWild.worldgen.tree.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.List;
import java.util.function.BiConsumer;

public class LarchTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<LarchTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance)
                    .and(Codec.intRange(1, 2).fieldOf("trunk_width").forGetter(placer -> placer.trunkWidth))
                    .and(Codec.intRange(0, 8).fieldOf("flare_height").forGetter(placer -> placer.flareHeight))
                    .apply(instance, LarchTrunkPlacer::new));

    private static final int MAX_ROOT_DEPTH = 6;

    private final int trunkWidth;
    private final int flareHeight;

    public LarchTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int trunkWidth, int flareHeight) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkWidth = trunkWidth;
        this.flareHeight = flareHeight;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return OWTrunkPlacerTypes.LARCH_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                                                            int height, BlockPos pos, TreeConfiguration config) {
        for (int dx = 0; dx < this.trunkWidth; dx++) {
            for (int dz = 0; dz < this.trunkWidth; dz++) {
                this.placeColumn(level, blockSetter, random, pos.offset(dx, 0, dz), height, config);
            }
        }

        if (this.flareHeight > 0) {
            for (int side = 0; side < this.trunkWidth; side++) {
                this.placeFlare(level, blockSetter, random, pos.offset(side, 0, -1), config);
                this.placeFlare(level, blockSetter, random, pos.offset(side, 0, this.trunkWidth), config);
                this.placeFlare(level, blockSetter, random, pos.offset(-1, 0, side), config);
                this.placeFlare(level, blockSetter, random, pos.offset(this.trunkWidth, 0, side), config);
            }
        }

        return List.of(new FoliagePlacer.FoliageAttachment(pos.above(height), 0, this.trunkWidth == 2));
    }

    private void placeFlare(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos pos, TreeConfiguration config) {
        if (random.nextInt(4) == 0) return;
        this.placeColumn(level, blockSetter, random, pos, 1 + random.nextInt(this.flareHeight), config);
    }

    private void placeColumn(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos pos, int height, TreeConfiguration config) {
        BlockPos root = pos.below();
        for (int depth = 0; depth < MAX_ROOT_DEPTH && this.validTreePos(level, root); depth++) {
            this.placeLog(level, blockSetter, random, root, config);
            root = root.below();
        }
        if (level.isStateAtPosition(root, Feature::isDirt)) {
            setDirtAt(level, blockSetter, random, root, config);
        }
        for (int y = 0; y < height; y++) {
            this.placeLog(level, blockSetter, random, pos.above(y), config);
        }
    }
}
