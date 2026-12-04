package net.tiew.operationWild.client;

import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.core.OWKeysBinding;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.ClientConfig;
import net.tiew.operationWild.entity.OWEntity;
import org.joml.Vector3f;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWShoulderCamera {

    public static final float SHOULDER_RATIO = 0.3f;
    private static final float BLEND_SPEED = 7f;
    private static final double WALL_MARGIN = 0.25;

    private static float blend;
    private static long lastFrameMs;

    private OWShoulderCamera() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (OWKeysBinding.OW_SHOULDER_CAMERA.consumeClick()) {
            if (mc.player == null || !(mc.player.getVehicle() instanceof OWEntity)) continue;
            ClientConfig.ShoulderCamera next = switch (ClientConfig.get(ClientConfig.MOUNTED_SHOULDER_CAMERA)) {
                case RIGHT -> ClientConfig.ShoulderCamera.LEFT;
                case LEFT -> ClientConfig.ShoulderCamera.NONE;
                case NONE -> ClientConfig.ShoulderCamera.RIGHT;
            };
            if (ClientConfig.SPEC.isLoaded()) {
                ClientConfig.MOUNTED_SHOULDER_CAMERA.set(next);
                ClientConfig.MOUNTED_SHOULDER_CAMERA.save();
            }
            mc.gui.setOverlayMessage(Component.translatable("message.ow.shoulder_camera", next.getTranslatedName())
                    .withStyle(Style.EMPTY.withColor(0xE8DCC0)), false);
        }
    }

    public static float side() {
        return switch (ClientConfig.get(ClientConfig.MOUNTED_SHOULDER_CAMERA)) {
            case RIGHT -> 1f;
            case LEFT -> -1f;
            case NONE -> 0f;
        };
    }

    public static boolean isActive(Entity entity, boolean detached, boolean thirdPersonReverse) {
        return detached && !thirdPersonReverse && entity.getVehicle() instanceof OWEntity;
    }

    public static Vec3 offset(Camera camera, BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float cameraDistance) {
        long now = Util.getMillis();
        float dt = lastFrameMs == 0L ? 0f : Math.min(0.1f, (now - lastFrameMs) / 1000f);
        lastFrameMs = now;

        float target = isActive(entity, detached, thirdPersonReverse) ? side() : 0f;
        blend += (target - blend) * Math.min(1f, dt * BLEND_SPEED);
        if (Math.abs(blend) < 0.002f && target == 0f) {
            blend = 0f;
            return Vec3.ZERO;
        }
        if (!detached) return Vec3.ZERO;

        Vector3f left = camera.getLeftVector();
        double lateral = -blend * SHOULDER_RATIO * cameraDistance;
        Vec3 from = camera.getPosition();
        Vec3 shift = new Vec3(left.x() * lateral, left.y() * lateral, left.z() * lateral);
        double length = shift.length();
        if (length < 1.0E-4) return Vec3.ZERO;

        Vec3 dir = shift.scale(1.0 / length);
        Vec3 to = from.add(dir.scale(length + WALL_MARGIN));
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity));
        if (hit.getType() != HitResult.Type.MISS) {
            double free = Math.max(0.0, from.distanceTo(hit.getLocation()) - WALL_MARGIN);
            return dir.scale(Math.min(length, free));
        }
        return shift;
    }
}
