package net.tiew.operationWild.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.OWRemotePilotClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class RemotePilotCameraMixin {

    @Shadow private Entity entity;

    @Shadow private boolean detached;

    @Shadow private float partialTickTime;

    @Shadow protected abstract void setPosition(Vec3 pos);

    @Shadow protected abstract void setRotation(float yRot, float xRot);

    @ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"), index = 1)
    private double owLiftPilotPivot(double y) {
        return y + OWRemotePilotClient.pivotLift(this.entity, this.detached, this.partialTickTime);
    }

    @Inject(method = "setup", at = @At("TAIL"))
    private void owShiftPilotCamera(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        OWRemotePilotClient.CameraShift shift = OWRemotePilotClient.shiftCamera((Camera) (Object) this, entity, partialTick);
        if (shift == null) return;
        this.setRotation(shift.yaw(), shift.pitch());
        this.setPosition(shift.position());
    }
}
