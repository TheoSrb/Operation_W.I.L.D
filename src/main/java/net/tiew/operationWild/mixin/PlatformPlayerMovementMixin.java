package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.tiew.operationWild.entity.platform.OWPlatformOccupants;
import net.tiew.operationWild.entity.platform.OWPlatformPhysics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class PlatformPlayerMovementMixin {

    @Shadow
    public ServerPlayer player;

    @ModifyConstant(method = "handleMovePlayer", constant = @Constant(doubleValue = 0.0625))
    private double ow$relaxPlatformMovedWrongly(double original) {
        if (this.player != null && OWPlatformPhysics.relaxesServerMovementChecks(this.player)) return Double.MAX_VALUE;
        return original;
    }

    @ModifyConstant(method = "handleMovePlayer", constant = {@Constant(floatValue = 100.0F), @Constant(floatValue = 300.0F)})
    private float ow$carrierJumpNotTooQuick(float original) {
        if (this.player != null && OWPlatformOccupants.rideOutCarrierJump(this.player)) return Float.MAX_VALUE;
        return original;
    }

    @ModifyConstant(method = "handleMoveVehicle", constant = @Constant(doubleValue = 100.0))
    private double ow$vehicleCarrierJumpNotTooQuick(double original) {
        if (this.player != null && OWPlatformPhysics.vehicleRidesOutCarrierJump(this.player.getRootVehicle())) return Double.MAX_VALUE;
        return original;
    }

    @WrapOperation(method = "handleMoveVehicle", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;noCollision(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Z"))
    private boolean ow$platformVehicleCarriedIntoBlocks(ServerLevel level, Entity entity, AABB box, Operation<Boolean> original) {
        if (OWPlatformPhysics.relaxesVehicleChecks(entity)) return true;
        return original.call(level, entity, box);
    }

    @Inject(method = "isPlayerCollidingWithAnythingNew", at = @At("HEAD"), cancellable = true)
    private void ow$carriedIntoBlocks(CallbackInfoReturnable<Boolean> cir) {
        if (this.player != null && OWPlatformPhysics.isStandingOnPlatformServer(this.player)) cir.setReturnValue(false);
    }

    @Inject(method = "noBlocksAround", at = @At("HEAD"), cancellable = true)
    private void ow$platformCountsAsGround(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (OWPlatformPhysics.hasRecentContact(entity) || OWPlatformPhysics.isNearPlatform(entity)
                || entity instanceof ServerPlayer serverPlayer && OWPlatformPhysics.isStandingOnPlatformServer(serverPlayer)) {
            cir.setReturnValue(false);
        }
    }
}
