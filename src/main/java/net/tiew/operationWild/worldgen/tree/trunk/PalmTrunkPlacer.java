package net.tiew.operationWild.worldgen.tree.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class PalmTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<PalmTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance)
                    .and(Codec.intRange(1, 3).fieldOf("trunk_count").forGetter(placer -> placer.trunkCount))
                    .and(Codec.intRange(0, 5).fieldOf("max_lean").forGetter(placer -> placer.maxLean))
                    .apply(instance, PalmTrunkPlacer::new));

    private static final int[][] CLUSTER_CELLS = {{0, 0}, {1, 1}, {1, 0}, {0, 1}};

    private final int trunkCount;
    private final int maxLean;

    public PalmTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int trunkCount, int maxLean) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkCount = trunkCount;
        this.maxLean = maxLean;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return OWTrunkPlacerTypes.PALM_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                                                            int height, BlockPos pos, TreeConfiguration config) {
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        if (this.trunkCount == 1) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            int lean = this.maxLean == 0 ? 0 : random.nextInt(this.maxLean + 1);
            this.placeOne(level, blockSetter, random, pos, height, angle, lean, config, attachments);
            return attachments;
        }

        int start = random.nextInt(4);
        for (int i = 0; i < this.trunkCount; i++) {
            int[] cell = CLUSTER_CELLS[(start + i) % 4];
            BlockPos base = pos.offset(cell[0], 0, cell[1]);
            float outward = (float) Mth.atan2(cell[1] - 0.5D, cell[0] - 0.5D);
            float angle = outward + (random.nextFloat() - 0.5F) * 0.9F;
            int trunkHeight = i == 0 ? height : Math.max(4, height - 2 - random.nextInt(4));
            int lean = Math.max(2, Math.min(this.maxLean, 2 + random.nextInt(Math.max(1, this.maxLean))));
            this.placeOne(level, blockSetter, random, base, trunkHeight, angle, lean, config, attachments);
        }
        return attachments;
    }

    private void placeOne(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos base,
                          int height, float angle, int lean, TreeConfiguration config, List<FoliagePlacer.FoliageAttachment> attachments) {
        int sink = 0;
        while (sink < 3 && TreeFeature.validTreePos(level, base.below(sink + 1))) {
            sink++;
            this.placeLog(level, blockSetter, random, base.below(sink), config);
        }
        this.groundAt(level, blockSetter, base.below(sink + 1));
        double dirX = Mth.cos(angle);
        double dirZ = Mth.sin(angle);
        double curve = 1.4D + random.nextDouble() * 0.6D;
        int x = 0;
        int z = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = 0; y < height; y++) {
            this.placeLog(level, blockSetter, random, cursor.setWithOffset(base, x, y, z), config);
            if (y == height - 1) {
                break;
            }
            double progress = (y + 1) / (double) Math.max(1, height - 1);
            double offset = lean * Math.pow(progress, curve);
            int targetX = (int) Math.round(dirX * offset);
            int targetZ = (int) Math.round(dirZ * offset);
            if (targetX != x) {
                x += Integer.signum(targetX - x);
                this.placeLog(level, blockSetter, random, cursor.setWithOffset(base, x, y, z), config,
                        state -> state.trySetValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
            }
            if (targetZ != z) {
                z += Integer.signum(targetZ - z);
                this.placeLog(level, blockSetter, random, cursor.setWithOffset(base, x, y, z), config,
                        state -> state.trySetValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
            }
        }
        attachments.add(new FoliagePlacer.FoliageAttachment(base.offset(x, height - 1, z), 0, false));
    }

    private void groundAt(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, BlockPos pos) {
        if (level.isStateAtPosition(pos, state -> state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.MYCELIUM) || state.is(Blocks.FARMLAND))) {
            blockSetter.accept(pos, Blocks.DIRT.defaultBlockState());
        }
    }
}
