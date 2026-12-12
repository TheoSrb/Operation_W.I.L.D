package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.Input;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.effect.OWStun;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.taming.OWAggressiveTaming;
import net.tiew.operationWild.particle.OWParticles;

import java.util.Iterator;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWStunClient {

    private static ClientLevel trackedLevel;

    private OWStunClient() {}

    public static void receive(int entityId, int ticks) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Entity entity = level.getEntity(entityId);
        if (entity == null) return;
        boolean wasStunned = OWStun.clientStunStart(entity) >= 0 && OWStun.isStunned(entity);
        OWStun.receive(entity, ticks);
        if (ticks > 0 && !wasStunned) spawnRing(level, entity);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMovementInput(MovementInputUpdateEvent event) {
        Player player = event.getEntity();
        if (player.isPassenger() || !OWStun.isStunned(player)) return;
        Input input = event.getInput();
        input.forwardImpulse = 0f;
        input.leftImpulse = 0f;
        input.up = false;
        input.down = false;
        input.left = false;
        input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
        player.setSprinting(false);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level != trackedLevel) {
            OWStun.clientStuns().clear();
            trackedLevel = level;
        }
        if (level == null || mc.isPaused()) return;

        long now = level.getGameTime();
        Iterator<Map.Entry<Integer, long[]>> it = OWStun.clientStuns().entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, long[]> entry = it.next();
            Entity entity = level.getEntity(entry.getKey());
            long[] window = entry.getValue();
            if (entity == null || !entity.isAlive() || now >= window[1]) {
                it.remove();
                continue;
            }
            long elapsed = now - window[0];
            if (elapsed > 0 && elapsed % OWAggressiveTaming.DIZZY_STAR_LIFETIME == 0) spawnRing(level, entity);
        }
    }

    private static void spawnRing(ClientLevel level, Entity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (entity == mc.player && mc.options.getCameraType().isFirstPerson()) return;
        Vec3 head = entity instanceof OWEntity owEntity ? owEntity.getSedationHeadPosition() : OWStun.headTop(entity);
        for (int i = 0; i < OWAggressiveTaming.DIZZY_STAR_RING; i++) {
            level.addParticle(OWParticles.DIZZY_STAR.get(), head.x, head.y, head.z, entity.getId(), i, 0.0);
        }
    }
}
