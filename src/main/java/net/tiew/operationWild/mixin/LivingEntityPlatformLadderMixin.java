package net.tiew.operationWild.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.tiew.operationWild.entity.platform.OWPlatformPhysics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class LivingEntityPlatformLadderMixin {

    @Shadow
    private Optional<BlockPos> lastClimbablePos;

    @Inject(method = "onClimbable", at = @At("RETURN"), cancellable = true)
    private void ow$climbPlatformBlocks(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) return;
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.isSpectator()) return;
        Optional<BlockPos> ladder = OWPlatformPhysics.platformLadder(self);
        if (ladder.isEmpty()) return;
        this.lastClimbablePos = ladder;
        cir.setReturnValue(true);
    }
}
