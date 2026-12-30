package net.tiew.operationWild.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.item.custom.AbyssalLanternItem;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

public final class AbyssalLanternGlow {

    private static final double WALL_GAP = 0.15;

    private static final float BULB_X = 3.25f / 16f;
    private static final float BULB_Y = 7.5f / 16f;
    private static final long SAMPLE_LIFETIME_MS = 150L;

    private static final Map<Integer, Sample> SAMPLES = new HashMap<>();
    private static boolean worldEntities;
    private static float worldFocal = 1f;

    private record Sample(boolean firstPerson, Vec3 point, long time) {}

    private AbyssalLanternGlow() {}

    public static void beginEntities(Matrix4f projection) {
        worldEntities = true;
        worldFocal = Math.abs(projection.m11());
        long now = System.currentTimeMillis();
        SAMPLES.values().removeIf(sample -> now - sample.time > SAMPLE_LIFETIME_MS);
    }

    public static void endEntities() {
        worldEntities = false;
    }

    public static void track(LivingEntity holder, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack) {
        if (!(holder instanceof Player player) || !(stack.getItem() instanceof AbyssalLanternItem)) return;
        boolean firstPerson = context.firstPerson();
        if (firstPerson ? !isFirstPerson(player) : !worldEntities) return;
        if (leftHand != (lanternSide(player) < 0)) return;

        Minecraft mc = Minecraft.getInstance();
        PoseStack display = new PoseStack();
        mc.getItemRenderer().getModel(stack, player.level(), player, 0).applyTransform(context, display, leftHand);
        Vector3f bulb = display.last().pose().transformPosition(new Vector3f(BULB_X - 0.5f, BULB_Y - 0.5f, 0f));
        poseStack.last().pose().transformPosition(bulb);
        RenderSystem.getModelViewMatrix().transformPosition(bulb);

        if (firstPerson) {
            float zoom = worldFocal > 0f ? Math.abs(RenderSystem.getProjectionMatrix().m11()) / worldFocal : 1f;
            SAMPLES.put(player.getId(), new Sample(true, new Vec3(bulb.x * zoom, bulb.y * zoom, bulb.z), System.currentTimeMillis()));
        } else {
            float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(false);
            Vec3 offset = toWorld(new Vec3(bulb)).subtract(player.getPosition(partialTick));
            SAMPLES.put(player.getId(), new Sample(false, offset, System.currentTimeMillis()));
        }
    }

    private static Vec3 toWorld(Vec3 viewPoint) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        return camera.getPosition().add(new Vec3(camera.rotation().transform(viewPoint.toVector3f())));
    }

    private static int lanternSide(Player player) {
        boolean main = player.getMainHandItem().getItem() instanceof AbyssalLanternItem;
        return (player.getMainArm() == HumanoidArm.RIGHT) == main ? 1 : -1;
    }

    public static boolean isFirstPerson(Player player) {
        Minecraft mc = Minecraft.getInstance();
        return player == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson();
    }

    public static float power(Player player, float partialTick) {
        if (!player.isAlive() || player.isSpectator() || !AbyssalLanternItem.isLit(player)) return 0f;
        float age = player.tickCount + partialTick + player.getId() * 7f;
        float breath = 0.94f + 0.06f * Mth.sin(age * 0.09f) * Mth.sin(age * 0.023f);
        return breath * (1f - OWChameleonBalmClient.coverage(player, partialTick));
    }

    public static Vec3 position(Player player, float partialTick) {
        Vec3 eye = player.getEyePosition(partialTick);
        boolean firstPerson = isFirstPerson(player);
        Sample sample = SAMPLES.get(player.getId());
        Vec3 lamp;
        if (sample == null || sample.firstPerson != firstPerson) lamp = restPosition(player, eye, firstPerson, partialTick);
        else lamp = firstPerson ? toWorld(sample.point) : player.getPosition(partialTick).add(sample.point);
        BlockHitResult wall = player.level().clip(new ClipContext(eye, lamp, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        return wall.getType() == HitResult.Type.MISS ? lamp : wall.getLocation().add(eye.subtract(lamp).normalize().scale(WALL_GAP));
    }

    private static Vec3 restPosition(Player player, Vec3 eye, boolean firstPerson, float partialTick) {
        int side = lanternSide(player);
        if (firstPerson) {
            Vec3 look = player.getViewVector(partialTick);
            Vec3 up = player.getUpVector(partialTick);
            return eye.add(look.scale(0.7)).add(look.cross(up).normalize().scale(0.4 * side)).add(up.scale(-0.2));
        }
        float yaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot) * Mth.DEG_TO_RAD;
        double scale = player.getScale();
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw)).scale(0.35 * scale);
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw)).scale(0.35 * side * scale);
        return eye.add(forward).add(right).add(0, -0.92 * scale, 0);
    }
}
