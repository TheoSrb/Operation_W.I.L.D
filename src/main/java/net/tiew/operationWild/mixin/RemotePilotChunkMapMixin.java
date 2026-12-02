package net.tiew.operationWild.mixin;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.tiew.operationWild.entity.OWRemotePilots;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChunkMap.class)
public abstract class RemotePilotChunkMapMixin {

    @Shadow abstract int getPlayerViewDistance(ServerPlayer player);

    @Redirect(method = "updateChunkTracking", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;chunkPosition()Lnet/minecraft/world/level/ChunkPos;"))
    private ChunkPos owTrackAroundVulture(ServerPlayer player) {
        return OWRemotePilots.viewCenter(player, this.getPlayerViewDistance(player));
    }
}
