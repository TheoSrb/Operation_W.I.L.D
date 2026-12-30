package net.tiew.operationWild.entity.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;

public class OWInjuryLayer<T extends OWEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

    private static final int STAGES = 3;

    private final ResourceLocation[] textures = new ResourceLocation[STAGES];

    public OWInjuryLayer(RenderLayerParent<T, M> parent, String animal) {
        super(parent);
        for (int stage = 0; stage < STAGES; stage++) {
            textures[stage] = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID,
                    "textures/entity/" + animal + "/" + animal + "_bloody_stage_" + stage + ".png");
        }
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        int stage = stage(entity);
        if (stage < 0) return;
        this.getParentModel().renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutout(textures[stage])),
                packedLight, OverlayTexture.NO_OVERLAY, -1);
    }

    private static int stage(OWEntity entity) {
        float tier = entity.getMaxHealth() / 4f;
        float health = entity.getHealth();
        if (health < tier) return 2;
        if (health < tier * 2f) return 1;
        return health < tier * 3f ? 0 : -1;
    }
}
