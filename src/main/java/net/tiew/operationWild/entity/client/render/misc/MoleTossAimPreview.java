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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.entity.animals.terrestrial.MoleEntity;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.misc.MoleToss;
import org.joml.Matrix4f;

import java.util.List;

public final class MoleTossAimPreview {

    private static final float[] PATH = {1f, 1f, 1f};
    private static final float[] OUTLINE = {0f, 0f, 0f};

    private static final double CAMERA_SKIP = 1.1;
    private static final double FADE_IN = 1.4;
    private static final double SUBSTEP = 0.18;
    private static final float PATH_WIDTH = 0.012f;
    private static final float PATH_ALPHA = 0.45f;
    private static final float[] FILL = {1f, 1f, 1f};
    private static final float OUTLINE_ALPHA = 0.85f;
    private static final float FILL_ALPHA = 0.14f;
    private static final float HIDDEN_OUTLINE_ALPHA = 0.5f;
    private static final float HIDDEN_FILL_ALPHA = 0.07f;
    private static final float EDGE_WIDTH = 0.014f;
    private static final float UNARMED_ALPHA = 0.5f;
    private static final double CELL_INFLATE = 0.002;

    private MoleTossAimPreview() {
    }

    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.options.hideGui || !OWAttackLogic.isMoleTossCharging()) return;
        if (!(mc.level.getEntity(OWAttackLogic.moleTossEntityId()) instanceof MoleEntity mole) || mole.getVehicle() != mc.player) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float charge = OWAttackLogic.moleTossFactor();
        float strength = OWAttackLogic.isMoleTossArmed() ? 1f : UNARMED_ALPHA;

        Vec3 origin = MoleToss.origin(mc.player, partialTick);
        MoleToss.Flight flight = MoleToss.simulate(mc.level, mole, mc.player, origin, MoleToss.velocity(mc.player, partialTick, charge));
        List<MoleToss.Cell> cells = flight.hitsBlock()
                ? MoleToss.tunnel(mc.level, flight.block(), flight.direction(), MoleToss.blockBudget(charge), mole.getLevel(),
                        net.tiew.operationWild.entity.attacks.OWPistePassives.has(mole, net.tiew.operationWild.entity.attacks.OWPistePassives.WIDE_GALLERY))
                : List.of();

        Vec3 cam = event.getCamera().getPosition();
        Matrix4f matrix = event.getPoseStack().last().pose();

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        BufferBuilder visible = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        drawPath(visible, matrix, cam, flight.path(), strength * PATH_ALPHA);
        drawCells(visible, matrix, cam, cells, OUTLINE, strength * OUTLINE_ALPHA, strength * FILL_ALPHA);
        upload(visible);

        RenderSystem.disableDepthTest();
        BufferBuilder hidden = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        drawCells(hidden, matrix, cam, cells, FILL, strength * HIDDEN_OUTLINE_ALPHA, strength * HIDDEN_FILL_ALPHA);
        upload(hidden);
        RenderSystem.enableDepthTest();

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void upload(BufferBuilder buffer) {
        MeshData mesh = buffer.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
    }

    private static void drawPath(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, List<Vec3> points, float strength) {
        double travelled = 0;
        double total = 0;
        for (int i = 1; i < points.size(); i++) total += points.get(i).distanceTo(points.get(i - 1));
        Vec3 previous = null;
        Vec3 previousSide = null;
        float previousAlpha = 0f;

        for (int i = 1; i < points.size(); i++) {
            Vec3 a = points.get(i - 1);
            Vec3 b = points.get(i);
            double length = a.distanceTo(b);
            int steps = Math.max(1, Mth.ceil(length / SUBSTEP));
            Vec3 direction = b.subtract(a).normalize();
            for (int s = 1; s <= steps; s++) {
                Vec3 point = a.lerp(b, s / (double) steps);
                double at = travelled + length * s / steps;
                if (at < CAMERA_SKIP) continue;
                float fadeIn = (float) Mth.clamp((at - CAMERA_SKIP) / FADE_IN, 0.0, 1.0);
                float fadeOut = (float) Mth.clamp((total - at) / 0.6 + 0.35, 0.0, 1.0);
                float alpha = strength * fadeIn * fadeOut;
                Vec3 side = direction.cross(cam.subtract(point));
                if (side.lengthSqr() < 1.0e-6) side = new Vec3(1, 0, 0);
                side = side.normalize().scale(PATH_WIDTH);
                if (previous != null) quad(buffer, matrix, cam, previous, previousSide, point, side, PATH, previousAlpha, alpha);
                previous = point;
                previousSide = side;
                previousAlpha = alpha;
            }
            travelled += length;
        }
    }

    private static void drawCells(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, List<MoleToss.Cell> cells,
                                  float[] edgeColor, float edgeAlpha, float fillAlpha) {
        for (MoleToss.Cell cell : cells) {
            if (cell.tier() == MoleToss.Tier.BLOCKED) continue;
            if (!cell.state().isAir()) drawBlock(buffer, matrix, cam, cell.pos(), edgeColor, edgeAlpha, fillAlpha);
            for (BlockPos side : cell.sides()) drawBlock(buffer, matrix, cam, side, edgeColor, edgeAlpha, fillAlpha);
        }
    }

    private static void drawBlock(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, BlockPos pos, float[] edgeColor, float edgeAlpha, float fillAlpha) {
        AABB box = new AABB(pos).inflate(CELL_INFLATE);
        boxFaces(buffer, matrix, cam, box, FILL, fillAlpha);
        boxEdges(buffer, matrix, cam, box, edgeColor, edgeAlpha);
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
        vertex(buffer, matrix, cam, new Vec3(ax, ay, az), c, a);
        vertex(buffer, matrix, cam, new Vec3(bx, by, bz), c, a);
        vertex(buffer, matrix, cam, new Vec3(cx, cy, cz), c, a);
        vertex(buffer, matrix, cam, new Vec3(dx, dy, dz), c, a);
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
            Vec3 direction = to.subtract(from).normalize();
            Vec3 middle = from.lerp(to, 0.5);
            Vec3 side = direction.cross(cam.subtract(middle));
            if (side.lengthSqr() < 1.0e-6) continue;
            side = side.normalize().scale(EDGE_WIDTH);
            quad(buffer, matrix, cam, from, side, to, side, c, a, a);
        }
    }

    private static void quad(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, Vec3 from, Vec3 fromSide, Vec3 to, Vec3 toSide,
                             float[] color, float fromAlpha, float toAlpha) {
        vertex(buffer, matrix, cam, from.add(fromSide), color, fromAlpha);
        vertex(buffer, matrix, cam, from.subtract(fromSide), color, fromAlpha);
        vertex(buffer, matrix, cam, to.subtract(toSide), color, toAlpha);
        vertex(buffer, matrix, cam, to.add(toSide), color, toAlpha);
    }

    private static void vertex(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, Vec3 point, float[] c, float a) {
        buffer.addVertex(matrix, (float) (point.x - cam.x), (float) (point.y - cam.y), (float) (point.z - cam.z)).setColor(c[0], c[1], c[2], a);
    }
}
