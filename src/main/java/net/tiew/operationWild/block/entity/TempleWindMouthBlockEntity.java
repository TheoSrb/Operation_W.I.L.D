package net.tiew.operationWild.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.custom.TempleJet;
import net.tiew.operationWild.block.custom.TempleWaterMouthBlock.Breath;
import net.tiew.operationWild.block.custom.TempleWindMouthBlock;

public class TempleWindMouthBlockEntity extends BlockEntity {

    private static final int PERIOD = 115;
    private static final int WARNING_TICKS = 20;
    private static final int BREATH_TICKS = 40;
    private static final int LONGEST_STREAM = 48;
    private static final int LONGEST_GUST = 24;
    private static final int MEASURE_TICKS = 40;
    private static final double HALF_WIDTH = 1.6;
    private static final double SPEED = 0.75;
    private static final double THRUST = 0.24;

    private int length = -1;

    public TempleWindMouthBlockEntity(BlockPos pos, BlockState state) {
        super(OWBlockEntities.TEMPLE_WIND_MOUTH.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TempleWindMouthBlockEntity mouth) {
        Breath breath = state.getValue(TempleWindMouthBlock.BREATH);
        if (breath == Breath.ASLEEP) return;
        Direction facing = state.getValue(TempleWindMouthBlock.FACING);
        if (mouth.length < 0 || level.getGameTime() % MEASURE_TICKS == 0) mouth.length = TempleJet.measure(level, pos, facing, breath == Breath.STEADY ? LONGEST_STREAM : LONGEST_GUST);
        TempleJet jet = new TempleJet(pos, facing, mouth.length, HALF_WIDTH);
        int phase = (int) Math.floorMod(level.getGameTime() + pos.getX() * 7L + pos.getZ() * 37L, (long) PERIOD);
        boolean steady = breath == Breath.STEADY;
        boolean blowing = steady || phase >= WARNING_TICKS && phase < WARNING_TICKS + BREATH_TICKS;
        boolean eyes = steady || phase < WARNING_TICKS + BREATH_TICKS;
        if (level.isClientSide()) gusts(level, jet, blowing, eyes);
        else announce(level, pos, state, phase, steady, eyes);
        if (blowing) jet.sweep(level, SPEED, THRUST, entity -> true);
    }

    private static void announce(Level level, BlockPos pos, BlockState state, int phase, boolean steady, boolean eyes) {
        if (state.getValue(TempleWindMouthBlock.EYES) != eyes) level.setBlock(pos, state.setValue(TempleWindMouthBlock.EYES, eyes), Block.UPDATE_CLIENTS);
        if (steady) {
            if (phase == 0) level.playSound(null, pos, SoundEvents.BREEZE_IDLE_GROUND, SoundSource.BLOCKS, 0.4F, 0.6F);
        } else if (phase == 0) level.playSound(null, pos, SoundEvents.BREEZE_INHALE, SoundSource.BLOCKS, 0.5F, 0.6F);
        else if (phase == WARNING_TICKS) level.playSound(null, pos, SoundEvents.BREEZE_SHOOT, SoundSource.BLOCKS, 0.7F, 0.6F);
    }

    private static void gusts(Level level, TempleJet jet, boolean blowing, boolean eyes) {
        RandomSource random = level.random;
        Vec3 out = jet.out();
        if (blowing) {
            AABB box = jet.box();
            for (int i = 0; i < 6; i++) {
                level.addAlwaysVisibleParticle(ParticleTypes.CLOUD, box.minX + random.nextDouble() * box.getXsize(), box.minY + random.nextDouble() * box.getYsize(), box.minZ + random.nextDouble() * box.getZsize(), out.x * 0.7, out.y * 0.7, out.z * 0.7);
            }
        } else if (eyes && random.nextInt(2) == 0) {
            Vec3 muzzle = Vec3.atCenterOf(jet.pos()).add(out.scale(1.4));
            level.addParticle(ParticleTypes.CLOUD, muzzle.x + random.nextDouble() - 0.5, muzzle.y + random.nextDouble() - 0.5, muzzle.z + random.nextDouble() - 0.5, -out.x * 0.12, -out.y * 0.12, -out.z * 0.12);
        }
    }
}
