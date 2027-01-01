package net.tiew.operationWild.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.custom.TempleJet;
import net.tiew.operationWild.block.custom.TempleWaterMouthBlock;
import net.tiew.operationWild.block.custom.TempleWaterMouthBlock.Breath;

public class TempleWaterMouthBlockEntity extends BlockEntity {

    private static final int PERIOD = 120;
    private static final int WARNING_TICKS = 24;
    private static final int BREATH_TICKS = 34;
    private static final int LONGEST_JET = 26;
    private static final int MEASURE_TICKS = 40;
    private static final double HALF_WIDTH = 2.4;
    private static final double STEADY_SPEED = 0.62;
    private static final double PULSE_SPEED = 0.5;
    private static final double THRUST = 0.17;

    private int length = -1;

    public TempleWaterMouthBlockEntity(BlockPos pos, BlockState state) {
        super(OWBlockEntities.TEMPLE_WATER_MOUTH.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TempleWaterMouthBlockEntity mouth) {
        Breath breath = state.getValue(TempleWaterMouthBlock.BREATH);
        if (breath == Breath.ASLEEP) return;
        Direction facing = state.getValue(TempleWaterMouthBlock.FACING);
        if (mouth.length < 0 || level.getGameTime() % MEASURE_TICKS == 0) mouth.length = TempleJet.measure(level, pos, facing, LONGEST_JET);
        TempleJet jet = new TempleJet(pos, facing, mouth.length, HALF_WIDTH);
        int phase = (int) Math.floorMod(level.getGameTime(), (long) PERIOD);
        boolean steady = breath == Breath.STEADY;
        boolean blowing = steady || phase >= WARNING_TICKS && phase < WARNING_TICKS + BREATH_TICKS;
        boolean eyes = steady || phase < WARNING_TICKS + BREATH_TICKS;
        if (level.isClientSide()) bubbles(level, jet, blowing, eyes, steady);
        else announce(level, pos, state, phase, steady, eyes);
        if (blowing) jet.sweep(level, steady ? STEADY_SPEED : PULSE_SPEED, THRUST, Entity::isInWater);
    }

    private static void announce(Level level, BlockPos pos, BlockState state, int phase, boolean steady, boolean eyes) {
        if (state.getValue(TempleWaterMouthBlock.EYES) != eyes) level.setBlock(pos, state.setValue(TempleWaterMouthBlock.EYES, eyes), Block.UPDATE_CLIENTS);
        if (steady) return;
        if (phase == 0) level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.5F, 0.5F);
        else if (phase == WARNING_TICKS) level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, SoundSource.BLOCKS, 0.7F, 0.8F);
    }

    private static void bubbles(Level level, TempleJet jet, boolean blowing, boolean eyes, boolean steady) {
        RandomSource random = level.random;
        Vec3 out = jet.out();
        if (blowing) {
            AABB box = jet.box();
            for (int i = 0; i < 10; i++) {
                Vec3 spot = new Vec3(box.minX + random.nextDouble() * box.getXsize(), box.minY + random.nextDouble() * box.getYsize(), box.minZ + random.nextDouble() * box.getZsize());
                level.addAlwaysVisibleParticle(ParticleTypes.BUBBLE, spot.x, spot.y, spot.z, out.x * 1.4, out.y * 1.4, out.z * 1.4);
            }
            if (steady && random.nextInt(50) == 0) level.playLocalSound(jet.pos(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.5F, 0.8F, false);
        } else if (eyes) {
            Vec3 muzzle = Vec3.atCenterOf(jet.pos()).add(out.scale(0.7));
            level.addParticle(ParticleTypes.BUBBLE, muzzle.x + (random.nextDouble() - 0.5) * 0.4, muzzle.y + (random.nextDouble() - 0.5) * 0.4, muzzle.z + (random.nextDouble() - 0.5) * 0.4, out.x * 0.2, out.y * 0.2 + 0.05, out.z * 0.2);
        }
    }
}
