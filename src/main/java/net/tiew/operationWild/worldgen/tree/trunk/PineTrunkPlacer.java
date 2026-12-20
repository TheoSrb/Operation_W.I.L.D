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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

public class PineTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<PineTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance)
                    .and(Codec.intRange(1, 2).fieldOf("trunk_width").forGetter(placer -> placer.trunkWidth))
                    .and(Codec.intRange(0, 4).fieldOf("crook_count").forGetter(placer -> placer.crookCount))
                    .and(Codec.intRange(1, 8).fieldOf("branch_count").forGetter(placer -> placer.branchCount))
                    .and(Codec.intRange(1, 8).fieldOf("branch_length").forGetter(placer -> placer.branchLength))
                    .apply(instance, PineTrunkPlacer::new));

    private final int trunkWidth;
    private final int crookCount;
    private final int branchCount;
    private final int branchLength;

    public PineTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int trunkWidth, int crookCount, int branchCount, int branchLength) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkWidth = trunkWidth;
        this.crookCount = crookCount;
        this.branchCount = branchCount;
        this.branchLength = branchLength;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return OWTrunkPlacerTypes.PINE_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                                                            int height, BlockPos pos, TreeConfiguration config) {
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        Set<BlockPos> trunk = new HashSet<>();
        int w = this.trunkWidth;

        for (int dx = 0; dx < w; dx++) {
            for (int dz = 0; dz < w; dz++) {
                setDirtAt(level, blockSetter, random, pos.offset(dx, -1, dz), config);
            }
        }

        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Set<Integer> crookHeights = new HashSet<>();
        int lowest = Math.max(2, height / 4);
        for (int i = 0; i < this.crookCount; i++) {
            crookHeights.add(lowest + random.nextInt(Math.max(1, height - lowest - 2)));
        }

        List<BlockPos> spine = new ArrayList<>();
        BlockPos cursor = null;
        for (int y = 0; y < height; y++) {
            BlockPos level0 = cursor == null ? pos : cursor.above();
            if (cursor != null && crookHeights.contains(y)) {
                Direction step = random.nextFloat() < 0.7F ? lean : (random.nextBoolean() ? lean.getClockWise() : lean.getCounterClockWise());
                BlockPos shifted = cursor.relative(step);
                Direction.Axis axis = step.getAxis();
                for (int dx = 0; dx < w; dx++) {
                    for (int dz = 0; dz < w; dz++) {
                        BlockPos cell = shifted.offset(dx, 0, dz);
                        if (this.placeLog(level, blockSetter, random, cell, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, axis))) {
                            trunk.add(cell);
                        }
                    }
                }
                level0 = shifted.above();
            }
            for (int dx = 0; dx < w; dx++) {
                for (int dz = 0; dz < w; dz++) {
                    BlockPos cell = level0.offset(dx, 0, dz);
                    if (this.placeLog(level, blockSetter, random, cell, config)) {
                        trunk.add(cell);
                    } else if (dx == 0 && dz == 0 && y > 0) {
                        trunk.add(cell);
                    }
                }
            }
            spine.add(level0);
            cursor = level0;
        }
        if (spine.isEmpty()) {
            return attachments;
        }

        BlockPos top = spine.get(spine.size() - 1);
        float center = (w - 1) * 0.5F;
        int count = Math.max(2, this.branchCount - random.nextInt(2));
        float baseAngle = random.nextFloat() * Mth.TWO_PI;
        int firstBranch = Math.max(2, (int) (spine.size() * 0.5F));
        int lastBranch = Math.max(firstBranch, spine.size() - 2);
        for (int b = 0; b < count; b++) {
            float angle = baseAngle + b * 2.4F + (random.nextFloat() - 0.5F) * 0.5F;
            float t = count == 1 ? 0.5F : (float) b / (count - 1);
            int index = Mth.clamp(firstBranch + Math.round(t * (lastBranch - firstBranch)) + random.nextInt(2) - 1, firstBranch, lastBranch);
            BlockPos start = spine.get(index);
            float lowness = 1.0F - (float) index / spine.size();
            float horizontal = this.branchLength * (0.6F + lowness * 0.8F) + center + random.nextInt(2);
            float rise = random.nextFloat() < 0.3F ? 0.0F : 1.0F + random.nextInt(2);
            double sx = start.getX() + center;
            double sz = start.getZ() + center;
            double ex = sx + Mth.cos(angle) * horizontal;
            double ez = sz + Mth.sin(angle) * horizontal;
            double ey = start.getY() + rise;
            BlockPos end = this.placePath(level, blockSetter, random, this.line(sx, start.getY(), sz, ex, ey, ez), trunk, config);
            if (end != null && end.distManhattan(start) >= 2) {
                attachments.add(new FoliagePlacer.FoliageAttachment(end, lowness > 0.35F ? 1 : 0, false));
            }
        }

        attachments.add(new FoliagePlacer.FoliageAttachment(top, 0, w == 2));
        return attachments;
    }

    private List<BlockPos> line(double x0, double y0, double z0, double x1, double y1, double z1) {
        List<BlockPos> path = new ArrayList<>();
        int steps = Mth.ceil(Math.max(Math.abs(x1 - x0), Math.max(Math.abs(y1 - y0), Math.abs(z1 - z0))) * 2.0);
        BlockPos last = null;
        for (int i = 0; i <= steps; i++) {
            double k = steps == 0 ? 1.0 : (double) i / steps;
            BlockPos next = BlockPos.containing(x0 + (x1 - x0) * k + 0.5, y0 + (y1 - y0) * k, z0 + (z1 - z0) * k + 0.5);
            if (last != null && next.equals(last)) continue;
            if (last != null) {
                BlockPos cursor = last;
                if (next.getY() != cursor.getY()) {
                    cursor = new BlockPos(cursor.getX(), next.getY(), cursor.getZ());
                    if (!cursor.equals(next)) path.add(cursor);
                }
                if (next.getX() != cursor.getX() && next.getZ() != cursor.getZ()) {
                    cursor = new BlockPos(next.getX(), cursor.getY(), cursor.getZ());
                    path.add(cursor);
                }
            }
            path.add(next);
            last = next;
        }
        return path;
    }

    private BlockPos placePath(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                               List<BlockPos> path, Set<BlockPos> trunk, TreeConfiguration config) {
        BlockPos previous = null;
        BlockPos last = null;
        for (BlockPos cell : path) {
            Direction.Axis axis = Direction.Axis.Y;
            if (previous != null) {
                if (cell.getX() != previous.getX()) axis = Direction.Axis.X;
                else if (cell.getZ() != previous.getZ()) axis = Direction.Axis.Z;
            }
            previous = cell;
            if (trunk.contains(cell)) {
                last = cell;
                continue;
            }
            Direction.Axis placed = axis;
            if (!this.placeLog(level, blockSetter, random, cell, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, placed))) {
                return last;
            }
            trunk.add(cell);
            last = cell;
        }
        return last;
    }
}
