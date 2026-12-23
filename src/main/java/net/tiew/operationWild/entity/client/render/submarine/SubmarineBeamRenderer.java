package net.tiew.operationWild.entity.client.render.submarine;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.misc.SubmarineLamp;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class SubmarineBeamRenderer {

    private SubmarineBeamRenderer() {
    }

    public static float intensity(Submarine submarine, float partialTick) {
        float power = submarine.getLightPower(partialTick);
        if (power <= 0.0f || !submarine.isBeyondMaxDepth()) return power;
        float time = submarine.tickCount + partialTick + submarine.getId() * 17.0f;
        return power * (0.86f + 0.14f * Mth.sin(time * 0.12f));
    }

    public static void render(Submarine submarine, float partialTick, PoseStack poseStack, MultiBufferSource buffers) {
        float power = intensity(submarine, partialTick);
        if (power <= 0.0f) return;

        Minecraft mc = Minecraft.getInstance();
        boolean pilotView = submarine.getControllingPassenger() == mc.player && mc.options.getCameraType().isFirstPerson();
        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 cameraPos = camera.getPosition();

        int rgb = submarine.getLightColor(partialTick);
        float r = ((rgb >> 16) & 0xFF) / 255.0f;
        float g = ((rgb >> 8) & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;

        Vec3 base = submarine.getPosition(partialTick);
        VertexConsumer consumer = buffers.getBuffer(SubmarineRenderTypes.BEAM);
        Matrix4f matrix = poseStack.last().pose();

        for (SubmarineLamp lamp : submarine.getLamps()) {
            Vec3 origin = submarine.getLampWorldPosition(lamp, partialTick);
            Vec3 dir = submarine.getLampDirection(lamp, partialTick);
            Vec3 toCam = cameraPos.subtract(origin);
            Vec3 local = origin.subtract(base).add(toCam.normalize().scale(0.3 + lamp.radius()));
            float glareFade = Mth.clamp(((float) toCam.length() - 1.0f) / 2.5f, 0.0f, 1.0f);
            if (!pilotView && glareFade > 0.0f) {
                Vec3 toCamera = cameraPos.subtract(origin).normalize();
                float facing = (float) Math.max(0.0, dir.dot(toCamera));
                float glare = facing * (0.35f + 0.65f * facing) * power;
                drawGlare(consumer, matrix, camera, local, 0.16f + lamp.radius() * 1.3f + facing * 0.35f,
                        r * 0.8f + 0.2f, g * 0.8f + 0.2f, b * 0.8f + 0.2f, 0.85f * glare * glareFade);
            }
        }
    }

    private static void drawGlare(VertexConsumer consumer, Matrix4f matrix, Camera camera, Vec3 center, float radius,
                                  float r, float g, float b, float alpha) {
        if (alpha <= 0.01f) return;
        Vector3f left = camera.getLeftVector();
        Vector3f up = camera.getUpVector();
        int segments = 16;
        float cx = (float) center.x;
        float cy = (float) center.y;
        float cz = (float) center.z;
        for (int ring = 0; ring < 2; ring++) {
            float inner = ring == 0 ? 0.0f : radius * 0.35f;
            float outer = ring == 0 ? radius * 0.35f : radius;
            float aInner = ring == 0 ? alpha : alpha * 0.55f;
            float aOuter = ring == 0 ? alpha * 0.55f : 0.0f;
            for (int i = 0; i < segments; i++) {
                float a1 = Mth.TWO_PI * i / segments;
                float a2 = Mth.TWO_PI * (i + 1) / segments;
                float c1 = Mth.cos(a1), s1 = Mth.sin(a1), c2 = Mth.cos(a2), s2 = Mth.sin(a2);
                glareVertex(consumer, matrix, cx, cy, cz, left, up, inner * c1, inner * s1, r, g, b, aInner);
                glareVertex(consumer, matrix, cx, cy, cz, left, up, outer * c1, outer * s1, r, g, b, aOuter);
                glareVertex(consumer, matrix, cx, cy, cz, left, up, outer * c2, outer * s2, r, g, b, aOuter);
                glareVertex(consumer, matrix, cx, cy, cz, left, up, inner * c2, inner * s2, r, g, b, aInner);
            }
        }
    }

    private static void glareVertex(VertexConsumer consumer, Matrix4f matrix, float cx, float cy, float cz,
                                    Vector3f left, Vector3f up, float dx, float dy, float r, float g, float b, float a) {
        float x = cx + left.x() * dx + up.x() * dy;
        float y = cy + left.y() * dx + up.y() * dy;
        float z = cz + left.z() * dx + up.z() * dy;
        consumer.addVertex(matrix, x, y, z).setColor(r, g, b, a);
    }
}
