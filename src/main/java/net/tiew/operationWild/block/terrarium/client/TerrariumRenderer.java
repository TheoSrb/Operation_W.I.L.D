package net.tiew.operationWild.block.terrarium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.tiew.operationWild.block.terrarium.TerrariumBlock;
import net.tiew.operationWild.block.terrarium.TerrariumBlockEntity;
import net.tiew.operationWild.block.terrarium.TerrariumBox;
import net.tiew.operationWild.block.terrarium.TerrariumDecoration;
import net.tiew.operationWild.block.terrarium.TerrariumLayout;

import java.util.ArrayList;
import java.util.List;

public class TerrariumRenderer implements BlockEntityRenderer<TerrariumBlockEntity> {

    private static final float SIDE_INSET = 0.001f;
    private static final float LAYER_LIFT = 0.001f;

    public TerrariumRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TerrariumBlockEntity cell, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        Level level = cell.getLevel();
        if (level == null) return;
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));

        boolean soil = !cell.substrate().isEmpty() && cell.substrate().getItem() instanceof BlockItem;
        if (soil) {
            BlockState ground = ((BlockItem) cell.substrate().getItem()).getBlock().defaultBlockState();
            renderGround(cell, ground, poseStack, consumer, light);
        }

        for (TerrariumLayout.Placed placed : TerrariumLayout.place(cell)) {
            TerrariumDecoration decoration = placed.decoration();
            poseStack.pushPose();
            poseStack.translate(decoration.x(), placed.y(), decoration.z());
            poseStack.mulPose(Axis.YP.rotationDegrees(-decoration.yaw()));
            poseStack.scale(placed.size(), placed.size(), placed.size());
            renderDecoration(cell, decoration.stack(), poseStack, buffers, light);
            poseStack.popPose();
        }
    }

    private void renderDecoration(TerrariumBlockEntity cell, ItemStack stack, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (stack.getItem() instanceof BlockItem item) {
            Block block = item.getBlock();
            BlockState state = block.defaultBlockState();
            if (block instanceof AbstractSkullBlock) {
                poseStack.translate(0, TerrariumLayout.SKULL_SCALE * 0.5, 0);
                poseStack.mulPose(Axis.YP.rotationDegrees(180));
                renderItem(cell, stack, TerrariumLayout.SKULL_SCALE, poseStack, buffers, light);
                return;
            }
            boolean plant = TerrariumLayout.isPlant(block);
            if (state.getRenderShape() == RenderShape.MODEL) {
                float scale = plant ? TerrariumLayout.PLANT_SCALE : TerrariumLayout.BLOCK_SCALE;
                poseStack.scale(scale, scale, scale);
                poseStack.translate(-0.5, 0, -0.5);
                VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
                renderBlock(cell, state, poseStack, consumer, light);
                if (block instanceof DoublePlantBlock) {
                    poseStack.translate(0, 1, 0);
                    renderBlock(cell, state.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), poseStack, consumer, light);
                }
                return;
            }
            poseStack.translate(0, TerrariumLayout.BLOCK_SCALE * 0.5, 0);
            renderItem(cell, stack, TerrariumLayout.BLOCK_SCALE, poseStack, buffers, light);
            return;
        }

        if (stack.isDamageableItem()) {
            poseStack.translate(0, TerrariumLayout.ITEM_SCALE * 0.62, 0);
            poseStack.mulPose(Axis.ZP.rotationDegrees(-135));
        } else {
            poseStack.translate(0, TerrariumLayout.ITEM_SCALE * 0.4, 0);
        }
        renderItem(cell, stack, TerrariumLayout.ITEM_SCALE, poseStack, buffers, light);
    }

    private void renderItem(TerrariumBlockEntity cell, ItemStack stack, float scale, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, light,
                OverlayTexture.NO_OVERLAY, poseStack, buffers, cell.getLevel(), (int) cell.getBlockPos().asLong());
    }

    private void renderBlock(TerrariumBlockEntity cell, BlockState state, PoseStack poseStack, VertexConsumer consumer, int light) {
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        PoseStack.Pose pose = poseStack.last();
        RandomSource random = RandomSource.create();
        for (BakedQuad quad : quads(model, state, random)) {
            float red = 1f, green = 1f, blue = 1f;
            if (quad.isTinted()) {
                int color = tint(cell, state, quad);
                red = (color >> 16 & 255) / 255f;
                green = (color >> 8 & 255) / 255f;
                blue = (color & 255) / 255f;
            }
            consumer.putBulkData(pose, quad, red, green, blue, 1f, light, OverlayTexture.NO_OVERLAY);
        }
    }

    private static List<BakedQuad> quads(BakedModel model, BlockState state, RandomSource random) {
        List<BakedQuad> all = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            random.setSeed(42L);
            all.addAll(model.getQuads(state, direction, random, ModelData.EMPTY, null));
        }
        random.setSeed(42L);
        all.addAll(model.getQuads(state, null, random, ModelData.EMPTY, null));
        return all;
    }

    private static int tint(TerrariumBlockEntity cell, BlockState state, BakedQuad quad) {
        return Minecraft.getInstance().getBlockColors().getColor(state, cell.getLevel(), cell.getBlockPos(), quad.getTintIndex());
    }

    private void renderGround(TerrariumBlockEntity cell, BlockState ground, PoseStack poseStack, VertexConsumer consumer, int light) {
        BlockState own = cell.getBlockState();
        float glass = (float) TerrariumBox.GLASS;
        float x0 = own.getValue(TerrariumBlock.property(Direction.WEST)) ? 0f : glass - SIDE_INSET;
        float x1 = own.getValue(TerrariumBlock.property(Direction.EAST)) ? 1f : 1f - glass + SIDE_INSET;
        float z0 = own.getValue(TerrariumBlock.property(Direction.NORTH)) ? 0f : glass - SIDE_INSET;
        float z1 = own.getValue(TerrariumBlock.property(Direction.SOUTH)) ? 1f : 1f - glass + SIDE_INSET;
        float y0 = (float) TerrariumBox.BASE;
        float y1 = (float) TerrariumBox.SUBSTRATE_TOP;
        float depth = y1 - y0;

        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(ground);
        RandomSource random = RandomSource.create();
        PoseStack.Pose pose = poseStack.last();

        for (Direction face : Direction.values()) {
            if (face == Direction.DOWN) continue;
            if (face != Direction.UP && own.getValue(TerrariumBlock.property(face))) continue;
            random.setSeed(42L);
            List<BakedQuad> layers = model.getQuads(ground, face, random, ModelData.EMPTY, null);
            float lift = 0f;
            for (BakedQuad quad : layers) {
                TextureAtlasSprite sprite = quad.getSprite();
                int color = quad.isTinted() ? 0xFF000000 | tint(cell, ground, quad) : -1;
                switch (face) {
                    case UP -> {
                        float y = y1 + lift;
                        vertex(pose, consumer, x0, y, z0, sprite.getU(x0), sprite.getV(z0), color, light, face);
                        vertex(pose, consumer, x0, y, z1, sprite.getU(x0), sprite.getV(z1), color, light, face);
                        vertex(pose, consumer, x1, y, z1, sprite.getU(x1), sprite.getV(z1), color, light, face);
                        vertex(pose, consumer, x1, y, z0, sprite.getU(x1), sprite.getV(z0), color, light, face);
                    }
                    case NORTH -> side(pose, consumer, sprite, x1, z0 - lift, x0, z0 - lift, y0, y1, depth, color, light, face);
                    case SOUTH -> side(pose, consumer, sprite, x0, z1 + lift, x1, z1 + lift, y0, y1, depth, color, light, face);
                    case WEST -> side(pose, consumer, sprite, x0 - lift, z0, x0 - lift, z1, y0, y1, depth, color, light, face);
                    default -> side(pose, consumer, sprite, x1 + lift, z1, x1 + lift, z0, y0, y1, depth, color, light, face);
                }
                lift += LAYER_LIFT;
            }
        }
    }

    private static void side(PoseStack.Pose pose, VertexConsumer consumer, TextureAtlasSprite sprite, float ax, float az, float bx, float bz,
                             float y0, float y1, float depth, int color, int light, Direction face) {
        vertex(pose, consumer, ax, y1, az, sprite.getU(0f), sprite.getV(0f), color, light, face);
        vertex(pose, consumer, ax, y0, az, sprite.getU(0f), sprite.getV(depth), color, light, face);
        vertex(pose, consumer, bx, y0, bz, sprite.getU(1f), sprite.getV(depth), color, light, face);
        vertex(pose, consumer, bx, y1, bz, sprite.getU(1f), sprite.getV(0f), color, light, face);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, float u, float v, int color, int light, Direction normal) {
        consumer.addVertex(pose, x, y, z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, normal.getStepX(), normal.getStepY(), normal.getStepZ());
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TerrariumBlockEntity cell) {
        return new net.minecraft.world.phys.AABB(cell.getBlockPos()).expandTowards(0, TerrariumBox.MAX_HEIGHT, 0);
    }
}
