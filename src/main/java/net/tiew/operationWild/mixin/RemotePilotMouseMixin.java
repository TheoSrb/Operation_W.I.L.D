package net.tiew.operationWild.mixin;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import net.tiew.operationWild.client.OWRemotePilotClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MouseHandler.class)
public abstract class RemotePilotMouseMixin {

    @Redirect(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void owTurnVulture(LocalPlayer player, double deltaX, double deltaY) {
        if (!OWRemotePilotClient.turn(deltaX, deltaY)) player.turn(deltaX, deltaY);
    }
}
