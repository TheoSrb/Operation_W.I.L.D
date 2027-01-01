package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public class TempleLooseSlabBlock extends Block {

    public static final EnumProperty<Hold> HOLD = EnumProperty.create("hold", Hold.class);
    public static final BooleanProperty SAFE = BooleanProperty.create("safe");
    public static final EnumProperty<Grip> GRIP = EnumProperty.create("grip", Grip.class);
    private static final int CELL_REACH = 3;
    private static final int RETURN_TICKS = 100;

    public enum Hold implements StringRepresentable {
        STABLE("stable"),
        SHAKING("shaking"),
        FALLEN("fallen");

        private final String id;

        Hold(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    public enum Grip implements StringRepresentable {
        FRAIL("frail", 5),
        NORMAL("normal", 10),
        FIRM("firm", 18);

        private final String id;
        private final int ticks;

        Grip(String id, int ticks) {
            this.id = id;
            this.ticks = ticks;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    public TempleLooseSlabBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HOLD, Hold.STABLE).setValue(SAFE, false).setValue(GRIP, Grip.NORMAL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HOLD, SAFE, GRIP);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HOLD) == Hold.FALLEN ? Shapes.empty() : Shapes.block();
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(HOLD) == Hold.FALLEN ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!(level instanceof ServerLevel server) || !holdsPlayer(entity) || state.getValue(SAFE) || state.getValue(HOLD) != Hold.STABLE) return;
        Set<BlockPos> cell = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(pos.immutable());
        cell.add(pos.immutable());
        while (!open.isEmpty()) {
            BlockPos slab = open.poll();
            BlockState current = level.getBlockState(slab);
            level.setBlock(slab, current.setValue(HOLD, Hold.SHAKING), Block.UPDATE_ALL);
            level.scheduleTick(slab, this, current.getValue(GRIP).ticks);
            crumble(server, slab, current, 8);
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = slab.relative(direction);
                BlockState other = level.getBlockState(next);
                if (next.distManhattan(pos) <= CELL_REACH && other.is(this) && !other.getValue(SAFE) && other.getValue(HOLD) == Hold.STABLE && cell.add(next)) open.add(next);
            }
        }
        level.playSound(null, pos, SoundEvents.DEEPSLATE_BRICKS_HIT, SoundSource.BLOCKS, 1.4F, 0.6F);
    }

    private static boolean holdsPlayer(Entity entity) {
        return entity instanceof Player || entity.hasPassenger(rider -> rider instanceof Player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isCreative()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            boolean tuning = player.isShiftKeyDown();
            BlockState next = tuning ? state.cycle(GRIP) : state.cycle(SAFE);
            level.setBlockAndUpdate(pos, next);
            Component message = tuning ? Component.translatable("owquests.temple.slab_grip", next.getValue(GRIP).ticks / 20.0F) : Component.translatable(next.getValue(SAFE) ? "owquests.temple.slab_safe" : "owquests.temple.slab_loose");
            player.displayClientMessage(message, true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        switch (state.getValue(HOLD)) {
            case SHAKING -> {
                level.setBlock(pos, state.setValue(HOLD, Hold.FALLEN), Block.UPDATE_ALL);
                level.scheduleTick(pos, this, RETURN_TICKS);
                level.playSound(null, pos, SoundEvents.DEEPSLATE_BRICKS_BREAK, SoundSource.BLOCKS, 1.2F, 0.7F);
                crumble(level, pos, state, 40);
            }
            case FALLEN -> level.setBlock(pos, state.setValue(HOLD, Hold.STABLE), Block.UPDATE_ALL);
            default -> {
            }
        }
    }

    private void crumble(ServerLevel level, BlockPos pos, BlockState state, int count) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state.setValue(HOLD, Hold.STABLE)),
                pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, count, 0.35, 0.2, 0.35, 0.05);
    }
}
