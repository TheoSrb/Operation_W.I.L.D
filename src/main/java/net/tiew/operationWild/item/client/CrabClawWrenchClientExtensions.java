package net.tiew.operationWild.item.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.tiew.operationWild.client.pose.OWWrenchPose;

public class CrabClawWrenchClientExtensions implements IClientItemExtensions {

    @Override
    public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
        return OWWrenchPose.placeFirstPerson(poseStack, player, arm, itemInHand, equipProcess, partialTick);
    }
}
