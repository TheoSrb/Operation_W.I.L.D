package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.platform.GlStateManager;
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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.entity.animals.aquatic.OarfishEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksHandler;
import org.joml.Matrix4f;

import java.util.List;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public final class OarfishCoilRenderer {

    private static final float[] AQUA = {0.35f, 0.9f, 1f};
    private static final float[] FOAM = {0.85f, 1f, 1f};
    private static final float[] DENIED = {1f, 0.3f, 0.25f};
    private static final int RING_SEGMENTS = 48;
    private static final double VIEW_RANGE = 96.0;

    private OarfishCoilRenderer() {
    }

    public static @org.jetbrains.annotations.Nullable LivingEntity aimedAlly(Minecraft mc) {
        if (mc.player == null) return null;
        if (!(mc.player.getRootVehicle() instanceof OarfishEntity oarfish) || oarfish.getControllingPassenger() != mc.player) return null;
        if (OWAttacksHandler.getActiveSecondary(oarfish) == null
                || OWAttacksHandler.getActiveSecondary(oarfish).getId() != OWAttacksHandler.OARFISH_SECONDARY_ID) return null;
        if (oarfish.isCoiling() || oarfish.getCoilCooldown() > 0) return null;
        return oarfish.pickCoilTarget(mc.player);
    }

    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.options.hideGui) return;

        Vec3 cam = event.getCamera().getPosition();
        List<OarfishEntity> coiling = mc.level.getEntitiesOfClass(OarfishEntity.class, new AABB(cam, cam).inflate(VIEW_RANGE),
                oarfish -> oarfish.getCoilPhase() == OarfishEntity.COIL_APPROACH || oarfish.getCoilPhase() == OarfishEntity.COIL_WRAPPED);
        LivingEntity aimed = aimedAlly(mc);
        if (coiling.isEmpty() && aimed == null) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float time = (mc.level.getGameTime() + partialTick) * 0.05f;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f matrix = pose.last().pose();

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();

        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        for (OarfishEntity oarfish : coiling) {
            LivingEntity target = oarfish.getCoilTarget();
            if (target == null) continue;
            Vec3 feet = target.getPosition(partialTick);
            float[] aqua = OWSkinFx.floats(oarfish, AQUA, false);
            float[] foam = OWSkinFx.floats(oarfish, FOAM, true);
            float radius = Math.max(0.8f, target.getBbWidth() * 0.9f);
            if (oarfish.getCoilPhase() == OarfishEntity.COIL_APPROACH) {
                float pulse = 0.6f + 0.4f * Mth.sin(time * 9f);
                ring(buffer, matrix, feet.add(0, 0.06, 0), radius, 0.12f, aqua, 0.8f * pulse);
                continue;
            }
            float hold = oarfish.coilHoldProgress();
            float fade = Mth.clamp(hold * 8f, 0f, 1f);
            for (int layer = 0; layer < 3; layer++) {
                float rise = (float) Mth.frac(time * 0.6f + layer / 3.0f);
                float alpha = 0.55f * fade * Mth.sin((float) Math.PI * rise);
                ring(buffer, matrix, feet.add(0, rise * target.getBbHeight(), 0), radius * (1.15f - 0.2f * rise), 0.07f, foam, alpha);
            }
            ring(buffer, matrix, feet.add(0, 0.06, 0), radius * 1.3f, 0.16f * hold + 0.04f, aqua, 0.7f * fade);
        }

        if (aimed != null && mc.player.getRootVehicle() instanceof OarfishEntity rider) {
            boolean allowed = rider.coilBlockReason(aimed) == null;
            float pulse = 0.6f + 0.4f * Mth.sin(time * 7f);
            Vec3 feet = aimed.getPosition(partialTick).add(0, 0.06, 0);
            float radius = Math.max(0.7f, aimed.getBbWidth() * 0.8f);
            ring(buffer, matrix, feet, radius, 0.14f, allowed ? OWSkinFx.floats(rider, AQUA, false) : DENIED, 0.85f * pulse);
            if (allowed) ring(buffer, matrix, feet.add(0, aimed.getBbHeight() * 0.5, 0), radius * 1.2f, 0.06f, OWSkinFx.floats(rider, FOAM, true), 0.45f * pulse);
        }

        MeshData mesh = buffer.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        pose.popPose();
    }

    private static void ring(BufferBuilder buffer, Matrix4f matrix, Vec3 at, float radius, float width, float[] c, float a) {
        if (a <= 0.01f || radius <= 0f) return;
        float inner = Math.max(0f, radius - width * 0.5f);
        float outer = radius + width * 0.5f;
        for (int i = 0; i < RING_SEGMENTS; i++) {
            double a0 = Math.PI * 2 * i / RING_SEGMENTS;
            double a1 = Math.PI * 2 * (i + 1) / RING_SEGMENTS;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            vertex(buffer, matrix, at.x + c0 * inner, at.y, at.z + s0 * inner, c, a);
            vertex(buffer, matrix, at.x + c0 * outer, at.y, at.z + s0 * outer, c, a);
            vertex(buffer, matrix, at.x + c1 * outer, at.y, at.z + s1 * outer, c, a);
            vertex(buffer, matrix, at.x + c1 * inner, at.y, at.z + s1 * inner, c, a);
        }
    }

    private static void vertex(BufferBuilder buffer, Matrix4f matrix, double x, double y, double z, float[] c, float a) {
        buffer.addVertex(matrix, (float) x, (float) y, (float) z).setColor(c[0], c[1], c[2], a);
    }
}
