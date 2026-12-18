package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.entity.OWCarriedCompanions;
import net.tiew.operationWild.entity.animals.terrestrial.FennecEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Fennec;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;

import java.util.List;

public final class FennecHearingRenderer {

    private static final float[] SAND = {0.93f, 0.8f, 0.55f};
    private static final int RING_SEGMENTS = 128;
    private static final double RING_WIDTH = 0.35;
    private static final float RING_ALPHA = 0.55f;
    private static final float ECHO_ALPHA = 0.18f;
    private static final int ECHO_PERIOD_TICKS = 60;
    private static final int ECHO_TICKS = 24;
    private static final int MIN_LIGHT = 11;
    private static final int MAX_REVEALED = 160;

    private FennecHearingRenderer() {
    }

    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        FennecEntity fennec = listeningFennec(mc.player);
        if (fennec == null) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double radius = fennec.hearingRadius();
        float reveal = revealProgress(fennec, partialTick);
        Vec3 center = mc.player.getPosition(partialTick);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = new PoseStack();

        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.mul(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        try {
            drawRings(fennec, poseStack.last().pose(), cam, center, radius, reveal, partialTick);
            revealEntities(mc, fennec, poseStack, cam, center, radius * reveal, partialTick);
        } finally {
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
    }

    private static @Nullable FennecEntity listeningFennec(Player player) {
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof FennecEntity fennec && fennec.isHearing()) return fennec;
        }
        return OWCarriedCompanions.getAway(player) instanceof FennecEntity fennec && fennec.isHearing() ? fennec : null;
    }

    private static float revealProgress(FennecEntity fennec, float partialTick) {
        if (fennec.hearingPulseTicks < 0) return 1f;
        float t = Mth.clamp((fennec.hearingPulseTicks + partialTick) / Fennec.HEARING_PULSE_TICKS, 0f, 1f);
        return 1f - (1f - t) * (1f - t);
    }

    private static void revealEntities(Minecraft mc, FennecEntity fennec, PoseStack poseStack, Vec3 cam, Vec3 center, double radius, float partialTick) {
        if (radius < 0.5) return;
        AABB area = new AABB(center, center).inflate(radius);
        List<Entity> heard = mc.level.getEntities(mc.player, area, entity -> isHeard(mc, fennec, entity, center, radius));
        if (heard.isEmpty()) return;

        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        dispatcher.setRenderShadow(false);
        try {
            int count = 0;
            for (Entity entity : heard) {
                if (++count > MAX_REVEALED) break;
                double x = Mth.lerp(partialTick, entity.xOld, entity.getX()) - cam.x;
                double y = Mth.lerp(partialTick, entity.yOld, entity.getY()) - cam.y;
                double z = Mth.lerp(partialTick, entity.zOld, entity.getZ()) - cam.z;
                float yaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
                dispatcher.render(entity, x, y, z, yaw, partialTick, poseStack, buffers, boostedLight(dispatcher, entity, partialTick));
            }
            buffers.endBatch();
        } finally {
            dispatcher.setRenderShadow(mc.options.entityShadows().get());
        }
    }

    private static boolean isHeard(Minecraft mc, FennecEntity fennec, Entity entity, Vec3 center, double radius) {
        if (entity == fennec || entity.isRemoved() || entity.isInvisible() || entity.isSpectator()) return false;
        if (!(entity instanceof LivingEntity) && !(entity instanceof ItemEntity)) return false;
        if (entity.getVehicle() == mc.player || entity == mc.player.getVehicle()) return false;
        if (entity instanceof LivingEntity living && !living.isAlive()) return false;
        return entity.position().distanceToSqr(center) <= radius * radius;
    }

    private static int boostedLight(EntityRenderDispatcher dispatcher, Entity entity, float partialTick) {
        int packed = dispatcher.getPackedLightCoords(entity, partialTick);
        int block = Math.max(LightTexture.block(packed), MIN_LIGHT);
        int sky = Math.max(LightTexture.sky(packed), MIN_LIGHT);
        return LightTexture.pack(block, sky);
    }

    private static void drawRings(FennecEntity fennec, Matrix4f matrix, Vec3 cam, Vec3 center, double radius, float reveal, float partialTick) {
        boolean pulsing = fennec.hearingPulseTicks >= 0;
        float echoAge = (fennec.tickCount + partialTick) % ECHO_PERIOD_TICKS;
        boolean echoing = !pulsing && echoAge < ECHO_TICKS;
        if (!pulsing && !echoing) return;

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        if (pulsing) {
            ring(buffer, matrix, cam, center.add(0, 0.05, 0), radius * reveal, RING_ALPHA * (1f - reveal * 0.7f));
            ring(buffer, matrix, cam, center.add(0, 0.05, 0), radius * reveal * 0.6, RING_ALPHA * 0.5f * (1f - reveal));
        } else {
            float t = echoAge / ECHO_TICKS;
            ring(buffer, matrix, cam, center.add(0, 0.05, 0), radius * (0.15 + 0.85 * t), ECHO_ALPHA * (1f - t));
        }

        MeshData mesh = buffer.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void ring(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, Vec3 center, double radius, float alpha) {
        if (radius < 0.3 || alpha <= 0.01f) return;
        double inner = Math.max(0, radius - RING_WIDTH);
        for (int i = 0; i < RING_SEGMENTS; i++) {
            double a0 = Math.PI * 2 * i / RING_SEGMENTS;
            double a1 = Math.PI * 2 * (i + 1) / RING_SEGMENTS;
            vertex(buffer, matrix, cam, center.add(Math.cos(a0) * inner, 0, Math.sin(a0) * inner), 0f);
            vertex(buffer, matrix, cam, center.add(Math.cos(a1) * inner, 0, Math.sin(a1) * inner), 0f);
            vertex(buffer, matrix, cam, center.add(Math.cos(a1) * radius, 0, Math.sin(a1) * radius), alpha);
            vertex(buffer, matrix, cam, center.add(Math.cos(a0) * radius, 0, Math.sin(a0) * radius), alpha);
        }
    }

    private static void vertex(BufferBuilder buffer, Matrix4f matrix, Vec3 cam, Vec3 point, float alpha) {
        buffer.addVertex(matrix, (float) (point.x - cam.x), (float) (point.y - cam.y), (float) (point.z - cam.z))
                .setColor(SAND[0], SAND[1], SAND[2], alpha);
    }
}
