package net.tiew.operationWild.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.entity.client.render.kelp.KelpGlowGeometry;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineLightGeometry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class SubmarineLightLevelMixin {

    @Inject(method = "setBlocksDirty", at = @At("HEAD"))
    private void ow$submarineLightGeometry(BlockPos pos, BlockState oldState, BlockState newState, CallbackInfo ci) {
        SubmarineLightGeometry.INSTANCE.blockChanged(pos);
        KelpGlowGeometry.INSTANCE.blockChanged(pos, newState);
    }
}
