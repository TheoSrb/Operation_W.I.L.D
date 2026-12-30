package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.tiew.operationWild.OperationWild;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWChameleonBalmClient {

    private static final float FADE_IN = 1f / 20f;
    private static final float FADE_OUT = 1f / 8f;

    private static final Map<Integer, Fade> FADES = new HashMap<>();

    private OWChameleonBalmClient() {}

    private static final class Fade {
        boolean hidden;
        float amount;
        float previous;
    }

    public static void receive(int entityId, boolean hidden) {
        if (hidden) FADES.computeIfAbsent(entityId, id -> new Fade()).hidden = true;
        else if (FADES.containsKey(entityId)) FADES.get(entityId).hidden = false;
    }

    public static float coverage(Entity entity, float partialTicks) {
        if (FADES.isEmpty()) return 0f;
        Fade fade = FADES.get(entity.getId());
        return fade == null ? 0f : Mth.lerp(partialTicks, fade.previous, fade.amount);
    }

    public static boolean isFading(Entity entity) {
        return !FADES.isEmpty() && FADES.containsKey(entity.getId());
    }

    public static boolean isFullyHidden(Entity entity) {
        Fade fade = FADES.isEmpty() ? null : FADES.get(entity.getId());
        return fade != null && fade.previous >= 1f && fade.amount >= 1f;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (FADES.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            FADES.clear();
            return;
        }
        if (mc.isPaused()) return;
        FADES.entrySet().removeIf(entry -> {
            Fade fade = entry.getValue();
            fade.previous = fade.amount;
            fade.amount = Mth.clamp(fade.amount + (fade.hidden ? FADE_IN : -FADE_OUT), 0f, 1f);
            return !fade.hidden && fade.previous <= 0f || mc.level.getEntity(entry.getKey()) == null;
        });
    }
}
