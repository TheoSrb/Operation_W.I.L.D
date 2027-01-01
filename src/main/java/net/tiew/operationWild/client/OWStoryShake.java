package net.tiew.operationWild.client;

import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.tiew.operationWild.ClientConfig;
import net.tiew.operationWild.OperationWild;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWStoryShake {

    private static final RandomSource RANDOM = RandomSource.create();
    private static final float DEGREES = 2.2F;

    private static float strength;
    private static int duration;
    private static int left;

    private OWStoryShake() {
    }

    public static void start(float newStrength, int ticks) {
        if (ticks <= 0 || newStrength < current()) return;
        strength = newStrength;
        duration = ticks;
        left = ticks;
    }

    private static float current() {
        return left <= 0 ? 0.0F : strength * left / duration;
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (left > 0) left--;
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        float shake = (float) (current() * DEGREES * ClientConfig.CAMERA_SHAKE_INTENSITY.get());
        if (shake <= 0.0F) return;
        event.setRoll(event.getRoll() + (RANDOM.nextFloat() - 0.5F) * shake);
        event.setPitch(event.getPitch() + (RANDOM.nextFloat() - 0.5F) * shake);
        event.setYaw(event.getYaw() + (RANDOM.nextFloat() - 0.5F) * shake);
    }
}
