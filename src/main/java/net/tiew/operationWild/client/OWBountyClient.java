package net.tiew.operationWild.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity;
import net.tiew.operationWild.entity.attacks.OWAttackIds;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.networking.packets.to_server.OWAttackPacket;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class OWBountyClient {

    public static final long POSTER_STAMP_MS = 560L;
    public static final long POSTER_SHRINK_MS = 1750L;
    public static final long POSTER_END_MS = 2150L;
    public static final long FULFILLED_STAMP_MS = 340L;
    public static final long FULFILLED_SEAL_MS = 1500L;
    public static final long FULFILLED_ARRIVAL_MS = 2250L;
    public static final long TORN_TEAR_MS = 260L;
    public static final long TORN_END_MS = 2100L;

    private static final int MAX_CANDIDATES = 24;
    private static final double AIM_MAX_ANGLE = Math.toRadians(13.0);
    private static final double AIM_STICKINESS = Math.toRadians(4.0);
    private static final long MIN_HOLD_MS = 120L;
    private static final int HEARTBEAT_MAX_INTERVAL = 23;
    private static final int HEARTBEAT_MIN_INTERVAL = 11;

    private static boolean held = false;
    private static long heldSinceMs = 0L;
    private static long releasedMs = -10_000L;
    private static long breakPromptMs = -1L;
    private static final List<LivingEntity> candidates = new ArrayList<>();
    private static int aimedId = -1;
    private static long aimedSinceMs = 0L;

    private static int watchedSharkId = -1;
    private static int watchedTarget = 0;
    private static int watchedSerial = 0;
    private static long posterStartMs = -1L;
    private static long endStartMs = -1L;
    private static int endResult = HammerheadSharkEntity.RESULT_NONE;
    private static int shownPoints = 0;
    private static long pointGainMs = -10_000L;
    private static boolean pendingArrival = false;
    private static boolean stampPlayed = false;
    private static boolean endStampPlayed = false;
    private static @Nullable LivingEntity portrait = null;
    private static int heartbeatTicks = 0;
    private static long heartbeatMs = -10_000L;

    private OWBountyClient() {
    }

    public static @Nullable HammerheadSharkEntity riddenShark() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getVehicle() instanceof HammerheadSharkEntity shark)) return null;
        return shark.getControllingPassenger() == mc.player ? shark : null;
    }

    public static void beginHold(HammerheadSharkEntity shark) {
        held = true;
        heldSinceMs = System.currentTimeMillis();
        aimedId = -1;
        candidates.clear();
        PacketDistributor.sendToServer(new OWAttackPacket(OWAttackIds.HAMMERHEAD_CONTRACT, OWAttackPacket.ACTION_CHARGE_START, 0f));
        play(SoundEvents.SPYGLASS_USE, 0.8f, 0.8f);
        refreshCandidates(shark);
    }

    public static void release(boolean sign) {
        if (!held) return;
        held = false;
        releasedMs = System.currentTimeMillis();
        HammerheadSharkEntity shark = riddenShark();
        boolean signed = sign && shark != null && aimedId != -1 && releasedMs - heldSinceMs >= MIN_HOLD_MS;
        if (signed) {
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttackIds.HAMMERHEAD_CONTRACT, OWAttackPacket.ACTION_EXECUTE_WITH_TARGET, Float.intBitsToFloat(aimedId)));
            OWAttackLogic.recordAttackClick(OWAttackIds.HAMMERHEAD_CONTRACT, false);
        } else if (shark != null) {
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttackIds.HAMMERHEAD_CONTRACT, OWAttackPacket.ACTION_CHARGE_CANCEL, 0f));
            play(SoundEvents.SPYGLASS_STOP_USING, 0.8f, 0.8f);
        }
        aimedId = -1;
    }

    public static void pressWithContract() {
        long now = System.currentTimeMillis();
        if (isBreakPromptActive()) {
            breakPromptMs = -1L;
            PacketDistributor.sendToServer(new OWAttackPacket(OWAttackIds.HAMMERHEAD_CONTRACT, OWAttackPacket.ACTION_EXECUTE, 0f));
            OWAttackLogic.recordAttackClick(OWAttackIds.HAMMERHEAD_CONTRACT, false);
            return;
        }
        breakPromptMs = now;
        play(SoundEvents.BOOK_PAGE_TURN, 0.8f, 1.3f);
    }

    public static void tick(Minecraft mc) {
        HammerheadSharkEntity shark = riddenShark();
        if (shark == null || mc.level == null) {
            if (held) {
                held = false;
                aimedId = -1;
            }
            if (mc.level == null || watchedSharkId != -1) reset();
            return;
        }
        watch(shark);
        tickHold(mc, shark);
        tickTimelines();
        tickHeartbeat(shark);
    }

    private static void reset() {
        watchedSharkId = -1;
        watchedTarget = 0;
        watchedSerial = 0;
        posterStartMs = -1L;
        endStartMs = -1L;
        breakPromptMs = -1L;
        pendingArrival = false;
        portrait = null;
        candidates.clear();
    }

    private static void watch(HammerheadSharkEntity shark) {
        long now = System.currentTimeMillis();
        int target = shark.getContractTargetId();
        int serial = shark.getContractSerial();

        if (watchedSharkId != shark.getId()) {
            reset();
            watchedSharkId = shark.getId();
            watchedTarget = target;
            watchedSerial = serial;
            shownPoints = shark.getBountyPoints();
        }

        if (serial != watchedSerial) {
            watchedSerial = serial;
            endResult = shark.getContractResult();
            endStartMs = now;
            posterStartMs = -1L;
            breakPromptMs = -1L;
            endStampPlayed = false;
            pendingArrival = endResult == HammerheadSharkEntity.RESULT_FULFILLED;
        }
        if (target != watchedTarget) {
            boolean refreshed = watchedTarget != 0 && target != 0;
            watchedTarget = target;
            if (target != 0 && !refreshed) {
                posterStartMs = now;
                endStartMs = -1L;
                stampPlayed = false;
                pendingArrival = false;
                portrait = null;
                play(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1f, 0.8f);
            }
        }
        LivingEntity entity = shark.getContractTargetEntity();
        if (entity != null) portrait = entity;
        if (!pendingArrival) {
            if (shark.getBountyPoints() > shownPoints) pointGainMs = now;
            shownPoints = shark.getBountyPoints();
        }
    }

    private static void tickHold(Minecraft mc, HammerheadSharkEntity shark) {
        if (!held) return;
        boolean pressed = GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (mc.screen != null || !shark.canTrack()) {
            release(false);
            return;
        }
        if (!pressed) {
            release(true);
            return;
        }
        refreshCandidates(shark);
        updateAim(mc);
    }

    private static void refreshCandidates(HammerheadSharkEntity shark) {
        double range = OWAttacksConstants.HammerheadShark.CONTRACT_RANGE;
        candidates.clear();
        candidates.addAll(shark.level().getEntitiesOfClass(LivingEntity.class, shark.getBoundingBox().inflate(range),
                entity -> shark.distanceTo(entity) <= range && shark.isBountyCandidate(entity)));
        candidates.sort(Comparator.comparingDouble(shark::distanceToSqr));
        if (candidates.size() > MAX_CANDIDATES) candidates.subList(MAX_CANDIDATES, candidates.size()).clear();
    }

    private static void updateAim(Minecraft mc) {
        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 eye = camera.getPosition();
        Vec3 look = new Vec3(camera.getLookVector());
        LivingEntity best = null;
        double bestScore = AIM_MAX_ANGLE;
        for (LivingEntity candidate : candidates) {
            Vec3 toTarget = candidate.getBoundingBox().getCenter().subtract(eye);
            double distance = toTarget.length();
            if (distance < 0.01) continue;
            double angle = Math.acos(Mth.clamp(toTarget.dot(look) / distance, -1.0, 1.0));
            double radius = Math.atan(Math.max(candidate.getBbWidth(), candidate.getBbHeight()) * 0.5 / distance);
            double score = angle - radius * 0.6;
            if (candidate.getId() == aimedId) score -= AIM_STICKINESS;
            if (score < bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        int id = best == null ? -1 : best.getId();
        if (id == aimedId) return;
        aimedId = id;
        aimedSinceMs = System.currentTimeMillis();
        if (id != -1) play(SoundEvents.NOTE_BLOCK_HAT.value(), 0.7f, 1.5f);
    }

    private static void tickTimelines() {
        long now = System.currentTimeMillis();
        if (posterStartMs != -1L) {
            long time = now - posterStartMs;
            if (!stampPlayed && time >= POSTER_STAMP_MS) {
                stampPlayed = true;
                playStamp(0.9f);
            }
            if (time > POSTER_END_MS) posterStartMs = -1L;
        }
        if (endStartMs == -1L) return;
        long time = now - endStartMs;
        boolean fulfilled = endResult == HammerheadSharkEntity.RESULT_FULFILLED;
        if (!endStampPlayed && time >= (fulfilled ? FULFILLED_STAMP_MS : TORN_TEAR_MS)) {
            endStampPlayed = true;
            if (fulfilled) {
                playStamp(0.75f);
                play(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.45f, 1.1f);
            } else {
                play(SoundEvents.SHEEP_SHEAR, 0.9f, 0.6f);
                play(SoundEvents.BOOK_PAGE_TURN, 0.9f, 0.6f);
            }
        }
        if (fulfilled && pendingArrival && time >= FULFILLED_ARRIVAL_MS) {
            pendingArrival = false;
            pointGainMs = now;
            play(SoundEvents.NOTE_BLOCK_BELL.value(), 0.8f, 0.8f + 0.06f * Math.min(10, shownPoints + 1));
            play(SoundEvents.HONEY_BLOCK_PLACE, 1f, 0.7f);
            OWAttackLogic.recordAttackClick(OWAttackIds.HAMMERHEAD_FRENZY, false);
        }
        if (time > Math.max(FULFILLED_ARRIVAL_MS, TORN_END_MS) + 200L) {
            endStartMs = -1L;
            pendingArrival = false;
            if (watchedTarget == 0) portrait = null;
        }
    }

    private static void tickHeartbeat(HammerheadSharkEntity shark) {
        if (!shark.isFrenzied()) {
            heartbeatTicks = 0;
            return;
        }
        if (heartbeatTicks-- > 0) return;
        float strength = (float) shark.getFrenzyPoints() / OWAttacksConstants.HammerheadShark.FRENZY_MAX_POINTS;
        heartbeatTicks = Math.round(Mth.lerp(strength, HEARTBEAT_MAX_INTERVAL, HEARTBEAT_MIN_INTERVAL));
        heartbeatMs = System.currentTimeMillis();
        play(SoundEvents.WARDEN_HEARTBEAT, 0.5f + 0.4f * strength, 0.95f + 0.25f * strength);
    }

    private static void playStamp(float pitch) {
        play(SoundEvents.WOOD_PLACE, 1f, 0.6f * pitch);
        play(SoundEvents.ANVIL_LAND, 0.16f, 1.2f * pitch);
    }

    private static void play(SoundEvent sound, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    public static void onContractRejected() {
        if (held) release(false);
        play(SoundEvents.VILLAGER_NO, 0.5f, 0.7f);
    }

    public static boolean isHeld() { return held; }

    public static long heldMs() { return held ? System.currentTimeMillis() - heldSinceMs : -1L; }

    public static long sinceReleaseMs() { return System.currentTimeMillis() - releasedMs; }

    public static List<LivingEntity> candidates() { return candidates; }

    public static int aimedId() { return aimedId; }

    public static long aimedMs() { return System.currentTimeMillis() - aimedSinceMs; }

    public static long posterMs() { return posterStartMs == -1L ? -1L : System.currentTimeMillis() - posterStartMs; }

    public static long endMs() { return endStartMs == -1L ? -1L : System.currentTimeMillis() - endStartMs; }

    public static int endResult() { return endResult; }

    public static @Nullable LivingEntity portrait() { return portrait; }

    public static int shownPoints() { return shownPoints; }

    public static long pointGainMs() { return System.currentTimeMillis() - pointGainMs; }

    public static long heartbeatMs() { return System.currentTimeMillis() - heartbeatMs; }

    public static boolean isBreakPromptActive() {
        return breakPromptMs != -1L && System.currentTimeMillis() - breakPromptMs <= OWAttacksConstants.HammerheadShark.CONTRACT_BREAK_CONFIRM_MS;
    }

    public static float breakPromptRatio() {
        return breakPromptMs == -1L ? 0f
                : Mth.clamp(1f - (System.currentTimeMillis() - breakPromptMs) / (float) OWAttacksConstants.HammerheadShark.CONTRACT_BREAK_CONFIRM_MS, 0f, 1f);
    }
}
