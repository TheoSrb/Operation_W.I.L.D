package net.tiew.operationWild.entity.client.render.submarine;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.tiew.operationWild.entity.misc.SeaCrawlerEntity;
import net.tiew.operationWild.screen.shipyard.ShipyardRecipe;

import java.util.List;

public class WreckRepairPanel {

    private static final double VISIBLE_DISTANCE = 14.0;
    private static final double HEIGHT = 2.0;
    private static final float SCALE = 0.035F;
    private static final float COLUMN = 34.0F;
    private static final float ICON = 16.0F;
    private static final int ENOUGH = 0xFF6BE36B;
    private static final int MISSING = 0xFFFFFFFF;
    private static final int TITLE = 0xFFF2C53B;
    private static final int FAINT = 0x40FFFFFF;
    private static final int BACKGROUND = 0x70000000;

    private final ItemRenderer items;
    private final Font font;

    public WreckRepairPanel(ItemRenderer items, Font font) {
        this.items = items;
        this.font = font;
    }

    public void render(SeaCrawlerEntity wreck, PoseStack poseStack, MultiBufferSource buffers, EntityRenderDispatcher dispatcher) {
        if (dispatcher.camera == null || dispatcher.distanceToSqr(wreck) > VISIBLE_DISTANCE * VISIBLE_DISTANCE) return;
        List<ShipyardRecipe.Cost> costs = ShipyardRecipe.wreckCosts();
        poseStack.pushPose();
        poseStack.translate(0.0, wreck.getBbHeight() + HEIGHT, 0.0);
        poseStack.mulPose(dispatcher.cameraOrientation());
        poseStack.scale(SCALE, -SCALE, SCALE);
        Component title = Component.translatable("entity.ow.seacrawler.wreck").append(" " + (int) (wreck.getRepairProgress() * 100.0F) + "%");
        write(title, 0.0F, -20.0F, TITLE, poseStack, buffers);
        for (int cost = 0; cost < costs.size(); cost++) {
            float x = (cost - (costs.size() - 1) / 2.0F) * COLUMN;
            int delivered = wreck.getDelivered(cost);
            int needed = costs.get(cost).count();
            poseStack.pushPose();
            poseStack.translate(x, 0.0F, 0.0F);
            poseStack.scale(ICON, -ICON, 0.01F);
            items.renderStatic(new ItemStack(costs.get(cost).item()), ItemDisplayContext.GUI, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, poseStack, buffers, wreck.level(), wreck.getId());
            poseStack.popPose();
            write(Component.literal(delivered + "/" + needed), x, 11.0F, delivered >= needed ? ENOUGH : MISSING, poseStack, buffers);
        }
        poseStack.popPose();
    }

    private void write(Component text, float x, float y, int color, PoseStack poseStack, MultiBufferSource buffers) {
        float left = x - font.width(text) / 2.0F;
        font.drawInBatch(text, left, y, color & FAINT, false, poseStack.last().pose(), buffers, Font.DisplayMode.SEE_THROUGH, BACKGROUND, LightTexture.FULL_BRIGHT);
        font.drawInBatch(text, left, y, color, false, poseStack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
    }
}
