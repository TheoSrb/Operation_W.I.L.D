package net.tiew.operationWild.entity.skin;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = OperationWild.MOD_ID)
public final class OWSkinEffects {

    private static final int AMBIENT_CHANCE = 14;
    private static final int FINISHER_COMBO = 3;
    private static final float HIT_VOLUME = 0.8f;
    private static final float SWING_VOLUME = 0.35f;

    private OWSkinEffects() {
    }

    private static @Nullable OWCosmeticSkin themed(@Nullable OWEntity entity) {
        OWCosmeticSkin skin = entity == null ? null : OWCosmeticSkins.of(entity);
        return skin == null || skin.theme() == null ? null : skin;
    }

    public static void onAttackStarted(OWEntity attacker) {
        if (!(attacker.level() instanceof ServerLevel level)) return;
        OWCosmeticSkin skin = themed(attacker);
        if (skin == null || !skin.legendary()) return;
        Vec3 mouth = front(attacker, 0.9);
        double reach = attacker.getBbWidth() * 0.3;
        level.sendParticles(skin.theme().particle(), mouth.x, mouth.y, mouth.z, 8, reach, reach * 0.6, reach, 0.05);
        play(level, attacker.position(), attacker, skin.theme(), SWING_VOLUME, 1.25f);
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (event.getNewDamage() <= 0f || !(target.level() instanceof ServerLevel level)) return;
        if (!(event.getSource().getEntity() instanceof OWEntity attacker) || attacker == target) return;
        OWCosmeticSkin skin = themed(attacker);
        if (skin == null) return;

        OWSkinTheme theme = skin.theme();
        Vec3 center = target.position().add(0, target.getBbHeight() * 0.55, 0);
        double spread = Mth.clamp(target.getBbWidth() * 0.4, 0.2, 1.6);
        int count = skin.legendary() ? 16 : 10;
        level.sendParticles(theme.particle(), center.x, center.y, center.z, count, spread, spread, spread, 0.08);
        level.sendParticles(theme.accent(), center.x, center.y, center.z, count / 2, spread, spread, spread, 0.04);
        play(level, center, attacker, theme, HIT_VOLUME, 1f);

        boolean ranged = event.getSource().getDirectEntity() instanceof Projectile;
        boolean finisher = attacker.getComboAttack() == FINISHER_COMBO || !attacker.isCombo();
        if (skin.legendary() && finisher && !ranged) signature(level, attacker, target, theme);
    }

