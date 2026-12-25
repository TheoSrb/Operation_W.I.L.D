package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.client.skin.model.OWSkinRenderer;

public class OWSkinModelLayer<T extends OWEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

    public OWSkinModelLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(this.getParentModel() instanceof HierarchicalModel<?> model)) return;
        OWSkinRenderer.renderBody(entity, model.root(), poseStack, bufferSource, packedLight, limbSwingAmount, ageInTicks);
    }
}
