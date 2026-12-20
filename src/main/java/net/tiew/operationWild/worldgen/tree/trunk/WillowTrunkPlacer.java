package net.tiew.operationWild.worldgen.tree.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class WillowTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<WillowTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance)
                    .and(Codec.intRange(1, 2).fieldOf("trunk_width").forGetter(placer -> placer.trunkWidth))
                    .and(Codec.intRange(0, 8).fieldOf("branch_count").forGetter(placer -> placer.branchCount))
                    .and(Codec.intRange(1, 10).fieldOf("branch_length").forGetter(placer -> placer.branchLength))
                    .and(Codec.BOOL.fieldOf("pollard").forGetter(placer -> placer.pollard))
                    .apply(instance, WillowTrunkPlacer::new));

    private static final int MAX_ROOT_DEPTH = 3;

    private final int trunkWidth;
    private final int branchCount;
    private final int branchLength;
    private final boolean pollard;

    public WillowTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int trunkWidth, int branchCount, int branchLength, boolean pollard) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkWidth = trunkWidth;
        this.branchCount = branchCount;
        this.branchLength = branchLength;
        this.pollard = pollard;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return OWTrunkPlacerTypes.WILLOW_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                                                            int height, BlockPos pos, TreeConfiguration config) {
        if (this.pollard) {
            return this.placePollard(level, blockSetter, random, height, pos, config);
        }
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        boolean great = this.trunkWidth == 2;

        for (int dx = 0; dx < this.trunkWidth; dx++) {
            for (int dz = 0; dz < this.trunkWidth; dz++) {
                setDirtAt(level, blockSetter, random, pos.offset(dx, -1, dz), config);
            }
        }

        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int leanStart = 2 + random.nextInt(2);
        int leanEvery = great ? 4 : 3;
        int maxShift = great ? 1 : 1 + random.nextInt(2);
        int forkY = Math.max(3, Mth.floor(height * (great ? 0.45F + random.nextFloat() * 0.15F : 0.55F + random.nextFloat() * 0.15F)));

        BlockPos base = pos;
        int shift = 0;
        for (int y = 0; y < height; y++) {
            if (y > leanStart && (y - leanStart) % leanEvery == 0 && shift < maxShift) {
                BlockPos moved = base.relative(lean);
                for (int dx = 0; dx < this.trunkWidth; dx++) {
                    for (int dz = 0; dz < this.trunkWidth; dz++) {
                        this.placeLog(level, blockSetter, random, moved.offset(dx, y - 1, dz), config,
                                state -> state.trySetValue(RotatedPillarBlock.AXIS, lean.getAxis()));
                    }
                }
                base = moved;
                shift++;
            }
            for (int dx = 0; dx < this.trunkWidth; dx++) {
                for (int dz = 0; dz < this.trunkWidth; dz++) {
                    this.placeLog(level, blockSetter, random, base.offset(dx, y, dz), config);
                }
            }
            if (y == forkY) {
                this.placeCrown(level, blockSetter, random, base.above(y), lean, great, attachments, config);
            }
        }

        if (great) {
            this.placeRoots(level, blockSetter, random, pos, config);
        }

        attachments.add(new FoliagePlacer.FoliageAttachment(base.above(height - 1), 0, false));
        if (great) {
            attachments.add(new FoliagePlacer.FoliageAttachment(base.offset(1, height - 1, 1), 0, false));
        }
        return attachments;
    }

    private void placeCrown(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos fork,
                            Direction lean, boolean great, List<FoliagePlacer.FoliageAttachment> attachments, TreeConfiguration config) {
        float start = random.nextFloat() * Mth.TWO_PI;
        float center = (this.trunkWidth - 1) * 0.5F;
        for (int b = 0; b < this.branchCount; b++) {
            float angle = start + b * Mth.TWO_PI / this.branchCount + (random.nextFloat() - 0.5F) * 0.8F;
            float dirX = Mth.cos(angle);
            float dirZ = Mth.sin(angle);
            float leanBias = (dirX * lean.getStepX() + dirZ * lean.getStepZ()) > 0.3F ? 1 : 0;
            int length = this.branchLength - random.nextInt(2) + (int) leanBias;
            float rise = 0.55F + random.nextFloat() * 0.45F;
            BlockPos origin = fork.offset(Math.round(center + dirX * center), random.nextInt(2), Math.round(center + dirZ * center));
            List<BlockPos> path = new ArrayList<>();
            this.placeBranch(level, blockSetter, random, origin, dirX, dirZ, rise, length, path, config);
            if (!path.isEmpty()) {
                attachments.add(new FoliagePlacer.FoliageAttachment(path.get(path.size() - 1), 0, false));
                if (great && path.size() >= 6) {
                    attachments.add(new FoliagePlacer.FoliageAttachment(path.get(path.size() / 2), -1, false));
                }
            }
        }
    }

    private void placeBranch(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos origin,
                             float dirX, float dirZ, float rise, int length, List<BlockPos> path, TreeConfiguration config) {
        BlockPos.MutableBlockPos cursor = origin.mutable();
        for (int t = 1; t <= length; t++) {
            int tx = origin.getX() + Math.round(dirX * t);
            int ty = origin.getY() + Math.round(rise * t);
            int tz = origin.getZ() + Math.round(dirZ * t);
            while (cursor.getX() != tx || cursor.getY() != ty || cursor.getZ() != tz) {
                Direction.Axis axis;
                if (cursor.getX() != tx) {
                    cursor.move(tx > cursor.getX() ? 1 : -1, 0, 0);
                    axis = Direction.Axis.X;
                } else if (cursor.getZ() != tz) {
                    cursor.move(0, 0, tz > cursor.getZ() ? 1 : -1);
                    axis = Direction.Axis.Z;
                } else {
                    cursor.move(0, ty > cursor.getY() ? 1 : -1, 0);
                    axis = Direction.Axis.Y;
                }
                Direction.Axis placed = axis;
                if (!this.placeLog(level, blockSetter, random, cursor.immutable(), config, state -> state.trySetValue(RotatedPillarBlock.AXIS, placed))) {
                    return;
                }
                path.add(cursor.immutable());
            }
        }
    }

    private void placeRoots(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos pos, TreeConfiguration config) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            for (int lateral = 0; lateral < 2; lateral++) {
                if (random.nextFloat() > 0.55F) continue;
                BlockPos root = this.faceCell(pos, side, lateral);
                int rootHeight = 1 + random.nextInt(2);
                for (int y = 0; y < rootHeight; y++) {
                    this.placeLog(level, blockSetter, random, root.above(y), config);
                }
                BlockPos cursor = root.below();
                for (int depth = 0; depth < MAX_ROOT_DEPTH && this.validTreePos(level, cursor); depth++) {
                    this.placeLog(level, blockSetter, random, cursor, config);
                    cursor = cursor.below();
                }
            }
        }
    }

    private List<FoliagePlacer.FoliageAttachment> placePollard(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                                                               int height, BlockPos pos, TreeConfiguration config) {
        setDirtAt(level, blockSetter, random, pos.below(), config);
        for (int y = 0; y < height; y++) {
            this.placeLog(level, blockSetter, random, pos.above(y), config);
        }
        BlockPos head = pos.above(height - 1);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.75F) {
                this.placeLog(level, blockSetter, random, head.relative(side), config, state -> state.trySetValue(RotatedPillarBlock.AXIS, side.getAxis()));
            }
        }
        this.placeLog(level, blockSetter, random, head.above(), config);
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        attachments.add(new FoliagePlacer.FoliageAttachment(head.above(), 0, false));
        return attachments;
    }

    private BlockPos faceCell(BlockPos pos, Direction side, int lateral) {
        return switch (side) {
            case EAST -> pos.offset(this.trunkWidth, 0, lateral);
            case WEST -> pos.offset(-1, 0, lateral);
            case SOUTH -> pos.offset(lateral, 0, this.trunkWidth);
            default -> pos.offset(lateral, 0, -1);
        };
    }
}
