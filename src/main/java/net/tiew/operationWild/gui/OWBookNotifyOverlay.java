package net.tiew.operationWild.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWKeysBinding;

public class OWBookNotifyOverlay {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/overlay/ow_book.png");

    private static final int SIZE = 40;
    private static final int LEFT = 235;
    private static final int DROP = 80;
    private static final int KEY_GAP = 15;
    private static final float SWAY = 3.0F;
    private static final float SWAY_MS = 2400.0F;
    private static final float ENTRY_MS = 700.0F;
    private static final long FORGET_MS = 500L;

    private static long shownSince;
    private static long lastFrame;

    public static void render(GuiGraphics guiGraphics, int screenWidth, int screenHeight) {
        long now = Util.getMillis();
        if (now - lastFrame > FORGET_MS) shownSince = now;
        lastFrame = now;

        float left = 1.0F - Mth.clamp((now - shownSince) / ENTRY_MS, 0.0F, 1.0F);
        float entry = 1.0F - left * left * left * left;
        float sway = Mth.sin((now - shownSince) / SWAY_MS * Mth.TWO_PI) * SWAY;
        int x = screenWidth / 2 - LEFT;
        float y = screenHeight / 2.0F + DROP - sway;

        Font font = Minecraft.getInstance().font;
        Component key = OWKeysBinding.OW_ENTITY_JOURNAL.getTranslatedKeyMessage();
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(Mth.lerp(entry, -SIZE, x), y, 0.0F);
        RenderSystem.enableBlend();
        guiGraphics.blit(TEXTURE, 0, 0, 0, 0, SIZE, SIZE, SIZE, SIZE);
        guiGraphics.drawString(font, key, (SIZE - font.width(key)) / 2, -KEY_GAP, 0xFFFFFF);
        guiGraphics.pose().popPose();
    }
}
