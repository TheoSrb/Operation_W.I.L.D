package net.tiew.operationWild.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.client.platform.OWPlatformAnchorRender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraPlatformAnchorMixin {

    @Shadow
    protected abstract void setPosition(Vec3 pos);

    @Shadow
    public abstract Vec3 getPosition();

    @Inject(method = "setup", at = @At("TAIL"))
    private void ow$anchorToPlatform(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick,
                                     CallbackInfo ci) {
        Vec3 offset = OWPlatformAnchorRender.offset(entity, partialTick, entity.xo, entity.yo, entity.zo);
        if (offset != Vec3.ZERO) this.setPosition(this.getPosition().add(offset));
    }
}
