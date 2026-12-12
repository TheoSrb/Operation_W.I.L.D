package net.tiew.operationWild.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.tiew.operationWild.entity.animals.aquatic.OarfishEntity;
import net.tiew.operationWild.entity.client.render.misc.OarfishCoilRenderer;

public final class OWOarfishCoilOverlay {

    private static final int COLOR_ALLOWED = 0x7FE9FF;
    private static final int COLOR_DENIED = 0xFF6B5E;
    private static final int TEXT_OFFSET_Y = 14;

    private OWOarfishCoilOverlay() {}

    public static void render(GuiGraphics graphics, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !(mc.player.getRootVehicle() instanceof OarfishEntity oarfish)) return;
        LivingEntity aimed = OarfishCoilRenderer.aimedAlly(mc);
        if (aimed == null) return;

        String reason = oarfish.coilBlockReason(aimed);
        Component text = reason == null
                ? Component.translatable("ow.attacks.oarfish.coil.aim", aimed.getDisplayName())
                : Component.translatable(reason);
        int color = reason == null ? COLOR_ALLOWED : COLOR_DENIED;
        float pulse = 0.75f + 0.25f * Mth.sin((mc.level.getGameTime() + mc.getTimer().getGameTimeDeltaPartialTick(true)) * 0.35f);
        int alpha = Mth.clamp((int) (255 * pulse), 40, 255);

        Font font = mc.font;
        int x = width / 2 - font.width(text) / 2;
        int y = height / 2 + TEXT_OFFSET_Y;
        graphics.drawString(font, text, x, y, (alpha << 24) | color, true);
    }
}
