package net.tiew.operationWild.block.terrarium;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class TerrariumLayout {

    public static final int MAX_COLUMNS = 4;
    public static final int MAX_DECORATIONS = 24;

    public static final float PLANT_SCALE = 0.55f;
    public static final float BLOCK_SCALE = 0.32f;
    public static final float ITEM_SCALE = 0.55f;
    public static final float SKULL_SCALE = 0.75f;

    private static final float OVERLAP_STEP = 0.002f;
    private static final int OVERLAP_CELLS = 3;
    private static final float FLOOR_GAP = 0.004f;
    private static final float FLOOR_GAP_STEP = 0.0003f;
    private static final float ITEM_HEIGHT = 0.45f;
    private static final float ITEM_HALF_WIDTH = 0.15f;
    private static final float PLANT_HALF_WIDTH = 0.18f;
    private static final int LAST_RANK = OVERLAP_CELLS * OVERLAP_CELLS * MAX_COLUMNS - 1;
    private static final double MIN_SUPPORT_WIDTH = 0.5;

    private TerrariumLayout() {
    }

    public record Placed(TerrariumDecoration decoration, int index, int column, float y, float size, float height) {

        public float top() {
            return y + height;
        }
    }

    public record Target(TerrariumBlockEntity cell, Placed placed, double distance) {
    }

    public static float floor(TerrariumBlockEntity cell) {
        return (float) (cell.substrate().isEmpty() ? TerrariumBox.BASE : TerrariumBox.SUBSTRATE_TOP);
    }

    public static List<Placed> place(TerrariumBlockEntity cell) {
        List<Placed> placed = new ArrayList<>();
        float floor = floor(cell);
        int base = baseRank(cell.getBlockPos());
        int columns = 0;
        for (int i = 0; i < cell.decorations().size(); i++) {
            TerrariumDecoration decoration = cell.decorations().get(i);
            Placed below = top(placed, decoration.x(), decoration.z());
            int column = below == null ? columns++ : below.column();
            int rank = base + column;
            float size = 1f + OVERLAP_STEP * rank;
            float y = (below == null ? floor : below.top()) + FLOOR_GAP + FLOOR_GAP_STEP * rank;
            placed.add(new Placed(decoration, i, column, y, size, height(decoration.stack()) * size));
        }
        return placed;
    }

    public static @Nullable Placed top(List<Placed> placed, float x, float z) {
        for (int i = placed.size() - 1; i >= 0; i--) {
            TerrariumDecoration decoration = placed.get(i).decoration();
            if (decoration.x() == x && decoration.z() == z) return placed.get(i);
        }
        return null;
    }

    public static int columns(List<Placed> placed) {
        return placed.stream().mapToInt(Placed::column).max().orElse(-1) + 1;
    }

    public static boolean fits(TerrariumBlockEntity cell, int column, int lastIndex, ItemStack added, double limit) {
        double top = floor(cell);
        for (Placed placed : place(cell)) {
            if (placed.column() == column && placed.index() <= lastIndex) top += reservedHeight(placed.decoration().stack());
        }
        if (!added.isEmpty()) top += reservedHeight(added);
        return top <= limit;
    }

    private static double reservedHeight(ItemStack stack) {
        return height(stack) * (1f + OVERLAP_STEP * LAST_RANK) + FLOOR_GAP + FLOOR_GAP_STEP * LAST_RANK;
    }

    private static int baseRank(BlockPos pos) {
        int column = Math.floorMod(pos.getX(), OVERLAP_CELLS);
        int row = Math.floorMod(pos.getZ(), OVERLAP_CELLS);
        return (row * OVERLAP_CELLS + column) * MAX_COLUMNS;
    }

    private static @Nullable Block block(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item ? item.getBlock() : null;
    }

    public static boolean isPlant(Block block) {
        return block instanceof BushBlock || block instanceof CactusBlock
                || block instanceof SugarCaneBlock || block instanceof GrowingPlantBlock;
    }

    private static VoxelShape shape(Block block) {
        return block.defaultBlockState().getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    public static boolean isSupport(ItemStack stack) {
        Block block = block(stack);
        if (block == null || isPlant(block)) return false;
        if (block instanceof AbstractSkullBlock) return true;
        VoxelShape shape = shape(block);
        if (shape.isEmpty()) return false;
        AABB bounds = shape.bounds();
        return bounds.getXsize() >= MIN_SUPPORT_WIDTH && bounds.getZsize() >= MIN_SUPPORT_WIDTH;
    }

    public static float height(ItemStack stack) {
        Block block = block(stack);
        if (block == null) return ITEM_HEIGHT;
        if (block instanceof AbstractSkullBlock) return SKULL_SCALE * 0.5f;
        if (block instanceof DoublePlantBlock) return PLANT_SCALE * 2f;
        VoxelShape shape = shape(block);
        float full = shape.isEmpty() ? 1f : (float) shape.bounds().maxY;
        return full * (isPlant(block) ? PLANT_SCALE : BLOCK_SCALE);
    }

    private static float halfWidth(ItemStack stack) {
        Block block = block(stack);
        if (block == null) return ITEM_HALF_WIDTH;
        if (block instanceof AbstractSkullBlock) return SKULL_SCALE * 0.25f;
        return isPlant(block) ? PLANT_HALF_WIDTH : BLOCK_SCALE * 0.5f;
    }

    public static @Nullable Target pick(net.minecraft.world.level.Level level, TerrariumBox box, Vec3 eye, Vec3 look, double reach, Predicate<ItemStack> filter) {
        Target best = null;
        for (BlockPos pos : box.floorCells()) {
            if (!(level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell)) continue;
            for (Placed placed : place(cell)) {
                TerrariumDecoration decoration = placed.decoration();
                if (!filter.test(decoration.stack())) continue;
                float turn = (float) Math.toRadians(decoration.yaw());
                Vec3 from = eye.subtract(pos.getX() + decoration.x(), pos.getY() + placed.y(), pos.getZ() + decoration.z()).yRot(turn);
                Vec3 to = from.add(look.scale(reach).yRot(turn));
                double half = halfWidth(decoration.stack()) * placed.size();
                Vec3 hit = new AABB(-half, 0, -half, half, placed.height(), half).clip(from, to).orElse(null);
                if (hit == null) continue;
                double distance = hit.distanceTo(from);
                if (best == null || distance < best.distance()) best = new Target(cell, placed, distance);
            }
        }
        return best;
    }
}
