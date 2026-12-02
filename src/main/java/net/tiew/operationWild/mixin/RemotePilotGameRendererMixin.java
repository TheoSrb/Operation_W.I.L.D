package net.tiew.operationWild.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.tiew.operationWild.client.OWRemotePilotClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GameRenderer.class)
public abstract class RemotePilotGameRendererMixin {

    @ModifyArg(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V"), index = 1)
    private Entity owViewThroughVulture(Entity entity) {
        return OWRemotePilotClient.viewEntity(entity);
    }

    @ModifyArg(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V"), index = 2)
    private boolean owDetachLeavingView(boolean detached) {
        return OWRemotePilotClient.forcesDetached(detached);
    }

    @Redirect(method = {"bobHurt", "bobView"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;"))
    private Entity owBobWithVulture(Minecraft minecraft) {
        Entity entity = minecraft.getCameraEntity();
        return entity == null ? null : OWRemotePilotClient.viewEntity(entity);
    }
}
