package net.tiew.operationWild.entity.client.render.submarine;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.SubmarineSonar;
import net.tiew.operationWild.entity.client.render.OWShaderCompat;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class SubmarineSonarRenderer {

    private static final float FAR_SECTIONS_FOG_ALPHA = 0.999f;
    private static final double GRID_PERIOD = 256.0;

    private static TextureTarget terrainDepth;
    private static TextureTarget entityDepth;
    private static boolean terrainCaptured;

    private SubmarineSonarRenderer() {
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (!SubmarineSonar.isActive() || SubmarineLightShaders.sonar == null) return;
        RenderLevelStageEvent.Stage stage = event.getStage();
        if (stage == RenderLevelStageEvent.Stage.AFTER_SKY) {
            terrainCaptured = false;
            keepFoggedSections();
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) {
            terrainDepth = capture(terrainDepth);
            terrainCaptured = true;
            if (!OWShaderCompat.isShaderPackInUse()) draw(event, terrainDepth.getDepthTextureId(), false);
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES && terrainCaptured && !OWShaderCompat.isShaderPackInUse()) {
            entityDepth = capture(entityDepth);
            draw(event, entityDepth.getDepthTextureId(), true);
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_LEVEL && OWShaderCompat.isShaderPackInUse() && terrainCaptured) {
            int opaque = SubmarineLightRenderer.opaqueDepthTexture();
            draw(event, opaque < 0 ? terrainDepth.getDepthTextureId() : opaque, false);
            if (opaque >= 0) draw(event, opaque, true);
        }
    }

    private static void keepFoggedSections() {
        float[] fog = RenderSystem.getShaderFogColor();
        RenderSystem.setShaderFogColor(fog[0], fog[1], fog[2], FAR_SECTIONS_FOG_ALPHA);
    }

    private static TextureTarget capture(TextureTarget target) {
        int draw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int read = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        TextureTarget captured = SubmarineLightRenderer.copyDepth(Minecraft.getInstance().getMainRenderTarget(), target);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, draw);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read);
        return captured;
    }

    private static void draw(RenderLevelStageEvent event, int frontDepth, boolean entities) {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        ShaderInstance shader = SubmarineLightShaders.sonar;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 camera = event.getCamera().getPosition();
        Vec3 origin = SubmarineSonar.getOrigin().subtract(camera);
        Vec3 hull = SubmarineSonar.getHullCenter(partialTick).subtract(camera);

        shader.setSampler("TerrainMap", terrainDepth.getDepthTextureId());
        shader.setSampler("FrontMap", frontDepth);
        shader.safeGetUniform("InverseMat").set(event.getProjectionMatrix().mul(event.getModelViewMatrix(), new Matrix4f()).invert());
        shader.safeGetUniform("Origin").set((float) origin.x, (float) origin.y, (float) origin.z);
        shader.safeGetUniform("Hull").set((float) hull.x, (float) hull.y, (float) hull.z, SubmarineSonar.getHullRadius());
        shader.safeGetUniform("EntityPass").set(entities ? 1.0f : 0.0f);
        shader.safeGetUniform("GridOffset").set(gridOffset(camera.x), gridOffset(camera.y), gridOffset(camera.z));
        shader.safeGetUniform("Wave").set((float) SubmarineSonar.getWaveRadius(partialTick), (float) SubmarineSonar.getRange(), SubmarineSonar.getStrength(partialTick));

        main.bindWrite(true);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false);
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        try {
            RenderSystem.setShader(() -> shader);
            BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
            builder.addVertex(-1.0f, -1.0f, 0.0f);
            builder.addVertex(1.0f, -1.0f, 0.0f);
            builder.addVertex(1.0f, 1.0f, 0.0f);
            builder.addVertex(-1.0f, 1.0f, 0.0f);
            BufferUploader.drawWithShader(builder.buildOrThrow());
        } finally {
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        }
    }

    private static float gridOffset(double coordinate) {
        return (float) Mth.positiveModulo(coordinate, GRID_PERIOD);
    }
}
