package net.tiew.operationWild.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.tiew.operationWild.entity.OWRemotePilots;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerList.class)
public abstract class RemotePilotPlayerListMixin {

    @Redirect(method = "broadcast", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getX()D"))
    private double owHearX(ServerPlayer player) {
        return OWRemotePilots.viewPosition(player).x;
    }

    @Redirect(method = "broadcast", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getY()D"))
    private double owHearY(ServerPlayer player) {
        return OWRemotePilots.viewPosition(player).y;
    }

    @Redirect(method = "broadcast", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getZ()D"))
    private double owHearZ(ServerPlayer player) {
        return OWRemotePilots.viewPosition(player).z;
    }
}
