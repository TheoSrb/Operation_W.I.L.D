package net.tiew.operationWild.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class HammerheadBountyEvents {

    private HammerheadBountyEvents() {
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        Entity attacker = event.getSource().getEntity();
        float amount = event.getAmount();

        if (attacker instanceof HammerheadSharkEntity hunter && hunter.isContractTarget(victim)) {
            amount *= 1f + OWAttacksConstants.HammerheadShark.CONTRACT_DAMAGE;
        }
        if (victim instanceof HammerheadSharkEntity shark) {
            if (attacker != null && shark.isContractTarget(attacker)) amount *= 1f - OWAttacksConstants.HammerheadShark.CONTRACT_RESISTANCE;
            amount *= 1f - shark.frenzyResistance();
        }
        if (amount != event.getAmount()) event.setAmount(amount);
    }

    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        Entity attacker = event.getSource().getEntity();

        if (attacker instanceof HammerheadSharkEntity hunter && hunter.isContractTarget(victim)) {
            hunter.onContractTargetBitten(event.getNewDamage());
        } else if (attacker instanceof Player rider && rider.getRootVehicle() instanceof HammerheadSharkEntity ridden && ridden.isContractTarget(victim)) {
            ridden.creditContractHit();
        }
    }
}
