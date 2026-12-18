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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.entity.animals.terrestrial.FennecEntity;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.misc.FennecPounce;
import org.joml.Matrix4f;

public final class FennecPounceAimPreview {

    private static final float[] DOTS = {1f, 0.93f, 0.72f};
    private static final float[] TARGET = {0.93f, 0.8f, 0.55f};
    private static final float DOTS_ALPHA = 0.85f;

    private static final float EDGE_WIDTH = 0.016f;
    private static final float TARGET_ALPHA = 0.85f;
    private static final float UNARMED_ALPHA = 0.5f;
    private static final double MARK_SIZE = 0.22;

    private FennecPounceAimPreview() {
    }

    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.options.hideGui || !OWAttackLogic.isFennecPounceCharging()) return;
        if (!(mc.level.getEntity(OWAttackLogic.fennecPounceEntityId()) instanceof FennecEntity fennec) || fennec.getVehicle() != mc.player) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float charge = OWAttackLogic.fennecPounceFactor();
        float strength = OWAttackLogic.isFennecPounceArmed() ? 1f : UNARMED_ALPHA;

        Vec3 origin = FennecPounce.origin(mc.player, partialTick);
        FennecPounce.Flight flight = FennecPounce.simulate(mc.level, fennec, mc.player, origin, FennecPounce.velocity(mc.player, partialTick, charge));

        Vec3 cam = event.getCamera().getPosition();
        Matrix4f matrix = event.getPoseStack().last().pose();

        OWAimDots.draw(event, flight.path(), DOTS, strength * DOTS_ALPHA);

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        if (flight.hitsEntity()) {
            AABB box = flight.entity().getBoundingBox().move(flight.entity().getPosition(partialTick).subtract(flight.entity().position()));
            boxEdges(buffer, matrix, cam, box.inflate(0.05), TARGET, strength * TARGET_ALPHA);
        } else if (flight.block() != null) {
            cross(buffer, matrix, cam, flight.end(), strength * TARGET_ALPHA * 0.7f);
        }
        MeshData mesh = buffer.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void cross(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, Vec3 at, float alpha) {
        Vec3[][] arms = {
                {at.add(-MARK_SIZE, 0, -MARK_SIZE), at.add(MARK_SIZE, 0, MARK_SIZE)},
                {at.add(-MARK_SIZE, 0, MARK_SIZE), at.add(MARK_SIZE, 0, -MARK_SIZE)}};
        for (Vec3[] arm : arms) edge(buffer, matrix, cam, arm[0], arm[1], TARGET, alpha);
    }

    private static void boxEdges(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, AABB box, float[] c, float a) {
        Vec3[] corners = {
                new Vec3(box.minX, box.minY, box.minZ), new Vec3(box.maxX, box.minY, box.minZ),
                new Vec3(box.maxX, box.minY, box.maxZ), new Vec3(box.minX, box.minY, box.maxZ),
                new Vec3(box.minX, box.maxY, box.minZ), new Vec3(box.maxX, box.maxY, box.minZ),
                new Vec3(box.maxX, box.maxY, box.maxZ), new Vec3(box.minX, box.maxY, box.maxZ)};
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        for (int[] e : edges) edge(buffer, matrix, cam, corners[e[0]], corners[e[1]], c, a);
    }

    private static void edge(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, Vec3 from, Vec3 to, float[] c, float a) {
        Vec3 direction = to.subtract(from).normalize();
        Vec3 side = direction.cross(cam.subtract(from.lerp(to, 0.5)));
        if (side.lengthSqr() < 1.0e-6) return;
        side = side.normalize().scale(EDGE_WIDTH);
        quad(buffer, matrix, cam, from, side, to, side, c, a, a);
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
