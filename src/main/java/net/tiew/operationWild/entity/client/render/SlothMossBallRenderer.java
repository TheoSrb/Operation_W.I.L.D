package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.tiew.operationWild.entity.misc.SlothMossBallEntity;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class SlothMossBallRenderer extends EntityRenderer<SlothMossBallEntity> {

    private static final float BALL_SCALE = 0.36f;

    public SlothMossBallRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15f;
    }

    @Override
    public void render(SlothMossBallEntity ball, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(0.0, ball.getBbHeight() * 0.5, 0.0);
        float wobble = ball.wobble(partialTick);
        poseStack.scale(BALL_SCALE * wobble, BALL_SCALE * (2f - wobble), BALL_SCALE * wobble);
        float spin = ball.spin(partialTick);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        poseStack.mulPose(Axis.XP.rotationDegrees(spin * 0.7f));
        poseStack.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(OWSkinFx.block(ball, Blocks.MOSS_BLOCK.defaultBlockState()), poseStack, buffers,
                light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(ball, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureLocation(SlothMossBallEntity ball) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
