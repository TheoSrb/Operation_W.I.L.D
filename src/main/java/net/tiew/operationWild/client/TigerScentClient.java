package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWTutorialData;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.attacks.OWAttacksHandler;
import net.tiew.operationWild.gui.OWIndicationOverlay;
import net.tiew.operationWild.sound.OWSounds;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class TigerScentClient {

    private static final DustParticleOptions TRAIL_DUST = new DustParticleOptions(new Vector3f(0.78f, 0.04f, 0.04f), 0.9f);
    private static final int TRAIL_SAMPLE_TICKS = 4;
    private static final int TRAIL_LIFETIME_TICKS = 60;
    private static final double MOVE_RESET_SQR = 0.0025;

    private record TrailPoint(Vec3 pos, long tick) {}

    private static final Map<Integer, ArrayDeque<TrailPoint>> TRAILS = new HashMap<>();
    private static int stillTicks = 0;
    private static boolean movedSinceScent = true;
    private static int trackedTigerId = -1;
    private static boolean wasRiddenGrab = false;
    private static int secondSniffTick = -1;

    private TigerScentClient() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.isPaused()) return;

        if (!(mc.player.getVehicle() instanceof TigerEntity tiger) || !tiger.isTame()
                || tiger.getFirstPassenger() != mc.player) {
            reset();
            return;
        }
        if (tiger.getId() != trackedTigerId) {
            reset();
            trackedTigerId = tiger.getId();
        }

        tickGrabIndication(tiger);
        tickStillness(mc, tiger);
        tickTrails(mc, tiger);
    }

    private static void reset() {
        stillTicks = 0;
        movedSinceScent = true;
        trackedTigerId = -1;
        wasRiddenGrab = false;
        secondSniffTick = -1;
        TRAILS.clear();
    }

    private static void tickGrabIndication(TigerEntity tiger) {
        boolean riddenGrab = tiger.isRiddenGrab();
        if (riddenGrab && !wasRiddenGrab && !OWTutorialData.hasSeenTigerGrabTutorial()) {
            Style bold = Style.EMPTY.withBold(true);
            Component forward = Minecraft.getInstance().options.keyUp.getTranslatedKeyMessage().copy().withStyle(bold);
            Component back = Minecraft.getInstance().options.keyDown.getTranslatedKeyMessage().copy().withStyle(bold);
            OWIndicationOverlay.enqueue(Component.translatable("indication.ow.tiger_grab_controls", forward, back), 160,
                    OWIndicationOverlay.Anchor.CENTER);
            OWTutorialData.markTigerGrabTutorialSeen();
        }
        wasRiddenGrab = riddenGrab;
    }

    private static void tickStillness(Minecraft mc, TigerEntity tiger) {
        boolean moving = tiger.getDeltaMovement().horizontalDistanceSqr() > MOVE_RESET_SQR
                || mc.player.zza != 0f || mc.player.xxa != 0f;
        if (moving) {
            stillTicks = 0;
            movedSinceScent = true;
            return;
        }
        if (secondSniffTick > 0 && tiger.tickCount >= secondSniffTick) {
            secondSniffTick = -1;
            playSniff(mc, tiger, OWSounds.KODIAK_SNIFF_2.get(), 1.35f);
        }
        boolean busy = !tiger.onGround() || tiger.isInWater() || tiger.isGrabbing() || tiger.isCombo()
                || tiger.isRoaring() || tiger.isRoarCharging() || tiger.isPreparing || tiger.isLeaping
                || tiger.isSitting() || tiger.isScenting() || OWAttackLogic.isCharging;
        if (busy || !movedSinceScent) {
            stillTicks = 0;
            return;
        }
        if (++stillTicks < OWAttacksConstants.Tiger.SCENT_STILL_TICKS) return;

        stillTicks = 0;
        movedSinceScent = false;
        tiger.startScent();
        playSniff(mc, tiger, OWSounds.KODIAK_SNIFF_1.get(), 1.25f);
        secondSniffTick = tiger.tickCount + 12;
    }

    private static void playSniff(Minecraft mc, TigerEntity tiger, SoundEvent sound, float pitch) {
        mc.level.playLocalSound(tiger.getX(), tiger.getEyeY(), tiger.getZ(), sound,
                SoundSource.NEUTRAL, 1.6f, pitch, false);
    }

    private static void tickTrails(Minecraft mc, TigerEntity tiger) {
        if (!tiger.isScenting()) {
            TRAILS.clear();
            return;
        }
        long now = mc.level.getGameTime();
        if (now % TRAIL_SAMPLE_TICKS != 0) return;

        Set<Integer> ids = OWAttacksHandler.TigerPassives.PREDATOR_SENSE.getHighlightEntityIds(tiger, mc.level);
        for (int id : ids) {
            Entity entity = mc.level.getEntity(id);
            if (!(entity instanceof LivingEntity living) || living == mc.player) continue;
            ArrayDeque<TrailPoint> trail = TRAILS.computeIfAbsent(id, k -> new ArrayDeque<>());
            TrailPoint last = trail.peekLast();
            Vec3 feet = living.position().add(0, 0.08, 0);
            if (last == null || last.pos().distanceToSqr(feet) > 0.09) trail.addLast(new TrailPoint(feet, now));
        }

        Iterator<Map.Entry<Integer, ArrayDeque<TrailPoint>>> it = TRAILS.entrySet().iterator();
        while (it.hasNext()) {
            ArrayDeque<TrailPoint> trail = it.next().getValue();
            while (!trail.isEmpty() && now - trail.peekFirst().tick() > TRAIL_LIFETIME_TICKS) trail.pollFirst();
            if (trail.isEmpty()) {
                it.remove();
                continue;
            }
            for (TrailPoint point : trail) {
                mc.level.addParticle(TRAIL_DUST, point.pos().x, point.pos().y, point.pos().z, 0, 0.005, 0);
            }
        }
    }
}
