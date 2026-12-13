package net.tiew.operationWild.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.effect.OWTrance;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class OWTranceClient {

    private static final int NOTE_INTERVAL = 7;
    private static final float BEAT_SPEED = 0.42f;
    private static final float HOP_HEIGHT = 0.09f;
    private static final float SWAY_DEGREES = 9f;
    private static final float TWIST_DEGREES = 28f;
    private static final float TWIST_SPEED = 0.105f;
    private static final float FADE_TICKS = 6f;

    private static final Set<Integer> PUSHED = new HashSet<>();
    private static ClientLevel trackedLevel;

    private OWTranceClient() {}

    public static void receive(int entityId, int ticks) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Entity entity = level.getEntity(entityId);
        if (entity == null) return;
        boolean wasEntranced = OWTrance.clientTranceStart(entity) >= 0 && OWTrance.isEntranced(entity);
        OWTrance.receive(entity, ticks);
        if (ticks > 0 && !wasEntranced) burst(level, entity);
    }

    public static float danceTime(LivingEntity entity, float partialTick) {
        long start = OWTrance.clientTranceStart(entity);
        if (start < 0L) return -1f;
        return entity.level().getGameTime() - start + partialTick;
    }

    public static float danceWeight(LivingEntity entity, float partialTick) {
        if (!OWTrance.isEntranced(entity)) return 0f;
        float time = danceTime(entity, partialTick);
        if (time < 0f) return 0f;
        float t = Mth.clamp(time / FADE_TICKS, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    public static float seed(Entity entity) {
        return (entity.getId() * 0.6180339f) % 1f * Mth.TWO_PI;
    }

    public static void danceHumanoid(HumanoidModel<?> model, LivingEntity entity, float ageInTicks) {
        float partialTick = Mth.clamp(ageInTicks - entity.tickCount, 0f, 1f);
        float weight = danceWeight(entity, partialTick);
        if (weight <= 0.001f) return;

        float time = danceTime(entity, partialTick);
        float phase = time * BEAT_SPEED + seed(entity);
        float wave = Mth.sin(phase);
        float counter = Mth.cos(phase);

        model.rightArm.xRot = Mth.lerp(weight, model.rightArm.xRot, -2.75f + wave * 0.32f);
        model.rightArm.yRot = Mth.lerp(weight, model.rightArm.yRot, 0.1f);
        model.rightArm.zRot = Mth.lerp(weight, model.rightArm.zRot, -0.3f - counter * 0.22f);
        model.leftArm.xRot = Mth.lerp(weight, model.leftArm.xRot, -2.75f - wave * 0.32f);
        model.leftArm.yRot = Mth.lerp(weight, model.leftArm.yRot, -0.1f);
        model.leftArm.zRot = Mth.lerp(weight, model.leftArm.zRot, 0.3f - counter * 0.22f);
        model.rightLeg.xRot = Mth.lerp(weight, model.rightLeg.xRot, Math.max(0f, wave) * -0.55f);
        model.leftLeg.xRot = Mth.lerp(weight, model.leftLeg.xRot, Math.max(0f, -wave) * -0.55f);
        model.rightLeg.zRot = Mth.lerp(weight, model.rightLeg.zRot, 0.06f);
        model.leftLeg.zRot = Mth.lerp(weight, model.leftLeg.zRot, -0.06f);
        model.head.zRot += wave * 0.28f * weight;
        model.head.xRot = Mth.lerp(weight, model.head.xRot, -0.15f + Math.abs(counter) * 0.18f);
        model.body.yRot += counter * 0.18f * weight;
        model.hat.copyFrom(model.head);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (danceWeight(entity, event.getPartialTick()) <= 0.001f) return;
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        applyDance(entity, poseStack, event.getPartialTick());
        PUSHED.add(entity.getId());
    }

    public static void applyDance(LivingEntity entity, PoseStack poseStack, float partialTick) {
        float weight = danceWeight(entity, partialTick);
        if (weight <= 0.001f) return;

        float time = danceTime(entity, partialTick);
        float phase = time * BEAT_SPEED + seed(entity);
        float scale = Math.max(0.4f, entity.getBbHeight());
        float hop = Math.abs(Mth.sin(phase)) * HOP_HEIGHT * scale * weight;
        float sway = Mth.sin(phase) * SWAY_DEGREES * weight;
        float twist = Mth.sin(time * TWIST_SPEED + seed(entity) * 2f) * TWIST_DEGREES * weight;

        poseStack.translate(0.0, hop, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(twist));
        poseStack.mulPose(Axis.ZP.rotationDegrees(sway));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
        if (PUSHED.remove(event.getEntity().getId())) event.getPoseStack().popPose();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level != trackedLevel) {
            OWTrance.clientTrances().clear();
            PUSHED.clear();
            trackedLevel = level;
        }
        if (level == null || mc.isPaused()) return;

        long now = level.getGameTime();
        Iterator<Map.Entry<Integer, long[]>> it = OWTrance.clientTrances().entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, long[]> entry = it.next();
            Entity entity = level.getEntity(entry.getKey());
            long[] window = entry.getValue();
            if (entity == null || !entity.isAlive() || now >= window[1]) {
                it.remove();
                continue;
            }
            long elapsed = now - window[0];
            if (elapsed % NOTE_INTERVAL == entity.getId() % NOTE_INTERVAL) note(level, entity);
        }
    }

    private static void note(ClientLevel level, Entity entity) {
        double x = entity.getX() + (level.random.nextDouble() - 0.5) * entity.getBbWidth();
        double y = entity.getY() + entity.getBbHeight() + 0.35 + level.random.nextDouble() * 0.2;
        double z = entity.getZ() + (level.random.nextDouble() - 0.5) * entity.getBbWidth();
        level.addParticle(ParticleTypes.NOTE, x, y, z, level.random.nextInt(25) / 24.0, 0.0, 0.0);
    }

    private static void burst(ClientLevel level, Entity entity) {
        for (int i = 0; i < 5; i++) note(level, entity);
        double y = entity.getY() + entity.getBbHeight() * 0.6;
        for (int i = 0; i < 6; i++) {
            double angle = i / 6.0 * Math.PI * 2.0;
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, entity.getX() + Math.cos(angle) * entity.getBbWidth(), y,
                    entity.getZ() + Math.sin(angle) * entity.getBbWidth(), 0.0, 0.02, 0.0);
        }
    }
}