    private static void signature(ServerLevel level, OWEntity attacker, LivingEntity target, OWSkinTheme theme) {
        Vec3 feet = target.position();
        double radius = Mth.clamp(target.getBbWidth() * 0.9 + 0.6, 1.1, 3.5);
        double height = Mth.clamp(target.getBbHeight() * 1.4, 1.6, 5.0);
        ParticleOptions main = theme.particle();
        ParticleOptions accent = theme.accent();
        switch (theme.shape) {
            case BURST -> {
                Vec3 center = feet.add(0, target.getBbHeight() * 0.5, 0);
                level.sendParticles(main, center.x, center.y, center.z, 26, radius * 0.45, radius * 0.4, radius * 0.45, 0.22);
            }
            case RING -> ring(level, main, accent, feet.add(0, 0.2, 0), radius, 26, 0.0);
            case WAVE -> {
                for (int i = 1; i <= 3; i++) ring(level, main, accent, feet.add(0, 0.15, 0), radius * i * 0.6, 12 + i * 6, 0.02);
            }
            case PILLAR -> {
                for (int i = 0; i < 18; i++) {
                    level.sendParticles(i % 3 == 0 ? accent : main, feet.x, feet.y + height * i / 18.0, feet.z, 2, 0.16, 0.05, 0.16, 0.01);
                }
            }
            case SPIRAL -> {
                for (int i = 0; i < 30; i++) {
                    double angle = i * 0.62;
                    double shrink = radius * (1.0 - i / 45.0);
                    level.sendParticles(i % 4 == 0 ? accent : main, feet.x + Math.cos(angle) * shrink, feet.y + height * i / 30.0,
                            feet.z + Math.sin(angle) * shrink, 1, 0, 0, 0, 0.0);
                }
            }
            case RAIN -> {
                level.sendParticles(main, feet.x, feet.y + height + 0.4, feet.z, 28, radius * 0.6, 0.25, radius * 0.6, 0.02);
                level.sendParticles(accent, feet.x, feet.y + height * 0.6, feet.z, 10, radius * 0.5, 0.3, radius * 0.5, 0.02);
            }
            case SLASH -> {
                Vec3 side = target.position().subtract(attacker.position()).normalize().yRot(Mth.HALF_PI);
                for (int i = -6; i <= 6; i++) {
                    Vec3 point = feet.add(side.scale(i * radius / 7.0)).add(0, target.getBbHeight() * 0.55 + i * 0.09, 0);
                    level.sendParticles(i % 4 == 0 ? accent : main, point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0.0);
                }
            }
            case TRIPLE -> {
                Vec3 origin = front(attacker, 0.8);
                Vec3 end = feet.add(0, target.getBbHeight() * 0.5, 0);
                Vec3 side = end.subtract(origin).normalize().yRot(Mth.HALF_PI);
                for (int ray = -1; ray <= 1; ray++) {
                    for (int i = 0; i < 10; i++) {
                        double progress = i / 9.0;
                        Vec3 point = origin.lerp(end, progress).add(side.scale(ray * radius * 0.7 * Math.sin(progress * Math.PI)));
                        level.sendParticles(i % 3 == 0 ? accent : main, point.x, point.y, point.z, 1, 0.05, 0.05, 0.05, 0.0);
                    }
                }
            }
        }
    }

    private static void ring(ServerLevel level, ParticleOptions main, ParticleOptions accent, Vec3 center, double radius, int points, double speed) {
        for (int i = 0; i < points; i++) {
            double angle = Mth.TWO_PI * i / points;
            level.sendParticles(i % 5 == 0 ? accent : main, center.x + Math.cos(angle) * radius, center.y, center.z + Math.sin(angle) * radius,
                    1, 0.02, 0.05, 0.02, speed);
        }
    }

    private static Vec3 front(OWEntity entity, double heightRatio) {
        Vec3 forward = Vec3.directionFromRotation(0f, entity.yBodyRot);
        return entity.position().add(forward.scale(entity.getBbWidth() * 0.75)).add(0, entity.getBbHeight() * heightRatio * 0.8, 0);
    }

    private static void play(ServerLevel level, Vec3 position, OWEntity source, OWSkinTheme theme, float volume, float pitchFactor) {
        float pitch = theme.pitch * pitchFactor * (0.92f + source.getRandom().nextFloat() * 0.16f);
        level.playSound(null, position.x, position.y, position.z, theme.sound(), source.getSoundSource(), volume, pitch);
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof OWEntity entity) || !entity.level().isClientSide()) return;
        if (!entity.isAlive() || entity.isInvisible()) return;
        OWCosmeticSkin skin = themed(entity);
        if (skin == null || skin.gold() || !skin.legendary()) return;
        RandomSource random = entity.getRandom();
        if (random.nextInt(AMBIENT_CHANCE) != 0) return;
        spawnAmbient(entity.level(), entity, skin.theme(), random);
    }

    private static void spawnAmbient(Level level, OWEntity entity, OWSkinTheme theme, RandomSource random) {
        double width = entity.getBbWidth();
        level.addParticle(random.nextBoolean() ? theme.particle() : theme.accent(),
                entity.getX() + (random.nextDouble() - 0.5) * width * 1.2,
                entity.getY() + entity.getBbHeight() * (0.3 + random.nextDouble() * 0.7),
                entity.getZ() + (random.nextDouble() - 0.5) * width * 1.2, 0, 0.02, 0);
    }
}
