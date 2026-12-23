package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class OWScarletVentFeature extends Feature<NoneFeatureConfiguration> {

    public OWScarletVentFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!OWScarletRockFeature.suits(level, origin) || !OWScarletRockFeature.clear(level, origin)) return false;
        clearing(level, random, origin, 6.0D + random.nextDouble() * 2.5D);
        chimney(level, random, origin, 4 + random.nextInt(4));
        int others = 1 + random.nextInt(3);
        double angle = random.nextDouble() * Mth.TWO_PI;
        for (int i = 0; i < others; i++) {
            double distance = 4.0D + random.nextDouble() * 1.5D;
            chimney(level, random, origin.offset((int) Math.round(Math.cos(angle) * distance), 0, (int) Math.round(Math.sin(angle) * distance)), 2 + random.nextInt(3));
            angle += Mth.TWO_PI / others + (random.nextDouble() - 0.5D) * 0.6D;
        }
        return true;
    }

    private static void clearing(WorldGenLevel level, RandomSource random, BlockPos origin, double radius) {
        int reach = Mth.ceil(radius);
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double t = Math.sqrt(dx * dx + dz * dz) / radius;
                if (t > 1.0D || random.nextFloat() < (t - 0.65D) * 2.4D) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                BlockPos ground = new BlockPos(x, OWScarletRockFeature.floor(level, x, z) - 1, z);
                BlockState above = level.getBlockState(ground.above());
                if (above.getBlock() instanceof SeagrassBlock || above.getBlock() instanceof TallSeagrassBlock) {
                    OWScarletRockFeature.set(level, ground.above(), Blocks.WATER.defaultBlockState());
                }
                float roll = random.nextFloat();
                BlockState state = t < 0.55D && roll < 0.35F ? Blocks.SMOOTH_BASALT.defaultBlockState()
                        : roll < 0.12F ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.GRAVEL.defaultBlockState();
                if (state.is(Blocks.GRAVEL) && level.getFluidState(ground.below()).isSource()) state = Blocks.SMOOTH_BASALT.defaultBlockState();
                OWScarletRockFeature.set(level, ground, state);
            }
        }
    }

    private static void chimney(WorldGenLevel level, RandomSource random, BlockPos near, int height) {
        int ground = OWScarletRockFeature.floor(level, near.getX(), near.getZ()) - 1;
        if (Math.abs(ground + 1 - near.getY()) > 5) return;
        double foot = 1.5D + height * 0.22D;
        int reach = Mth.ceil(foot) + 1;
        for (int y = height; y >= -2; y--) {
            double radius = Mth.lerp(Mth.clamp(y / (double) height, 0.0D, 1.0D), foot, 1.05D);
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    if (dx == 0 && dz == 0 && y == height) continue;
                    if (Math.sqrt(dx * dx + dz * dz) > radius + (y == height ? 0.0D : random.nextDouble() * 0.35D)) continue;
                    BlockPos pos = new BlockPos(near.getX() + dx, ground + y, near.getZ() + dz);
                    boolean covered = level.getBlockState(pos.above()).isSolidRender(level, pos.above());
                    float roll = random.nextFloat();
                    BlockState state = covered && roll < 0.12F ? Blocks.MAGMA_BLOCK.defaultBlockState()
                            : roll < 0.45F ? Blocks.BLACKSTONE.defaultBlockState()
                            : roll < 0.75F ? Blocks.SMOOTH_BASALT.defaultBlockState() : Blocks.BASALT.defaultBlockState();
                    OWScarletRockFeature.set(level, pos, state);
                }
            }
        }
        BlockPos source = new BlockPos(near.getX(), ground + height - 1, near.getZ());
        OWScarletRockFeature.set(level, source.above(), Blocks.WATER.defaultBlockState());
        OWScarletRockFeature.set(level, source, Blocks.SOUL_SAND.defaultBlockState());
        BubbleColumnBlock.updateColumn(level, source.above(), level.getBlockState(source));
    }
}
