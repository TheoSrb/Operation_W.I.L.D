package net.tiew.operationWild.client;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.tiew.operationWild.ClientConfig;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWRemotePilots;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;
import net.tiew.operationWild.entity.attacks.OWAttackIds;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Vulture;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.RemotePilotPacket;
import net.tiew.operationWild.networking.packets.to_server.OWAttackPacket;
import net.tiew.operationWild.networking.packets.to_server.OWRemotePilotMovePacket;
import net.tiew.operationWild.networking.packets.to_server.OWRunningPacket;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID, value = Dist.CLIENT)
public final class OWRemotePilotClient {

    public record CameraShift(Vec3 position, float yaw, float pitch) {
    }

    private static final float TURN_SCALE = 0.15f;
    private static final long ENTER_MS = 620L;
    private static final long LEAVE_MS = 720L;
    private static final float LEAVE_HIDE_HAND = 0.96f;
    private static final float ZOOM_NEAR = 3.1f;
    private static final float ZOOM_FAR = 4.6f;
    private static final float ZOOM_RATE = 0.06f;
    private static final double PIVOT_LIFT = 0.42;
    private static final double PIVOT_HEADROOM = 0.25;
    private static final double BODY_HIDE_DISTANCE = 0.75;
    private static final float BANK_ROLL_SHARE = 0.16f;
    private static final float FRAY_SWAY = 2.6f;
    private static final float FRAY_ROLL = 3.4f;
    private static final int LOST_TIMEOUT_TICKS = 40;
    private static final int BODY_ALERT_TICKS = 70;
    private static final int HINT_TICKS = 150;
    private static final double SNAP_DISTANCE = 12.0;
    private static final double LEAVE_GLIDE_DISTANCE = 40.0;
    private static final int HELD_HINT_TICKS = 100;

    private static boolean active;
    private static boolean leaving;
    private static long transitionMs = -1L;
    private static Vec3 shiftFrom = Vec3.ZERO;
    private static float shiftYaw;
    private static float shiftPitch;
    private static CameraType savedCamera = CameraType.FIRST_PERSON;

    private static float forward;
    private static float strafe;
    private static float fray;
    private static float frayO;
    private static float zoom = ZOOM_NEAR;
    private static float zoomO = ZOOM_NEAR;
    private static double bodyDistance;
    private static int lostTicks;
    private static int bodyAlertTicks;
    private static int hintTicks;
    private static int heldHintTicks;
    private static boolean wasHolding;
    private static int heartbeatTimer;
    private static float lastBodyHealth = -1f;
    private static long staticMs = -1L;
    private static long blackoutMs = -1L;

    private OWRemotePilotClient() {
    }

    public static boolean isActive() {
        return active;
    }

    public static @Nullable VultureEntity vulture() {
        if (!active) return null;
        return OWRemotePilots.pilotedBy(Minecraft.getInstance().player);
    }

    public static Entity viewEntity(Entity original) {
        VultureEntity vulture = original instanceof LocalPlayer ? vulture() : null;
        return vulture == null ? original : vulture;
    }

    public static boolean forcesDetached(boolean detached) {
        return detached || (leaving && leaveProgress() < 1f);
    }

    public static float fray(float partialTick) {
        return Mth.lerp(partialTick, frayO, fray);
    }

    public static double bodyDistance() {
        return bodyDistance;
    }

    public static int bodyAlertTicks() {
        return bodyAlertTicks;
    }

    public static int hintTicks() {
        return hintTicks;
    }

    public static int heldHintTicks() {
        return heldHintTicks;
    }

    public static float staticLevel() {
        return fade(staticMs, 120L, 900L);
    }

    public static float blackoutLevel() {
        return fade(blackoutMs, 1000L, 800L);
    }

    private static float fade(long startMs, long holdMs, long fadeMs) {
        if (startMs < 0L) return 0f;
        long age = System.currentTimeMillis() - startMs;
        if (age <= holdMs) return 1f;
        float left = 1f - (age - holdMs) / (float) fadeMs;
        return left <= 0f ? 0f : left * left;
    }

    public static void handle(RemotePilotPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        switch (packet.action()) {
            case RemotePilotPacket.START -> start(mc, packet);
            case RemotePilotPacket.CORRECT -> correct(packet);
            default -> end(mc, packet);
        }
    }

