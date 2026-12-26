package net.tiew.operationWild.item.custom;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.enchantment.OWEnchantments;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.event.MantisLeapHandler;
import org.jetbrains.annotations.Nullable;

public class DoubleMantisBladeItem extends SwordItem {

    public static final int MIN_CHARGE_TICKS = 5;
    public static final int FULL_CHARGE_TICKS = 18;
    public static final int COOLDOWN_TICKS = 80;

    private static final double SPIN_REACH = 2.0;
    private static final double SPIN_HEIGHT = 0.25;

    private static final double MIN_REACH = 4.0;
    private static final double MAX_REACH = 7.5;
    private static final double AIM_CONE = 0.94;
    private static final double STOP_SHORT = 0.6;
    private static final double AIR_DRAG = 0.91;
    private static final double MIN_FLIGHT = 3.0;
    private static final double MAX_FLIGHT = 7.0;
    private static final double FREE_MIN_SPEED = 0.75;
    private static final double FREE_MAX_SPEED = 1.25;
    private static final double FREE_LIFT = 0.24;
    private static final double POUNCE_REACH_PER_LEVEL = 0.25;

    public DoubleMantisBladeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public AABB getSweepHitBox(ItemStack stack, Player player, Entity target) {
        return super.getSweepHitBox(stack, player, target)
                .minmax(player.getBoundingBox().inflate(SPIN_REACH, SPIN_HEIGHT, SPIN_REACH));
    }

    public static float power(int chargeTicks) {
        return Mth.clamp((float) (chargeTicks - MIN_CHARGE_TICKS) / (FULL_CHARGE_TICKS - MIN_CHARGE_TICKS), 0f, 1f);
    }

    public static double reachFactor(Player player) {
        ItemStack stack = player.getMainHandItem();
        return 1.0 + POUNCE_REACH_PER_LEVEL * player.level().registryAccess().registry(Registries.ENCHANTMENT)
                .flatMap(registry -> registry.getHolder(OWEnchantments.POUNCE))
                .map(holder -> stack.getEnchantments().getLevel(holder))
                .orElse(0);
    }

    public static boolean isStalking(Player player) {
        return player.isUsingItem() && player.getUseItem().getItem() instanceof DoubleMantisBladeItem;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND || player.isPassenger() || player.isFallFlying()) return InteractionResultHolder.pass(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (!(living instanceof Player player) || player.isPassenger()) return;
        int charge = this.getUseDuration(stack, living) - timeLeft;
        if (charge < MIN_CHARGE_TICKS) return;

        float power = power(charge);
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        if (level.isClientSide()) {
            player.setDeltaMovement(launch(player, power, findPrey(player, power)));
            player.setOnGround(false);
        } else {
            MantisLeapHandler.begin(player, power);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9f, 0.65f);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.7f, 1.6f);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    public static boolean canStrike(Player player, LivingEntity target) {
        if (target == player || !target.isAlive() || target.isSpectator() || !target.isAttackable()) return false;
        if (target instanceof ArmorStand || target instanceof AbstractVillager) return false;
        if (player.isAlliedTo(target) || player.isPassengerOfSameVehicle(target)) return false;
        if (target instanceof Player other && (other.isCreative() || !player.canHarmPlayer(other))) return false;
        if (target instanceof OwnableEntity owned && owned.getOwnerUUID() != null) {
            if (owned.getOwnerUUID().equals(player.getUUID())) return false;
            LivingEntity owner = owned.getOwner();
            if (owner != null && OWEntity.shareTribe(owner, player)) return false;
        }
        return !OWEntity.shareTribe(player, target);
    }

    @Nullable
    public static LivingEntity findPrey(Player player, float power) {
        double reach = Mth.lerp(power, MIN_REACH, MAX_REACH) * reachFactor(player);
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity best = null;
        double bestScore = AIM_CONE;
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(reach), target -> canStrike(player, target))) {
            AABB box = target.getBoundingBox();
            if (Math.sqrt(box.distanceToSqr(player.position().add(0, player.getBbHeight() * 0.5, 0))) > reach) continue;
            double score = box.inflate(0.1).clip(eye, eye.add(look.scale(reach + 1))).isPresent() ? 1.0 - eye.distanceTo(box.getCenter()) * 1.0E-4
                    : look.dot(box.getCenter().subtract(eye).normalize());
            if (score <= bestScore || !player.hasLineOfSight(target)) continue;
            best = target;
            bestScore = score;
        }
        return best;
    }

    public static Vec3 launch(Player player, float power, @Nullable LivingEntity prey) {
        if (prey == null) {
            double speed = Mth.lerp(power, FREE_MIN_SPEED, FREE_MAX_SPEED);
            Vec3 look = player.getLookAngle();
            double factor = reachFactor(player);
            return new Vec3(look.x * speed * factor, Mth.clamp(look.y * speed + FREE_LIFT, -0.6, 0.8), look.z * speed * factor);
        }
        Vec3 gap = prey.getBoundingBox().getCenter().subtract(player.getBoundingBox().getCenter());
        double middle = gap.horizontalDistance();
        double far = Math.max(0.0, middle - prey.getBbWidth() * 0.5 - STOP_SHORT);
        if (middle > 1.0E-4) gap = new Vec3(gap.x * far / middle, gap.y, gap.z * far / middle);
        double flight = Mth.lerp(far / MAX_REACH, MIN_FLIGHT, MAX_FLIGHT);
        double speed = (1.0 - AIR_DRAG) / (1.0 - Math.pow(AIR_DRAG, flight));
        double rise = Mth.clamp(gap.y / flight + 0.04 * flight, 0.16, 0.9);
        return new Vec3(gap.x * speed, rise, gap.z * speed);
    }
}
