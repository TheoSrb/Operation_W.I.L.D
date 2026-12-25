package net.tiew.operationWild.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.misc.SlothStatus;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import net.tiew.operationWild.entity.skin.OWSkinFx;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class SlothStatusClient {

    private static final DustParticleOptions REWIND_DUST = new DustParticleOptions(new Vector3f(1.0f, 0.84f, 0.22f), 0.8f);
    private static final DustColorTransitionOptions REWIND_GLINT = new DustColorTransitionOptions(new Vector3f(1.0f, 0.92f, 0.4f), new Vector3f(0.95f, 0.62f, 0.12f), 0.9f);
    private static final DustParticleOptions MOSS_DUST = new DustParticleOptions(new Vector3f(0.36f, 0.55f, 0.2f), 0.9f);
    private static final DustColorTransitionOptions TIME_GLINT = new DustColorTransitionOptions(new Vector3f(1.0f, 0.86f, 0.42f), new Vector3f(0.55f, 0.95f, 0.45f), 0.7f);
    private static final DustParticleOptions TIME_MOTE = new DustParticleOptions(new Vector3f(1.0f, 0.93f, 0.62f), 0.5f);

    private static ClientLevel trackedLevel;

    private SlothStatusClient() {}

    public static void receive(int entityId, int kind, int ticks, String skin) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Entity entity = level.getEntity(entityId);
        if (entity == null) return;
        boolean wasActive = SlothStatus.isActive(entity, kind);
        SlothStatus.receive(entity, kind, ticks, skin);
        if (ticks > 0 && !wasActive) burst(level, entity, kind);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level != trackedLevel) {
            SlothStatus.clear();
            trackedLevel = level;
        }
        if (level == null || mc.isPaused()) return;

        List<Integer> stale = new ArrayList<>();
        for (int id : SlothStatus.trackedIds()) {
            Entity entity = level.getEntity(id);
            if (entity == null || !entity.isAlive()) {
                stale.add(id);
                continue;
            }
            boolean moss = SlothStatus.isActive(entity, SlothStatus.MOSS);
            boolean rewind = SlothStatus.isActive(entity, SlothStatus.REWIND);
            if (!moss && !rewind) {
                if (entity instanceof LivingEntity) timeShatter(level, entity);
                stale.add(id);
                continue;
            }
            if (moss && level.getGameTime() % 4 == 0) mossDrip(level, entity);
            if (moss && !rewind) timeAura(level, entity);
            if (rewind) rewindTrail(level, entity);
        }
        stale.forEach(SlothStatus::forget);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityTickPre(EntityTickEvent.Pre event) {
        Entity entity = event.getEntity();
        SlothStatus.setTickingFrozen(entity.level().isClientSide() && SlothStatus.isFrozenOnClient(entity));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityTickPost(EntityTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()) SlothStatus.setTickingFrozen(false);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderPre(RenderLivingEvent.Pre<?, ?> event) {
        SlothStatus.setRenderingRewind(SlothStatus.isActive(event.getEntity(), SlothStatus.REWIND));
        SlothStatus.setRenderingFrozen(SlothStatus.isFrozenOnClient(event.getEntity()));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderPost(RenderLivingEvent.Post<?, ?> event) {
        SlothStatus.setRenderingRewind(false);
        SlothStatus.setRenderingFrozen(false);
    }

    private static void mossDrip(ClientLevel level, Entity entity) {
        RandomSource random = level.getRandom();
        BlockParticleOption moss = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState());
        double w = entity.getBbWidth() * 0.6;
        double x = entity.getX() + (random.nextDouble() - 0.5) * w * 2;
        double y = entity.getY() + random.nextDouble() * entity.getBbHeight();
        double z = entity.getZ() + (random.nextDouble() - 0.5) * w * 2;
        level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), moss), x, y, z, 0, -0.05, 0);
        if (random.nextInt(3) == 0) level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), MOSS_DUST), x, y, z, 0, 0, 0);
        if (random.nextInt(5) == 0) level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), ParticleTypes.FALLING_SPORE_BLOSSOM), x, entity.getY() + entity.getBbHeight(), z, 0, 0, 0);
    }

    private static void timeAura(ClientLevel level, Entity entity) {
        RandomSource random = level.getRandom();
        long time = level.getGameTime();
        double radius = entity.getBbWidth() * 0.75 + 0.35;
        double height = entity.getBbHeight();
        for (int i = 0; i < 2; i++) {
            double angle = time * 0.16 + i * Math.PI;
            double y = entity.getY() + height * (0.5 + 0.38 * Math.sin(time * 0.07 + i * 1.7));
            level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), TIME_GLINT), entity.getX() + Math.cos(angle) * radius, y, entity.getZ() + Math.sin(angle) * radius, 0, 0, 0);
        }
        if (time % 3 == 0) {
            double angle = random.nextDouble() * Math.PI * 2;
            double far = radius + 0.6 + random.nextDouble() * 0.5;
            double y = entity.getY() + random.nextDouble() * height;
            level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), ParticleTypes.ENCHANT), entity.getX() + Math.cos(angle) * far, y + 0.6, entity.getZ() + Math.sin(angle) * far,
                    -Math.cos(angle) * far, -0.6, -Math.sin(angle) * far);
        }
        if (time % 5 == 0) {
            double x = entity.getX() + (random.nextDouble() - 0.5) * (radius * 2.4);
            double y = entity.getY() + random.nextDouble() * (height + 0.4);
            double z = entity.getZ() + (random.nextDouble() - 0.5) * (radius * 2.4);
            level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), TIME_MOTE), x, y, z, 0, 0, 0);
        }
    }

    private static void timeShatter(ClientLevel level, Entity entity) {
        RandomSource random = level.getRandom();
        double height = entity.getBbHeight();
        for (int i = 0; i < 16; i++) {
            double angle = i * (Math.PI * 2 / 16);
            double y = entity.getY() + random.nextDouble() * height;
            double speed = 0.08 + random.nextDouble() * 0.06;
            level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), TIME_GLINT), entity.getX(), y, entity.getZ(), 0, 0, 0);
            level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), ParticleTypes.END_ROD), entity.getX() + Math.cos(angle) * 0.3, y, entity.getZ() + Math.sin(angle) * 0.3,
                    Math.cos(angle) * speed, 0.02, Math.sin(angle) * speed);
        }
    }

    private static void rewindTrail(ClientLevel level, Entity entity) {
        RandomSource random = level.getRandom();
        double w = entity.getBbWidth() * 0.7;
        for (int i = 0; i < 2; i++) {
            double x = entity.getX() + (random.nextDouble() - 0.5) * w * 2;
            double y = entity.getY() + random.nextDouble() * entity.getBbHeight();
            double z = entity.getZ() + (random.nextDouble() - 0.5) * w * 2;
            level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), REWIND_GLINT), x, y, z, 0, 0, 0);
            level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), REWIND_DUST), x, y, z, 0, 0, 0);
        }
    }

    private static void burst(ClientLevel level, Entity entity, int kind) {
        RandomSource random = level.getRandom();
        int count = entity instanceof LivingEntity ? 14 : 6;
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = entity.getBbWidth() * 0.7 + 0.2;
            double x = entity.getX() + Math.cos(angle) * radius;
            double y = entity.getY() + random.nextDouble() * entity.getBbHeight();
            double z = entity.getZ() + Math.sin(angle) * radius;
            if (kind == SlothStatus.REWIND) {
                level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), ParticleTypes.WAX_ON), x, y, z, -Math.cos(angle) * 2.0, 0.4, -Math.sin(angle) * 2.0);
                level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), REWIND_GLINT), x, y, z, 0, 0, 0);
            } else {
                level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), MOSS_DUST), x, y, z, 0, 0, 0);
                level.addParticle(OWSkinFx.tint(SlothStatus.skin(entity), new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState())), x, y, z, 0, 0.1, 0);
            }
        }
    }
}
