package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.misc.PrimitiveBoomerangEntity;

public class PrimitiveBoomerangRenderer extends EntityRenderer<PrimitiveBoomerangEntity> {

    private static final float SCALE = 0.95f;
    private static final float BANK_DEGREES = 14f;

    private final ItemRenderer itemRenderer;

    public PrimitiveBoomerangRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.15f;
    }

    @Override
    public void render(PrimitiveBoomerangEntity boomerang, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        Vec3 motion = boomerang.getDeltaMovement();
        float heading = motion.horizontalDistanceSqr() > 1.0E-4 ? (float) (Mth.atan2(motion.x, motion.z) * Mth.RAD_TO_DEG) : 0f;

        pose.pushPose();
        pose.translate(0.0, boomerang.getBbHeight() * 0.5, 0.0);
        pose.mulPose(Axis.YP.rotationDegrees(heading));
        pose.mulPose(Axis.ZP.rotationDegrees(BANK_DEGREES));
        pose.mulPose(Axis.XP.rotationDegrees(90f));
        pose.mulPose(Axis.ZP.rotationDegrees(-boomerang.getSpin(partialTick)));
        pose.scale(SCALE, SCALE, SCALE);
        this.itemRenderer.renderStatic(boomerang.getItem(), ItemDisplayContext.FIXED, light,
                OverlayTexture.NO_OVERLAY, pose, buffers, boomerang.level(), boomerang.getId());
        pose.popPose();

        super.render(boomerang, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(PrimitiveBoomerangEntity boomerang) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
