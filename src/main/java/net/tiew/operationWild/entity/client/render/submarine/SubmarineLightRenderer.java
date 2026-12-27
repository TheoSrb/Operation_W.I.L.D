package net.tiew.operationWild.entity.client.render.submarine;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.SubmarineSonar;
import net.tiew.operationWild.entity.client.render.OWShaderCompat;
import net.tiew.operationWild.entity.client.render.kelp.KelpGlowRenderer;
import net.tiew.operationWild.entity.misc.Submarine;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class SubmarineLightRenderer {

    private static final int SHADOW_SIZE = 1024;
    private static final int MAX_SUBMARINES = 4;
    private static final double VIEW_MARGIN = 96.0;
    private static final float SHADOW_NEAR = 0.1f;
    private static final float TRANSLUCENT_VEIL = 0.3f;
    private static final float SHADER_PACK_VEIL = 0.55f;

    private static final List<SubmarineSpotlight> LIGHTS = new ArrayList<>();
    private static final List<Volume> VOLUMES = new ArrayList<>();
    private static final TextureTarget[] SHADOW_MAPS = new TextureTarget[MAX_SUBMARINES * SubmarineSpotlight.MAX_LAMPS];
    private static TextureTarget sceneDepth;
    private static TextureTarget opaqueDepth;
    private static boolean opaqueCaptured;
    private static float fogStart;
    private static float fogEnd;

    private record Volume(SubmarineSpotlight light, int slot, Matrix4f[] shadowMatrices) {
    }

    private SubmarineLightRenderer() {
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        RenderLevelStageEvent.Stage stage = event.getStage();
        if (stage == RenderLevelStageEvent.Stage.AFTER_SKY) {
            opaqueCaptured = false;
            VOLUMES.clear();
            gather(event);
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            fogStart = RenderSystem.getShaderFogStart();
            fogEnd = RenderSystem.getShaderFogEnd();
            if (!OWShaderCompat.isShaderPackInUse()) renderSurfaces(event);
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            if (!OWShaderCompat.isShaderPackInUse() && !Minecraft.useShaderTransparency()) renderVolumes(event);
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            if (OWShaderCompat.isShaderPackInUse()) renderSurfaces(event);
            renderVolumes(event);
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide()) SubmarineLightGeometry.INSTANCE.chunkChanged(event.getChunk().getPos());
    }

    private static void gather(RenderLevelStageEvent event) {
        LIGHTS.clear();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 camera = event.getCamera().getPosition();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Submarine submarine)) continue;
            float power = SubmarineBeamRenderer.intensity(submarine, partialTick);
            if (power <= 0.0f) continue;
            double reach = VIEW_MARGIN + submarine.getBeamRange();
            if (submarine.distanceToSqr(camera) > reach * reach) continue;
            LIGHTS.add(new SubmarineSpotlight(submarine, partialTick, power));
        }
        LIGHTS.sort(Comparator.comparingDouble(light -> light.distanceToSqr(camera)));
        while (LIGHTS.size() > MAX_SUBMARINES) LIGHTS.removeLast();
    }

    public static int brighten(int packedLight, Vec3 point, boolean checkOcclusion) {
        if (LIGHTS.isEmpty() && !AnglerfishLightRenderer.isActive()) return packedLight;
        int block = LightTexture.block(packedLight);
        float strength = block / 15.0f;
        for (SubmarineSpotlight light : LIGHTS) {
            strength = Math.max(strength, light.strengthAt(point, strength, checkOcclusion));
        }
        strength = Math.max(strength, AnglerfishLightRenderer.strengthAt(point));
        int boosted = Math.min(15, Math.round(strength * 15.0f));
        return boosted <= block ? packedLight : LightTexture.pack(boosted, LightTexture.sky(packedLight));
    }

    private static void renderSurfaces(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !SubmarineLightShaders.ready()) return;
        SubmarineLightGeometry geometry = SubmarineLightGeometry.INSTANCE;
        if (LIGHTS.isEmpty()) {
            if (!AnglerfishLightRenderer.isActive()) geometry.idle();
            return;
        }

        geometry.beginFrame(mc.level);
        Vec3 camera = event.getCamera().getPosition();
        Matrix4f view = event.getModelViewMatrix();
        Matrix4f projection = event.getProjectionMatrix();
        RenderTarget main = mc.getMainRenderTarget();

        try {
            sceneDepth = copyDepth(main, sceneDepth);
            main.bindWrite(true);
            for (int slot = 0; slot < LIGHTS.size(); slot++) {
                SubmarineSpotlight light = LIGHTS.get(slot);
                List<SubmarineLightGeometry.Section> sections = geometry.collect(light);
                geometry.rebuild(sections, light.center);
                sections.removeIf(section -> section.buffer == null);

                Matrix4f[] shadowMatrices = new Matrix4f[SubmarineSpotlight.MAX_LAMPS];
                for (int i = 0; i < light.lamps.length; i++) {
                    shadowMatrices[i] = drawShadowMap(light, slot, i, sections, camera);
                }
                main.bindWrite(true);
                drawSurfaces(light, slot, shadowMatrices, sections, camera, view, projection, event.getFrustum());
                VOLUMES.add(new Volume(light, slot, shadowMatrices));
            }
        } finally {
            restoreState(main);
        }
    }

    private static void renderVolumes(RenderLevelStageEvent event) {
        if (VOLUMES.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.getMainRenderTarget();
        Vec3 camera = event.getCamera().getPosition();
        try {
            if (opaqueCaptured && !OWShaderCompat.isShaderPackInUse()) {
                RenderTarget translucent = Minecraft.useShaderTransparency() ? mc.levelRenderer.getTranslucentTarget() : null;
                sceneDepth = copyDepth(translucent != null ? translucent : main, sceneDepth);
            }
            main.bindWrite(true);
            for (Volume volume : VOLUMES) {
                drawVolume(volume.light(), volume.slot(), volume.shadowMatrices(), camera, event.getModelViewMatrix(), event.getProjectionMatrix());
            }
        } finally {
            VOLUMES.clear();
            restoreState(main);
        }
    }

    private static void restoreState(RenderTarget main) {
        main.bindWrite(true);
        RenderSystem.disablePolygonOffset();
        RenderSystem.polygonOffset(0.0f, 0.0f);
        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.depthMask(true);
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        VertexBuffer.unbind();
    }

    public static void captureOpaqueDepth() {
        if (LIGHTS.isEmpty() && !SubmarineSonar.isActive() && !AnglerfishLightRenderer.isActive() && !(OWShaderCompat.isShaderPackInUse() && KelpGlowRenderer.isActive())) return;
        int draw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int read = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        opaqueDepth = copyDepth(Minecraft.getInstance().getMainRenderTarget(), opaqueDepth);
        opaqueCaptured = true;
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, draw);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read);
    }

    public static int opaqueDepthTexture() {
        return opaqueCaptured ? opaqueDepth.getDepthTextureId() : -1;
    }

    static TextureTarget copyDepth(RenderTarget main, TextureTarget target) {
        if (target == null) target = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
        if (main.isStencilEnabled() && !target.isStencilEnabled()) target.enableStencil();
        if (target.width != main.width || target.height != main.height) {
            target.resize(main.width, main.height, Minecraft.ON_OSX);
        }
        target.copyDepthFrom(main);
        return target;
    }

    private static TextureTarget shadowMap(int slot, int lamp) {
        int index = slot * SubmarineSpotlight.MAX_LAMPS + lamp;
        if (SHADOW_MAPS[index] == null) {
            TextureTarget target = new TextureTarget(SHADOW_SIZE, SHADOW_SIZE, true, Minecraft.ON_OSX);
            GlStateManager._bindTexture(target.getDepthTextureId());
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL14.GL_TEXTURE_COMPARE_MODE, GL30.GL_COMPARE_REF_TO_TEXTURE);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL14.GL_TEXTURE_COMPARE_FUNC, GL11.GL_LEQUAL);
            GlStateManager._bindTexture(0);
            SHADOW_MAPS[index] = target;
        }
        return SHADOW_MAPS[index];
    }

    private static Matrix4f drawShadowMap(SubmarineSpotlight light, int slot, int index, List<SubmarineLightGeometry.Section> sections, Vec3 camera) {
        Vector3f eye = light.lamps[index].subtract(camera).toVector3f();
        Vec3 axis = light.directions[index];
        Vector3f target = eye.add(axis.toVector3f(), new Vector3f());
        Vector3f up = Math.abs(axis.y) < 0.95 ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0);
        Matrix4f view = new Matrix4f().lookAt(eye, target, up);
        Matrix4f projection = new Matrix4f().perspective(2.0f * (float) Math.atan(light.outer * 1.04f), 1.0f, SHADOW_NEAR, light.range * 1.05f);

        RenderSystem.depthMask(true);
        RenderSystem.colorMask(false, false, false, false);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(1.5f, 3.0f);

        TextureTarget map = shadowMap(slot, index);
        map.bindWrite(true);
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        drawSections(SubmarineLightShaders.shadow, view, projection, sections, camera, null);
        RenderSystem.colorMask(true, true, true, true);
        return projection.mul(view, new Matrix4f());
    }

    private static void drawSurfaces(SubmarineSpotlight light, int slot, Matrix4f[] shadowMatrices, List<SubmarineLightGeometry.Section> sections,
                                     Vec3 camera, Matrix4f view, Matrix4f projection, Frustum frustum) {
        Minecraft mc = Minecraft.getInstance();
        ShaderInstance shader = SubmarineLightShaders.surface;
        applyLight(shader, light, slot, shadowMatrices, camera);
        shader.safeGetUniform("AmbientCenter").set(relative(light.center, camera));
        shader.safeGetUniform("AmbientLight").set(light.ambientRadius, light.ambientStrength);
        shader.safeGetUniform("FogRange").set(fogStart, fogEnd);
        shader.safeGetUniform("ManualDepth").set(opaqueCaptured ? 1.0f : 0.0f);

        TextureAtlas atlas = mc.getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
        atlas.setBlurMipmap(false, mc.options.mipmapLevels().get() > 0);
        mc.gameRenderer.lightTexture().turnOnLightLayer();
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        additive();
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(opaqueCaptured ? GL11.GL_ALWAYS : GL11.GL_LEQUAL);
        RenderSystem.enableCull();
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-1.0f, -8.0f);
        drawSections(shader, view, projection, sections, camera, frustum);
        RenderSystem.disablePolygonOffset();
        mc.gameRenderer.lightTexture().turnOffLightLayer();
        atlas.restoreLastBlurMipmap();
    }

    private static void drawVolume(SubmarineSpotlight light, int slot, Matrix4f[] shadowMatrices, Vec3 camera, Matrix4f view, Matrix4f projection) {
        ShaderInstance shader = SubmarineLightShaders.volume;
        applyLight(shader, light, slot, shadowMatrices, camera);
        if (OWShaderCompat.isShaderPackInUse()) {
            shader.safeGetUniform("Veil").set(SHADER_PACK_VEIL, 1.0f);
        } else {
            shader.safeGetUniform("Veil").set(1.0f, TRANSLUCENT_VEIL);
        }
        shader.safeGetUniform("InverseMat").set(projection.mul(view, new Matrix4f()).invert());
        shader.safeGetUniform("Density").set(light.submerged ? 1.0f : 0.25f);
        shader.safeGetUniform("NoiseOffset").set((float) Mth.positiveModulo(camera.x, 256.0), (float) Mth.positiveModulo(camera.y, 256.0), (float) Mth.positiveModulo(camera.z, 256.0));

        additive();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(() -> shader);
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        builder.addVertex(-1.0f, -1.0f, 0.0f);
        builder.addVertex(1.0f, -1.0f, 0.0f);
        builder.addVertex(1.0f, 1.0f, 0.0f);
        builder.addVertex(-1.0f, 1.0f, 0.0f);
        BufferUploader.drawWithShader(builder.buildOrThrow());
    }

    private static void additive() {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false);
    }

    private static void applyLight(ShaderInstance shader, SubmarineSpotlight light, int slot, Matrix4f[] shadowMatrices, Vec3 camera) {
        for (int i = 0; i < SubmarineSpotlight.MAX_LAMPS; i++) {
            boolean present = i < light.lamps.length;
            shader.setSampler("ShadowMap" + i, shadowMap(slot, i).getDepthTextureId());
            shader.safeGetUniform("ShadowMat" + i).set(present ? shadowMatrices[i] : new Matrix4f());
            Vector3f lamp = present ? relative(light.lamps[i], camera) : new Vector3f();
            shader.safeGetUniform("Lamp" + i).set(lamp.x, lamp.y, lamp.z, present ? light.power : 0.0f);
            Vector3f axis = present ? light.directions[i].toVector3f() : new Vector3f(0, 0, 1);
            shader.safeGetUniform("Beam" + i).set(axis.x, axis.y, axis.z, present ? light.radii[i] / light.inner : 0.0f);
        }
        shader.setSampler("FrontMap", sceneDepth.getDepthTextureId());
        shader.setSampler("DepthMap", (opaqueCaptured ? opaqueDepth : sceneDepth).getDepthTextureId());
        shader.safeGetUniform("BeamShape").set(light.inner, light.outer, light.range);
        shader.safeGetUniform("BeamColor").set(light.red, light.green, light.blue);
        if (light.submerged) {
            shader.safeGetUniform("Absorption").set(0.012f, 0.009f, 0.014f);
        } else {
            shader.safeGetUniform("Absorption").set(0.0f, 0.0f, 0.0f);
        }
    }

    private static Vector3f relative(Vec3 point, Vec3 camera) {
        return point.subtract(camera).toVector3f();
    }

    private static void drawSections(ShaderInstance shader, Matrix4f view, Matrix4f projection,
                                     List<SubmarineLightGeometry.Section> sections, Vec3 camera, Frustum frustum) {
        shader.setDefaultUniforms(VertexFormat.Mode.QUADS, view, projection, Minecraft.getInstance().getWindow());
        shader.apply();
        for (SubmarineLightGeometry.Section section : sections) {
            int x = section.pos.minBlockX(), y = section.pos.minBlockY(), z = section.pos.minBlockZ();
            if (frustum != null && !frustum.isVisible(new AABB(x, y, z, x + 16, y + 16, z + 16))) continue;
            if (shader.CHUNK_OFFSET != null) {
                shader.CHUNK_OFFSET.set((float) (x - camera.x), (float) (y - camera.y), (float) (z - camera.z));
                shader.CHUNK_OFFSET.upload();
            }
            section.buffer.bind();
            section.buffer.draw();
        }
        shader.clear();
        VertexBuffer.unbind();
    }
}
