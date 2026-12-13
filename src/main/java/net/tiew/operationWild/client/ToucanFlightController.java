package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.flying.ToucanEntity;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Toucan;
import net.tiew.operationWild.networking.packets.to_server.ToucanGlidePacket;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ToucanFlightController {

    private static final int CONFIRM_TIMEOUT_TICKS = 15;
    private static final double LIFT_ARRIVAL_MARGIN = 0.25;
    private static final double STUCK_RISE = 0.02;
    private static final int RING_POINTS = 14;
    private static final double RING_RADIUS = 0.75;
    private static final DustParticleOptions RING_OPEN = new DustParticleOptions(new Vector3f(0.96f, 0.62f, 0.19f), 1.1f);
    private static final DustParticleOptions RING_BLOCKED = new DustParticleOptions(new Vector3f(0.85f, 0.2f, 0.15f), 1.1f);
    private static final DustParticleOptions RING_TRAIL = new DustParticleOptions(new Vector3f(1f, 0.85f, 0.45f), 0.7f);
    private static final float DIVE_PITCH_RANGE = 60f;
    private static final double GLIDE_BRAKE = 0.55;
    private static final double GLIDE_CLIMB_SPEED_LOSS = 0.25;

    private static final int LIFT_IDLE = 0;
    private static final int LIFT_PENDING = 1;
    private static final int LIFT_RISE = 2;
    private static final int LIFT_HOVER = 3;

    private static int liftState = LIFT_IDLE;
    private static int liftToucanId = -1;
    private static int liftSerialBefore = 0;
    private static int liftTicks = 0;
    private static int liftStuckTicks = 0;
    private static int hoverLeft = 0;
    private static double liftTargetY = 0;
    private static double liftSpeed = 0;
    private static double lastY = 0;
    private static float spiralAngle = 0f;
    private static Vec3 spiral = Vec3.ZERO;

    private static boolean gliding = false;
    private static Vec3 glideVelocity = Vec3.ZERO;
    private static int flapCooldown = 0;
    private static boolean jumpWasDown = false;
    private static boolean glideAfterLift = false;

    private ToucanFlightController() {}

    public static void predictLift(ToucanEntity toucan, float factor) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        stopGlide(false);
        liftState = LIFT_PENDING;
        liftToucanId = toucan.getId();
        liftSerialBefore = toucan.getLiftSerial();
        liftTicks = 0;
        liftStuckTicks = 0;
        liftTargetY = player.getY() + reachableBlocks(player, toucan.liftBlocks(factor));
        liftSpeed = Mth.lerp(factor, Toucan.LIFT_RISE_SPEED_MIN, Toucan.LIFT_RISE_SPEED_MAX);
        lastY = player.getY();
        spiralAngle = player.getYRot();
        spiral = Vec3.ZERO;
        hoverLeft = toucan.liftHoverTicks();
    }

    public static void cancelLift() {
        liftState = LIFT_IDLE;
        spiral = Vec3.ZERO;
    }

    public static boolean isLifting() {
        return liftState != LIFT_IDLE;
    }

    public static boolean isGliding() {
        return gliding;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() || !player.isLocalPlayer()) return;

        ToucanEntity toucan = ToucanEntity.carriedOn(player);
        if (flapCooldown > 0) flapCooldown--;
        if (toucan == null || !toucan.isTame()) {
            if (liftState != LIFT_IDLE) cancelLift();
            if (gliding) stopGlide(false);
            jumpWasDown = false;
            return;
        }

        tickChargePreview(player, toucan);
        if (liftState != LIFT_IDLE) tickLift(player, toucan);
        if (liftState == LIFT_IDLE) tickGlide(player, toucan);
        toucan.reportLocalFlight(liftState != LIFT_IDLE, liftState == LIFT_PENDING || liftState == LIFT_RISE, gliding);
    }

    private static void tickLift(Player player, ToucanEntity toucan) {
        if (toucan.getId() != liftToucanId || player.isPassenger() || player.getAbilities().flying || player.isFallFlying()) {
            cancelLift();
            return;
        }

        if (liftState == LIFT_PENDING) {
            if (toucan.getLiftSerial() != liftSerialBefore && toucan.isLifting()) {
                liftState = LIFT_RISE;
                liftTargetY = Math.min(liftTargetY, toucan.getLiftTargetY());
                hoverLeft = toucan.getSyncedLiftHoverTicks();
            } else if (++liftTicks > CONFIRM_TIMEOUT_TICKS) {
                cancelLift();
                return;
            }
        }

        liftTicks++;
        double y = player.getY();
        Vec3 motion = player.getDeltaMovement();
        Vec3 own = new Vec3(motion.x - spiral.x, 0, motion.z - spiral.z).scale(Toucan.LIFT_HORIZONTAL_DAMPING);

        if (liftState == LIFT_PENDING || liftState == LIFT_RISE) {
            float ramp = Mth.clamp(liftTicks / (float) Toucan.LIFT_RAMP_TICKS, 0f, 1f);
            ramp = ramp * ramp * (3f - 2f * ramp);
            double remaining = liftTargetY - y;
            double vy = Math.min(liftSpeed * Math.max(ramp, 0.35f),
                    Math.max(Toucan.LIFT_ARRIVAL_MIN_SPEED, remaining * Toucan.LIFT_ARRIVAL_GAIN));
            vy = Math.min(vy, Math.max(0.0, remaining));

            spiralAngle += Toucan.LIFT_SPIRAL_DEGREES_PER_TICK;
            float radians = spiralAngle * Mth.DEG_TO_RAD;
            spiral = new Vec3(Mth.cos(radians), 0, Mth.sin(radians)).scale(Toucan.LIFT_SPIRAL_SPEED * ramp);

            player.setDeltaMovement(own.x + spiral.x, vy, own.z + spiral.z);
            player.resetFallDistance();
            spawnLiftTrail(player, liftTicks);

            boolean bumped = player.verticalCollision && !player.onGround() && liftTicks > 2;
            liftStuckTicks = liftTicks > Toucan.LIFT_RAMP_TICKS + 2 && y - lastY < STUCK_RISE ? liftStuckTicks + 1 : 0;
            lastY = y;
            if (remaining <= LIFT_ARRIVAL_MARGIN || bumped || liftStuckTicks >= Toucan.LIFT_STUCK_TICKS
                    || liftTicks >= Toucan.LIFT_MAX_RISE_TICKS) {
                liftState = LIFT_HOVER;
                spiral = spiral.scale(0.5);
            }
            return;
        }

        spiral = spiral.scale(0.7);
        player.setDeltaMovement(own.x + spiral.x, -Toucan.LIFT_HOVER_SINK, own.z + spiral.z);
        player.resetFallDistance();
        if (--hoverLeft > 0 && !player.onGround()) return;

        cancelLift();
        if (!player.onGround()) {
            glideAfterLift = true;
            startGlide(player, toucan);
        }
    }

    private static void tickGlide(Player player, ToucanEntity toucan) {
        Minecraft mc = Minecraft.getInstance();
        boolean jumpDown = mc.options.keyJump.isDown();
        boolean jumpPressed = jumpDown && !jumpWasDown;
        jumpWasDown = jumpDown;

        boolean blocked = player.onGround() || player.isInWater() || player.isInLava() || player.isPassenger()
                || player.isFallFlying() || player.getAbilities().flying || player.onClimbable() || player.isSpectator();
        boolean folded = player.isShiftKeyDown();

        if (!gliding) {
            if (blocked || folded || mc.screen != null) {
                if (player.onGround()) glideAfterLift = false;
                return;
            }
            boolean falling = player.getDeltaMovement().y < 0 && player.fallDistance >= Toucan.GLIDE_TRIGGER_FALL;
            if (falling || glideAfterLift) startGlide(player, toucan);
            if (!gliding) return;
        }

        if (blocked || folded) {
            stopGlide(true);
            if (player.onGround()) glideAfterLift = false;
            return;
        }

        Vec3 actual = player.getDeltaMovement();
        if (player.horizontalCollision) glideVelocity = new Vec3(actual.x, glideVelocity.y, actual.z);
        if (player.verticalCollision && actual.y > glideVelocity.y) glideVelocity = new Vec3(glideVelocity.x, actual.y, glideVelocity.z);

        float pitch = player.getXRot();
        float dive = Mth.clamp(pitch / DIVE_PITCH_RANGE, 0f, 1f);
        float climb = Mth.clamp(-pitch / DIVE_PITCH_RANGE, 0f, 1f);
        double sink = Mth.lerp(dive, Toucan.GLIDE_SINK, Toucan.GLIDE_DIVE_SINK);
        double speed = Toucan.GLIDE_SPEED + Toucan.GLIDE_DIVE_SPEED_BONUS * dive - Toucan.GLIDE_SPEED * GLIDE_CLIMB_SPEED_LOSS * climb;
        if (player.zza < 0) speed *= GLIDE_BRAKE;

        Vec3 heading = Vec3.directionFromRotation(0f, player.getYRot()).scale(speed);
        Vec3 horizontal = new Vec3(glideVelocity.x, 0, glideVelocity.z);
        horizontal = horizontal.add(heading.subtract(horizontal).scale(Toucan.GLIDE_ACCELERATION + 0.1 * dive));
        double vy = glideVelocity.y + (-sink - glideVelocity.y) * Toucan.GLIDE_SINK_RESPONSE;

        if (jumpPressed && flapCooldown <= 0 && !toucan.isLifting()) {
            if (toucan.lacksVitalEnergyFor(Toucan.GLIDE_FLAP_ENERGY)) {
                toucan.canShowVitalEnergyLack = true;
                flapCooldown = 6;
            } else {
                vy = Math.max(vy, 0.0) + Toucan.GLIDE_FLAP_LIFT;
                flapCooldown = Toucan.GLIDE_FLAP_COOLDOWN_TICKS;
                toucan.playLocalFlap();
                PacketDistributor.sendToServer(new ToucanGlidePacket(ToucanGlidePacket.FLAP));
            }
        }

        glideVelocity = new Vec3(horizontal.x, vy, horizontal.z);
        player.setDeltaMovement(glideVelocity);
        player.resetFallDistance();
    }

    private static void startGlide(Player player, ToucanEntity toucan) {
        if (gliding) return;
        gliding = true;
        glideAfterLift = false;
        Vec3 motion = player.getDeltaMovement();
        glideVelocity = new Vec3(motion.x, Math.max(motion.y, -Toucan.GLIDE_DIVE_SINK), motion.z);
        player.level().playLocalSound(player.getX(), player.getY() + 1.8, player.getZ(), SoundEvents.PARROT_FLY, SoundSource.PLAYERS,
                0.7f, 1.3f, false);
        PacketDistributor.sendToServer(new ToucanGlidePacket(ToucanGlidePacket.START));
    }

    private static void stopGlide(boolean notify) {
        if (!gliding) return;
        gliding = false;
        glideVelocity = Vec3.ZERO;
        if (notify) PacketDistributor.sendToServer(new ToucanGlidePacket(ToucanGlidePacket.STOP));
    }

    private static void tickChargePreview(Player player, ToucanEntity toucan) {
        if (!OWAttackLogic.isToucanLiftCharging()) return;
        int wanted = toucan.liftBlocks(OWAttackLogic.toucanLiftFactor());
        int reachable = reachableBlocks(player, wanted);
        boolean open = reachable >= wanted;

        double y = player.getY() + reachable;
        float turn = (player.tickCount % 40) / 40f * Mth.TWO_PI;
        for (int i = 0; i < RING_POINTS; i++) {
            double angle = turn + i / (double) RING_POINTS * Math.PI * 2.0;
            player.level().addParticle(open ? RING_OPEN : RING_BLOCKED, player.getX() + Math.cos(angle) * RING_RADIUS, y,
                    player.getZ() + Math.sin(angle) * RING_RADIUS, 0, 0, 0);
        }
        if (player.tickCount % 3 == 0) {
            for (double step = 1.0; step < reachable; step += 2.0) {
                player.level().addParticle(RING_TRAIL, player.getX(), player.getY() + step, player.getZ(), 0, 0, 0);
            }
        }
    }

    private static int reachableBlocks(Player player, int wanted) {
        AABB box = player.getBoundingBox();
        for (int i = 1; i <= wanted; i++) {
            if (!player.level().noCollision(player, box.move(0, i, 0))) return Math.max(0, i - 1);
        }
        return wanted;
    }

    private static void spawnLiftTrail(Player player, int ticks) {
        if (ticks % 2 != 0) return;
        double angle = spiralAngle * Mth.DEG_TO_RAD + Math.PI;
        player.level().addParticle(net.minecraft.core.particles.ParticleTypes.CLOUD,
                player.getX() + Math.cos(angle) * 0.6, player.getY() + 1.9, player.getZ() + Math.sin(angle) * 0.6, 0, -0.05, 0);
    }
}
