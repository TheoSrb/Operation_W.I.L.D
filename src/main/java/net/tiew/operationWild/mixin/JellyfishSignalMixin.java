package net.tiew.operationWild.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.entity.misc.JellyfishRedstone;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Level.class)
public abstract class JellyfishSignalMixin {

    private static final Direction[] OW_DIRECTIONS = Direction.values();

    public int getSignal(BlockPos pos, Direction direction) {
        Level self = (Level) (Object) this;
        if (JellyfishRedstone.isEnergized(self, pos)) return 15;
        BlockState state = self.getBlockState(pos);
        int signal = state.getSignal(self, pos, direction);
        return state.shouldCheckWeakPower(self, pos, direction) ? Math.max(signal, self.getDirectSignalTo(pos)) : signal;
    }

    public boolean hasNeighborSignal(BlockPos pos) {
        Level self = (Level) (Object) this;
        if (JellyfishRedstone.isEnergized(self, pos)) return true;
        for (Direction direction : OW_DIRECTIONS) {
            if (self.getSignal(pos.relative(direction), direction) > 0) return true;
        }
        return false;
    }

    public int getBestNeighborSignal(BlockPos pos) {
        Level self = (Level) (Object) this;
        if (JellyfishRedstone.isEnergized(self, pos)) return 15;
        int best = 0;
        for (Direction direction : OW_DIRECTIONS) {
            int signal = self.getSignal(pos.relative(direction), direction);
            if (signal >= 15) return 15;
            if (signal > best) best = signal;
        }
        return best;
    }
}
