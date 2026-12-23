package net.tiew.operationWild.client.cinematic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.cinematic.OWCinematic;
import net.tiew.operationWild.cinematic.OWCinematicPath;
import net.tiew.operationWild.cinematic.OWLookTarget;
import net.tiew.operationWild.core.OWKeysBinding;

import java.util.Locale;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWCinematicEditorRenderer {

    private static final int MAX_POINTS = 1200;
    private static final double POINTS_PER_SECOND = 20.0;
    private static final int SLOW = 0x4FC3FF;
    private static final int MEDIUM = 0xFFE066;
    private static final int FAST = 0xFF5A4F;
    private static final float FRUSTUM = 0.45f;

    private OWCinematicEditorRenderer() {
    }

    private static boolean isVisible() {
        return OWCinematicEditor.draft() != null && !OWCinematicPlayer.isActive();
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || !isVisible() || OWCinematicEditor.path() == null) return;
        Minecraft mc = Minecraft.getInstance();
        OWCinematicPath path = OWCinematicEditor.path();
        OWCinematic draft = OWCinematicEditor.draft();
        Vec3 eye = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());

        int count = (int) Mth.clamp(path.duration() * POINTS_PER_SECOND, 2, MAX_POINTS);
        double fastest = 0.001;
        for (int i = 0; i <= count; i++) fastest = Math.max(fastest, path.speed(path.duration() * i / count));
        Vec3 previous = path.position(0);
        for (int i = 1; i <= count; i++) {
            double time = path.duration() * i / count;
            Vec3 point = path.position(time);
            boolean jump = crossesCut(draft, path, path.duration() * (i - 1) / count, time);
            if (!jump) line(pose, lines, previous.subtract(eye), point.subtract(eye), speedColor(path.speed(time) / fastest));
            previous = point;
        }
        for (int second = 1; second < path.duration(); second++) {
            Vec3 point = path.position(second).subtract(eye);
            line(pose, lines, point.add(0, -0.08, 0), point.add(0, 0.08, 0), 0xFFFFFF);
        }
        for (int i = 0; i < path.size(); i++) {
            OWCinematicPath.Pose at = path.sample(path.keyframeTime(i), OWCinematicEditorRenderer::previewTarget);
            Vec3 center = draft.keyframes().get(i).position().subtract(eye);
            frustum(pose, lines, center, at.yaw(), at.pitch(), at.roll());
            if (at.target() != null) line(pose, lines, center, at.target().subtract(eye), 0x9B8CFF);
        }
        buffers.endBatch(RenderType.lines());

        for (int i = 0; i < path.size(); i++) {
            Vec3 position = draft.keyframes().get(i).position();
            float scale = 0.02f * (float) Math.max(1.0, position.distanceTo(eye) / 8.0);
            String label = (i + 1) + "  " + String.format(Locale.ROOT, "%.1f s", path.keyframeTime(i));
            DebugRenderer.renderFloatingText(pose, buffers, label, position.x, position.y + 0.35 + scale * 10.0, position.z, 0xFFFFFFFF, scale, true, 0f, true);
        }
        buffers.endBatch();
    }

    private static Vec3 previewTarget(OWLookTarget target) {
        return target.kind() == OWLookTarget.Kind.POINT ? target.point() : null;
    }

    private static boolean crossesCut(OWCinematic draft, OWCinematicPath path, double from, double to) {
        for (int i = 1; i < path.size(); i++) {
            if (draft.keyframes().get(i).timing().cut() && path.keyframeTime(i) > from && path.keyframeTime(i) <= to) return true;
        }
        return false;
    }

    private static int speedColor(double ratio) {
        return ratio < 0.5 ? mix(SLOW, MEDIUM, ratio * 2.0) : mix(MEDIUM, FAST, ratio * 2.0 - 1.0);
    }

    private static int mix(int from, int to, double t) {
        int red = (int) Mth.lerp(t, from >> 16 & 255, to >> 16 & 255);
        int green = (int) Mth.lerp(t, from >> 8 & 255, to >> 8 & 255);
        int blue = (int) Mth.lerp(t, from & 255, to & 255);
        return red << 16 | green << 8 | blue;
    }

    private static void frustum(PoseStack pose, VertexConsumer lines, Vec3 center, float yaw, float pitch, float roll) {
        Vec3 forward = Vec3.directionFromRotation(pitch, yaw);
        Vec3 right = Vec3.directionFromRotation(0f, yaw + 90f);
        Vec3 up = right.cross(forward);
        double angle = roll * Mth.DEG_TO_RAD;
        Vec3 side = right.scale(Math.cos(angle)).add(up.scale(-Math.sin(angle))).scale(FRUSTUM * 0.62);
        Vec3 top = up.scale(Math.cos(angle)).add(right.scale(Math.sin(angle))).scale(FRUSTUM * 0.36);
        Vec3 front = center.add(forward.scale(FRUSTUM));
        Vec3[] corners = {front.add(side).add(top), front.subtract(side).add(top), front.subtract(side).subtract(top), front.add(side).subtract(top)};
        for (int i = 0; i < 4; i++) {
            line(pose, lines, center, corners[i], 0xFFFFFF);
            line(pose, lines, corners[i], corners[(i + 1) % 4], 0xFFFFFF);
        }
        line(pose, lines, front.add(top), front.add(top.scale(1.6)), 0xFFE066);
    }

    private static void line(PoseStack pose, VertexConsumer lines, Vec3 from, Vec3 to, int color) {
        Vec3 normal = to.subtract(from);
        if (normal.lengthSqr() < 1.0E-10) return;
        normal = normal.normalize();
        PoseStack.Pose last = pose.last();
        lines.addVertex(last, (float) from.x, (float) from.y, (float) from.z).setColor(0xFF000000 | color)
                .setNormal(last, (float) normal.x, (float) normal.y, (float) normal.z);
        lines.addVertex(last, (float) to.x, (float) to.y, (float) to.z).setColor(0xFF000000 | color)
                .setNormal(last, (float) normal.x, (float) normal.y, (float) normal.z);
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!isVisible()) return;
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics graphics = event.getGuiGraphics();
        OWCinematic draft = OWCinematicEditor.draft();
        double duration = OWCinematicEditor.path() == null ? 0.0 : OWCinematicEditor.path().duration() / draft.settings().speed();
        String[] rows = {
                "Cinématique : " + draft.name(),
                String.format(Locale.ROOT, "%d images-clés, %.1f s", draft.keyframes().size(), duration),
                "[" + OWKeysBinding.OW_CINEMATIC_ADD.getTranslatedKeyMessage().getString() + "] ajouter   ["
                        + OWKeysBinding.OW_CINEMATIC_PLAY.getTranslatedKeyMessage().getString() + "] lire"
        };
        int width = 0;
        for (String row : rows) width = Math.max(width, mc.font.width(row));
        graphics.fill(4, 4, 14 + width, 12 + rows.length * 11, 0x90000000);
        for (int i = 0; i < rows.length; i++) graphics.drawString(mc.font, rows[i], 9, 9 + i * 11, i == 0 ? 0xFFE066 : 0xE6E1D6, true);
    }
}
