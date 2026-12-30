package net.tiew.operationWild.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.item.OWItems;

import java.util.List;

public class CrabClawWrenchItem extends Item {
    public static final int DURABILITY = 160;
    public static final float REPAIR_PER_STROKE = 8.0f;
    private static final int CYCLE_TICKS = 16;
    private static final int TURN_TICKS = 10;
    private static final int USE_DURATION = 72000;

    public CrabClawWrenchItem(Properties properties) {
        super(properties);
    }

    public InteractionResult beginRepair(Submarine vehicle, Player player, InteractionHand hand) {
        if (!vehicle.isAlive() || player.isPassenger()) return InteractionResult.PASS;
        if (vehicle.isHullDamaged()) player.startUsingItem(hand);
        else if (!player.level().isClientSide) showHull(player, vehicle);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (!(user instanceof Player player)) return;
        EntityHitResult aim = aimedVehicle(player);
        if (aim == null || !((Submarine) aim.getEntity()).isHullDamaged()) {
            player.stopUsingItem();
            return;
        }
        int elapsed = getUseDuration(stack, user) - remaining + 1;
        if (elapsed % CYCLE_TICKS != TURN_TICKS || !(level instanceof ServerLevel server)) return;
        stroke(server, player, stack, (Submarine) aim.getEntity(), aim.getLocation());
    }

    private static void stroke(ServerLevel level, Player player, ItemStack stack, Submarine vehicle, Vec3 at) {
        vehicle.repairHull(REPAIR_PER_STROKE);
        float hull = vehicle.getHullRatio();
        level.playSound(null, at.x, at.y, at.z, SoundEvents.COPPER_HIT, SoundSource.PLAYERS, 1.0f, 0.7f + hull * 0.6f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 5, 0.12, 0.12, 0.12, 0.05);
        showHull(player, vehicle);
        if (!vehicle.isHullDamaged()) {
            OWAdvancementAwards.grant(player, OWAdvancements.GOOD_AS_NEW);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.IRON_GOLEM_REPAIR, SoundSource.PLAYERS, 1.0f, 1.0f);
            level.sendParticles(ParticleTypes.WAX_ON, vehicle.getX(), vehicle.getY(0.5), vehicle.getZ(), 24,
                    vehicle.getBbWidth() * 0.45, vehicle.getBbHeight() * 0.35, vehicle.getBbWidth() * 0.45, 0.0);
        }
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
        if (stack.isEmpty()) player.stopUsingItem();
    }

    private static EntityHitResult aimedVehicle(Player player) {
        return ProjectileUtil.getHitResultOnViewVector(player, entity -> entity instanceof Submarine && entity.isAlive(),
                player.entityInteractionRange()) instanceof EntityHitResult hit ? hit : null;
    }

    private static void showHull(Player player, Submarine vehicle) {
        if (!vehicle.isHullDamaged()) {
            player.displayClientMessage(Component.translatable("message.ow.hull_intact").withStyle(ChatFormatting.GREEN), true);
            return;
        }
        float hull = vehicle.getHullRatio();
        ChatFormatting color = hull < 0.33f ? ChatFormatting.RED : hull < 0.66f ? ChatFormatting.GOLD : ChatFormatting.YELLOW;
        player.displayClientMessage(Component.translatable("message.ow.hull", Mth.clamp(Mth.floor(hull * 100.0f), 1, 99)).withStyle(color), true);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return USE_DURATION;
    }

    public static float turn(float useTicks) {
        float tick = useTicks % CYCLE_TICKS;
        if (tick < TURN_TICKS) return smooth((float) Math.pow(tick / TURN_TICKS, 1.35));
        return 1.0f - smooth((tick - TURN_TICKS) / (CYCLE_TICKS - TURN_TICKS));
    }

    public static float effort(float useTicks) {
        float tick = useTicks % CYCLE_TICKS;
        return tick < TURN_TICKS ? Mth.sin(tick / TURN_TICKS * Mth.PI) : 0.0f;
    }

    public static float release(float useTicks) {
        float tick = useTicks % CYCLE_TICKS;
        return tick < TURN_TICKS ? 0.0f : Mth.sin((tick - TURN_TICKS) / (CYCLE_TICKS - TURN_TICKS) * Mth.PI);
    }

    private static float smooth(float progress) {
        return progress * progress * (3.0f - 2.0f * progress);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack material) {
        return material.is(OWItems.SPIDER_CRAB_CLAW.get());
    }

    @Override
    public int getEnchantmentValue() {
        return 6;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ow.crab_claw_wrench").withStyle(ChatFormatting.GRAY));
    }
}
