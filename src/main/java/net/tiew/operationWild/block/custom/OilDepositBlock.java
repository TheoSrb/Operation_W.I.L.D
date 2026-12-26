package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.entity.OilVentBlockEntity;
import net.tiew.operationWild.particle.OWParticles;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

public class OilDepositBlock extends Block implements EntityBlock {
    public static final int MAX_RESERVE = 4;
    public static final IntegerProperty RESERVE = IntegerProperty.create("reserve", 1, MAX_RESERVE);
    public static final BooleanProperty BURNING = BooleanProperty.create("burning");
    public static final BooleanProperty VENT = BooleanProperty.create("vent");
    public static final int BURNING_LIGHT = 14;
    private static final int BURN_INTERVAL = 30;
    private static final int BURN_JITTER = 20;
    private static final float SPREAD_CHANCE = 0.5F;
    private static final float CONSUME_CHANCE = 0.125F;
    private static final int COLUMN_HEIGHT = 28;
    private static final int COLUMN_PUFFS = 10;
    private static final double COLUMN_RISE = 0.05D;

    public OilDepositBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(RESERVE, 1).setValue(BURNING, false).setValue(VENT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RESERVE, BURNING, VENT);
    }

    public static boolean isBurning(BlockState state) {
        return state.getBlock() instanceof OilDepositBlock && state.getValue(BURNING);
    }

    public static void drawFrom(Level level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof OilDepositBlock)) return;
        int reserve = state.getValue(RESERVE);
        level.setBlock(pos, reserve > 1 ? state.setValue(RESERVE, reserve - 1) : OWBlocks.DEPLETED_OIL_DEPOSIT.get().defaultBlockState(), Block.UPDATE_ALL);
        if (reserve > 1 && state.getValue(BURNING)) level.scheduleTick(pos, state.getBlock(), BURN_INTERVAL);
    }

    public static boolean ignite(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof OilDepositBlock) || state.getValue(BURNING)) return false;
        if (level.isClientSide) return true;
        level.setBlock(pos, state.setValue(BURNING, true), Block.UPDATE_ALL);
        level.scheduleTick(pos, state.getBlock(), BURN_INTERVAL + level.random.nextInt(BURN_JITTER));
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.8F, 0.7F + level.random.nextFloat() * 0.2F);
        return true;
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        drawFrom(level, pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        boolean flint = stack.is(Items.FLINT_AND_STEEL);
        if (!flint && !stack.is(Items.FIRE_CHARGE) || !ignite(level, pos)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (flint) stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        else stack.consume(1, player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onExplosionHit(BlockState state, Level level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> drops) {
        ignite(level, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(BURNING)) return;
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (random.nextFloat() < SPREAD_CHANCE) ignite(level, near.immutable());
        }
        if (random.nextInt(3) == 0) level.playSound(null, pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.0F, 0.6F + random.nextFloat() * 0.3F);
        if (random.nextFloat() < CONSUME_CHANCE) drawFrom(level, pos, state);
        else level.scheduleTick(pos, this, BURN_INTERVAL + random.nextInt(BURN_JITTER));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.getBlockState(pos.above()).isSolid()) return;
        double x = pos.getX() + random.nextDouble();
        double z = pos.getZ() + random.nextDouble();
        if (state.getValue(BURNING)) {
            for (int i = 0; i < 3; i++) {
                level.addParticle(ParticleTypes.FLAME, pos.getX() + random.nextDouble(), pos.getY() + 1.05D, pos.getZ() + random.nextDouble(), 0.0D, 0.04D + random.nextDouble() * 0.06D, 0.0D);
            }
            if (random.nextInt(4) == 0) level.addParticle(ParticleTypes.LAVA, x, pos.getY() + 1.0D, z, 0.0D, 0.0D, 0.0D);
            level.addAlwaysVisibleParticle(OWParticles.OIL_SMOKE.get(), true, x, pos.getY() + 1.3D, z, 0.0D, 0.07D, 0.0D);
        } else {
            smokeColumn(level, pos, random);
        }
    }

    private static void smokeColumn(Level level, BlockPos pos, RandomSource random) {
        BlockPos.MutableBlockPos cursor = pos.mutable();
        int height = 0;
        while (height < COLUMN_HEIGHT && level.isWaterAt(cursor.move(0, 1, 0)) && !level.getBlockState(cursor).isSolid()) height++;
        if (height == 0) return;
        int crowd = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(cursor.setWithOffset(pos, side)).getBlock() instanceof OilDepositBlock) crowd++;
        }
        if (crowd > 1 && random.nextInt(crowd * 2) != 0) return;
        int puffs = Math.max(1, Math.round(COLUMN_PUFFS * height / (float) COLUMN_HEIGHT / (1 + crowd * crowd)));
        for (int i = 0; i < puffs; i++) {
            double rise = random.nextDouble();
            level.addAlwaysVisibleParticle(OWParticles.OIL_SMOKE.get(), true, pos.getX() + random.nextDouble(), pos.getY() + 1.1D + rise * rise * (height - 0.5D), pos.getZ() + random.nextDouble(),
                    0.0D, COLUMN_RISE + random.nextDouble() * 0.02D, 0.0D);
        }
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(VENT) ? new OilVentBlockEntity(pos, state) : null;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!level.isClientSide || type != OWBlockEntities.OIL_VENT.get()) return null;
        return (tickLevel, pos, tickState, vent) -> OilVentBlockEntity.smoke(tickLevel, pos, tickState);
    }
}
