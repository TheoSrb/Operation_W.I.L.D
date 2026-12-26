package net.tiew.operationWild.entity.misc;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import org.jetbrains.annotations.Nullable;

final class SeaTitanAnchor {

    enum Phase { DOCKED, FLYING, REELING, RETURNING }

    static final double RANGE = 20.0;
    static final double FLIGHT_SPEED = 2.8;
    private static final double RETURN_SPEED = 2.6;
    private static final double HOOK_MARGIN = 0.8;
    private static final double HOMING = 0.3;
    private static final double HOMING_CONE = 0.85;
    private static final float DAMAGE = 4.0f;
    private static final double MAX_CATCH_WIDTH = 3.5;
    private static final double MAX_CHAIN = RANGE + 8.0;
    private static final double REEL_SPEED = 1.1;
    private static final double REEL_MIN_SPEED = 0.35;
    private static final double REEL_EASE = 0.5;
    private static final double REEL_HOP = 0.45;
    private static final double DROP_GAP = 0.8;
    private static final double DROP_HEIGHT = 0.4;
    private static final double DROP_DISTANCE = 1.0;
    private static final double PROGRESS_STEP = 0.15;
    private static final int STALL_TICKS = 20;
    private static final int REEL_TIMEOUT = 80;
    private static final int CHAIN_SOUND_INTERVAL = 4;

    private final SeaTitanEntity titan;
    private final boolean right;

    private Phase phase = Phase.DOCKED;
    private Vec3 tip = Vec3.ZERO;
    private Vec3 direction = Vec3.ZERO;
    private double travelled;
    private LivingEntity caught;
    private LivingEntity prey;
    private double nearest;
    private int stalledTicks;
    private int phaseTicks;

    SeaTitanAnchor(SeaTitanEntity titan, boolean right) {
        this.titan = titan;
        this.right = right;
    }

    boolean isOut() {
        return phase != Phase.DOCKED;
    }

    void launch(Vec3 from, Vec3 towards, @Nullable LivingEntity target) {
        prey = target;
        tip = from;
        direction = towards;
        travelled = 0.0;
        enter(Phase.FLYING);
        titan.playSound(SoundEvents.TRIDENT_THROW.value(), 1.0f, 0.6f);
        titan.playSound(SoundEvents.CHAIN_PLACE, 1.0f, 0.7f);
    }

    void tick() {
        if (!isOut()) return;
        if (titan.getArm(right) != SeaTitanArm.ANCHOR || !titan.isAlive()) {
            enter(Phase.DOCKED);
            publish();
            return;
        }
        LivingEntity pilot = titan.getControllingPassenger();
        if (phase != Phase.RETURNING && (pilot == null || titan.isOff() || titan.isOverheated())) enter(Phase.RETURNING);
        if (++phaseTicks % CHAIN_SOUND_INTERVAL == 0) titan.playSound(SoundEvents.CHAIN_STEP, 0.7f, 0.8f + titan.getRandom().nextFloat() * 0.1f);

        switch (phase) {
            case FLYING -> fly(pilot);
            case REELING -> reel();
            case RETURNING -> retract();
            default -> { }
        }
        publish();
    }

    private void fly(LivingEntity pilot) {
        steerToPrey();
        Vec3 next = tip.add(direction.scale(Math.min(FLIGHT_SPEED, RANGE - travelled)));
        BlockHitResult wall = titan.level().clip(new ClipContext(tip, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, titan));
        boolean blocked = wall.getType() != HitResult.Type.MISS;
        if (blocked) next = wall.getLocation();

        LivingEntity struck = titan.firstStruck(pilot, tip, next, HOOK_MARGIN);
        if (struck != null) {
            hook(struck);
            return;
        }
        travelled += FLIGHT_SPEED;
        tip = next;
        if (blocked) titan.level().playSound(null, tip.x, tip.y, tip.z, SoundEvents.CHAIN_HIT, titan.getSoundSource(), 1.2f, 0.6f);
        if (blocked || travelled >= RANGE) enter(Phase.RETURNING);
    }

    private void steerToPrey() {
        if (prey == null || !prey.isAlive()) return;
        Vec3 line = prey.getBoundingBox().getCenter().subtract(tip).normalize();
        if (line.dot(direction) > HOMING_CONE) direction = direction.lerp(line, HOMING).normalize();
    }

    private void hook(LivingEntity target) {
        tip = target.getBoundingBox().getCenter();
        target.hurt(titan.damageSources().mobAttack(titan), DAMAGE);
        titan.level().playSound(null, tip.x, tip.y, tip.z, SoundEvents.TRIDENT_HIT, titan.getSoundSource(), 1.2f, 0.7f);
        if (!canReel(target)) {
            enter(Phase.RETURNING);
            return;
        }
        enter(Phase.REELING);
        caught = target;
        nearest = Double.MAX_VALUE;
        stalledTicks = 0;
    }

    private static boolean canReel(LivingEntity target) {
        return target.isAlive() && target.getBbWidth() <= MAX_CATCH_WIDTH && !target.isPassenger()
                && !(target.getControllingPassenger() instanceof Player) && !(target instanceof Submarine)
                && !(target instanceof OWBossEntity) && !target.getType().is(Tags.EntityTypes.BOSSES);
    }

    private void reel() {
        if (!caught.isAlive() || caught.isRemoved() || caught.level() != titan.level() || caught.distanceTo(titan) > MAX_CHAIN) {
            enter(Phase.RETURNING);
            return;
        }
        double gap = (titan.getBbWidth() + caught.getBbWidth()) * 0.5 + DROP_GAP;
        Vec3 pull = titan.position().add(titan.fromHull(new Vec3(0.0, DROP_HEIGHT, gap))).subtract(caught.position());
        double distance = pull.length();
        tip = caught.getBoundingBox().getCenter();
        if (distance < DROP_DISTANCE) {
            drag(pull.scale(REEL_EASE));
            enter(Phase.RETURNING);
            return;
        }

        Vec3 velocity = pull.normalize().scale(Mth.clamp(distance * REEL_EASE, REEL_MIN_SPEED, REEL_SPEED));
        if (caught.horizontalCollision) velocity = new Vec3(velocity.x, Math.max(velocity.y, REEL_HOP), velocity.z);
        drag(velocity);

        if (distance < nearest - PROGRESS_STEP) {
            nearest = distance;
            stalledTicks = 0;
        } else {
            stalledTicks++;
        }
        if (stalledTicks > STALL_TICKS || phaseTicks > REEL_TIMEOUT) enter(Phase.RETURNING);
    }

    private void drag(Vec3 velocity) {
        if (caught instanceof Mob mob) mob.getNavigation().stop();
        caught.setDeltaMovement(velocity);
        caught.resetFallDistance();
        caught.hurtMarked = true;
    }

    private void retract() {
        Vec3 back = titan.shoulderInWorld(right).subtract(tip);
        if (back.length() <= RETURN_SPEED) {
            enter(Phase.DOCKED);
            titan.playSound(SoundEvents.PISTON_CONTRACT, 0.8f, 0.7f);
            return;
        }
        tip = tip.add(back.normalize().scale(RETURN_SPEED));
    }

    private void enter(Phase next) {
        phase = next;
        phaseTicks = 0;
        caught = null;
    }

    private void publish() {
        titan.publishAnchor(right, phase, tip, caughtId());
    }

    private int caughtId() {
        return caught == null ? -1 : caught.getId();
    }
}
