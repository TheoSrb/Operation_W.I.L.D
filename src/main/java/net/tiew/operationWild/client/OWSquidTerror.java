package net.tiew.operationWild.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.tiew.operationWild.ClientConfig;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.misc.Submarine;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWSquidTerror {

    private static final float GAZE_PULL_SPEED = 0.55f;
    private static final float THRASH_FOLLOW = 0.3f;
    private static final float THRASH_ROLL = 0.3f;
    private static final float TREMOR = 0.5f;
    private static final float KICK_DECAY = 3.5f;
    private static final float EYE_HALF_SIZE = 0.62f;
    private static final float EYE_GAP = 0.38f;
    private static final float EYE_ZOOM = 0.5f;
    private static final float FINALE_STRIKE = OWAttacksConstants.ColossalSquid.SUBMARINE_FINALE_STRIKE_TICK;
    private static final float FLICKER_DEPTH = 0.6f;
    private static final float[][] SEIZE_KICKS = {{0f, 5f}, {13f, 5.5f}, {26f, 4.5f}};
    private static final float[][] SHAKE_KICKS = {{9f, 2.2f}, {21.7f, 2.2f}};
    private static final float[][] FINALE_KICKS = {{32f, 5.5f}, {51f, 5f}};

    @Nullable
    private static ColossalSquidEntity squid;
    @Nullable
    private static Submarine submarine;
    @Nullable
    private static CameraType cameraBefore;

    private OWSquidTerror() {
    }

    public static boolean isHeld() {
        return squid != null && submarine != null && squid.isSubmarineInGrasp() && submarine.getVehicle() == squid;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            clear(mc);
            return;
        }
        if (mc.isPaused()) return;

        Submarine aboard = player.getVehicle() instanceof Submarine vehicle ? vehicle : null;
        squid = null;
        submarine = aboard;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof ColossalSquidEntity hunter) || hunter.getSubmarinePhase() == ColossalSquidEntity.SUBMARINE_NONE) continue;
            Submarine hunted = hunter.getHuntedSubmarine();
            if (hunted == null) continue;
            dimLights(hunter, hunted);
            if (hunted == aboard) squid = hunter;
        }

        holdFirstPerson(mc);
    }

    private static void clear(Minecraft mc) {
        squid = null;
        submarine = null;
        holdFirstPerson(mc);
    }

    private static void holdFirstPerson(Minecraft mc) {
        if (isHeld()) {
            if (cameraBefore == null) cameraBefore = mc.options.getCameraType();
            if (!mc.options.getCameraType().isFirstPerson()) mc.options.setCameraType(CameraType.FIRST_PERSON);
        } else if (cameraBefore != null) {
            mc.options.setCameraType(cameraBefore);
            cameraBefore = null;
        }
    }

    private static void dimLights(ColossalSquidEntity hunter, Submarine hunted) {
        if (!hunter.isSubmarineInGrasp() || hunted.getVehicle() != hunter || !hunted.isLightOn() || hunted.isOff()) return;
        hunted.forceLightPower(power(hunter.getSubmarinePhase(), hunter.getSubmarinePhaseTicks()));
    }

    private static float phaseTime(float partialTick) {
        return squid == null ? 0f : squid.getSubmarinePhaseTicks() + partialTick;
    }

    private static float power(int phase, float time) {
        float cut = switch (phase) {
            case ColossalSquidEntity.SUBMARINE_SEIZE -> Math.max(pulse(time, 2f, 6f), Math.max(pulse(time, 13f, 18f), pulse(time, 26f, 31f)));
            case ColossalSquidEntity.SUBMARINE_SHAKE -> pulse(time % 25f, 9f, 13f);
            case ColossalSquidEntity.SUBMARINE_FINALE -> Math.max(pulse(time, FINALE_STRIKE, FINALE_STRIKE + 5f), pulse(time, 51f, 56f));
            default -> 0f;
        };
        return 1f - FLICKER_DEPTH * cut;
    }

    private static float ramp(float time, float from, float to) {
        float x = Mth.clamp((time - from) / (to - from), 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    private static float pulse(float time, float from, float to) {
        return Math.min(ramp(time, from, from + 1f), 1f - ramp(time, to - 3f, to));
    }

    private static float eyeZoom(int phase, float time) {
        if (phase != ColossalSquidEntity.SUBMARINE_FINALE) return 0f;
        return ramp(time, 13f, 26f) * (1f - ramp(time, 28f, FINALE_STRIKE));
    }

    private static float kicks(float[][] kicks, float time) {
        float sum = 0f;
        for (float[] kick : kicks) {
            if (time >= kick[0]) sum += kick[1] * (float) Math.exp((kick[0] - time) / KICK_DECAY);
        }
        return sum;
    }

    private static float shake(int phase, float time) {
        return switch (phase) {
            case ColossalSquidEntity.SUBMARINE_SEIZE -> kicks(SEIZE_KICKS, time);
            case ColossalSquidEntity.SUBMARINE_SHAKE -> kicks(SHAKE_KICKS, time % 25f) + TREMOR;
            case ColossalSquidEntity.SUBMARINE_FINALE -> kicks(FINALE_KICKS, time) + (time < FINALE_STRIKE ? 0f : TREMOR * (1f - ramp(time, 48f, 60f)));
            default -> 0f;
        };
    }

    public static boolean directCamera(ViewportEvent.ComputeCameraAngles event, Player player) {
        if (squid == null || submarine == null || player.getVehicle() != submarine || !squid.isSubmarineInGrasp()) return false;
        float partialTick = (float) event.getPartialTick();
        int phase = squid.getSubmarinePhase();
        float time = phaseTime(partialTick);
        float yaw = event.getYaw();
        float pitch = event.getPitch();
        float thrash = 0f;

        if (isHeld()) {
            Vec3 aim = squid.submarineGazePoint(partialTick).subtract(player.getEyePosition(partialTick));
            float wantedYaw = (float) (Mth.atan2(aim.z, aim.x) * Mth.RAD_TO_DEG) - 90f;
            float wantedPitch = (float) (-(Mth.atan2(aim.y, aim.horizontalDistance()) * Mth.RAD_TO_DEG));
            float pull = 1f - (float) Math.exp(-Minecraft.getInstance().getTimer().getRealtimeDeltaTicks() * GAZE_PULL_SPEED);
            yaw = player.getYRot() + Mth.wrapDegrees(wantedYaw - player.getYRot()) * pull;
            pitch = Mth.clamp(player.getXRot() + Mth.wrapDegrees(wantedPitch - player.getXRot()) * pull, -90f, 90f);
            player.setYRot(yaw);
            player.yRotO = yaw;
            player.setXRot(pitch);
            player.xRotO = pitch;
            player.setYHeadRot(yaw);
            player.yHeadRotO = yaw;
            thrash = squid.submarineThrash(partialTick);
        }

        float strength = ClientConfig.CAMERA_SHAKE_INTENSITY.get().floatValue();
        float amplitude = shake(phase, time) * strength;
        event.setYaw(yaw + thrash * THRASH_FOLLOW * strength + amplitude * Mth.sin(time * 2.17f));
        event.setPitch(pitch + amplitude * 0.8f * Mth.cos(time * 1.61f));
        event.setRoll(event.getRoll() - thrash * THRASH_ROLL * strength + amplitude * 0.6f * Mth.sin(time * 1.22f));
        return true;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov() || !isHeld()) return;
        int phase = squid.getSubmarinePhase();
        float time = phaseTime((float) event.getPartialTick());
        double effect = Minecraft.getInstance().options.fovEffectScale().get();
        double window = submarine.getWindowDistance();
        double fov = event.getFOV();
        fov = Mth.lerp(eyeZoom(phase, time) * EYE_ZOOM * effect, fov, Math.min(fov, framing(EYE_HALF_SIZE, window + EYE_GAP)));
        event.setFOV(fov);
    }

    private static double framing(double halfSize, double distance) {
        return Math.toDegrees(2.0 * Math.atan(halfSize / distance));
    }
}
