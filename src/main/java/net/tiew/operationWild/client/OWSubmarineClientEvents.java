package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWKeysBinding;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineBeamRenderer;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.misc.SubmarineClient;
import net.tiew.operationWild.event.ClientEvents;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.ClientPressedRightClick;
import net.tiew.operationWild.networking.packets.to_server.SeaTitanArmPacket;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWSubmarineClientEvents {

    private static float fogBlend = 0.0f;
    private static float fogBoost = 1.0f;

    private static final int EXIT_HOLD_TICKS = 10;
    private static int sneakTicks = 0;
    private static boolean aboardTitan = false;
    private static boolean leftArmHeld = false;
    private static boolean rightArmHeld = false;

    private OWSubmarineClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Submarine submarine = player != null && player.getVehicle() instanceof Submarine s ? s : null;

        boolean boarded = submarine instanceof SeaTitanEntity;
        if (boarded && !aboardTitan) {
            mc.gui.setOverlayMessage(Component.translatable(lightsShareExitKey(mc) ? "submarine.seatitan.boarding.shared" : "submarine.seatitan.boarding",
                    OWKeysBinding.OW_SEATITAN_LIGHTS.getTranslatedKeyMessage(), mc.options.keyShift.getTranslatedKeyMessage()), false);
        }
        aboardTitan = boarded;
        releaseIdleArms(mc);
        tickLightsKey(mc);

        if (submarine == null || submarine.getControllingPassenger() != player) {
            SubmarineClient.releaseMoveSound();
        }

        float target = submarine != null && SubmarineBeamRenderer.intensity(submarine, 1.0f) > 0.0f ? 1.0f : 0.0f;
        if (submarine != null) fogBoost = submarine.getFogBoost();
        fogBlend += (target - fogBlend) * 0.06f;
        if (fogBlend < 0.001f) fogBlend = 0.0f;
    }

    private static boolean lightsShareExitKey(Minecraft mc) {
        return OWKeysBinding.OW_SEATITAN_LIGHTS.getKey().equals(mc.options.keyShift.getKey());
    }

    private static void tickLightsKey(Minecraft mc) {
        boolean pressed = false;
        while (OWKeysBinding.OW_SEATITAN_LIGHTS.consumeClick()) pressed = true;
        if (pressed && mc.screen == null && isPilotingTitan(mc.player) && !lightsShareExitKey(mc)) toggleLights();
    }

    private static void toggleLights() {
        OWNetworkHandler.sendToServer(new ClientPressedRightClick());
    }

    public static void pressArm(boolean right) {
        if (right) rightArmHeld = true;
        else leftArmHeld = true;
        OWNetworkHandler.sendToServer(new SeaTitanArmPacket(right, true));
    }

    private static void releaseIdleArms(Minecraft mc) {
        boolean free = mc.screen != null || !isPilotingTitan(mc.player);
        if (leftArmHeld && (free || !mc.mouseHandler.isLeftPressed())) {
            leftArmHeld = false;
            releaseArm(mc, false);
        }
        if (rightArmHeld && (free || !mc.mouseHandler.isRightPressed())) {
            rightArmHeld = false;
            releaseArm(mc, true);
        }
    }

    private static void releaseArm(Minecraft mc, boolean right) {
        if (mc.getConnection() != null) OWNetworkHandler.sendToServer(new SeaTitanArmPacket(right, false));
    }

    private static boolean isPilotingTitan(Player player) {
        return player != null && player.getVehicle() instanceof SeaTitanEntity titan && titan.getControllingPassenger() == player;
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (OWSquidTerror.isHeld()) {
            event.getInput().shiftKeyDown = false;
            sneakTicks = 0;
            return;
        }
        if (!isPilotingTitan(event.getEntity()) || !lightsShareExitKey(Minecraft.getInstance())) {
            sneakTicks = 0;
            return;
        }
        if (event.getInput().shiftKeyDown) {
            event.getInput().shiftKeyDown = ++sneakTicks >= EXIT_HOLD_TICKS;
            return;
        }
        if (sneakTicks > 0 && sneakTicks < EXIT_HOLD_TICKS && Minecraft.getInstance().screen == null) {
            toggleLights();
        }
        sneakTicks = 0;
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (!isPilotingTitan(mc.player) || !event.isAttack() && !(event.isUseItem() && ClientEvents.canUseRightClick(mc))) return;
        event.setCanceled(true);
        event.setSwingHand(false);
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
