package net.tiew.operationWild.client.cinematic;

import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.cinematic.OWCinematicFilter;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;

final class OWCinematicPostEffect implements AutoCloseable {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation CHAIN = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "shaders/post/cinematic.json");
    private static final float NEAR_PLANE = 0.05f;

    private final PostChain chain;
    private int width;
    private int height;

    private OWCinematicPostEffect(PostChain chain) {
        this.chain = chain;
    }

    static @Nullable OWCinematicPostEffect create() {
        Minecraft mc = Minecraft.getInstance();
        try {
            return new OWCinematicPostEffect(new PostChain(mc.getTextureManager(), mc.getResourceManager(), mc.getMainRenderTarget(), CHAIN));
        } catch (IOException | JsonSyntaxException exception) {
            LOGGER.warn("Cinematic filters are unavailable", exception);
            return null;
        }
    }

    void render(OWCinematicFilter.Look wanted, float weight, float blur, float focus, float time) {
        OWCinematicFilter.Look look = OWCinematicFilter.NONE.look().lerp(wanted, weight);
        if (look.isNeutral() && blur <= 0.001f) return;
        Minecraft mc = Minecraft.getInstance();
        if (width != mc.getWindow().getWidth() || height != mc.getWindow().getHeight()) {
            width = mc.getWindow().getWidth();
            height = mc.getWindow().getHeight();
            chain.resize(width, height);
        }

        chain.setUniform("BlurStrength", blur);
        chain.setUniform("FocusDistance", Math.max(0.3f, focus));
        chain.setUniform("NearPlane", NEAR_PLANE);
        chain.setUniform("FarPlane", mc.gameRenderer.getDepthFar());
        chain.setUniform("Saturation", look.saturation());
        chain.setUniform("Sepia", look.sepia());
        chain.setUniform("Contrast", look.contrast());
        chain.setUniform("Brightness", look.brightness());
        chain.setUniform("Warmth", look.warmth());
        chain.setUniform("Vignette", look.vignette());
        chain.setUniform("Grain", look.grain());
        chain.setUniform("Aberration", look.aberration());
        chain.setUniform("Glow", look.glow());
        chain.setUniform("Clock", time % 64f);

        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.resetTextureMatrix();
        chain.process(mc.getTimer().getGameTimeDeltaTicks());
        mc.getMainRenderTarget().bindWrite(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
    }

    @Override
    public void close() {
        chain.close();
    }
}
