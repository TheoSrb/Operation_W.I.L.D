package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.cinematic.OWCinematicPlayer;
import net.tiew.operationWild.entity.misc.Submarine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SoundEngine.class)
public abstract class SubmarineSoundListenerMixin {

    @ModifyExpressionValue(method = "updateSource",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getPosition()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 ow$listenFromCockpit(Vec3 original, @Local(argsOnly = true) Camera camera) {
        if (!camera.isDetached() || OWCinematicPlayer.isPlaying()) return original;
        Entity viewer = camera.getEntity();
        if (viewer == null || !(viewer.getVehicle() instanceof Submarine)) return original;
        return viewer.getEyePosition(camera.getPartialTickTime());
    }
}
