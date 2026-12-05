package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWTutorialData;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.gui.OWIndicationOverlay;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class CrocodileAmbushClient {

    private static final String AMBUSH_HINT = "crocodile_ambush_hint";
    private static final int HINT_TICKS = 160;
    private static final int CHECK_INTERVAL = 10;
    private static final int WATER_TICKS_BEFORE_HINT = 40;

    private static int waterTicks = 0;

    private CrocodileAmbushClient() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.isPaused()) return;
        if (!(mc.player.getVehicle() instanceof CrocodileEntity croc) || croc.getControllingPassenger() != mc.player
                || !croc.isTame() || !croc.isInWater() || croc.isGrabbing()) {
            waterTicks = 0;
            return;
        }
        waterTicks++;
        if (mc.player.tickCount % CHECK_INTERVAL != 0 || waterTicks < WATER_TICKS_BEFORE_HINT) return;
        if (OWTutorialData.hasSeen(AMBUSH_HINT)) return;

        OWIndicationOverlay.enqueue(Component.translatable("indication.ow.crocodile_ambush"), HINT_TICKS, OWIndicationOverlay.Anchor.CENTER);
        OWTutorialData.markSeen(AMBUSH_HINT);
    }
}
