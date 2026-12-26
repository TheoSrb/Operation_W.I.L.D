package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.effect.OWStun;
import net.tiew.operationWild.entity.bosses.OWBossEntity;

import java.util.ArrayList;
import java.util.List;

final class SeaTitanPulse {

    static final int CHARGE_TICKS = 20;
    private static final int HUM_INTERVAL = 5;
    private static final double MIN_RANGE = 4.0;
    private static final double MAX_RANGE = 8.0;
    private static final double CONE = 0.75;
    private static final double POINT_BLANK = 2.0;
    private static final double MIN_FORCE = 0.8;
    private static final double MAX_FORCE = 1.9;
    private static final double FAR_LOSS = 0.45;
    private static final double LIFT = 0.28;
    private static final double LIGHT_BULK = 3.0;
    private static final double SMALL_BULK = 1.5;
    private static final float DAMAGE = 2.0f;
    private static final int DAZE_DELAY = 8;
    private static final int DAZE_TICKS = 20;
    private static final double MUZZLE = 2.8;
    private static final int WAVE_RINGS = 4;
    private static final int WAVE_POINTS = 14;

    private final SeaTitanEntity titan;
    private final List<LivingEntity> dazed = new ArrayList<>();
    private int charge;
    private int dazeDelay;

    SeaTitanPulse(SeaTitanEntity titan) {
        this.titan = titan;
    }

    void tick(boolean held) {
        if (dazeDelay > 0 && --dazeDelay == 0) {
            dazed.forEach(beast -> OWStun.stun(beast, DAZE_TICKS));
            dazed.clear();
        }
        if (!held) {
            charge = 0;
            return;
        }
        if (charge < CHARGE_TICKS && charge % HUM_INTERVAL == 0) titan.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 0.35f, 0.7f + charge * 0.05f);
        charge = Math.min(CHARGE_TICKS, charge + 1);
    }

    void release(LivingEntity pilot, boolean right) {
        double power = charge / (double) CHARGE_TICKS;
        charge = 0;
        Vec3 shoulder = titan.shoulderInWorld(right);
        Vec3 aim = titan.armDirection(pilot, right);
        double range = Mth.lerp(power, MIN_RANGE, MAX_RANGE);
        for (LivingEntity beast : titan.level().getEntitiesOfClass(LivingEntity.class, new AABB(shoulder, shoulder.add(aim.scale(range))).inflate(range * 0.7), living -> titan.canPunch(pilot, living))) {
            if (isUnshakable(beast)) continue;
            Vec3 spot = SeaTitanEntity.clampInto(beast.getBoundingBox(), shoulder.add(aim.scale(Mth.clamp(beast.getBoundingBox().getCenter().subtract(shoulder).dot(aim), 0.0, range))));
            Vec3 line = spot.subtract(shoulder);
            double distance = Math.sqrt(beast.getBoundingBox().distanceToSqr(shoulder));
            if (distance > range || line.dot(aim) < 0.0 || distance > POINT_BLANK && line.normalize().dot(aim) < CONE || !titan.isExposed(pilot, beast)) continue;
            strike(beast, aim, Mth.lerp(power, MIN_FORCE, MAX_FORCE) * (1.0 - FAR_LOSS * distance / range));
        }
        spawnWave(shoulder.add(aim.scale(MUZZLE)), aim, range - MUZZLE, power);
        titan.playSound(SoundEvents.WARDEN_SONIC_BOOM, 0.7f, 1.5f);
        titan.playSound(titan.isInWater() ? SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE : SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.4f, 0.8f);
    }

    private static boolean isUnshakable(LivingEntity beast) {
        return beast instanceof OWBossEntity || beast.getType().is(Tags.EntityTypes.BOSSES);
    }

    private void strike(LivingEntity beast, Vec3 aim, double force) {
        double bulk = beast.getBbWidth() * beast.getBbWidth() * beast.getBbHeight();
        double push = force * Math.min(1.0, LIGHT_BULK / bulk);
        beast.hurt(titan.damageSources().mobAttack(titan), titan.easeBlow(DAMAGE));
        OWUtils.pushResisted(titan, beast, aim.x * push, (Math.max(0.0, aim.y) * 0.5 + LIFT) * Math.min(1.0, push), aim.z * push);
        beast.hurtMarked = true;
        if (bulk > SMALL_BULK || beast instanceof Player) return;
        dazed.add(beast);
        dazeDelay = DAZE_DELAY;
    }

    private void spawnWave(Vec3 muzzle, Vec3 aim, double reach, double power) {
        ServerLevel level = (ServerLevel) titan.level();
        boolean wet = titan.isInWater();
        ParticleOptions puff = wet ? ParticleTypes.BUBBLE : ParticleTypes.CLOUD;
        Vec3 side = Math.abs(aim.y) > 0.95 ? new Vec3(1, 0, 0) : aim.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 up = side.cross(aim).normalize();
        if (!wet) level.sendParticles(ParticleTypes.GUST, muzzle.x, muzzle.y, muzzle.z, 1, 0.0, 0.0, 0.0, 0.0);
        for (int ring = 0; ring < WAVE_RINGS; ring++) {
            double along = reach * ring / WAVE_RINGS;
            double radius = 0.5 + along * 0.6;
            for (int i = 0; i < WAVE_POINTS; i++) {
                double angle = Mth.TWO_PI * (i + ring * 0.5) / WAVE_POINTS;
                Vec3 spoke = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                Vec3 at = muzzle.add(aim.scale(along)).add(spoke.scale(radius));
                Vec3 flow = aim.add(spoke.scale(0.6)).scale(0.25 + 0.25 * power);
                level.sendParticles(puff, at.x, at.y, at.z, 0, flow.x, flow.y, flow.z, 1.0);
            }
        }
    }
}
