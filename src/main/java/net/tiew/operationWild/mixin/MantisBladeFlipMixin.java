package net.tiew.operationWild.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.client.MantisBladeFlip;
import net.tiew.operationWild.client.pose.OWWrenchPose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class MantisBladeFlipMixin {

    @Unique
    private boolean ow$bladeFlipped;

    @Inject(method = "renderItem", at = @At("HEAD"))
    private void ow$flipBlade(LivingEntity holder, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack,
                              MultiBufferSource buffer, int light, CallbackInfo ci) {
        ow$bladeFlipped = MantisBladeFlip.push(holder, stack, context, leftHand, poseStack)
                || OWWrenchPose.pushHeld(holder, stack, context, leftHand, poseStack);
    }

    @Inject(method = "renderItem", at = @At("RETURN"))
    private void ow$releaseBlade(LivingEntity holder, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack,
                                 MultiBufferSource buffer, int light, CallbackInfo ci) {
        if (ow$bladeFlipped) poseStack.popPose();
        ow$bladeFlipped = false;
    }
}
