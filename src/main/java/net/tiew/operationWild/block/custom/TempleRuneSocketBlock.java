package net.tiew.operationWild.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.cinematic.OWCinematics;
import net.tiew.operationWild.item.OWItems;

import java.util.ArrayList;
import java.util.List;

public class TempleRuneSocketBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<TempleRuneSocketBlock> CODEC = simpleCodec(TempleRuneSocketBlock::new);
    public static final EnumProperty<Rune> RUNE = EnumProperty.create("rune", Rune.class);
    public static final EnumProperty<Rune> WANTS = EnumProperty.create("wants", Rune.class, Rune.JAGUAR, Rune.SERPENT);
    private static final int ANSWER_TICKS = 16;
    private static final int RETRY_TICKS = 400;
    private static final int REACH = 10;
    private static final int HEIGHT = 7;
    private static final double BREATH = 3.0;
    private static final float DAMAGE = 4.0F;

    public enum Rune implements StringRepresentable {
        EMPTY("empty"),
        JAGUAR("jaguar"),
        SERPENT("serpent");

        private final String id;

        Rune(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }

        private ItemStack stack() {
            return switch (this) {
                case EMPTY -> ItemStack.EMPTY;
                case JAGUAR -> new ItemStack(OWItems.RUNE_JAGUAR.get());
                case SERPENT -> new ItemStack(OWItems.RUNE_SERPENT.get());
            };
        }

        private static Rune of(ItemStack stack) {
            if (stack.is(OWItems.RUNE_JAGUAR.get())) return JAGUAR;
            return stack.is(OWItems.RUNE_SERPENT.get()) ? SERPENT : EMPTY;
        }
    }

    public TempleRuneSocketBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(RUNE, Rune.EMPTY).setValue(WANTS, Rune.JAGUAR));
    }

    @Override
    protected MapCodec<TempleRuneSocketBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, RUNE, WANTS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Rune rune = Rune.of(stack);
        if (rune == Rune.EMPTY || state.getValue(RUNE) != Rune.EMPTY) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, state.setValue(RUNE, rune));
            level.playSound(null, pos, SoundEvents.LODESTONE_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
            level.scheduleTick(pos, this, ANSWER_TICKS);
            stack.consume(1, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Rune rune = state.getValue(RUNE);
        if (rune == Rune.EMPTY) return player.isCreative() ? this.changeWish(state, level, pos, player) : InteractionResult.PASS;
        if (!player.isCreative() && this.sockets(level, pos).stream().allMatch(socket -> isRight(level.getBlockState(socket)))) {
            if (level instanceof ServerLevel server) TempleThreshold.reopen(server, pos);
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, state.setValue(RUNE, Rune.EMPTY));
            level.playSound(null, pos, SoundEvents.LODESTONE_BREAK, SoundSource.BLOCKS, 1.0F, 0.9F);
            if (!player.isCreative()) player.getInventory().placeItemBackInInventory(rune.stack());
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private InteractionResult changeWish(BlockState state, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide()) {
            BlockState next = state.cycle(WANTS);
            level.setBlockAndUpdate(pos, next);
            player.displayClientMessage(Component.translatable("owquests.temple.socket_wants", next.getValue(WANTS).stack().getHoverName()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private static boolean isRight(BlockState state) {
        return state.getValue(RUNE) == state.getValue(WANTS);
    }

    private List<BlockPos> sockets(Level level, BlockPos pos) {
        List<BlockPos> result = new ArrayList<>();
        for (BlockPos other : BlockPos.betweenClosed(pos.offset(-REACH, -HEIGHT, -REACH), pos.offset(REACH, HEIGHT, REACH))) {
            if (level.getBlockState(other).is(this)) result.add(other.immutable());
        }
        return result;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        List<BlockPos> sockets = this.sockets(level, pos);
        if (sockets.stream().anyMatch(socket -> level.getBlockState(socket).getValue(RUNE) == Rune.EMPTY)) return;
        if (sockets.stream().allMatch(socket -> isRight(level.getBlockState(socket)))) {
            this.openDoor(level, pos, sockets);
            return;
        }
        sockets.forEach(socket -> spit(level, socket));
    }

    private void openDoor(ServerLevel level, BlockPos pos, List<BlockPos> sockets) {
        BlockPos door = null;
        for (BlockPos other : BlockPos.betweenClosed(pos.offset(-REACH, -HEIGHT, -REACH), pos.offset(REACH, HEIGHT, REACH))) {
            if (level.getBlockState(other).getBlock() instanceof TempleDoorBlock && TempleDoorBlock.isShut(level, other.immutable())) {
                door = other.immutable();
                break;
            }
        }
        if (door == null || TempleThreshold.isSpent(level, door)) return;
        level.scheduleTick(pos, this, RETRY_TICKS);
        TempleThreshold.watch(level, door, level.getBlockState(pos).getValue(FACING).getOpposite());
        List<ServerPlayer> audience = TempleScenes.audience(level, pos);
        if (!audience.isEmpty()) TempleScenes.runes(level, sockets, door, audience);
        else if (level.players().stream().noneMatch(OWCinematics::isWatching)) TempleDoorBlock.raise(level, door);
    }

    private static void spit(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Vec3 out = Vec3.atLowerCornerOf(state.getValue(FACING).getNormal());
        Vec3 mouth = Vec3.atCenterOf(pos).add(out.scale(0.7));
        ItemEntity rune = new ItemEntity(level, mouth.x, mouth.y, mouth.z, state.getValue(RUNE).stack(), out.x * 0.28, 0.15, out.z * 0.28);
        rune.setInvulnerable(true);
        rune.setUnlimitedLifetime();
        level.addFreshEntity(rune);
        level.setBlockAndUpdate(pos, state.setValue(RUNE, Rune.EMPTY));
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, 0.6F);
        for (int i = 0; i < 40; i++) {
            double speed = 0.15 + level.random.nextDouble() * 0.25;
            level.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, 0, out.x + (level.random.nextDouble() - 0.5) * 0.5, (level.random.nextDouble() - 0.5) * 0.4, out.z + (level.random.nextDouble() - 0.5) * 0.5, speed);
        }
        AABB breath = new AABB(mouth, mouth.add(out.scale(BREATH))).inflate(0.9, 1.4, 0.9);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, breath)) {
            if (target.hurt(level.damageSources().inFire(), DAMAGE)) target.igniteForSeconds(2.0F);
        }
    }
}
