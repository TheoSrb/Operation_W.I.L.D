package net.tiew.operationWild.entity.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class TigerGhostRenderer {

    private static final float GHOST_ALPHA = 0.45f;
    private static final DustParticleOptions LOCK_DUST = new DustParticleOptions(new Vector3f(0.95f, 0.08f, 0.05f), 1.1f);

    private static TigerEntity ghostEntity = null;
    private static int lockedTargetId = -1;
    private static long lastLockParticleTick = -1L;

    public static void clearLock() {
        lockedTargetId = -1;
    }

    @Nullable
    public static LivingEntity resolveLockedTarget(TigerEntity tiger, double range) {
        if (lockedTargetId == -1) return null;
        Entity entity = tiger.level().getEntity(lockedTargetId);
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) return null;
        double flat = Math.sqrt(Mth.square(living.getX() - tiger.getX()) + Mth.square(living.getZ() - tiger.getZ()));
        return flat <= range + 1.0 ? living : null;
    }

    public static float chargeFactor(long elapsedMs) {
        long min = OWAttacksConstants.Tiger.BOND_MIN_CHARGE_MS;
        long max = OWAttacksConstants.Tiger.BOND_MAX_CHARGE_MS;
        if (elapsedMs <= min) return 0f;
        return (float) Math.min(1.0, (double) (elapsedMs - min) / (max - min));
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        if (!(mc.player.getRootVehicle() instanceof TigerEntity tiger)) {
            ghostEntity = null;
            lockedTargetId = -1;
            if (OWAttackLogic.isShowGhost()) {
                OWAttackLogic.isCharging = false;
            }
            return;
        }

        if (!OWAttackLogic.isCharging || !OWAttackLogic.isShowGhost()) {
            ghostEntity = null;
            return;
        }

        long elapsed = System.currentTimeMillis() - OWAttackLogic.chargeStartMs;
        float factor = chargeFactor(elapsed);
        double range = TigerEntity.bondRange(factor);
        double shownDistance = elapsed < OWAttacksConstants.Tiger.BOND_MIN_CHARGE_MS
                ? range * elapsed / (double) OWAttacksConstants.Tiger.BOND_MIN_CHARGE_MS
                : range;

        LivingEntity target = tiger.findBondTarget(mc.player, range);
        int targetId = target != null ? target.getId() : -1;
        if (targetId != lockedTargetId) {
            lockedTargetId = targetId;
            if (target != null) {
                mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                        SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.PLAYERS, 0.7f, 1.6f, false);
            }
        }

        Vec3 tigerPos = tiger.position();
        Vec3 ghostPos;
        float ghostYaw;
        if (target != null) {
            Vec3 toTarget = new Vec3(target.getX() - tigerPos.x, 0, target.getZ() - tigerPos.z);
            double distance = Math.min(range, toTarget.length());
            Vec3 dir = toTarget.lengthSqr() > 1.0E-6 ? toTarget.normalize() : Vec3.ZERO;
            ghostPos = tigerPos.add(dir.scale(Math.min(distance, shownDistance)));
            ghostYaw = -(float) (Mth.atan2(dir.x, dir.z)) * Mth.RAD_TO_DEG;
            spawnLockParticles(mc, target);
        } else {
            Vec3 look = mc.player.getLookAngle();
            Vec3 horizontal = new Vec3(look.x, 0, look.z);
            if (horizontal.lengthSqr() > 1.0E-7) horizontal = horizontal.normalize();
            ghostPos = tigerPos.add(horizontal.scale(shownDistance));
            ghostYaw = tiger.getYRot();
        }
        ghostPos = snapToGround(mc, tiger, ghostPos);

        if (ghostEntity == null) {
            ghostEntity = OWEntityRegistry.TIGER.get().create(mc.level);
            if (ghostEntity == null) return;
            ghostEntity.isPreparing = true;
            ghostEntity.preparingLeapAnimationState.start(tiger.tickCount);
        }

        ghostEntity.setVariant(tiger.getVariant());
        ghostEntity.setInitialVariant(tiger.getInitialVariant());
        ghostEntity.setPos(ghostPos.x, ghostPos.y, ghostPos.z);
        ghostEntity.isPreparing = true;
        ghostEntity.setYRot(ghostYaw);
        ghostEntity.yRotO = ghostYaw;
        ghostEntity.yBodyRot = ghostYaw;
        ghostEntity.yBodyRotO = ghostYaw;
        ghostEntity.yHeadRot = ghostYaw;
        ghostEntity.yHeadRotO = ghostYaw;

        Vec3 camPos = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        TigerRenderer.ghostAlpha = GHOST_ALPHA;
        boolean prevSuppress = OWEntityRenderer.SUPPRESS_INFO_IN_GUI;
        OWEntityRenderer.SUPPRESS_INFO_IN_GUI = true;
        try {
            mc.getEntityRenderDispatcher().render(
                    ghostEntity,
                    ghostPos.x - camPos.x,
                    ghostPos.y - camPos.y,
                    ghostPos.z - camPos.z,
                    ghostEntity.getYRot(),
                    event.getPartialTick().getGameTimeDeltaPartialTick(true),
                    poseStack,
                    bufferSource,
                    LightTexture.FULL_BRIGHT
            );
        } finally {
            TigerRenderer.ghostAlpha = 0f;
            OWEntityRenderer.SUPPRESS_INFO_IN_GUI = prevSuppress;
        }
    }

    private static Vec3 snapToGround(Minecraft mc, TigerEntity tiger, Vec3 pos) {
        Vec3 top = new Vec3(pos.x, pos.y + 3.0, pos.z);
        Vec3 bottom = new Vec3(pos.x, pos.y - 8.0, pos.z);
        HitResult hit = mc.level.clip(new ClipContext(top, bottom, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, tiger));
        return hit.getType() == HitResult.Type.MISS ? pos : new Vec3(pos.x, hit.getLocation().y, pos.z);
    }

    private static void spawnLockParticles(Minecraft mc, LivingEntity target) {
        long tick = mc.level.getGameTime();
        if (tick == lastLockParticleTick) return;
        lastLockParticleTick = tick;
        double radius = Math.max(0.6, target.getBbWidth() * 0.75);
        double y = target.getY() + 0.1;
        for (int i = 0; i < 4; i++) {
            double angle = (tick * 0.35) + i * (Math.PI / 2.0);
            mc.level.addParticle(LOCK_DUST, target.getX() + Math.cos(angle) * radius, y,
                    target.getZ() + Math.sin(angle) * radius, 0, 0.02, 0);
        }
        mc.level.addParticle(LOCK_DUST, target.getX(), target.getY() + target.getBbHeight() + 0.5, target.getZ(), 0, 0, 0);
    }
}
