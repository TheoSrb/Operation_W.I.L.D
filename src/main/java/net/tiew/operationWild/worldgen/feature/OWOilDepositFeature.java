package net.tiew.operationWild.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.OilDepositBlock;
import net.tiew.operationWild.worldgen.OWOilAbyss;

public class OWOilDepositFeature extends Feature<NoneFeatureConfiguration> {
    private static final int SEARCH_UP = 6;
    private static final int SEARCH_DOWN = 10;
    private static final int UNEVEN = 5;
    private static final float MOUNTAIN_CHANCE = 0.45F;
    private static final int MOUNTAIN_UNEVEN = 9;
    private static final int HEADROOM = 8;
    private static final double SUMMIT = 0.16D;
    private static final double CORE = 0.3D;
    private static final double RIM_AT = 0.74D;
    private static final double RIM_WIDTH = 0.17D;
    private static final double PIT_EDGE = 0.58D;

    public enum Size {
        SMALL(1.5D, 2.4D, 0, 0, 1, 0, 0),
        MEDIUM(3.0D, 4.2D, 0, 0, 1, 5, 9),
        LARGE(5.5D, 7.0D, 2, 2, 3, 11, 17),
        VERY_LARGE(9.5D, 11.5D, 5, 4, 6, 20, 30);

        private final double minRadius;
        private final double maxRadius;
        private final int rim;
        private final int pit;
        private final int vents;
        private final int minHeight;
        private final int maxHeight;

        Size(double minRadius, double maxRadius, int rim, int pit, int vents, int minHeight, int maxHeight) {
            this.minRadius = minRadius;
            this.maxRadius = maxRadius;
            this.rim = rim;
            this.pit = pit;
            this.vents = vents;
            this.minHeight = minHeight;
            this.maxHeight = maxHeight;
        }

        public int reserve() {
            return ordinal() + 1;
        }
    }

