package net.tiew.operationWild.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.tiew.operationWild.client.cinematic.OWCinematicPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class CinematicGameRendererMixin {

    @Inject(method = {"bobHurt", "bobView"}, at = @At("HEAD"), cancellable = true)
    private void ow$steadyCinematic(PoseStack poseStack, float partialTicks, CallbackInfo ci) {
        if (OWCinematicPlayer.isPlaying()) ci.cancel();
    }
}
