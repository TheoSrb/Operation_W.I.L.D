package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.tiew.operationWild.entity.misc.FallingRockEntity;

public class FallingRockRenderer extends EntityRenderer<FallingRockEntity> {
    private static final int PARTS = 6;
    private static final float CORE = 0.72F;
    private static final float SPIN = 3.2F;
    private static final float TREMBLE = 0.04F;

    private final BlockRenderDispatcher blocks;

    public FallingRockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(FallingRockEntity rock, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        RandomSource shape = RandomSource.create(rock.getId() * 7919L);
        float size = rock.getSize();
        float age = rock.tickCount + partialTick - rock.getDelay();
        if (age < 0.0F) return;
        pose.pushPose();
        pose.translate(0.0F, size * 0.5F, 0.0F);
        if (!rock.isLoose()) {
            float out = Mth.clamp(age / FallingRockEntity.WARNING_TICKS, 0.0F, 1.0F);
            pose.translate(Mth.sin(age * 2.7F) * TREMBLE, size * 0.7F * (1.0F - out * out), Mth.cos(age * 3.1F) * TREMBLE);
        }
        pose.mulPose(Axis.YP.rotationDegrees(shape.nextFloat() * 360.0F));
        float turn = rock.isLoose() ? (float) (-rock.getDeltaMovement().y) * SPIN * age : 0.0F;
        pose.mulPose(Axis.XP.rotationDegrees(turn));
        pose.scale(size, size, size);
        for (int part = 0; part < PARTS; part++) {
            float scale = part == 0 ? CORE : 0.3F + shape.nextFloat() * 0.25F;
            pose.pushPose();
            if (part > 0) {
                float around = Mth.TWO_PI * part / (PARTS - 1) + shape.nextFloat();
                pose.translate(Mth.cos(around) * 0.32F, (shape.nextFloat() - 0.5F) * 0.6F, Mth.sin(around) * 0.32F);
            }
            pose.mulPose(Axis.YP.rotationDegrees(shape.nextFloat() * 90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees((shape.nextFloat() - 0.5F) * 50.0F));
            pose.scale(scale, scale, scale);
            pose.translate(-0.5F, -0.5F, -0.5F);
            this.blocks.renderSingleBlock(rock.rock(part), pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.popPose();
        super.render(rock, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(FallingRockEntity rock) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
