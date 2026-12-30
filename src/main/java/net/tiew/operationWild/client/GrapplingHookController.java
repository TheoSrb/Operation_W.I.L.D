package net.tiew.operationWild.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.GrapplingHookEntity;
import net.tiew.operationWild.networking.packets.to_server.ReleaseGrapplingHookPacket;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class GrapplingHookController {

    private static final double PULL_SPEED = 0.95;
    private static final double RESPONSE = 0.22;
    private static final double BRAKING = 0.45;
    private static final double ARRIVAL = 0.35;
    private static final double CLIMB_SPEED = 0.32;
    private static final double HOP_UP = 0.62;
    private static final double HOP_FORWARD = 0.22;
    private static final double SWING_LIFT = 0.25;

    private static Vec3 motion;
    private static boolean jumpHeld;
    private static boolean sneakHeld;

    private GrapplingHookController() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) return;
        boolean jump = player.input.jumping;
        boolean sneak = player.input.shiftKeyDown;
        boolean jumped = jump && !jumpHeld;
        boolean crouched = sneak && !sneakHeld;
        jumpHeld = jump;
        sneakHeld = sneak;

        GrapplingHookEntity hook = GrapplingHookEntity.activeOf(player);
        if (hook == null || !hook.isAnchored() || player.isPassenger() || player.isFallFlying() || player.getAbilities().flying) {
            motion = null;
            return;
        }

        Vec3 way = hook.restingPoint(player).subtract(player.position());
        double distance = way.length();
        boolean arrived = distance < ARRIVAL;
        if (motion == null) motion = player.getDeltaMovement();
        if (crouched) {
            release(hook);
            return;
        }
        if (jumped) {
            release(hook);
            hop(player, distance < 1.2);
            return;
        }
        if (arrived && hook.getFace() == Direction.UP) {
            release(hook);
            player.setDeltaMovement(player.getDeltaMovement().scale(0.4));
            return;
        }

        player.resetFallDistance();
        if (arrived) {
            motion = way.scale(0.5);
        } else {
            Vec3 pull = way.scale(Math.min(PULL_SPEED, distance * BRAKING) / distance);
            motion = motion.lerp(pull, RESPONSE);
            if (distance < 2.0) motion = motion.lerp(pull, 0.6);
            if (player.horizontalCollision && way.y > 0.2) motion = new Vec3(motion.x, Math.max(motion.y, CLIMB_SPEED), motion.z);
        }
        player.setDeltaMovement(motion);
    }

    private static void hop(LocalPlayer player, boolean hanging) {
        if (!hanging) {
            player.setDeltaMovement(player.getDeltaMovement().add(0, SWING_LIFT, 0));
            return;
        }
        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot()).scale(HOP_FORWARD);
        player.setDeltaMovement(forward.x, HOP_UP, forward.z);
    }

    private static void release(GrapplingHookEntity hook) {
        hook.letGo();
        motion = null;
        PacketDistributor.sendToServer(new ReleaseGrapplingHookPacket());
    }
}
