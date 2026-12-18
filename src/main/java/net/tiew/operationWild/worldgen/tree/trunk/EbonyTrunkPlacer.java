package net.tiew.operationWild.worldgen.tree.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class EbonyTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<EbonyTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance)
                    .and(Codec.intRange(1, 2).fieldOf("trunk_width").forGetter(placer -> placer.trunkWidth))
                    .and(Codec.intRange(0, 8).fieldOf("buttress_length").forGetter(placer -> placer.buttressLength))
                    .and(Codec.intRange(0, 6).fieldOf("branch_count").forGetter(placer -> placer.branchCount))
                    .apply(instance, EbonyTrunkPlacer::new));

    private static final int MAX_ROOT_DEPTH = 4;

    private final int trunkWidth;
    private final int buttressLength;
    private final int branchCount;

    public EbonyTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int trunkWidth, int buttressLength, int branchCount) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkWidth = trunkWidth;
        this.buttressLength = buttressLength;
        this.branchCount = branchCount;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return OWTrunkPlacerTypes.EBONY_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                                                            int height, BlockPos pos, TreeConfiguration config) {
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        boolean giant = this.trunkWidth == 2;

        for (int dx = 0; dx < this.trunkWidth; dx++) {
            for (int dz = 0; dz < this.trunkWidth; dz++) {
                setDirtAt(level, blockSetter, random, pos.offset(dx, -1, dz), config);
                for (int y = 0; y < height; y++) {
                    this.placeLog(level, blockSetter, random, pos.offset(dx, y, dz), config);
                }
            }
        }

        if (this.buttressLength > 0) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                int lateral = giant ? random.nextInt(2) : 0;
                this.placeButtress(level, blockSetter, random, pos, side, lateral, this.buttressLength - random.nextInt(2), config, giant);
                if (giant && random.nextFloat() < 0.4F && this.buttressLength > 2) {
                    this.placeButtress(level, blockSetter, random, pos, side, 1 - lateral, this.buttressLength - 2, config, true);
                }
            }
        }

        List<Direction> sides = new ArrayList<>(Direction.Plane.HORIZONTAL.stream().toList());
        for (int b = 0; b < this.branchCount; b++) {
            if (b % sides.size() == 0) {
                shuffle(sides, random);
            }
            Direction side = sides.get(b % sides.size());
            float heightRatio = 0.55F + random.nextFloat() * 0.3F;
            int startY = Math.max(3, (int) (height * heightRatio));
            int length = giant ? 4 + random.nextInt(4) : 2 + random.nextInt(3);
            int lateral = giant ? random.nextInt(2) : 0;
            BlockPos end = this.placeBranch(level, blockSetter, random, this.faceCell(pos, side, lateral).above(startY).relative(side.getOpposite()), side, length, config);
            if (end != null) {
                attachments.add(new FoliagePlacer.FoliageAttachment(end.above(), -1, false));
            }
        }

        attachments.add(new FoliagePlacer.FoliageAttachment(pos.above(height), 0, giant));
        return attachments;
    }

    private void placeButtress(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos pos,
                               Direction side, int lateral, int length, TreeConfiguration config, boolean giant) {
        if (length <= 0) return;
        int maxHeight = giant ? 4 + random.nextInt(3) : 2 + random.nextInt(2);
        BlockPos start = this.faceCell(pos, side, lateral);
        for (int i = 0; i < length; i++) {
            BlockPos column = start.relative(side, i);
            int columnHeight = Math.max(1, Math.round(maxHeight * (float) (length - i) / length));
            for (int y = 0; y < columnHeight; y++) {
                this.placeLog(level, blockSetter, random, column.above(y), config);
            }
            this.anchorToGround(level, blockSetter, random, column.below(), config);
        }
    }

    private void anchorToGround(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos pos, TreeConfiguration config) {
        BlockPos cursor = pos;
        for (int depth = 0; depth < MAX_ROOT_DEPTH && this.validTreePos(level, cursor); depth++) {
            this.placeLog(level, blockSetter, random, cursor, config);
            cursor = cursor.below();
        }
        if (level.isStateAtPosition(cursor, Feature::isDirt)) {
            setDirtAt(level, blockSetter, random, cursor, config);
        }
    }

    private BlockPos placeBranch(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos from,
                                 Direction side, int length, TreeConfiguration config) {
        BlockPos cursor = from;
        BlockPos last = null;
        for (int i = 1; i <= length; i++) {
            cursor = cursor.relative(side);
            if (i > 1 && i % 2 == 0) {
                cursor = cursor.above();
            }
            if (!this.placeLog(level, blockSetter, random, cursor, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, side.getAxis()))) {
                return last;
            }
            last = cursor;
        }
        if (last != null && this.placeLog(level, blockSetter, random, last.above(), config)) {
            return last.above();
        }
        return last;
    }

    private BlockPos faceCell(BlockPos pos, Direction side, int lateral) {
        return switch (side) {
            case EAST -> pos.offset(this.trunkWidth, 0, lateral);
            case WEST -> pos.offset(-1, 0, lateral);
            case SOUTH -> pos.offset(lateral, 0, this.trunkWidth);
            default -> pos.offset(lateral, 0, -1);
        };
    }

    private static void shuffle(List<Direction> sides, RandomSource random) {
        for (int i = sides.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Direction swap = sides.get(i);
            sides.set(i, sides.get(j));
            sides.set(j, swap);
        }
    }
}
