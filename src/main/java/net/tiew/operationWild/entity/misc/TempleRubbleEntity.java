package net.tiew.operationWild.entity.misc;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntityRegistry;

public class TempleRubbleEntity extends Entity {

    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(TempleRubbleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> GROUND = SynchedEntityData.defineId(TempleRubbleEntity.class, EntityDataSerializers.FLOAT);
    private static final double GRAVITY = 0.055;
    private static final double DRAG = 0.985;
    private static final int LONGEST_FALL = 100;

    public TempleRubbleEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static TempleRubbleEntity fall(ServerLevel level, Vec3 from, double ground, float scale) {
        TempleRubbleEntity rubble = new TempleRubbleEntity(OWEntityRegistry.TEMPLE_RUBBLE.get(), level);
        rubble.entityData.set(SCALE, scale);
        rubble.entityData.set(GROUND, (float) ground + scale * 0.5F);
        rubble.setPos(from);
        level.addFreshEntity(rubble);
        return rubble;
    }

    public int ticksToGround() {
        double height = this.getY() - this.entityData.get(GROUND);
        double speed = 0.0;
        int ticks = 0;
        while (height > 0.0 && ticks < LONGEST_FALL) {
            speed = (speed + GRAVITY) * DRAG;
            height -= speed;
            ticks++;
        }
        return ticks;
    }

    @Override
    public void tick() {
        super.tick();
        double ground = this.entityData.get(GROUND);
        if (this.getY() <= ground || this.tickCount > LONGEST_FALL) {
            if (!this.level().isClientSide) this.discard();
            return;
        }
        double speed = (this.getDeltaMovement().y - GRAVITY) * DRAG;
        this.setDeltaMovement(0.0, speed, 0.0);
        this.setPos(this.getX(), Math.max(ground, this.getY() + speed), this.getZ());
    }

    public float size() {
        return this.entityData.get(SCALE);
    }

    public float spin(float partialTick) {
        return Math.min(this.tickCount + partialTick, LONGEST_FALL) * (4.0F + Mth.positiveModulo(this.getId() * 7, 9));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SCALE, 1.0F);
        builder.define(GROUND, -1000.0F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
