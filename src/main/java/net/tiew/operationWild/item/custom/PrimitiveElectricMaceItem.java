package net.tiew.operationWild.item.custom;

import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.effect.OWStun;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import net.tiew.operationWild.networking.packets.to_client.ElectricMaceShockPacket;
import net.tiew.operationWild.sound.OWSounds;
import org.jetbrains.annotations.Nullable;

public class PrimitiveElectricMaceItem extends Item {

    public static final int STUN_TICKS = 60;
    public static final int SOMNOLENCE = 45;
    public static final int RECHARGE_TICKS = 140;

    public PrimitiveElectricMaceItem(Properties properties) {
        super(properties);
    }

    public static boolean isRecharging(ItemStack stack, @Nullable Level level) {
        Long end = stack.get(OWDataComponentTypes.ELECTRIC_MACE_RECHARGE_END.get());
        if (end == null || level == null) return false;
        long remaining = end - level.getGameTime();
        return remaining > 0 && remaining <= RECHARGE_TICKS + 20;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel level && target.isAlive() && !isRecharging(stack, level)) {
            discharge(stack, level, target, attacker);
        }
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    private static void discharge(ItemStack stack, ServerLevel level, LivingEntity target, LivingEntity attacker) {
        stack.set(OWDataComponentTypes.ELECTRIC_MACE_RECHARGE_END.get(), level.getGameTime() + RECHARGE_TICKS);

        PacketDistributor.sendToPlayersTrackingEntityAndSelf(attacker, new ElectricMaceShockPacket(attacker.getId(), target.getId()));
        level.playSound(null, target.getX(), target.getY(0.5), target.getZ(), OWSounds.JELLYFISH_ELECTRIFIED.get(), SoundSource.PLAYERS,
                1.0f, 0.9f + level.getRandom().nextFloat() * 0.2f);

        if (target instanceof OWBossEntity) return;
        if (target instanceof OWEntity beast) {
            DamageSource source = attacker instanceof Player player ? level.damageSources().playerAttack(player) : level.damageSources().mobAttack(attacker);
            beast.receiveSedativeShock(source, SOMNOLENCE);
            if (beast.isSleeping()) return;
        }
        OWStun.stun(target, STUN_TICKS, false);
        OWAdvancementAwards.grant(attacker, OWAdvancements.THUNDERSTRUCK);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide() || !stack.has(OWDataComponentTypes.ELECTRIC_MACE_RECHARGE_END.get()) || isRecharging(stack, level)) return;
        stack.remove(OWDataComponentTypes.ELECTRIC_MACE_RECHARGE_END.get());
        if (entity instanceof LivingEntity holder && (holder.getMainHandItem() == stack || holder.getOffhandItem() == stack)) {
            level.playSound(null, holder.getX(), holder.getEyeY(), holder.getZ(), OWSounds.JELLYFISH_ELECTRIFIED.get(), SoundSource.PLAYERS, 0.35f, 1.6f);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative();
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 6;
    }
}
