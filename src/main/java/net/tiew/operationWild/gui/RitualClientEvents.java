package net.tiew.operationWild.gui;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.tiew.operationWild.OperationWild;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class RitualClientEvents {

    private RitualClientEvents() {}

    @SubscribeEvent
    public static void onSelectMusic(SelectMusicEvent event) {
        if (ClientRitualState.active) event.overrideMusic(null);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (ClientRitualState.active) {
            RitualMusicInstance.update(ClientRitualState.phase);
            RitualMusicInstance.onCombatLoopTick();
        } else {
            RitualMusicInstance.stopAll();
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientRitualState.reset();
        RitualMusicInstance.stopAll();
    }
}
