package net.tiew.operationWild.entity.client.render.misc;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.item.custom.PrimitiveLassoItem;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class LassoWhirlRenderer {

    public static final float TURN_PER_TICK = 0.62f;

    private static final double VIEW_RANGE_SQR = 64.0 * 64.0;
    private static final double MIN_RADIUS = 0.3;
    private static final double EXTRA_RADIUS = 0.3;
    private static final double ORBIT = 0.32;

    private LassoWhirlRenderer() {}

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        Vec3 camera = event.getCamera().getPosition();
        for (Player player : mc.level.players()) {
            if (player.isSpectator() || player.distanceToSqr(camera) > VIEW_RANGE_SQR || !PrimitiveLassoItem.isWhirling(player)) continue;
            whirl(mc, player, event.getPartialTick().getGameTimeDeltaPartialTick(false), event.getPoseStack(), camera);
        }
    }

    private static void whirl(Minecraft mc, Player player, float partialTick, PoseStack poseStack, Vec3 camera) {
        float ticks = player.getTicksUsingItem() + partialTick;
        float opening = Mth.clamp(ticks / PrimitiveLassoItem.MIN_WHIRL_TICKS, 0f, 1f);
        double radius = MIN_RADIUS * opening + EXTRA_RADIUS * PrimitiveLassoItem.power(ticks);
        double angle = ticks * TURN_PER_TICK;
        Vec3 swing = new Vec3(Math.cos(angle), 0.12 * Math.sin(angle), Math.sin(angle));

        boolean firstPerson = player == mc.player && mc.options.getCameraType().isFirstPerson();
        Vec3 hand = OWLassoRope.handOf(player, partialTick, true);
        Vec3 center;
        if (firstPerson) {
            Vec3 look = player.getViewVector(partialTick);
            Vec3 up = player.getUpVector(partialTick);
            center = player.getEyePosition(partialTick).add(look.scale(2.1)).add(up.scale(1.05));
        } else {
            center = hand.add(0, 0.62 * player.getScale(), 0);
        }
        center = center.add(swing.scale(ORBIT * opening));

        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        OWLassoRope rope = new OWLassoRope(player, poseStack, buffers, camera);
        Vec3 axisA = new Vec3(Math.cos(angle), 0.18 * Math.sin(angle), Math.sin(angle)).normalize();
        Vec3 axisB = new Vec3(-Math.sin(angle), 0.18 * Math.cos(angle), Math.cos(angle)).normalize();
        Vec3 joint = rope.loop(center, axisA, axisB, Math.max(0.08, radius), false, center.subtract(axisA));
        rope.rope(hand, joint, -0.12, 0);
        buffers.endBatch();
    }
}
