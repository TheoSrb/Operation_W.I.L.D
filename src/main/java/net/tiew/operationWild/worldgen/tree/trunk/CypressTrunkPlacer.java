package net.tiew.operationWild.worldgen.tree.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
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

public class CypressTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<CypressTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance)
                    .and(Codec.intRange(1, 2).fieldOf("trunk_width").forGetter(placer -> placer.trunkWidth))
                    .and(Codec.intRange(0, 4).fieldOf("flare_length").forGetter(placer -> placer.flareLength))
                    .and(Codec.intRange(0, 8).fieldOf("branch_count").forGetter(placer -> placer.branchCount))
                    .and(Codec.intRange(0, 12).fieldOf("knee_count").forGetter(placer -> placer.kneeCount))
                    .apply(instance, CypressTrunkPlacer::new));

    private static final int MAX_ROOT_DEPTH = 4;
    private static final int KNEE_SEARCH_DEPTH = 5;

    private final int trunkWidth;
    private final int flareLength;
    private final int branchCount;
    private final int kneeCount;

    public CypressTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int trunkWidth, int flareLength, int branchCount, int kneeCount) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkWidth = trunkWidth;
        this.flareLength = flareLength;
        this.branchCount = branchCount;
        this.kneeCount = kneeCount;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return OWTrunkPlacerTypes.CYPRESS_TRUNK_PLACER.get();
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

        if (this.flareLength > 0) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (giant) {
                    for (int lateral = 0; lateral < 2; lateral++) {
                        if (lateral == 0 || random.nextFloat() < 0.6F) {
                            this.placeFlare(level, blockSetter, random, pos, side, lateral, this.flareLength - random.nextInt(2), 2 + random.nextInt(3), config);
                        }
                    }
                } else if (random.nextFloat() < 0.65F) {
                    this.placeFlare(level, blockSetter, random, pos, side, 0, this.flareLength, 1 + random.nextInt(2), config);
                }
            }
        }

        for (int k = 0; k < this.kneeCount; k++) {
            if (random.nextFloat() < 0.75F) {
                this.placeKnee(level, blockSetter, random, pos, giant, config);
            }
        }

        List<Direction> sides = new ArrayList<>(Direction.Plane.HORIZONTAL.stream().toList());
        int lastStart = -10;
        for (int b = 0; b < this.branchCount; b++) {
            if (b % sides.size() == 0) {
                shuffle(sides, random);
            }
            Direction side = sides.get(b % sides.size());
            int startY = Math.max(4, (int) (height * (0.6F + random.nextFloat() * 0.28F)));
            if (Math.abs(startY - lastStart) < 2) {
                startY = Math.min(height - 3, startY + 2);
            }
            lastStart = startY;
            int length = giant ? 2 + random.nextInt(3) : 1 + random.nextInt(2);
            int lateral = giant ? random.nextInt(2) : 0;
            BlockPos end = this.placeBranch(level, blockSetter, random, this.faceCell(pos, side, lateral).above(startY).relative(side.getOpposite()), side, length, config);
            if (end != null) {
                attachments.add(new FoliagePlacer.FoliageAttachment(end.above(), -1, false));
            }
        }

        attachments.add(new FoliagePlacer.FoliageAttachment(pos.above(height), 0, giant));
        return attachments;
    }

    private void placeFlare(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos pos,
                            Direction side, int lateral, int length, int maxHeight, TreeConfiguration config) {
        if (length <= 0) return;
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

    private void placeKnee(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos pos,
                           boolean giant, TreeConfiguration config) {
        float angle = random.nextFloat() * Mth.TWO_PI;
        float distance = (giant ? 3.0F : 2.0F) + random.nextFloat() * (giant ? 2.5F : 2.0F);
        float center = (this.trunkWidth - 1) * 0.5F;
        int x = Mth.floor(center + Mth.cos(angle) * distance + 0.5F);
        int z = Mth.floor(center + Mth.sin(angle) * distance + 0.5F);
        BlockPos cursor = pos.offset(x, 2, z);
        int depth = 0;
        while (depth < KNEE_SEARCH_DEPTH + 2 && this.validTreePos(level, cursor)) {
            cursor = cursor.below();
            depth++;
        }
        if (depth == 0 || this.validTreePos(level, cursor) || !level.isStateAtPosition(cursor, Feature::isDirt)) return;
        BlockPos base = cursor.above();
        int water = 0;
        while (water < 3 && level.isStateAtPosition(base.above(water), state -> state.getFluidState().is(FluidTags.WATER))) {
            water++;
        }
        int kneeHeight = Math.min(4, water + 1 + random.nextInt(giant ? 2 : 1) + (random.nextFloat() < 0.3F ? 1 : 0));
        for (int y = 0; y < kneeHeight; y++) {
            if (!this.placeLog(level, blockSetter, random, base.above(y), config)) return;
        }
    }

    private void anchorToGround(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos pos, TreeConfiguration config) {
        BlockPos cursor = pos;
        for (int depth = 0; depth < MAX_ROOT_DEPTH && this.validTreePos(level, cursor); depth++) {
            this.placeLog(level, blockSetter, random, cursor, config);
            cursor = cursor.below();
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
