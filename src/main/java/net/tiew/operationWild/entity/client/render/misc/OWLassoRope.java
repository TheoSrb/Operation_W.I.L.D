package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.item.custom.PrimitiveLassoItem;

import java.util.ArrayList;
import java.util.List;

final class OWLassoRope {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/primitive_lasso.png");
    private static final float FIRST_PERSON_THICKNESS = 0.55f;
    private static final int ROPE_SEGMENTS = 10;
    private static final float PIXEL = 1f / 16f;
    private static final float ROPE_HALF_WIDTH = 0.5f * PIXEL;
    private static final float ROPE_V = 1f / 8f;
    private static final float KNOT_V = 4f / 8f;
    private static final float KNOT_U = 4f / 16f;
    private static final double KNOT_HALF = 1.1;
    private static final double KNOT_REACH = 0.5;

    private final Level level;
    private final PoseStack.Pose pose;
    private final MultiBufferSource buffers;
    private final Vec3 origin;
    private final float thickness;
    private final ResourceLocation texture;
    private VertexConsumer consumer;

    OWLassoRope(Player holder, PoseStack poseStack, MultiBufferSource buffers, Vec3 origin) {
        this(holder, poseStack, buffers, origin, TEXTURE);
    }

    OWLassoRope(Player holder, PoseStack poseStack, MultiBufferSource buffers, Vec3 origin, ResourceLocation texture) {
        this.texture = texture;
        this.level = holder.level();
        this.thickness = isFirstPerson(holder) ? FIRST_PERSON_THICKNESS : 1f;
        this.pose = poseStack.last();
        this.buffers = buffers;
        this.origin = origin;
    }

    private static boolean isFirstPerson(Player player) {
        Minecraft mc = Minecraft.getInstance();
        return player == mc.player && mc.options.getCameraType().isFirstPerson();
    }

    static Vec3 handOf(Player player, float partialTick, boolean raised) {
        boolean main = PrimitiveLassoItem.isUsing(player) ? player.getUsedItemHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                : PrimitiveLassoItem.carryingHand(player) == net.minecraft.world.InteractionHand.MAIN_HAND;
        return handOf(player, partialTick, raised, main);
    }

