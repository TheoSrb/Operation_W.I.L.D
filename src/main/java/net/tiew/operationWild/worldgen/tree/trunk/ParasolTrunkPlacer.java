package net.tiew.operationWild.worldgen.tree.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class ParasolTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<ParasolTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance)
                    .and(Codec.floatRange(0.0F, 1.0F).fieldOf("limb_chance").forGetter(placer -> placer.limbChance))
                    .apply(instance, ParasolTrunkPlacer::new));

    private final float limbChance;

    public ParasolTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, float limbChance) {
        super(baseHeight, heightRandA, heightRandB);
        this.limbChance = limbChance;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return OWTrunkPlacerTypes.PARASOL_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                                                            int height, BlockPos pos, TreeConfiguration config) {
        setDirtAt(level, blockSetter, random, pos.below(), config);
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        List<BlockPos> trunk = new ArrayList<>();

        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int leanStart = Math.max(2, height - 2 - random.nextInt(3));
        int leanSteps = 1 + random.nextInt(2);
        int x = pos.getX();
        int z = pos.getZ();
        for (int y = 0; y < height; y++) {
            if (y >= leanStart && leanSteps > 0) {
                x += lean.getStepX();
                z += lean.getStepZ();
                leanSteps--;
            }
            BlockPos log = new BlockPos(x, pos.getY() + y, z);
            this.placeLog(level, blockSetter, random, log, config);
            trunk.add(log);
        }
        BlockPos top = trunk.get(trunk.size() - 1);
        attachments.add(new FoliagePlacer.FoliageAttachment(top.above(), 0, false));

        if (random.nextFloat() < this.limbChance) {
            Direction side = random.nextBoolean() ? lean.getClockWise() : lean.getCounterClockWise();
            if (random.nextInt(3) == 0) {
                side = lean.getOpposite();
            }
            int fromIndex = Math.max(height / 2, leanStart - 1 - random.nextInt(2));
            BlockPos cursor = trunk.get(Math.min(fromIndex, trunk.size() - 2));
            int length = 2 + random.nextInt(2);
            BlockPos last = null;
            for (int step = 0; step < length; step++) {
                BlockPos next = cursor.relative(side).above();
                if (next.getY() >= top.getY()) {
                    break;
                }
                this.placeLog(level, blockSetter, random, next, config);
                cursor = next;
                last = next;
            }
            if (last != null) {
                attachments.add(new FoliagePlacer.FoliageAttachment(last.above(), -1, false));
            }
        }
        return attachments;
    }
}
