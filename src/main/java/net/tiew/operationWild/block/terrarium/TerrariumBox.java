package net.tiew.operationWild.block.terrarium;

import net.minecraft.core.BlockPos;

public record TerrariumBox(BlockPos min, BlockPos max) {

    public static final int MAX_WIDTH = 6;
    public static final int MAX_HEIGHT = 4;

    public static final double GLASS = 1.0 / 16.0;
    public static final double BASE = 1.0 / 16.0;
    public static final double SUBSTRATE_TOP = 3.0 / 16.0;

    public static TerrariumBox single(BlockPos pos) {
        return new TerrariumBox(pos.immutable(), pos.immutable());
    }

    public TerrariumBox union(TerrariumBox other) {
        return new TerrariumBox(
                new BlockPos(Math.min(min.getX(), other.min.getX()), Math.min(min.getY(), other.min.getY()), Math.min(min.getZ(), other.min.getZ())),
                new BlockPos(Math.max(max.getX(), other.max.getX()), Math.max(max.getY(), other.max.getY()), Math.max(max.getZ(), other.max.getZ())));
    }

    public int width() {
        return max.getX() - min.getX() + 1;
    }

    public int height() {
        return max.getY() - min.getY() + 1;
    }

    public double innerHeight() {
        return height() - GLASS;
    }

    public int depth() {
        return max.getZ() - min.getZ() + 1;
    }

    public int volume() {
        return width() * height() * depth();
    }

    public int floorArea() {
        return width() * depth();
    }

    public boolean fitsLimits() {
        return width() <= MAX_WIDTH && depth() <= MAX_WIDTH && height() <= MAX_HEIGHT;
    }

    public boolean contains(BlockPos pos) {
        return pos.getX() >= min.getX() && pos.getX() <= max.getX()
                && pos.getY() >= min.getY() && pos.getY() <= max.getY()
                && pos.getZ() >= min.getZ() && pos.getZ() <= max.getZ();
    }

    public Iterable<BlockPos> cells() {
        return BlockPos.betweenClosed(min, max);
    }

    public Iterable<BlockPos> floorCells() {
        return BlockPos.betweenClosed(min, new BlockPos(max.getX(), min.getY(), max.getZ()));
    }
}
