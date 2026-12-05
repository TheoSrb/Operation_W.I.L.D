package net.tiew.operationWild.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWTutorialData;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.attacks.OWAttacksHandler;
import net.tiew.operationWild.gui.OWIndicationOverlay;
import net.tiew.operationWild.sound.OWSounds;
import org.joml.Matrix4f;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class TigerScentClient {

    private static final ResourceLocation PRINT_TEXTURE = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/misc/tiger_scent_print.png");
    private static final RenderType PRINT_RENDER = RenderType.entityTranslucent(PRINT_TEXTURE);
    private static final int RECORD_INTERVAL_TICKS = 2;
    private static final int PRINT_MEMORY_TICKS = 2400;
    private static final int PRINT_MAX_PER_ENTITY = 72;
    private static final double RECORD_RADIUS = OWAttacksConstants.Tiger.SCENT_RADIUS + 16.0;
    private static final double REVEAL_PRINTS_PER_TICK = 2.5;
    private static final int PRINT_POP_TICKS = 5;
    private static final int SCENT_FADE_OUT_TICKS = 30;
    private static final double VIEW_FADE_START = 40.0;
    private static final double VIEW_FADE_END = 64.0;
    private static final float PRINT_SPLAY_RAD = 0.14f;
    private static final double MOVE_RESET_SQR = 0.0025;

    private record Print(double x, double y, double z, float yaw, float size, boolean left, long tick) {}

    private static final class Track {
        final ArrayDeque<Print> prints = new ArrayDeque<>();
        Vec3 lastStep;
        boolean nextLeft;
        long lastSeen;
    }

    private static final Map<Integer, Track> TRACKS = new HashMap<>();
    private static ClientLevel trackedLevel = null;
    private static long scentStartTick = -1L;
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
        if (mc.level != trackedLevel) {
            TRACKS.clear();
            trackedLevel = mc.level;
        }
        pruneTracks(mc.level.getGameTime());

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
        recordPrints(mc, tiger);
        if (tiger.isScenting()) {
            if (scentStartTick < 0L) scentStartTick = mc.level.getGameTime();
        } else {
            scentStartTick = -1L;
        }
    }

    private static void reset() {
        stillTicks = 0;
        movedSinceScent = true;
        trackedTigerId = -1;
        wasRiddenGrab = false;
        secondSniffTick = -1;
        scentStartTick = -1L;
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

    private static void recordPrints(Minecraft mc, TigerEntity tiger) {
        long now = mc.level.getGameTime();
        if (now % RECORD_INTERVAL_TICKS != 0) return;
        AABB area = tiger.getBoundingBox().inflate(RECORD_RADIUS, 12.0, RECORD_RADIUS);
        for (LivingEntity living : mc.level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (living == tiger || living == mc.player || tiger.hasPassenger(living) || living.isPassenger()) continue;
            if (!living.isAlive() || living.isSpectator() || living.isInvisible()) continue;
            Track track = TRACKS.computeIfAbsent(living.getId(), k -> new Track());
            track.lastSeen = now;
            Vec3 feet = living.position();
            if (track.lastStep == null) {
                track.lastStep = feet;
                continue;
            }
            if (!living.onGround() || living.isInWater() || living.isInLava()) {
                track.lastStep = feet;
                continue;
            }
            double width = living.getBbWidth();
            double stride = Mth.clamp(width * 0.85, 0.45, 1.5);
            Vec3 step = new Vec3(feet.x - track.lastStep.x, 0, feet.z - track.lastStep.z);
            double length = step.length();
            if (length > stride * 6.0) {
                track.lastStep = feet;
                continue;
            }
            if (length < stride) continue;
            Vec3 forward = step.scale(1.0 / length);
            float yaw = (float) Mth.atan2(forward.x, forward.z);
            double side = Mth.clamp(width * 0.2, 0.08, 0.5) * (track.nextLeft ? 1.0 : -1.0);
            double x = feet.x - forward.z * side;
            double z = feet.z + forward.x * side;
            float size = (float) Mth.clamp(width * 0.42, 0.26, 0.75);
            track.prints.addLast(new Print(x, feet.y, z, yaw, size, track.nextLeft, now));
            while (track.prints.size() > PRINT_MAX_PER_ENTITY) track.prints.pollFirst();
            track.nextLeft = !track.nextLeft;
            track.lastStep = feet;
        }
    }

    private static void pruneTracks(long now) {
        Iterator<Map.Entry<Integer, Track>> it = TRACKS.entrySet().iterator();
        while (it.hasNext()) {
            Track track = it.next().getValue();
            while (!track.prints.isEmpty() && now - track.prints.peekFirst().tick() > PRINT_MEMORY_TICKS) track.prints.pollFirst();
            if (track.prints.isEmpty() && now - track.lastSeen > PRINT_MEMORY_TICKS) it.remove();
        }
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || TRACKS.isEmpty()) return;
        if (!(mc.player.getVehicle() instanceof TigerEntity tiger) || !tiger.isScenting() || scentStartTick < 0L) return;

        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        double elapsed = mc.level.getGameTime() - scentStartTick + partial;
        float scentFade = Mth.clamp((tiger.scentTicksLeft() - partial) / SCENT_FADE_OUT_TICKS, 0f, 1f);
        if (scentFade <= 0f) return;

        Set<Integer> prey = OWAttacksHandler.TigerPassives.PREDATOR_SENSE.getHighlightEntityIds(tiger, mc.level);
        if (prey.isEmpty()) return;

        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        PoseStack.Pose pose = poseStack.last();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(PRINT_RENDER);
        long now = mc.level.getGameTime();
        BlockPos.MutableBlockPos lightPos = new BlockPos.MutableBlockPos();

        for (int id : prey) {
            Track track = TRACKS.get(id);
            if (track == null || track.prints.isEmpty()) continue;
            int index = 0;
            for (Print print : track.prints) {
                double appearAt = index / REVEAL_PRINTS_PER_TICK;
                index++;
                double shown = elapsed - appearAt;
                if (shown <= 0.0) break;
                float pop = (float) Mth.clamp(shown / PRINT_POP_TICKS, 0.0, 1.0);
                float age = (float) (now - print.tick()) / PRINT_MEMORY_TICKS;
                float freshness = 1f - 0.6f * Mth.clamp(age, 0f, 1f);
                double distance = Math.sqrt(Mth.square(print.x() - cam.x) + Mth.square(print.z() - cam.z));
                float view = (float) (1.0 - Mth.clamp((distance - VIEW_FADE_START) / (VIEW_FADE_END - VIEW_FADE_START), 0.0, 1.0));
                float alpha = 0.92f * pop * freshness * view * scentFade;
                if (alpha <= 0.02f) continue;
                float scale = print.size() * (1f + 0.35f * (1f - pop) * (1f - pop));
                lightPos.set(print.x(), print.y() + 0.1, print.z());
                int light = LevelRenderer.getLightColor(mc.level, lightPos);
                light = LightTexture.pack(Math.max(LightTexture.block(light), 9), LightTexture.sky(light));
                float yaw = print.yaw() + (print.left() ? PRINT_SPLAY_RAD : -PRINT_SPLAY_RAD);
                drawPrint(consumer, pose, print.x() - cam.x, print.y() + 0.016 + (index % 6) * 0.0012 - cam.y, print.z() - cam.z, yaw, scale, alpha, light);
            }
        }
        buffers.endBatch(PRINT_RENDER);
        poseStack.popPose();
    }

    private static void drawPrint(VertexConsumer consumer, PoseStack.Pose pose, double x, double y, double z,
                                  float yaw, float size, float alpha, int light) {
        float half = size * 0.5f;
        float fx = Mth.sin(yaw) * half;
        float fz = Mth.cos(yaw) * half;
        float rx = -fz;
        float rz = fx;
        Matrix4f matrix = pose.pose();
        vertex(consumer, pose, matrix, x + fx - rx, y, z + fz - rz, 0f, 0f, alpha, light);
        vertex(consumer, pose, matrix, x - fx - rx, y, z - fz - rz, 0f, 1f, alpha, light);
        vertex(consumer, pose, matrix, x - fx + rx, y, z - fz + rz, 1f, 1f, alpha, light);
        vertex(consumer, pose, matrix, x + fx + rx, y, z + fz + rz, 1f, 0f, alpha, light);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Matrix4f matrix, double x, double y, double z,
                               float u, float v, float alpha, int light) {
        consumer.addVertex(matrix, (float) x, (float) y, (float) z)
                .setColor(1f, 1f, 1f, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0f, 1f, 0f);
    }
}
