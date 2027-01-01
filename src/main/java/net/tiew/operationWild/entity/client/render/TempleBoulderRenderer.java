package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.misc.TempleBoulderEntity;
import net.tiew.operationWild.block.OWBlocks;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

public class TempleBoulderRenderer extends EntityRenderer<TempleBoulderEntity> {

    private static final int REACH = 3;
    private static final double LIMIT = 3.45;
    private static final List<BlockPos> SHELL = shell();

    private final BlockRenderDispatcher blocks;

    public TempleBoulderRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blocks = context.getBlockRenderDispatcher();
        this.shadowRadius = (float) TempleBoulderEntity.RADIUS;
    }

    private static boolean isSolid(int x, int y, int z) {
        return Math.sqrt(x * x + y * y + z * z) <= LIMIT;
    }

    private static List<BlockPos> shell() {
        List<BlockPos> result = new ArrayList<>();
        for (int x = -REACH; x <= REACH; x++) {
            for (int y = -REACH; y <= REACH; y++) {
                for (int z = -REACH; z <= REACH; z++) {
                    boolean buried = isSolid(x + 1, y, z) && isSolid(x - 1, y, z) && isSolid(x, y + 1, z) && isSolid(x, y - 1, z)
                            && isSolid(x, y, z + 1) && isSolid(x, y, z - 1);
                    if (isSolid(x, y, z) && !buried) result.add(new BlockPos(x, y, z));
                }
            }
        }
        return result;
    }

    @Override
    public void render(TempleBoulderEntity boulder, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        Vec3 heading = boulder.heading();
        pose.pushPose();
        pose.mulPose(new Quaternionf().rotateAxis((float) Math.toRadians(boulder.roll(partialTick)), (float) heading.z, 0.0F, (float) -heading.x));
        BlockState stone = OWBlocks.TEMPLE_BRICKS.get().defaultBlockState();
        BlockState moss = OWBlocks.MOSSY_TEMPLE_BRICKS.get().defaultBlockState();
        for (BlockPos block : SHELL) {
            pose.pushPose();
            pose.translate(block.getX() - 0.5, block.getY() - 0.5, block.getZ() - 0.5);
            boolean mossy = Math.floorMod(block.getX() * 7 + block.getY() * 13 + block.getZ() * 5, 6) == 0;
            this.blocks.renderSingleBlock(mossy ? moss : stone, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.popPose();
        super.render(boulder, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(TempleBoulderEntity boulder) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
