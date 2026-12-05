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
import net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity;
import net.tiew.operationWild.gui.OWIndicationOverlay;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class KodiakForageClient {

    private static final String FISH_HINT = "kodiak_fish_hint";
    private static final String HONEY_HINT = "kodiak_honey_hint";
    private static final int HINT_TICKS = 140;
    private static final int CHECK_INTERVAL = 10;

    private KodiakForageClient() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.isPaused()) return;
        if (!(mc.player.getVehicle() instanceof KodiakEntity kodiak) || kodiak.getControllingPassenger() != mc.player) return;
        if (mc.player.tickCount % CHECK_INTERVAL != 0) return;

        if (!OWTutorialData.hasSeen(FISH_HINT) && kodiak.isInWater() && kodiak.onGround() && !kodiak.isUnderWater()) {
            OWIndicationOverlay.enqueue(Component.translatable("indication.ow.kodiak_fish"), HINT_TICKS, OWIndicationOverlay.Anchor.CENTER);
            OWTutorialData.markSeen(FISH_HINT);
        } else if (!OWTutorialData.hasSeen(HONEY_HINT) && kodiak.findHiveInFront(true) != null) {
            OWIndicationOverlay.enqueue(Component.translatable("indication.ow.kodiak_honey"), HINT_TICKS, OWIndicationOverlay.Anchor.CENTER);
            OWTutorialData.markSeen(HONEY_HINT);
        }
    }
}
