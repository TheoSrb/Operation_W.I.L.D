package net.tiew.operationWild.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.tiew.operationWild.client.cinematic.OWCinematicPlayer;
import net.tiew.operationWild.screen.manuscript.OWManuscriptScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ToastComponent.class)
public abstract class CinematicToastMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void ow$holdToasts(GuiGraphics graphics, CallbackInfo ci) {
        if (OWCinematicPlayer.hidesHud() || Minecraft.getInstance().screen instanceof OWManuscriptScreen) ci.cancel();
    }
}
