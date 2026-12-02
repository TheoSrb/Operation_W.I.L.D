package net.tiew.operationWild.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.tiew.operationWild.entity.OWRemotePilots;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LevelRenderer.class)
public abstract class RemotePilotLevelRendererMixin {

    @Redirect(method = "setupRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getX()D"))
    private double owViewX(LocalPlayer player) {
        return OWRemotePilots.viewPosition(player).x;
    }

    @Redirect(method = "setupRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getY()D"))
    private double owViewY(LocalPlayer player) {
        return OWRemotePilots.viewPosition(player).y;
    }

    @Redirect(method = "setupRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getZ()D"))
    private double owViewZ(LocalPlayer player) {
        return OWRemotePilots.viewPosition(player).z;
    }
}
