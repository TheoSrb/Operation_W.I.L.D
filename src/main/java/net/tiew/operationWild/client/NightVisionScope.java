package net.tiew.operationWild.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.tiew.operationWild.OperationWild;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class NightVisionScope {

    private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "night_vision_scope");
    private static final ResourceLocation SCOPE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/misc/night_vision_scope.png");
    private static final ResourceLocation EYELIDS = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/misc/night_vision_eyelids.png");

    private static final int COLUMNS = 56;
    private static final int ROWS = 32;
    private static final int UPPER_LID = 18;
    private static final int LOWER_LID = ROWS - UPPER_LID;
    private static final int BLACK = 0xFF000000;

    private NightVisionScope() {}

    @SubscribeEvent
    public static void onRegisterLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, LAYER, NightVisionScope::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker delta) {
        if (!NightVisionClient.isActive()) return;
        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();
        float cell = Math.min(screenWidth / (float) COLUMNS, screenHeight / (float) ROWS);
        int width = Mth.floor(cell * COLUMNS);
        int height = Mth.floor(cell * ROWS);
        int left = (screenWidth - width) / 2;
        int top = (screenHeight - height) / 2;

        RenderSystem.enableBlend();
        float closed = NightVisionClient.eyelids(delta.getGameTimeDeltaPartialTick(false));
        int upper = Math.round(UPPER_LID * closed);
        int lower = Math.round(LOWER_LID * closed);
        int upperEdge = Math.round(cell * upper);
        int lowerEdge = Math.round(cell * lower);
        if (upper > 0) {
            graphics.blit(EYELIDS, left, top, width, upperEdge, 0, UPPER_LID - upper, COLUMNS, upper, COLUMNS, ROWS);
        }
        if (lower > 0) {
            graphics.blit(EYELIDS, left, top + height - lowerEdge, width, lowerEdge, 0, UPPER_LID, COLUMNS, lower, COLUMNS, ROWS);
        }
        graphics.blit(SCOPE, left, top, width, height, 0, 0, COLUMNS, ROWS, COLUMNS, ROWS);
        RenderSystem.disableBlend();

        graphics.fill(0, 0, screenWidth, top, BLACK);
        graphics.fill(0, top + height, screenWidth, screenHeight, BLACK);
        graphics.fill(0, top, left, top + height, BLACK);
        graphics.fill(left + width, top, screenWidth, top + height, BLACK);
    }
}
