package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;
import net.tiew.operationWild.entity.client.model.VultureModel;

public class VultureTalonItemLayer extends RenderLayer<VultureEntity, VultureModel<VultureEntity>> {

    private static final float ITEM_SCALE = 0.62f;
    private static final float BLOCK_SCALE = 0.95f;
    private static final float ITEM_PITCH = 78f;
    private static final float BLOCK_DROP = 0.1f;
    private static final float BLOCK_LIFT = 0.1f;
    private static final float SWAY_DEGREES = 5f;

    private final ItemRenderer itemRenderer;

    public VultureTalonItemLayer(RenderLayerParent<VultureEntity, VultureModel<VultureEntity>> parent, ItemRenderer itemRenderer) {
        super(parent);
        this.itemRenderer = itemRenderer;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, VultureEntity vulture,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack held = vulture.getHeldItem();
        if (held.isEmpty() || vulture.isInvisible() || VultureModel.RENDER_AS_GROUNDED) return;

        BakedModel baked = this.itemRenderer.getModel(held, vulture.level(), null, vulture.getId());
        boolean block = baked.isGui3d();

        poseStack.pushPose();
        boolean grounded = !vulture.isAirborneFlight() && !vulture.isPerchFlying();
        if (grounded) VultureModel.translateToGroundBeforeTalons(poseStack);
        else this.getParentModel().translateToTalons(poseStack);
        if (!grounded) poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(ageInTicks * 0.3f) * SWAY_DEGREES));
        float scale = block ? BLOCK_SCALE : ITEM_SCALE;
        if (block) poseStack.translate(0f, grounded ? -BLOCK_LIFT : BLOCK_DROP, 0f);
        else poseStack.mulPose(Axis.XP.rotationDegrees(grounded ? 90f : ITEM_PITCH));
        poseStack.scale(scale, -scale, -scale);
        this.itemRenderer.render(held, block ? ItemDisplayContext.GROUND : ItemDisplayContext.FIXED, false, poseStack, bufferSource,
                packedLight, OverlayTexture.NO_OVERLAY, baked);
        poseStack.popPose();
    }
}
