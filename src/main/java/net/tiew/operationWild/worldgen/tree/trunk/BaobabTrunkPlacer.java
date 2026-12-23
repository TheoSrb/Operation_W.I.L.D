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

public class BaobabTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<BaobabTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance)
                    .and(Codec.intRange(1, 3).fieldOf("trunk_width").forGetter(placer -> placer.trunkWidth))
                    .and(Codec.floatRange(0.0F, 3.0F).fieldOf("bulge").forGetter(placer -> placer.bulge))
                    .and(Codec.intRange(1, 8).fieldOf("branch_count").forGetter(placer -> placer.branchCount))
                    .and(Codec.intRange(1, 8).fieldOf("branch_length").forGetter(placer -> placer.branchLength))
                    .apply(instance, BaobabTrunkPlacer::new));

    private static final int MAX_ROOT_DEPTH = 4;

    private final int trunkWidth;
    private final float bulge;
    private final int branchCount;
    private final int branchLength;

    public BaobabTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int trunkWidth, float bulge, int branchCount, int branchLength) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkWidth = trunkWidth;
        this.bulge = bulge;
        this.branchCount = branchCount;
        this.branchLength = branchLength;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return OWTrunkPlacerTypes.BAOBAB_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                                                            int height, BlockPos pos, TreeConfiguration config) {
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        Set<BlockPos> trunk = new HashSet<>();
        float center = (this.trunkWidth - 1) * 0.5F;
        float core = this.trunkWidth * 0.5F;
        float swellTop = 0.55F + random.nextFloat() * 0.15F;
        float neck = 0.88F + random.nextFloat() * 0.07F;
        int reach = Mth.ceil(core + this.bulge + 0.7F);

        for (int dx = 0; dx < this.trunkWidth; dx++) {
            for (int dz = 0; dz < this.trunkWidth; dz++) {
                setDirtAt(level, blockSetter, random, pos.offset(dx, -1, dz), config);
            }
        }

        for (int y = 0; y < height; y++) {
            float t = (float) y / height;
            float swell;
            if (t <= swellTop) {
                swell = 1.0F;
            } else if (t < neck) {
                swell = 1.0F - (t - swellTop) / (neck - swellTop);
            } else {
                swell = 0.0F;
            }
            float radius = core + this.bulge * swell + (y == 0 ? 0.6F : y == 1 ? 0.25F : 0.0F);
            float limit = radius * radius;
            for (int dx = -reach; dx <= this.trunkWidth - 1 + reach; dx++) {
                for (int dz = -reach; dz <= this.trunkWidth - 1 + reach; dz++) {
                    float ox = dx - center;
                    float oz = dz - center;
                    boolean inCore = dx >= 0 && dz >= 0 && dx < this.trunkWidth && dz < this.trunkWidth;
                    if (!inCore && ox * ox + oz * oz > limit) continue;
                    BlockPos cell = pos.offset(dx, y, dz);
                    if (this.placeLog(level, blockSetter, random, cell, config)) {
                        trunk.add(cell);
                        if (y == 0 && !inCore) {
                            this.anchorToGround(level, blockSetter, random, cell.below(), config);
                        }
                    } else if (inCore) {
                        trunk.add(cell);
                    }
                }
            }
        }

        boolean giant = this.trunkWidth >= 3;
        int count = Math.max(2, this.branchCount - random.nextInt(2));
        float baseAngle = random.nextFloat() * Mth.TWO_PI;
        double sx = pos.getX() + center;
        double sz = pos.getZ() + center;
        for (int b = 0; b < count; b++) {
            float angle = baseAngle + b * Mth.TWO_PI / count + (random.nextFloat() - 0.5F) * 0.6F;
            int startY = height - 1 - (b % 2 == 1 && height > 8 ? 1 + random.nextInt(2) : 0);
            float horizontal = this.branchLength + core + random.nextInt(2);
            float vertical = this.branchLength * (0.55F + random.nextFloat() * 0.35F);
            double ex = sx + Mth.cos(angle) * horizontal;
            double ez = sz + Mth.sin(angle) * horizontal;
            double ey = pos.getY() + startY + vertical;
            List<BlockPos> path = this.line(sx, pos.getY() + startY, sz, ex, ey, ez);
            BlockPos end = this.placePath(level, blockSetter, random, path, trunk, config);
            if (end != null) {
                attachments.add(new FoliagePlacer.FoliageAttachment(end, 0, false));
            }
            if (giant && end != null && random.nextFloat() < 0.6F && path.size() > 4) {
                BlockPos fork = path.get(path.size() * 3 / 5);
                float side = random.nextBoolean() ? 1.0F : -1.0F;
                float forkAngle = angle + side * (0.7F + random.nextFloat() * 0.4F);
                float forkLength = 2.0F + random.nextInt(2);
                double fx = fork.getX() + Mth.cos(forkAngle) * forkLength;
                double fz = fork.getZ() + Mth.sin(forkAngle) * forkLength;
                double fy = fork.getY() + 1.5F + random.nextInt(2);
                BlockPos forkEnd = this.placePath(level, blockSetter, random, this.line(fork.getX(), fork.getY(), fork.getZ(), fx, fy, fz), trunk, config);
                if (forkEnd != null && forkEnd.distManhattan(end) > 3) {
                    attachments.add(new FoliagePlacer.FoliageAttachment(forkEnd, -1, false));
                }
            }
        }

        if (this.trunkWidth == 2) {
            attachments.add(new FoliagePlacer.FoliageAttachment(pos.above(height), -1, true));
        } else {
            int c = (this.trunkWidth - 1) / 2;
            attachments.add(new FoliagePlacer.FoliageAttachment(pos.offset(c, height, c), -1, false));
        }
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

    private void anchorToGround(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, BlockPos pos, TreeConfiguration config) {
        BlockPos cursor = pos;
        for (int depth = 0; depth < MAX_ROOT_DEPTH && this.validTreePos(level, cursor); depth++) {
            this.placeLog(level, blockSetter, random, cursor, config);
            cursor = cursor.below();
        }
    }
}
