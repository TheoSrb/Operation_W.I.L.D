package net.tiew.operationWild.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.IcicleBlock;
import net.tiew.operationWild.worldgen.biome.OWIcebergSeaSites;
import net.tiew.operationWild.worldgen.iceberg.OWIceberg;
import net.tiew.operationWild.worldgen.iceberg.OWIcebergField;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class OWIcebergSea {
    private static final int SEAL_DEPTH = 14;
    private static final int BOTTOM = -20;
    private static final int LAYERS = 150;
    private static final double FLOE_CLEARANCE = 2.5D;

    private OWIcebergSea() {
    }

    @Nullable
    private static OWIcebergField field(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk) {
        if (!OWWorldDepth.isOverworld(generator) || !(generator.getBiomeSource() instanceof OWIcebergSeaSites.Source source)) return null;
        int x = chunk.getPos().getMinBlockX() + 8;
        int z = chunk.getPos().getMinBlockZ() + 8;
        OWIcebergField field = source.ow$icebergField(x, z, randomState.sampler());
        return field != null && Math.hypot(x - field.centerX, z - field.centerZ) <= field.reach() + 12.0D ? field : null;
    }

    @Nullable
    public static boolean[][] sink(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk, @Nullable boolean[][] shaped) {
        OWIcebergField field = field(generator, randomState, chunk);
        if (field == null) return shaped;
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int seaLevel = generator.getSeaLevel();
        BlockState stone = generator.generatorSettings().value().defaultBlock();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean[][] mask = shaped == null ? new boolean[16][16] : shaped;
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = minX + lx;
                int z = minZ + lz;
                double weight = field.depthWeight(x + 0.5D, z + 0.5D);
                if (weight <= 0.0D) continue;
                int top = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                if (top >= seaLevel && field.inside(x, z) < 0.0D) continue;
                int newTop = (int) Math.round(Mth.lerp(weight, top, field.seabed(x + 0.5D, z + 0.5D)));
                for (int y = top; y > newTop; y--) {
                    chunk.setBlockState(cursor.set(x, y, z), y < seaLevel ? water : Blocks.AIR.defaultBlockState(), false);
                }
                for (int y = newTop - SEAL_DEPTH; y <= newTop; y++) {
                    BlockState state = chunk.getBlockState(cursor.set(x, y, z));
                    if (state.isAir() || !state.getFluidState().isEmpty()) chunk.setBlockState(cursor, stone, false);
                }
                mask[lx][lz] = true;
            }
        }
        return mask;
    }

    public static void freeze(NoiseBasedChunkGenerator generator, RandomState randomState, ChunkAccess chunk) {
        OWIcebergField field = field(generator, randomState, chunk);
        if (field == null) return;
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int seaLevel = generator.getSeaLevel();
        List<OWIceberg> near = new ArrayList<>();
        for (OWIceberg iceberg : field.icebergs) {
            if (iceberg.overlaps(minX, minZ)) near.add(iceberg);
        }
        Heightmap seabed = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        long[] untouched = seabed.getRawData().clone();
        BlockState[] palette = palette();
        byte[] column = new byte[LAYERS];
        List<BlockPos> frosts = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = minX + lx;
                int z = minZ + lz;
                boolean clear = true;
                if (!near.isEmpty()) {
                    Arrays.fill(column, OWIceberg.NONE);
                    for (OWIceberg iceberg : near) {
                        iceberg.column(x + 0.5D, z + 0.5D, seaLevel, BOTTOM, column);
                        clear &= iceberg.waterline(x + 0.5D, z + 0.5D) > Math.min(FLOE_CLEARANCE, iceberg.radius * 0.4D);
                    }
                    for (int i = 0; i < LAYERS; i++) {
                        byte cell = column[i];
                        if (cell == OWIceberg.NONE || cell == OWIceberg.WATER) continue;
                        clear &= i + BOTTOM < seaLevel - 3 || i + BOTTOM > seaLevel + 1;
                        cursor.set(x, i + BOTTOM, z);
                        if (chunk.getBlockState(cursor).isSolid()) continue;
                        chunk.setBlockState(cursor, state(palette, cell), false);
                        if (cell == OWIceberg.AIR && near.get(0) == field.mother() && near.get(0).frosted(x, i + BOTTOM, z, seaLevel)) frosts.add(cursor.immutable());
                    }
                }
                if (clear) floe(field, chunk, cursor, x, z, seaLevel);
            }
        }
        for (BlockPos pos : frosts) frost(chunk, cursor, pos, field.mother().frostedFloor(pos.getX(), pos.getY(), pos.getZ(), seaLevel));
        seabed.setRawData(chunk, Heightmap.Types.OCEAN_FLOOR_WG, untouched);
    }

    private static void frost(ChunkAccess chunk, BlockPos.MutableBlockPos cursor, BlockPos pos, boolean floor) {
        if (!chunk.getBlockState(pos).isAir()) return;
        BlockState frost = OWBlocks.GLOWING_FROST.get().defaultBlockState();
        boolean attached = false;
        for (Direction side : Direction.values()) {
            cursor.setWithOffset(pos, side);
            if (side == Direction.DOWN && !floor || cursor.getX() >> 4 != chunk.getPos().x || cursor.getZ() >> 4 != chunk.getPos().z) continue;
            BlockState wall = chunk.getBlockState(cursor);
            if (!wall.is(BlockTags.ICE) && !(side == Direction.DOWN && wall.is(BlockTags.SNOW))) continue;
            frost = frost.setValue(MultifaceBlock.getFaceProperty(side), true);
            attached = true;
        }
        if (attached) chunk.setBlockState(pos, frost, false);
    }

    private static void floe(OWIcebergField field, ChunkAccess chunk, BlockPos.MutableBlockPos cursor, int x, int z, int seaLevel) {
        byte floe = field.floe(x, z);
        if (floe == OWIcebergField.OPEN || !chunk.getBlockState(cursor.set(x, seaLevel - 1, z)).is(Blocks.WATER)) return;
        if (floe == OWIcebergField.THIN_ICE) {
            chunk.setBlockState(cursor, Blocks.ICE.defaultBlockState(), false);
            return;
        }
        chunk.setBlockState(cursor, Blocks.SNOW_BLOCK.defaultBlockState(), false);
        if (chunk.getBlockState(cursor.set(x, seaLevel - 2, z)).is(Blocks.WATER)) chunk.setBlockState(cursor, Blocks.PACKED_ICE.defaultBlockState(), false);
        int layers = floe == OWIcebergField.RIDGE ? 8 : field.drift(x, z);
        if (layers > 0) {
            BlockState snow = layers >= 8 ? OWBlocks.FIRN.get().defaultBlockState() : Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layers);
            chunk.setBlockState(cursor.set(x, seaLevel, z), snow, false);
        }
    }

    private static BlockState[] palette() {
        BlockState[] palette = new BlockState[OWIceberg.LAYERS];
        palette[OWIceberg.AIR] = Blocks.AIR.defaultBlockState();
        palette[OWIceberg.SNOW] = Blocks.SNOW_BLOCK.defaultBlockState();
        palette[OWIceberg.FIRN] = OWBlocks.FIRN.get().defaultBlockState();
        palette[OWIceberg.PACKED] = Blocks.PACKED_ICE.defaultBlockState();
        palette[OWIceberg.BLUE] = Blocks.BLUE_ICE.defaultBlockState();
        palette[OWIceberg.CLEAR] = Blocks.ICE.defaultBlockState();
        palette[OWIceberg.ICICLE] = OWBlocks.ICICLE.get().defaultBlockState().setValue(IcicleBlock.TIP, false);
        palette[OWIceberg.ICICLE_TIP] = OWBlocks.ICICLE.get().defaultBlockState();
        return palette;
    }

    private static BlockState state(BlockState[] palette, byte cell) {
        return cell >= OWIceberg.LAYERS ? Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, cell - OWIceberg.LAYERS) : palette[cell];
    }
}
