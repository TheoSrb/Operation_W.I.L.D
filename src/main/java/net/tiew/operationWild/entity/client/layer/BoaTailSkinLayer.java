package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.tiew.operationWild.entity.animals.terrestrial.BoaTailPart;
import net.tiew.operationWild.entity.client.skin.model.OWSkinRenderer;

public class BoaTailSkinLayer extends RenderLayer<BoaTailPart, EntityModel<BoaTailPart>> {

    private static final String SEGMENT_PREFIX = "body_";

    public BoaTailSkinLayer(RenderLayerParent<BoaTailPart, EntityModel<BoaTailPart>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, BoaTailPart segment,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(this.getParentModel() instanceof HierarchicalModel<?> model)) return;
        String bone = SEGMENT_PREFIX + Mth.clamp(segment.getBodyIndex(), 0, 6);
        ModelPart root = model.root();
        ModelPart all = root.getChild("ALL");
        poseStack.pushPose();
        root.translateAndRotate(poseStack);
        all.translateAndRotate(poseStack);
        OWSkinRenderer.renderSegment(segment.getParentForRender(), bone, SEGMENT_PREFIX, all.getChild(bone), poseStack, bufferSource,
                packedLight, LivingEntityRenderer.getOverlayCoords(segment, 0f), ageInTicks);
        poseStack.popPose();
    }
}
