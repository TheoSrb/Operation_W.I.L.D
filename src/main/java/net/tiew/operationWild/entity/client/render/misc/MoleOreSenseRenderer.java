package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.Tags;
import org.joml.Matrix4f;

import java.util.List;

public final class MoleOreSenseRenderer {

    private static final float FADE_IN_TICKS = 3f;
    private static final float FADE_OUT_TICKS = 12f;
    private static final float EDGE_ALPHA = 0.85f;
    private static final float FILL_ALPHA = 0.12f;
    private static final float EDGE_WIDTH = 0.014f;
    private static final float BRIGHTEN = 0.35f;
    private static final double INFLATE = 0.004;

    private static List<BlockPos> ores = List.of();
    private static long startTick = -1L;
    private static int duration;

    private MoleOreSenseRenderer() {
    }

    public static void receive(List<BlockPos> found, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        ores = List.copyOf(found);
        startTick = mc.level.getGameTime();
        duration = ticks;
    }

    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ores.isEmpty() || startTick < 0) return;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float age = mc.level.getGameTime() - startTick + partialTick;
        if (age < 0 || age > duration) {
            if (age > duration) ores = List.of();
            return;
        }
        float envelope = Mth.clamp(age / FADE_IN_TICKS, 0f, 1f) * Mth.clamp((duration - age) / FADE_OUT_TICKS, 0f, 1f);
        if (envelope <= 0f) return;

        Vec3 cam = event.getCamera().getPosition();
        Matrix4f matrix = event.getPoseStack().last().pose();

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();

        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (BlockPos pos : ores) {
            BlockState state = mc.level.getBlockState(pos);
            if (!state.is(Tags.Blocks.ORES)) continue;
            float[] color = colorOf(resourceColor(state));
            AABB box = new AABB(pos).inflate(INFLATE);
            boxFaces(buffer, matrix, cam, box, color, FILL_ALPHA * envelope);
            boxEdges(buffer, matrix, cam, box, color, EDGE_ALPHA * envelope);
        }
        MeshData mesh = buffer.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static int resourceColor(BlockState state) {
        if (state.is(Tags.Blocks.ORES_DIAMOND)) return MapColor.DIAMOND.col;
        if (state.is(Tags.Blocks.ORES_EMERALD)) return MapColor.EMERALD.col;
        if (state.is(Tags.Blocks.ORES_GOLD)) return MapColor.GOLD.col;
        if (state.is(Tags.Blocks.ORES_LAPIS)) return MapColor.LAPIS.col;
        if (state.is(Tags.Blocks.ORES_REDSTONE)) return MapColor.FIRE.col;
        if (state.is(Tags.Blocks.ORES_COPPER)) return MapColor.COLOR_ORANGE.col;
        if (state.is(Tags.Blocks.ORES_IRON)) return MapColor.RAW_IRON.col;
        if (state.is(Tags.Blocks.ORES_COAL)) return MapColor.COLOR_GRAY.col;
        if (state.is(Tags.Blocks.ORES_QUARTZ)) return MapColor.QUARTZ.col;
        if (state.is(Tags.Blocks.ORES_NETHERITE_SCRAP)) return MapColor.COLOR_BROWN.col;
        return 0xFFFFFF;
    }

    private static float[] colorOf(int rgb) {
        float r = (rgb >> 16 & 255) / 255f;
        float g = (rgb >> 8 & 255) / 255f;
        float b = (rgb & 255) / 255f;
        return new float[]{Mth.lerp(BRIGHTEN, r, 1f), Mth.lerp(BRIGHTEN, g, 1f), Mth.lerp(BRIGHTEN, b, 1f)};
    }

    private static void boxFaces(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, AABB box, float[] c, float a) {
        double x0 = box.minX, y0 = box.minY, z0 = box.minZ, x1 = box.maxX, y1 = box.maxY, z1 = box.maxZ;
        face(buffer, matrix, cam, c, a, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
        face(buffer, matrix, cam, c, a, x0, y0, z1, x0, y1, z1, x1, y1, z1, x1, y0, z1);
        face(buffer, matrix, cam, c, a, x0, y0, z0, x0, y1, z0, x0, y1, z1, x0, y0, z1);
        face(buffer, matrix, cam, c, a, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0);
        face(buffer, matrix, cam, c, a, x0, y0, z0, x0, y0, z1, x1, y0, z1, x1, y0, z0);
        face(buffer, matrix, cam, c, a, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
    }

    private static void face(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, float[] c, float a,
                             double ax, double ay, double az, double bx, double by, double bz,
                             double cx, double cy, double cz, double dx, double dy, double dz) {
        vertex(buffer, matrix, cam, ax, ay, az, c, a);
        vertex(buffer, matrix, cam, bx, by, bz, c, a);
        vertex(buffer, matrix, cam, cx, cy, cz, c, a);
        vertex(buffer, matrix, cam, dx, dy, dz, c, a);
    }

    private static void boxEdges(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, AABB box, float[] c, float a) {
        Vec3[] corners = {
                new Vec3(box.minX, box.minY, box.minZ), new Vec3(box.maxX, box.minY, box.minZ),
                new Vec3(box.maxX, box.minY, box.maxZ), new Vec3(box.minX, box.minY, box.maxZ),
                new Vec3(box.minX, box.maxY, box.minZ), new Vec3(box.maxX, box.maxY, box.minZ),
                new Vec3(box.maxX, box.maxY, box.maxZ), new Vec3(box.minX, box.maxY, box.maxZ)};
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        for (int[] edge : edges) {
            Vec3 from = corners[edge[0]];
            Vec3 to = corners[edge[1]];
            Vec3 side = to.subtract(from).normalize().cross(cam.subtract(from.lerp(to, 0.5)));
            if (side.lengthSqr() < 1.0e-6) continue;
            side = side.normalize().scale(EDGE_WIDTH);
            vertex(buffer, matrix, cam, from.x + side.x, from.y + side.y, from.z + side.z, c, a);
            vertex(buffer, matrix, cam, from.x - side.x, from.y - side.y, from.z - side.z, c, a);
            vertex(buffer, matrix, cam, to.x - side.x, to.y - side.y, to.z - side.z, c, a);
            vertex(buffer, matrix, cam, to.x + side.x, to.y + side.y, to.z + side.z, c, a);
        }
    }

    private static void vertex(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, double x, double y, double z, float[] c, float a) {
        buffer.addVertex(matrix, (float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z)).setColor(c[0], c[1], c[2], a);
    }
}
