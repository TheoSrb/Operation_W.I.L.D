package net.tiew.operationWild.entity.animals.aquatic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.jetbrains.annotations.Nullable;

public class OarfishPart extends PartEntity<OarfishEntity> {

    private static final float MIN_WIDTH = 0.3f;
    private static final float MIN_HEIGHT = 0.3f;
    private static final float RESIZE_EPSILON = 0.05f;

    public final int bone;
    private EntityDimensions size;

    public OarfishPart(OarfishEntity parent, int bone, float width, float height) {
        super(parent);
        this.bone = bone;
        this.size = EntityDimensions.scalable(width, height);
        this.refreshDimensions();
    }

    public void fit(AABB box) {
        float width = (float) Math.max(MIN_WIDTH, Math.max(box.getXsize(), box.getZsize()));
        float height = (float) Math.max(MIN_HEIGHT, box.getYsize());
        if (Math.abs(width - this.size.width()) > RESIZE_EPSILON || Math.abs(height - this.size.height()) > RESIZE_EPSILON) {
            this.size = EntityDimensions.scalable(width, height);
            this.refreshDimensions();
        }
        Vec3 center = box.getCenter();
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        this.xOld = this.xo;
        this.yOld = this.yo;
        this.zOld = this.zo;
        this.setPos(center.x, center.y - this.size.height() * 0.5, center.z);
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
    public boolean isPickable() {
        return this.getParent().isAlive() && !this.getParent().isCoiling();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return this.isAlive() && this.getParent().isAlive();
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        return this.getParent().hasPassenger(attacker) || (this.getParent().isCoiling() && attacker == this.getParent().getCoilTarget())
                || super.skipAttackInteraction(attacker);
    }

    @Nullable
    @Override
    public ItemStack getPickResult() {
        return this.getParent().getPickResult();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        return this.getParent().interact(player, hand);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) return false;
        return this.getParent().hurtPart(this, source, amount);
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity || this.getParent() == entity;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.size;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(double x, double y, double z) {
    }
}
