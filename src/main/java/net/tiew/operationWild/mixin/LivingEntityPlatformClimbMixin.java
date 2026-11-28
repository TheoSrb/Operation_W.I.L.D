package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.tiew.operationWild.entity.platform.OWPlatformPhysics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityPlatformClimbMixin {

    @ModifyReturnValue(method = "onClimbable", at = @At("RETURN"))
    private boolean ow$climbPlatformSide(boolean original) {
        return original || OWPlatformPhysics.isClimbingPlatform((LivingEntity) (Object) this);
    }
}
