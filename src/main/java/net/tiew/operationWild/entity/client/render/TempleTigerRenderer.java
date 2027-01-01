package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;
import net.tiew.operationWild.entity.client.model.TigerModel;

public class TempleTigerRenderer extends TigerRenderer {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/tiger/temple_tiger.png");
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/tiger/temple_tiger_glow.png");
    private static final int FULL_BRIGHT = 15728640;

    public TempleTigerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.addLayer(new Glow(this));
    }

    @Override
    public ResourceLocation getTextureLocation(TigerEntity tiger) {
        return TEXTURE;
    }

    private static final class Glow extends RenderLayer<TigerEntity, TigerModel<TigerEntity>> {

        private Glow(RenderLayerParent<TigerEntity, TigerModel<TigerEntity>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, TigerEntity tiger, float limbSwing, float limbSwingAmount,
                           float partialTick, float age, float headYaw, float headPitch) {
            if (tiger.isInvisible() || tiger.deathTime > 0) return;
            this.getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(GLOW)), FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }
}
