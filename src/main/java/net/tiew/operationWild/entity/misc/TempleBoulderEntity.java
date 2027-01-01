package net.tiew.operationWild.entity.misc;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TempleBoulderEntity extends Entity {

    public static final double RADIUS = 3.5;
    private static final int ORPHAN_TICKS = 400;

    private float roll;
    private float rollO;
    private Vec3 heading = new Vec3(0.0, 0.0, 1.0);
    private Vec3 last = Vec3.ZERO;
    private int still;

    public TempleBoulderEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.last == Vec3.ZERO) this.last = this.position();
        Vec3 move = this.position().subtract(this.last).multiply(1.0, 0.0, 1.0);
        this.last = this.position();
        this.rollO = this.roll;
        if (move.lengthSqr() > 1.0E-5) {
            this.heading = move.normalize();
            this.roll += (float) (move.length() / RADIUS * Mth.RAD_TO_DEG);
            this.still = 0;
        } else if (!this.level().isClientSide && ++this.still > ORPHAN_TICKS) {
            this.discard();
        }
    }

    public float roll(float partialTick) {
        return Mth.lerp(partialTick, this.rollO, this.roll);
    }

    public Vec3 heading() {
        return this.heading;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
