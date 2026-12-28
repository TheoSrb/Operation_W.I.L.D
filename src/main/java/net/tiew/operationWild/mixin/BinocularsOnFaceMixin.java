package net.tiew.operationWild.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.item.custom.NightVisionBinocularsItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerItemInHandLayer.class)
public abstract class BinocularsOnFaceMixin {

    @Shadow
    @Final
    private ItemInHandRenderer itemInHandRenderer;

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void ow$wearBinoculars(LivingEntity living, ItemStack stack, ItemDisplayContext context, HumanoidArm arm, PoseStack poseStack,
                                   MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (living.getUseItem() != stack || !NightVisionBinocularsItem.isLooking(living)) return;
        if (!(((PlayerItemInHandLayer<?, ?>) (Object) this).getParentModel() instanceof HeadedModel headed)) return;
        ci.cancel();
        ModelPart head = headed.getHead();
        poseStack.pushPose();
        head.translateAndRotate(poseStack);
        CustomHeadLayer.translateToHead(poseStack, false);
        this.itemInHandRenderer.renderItem(living, stack, ItemDisplayContext.HEAD, false, poseStack, buffers, light);
        poseStack.popPose();
    }
}
