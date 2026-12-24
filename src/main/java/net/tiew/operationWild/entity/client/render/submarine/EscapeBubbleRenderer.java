package net.tiew.operationWild.entity.client.render.submarine;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.EscapeBubbleEntity;

public class EscapeBubbleRenderer extends EntityRenderer<EscapeBubbleEntity> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/escape_bubble.png");
    private static final float RADIUS = 1.35f;
    private static final float FORWARD = 0.7f;

    public EscapeBubbleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(EscapeBubbleEntity bubble, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.getCameraType().isFirstPerson() && mc.player != null && mc.player.getVehicle() == bubble) return;
        float wobble = 0.05f * Mth.sin((bubble.tickCount + partialTick) * 0.35f);
        poseStack.pushPose();
        poseStack.translate(0.0, bubble.getBbHeight() * 0.5, 0.0);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.scale(RADIUS * (1.0f + wobble), RADIUS * (1.0f - wobble), 1.0f);
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
        vertex(buffer, pose, -1, -1, 0, 1, light);
        vertex(buffer, pose, 1, -1, 1, 1, light);
        vertex(buffer, pose, 1, 1, 1, 0, light);
        vertex(buffer, pose, -1, 1, 0, 0, light);
        poseStack.popPose();
        super.render(bubble, yaw, partialTick, poseStack, buffers, light);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v, int light) {
        buffer.addVertex(pose, x, y, FORWARD).setColor(255, 255, 255, 255).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
    }

    @Override
    public ResourceLocation getTextureLocation(EscapeBubbleEntity bubble) {
        return TEXTURE;
    }
}
