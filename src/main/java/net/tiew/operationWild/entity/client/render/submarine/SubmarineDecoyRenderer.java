package net.tiew.operationWild.entity.client.render.submarine;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.tiew.operationWild.entity.misc.SubmarineDecoyEntity;

public class SubmarineDecoyRenderer extends EntityRenderer<SubmarineDecoyEntity> {

    private static final float SCALE = 0.42f;

    public SubmarineDecoyRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(SubmarineDecoyEntity decoy, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        float age = decoy.tickCount + partialTick;
        float scale = SCALE * (1.0f + 0.08f * Mth.sin(age * 0.3f));
        poseStack.pushPose();
        poseStack.translate(0.0, decoy.getBbHeight() * 0.5, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 4.0f));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(age * 0.1f) * 14.0f));
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(Blocks.SEA_LANTERN.defaultBlockState(), poseStack, buffers,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(decoy, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureLocation(SubmarineDecoyEntity decoy) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