    public OWOilDepositFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        RandomSource random = context.random();
        Size size = size(random, OWOilAbyss.isShore(context.level().getSeed(), context.origin()));
        if (size != Size.SMALL && random.nextFloat() < MOUNTAIN_CHANCE && raise(context.level(), random, context.origin(), size)) return true;
        if (size.rim > 0 && !OWOilAbyss.isFlat(context.level(), context.origin(), size.minRadius, UNEVEN)) size = Size.MEDIUM;
        return place(context.level(), random, context.origin(), size);
    }

    private static Size size(RandomSource random, boolean shore) {
        float roll = random.nextFloat();
        float veryLarge = shore ? 0.045F : 0.007F;
        float large = veryLarge + (shore ? 0.15F : 0.07F);
        return roll < veryLarge ? Size.VERY_LARGE : roll < large ? Size.LARGE : roll < large + 0.28F ? Size.MEDIUM : Size.SMALL;
    }

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Size size) {
        double radius = Mth.lerp(random.nextDouble(), size.minRadius, size.maxRadius);
        double phase = random.nextDouble() * Mth.TWO_PI;
        int reach = Mth.ceil(radius * 1.2D);
        boolean placed = false;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double angle = Math.atan2(dz, dx);
                double edge = radius * (1.0D + 0.11D * Math.sin(angle * 3.0D + phase) + 0.07D * Math.sin(angle * 5.0D - phase));
                double distance = Math.sqrt(dx * dx + dz * dz) / edge;
                if (distance > 1.0D) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int floor = OWOilAbyss.floor(level, x, z, origin.getY() + SEARCH_UP, origin.getY() - SEARCH_DOWN);
                if (floor == OWOilAbyss.NO_FLOOR) continue;
                OWOilAbyss.uproot(level, x, floor + 1, z);
                placed |= size.rim > 0 ? crater(level, random, x, floor, z, distance, size) : seep(level, random, x, floor, z, distance, size);
            }
        }
        if (placed) vents(level, random, origin, size, radius);
        return placed;
    }

    public static boolean raise(WorldGenLevel level, RandomSource random, BlockPos origin, Size size) {
        double radius = Mth.lerp(random.nextDouble(), size.minRadius, size.maxRadius);
        if (!OWOilAbyss.isFlat(level, origin, radius * 0.8D, MOUNTAIN_UNEVEN)) return false;
        int height = Math.min(Mth.nextInt(random, size.minHeight, size.maxHeight), room(level, origin, size.maxHeight + HEADROOM) - HEADROOM);
        if (height < size.minHeight) return false;
        int base = origin.getY() - 1;
        double phase = random.nextDouble() * Mth.TWO_PI;
        double steepness = 1.15D + random.nextDouble() * 0.7D;
        int reach = Mth.ceil(radius * 1.25D);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double angle = Math.atan2(dz, dx);
                double edge = radius * (1.0D + 0.13D * Math.sin(angle * 3.0D + phase) + 0.08D * Math.sin(angle * 7.0D - phase));
                double distance = Math.sqrt(dx * dx + dz * dz) / edge;
                if (distance > 1.0D) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int floor = OWOilAbyss.floor(level, x, z, origin.getY() + SEARCH_UP, origin.getY() - SEARCH_DOWN);
                if (floor == OWOilAbyss.NO_FLOOR) continue;
                OWOilAbyss.uproot(level, x, floor + 1, z);
                double slope = Math.pow(1.0D - Math.max(0.0D, distance - SUMMIT) / (1.0D - SUMMIT), steepness);
                int top = base + (int) Math.round(height * slope + random.nextDouble() * 0.9D - 0.4D);
                boolean mouth = distance < SUMMIT;
                if (mouth) top = base + height - 1;
                boolean trickle = Math.sin(angle * 4.0D + phase + distance * 2.5D) > 0.72D;
                for (int y = Math.min(floor, top - 1); y <= top; y++) {
                    boolean skin = y >= top - 1;
                    boolean oily = mouth || distance < CORE || skin && (trickle || random.nextFloat() < 0.07F);
                    soak(level, cursor.set(x, y, z), oily ? oil(size, false) : rim(random, size, x, y, z));
                }
            }
        }
        for (int i = 0; i < size.vents; i++) {
            int x = origin.getX() + (i == 0 ? 0 : random.nextInt(3) - 1);
            int z = origin.getZ() + (i == 0 ? 0 : random.nextInt(3) - 1);
            cursor.set(x, base + height - 1, z);
            if (level.getBlockState(cursor).is(OWBlocks.OIL_DEPOSIT.get())) level.setBlock(cursor, oil(size, true), 2);
        }
        return true;
    }

    private static int room(WorldGenLevel level, BlockPos origin, int limit) {
        BlockPos.MutableBlockPos cursor = origin.mutable();
        for (int i = 0; i < limit; i++) {
            if (level.getBlockState(cursor).isSolid()) return i;
            cursor.move(0, 1, 0);
        }
        return limit;
    }

    private static boolean seep(WorldGenLevel level, RandomSource random, int x, int floor, int z, double distance, Size size) {
        if (random.nextDouble() < distance * distance * 0.65D) {
            level.setBlock(new BlockPos(x, floor, z), OWOilAbyss.rock(x, floor, z), 2);
            return false;
        }
        BlockState oil = oil(size, false);
        soak(level, new BlockPos(x, floor, z), oil);
        if (size == Size.MEDIUM && distance < 0.75D) soak(level, new BlockPos(x, floor - 1, z), oil);
        if (size == Size.MEDIUM && distance < 0.4D) soak(level, new BlockPos(x, floor + 1, z), oil);
        return true;
    }

    private static boolean crater(WorldGenLevel level, RandomSource random, int x, int floor, int z, double distance, Size size) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        if (distance >= PIT_EDGE) {
            double away = (distance - RIM_AT) / RIM_WIDTH;
            int rise = (int) Math.round(size.rim * Math.exp(-away * away) + random.nextDouble() * 0.6D);
            for (int y = floor; y <= floor + rise; y++) {
                boolean leak = random.nextFloat() < 0.14F;
                soak(level, cursor.set(x, y, z), leak ? oil(size, false) : rim(random, size, x, y, z));
            }
            return true;
        }
        double hollow = distance / PIT_EDGE;
        int bed = Math.max(OWOilAbyss.LOWEST_FLOOR, floor - (int) Math.round(size.pit * (1.0D - hollow * hollow)));
        for (int y = floor; y > bed; y--) level.setBlock(cursor.set(x, y, z), Blocks.WATER.defaultBlockState(), 2);
        for (int y = bed; y > bed - 2; y--) soak(level, cursor.set(x, y, z), oil(size, false));
        return true;
    }

    private static BlockState rim(RandomSource random, Size size, int x, int y, int z) {
        if (size == Size.VERY_LARGE) {
            float roll = random.nextFloat();
            if (roll < 0.02F) return Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState();
            if (roll < 0.05F) return OWBlocks.DEEPSLATE_TOPAZ_ORE.get().defaultBlockState();
        }
        return OWOilAbyss.rock(x, y, z);
    }

    private static void vents(WorldGenLevel level, RandomSource random, BlockPos origin, Size size, double radius) {
        for (int i = 0; i < size.vents; i++) {
            double angle = random.nextDouble() * Mth.TWO_PI;
            double away = i == 0 ? 0.0D : random.nextDouble() * radius * 0.35D;
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * away);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * away);
            int floor = OWOilAbyss.floor(level, x, z, origin.getY() + SEARCH_UP, origin.getY() - SEARCH_DOWN);
            if (floor != OWOilAbyss.NO_FLOOR) level.setBlock(new BlockPos(x, floor, z), oil(size, true), 2);
        }
    }

    private static void soak(WorldGenLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
        if (state.is(OWBlocks.OIL_DEPOSIT.get())) level.getChunk(pos).removeBlockEntity(pos);
    }

    public static BlockState oil(Size size, boolean vent) {
        return OWBlocks.OIL_DEPOSIT.get().defaultBlockState().setValue(OilDepositBlock.RESERVE, size.reserve()).setValue(OilDepositBlock.VENT, vent);
    }
}
