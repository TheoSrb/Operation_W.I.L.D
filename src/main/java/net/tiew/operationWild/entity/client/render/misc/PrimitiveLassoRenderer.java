package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.misc.PrimitiveLassoEntity;

public class PrimitiveLassoRenderer extends EntityRenderer<PrimitiveLassoEntity> {

    private static final double FLYING_RADIUS = 0.5;
    private static final double MAX_SAG = 1.1;
    private static final double FULL_WAVE_DISTANCE = 7.0;

    public PrimitiveLassoRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(PrimitiveLassoEntity lasso, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(PrimitiveLassoEntity lasso, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (!(lasso.getOwner() instanceof Player owner)) return;
        Vec3 origin = lasso.getPosition(partialTick);
        Vec3 hand = OWLassoRope.handOf(owner, partialTick, false);
        OWLassoRope rope = new OWLassoRope(owner, poseStack, buffers, origin);
        float time = lasso.tickCount + partialTick;

        Mob target = lasso.isHolding() ? lasso.getTarget() : null;
        if (target != null) {
            Vec3 center = target.getPosition(partialTick).add(0, target.getBbHeight() * PrimitiveLassoEntity.GRIP_HEIGHT, 0);
            float turn = Mth.rotLerp(partialTick, target.yBodyRotO, target.yBodyRot) * Mth.DEG_TO_RAD;
            Vec3 joint = rope.loop(center, new Vec3(Mth.cos(turn), 0, Mth.sin(turn)), new Vec3(-Mth.sin(turn), 0, Mth.cos(turn)), target.getBbWidth() * 0.5 + 0.12, true, hand);
            double slack = Math.max(0, lasso.getRope() - owner.distanceTo(target));
            double shake = lasso.isStrained() ? Mth.sin(time * 2.6f) * 0.09 : 0;
            rope.rope(hand, joint, Math.min(MAX_SAG, 0.05 + slack * 0.3), shake);
            return;
        }

        double wobble = Mth.sin(time * 0.9f) * 0.3;
        double tilt = Mth.cos(time * 0.9f) * 0.3;
        Vec3 back = hand.subtract(origin).multiply(1, 0, 1);
        back = back.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : back.normalize();
        Vec3 axisA = back.add(0, wobble, 0).normalize();
        Vec3 axisB = new Vec3(-back.z, tilt, back.x).normalize();
        Vec3 joint = rope.loop(origin, axisA, axisB, FLYING_RADIUS, false, hand);
        double reach = Math.min(1.0, hand.distanceTo(joint) / FULL_WAVE_DISTANCE);
        rope.rope(hand, joint, 0.3 * reach, Mth.sin(time * 1.3f) * 0.08 * reach);
    }

    @Override
    public ResourceLocation getTextureLocation(PrimitiveLassoEntity lasso) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
