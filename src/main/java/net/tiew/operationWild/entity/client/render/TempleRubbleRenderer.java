package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.misc.TempleRubbleEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class TempleRubbleRenderer extends EntityRenderer<TempleRubbleEntity> {

    private final BlockRenderDispatcher blocks;

    public TempleRubbleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blocks = context.getBlockRenderDispatcher();
        this.shadowRadius = 0.6F;
    }

    @Override
    public void render(TempleRubbleEntity rubble, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int id = rubble.getId();
        Vector3f axis = new Vector3f((id * 31 % 7) - 3.0F, (id * 17 % 5) - 2.0F, (id * 13 % 7) - 2.5F).normalize();
        float size = rubble.size();
        pose.pushPose();
        pose.mulPose(new Quaternionf().rotateAxis((float) Math.toRadians(id * 53 % 360 + rubble.spin(partialTick)), axis));
        pose.scale(size, size * 0.75F, size);
        pose.translate(-0.5, -0.5, -0.5);
        this.blocks.renderSingleBlock(stone(id), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(rubble, yaw, partialTick, pose, buffers, light);
    }

    private static BlockState stone(int id) {
        return switch (Math.floorMod(id, 5)) {
            case 0 -> Blocks.COBBLED_DEEPSLATE.defaultBlockState();
            case 1 -> Blocks.TUFF.defaultBlockState();
            case 2 -> OWBlocks.MOSSY_TEMPLE_BRICKS.get().defaultBlockState();
            default -> OWBlocks.CRACKED_TEMPLE_BRICKS.get().defaultBlockState();
        };
    }

    @Override
    public ResourceLocation getTextureLocation(TempleRubbleEntity rubble) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
