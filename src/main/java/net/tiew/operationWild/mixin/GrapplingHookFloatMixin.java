package net.tiew.operationWild.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.tiew.operationWild.entity.misc.GrapplingHookEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class GrapplingHookFloatMixin {

    @Shadow
    public ServerPlayer player;

    @Shadow
    private int aboveGroundTickCount;

    @Inject(method = "tick", at = @At("HEAD"))
    private void ow$allowHanging(CallbackInfo ci) {
        GrapplingHookEntity hook = GrapplingHookEntity.activeOf(this.player);
        if (hook != null && hook.isAnchored()) this.aboveGroundTickCount = 0;
    }
}
