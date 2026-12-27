package net.tiew.operationWild.item.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.tiew.operationWild.client.ChainsawClient;

public class ChainsawClientExtensions implements IClientItemExtensions {

    @Override
    public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
        if (arm != player.getMainArm()) return false;
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(side * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);

        float power = ChainsawClient.power(player, partialTick);
        if (power <= 0.0F) return true;
        float push = power * power * (3.0F - 2.0F * power);
        float time = player.tickCount + partialTick;
        float shake = 0.008F * power;
        poseStack.translate(side * (-0.3F * push + Mth.sin(time * 5.1F) * shake), 0.12F * push + Mth.sin(time * 6.7F) * shake, -0.1F * push + Mth.sin(time * 1.1F) * 0.03F * push);
        poseStack.mulPose(Axis.YP.rotationDegrees(side * 30.0F * push));
        poseStack.mulPose(Axis.XP.rotationDegrees(-66.0F * push));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * 35.0F * push));
        return true;
    }
}
