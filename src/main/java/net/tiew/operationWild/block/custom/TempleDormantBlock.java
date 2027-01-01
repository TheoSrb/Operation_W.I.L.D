package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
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
import net.tiew.operationWild.block.custom.TempleEmblemBlock.Symbol;

public class TempleDormantBlock extends Block {

    public static final EnumProperty<Symbol> SYMBOL = TempleEmblemBlock.SYMBOL;
    public static final BooleanProperty CHANNEL = BooleanProperty.create("channel");
    private static final int DUST_CHANCE = 9;

    public TempleDormantBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(SYMBOL, Symbol.WATER).setValue(CHANNEL, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SYMBOL, CHANNEL);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return context.isHoldingItem(this.asItem()) ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(DUST_CHANCE) == 0) level.addParticle(ParticleTypes.WAX_OFF, pos.getX() + random.nextDouble(), pos.getY() + 0.9, pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isCreative()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            BlockState next = player.isShiftKeyDown() ? state.cycle(CHANNEL) : state.cycle(SYMBOL);
            level.setBlockAndUpdate(pos, next);
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.6F, 0.8F);
            player.displayClientMessage(Component.translatable(next.getValue(CHANNEL) ? "owquests.temple.dormant_channel" : "owquests.temple.dormant_stone", Component.translatable("owquests.temple.wing_" + next.getValue(SYMBOL).getSerializedName())), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
