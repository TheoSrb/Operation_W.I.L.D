package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class TempleSnareBlock extends Block {

    public static final BooleanProperty PRESSED = BooleanProperty.create("pressed");

    public TempleSnareBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PRESSED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PRESSED);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (level instanceof ServerLevel server && !state.getValue(PRESSED) && entity instanceof Player player && TempleGates.plays(player)) TempleChase.start(server, pos.immutable());
    }

    static void press(ServerLevel level, BlockPos start, boolean pressed) {
        for (BlockPos pos : BlockPos.betweenClosed(start.offset(-4, 0, -4), start.offset(4, 0, 4))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof TempleSnareBlock) level.setBlockAndUpdate(pos, state.setValue(PRESSED, pressed));
        }
    }
}
