package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public final class OWAimDots {

    private static final ResourceLocation SPRITE = ResourceLocation.withDefaultNamespace("glow");
    private static final double SPACING = 0.6;
    private static final double SCROLL_PER_TICK = 0.04;
    private static final double CAMERA_SKIP = 1.1;
    private static final double FADE_IN = 1.4;
    private static final double FADE_OUT = 0.9;
    private static final float DOT_SIZE = 0.075f;
    private static final float END_DOT_SIZE = 0.12f;
    private static final float MIN_SIZE_FACTOR = 0.55f;

    private OWAimDots() {
    }

    public static void draw(RenderLevelStageEvent event, List<Vec3> path, float[] color, float alpha) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || path.size() < 2 || alpha <= 0.01f) return;

        double total = 0;
        for (int i = 1; i < path.size(); i++) total += path.get(i).distanceTo(path.get(i - 1));
        if (total <= CAMERA_SKIP) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double next = ((mc.level.getGameTime() + partialTick) * SCROLL_PER_TICK) % SPACING;
        while (next < CAMERA_SKIP) next += SPACING;

        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();
        Vector3f left = camera.getLeftVector();
        Vector3f up = camera.getUpVector();
        if (!(mc.getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES) instanceof TextureAtlas atlas)) return;
        TextureAtlasSprite sprite = atlas.getSprite(SPRITE);
        Matrix4f matrix = event.getPoseStack().last().pose();

        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        double travelled = 0;
        for (int i = 1; i < path.size(); i++) {
            Vec3 a = path.get(i - 1);
            Vec3 b = path.get(i);
            double length = a.distanceTo(b);
            while (length > 1.0e-6 && next <= travelled + length) {
                Vec3 point = a.lerp(b, (next - travelled) / length);
                float fadeIn = (float) Mth.clamp((next - CAMERA_SKIP) / FADE_IN, 0.0, 1.0);
                float fadeOut = (float) Mth.clamp((total - next) / FADE_OUT + 0.3, 0.0, 1.0);
                float fade = fadeIn * fadeOut;
                float size = DOT_SIZE * Mth.lerp(fade, MIN_SIZE_FACTOR, 1f);
                dot(buffer, matrix, cam, point, left, up, size, sprite, color, alpha * fade);
                next += SPACING;
            }
            travelled += length;
        }
        dot(buffer, matrix, cam, path.get(path.size() - 1), left, up, END_DOT_SIZE, sprite, color, alpha);

        MeshData mesh = buffer.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void dot(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, Vec3 point, Vector3f left, Vector3f up,
                            float size, TextureAtlasSprite sprite, float[] c, float a) {
        if (a <= 0.01f) return;
        float x = (float) (point.x - cam.x);
        float y = (float) (point.y - cam.y);
        float z = (float) (point.z - cam.z);
        float lx = left.x() * size, ly = left.y() * size, lz = left.z() * size;
        float ux = up.x() * size, uy = up.y() * size, uz = up.z() * size;
        buffer.addVertex(matrix, x + lx - ux, y + ly - uy, z + lz - uz).setUv(sprite.getU1(), sprite.getV1()).setColor(c[0], c[1], c[2], a);
        buffer.addVertex(matrix, x + lx + ux, y + ly + uy, z + lz + uz).setUv(sprite.getU1(), sprite.getV0()).setColor(c[0], c[1], c[2], a);
        buffer.addVertex(matrix, x - lx + ux, y - ly + uy, z - lz + uz).setUv(sprite.getU0(), sprite.getV0()).setColor(c[0], c[1], c[2], a);
        buffer.addVertex(matrix, x - lx - ux, y - ly - uy, z - lz - uz).setUv(sprite.getU0(), sprite.getV1()).setColor(c[0], c[1], c[2], a);
    }
}
