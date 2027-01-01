package net.tiew.operationWild.quests.story;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

public final class OWExpeditionSite {

    public static final int RADIUS = 5;
    public static final int PROTECTED_RADIUS = 8;
    public static final int PROTECTED_HEIGHT = 12;
    private static final int FOUNDATION = 6;
    private static final int CLEARANCE = 9;

    private OWExpeditionSite() {
    }

    public static BlockPos build(ServerLevel level, OWStoryQuest quest, BlockPos around) {
        if (quest == OWStoryQuest.BURIED_TEMPLE) return around;
        BlockPos ground = findGround(level, around, 12);
        if (ground == null) {
            return new BlockPos(around.getX(), level.getHeight(Heightmap.Types.WORLD_SURFACE, around.getX(), around.getZ()), around.getZ());
        }
        BlockState[] stones = palette(quest);
        RandomSource random = RandomSource.create(ground.asLong());
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (dx * dx + dz * dz > RADIUS * RADIUS + 2) continue;
                for (int dy = 0; dy <= CLEARANCE; dy++) {
                    set(level, cursor.setWithOffset(ground, dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
                for (int dy = 1; dy <= FOUNDATION; dy++) {
                    cursor.setWithOffset(ground, dx, -dy, dz);
                    if (dy == 1 || !level.getBlockState(cursor).isSolidRender(level, cursor)) {
                        set(level, cursor, stones[random.nextInt(3)]);
                    }
                }
            }
        }
        int[][] pillars = {{4, 0}, {-4, 0}, {0, 4}, {0, -4}, {3, 3}, {-3, 3}, {3, -3}, {-3, -3}};
        for (int[] pillar : pillars) {
            int height = 2 + random.nextInt(4);
            for (int dy = 0; dy < height; dy++) {
                set(level, cursor.setWithOffset(ground, pillar[0], dy, pillar[1]), stones[random.nextInt(3)]);
            }
            if (height >= 4) set(level, cursor.setWithOffset(ground, pillar[0], height, pillar[1]), stones[3]);
        }
        set(level, ground, stones[3]);
        set(level, ground.above(), Blocks.LODESTONE.defaultBlockState());
        return ground.immutable();
    }

    public static @Nullable BlockPos findGround(ServerLevel level, BlockPos around, int radius) {
        for (int r = 0; r <= radius; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int x = around.getX() + dx;
                    int z = around.getZ() + dz;
                    BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x,
                            level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                    if (standable(level, cursor)) return cursor.immutable();
                }
            }
        }
        return null;
    }

    private static boolean standable(ServerLevel level, BlockPos feet) {
        BlockPos below = feet.below();
        BlockState ground = level.getBlockState(below);
        if (!ground.getFluidState().isEmpty() || ground.is(BlockTags.LOGS) || ground.is(BlockTags.LEAVES)
                || ground.is(Blocks.CACTUS) || ground.is(Blocks.MAGMA_BLOCK) || ground.is(Blocks.POWDER_SNOW)) return false;
        if (!ground.isFaceSturdy(level, below, net.minecraft.core.Direction.UP)) return false;
        return level.getBlockState(feet).getCollisionShape(level, feet).isEmpty() && level.getFluidState(feet).isEmpty()
                && level.getBlockState(feet.above()).getCollisionShape(level, feet.above()).isEmpty();
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static BlockState[] palette(OWStoryQuest quest) {
        return switch (quest) {
            case BURIED_TEMPLE -> states(Blocks.MOSSY_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE, Blocks.STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS);
            case WEAVER_NEST -> states(Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.CHISELED_DEEPSLATE);
            case SUNKEN_SANDS -> states(Blocks.CUT_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE);
            case LAST_ERROR -> states(Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE, Blocks.DARK_PRISMARINE, Blocks.SEA_LANTERN);
        };
    }

    private static BlockState[] states(Block... blocks) {
        BlockState[] states = new BlockState[blocks.length];
        for (int i = 0; i < blocks.length; i++) states[i] = blocks[i].defaultBlockState();
        return states;
    }
}
