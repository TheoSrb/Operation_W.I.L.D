package net.tiew.operationWild.block.terrarium;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class TerrariumAssembly {

    private static final int SEARCH_LIMIT = 768;

    private TerrariumAssembly() {
    }

    public static void rebuild(Level level, BlockPos seed) {
        Set<BlockPos> component = component(level, seed);
        if (component.isEmpty()) return;

        List<TerrariumBox> boxes = currentBoxes(level, component);
        merge(boxes, component);

        for (TerrariumBox box : boxes) {
            for (BlockPos pos : box.cells()) {
                if (level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell) cell.setBox(box);
            }
        }
        for (TerrariumBox box : boxes) settleContents(level, box);
        for (BlockPos pos : component) updateConnections(level, pos);
    }

    private static Set<BlockPos> component(Level level, BlockPos seed) {
        Set<BlockPos> found = new LinkedHashSet<>();
        Block wood = level.getBlockState(seed).getBlock();
        if (!(wood instanceof TerrariumBlock)) return found;
        ArrayDeque<BlockPos> open = new ArrayDeque<>();
        open.add(seed.immutable());
        found.add(seed.immutable());
        while (!open.isEmpty() && found.size() < SEARCH_LIMIT) {
            BlockPos pos = open.poll();
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (found.contains(next) || !level.isLoaded(next)) continue;
                if (!level.getBlockState(next).is(wood)) continue;
                found.add(next);
                open.add(next);
            }
        }
        return found;
    }

    private static List<TerrariumBox> currentBoxes(Level level, Set<BlockPos> component) {
        List<TerrariumBox> boxes = new ArrayList<>();
        Set<BlockPos> claimed = new java.util.HashSet<>();
        for (BlockPos pos : component) {
            if (claimed.contains(pos)) continue;
            TerrariumBox box = level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell ? cell.box() : TerrariumBox.single(pos);
            if (!isIntact(level, box, component, claimed)) box = TerrariumBox.single(pos);
            for (BlockPos inside : box.cells()) claimed.add(inside.immutable());
            boxes.add(box);
        }
        return boxes;
    }

    private static boolean isIntact(Level level, TerrariumBox box, Set<BlockPos> component, Set<BlockPos> claimed) {
        if (!box.fitsLimits()) return false;
        for (BlockPos pos : box.cells()) {
            if (!component.contains(pos) || claimed.contains(pos)) return false;
            if (!(level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell) || !cell.box().equals(box)) return false;
        }
        return true;
    }

    private static void merge(List<TerrariumBox> boxes, Set<BlockPos> component) {
        TerrariumBox whole = null;
        for (TerrariumBox box : boxes) whole = whole == null ? box : whole.union(box);
        if (whole != null && whole.fitsLimits() && whole.volume() == component.size()) {
            boxes.clear();
            boxes.add(whole);
            return;
        }

        while (true) {
            int first = -1;
            int second = -1;
            TerrariumBox best = null;
            for (int i = 0; i < boxes.size(); i++) {
                for (int j = i + 1; j < boxes.size(); j++) {
                    TerrariumBox union = boxes.get(i).union(boxes.get(j));
                    if (!union.fitsLimits() || union.volume() != boxes.get(i).volume() + boxes.get(j).volume()) continue;
                    if (best != null && union.volume() <= best.volume()) continue;
                    best = union;
                    first = i;
                    second = j;
                }
            }
            if (best == null) return;
            boxes.remove(second);
            boxes.set(first, best);
        }
    }

    private static void settleContents(Level level, TerrariumBox box) {
        for (BlockPos pos : box.cells()) {
            if (pos.getY() == box.min().getY()) continue;
            if (!(level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell) || cell.isEmpty()) continue;
            BlockPos floor = new BlockPos(pos.getX(), box.min().getY(), pos.getZ());
            if (level.getBlockEntity(floor) instanceof TerrariumBlockEntity target) cell.moveContentsTo(target);
        }
        for (BlockPos pos : box.floorCells()) {
            if (level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell) cell.dropStacksAbove(box.innerHeight());
        }
    }

    private static void updateConnections(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof TerrariumBlock) || !(level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell)) return;
        BlockState updated = state;
        for (Direction direction : Direction.values()) {
            updated = updated.setValue(TerrariumBlock.property(direction), cell.box().contains(pos.relative(direction)));
        }
        boolean bottom = !cell.box().contains(pos.below());
        updated = updated.setValue(TerrariumBlock.FLOOR, bottom && !cell.substrate().isEmpty());
        if (updated != state) level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
    }
}
