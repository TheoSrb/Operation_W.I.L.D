package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.GrapplingHookEntity;
import net.tiew.operationWild.item.custom.GrapplingHookItem;

public class GrapplingHookRenderer extends EntityRenderer<GrapplingHookEntity> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/grappling_hook.png");
    private static final ResourceLocation ROPE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/entity/grappling_hook_rope.png");
    private static final double HALF = 0.5;
    private static final double SHANK = 0.44;
    private static final double GRIP = 0.2;
    private static final double SURFACE_GAP = 0.03;
    private static final double FLAT_LIMIT = 0.0025;
    private static final double LIGHT_REACH = 0.4;
    private static final double FULL_WAVE_DISTANCE = 7.0;

    public GrapplingHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(GrapplingHookEntity hook, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(GrapplingHookEntity hook, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (!(hook.getOwner() instanceof Player owner)) return;
        Vec3 origin = hook.getPosition(partialTick);
        Vec3 hand = OWLassoRope.handOf(owner, partialTick, false, GrapplingHookItem.carryingHand(owner) == InteractionHand.MAIN_HAND);
        Vec3 back = hand.subtract(origin);
        back = back.lengthSqr() < 1.0E-4 ? new Vec3(0, 1, 0) : back.normalize();
        light = LevelRenderer.getLightColor(hook.level(), BlockPos.containing(origin.add(back.scale(LIGHT_REACH))));
        boolean anchored = hook.isAnchored();
        Vec3 tip = Vec3.ZERO;
        Vec3 shaft = back;
        if (anchored) {
            Vec3 face = Vec3.atLowerCornerOf(hook.getFace().getNormal());
            shaft = back.subtract(face.scale(back.dot(face)));
            shaft = shaft.lengthSqr() < FLAT_LIMIT ? face.cross(new Vec3(1, 0, 0)).add(face.cross(new Vec3(0, 0, 1)).scale(0.5)).normalize() : shaft.normalize();
            tip = shaft.scale(-GRIP).add(face.scale(SURFACE_GAP));
        }

        Vec3 side = anchored ? Vec3.atLowerCornerOf(hook.getFace().getNormal()).cross(shaft) : shaft.cross(new Vec3(0, 1, 0));
        side = side.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : side.normalize();
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        plane(consumer, poseStack.last(), tip, side, shaft, light);
        plane(consumer, poseStack.last(), tip, side.cross(shaft).normalize(), shaft, light);

        Vec3 joint = origin.add(tip).add(shaft.scale(SHANK));
        double reach = Math.min(1.0, hand.distanceTo(joint) / FULL_WAVE_DISTANCE);
        float time = hook.tickCount + partialTick;
        new OWLassoRope(owner, poseStack, buffers, origin, ROPE).rope(hand, joint, anchored ? 0.02 : 0.35 * reach, anchored ? 0 : Mth.sin(time * 1.3f) * 0.08 * reach);
    }

    private static void plane(VertexConsumer consumer, PoseStack.Pose pose, Vec3 tip, Vec3 side, Vec3 back, int light) {
        Vec3 across = side.scale(HALF);
        Vec3 top = tip.add(back.scale(HALF * 2));
        vertex(consumer, pose, tip.subtract(across), 0f, 1f, light);
        vertex(consumer, pose, tip.add(across), 1f, 1f, light);
        vertex(consumer, pose, top.add(across), 1f, 0f, light);
        vertex(consumer, pose, top.subtract(across), 0f, 0f, light);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Vec3 point, float u, float v, int light) {
        consumer.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(-1).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0f, 1f, 0f);
    }

    @Override
    public ResourceLocation getTextureLocation(GrapplingHookEntity hook) {
        return TEXTURE;
    }
}
