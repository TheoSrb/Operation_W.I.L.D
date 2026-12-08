package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntityRegistry;

public class MoleHillEntity extends Entity {

    public static final int GROW_TICKS = 14;
    public static final int FADE_TICKS = 60;
    private static final int MIN_LIFE = 3 * 60 * 20;
    private static final int MAX_LIFE = 5 * 60 * 20;

    private static final EntityDataAccessor<BlockState> SOIL = SynchedEntityData.defineId(MoleHillEntity.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(MoleHillEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(MoleHillEntity.class, EntityDataSerializers.FLOAT);

    public MoleHillEntity(EntityType<? extends MoleHillEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static void spawn(Level level, Vec3 at, BlockState soil, RandomSource random) {
        if (!(level instanceof ServerLevel server)) return;
        MoleHillEntity hill = new MoleHillEntity(OWEntityRegistry.MOLE_HILL.get(), server);
        hill.setPos(at.x, Math.floor(at.y + 0.01), at.z);
        hill.setYRot(random.nextFloat() * 360f);
        hill.entityData.set(SOIL, bareSoil(soil));
        hill.entityData.set(LIFE, MIN_LIFE + random.nextInt(MAX_LIFE - MIN_LIFE));
        hill.entityData.set(SIZE, 0.85f + random.nextFloat() * 0.3f);
        server.addFreshEntity(hill);
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, soil), at.x, at.y + 0.1, at.z, 18, 0.25, 0.1, 0.25, 0.15);
    }

    private static BlockState bareSoil(BlockState soil) {
        if (soil.is(Blocks.GRASS_BLOCK) || soil.is(Blocks.PODZOL) || soil.is(Blocks.MYCELIUM) || soil.is(Blocks.DIRT_PATH) || soil.is(Blocks.FARMLAND)) {
            return Blocks.DIRT.defaultBlockState();
        }
        return soil;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SOIL, Blocks.DIRT.defaultBlockState());
        builder.define(LIFE, MIN_LIFE);
        builder.define(SIZE, 1f);
    }

    public BlockState getSoil() { return this.entityData.get(SOIL); }

    public int getLife() { return this.entityData.get(LIFE); }

    public float getSize() { return this.entityData.get(SIZE); }

    public float heightScale(float partialTicks) {
        float age = this.tickCount + partialTicks;
        float grow = Math.min(1f, age / GROW_TICKS);
        float overshoot = grow < 1f ? grow * grow * (3f - 2f * grow) * (1f + 0.25f * (float) Math.sin(grow * Math.PI)) : 1f;
        float remaining = getLife() - age;
        float fade = remaining < FADE_TICKS ? Math.max(0f, remaining / FADE_TICKS) : 1f;
        return overshoot * fade;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;
        if (this.tickCount >= getLife()) {
            this.discard();
            return;
        }
        if (this.tickCount % 40 == 0 && this.level().getBlockState(this.blockPosition().below()).isAir()) this.discard();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
