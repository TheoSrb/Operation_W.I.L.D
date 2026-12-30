package net.tiew.operationWild.entity.client.render.submarine;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.client.AbyssalLanternGlow;
import net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity;
import net.tiew.operationWild.entity.client.render.OWShaderCompat;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class AnglerfishLightRenderer {

    private static final int MAX_LIGHTS = 8;
    private static final float LIGHT_RADIUS = 11.0f;
    private static final float LIGHT_STRENGTH = 2.6f;
    private static final double SURFACE_DISTANCE = 72.0;
    private static final double HALO_DISTANCE = 176.0;
    private static final double HALO_FADE_START = 112.0;
    private static final float RED = 0.5f;
    private static final float GREEN = 0.92f;
    private static final float BLUE = 0.94f;
    private static final float HALO_RADIUS = 1.5f;
    private static final float HALO_MIN_ANGLE = 0.022f;
    private static final float HALO_STRENGTH = 0.5f;
    private static final float CORE_RADIUS = 0.32f;
    private static final float CORE_MIN_ANGLE = 0.0055f;
    private static final float CORE_STRENGTH = 0.95f;
    private static final double HALO_LIFT = 0.5;
    private static final double HALO_LIFT_SHARE = 0.4;
    private static final int HALO_SEGMENTS = 24;
    private static final float[] HALO_RINGS = {0f, 0.18f, 0.4f, 0.68f, 1f};

    private static final List<Lure> LURES = new ArrayList<>();
    private static float fogStart;
    private static float fogEnd;

    private static final class Lure {
        private final Entity bearer;
        private final float power;
        private final boolean halo;
        private Vec3 position;

        private Lure(Entity bearer, float power, boolean halo, Vec3 position) {
            this.bearer = bearer;
            this.power = power;
            this.halo = halo;
            this.position = position;
        }
    }

    private AnglerfishLightRenderer() {
    }

    public static boolean isActive() {
        return !LURES.isEmpty();
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onRenderStage(RenderLevelStageEvent event) {
        RenderLevelStageEvent.Stage stage = event.getStage();
        if (stage == RenderLevelStageEvent.Stage.AFTER_SKY) {
            AbyssalLanternGlow.beginEntities(event.getProjectionMatrix());
            gather(event);
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            AbyssalLanternGlow.endEntities();
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            fogStart = RenderSystem.getShaderFogStart();
            fogEnd = RenderSystem.getShaderFogEnd();
            refresh(event);
            if (!OWShaderCompat.isShaderPackInUse()) renderSurfaces(event);
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            if (OWShaderCompat.isShaderPackInUse()) renderSurfaces(event);
            renderHalos(event);
        }
    }

    private static void gather(RenderLevelStageEvent event) {
        LURES.clear();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 camera = event.getCamera().getPosition();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof AnglerfishEntity fish) || fish.isInvisible()) continue;
            if (fish.distanceToSqr(camera) > HALO_DISTANCE * HALO_DISTANCE) continue;
            float power = fish.lightPower(partialTick);
            if (power > 0.01f) LURES.add(new Lure(fish, power, true, fish.lightPosition(partialTick)));
        }
        for (Player player : mc.level.players()) {
            if (player.distanceToSqr(camera) > HALO_DISTANCE * HALO_DISTANCE) continue;
            float power = AbyssalLanternGlow.power(player, partialTick);
            if (power > 0.01f) LURES.add(new Lure(player, power, !AbyssalLanternGlow.isFirstPerson(player), AbyssalLanternGlow.position(player, partialTick)));
        }
        LURES.sort(Comparator.comparingDouble(lure -> lure.position.distanceToSqr(camera)));
    }

    private static void refresh(RenderLevelStageEvent event) {
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (Lure lure : LURES) {
            lure.position = lure.bearer instanceof AnglerfishEntity fish ? fish.lightPosition(partialTick)
                    : AbyssalLanternGlow.position((Player) lure.bearer, partialTick);
        }
    }

    static float strengthAt(Vec3 point) {
        float strength = 0f;
        for (int i = 0; i < Math.min(MAX_LIGHTS, LURES.size()); i++) {
            Lure lure = LURES.get(i);
            double distance = lure.position.distanceTo(point);
            if (distance >= LIGHT_RADIUS) continue;
            float falloff = 1f - (float) distance / LIGHT_RADIUS;
            strength = Math.max(strength, falloff * lure.power);
        }
        return strength;
    }

    private static void renderSurfaces(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        ShaderInstance shader = SubmarineLightShaders.lure;
        if (mc.level == null || shader == null || LURES.isEmpty()) return;
        Vec3 camera = event.getCamera().getPosition();
        List<Lure> lit = new ArrayList<>();
        for (Lure lure : LURES) {
            if (lit.size() < MAX_LIGHTS && lure.position.distanceToSqr(camera) < SURFACE_DISTANCE * SURFACE_DISTANCE) lit.add(lure);
        }
        if (lit.isEmpty()) return;

        SubmarineLightGeometry geometry = SubmarineLightGeometry.INSTANCE;
        geometry.beginFrame(mc.level);
        List<SubmarineLightGeometry.Section> sections = new ArrayList<>();
        for (Lure lure : lit) {
            for (SubmarineLightGeometry.Section section : geometry.collect(lure.position, LIGHT_RADIUS)) {
                if (!sections.contains(section)) sections.add(section);
            }
        }
        geometry.rebuild(sections, lit.getFirst().position);
        sections.removeIf(section -> section.buffer == null);
        if (sections.isEmpty()) return;

        int opaqueDepth = SubmarineLightRenderer.opaqueDepthTexture();
        boolean manualDepth = opaqueDepth >= 0;
        TextureAtlas atlas = mc.getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
        try {
            mc.getMainRenderTarget().bindWrite(true);
            for (int i = 0; i < MAX_LIGHTS; i++) {
                if (i >= lit.size()) {
                    shader.safeGetUniform("Lure" + i).set(0f, 0f, 0f, 0f);
                    continue;
                }
                Vector3f relative = lit.get(i).position.subtract(camera).toVector3f();
                shader.safeGetUniform("Lure" + i).set(relative.x, relative.y, relative.z, lit.get(i).power);
            }
            shader.safeGetUniform("GlowColor").set(RED * LIGHT_STRENGTH, GREEN * LIGHT_STRENGTH, BLUE * LIGHT_STRENGTH);
            shader.safeGetUniform("GlowRadius").set(LIGHT_RADIUS);
            shader.safeGetUniform("FogRange").set(fogStart, fogEnd);
            shader.safeGetUniform("ManualDepth").set(manualDepth ? 1.0f : 0.0f);
            shader.setSampler("DepthMap", manualDepth ? opaqueDepth : mc.getMainRenderTarget().getDepthTextureId());
            atlas.setBlurMipmap(false, mc.options.mipmapLevels().get() > 0);
            mc.gameRenderer.lightTexture().turnOnLightLayer();
            RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
            additive();
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(manualDepth ? GL11.GL_ALWAYS : GL11.GL_LEQUAL);
            RenderSystem.enableCull();
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-1.0f, -8.0f);

            shader.setDefaultUniforms(VertexFormat.Mode.QUADS, event.getModelViewMatrix(), event.getProjectionMatrix(), mc.getWindow());
            shader.apply();
            for (SubmarineLightGeometry.Section section : sections) {
                int x = section.pos.minBlockX(), y = section.pos.minBlockY(), z = section.pos.minBlockZ();
                if (!event.getFrustum().isVisible(new AABB(x, y, z, x + 16, y + 16, z + 16))) continue;
                if (shader.CHUNK_OFFSET != null) {
                    shader.CHUNK_OFFSET.set((float) (x - camera.x), (float) (y - camera.y), (float) (z - camera.z));
                    shader.CHUNK_OFFSET.upload();
                }
                section.buffer.bind();
                section.buffer.draw();
            }
            shader.clear();
        } finally {
            RenderSystem.polygonOffset(0.0f, 0.0f);
            RenderSystem.disablePolygonOffset();
            mc.gameRenderer.lightTexture().turnOffLightLayer();
            atlas.restoreLastBlurMipmap();
            restoreState();
        }
    }

    private static void renderHalos(RenderLevelStageEvent event) {
        if (LURES.isEmpty()) return;
        Vec3 camera = event.getCamera().getPosition();
        Vector3f left = event.getCamera().getLeftVector();
        Vector3f up = event.getCamera().getUpVector();
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        boolean drawn = false;
        for (Lure lure : LURES) {
            if (!lure.halo) continue;
            Vec3 offset = lure.position.subtract(camera);
            double distance = offset.length();
            if (distance < 0.3 || distance > HALO_DISTANCE) continue;
            float fade = 1f - (float) Mth.clamp((distance - HALO_FADE_START) / (HALO_DISTANCE - HALO_FADE_START), 0.0, 1.0);
            float strength = lure.power * fade * (float) Mth.clamp(distance - 0.3, 0.0, 1.0);
            Vector3f center = offset.scale(1.0 - Math.min(HALO_LIFT, distance * HALO_LIFT_SHARE) / distance).toVector3f();
            float halo = Math.max(HALO_RADIUS, (float) distance * HALO_MIN_ANGLE);
            float core = Math.max(CORE_RADIUS, (float) distance * CORE_MIN_ANGLE);
            disc(builder, center, left, up, halo, strength * HALO_STRENGTH, RED, GREEN, BLUE);
            disc(builder, center, left, up, core, strength * CORE_STRENGTH, 0.85f, 1f, 0.98f);
            drawn = true;
        }
        if (!drawn) {
            Tesselator.getInstance().clear();
            return;
        }

        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        stack.set(new Matrix4f(event.getModelViewMatrix()));
        RenderSystem.applyModelViewMatrix();
        try {
            Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
            additive();
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            BufferUploader.drawWithShader(builder.buildOrThrow());
        } finally {
            stack.popMatrix();
            RenderSystem.applyModelViewMatrix();
            restoreState();
        }
    }

    private static void disc(BufferBuilder builder, Vector3f center, Vector3f left, Vector3f up, float radius, float strength, float red, float green, float blue) {
        for (int ring = 0; ring + 1 < HALO_RINGS.length; ring++) {
            float inner = HALO_RINGS[ring], outer = HALO_RINGS[ring + 1];
            float innerGlow = glow(inner) * strength, outerGlow = glow(outer) * strength;
            for (int segment = 0; segment < HALO_SEGMENTS; segment++) {
                float from = Mth.TWO_PI * segment / HALO_SEGMENTS, to = Mth.TWO_PI * (segment + 1) / HALO_SEGMENTS;
                vertex(builder, center, left, up, inner * radius, from, innerGlow, red, green, blue);
                vertex(builder, center, left, up, outer * radius, from, outerGlow, red, green, blue);
                vertex(builder, center, left, up, outer * radius, to, outerGlow, red, green, blue);
                vertex(builder, center, left, up, inner * radius, to, innerGlow, red, green, blue);
            }
        }
    }

    private static float glow(float share) {
        float rest = 1f - share;
        return rest * rest * rest;
    }

    private static void vertex(BufferBuilder builder, Vector3f center, Vector3f left, Vector3f up, float radius, float angle, float glow, float red, float green, float blue) {
        float x = Mth.cos(angle) * radius, y = Mth.sin(angle) * radius;
        builder.addVertex(center.x + left.x * x + up.x * y, center.y + left.y * x + up.y * y, center.z + left.z * x + up.z * y)
                .setColor(Math.min(1f, red * glow), Math.min(1f, green * glow), Math.min(1f, blue * glow), 1f);
    }

    private static void additive() {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false);
    }

    private static void restoreState() {
        RenderSystem.depthMask(true);
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        VertexBuffer.unbind();
    }
}
