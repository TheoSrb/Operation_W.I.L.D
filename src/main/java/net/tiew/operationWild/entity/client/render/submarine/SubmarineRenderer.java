package net.tiew.operationWild.entity.client.render.submarine;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.client.model.SubmarineModel;
import net.tiew.operationWild.entity.misc.Submarine;
import org.jetbrains.annotations.Nullable;

public abstract class SubmarineRenderer<T extends Submarine, M extends HierarchicalModel<T> & SubmarineModel> extends MobRenderer<T, M> {

    protected SubmarineRenderer(EntityRendererProvider.Context context, M model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    protected abstract Vec3 getModelPivot();

    @Nullable
    protected ResourceLocation getGlowTexture(T submarine) {
        return null;
    }

    @Override
    public void render(T submarine, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        float ageInTicks = submarine.tickCount + partialTicks;
        float yaw = submarine.getViewYRot(partialTicks);
        float pitch = visiblePitch(submarine, partialTicks);

        poseStack.pushPose();
        moveToHull(submarine, partialTicks, poseStack);

        float speed = submarine.lastSpeed * 10.0f;
        this.model.setPropeller(submarine.getPropellerAngle(partialTicks));
        this.model.setupAnim(submarine, ageInTicks * 0.6662f, speed, ageInTicks, yaw, pitch);

        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(submarine)));
        this.model.renderToBuffer(poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);

        ResourceLocation glow = getGlowTexture(submarine);
        if (glow != null && SubmarineBeamRenderer.intensity(submarine, partialTicks) > 0.0f) {
            this.model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.eyes(glow)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, submarine.getLightColor(partialTicks));
        }

        for (var layer : this.layers) {
            layer.render(poseStack, buffers, packedLight, submarine, ageInTicks * 0.6662f, speed, partialTicks, ageInTicks, yaw, pitch);
        }

        poseStack.popPose();
        SubmarineBeamRenderer.render(submarine, partialTicks, poseStack, buffers);
    }

    private float visiblePitch(T submarine, float partialTicks) {
        return submarine.isOff() ? 0.0f : submarine.getRenderPitch(partialTicks);
    }

    protected void moveToHull(T submarine, float partialTicks, PoseStack poseStack) {
        float ageInTicks = submarine.tickCount + partialTicks;
        poseStack.translate(0.0D, submarine.getHullPivotHeight(), 0.0D);
        float assembly = submarine.getAssemblyScale(partialTicks);
        poseStack.scale(assembly, assembly, assembly);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - submarine.getViewYRot(partialTicks)));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(visiblePitch(submarine, partialTicks)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(submarine.getRenderRoll(partialTicks)));

        float wear = (5.0f - 4.0f * Mth.clamp(submarine.getHealth() / submarine.getMaxHealth(), 0.0f, 1.0f)) * 1.5f * submarine.getHullWobble();
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(ageInTicks * 0.1F) * 0.5F * wear));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(ageInTicks * 0.1F + 1.3F) * 0.5F * wear));

        Vec3 pivot = getModelPivot();
        poseStack.translate(-pivot.x, -pivot.y, -pivot.z);
    }

    @Override
    protected int getBlockLightLevel(T submarine, BlockPos pos) {
        int world = super.getBlockLightLevel(submarine, pos);
        if (SubmarineBeamRenderer.intensity(submarine, 1.0f) <= 0.0f) return world;
        return Math.max(world, submarine.getAmbientLightLevel());
    }
}