    private static void start(Minecraft mc, RemotePilotPacket packet) {
        if (!(mc.level.getEntity(packet.vultureId()) instanceof VultureEntity vulture)) return;

        Camera camera = mc.gameRenderer.getMainCamera();
        shiftFrom = camera.getPosition();
        transitionMs = System.currentTimeMillis();
        leaving = false;
        savedCamera = mc.options.getCameraType();

        LocalPlayer player = mc.player;
        player.setSprinting(false);
        player.input.forwardImpulse = 0f;
        player.input.leftImpulse = 0f;
        if (player.isUsingItem()) mc.gameMode.releaseUsingItem(player);

        vulture.stopRiding();
        vulture.absMoveTo(packet.x(), packet.y(), packet.z(), packet.yaw(), 0f);
        vulture.yBodyRot = packet.yaw();
        vulture.yBodyRotO = packet.yaw();
        vulture.setYHeadRot(packet.yaw());
        vulture.setOnGround(false);
        Vec3 ahead = Vec3.directionFromRotation(0f, player.getYRot()).scale(Vulture.LAUNCH_FORWARD);
        vulture.setDeltaMovement(ahead.x, Vulture.LAUNCH_LIFT, ahead.z);
        vulture.setClientPilot(player.getId());
        vulture.setLinkRange(packet.linkRange());
        vulture.setPilotInput(0f, 0f, player.getYRot(), player.getXRot());

        OWRemotePilots.setClientVulture(vulture.getId());
        active = true;
        forward = 0f;
        strafe = 0f;
        fray = 0f;
        frayO = 0f;
        zoom = ZOOM_NEAR;
        zoomO = ZOOM_NEAR;
        lostTicks = 0;
        bodyAlertTicks = 0;
        hintTicks = HINT_TICKS;
        heldHintTicks = 0;
        wasHolding = !vulture.getHeldItem().isEmpty();
        lastBodyHealth = player.getHealth() + player.getAbsorptionAmount();
        bodyDistance = 0;
        staticMs = -1L;
        blackoutMs = -1L;
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        player.playSound(SoundEvents.ILLUSIONER_PREPARE_MIRROR, 0.35f, 1.5f);
    }

    private static void correct(RemotePilotPacket packet) {
        VultureEntity vulture = vulture();
        if (vulture == null || vulture.getId() != packet.vultureId()) return;
        Vec3 target = new Vec3(packet.x(), packet.y(), packet.z());
        if (vulture.position().distanceTo(target) > SNAP_DISTANCE) vulture.moveTo(target);
        else vulture.setPos(target);
    }

