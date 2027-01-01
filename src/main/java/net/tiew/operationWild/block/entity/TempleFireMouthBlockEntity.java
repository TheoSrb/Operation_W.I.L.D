package net.tiew.operationWild.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.custom.TempleFireMouthBlock;

public class TempleFireMouthBlockEntity extends BlockEntity {

    private static final int PERIOD = 100;
    private static final int WAVE_TICKS = 3;
    private static final int WARNING_TICKS = 18;
    private static final int BREATH_TICKS = 22;
    private static final double REACH = 5.0;
    private static final double HALF_WIDTH = 1.6;
    private static final double HALF_HEIGHT = 1.9;
    private static final float DAMAGE = 5.0F;
    private static final float BURNING_SECONDS = 3.0F;

    public TempleFireMouthBlockEntity(BlockPos pos, BlockState state) {
        super(OWBlockEntities.TEMPLE_FIRE_MOUTH.get(), pos, state);
    }

    public static int phase(Level level, BlockPos pos, Direction facing) {
        int along = facing.getAxis() == Direction.Axis.Z ? pos.getX() : pos.getZ();
        return (int) Math.floorMod(level.getGameTime() + (long) along * WAVE_TICKS, (long) PERIOD);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TempleFireMouthBlockEntity mouth) {
        Direction facing = state.getValue(TempleFireMouthBlock.FACING);
        int phase = phase(level, pos, facing);
        boolean armed = state.getValue(TempleFireMouthBlock.ARMED);
        boolean fire = armed && phase >= WARNING_TICKS && phase < WARNING_TICKS + BREATH_TICKS;
        boolean eyes = armed && phase < WARNING_TICKS + BREATH_TICKS;
        if (state.getValue(TempleFireMouthBlock.LIT) != fire || state.getValue(TempleFireMouthBlock.EYES) != eyes) {
            if (fire) level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.9F, 0.6F);
            else if (eyes) level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.5F, 0.5F);
            level.setBlock(pos, state.setValue(TempleFireMouthBlock.LIT, fire).setValue(TempleFireMouthBlock.EYES, eyes), Block.UPDATE_CLIENTS);
        }
        if (fire) scorch(level, pos, facing);
    }

    private static void scorch(Level level, BlockPos pos, Direction facing) {
        Vec3 muzzle = Vec3.atCenterOf(pos).add(Vec3.atLowerCornerOf(facing.getNormal()).scale(0.6));
        Vec3 end = muzzle.add(Vec3.atLowerCornerOf(facing.getNormal()).scale(REACH - 0.1));
        AABB jet = facing.getAxis() == Direction.Axis.Z ? new AABB(muzzle, end).inflate(HALF_WIDTH, HALF_HEIGHT, 0.0) : new AABB(muzzle, end).inflate(0.0, HALF_HEIGHT, HALF_WIDTH);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, jet)) {
            Vec3 body = target.getBoundingBox().getCenter();
            if (level.clip(new ClipContext(muzzle, body, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() != HitResult.Type.MISS) continue;
            if (target.hurt(level.damageSources().inFire(), DAMAGE)) target.igniteForSeconds(BURNING_SECONDS);
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TempleFireMouthBlockEntity mouth) {
        Direction facing = state.getValue(TempleFireMouthBlock.FACING);
        RandomSource random = level.random;
        Vec3 out = Vec3.atLowerCornerOf(facing.getNormal());
        Vec3 side = Vec3.atLowerCornerOf(facing.getClockWise().getNormal());
        Vec3 muzzle = Vec3.atCenterOf(pos).add(out.scale(0.6)).subtract(0.0, 0.2, 0.0);
        if (state.getValue(TempleFireMouthBlock.LIT)) {
            for (int i = 0; i < 14; i++) {
                Vec3 speed = out.scale(0.24 + random.nextDouble() * 0.14).add(side.scale((random.nextDouble() - 0.5) * 0.24)).add(0.0, (random.nextDouble() - 0.35) * 0.18, 0.0);
                level.addParticle(random.nextInt(6) == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, speed.x, speed.y, speed.z);
            }
            if (random.nextInt(2) == 0) level.addParticle(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z, out.x * 0.2, 0.04, out.z * 0.2);
        } else if (state.getValue(TempleFireMouthBlock.EYES) && random.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, out.x * 0.03, 0.03, out.z * 0.03);
        }
    }
}
