package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.SpiderCrabEntity;
import net.tiew.operationWild.networking.packets.to_server.SpiderCrabJumpPacket;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class SpiderCrabJumpClient {

    private static final int EARLY_PRESS_TICKS = 7;

    private static boolean keyHeld = false;
    private static int wantedTicks = 0;

    private SpiderCrabJumpClient() {}

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        readKey(Minecraft.getInstance());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        readKey(mc);
        if (wantedTicks <= 0) return;
        tryJump(mc);
        wantedTicks--;
    }

    private static void readKey(Minecraft mc) {
        boolean down = mc.player != null && mc.screen == null && mc.options.keyJump.isDown();
        boolean pressed = down && !keyHeld;
        keyHeld = down;
        if (!pressed) return;
        wantedTicks = EARLY_PRESS_TICKS;
        tryJump(mc);
    }

    private static void tryJump(Minecraft mc) {
        if (mc.player == null || !(mc.player.getVehicle() instanceof SpiderCrabEntity spiderCrab)
                || spiderCrab.getControllingPassenger() != mc.player || !spiderCrab.canPilotAttacks(mc.player)) {
            wantedTicks = 0;
            return;
        }
        if (!spiderCrab.canSeabedJump()) return;
        wantedTicks = 0;
        spiderCrab.launchSeabedJump(mc.player);
        PacketDistributor.sendToServer(SpiderCrabJumpPacket.INSTANCE);
    }
}
