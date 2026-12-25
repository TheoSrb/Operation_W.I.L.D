package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineBeamRenderer;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.misc.SubmarineClient;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWSubmarineClientEvents {

    private static float fogBlend = 0.0f;
    private static float fogBoost = 1.0f;

    private OWSubmarineClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Submarine submarine = player != null && player.getVehicle() instanceof Submarine s ? s : null;

        if (submarine == null || submarine.getControllingPassenger() != player) {
            SubmarineClient.releaseMoveSound();
        }

        float target = submarine != null && SubmarineBeamRenderer.intensity(submarine, 1.0f) > 0.0f ? 1.0f : 0.0f;
        if (submarine != null) fogBoost = submarine.getFogBoost();
        fogBlend += (target - fogBlend) * 0.06f;
        if (fogBlend < 0.001f) fogBlend = 0.0f;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (fogBlend <= 0.0f) return;
        if (event.getCamera().getFluidInCamera() != FogType.WATER) return;
        float factor = 1.0f + (fogBoost - 1.0f) * fogBlend;
        event.setFarPlaneDistance(event.getFarPlaneDistance() * factor);
        event.setCanceled(true);
    }
}
