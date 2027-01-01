package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class TempleIdolBlock extends Block {

    public static final int BRIGHTEST = 3;
    public static final IntegerProperty POWER = IntegerProperty.create("power", 0, BRIGHTEST);
    public static final BooleanProperty EYE = BooleanProperty.create("eye");

    public TempleIdolBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWER, 0).setValue(EYE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWER, EYE);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWER) > 0 && !TempleIdolVoice.speaks(level)) TempleIdolVoice.glow(level, pos, 0);
    }
}