    static Vec3 handOf(Player player, float partialTick, boolean raised, boolean main) {
        int side = (player.getMainArm() == HumanoidArm.RIGHT) == main ? 1 : -1;
        Vec3 eye = player.getEyePosition(partialTick);
        if (isFirstPerson(player)) {
            Vec3 look = player.getViewVector(partialTick);
            Vec3 up = player.getUpVector(partialTick);
            Vec3 right = look.cross(up).normalize();
            return eye.add(look.scale(0.75)).add(right.scale(0.6 * side)).add(up.scale(-0.42));
        }
        float yaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot) * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        double scale = player.getScale();
        double crouch = player.isCrouching() ? -0.19 : 0;
        return raised ? eye.add(right.scale(0.36 * side * scale)).add(forward.scale(0.12 * scale)).add(0, (0.2 + crouch) * scale, 0)
                : eye.add(right.scale(0.3 * side * scale)).add(forward.scale(0.62 * scale)).add(0, (-0.35 + crouch) * scale, 0);
    }

    void rope(Vec3 from, Vec3 to, double sag, double shake) {
        List<Vec3> points = new ArrayList<>(ROPE_SEGMENTS + 1);
        for (int i = 0; i <= ROPE_SEGMENTS; i++) {
            double t = i / (double) ROPE_SEGMENTS;
            double drop = 4 * t * (1 - t);
            points.add(from.lerp(to, t).add(0, -sag * drop + shake * Math.sin(t * Math.PI * 5) * drop, 0));
        }
        this.consumer = this.buffers.getBuffer(RenderType.entityCutoutNoCull(this.texture));
        this.ribbons(points);
    }

    Vec3 loop(Vec3 center, Vec3 axisA, Vec3 axisB, double radius, boolean fitted, Vec3 toward) {
        int pixels = fitted ? Math.max(LassoLoopSprite.SIZE, (int) Math.round(radius * 2 / PIXEL)) : LassoLoopSprite.SIZE;
        double cell = radius * 2 / pixels;
        Vec3 up = axisB.cross(axisA).normalize();
        this.consumer = this.buffers.getBuffer(RenderType.entityCutoutNoCull(LassoLoopSprite.TEXTURE));
        for (int x = 0; x < pixels; x++) {
            for (int y = 0; y < pixels; y++) {
                if (LassoLoopSprite.isFilled(x, y, pixels)) this.pixel(center, axisA, axisB, up, x, y, pixels, cell);
            }
        }

        Vec3 aim = toward.subtract(center);
        double a = aim.dot(axisA);
        double b = aim.dot(axisB);
        double reach = Math.max(Math.abs(a), Math.abs(b));
        if (reach < 1.0E-4) {
            a = 1;
            reach = 1;
        }
        double half = radius - cell * 0.5;
        double limit = radius * KNOT_REACH;
        boolean alongA = Math.abs(a) >= Math.abs(b);
        double knotA = alongA ? Math.signum(a) * half : Mth.clamp(a / reach * half, -limit, limit);
        double knotB = alongA ? Mth.clamp(b / reach * half, -limit, limit) : Math.signum(b) * half;
        Vec3 knot = center.add(axisA.scale(knotA)).add(axisB.scale(knotB));
        this.consumer = this.buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.box(knot, axisA.scale(KNOT_HALF * cell), axisB.scale(KNOT_HALF * cell), up.scale(KNOT_HALF * cell));
        Vec3 out = alongA ? axisA.scale(Math.signum(a)) : axisB.scale(Math.signum(b));
        return knot.add(out.scale(KNOT_HALF * cell));
    }

    private void pixel(Vec3 center, Vec3 axisA, Vec3 axisB, Vec3 up, int x, int y, int pixels, double cell) {
        double x0 = (x - pixels * 0.5) * cell;
        double y0 = (y - pixels * 0.5) * cell;
        Vec3 a = axisA.scale(cell);
        Vec3 b = axisB.scale(cell);
        Vec3 corner = center.add(axisA.scale(x0)).add(axisB.scale(y0));
        Vec3 lift = up.scale(cell * 0.5);
        float u = (LassoLoopSprite.source(x, pixels) + 0.5f) / LassoLoopSprite.SIZE;
        float v = (LassoLoopSprite.source(y, pixels) + 0.5f) / LassoLoopSprite.SIZE;
        int light = this.lightAt(corner);
        Vec3 top = corner.add(lift);
        Vec3 bottom = corner.subtract(lift);
        this.quad(top, a, b, up, u, v, u, v, light);
        this.quad(bottom, a, b, up.scale(-1), u, v, u, v, light);
        Vec3 height = lift.scale(2);
        if (!LassoLoopSprite.isFilled(x - 1, y, pixels)) this.quad(bottom, b, height, axisA.scale(-1), u, v, u, v, light);
        if (!LassoLoopSprite.isFilled(x + 1, y, pixels)) this.quad(bottom.add(a), b, height, axisA, u, v, u, v, light);
        if (!LassoLoopSprite.isFilled(x, y - 1, pixels)) this.quad(bottom, a, height, axisB.scale(-1), u, v, u, v, light);
        if (!LassoLoopSprite.isFilled(x, y + 1, pixels)) this.quad(bottom.add(b), a, height, axisB, u, v, u, v, light);
    }

    private void box(Vec3 center, Vec3 a, Vec3 b, Vec3 c) {
        int light = this.lightAt(center);
        this.side(center, a, b, c, light);
        this.side(center, a, b, c.scale(-1), light);
        this.side(center, b, c, a, light);
        this.side(center, b, c, a.scale(-1), light);
        this.side(center, a, c, b, light);
        this.side(center, a, c, b.scale(-1), light);
    }

    private void side(Vec3 center, Vec3 a, Vec3 b, Vec3 out, int light) {
        this.quad(center.add(out).subtract(a).subtract(b), a.scale(2), b.scale(2), out.normalize(), 0f, 1f, KNOT_U, KNOT_V, light);
    }

    private void quad(Vec3 corner, Vec3 a, Vec3 b, Vec3 normal, float u0, float v0, float u1, float v1, int light) {
        this.vertex(corner, u0, v0, normal, light);
        this.vertex(corner.add(a), u1, v0, normal, light);
        this.vertex(corner.add(a).add(b), u1, v1, normal, light);
        this.vertex(corner.add(b), u0, v1, normal, light);
    }

    private void ribbons(List<Vec3> points) {
        float half = ROPE_HALF_WIDTH * this.thickness;
        float travelled = 0;
        for (int i = 0; i < points.size() - 1; i++) {
            Vec3 a = points.get(i);
            Vec3 b = points.get(i + 1);
            Vec3 way = b.subtract(a);
            float length = (float) way.length();
            if (length < 1.0E-5f) continue;
            Vec3 side = sideOf(way);
            Vec3 top = side.cross(way.normalize());
            float next = travelled + length / this.thickness;
            this.ribbon(a, b, side.add(top).normalize().scale(half), top, travelled, next);
            this.ribbon(a, b, side.subtract(top).normalize().scale(half), top, travelled, next);
            travelled = next;
        }
    }

    private void ribbon(Vec3 a, Vec3 b, Vec3 across, Vec3 normal, float u0, float u1) {
        int lightA = this.lightAt(a);
        int lightB = this.lightAt(b);
        this.vertex(a.add(across), u0, 0f, normal, lightA);
        this.vertex(b.add(across), u1, 0f, normal, lightB);
        this.vertex(b.subtract(across), u1, ROPE_V, normal, lightB);
        this.vertex(a.subtract(across), u0, ROPE_V, normal, lightA);
    }

    private static Vec3 sideOf(Vec3 way) {
        Vec3 side = way.cross(new Vec3(0, 1, 0));
        return side.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : side.normalize();
    }

    private int lightAt(Vec3 point) {
        return LevelRenderer.getLightColor(this.level, BlockPos.containing(point));
    }

    private void vertex(Vec3 point, float u, float v, Vec3 normal, int light) {
        this.consumer.addVertex(this.pose, (float) (point.x - this.origin.x), (float) (point.y - this.origin.y), (float) (point.z - this.origin.z))
                .setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(this.pose, (float) normal.x, (float) normal.y, (float) normal.z);
    }
}