    private static void end(Minecraft mc, RemotePilotPacket packet) {
        if (mc.level.getEntity(packet.vultureId()) instanceof VultureEntity vulture) {
            vulture.setClientPilot(-1);
            vulture.setDeltaMovement(Vec3.ZERO);
        }
        if (!active) return;

        switch (packet.reason()) {
            case RemotePilotPacket.END_RETURN -> beginLeaving(mc);
            case RemotePilotPacket.END_RECALL -> {
                if (bodyDistance <= LEAVE_GLIDE_DISTANCE) {
                    beginLeaving(mc);
                } else {
                    staticMs = System.currentTimeMillis();
                    mc.player.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 0.5f, 1.1f);
                }
            }
            case RemotePilotPacket.END_VULTURE_DEAD -> {
                blackoutMs = System.currentTimeMillis();
                mc.player.playSound(SoundEvents.WARDEN_HEARTBEAT, 1f, 0.5f);
                mc.player.playSound(SoundEvents.PARROT_DEATH, 0.8f, 0.6f);
            }
            case RemotePilotPacket.END_LINK_BROKEN -> {
                staticMs = System.currentTimeMillis();
                mc.player.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 0.8f, 0.6f);
                mc.gui.setOverlayMessage(Component.translatable("tooltip.vultureLinkBroken"), false);
            }
            default -> {
            }
        }
        release(mc);
    }

    private static void beginLeaving(Minecraft mc) {
        Camera camera = mc.gameRenderer.getMainCamera();
        shiftFrom = camera.getPosition();
        shiftYaw = camera.getYRot();
        shiftPitch = camera.getXRot();
        transitionMs = System.currentTimeMillis();
        leaving = true;
        mc.player.playSound(SoundEvents.ILLUSIONER_PREPARE_MIRROR, 0.3f, 1.1f);
    }

    private static void release(Minecraft mc) {
        active = false;
        OWRemotePilots.clearClient();
        mc.options.setCameraType(savedCamera);
        bodyAlertTicks = 0;
        hintTicks = 0;
        heldHintTicks = 0;
        fray = 0f;
        frayO = 0f;
        forward = 0f;
        strafe = 0f;
    }

    private static void reset() {
        if (active) release(Minecraft.getInstance());
        OWRemotePilots.clearClient();
        leaving = false;
        transitionMs = -1L;
        staticMs = -1L;
        blackoutMs = -1L;
    }

    public static boolean turn(double deltaX, double deltaY) {
        VultureEntity vulture = vulture();
        if (vulture == null) return false;
        float yaw = vulture.getPilotYaw() + (float) deltaX * TURN_SCALE;
        float pitch = Mth.clamp(vulture.getPilotPitch() + (float) deltaY * TURN_SCALE, -90f, 90f);
        vulture.setPilotLook(yaw, pitch);
        return true;
    }

    public static void tickVulture(VultureEntity vulture) {
        Minecraft mc = Minecraft.getInstance();
        if (!active || mc.player == null || vulture() != vulture) return;
        lostTicks = 0;

        vulture.setPilotInput(forward, strafe, vulture.getPilotYaw(), vulture.getPilotPitch());
        OWNetworkHandler.sendToServer(new OWRemotePilotMovePacket(vulture.position(), vulture.getYRot(), vulture.getYHeadRot(),
                vulture.getXRot(), vulture.onGround(), forward, strafe, vulture.getPilotYaw(), vulture.getPilotPitch()));
        OWNetworkHandler.sendToServer(new OWRunningPacket(mc.screen == null && mc.options.keySprint.isDown()));

        tickLink(mc, vulture);

        float speed = (float) Mth.clamp((vulture.position().subtract(vulture.xo, vulture.yo, vulture.zo).length() - 0.25) / 0.6, 0.0, 1.0);
        zoomO = zoom;
        zoom += (Mth.lerp(speed, ZOOM_NEAR, ZOOM_FAR) - zoom) * ZOOM_RATE;
    }

    private static void tickLink(Minecraft mc, VultureEntity vulture) {
        bodyDistance = vulture.distanceTo(mc.player);
        double range = vulture.getLinkRange();
        double start = range * Vulture.LINK_FRAY_RATIO;
        float wanted = (float) Mth.clamp((bodyDistance - start) / (range - start), 0.0, 1.0);
        frayO = fray;
        fray += (wanted - fray) * 0.2f;

        if (hintTicks > 0) hintTicks--;
        boolean holding = !vulture.getHeldItem().isEmpty();
        if (!holding) heldHintTicks = 0;
        else if (!wasHolding) heldHintTicks = HELD_HINT_TICKS;
        else if (heldHintTicks > 0) heldHintTicks--;
        wasHolding = holding;
        if (fray < 0.05f) {
            heartbeatTimer = 0;
        } else if (--heartbeatTimer <= 0) {
            heartbeatTimer = Mth.floor(Mth.lerp(fray, 26f, 11f));
            mc.player.playSound(SoundEvents.WARDEN_HEARTBEAT, 0.35f + 0.6f * fray, 0.8f + 0.3f * fray);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            if (active || leaving) reset();
            return;
        }
        if (!active || mc.isPaused()) return;
        if (!mc.player.isAlive()) {
            reset();
            return;
        }
        if (++lostTicks > LOST_TIMEOUT_TICKS) {
            staticMs = System.currentTimeMillis();
            release(mc);
            return;
        }
        watchBody(mc);
    }

    private static void watchBody(Minecraft mc) {
        float health = mc.player.getHealth() + mc.player.getAbsorptionAmount();
        boolean struck = mc.player.hurtTime > 0 && mc.player.hurtTime == mc.player.hurtDuration - 1;
        if (struck || (lastBodyHealth >= 0f && health < lastBodyHealth - 0.01f)) {
            if (bodyAlertTicks < BODY_ALERT_TICKS - 12) {
                mc.player.playSound(SoundEvents.BELL_BLOCK, 0.9f, 0.6f);
                mc.player.playSound(SoundEvents.WARDEN_HEARTBEAT, 1f, 0.9f);
            }
            bodyAlertTicks = BODY_ALERT_TICKS;
        } else if (bodyAlertTicks > 0) {
            bodyAlertTicks--;
        }
        lastBodyHealth = health;
    }

    @SubscribeEvent
    public static void onClientTickStart(ClientTickEvent.Pre event) {
        if (!active) return;
        Options options = Minecraft.getInstance().options;
        if (options.keyDrop.consumeClick()) {
            OWNetworkHandler.sendToServer(new OWAttackPacket(OWAttackIds.VULTURE_SOAR, OWAttackPacket.ACTION_COMPANION_DROP, 0f));
        }
        List<KeyMapping> blocked = new ArrayList<>(List.of(options.keyAttack, options.keyUse, options.keyPickItem, options.keyDrop,
                options.keySwapOffhand, options.keyInventory));
        blocked.addAll(List.of(options.keyHotbarSlots));
        for (KeyMapping key : blocked) {
            boolean pending = key.consumeClick();
            while (pending) pending = key.consumeClick();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (!active && (!leaving || leaveProgress() >= 1f)) return;
        Input input = event.getInput();
        forward = input.up == input.down ? 0f : input.up ? 1f : -1f;
        strafe = input.left == input.right ? 0f : input.left ? 1f : -1f;
        input.forwardImpulse = 0f;
        input.leftImpulse = 0f;
        input.up = false;
        input.down = false;
        input.left = false;
        input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
        event.getEntity().setSprinting(false);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        if (!active) return;
        event.setSwingHand(false);
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        if (active && Minecraft.getInstance().screen == null) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (active || (leaving && leaveProgress() < LEAVE_HIDE_HAND)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onHighlight(RenderHighlightEvent.Block event) {
        if (active) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if ((!active && !leaving) || event.getEntity() != Minecraft.getInstance().player) return;
        Vec3 eye = event.getEntity().getEyePosition(event.getPartialTick());
        if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(eye) < BODY_HIDE_DISTANCE) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (!active) return;
        var name = event.getName();
        if (name.equals(VanillaGuiLayers.HOTBAR) || name.equals(VanillaGuiLayers.EXPERIENCE_BAR) || name.equals(VanillaGuiLayers.EXPERIENCE_LEVEL)
                || name.equals(VanillaGuiLayers.FOOD_LEVEL) || name.equals(VanillaGuiLayers.JUMP_METER) || name.equals(VanillaGuiLayers.SELECTED_ITEM_NAME)
                || name.equals(VanillaGuiLayers.CROSSHAIR)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onCameraDistance(CalculateDetachedCameraDistanceEvent event) {
        if (vulture() == null) return;
        float partial = event.getCamera().getPartialTickTime();
        event.setDistance(Mth.lerp(partial, zoomO, zoom));
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        VultureEntity vulture = vulture();
        if (vulture == null) return;
        float partial = (float) event.getPartialTick();
        float intensity = ClientConfig.CAMERA_SHAKE_INTENSITY.get().floatValue();
        float roll = event.getRoll() + vulture.getBankRoll(partial) * BANK_ROLL_SHARE * intensity;
        float frayed = fray(partial);
        if (frayed > 0.001f) {
            float time = vulture.tickCount + partial;
            float strength = frayed * frayed * intensity;
            event.setYaw(event.getYaw() + FRAY_SWAY * strength * (Mth.sin(time * 0.23f) + 0.4f * Mth.sin(time * 1.7f)));
            event.setPitch(event.getPitch() + FRAY_SWAY * 0.7f * strength * (Mth.cos(time * 0.19f) + 0.4f * Mth.sin(time * 1.3f)));
            roll += FRAY_ROLL * strength * Mth.sin(time * 0.13f);
        }
        event.setRoll(roll);
    }

    public static double pivotLift(Entity entity, boolean detached, float partialTick) {
        if (!detached || !(entity instanceof VultureEntity vulture) || vulture() != vulture) return 0.0;
        Vec3 eye = vulture.getEyePosition(partialTick);
        HitResult hit = vulture.level().clip(new ClipContext(eye, eye.add(0, PIVOT_LIFT + PIVOT_HEADROOM, 0),
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, vulture));
        return Math.max(0.0, Math.min(PIVOT_LIFT, hit.getLocation().y - eye.y - PIVOT_HEADROOM));
    }

    public static @Nullable CameraShift shiftCamera(Camera camera, Entity entity, float partialTick) {
        if (transitionMs < 0L) return null;
        if (leaving) {
            float progress = leaveProgress();
            if (progress >= 1f) {
                leaving = false;
                transitionMs = -1L;
                return null;
            }
            float eased = ease(progress);
            Vec3 target = Minecraft.getInstance().options.getCameraType().isFirstPerson() ? entity.getEyePosition(partialTick) : camera.getPosition();
            return new CameraShift(shiftFrom.lerp(target, eased), Mth.rotLerp(eased, shiftYaw, camera.getYRot()), Mth.lerp(eased, shiftPitch, camera.getXRot()));
        }
        float progress = Mth.clamp((System.currentTimeMillis() - transitionMs) / (float) ENTER_MS, 0f, 1f);
        if (progress >= 1f) {
            transitionMs = -1L;
            return null;
        }
        return new CameraShift(shiftFrom.lerp(camera.getPosition(), ease(progress)), camera.getYRot(), camera.getXRot());
    }

    private static float leaveProgress() {
        if (transitionMs < 0L) return 1f;
        return Mth.clamp((System.currentTimeMillis() - transitionMs) / (float) LEAVE_MS, 0f, 1f);
    }

    private static float ease(float t) {
        return t * t * t * (t * (t * 6f - 15f) + 10f);
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        reset();
    }

    @SubscribeEvent
    public static void onClone(ClientPlayerNetworkEvent.Clone event) {
        reset();
    }
}
