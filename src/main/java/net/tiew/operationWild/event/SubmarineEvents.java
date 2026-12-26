package net.tiew.operationWild.event;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWCarriedCompanions;
import net.tiew.operationWild.entity.misc.SeaTitanEntity;
import net.tiew.operationWild.entity.misc.Submarine;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class SubmarineEvents {

    private static final int COMPANION_AIR_REFILL = 4;

    private SubmarineEvents() {
    }

    private static boolean isStowedAway(LivingEntity entity) {
        return OWCarriedCompanions.isCarried(entity) && entity.getRootVehicle() instanceof Submarine;
    }

    @SubscribeEvent
    public static void onBreathe(LivingBreatheEvent event) {
        if (!isStowedAway(event.getEntity())) return;
        event.setCanBreathe(true);
        event.setRefillAirAmount(COMPANION_AIR_REFILL);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypeTags.IS_DROWNING) && isStowedAway(event.getEntity())) event.setCanceled(true);
        if (event.getEntity().getRootVehicle() instanceof SeaTitanEntity titan && titan != event.getEntity() && titan.isShieldedFrom(event.getSource())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob hunter) || hunter.level().isClientSide()) return;
        LivingEntity next = event.getNewAboutToBeSetTarget();
        LivingEntity prey = next == null || event.isCanceled() ? hunter.getTarget() : next;
        if (prey == null || !(prey.getRootVehicle() instanceof Submarine submarine) || !submarine.isHiddenFrom(hunter)) return;
        if (event.getTargetType() != LivingChangeTargetEvent.LivingTargetType.MOB_TARGET) {
            event.setCanceled(true);
            return;
        }
        event.setCanceled(false);
        event.setNewAboutToBeSetTarget(null);
    }
}
