package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.core.OWUtils;

final class SeaTitanShield {

    private static final int RAISE_TICKS = 4;
    private static final double FRONT_ARC = 0.35;
    private static final double REACH = 4.4;
    private static final double BODY_LIFT = 2.2;
    private static final double SHOVE = 0.45;
    private static final double SHOVE_LIFT = 0.12;
    private static final double CHARGE_SPEED = 0.05;
    private static final float BASE_STRAIN = 5.0f;
    private static final float STRAIN_PER_DAMAGE = 1.5f;
    private static final int MAX_STRAIN = 40;

    private final SeaTitanEntity titan;
    private int raisedTicks;

    SeaTitanShield(SeaTitanEntity titan) {
        this.titan = titan;
    }

    void tick(boolean held) {
        if (!held) {
            if (raisedTicks > 0) titan.playSound(SoundEvents.BEACON_DEACTIVATE, 0.5f, 1.9f);
            raisedTicks = 0;
            return;
        }
        if (raisedTicks++ == 0) titan.playSound(SoundEvents.BEACON_ACTIVATE, 0.6f, 1.9f);
        if (isRaised() && titan.getControllingPassenger() != null) holdBack(titan.getControllingPassenger());
    }

    boolean isRaised() {
        return raisedTicks >= RAISE_TICKS;
    }

    boolean stops(DamageSource source) {
        if (!isRaised() || source.is(DamageTypeTags.BYPASSES_SHIELD) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        Vec3 origin = source.getSourcePosition();
        return origin != null && isAhead(origin);
    }

    void absorb(DamageSource source, float amount) {
        titan.strainShield(Math.min(MAX_STRAIN, Math.round(BASE_STRAIN + amount * STRAIN_PER_DAMAGE)));
        titan.playSound(SoundEvents.SHIELD_BLOCK, 1.0f, 0.7f + titan.getRandom().nextFloat() * 0.15f);
        titan.playSound(SoundEvents.AMETHYST_BLOCK_HIT, 1.2f, 0.8f);
        Vec3 origin = source.getSourcePosition();
        if (origin != null) sparkle(origin);
        if (source.getDirectEntity() instanceof LivingEntity brute && !(source.getDirectEntity() instanceof Projectile)) shove(brute);
    }

    private void sparkle(Vec3 origin) {
        Vec3 centre = titan.position().add(0.0, BODY_LIFT, 0.0);
        Vec3 line = origin.add(0.0, 1.0, 0.0).subtract(centre);
        if (line.lengthSqr() < 1.0E-4) return;
        Vec3 spot = centre.add(line.normalize().scale(Math.min(line.length(), REACH - 1.0)));
        ((ServerLevel) titan.level()).sendParticles(ParticleTypes.END_ROD, spot.x, spot.y, spot.z, 8, 0.25, 0.25, 0.25, 0.06);
    }

    private void holdBack(LivingEntity pilot) {
        AABB zone = titan.getBoundingBox().inflate(REACH, 0.5, REACH);
        for (LivingEntity beast : titan.level().getEntitiesOfClass(LivingEntity.class, zone, living -> titan.canPunch(pilot, living))) {
            Vec3 away = beast.position().subtract(titan.position()).multiply(1, 0, 1);
            if (away.length() - beast.getBbWidth() * 0.5 > REACH || !isAhead(beast.position())) continue;
            Vec3 stride = new Vec3(beast.getX() - beast.xo, 0.0, beast.getZ() - beast.zo);
            if (stride.dot(away.normalize()) < -CHARGE_SPEED) shove(beast);
        }
    }

    private void shove(LivingEntity beast) {
        Vec3 away = beast.position().subtract(titan.position()).multiply(1, 0, 1);
        if (away.lengthSqr() < 1.0E-4) return;
        Vec3 push = away.normalize().scale(SHOVE);
        OWUtils.launchResisted(titan, beast, push.x, Math.max(beast.getDeltaMovement().y, SHOVE_LIFT), push.z);
        beast.hurtMarked = true;
    }

    private boolean isAhead(Vec3 spot) {
        Vec3 local = titan.toHull(spot.subtract(titan.position())).multiply(1, 0, 1);
        return local.lengthSqr() > 1.0E-4 && local.z / Mth.sqrt((float) local.lengthSqr()) >= FRONT_ARC;
    }
}
