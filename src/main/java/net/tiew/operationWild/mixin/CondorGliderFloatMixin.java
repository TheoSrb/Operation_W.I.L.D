package net.tiew.operationWild.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.tiew.operationWild.item.custom.CondorGliderItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class CondorGliderFloatMixin {

    @Unique
    private static final double OW$MIN_DESCENT = 0.05;

    @Shadow
    public ServerPlayer player;

    @Shadow
    private int aboveGroundTickCount;

    @Unique
    private double ow$lowestGlideY = Double.NaN;

    @Inject(method = "tick", at = @At("HEAD"))
    private void ow$allowDescendingGlide(CallbackInfo ci) {
        if (!CondorGliderItem.isOpen(CondorGliderItem.held(this.player)) || !CondorGliderItem.canGlide(this.player)) {
            this.ow$lowestGlideY = Double.NaN;
            return;
        }
        double y = this.player.getY();
        if (Double.isNaN(this.ow$lowestGlideY)) {
            this.ow$lowestGlideY = y;
        } else if (y <= this.ow$lowestGlideY - OW$MIN_DESCENT) {
            this.ow$lowestGlideY = y;
            this.aboveGroundTickCount = 0;
        }
    }
}
