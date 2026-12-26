package net.tiew.operationWild.entity.client.render.kelp;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.render.OWShaderCompat;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineLightRenderer;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineLightShaders;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class KelpGlowRenderer {

    private static final float RED = 1.0f;
    private static final float GREEN = 0.1f;
    private static final float BLUE = 0.06f;
    private static final float STRENGTH = 2.3f;

    private static ShaderInstance shader;
    private static float fogStart;
    private static float fogEnd;

    private KelpGlowRenderer() {
    }

    public static boolean isActive() {
        return KelpGlowGeometry.INSTANCE.hasSources();
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRenderStage(RenderLevelStageEvent event) {
        RenderLevelStageEvent.Stage stage = event.getStage();
        if (stage == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            fogStart = RenderSystem.getShaderFogStart();
            fogEnd = RenderSystem.getShaderFogEnd();
            if (!OWShaderCompat.isShaderPackInUse()) render(event);
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_LEVEL && OWShaderCompat.isShaderPackInUse()) {
            render(event);
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ClientLevel level) KelpGlowGeometry.INSTANCE.chunkLoaded(level, event.getChunk());
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ClientLevel level) KelpGlowGeometry.INSTANCE.chunkUnloaded(level, event.getChunk().getPos());
    }

    private static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || shader == null) return;
        Vec3 camera = event.getCamera().getPosition();
        List<KelpGlowGeometry.Section> sections = KelpGlowGeometry.INSTANCE.collect(mc.level, camera);
        if (sections.isEmpty()) return;

        int opaqueDepth = SubmarineLightRenderer.opaqueDepthTexture();
        boolean manualDepth = opaqueDepth >= 0;
        TextureAtlas atlas = mc.getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
        try {
            mc.getMainRenderTarget().bindWrite(true);
            shader.safeGetUniform("GlowColor").set(RED * STRENGTH, GREEN * STRENGTH, BLUE * STRENGTH);
            shader.safeGetUniform("FogRange").set(fogStart, fogEnd);
            shader.safeGetUniform("ManualDepth").set(manualDepth ? 1.0f : 0.0f);
            shader.setSampler("DepthMap", manualDepth ? opaqueDepth : mc.getMainRenderTarget().getDepthTextureId());
            atlas.setBlurMipmap(false, mc.options.mipmapLevels().get() > 0);
            mc.gameRenderer.lightTexture().turnOnLightLayer();
            RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE,
                    GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
            RenderSystem.depthMask(false);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(manualDepth ? GL11.GL_ALWAYS : GL11.GL_LEQUAL);
            RenderSystem.enableCull();
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-1.0f, -8.0f);

            shader.setDefaultUniforms(VertexFormat.Mode.QUADS, event.getModelViewMatrix(), event.getProjectionMatrix(), mc.getWindow());
            shader.apply();
            for (KelpGlowGeometry.Section section : sections) {
                int x = section.pos.minBlockX(), y = section.pos.minBlockY(), z = section.pos.minBlockZ();
                if (!event.getFrustum().isVisible(new AABB(x - 1, y, z - 1, x + 17, y + 16, z + 17))) continue;
                if (shader.CHUNK_OFFSET != null) {
                    shader.CHUNK_OFFSET.set((float) (x - camera.x), (float) (y - camera.y), (float) (z - camera.z));
                    shader.CHUNK_OFFSET.upload();
                }
                section.buffer.bind();
                section.buffer.draw();
            }
            shader.clear();
        } finally {
            VertexBuffer.unbind();
            RenderSystem.polygonOffset(0.0f, 0.0f);
            RenderSystem.disablePolygonOffset();
            RenderSystem.depthMask(true);
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            mc.gameRenderer.lightTexture().turnOffLightLayer();
            atlas.restoreLastBlurMipmap();
        }
    }

    @EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Setup {

        private Setup() {
        }

        @SubscribeEvent
        public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "kelp_glow"), SubmarineLightShaders.FORMAT), loaded -> shader = loaded);
        }

        @SubscribeEvent
        public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener((ResourceManagerReloadListener) manager -> KelpGlowGeometry.INSTANCE.clearMeshes());
        }
    }
}
