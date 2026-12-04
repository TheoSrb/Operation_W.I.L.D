package net.tiew.operationWild.entity.client.model;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.client.render.OWEntityRenderer;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWStepTracker {
    private static final float MAX_FRAME_ADVANCE = 1.5f;
    private static long frame;

    private OWStepTracker() {}

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Pre event) {
        frame++;
    }

    public static float begin(OWEntity entity, float limbSwing, float ageInTicks) {
        boolean live = !OWEntityRenderer.SUPPRESS_INFO_IN_GUI
                && !Minecraft.getInstance().isPaused()
                && entity.stepFrame != frame;
        entity.stepLive = live;
        if (!live) return limbSwing;
        entity.stepFrame = frame;
        entity.stepClockMs = (long) (ageInTicks * 50f);
        float prev = entity.stepPrevLimbSwing;
        if (Float.isNaN(prev) || limbSwing < prev || limbSwing - prev > MAX_FRAME_ADVANCE) return limbSwing;
        return prev;
    }

    public static void end(OWEntity entity, float limbSwing) {
        if (entity.stepLive) entity.stepPrevLimbSwing = limbSwing;
    }
}
