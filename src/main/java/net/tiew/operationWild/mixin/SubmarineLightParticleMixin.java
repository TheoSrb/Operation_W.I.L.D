package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineLightRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Particle.class)
public abstract class SubmarineLightParticleMixin {

    @Shadow
    protected double x;
    @Shadow
    protected double y;
    @Shadow
    protected double z;

    @ModifyReturnValue(method = "getLightColor", at = @At("RETURN"))
    private int ow$submarineLight(int original) {
        return SubmarineLightRenderer.brighten(original, new Vec3(x, y, z), false);
    }
}
