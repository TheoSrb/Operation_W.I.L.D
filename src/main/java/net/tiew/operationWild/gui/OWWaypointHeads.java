package net.tiew.operationWild.gui;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.tiew.operationWild.OperationWild;

import java.io.InputStream;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class OWWaypointHeads {

    private static final float GRAY_BRIGHTNESS = 0.75f;

    private static ResourceLocation grayHud;
    private static DynamicTexture grayTexture;
    private static boolean grayFailed;

    private OWWaypointHeads() {
    }

    public static OWEntityHud.EntityIconData iconFor(String entityTypeId) {
        if (entityTypeId == null || entityTypeId.isEmpty()) return null;
        ResourceLocation id = ResourceLocation.tryParse(entityTypeId);
        if (id == null) return null;
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id)
                .map(OWEntityHud::getEntityIconData)
                .orElse(null);
    }

    public static String typeId(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> invalidate());
    }

    public static void invalidate() {
        if (grayTexture != null) {
            Minecraft.getInstance().getTextureManager().release(grayHud);
            grayTexture = null;
            grayHud = null;
        }
        grayFailed = false;
    }

    private static ResourceLocation grayHud() {
        if (grayHud != null || grayFailed) return grayHud;
        Minecraft mc = Minecraft.getInstance();
        try (InputStream in = mc.getResourceManager().open(OWEntityHud.HEADS)) {
            NativeImage img = NativeImage.read(in);
            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    int abgr = img.getPixelRGBA(x, y);
                    int a = (abgr >>> 24) & 0xFF;
                    if (a == 0) continue;
                    int r = abgr & 0xFF;
                    int g = (abgr >>> 8) & 0xFF;
                    int b = (abgr >>> 16) & 0xFF;
                    int l = Math.round((0.2126f * r + 0.7152f * g + 0.0722f * b) * GRAY_BRIGHTNESS);
                    l = Math.min(255, Math.max(0, l));
                    img.setPixelRGBA(x, y, (a << 24) | (l << 16) | (l << 8) | l);
                }
            }
            grayTexture = new DynamicTexture(img);
            grayHud = mc.getTextureManager().register("ow_waypoint_gray_heads", grayTexture);
        } catch (Exception e) {
            grayFailed = true;
        }
        return grayHud;
    }

    public static void draw(GuiGraphics gui, OWEntityHud.EntityIconData icon, float x, float y,
                            float scale, float colorAmount, float alpha) {
        if (alpha <= 0.004f || scale <= 0.001f) return;
        ResourceLocation gray = grayHud();

        var pose = gui.pose();
        pose.pushPose();
        pose.translate(x, y, 300);
        pose.scale(scale, scale, 1f);
        pose.translate(-icon.width / 2f, -icon.height / 2f, 0);

        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);

        float colorAlpha = alpha * colorAmount;
        if (gray != null && colorAlpha < alpha - 0.004f) {
            RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
            gui.blit(gray, 0, 0, icon.textureX, icon.textureY, icon.width, icon.height);
        } else if (gray == null) {
            colorAlpha = alpha;
        }
        if (colorAlpha > 0.004f) {
            RenderSystem.setShaderColor(1f, 1f, 1f, colorAlpha);
            gui.blit(OWEntityHud.HEADS, 0, 0, icon.textureX, icon.textureY, icon.width, icon.height);
        }

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.defaultBlendFunc();
        pose.popPose();
    }
}
