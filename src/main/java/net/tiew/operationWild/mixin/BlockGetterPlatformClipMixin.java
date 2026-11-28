package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.tiew.operationWild.entity.platform.OWPlatformSpace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockGetter.class)
public interface BlockGetterPlatformClipMixin {

    @ModifyReturnValue(method = "clip", at = @At("RETURN"))
    private BlockHitResult ow$clipPlatforms(BlockHitResult original, @Local(argsOnly = true) ClipContext context) {
        return OWPlatformSpace.clip((BlockGetter) this, context, original);
    }
}
