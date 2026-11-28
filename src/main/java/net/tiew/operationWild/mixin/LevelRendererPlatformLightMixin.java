package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.platform.OWPlatformSpace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererPlatformLightMixin {

    @ModifyReturnValue(method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
            at = @At("RETURN"))
    private static int ow$platformLight(int original, @Local(argsOnly = true) BlockAndTintGetter level,
                                        @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) BlockPos pos) {
        if (!OWPlatformSpace.isVoidY(pos.getY()) || !(level instanceof Level real)) return original;
        Vec3 world = OWPlatformSpace.toWorld(real, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        if (world == null) return original;
        return LevelRenderer.getLightColor(level, state, BlockPos.containing(world));
    }
}
