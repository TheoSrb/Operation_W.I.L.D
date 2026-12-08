package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.entity.animals.terrestrial.MoleEntity;
import net.tiew.operationWild.entity.client.model.MoleModel;

public class MoleLayer extends RenderLayer<MoleEntity, MoleModel<MoleEntity>> {

    private static final float ITEM_SCALE = 0.42f;

    public MoleLayer(RenderLayerParent<MoleEntity, MoleModel<MoleEntity>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, MoleEntity mole,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack find = mole.getHeldFind();
        if (find.isEmpty() || mole.isBurrowed() || MoleModel.RENDER_AS_GROUNDED) return;

        poseStack.pushPose();
        this.getParentModel().translateToNose(poseStack);
        poseStack.mulPose(Axis.XP.rotationDegrees(90f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(heldSway(ageInTicks)));
        poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
        Minecraft.getInstance().getItemRenderer().renderStatic(find, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                poseStack, buffer, mole.level(), mole.getId());
        poseStack.popPose();
    }

    private static float heldSway(float ageInTicks) {
        return (float) Math.sin(ageInTicks * 0.35f) * 8f;
    }
}
