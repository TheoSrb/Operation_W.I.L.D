package net.tiew.operationWild.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.joml.Vector3f;

public class GlowingKelpBlock extends AbyssalKelpBlock {
    public static final MapCodec<GlowingKelpBlock> CODEC = simpleCodec(GlowingKelpBlock::new);
    public static final BooleanProperty BULBS = BooleanProperty.create("bulbs");
    private static final DustParticleOptions GLOW = new DustParticleOptions(new Vector3f(1.0F, 0.18F, 0.16F), 0.7F);

    public GlowingKelpBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(BULBS, true));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BULBS);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(BULBS) || random.nextInt(6) != 0) return;
        double x = pos.getX() + 0.3D + random.nextDouble() * 0.4D;
        double y = pos.getY() + random.nextDouble();
        double z = pos.getZ() + 0.3D + random.nextDouble() * 0.4D;
        level.addParticle(GLOW, x, y, z, 0.0D, 0.02D, 0.0D);
    }
}
