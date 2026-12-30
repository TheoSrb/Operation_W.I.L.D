package net.tiew.operationWild.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.tiew.operationWild.block.OWBlocks;

import java.util.ArrayList;
import java.util.List;

public class OWDeepLegsProcessor extends StructureProcessor {

    public static final MapCodec<OWDeepLegsProcessor> CODEC = Codec.BOOL.optionalFieldOf("patinated", false)
            .xmap(OWDeepLegsProcessor::new, processor -> processor.patinated);

    private static final int MAX_LENGTH = 64;

    private final boolean patinated;

    public OWDeepLegsProcessor(boolean patinated) {
        this.patinated = patinated;
    }

    @Override
    public List<StructureTemplate.StructureBlockInfo> finalizeProcessing(ServerLevelAccessor level, BlockPos offset, BlockPos pos,
            List<StructureTemplate.StructureBlockInfo> original, List<StructureTemplate.StructureBlockInfo> processed, StructurePlaceSettings settings) {
        BoundingBox box = settings.getBoundingBox();
        List<StructureTemplate.StructureBlockInfo> result = new ArrayList<>(processed.size());
        for (StructureTemplate.StructureBlockInfo info : processed) {
            boolean wreckYard = info.state().is(Blocks.BEDROCK);
            if (!wreckYard && !info.state().is(Blocks.BARRIER)) {
                result.add(info);
                continue;
            }
            BlockState leg = (patinated ? OWBlocks.PATINATED_STEEL_GRATE : OWBlocks.CORRODED_STEEL_GRATE).get().defaultBlockState();
            result.add(new StructureTemplate.StructureBlockInfo(info.pos(), leg, null));
            if (box != null && !box.isInside(info.pos())) continue;
            BlockPos.MutableBlockPos cursor = info.pos().mutable();
            for (int i = 0; i < MAX_LENGTH && open(level, cursor.move(0, -1, 0)); i++) {
                result.add(new StructureTemplate.StructureBlockInfo(cursor.immutable(), leg, null));
            }
            if (wreckYard) wreck(level, box, info.pos(), result);
            else rubble(level, box, info.pos(), result);
        }
        return result;
    }

    private void rubble(ServerLevelAccessor level, BoundingBox box, BlockPos foot, List<StructureTemplate.StructureBlockInfo> result) {
        RandomSource random = RandomSource.create(Mth.getSeed(foot));
        if (random.nextFloat() > 0.5F) return;
        BlockPos.MutableBlockPos cursor = foot.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2).mutable();
        if (box != null && !box.isInside(cursor)) return;
        if (!open(level, cursor)) return;
        for (int i = 0; i < MAX_LENGTH && open(level, cursor.below()); i++) cursor.move(0, -1, 0);
        BlockState debris = switch (random.nextInt(3)) {
            case 0 -> (patinated ? OWBlocks.PATINATED_STEEL_PLATING : OWBlocks.CORRODED_STEEL_PLATING).get().defaultBlockState();
            case 1 -> (patinated ? OWBlocks.PATINATED_STEEL_BEAM : OWBlocks.CORRODED_STEEL_BEAM).get().defaultBlockState();
            default -> Blocks.GRAVEL.defaultBlockState();
        };
        result.add(new StructureTemplate.StructureBlockInfo(cursor.immutable(), debris, null));
    }

    private void wreck(ServerLevelAccessor level, BoundingBox box, BlockPos foot, List<StructureTemplate.StructureBlockInfo> result) {
        RandomSource random = RandomSource.create(Mth.getSeed(foot));
        for (int piece = 0; piece < 3; piece++) {
            BlockPos.MutableBlockPos cursor = foot.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4).mutable();
            if (box != null && !box.isInside(cursor)) continue;
            if (!open(level, cursor)) continue;
            for (int i = 0; i < MAX_LENGTH && open(level, cursor.below()); i++) cursor.move(0, -1, 0);
            Block block = switch (random.nextInt(5)) {
                case 0 -> OWBlocks.SEATITAN_WRECK_HUSK.get();
                case 1 -> OWBlocks.SEATITAN_WRECK_TORSO.get();
                case 2 -> OWBlocks.SEATITAN_WRECK_ARM.get();
                case 3 -> OWBlocks.SEATITAN_WRECK_LEG.get();
                default -> (patinated ? OWBlocks.PATINATED_STEEL_PLATING : OWBlocks.CORRODED_STEEL_PLATING).get();
            };
            BlockState state = block.defaultBlockState();
            if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
                state = state.setValue(BlockStateProperties.WATERLOGGED, true)
                        .setValue(HorizontalDirectionalBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random));
            }
            result.add(new StructureTemplate.StructureBlockInfo(cursor.immutable(), state, null));
        }
    }

    private boolean open(ServerLevelAccessor level, BlockPos pos) {
        if (pos.getY() <= level.getMinBuildHeight()) return false;
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.getFluidState().is(FluidTags.WATER) && state.getCollisionShape(level, pos).isEmpty();
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return OWStructureProcessors.DEEP_LEGS.get();
    }
}
