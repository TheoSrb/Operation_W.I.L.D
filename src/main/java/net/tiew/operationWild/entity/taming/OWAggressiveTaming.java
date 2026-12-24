package net.tiew.operationWild.entity.taming;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.particle.OWParticles;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class OWAggressiveTaming {

    public static final int FLEE_THRESHOLD = 80;
    public static final int MAX_BONUS_POINTS = 5;
    public static final int DIZZY_STAR_RING = 3;
    public static final int DIZZY_STAR_LIFETIME = 60;
    public static final int DIZZY_STAR_INTERVAL = DIZZY_STAR_LIFETIME / DIZZY_STAR_RING;

    public static final int MEAL_INTERVAL_MIN = 400;
    public static final int MEAL_INTERVAL_MAX = 1800;
    public static final int SOMNOLENCE_MEAL_HASTE = 2;
    private static final int MEAL_SCAN_INTERVAL = 5;
    private static final int NOTICE_DELAY_MIN = 15;
    private static final int NOTICE_DELAY_MAX = 40;
    private static final int MEAL_DURATION = 60;
    private static final int MEAL_BITE_INTERVAL = 9;
    private static final int MEAL_RETRY_DELAY = 40;
    private static final int TAME_REVEAL_DELAY = 40;
    private static final int COLLAPSE_DURATION = 18;
    private static final double COLLAPSE_MAX_SPEED = 0.45;
    private static final double COLLAPSE_MIN_SPEED = 0.02;
    private static final double FLOAT_LINE = 0.55;
    private static final double FLOAT_SURFACE_MARGIN = 0.04;
    private static final double FLOAT_RISE_ACCEL = 0.03;
    private static final double FLOAT_RISE_MAX = 0.08;
    private static final double FLOAT_RISE_DRAG = 0.6;
    private static final double FLOAT_SETTLE_GAIN = 0.35;
    private static final double FLOAT_SETTLE_MAX = 0.02;
    private static final double MEAL_REACH = 1.6;
    private static final double MEAL_VERTICAL_REACH = 1.5;
    private static final float SOMNOLENCE_FOOD_RESTORE = 0.15f;
    private static final int SOMNOLENCE_FOOD_REFUSE_PERCENT = 85;
    private static final int SOMNOLENCE_FOOD_URGENT_PERCENT = 35;
    private static final float SOMNOLENCE_GAIN_RATE = 0.1f;
    private static final double THREAT_RADIUS = 32.0;
    private static final double SEDATOR_MEMORY_RADIUS = 48.0;
    private static final double OWNER_FALLBACK_RADIUS = 24.0;
    public static final int MEAL_ANNOUNCE_TICKS = 60;
    private static final float WAKE_GRUMBLE_CHANCE = 0.012f;
    public static final int MAX_FOOD_TIER = 3;

    private final OWEntity entity;
    private final Map<UUID, Integer> feeders = new LinkedHashMap<>();
    @Nullable
    private UUID lastFeeder;
    @Nullable
    private UUID sedator;
    @Nullable
    private ItemEntity mealItem;
    private int mealCooldown;
    private boolean onlySomnolenceFoodAhead;
    private int noticeDelay;
    private int mealTicks;
    private int collapseTicks;
    private int fallTicks = -1;
    private int tameRevealTicks;
    private Vec3 collapseVelocity = Vec3.ZERO;
    private float pendingSomnolence;
    private boolean knockedOutLastTick;
    private boolean primed;

    public OWAggressiveTaming(OWEntity entity) {
        this.entity = entity;
    }

    public static int mealPortions(int tier) {
        return tier;
    }

    public static boolean isSomnolenceFood(ItemStack stack) {
        return !stack.isEmpty() && stack.is(OWTags.Items.SOMNOLENCE_FOOD);
    }

    public int getBonusPoints() {
        return Math.max(0, MAX_BONUS_POINTS - entity.getTamingHits());
    }

    public boolean isCollapsing() {
        return collapseTicks > 0;
    }

    public void onSedated(DamageSource source) {
        Entity culprit = source.getEntity();
        if (culprit != null) sedator = culprit.getUUID();
    }

    @Nullable
    public Entity getThreat() {
        if (!(entity.level() instanceof ServerLevel level)) return null;
        if (sedator != null) {
            Entity culprit = level.getEntity(sedator);
            if (culprit != null && culprit.isAlive()
                    && culprit.distanceToSqr(entity) <= SEDATOR_MEMORY_RADIUS * SEDATOR_MEMORY_RADIUS) {
                return culprit;
            }
        }
        return level.getNearestPlayer(entity, THREAT_RADIUS);
    }

    public void knockOut() {
        Vec3 motion = new Vec3(entity.getX() - entity.xo, 0.0, entity.getZ() - entity.zo);
        double speed = motion.horizontalDistance();
        if (speed < COLLAPSE_MIN_SPEED) motion = Vec3.ZERO;
        else if (speed > COLLAPSE_MAX_SPEED) motion = motion.scale(COLLAPSE_MAX_SPEED / speed);
        collapseVelocity = motion;
        collapseTicks = COLLAPSE_DURATION;
        fallTicks = 0;
        entity.setDeltaMovement(motion.x, Math.min(entity.getDeltaMovement().y, 0.0), motion.z);
        entity.hasImpulse = true;

        entity.getNavigation().stop();
        stopRunningGoals();
        entity.setTarget(null);
        entity.setRunning(false);
        entity.resetState();
        entity.setNap(false);
        entity.setSitting(false);
        entity.onSedationKnockOut();
        entity.ejectPassengers();

        if (entity.foodWanted <= 0) entity.foodWanted = 6 + entity.getRandom().nextInt(6);

        feeders.clear();
        lastFeeder = null;
        pendingSomnolence = 0f;
        entity.setTamingHits(0);
        cancelMeal();
        scheduleMeal(rollMealInterval());
        knockedOutLastTick = true;
        primed = true;

        entity.playSedationVoice(0.55f);
    }

    public void onSedatedWhileKnockedOut(DamageSource source, int power) {
        onShockedWhileKnockedOut(source, power);
        onHit(source);
    }

    public void onShockedWhileKnockedOut(DamageSource source, int power) {
        onSedated(source);
        pendingSomnolence += power;
    }

    public void onHit(DamageSource source) {
        int hits = entity.getTamingHits();
        if (hits < MAX_BONUS_POINTS) entity.setTamingHits(hits + 1);
        sendHeadParticles(ParticleTypes.ANGRY_VILLAGER, 3, 0.25);
        entity.playSound(SoundEvents.ITEM_BREAK, 0.7f, 0.6f);
    }

    public void tick() {
        boolean knockedOut = entity.isKnockedOut();
        if (!primed) {
            primed = true;
            knockedOutLastTick = knockedOut;
        }
        if (knockedOutLastTick && !knockedOut) onWakeUp();
        knockedOutLastTick = knockedOut;
        if (!knockedOut) return;

        tickCollapse();
        tickFallImpacts();
        tickFloating();
        tickSomnolenceGain();
        tickWakeWarning();
        tickMeal();
    }

    private void tickCollapse() {
        if (collapseTicks <= 0) return;
        collapseTicks--;
        double remaining = collapseTicks / (double) COLLAPSE_DURATION;
        double ease = remaining * remaining * remaining;
        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(collapseVelocity.x * ease, motion.y, collapseVelocity.z * ease);
    }

    private void tickFallImpacts() {
        if (fallTicks < 0) return;
        fallTicks++;
        boolean pending = false;
        for (OWSedationImpact impact : entity.sedationImpacts()) {
            if (impact.tick() == fallTicks) landImpact(impact);
            else if (impact.tick() > fallTicks) pending = true;
        }
        if (!pending) fallTicks = -1;
    }

    private Vec3 impactPosition(OWSedationImpact impact) {
        float scale = entity.getScale();
        if (entity.isBaby()) {
            float baby = scale / 2.25f;
            scale = baby + (scale - baby) * entity.getMaturationPercentage() / 100f;
        }
        double side = impact.sidePx() / 16.0 * scale;
        double forward = impact.forwardPx() / 16.0 * scale;
        float yaw = entity.yBodyRot * Mth.DEG_TO_RAD;
        double x = entity.getX() - Mth.sin(yaw) * forward + Mth.cos(yaw) * side;
        double z = entity.getZ() + Mth.cos(yaw) * forward + Mth.sin(yaw) * side;
        return new Vec3(x, entity.getY(), z);
    }

    private void landImpact(OWSedationImpact impact) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        Vec3 at = impactPosition(impact);
        float weight = impact.weight();
        boolean heavy = entity.getBbWidth() >= 1.5f;
        if (entity.isInWater() || level.getFluidState(BlockPos.containing(at.x, at.y + 0.1, at.z)).is(FluidTags.WATER)) {
            splashImpact(level, at, heavy, weight);
            return;
        }
        float volume = 0.35f + 0.55f * weight;
        float pitch = (heavy ? 0.7f : 0.85f) + 0.2f * (1f - weight) + entity.getRandom().nextFloat() * 0.06f;
        level.playSound(null, at.x, at.y, at.z,
                heavy && weight >= 0.6f ? SoundEvents.GENERIC_BIG_FALL : SoundEvents.GENERIC_SMALL_FALL,
                SoundSource.NEUTRAL, volume, pitch);
        if (!entity.onGround()) return;
        BlockPos below = BlockPos.containing(at.x, at.y - 0.2, at.z);
        BlockState ground = level.getBlockState(below);
        if (ground.isAir()) {
            below = entity.getOnPos();
            ground = entity.getBlockStateOn();
        }
        if (ground.isAir()) return;
        level.playSound(null, at.x, at.y, at.z, ground.getSoundType(level, below, entity).getFallSound(),
                SoundSource.NEUTRAL, volume * 0.8f, pitch);
        double spread = entity.getBbWidth() * 0.35 * (0.5 + 0.5 * weight);
        int count = Math.max(3, (int) ((8 + entity.getBbWidth() * 10) * weight));
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                at.x, at.y + 0.1, at.z, count, spread, 0.05, spread, 0.15);
    }

    private void splashImpact(ServerLevel level, Vec3 at, boolean heavy, float weight) {
        level.playSound(null, at.x, at.y, at.z,
                heavy && weight >= 0.6f ? SoundEvents.GENERIC_SPLASH : SoundEvents.PLAYER_SPLASH,
                SoundSource.NEUTRAL, 0.4f + 0.5f * weight, 0.8f + 0.2f * (1f - weight));
        double spread = entity.getBbWidth() * 0.5 * (0.5 + 0.5 * weight);
        int count = Math.max(4, (int) ((10 + entity.getBbWidth() * 12) * weight));
        double surface = entity.getY() + entity.getFluidHeight(FluidTags.WATER);
        level.sendParticles(ParticleTypes.SPLASH, at.x, surface, at.z, count, spread, 0.1, spread, 0.2);
        level.sendParticles(ParticleTypes.BUBBLE, at.x, entity.getY() + entity.getBbHeight() * 0.5, at.z,
                count / 2, spread, entity.getBbHeight() * 0.3, spread, 0.05);
    }

    private void tickFloating() {
        if (!entity.isInWater()) return;
        double excess = entity.getFluidHeight(FluidTags.WATER) - entity.getBbHeight() * FLOAT_LINE;
        Vec3 motion = entity.getDeltaMovement();
        boolean surfaced = excess <= FLOAT_SURFACE_MARGIN;
        double drag = collapseTicks > 0 ? 1.0 : surfaced ? 0.0 : FLOAT_RISE_DRAG;
        double vertical = excess > FLOAT_SURFACE_MARGIN * 4
                ? Math.min(Math.max(motion.y, 0.0) + FLOAT_RISE_ACCEL, FLOAT_RISE_MAX)
                : Math.max(-FLOAT_SETTLE_MAX, Math.min(excess * FLOAT_SETTLE_GAIN, FLOAT_RISE_MAX));
        entity.setDeltaMovement(motion.x * drag, vertical, motion.z * drag);
    }

    private void tickSomnolenceGain() {
        if (pendingSomnolence <= 0f) return;
        float step = Math.min(pendingSomnolence, Math.max(1f, pendingSomnolence * SOMNOLENCE_GAIN_RATE));
        pendingSomnolence -= step;
        int gained = entity.getActualSleepingBar() + Math.round(step);
        entity.setActualSleepingBarTo(Math.min(entity.getMaxSleepingBar(), gained));
    }

    private void tickWakeWarning() {
        if (mealTicks > 0 || !entity.isNearWaking()) return;
        if (entity.getRandom().nextFloat() >= WAKE_GRUMBLE_CHANCE) return;
        entity.playSedationVoice(0.55f + entity.getRandom().nextFloat() * 0.15f);
        sendHeadParticles(ParticleTypes.CLOUD, 2, 0.15);
    }

    private void tickMeal() {
        if (mealTicks > 0) {
            tickEating();
            return;
        }
        if (entity.foodWanted > 0 && entity.foodGiven >= entity.foodWanted) {
            holdAsleep();
            if (tameRevealTicks > 0) {
                if (--tameRevealTicks == 0) completeTaming();
            } else if ((entity.tickCount + entity.getId()) % 20 == 0) {
                completeTaming();
            }
            return;
        }
        if (mealCooldown > 0) {
            if ((entity.tickCount + entity.getId()) % MEAL_SCAN_INTERVAL == 0) {
                onlySomnolenceFoodAhead = hasOnlySomnolenceFoodAhead();
            }
            int before = mealCooldown;
            mealCooldown = Math.max(0, mealCooldown - (onlySomnolenceFoodAhead ? SOMNOLENCE_MEAL_HASTE : 1));
            if (before > MEAL_ANNOUNCE_TICKS && mealCooldown <= MEAL_ANNOUNCE_TICKS) announceMeal();
            return;
        }
        if (noticeDelay > 0) {
            if (!canEat(mealItem)) {
                mealItem = null;
                noticeDelay = 0;
                return;
            }
            if (--noticeDelay == 0) startMeal(mealItem);
            return;
        }
        if ((entity.tickCount + entity.getId()) % MEAL_SCAN_INTERVAL != 0) return;
        ItemEntity food = findMeal();
        if (food == null) return;
        mealItem = food;
        noticeDelay = NOTICE_DELAY_MIN + entity.getRandom().nextInt(NOTICE_DELAY_MAX - NOTICE_DELAY_MIN + 1);
    }

    private void announceMeal() {
        entity.playSound(SoundEvents.SNIFFER_SNIFFING, 0.7f, 1.3f + entity.getRandom().nextFloat() * 0.2f);
        if (!(entity.level() instanceof ServerLevel level)) return;
        Vec3 mouth = mouthPosition();
        level.sendParticles(ParticleTypes.POOF, mouth.x, mouth.y + 0.2, mouth.z, 3, 0.1, 0.05, 0.1, 0.01);
    }

    @Nullable
    private ItemEntity findMeal() {
        Vec3 mouth = mouthPosition();
        double reach = mealReach();
        AABB zone = new AABB(mouth, mouth).inflate(reach, MEAL_VERTICAL_REACH, reach);
        List<ItemEntity> items = entity.level().getEntitiesOfClass(ItemEntity.class, zone, this::canEat);
        if (items.isEmpty()) return null;
        boolean urgent = entity.getSleepBarPercent() < SOMNOLENCE_FOOD_URGENT_PERCENT;
        return items.stream()
                .min(Comparator.comparingInt((ItemEntity item) -> mealPriority(item.getItem(), urgent))
                        .thenComparingDouble(item -> item.distanceToSqr(mouth)))
                .orElse(null);
    }

    private boolean hasOnlySomnolenceFoodAhead() {
        Vec3 mouth = mouthPosition();
        double reach = mealReach();
        AABB zone = new AABB(mouth, mouth).inflate(reach, MEAL_VERTICAL_REACH, reach);
        boolean somnolenceFood = false;
        for (ItemEntity item : entity.level().getEntitiesOfClass(ItemEntity.class, zone, ItemEntity::isAlive)) {
            ItemStack stack = item.getItem();
            if (isSomnolenceFood(stack)) {
                somnolenceFood |= canEat(item);
            } else if (entity.isTamingMeal(stack) || stack.has(DataComponents.FOOD)) {
                return false;
            }
        }
        return somnolenceFood;
    }

    private int mealPriority(ItemStack stack, boolean urgent) {
        int tier = entity.tamingFoodTier(stack);
        if (tier > 0) return MAX_FOOD_TIER + 1 - tier;
        return urgent ? 0 : MAX_FOOD_TIER + 1;
    }

    private boolean canEat(@Nullable ItemEntity item) {
        if (item == null || !item.isAlive()) return false;
        ItemStack stack = item.getItem();
        if (stack.isEmpty() || !wants(stack)) return false;
        Vec3 mouth = mouthPosition();
        double reach = mealReach();
        double dx = item.getX() - mouth.x;
        double dz = item.getZ() - mouth.z;
        return dx * dx + dz * dz <= reach * reach && Math.abs(item.getY() - mouth.y) <= MEAL_VERTICAL_REACH;
    }

    private boolean wants(ItemStack stack) {
        if (entity.isTamingMeal(stack)) return true;
        return isSomnolenceFood(stack) && entity.getSleepBarPercent() < SOMNOLENCE_FOOD_REFUSE_PERCENT;
    }

    private void startMeal(ItemEntity item) {
        mealItem = item;
        mealTicks = MEAL_DURATION;
        item.setPickUpDelay(MEAL_DURATION + 20);
        entity.setTamingMeal(item.getItem().copyWithCount(1));
    }

    private void tickEating() {
        ItemEntity item = mealItem;
        if (item == null || !item.isAlive() || item.getItem().isEmpty()) {
            cancelMeal();
            scheduleMeal(MEAL_RETRY_DELAY);
            return;
        }
        int elapsed = MEAL_DURATION - mealTicks;
        mealTicks--;
        if (elapsed % MEAL_BITE_INTERVAL == MEAL_BITE_INTERVAL / 2) bite(item);
        if (mealTicks == 0) finishMeal(item);
    }

    private void bite(ItemEntity item) {
        if (entity.level() instanceof ServerLevel level) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, item.getItem().copyWithCount(1)),
                    item.getX(), item.getY() + 0.15, item.getZ(), 6, 0.12, 0.08, 0.12, 0.06);
        }
        entity.playSound(SoundEvents.GENERIC_EAT, 0.7f, 0.8f + entity.getRandom().nextFloat() * 0.4f);
    }

    private void finishMeal(ItemEntity item) {
        ItemStack stack = item.getItem();
        ItemStack eaten = stack.copyWithCount(1);
        ItemStack rest = stack.copy();
        rest.shrink(1);
        Entity thrower = item.getOwner();
        if (rest.isEmpty()) {
            item.discard();
        } else {
            item.setItem(rest);
            item.setPickUpDelay(10);
        }
        mealItem = null;
        entity.setTamingMeal(ItemStack.EMPTY);

        if (entity.level() instanceof ServerLevel level) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, eaten),
                    item.getX(), item.getY() + 0.2, item.getZ(), 12, 0.15, 0.1, 0.15, 0.08);
        }
        entity.playSound(SoundEvents.PLAYER_BURP, 0.6f, 0.65f + entity.getRandom().nextFloat() * 0.2f);

        if (!entity.isTamingMeal(eaten)) {
            pendingSomnolence += entity.getMaxSleepingBar() * SOMNOLENCE_FOOD_RESTORE;
            sendHeadParticles(OWParticles.NAP_PARTICLES.get(), 3, 0.2);
            sendHeadParticles(ParticleTypes.WITCH, 8, 0.35);
            scheduleMeal(rollMealInterval());
            return;
        }

        int portions = mealPortions(entity.tamingFoodTier(eaten));
        entity.foodGiven = Math.min(entity.foodWanted, entity.foodGiven + portions);
        if (thrower instanceof Player player) {
            feeders.merge(player.getUUID(), portions, Integer::sum);
            lastFeeder = player.getUUID();
        }
        if (portions > 1) celebrateFavorite(portions);
        int wanted = Math.max(1, entity.foodWanted);
        entity.setTamingPercentage(entity.foodGiven, wanted);
        float progress = entity.foodGiven / (float) wanted;
        entity.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 0.7f + progress * 0.9f);
        sendHeadParticles(ParticleTypes.HAPPY_VILLAGER, 6 + (int) (progress * 8), 0.4);

        if (entity.foodGiven >= entity.foodWanted) {
            tameRevealTicks = TAME_REVEAL_DELAY;
            return;
        }
        scheduleMeal(rollMealInterval());
    }

    private void celebrateFavorite(int tier) {
        int strength = tier - 1;
        sendHeadParticles(ParticleTypes.HEART, strength * 2, 0.35);
        entity.playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 0.8f, 0.9f + strength * 0.25f);
    }

    private void holdAsleep() {
        if (entity.getActualSleepingBar() < 2) entity.setActualSleepingBarTo(2);
    }

    private void completeTaming() {
        MinecraftServer server = entity.getServer();
        UUID ownerId = resolveOwner();
        if (server == null || ownerId == null) return;
        ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
        if (owner != null && EventHooks.onAnimalTame(entity, owner)) return;

        int bonus = getBonusPoints();
        knockedOutLastTick = false;
        if (owner != null) entity.setTame(true, owner);
        else entity.setTameForAbsentOwner(ownerId);
        entity.setSleeping(false);
        entity.resetSleepBar();
        entity.foodGiven = entity.foodWanted;
        if (!entity.isBaby()) entity.setLevelPoints(bonus);
        clearState();
    }

    @Nullable
    private UUID resolveOwner() {
        UUID best = null;
        int bestMeals = -1;
        for (Map.Entry<UUID, Integer> entry : feeders.entrySet()) {
            int meals = entry.getValue();
            if (meals > bestMeals || (meals == bestMeals && entry.getKey().equals(lastFeeder))) {
                best = entry.getKey();
                bestMeals = meals;
            }
        }
        if (best != null) return best;
        Player nearest = entity.level().getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), OWNER_FALLBACK_RADIUS,
                candidate -> !candidate.isSpectator());
        return nearest != null ? nearest.getUUID() : null;
    }

    private void onWakeUp() {
        fallTicks = -1;
        if (entity.isTame() || !entity.isAlive()) {
            clearState();
            return;
        }
        entity.foodGiven = 0;
        entity.setTamingPercentage(0, Math.max(1, entity.foodWanted));
        if (entity.isLeashed()) {
            entity.dropLeash(true, true);
            entity.playSound(SoundEvents.LEASH_KNOT_BREAK, 1.0f, 0.8f);
        }
        clearState();
        sendHeadParticles(ParticleTypes.CLOUD, 10, 0.3);
        entity.playSedationVoice(1.0f);
    }

    private void clearState() {
        feeders.clear();
        lastFeeder = null;
        sedator = null;
        cancelMeal();
        mealCooldown = 0;
        collapseTicks = 0;
        tameRevealTicks = 0;
        collapseVelocity = Vec3.ZERO;
        pendingSomnolence = 0f;
        entity.setTamingHits(0);
    }

    private void cancelMeal() {
        mealItem = null;
        mealTicks = 0;
        noticeDelay = 0;
        entity.setTamingMeal(ItemStack.EMPTY);
    }

    private void scheduleMeal(int ticks) {
        mealCooldown = ticks;
        onlySomnolenceFoodAhead = false;
        noticeDelay = 0;
    }

    private int rollMealInterval() {
        return MEAL_INTERVAL_MIN + entity.getRandom().nextInt(MEAL_INTERVAL_MAX - MEAL_INTERVAL_MIN + 1);
    }

    private void stopRunningGoals() {
        for (WrappedGoal goal : entity.goalSelector.getAvailableGoals()) {
            if (goal.isRunning()) goal.stop();
        }
        for (WrappedGoal goal : entity.targetSelector.getAvailableGoals()) {
            if (goal.isRunning()) goal.stop();
        }
    }

    private void sendHeadParticles(ParticleOptions particle, int count, double spread) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        Vec3 head = entity.getSedationHeadPosition();
        level.sendParticles(particle, head.x, head.y, head.z, count, spread, spread * 0.6, spread, 0.02);
    }

    private Vec3 mouthPosition() {
        return entity.mealMouthPosition();
    }

    private double mealReach() {
        return MEAL_REACH + entity.getBbWidth() * 0.25;
    }

    public void save(CompoundTag tag) {
        CompoundTag data = new CompoundTag();
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Integer> entry : feeders.entrySet()) {
            CompoundTag feeder = new CompoundTag();
            feeder.putUUID("Id", entry.getKey());
            feeder.putInt("Meals", entry.getValue());
            list.add(feeder);
        }
        data.put("Feeders", list);
        if (lastFeeder != null) data.putUUID("LastFeeder", lastFeeder);
        if (sedator != null) data.putUUID("Sedator", sedator);
        data.putInt("Hits", entity.getTamingHits());
        data.putInt("MealCooldown", mealCooldown);
        data.putFloat("PendingSomnolence", pendingSomnolence);
        tag.put("AggressiveTaming", data);
    }

    public void load(CompoundTag tag) {
        feeders.clear();
        lastFeeder = null;
        sedator = null;
        primed = false;
        if (!tag.contains("AggressiveTaming", Tag.TAG_COMPOUND)) return;
        CompoundTag data = tag.getCompound("AggressiveTaming");
        ListTag list = data.getList("Feeders", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag feeder = list.getCompound(i);
            if (feeder.hasUUID("Id")) feeders.put(feeder.getUUID("Id"), feeder.getInt("Meals"));
        }
        if (data.hasUUID("LastFeeder")) lastFeeder = data.getUUID("LastFeeder");
        if (data.hasUUID("Sedator")) sedator = data.getUUID("Sedator");
        entity.setTamingHits(data.getInt("Hits"));
        mealCooldown = data.getInt("MealCooldown");
        pendingSomnolence = data.getFloat("PendingSomnolence");
    }
}
