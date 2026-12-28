package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.tiew.operationWild.OperationWild;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
final class LassoLoopSprite {

    static final int SIZE = 16;
    static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/primitive_lasso_loop.png");

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int CORNER = 4;
    private static final int MIDDLE = SIZE - CORNER * 2;

    private static boolean[][] filled;

    private LassoLoopSprite() {}

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> filled = null);
    }

    static int source(int pixel, int pixels) {
        if (pixel < CORNER) return pixel;
        if (pixel >= pixels - CORNER) return SIZE - (pixels - pixel);
        return CORNER + (pixel - CORNER) % MIDDLE;
    }

    static boolean isFilled(int x, int y, int pixels) {
        if (x < 0 || y < 0 || x >= pixels || y >= pixels) return false;
        if (filled == null) filled = read(Minecraft.getInstance().getResourceManager());
        return filled[source(x, pixels)][source(y, pixels)];
    }

    private static boolean[][] read(ResourceManager manager) {
        boolean[][] mask = new boolean[SIZE][SIZE];
        try (InputStream stream = manager.open(TEXTURE); NativeImage image = NativeImage.read(stream)) {
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    mask[x][y] = (image.getPixelRGBA(x * image.getWidth() / SIZE, y * image.getHeight() / SIZE) >>> 24) > 25;
                }
            }
        } catch (IOException exception) {
            LOGGER.warn("Lasso loop texture is unreadable", exception);
        }
        return mask;
    }
}
