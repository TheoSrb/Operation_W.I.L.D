package net.tiew.operationWild.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.cinematic.OWCinematicPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Camera.class, priority = 2000)
public abstract class CinematicCameraMixin {

    @Shadow private boolean detached;

    @Shadow protected abstract void setPosition(Vec3 pos);

    @Shadow(remap = false) protected abstract void setRotation(float yRot, float xRot, float roll);

    @Inject(method = "setup", at = @At("TAIL"))
    private void ow$filmCinematic(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        OWCinematicPlayer.View view = OWCinematicPlayer.updateCamera((Camera) (Object) this, partialTick);
        if (view == null) return;
        this.setRotation(view.yaw(), view.pitch(), view.roll());
        this.setPosition(view.position());
        if (OWCinematicPlayer.detachesCamera()) this.detached = true;
    }
}
